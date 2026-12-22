package io.jieh.alarmtile;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(24);
        layout.setPadding(pad, pad + dp(16), pad, pad);
        scroll.addView(layout);
        TextView title = new TextView(this);
        title.setText("闹钟磁贴");
        title.setTextSize(26);
        layout.addView(title);
        TextView hint = new TextView(this);
        hint.setTextSize(16);
        hint.setPadding(0, dp(14), 0, dp(20));
        hint.setText("把「闹钟」加到控制中心。点击直接打开系统闹钟列表。有下一次已启用的闹钟时，磁贴会点亮。若不弹添加确认，请下拉控制中心，点「编辑」，从可用磁贴中拖入「闹钟」。");
        layout.addView(hint);
        Button add = new Button(this);
        add.setText("添加到控制中心");
        add.setOnClickListener(v -> requestTile());
        layout.addView(add);
        if (Build.VERSION.SDK_INT < 33) add.setVisibility(View.GONE);
        Button list = new Button(this);
        list.setText("打开闹钟列表");
        list.setOnClickListener(v -> ClockRoute.openList(this));
        layout.addView(list);
        setContentView(scroll);
    }

    private void requestTile() {
        if (Build.VERSION.SDK_INT < 33) return;
        StatusBarManager bar = getSystemService(StatusBarManager.class);
        if (bar == null) { showManual(); return; }
        try {
            bar.requestAddTileService(new ComponentName(this, AlarmTileService.class), "闹钟",
                    Icon.createWithResource(this, R.drawable.ic_alarm), getMainExecutor(), result -> {
                        if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED)
                            message("已添加，打开控制中心试试");
                        else if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED)
                            message("闹钟磁贴已在控制中心");
                        else
                            showManual();
                    });
        } catch (RuntimeException systemUnavailable) {
            showManual();
        }
    }

    private void showManual() { message("请在控制中心 → 编辑 → 可用磁贴里手动添加"); }
    private void message(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
