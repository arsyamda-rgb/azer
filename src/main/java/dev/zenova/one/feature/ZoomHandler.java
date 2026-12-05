package dev.zenova.one.feature;

import dev.zenova.one.config.ZenovaConfig;

/** Smooth zoom: exponential approach to target FOV multiplier, frame-rate independent. */
public final class ZoomHandler {
    private static float current = 1f;
    private static long lastNanos = System.nanoTime();

    /** Called once per FOV query (once per rendered frame). */
    public static float multiplier() {
        ZenovaConfig cfg = ZenovaConfig.get();
        long now = System.nanoTime();
        float dt = Math.min((now - lastNanos) / 1_000_000_000f, 0.1f);
        lastNanos = now;

        boolean zooming = Keys.ZOOM != null && Keys.ZOOM.isPressed();
        float target = zooming ? cfg.zoomFovMultiplier : 1f;
        if (cfg.smoothZoom) {
            current += (target - current) * (1f - (float) Math.exp(-cfg.zoomSmoothness * dt));
            if (Math.abs(target - current) < 0.0005f) current = target;
        } else {
            current = target;
        }
        return current;
    }
}
