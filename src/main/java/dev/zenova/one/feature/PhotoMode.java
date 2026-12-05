package dev.zenova.one.feature;

import dev.zenova.one.config.ZenovaConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** Runtime-only photo mode (not persisted). What it hides is configurable. */
public final class PhotoMode {
    private static boolean active;

    public static boolean active() { return active; }

    public static void toggle() {
        active = !active;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("Zenova Photo Mode: " + (active ? "ON" : "OFF")), true);
        }
    }

    public static boolean hideHud() { return active && ZenovaConfig.get().photoHideHud; }
    public static boolean hideHand() { return active && ZenovaConfig.get().photoHideHand; }
    public static boolean hideCrosshair() { return active && ZenovaConfig.get().photoHideCrosshair; }
}
