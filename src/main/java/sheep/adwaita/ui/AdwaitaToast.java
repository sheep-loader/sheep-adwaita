package sheep.adwaita.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import sheep.adwaita.AdwaitaLog;
import sheep.adwaita.theme.ColorMath;
import sheep.adwaita.theme.LayoutSpec;
import sheep.adwaita.theme.ThemeTokens;
import sheep.api.SheepApi;
import sheep.api.core.Scheduler;
import sheep.api.ui.Ui;
import sheep.api.ui.UiContext;
import sheep.api.ui.UiLayer;
import sheep.api.ui.UiOverlay;

/** Themed toast notification overlay on the TOOLTIP layer, auto-dismissed via the shared Scheduler. */
public final class AdwaitaToast {
    public enum Kind {
        INFO, SUCCESS, WARNING, ERROR
    }

    private static final String OVERLAY_ID = "sheep.theme.adwaita.toast";
    private static long sequence;
    private static Scheduler.Cancellable pendingDismiss;

    private AdwaitaToast() {
    }

    public static void show(String message, Kind kind) {
        show(message, kind, 2.6d);
    }

    public static void show(String message, Kind kind, double seconds) {
        final Ui ui = SheepApi.ui();
        final long ticket = ++sequence;
        final String text = message == null ? "" : message;
        final Kind toastKind = kind == null ? Kind.INFO : kind;
        if (ui.hasOverlay(OVERLAY_ID)) {
            ui.removeOverlay(OVERLAY_ID);
        }
        if (pendingDismiss != null) {
            pendingDismiss.cancel();
            pendingDismiss = null;
        }
        ui.addOverlay(OVERLAY_ID, UiLayer.TOOLTIP, new UiOverlay() {
            @Override
            public Actor createActor(UiContext ctx) {
                return build(ctx, text, toastKind);
            }
        });
        try {
            pendingDismiss = SheepApi.scheduler().runLaterSeconds(Math.max(0.5d, seconds), new Runnable() {
                @Override
                public void run() {
                    if (ticket != sequence) {
                        return;
                    }
                    pendingDismiss = null;
                    try {
                        if (SheepApi.ui().hasOverlay(OVERLAY_ID)) {
                            SheepApi.ui().removeOverlay(OVERLAY_ID);
                        }
                    } catch (Throwable t) {
                        AdwaitaLog.warn("Toast dismiss failed: " + t.getMessage());
                    }
                }
            });
        } catch (Throwable t) {
            AdwaitaLog.warn("Unable to schedule toast dismiss: " + t.getMessage());
        }
        AdwaitaLog.info("toast [" + toastKind.name().toLowerCase(java.util.Locale.ROOT) + "]: " + text);
    }

    private static Actor build(UiContext ctx, String message, Kind kind) {
        AdwaitaUi ui = new AdwaitaUi(ctx);
        ThemeTokens tokens = ui.tokens();
        Table root = new Table();
        root.setFillParent(true);
        root.bottom();
        root.setTouchable(Touchable.childrenOnly);
        root.padBottom(LayoutSpec.TOAST_BOTTOM_MARGIN);

        Table pill = new Table();
        pill.setBackground(ui.drawables().roundedPadded(tokens.toastBackground, tokens.toastBorder, 1f, 22f,
                0f, 0, 0f, 0f));
        pill.pad(12f, 20f, 12f, 20f);
        int dotColor;
        switch (kind) {
            case SUCCESS:
                dotColor = tokens.success;
                break;
            case WARNING:
                dotColor = tokens.warning;
                break;
            case ERROR:
                dotColor = tokens.error;
                break;
            case INFO:
            default:
                dotColor = tokens.accent;
                break;
        }
        Image dot = new Image(ui.drawables().iconDot(dotColor, 12));
        pill.add(dot).padRight(10f).size(12f);
        Color labelColor = ui.color(tokens.toastText);
        boolean longText = message.length() > 42;
        Label label = ui.fonts().label(message, 18f, labelColor, longText);
        if (longText) {
            label.setAlignment(com.badlogic.gdx.utils.Align.left);
            pill.add(label).width(520f).left();
        } else {
            pill.add(label).left();
        }
        root.add(pill);
        return root;
    }
}
