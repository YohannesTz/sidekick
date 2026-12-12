package io.github.n3p_tun3.sidekick

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Quick Settings tile: one tap turns developer options off or back on. */
class DevTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refresh()
    }

    override fun onClick() {
        super.onClick()
        if (!Guard.hasPermission(this)) return
        Guard.toggle(this)
        if (!Guard.isHidden(this)) WatchService.stop(this)
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        val on = Guard.devOptionsOn(this)
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (android.os.Build.VERSION.SDK_INT >= 29) tile.subtitle = if (on) "On" else "Off"
        tile.updateTile()
    }
}
