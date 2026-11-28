package zoyynebula.gui;

/** What a page may ask of the main screen. */
public interface PageHost {
    /** PROFILE shows like SUCCESS but plays the premium profile-select sound. */
    enum ToastKind { INFO, SUCCESS, ERROR, PROFILE }

    void navigate(PageId page);

    void toast(String message, ToastKind kind);
}
