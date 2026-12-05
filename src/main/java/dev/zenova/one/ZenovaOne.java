package dev.zenova.one;

import dev.zenova.one.config.ZenovaConfig;
import dev.zenova.one.feature.Keys;
import dev.zenova.one.feature.PhotoMode;
import dev.zenova.one.gui.ZenovaScreen;
import dev.zenova.one.hud.IslandHud;
import dev.zenova.one.hud.PerfHud;
import dev.zenova.one.media.MediaSession;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZenovaOne implements ClientModInitializer {
    public static final String MOD_ID = "zenova_one";
    public static final Logger LOGGER = LoggerFactory.getLogger("ZenovaOne");

    public static boolean sodiumPresent;
    public static boolean distantHorizonsPresent;

    @Override
    public void onInitializeClient() {
        ZenovaConfig.load();
        sodiumPresent = FabricLoader.getInstance().isModLoaded("sodium");
        distantHorizonsPresent = FabricLoader.getInstance().isModLoaded("distanthorizons");
        LOGGER.info("Zenova One starting (Sodium: {}, Distant Horizons: {})", sodiumPresent, distantHorizonsPresent);

        Keys.register();
        MediaSession.start();

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            PerfHud.render(ctx);
            IslandHud.render(ctx);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (Keys.MENU.wasPressed()) client.setScreen(new ZenovaScreen());
            while (Keys.PHOTO.wasPressed()) PhotoMode.toggle();
            while (Keys.ISLAND_EXPAND.wasPressed()) IslandHud.toggleExpanded();
            while (Keys.MEDIA_TOGGLE.wasPressed()) MediaSession.togglePlayPause();
            while (Keys.MEDIA_NEXT.wasPressed()) MediaSession.next();
            while (Keys.MEDIA_PREV.wasPressed()) MediaSession.previous();
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> {
            ZenovaConfig.save();
            MediaSession.stop();
        });
    }
}
