package sheep.adwaita.demo;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import sheep.adwaita.AdwaitaLog;
import sheep.adwaita.AdwaitaTheme;
import sheep.adwaita.demo.DemoStrings.Text;
import sheep.adwaita.theme.ColorMath;
import sheep.adwaita.theme.LayoutSpec;
import sheep.adwaita.theme.ThemeMode;
import sheep.adwaita.theme.ThemeTokens;
import sheep.adwaita.ui.AdwaitaButton;
import sheep.adwaita.ui.AdwaitaCard;
import sheep.adwaita.ui.AdwaitaCheckBox;
import sheep.adwaita.ui.AdwaitaHeaderBar;
import sheep.adwaita.ui.AdwaitaSelectBox;
import sheep.adwaita.ui.AdwaitaSlider;
import sheep.adwaita.ui.AdwaitaTextField;
import sheep.adwaita.ui.AdwaitaToast;
import sheep.adwaita.ui.AdwaitaUi;
import sheep.api.SheepApi;
import sheep.api.ui.UiContext;

/**
 * Shared demo controller used by the embedded Mod Settings page and the
 * standalone modal window. Rebuilds on theme/language changes next frame so
 * input listeners are never removed mid-event; per-frame update is a no-op.
 */
public final class DemoPage implements AdwaitaTheme.Listener {
    public enum Tab {
        OVERVIEW(Text.NAV_OVERVIEW, Text.OVERVIEW_SUBTITLE),
        BUTTONS(Text.NAV_BUTTONS, Text.BUTTONS_SUBTITLE),
        INPUTS(Text.NAV_INPUTS, Text.INPUTS_SUBTITLE),
        LISTS(Text.NAV_LISTS, Text.LISTS_SUBTITLE),
        DIALOGS(Text.NAV_DIALOGS, Text.DIALOGS_SUBTITLE),
        ABOUT(Text.NAV_ABOUT, Text.ABOUT_SUBTITLE);

        final Text title;
        final Text subtitle;

