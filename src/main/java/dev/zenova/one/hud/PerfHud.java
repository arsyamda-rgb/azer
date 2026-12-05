package dev.zenova.one.hud;

import dev.zenova.one.config.ZenovaConfig;
import dev.zenova.one.gui.Glass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** FPS, frametime and RAM. Frametime is measured between HUD renders (one per frame). */
public final class PerfHud {
    private static long last = System.nanoTime();
    private static float smoothedMs = 16f;

    public static void render(DrawContext ctx) {
        long now = System.nanoTime();
        float ms = (now - last) / 1_000_000f;
        last = now;
        smoothedMs += (ms - smoothedMs) * 0.1f;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (!ZenovaConfig.get().perfHud || mc.options.hudHidden) return;

        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) >> 20;
        long max = rt.maxMemory() >> 20;
        String[] lines = {
            mc.getCurrentFps() + " FPS",
            String.format("%.1f ms", smoothedMs),
            used + " / " + max + " MB"
        };
        int w = 0;
        for (String s : lines) w = Math.max(w, mc.textRenderer.getWidth(s));
        int x = 6, y = 6, pad = 5, h = lines.length * 10 + pad * 2 - 1;
        Glass.round(ctx, x, y, w + pad * 2, h, 5, 0xAA0B0F1A);
        Glass.outline(ctx, x, y, w + pad * 2, h, 5, 0x334F8CFF);
        for (int i = 0; i < lines.length; i++) {
            ctx.drawText(mc.textRenderer, lines[i], x + pad, y + pad + i * 10, i == 0 ? 0xFF8EC5FF : 0xFFE6ECF8, false);
        }
    }
}
