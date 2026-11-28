package zoyynebula.gui;

import net.minecraft.client.gui.DrawContext;

import java.util.Random;

/**
 * Menu backdrop: dim layer, optional nebula texture, starfield and drifting nebula blobs.
 * Fixed-size arrays and no per-frame allocation. Everything decorative is skipped in Safe Mode or
 * when Background Effects are off; Reduce Motion keeps the stars but freezes them.
 */
public final class BackgroundRenderer {
    private static final int STARS = 90;
    private static final int BLOBS = 10;

    private final float[] sx = new float[STARS], sy = new float[STARS], sv = new float[STARS], sp = new float[STARS];
    private final float[] bx = new float[BLOBS], by = new float[BLOBS], br = new float[BLOBS], bv = new float[BLOBS];
    private final boolean[] bBlue = new boolean[BLOBS];
    private long last = System.nanoTime();

    public BackgroundRenderer() {
        Random r = new Random(1127);
        for (int i = 0; i < STARS; i++) {
            sx[i] = r.nextFloat();
            sy[i] = r.nextFloat();
            sv[i] = 0.004f + r.nextFloat() * 0.012f; // fraction of screen width per second
            sp[i] = r.nextFloat() * 6.28f;
        }
        for (int i = 0; i < BLOBS; i++) {
            bx[i] = r.nextFloat();
            by[i] = r.nextFloat();
            br[i] = 30 + r.nextFloat() * 50;
            bv[i] = 0.002f + r.nextFloat() * 0.004f;
            bBlue[i] = r.nextBoolean();
        }
    }

    public void render(DrawContext ctx, int w, int h, float transparency) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        Theme t = Theme.current();

        Draw.fill(ctx, 0, 0, w, h, Theme.alpha(t.bg, 0.55f + 0.45f * transparency));
        if (!UIState.effectsAllowed()) return;

        boolean moving = UIState.motionAllowed();
        if (!TextureAssets.draw(ctx, TextureAssets.BACKGROUND, 0, 0, w, h, 512, 288, Theme.alpha(0xFFFFFFFF, 0.45f))) {
            // fallback when the texture is missing: soft gradient bands
            Draw.fill(ctx, 0, 0, w, h / 3, Theme.alpha(t.accent, 0.05f));
            Draw.fill(ctx, 0, h * 2 / 3, w, h, Theme.alpha(t.accent2, 0.05f));
        }

        if (UIConfigNebula()) {
            for (int i = 0; i < BLOBS; i++) {
                if (moving) {
                    bx[i] += bv[i] * dt;
                    if (bx[i] > 1.15f) bx[i] = -0.15f;
                }
                int cx = Math.round(bx[i] * w), cy = Math.round(by[i] * h), rr = Math.round(br[i]);
                int col = bBlue[i] ? t.accent2 : t.accent;
                Draw.fill(ctx, cx - rr, cy - rr / 2, cx + rr, cy + rr / 2, Theme.alpha(col, 0.025f));
                Draw.fill(ctx, cx - rr * 2 / 3, cy - rr / 3, cx + rr * 2 / 3, cy + rr / 3, Theme.alpha(col, 0.035f));
                Draw.fill(ctx, cx - rr / 3, cy - rr / 6, cx + rr / 3, cy + rr / 6, Theme.alpha(col, 0.045f));
            }
        }

        if (zoyynebula.config.UIConfigManager.get().starfield) {
            float time = now / 1e9f;
            for (int i = 0; i < STARS; i++) {
                if (moving) {
                    sx[i] -= sv[i] * dt;
                    if (sx[i] < 0) {
                        sx[i] += 1f;
                        sy[i] = (sy[i] + 0.37f) % 1f;
                    }
                }
                float tw = moving ? 0.55f + 0.45f * (float) Math.sin(time * 1.5f + sp[i]) : 0.8f;
                int x = Math.round(sx[i] * w), y = Math.round(sy[i] * h);
                int size = sp[i] > 5.4f ? 2 : 1;
                Draw.fill(ctx, x, y, x + size, y + size, Theme.alpha(Theme.TEXT, 0.75f * tw));
            }
        }
    }

    private static boolean UIConfigNebula() {
        return zoyynebula.config.UIConfigManager.get().nebulaParticles;
    }
}