        Tab(Text title, Text subtitle) {
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private final UiContext ctx;
    private final boolean overlayMode;
    private final Runnable closeAction;
    private AdwaitaUi ui;
    private Table host;
    private int selectedTab;
    private boolean disposed;
    private boolean rebuildScheduled;
    private AdwaitaButton focusTarget;

    public DemoPage(UiContext ctx, boolean overlayMode, Runnable closeAction) {
        if (ctx == null) {
            throw new NullPointerException("ctx");
        }
        this.ctx = ctx;
        this.overlayMode = overlayMode;
        this.closeAction = closeAction;
        this.ui = new AdwaitaUi(ctx);
        AdwaitaTheme.get().subscribe(this);
    }

    public void attach(Table host) {
        if (disposed || host == null) {
            return;
        }
        this.host = host;
        rebuildNow();
    }

    @Override
    public void onThemeChanged(ThemeMode mode, ThemeTokens tokens, String language) {
        if (host != null && !disposed) {
            requestRebuild();
        }
    }

    public void requestRebuild() {
        if (disposed || host == null || rebuildScheduled) {
            return;
        }
        rebuildScheduled = true;
        try {
            SheepApi.scheduler().runLater(0L, new Runnable() {
                @Override
                public void run() {
                    rebuildScheduled = false;
                    if (!disposed) {
                        rebuildNow();
                    }
                }
            });
        } catch (Throwable t) {
            rebuildScheduled = false;
            rebuildNow();
        }
    }

    private void rebuildNow() {
        if (disposed || host == null) {
            return;
        }
        try {
            clearFocusIfOwned();
            host.clearChildren();
            final AdwaitaTheme theme = AdwaitaTheme.get();
            final String lang = theme.language();
            final AdwaitaUi currentUi = new AdwaitaUi(ctx);
            this.ui = currentUi;
            this.focusTarget = null;
            final ThemeTokens t = currentUi.tokens();
            final int tabIndex = Math.max(0, Math.min(Tab.values().length - 1, selectedTab));

            AdwaitaCard window = currentUi.windowCard();

            Table controls = new Table();
            controls.right();
            AdwaitaButton lightBtn = currentUi.toggleChip(t(Text.HEADER_LIGHT, lang),
                    theme.mode() == ThemeMode.LIGHT, new Runnable() {
                        @Override
                        public void run() {
                            AdwaitaTheme.get().setMode(ThemeMode.LIGHT);
                            requestRebuild();
                        }
                    });
            AdwaitaButton darkBtn = currentUi.toggleChip(t(Text.HEADER_DARK, lang),
                    theme.mode() == ThemeMode.DARK, new Runnable() {
                        @Override
                        public void run() {
                            AdwaitaTheme.get().setMode(ThemeMode.DARK);
                            requestRebuild();
                        }
                    });
            controls.add(lightBtn).height(t.buttonHeight).padRight(t.space8);
            controls.add(darkBtn).height(t.buttonHeight).padRight(t.space12);

            String langLabel = t(Text.HEADER_LANG_TO_EN, lang);
            AdwaitaButton langBtn = currentUi.toggleChip(langLabel, false, new Runnable() {
                @Override
                public void run() {
                    AdwaitaTheme.get().toggleLanguage();
                    requestRebuild();
                }
            });
            controls.add(langBtn).height(t.buttonHeight);
            if (overlayMode && closeAction != null) {
                AdwaitaButton closeBtn = currentUi.secondaryButton(t(Text.HEADER_CLOSE, lang), new Runnable() {
                    @Override
                    public void run() {
                        closeAction.run();
                    }
                });
                controls.add(closeBtn).height(t.buttonHeight).minWidth(96f).padLeft(t.space16);
            }

            AdwaitaHeaderBar header = currentUi.headerBar(
                    t(Text.APP_TITLE, lang), t(Text.APP_SUBTITLE, lang), controls);
            window.add(header).colspan(2).growX().height(LayoutSpec.HEADER_HEIGHT).row();

            Table sidebar = new Table();
            sidebar.top().left();
            sidebar.setBackground(currentUi.sidebarBackground());
            sidebar.pad(t.space16);
            sidebar.add(currentUi.fonts().label(t(Text.SIDEBAR_HEADER, lang), t.fontCaption,
                    currentUi.color(t.muted), false)).left().padLeft(t.space8).padBottom(t.space12).row();

            final Tab[] tabs = Tab.values();
            for (int i = 0; i < tabs.length; i++) {
                final int idx = i;
                AdwaitaButton nav = currentUi.navButton(t(tabs[i].title, lang), selectedTab == i, new Runnable() {
                    @Override
                    public void run() {
                        selectedTab = idx;
                        requestRebuild();
                    }
                });
                sidebar.add(nav).growX().height(t.navRowHeight).padBottom(t.space4).row();
            }
            sidebar.add().expandY().row();
            sidebar.add(currentUi.fonts().label(t(Text.SIDEBAR_FOOTER, lang), t.fontSmall,
                    currentUi.color(t.muted), false)).left().padLeft(t.space8).row();
            window.add(sidebar).width(LayoutSpec.SIDEBAR_WIDTH).growY();

            Table content = new Table();
            content.setBackground(currentUi.contentBackground());
            content.pad(t.space24, t.space24, t.space24, t.space16);

            Table page = new Table();
            page.top().left();
            page.padRight(t.space8);
            buildTab(page, tabs[tabIndex], lang, t);
            ScrollPane scroll = currentUi.scrollPane(page);
            content.add(scroll).grow().fill();
            window.add(content).grow();

            host.add(window).grow().fill();
            if (focusTarget != null && ctx.stage() != null) {
                ctx.stage().setKeyboardFocus(focusTarget);
            }
        } catch (Throwable t) {
            AdwaitaLog.error("Failed to build Adwaita demo page", t);
            if (host != null) {
                host.clearChildren();
                Table fallback = new Table();
                fallback.add(ctx.kit().label("Sheep Adwaita Theme: demo failed to render (see log)"));
                host.add(fallback).expand().center();
            }
        }
    }

    public void dispose() {
        disposed = true;
        AdwaitaTheme.get().unsubscribe(this);
        clearFocusIfOwned();
        if (host != null) {
            host.clearChildren();
            host = null;
        }
    }

    private void clearFocusIfOwned() {
        if (ctx.stage() == null || host == null) {
            return;
        }
        Actor focus = ctx.stage().getKeyboardFocus();
        if (focus != null && isDescendantOf(focus, host)) {
            ctx.stage().setKeyboardFocus(null);
        }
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

    private static String t(Text key, String lang) {
        return DemoStrings.t(key, lang);
    }

    // ------------------------------------------------------------------
    // Tab builders
    // ------------------------------------------------------------------

    private void buildTab(Table page, Tab tab, final String lang, final ThemeTokens t) {
        page.add(ui.title(t(tab.title, lang))).growX().left().padBottom(6f).row();
        page.add(ui.captionWrap(t(tab.subtitle, lang))).growX().left().padBottom(16f).row();
        Image divider = ui.divider();
        page.add(divider).growX().height(1f).padBottom(20f).row();
        switch (tab) {
            case OVERVIEW:
                buildOverview(page, lang, t);
                break;
            case BUTTONS:
                buildButtons(page, lang, t);
                break;
            case INPUTS:
                buildInputs(page, lang, t);
                break;
            case LISTS:
                buildLists(page, lang, t);
                break;
            case DIALOGS:
                buildDialogs(page, lang, t);
                break;
            case ABOUT:
                buildAbout(page, lang, t);
                break;
            default:
                buildOverview(page, lang, t);
                break;
        }
    }

    private AdwaitaCard addCard(Table page, String title, String subtitle) {
        AdwaitaCard card = ui.card();
        card.defaults().left();
        if (title != null && !title.isEmpty()) {
            card.add(ui.cardTitle(title)).growX().left().padBottom(subtitle != null && !subtitle.isEmpty() ? 4f : 12f).row();
        }
        if (subtitle != null && !subtitle.isEmpty()) {
            card.add(ui.captionWrap(subtitle)).growX().left().padBottom(12f).row();
        }
        page.add(card).growX().padBottom(ui.tokens().space16).row();
        return card;
    }

    private Runnable clickToast(final Text labelKey, final String lang) {
        return new Runnable() {
            @Override
            public void run() {
                ui.toast(DemoStrings.t(Text.TOAST_CLICK_DEMO, lang,
                        DemoStrings.t(labelKey, lang)), AdwaitaToast.Kind.INFO);
            }
        };
    }

    private void buildOverview(Table page, String lang, final ThemeTokens t) {
        AdwaitaCard palette = addCard(page, t(Text.SECTION_PALETTE, lang), t(Text.PALETTE_DESC, lang));
        Table grid = new Table();
        grid.left();
        int[] colors = new int[]{
                t.window, t.view, t.headerbar, t.sidebar, t.border, t.text,
                t.muted, t.accent, t.selection, t.success, t.warning, t.error
        };
        Text[] names = new Text[]{
                Text.TOKEN_WINDOW, Text.TOKEN_VIEW, Text.TOKEN_HEADERBAR, Text.TOKEN_SIDEBAR,
                Text.TOKEN_BORDER, Text.TOKEN_TEXT, Text.TOKEN_MUTED, Text.TOKEN_ACCENT,
                Text.TOKEN_SELECTION, Text.TOKEN_SUCCESS, Text.TOKEN_WARNING, Text.TOKEN_ERROR
        };
        for (int i = 0; i < colors.length; i++) {
            grid.add(swatch(t(names[i], lang), colors[i], t)).growX().left().padRight(t.space16).padBottom(t.space12);
            if ((i + 1) % 3 == 0) {
                grid.row();
            }
        }
        palette.add(grid).growX().left().row();

        AdwaitaCard spacingCard = addCard(page, t(Text.SECTION_SPACING, lang), t(Text.SPACING_DESC, lang));
        Table spacing = new Table();
        spacing.left().bottom();
        int[] values = new int[]{4, 8, 12, 16, 24};
        for (int value : values) {
            Table item = new Table();
            item.bottom();
            Image bar = new Image(ui.drawables().fixedRounded(56, value, Math.min(4f, value * 0.5f), t.accent, 0, 0f));
            item.add(bar).size(56f, value).bottom();
            item.row();
            item.add(ui.fonts().label(value + " px", 14f, ui.color(t.muted), false)).padTop(t.space8);
            spacing.add(item).bottom().padRight(t.space24);
        }
        spacingCard.add(spacing).left().padBottom(t.space12).row();
        spacingCard.add(ui.captionWrap(t(Text.SPACING_CAPTION, lang))).growX().left().row();

        AdwaitaCard typo = addCard(page, t(Text.SECTION_TYPOGRAPHY, lang), t(Text.TYPO_DESC, lang));
        addTypoRow(typo, t(Text.TYPO_TITLE_SAMPLE, lang), t(Text.TYPO_TITLE_META, lang),
                t.fontTitle, t.text, t);
        addTypoRow(typo, t(Text.TYPO_SECTION_SAMPLE, lang), t(Text.TYPO_SECTION_META, lang),
                t.fontSection, t.text, t);
        addTypoRow(typo, t(Text.TYPO_BODY_SAMPLE, lang), t(Text.TYPO_BODY_META, lang),
                t.fontBody, t.text, t);
        addTypoRow(typo, t(Text.TYPO_CAPTION_SAMPLE, lang), t(Text.TYPO_CAPTION_META, lang),
                t.fontCaption, t.muted, t);
    }

    private Table swatch(String label, int argb, ThemeTokens t) {
        Table sw = new Table();
        sw.left();
        Table chip = new Table();
        chip.setBackground(ui.drawables().roundedCorners(argb, t.border, 1f, 8f, 8f, 8f, 8f));
        sw.add(chip).size(56f, 40f).padRight(t.space12);
        Table text = new Table();
        text.left();
        text.add(ui.fonts().label(label, 15f, ui.color(t.text), false)).left();
        text.row();
        text.add(ui.fonts().label(ColorMath.toHex(argb), 14f, ui.color(t.muted), false)).left();
        sw.add(text).left();
        return sw;
    }

    private void addTypoRow(AdwaitaCard card, String sample, String meta, float size, int argb, ThemeTokens t) {
        card.add(ui.fonts().label(sample, size, ui.color(argb), false)).growX().left().padTop(t.space4).row();
        card.add(ui.fonts().label(meta, 14f, ui.color(t.muted), false)).left().padBottom(t.space12).row();
    }

    private void buildButtons(Table page, final String lang, final ThemeTokens t) {
        AdwaitaCard variants = addCard(page, t(Text.SECTION_BUTTON_VARIANTS, lang),
                t(Text.BUTTONS_VARIANTS_DESC, lang));

        Table row1 = new Table();
        row1.left();
        row1.add(ui.primaryButton(t(Text.BTN_PRIMARY, lang), clickToast(Text.BTN_PRIMARY, lang)))
                .height(t.buttonHeight).minWidth(150f).padRight(t.space12);
        row1.add(ui.secondaryButton(t(Text.BTN_SECONDARY, lang), clickToast(Text.BTN_SECONDARY, lang)))
                .height(t.buttonHeight).minWidth(150f).padRight(t.space12);
        row1.add(ui.dangerButton(t(Text.BTN_DANGER, lang), clickToast(Text.BTN_DANGER, lang)))
                .height(t.buttonHeight).minWidth(150f).padRight(t.space12);
        row1.add(ui.flatButton(t(Text.BTN_FLAT, lang), clickToast(Text.BTN_FLAT, lang)))
                .height(t.buttonHeight).minWidth(130f);
        variants.add(row1).growX().left().padBottom(t.space12).row();

        Table row2 = new Table();
        row2.left();
        AdwaitaButton iconButton = ui.iconTextButton(ui.drawables().iconPlus(t.onAccent),
                t(Text.BTN_ICON, lang), AdwaitaUi.ButtonKind.PRIMARY, clickToast(Text.BTN_ICON, lang));
        row2.add(iconButton).height(t.buttonHeight).minWidth(170f).padRight(t.space12);
        AdwaitaButton disabledButton = ui.secondaryButton(t(Text.BTN_DISABLED, lang), null);
        disabledButton.setDisabled(true);
        row2.add(disabledButton).height(t.buttonHeight).minWidth(150f).padRight(t.space12);
        AdwaitaButton focusedButton = ui.primaryButton(t(Text.BTN_FOCUSED, lang),
                clickToast(Text.BTN_FOCUSED, lang));
        row2.add(focusedButton).height(t.buttonHeight).minWidth(150f);
        this.focusTarget = focusedButton;
        variants.add(row2).growX().left().row();

        AdwaitaCard states = addCard(page, t(Text.SECTION_BUTTON_STATES, lang),
                t(Text.BUTTONS_STATES_DESC, lang));
        Table stateRow = new Table();
        stateRow.left();
        stateRow.add(ui.secondaryButton(t(Text.BTN_NORMAL, lang), clickToast(Text.BTN_NORMAL, lang)))
                .height(t.buttonHeight).minWidth(150f).padRight(t.space12);
        AdwaitaButton disabled2 = ui.secondaryButton(t(Text.BTN_DISABLED, lang), null);
        disabled2.setDisabled(true);
        stateRow.add(disabled2).height(t.buttonHeight).minWidth(150f).padRight(t.space12);
        stateRow.add(ui.toggleChip(t(Text.BTN_SELECTED, lang), true, clickToast(Text.BTN_SELECTED, lang)))
                .height(t.buttonHeight).minWidth(140f).padRight(t.space12);
        stateRow.add(ui.toggleChip(t(Text.BTN_UNSELECTED, lang), false, clickToast(Text.BTN_UNSELECTED, lang)))
                .height(t.buttonHeight).minWidth(140f);
        states.add(stateRow).growX().left().padBottom(t.space12).row();
        states.add(ui.captionWrap(t(Text.HINT_BUTTON_STATES, lang))).growX().left().row();
    }

    private void buildInputs(Table page, final String lang, final ThemeTokens t) {
        AdwaitaCard fields = addCard(page, t(Text.SECTION_TEXT_FIELDS, lang),
                t(Text.TEXT_FIELDS_DESC, lang));
        fields.add(ui.fonts().label(t(Text.FIELD_NAME, lang), 16f, ui.color(t.text), false))
                .left().padBottom(t.space4).row();
        AdwaitaTextField nameField = ui.textField("", t(Text.FIELD_NAME_HINT, lang));
        fields.add(nameField).width(560f).height(t.inputHeight).left().padBottom(t.space12).row();

        fields.add(ui.fonts().label(t(Text.FIELD_EMAIL, lang), 16f, ui.color(t.text), false))
                .left().padBottom(t.space4).row();
        AdwaitaTextField emailField = ui.textField(t(Text.FIELD_EMAIL_VALUE, lang), "");
        fields.add(emailField).width(560f).height(t.inputHeight).left().padBottom(t.space12).row();

        fields.add(ui.fonts().label(t(Text.FIELD_ERROR, lang), 16f, ui.color(t.text), false))
                .left().padBottom(t.space4).row();
        AdwaitaTextField errorField = ui.errorField(t(Text.FIELD_ERROR_VALUE, lang), "");
        fields.add(errorField).width(560f).height(t.inputHeight).left().padBottom(t.space4).row();
        fields.add(ui.fonts().label(t(Text.FIELD_ERROR_MSG, lang), 14f, ui.color(t.error), false))
                .left().padBottom(t.space12).row();

        fields.add(ui.fonts().label(t(Text.FIELD_DISABLED, lang), 16f, ui.color(t.text), false))
                .left().padBottom(t.space4).row();
        AdwaitaTextField disabledField = ui.disabledTextField(t(Text.FIELD_DISABLED_VALUE, lang), "");
        fields.add(disabledField).width(560f).height(t.inputHeight).left().row();

        AdwaitaCard selection = addCard(page, t(Text.SECTION_SELECTION, lang),
                t(Text.SELECTION_DESC, lang));
        final Text check1Label = Text.CHECK_LABEL_1;
        AdwaitaCheckBox check1 = ui.checkBox(t(Text.CHECK_LABEL_1, lang), true, false,
                v -> ui.toast(DemoStrings.t(Text.TOGGLE_TOAST, lang, t(check1Label, lang), String.valueOf(v)),
                        AdwaitaToast.Kind.INFO));
        selection.add(check1).growX().height(t.touchTarget).left().padBottom(t.space4).row();
        AdwaitaCheckBox check2 = ui.checkBox(t(Text.CHECK_LABEL_2, lang), false, false, null);
        selection.add(check2).growX().height(t.touchTarget).left().padBottom(t.space4).row();
        AdwaitaCheckBox check3 = ui.checkBox(t(Text.CHECK_LABEL_DISABLED, lang), true, true, null);
        selection.add(check3).growX().height(t.touchTarget).left().padBottom(t.space12).row();

        final Text switch1Label = Text.SWITCH_LABEL_1;
        Table switch1 = ui.switchRow(t(Text.SWITCH_LABEL_1, lang), false, false,
                v -> ui.toast(DemoStrings.t(Text.TOGGLE_TOAST, lang, t(switch1Label, lang), String.valueOf(v)),
                        AdwaitaToast.Kind.INFO));
        selection.add(switch1).growX().height(t.touchTarget).left().padBottom(t.space4).row();
        Table switch2 = ui.switchRow(t(Text.SWITCH_LABEL_2, lang), true, false, null);
        selection.add(switch2).growX().height(t.touchTarget).left().padBottom(t.space4).row();
        Table switch3 = ui.switchRow(t(Text.SWITCH_LABEL_DISABLED, lang), false, true, null);
        selection.add(switch3).growX().height(t.touchTarget).left().row();

        AdwaitaCard range = addCard(page, t(Text.SECTION_RANGE, lang), t(Text.RANGE_DESC, lang));

        Table sliderRow = new Table();
        sliderRow.left();
        sliderRow.add(ui.label(t(Text.SLIDER_LABEL, lang))).width(200f).left();
        final Label sliderValue = ui.body("35%");
        AdwaitaSlider slider = ui.slider(0f, 100f, 1f, 35f,
                v -> sliderValue.setText(Math.round(v) + "%"));
        sliderRow.add(slider).growX().height(t.touchTarget).padLeft(t.space12).padRight(t.space12);
        sliderRow.add(sliderValue).width(72f).right();
        range.add(sliderRow).growX().left().padBottom(t.space12).row();

        Table progressRow = new Table();
        progressRow.left();
        progressRow.add(ui.label(t(Text.PROGRESS_LABEL, lang))).width(200f).left();
        ProgressBar progress = ui.progressBar(0f, 100f, 65f);
        progressRow.add(progress).growX().height(12f).padLeft(t.space12).padRight(t.space12);
        progressRow.add(ui.body("65%")).width(72f).right();
        range.add(progressRow).growX().left().padBottom(t.space16).row();

        String[] items = new String[]{
                t(Text.SELECT_OPTION_A, lang),
                t(Text.SELECT_OPTION_B, lang),
                t(Text.SELECT_OPTION_C, lang)
        };
        Table selectRow = new Table();
        selectRow.left();
        selectRow.add(ui.label(t(Text.SELECT_LABEL, lang))).width(200f).left();
        final AdwaitaSelectBox selectBox = ui.selectBox(items, t(Text.SELECT_OPTION_B, lang), false);
        selectBox.box().addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String value = selectBox.selected();
                ui.toast(DemoStrings.t(Text.TOAST_CLICK_DEMO, lang, String.valueOf(value)),
                        AdwaitaToast.Kind.INFO);
            }
        });
        selectRow.add(selectBox).growX().height(t.inputHeight).padLeft(t.space12).padRight(t.space12);
        selectRow.add().width(72f);
        range.add(selectRow).growX().left().padBottom(t.space12).row();

