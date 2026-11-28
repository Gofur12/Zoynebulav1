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
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;

/** Low-volume, non-positional cosmic ambience. Playback is restricted to active worlds. */
public final class AmbientSoundManager {
    private static final Identifier ID = Identifier.of(ZoyyNebulaClient.MOD_ID, "ambient_cosmic");
    private static SoundEvent event;
    private static int ticksUntilNext = 0;
    private static boolean wasEnabled = false;

    private AmbientSoundManager() {}

    public static void register() {
        event = Registry.register(Registries.SOUND_EVENT, ID, SoundEvent.of(ID));
    }

    public static void tick(MinecraftClient client) {
        UIConfig config = UIConfigManager.get();
        boolean enabled = config.ambientSoundEnabled
                && config.optimizationEnabled
                && PremiumAccess.require(PremiumFeature.AMBIENT_SOUND)
                && client.world != null && client.player != null && !client.isPaused();

        if (!enabled) {
            ticksUntilNext = 0;
            wasEnabled = false;
            return;
        }
        if (!wasEnabled) {
            ticksUntilNext = 0;
            wasEnabled = true;
        }
        if (ticksUntilNext > 0) {
            ticksUntilNext--;
            return;
        }
        if (event != null) {
            try {
                // Ten-second generated loop; replay at 10.5 seconds to avoid overlap.
                client.getSoundManager().play(PositionedSoundInstance.master(event, 1.0f, 0.16f));
            } catch (Throwable error) {
                ZoyyNebulaClient.LOGGER.warn("Could not play Premium ambient sound", error);
                config.ambientSoundEnabled = false;
                UIConfigManager.markChanged();
            }
        }
        ticksUntilNext = 210;
    }
}
