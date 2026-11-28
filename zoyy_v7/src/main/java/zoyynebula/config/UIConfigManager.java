package zoyynebula.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import zoyynebula.ZoyyNebulaClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Loads/saves config/zoyynebula.json.
 *
 * Autosave: every change calls {@link #markChanged()}; the file is written ~300 ms later (debounced
 * so dragging a slider does not hit the disk every frame) and always flushed when the menu closes or
 * the game stops. Writes are atomic (temp file + move). A corrupt file is backed up and replaced
 * with defaults instead of crashing the game.
 */
public final class UIConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final long DEBOUNCE_MS = 300;

    private static UIConfig config = new UIConfig();
    private static Path file;
    private static long dirtySince = 0;

    private UIConfigManager() {}

    public static UIConfig get() {
        return config;
    }

    public static void load() {
        file = FabricLoader.getInstance().getConfigDir().resolve("zoyynebula.json");
        if (!Files.exists(file)) {
            config = new UIConfig();
            saveNow();
            return;
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            UIConfig loaded = GSON.fromJson(json, UIConfig.class);
            config = loaded != null ? loaded : new UIConfig();
        } catch (Exception e) {
            ZoyyNebulaClient.LOGGER.error("Config unreadable, backing up and using defaults", e);
            try {
                Files.move(file, file.resolveSibling("zoyynebula.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
            }
            config = new UIConfig();
        }
        sanitize(config);
    }

    /** Call after changing any field. Triggers autosave. */
    public static void markChanged() {
        if (dirtySince == 0) dirtySince = System.currentTimeMillis();
    }

    /** Called every client tick. */
    public static void tick() {
        if (dirtySince != 0 && System.currentTimeMillis() - dirtySince >= DEBOUNCE_MS) saveNow();
    }

    public static synchronized void saveNow() {
        dirtySince = 0;
        if (file == null) return;
        try {
            Path tmp = file.resolveSibling("zoyynebula.json.tmp");
            Files.writeString(tmp, GSON.toJson(config), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            ZoyyNebulaClient.LOGGER.error("Could not save config", e);
        }
    }

    // ------------------------------------------------------------------ resets
    /** Reset everything except the user's saved CUSTOM profile and the captured original settings. */
    public static void resetAll() {
        UIConfig fresh = new UIConfig();
        fresh.customProfile = config.customProfile;
        fresh.originalSettings = config.originalSettings;
        config = fresh;
        markChanged();
    }

    public static void resetSound() {
        UIConfig d = new UIConfig();
        config.uiSounds = d.uiSounds;
        config.hoverSounds = d.hoverSounds;
        config.transitionSounds = d.transitionSounds;
        config.ambientSound = d.ambientSound;
        config.masterVolume = d.masterVolume;
        config.hoverVolume = d.hoverVolume;
        config.clickVolume = d.clickVolume;
        config.toggleVolume = d.toggleVolume;
        config.transitionVolume = d.transitionVolume;
        config.notificationVolume = d.notificationVolume;
        markChanged();
    }

    public static void resetAppearance() {
        UIConfig d = new UIConfig();
        config.theme = d.theme;
        config.uiScale = d.uiScale;
        config.transparency = d.transparency;
        config.animationSpeed = d.animationSpeed;
        config.backgroundEffects = d.backgroundEffects;
        config.nebulaParticles = d.nebulaParticles;
        config.starfield = d.starfield;
        config.reduceMotion = d.reduceMotion;
        config.safeMode = d.safeMode;
        markChanged();
    }

    private static void sanitize(UIConfig c) {
        c.masterVolume = clamp(c.masterVolume, 0, 1);
        c.hoverVolume = clamp(c.hoverVolume, 0, 1);
        c.clickVolume = clamp(c.clickVolume, 0, 1);
        c.toggleVolume = clamp(c.toggleVolume, 0, 1);
        c.transitionVolume = clamp(c.transitionVolume, 0, 1);
        c.notificationVolume = clamp(c.notificationVolume, 0, 1);
        c.uiScale = clamp(c.uiScale, 0.75f, 1.5f);
        c.transparency = clamp(c.transparency, 0.5f, 1f);
        c.animationSpeed = clamp(c.animationSpeed, 0.5f, 2f);
        c.backgroundFpsCap = Math.max(5, Math.min(60, c.backgroundFpsCap));
        c.dynamicMenuFpsCap = Math.max(15, Math.min(60, c.dynamicMenuFpsCap));
        c.fogDistanceMultiplier = clamp(c.fogDistanceMultiplier, 1.0f, 2.0f);
        if (c.theme == null) c.theme = "COSMIC_PURPLE";
        if (c.activeProfile == null) c.activeProfile = "NONE";
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : Math.min(v, hi);
    }
}
