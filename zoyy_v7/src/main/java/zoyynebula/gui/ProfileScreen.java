package zoyynebula.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.gui.widget.NebulaButton;
import zoyynebula.gui.widget.NebulaWidget;
import zoyynebula.optimization.ProfileManager;
import zoyynebula.optimization.ProfileManager.Profile;

/** PROFILES: seven profiles, Apply / Restore, and saving your own CUSTOM profile. */
public final class ProfileScreen extends NebulaPage {
    private Profile selected = null;

    public ProfileScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.PROFILES;
    }

    private final class ProfileRow extends NebulaWidget {
        private final Profile profile;

        ProfileRow(Profile p) {
            this.profile = p;
            this.tooltip = "Click to select. Press Apply to use it.";
        }

        @Override
        public void render(DrawContext ctx, TextRenderer tr, int mx, int my, boolean blocked) {
            updateHover(mx, my, blocked);
            Theme t = Theme.current();
            boolean sel = profile == selected;
            boolean active = profile == ProfileManager.active();
            float hv = hover.get();
            Draw.panel(ctx, x, y, w, h - 2, Theme.lerp(Theme.alpha(t.panel, 0.9f), t.panelHi, Math.max(hv, sel ? 1f : 0f)));
            if (sel) {
                Draw.border(ctx, x, y, w, h - 2, Theme.alpha(t.accent, 0.9f));
                Draw.glow(ctx, x, y, w, h - 2, t.accent, 0.5f);
            }
            Draw.text(ctx, tr, profile.name(), x + 8, y + 5, sel ? Theme.TEXT : Theme.lerp(Theme.TEXT_DIM, Theme.TEXT, hv));
            Draw.text(ctx, tr, Draw.fit(tr, profile.description, w - 90), x + 62, y + 5, Theme.TEXT_DIM);
            Draw.text(ctx, tr, Draw.fit(tr, profile.summary(), w - 16), x + 8, y + 17, t.accent2);
            if (active) Draw.textRight(ctx, tr, "ACTIVE", x + w - 8, y + 5, Theme.SUCCESS);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0 || !contains(mx, my)) return false;
            selected = profile;
            UISoundManager.play(UISound.CLICK);
            return true;
        }
    }

    @Override
    protected void build() {
        if (selected == null) {
            Profile a = ProfileManager.active();
            selected = a != null ? a : Profile.BALANCED;
        }
        addBlock(30, (ctx, tr, x, y, w, h, mx, my) -> {
            Theme t = Theme.current();
            Profile p = ProfileManager.active();
            Draw.panel(ctx, x, y, w, h, Theme.alpha(t.panel, 0.92f));
            Draw.border(ctx, x, y, w, h, Theme.alpha(t.accent, 0.3f));
            Draw.text(ctx, tr, "Active profile: " + (p == null ? "None" : p.name()), x + 8, y + 6, Theme.TEXT);
            Draw.text(ctx, tr, Draw.fit(tr, "Status: " + ProfileManager.statusText()
                    + (p != null ? "  -  " + p.description : ""), w - 16), x + 8, y + 17, Theme.TEXT_DIM);
        });

        for (Profile p : Profile.values()) addRow(new ProfileRow(p), 30);

        addGap(2);
        addRowOf(20,
                new NebulaButton("Apply selected", "Applies the selected profile to your Minecraft video settings.", () -> {
                    if (ProfileManager.apply(selected)) {
                        host.toast(selected.name() + " profile applied", PageHost.ToastKind.PROFILE);
                    } else {
                        host.toast("CUSTOM is empty. Save your current settings first.", PageHost.ToastKind.ERROR);
                    }
                }).primary().sound(null),
                new NebulaButton("Restore original", "Puts back the video settings you had before the first profile was applied.", () -> {
                    if (ProfileManager.restoreOriginal()) host.toast("Original settings restored", PageHost.ToastKind.SUCCESS);
                    else host.toast("Nothing to restore yet. No profile has been applied.", PageHost.ToastKind.INFO);
                }).confirm());
        addRow(new NebulaButton("Save current settings as CUSTOM",
                "Stores your current render distance, FPS cap, particles, clouds, lighting, entity distance and graphics mode as the CUSTOM profile.",
                () -> {
                    ProfileManager.saveCustom();
                    selected = Profile.CUSTOM;
                    host.toast("CUSTOM profile saved", PageHost.ToastKind.SUCCESS);
                }), 20);
    }
}
