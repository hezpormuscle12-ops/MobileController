package com.mobile.controller;

public class MouseOptimizer {

    private float smoothedX, smoothedY;
    private float lastY = 0;
    private long lastFireTime = 0;
    public float alpha = 0.35f;

    public float[] smooth(float rawX, float rawY) {
        smoothedX = alpha * rawX + (1 - alpha) * smoothedX;
        smoothedY = alpha * rawY + (1 - alpha) * smoothedY;
        return new float[]{smoothedX, smoothedY};
    }

    public float[] snapToCenter(float x, float y, int cx, int cy, float dead) {
        float dx = x - cx, dy = y - cy;
        float d = (float) Math.hypot(dx, dy);
        if (d < dead) { x -= dx * 0.15f; y -= dy * 0.15f; }
        return new float[]{x, y};
    }

    public float stabilizeFire(float y) {
        long now = System.currentTimeMillis();
        if (now - lastFireTime < 120) return lastY;
        lastFireTime = now;
        return lastY = y;
    }
}
