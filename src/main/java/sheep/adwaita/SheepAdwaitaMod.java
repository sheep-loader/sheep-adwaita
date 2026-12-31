package sheep.adwaita;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import sheep.adwaita.demo.DemoPage;
import sheep.adwaita.theme.LayoutSpec;
import sheep.adwaita.theme.ThemeTokens;
import sheep.adwaita.ui.AdwaitaDrawables;
import sheep.api.SheepApi;
import sheep.api.core.ModConfig;
import sheep.api.event.GameReadyEvent;
import sheep.api.event.GameShutdownEvent;
import sheep.api.ui.SettingsPage;
import sheep.api.ui.Ui;
import sheep.api.ui.UiContext;
import sheep.api.ui.UiLayer;
import sheep.api.ui.UiOverlay;
import sheep.loader.api.LoaderContext;
import sheep.loader.api.ModInitializer;

/**
 * Mod entry point. Registers an independent Mod Settings page and a main-menu
 * toolbar button that opens the theme demo window; the native main menu and
 * all original UI are left untouched.
 */
public final class SheepAdwaitaMod implements ModInitializer {
    public static final String DEMO_OVERLAY_ID = "sheep.theme.adwaita.demo";
    private static final String MENU_BUTTON_ID = "sheep.theme.adwaita.open";

    @Override
    public void onLoad(final LoaderContext ctx) {
        AdwaitaLog.attach(ctx.logger());
        AdwaitaLog.info("loading " + AdwaitaTheme.DISPLAY_NAME + " v" + AdwaitaTheme.VERSION + " (mod " + AdwaitaTheme.MOD_ID + ")");

        try {
            ModConfig config = SheepApi.config(AdwaitaTheme.MOD_ID, AdwaitaTheme.CONFIG_FILE);
            AdwaitaTheme.get().initialize(config);
        } catch (Throwable t) {
            AdwaitaLog.error("Failed to initialize theme config; defaults will be used", t);
        }

        // Configure the shared UI theme font before the first UI frame (also retried on GameReady).
        AdwaitaTheme.configureDefaultFont();

        try {
            SheepApi.events().on(GameReadyEvent.class, e -> AdwaitaTheme.configureDefaultFont());
            SheepApi.events().on(GameShutdownEvent.class, e -> AdwaitaTheme.get().disposeResources());
        } catch (Throwable t) {
            AdwaitaLog.warn("Unable to subscribe game lifecycle events: " + t.getMessage());
        }

        try {
            Ui ui = SheepApi.ui();
            ui.settings().register(AdwaitaTheme.MOD_ID, "Sheep Adwaita Theme", new DemoSettingsPage());
            ui.menuButtons().add(MENU_BUTTON_ID, "Sheep Adwaita", new Runnable() {
                @Override
                public void run() {
                    openDemoWindow();
                }
            });
            AdwaitaLog.info("registered Mod Settings page and main-menu button '" + MENU_BUTTON_ID + "'");
        } catch (Throwable t) {
            AdwaitaLog.error("Failed to register UI entry points", t);
        }

        AdwaitaLog.info("initialized: mode=" + AdwaitaTheme.get().mode().key()
                + " language=" + AdwaitaTheme.get().language()
                + " api=" + safeApiVersion());
    }

    private static String safeApiVersion() {
        try {
            return SheepApi.API_VERSION;
        } catch (Throwable ignored) {
            return "unknown";
        }
    }

    /** Opens the standalone modal demo window (main thread). */
    public static void openDemoWindow() {
        try {
            Ui ui = SheepApi.ui();
            if (ui.hasOverlay(DEMO_OVERLAY_ID)) {
                AdwaitaLog.info("demo window already open");
                return;
            }
            ui.addOverlay(DEMO_OVERLAY_ID, UiLayer.MODAL, new DemoOverlay());
            AdwaitaLog.info("demo window opened");
        } catch (Throwable t) {
            AdwaitaLog.error("Failed to open demo window", t);
        }
    }

    /** Closes the standalone demo window if open (main thread). */
    public static void closeDemoWindow() {
        try {
            Ui ui = SheepApi.ui();
            if (ui.hasOverlay(DEMO_OVERLAY_ID)) {
                ui.removeOverlay(DEMO_OVERLAY_ID);
                AdwaitaLog.info("demo window closed");
            }
        } catch (Throwable t) {
            AdwaitaLog.warn("Failed to close demo window: " + t.getMessage());
        }
    }

    private static final class DemoSettingsPage implements SettingsPage {
        private DemoPage page;
        private Table host;

        @Override
        public Actor createActor(UiContext ctx) {
            try {
                if (host == null) {
                    host = new Table();
                    host.setFillParent(false);
                }
                if (page == null) {
                    page = new DemoPage(ctx, false, null);
                    page.attach(host);
                }
                AdwaitaLog.info("settings demo page created");
                return host;
            } catch (Throwable t) {
                AdwaitaLog.error("Failed to create settings demo page", t);
                Table fallback = new Table();
                fallback.add(ctx.kit().label("Sheep Adwaita Theme failed to load; see log."));
                return fallback;
            }
        }

        @Override
        public void dispose() {
            if (page != null) {
                page.dispose();
                page = null;
            }
            if (host != null) {
                host.clearChildren();
                host = null;
            }
            AdwaitaLog.info("settings demo page disposed");
        }
    }

    private static final class DemoOverlay implements UiOverlay {
        private DemoPage page;

        @Override
        public Actor createActor(final UiContext ctx) {
            try {
                final ThemeTokens tokens = AdwaitaTheme.get().tokens();
                AdwaitaDrawables drawables = AdwaitaTheme.get().drawables();
                Table scrim = new Table();
                scrim.setFillParent(true);
                scrim.setTouchable(Touchable.enabled);
                scrim.setBackground(drawables.flat(tokens.scrim));
                scrim.addListener(new InputListener() {
                    @Override
                    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                        return true;
                    }
                });
                LayoutSpec.Rect rect = LayoutSpec.demoWindow(ctx.width(), ctx.height());
                Table host = new Table();
                scrim.add(host).width(rect.width).height(rect.height);
                page = new DemoPage(ctx, true, new Runnable() {
                    @Override
                    public void run() {
                        closeDemoWindow();
                    }
                });
                page.attach(host);
                return scrim;
            } catch (Throwable t) {
                AdwaitaLog.error("Failed to create demo window actor", t);
                Table fallback = new Table();
                fallback.add(ctx.kit().label("Sheep Adwaita Theme failed to open; see log."));
                return fallback;
            }
        }

        @Override
        public void dispose() {
            if (page != null) {
                page.dispose();
                page = null;
            }
        }
    }
}
