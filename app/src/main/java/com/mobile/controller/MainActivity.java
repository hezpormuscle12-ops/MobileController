package com.mobile.controller;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 80, 40, 40);

        TextView title = new TextView(this);
        title.setText("🎮 Mobile Controller");
        title.setTextSize(24);

        Button btnOverlay = new Button(this);
        btnOverlay.setText("1. Cấp quyền Overlay");
        btnOverlay.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });

        Button btnStart = new Button(this);
        btnStart.setText("2. Bắt đầu tối ưu");
        btnStart.setOnClickListener(v -> {
            ShizukuBridge.optimizeMouse(1000);
            Intent svc = new Intent(this, OverlayService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc);
            else startService(svc);
            Toast.makeText(this, "Đã bật tối ưu chuột!", Toast.LENGTH_SHORT).show();
        });

        Button btnStop = new Button(this);
        btnStop.setText("3. Dừng");
        btnStop.setOnClickListener(v -> {
            stopService(new Intent(this, OverlayService.class));
            Toast.makeText(this, "Đã dừng!", Toast.LENGTH_SHORT).show();
        });

        root.addView(title);
        root.addView(btnOverlay);
        root.addView(btnStart);
        root.addView(btnStop);
        setContentView(root);
    }
}
