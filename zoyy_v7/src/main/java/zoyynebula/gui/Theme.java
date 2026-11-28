package zoyynebula.gui;

import zoyynebula.config.UIConfigManager;

/** Colour palettes (ARGB). Spec identity: deep space purple, cosmic blue, nebula violet, soft white. */
public enum Theme {
    COSMIC_PURPLE("Cosmic Purple", 0xFF0B0716, 0xFF150F2B, 0xFF241A45, 0xFF9B5CFF, 0xFF4C8DFF),
    NEBULA_BLUE("Nebula Blue", 0xFF050B1A, 0xFF0B1630, 0xFF132447, 0xFF4C9DFF, 0xFF9B7CFF),
    DEEP_SPACE("Deep Space", 0xFF030308, 0xFF0A0A12, 0xFF16161F, 0xFF7C86B8, 0xFF9B5CFF);

    public static final int TEXT = 0xFFF2EEFF;      // soft white
    public static final int TEXT_DIM = 0xFF9A93B8;
    public static final int SUCCESS = 0xFF5CE0A0;
    public static final int WARN = 0xFFFFC857;
    public static final int ERROR = 0xFFFF6B8A;

    public final String label;
    public final int bg, panel, panelHi, accent, accent2;

    Theme(String label, int bg, int panel, int panelHi, int accent, int accent2) {
        this.label = label;
        this.bg = bg;
        this.panel = panel;
        this.panelHi = panelHi;
        this.accent = accent;
        this.accent2 = accent2;
    }

    public static Theme current() {
        try {
            return valueOf(UIConfigManager.get().theme);
        } catch (IllegalArgumentException e) {
            return COSMIC_PURPLE;
        }
    }

    public static int alpha(int argb, float a) {
        int na = Math.round(((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, a)));
        return (na << 24) | (argb & 0xFFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 255) + (((c2 >>> 24) & 255) - ((c1 >>> 24) & 255)) * t);
        int r = (int) (((c1 >> 16) & 255) + (((c2 >> 16) & 255) - ((c1 >> 16) & 255)) * t);
        int g = (int) (((c1 >> 8) & 255) + (((c2 >> 8) & 255) - ((c1 >> 8) & 255)) * t);
        int b = (int) ((c1 & 255) + ((c2 & 255) - (c1 & 255)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
