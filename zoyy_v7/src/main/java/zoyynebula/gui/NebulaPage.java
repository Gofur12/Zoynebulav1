package zoyynebula.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import zoyynebula.gui.widget.NebulaDropdown;
import zoyynebula.gui.widget.NebulaWidget;

import java.util.ArrayList;
import java.util.List;

/**
 * One page of the client (Dashboard, Performance, ...). A page is a vertical list of widgets with
 * scrolling; MainClientScreen owns the real Minecraft Screen and forwards input here.
 * Pages are rebuilt on every layout (resize / UI scale change), so they must read state from the
 * config / vanilla settings, never keep their own copy.
 */
public abstract class NebulaPage {
    public interface Painter {
        void paint(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, int mx, int my);
    }

    private static final int GAP = 2;
    private static final int SCROLLBAR = 4;

    protected final PageHost host;
    protected final List<NebulaWidget> widgets = new ArrayList<>();
    protected int vx, vy, vw, vh;      // viewport
    private int cursorY;
    private int contentHeight;
    private float scroll = 0;

    protected NebulaPage(PageHost host) {
        this.host = host;
    }

    public abstract PageId id();

    /** Add widgets with addRow / addRowOf / addBlock / addGap. */
    protected abstract void build();

    /** Called once per frame before drawing, for pages that need to refresh cached text. */
    public void tick() {}

    public void layout(int x, int y, int w, int h) {
        vx = x;
        vy = y;
        vw = w;
        vh = h;
        widgets.clear();
        cursorY = y;
        build();
        contentHeight = cursorY - y;
        clampScroll();
    }

    // ------------------------------------------------------------- layout helpers
    private int rowWidth() {
        return vw - SCROLLBAR - 2;
    }

    protected <T extends NebulaWidget> T addRow(T widget, int height) {
        widget.place(vx, cursorY, rowWidth(), height);
        widgets.add(widget);
        cursorY += height + GAP;
        return widget;
    }

    protected void addRowOf(int height, NebulaWidget... items) {
        int gap = 4;
        int each = (rowWidth() - gap * (items.length - 1)) / items.length;
        for (int i = 0; i < items.length; i++) {
            items[i].place(vx + i * (each + gap), cursorY, each, height);
            widgets.add(items[i]);
        }
        cursorY += height + GAP;
    }

    protected void addGap(int px) {
        cursorY += px;
    }

    /** A self-drawn region (cards, graphs, text). */
    protected void addBlock(int height, Painter painter) {
        addRow(new NebulaWidget() {
            @Override
            public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
                painter.paint(ctx, tr, x, y, w, h, mx, my);
            }
        }, height);
    }

    protected void addSectionLabel(String text) {
        addBlock(14, (ctx, tr, x, y, w, h, mx, my) -> {
            Theme t = Theme.current();
            Draw.text(ctx, tr, text, x + 2, y + 4, t.accent2);
            int tw = tr.getWidth(text);
            Draw.fill(ctx, x + tw + 8, y + 8, x + w, y + 9, Theme.alpha(t.accent, 0.3f));
        });
    }

    // ------------------------------------------------------------- scrolling
    private void clampScroll() {
        float max = Math.max(0, contentHeight - vh);
        scroll = Math.max(0, Math.min(max, scroll));
    }

    public void scrolled(double amount) {
        closeDropdowns();
        scroll -= (float) (amount * 14);
        clampScroll();
    }

    public void closeDropdowns() {
        for (NebulaWidget w : widgets) if (w instanceof NebulaDropdown d) d.close();
    }

    public boolean hasOpenDropdown() {
        for (NebulaWidget w : widgets) if (w instanceof NebulaDropdown d && d.isExpanded()) return true;
        return false;
    }

    // ------------------------------------------------------------- rendering
    public void render(DrawContext ctx, TextRenderer tr, int mx, int my) {
        tick();
        int s = Math.round(scroll);
        boolean dropdownOpen = false;
        for (NebulaWidget w : widgets) {
            w.y = w.baseY - s;
            w.visible = w.y >= vy && w.y + w.h <= vy + vh;
            if (w instanceof NebulaDropdown d && d.isOpen()) dropdownOpen = true;
        }
        for (NebulaWidget w : widgets) {
            if (!w.visible) continue;
            boolean blocked = dropdownOpen && !(w instanceof NebulaDropdown d && d.isOpen());
            w.render(ctx, tr, mx, my, blocked);
        }
        for (NebulaWidget w : widgets) if (w.visible) w.renderOverlay(ctx, tr, mx, my);

        if (contentHeight > vh) { // scrollbar
            Theme t = Theme.current();
            int bx = vx + vw - SCROLLBAR;
            Draw.fill(ctx, bx, vy, bx + 2, vy + vh, Theme.alpha(Theme.TEXT, 0.06f));
            int th = Math.max(16, vh * vh / contentHeight);
            int ty = vy + Math.round((vh - th) * (scroll / (contentHeight - vh)));
            Draw.fill(ctx, bx, ty, bx + 2, ty + th, Theme.alpha(t.accent, 0.8f));
        }
    }

    /** Widget under the pointer (for tooltips), or null. */
    public NebulaWidget widgetAt(double mx, double my) {
        for (NebulaWidget w : widgets) if (w.tooltip != null && w.contains(mx, my)) return w;
        return null;
    }

    // ------------------------------------------------------------- input
    public boolean keyPressed(int key) {
        for (NebulaWidget w : widgets) if (w.keyPressed(key)) return true;
        return false;
    }

    public boolean charTyped(CharInput input) {
        for (NebulaWidget w : widgets) if (w.charTyped(input)) return true;
        return false;
    }

    public boolean mouseClicked(double mx, double my, int button) {
        for (NebulaWidget w : widgets) { // an open dropdown gets the click first
            if (w instanceof NebulaDropdown d && d.isExpanded()) return d.mouseClicked(mx, my, button);
        }
        for (NebulaWidget w : widgets) if (w.visible && w.mouseClicked(mx, my, button)) return true;
        return false;
    }

    public boolean mouseReleased(double mx, double my, int button) {
        boolean used = false;
        for (NebulaWidget w : widgets) used |= w.mouseReleased(mx, my, button);
        return used;
    }

    public boolean mouseDragged(double mx, double my, int button) {
        for (NebulaWidget w : widgets) if (w.mouseDragged(mx, my, button)) return true;
        return false;
    }
}
