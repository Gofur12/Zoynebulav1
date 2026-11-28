package zoyynebula.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.animation.UIAnimationManager;
import zoyynebula.animation.UIAnimationManager.Anim;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;

/** Base class for the custom UI controls. Coordinates are in the menu's virtual (scaled) space. */
public abstract class NebulaWidget {
    public int x, y, w, h;
    /** Layout position before page scrolling is applied. */
    public int baseY;
    /** False when scrolled out of the viewport: not drawn and not clickable. */
    public boolean visible = true;
    public String tooltip;

    protected final Anim hover = new Anim(0);
    protected final Anim press = new Anim(0);
    private boolean wasHover = false;

    public void place(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.baseY = y;
        this.w = w;
        this.h = h;
    }

    public boolean contains(double mx, double my) {
        return visible && mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public boolean isEnabled() {
        return true;
    }

    /** Updates hover animation and plays the hover tick when the pointer enters the widget. */
    protected void updateHover(int mx, int my, boolean blocked) {
        boolean over = !blocked && isEnabled() && contains(mx, my);
        if (over != wasHover) {
            hover.to(over ? 1f : 0f, UIAnimationManager.HOVER_MS);
            if (over) UISoundManager.play(UISound.HOVER);
            wasHover = over;
        }
    }

    public boolean isHovered() {
        return wasHover;
    }

    /** @param blocked true when something (an open dropdown) covers the pointer position */
    public abstract void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked);

    public boolean mouseClicked(double mx, double my, int button) {
        return false;
    }

    /** Keyboard input for focused custom widgets. */
    public boolean keyPressed(int key) { return false; }

    /** Text input is separate from key presses in Minecraft 1.21.11. */
    public boolean charTyped(CharInput input) { return false; }

    public boolean mouseReleased(double mx, double my, int button) {
        return false;
    }

    public boolean mouseDragged(double mx, double my, int button) {
        return false;
    }

    /** Drawn after all widgets (dropdown lists). */
    public void renderOverlay(DrawContext ctx, TextRenderer tr, int mx, int my) {}
}
