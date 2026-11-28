package zoyynebula.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import zoyynebula.ZoyyNebulaClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Missing Asset Fallback for images. A texture is drawn only if the resource really exists and has
 * never thrown while drawing. Otherwise the caller gets 'false' and draws a plain fallback instead,
 * so the menu always works even with no textures at all.
 */
public final class TextureAssets {
    public static final Identifier LOGO = Identifier.of(ZoyyNebulaClient.MOD_ID, "textures/logo.png");
    public static final Identifier BACKGROUND = Identifier.of(ZoyyNebulaClient.MOD_ID, "textures/background.png");

    private static final Map<Identifier, Boolean> OK = new HashMap<>();

    private TextureAssets() {}

    /** Call after resource reloads. */
    public static void reset() {
        OK.clear();
    }

    public static boolean available(Identifier id) {
        Boolean known = OK.get(id);
        if (known != null) return known;
        boolean present = false;
        try {
            present = MinecraftClient.getInstance().getResourceManager().getResource(id).isPresent();
        } catch (Throwable ignored) {
        }
        if (!present) ZoyyNebulaClient.LOGGER.warn("Texture missing: {} (using fallback)", id);
        OK.put(id, present);
        return present;
    }

    /** Draws the whole texture stretched into (x,y,w,h). Returns false if a fallback must be used. */
    public static boolean draw(DrawContext ctx, Identifier id, int x, int y, int w, int h, int texW, int texH, int tint) {
        if (UIState.safe() || !available(id)) return false;
        try {
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, w, h, texW, texH, texW, texH, tint);
            return true;
        } catch (Throwable t) {
            ZoyyNebulaClient.LOGGER.warn("Texture draw failed for {}, switching to fallback", id, t);
            OK.put(id, false);
            return false;
        }
    }
}
