package io.github.n3p_tun3.sidekick;

import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class DevTileService extends TileService {
    @Override
    public void onStartListening() {
        super.onStartListening();
        refresh();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!Guard.hasPermission(this)) return;
        Guard.toggle(this);
        refresh();
    }

    private void refresh() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean on = Guard.devOptionsOn(this);
        tile.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        if (Build.VERSION.SDK_INT >= 29) tile.setSubtitle(getString(on ? R.string.on : R.string.off));
        tile.updateTile();
    }
}
