package li.gkd.app.service

import android.content.Context
import li.gkd.app.app
import li.gkd.app.permission.PermissionStates

/**
 * Persistent "keep accessibility on" lock.
 *
 * The flag is set the first time the accessibility service successfully connects. Enforcement
 * additionally requires WRITE_SECURE_SETTINGS, which the one-time privileged server grants. Without
 * that permission a normal app cannot re-enable its own accessibility service; the UI then shows
 * "已启用" instead of "已锁定".
 */
object AccessibilityLock {
    private const val PREFS = "a11y_lock"
    private const val KEY_LOCKED = "locked"

    fun isLocked(): Boolean =
        runCatching {
                app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY_LOCKED, false)
            }
            .getOrDefault(false)

    fun setLocked(value: Boolean) {
        runCatching {
            app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_LOCKED, value)
                .apply()
        }
    }

    fun canEnforce(): Boolean = isLocked() && PermissionStates.writeSecureSettings.value
}
