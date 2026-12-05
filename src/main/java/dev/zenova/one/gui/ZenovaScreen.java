package dev.zenova.one.gui;

import dev.zenova.one.ZenovaOne;
import dev.zenova.one.config.ZenovaConfig;
import dev.zenova.one.feature.PhotoMode;
import dev.zenova.one.hud.IslandHud;
import dev.zenova.one.media.MediaSession;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Glassmorphism settings screen. Uses translucent fills (no blur shader), which is the
 * lightweight fallback and works the same with and without Sodium.
 */
public class ZenovaScreen extends Screen {
    private static final String[] TABS = {"Visuals", "Performance", "Screenshot", "Zenova Island", "Settings"};
    private static int selectedTab = 0;

    private static final int PW = 440, PH = 270, SIDE = 112, ROW_H = 26;

    private long openedAt = System.nanoTime();
    private long tabChangedAt = System.nanoTime();
    private final List<List<Row>> pages = new ArrayList<>();
    private Row dragging;
    private int px, py;

    public ZenovaScreen() { super(Text.literal("Zenova One")); buildPages(); }

    @Override public boolean shouldPause() { return false; }

    private void buildPages() {
        ZenovaConfig c = ZenovaConfig.get();
        MinecraftClient mc = MinecraftClient.getInstance();

        List<Row> visuals = new ArrayList<>();
        visuals.add(Row.toggle("Full Bright", () -> c.fullBright, v -> { c.fullBright = v; ZenovaConfig.save(); }));
        visuals.add(Row.toggle("No Fog", () -> c.noFog, v -> { c.noFog = v; ZenovaConfig.save(); }));
        visuals.add(Row.toggle("Smooth Zoom", () -> c.smoothZoom, v -> { c.smoothZoom = v; ZenovaConfig.save(); }));
        visuals.add(Row.slider("Zoom strength", 0.1, 0.8, 0.01, () -> c.zoomFovMultiplier,
                v -> { c.zoomFovMultiplier = (float) v; ZenovaConfig.save(); }, v -> String.format("%.0f%% FOV", v * 100)));
        visuals.add(Row.slider("Zoom smoothness", 4, 30, 1, () -> c.zoomSmoothness,
                v -> { c.zoomSmoothness = (float) v; ZenovaConfig.save(); }, v -> String.format("%.0f", v)));
        visuals.add(Row.slider("Render distance", 2, 32, 1, () -> mc.options.getViewDistance().getValue(),
                v -> { mc.options.getViewDistance().setValue((int) v); mc.options.write(); }, v -> (int) v + " chunks"));
        visuals.add(Row.slider("Particles", 0, 2, 1, () -> mc.options.getParticles().getValue().ordinal(),
                v -> { mc.options.getParticles().setValue(ParticlesMode.values()[(int) v]); mc.options.write(); },
                v -> new String[]{"All", "Decreased", "Minimal"}[(int) v]));
        pages.add(visuals);

        List<Row> perf = new ArrayList<>();
        perf.add(Row.toggle("Performance HUD", () -> c.perfHud, v -> { c.perfHud = v; ZenovaConfig.save(); }));
        perf.add(Row.info("Sodium", () -> ZenovaOne.sodiumPresent ? "Detected" : "Not installed"));
        perf.add(Row.info("Distant Horizons", () -> ZenovaOne.distantHorizonsPresent ? "Detected (no integration yet)" : "Not installed"));
        perf.add(Row.info("Entity / block entity culling", () -> "Not implemented"));
        perf.add(Row.info("LOD cache management", () -> "Not implemented"));
        pages.add(perf);

        List<Row> shot = new ArrayList<>();
        shot.add(Row.button("Photo Mode", () -> PhotoMode.active() ? "Turn off" : "Turn on", () -> {
            PhotoMode.toggle();
            if (PhotoMode.active()) close();   // so the menu isn't in the shot
        }));
        shot.add(Row.toggle("Hide HUD", () -> c.photoHideHud, v -> { c.photoHideHud = v; ZenovaConfig.save(); }));
        shot.add(Row.toggle("Hide hand", () -> c.photoHideHand, v -> { c.photoHideHand = v; ZenovaConfig.save(); }));
        shot.add(Row.toggle("Hide crosshair", () -> c.photoHideCrosshair, v -> { c.photoHideCrosshair = v; ZenovaConfig.save(); }));
        shot.add(Row.info("Take screenshot", () -> "F2 (vanilla)"));
        pages.add(shot);

        List<Row> island = new ArrayList<>();
        island.add(Row.toggle("Enable Zenova Island", () -> c.islandEnabled, v -> { c.islandEnabled = v; ZenovaConfig.save(); }));
        island.add(Row.toggle("Show progress bar", () -> c.islandShowProgress, v -> { c.islandShowProgress = v; ZenovaConfig.save(); }));
        island.add(Row.button("Island size", () -> IslandHud.expanded() ? "Collapse" : "Expand", IslandHud::toggleExpanded));
        island.add(Row.button("Previous track", () -> "Previous", MediaSession::previous));
        island.add(Row.button("Play / Pause", () -> "Toggle", MediaSession::togglePlayPause));
        island.add(Row.button("Next track", () -> "Next", MediaSession::next));
        island.add(Row.info("Media source", () -> !MediaSession.supported() ? "Windows only"
                : MediaSession.state().active() ? "Connected" : "No active session"));
        pages.add(island);

        List<Row> settings = new ArrayList<>();
        settings.add(Row.toggle("GUI animations", () -> c.guiAnimations, v -> { c.guiAnimations = v; ZenovaConfig.save(); }));
        settings.add(Row.slider("Panel opacity", 0.4, 0.95, 0.01, () -> c.guiOpacity,
                v -> { c.guiOpacity = (float) v; ZenovaConfig.save(); }, v -> String.format("%.0f%%", v * 100)));
        settings.add(Row.button("Reset all settings", () -> "Reset", () -> {
            ZenovaConfig d = new ZenovaConfig();
            c.fullBright = d.fullBright; c.noFog = d.noFog; c.smoothZoom = d.smoothZoom;
            c.zoomFovMultiplier = d.zoomFovMultiplier; c.zoomSmoothness = d.zoomSmoothness;
            c.perfHud = d.perfHud; c.photoHideHud = d.photoHideHud; c.photoHideHand = d.photoHideHand;
            c.photoHideCrosshair = d.photoHideCrosshair; c.islandEnabled = d.islandEnabled;
            c.islandShowProgress = d.islandShowProgress; c.guiAnimations = d.guiAnimations; c.guiOpacity = d.guiOpacity;
            ZenovaConfig.save();
        }));
        settings.add(Row.info("Keybinds", () -> "Options > Controls > Zenova One"));
        settings.add(Row.info("Version", () -> "0.1.0 (Minecraft 1.21.1)"));
        pages.add(settings);
    }

