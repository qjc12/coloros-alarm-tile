package io.jieh.alarmtile;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class AlarmTileService extends TileService {
    private boolean receiving;
    private final BroadcastReceiver alarmsChanged = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED.equals(intent.getAction()))
                refreshTile();
        }
    };

    @Override public void onStartListening() {
        super.onStartListening();
        if (!receiving) {
            IntentFilter filter = new IntentFilter(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED);
            if (Build.VERSION.SDK_INT >= 33)
                registerReceiver(alarmsChanged, filter, Context.RECEIVER_NOT_EXPORTED);
            else
                registerReceiver(alarmsChanged, filter);
            receiving = true;
        }
        refreshTile();
    }

    @Override public void onStopListening() {
        stopReceiver();
        super.onStopListening();
    }

    @Override public void onDestroy() {
        stopReceiver();
        super.onDestroy();
    }

    private void stopReceiver() {
        if (!receiving) return;
        receiving = false;
        unregisterReceiver(alarmsChanged);
    }

    private void refreshTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        AlarmManager manager = getSystemService(AlarmManager.class);
        AlarmManager.AlarmClockInfo next = manager == null ? null : manager.getNextAlarmClock();
        boolean armed = AlarmState.hasUpcoming(next == null ? null : next.getTriggerTime(),
                System.currentTimeMillis());
        tile.setLabel("闹钟");
        tile.setState(armed ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setContentDescription(armed ? "闹钟，已启用，打开列表" : "闹钟，未启用，打开列表");
        tile.updateTile();
    }

    @Override public void onClick() {
        super.onClick();
        if (isLocked()) unlockAndRun(this::open);
        else open();
    }

    private void open() {
        Intent intent = new Intent(this, LaunchAlarmActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent launch = PendingIntent.getActivity(this, 1, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(launch);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
