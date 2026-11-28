package zoyynebula.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.CharInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import zoyynebula.ZoyyNebulaClient;
import zoyynebula.animation.UIAnimationManager;
import zoyynebula.animation.UIAnimationManager.Anim;
import zoyynebula.audio.UISound;
import zoyynebula.audio.UISoundManager;
import zoyynebula.config.UIConfig;
import zoyynebula.config.UIConfigManager;
import zoyynebula.gui.widget.NebulaWidget;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;

/**
 * The one real Minecraft Screen. Owns the sidebar, the page cache and navigation history.
 *
 *  F12  -> close menu          ESC -> previous page (closes the menu when there is no history)
 *  Safe Mode: if rendering throws, or the previous open never finished a first frame, the menu
 *  switches itself to minimal visuals instead of crashing the game.
 */
public final class MainClientScreen extends Screen implements PageHost {
    private static final int MAX_W = 560, MAX_H = 330, HEADER_H = 28;

    private final Map<PageId, NebulaPage> pages = new EnumMap<>(PageId.class);
    private final Deque<PageId> history = new ArrayDeque<>();
    private final NavigationSidebar sidebar = new NavigationSidebar(this::navigate);
    private final BackgroundRenderer background = new BackgroundRenderer();
    private final TooltipRenderer tooltip = new TooltipRenderer();
    private final Anim menuFade = new Anim(0);
    private final Anim pageFade = new Anim(1);

    private PageId current = PageId.HOME;
    private float scale = 1f;
    private int vw, vh;                       // virtual (scaled) screen size
    private int winX, winY, winW, winH;
    private boolean firstFrameDone = false;
    private boolean closing = false;
    private int renderFailures = 0;

    private String toastText = null;
    private ToastKind toastKind = ToastKind.INFO;
    private long toastSince = 0;

    public MainClientScreen() {
        super(Text.literal("ZOYY NEBULA"));
        menuFade.to(1f, UIAnimationManager.FADE_MS);
        if (UIState.sessionSafeMode) toast("Safe Mode: minimal visuals active", ToastKind.INFO);
    }

    // ---------------------------------------------------------------- lifecycle
    @Override
    protected void init() {
        relayout();
    }

    private void relayout() {
        UIConfig c = UIConfigManager.get();
        scale = c.uiScale;
        vw = Math.max(1, Math.round(width / scale));
        vh = Math.max(1, Math.round(height / scale));
        winW = Math.min(vw - 16, MAX_W);
        winH = Math.min(vh - 16, MAX_H);
        winX = (vw - winW) / 2;
        winY = (vh - winH) / 2;
        sidebar.layout(winX, winY, NavigationSidebar.WIDTH, winH);
        sidebar.setSelected(current);
        int cx = winX + NavigationSidebar.WIDTH + 8;
        page().layout(cx, winY + HEADER_H, winW - NavigationSidebar.WIDTH - 16, winH - HEADER_H - 6);
        for (NebulaPage p : pages.values()) if (p != page()) p.layout(cx, winY + HEADER_H, winW - NavigationSidebar.WIDTH - 16, winH - HEADER_H - 6);
    }

    private NebulaPage page() {
        return pages.computeIfAbsent(current, id -> switch (id) {
            case HOME -> new DashboardScreen(this);
            case PERFORMANCE -> new PerformanceScreen(this);
            case GRAPHICS -> new GraphicsScreen(this);
            case MEMORY -> new MemoryScreen(this);
            case CPU_SYSTEM -> new CpuSystemScreen(this);
            case PROFILES -> new ProfileScreen(this);
            case SOUND -> new SoundSettingsScreen(this);
            case APPEARANCE -> new AppearanceScreen(this);
            case ABOUT -> new AboutScreen(this);
            case PREMIUM -> new PremiumScreen(this);
        });
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // ESC is handled by keyPressed (back / close)
    }

    @Override
    public void tick() {
        if (closing && menuFade.get() <= 0.01f) {
            MinecraftClient.getInstance().setScreen(null);
        }
    }

    @Override
    public void removed() {
        UIConfigManager.saveNow(); // flush autosave
    }

    // ---------------------------------------------------------------- navigation
    @Override
    public void navigate(PageId target) {
        goTo(target, true);
    }

    private void goTo(PageId target, boolean pushHistory) {
        if (target == current) return;
        page().closeDropdowns();
        if (pushHistory) {
            history.push(current);
            while (history.size() > 16) history.removeLast();
        }
        current = target;
        sidebar.setSelected(target);
        int cx = winX + NavigationSidebar.WIDTH + 8;
        page().layout(cx, winY + HEADER_H, winW - NavigationSidebar.WIDTH - 16, winH - HEADER_H - 6);
        pageFade.snap(0f);
        pageFade.to(1f, UIAnimationManager.PAGE_MS);
        tooltip.clear();
    }

    private void back() {
        if (page().hasOpenDropdown()) {
            page().closeDropdowns();
            return;
        }
        if (!history.isEmpty()) {
            UISoundManager.play(UISound.PAGE_CLOSE);
            goTo(history.pop(), false);
        } else {
            closeMenu();
        }
    }

    public void closeMenu() {
        if (closing) return;
        closing = true;
        UISoundManager.play(UISound.PAGE_CLOSE);
        menuFade.to(0f, UIAnimationManager.FADE_MS);
    }

    @Override
    public void toast(String message, ToastKind kind) {
        toastText = message;
        toastKind = kind;
        toastSince = System.currentTimeMillis();
        UISoundManager.play(switch (kind) {
            case SUCCESS -> UISound.SUCCESS;
            case ERROR -> UISound.ERROR;
            case PROFILE -> UISound.PROFILE_SELECT;
            case INFO -> UISound.NOTIFICATION;
        });
    }

