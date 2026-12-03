package com.mobile.controller;

import android.app.*;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {

    private WindowManager wm;
    private View overlay;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0x88000000);
        root.setPadding(20, 20, 20, 20);

        TextView tv = new TextView(this);
        tv.setTextColor(0xFFFFFFFF);
        tv.setText("Độ mượt: 35%");

        SeekBar sb = new SeekBar(this);
        sb.setMax(100); sb.setProgress(35);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                tv.setText("Độ mượt: " + p + "%");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        Switch sw = new Switch(this);
        sw.setText("Aim Assist");
        sw.setTextColor(0xFFFFFFFF);
        sw.setOnCheckedChangeListener((b, c) -> {
            ShizukuBridge.optimizeMouse(c ? 1200 : 800);
        });

        root.addView(tv);
        root.addView(sb);
        root.addView(sw);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 50; lp.y = 200;

        wm.addView(root, lp);
        overlay = root;

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("mc", "MC",
                    NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
        Notification nb = new Notification.Builder(this, "mc")
                .setContentTitle("Mobile Controller")
                .setContentText("Đang tối ưu chuột & aim")
                .setSmallIcon(android.R.drawable.ic_menu_manage)
                .build();
        startForeground(1, nb);
    }

    @Override
    public void onDestroy() {
        if (overlay != null) wm.removeView(overlay);
        super.onDestroy();
    }
}
