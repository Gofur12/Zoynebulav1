package zoyynebula.gui;

import zoyynebula.license.LicenseManager;
import zoyynebula.gui.widget.LicenseKeyInput;
import zoyynebula.gui.widget.NebulaButton;

/** License activation page. Network operations run asynchronously in LicenseManager. */
public final class PremiumScreen extends NebulaPage {
    private LicenseKeyInput keyInput;

    public PremiumScreen(PageHost host) { super(host); }

    @Override public PageId id() { return PageId.PREMIUM; }

    @Override protected void build() {
        addBlock(54, (ctx, tr, x, y, w, h, mx, my) -> {
            Theme t = Theme.current();
            Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.95f));
            Draw.border(ctx, x, y, w, h, Theme.alpha(t.accent, 0.5f));
            Draw.textShadow(ctx, tr, "ZOYY NEBULA PREMIUM", x + 9, y + 7, Theme.TEXT);
            Draw.text(ctx, tr, "License-only activation | 1 installation per key", x + 9, y + 20, Theme.TEXT_DIM);
            String status = LicenseManager.status();
            int color = LicenseManager.isPremium() ? Theme.SUCCESS : status.equals("OFFLINE") ? Theme.WARN : Theme.TEXT_DIM;
            Draw.text(ctx, tr, "STATUS: " + status, x + 9, y + 36, color);
        });

        addSectionLabel("ACTIVATE LICENSE");
        keyInput = addRow(new LicenseKeyInput(), 24);
        addRow(new NebulaButton("ACTIVATE PREMIUM", "Activate the supplied key on this installation.", () -> {
            String key = keyInput.value().trim();
            if (key.replace("-", "").length() < 12) {
                host.toast("Masukkan license key yang lengkap.", PageHost.ToastKind.ERROR);
                return;
            }
            LicenseManager.activate(key);
            host.toast("Permintaan aktivasi dikirim.", PageHost.ToastKind.INFO);
        }).primary().enabledWhen(() -> !LicenseManager.isBusy()), 22);
        addRow(new NebulaButton("RECHECK LICENSE", "Ask the license server to verify this installation.", () -> {
            LicenseManager.validate(true);
            host.toast("Pemeriksaan lisensi dimulai.", PageHost.ToastKind.INFO);
        }).enabledWhen(() -> !LicenseManager.isBusy() && !LicenseManager.status().equals("NOT_ACTIVATED")), 20);

        addSectionLabel("LICENSE DETAILS");
        addBlock(57, (ctx, tr, x, y, w, h, mx, my) -> {
            Draw.panel(ctx, x, y, w, h, Theme.alpha(Theme.current().panel, 0.88f));
            Draw.text(ctx, tr, "Device ID: " + LicenseManager.deviceFingerprint(), x + 7, y + 7, Theme.TEXT_DIM);
            Draw.text(ctx, tr, "Expires: " + Draw.fit(tr, LicenseManager.expiryText(), w - 54), x + 7, y + 20, Theme.TEXT_DIM);
            Draw.text(ctx, tr, Draw.fit(tr, LicenseManager.message(), w - 14), x + 7, y + 37, LicenseManager.isPremium() ? Theme.SUCCESS : Theme.WARN);
        });
        addBlock(30, (ctx, tr, x, y, w, h, mx, my) -> {
            Draw.text(ctx, tr, "Keys bind to this installation on first activation.", x + 2, y + 3, Theme.TEXT_DIM);
            Draw.text(ctx, tr, "Keep your config folder private; copying it can clone the install ID.", x + 2, y + 15, Theme.WARN);
        });
    }

    @Override
    public boolean keyPressed(int key) {
        for (var widget : widgets) if (widget.keyPressed(key)) return true;
        return false;
    }
}
