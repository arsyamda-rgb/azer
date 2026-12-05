package dev.zenova.one.gui;

import net.minecraft.client.gui.DrawContext;

/** Cheap rounded-rect drawing with DrawContext.fill (no shaders, so it cooperates with Sodium). */
public final class Glass {
    private static int inset(int i, int h, int r) {
        double d;
        if (i < r) d = r - i - 0.5;
        else if (i >= h - r) d = i - (h - r) + 0.5;
        else return 0;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
    }

    public static void round(DrawContext c, int x, int y, int w, int h, int r, int argb) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < h; i++) {
            int in = inset(i, h, r);
            c.fill(x + in, y + i, x + w - in, y + i + 1, argb);
        }
    }

    /** 1px outline following the rounded shape. */
    public static void outline(DrawContext c, int x, int y, int w, int h, int r, int argb) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < h; i++) {
            int in = inset(i, h, r);
            if (i == 0 || i == h - 1) {
                c.fill(x + in, y + i, x + w - in, y + i + 1, argb);
            } else {
                int nextIn = Math.min(inset(i - 1, h, r), inset(i + 1, h, r));
                int edge = Math.max(1, in - nextIn + 1);
                c.fill(x + in, y + i, x + in + edge, y + i + 1, argb);
                c.fill(x + w - in - edge, y + i, x + w - in, y + i + 1, argb);
            }
        }
    }

    public static int alpha(int argb, float f) {
        int a = (int) (((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, f)));
        return (a << 24) | (argb & 0xFFFFFF);
    }
}
