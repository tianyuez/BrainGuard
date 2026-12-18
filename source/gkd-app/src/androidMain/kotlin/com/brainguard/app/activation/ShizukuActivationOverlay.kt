package com.brainguard.app.activation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import io.github.muntashirakon.adb.android.AdbMdns
import kotlinx.coroutines.launch

private data class Endpoint(val host: String, val port: Int)

private class Discovery(context: Context, serviceType: String) {
    var endpoint by mutableStateOf<Endpoint?>(null)
        private set

    private val mdns =
        AdbMdns(context.applicationContext, serviceType) { host, port ->
            if (port in 1..65535) {
                endpoint = Endpoint(host?.hostAddress ?: "127.0.0.1", port)
            }
        }

    fun start() = mdns.start()

    fun stop() = mdns.stop()
}

/**
 * Shizuku-style pairing: the user only types the 6-digit code shown by the system's "Pair device
 * with pairing code" dialog. The pairing and connect ports are discovered through mDNS.
 */
@Composable
fun ShizukuActivationOverlay(
    onClose: () -> Unit,
    onActivated: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pairing = remember { Discovery(context, AdbMdns.SERVICE_TYPE_TLS_PAIRING) }
    val connect = remember { Discovery(context, AdbMdns.SERVICE_TYPE_TLS_CONNECT) }
    var code by remember { mutableStateOf("") }
    var status by remember {
        mutableStateOf("先打开无线调试，再点“配对设备（使用配对码）”，把 6 位配对码填进来。")
    }
    var busy by remember { mutableStateOf(false) }

    val localNetworkLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 37) {
            val permission = Manifest.permission.ACCESS_LOCAL_NETWORK
            if (ContextCompat.checkSelfPermission(context, permission) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                localNetworkLauncher.launch(permission)
            }
        }
    }

    DisposableEffect(Unit) {
        pairing.start()
        connect.start()
        onDispose {
            pairing.stop()
            connect.stop()
        }
    }

    val pairingEndpoint = pairing.endpoint
    val connectEndpoint = connect.endpoint

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .systemBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "无线调试激活",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = onClose, enabled = !busy) { Text("关闭") }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "和 Shizuku 一样：不用电脑，不用装 Shizuku。只需要在系统里开无线调试，然后把配对码填进来。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "1. 设置 → 开发者选项 → 无线调试，打开。\n" +
                    "2. 点“配对设备（使用配对码）”，弹窗会显示 6 位配对码。\n" +
                    "3. 把配对码填到下面，点“配对并启动”。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }.onFailure {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy,
            ) { Text("打开开发者选项 / 无线调试") }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.filter(Char::isDigit).take(6) },
                label = { Text("6 位配对码") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text =
                    when {
                        pairingEndpoint != null -> "已找到配对端口，可以开始配对。"
                        else -> "正在等待配对端口…请先在系统里点开“配对设备（使用配对码）”弹窗。"
                    },
                style = MaterialTheme.typography.bodySmall,
                color =
                    if (pairingEndpoint != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val endpoint = pairing.endpoint
                    if (endpoint == null) {
                        status = "还没找到配对端口：请先在系统里打开“配对设备（使用配对码）”弹窗，再回来点一次。"
                        return@Button
                    }
                    busy = true
                    status = "正在配对…"
                    scope.launch {
                        val paired = ShizukuAdb.pair(endpoint.host, endpoint.port, code)
                        if (paired.isFailure) {
                            busy = false
                            status = "配对失败：${paired.exceptionOrNull()?.message ?: "未知错误"}"
                            return@launch
                        }
                        status = "配对成功，正在连接并启动权限服务…"
                        val c = connect.endpoint
                        val started = ShizukuAdb.connectAndStart(c?.host ?: "127.0.0.1", c?.port)
                        busy = false
                        if (started.isSuccess) {
                            status = "权限服务已连接，正在获取设备所有者…"
                            onActivated()
                        } else {
                            status = "启动失败：${started.exceptionOrNull()?.message ?: "未知错误"}"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy && code.length == 6 && pairingEndpoint != null,
            ) { Text(if (busy) "处理中…" else "配对并启动") }

            Spacer(Modifier.height(16.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "如果一直没有配对端口，请确认无线调试已开启，并且系统弹出了配对码窗口。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
