package zoyynebula.gui;

import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.widget.NebulaButton;
import zoyynebula.gui.widget.NebulaSlider;
import zoyynebula.gui.widget.NebulaToggle;
import zoyynebula.license.PremiumAccess;
import zoyynebula.license.PremiumFeature;

import java.util.function.Consumer;
import java.util.function.DoubleSupplier;

/** SOUND & EFFECTS: all sound settings (persisted), TEST SOUND, and a preview button per sound. */
public final class SoundSettingsScreen extends NebulaPage {
    private static final String[][] PREVIEW = {
            {"Hover", "HOVER"}, {"Click", "CLICK"}, {"Toggle On", "TOGGLE_ON"}, {"Toggle Off", "TOGGLE_OFF"},
            {"Page Open", "PAGE_OPEN"}, {"Page Close", "PAGE_CLOSE"}, {"Slider", "SLIDER"}, {"Success", "SUCCESS"},
            {"Error", "ERROR"}, {"Notification", "NOTIFICATION"}, {"Profile Select", "PROFILE_SELECT"},
    };

    public SoundSettingsScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.SOUND;
    }

    private NebulaSlider vol(String label, String tip, DoubleSupplier g, Consumer<Double> s, UISound demo) {
        return new NebulaSlider(label, tip, 0, 1, 0.05, g, s, v -> Math.round(v * 100) + "%", null) {
            @Override
            public boolean mouseReleased(double mx, double my, int button) {
                boolean was = super.mouseReleased(mx, my, button);
                if (was && demo != null) UISoundManager.preview(demo); // hear the new level
                return was;
            }
        };
    }

    @Override
    protected void build() {
        UIConfig c = UIConfigManager.get();

        addSectionLabel("SWITCHES");
        addRow(new NebulaToggle("Enable UI Sounds", "Master switch for every menu sound.", "OFF = the menu is completely silent.",
                () -> c.uiSounds, v -> c.uiSounds = v), NebulaToggle.HEIGHT);
        addRow(new NebulaToggle("Enable Hover Sounds", "Soft tick when the pointer enters a control.", "Turn OFF if hover ticks bother you.",
                () -> c.hoverSounds, v -> c.hoverSounds = v), NebulaToggle.HEIGHT);
        addRow(new NebulaToggle("Enable Transition Sounds", "Whoosh when pages or the menu open/close.", "Affects page open/close sounds only.",
                () -> c.transitionSounds, v -> c.transitionSounds = v), NebulaToggle.HEIGHT);
        addRow(PremiumAccess.require(PremiumFeature.AMBIENT_SOUND)
                ? new NebulaToggle("Ambient Sound [PREMIUM]", "Soft synthesized cosmic ambience while inside a world.",
                    "Plays quietly in-world; pauses with the game and stops when Premium is inactive.",
                    () -> c.ambientSoundEnabled, v -> c.ambientSoundEnabled = v)
                : new NebulaToggle("Ambient Sound [LOCKED]", "Background cosmic ambience.", "PREMIUM",
                    "Requires an active Premium Key."), NebulaToggle.HEIGHT);

        addSectionLabel("VOLUME");
        addRow(vol("Master UI Volume", "Overall level of every UI sound.", () -> c.masterVolume, v -> c.masterVolume = v.floatValue(), UISound.CLICK), NebulaSlider.HEIGHT);
        addRow(vol("Hover Volume", "Level of hover ticks.", () -> c.hoverVolume, v -> c.hoverVolume = v.floatValue(), UISound.HOVER), NebulaSlider.HEIGHT);
        addRow(vol("Click Volume", "Level of button clicks and slider ticks.", () -> c.clickVolume, v -> c.clickVolume = v.floatValue(), UISound.CLICK), NebulaSlider.HEIGHT);
        addRow(vol("Toggle Volume", "Level of switch ON/OFF sounds.", () -> c.toggleVolume, v -> c.toggleVolume = v.floatValue(), UISound.TOGGLE_ON), NebulaSlider.HEIGHT);
        addRow(vol("Transition Volume", "Level of page open/close whooshes.", () -> c.transitionVolume, v -> c.transitionVolume = v.floatValue(), UISound.PAGE_OPEN), NebulaSlider.HEIGHT);
        addRow(vol("Notification Volume", "Level of success, error and notification sounds.", () -> c.notificationVolume, v -> c.notificationVolume = v.floatValue(), UISound.NOTIFICATION), NebulaSlider.HEIGHT);

        addSectionLabel("TEST");
        addRow(new NebulaButton("TEST SOUND", "Plays a sample at your current volume, even if sounds are switched off.",
                () -> UISoundManager.preview(UISound.SUCCESS)).primary(), 20);

        addSectionLabel("SOUND PREVIEW");
        addBlock(12, (ctx, tr, x, y, w, h, mx, my) -> {
            int found = 0;
            for (UISound s : UISound.values()) if (UISoundManager.isAvailable(s)) found++;
            String msg = !UISoundManager.engineHealthy() ? "Audio engine disabled after errors. Restart Minecraft."
                    : "Sound files found: " + found + "/" + UISound.values().length
                    + (found < UISound.values().length ? "  (missing ones are skipped silently)" : "");
            Draw.text(ctx, tr, Draw.fit(tr, msg, w - 4), x + 2, y + 2,
                    found == UISound.values().length && UISoundManager.engineHealthy() ? Theme.SUCCESS : Theme.WARN);
        });
        for (int i = 0; i < PREVIEW.length; i += 3) {
            int n = Math.min(3, PREVIEW.length - i);
            NebulaButton[] row = new NebulaButton[n];
            for (int j = 0; j < n; j++) {
                String[] p = PREVIEW[i + j];
                UISound s = UISound.valueOf(p[1]);
                row[j] = new NebulaButton(p[0], "Preview the '" + p[0] + "' sound.", () -> UISoundManager.preview(s));
            }
            addRowOf(18, row);
        }

        addGap(4);
        addRow(new NebulaButton("Reset sound settings", "Restores the default sound settings (UI sounds ON, hover ON, master 70%).",
                () -> {
                    UIConfigManager.resetSound();
                    host.toast("Sound settings reset", PageHost.ToastKind.SUCCESS);
                }).confirm(), 20);
    }
}
