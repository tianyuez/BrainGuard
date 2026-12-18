package li.gkd.app.priv

import android.annotation.SuppressLint
import android.Manifest
import android.app.admin.DevicePolicyManager
import android.app.admin.IDevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.IInterface
import java.lang.reflect.Field
import kotlin.coroutines.resume
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import li.gkd.app.app
import li.gkd.app.logging.LogUtils
import com.brainguard.app.receiver.BrainGuardDeviceAdminReceiver
import com.rosan.dhizuku.api.Dhizuku
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener
import priv.kit.core.Privilege
import priv.kit.core.PrivilegeServerInfo
import priv.kit.core.command.PrivilegeCommand
import priv.kit.core.binder.PrivilegeBinderWrapper
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper

/**
 * Acquires Device Owner for GKD through the connected privileged server.
 *
 * Ported from Dhizuku's Shizuku activation flow: the framework [DevicePolicyManager] keeps a
 * hidden `mService` field pointing at the real `IDevicePolicyManager`; temporarily replacing it
 * with a binder forwarded by the privileged server makes the framework marshal hidden API methods
 * (including their version-specific parcel layouts) itself, while the system sees the shell/root
 * caller that it requires for `setDeviceOwner`.
 */
object DeviceOwner {
    private val activationLock = Any()
    private var activationAttempted = false

    /** Last failure detail, shown by the minimal UI so a failed activation is diagnosable. */
    @Volatile var lastError: String? = null
        private set

    private const val POLICY_PREFS = "device_owner_policy"
    private const val KEY_USER_DISABLED = "user_disabled"

    private fun policyPrefs() =
        app.getSharedPreferences(POLICY_PREFS, Context.MODE_PRIVATE)

    private fun isUserOptedOut(): Boolean =
        policyPrefs().getBoolean(KEY_USER_DISABLED, false)

    private fun setUserOptedOut(value: Boolean) {
        policyPrefs().edit().putBoolean(KEY_USER_DISABLED, value).apply()
    }

    /** Clears the persisted opt-out and allows a new acquisition attempt. */
    fun clearUserOptOut() {
        setUserOptedOut(false)
        synchronized(activationLock) { activationAttempted = false }
    }

    /**
     * Re-applies this build's hardening when the app is updated while it is already the device
     * owner. The DO role survives a same-signature package update; policies are re-asserted so a
     * newer version takes over cleanly.
     */
    fun refreshHardeningIfOwner() {
        if (!isDeviceOwner()) return
        applyDeviceOwnerHardening()
        LogUtils.i("DeviceOwner: hardening refreshed after startup/update")
    }

