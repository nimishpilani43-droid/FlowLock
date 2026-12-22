package com.flowlock.coloros.tile

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.flowlock.coloros.FlowLockApp
import com.flowlock.coloros.core.SettingTable
import com.flowlock.coloros.core.TweakWriteResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Quick Settings tile toggling ColorOS animation speed between Living Flow 0.5x and Stock 1.0x.
 */
class AnimationSpeedTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        syncTile()
    }

    override fun onClick() {
        super.onClick()
        val app = application as? FlowLockApp ?: return
        val cur = app.settingsEngine.readRaw(SettingTable.GLOBAL, "animator_duration_scale")
            ?.toFloatOrNull() ?: 1.0f
        val target = if (cur <= 0.6f) "1.0" else "0.5"
        scope.launch {
            val r1 = app.settingsEngine.writeRaw(SettingTable.GLOBAL, "window_animation_scale", target)
            app.settingsEngine.writeRaw(SettingTable.GLOBAL, "transition_animation_scale", target)
            app.settingsEngine.writeRaw(SettingTable.GLOBAL, "animator_duration_scale", target)
            if (r1 is TweakWriteResult.Success) {
                syncTile()
            } else {
                qsTile?.let { tile ->
                    tile.subtitle = "Needs ADB"
                    tile.updateTile()
                }
            }
        }
    }

    private fun syncTile() {
        val app = application as? FlowLockApp ?: return
        val cur = app.settingsEngine.readRaw(SettingTable.GLOBAL, "animator_duration_scale")
            ?.toFloatOrNull() ?: 1.0f
        val fast = cur <= 0.6f
        qsTile?.let { tile ->
            tile.state = if (fast) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            tile.label = "Flow Speed"
            tile.subtitle = if (fast) "${cur}x Fast" else "${cur}x Stock"
            tile.updateTile()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}

/**
 * Quick Settings tile toggling minimum refresh rate between Locked 120Hz and Adaptive (1Hz).
 */
class RefreshRateTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        syncTile()
    }

    override fun onClick() {
        super.onClick()
        val app = application as? FlowLockApp ?: return
        val curMin = app.settingsEngine.readRaw(SettingTable.SYSTEM, "min_refresh_rate")
            ?.toFloatOrNull() ?: 60f
        val locking = curMin < 100f
        val targetMin = if (locking) "120.0" else "1.0"
        val targetPeak = "120.0"
        scope.launch {
            val res = app.settingsEngine.writeRaw(SettingTable.SYSTEM, "peak_refresh_rate", targetPeak)
            app.settingsEngine.writeRaw(SettingTable.SYSTEM, "min_refresh_rate", targetMin)
            if (res is TweakWriteResult.Success) {
                syncTile()
            } else {
                qsTile?.let { tile ->
                    tile.subtitle = "Needs Perm"
                    tile.updateTile()
                }
            }
        }
    }

    private fun syncTile() {
        val app = application as? FlowLockApp ?: return
        val curMin = app.settingsEngine.readRaw(SettingTable.SYSTEM, "min_refresh_rate")
            ?.toFloatOrNull() ?: 60f
        val locked = curMin >= 100f
        qsTile?.let { tile ->
            tile.state = if (locked) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            tile.label = "Peak Hz"
            tile.subtitle = if (locked) "120Hz Lock" else "Adaptive"
            tile.updateTile()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
