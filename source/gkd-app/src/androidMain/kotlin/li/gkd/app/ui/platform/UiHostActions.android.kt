package li.gkd.app.ui.platform

import kotlinx.coroutines.Dispatchers
import li.gkd.app.platform.service.ServiceController
import li.gkd.app.priv.DeviceOwner
import li.gkd.app.ui.androidState
import li.gkd.app.ui.share.launchUi
import li.gkd.app.util.launchLogged
import priv.kit.core.Privilege

actual fun UiHost.setStatusServiceEnabled(enabled: Boolean) {
    if (enabled) mainVm.scope.launchUi { mainVm.androidState.enableStatusService() }
    else ServiceController.setStatusEnabled(false)
}

actual fun UiHost.deactivateDeviceOwner(): Boolean = DeviceOwner.deactivate()

actual fun UiHost.reactivateDeviceOwner(): Boolean {
    val serverInfo = Privilege.serverState.value ?: return false
    DeviceOwner.clearUserOptOut()
    mainVm.scope.launchLogged(Dispatchers.IO) {
        DeviceOwner.ensureDeviceOwner(serverInfo)
    }
    return true
}
