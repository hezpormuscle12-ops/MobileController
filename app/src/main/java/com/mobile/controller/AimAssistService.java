package com.mobile.controller;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class AimAssistService extends AccessibilityService {

    public static AimAssistService instance;
    public static int CX = 540, CY = 1170;   // sẽ tự cập nhật

    private volatile boolean running = false;
    private Thread loopThread;
    public volatile boolean aimLockOn = true;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;

        // Lấy tâm màn hình thật
        DisplayMetrics m = new DisplayMetrics();
        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= 30 && wm != null) {
            wm.getCurrentWindowMetrics();
            CX = wm.getCurrentWindowMetrics().getBounds().width() / 2;
            CY = wm.getCurrentWindowMetrics().getBounds().height() / 2;
        } else {
            wm.getDefaultDisplay().getRealMetrics(m);
            CX = m.widthPixels / 2;
            CY = m.heightPixels / 2;
        }
        startLoop();
    }

    /** 🎯 VÒNG LẶP INJECT 60fps — đây là phần tạo "bẻ tâm" thật */
    public void startLoop() {
        if (running) return;
        running = true;
        loopThread = new Thread(() -> {
            while (running) {
                try {
                    if (aimLockOn) injectPullStep();
                    Thread.sleep(16); // ~60fps
                } catch (InterruptedException e) {
                    break;
                } catch (Exception ignored) {}
            }
        });
        loopThread.start();
    }

    public void stopLoop() {
        running = false;
        if (loopThread != null) loopThread.interrupt();
        loopThread = null;
    }

    /**
     * Bơm 1 gesture vuốt cực ngắn đúng về tâm.
     * FF sẽ nhận như người chơi "vuốt nhẹ" → hồng tâm tự hút về giữa.
     */
    private void injectPullStep() {
        // Điểm xuất phát gần tâm màn hình: hơi lệch để FF nhận là "cử động"
        float startX = CX + (float) ((Math.random() - 0.5) * 4); // jitter ±2px
        float startY = CY + (float) ((Math.random() - 0.5) * 4);
        float endX = CX;
        float endY = CY;

        Path p = new Path();
        p.moveTo(startX, startY);
        p.lineTo(endX, endY);

        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, 10))
                .build();

        if (Build.VERSION.SDK_INT >= 24) {
            dispatchGesture(g, null, null);
        }
    }

    /** Kéo nhẹ khi kéo tâm thực sự (do overlay gọi) */
    public void pull(float fromX, float fromY, float strength) {
        if (!running) startLoop();
        float dx = (CX - fromX) * strength;
        float dy = (CY - fromY) * strength;
        Path p = new Path();
        p.moveTo(fromX, fromY);
        p.lineTo(fromX + dx, fromY + dy);
        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, 8))
                .build();
        dispatchGesture(g, null, null);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}

    @Override
    public void onInterrupt() { stopLoop(); }

    @Override
    public void onDestroy() { stopLoop(); super.onDestroy(); }
}
