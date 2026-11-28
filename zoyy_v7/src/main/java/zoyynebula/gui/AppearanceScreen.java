package zoyynebula.gui;

import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.widget.NebulaButton;
import zoyynebula.gui.widget.NebulaDropdown;
import zoyynebula.gui.widget.NebulaSlider;
import zoyynebula.gui.widget.NebulaToggle;

/** APPEARANCE: themes, UI scale, effects, transparency, animation speed, Reduce Motion, Safe Mode. */
public final class AppearanceScreen extends NebulaPage {
    public AppearanceScreen(PageHost host) {
        super(host);
    }

    @Override
    public PageId id() {
        return PageId.APPEARANCE;
    }

    @Override
    protected void build() {
        UIConfig c = UIConfigManager.get();
        Theme[] themes = Theme.values();
        String[] names = new String[themes.length];
        for (int i = 0; i < themes.length; i++) names[i] = themes[i].label;

        addSectionLabel("LOOK");
        addRow(new NebulaDropdown("Theme", "Colour scheme of the whole menu.", names,
                () -> Theme.current().ordinal(), i -> c.theme = themes[i].name()), NebulaDropdown.HEIGHT);
        addRow(new NebulaSlider("UI Scale", "Size of the menu. Applied when you release the slider.", 0.75, 1.5, 0.05,
                () -> c.uiScale, v -> c.uiScale = v.floatValue(), v -> Math.round(v * 100) + "%", null).commitOnRelease(),
                NebulaSlider.HEIGHT);
        addRow(new NebulaSlider("UI Transparency", "How see-through the backdrop is (100% = solid).", 0.5, 1.0, 0.05,
                () -> c.transparency, v -> c.transparency = v.floatValue(), v -> Math.round(v * 100) + "%", null),
                NebulaSlider.HEIGHT);

        addSectionLabel("EFFECTS (turn off for better performance)");
        addRow(new NebulaToggle("Background Effects", "Master switch for all decorative backdrop effects.",
                "OFF disables the nebula image, stars and particles. Safe Mode overrides this.",
                () -> c.backgroundEffects, v -> c.backgroundEffects = v), NebulaToggle.HEIGHT);
        addRow(new NebulaToggle("Nebula Particles", "Soft drifting nebula clouds.", "Needs Background Effects.",
                () -> c.nebulaParticles, v -> c.nebulaParticles = v), NebulaToggle.HEIGHT);
        addRow(new NebulaToggle("Starfield Animation", "Twinkling, slowly moving stars.", "Needs Background Effects. Stars freeze with Reduce Motion.",
                () -> c.starfield, v -> c.starfield = v), NebulaToggle.HEIGHT);

        // Custom Cosmic Sky is a Premium feature and is intentionally managed only
        // from GraphicsScreen, alongside Fog Quality. Do not expose a duplicate free toggle here.

        addSectionLabel("MOTION");
        addRow(new NebulaSlider("Animation Speed", "Higher = faster animations.", 0.5, 2.0, 0.1,
                () -> c.animationSpeed, v -> c.animationSpeed = v.floatValue(), v -> String.format("%.1fx", v), null),
                NebulaSlider.HEIGHT);
        addRow(new NebulaToggle("Reduce Motion", "Turns off heavy animation: transitions become instant, stars stop moving.",
                "Recommended for low-end PCs or motion sensitivity.",
                () -> c.reduceMotion, v -> c.reduceMotion = v), NebulaToggle.HEIGHT);

        addSectionLabel("SAFETY");
        addRow(new NebulaToggle("Safe Mode", "Minimal visuals: flat colours, no textures, no glow, no animation.",
                "Use this if the menu crashes or looks broken. You can also hold SHIFT while pressing F12 to open in Safe Mode.",
                () -> c.safeMode, v -> c.safeMode = v), NebulaToggle.HEIGHT);

        addGap(4);
        addRow(new NebulaButton("Reset appearance", "Restores the default look, effects and motion settings.", () -> {
            UIConfigManager.resetAppearance();
            host.toast("Appearance reset", PageHost.ToastKind.SUCCESS);
        }).confirm(), 20);
    }
}
