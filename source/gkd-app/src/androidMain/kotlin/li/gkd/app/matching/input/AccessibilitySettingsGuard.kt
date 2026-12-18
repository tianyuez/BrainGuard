package li.gkd.app.matching.input

import android.accessibilityservice.AccessibilityService
import kotlinx.coroutines.Dispatchers
import li.gkd.app.appScope
import li.gkd.app.logging.LogUtils
import li.gkd.app.service.AccessibilityLock
import li.gkd.app.service.A11yService
import li.gkd.app.util.launchLogged

/**
 * DO-only guard: closes the system Accessibility settings page so there is no visible entry to
 * toggle BrainGuard off. Quick-settings / shortcut toggles are handled by
 * [li.gkd.app.service.BlockingHealthMonitor], which restores the secure setting.
 *
 * This is intentionally active only while BrainGuard is the Device Owner. Simple mode does not
 * block Settings, and after ADB deactivation the page becomes available again.
 */
object AccessibilitySettingsGuard {
    private const val MIN_INTERVAL_MILLIS = 1_500L

    @Volatile private var lastActionAt = 0L

    fun check(appId: String, activityId: String?) {
        if (activityId.isNullOrBlank()) return
        val lowerActivity = activityId.lowercase()
        if ("accessibility" !in lowerActivity) return
        if ("settings" !in appId.lowercase() && "settings" !in lowerActivity) return
        if (!AccessibilityLock.canEnforce()) return
        val now = System.currentTimeMillis()
        if (now - lastActionAt < MIN_INTERVAL_MILLIS) return
        lastActionAt = now
        LogUtils.i(
            "AccessibilitySettingsGuard: closing accessibility settings page $appId/$activityId",
        )
        appScope.launchLogged(Dispatchers.Main) {
            A11yService.instance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
        }
    }
}
