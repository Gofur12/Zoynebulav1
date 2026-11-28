package zoyynebula.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.animation.UIAnimationManager;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.gui.Draw;
import zoyynebula.gui.Theme;

import java.util.function.BooleanSupplier;

/** Button with hover + press animation, click sound and optional "click again to confirm" safety. */
public class NebulaButton extends NebulaWidget {
    private String label;
    private final Runnable action;
    private boolean primary = false;
    private boolean confirm = false;
    private long confirmUntil = 0;
    private BooleanSupplier enabledWhen = () -> true;
    private UISound clickSound = UISound.CLICK;
    private boolean down = false;

    public NebulaButton(String label, String tooltip, Runnable action) {
        this.label = label;
        this.tooltip = tooltip;
        this.action = action;
    }

    public NebulaButton primary() {
        this.primary = true;
        return this;
    }

    /** The first click only arms the button (label changes); a second click within 3 s runs it. */
    public NebulaButton confirm() {
        this.confirm = true;
        return this;
    }

    public NebulaButton enabledWhen(BooleanSupplier s) {
        this.enabledWhen = s;
        return this;
    }

    public NebulaButton sound(UISound s) {
        this.clickSound = s;
        return this;
    }

    public void setLabel(String l) {
        this.label = l;
    }

    @Override
    public boolean isEnabled() {
        return enabledWhen.getAsBoolean();
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
        updateHover(mx, my, blocked);
        boolean on = isEnabled();
        boolean armed = confirm && System.currentTimeMillis() < confirmUntil;
        Theme t = Theme.current();
        float hv = hover.get(), pr = press.get();

        int base = primary ? Theme.alpha(t.accent, 0.35f) : t.panelHi;
        int fillCol = Theme.lerp(base, Theme.alpha(t.accent, 0.55f), hv);
        if (armed) fillCol = Theme.alpha(Theme.WARN, 0.45f);
        if (!on) fillCol = Theme.alpha(t.panelHi, 0.5f);

        int inset = Math.round(pr * 1.5f); // press feedback: button shrinks slightly
        int bx = x + inset, by = y + inset, bw = w - inset * 2, bh = h - inset * 2;
        if (on) Draw.glow(ctx, bx, by, bw, bh, t.accent, hv * 0.8f);
        Draw.panel(ctx, bx, by, bw, bh, fillCol);
        Draw.border(ctx, bx, by, bw, bh, Theme.alpha(armed ? Theme.WARN : t.accent, on ? 0.35f + 0.5f * hv : 0.15f));

        String text = armed ? "Click again to confirm" : label;
        int col = on ? Theme.TEXT : Theme.TEXT_DIM;
        Draw.textCentered(ctx, tr, Draw.fit(tr, text, bw - 6), x + w / 2, y + (h - 8) / 2, col);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !contains(mx, my) || !isEnabled()) return false;
        down = true;
        press.to(1f, UIAnimationManager.PRESS_MS);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (!down) return false;
        down = false;
        press.to(0f, UIAnimationManager.PRESS_MS);
        if (contains(mx, my) && isEnabled()) {
            if (confirm && System.currentTimeMillis() >= confirmUntil) {
                confirmUntil = System.currentTimeMillis() + 3000;
                UISoundManager.play(UISound.CLICK);
                return true;
            }
            confirmUntil = 0;
            if (clickSound != null) UISoundManager.play(clickSound); // null = the action plays its own sound
            action.run();
        }
        return true;
    }
}
