package zoyynebula.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.Draw;
import zoyynebula.gui.Theme;

import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;

/**
 * Draggable slider with a numeric readout. Plays a very quiet tick whenever the value steps
 * (the sound manager rate-limits it). With {@link #commitOnRelease()} the value is only applied when
 * the mouse is released (used for UI Scale, which would otherwise move the slider under the cursor).
 */
public class NebulaSlider extends NebulaWidget {
    public static final int HEIGHT = 32;

    private final String label;
    private final double min, max, step;
    private final DoubleSupplier getter;
    private final Consumer<Double> setter;
    private final DoubleFunction<String> format;
    private final Runnable onChange;      // extra hook, may be null
    private boolean dragging = false;
    private boolean deferred = false;
    private double pending;
    private double lastStepped = Double.NaN;
    private String lockedReason = null;

    public NebulaSlider(String label, String tooltip, double min, double max, double step,
                        DoubleSupplier getter, Consumer<Double> setter, DoubleFunction<String> format, Runnable onChange) {
        this.label = label;
        this.tooltip = tooltip;
        this.min = min;
        this.max = max;
        this.step = step;
        this.getter = getter;
        this.setter = setter;
        this.format = format;
        this.onChange = onChange;
    }

    public NebulaSlider commitOnRelease() {
        this.deferred = true;
        return this;
    }

    /** Greys the slider out and shows why. */
    public NebulaSlider lock(String reason) {
        this.lockedReason = reason;
        this.tooltip = reason;
        return this;
    }

    @Override
    public boolean isEnabled() {
        return lockedReason == null;
    }

    private double shown() {
        return dragging && deferred ? pending : getter.getAsDouble();
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
        updateHover(mx, my, blocked && !dragging);
        Theme t = Theme.current();
        float hv = hover.get();
        double v = shown();
        float frac = (float) ((v - min) / (max - min));
        frac = Math.max(0f, Math.min(1f, frac));

        Draw.panel(ctx, x, y, w, h - 2, Theme.lerp(Theme.alpha(t.panel, 0.9f), t.panelHi, hv));
        Draw.text(ctx, tr, Draw.fit(tr, label, w / 2), x + 8, y + 5, isEnabled() ? Theme.TEXT : Theme.TEXT_DIM);
        Draw.textRight(ctx, tr, isEnabled() ? format.apply(v) : "unavailable", x + w - 8, y + 5,
                isEnabled() ? t.accent2 : Theme.TEXT_DIM);

        int tx = x + 8, tw = w - 16, ty = y + 21;
        Draw.fill(ctx, tx, ty, tx + tw, ty + 3, 0xFF2E2946);
        int fw = Math.round(tw * frac);
        if (isEnabled()) {
            Draw.fill(ctx, tx, ty, tx + fw, ty + 3, t.accent);
            Draw.glow(ctx, tx + fw - 3, ty - 2, 6, 7, t.accent, 0.6f + 0.4f * hv);
            Draw.panel(ctx, tx + fw - 3, ty - 2, 6, 7, Theme.TEXT);
        } else {
            Draw.fill(ctx, tx, ty, tx + fw, ty + 3, 0xFF4A4568);
        }
    }

    private double valueAt(double mx) {
        double f = (mx - (x + 8)) / (double) (w - 16);
        f = Math.max(0, Math.min(1, f));
        double raw = min + f * (max - min);
        double stepped = Math.round(raw / step) * step;
        return Math.max(min, Math.min(max, stepped));
    }

    private void update(double mx) {
        double v = valueAt(mx);
        if (v == lastStepped) return;
        lastStepped = v;
        UISoundManager.play(UISound.SLIDER);
        if (deferred) {
            pending = v;
        } else {
            setter.accept(v);
            UIConfigManager.markChanged();
            if (onChange != null) onChange.run();
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !contains(mx, my)) return false;
        if (!isEnabled()) {
            UISoundManager.play(UISound.ERROR);
            return true;
        }
        dragging = true;
        pending = getter.getAsDouble();
        lastStepped = Double.NaN;
        update(mx);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button) {
        if (!dragging) return false;
        update(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (!dragging) return false;
        dragging = false;
        if (deferred) {
            setter.accept(pending);
            UIConfigManager.markChanged();
            if (onChange != null) onChange.run();
        }
        return true;
    }
}
