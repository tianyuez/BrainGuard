package li.gkd.app.service

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import li.gkd.app.app
import li.gkd.app.appScope
import li.gkd.app.logging.LogUtils
import li.gkd.app.permission.PermissionStates
import li.gkd.app.priv.uiAutomationFlow
import li.gkd.app.settings.SettingsRepository
import li.gkd.app.util.launchLogged

/**
 * Keeps blocking alive.
 *
 * In Device Owner mode the accessibility switch is guarded: if the user turns it off, the secure
 * settings are restored immediately (ContentObserver) and again on the periodic check. This is the
 * closest Android allows to "cannot turn off accessibility" without hiding the Settings app.
 *
 * Simple mode deliberately does not lock accessibility.
 */
object BlockingHealthMonitor {
    private const val CHECK_INTERVAL_MILLIS = 30_000L
    private const val RECOVERY_COOLDOWN_MILLIS = 120_000L

    private val guardLock = Any()
    private var restoring = false
    private var observerRegistered = false

    fun initialize() {
        registerAccessibilityObserver()
        appScope.launchLogged(Dispatchers.IO) {
            var lastRecovery = 0L
            while (true) {
                delay(CHECK_INTERVAL_MILLIS)
                enforceAccessibilityLock()
                val settings = SettingsRepository.settings.value
                if (!settings.enableAutomator || !settings.useA11y) continue
                if (A11yService.isRunning.value || uiAutomationFlow.value != null) continue
                val enabled =
                    runCatching {
                            app.getSecureA11yServices().any { it.packageName == app.packageName }
                        }
                        .getOrDefault(false)
                if (!enabled) continue
                val now = System.currentTimeMillis()
                if (now - lastRecovery < RECOVERY_COOLDOWN_MILLIS) continue
                lastRecovery = now
                LogUtils.i(
                    "BlockingHealthMonitor: accessibility enabled but not running; restarting",
                )
                fixRestartAutomatorService()
            }
        }
    }

    private fun registerAccessibilityObserver() {
        synchronized(guardLock) {
            if (observerRegistered) return
            observerRegistered = true
        }
        val observer =
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    appScope.launchLogged(Dispatchers.IO) { enforceAccessibilityLock() }
                }
            }
        runCatching {
            app.contentResolver.registerContentObserver(
                Settings.Secure.getUriFor(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
                false,
                observer,
            )
            app.contentResolver.registerContentObserver(
                Settings.Secure.getUriFor(Settings.Secure.ACCESSIBILITY_ENABLED),
                false,
                observer,
            )
            LogUtils.i("BlockingHealthMonitor: accessibility observer registered")
        }.onFailure {
            LogUtils.w("BlockingHealthMonitor: register accessibility observer failed", it)
        }
    }

    private fun enforceAccessibilityLock() {
        val settings = SettingsRepository.settings.value
        if (!settings.enableAutomator || !settings.useA11y) return
        if (!AccessibilityLock.isLocked()) return
        if (!PermissionStates.writeSecureSettings.updateAndGet()) return
        val component = A11yService.preferredComponent
        val previousComponent =
            if (component == A11yService.standardComponent) A11yService.privilegedComponent
            else A11yService.standardComponent
        val services = runCatching { app.getSecureA11yServices() }.getOrNull() ?: return
        val enabledFlag =
            runCatching {
                    Settings.Secure.getInt(
                        app.contentResolver,
                        Settings.Secure.ACCESSIBILITY_ENABLED,
                        0,
                    ) == 1
                }
                .getOrDefault(false)
        if (enabledFlag && component in services) return
        synchronized(guardLock) {
            if (restoring) return
            restoring = true
        }
        try {
            LogUtils.i("BlockingHealthMonitor: DO active, restoring accessibility")
            app.putSecureInt(Settings.Secure.ACCESSIBILITY_ENABLED, 1)
            app.putSecureA11yServices(services - previousComponent + component)
        } catch (e: Exception) {
            LogUtils.w("BlockingHealthMonitor: restore accessibility failed", e)
        } finally {
            synchronized(guardLock) { restoring = false }
        }
    }
}
