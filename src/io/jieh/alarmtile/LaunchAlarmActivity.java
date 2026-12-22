package io.jieh.alarmtile;

import android.app.Activity;
import android.os.Bundle;

public final class LaunchAlarmActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state == null) ClockRoute.openList(this);
        finish();
    }
}