    /**
     * Removes GKD's Device Owner role and all hardening applied by this build.
     * The user opt-out is persisted so the next launch does not silently re-acquire DO.
     */
    fun deactivate(): Boolean {
        if (!isDeviceOwner()) return false
        val manager = devicePolicyManager()
        runCatching {
            manager.setUninstallBlocked(adminComponent, app.packageName, false)
        }.onFailure {
            LogUtils.w("DeviceOwner: clear setUninstallBlocked failed", it)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                manager.setUserControlDisabledPackages(adminComponent, emptyList())
            }.onFailure {
                LogUtils.w("DeviceOwner: clear setUserControlDisabledPackages failed", it)
            }
        }
        val cleared =
            runCatching { manager.clearDeviceOwnerApp(app.packageName) }
                .onFailure { LogUtils.e("DeviceOwner: clearDeviceOwnerApp failed", it) }
                .isSuccess
        if (!cleared) return false
        runCatching { manager.removeActiveAdmin(adminComponent) }
            .onFailure { LogUtils.w("DeviceOwner: removeActiveAdmin failed", it) }
        setUserOptedOut(true)
        LogUtils.i("DeviceOwner: deactivated by user")
        return true
    }

    val adminComponent: ComponentName by lazy {
        ComponentName(app, BrainGuardDeviceAdminReceiver::class.java)
    }

    fun isDeviceOwner(): Boolean =
        runCatching {
            devicePolicyManager().isDeviceOwnerApp(app.packageName)
        }.getOrDefault(false)

    /**
     * Idempotent: skips when GKD already owns the device and attempts at most once per process.
     */
    suspend fun ensureDeviceOwner(serverInfo: PrivilegeServerInfo) {
        if (isUserOptedOut()) {
            LogUtils.i("DeviceOwner: activation skipped by user opt-out")
            return
        }
        if (isDeviceOwner()) return
        synchronized(activationLock) {
            if (activationAttempted) return
            activationAttempted = true
        }
        val userId = serverInfo.uid / 100000
        LogUtils.i("DeviceOwner: activation started, userId=$userId")
        runCatching { activate(userId) }
            .onSuccess { LogUtils.i("DeviceOwner: activation succeeded, userId=$userId") }
            .onFailure {
                synchronized(activationLock) { activationAttempted = false }
                val cause =
                    (it as? java.lang.reflect.InvocationTargetException)?.targetException
                        ?: it
                lastError =
                    "反射异常：${cause.javaClass.simpleName}: ${cause.message ?: "无消息"}"
                LogUtils.e("DeviceOwner: activation failed, userId=$userId", it)
            }
    }

    /**
     * Reflection first; if the OEM blocks it, run the standard `dpm set-device-owner` command
     * through the already-connected privileged shell. This is the same command Dhizuku/Shizuku
     * users run manually.
     */
    suspend fun ensureDeviceOwnerOrDpm(serverInfo: PrivilegeServerInfo): Result<Unit> {
        if (isDeviceOwner()) return Result.success(Unit)
        lastError = null
        val userId = serverInfo.uid / 100000
        val steps = mutableListOf<String>()
        val dhizukuOwner =
            runCatching {
                    if (Dhizuku.init(app)) Dhizuku.getOwnerComponent() else null
                }
                .getOrNull()
        if (dhizukuOwner != null) {
            if (tryDhizukuTransfer(userId)) return Result.success(Unit)
            steps += "Dhizuku 自动转移失败：${lastError ?: "未知"}"
        }
        val shizuku = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        steps += if (shizuku) "Shizuku: 已运行" else "Shizuku: 未安装或未运行"
        if (shizuku) {
            if (tryShizukuDeviceOwner(userId)) return Result.success(Unit)
            steps += "Shizuku 获取失败：${lastError ?: "未知"}"
        }
        val reflected = withTimeoutOrNull(45_000L) { ensureDeviceOwner(serverInfo) }
        if (isDeviceOwner()) return Result.success(Unit)
        steps +=
            "反射获取：${
                lastError ?: if (reflected == null) "超时（45 秒）" else "未成功"
            }"
        val dpmResult =
            runCatching {
                val previous =
                    runCommand(
                        "settings",
                        "--user",
                        userId.toString(),
                        "get",
                        "secure",
                        "user_setup_complete",
                    )
                val wasSetup = previous?.stdout == "1"
                runCommand(
                    "settings",
                    "--user",
                    userId.toString(),
                    "put",
                    "secure",
                    "user_setup_complete",
                    "0",
                )
                try {
                    val cmdOutput =
                        runCommand(
                            "cmd",
                            "device_policy",
                            "set-device-owner",
                            "--user",
                            userId.toString(),
                            adminComponent.flattenToString(),
                        )
                    var dpmOutput: CommandOutput? = null
                    if (!isDeviceOwner()) {
                        dpmOutput =
                            runCommand(
                                "dpm",
                                "set-device-owner",
                                "--user",
                                userId.toString(),
                                adminComponent.flattenToString(),
                            )
                    }
                    check(isDeviceOwner()) {
                        val cmdDetail = cmdOutput?.stdout?.takeIf { it.isNotBlank() }
                        val dpmDetail = dpmOutput?.stdout?.takeIf { it.isNotBlank() }
                        "cmd device_policy：" + (cmdDetail ?: "无输出") +
                            "；dpm：" + (dpmDetail ?: "无输出")
                    }
                } finally {
                    runCommand(
                        "settings",
                        "--user",
                        userId.toString(),
                        "put",
                        "secure",
                        "user_setup_complete",
                        if (wasSetup) "1" else "0",
                    )
                }
                Unit
            }
        if (isDeviceOwner()) return Result.success(Unit)
        steps += "dpm：${dpmResult.exceptionOrNull()?.message ?: "未成功"}"
        val message = steps.joinToString("\n")
        lastError = message
        LogUtils.e("DeviceOwner: activation failed: $message")
        return Result.failure(IllegalStateException(message))
    }

    /**
     * If Dhizuku currently owns the device, ask it (through its API) to transfer ownership to
     * BrainGuard. This is the only way to take over without opening Dhizuku manually.
     */
    private suspend fun tryDhizukuTransfer(userId: Int): Boolean {
        val owner = runCatching { Dhizuku.getOwnerComponent() }.getOrNull()
        if (owner == null) {
            lastError = "Dhizuku 不是 Device Owner"
            return false
        }
        if (owner.packageName == app.packageName) return isDeviceOwner()
        if (!runCatching { Dhizuku.isPermissionGranted() }.getOrDefault(false)) {
            val granted =
                withTimeoutOrNull(25_000L) { requestDhizukuPermission() } ?: false
            if (!granted) {
                lastError = "Dhizuku 未授权（请在弹出的 Dhizuku 页面点允许）"
                return false
            }
        }
        return try {
            withWrappedDevicePolicyManager(wrapper = { Dhizuku.binderWrapper(it) }) { manager ->
                manager.setActiveAdmin(adminComponent, true, userId)
                manager.transferOwnership(owner, adminComponent, null)
            }
            val ok = isDeviceOwner()
            if (!ok) lastError = "Dhizuku transferOwnership 后系统仍不是 BrainGuard"
            LogUtils.i("DeviceOwner: Dhizuku transfer success=$ok")
            ok
        } catch (t: Throwable) {
            lastError = "Dhizuku 转移异常：${t.rootMessage()}"
            LogUtils.w("DeviceOwner: Dhizuku transfer failed", t)
            false
        }
    }

    private suspend fun requestDhizukuPermission(): Boolean =
        suspendCancellableCoroutine { cont ->
            val listener =
                object : DhizukuRequestPermissionListener() {
                    override fun onRequestPermission(grantResult: Int) {
                        if (cont.isActive) {
                            cont.resume(grantResult == PackageManager.PERMISSION_GRANTED)
                        }
                    }
                }
            Dhizuku.requestPermission(listener)
        }

    /**
     * Dhizuku-style activation: wrap the DevicePolicyManager binder with Shizuku's shell identity.
     * This is the path that works on ROMs where the priv-kit binder wrapper is rejected.
     */
    private suspend fun tryShizukuDeviceOwner(userId: Int): Boolean {
        val granted =
            withTimeoutOrNull(20_000L) { ensureShizukuPermission() }
                ?: false
        if (!granted) {
            lastError = "Shizuku 未授权或授权超时"
            return false
        }
        val binder = runCatching { Shizuku.getBinder() }.getOrNull()
        if (binder == null || !binder.pingBinder()) {
            lastError = "Shizuku binder 不可用"
            return false
        }
        val bypassed = bypassUserSetupComplete(userId)
        return try {
            var success = false
            withWrappedDevicePolicyManager(wrapper = { ShizukuBinderWrapper(it) }) { manager ->
                manager.setActiveAdmin(adminComponent, true, userId)
                success = manager.setDeviceOwner(adminComponent, null, userId)
            }
            val ok = success && isDeviceOwner()
            if (!ok) {
                lastError =
                    "Shizuku setDeviceOwner 返回 $success；系统 DO=${isDeviceOwner()}（可能已有其他 DO 或账号限制）"
            }
            LogUtils.i("DeviceOwner: Shizuku activation success=$ok")
            ok
        } catch (t: Throwable) {
            lastError = "Shizuku 异常：${t.rootMessage()}"
            LogUtils.w("DeviceOwner: Shizuku activation failed", t)
            false
        } finally {
            if (bypassed) restoreUserSetupComplete(userId)
        }
    }

    private suspend fun ensureShizukuPermission(): Boolean {
        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) return false
        if (runCatching { Shizuku.isPreV11() }.getOrDefault(true)) return false
        if (runCatching {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }.getOrDefault(false)
        ) {
            return true
        }
        return suspendCancellableCoroutine { cont ->
            val code = 0x5348
            val listener =
                object : Shizuku.OnRequestPermissionResultListener {
                    override fun onRequestPermissionResult(
                        requestCode: Int,
                        grantResult: Int,
                    ) {
                        if (requestCode != code) return
                        Shizuku.removeRequestPermissionResultListener(this)
                        if (cont.isActive) {
                            cont.resume(grantResult == PackageManager.PERMISSION_GRANTED)
                        }
                    }
                }
            Shizuku.addRequestPermissionResultListener(listener)
            cont.invokeOnCancellation {
                Shizuku.removeRequestPermissionResultListener(listener)
            }
            runCatching { Shizuku.requestPermission(code) }.onFailure {
                Shizuku.removeRequestPermissionResultListener(listener)
                if (cont.isActive) cont.resume(false)
            }
        }
    }

    @SuppressLint("PrivateApi", "NewApi")
    private suspend fun activate(userId: Int) {
        // The account/setup cache usually settles shortly after the server connects.
        delay(1_500L)
        if (isDeviceOwner()) return
        val bypassed = bypassUserSetupComplete(userId)
        try {
            var success = false
            withWrappedDevicePolicyManager { manager ->
                manager.setActiveAdmin(adminComponent, true, userId)
                success = manager.setDeviceOwner(adminComponent, null, userId)
            }
            check(success) { "setDeviceOwner returned false" }
            check(isDeviceOwner()) { "the system does not report GKD as device owner" }
            applyDeviceOwnerHardening()
        } finally {
            if (bypassed) restoreUserSetupComplete(userId)
        }
    }

    /**
     * Android 12+ refuses to set a device owner after setup completes. Temporarily clear the
     * secure setting and refresh the cached value inside DevicePolicyManagerService, then restore.
     */
    @SuppressLint("PrivateApi")
    private suspend fun bypassUserSetupComplete(userId: Int): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val current = runCommand(
            "settings", "--user", userId.toString(), "get", "secure", "user_setup_complete",
        ) ?: return false
        if (current.exitCode != 0 || current.stdout != "1") return false
        val written = runCommand(
            "settings", "--user", userId.toString(), "put", "secure", "user_setup_complete", "0",
        ) ?: return false
        if (written.exitCode != 0) return false
        refreshUserSetupComplete(userId)
        return true
    }

    private suspend fun restoreUserSetupComplete(userId: Int) {
        runCommand(
            "settings", "--user", userId.toString(), "put", "secure", "user_setup_complete", "1",
        )
        refreshUserSetupComplete(userId)
    }

    @SuppressLint("PrivateApi")
    private fun refreshUserSetupComplete(userId: Int) {
        runCatching {
            withWrappedDevicePolicyManager { manager ->
                manager.forceUpdateUserSetupComplete(userId)
            }
        }.onFailure {
            LogUtils.w("DeviceOwner: forceUpdateUserSetupComplete failed", it)
        }
    }

    /**
     * Device-owner-only hardening applied once: block uninstall, make the app exempt from
     * user force-stop/clear-data (API 30+), and pre-grant the notification permission (API 33+).
     */
    private fun applyDeviceOwnerHardening() {
        val manager = devicePolicyManager()
        runCatching {
            manager.setUninstallBlocked(adminComponent, app.packageName, true)
        }.onFailure {
            LogUtils.w("DeviceOwner: setUninstallBlocked failed", it)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                manager.setUserControlDisabledPackages(adminComponent, listOf(app.packageName))
            }.onFailure {
                LogUtils.w("DeviceOwner: setUserControlDisabledPackages failed", it)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                manager.setPermissionGrantState(
                    adminComponent,
                    app.packageName,
                    Manifest.permission.POST_NOTIFICATIONS,
                    DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED,
                )
            }.onFailure {
                LogUtils.w("DeviceOwner: notification permission grant failed", it)
            }
        }
    }

    private fun Throwable.rootMessage(): String {
        val chain = mutableListOf<String>()
        var current: Throwable? = this
        var depth = 0
        while (current != null && depth < 6) {
            chain += "${current.javaClass.simpleName}: ${current.message ?: "无消息"}"
            current =
                (current as? java.lang.reflect.InvocationTargetException)?.targetException
                    ?: current.cause
            depth++
        }
        return chain.joinToString(" <- ")
    }

    private class CommandOutput(val exitCode: Int, val stdout: String)

    private suspend fun runCommand(vararg arguments: String): CommandOutput? =
        runCatching {
            val process = Privilege.startCommand(PrivilegeCommand(arguments.toList()))
            val result = process.awaitResult(30_000)
            CommandOutput(
                exitCode = result.exitCode,
                stdout = String(result.stdout, Charsets.UTF_8).trim(),
            )
        }.onFailure {
            LogUtils.w("DeviceOwner: privileged command failed: ${arguments.joinToString(" ")}", it)
        }.getOrNull()

    @SuppressLint("PrivateApi")
    private fun withWrappedDevicePolicyManager(
        wrapper: (IBinder) -> IBinder = { PrivilegeBinderWrapper.fromBinder(it) },
        action: (DevicePolicyManager) -> Unit,
    ) {
        val manager = devicePolicyManager()
        var field: Field? = null
        var originalService: IInterface? = null
        try {
            field = manager.javaClass.getDeclaredField("mService")
            field.isAccessible = true
            originalService = field.get(manager) as? IInterface
            val binder = originalService?.asBinder()
                ?: error("DevicePolicyManager.mService has no binder")
            field.set(
                manager,
                IDevicePolicyManager.Stub.asInterface(wrapper(binder)),
            )
            action(manager)
        } finally {
            try {
                if (field != null && originalService != null) field.set(manager, originalService)
            } catch (_: Throwable) {
            }
        }
    }

    @SuppressLint("PrivateApi")
    private fun DevicePolicyManager.setActiveAdmin(
        admin: ComponentName,
        refreshing: Boolean,
        userId: Int,
    ) {
        javaClass.getDeclaredMethod(
            "setActiveAdmin",
            ComponentName::class.java,
            Boolean::class.java,
            Int::class.java,
        ).apply { isAccessible = true }.invoke(this, admin, refreshing, userId)
    }

    @SuppressLint("PrivateApi")
    private fun DevicePolicyManager.setDeviceOwner(
        admin: ComponentName,
        ownerName: String?,
        userId: Int,
    ): Boolean {
        val clazz = javaClass
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
                clazz.getDeclaredMethod("setDeviceOwner", ComponentName::class.java, Int::class.java)
                    .apply { isAccessible = true }
                    .invoke(this, admin, userId) as? Boolean ?: false

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ->
                clazz.getDeclaredMethod(
                    "setDeviceOwner",
                    ComponentName::class.java,
                    String::class.java,
                    Int::class.java,
                ).apply { isAccessible = true }
                    .invoke(this, admin, ownerName, userId) as? Boolean ?: false

            else ->
                clazz.getDeclaredMethod(
                    "setDeviceOwner",
                    String::class.java,
                    String::class.java,
                ).apply { isAccessible = true }
                    .invoke(this, admin.packageName, ownerName) as? Boolean ?: false
        }
    }

    @SuppressLint("PrivateApi")
    private fun DevicePolicyManager.forceUpdateUserSetupComplete(userId: Int) {
        val clazz = javaClass
        runCatching {
            clazz.getDeclaredMethod("forceUpdateUserSetupComplete", Int::class.java)
                .apply { isAccessible = true }
                .invoke(this, userId)
        }.onFailure {
            clazz.getDeclaredMethod("forceUpdateUserSetupComplete")
                .apply { isAccessible = true }
                .invoke(this)
        }
    }

    private fun devicePolicyManager(): DevicePolicyManager =
        app.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
}
