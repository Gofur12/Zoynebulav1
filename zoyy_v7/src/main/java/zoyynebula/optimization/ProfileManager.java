package zoyynebula.optimization;

import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfig.ProfileSnapshot;
import zoyynebula.config.UIConfigManager;

/**
 * Seven profiles. POTATO..ULTRA apply real vanilla options through {@link VanillaSettings};
 * CUSTOM applies the snapshot the user saved. The first apply captures the player's original
 * settings so Restore can put them back.
 */
public final class ProfileManager {
    public enum Profile {
        POTATO("Lowest possible load for very weak PCs.",
                new ProfileSnapshot(6, 5, 60, "MINIMAL", "OFF", false, 0.5, "FAST")),
        LOW("Smooth FPS on low-end hardware.",
                new ProfileSnapshot(8, 6, 90, "DECREASED", "OFF", false, 0.75, "FAST")),
        BALANCED("Good looks and good FPS for most PCs.",
                new ProfileSnapshot(12, 8, 144, "DECREASED", "FAST", true, 1.0, "FANCY")),
        HIGH("Longer view, full particles. Needs a decent GPU.",
                new ProfileSnapshot(16, 10, 200, "ALL", "FANCY", true, 1.25, "FANCY")),
        EXTREME("Very long view distance for strong PCs.",
                new ProfileSnapshot(24, 12, FPS(), "ALL", "FANCY", true, 2.0, "FANCY")),
        ULTRA("Maximum distances. Heavy on CPU, GPU and RAM.",
                new ProfileSnapshot(32, 16, FPS(), "ALL", "FANCY", true, 3.0, "FANCY")),
        /**
         * For phones (Helio G81 class and weaker, via a Fabric-capable Android launcher). Minimum distances,
         * everything decorative off, and a 40 FPS cap: a lower fixed cap gives steadier frames than chasing 60
         * and dropping. It only changes vanilla options; real culling modules are still PHASE 2.
         */
        SUPER_PERFORMANCE("SUPER EXTREME PERF: lowest load for phones / very weak PCs. Short view, no extras, 40 FPS cap.",
                new ProfileSnapshot(3, 5, 40, "MINIMAL", "OFF", false, 0.5, "FAST").light(0, 0, false, false)),
        CUSTOM("Your own saved settings.", null);

        public final String description;
        private final ProfileSnapshot snapshot;

        Profile(String description, ProfileSnapshot snapshot) {
            this.description = description;
            this.snapshot = snapshot;
        }

        public ProfileSnapshot snapshot() {
            return this == CUSTOM ? UIConfigManager.get().customProfile : snapshot;
        }

        public String summary() {
            ProfileSnapshot s = snapshot();
            if (s == null) return "No custom profile saved yet.";
            return "View " + s.viewDistance + " | Sim " + s.simulationDistance + " | "
                    + (s.maxFps >= VanillaSettings.FPS_UNLIMITED ? "Unlimited FPS" : s.maxFps + " FPS")
                    + " | Particles " + s.particles.toLowerCase();
        }
    }

    private static int FPS() {
        return VanillaSettings.FPS_UNLIMITED;
    }

    private ProfileManager() {}

    /** @return false if the profile cannot be applied (e.g. CUSTOM with nothing saved). */
    public static boolean apply(Profile p) {
        ProfileSnapshot s = p.snapshot();
        if (s == null) return false;
        UIConfig c = UIConfigManager.get();
        if (c.originalSettings == null) c.originalSettings = VanillaSettings.capture();
        VanillaSettings.apply(s);
        c.activeProfile = p.name();
        c.profileModified = false;
        UIConfigManager.markChanged();
        return true;
    }

    /** Puts back the vanilla values captured before the first profile was applied. */
    public static boolean restoreOriginal() {
        UIConfig c = UIConfigManager.get();
        if (c.originalSettings == null) return false;
        VanillaSettings.apply(c.originalSettings);
        c.activeProfile = "NONE";
        c.profileModified = false;
        UIConfigManager.markChanged();
        return true;
    }

    public static void saveCustom() {
        UIConfig c = UIConfigManager.get();
        if (c.originalSettings == null) c.originalSettings = VanillaSettings.capture();
        c.customProfile = VanillaSettings.capture();
        c.activeProfile = Profile.CUSTOM.name();
        c.profileModified = false;
        UIConfigManager.markChanged();
    }

    /** Called when the player edits a vanilla option by hand after applying a profile. */
    public static void markModified() {
        UIConfig c = UIConfigManager.get();
        if (!c.profileModified) {
            c.profileModified = true;
            UIConfigManager.markChanged();
        }
    }

    public static Profile active() {
        try {
            return Profile.valueOf(UIConfigManager.get().activeProfile);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static String statusText() {
        Profile p = active();
        if (p == null) return "No profile applied";
        return UIConfigManager.get().profileModified ? "Modified since applied" : "Applied";
    }
}
