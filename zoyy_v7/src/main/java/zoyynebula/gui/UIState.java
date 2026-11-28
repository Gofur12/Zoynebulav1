package zoyynebula.gui;

import zoyynebula.config.UIConfigManager;

/** Runtime UI flags that are not part of the saved config. */
public final class UIState {
    /** True for this game session only (crash recovery or Shift+F12). */
    public static boolean sessionSafeMode = false;

    private UIState() {}

    /** Safe Mode: minimal visuals (no textures, no particles, no glow, no animation). */
    public static boolean safe() {
        return sessionSafeMode || UIConfigManager.get().safeMode;
    }

    /** Heavy decorative effects (starfield, nebula particles, background texture) allowed? */
    public static boolean effectsAllowed() {
        return !safe() && UIConfigManager.get().backgroundEffects;
    }

    /** Moving effects allowed? Reduce Motion freezes them (stars stay static or are hidden). */
    public static boolean motionAllowed() {
        return effectsAllowed() && !UIConfigManager.get().reduceMotion;
    }
}