        Table disabledSelectRow = new Table();
        disabledSelectRow.left();
        disabledSelectRow.add(ui.label(t(Text.SELECT_DISABLED_LABEL, lang))).width(200f).left();
        AdwaitaSelectBox disabledSelect = ui.selectBox(items, t(Text.SELECT_OPTION_A, lang), true);
        disabledSelectRow.add(disabledSelect).growX().height(t.inputHeight).padLeft(t.space12).padRight(t.space12);
        disabledSelectRow.add().width(72f);
        range.add(disabledSelectRow).growX().left().row();
    }

    private AdwaitaCard buildSmallCard(final String lang, final ThemeTokens t, final Text title,
                                       final Text body, final Text meta, final Text action) {
        AdwaitaCard card = ui.card();
        card.defaults().left();
        card.add(ui.cardTitle(t(title, lang))).growX().left().padBottom(t.space8).row();
        card.add(ui.bodyWrap(t(body, lang))).growX().left().padBottom(t.space12).row();
        card.add(ui.caption(t(meta, lang))).growX().left().padBottom(t.space12).row();
        card.add(ui.secondaryButton(t(action, lang), clickToast(action, lang)))
                .height(t.buttonHeight).minWidth(150f).left().row();
        return card;
    }

    private void buildLists(Table page, final String lang, final ThemeTokens t) {
        AdwaitaCard heading = ui.card();
        heading.add(ui.cardTitle(t(Text.SECTION_CARDS, lang))).growX().left().padBottom(t.space4).row();
        heading.add(ui.captionWrap(t(Text.CARDS_DESC, lang))).growX().left().row();
        page.add(heading).growX().padBottom(t.space12).row();

        Table cardsRow = new Table();
        cardsRow.top();
        AdwaitaCard card1 = buildSmallCard(lang, t, Text.CARD_1_TITLE, Text.CARD_1_BODY,
                Text.CARD_1_META, Text.CARD_1_ACTION);
        AdwaitaCard card2 = buildSmallCard(lang, t, Text.CARD_2_TITLE, Text.CARD_2_BODY,
                Text.CARD_2_META, Text.CARD_2_ACTION);
        cardsRow.add(card1).growX().top().left().padRight(t.space16);
        cardsRow.add(card2).growX().top().left();
        page.add(cardsRow).growX().padBottom(t.space24).row();

        AdwaitaCard listCard = addCard(page, t(Text.SECTION_LIST_ROWS, lang), t(Text.LISTS_DESC, lang));
        Table listBox = new Table();
        listBox.setBackground(ui.drawables().roundedCorners(t.window, t.border, 1f, 12f, 12f, 12f, 12f));
        listBox.pad(t.space8);
        final Text row1Title = Text.ROW_1_TITLE;
        listBox.add(ui.listRow(t(Text.ROW_1_TITLE, lang), t(Text.ROW_1_SUB, lang),
                t(Text.ROW_1_BADGE, lang), true, true, new Runnable() {
                    @Override
                    public void run() {
                        ui.toast(DemoStrings.t(Text.ROW_SELECTED_TOAST, lang,
                                t(row1Title, lang)), AdwaitaToast.Kind.INFO);
                    }
                })).growX().height(60f).padBottom(t.space4).row();
        listBox.add(ui.listRow(t(Text.ROW_2_TITLE, lang), t(Text.ROW_2_SUB, lang),
                t(Text.ROW_2_BADGE, lang), false, true, clickToast(Text.ROW_2_TITLE, lang)))
                .growX().height(60f).padBottom(t.space4).row();
        listBox.add(ui.listRow(t(Text.ROW_3_TITLE, lang), t(Text.ROW_3_SUB, lang),
                t(Text.ROW_3_BADGE, lang), false, true, clickToast(Text.ROW_3_TITLE, lang)))
                .growX().height(60f).padBottom(t.space4).row();
        listBox.add(ui.listRow(t(Text.ROW_4_TITLE, lang), t(Text.ROW_4_SUB, lang),
                t(Text.ROW_4_BADGE, lang), false, false, null))
                .growX().height(60f).row();
        listCard.add(listBox).growX().left().row();
    }

