package zoyynebula.license;

/** Single source of truth for Premium entitlements. Call isUnlocked at the point of use. */
public final class PremiumAccess {
    private PremiumAccess() {}

    public static boolean isUnlocked(PremiumFeature feature) {
        return feature != null && LicenseManager.isPremium();
    }

    public static boolean require(PremiumFeature feature) {
        return isUnlocked(feature);
    }

    public static String lockLabel(PremiumFeature feature) {
        return isUnlocked(feature) ? "PREMIUM ACCESS" : "PREMIUM LOCKED";
    }
}
