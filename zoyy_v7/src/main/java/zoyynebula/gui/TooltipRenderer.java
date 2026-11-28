package zoyynebula.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.animation.UIAnimationManager;
import zoyynebula.animation.UIAnimationManager.Anim;

import java.util.ArrayList;
import java.util.List;

/**
 * Delayed, word-wrapped tooltip that is clamped to the screen so it can never overflow.
 * Call {@link #hover(Object, String)} every frame with whatever is under the pointer.
 */
public final class TooltipRenderer {
    private static final long DELAY_MS = 450;
    private static final int MAX_W = 170;

    private Object target;
    private long since;
    private String cachedText;
    private final List<String> lines = new ArrayList<>();
    private final Anim fade = new Anim(0);

    public void hover(Object owner, String text) {
        if (owner != target || text == null) {
            target = text == null ? null : owner;
            since = System.currentTimeMillis();
            if (text == null) fade.snap(0);
        }
        if (text != null && !text.equals(cachedText)) {
            cachedText = null; // force re-wrap
        }
        if (text != null && cachedText == null) cachedText = text;
    }

    public void clear() {
        target = null;
        cachedText = null;
        fade.snap(0);
    }

    public void render(DrawContext ctx, TextRenderer tr, int mx, int my, int screenW, int screenH) {
        if (target == null || cachedText == null) return;
        if (System.currentTimeMillis() - since < DELAY_MS) return;
        fade.to(1f, UIAnimationManager.FADE_MS);

        lines.clear();
        wrap(tr, cachedText);
        int w = 0;
        for (String l : lines) w = Math.max(w, tr.getWidth(l));
        w += 10;
        int h = lines.size() * 10 + 8;

        int x = mx + 10, y = my + 12;
        if (x + w > screenW - 4) x = mx - w - 6;       // flip to the left of the pointer
        if (x < 4) x = 4;
        if (y + h > screenH - 4) y = my - h - 6;       // flip above the pointer
        if (y < 4) y = 4;

        float prev = Draw.alpha;
        Draw.alpha = prev * fade.get();
        Theme t = Theme.current();
        Draw.panel(ctx, x, y, w, h, 0xF0100C20);
        Draw.border(ctx, x, y, w, h, Theme.alpha(t.accent, 0.8f));
        for (int i = 0; i < lines.size(); i++) Draw.text(ctx, tr, lines.get(i), x + 5, y + 5 + i * 10, Theme.TEXT);
        Draw.alpha = prev;
    }

    private void wrap(TextRenderer tr, String text) {
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (tr.getWidth(test) > MAX_W && line.length() > 0) {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
            } else {
                line.setLength(0);
                line.append(test);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
    }
}
