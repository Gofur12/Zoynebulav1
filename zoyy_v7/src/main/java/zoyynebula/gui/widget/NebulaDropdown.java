package zoyynebula.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.animation.UIAnimationManager;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.Draw;
import zoyynebula.gui.Theme;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Dropdown with animated expand/collapse. The list is drawn in {@link #renderOverlay} so it floats
 * above every other widget; the page asks {@link #isOpen()} to route clicks to it first.
 */
public class NebulaDropdown extends NebulaWidget {
    public static final int HEIGHT = 32;
    private static final int ITEM_H = 16;

    private final String label;
    private final String[] options;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private final UIAnimationManager.Anim expand = new UIAnimationManager.Anim(0);
    private boolean open = false;
    private String lockedReason = null;

    public NebulaDropdown(String label, String tooltip, String[] options, IntSupplier getter, IntConsumer setter) {
        this.label = label;
        this.tooltip = tooltip;
        this.options = options;
        this.getter = getter;
        this.setter = setter;
    }

    public NebulaDropdown lock(String reason) {
        this.lockedReason = reason;
        this.tooltip = reason;
        return this;
    }

    @Override
    public boolean isEnabled() {
        return lockedReason == null;
    }

    public boolean isOpen() {
        return open || expand.get() > 0.01f;
    }

    public boolean isExpanded() {
        return open;
    }

    public void close() {
        if (open) {
            open = false;
            expand.to(0f, UIAnimationManager.DROPDOWN_MS);
        }
    }

    private int listHeight() {
        return Math.round(options.length * ITEM_H * expand.get());
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
        updateHover(mx, my, blocked);
        Theme t = Theme.current();
        float hv = hover.get();
        Draw.panel(ctx, x, y, w, h - 2, Theme.lerp(Theme.alpha(t.panel, 0.9f), t.panelHi, hv));
        Draw.text(ctx, tr, Draw.fit(tr, label, w / 2 - 8), x + 8, y + 12, isEnabled() ? Theme.TEXT : Theme.TEXT_DIM);

        int bw = Math.min(110, w / 2 - 8), bx = x + w - bw - 8;
        Draw.panel(ctx, bx, y + 5, bw, h - 12, Theme.lerp(0xFF1B1633, Theme.alpha(t.accent, 0.4f), Math.max(hv, expand.get())));
        Draw.border(ctx, bx, y + 5, bw, h - 12, Theme.alpha(t.accent, isEnabled() ? 0.6f : 0.15f));
        String cur = isEnabled() ? options[Math.max(0, Math.min(options.length - 1, getter.getAsInt()))] : "unavailable";
        Draw.text(ctx, tr, Draw.fit(tr, cur, bw - 18), bx + 6, y + 12, isEnabled() ? Theme.TEXT : Theme.TEXT_DIM);
        Draw.text(ctx, tr, open ? "^" : "v", bx + bw - 10, y + 12, t.accent2);
    }

    @Override
    public void renderOverlay(DrawContext ctx, TextRenderer tr, int mx, int my) {
        int lh = listHeight();
        if (lh <= 0) return;
        Theme t = Theme.current();
        int bw = Math.min(110, w / 2 - 8), bx = x + w - bw - 8, ly = y + h - 6;
        Draw.panel(ctx, bx, ly, bw, lh + 2, 0xFF120E26);
        Draw.border(ctx, bx, ly, bw, lh + 2, Theme.alpha(t.accent, 0.7f));
        for (int i = 0; i < options.length; i++) {
            int iy = ly + 1 + i * ITEM_H;
            if (iy + ITEM_H > ly + lh + 1) break; // clip rows that have not expanded yet
            boolean over = mx >= bx && mx < bx + bw && my >= iy && my < iy + ITEM_H && open;
            if (over) Draw.fill(ctx, bx + 1, iy, bx + bw - 1, iy + ITEM_H, Theme.alpha(t.accent, 0.4f));
            boolean sel = i == getter.getAsInt();
            Draw.text(ctx, tr, options[i], bx + 6, iy + 4, sel ? t.accent2 : Theme.TEXT);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        // click inside the open list -> choose
        if (open) {
            int bw = Math.min(110, w / 2 - 8), bx = x + w - bw - 8, ly = y + h - 6;
            if (mx >= bx && mx < bx + bw && my >= ly + 1 && my < ly + 1 + options.length * ITEM_H) {
                int idx = (int) ((my - ly - 1) / ITEM_H);
                if (idx >= 0 && idx < options.length) {
                    setter.accept(idx);
                    UIConfigManager.markChanged();
                    UISoundManager.play(UISound.CLICK);
                }
                close();
                return true;
            }
        }
        if (contains(mx, my)) {
            if (!isEnabled()) {
                UISoundManager.play(UISound.ERROR);
                return true;
            }
            open = !open;
            expand.to(open ? 1f : 0f, UIAnimationManager.DROPDOWN_MS);
            UISoundManager.play(UISound.CLICK);
            return true;
        }
        if (open) { // click elsewhere closes it and is consumed
            close();
            return true;
        }
        return false;
    }
}
