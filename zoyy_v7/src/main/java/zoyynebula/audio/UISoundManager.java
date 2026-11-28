package zoyynebula.audio;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import zoyynebula.ZoyyNebulaClient;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;

import java.util.EnumMap;
import java.util.Map;

/**
 * Central UI sound engine.
 *  - registers the sound events (once, at startup)
 *  - applies enable flags, per-group volume and master volume
 *  - rate-limits every sound (hover/slider especially) so nothing machine-guns
 *  - Missing Asset Fallback: checks that each .ogg really exists in the resource packs and
 *    silently skips missing ones; after repeated playback failures the whole engine mutes itself
 *    instead of spamming errors or crashing the menu.
 */
public final class UISoundManager {
    private static final Map<UISound, SoundEvent> EVENTS = new EnumMap<>(UISound.class);
    private static final Map<UISound, Boolean> PRESENT = new EnumMap<>(UISound.class);
    private static final Map<UISound, Long> LAST_PLAYED = new EnumMap<>(UISound.class);
    private static int failures = 0;
    private static boolean broken = false;

    private UISoundManager() {}

    /** Register SoundEvents. Call once from the client initializer. */
    public static void register() {
        for (UISound s : UISound.values()) {
            Identifier id = Identifier.of(ZoyyNebulaClient.MOD_ID, s.id);
            EVENTS.put(s, Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id)));
        }
    }

    /** Re-check which audio files exist (also called after a resource reload). */
    public static void refreshAvailability() {
        PRESENT.clear();
        MinecraftClient mc = MinecraftClient.getInstance();
        for (UISound s : UISound.values()) {
            boolean ok = false;
            try {
                Identifier file = Identifier.of(ZoyyNebulaClient.MOD_ID, "sounds/" + s.id + ".ogg");
                ok = mc.getResourceManager().getResource(file).isPresent();
            } catch (Throwable t) {
                // treat as missing
            }
            PRESENT.put(s, ok);
            if (!ok) ZoyyNebulaClient.LOGGER.warn("UI sound asset missing: {}.ogg (it will be skipped)", s.id);
        }
        failures = 0;
        broken = false;
    }

    public static boolean isAvailable(UISound s) {
        return !broken && Boolean.TRUE.equals(PRESENT.get(s));
    }

    public static boolean engineHealthy() {
        return !broken;
    }

    /** Normal playback: honours the Enable switches. */
    public static void play(UISound s) {
        UIConfig c = UIConfigManager.get();
        if (!c.uiSounds) return;
        if (s == UISound.HOVER && !c.hoverSounds) return;
        if (s.isTransition() && !c.transitionSounds) return;
        playInternal(s, groupVolume(c, s.group));
    }

    /** Sound Preview / TEST SOUND: ignores the Enable switches but still obeys the master volume. */
    public static void preview(UISound s) {
        UIConfig c = UIConfigManager.get();
        playInternal(s, Math.max(0.25f, groupVolume(c, s.group)));
    }

    private static float groupVolume(UIConfig c, UISound.Group g) {
        return switch (g) {
            case HOVER -> c.hoverVolume;
            case CLICK -> c.clickVolume;
            case TOGGLE -> c.toggleVolume;
            case TRANSITION -> c.transitionVolume;
            case NOTIFICATION -> c.notificationVolume;
        };
    }

    private static void playInternal(UISound s, float groupVol) {
        if (broken || !isAvailable(s)) return;
        float volume = UIConfigManager.get().masterVolume * groupVol;
        if (volume <= 0.001f) return;

        long now = System.currentTimeMillis();
        Long last = LAST_PLAYED.get(s);
        if (last != null && now - last < s.minIntervalMs) return;
        LAST_PLAYED.put(s, now);

        SoundEvent event = EVENTS.get(s);
        if (event == null) return;
        try {
            // tiny random pitch variation (+-3%) keeps repeated sounds from feeling robotic/fatiguing
            float pitch = 1.0f + (float) ((Math.random() - 0.5) * 0.06);
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(event, pitch, volume));
        } catch (Throwable t) {
            if (++failures >= 5) {
                broken = true;
                ZoyyNebulaClient.LOGGER.error("UI sound engine disabled after repeated failures", t);
            }
        }
    }
}
