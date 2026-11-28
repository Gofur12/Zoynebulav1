package zoyynebula.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.animation.UIAnimationManager;
import zoyynebula.animation.UIAnimationManager.Anim;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;

import java.util.function.Consumer;

/** Left navigation bar: logo, 9 items with unique icons, hover/press/selection animation. */
public final class NavigationSidebar {
    public static final int WIDTH = 108;

    private final PageId[] items = PageId.values();
    private final Anim[] hover = new Anim[items.length];
    private final Anim[] press = new Anim[items.length];
    private final Anim selectedY = new Anim(0);
    private final Consumer<PageId> onSelect;
    private PageId selected = PageId.HOME;
    private int hoverIndex = -1;
    private int pressIndex = -1;
    private int x, y, w, h, itemH, firstY;

    public NavigationSidebar(Consumer<PageId> onSelect) {
        this.onSelect = onSelect;
        for (int i = 0; i < items.length; i++) {
            hover[i] = new Anim(0);
            press[i] = new Anim(0);
        }
    }

    public void layout(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.firstY = y + 40;
        this.itemH = Math.max(15, Math.min(22, (h - 46) / items.length));
        selectedY.snap(firstY + selected.ordinal() * itemH);
    }

    public void setSelected(PageId id) {
        if (id == selected) return;
        selected = id;
        selectedY.to(firstY + id.ordinal() * itemH, UIAnimationManager.SIDEBAR_MS);
    }

    public PageId selected() {
        return selected;
    }

    private int indexAt(double mx, double my) {
        if (mx < x || mx >= x + w || my < firstY) return -1;
        int i = (int) ((my - firstY) / itemH);
        return i >= 0 && i < items.length ? i : -1;
    }

    public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
        Theme t = Theme.current();
        Draw.fill(ctx, x, y, x + w, y + h, Theme.alpha(t.panel, 0.95f));
        Draw.fill(ctx, x + w - 1, y, x + w, y + h, Theme.alpha(t.accent, 0.25f));

        // logo area (texture with fallback)
        if (!TextureAssets.draw(ctx, TextureAssets.LOGO, x + 6, y + 6, 26, 26, 128, 128, 0xFFFFFFFF)) {
            Draw.glow(ctx, x + 10, y + 10, 18, 18, t.accent, 0.8f);
            Draw.panel(ctx, x + 10, y + 10, 18, 18, Theme.alpha(t.accent, 0.8f));
            Draw.textCentered(ctx, tr, "Z", x + 19, y + 15, Theme.TEXT);
        }
        Draw.textShadow(ctx, tr, "ZOYY", x + 36, y + 9, Theme.TEXT);
        Draw.text(ctx, tr, "NEBULA", x + 36, y + 20, t.accent2);

        // selection bar slides between items
        float sy = selectedY.get();
        Draw.panel(ctx, x + 4, Math.round(sy), w - 8, itemH - 1, Theme.alpha(t.accent, 0.28f));
        Draw.fill(ctx, x + 4, Math.round(sy) + 2, x + 6, Math.round(sy) + itemH - 3, t.accent);

        int over = blocked ? -1 : indexAt(mx, my);
        if (over != hoverIndex) {
            if (hoverIndex >= 0) hover[hoverIndex].to(0f, UIAnimationManager.HOVER_MS);
            if (over >= 0) {
                hover[over].to(1f, UIAnimationManager.HOVER_MS);
                UISoundManager.play(UISound.HOVER);
            }
            hoverIndex = over;
        }

        for (int i = 0; i < items.length; i++) {
            int iy = firstY + i * itemH;
            float hv = hover[i].get(), pr = press[i].get();
            boolean sel = items[i] == selected;
            if (hv > 0.02f && !sel) Draw.fill(ctx, x + 4, iy, x + w - 4, iy + itemH - 1, Theme.alpha(t.accent, 0.12f * hv));
            int shift = Math.round(hv * 2) - Math.round(pr * 1); // hover nudges right, press nudges back
            int col = sel ? Theme.TEXT : Theme.lerp(Theme.TEXT_DIM, Theme.TEXT, hv);
            Icons.draw(ctx, items[i].icon, x + 10 + shift, iy + (itemH - 10) / 2, sel ? t.accent2 : col);
            Draw.text(ctx, tr, items[i].title, x + 26 + shift, iy + (itemH - 8) / 2, col);
        }

        Draw.text(ctx, tr, "F12 close | ESC back", x + 6, y + h - 11, Theme.alpha(Theme.TEXT_DIM, 0.7f));
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        int i = indexAt(mx, my);
        if (i < 0) return mx >= x && mx < x + w && my >= y && my < y + h; // swallow clicks on the bar
        pressIndex = i;
        press[i].to(1f, UIAnimationManager.PRESS_MS);
        return true;
    }

    public boolean mouseReleased(double mx, double my, int button) {
        if (pressIndex < 0) return false;
        int i = pressIndex;
        pressIndex = -1;
        press[i].to(0f, UIAnimationManager.PRESS_MS);
        if (indexAt(mx, my) == i && items[i] != selected) {
            UISoundManager.play(UISound.CLICK);
            onSelect.accept(items[i]);
        }
        return true;
    }
}
