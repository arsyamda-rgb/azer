package dev.zenova.one.hud;

import dev.zenova.one.config.ZenovaConfig;
import dev.zenova.one.feature.PhotoMode;
import dev.zenova.one.gui.Glass;
import dev.zenova.one.media.MediaSession;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Dynamic-Island style pill with animated expand/collapse. Hidden when no media session is active. */
public final class IslandHud {
    private static boolean expanded;
    private static float anim;       // 0 collapsed .. 1 expanded
    private static float appear;     // 0 hidden .. 1 visible
    private static long last = System.nanoTime();

    public static void toggleExpanded() { expanded = !expanded; }
    public static boolean expanded() { return expanded; }

    public static void render(DrawContext ctx) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1e9f, 0.1f);
        last = now;

        MinecraftClient mc = MinecraftClient.getInstance();
        ZenovaConfig cfg = ZenovaConfig.get();
        MediaSession.State st = MediaSession.state();
        boolean show = cfg.islandEnabled && st.active() && !PhotoMode.hideHud();

        float k = 1f - (float) Math.exp(-12f * dt);
        appear += ((show ? 1f : 0f) - appear) * k;
        anim += ((expanded ? 1f : 0f) - anim) * k;
        if (appear < 0.02f) return;

        draw(ctx, mc, st, ctx.getScaledWindowWidth() / 2, 6, anim, appear, cfg.islandShowProgress);
    }

    /** Shared by the HUD and the settings preview. cx = horizontal centre, y = top. */
    public static void draw(DrawContext ctx, MinecraftClient mc, MediaSession.State st, int cx, int y,
                            float expandT, float alphaT, boolean showProgress) {
        int w = (int) (130 + 150 * expandT);
        int h = (int) (20 + 38 * expandT);
        int x = cx - w / 2;
        int a = (int) (0xE0 * alphaT);
        Glass.round(ctx, x, y, w, h, Math.min(h / 2, 14), (a << 24) | 0x07090F);
        Glass.outline(ctx, x, y, w, h, Math.min(h / 2, 14), ((int) (0x44 * alphaT) << 24) | 0x6FA8FF);

        int text = ((int) (255 * alphaT) << 24) | 0xF2F6FF;
        int sub = ((int) (255 * alphaT) << 24) | 0x8FA3C2;
        int accent = ((int) (255 * alphaT) << 24) | 0x5AA9FF;
        int pad = 9;
        int maxText = w - pad * 2 - 12;

        String title = st.title().isEmpty() ? "Unknown track" : st.title();
        ctx.drawText(mc.textRenderer, st.playing() ? ">" : "||", x + pad, y + 6, accent, false);
        ctx.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(title, maxText), x + pad + 12, y + 6, text, false);

        if (expandT > 0.5f) {
            int ta = (int) (255 * Math.min(1f, (expandT - 0.5f) * 2f) * alphaT);
            ctx.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(st.artist(), maxText), x + pad + 12, y + 18,
                    (ta << 24) | 0x8FA3C2, false);
            if (showProgress && st.durationSec() > 0) {
                int bx = x + pad, bw = w - pad * 2, by = y + h - 12;
                Glass.round(ctx, bx, by, bw, 3, 1, (ta / 3 << 24) | 0xFFFFFF);
                int fill = (int) (bw * Math.min(1.0, st.livePosition() / st.durationSec()));
                if (fill > 1) Glass.round(ctx, bx, by, fill, 3, 1, (ta << 24) | 0x5AA9FF);
                ctx.drawText(mc.textRenderer, fmt(st.livePosition()), bx, by + 5, (ta << 24) | 0x8FA3C2, false);
                String d = fmt(st.durationSec());
                ctx.drawText(mc.textRenderer, d, bx + bw - mc.textRenderer.getWidth(d), by + 5, (ta << 24) | 0x8FA3C2, false);
            }
        }
    }

    private static String fmt(double s) {
        int t = (int) s;
        return (t / 60) + ":" + String.format("%02d", t % 60);
    }
}
