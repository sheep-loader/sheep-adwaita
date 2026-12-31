package sheep.adwaita.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import sheep.adwaita.AdwaitaLog;
import sheep.adwaita.theme.LayoutSpec;
import sheep.adwaita.theme.ThemeTokens;
import sheep.api.SheepApi;
import sheep.api.ui.Ui;
import sheep.api.ui.UiContext;
import sheep.api.ui.UiLayer;
import sheep.api.ui.UiOverlay;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/** Themed modal information / confirm / input dialogs on UiLayer.MODAL. */
public final class AdwaitaDialogs {
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private AdwaitaDialogs() {
    }

    public static String showInfo(String title, String message, String okText, Runnable onOk) {
        return show(title, message, okText, null, false, false, onOk, null);
    }

    public static String showConfirm(String title, String message, String okText, String cancelText,
                                     boolean danger, Runnable onOk, Runnable onCancel) {
        return show(title, message, okText, cancelText, true, danger, onOk, onCancel);
    }

    public static String showInput(String title, String message, String initialText, String hint,
                                   String okText, String cancelText, Consumer<String> onSubmit) {
        final Ui ui = SheepApi.ui();
        final String id = "sheep.theme.adwaita.dialog." + SEQUENCE.incrementAndGet();
        final DialogOverlay overlay = new DialogOverlay(ui, id, title, message, initialText, hint,
                okText, cancelText, false, false, null, onSubmit);
        ui.addOverlay(id, UiLayer.MODAL, overlay);
        AdwaitaLog.info("dialog opened: " + id + " [" + title + "]");
        return id;
    }

    private static String show(final String title, final String message, final String okText,
                               final String cancelText, final boolean showCancel, final boolean danger,
                               final Runnable onOk, final Runnable onCancel) {
        final Ui ui = SheepApi.ui();
        final String id = "sheep.theme.adwaita.dialog." + SEQUENCE.incrementAndGet();
        DialogOverlay overlay = new DialogOverlay(ui, id, title, message, null, null,
                okText, cancelText, showCancel, danger, onOk, null);
        overlay.onCancel = onCancel;
        ui.addOverlay(id, UiLayer.MODAL, overlay);
        AdwaitaLog.info("dialog opened: " + id + " [" + title + "]");
        return id;
    }

    private static final class DialogOverlay implements UiOverlay {
        private final Ui ui;
        private final String id;
        private final String title;
        private final String message;
        private final String initialText;
        private final String hint;
        private final String okText;
        private final String cancelText;
        private final boolean showCancel;
        private final boolean danger;
        private final Runnable onOk;
        private final Consumer<String> onSubmit;
        private Runnable onCancel;
        private boolean closed;
        private Actor rootActor;

        DialogOverlay(Ui ui, String id, String title, String message, String initialText, String hint,
                      String okText, String cancelText, boolean showCancel, boolean danger,
                      Runnable onOk, Consumer<String> onSubmit) {
            this.ui = ui;
            this.id = id;
            this.title = title;
            this.message = message;
            this.initialText = initialText;
            this.hint = hint;
            this.okText = okText;
            this.cancelText = cancelText;
            this.showCancel = showCancel;
            this.danger = danger;
            this.onOk = onOk;
            this.onSubmit = onSubmit;
        }

        private void close(Runnable callback) {
            if (closed) {
                return;
            }
            closed = true;
            try {
                if (rootActor != null && rootActor.getStage() != null) {
                    Stage stage = rootActor.getStage();
                    Actor focus = stage.getKeyboardFocus();
                    if (focus != null && isDescendantOf(focus, rootActor)) {
                        stage.setKeyboardFocus(null);
                    }
                }
            } catch (Throwable ignored) {
            }
            try {
                ui.removeOverlay(id);
            } catch (Throwable t) {
                AdwaitaLog.warn("Dialog close failed: " + t.getMessage());
            }
            AdwaitaLog.info("dialog closed: " + id);
            if (callback != null) {
                try {
                    callback.run();
                } catch (Throwable t) {
                    AdwaitaLog.error("Dialog callback failed", t);
                }
            }
        }

