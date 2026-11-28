package zoyynebula.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.animation.UIAnimationManager;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.Draw;
import zoyynebula.gui.Theme;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * A settings row: label + description + animated ON/OFF switch.
 * If {@code lockedReason} is set the row is shown greyed out with a badge instead of a switch, so a
 * control that is not implemented can never look functional.
 */
public class NebulaToggle extends NebulaWidget {
    public static final int HEIGHT = 32;

    private final String label, description;
    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;
    private final String lockedReason;     // null = functional
    private final String lockedBadge;      // e.g. "PHASE 2"
    private final KnobState knob = new KnobState();

    private static final class KnobState {
        final UIAnimationManager.Anim v = new UIAnimationManager.Anim(0);
        boolean init = false;
    }

    /** Functional toggle. */
    public NebulaToggle(String label, String description, String tooltip, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.label = label;
        this.description = description;
        this.tooltip = tooltip;
        this.getter = getter;
        this.setter = setter;
        this.lockedReason = null;
        this.lockedBadge = null;
    }

    /** Locked (unsupported / not yet implemented) row. */
    public NebulaToggle(String label, String description, String badge, String reason) {
        this.label = label;
        this.description = description;
        this.tooltip = reason;
        this.getter = () -> false;
        this.setter = v -> {};
        this.lockedReason = reason;
        this.lockedBadge = badge;
    }

    @Override
    public boolean isEnabled() {
        return lockedReason == null;
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
        updateHover(mx, my, blocked);
        Theme t = Theme.current();
        boolean on = getter.getAsBoolean();
        if (!knob.init) {
            knob.v.snap(on ? 1 : 0);
            knob.init = true;
        } else if (knob.v.target() != (on ? 1f : 0f)) {
            knob.v.to(on ? 1f : 0f, UIAnimationManager.TOGGLE_MS);
        }
        float k = knob.v.get();
        float hv = hover.get();

        Draw.panel(ctx, x, y, w, h - 2, Theme.lerp(Theme.alpha(t.panel, 0.9f), t.panelHi, hv));
        if (hv > 0.02f) Draw.fill(ctx, x, y + 2, x + 2, y + h - 4, Theme.alpha(t.accent, hv));

        int textCol = isEnabled() ? Theme.TEXT : Theme.TEXT_DIM;
        int textW = w - 70;
        Draw.text(ctx, tr, Draw.fit(tr, label, textW), x + 8, y + 5, textCol);
        Draw.text(ctx, tr, Draw.fit(tr, description, textW), x + 8, y + 17, Theme.TEXT_DIM);

        if (!isEnabled()) {
            int bw = tr.getWidth(lockedBadge) + 8;
            Draw.panel(ctx, x + w - bw - 8, y + 8, bw, 13, Theme.alpha(Theme.WARN, 0.18f));
            Draw.border(ctx, x + w - bw - 8, y + 8, bw, 13, Theme.alpha(Theme.WARN, 0.6f));
            Draw.text(ctx, tr, lockedBadge, x + w - bw - 4, y + 11, Theme.WARN);
            return;
        }

        // switch: 30 x 14 track, knob slides, colour blends between OFF (dim) and ON (accent)
        int tx = x + w - 38, ty = y + 8;
        int track = Theme.lerp(0xFF3A3552, t.accent, k);
        Draw.glow(ctx, tx, ty, 30, 14, t.accent, k * 0.7f);
        Draw.panel(ctx, tx, ty, 30, 14, track);
        int kx = tx + 2 + Math.round(16 * k);
        Draw.panel(ctx, kx, ty + 2, 10, 10, Theme.lerp(0xFFB9B2D6, 0xFFFFFFFF, k));
        Draw.textRight(ctx, tr, on ? "ON" : "OFF", tx - 6, y + 12, on ? Theme.SUCCESS : Theme.TEXT_DIM);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !contains(mx, my)) return false;
        if (!isEnabled()) {
            UISoundManager.play(UISound.ERROR);
            return true;
        }
        boolean next = !getter.getAsBoolean();
        setter.accept(next);
        UIConfigManager.markChanged();
        UISoundManager.play(next ? UISound.TOGGLE_ON : UISound.TOGGLE_OFF);
        return true;
    }
}
