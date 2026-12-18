package com.brainguard.app.activation

import android.content.Context
import android.os.Build
import android.util.Base64
import io.github.muntashirakon.adb.AbsAdbConnectionManager
import io.github.muntashirakon.adb.AdbStream
import java.io.ByteArrayInputStream
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import li.gkd.app.app
import li.gkd.app.logging.LogUtils
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import priv.kit.core.Privilege

/**
 * Shizuku-style wireless ADB activation.
 *
 * The user enables Wireless debugging, opens "Pair device with pairing code" and enters the
 * pairing port + 6-digit code here. libadb-android performs the ADB pairing and TLS connection;
 * we then open a shell and run the bundled priv-kit starter, which is exactly what the manual
 * `adb shell .../libprivkitstarter.so` command does.
 */
object ShizukuAdb {
    private const val PREFS = "shizuku_adb"
    private const val KEY_PRIVATE = "private_key"
    private const val KEY_CERT = "certificate"

    private val manager by lazy { Manager(app) }

    suspend fun pair(host: String, port: Int, code: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(port in 1..65535) { "配对端口不正确" }
                require(code.length == 6 && code.all { it in '0'..'9' }) { "配对码应为 6 位数字" }
                LogUtils.i("ShizukuAdb: pairing $host:$port")
                check(manager.pair(host, port, code)) { "配对被拒绝，请重新打开配对码窗口" }
                LogUtils.i("ShizukuAdb: paired")
            }
        }

    suspend fun connectAndStart(
        host: String = "127.0.0.1",
        connectPort: Int? = null,
    ): Result<Unit> =        withContext(Dispatchers.IO) {
            runCatching {
                val connected =
                    if (connectPort != null && connectPort > 0) {
                        LogUtils.i("ShizukuAdb: connect $host:$connectPort")
                        manager.connect(host, connectPort)
                    } else {
                        LogUtils.i("ShizukuAdb: connectTls")
                        manager.connectTls(app, 12_000L)
                    }
                check(connected) { "连接无线调试失败，请确认无线调试已开启" }
                LogUtils.i("ShizukuAdb: connected, starting server")
                manager.openStream("shell:").use { stream: AdbStream ->
                    stream.openOutputStream().use { output ->
                        val starter = "${app.applicationInfo.nativeLibraryDir}/libprivkitstarter.so"
                        output.write("$starter\n".toByteArray(Charsets.UTF_8))
                        output.flush()
                    }
                    delay(2_000L)
                }
                val info =
                    withTimeoutOrNull(20_000L) {
                        Privilege.serverState.first { it != null }
                    }
                check(info != null) { "权限服务未启动，请重试" }
                LogUtils.i("ShizukuAdb: privilege server connected")
            }
        }

    /** Closes the ADB connection and stops the privileged server after DO is acquired. */
    suspend fun shutdown() =
        withContext(Dispatchers.IO) {
            runCatching { manager.disconnect() }.onFailure {
                LogUtils.w("ShizukuAdb: disconnect failed", it)
            }
            runCatching { Privilege.shutdownServer() }.onFailure {
                LogUtils.w("ShizukuAdb: shutdown server failed", it)
            }
            LogUtils.i("ShizukuAdb: shell connection closed after DO")
        }

    private class Manager(context: Context) : AbsAdbConnectionManager() {
        private val appContext = context.applicationContext
        private val privateKey: PrivateKey
        private val certificate: Certificate

        init {
            setApi(Build.VERSION.SDK_INT)
            setTimeout(15L, TimeUnit.SECONDS)
            val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val savedKey = prefs.getString(KEY_PRIVATE, null)
            val savedCert = prefs.getString(KEY_CERT, null)
            if (savedKey != null && savedCert != null) {
                privateKey =
                    KeyFactory.getInstance("RSA")
                        .generatePrivate(
                            PKCS8EncodedKeySpec(Base64.decode(savedKey, Base64.NO_WRAP)),
                        )
                certificate =
                    CertificateFactory.getInstance("X.509")
                        .generateCertificate(
                            ByteArrayInputStream(Base64.decode(savedCert, Base64.NO_WRAP)),
                        )
            } else {
                val keyPair =
                    KeyPairGenerator.getInstance("RSA")
                        .apply { initialize(2048) }
                        .generateKeyPair()
                privateKey = keyPair.private
                certificate = buildCertificate(keyPair)
                prefs.edit()
                    .putString(
                        KEY_PRIVATE,
                        Base64.encodeToString(keyPair.private.encoded, Base64.NO_WRAP),
                    )
                    .putString(
                        KEY_CERT,
                        Base64.encodeToString(certificate.encoded, Base64.NO_WRAP),
                    )
                    .apply()
            }
        }

        private fun buildCertificate(keyPair: java.security.KeyPair): Certificate {
            val now = Date()
            val name = X500Name("CN=BrainGuard")
            val builder =
                JcaX509v3CertificateBuilder(
                    name,
                    BigInteger.valueOf(now.time),
                    now,
                    Date(now.time + 10L * 365L * 24L * 60L * 60L * 1000L),
                    name,
                    keyPair.public,
                )
            val signer = JcaContentSignerBuilder("SHA256withRSA").build(keyPair.private)
            return JcaX509CertificateConverter().getCertificate(builder.build(signer))
        }

        override fun getPrivateKey(): PrivateKey = privateKey

        override fun getCertificate(): Certificate = certificate

        override fun getDeviceName(): String = "BrainGuard"
    }
}
