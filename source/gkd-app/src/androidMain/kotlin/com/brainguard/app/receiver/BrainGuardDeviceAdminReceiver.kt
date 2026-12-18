package com.brainguard.app.receiver

import android.app.admin.DeviceAdminReceiver

/**
 * Minimal device-admin receiver used only as the Device Owner component.
 *
 * All privileged operations are performed through the privileged server binder in
 * [li.gkd.app.priv.DeviceOwner]; the receiver itself has no callbacks to handle.
 */
class BrainGuardDeviceAdminReceiver : DeviceAdminReceiver()
