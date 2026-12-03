package com.mobile.controller;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;

public class AimAssistService extends AccessibilityService {

    public static AimAssistService instance;

    @Override
    public void onServiceConnected() {
        instance = this;
    }

    public void microPull(float fromX, float fromY, int cx, int cy) {
        float dx = (cx - fromX) * 0.02f;
        float dy = (cy - fromY) * 0.02f;
        Path p = new Path();
        p.moveTo(fromX, fromY);
        p.lineTo(fromX + dx, fromY + dy);
        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, 8))
                .build();
        dispatchGesture(g, null, null);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
}
