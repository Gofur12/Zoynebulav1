package zoyynebula.optimization;

/** Pure fog-distance calculation shared by the renderer hook and its tests. */
public final class FogQualityMath {
    private FogQualityMath() {}

    /**
     * Returns a safe clear-air fog end distance. Invalid input leaves vanilla unchanged.
     * The multiplier is clamped to 1..2 so this feature can extend, but never shorten,
     * the vanilla clear-air range or produce an effectively infinite fog distance.
     */
    public static float adjustedEnd(float start, float end, float requestedMultiplier) {
        if (!Float.isFinite(start) || !Float.isFinite(end) || end <= start) return end;
        if (!Float.isFinite(requestedMultiplier)) return end;
        float multiplier = Math.max(1.0f, Math.min(2.0f, requestedMultiplier));
        float adjusted = start + (end - start) * multiplier;
        return Float.isFinite(adjusted) && adjusted > start ? adjusted : end;
    }
}
