package zoyynebula.animation;

import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.UIState;

/**
 * Time source + easing for every UI animation. One timestamp is captured per frame so all
 * animations in that frame agree, and {@link Anim} objects allocate nothing while rendering.
 *
 * Durations are configurable: Animation Speed divides them, Reduce Motion / Safe Mode make them 0
 * (instant). Base durations follow the spec ranges.
 */
public final class UIAnimationManager {
    public static final int HOVER_MS = 125;    // spec 100-150
    public static final int PRESS_MS = 100;    // spec 80-120
    public static final int PAGE_MS = 215;     // spec 180-250
    public static final int SIDEBAR_MS = 175;  // spec 150-200
    public static final int TOGGLE_MS = 150;   // spec 120-180
    public static final int FADE_MS = 200;     // spec 150-250
    public static final int DROPDOWN_MS = 160;

    private static long frameNanos = System.nanoTime();

    private UIAnimationManager() {}

    public static void beginFrame() {
        frameNanos = System.nanoTime();
    }

    public static long now() {
        return frameNanos;
    }

    /** Effective duration in ms after Animation Speed; 0 means "jump straight to the target". */
    public static int scaled(int baseMs) {
        UIConfig c = UIConfigManager.get();
        if (c.reduceMotion || UIState.safe()) return 0;
        return Math.max(1, Math.round(baseMs / Math.max(0.25f, c.animationSpeed)));
    }

    public static float easeOutCubic(float t) {
        float f = 1f - t;
        return 1f - f * f * f;
    }

    /** A float that eases toward a target. Reusable, allocation-free. */
    public static final class Anim {
        private float from, to;
        private long start;
        private int durMs;

        public Anim(float initial) {
            from = to = initial;
        }

        public void to(float target, int baseMs) {
            if (target == to) return;
            from = get();
            to = target;
            start = now();
            durMs = scaled(baseMs);
        }

        public void snap(float v) {
            from = to = v;
            durMs = 0;
        }

        public float get() {
            if (durMs <= 0) return to;
            float t = (now() - start) / (durMs * 1_000_000f);
            if (t >= 1f) return to;
            return from + (to - from) * easeOutCubic(t);
        }

        public float target() {
            return to;
        }

        public boolean running() {
            return durMs > 0 && (now() - start) < durMs * 1_000_000L;
        }
    }
}
