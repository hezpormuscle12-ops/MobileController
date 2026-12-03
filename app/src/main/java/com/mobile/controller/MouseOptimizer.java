package com.mobile.controller;

public class MouseOptimizer {

    // EMA smoothing
    private float smoothedX, smoothedY;
    private float lastY = 0;
    private long lastFireTime = 0;
    public volatile float alpha = 0.35f;
    public volatile boolean enableAimAssist = true;
    public volatile float deadZone = 80f;   // px quanh tâm, càng lớn hút càng mạnh
    public volatile float pullStrength = 0.6f; // 0..1, lực hút tâm

    public float[] smooth(float rawX, float rawY) {
        smoothedX = alpha * rawX + (1 - alpha) * smoothedX;
        smoothedY = alpha * rawY + (1 - alpha) * smoothedY;
        return new float[]{smoothedX, smoothedY};
    }

    /**
     * Tính vector hút tâm.
     * Trả về {dx, dy} — độ lệch cần inject vào FF để hồng tâm hút về giữa.
     */
    public float[] aimPullVector(float currentX, float currentY, int cx, int cy) {
        if (!enableAimAssist) return new float[]{0f, 0f};
        float dx = cx - currentX;
        float dy = cy - currentY;
        float d = (float) Math.hypot(dx, dy);
        if (d < deadZone && d > 4f) {
            // hút vừa phải, tỉ lệ nghịch với khoảng cách (gần tâm → yếu, xa → mạnh)
            float strength = pullStrength * (1f - d / deadZone);
            return new float[]{dx * strength, dy * strength};
        }
        return new float[]{0f, 0f};
    }

    public float stabilizeFire(float y) {
        long now = System.currentTimeMillis();
        if (now - lastFireTime < 120) return lastY;
        lastFireTime = now;
        return lastY = y;
    }
}
