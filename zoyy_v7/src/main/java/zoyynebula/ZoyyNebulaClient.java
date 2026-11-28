package zoyynebula;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.audio.AmbientSoundManager;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.MainClientScreen;
import zoyynebula.gui.TextureAssets;
import zoyynebula.gui.UIState;
import zoyynebula.optimization.OptimizationModules;
import zoyynebula.optimization.PerformanceMonitor;
import zoyynebula.license.LicenseManager;

/** Client entrypoint: config, sounds, F12 key, per-tick monitors. */
public final class ZoyyNebulaClient implements ClientModInitializer {
    public static final String MOD_ID = "zoyynebula";
    public static final Logger LOGGER = LoggerFactory.getLogger("ZOYY NEBULA");

    private static KeyBinding openMenuKey;

    public static String modVersion() {
        return FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("1.0.0");
    }

    public static String minecraftVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
    }

    @Override
    public void onInitializeClient() {
        UIConfigManager.load();
        LicenseManager.initialize();
        UISoundManager.register();
        AmbientSoundManager.register();
        registerLitePack();

        // F12 (rebindable in Options > Controls > ZOYY NEBULA)
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.zoyynebula.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F12, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) openMenu(client);
            }
            PerformanceMonitor.tick(client);
            OptimizationModules.tick(client);
            AmbientSoundManager.tick(client);
            UIConfigManager.tick();
        });

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            UISoundManager.refreshAvailability();
            TextureAssets.reset();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            OptimizationModules.shutdown(client);
            UIConfigManager.saveNow();
        });

        LOGGER.info("ZOYY NEBULA {} initialised", modVersion());
    }

    /**
     * Optional built-in resource pack with flat, low-detail ground textures. It is NOT enabled
     * automatically: turn it on in Options > Resource Packs ("ZOYY Lite Terrain"). Failure to register
     * only logs a warning; the rest of the mod is unaffected.
     */
    private static void registerLitePack() {
        try {
            FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> {
                boolean ok = ResourceManagerHelper.registerBuiltinResourcePack(
                        Identifier.of(MOD_ID, "zoyy_lite"), container,
                        Text.literal("ZOYY Lite Terrain"), ResourcePackActivationType.NORMAL);
                if (!ok) LOGGER.warn("Lite terrain pack was not registered");
            });
        } catch (Throwable t) {
            LOGGER.warn("Could not register the lite terrain resource pack", t);
        }
    }

    /** Opens the menu. Holding SHIFT, or a previous open that never finished, starts Safe Mode. */
    public static void openMenu(MinecraftClient client) {
        UIConfig c = UIConfigManager.get();
        if (c.menuOpenInProgress) {
            LOGGER.warn("Last menu open did not finish; starting in Safe Mode");
            UIState.sessionSafeMode = true;
        }
        if (InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT)) {
            UIState.sessionSafeMode = true;
        }
        c.menuOpenInProgress = true;
        UIConfigManager.saveNow(); // must hit the disk before we risk rendering
        UISoundManager.play(UISound.PAGE_OPEN);
        client.setScreen(new MainClientScreen());
    }
}
