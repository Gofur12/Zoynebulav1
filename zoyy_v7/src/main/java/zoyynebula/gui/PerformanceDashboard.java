package zoyynebula.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Shared drawing code for live stat cards and the memory graph (Home and Memory pages). */
public final class PerformanceDashboard {
    public static final int CARD_H = 34;

    private PerformanceDashboard() {}

    public static void statCard(DrawContext ctx, TextRenderer tr, int x, int y, int w, String label, String value, int valueColor) {
        Theme t = Theme.current();
        Draw.panel(ctx, x, y, w, CARD_H, Theme.alpha(t.panel, 0.92f));
        Draw.border(ctx, x, y, w, CARD_H, Theme.alpha(t.accent, 0.25f));
        Draw.fill(ctx, x + 1, y + 4, x + 3, y + CARD_H - 4, Theme.alpha(t.accent, 0.9f));
        Draw.text(ctx, tr, Draw.fit(tr, label, w - 12), x + 8, y + 5, Theme.TEXT_DIM);
        Draw.text(ctx, tr, Draw.fit(tr, value, w - 12), x + 8, y + 18, valueColor);
    }

    /**
     * Line graph with filled area. {@code data[0..count)} oldest first. No allocations per frame.
     * @param maxValue value that maps to the top of the graph
     * @param warnAt   draw the line in the warning colour above this value (use maxValue to disable)
     */
    public static void graph(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h,
                             float[] data, int count, float maxValue, float warnAt, String title) {
        Theme t = Theme.current();
        Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.92f));
        Draw.border(ctx, x, y, w, h, Theme.alpha(t.accent, 0.25f));
        Draw.text(ctx, tr, title, x + 6, y + 4, Theme.TEXT_DIM);

        int gx = x + 6, gy = y + 16, gw = w - 12, gh = h - 22;
        for (int i = 0; i <= 4; i++) { // grid lines
            int ly = gy + gh * i / 4;
            Draw.fill(ctx, gx, ly, gx + gw, ly + 1, Theme.alpha(Theme.TEXT, 0.06f));
        }
        if (count < 2 || maxValue <= 0) {
            Draw.textCentered(ctx, tr, "Collecting data...", x + w / 2, y + h / 2, Theme.TEXT_DIM);
            return;
        }
        for (int px = 0; px < gw; px++) { // one column per pixel, sampled from the data
            float pos = px * (count - 1) / (float) Math.max(1, gw - 1);
            int i0 = (int) pos;
            int i1 = Math.min(count - 1, i0 + 1);
            float v = data[i0] + (data[i1] - data[i0]) * (pos - i0);
            float f = Math.max(0f, Math.min(1f, v / maxValue));
            int colH = Math.round(gh * f);
            int col = v >= warnAt ? Theme.WARN : t.accent;
            Draw.fill(ctx, gx + px, gy + gh - colH, gx + px + 1, gy + gh, Theme.alpha(col, 0.28f));
            Draw.fill(ctx, gx + px, gy + gh - colH, gx + px + 1, gy + gh - colH + 1, col);
        }
    }

    public static int bar(DrawContext ctx, int x, int y, int w, float fraction, int color) {
        Draw.fill(ctx, x, y, x + w, y + 4, 0xFF2A2542);
        int fw = Math.round(w * Math.max(0f, Math.min(1f, fraction)));
        Draw.fill(ctx, x, y, x + fw, y + 4, color);
        return fw;
    }
}
