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
    private TextView tvStatus;
    private Switch swAim;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xAA000000);
        root.setPadding(24, 24, 24, 24);

        tvStatus = new TextView(this);
        tvStatus.setTextColor(0xFF00FF88);
        tvStatus.setTextSize(14);
        tvStatus.setText("🟢 Chờ Aim Assist...");

        TextView tvSmooth = new TextView(this);
        tvSmooth.setTextColor(0xFFFFFFFF);
        tvSmooth.setText("Độ mượt: 35%");

        SeekBar sb = new SeekBar(this);
        sb.setMax(100);
        sb.setProgress(35);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                tvSmooth.setText("Độ mượt: " + p + "%");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        swAim = new Switch(this);
        swAim.setText("🎯 Bẻ Tâm (Aim Lock)");
        swAim.setTextColor(0xFFFFFFFF);
        swAim.setChecked(true);
        swAim.setOnCheckedChangeListener((b, checked) -> {
            if (AimAssistService.instance != null) {
                AimAssistService.instance.aimLockOn = checked;
                tvStatus.setText(checked ? "🟢 Aim Lock: ON" : "🔴 Aim Lock: OFF");
            } else {
                tvStatus.setText("⚠ Bật Accessibility trước!");
            }
        });

        Button btnTest = new Button(this);
        btnTest.setText("Test (1 lần hút)");
        btnTest.setOnClickListener(v -> {
            if (AimAssistService.instance != null) {
                AimAssistService.instance.pull(
                        AimAssistService.CX - 200,
                        AimAssistService.CY,
                        0.4f);
                Toast.makeText(this, "Đã inject!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Aim Assist chưa chạy", Toast.LENGTH_SHORT).show();
            }
        });

        Button btnClose = new Button(this);
        btnClose.setText("Đóng overlay");
        btnClose.setOnClickListener(v -> stopSelf());

        root.addView(tvStatus);
        root.addView(tvSmooth);
        root.addView(sb);
        root.addView(swAim);
        root.addView(btnTest);
        root.addView(btnClose);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= 26
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 20;
        lp.y = 200;

        wm.addView(root, lp);
        overlay = root;

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("mc", "MC",
                    NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }

        // Cập nhật status mỗi 500ms
        Handler h = new Handler();
        h.postDelayed(new Runnable() {
            public void run() {
                if (AimAssistService.instance != null) {
                    tvStatus.setText("🟢 Aim Assist sẵn sàng ("
                            + AimAssistService.CX + "x" + AimAssistService.CY + ")");
                } else {
                    tvStatus.setText("⚠ Chưa bật Accessibility!");
                }
                h.postDelayed(this, 1000);
            }
        }, 1000);

        Notification nb = new Notification.Builder(this, "mc")
                .setContentTitle("Mobile Controller")
                .setContentText("Aim Assist đang chạy")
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
