package zoyynebula.license;

/** Central entitlement identifiers for every planned Premium feature. */
public enum PremiumFeature {
    CUSTOM_COSMIC_SKY("Custom Cosmic Sky"),
    ENTITY_CULLING("Entity Culling"),
    BLOCK_ENTITY_CULLING("Block Entity Culling"),
    PARTICLE_REDUCTION("Particle Reduction"),
    ANIMATION_OPTIMIZATION("Animation Optimization"),
    CHUNK_RENDERING("Chunk Rendering Optimization"),
    DYNAMIC_FPS("Dynamic FPS"),
    AMBIENT_SOUND("Ambient Sound"),
    FOG_QUALITY("Fog Quality"),
    ANIMATION_QUALITY("Animation Quality"),
    VISUAL_EFFECTS("Visual Effects");

    private final String displayName;
    PremiumFeature(String displayName) { this.displayName = displayName; }
    public String displayName() { return displayName; }
}
