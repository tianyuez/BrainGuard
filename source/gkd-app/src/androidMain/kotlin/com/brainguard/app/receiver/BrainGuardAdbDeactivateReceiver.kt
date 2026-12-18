package com.brainguard.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import li.gkd.app.logging.LogUtils
import li.gkd.app.priv.DeviceOwner

/**
 * ADB-only Device Owner removal:
 *
 * adb shell am broadcast -a com.brainguard.app.action.DEACTIVATE_DO \
 *   -n com.brainguard.app/com.brainguard.app.receiver.BrainGuardAdbDeactivateReceiver
 *
 * The receiver is protected by android.permission.DUMP, which the shell UID holds.
 */
class BrainGuardAdbDeactivateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_DEACTIVATE_DO) return
        val deactivated = DeviceOwner.deactivate()
        LogUtils.i("BrainGuardAdbDeactivateReceiver: deactivated=$deactivated")
        setResultCode(if (deactivated) 1 else 0)
    }

    companion object {
        const val ACTION_DEACTIVATE_DO = "com.brainguard.app.action.DEACTIVATE_DO"
    }
}
