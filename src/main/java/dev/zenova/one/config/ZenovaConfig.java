package dev.zenova.one.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.zenova.one.ZenovaOne;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent settings (config/zenova_one.json). */
public final class ZenovaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zenova_one.json");
    private static ZenovaConfig instance = new ZenovaConfig();

    // Visuals
    public boolean fullBright = false;
    public boolean noFog = false;
    public boolean smoothZoom = true;
    public float zoomFovMultiplier = 0.25f;   // 0.1 .. 0.8
    public float zoomSmoothness = 14f;        // higher = snappier

    // Performance
    public boolean perfHud = false;

    // Screenshot / photo mode
    public boolean photoHideHud = true;
    public boolean photoHideHand = true;
    public boolean photoHideCrosshair = true;

    // Zenova Island
    public boolean islandEnabled = true;
    public boolean islandShowProgress = true;

    // Settings
    public boolean guiAnimations = true;
    public float guiOpacity = 0.78f;          // panel translucency

    public static ZenovaConfig get() { return instance; }

    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                ZenovaConfig loaded = GSON.fromJson(r, ZenovaConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                ZenovaOne.LOGGER.warn("Could not read config, using defaults", e);
            }
        }
        save(); // writes defaults / newly added fields
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(instance, w);
        } catch (IOException e) {
            ZenovaOne.LOGGER.warn("Could not save config", e);
        }
    }
}
