package zoyynebula.config;

/** Plain data object persisted as JSON (config/zoyynebula.json). Defaults match the spec. */
public final class UIConfig {
    public int version = 1;

    // ---- Sound & Effects
    public boolean uiSounds = true;
    public boolean hoverSounds = true;
    public boolean transitionSounds = true;
    public boolean ambientSound = false; // legacy compatibility
    public boolean ambientSoundEnabled = false;
    public float masterVolume = 0.70f;
    public float hoverVolume = 0.80f;
    public float clickVolume = 0.90f;
    public float toggleVolume = 0.90f;
    public float transitionVolume = 0.80f;
    public float notificationVolume = 0.90f;

    // ---- Appearance
    public String theme = "COSMIC_PURPLE"; // COSMIC_PURPLE | NEBULA_BLUE | DEEP_SPACE
    public float uiScale = 1.0f;           // 0.75 .. 1.5
    public float transparency = 0.88f;     // 0.5 .. 1.0 (panel opacity)
    public float animationSpeed = 1.0f;    // 0.5 .. 2.0
    public boolean backgroundEffects = true;
    public boolean nebulaParticles = true;
    public boolean starfield = true;
    public boolean reduceMotion = false;
    public boolean safeMode = false;

    /** Set true right before the menu opens and cleared after the first good frame. Crash recovery. */
    public boolean menuOpenInProgress = false;

    // ---- Optimization
    public boolean optimizationEnabled = true;
    public boolean frameTimeMonitoring = true;
    public boolean backgroundPerformanceMode = false;
    public int backgroundFpsCap = 15;
    public boolean dynamicFpsEnabled = false;
    public int dynamicMenuFpsCap = 30;
    public boolean particleReductionEnabled = false;
    public boolean entityCullingEnabled = false;
    public boolean blockEntityCullingEnabled = false;
    // Premium feature controls (the runtime controller restores the player's original options).
    public boolean animationOptimizationEnabled = false;
    public boolean chunkRenderingEnabled = false;
    public boolean animationQualityEnabled = false;
    public boolean visualEffectsEnabled = false;
    public boolean fogQualityEnabled = false;
    /** Multiplier for clear-air render fog end distance; 1.0 = vanilla, 2.0 = twice the range. */
    public float fogDistanceMultiplier = 1.20f;

    // ---- Profiles
    public String activeProfile = "NONE"; // NONE until the user applies one
    public boolean profileModified = false;
    public ProfileSnapshot customProfile = null;
    public ProfileSnapshot originalSettings = null; // vanilla values captured before the first apply

    /** Subset of vanilla options that profiles control. Strings keep the file human-editable. */
    public static final class ProfileSnapshot {
        public int viewDistance = 12;
        public int simulationDistance = 8;
        public int maxFps = 144;          // 260 = unlimited
        public String particles = "DECREASED"; // ALL | DECREASED | MINIMAL
        public String clouds = "FAST";         // OFF | FAST | FANCY
        public boolean smoothLighting = true;
        public double entityDistance = 1.0;
        public String graphics = "FANCY";      // FAST | FANCY | FABULOUS
        // extra "weight" options (defaults = vanilla, so old config files keep working)
        public int biomeBlend = 2;             // 0..7
        public int mipmapLevels = 4;           // 0..4
        public boolean entityShadows = true;
        public boolean viewBobbing = true;

        public ProfileSnapshot() {}

        /** Fluent setter for the extra options. */
        public ProfileSnapshot light(int biomeBlend, int mipmapLevels, boolean entityShadows, boolean viewBobbing) {
            this.biomeBlend = biomeBlend;
            this.mipmapLevels = mipmapLevels;
            this.entityShadows = entityShadows;
            this.viewBobbing = viewBobbing;
            return this;
        }

        public ProfileSnapshot(int vd, int sd, int fps, String particles, String clouds,
                               boolean ao, double entity, String graphics) {
            this.viewDistance = vd;
            this.simulationDistance = sd;
            this.maxFps = fps;
            this.particles = particles;
            this.clouds = clouds;
            this.smoothLighting = ao;
            this.entityDistance = entity;
            this.graphics = graphics;
        }
    }
}
