package com.mobile.controller;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ShizukuBridge {

    /** Chạy lệnh shell trực tiếp (không cần Shizuku cũng chạy, nhưng quyền hạn chế) */
    public static String exec(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"sh", "-c", cmd});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = r.readLine()) != null) sb.append(l).append("\n");
            return sb.toString();
        } catch (Exception e) {
            return "ERR: " + e.getMessage();
        }
    }

    /** Tối ưu chuột */
    public static void optimizeMouse(int speed) {
        exec("settings put system pointer_speed " + speed);
        exec("settings put secure long_press_timeout 300");
        exec("settings put secure tap_duration_threshold 0.0");
    }

    /** Bẻ tâm nhẹ (dùng shell input) */
    public static void aimSnap(int cx, int cy) {
        exec("input tap " + cx + " " + cy);
    }
}
