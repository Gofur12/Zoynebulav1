package zoyynebula.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.gui.Draw;
import zoyynebula.gui.Theme;

/** Small keyboard-driven key field for the custom Nebula UI. */
public final class LicenseKeyInput extends NebulaWidget {
    private final StringBuilder value = new StringBuilder();
    private boolean focused;

    public String value() { return value.toString(); }
    public void clear() { value.setLength(0); }

    @Override
    public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
        updateHover(mx, my, blocked);
        Theme t = Theme.current();
        Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.95f));
        Draw.border(ctx, x, y, w, h, Theme.alpha(focused ? t.accent2 : t.accent, focused ? 0.95f : 0.45f));
        String shown = value.length() == 0 ? "ZN-XXXX-XXXX-XXXX-XXXX" : value.toString();
        Draw.text(ctx, tr, Draw.fit(tr, shown, w - 12), x + 6, y + (h - 8) / 2, value.length() == 0 ? Theme.TEXT_DIM : Theme.TEXT);
        if (focused && (System.currentTimeMillis() / 500) % 2 == 0) {
            int cx = x + 6 + tr.getWidth(Draw.fit(tr, shown, w - 12));
            Draw.fill(ctx, Math.min(cx, x + w - 5), y + 5, Math.min(cx + 1, x + w - 4), y + h - 5, t.accent2);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !contains(mx, my)) { focused = false; return false; }
        focused = true;
        return true;
    }

    @Override
    public boolean keyPressed(int key) {
        if (!focused) return false;
        if (key == 259 || key == 261) { // GLFW backspace / delete
            if (value.length() > 0) value.deleteCharAt(value.length() - 1);
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (!focused || !input.isValidChar() || value.length() >= 23) return false;
        String typed = input.asString().toUpperCase(java.util.Locale.ROOT);
        for (int i = 0; i < typed.length(); i++) {
            char c = typed.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-') {
                value.append(c);
                if (value.length() >= 23) break;
            }
        }
        return true;
    }
}    private static char keyToChar(int key) {
        if (key >= 65 && key <= 90) return (char) key;
        if (key >= 48 && key <= 57) return (char) key;
        if (key == 45) return '-';
        return 0;
    }
}
