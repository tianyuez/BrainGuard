package li.gkd.app.ui.minimal

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brainguard.app.activation.ShizukuActivationOverlay
import com.brainguard.app.activation.ShizukuAdb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import li.gkd.app.app
import li.gkd.app.appScope
import li.gkd.app.priv.DeviceOwner
import li.gkd.app.priv.privilegeContextFlow
import li.gkd.app.priv.uiAutomationFlow
import li.gkd.app.service.A11yService
import li.gkd.app.service.AccessibilityLock
import li.gkd.app.service.fixRestartAutomatorService
import li.gkd.app.settings.SettingsRepository
import li.gkd.app.ui.style.AppTheme
import li.gkd.app.util.ToastUtils
import li.gkd.app.util.launchLogged
import priv.kit.core.Privilege

private val AccentRed = Color(0xFFFF3B30)
private const val BUILD_TAG = "20261212-DPM3"
private val ActiveGreen = Color(0xFF2E7D32)
private val InactiveGrey = Color(0xFF9E9E9E)

@Composable
fun MinimalRoot() {
    AppTheme {
        val a11yRunning by A11yService.isRunning.collectAsStateWithLifecycle()
        val automation by uiAutomationFlow.collectAsStateWithLifecycle()
        val privilege by privilegeContextFlow.collectAsStateWithLifecycle()
        var isDeviceOwner by remember { mutableStateOf(DeviceOwner.isDeviceOwner()) }
        var a11yEnabled by remember { mutableStateOf(isA11yServiceEnabled()) }
        var a11yLocked by remember { mutableStateOf(AccessibilityLock.canEnforce()) }
        var showPrivilege by remember { mutableStateOf(false) }
        var doError by remember { mutableStateOf<String?>(null) }
        var showDoError by remember { mutableStateOf(false) }
        var acquiring by remember { mutableStateOf(false) }
        val closePrivilege = {
            showPrivilege = false
            val info = Privilege.serverState.value
            if (info != null && !DeviceOwner.isDeviceOwner()) {
                DeviceOwner.clearUserOptOut()
                acquiring = true
                appScope.launchLogged(Dispatchers.IO) {
                    val result =
                        withTimeoutOrNull(120_000L) {
                            DeviceOwner.ensureDeviceOwnerOrDpm(info)
                        } ?: Result.failure(IllegalStateException("获取超时（120 秒）"))
                    if (result.isSuccess) ShizukuAdb.shutdown()
                    withContext(Dispatchers.Main) {
                        acquiring = false
                        result.fold(
                            onSuccess = { ToastUtils.show("设备所有者已开启") },
                            onFailure = {
                                doError = it.message ?: "未知错误"
                                showDoError = true
                            },
                        )
                    }
                }
                fixRestartAutomatorService()
            }
        }
        BackHandler(enabled = showPrivilege) { closePrivilege() }

        LaunchedEffect(Unit) {
            while (true) {
                isDeviceOwner = DeviceOwner.isDeviceOwner()
                a11yEnabled = isA11yServiceEnabled()
                a11yLocked = AccessibilityLock.canEnforce()
                delay(2_000L)
            }
        }

        val running = a11yRunning || automation != null
        val blocking = running || a11yEnabled

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 28.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "BrainGuard",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "短视频信息流拦截",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(36.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        StatusRow(
                            "屏蔽状态",
                            when {
                                running -> "运行中"
                                a11yEnabled -> "启动中"
                                else -> "未运行"
                            },
                            blocking,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        StatusRow(
                            "防卸载",
                            if (isDeviceOwner) "已开启" else "未开启",
                            isDeviceOwner,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        StatusRow(
                            "无障碍",
                            when {
                                a11yLocked && (running || a11yEnabled) -> "已锁定"
                                a11yLocked -> "锁定中"
                                running || a11yEnabled -> "已启用"
                                else -> "未启用"
                            },
                            running || a11yEnabled,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedButton(
                    onClick = {
                        SettingsRepository.updateSettings {
                            it.copy(
                                enableAutomator = true,
                                enableMatch = true,
                                enableStatusService = true,
                            )
                        }
                        val serverInfo = Privilege.serverState.value
                        if (serverInfo != null) {
                            fixRestartAutomatorService()
                            ToastUtils.show("正在开启简单拦截…")
                        } else if (a11yEnabled && !running) {
                            fixRestartAutomatorService()
                            ToastUtils.show("正在恢复屏蔽…")
                        } else if (!a11yEnabled) {
                            openAccessibilitySettings()
                            ToastUtils.show("请开启 BrainGuard 的无障碍服务")
                        } else {
                            ToastUtils.show("简单拦截已开启")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        text = "简单拦截",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = "不获取设备所有者，仅靠无障碍拦截",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        SettingsRepository.updateSettings {
                            it.copy(
                                enableAutomator = true,
                                enableMatch = true,
                                enableStatusService = true,
                            )
                        }
                        val serverInfo = Privilege.serverState.value
                        if (serverInfo == null) {
                            showPrivilege = true
                        } else {
                            // A deliberate DO action clears any previous removal opt-out.
                            DeviceOwner.clearUserOptOut()
                            appScope.launchLogged(Dispatchers.IO) {
                                DeviceOwner.ensureDeviceOwner(serverInfo)
                            }
                            fixRestartAutomatorService()
                            ToastUtils.show("正在获取设备所有者…")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                ) {
                    Text(
                        text = "DO 拦截",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Text(
                    text = "拦截并获取设备所有者，开启防卸载",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (acquiring) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "正在获取设备所有者…最长约 2 分钟",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (doError != null) {
                    TextButton(onClick = { showDoError = true }) {
                        Text(
                            text = "上次获取失败，查看原因",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentRed,
                        )
                    }
                }
                if (privilege == null) {
                    TextButton(onClick = { showPrivilege = true }) {
                        Text(
                            text = "点此用无线调试激活（Shizuku 方式）",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (!a11yEnabled && privilege == null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "需要无障碍权限才能拦截，点「简单拦截」去开启",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (showPrivilege) {
                ShizukuActivationOverlay(onClose = closePrivilege, onActivated = closePrivilege)
            }
            val dialogError = doError
            if (showDoError && dialogError != null) {
                val ctx = LocalContext.current
                AlertDialog(
                    onDismissRequest = { showDoError = false },
                    title = { Text("获取设备所有者失败（$BUILD_TAG）") },
                    text = {
                        Text(
                            text = dialogError,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showDoError = false }) { Text("关闭") }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                val clipboard =
                                    ctx.getSystemService(Context.CLIPBOARD_SERVICE)
                                        as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("BrainGuard DO error", dialogError),
                                )
                                ToastUtils.show("已复制错误信息")
                            },
                        ) { Text("复制") }
                    },
                )
            }
            }
        }
    }
}

@Composable
private fun StatusRow(label: String, value: String, active: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier.size(8.dp)
                        .background(
                            color = if (active) ActiveGreen else InactiveGrey,
                            shape = CircleShape,
                        ),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private fun openAccessibilitySettings() {
    runCatching {
        app.startActivity(
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

private fun isA11yServiceEnabled(): Boolean =
    runCatching {
        app.getSecureA11yServices().any { it.packageName == app.packageName }
    }.getOrDefault(false)