    private float openT() {
        if (!ZenovaConfig.get().guiAnimations) return 1f;
        float t = Math.min(1f, (System.nanoTime() - openedAt) / 220_000_000f);
        return 1f - (1f - t) * (1f - t);
    }

    private float tabT() {
        if (!ZenovaConfig.get().guiAnimations) return 1f;
        return Math.min(1f, (System.nanoTime() - tabChangedAt) / 180_000_000f);
    }

    // ---- layout helpers ----
    private int contentX() { return px + SIDE + 12; }
    private int contentW() { return PW - SIDE - 24; }
    private int rowY(int i) { return py + 44 + i * ROW_H; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float o = openT();
        float opacity = ZenovaConfig.get().guiOpacity;
        px = (width - PW) / 2;
        py = (height - PH) / 2 + (int) ((1f - o) * 10);

        ctx.fill(0, 0, width, height, Glass.alpha(0x99000000, o));              // dim, no blur shader
        Glass.round(ctx, px, py, PW, PH, 14, Glass.alpha(0x0B0F1A | 0xFF000000, opacity * o));
        Glass.outline(ctx, px, py, PW, PH, 14, Glass.alpha(0x555AA9FF, o));
        Glass.round(ctx, px + 6, py + 6, SIDE - 6, PH - 12, 10, Glass.alpha(0x22FFFFFF, o));

        ctx.drawText(textRenderer, "ZENOVA", px + 16, py + 16, Glass.alpha(0xFFF2F6FF, o), false);
        ctx.drawText(textRenderer, "ONE", px + 16 + textRenderer.getWidth("ZENOVA "), py + 16, Glass.alpha(0xFF5AA9FF, o), false);

        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 40 + i * 26;
            boolean sel = i == selectedTab;
            boolean hov = mx >= px + 10 && mx < px + SIDE - 4 && my >= ty && my < ty + 22;
            if (sel) Glass.round(ctx, px + 10, ty, SIDE - 14, 22, 8, Glass.alpha(0x885AA9FF, o));
            else if (hov) Glass.round(ctx, px + 10, ty, SIDE - 14, 22, 8, Glass.alpha(0x33FFFFFF, o));
            ctx.drawText(textRenderer, TABS[i], px + 18, ty + 7, Glass.alpha(sel ? 0xFFFFFFFF : 0xFFA9B8D0, o), false);
        }

        float tt = tabT();
        ctx.drawText(textRenderer, TABS[selectedTab], contentX(), py + 18, Glass.alpha(0xFFF2F6FF, o * tt), false);

        List<Row> rows = pages.get(selectedTab);
        for (int i = 0; i < rows.size(); i++) {
            int slide = (int) ((1f - tt) * 8);
            drawRow(ctx, rows.get(i), contentX(), rowY(i) + slide, contentW(), mx, my, o * tt);
        }

