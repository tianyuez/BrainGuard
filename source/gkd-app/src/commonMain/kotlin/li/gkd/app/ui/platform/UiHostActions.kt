package li.gkd.app.ui.platform

expect fun UiHost.setStatusServiceEnabled(enabled: Boolean)

/** Removes GKD's Device Owner role and persists the user opt-out. */
expect fun UiHost.deactivateDeviceOwner(): Boolean

/** Clears the opt-out and starts a new Device Owner acquisition with the connected server. */
expect fun UiHost.reactivateDeviceOwner(): Boolean
