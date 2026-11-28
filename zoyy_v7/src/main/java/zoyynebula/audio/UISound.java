package zoyynebula.audio;

/** The 11 UI sounds. {@code id} matches sounds.json and the .ogg file name. */
public enum UISound {
    HOVER("ui_hover", Group.HOVER, 45),
    CLICK("ui_click", Group.CLICK, 30),
    TOGGLE_ON("ui_toggle_on", Group.TOGGLE, 30),
    TOGGLE_OFF("ui_toggle_off", Group.TOGGLE, 30),
    PAGE_OPEN("ui_page_open", Group.TRANSITION, 120),
    PAGE_CLOSE("ui_page_close", Group.TRANSITION, 120),
    SLIDER("ui_slider", Group.CLICK, 70),            // rate limited: very quiet tick, at most ~14/s
    SUCCESS("ui_success", Group.NOTIFICATION, 150),
    ERROR("ui_error", Group.NOTIFICATION, 150),
    NOTIFICATION("ui_notification", Group.NOTIFICATION, 150),
    PROFILE_SELECT("ui_profile_select", Group.CLICK, 150);

    public enum Group { HOVER, CLICK, TOGGLE, TRANSITION, NOTIFICATION }

    public final String id;
    public final Group group;
    /** Minimum milliseconds between two plays of this sound (anti-spam). */
    public final int minIntervalMs;

    UISound(String id, Group group, int minIntervalMs) {
        this.id = id;
        this.group = group;
        this.minIntervalMs = minIntervalMs;
    }

    public boolean isTransition() {
        return group == Group.TRANSITION;
    }
}