        if (selectedTab == 3) drawIslandPreview(ctx, o * tt);
    }

    private void drawIslandPreview(DrawContext ctx, float a) {
        MediaSession.State st = MediaSession.state();
        int top = rowY(7) + 2;
        if (st.active()) {
            IslandHud.draw(ctx, client, st, contentX() + contentW() / 2, top, IslandHud.expanded() ? 1f : 0f, a,
                    ZenovaConfig.get().islandShowProgress);
        }
    }

    private void drawRow(DrawContext ctx, Row r, int x, int y, int w, int mx, int my, float a) {
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + ROW_H - 3;
        Glass.round(ctx, x, y, w, ROW_H - 3, 8, Glass.alpha(hov ? 0x30FFFFFF : 0x1CFFFFFF, a));
        ctx.drawText(textRenderer, r.label, x + 9, y + 7, Glass.alpha(0xFFE6ECF8, a), false);
        int rx = x + w - 9;

        switch (r.type) {
            case TOGGLE -> {
                boolean on = r.getBool.getAsBoolean();
                float target = on ? 1f : 0f;
                if (r.knob < 0) r.knob = target;
                r.knob += (target - r.knob) * 0.3f;
                int tw = 30, th = 14, tx = rx - tw, ty = y + 4;
                int track = blend(0x44FFFFFF, 0xFF3D8BFF, r.knob);
                Glass.round(ctx, tx, ty, tw, th, 7, Glass.alpha(track, a));
                int kx = tx + 2 + (int) ((tw - th) * r.knob);
                Glass.round(ctx, kx, ty + 2, th - 4, th - 4, 5, Glass.alpha(0xFFFFFFFF, a));
            }
            case SLIDER -> {
                double v = r.getNum.getAsDouble();
                String s = r.fmt.apply(v);
                int sw = 90, sx = rx - sw - 62, sy = y + 10;
                Glass.round(ctx, sx, sy, sw, 3, 1, Glass.alpha(0x44FFFFFF, a));
                int fill = (int) (sw * (v - r.min) / (r.max - r.min));
                if (fill > 0) Glass.round(ctx, sx, sy, fill, 3, 1, Glass.alpha(0xFF3D8BFF, a));
                Glass.round(ctx, sx + fill - 3, sy - 3, 7, 9, 3, Glass.alpha(0xFFFFFFFF, a));
                ctx.drawText(textRenderer, s, rx - textRenderer.getWidth(s), y + 7, Glass.alpha(0xFF8EC5FF, a), false);
            }
            case BUTTON -> {
                String t = r.text.get();
                int bw = textRenderer.getWidth(t) + 16, bx = rx - bw;
                Glass.round(ctx, bx, y + 3, bw, 15, 7, Glass.alpha(0xAA3D8BFF, a));
                ctx.drawText(textRenderer, t, bx + 8, y + 7, Glass.alpha(0xFFFFFFFF, a), false);
            }
            case INFO -> {
                String t = r.text.get();
                ctx.drawText(textRenderer, t, rx - textRenderer.getWidth(t), y + 7, Glass.alpha(0xFF8FA3C2, a), false);
            }
        }
    }

    private static int blend(int c0, int c1, float t) {
        int out = 0;
        for (int s = 24; s >= 0; s -= 8) {
            int a = (c0 >>> s) & 0xFF, b = (c1 >>> s) & 0xFF;
            out |= ((int) (a + (b - a) * t) & 0xFF) << s;
        }
        return out;
    }

    // ---- input ----
    private int sliderX(int x, int w) { return x + w - 9 - 90 - 62; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);

        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 40 + i * 26;
            if (mx >= px + 10 && mx < px + SIDE - 4 && my >= ty && my < ty + 22) {
                if (i != selectedTab) { selectedTab = i; tabChangedAt = System.nanoTime(); }
                return true;
            }
        }
        List<Row> rows = pages.get(selectedTab);
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int y = rowY(i);
            if (mx < contentX() || mx >= contentX() + contentW() || my < y || my >= y + ROW_H - 3) continue;
            switch (r.type) {
                case TOGGLE -> r.setBool.accept(!r.getBool.getAsBoolean());
                case BUTTON -> r.action.run();
                case SLIDER -> { dragging = r; applySlider(r, mx); }
                default -> { }
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void applySlider(Row r, double mx) {
        double t = (mx - sliderX(contentX(), contentW())) / 90.0;
        t = Math.max(0, Math.min(1, t));
        double v = r.min + t * (r.max - r.min);
        v = Math.round(v / r.step) * r.step;
        r.setNum.accept(Math.max(r.min, Math.min(r.max, v)));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { applySlider(dragging, mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public void close() { ZenovaConfig.save(); super.close(); }
}
