package li.gkd.app.priv

import li.gkd.app.app
import li.gkd.app.logging.LogUtils
import li.gkd.app.permission.PermissionStates
import priv.kit.core.Privilege
import priv.kit.core.command.PrivilegeCommand

/**
 * One-shot, user-free keep-alive setup executed through the privileged server.
 *
 * The commands only touch this app: they whitelist it from Doze, pin it to the active standby
 * bucket, allow background execution, and pre-grant the overlay app-op used by GKD's 1px
 * keep-alive window. Failures are logged and ignored so unsupported ROM commands never block
 * the rest of the startup path.
 */
object KeepAlivePolicy {
    private val lock = Any()
    private var applied = false

    suspend fun apply() {
        synchronized(lock) {
            if (applied) return
            applied = true
        }
        val packageName = app.packageName
        val commands =
            listOf(
                arrayOf("/system/bin/cmd", "deviceidle", "whitelist", "+$packageName"),
                arrayOf("/system/bin/am", "set-standby-bucket", packageName, "active"),
                arrayOf(
                    "/system/bin/cmd",
                    "appops",
                    "set",
                    packageName,
                    "RUN_ANY_IN_BACKGROUND",
                    "allow",
                ),
                arrayOf(
                    "/system/bin/cmd",
                    "appops",
                    "set",
                    packageName,
                    "SYSTEM_ALERT_WINDOW",
                    "allow",
                ),
            )
        commands.forEach { command ->
            val result = runCommand(command)
            LogUtils.i("KeepAlivePolicy: ${command.joinToString(" ")} -> ${result ?: "failed"}")
        }
        // The overlay/Doze permission snapshots may have been read before the commands finished.
        PermissionStates.refreshAll()
    }

    private suspend fun runCommand(arguments: Array<String>): Int? =
        runCatching {
            Privilege.startCommand(PrivilegeCommand(arguments.toList()))
                .awaitResult()
                .exitCode
        }.onFailure {
            LogUtils.w("KeepAlivePolicy: command failed: ${arguments.joinToString(" ")}", it)
        }.getOrNull()
}
