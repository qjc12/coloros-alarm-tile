package io.jieh.alarmtile;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.provider.AlarmClock;
import android.widget.Toast;

final class ClockRoute {
    private static final String[] OEM_CLOCKS = {"com.coloros.alarmclock", "com.oplus.alarmclock"};
    private ClockRoute() {}

    static void openList(Activity context) {
        for (String pkg : OEM_CLOCKS) {
            if (tryOpen(context, new Intent(AlarmClock.ACTION_SHOW_ALARMS).setPackage(pkg))) return;
        }
        for (String pkg : OEM_CLOCKS) {
            if (tryOpen(context, context.getPackageManager().getLaunchIntentForPackage(pkg))) return;
        }
        if (tryOpen(context, new Intent(AlarmClock.ACTION_SHOW_ALARMS))) return;
        Toast.makeText(context, "找不到可打开的闹钟列表", Toast.LENGTH_LONG).show();
    }

    private static boolean tryOpen(Activity activity, Intent intent) {
        if (intent == null) return false;
        try {
            activity.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            return false;
        }
    }
}