        @Override
        public Actor createActor(UiContext ctx) {
            try {
                return build(ctx);
            } catch (Throwable t) {
                AdwaitaLog.error("Failed to create dialog " + id, t);
                return new Table();
            }
        }

        private Actor build(final UiContext ctx) {
            final AdwaitaUi a = new AdwaitaUi(ctx);
            final ThemeTokens t = a.tokens();

            Table root = new Table();
            root.setFillParent(true);
            root.setTouchable(Touchable.enabled);
            root.setBackground(a.drawables().flat(t.scrim));
            root.addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    return true;
                }
            });
            root.addListener(new InputListener() {
                @Override
                public boolean keyDown(InputEvent event, int keycode) {
                    if (keycode == Input.Keys.ESCAPE) {
                        close(onCancel != null ? onCancel : null);
                        return true;
                    }
                    return false;
                }
            });

            float dialogW = LayoutSpec.dialogWidth(ctx.width());
            float contentW = dialogW - t.windowPadding * 2f;

            final AdwaitaCard card = a.card(0f);
            card.pad(t.windowPadding);
            card.defaults().left();
            Label heading = a.fonts().label(title == null ? "" : title, 25f, a.color(t.text), true);
            card.add(heading).width(contentW).left().padBottom(t.space12).row();

            if (message != null && !message.isEmpty()) {
                Label msg = a.fonts().label(message, t.fontBody, a.color(t.text), true);
                card.add(msg).width(contentW).left().padBottom(t.space16).row();
            }

            final AdwaitaTextField inputField;
            if (initialText != null || hint != null) {
                inputField = a.textField(initialText == null ? "" : initialText, hint == null ? "" : hint);
                card.add(inputField).width(contentW).height(t.inputHeight).padBottom(t.space24).row();
            } else {
                inputField = null;
            }
            if (message == null || message.isEmpty()) {
                // Keep spacing consistent when there is no message but there is an input.
                if (inputField == null) {
                    card.add().height(t.space8).row();
                }
            }

            Table buttons = new Table();
            buttons.right();
            if (showCancel) {
                AdwaitaButton cancel = a.secondaryButton(cancelText == null ? "Cancel" : cancelText, new Runnable() {
                    @Override
                    public void run() {
                        close(onCancel);
                    }
                });
                buttons.add(cancel).minWidth(120f).height(t.buttonHeight).padRight(t.space8);
            }
            final AdwaitaButton ok = danger
                    ? a.dangerButton(okText == null ? "OK" : okText, new Runnable() {
                        @Override
                        public void run() {
                            submit(inputField);
                        }
                    })
                    : a.primaryButton(okText == null ? "OK" : okText, new Runnable() {
                        @Override
                        public void run() {
                            submit(inputField);
                        }
                    });
            buttons.add(ok).minWidth(120f).height(t.buttonHeight);
            card.add(buttons).width(contentW).right().row();

            root.add(card).width(dialogW);

            this.rootActor = root;
            final Stage stage = ctx.stage();
            if (stage != null) {
                stage.setKeyboardFocus(inputField != null ? inputField : ok);
            }
            return root;
        }

        private static boolean isDescendantOf(Actor actor, Actor ancestor) {
            Actor current = actor;
            while (current != null) {
                if (current == ancestor) {
                    return true;
                }
                current = current.getParent();
            }
            return false;
        }

        private void submit(AdwaitaTextField field) {
            if (field != null) {
                final String value = field.getText() == null ? "" : field.getText();
                close(new Runnable() {
                    @Override
                    public void run() {
                        if (onSubmit != null) {
                            onSubmit.accept(value);
                        }
                    }
                });
            } else {
                close(onOk);
            }
        }
    }
}