    private void buildDialogs(Table page, final String lang, final ThemeTokens t) {
        AdwaitaCard dialogCard = addCard(page, t(Text.SECTION_DIALOGS, lang),
                t(Text.DIALOGS_DESC, lang));
        Table dialogRow1 = new Table();
        dialogRow1.left();
        dialogRow1.add(ui.primaryButton(t(Text.DLG_INFO_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.showInfoDialog(t(Text.DLG_INFO_TITLE, lang), t(Text.DLG_INFO_MSG, lang),
                        t(Text.DLG_OK, lang), new Runnable() {
                            @Override
                            public void run() {
                                ui.toast(t(Text.DLG_CONFIRMED_TOAST, lang), AdwaitaToast.Kind.SUCCESS);
                            }
                        });
            }
        })).height(t.buttonHeight).minWidth(180f).padRight(t.space12);
        dialogRow1.add(ui.secondaryButton(t(Text.DLG_CONFIRM_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.showConfirmDialog(t(Text.DLG_CONFIRM_TITLE, lang), t(Text.DLG_CONFIRM_MSG, lang),
                        t(Text.DLG_OK, lang), t(Text.DLG_CANCEL, lang), false,
                        new Runnable() {
                            @Override
                            public void run() {
                                ui.toast(t(Text.DLG_CONFIRMED_TOAST, lang), AdwaitaToast.Kind.SUCCESS);
                            }
                        }, new Runnable() {
                            @Override
                            public void run() {
                                ui.toast(t(Text.DLG_CANCELLED_TOAST, lang), AdwaitaToast.Kind.INFO);
                            }
                        });
            }
        })).height(t.buttonHeight).minWidth(200f).padRight(t.space12);
        dialogRow1.add(ui.dangerButton(t(Text.DLG_DANGER_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.showConfirmDialog(t(Text.DLG_DANGER_TITLE, lang), t(Text.DLG_DANGER_MSG, lang),
                        t(Text.DLG_OK, lang), t(Text.DLG_CANCEL, lang), true,
                        new Runnable() {
                            @Override
                            public void run() {
                                ui.toast(t(Text.DLG_DANGER_CONFIRMED_TOAST, lang), AdwaitaToast.Kind.WARNING);
                            }
                        }, new Runnable() {
                            @Override
                            public void run() {
                                ui.toast(t(Text.DLG_CANCELLED_TOAST, lang), AdwaitaToast.Kind.INFO);
                            }
                        });
            }
        })).height(t.buttonHeight).minWidth(190f);
        dialogCard.add(dialogRow1).growX().left().padBottom(t.space12).row();

        dialogCard.add(ui.secondaryButton(t(Text.DLG_INPUT_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.showInputDialog(t(Text.DLG_INPUT_TITLE, lang), t(Text.DLG_INPUT_MSG, lang),
                        t(Text.DLG_INPUT_INITIAL, lang), t(Text.DLG_INPUT_HINT, lang),
                        t(Text.DLG_OK, lang), t(Text.DLG_CANCEL, lang),
                        input -> ui.toast(DemoStrings.t(Text.DLG_INPUT_RESULT, lang,
                                input == null ? "" : input), AdwaitaToast.Kind.INFO));
            }
        })).height(t.buttonHeight).minWidth(190f).left().row();

        AdwaitaCard toastCard = addCard(page, t(Text.SECTION_TOASTS, lang), t(Text.TOASTS_DESC, lang));
        Table toastRow = new Table();
        toastRow.left();
        toastRow.add(ui.primaryButton(t(Text.TOAST_INFO_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.toast(t(Text.TOAST_INFO_MSG, lang), AdwaitaToast.Kind.INFO);
            }
        })).height(t.buttonHeight).minWidth(130f).padRight(t.space12);
        toastRow.add(ui.secondaryButton(t(Text.TOAST_SUCCESS_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.toast(t(Text.TOAST_SUCCESS_MSG, lang), AdwaitaToast.Kind.SUCCESS);
            }
        })).height(t.buttonHeight).minWidth(130f).padRight(t.space12);
        toastRow.add(ui.secondaryButton(t(Text.TOAST_WARNING_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.toast(t(Text.TOAST_WARNING_MSG, lang), AdwaitaToast.Kind.WARNING);
            }
        })).height(t.buttonHeight).minWidth(130f).padRight(t.space12);
        toastRow.add(ui.dangerButton(t(Text.TOAST_ERROR_BTN, lang), new Runnable() {
            @Override
            public void run() {
                ui.toast(t(Text.TOAST_ERROR_MSG, lang), AdwaitaToast.Kind.ERROR);
            }
        })).height(t.buttonHeight).minWidth(130f);
        toastCard.add(toastRow).growX().left().row();

        AdwaitaCard banners = addCard(page, t(Text.SECTION_BANNERS, lang), t(Text.BANNERS_DESC, lang));
        banners.add(ui.banner(AdwaitaUi.BannerKind.INFO, t(Text.BANNER_INFO_TITLE, lang),
                t(Text.BANNER_INFO_MSG, lang))).growX().left().padBottom(t.space12).row();
        banners.add(ui.banner(AdwaitaUi.BannerKind.SUCCESS, t(Text.BANNER_SUCCESS_TITLE, lang),
                t(Text.BANNER_SUCCESS_MSG, lang))).growX().left().padBottom(t.space12).row();
        banners.add(ui.banner(AdwaitaUi.BannerKind.WARNING, t(Text.BANNER_WARNING_TITLE, lang),
                t(Text.BANNER_WARNING_MSG, lang))).growX().left().padBottom(t.space12).row();
        banners.add(ui.banner(AdwaitaUi.BannerKind.ERROR, t(Text.BANNER_ERROR_TITLE, lang),
                t(Text.BANNER_ERROR_MSG, lang))).growX().left().row();
    }

    private void buildAbout(Table page, final String lang, final ThemeTokens t) {
        AdwaitaTheme theme = AdwaitaTheme.get();
        AdwaitaCard profile = ui.card();
        profile.defaults().left();
        Table profileRow = new Table();
        profileRow.left();
        Stack icon = new Stack();
        Image iconBg = new Image(ui.drawables().fixedRounded(72, 72, 16f, t.accent, t.accentBorder, 1f));
        icon.add(iconBg);
        Label iconLetter = ui.fonts().label(t(Text.ABOUT_ICON_LETTER, lang), 36f, ui.color(t.onAccent), false);
        iconLetter.setAlignment(Align.center);
        icon.add(iconLetter);
        profileRow.add(icon).size(72f, 72f).padRight(t.space16);
        Table profileText = new Table();
        profileText.left();
        profileText.add(ui.fonts().label("Sheep Adwaita Theme (GTK4)", 26f, ui.color(t.text), false)).left();
        profileText.row();
        profileText.add(ui.caption(AdwaitaTheme.MOD_ID + " · v" + AdwaitaTheme.VERSION)).left().padTop(4f);
        profileRow.add(profileText).left();
        profile.add(profileRow).left().padBottom(t.space16).row();
        profile.add(ui.bodyWrap(t(Text.ABOUT_DESC, lang))).growX().left().row();
        page.add(profile).growX().padBottom(t.space16).row();

        AdwaitaCard info = ui.card();
        info.defaults().left();
        addInfoRow(info, t(Text.ABOUT_VERSION, lang), AdwaitaTheme.VERSION, t, false);
        addInfoRow(info, t(Text.ABOUT_MOD_ID, lang), AdwaitaTheme.MOD_ID, t, false);
        addInfoRow(info, t(Text.ABOUT_AUTHOR, lang), t(Text.ABOUT_AUTHOR_VALUE, lang), t, false);
        String themeText = theme.mode() == ThemeMode.LIGHT
                ? t(Text.THEME_LIGHT_NAME, lang) : t(Text.THEME_DARK_NAME, lang);
        addInfoRow(info, t(Text.ABOUT_THEME, lang), themeText + " (" + theme.mode().key() + ")", t, false);
        String langText = theme.isChinese() ? t(Text.LANG_ZH_NAME, lang) : t(Text.LANG_EN_NAME, lang);
        addInfoRow(info, t(Text.ABOUT_LANG, lang), langText + " (" + theme.language() + ")", t, false);
        addInfoRow(info, t(Text.ABOUT_LOADER, lang), safeLoaderVersion(), t, false);
        addInfoRow(info, t(Text.ABOUT_API, lang), safeApiVersion(), t, false);
        String configPath;
        try {
            configPath = SheepApi.configDir(AdwaitaTheme.MOD_ID).resolve(AdwaitaTheme.CONFIG_FILE).toString();
        } catch (Throwable ignored) {
            configPath = "sheep-mod/.sheep/config/sheep.theme.adwaita/config.json";
        }
        addInfoRow(info, t(Text.ABOUT_CONFIG, lang), configPath, t, true);
        addInfoRow(info, t(Text.ABOUT_FONT, lang), t(Text.ABOUT_FONT_VALUE, lang), t, true);
        addInfoRow(info, t(Text.ABOUT_LICENSE, lang), t(Text.ABOUT_LICENSE_VALUE, lang), t, true);
        page.add(info).growX().padBottom(t.space16).row();

        AdwaitaCard reuse = addCard(page, t(Text.ABOUT_REUSE_TITLE, lang), null);
        reuse.add(ui.bodyWrap(t(Text.ABOUT_REUSE_MSG, lang))).growX().left().row();

        AdwaitaCard compliance = addCard(page, t(Text.ABOUT_COMPLIANCE_TITLE, lang), null);
        compliance.add(ui.bodyWrap(t(Text.ABOUT_COMPLIANCE_MSG, lang))).growX().left().row();
    }

    private void addInfoRow(AdwaitaCard card, String label, String value, ThemeTokens t, boolean wrap) {
        Table row = new Table();
        row.left();
        row.add(ui.fonts().label(label, 16f, ui.color(t.muted), false)).width(210f).top().left();
        Label valueLabel = ui.fonts().label(value, 17f, ui.color(t.text), wrap);
        if (wrap) {
            row.add(valueLabel).growX().left().top();
        } else {
            row.add(valueLabel).growX().left().top();
        }
        card.add(row).growX().left().padBottom(t.space12).row();
    }

    private static String safeLoaderVersion() {
        try {
            return SheepApi.loaderVersion();
        } catch (Throwable ignored) {
            return "-";
        }
    }

    private static String safeApiVersion() {
        try {
            return SheepApi.API_VERSION;
        } catch (Throwable ignored) {
            return "-";
        }
    }
}
