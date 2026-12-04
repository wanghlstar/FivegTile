package moe.xzr.fivegtile.service

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.xzr.fivegtile.IFivegController
import moe.xzr.fivegtile.repository.BackendSettings
import moe.xzr.fivegtile.repository.ControllerRepository
import moe.xzr.fivegtile.util.TelephonyUtils

class FivegTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        refreshState()
    }

    override fun onClick() {
        super.onClick()
        scope.launch {
            val controller = ControllerRepository.acquire(
                this@FivegTileService,
                false,
                BackendSettings.get(this@FivegTileService),
            )
            if (controller == null) {
                markUnavailable()
                return@launch
            }
            val subId = TelephonyUtils.resolveSubId(this@FivegTileService)
            if (subId < 0) {
                markUnavailable()
                return@launch
            }
            val enabled = withContext(Dispatchers.IO) {
                controller.getFivegEnabled(subId)
            }
            withContext(Dispatchers.IO) {
                controller.setFivegEnabled(subId, !enabled)
            }
            updateTileState(controller, subId)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun refreshState() {
        scope.launch {
            val controller = ControllerRepository.acquire(
                this@FivegTileService,
                false,
                BackendSettings.get(this@FivegTileService),
            )
            if (controller == null) {
                markUnavailable()
                return@launch
            }
            val subId = TelephonyUtils.resolveSubId(this@FivegTileService)
            if (subId < 0) {
                markUnavailable()
                return@launch
            }
            updateTileState(controller, subId)
        }
    }

    private suspend fun updateTileState(controller: IFivegController, subId: Int) {
        val tile = qsTile ?: return
        val state = if (!withContext(Dispatchers.IO) { controller.compatibilityCheck(subId) }) {
            Tile.STATE_UNAVAILABLE
        } else if (withContext(Dispatchers.IO) { controller.getFivegEnabled(subId) }) {
            Tile.STATE_ACTIVE
        } else {
            Tile.STATE_INACTIVE
        }
        tile.state = state
        tile.updateTile()
    }

    private fun markUnavailable() {
        val tile = qsTile ?: return
        tile.state = Tile.STATE_UNAVAILABLE
        tile.updateTile()
    }
}