    // ---------------------------------------------------------------- rendering
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        // intentionally empty: BackgroundRenderer draws our own backdrop (no vanilla blur)
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        UIAnimationManager.beginFrame();
        boolean pushed = false;
        try {
            if (Math.abs(UIConfigManager.get().uiScale - scale) > 0.001f) {
                relayout();
                return; // draw nothing for one frame while the layout moves
            }
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().scale(scale, scale);
            pushed = true;
            renderInner(ctx, Math.round(mouseX / scale), Math.round(mouseY / scale));
            if (!firstFrameDone) {
                firstFrameDone = true;
                UIConfigManager.get().menuOpenInProgress = false; // opened fine: clear the crash flag
                UIConfigManager.markChanged();
            }
            renderFailures = 0;
        } catch (Throwable t) {
            handleRenderFailure(t);
        } finally {
            Draw.alpha = 1f;
            if (pushed) ctx.getMatrices().popMatrix();
        }
    }

    private void renderInner(DrawContext ctx, int mx, int my) {
        var tr = this.textRenderer;
        float fade = menuFade.get();
        Draw.alpha = fade;
        background.render(ctx, vw, vh, UIConfigManager.get().transparency);

        Theme t = Theme.current();
        // window
        Draw.panel(ctx, winX, winY, winW, winH, Theme.alpha(t.bg, 0.55f + 0.45f * UIConfigManager.get().transparency));
        Draw.glow(ctx, winX, winY, winW, winH, t.accent, 0.8f);
        Draw.border(ctx, winX, winY, winW, winH, Theme.alpha(t.accent, 0.55f));

        NebulaPage page = page();
        boolean covered = page.hasOpenDropdown();
        sidebar.render(ctx, tr, mx, my, covered);

        // header
        int cx = winX + NavigationSidebar.WIDTH + 8;
        Draw.textShadow(ctx, tr, current.title, cx, winY + 10, Theme.TEXT);
        Draw.textRight(ctx, tr, UIState.safe() ? "SAFE MODE" : "ZOYY NEBULA " + ZoyyNebulaClient.modVersion(),
                winX + winW - 8, winY + 10, UIState.safe() ? Theme.WARN : Theme.alpha(Theme.TEXT_DIM, 0.8f));
        Draw.fill(ctx, cx, winY + HEADER_H - 6, winX + winW - 8, winY + HEADER_H - 5, Theme.alpha(t.accent, 0.3f));

        // page content with its own fade (page transition)
        Draw.alpha = fade * pageFade.get();
        page.render(ctx, tr, mx, my);
        Draw.alpha = fade;

        // tooltip
        NebulaWidget hovered = covered ? null : page.widgetAt(mx, my);
        tooltip.hover(hovered, hovered == null ? null : hovered.tooltip);
        tooltip.render(ctx, tr, mx, my, vw, vh);

        renderToast(ctx, tr);
    }

    private void renderToast(DrawContext ctx, net.minecraft.client.font.TextRenderer tr) {
        if (toastText == null) return;
        long age = System.currentTimeMillis() - toastSince;
        if (age > 2600) {
            toastText = null;
            return;
        }
        float a = age < 200 ? age / 200f : age > 2300 ? (2600 - age) / 300f : 1f;
        float prev = Draw.alpha;
        Draw.alpha = prev * Math.max(0f, Math.min(1f, a));
        int col = switch (toastKind) {
            case SUCCESS, PROFILE -> Theme.SUCCESS;
            case ERROR -> Theme.ERROR;
            case INFO -> Theme.current().accent2;
        };
        int w = tr.getWidth(toastText) + 18, h = 18;
        int x = winX + (winW - w) / 2, y = winY + winH - h - 8;
        Draw.panel(ctx, x, y, w, h, 0xF0100C20);
        Draw.border(ctx, x, y, w, h, Theme.alpha(col, 0.9f));
        Draw.glow(ctx, x, y, w, h, col, 0.6f);
        Draw.text(ctx, tr, toastText, x + 9, y + 5, Theme.TEXT);
        Draw.alpha = prev;
    }

    /** Missing-asset / API-mismatch safety net: degrade to Safe Mode, and finally close the menu. */
    private void handleRenderFailure(Throwable t) {
        ZoyyNebulaClient.LOGGER.error("ZOYY NEBULA menu render error", t);
        renderFailures++;
        if (!UIState.safe()) {
            UIState.sessionSafeMode = true;
            TextureAssets.reset();
        } else if (renderFailures >= 3) {
            UIConfigManager.get().menuOpenInProgress = false;
            UIConfigManager.markChanged();
            MinecraftClient.getInstance().setScreen(null);
        }
    }

    // ---------------------------------------------------------------- input
    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (key == GLFW.GLFW_KEY_F12) {
            closeMenu();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            back();
            return true;
        }
        if (page().keyPressed(key)) return true;
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (page().charTyped(input)) return true;
        return super.charTyped(input);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (closing) return true;
        double mx = click.x() / scale, my = click.y() / scale;
        int b = click.button();
        NebulaPage page = page();
        if (page.hasOpenDropdown()) return page.mouseClicked(mx, my, b);
        if (sidebar.mouseClicked(mx, my, b)) return true;
        if (page.mouseClicked(mx, my, b)) return true;
        return true; // the menu swallows clicks so nothing happens in the world behind it
    }

    @Override
    public boolean mouseReleased(Click click) {
        double mx = click.x() / scale, my = click.y() / scale;
        int b = click.button();
        boolean used = sidebar.mouseReleased(mx, my, b);
        used |= page().mouseReleased(mx, my, b);
        return used || super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        return page().mouseDragged(click.x() / scale, click.y() / scale, click.button());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        page().scrolled(verticalAmount);
        return true;
    }
}
