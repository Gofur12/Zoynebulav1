package zoyynebula.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * Tiny 2D drawing helpers. Everything goes through {@link #fill} / {@link #text}, which multiply by
 * {@link #alpha}, so a whole page can fade in/out by changing one number. Only plain fills and text
 * are used (no textures here), which keeps the UI independent of asset loading.
 */
public final class Draw {
    /** Global alpha multiplier for the current frame (page transitions, menu fade). */
    public static float alpha = 1f;

    private Draw() {}

    private static int a(int argb) {
        return alpha >= 0.999f ? argb : Theme.alpha(argb, alpha);
    }

    public static void fill(DrawContext c, int x1, int y1, int x2, int y2, int argb) {
        if (x2 <= x1 || y2 <= y1) return;
        c.fill(x1, y1, x2, y2, a(argb));
    }

    /** Rectangle with chamfered corners (cheap rounded look, 2 fills). */
    public static void panel(DrawContext c, int x, int y, int w, int h, int argb) {
        fill(c, x + 1, y, x + w - 1, y + h, argb);
        fill(c, x, y + 1, x + w, y + h - 1, argb);
    }

    public static void border(DrawContext c, int x, int y, int w, int h, int argb) {
        fill(c, x + 1, y, x + w - 1, y + 1, argb);
        fill(c, x + 1, y + h - 1, x + w - 1, y + h, argb);
        fill(c, x, y + 1, x + 1, y + h - 1, argb);
        fill(c, x + w - 1, y + 1, x + w, y + h - 1, argb);
    }

    /** Soft neon glow: a few expanding low-alpha outlines. Skipped in Safe Mode. */
    public static void glow(DrawContext c, int x, int y, int w, int h, int argb, float strength) {
        if (UIState.safe() || strength <= 0.01f) return;
        for (int i = 1; i <= 3; i++) {
            border(c, x - i, y - i, w + 2 * i, h + 2 * i, Theme.alpha(argb, strength * (0.22f / i)));
        }
    }

    public static void text(DrawContext c, TextRenderer tr, String s, int x, int y, int argb) {
        int col = a(argb);
        if ((col >>> 24) < 8) return; // vanilla treats very low alpha as opaque, so just skip
        c.drawText(tr, s, x, y, col, false);
    }

    public static void textShadow(DrawContext c, TextRenderer tr, String s, int x, int y, int argb) {
        int col = a(argb);
        if ((col >>> 24) < 8) return;
        c.drawText(tr, s, x, y, col, true);
    }

    public static void textCentered(DrawContext c, TextRenderer tr, String s, int cx, int y, int argb) {
        text(c, tr, s, cx - tr.getWidth(s) / 2, y, argb);
    }

    public static void textRight(DrawContext c, TextRenderer tr, String s, int right, int y, int argb) {
        text(c, tr, s, right - tr.getWidth(s), y, argb);
    }

    /** Truncates with "..." so text never spills out of its box. */
    public static String fit(TextRenderer tr, String s, int maxW) {
        if (tr.getWidth(s) <= maxW) return s;
        int ellipsis = tr.getWidth("...");
        int end = s.length();
        while (end > 0 && tr.getWidth(s.substring(0, end)) + ellipsis > maxW) end--;
        return s.substring(0, end) + "...";
    }
}
