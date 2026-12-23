package com.flux.calc;

import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings tile that opens the compact floating mini-calculator over any app. */
public class QuickCalcTile extends TileService {
  @Override
  public void onStartListening() {
    super.onStartListening();
    Tile t = getQsTile();
    if (t != null) {
      t.setState(Tile.STATE_INACTIVE);
      t.setLabel("Flux Calc");
      t.updateTile();
    }
  }

  @Override
  public void onClick() {
    super.onClick();
    Intent i = new Intent(this, QuickCalcActivity.class);
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    if (Build.VERSION.SDK_INT >= 34) {
      android.app.PendingIntent pi =
          android.app.PendingIntent.getActivity(
              this,
              0,
              i,
              android.app.PendingIntent.FLAG_UPDATE_CURRENT
                  | android.app.PendingIntent.FLAG_IMMUTABLE);
      startActivityAndCollapse(pi);
    } else {
      startActivityAndCollapse(i);
    }
  }
}
