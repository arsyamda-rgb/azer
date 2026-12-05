package dev.zenova.one.feature;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class Keys {
    private static final String CAT = "key.categories.zenova_one";
    public static KeyBinding MENU, ZOOM, PHOTO, ISLAND_EXPAND, MEDIA_TOGGLE, MEDIA_NEXT, MEDIA_PREV;

    private static KeyBinding reg(String id, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.zenova_one." + id, InputUtil.Type.KEYSYM, key, CAT));
    }

    public static void register() {
        MENU = reg("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        ZOOM = reg("zoom", GLFW.GLFW_KEY_C);
        PHOTO = reg("photo", GLFW.GLFW_KEY_F8);
        ISLAND_EXPAND = reg("island_expand", GLFW.GLFW_KEY_KP_0);
        MEDIA_TOGGLE = reg("media_toggle", GLFW.GLFW_KEY_KP_5);
        MEDIA_NEXT = reg("media_next", GLFW.GLFW_KEY_KP_6);
        MEDIA_PREV = reg("media_prev", GLFW.GLFW_KEY_KP_4);
    }
}
