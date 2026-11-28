package zoyynebula.gui;

/** The nine pages, in sidebar order. {@code icon} indexes {@link Icons}. */
public enum PageId {
    HOME("HOME", 0),
    PERFORMANCE("PERFORMANCE", 1),
    GRAPHICS("GRAPHICS", 2),
    MEMORY("MEMORY", 3),
    CPU_SYSTEM("CPU & SYSTEM", 4),
    PROFILES("PROFILES", 5),
    SOUND("SOUND & EFFECTS", 6),
    APPEARANCE("APPEARANCE", 7),
    ABOUT("ABOUT", 8),
    PREMIUM("PREMIUM", 9);

    public final String title;
    public final int icon;

    PageId(String title, int icon) {
        this.title = title;
        this.icon = icon;
    }
}
