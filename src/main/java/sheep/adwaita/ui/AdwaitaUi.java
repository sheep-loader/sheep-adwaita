package sheep.adwaita.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import sheep.adwaita.AdwaitaTheme;
import sheep.adwaita.theme.ColorMath;
import sheep.adwaita.theme.ThemeTokens;
import sheep.api.ui.UiContext;
import sheep.api.ui.UiTheme;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Public widget factory for the Sheep Adwaita Theme. Every widget is composed
 * from shared libGDX Scene2D controls and themed programmatic drawables; the
 * official UiKit/Skin controls are never replaced or mutated.
 *
 * Use from any overlay/settings page after the first UI frame:
 * {@code AdwaitaUi ui = new AdwaitaUi(ctx);}
 */
public final class AdwaitaUi {
    public enum ButtonKind {
        PRIMARY, SECONDARY, DANGER, FLAT
    }

    public enum BannerKind {
        INFO, SUCCESS, WARNING, ERROR
    }

    private static final float BUTTON_FOCUS_PAD = 5f;

    private final UiContext context;
    private final Skin skin;
    private final ThemeTokens tokens;
    private final AdwaitaDrawables drawables;
    private final AdwaitaFonts fonts;
    private final Map<Integer, Color> colorCache = new HashMap<Integer, Color>();

    public AdwaitaUi(UiContext context) {
        if (context == null) {
            throw new NullPointerException("context");
        }
        this.context = context;
        this.skin = context.kit().skin();
        AdwaitaTheme theme = AdwaitaTheme.get();
        this.tokens = theme.tokens();
        this.drawables = theme.drawables();
        UiTheme uiTheme = context.theme();
        this.fonts = new AdwaitaFonts(skin, uiTheme);
    }

    public UiContext context() {
        return context;
    }

    public Skin skin() {
        return skin;
    }

    public ThemeTokens tokens() {
        return tokens;
    }

    public AdwaitaDrawables drawables() {
        return drawables;
    }

    public AdwaitaFonts fonts() {
        return fonts;
    }

    public Color color(int argb) {
        Integer key = Integer.valueOf(argb);
        Color cached = colorCache.get(key);
        if (cached == null) {
            cached = new Color(
                    ColorMath.red(argb) / 255f,
                    ColorMath.green(argb) / 255f,
                    ColorMath.blue(argb) / 255f,
                    ColorMath.alpha(argb) / 255f);
            colorCache.put(key, cached);
        }
        return cached;
    }

    // ------------------------------------------------------------------
    // Typography
    // ------------------------------------------------------------------

    public Label label(String text) {
        return fonts.label(text, tokens.fontBody, color(tokens.text), false);
    }

    public Label body(String text) {
        return fonts.label(text, tokens.fontBody, color(tokens.text), false);
    }

    public Label bodyWrap(String text) {
        return fonts.label(text, tokens.fontBody, color(tokens.text), true);
    }

    public Label muted(String text) {
        return fonts.label(text, tokens.fontCaption, color(tokens.muted), false);
    }

    public Label caption(String text) {
        return fonts.label(text, tokens.fontCaption, color(tokens.muted), false);
    }

    public Label captionWrap(String text) {
        return fonts.label(text, tokens.fontCaption, color(tokens.muted), true);
    }

    public Label small(String text) {
        return fonts.label(text, tokens.fontSmall, color(tokens.muted), false);
    }

    public Label title(String text) {
        return fonts.label(text, tokens.fontTitle, color(tokens.text), false);
    }

    public Label sectionTitle(String text) {
        return fonts.label(text, tokens.fontSection, color(tokens.text), false);
    }

    public Label cardTitle(String text) {
        return fonts.label(text, tokens.fontBodyLarge, color(tokens.text), false);
    }

    public Label label(String text, float size, int argb, boolean wrap) {
        return fonts.label(text, size, color(argb), wrap);
    }

    // ------------------------------------------------------------------
    // Buttons
    // ------------------------------------------------------------------

    private Drawable controlDrawable(int fill, int border, float borderWidth, float radius, int ringColor,
                                     float padLeft, float padRight, float padTop, float padBottom) {
        boolean ring = ringColor != 0 && ColorMath.alpha(ringColor) != 0;
        Drawable d = drawables.roundedPadded(fill, border, borderWidth, radius, BUTTON_FOCUS_PAD,
                ring ? ringColor : 0,
                ring ? tokens.focusRingWidth : 0f,
                ring ? tokens.focusRingGap : 0f);
        return AdwaitaDrawables.padded(d, padLeft, padRight, padTop, padBottom);
    }

    private TextButton.TextButtonStyle textButtonStyle(ButtonKind kind) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = fonts.bodyFont();
        float r = tokens.radiusButton;
        float pl = tokens.space16;
        float pr = tokens.space16;
        float pt = 6f;
        float pb = 6f;
        int ring = tokens.focusRing;
        switch (kind == null ? ButtonKind.SECONDARY : kind) {
            case PRIMARY:
                style.up = controlDrawable(tokens.accent, tokens.accentBorder, 1f, r, 0, pl, pr, pt, pb);
                style.over = controlDrawable(tokens.accentHover, tokens.accentBorder, 1f, r, 0, pl, pr, pt, pb);
                style.down = controlDrawable(tokens.accentPressed, tokens.accentBorder, 1f, r, 0, pl, pr, pt, pb);
                style.disabled = controlDrawable(tokens.accentDisabled, tokens.accentDisabled, 1f, r, 0, pl, pr, pt, pb);
                style.focused = controlDrawable(tokens.accent, tokens.accentBorder, 1f, r, ring, pl, pr, pt, pb);
                style.fontColor = color(tokens.onAccent);
                style.overFontColor = color(tokens.onAccent);
                style.downFontColor = color(tokens.onAccent);
                style.focusedFontColor = color(tokens.onAccent);
                style.disabledFontColor = color(tokens.onAccentDisabled);
                break;
            case DANGER:
                style.up = controlDrawable(tokens.dangerNormal, tokens.dangerBorder, 1f, r, 0, pl, pr, pt, pb);
                style.over = controlDrawable(tokens.dangerHover, tokens.dangerBorder, 1f, r, 0, pl, pr, pt, pb);
                style.down = controlDrawable(tokens.dangerPressed, tokens.dangerBorder, 1f, r, 0, pl, pr, pt, pb);
                style.disabled = controlDrawable(tokens.dangerDisabled, tokens.dangerDisabled, 1f, r, 0, pl, pr, pt, pb);
                style.focused = controlDrawable(tokens.dangerNormal, tokens.dangerBorder, 1f, r, ring, pl, pr, pt, pb);
                style.fontColor = color(tokens.onDanger);
                style.overFontColor = color(tokens.onDanger);
                style.downFontColor = color(tokens.onDanger);
                style.focusedFontColor = color(tokens.onDanger);
                style.disabledFontColor = color(tokens.onDangerDisabled);
                break;
            case FLAT:
                style.up = controlDrawable(0, 0, 0f, r, 0, pl, pr, pt, pb);
                style.over = controlDrawable(tokens.rowHover, 0, 0f, r, 0, pl, pr, pt, pb);
                style.down = controlDrawable(tokens.rowPressed, 0, 0f, r, 0, pl, pr, pt, pb);
                style.disabled = controlDrawable(0, 0, 0f, r, 0, pl, pr, pt, pb);
                style.focused = controlDrawable(0, 0, 0f, r, ring, pl, pr, pt, pb);
                style.fontColor = color(tokens.text);
                style.overFontColor = color(tokens.text);
                style.downFontColor = color(tokens.text);
                style.focusedFontColor = color(tokens.text);
                style.disabledFontColor = color(tokens.muted);
                break;
            case SECONDARY:
            default:
                style.up = controlDrawable(tokens.buttonNormal, tokens.buttonBorder, 1f, r, 0, pl, pr, pt, pb);
                style.over = controlDrawable(tokens.buttonHover, tokens.buttonBorder, 1f, r, 0, pl, pr, pt, pb);
                style.down = controlDrawable(tokens.buttonPressed, tokens.buttonBorder, 1f, r, 0, pl, pr, pt, pb);
                style.disabled = controlDrawable(tokens.buttonDisabled, tokens.buttonDisabledBorder, 1f, r, 0, pl, pr, pt, pb);
                style.focused = controlDrawable(tokens.buttonNormal, tokens.buttonBorder, 1f, r, ring, pl, pr, pt, pb);
                style.fontColor = color(tokens.text);
                style.overFontColor = color(tokens.text);
                style.downFontColor = color(tokens.text);
                style.focusedFontColor = color(tokens.text);
                style.disabledFontColor = color(tokens.muted);
                break;
        }
        style.pressedOffsetX = 0f;
        style.pressedOffsetY = 0f;
        style.unpressedOffsetX = 0f;
        style.unpressedOffsetY = 0f;
        return style;
    }

    public AdwaitaButton button(String text, ButtonKind kind, Runnable onClick) {
        AdwaitaButton button = new AdwaitaButton(text, textButtonStyle(kind));
        fonts.applyScale(button.getLabel(), tokens.fontButton);
        button.getLabel().setAlignment(Align.center);
        if (onClick != null) {
            addChangeListener(button, onClick);
        }
        return button;
    }

    public AdwaitaButton primaryButton(String text, Runnable onClick) {
        return button(text, ButtonKind.PRIMARY, onClick);
    }

    public AdwaitaButton secondaryButton(String text, Runnable onClick) {
        return button(text, ButtonKind.SECONDARY, onClick);
    }

    public AdwaitaButton dangerButton(String text, Runnable onClick) {
        return button(text, ButtonKind.DANGER, onClick);
    }

    public AdwaitaButton flatButton(String text, Runnable onClick) {
        return button(text, ButtonKind.FLAT, onClick);
    }

    public AdwaitaButton iconTextButton(Drawable icon, String text, ButtonKind kind, Runnable onClick) {
        AdwaitaButton button = new AdwaitaButton(text, textButtonStyle(kind), icon);
        fonts.applyScale(button.getLabel(), tokens.fontButton);
        if (onClick != null) {
            addChangeListener(button, onClick);
        }
        return button;
    }

    /** Segmented/toggle chip used for the header Light/Dark and language switches. */
    public AdwaitaButton toggleChip(String text, boolean selected, Runnable onClick) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = fonts.bodyFont();
        float r = tokens.radiusButton;
        float pl = tokens.space16;
        float pr = tokens.space16;
        float pt = 6f;
        float pb = 6f;
        int ring = tokens.focusRing;
        style.up = controlDrawable(tokens.buttonNormal, tokens.buttonBorder, 1f, r, 0, pl, pr, pt, pb);
        style.over = controlDrawable(tokens.buttonHover, tokens.buttonBorder, 1f, r, 0, pl, pr, pt, pb);
        style.down = controlDrawable(tokens.buttonPressed, tokens.buttonBorder, 1f, r, 0, pl, pr, pt, pb);
        style.disabled = controlDrawable(tokens.buttonDisabled, tokens.buttonDisabledBorder, 1f, r, 0, pl, pr, pt, pb);
        style.focused = controlDrawable(tokens.buttonNormal, tokens.buttonBorder, 1f, r, ring, pl, pr, pt, pb);
        style.checked = controlDrawable(tokens.accent, tokens.accentBorder, 1f, r, 0, pl, pr, pt, pb);
        style.checkedOver = controlDrawable(tokens.accentHover, tokens.accentBorder, 1f, r, 0, pl, pr, pt, pb);
        style.checkedDown = controlDrawable(tokens.accentPressed, tokens.accentBorder, 1f, r, 0, pl, pr, pt, pb);
        style.checkedFocused = controlDrawable(tokens.accent, tokens.accentBorder, 1f, r, ring, pl, pr, pt, pb);
        style.fontColor = color(tokens.text);
        style.overFontColor = color(tokens.text);
        style.downFontColor = color(tokens.text);
        style.focusedFontColor = color(tokens.text);
        style.disabledFontColor = color(tokens.muted);
        style.checkedFontColor = color(tokens.onAccent);
        style.checkedOverFontColor = color(tokens.onAccent);
        style.checkedDownFontColor = color(tokens.onAccent);
        style.checkedFocusedFontColor = color(tokens.onAccent);
        AdwaitaButton button = new AdwaitaButton(text, style);
        fonts.applyScale(button.getLabel(), tokens.fontButton);
        button.setSelectedQuietly(selected);
        if (onClick != null) {
            addChangeListener(button, onClick);
        }
        return button;
    }

    /** Sidebar navigation item with selected/hover/pressed/disabled/focused states. */
    public AdwaitaButton navButton(String text, boolean selected, Runnable onClick) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = fonts.bodyFont();
        float r = tokens.radiusRow;
        int ring = tokens.focusRing;
        style.up = controlDrawable(0, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.over = controlDrawable(tokens.sidebarHover, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.down = controlDrawable(tokens.sidebarPressed, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.disabled = controlDrawable(0, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.focused = controlDrawable(0, 0, 0f, r, ring, 0f, 0f, 0f, 0f);
        style.checked = controlDrawable(tokens.sidebarSelected, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.checkedOver = controlDrawable(tokens.sidebarSelectedHover, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.checkedDown = controlDrawable(tokens.sidebarSelectedHover, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.checkedFocused = controlDrawable(tokens.sidebarSelected, 0, 0f, r, ring, 0f, 0f, 0f, 0f);
        style.fontColor = color(tokens.sidebarText);
        style.overFontColor = color(tokens.sidebarText);
        style.downFontColor = color(tokens.sidebarText);
        style.focusedFontColor = color(tokens.sidebarText);
        style.disabledFontColor = color(tokens.sidebarMutedText);
        style.checkedFontColor = color(tokens.sidebarText);
        style.checkedOverFontColor = color(tokens.sidebarText);
        style.checkedDownFontColor = color(tokens.sidebarText);
        style.checkedFocusedFontColor = color(tokens.sidebarText);
        AdwaitaButton button = new AdwaitaButton(text, style);
        fonts.applyScale(button.getLabel(), tokens.fontButton);
        button.getLabel().setAlignment(Align.left);
        button.getLabelCell().left().expandX().fillX().padLeft(tokens.space16).padRight(tokens.space12);
        button.pad(0f);
        button.setSelectedQuietly(selected);
        if (onClick != null) {
            addChangeListener(button, onClick);
        }
        return button;
    }

    private static void addChangeListener(Button button, final Runnable onClick) {
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (onClick != null) {
                    onClick.run();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // Text fields
    // ------------------------------------------------------------------

    private TextField.TextFieldStyle textFieldStyle(boolean error) {
        TextField.TextFieldStyle style = new TextField.TextFieldStyle();
        style.font = fonts.bodyFont();
        style.fontColor = color(tokens.text);
        style.focusedFontColor = color(tokens.text);
        style.disabledFontColor = color(tokens.inputDisabledText);
        Drawable normal = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.inputBackground, error ? tokens.inputBorderError : tokens.inputBorder, 1f,
                tokens.radiusInput, 0f, 0, 0f, 0f), 12f, 12f, 8f, 8f);
        Drawable focused = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.inputBackground, error ? tokens.inputBorderError : tokens.inputBorderFocused, 2f,
                tokens.radiusInput, 0f, 0, 0f, 0f), 12f, 12f, 8f, 8f);
        Drawable disabled = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.inputDisabled, tokens.buttonDisabledBorder, 1f, tokens.radiusInput, 0f, 0, 0f, 0f),
                12f, 12f, 8f, 8f);
        style.background = normal;
        style.focusedBackground = focused;
        style.disabledBackground = disabled;
        style.cursor = minSize(drawables.flat(tokens.cursor), 2f, -1f);
        style.selection = drawables.flat(tokens.selection);
        style.messageFont = fonts.bodyFont();
        style.messageFontColor = color(tokens.placeholder);
        return style;
    }

    public AdwaitaTextField textField(String text, String hint) {
        AdwaitaTextField field = new AdwaitaTextField(text == null ? "" : text,
                textFieldStyle(false), textFieldStyle(true));
        field.setMessageText(hint == null ? "" : hint);
        return field;
    }

    public AdwaitaTextField errorField(String text, String hint) {
        AdwaitaTextField field = textField(text, hint);
        field.setError(true);
        return field;
    }

    public AdwaitaTextField disabledTextField(String text, String hint) {
        AdwaitaTextField field = textField(text, hint);
        field.setDisabled(true);
        return field;
    }

    // ------------------------------------------------------------------
    // CheckBox / Switch
    // ------------------------------------------------------------------

    public AdwaitaCheckBox checkBox(String text, boolean checked, boolean disabled, Consumer<Boolean> onChange) {
        float radius = tokens.radiusSmall;
        CheckBox.CheckBoxStyle style = new CheckBox.CheckBoxStyle();
        style.font = fonts.bodyFont();
        style.fontColor = color(tokens.text);
        style.overFontColor = color(tokens.text);
        style.downFontColor = color(tokens.text);
        style.focusedFontColor = color(tokens.text);
        style.disabledFontColor = color(tokens.inputDisabledText);
        style.checkboxOff = drawables.box(24, radius, tokens.inputBackground, tokens.inputBorder, 1f, false, 0);
        style.checkboxOver = drawables.box(24, radius, tokens.inputBackground, tokens.accent, 1f, false, 0);
        style.checkboxOn = drawables.box(24, radius, tokens.accent, tokens.accentBorder, 1f, true, tokens.onAccent);
        style.checkboxOnOver = drawables.box(24, radius, tokens.accentHover, tokens.accentBorder, 1f, true, tokens.onAccent);
        style.checkboxOffDisabled = drawables.box(24, radius, tokens.inputDisabled, tokens.buttonDisabledBorder, 1f, false, 0);
        style.checkboxOnDisabled = drawables.box(24, radius, tokens.accentDisabled, tokens.accentDisabled, 1f, true, tokens.onAccentDisabled);
        Drawable clear = AdwaitaDrawables.padded(drawables.roundedPadded(0, 0, 0f, tokens.radiusRow, 0f, 0, 0f, 0f),
                tokens.space8, tokens.space8, tokens.space4, tokens.space4);
        Drawable hover = AdwaitaDrawables.padded(drawables.roundedPadded(tokens.rowHover, 0, 0f, tokens.radiusRow, 0f, 0, 0f, 0f),
                tokens.space8, tokens.space8, tokens.space4, tokens.space4);
        Drawable down = AdwaitaDrawables.padded(drawables.roundedPadded(tokens.rowPressed, 0, 0f, tokens.radiusRow, 0f, 0, 0f, 0f),
                tokens.space8, tokens.space8, tokens.space4, tokens.space4);
        style.up = clear;
        style.over = hover;
        style.down = down;
        style.disabled = clear;
        style.focused = clear;
        AdwaitaCheckBox box = new AdwaitaCheckBox(text == null ? "" : text, style,
                drawables.focusRing(32, 32, 10f, tokens.focusRing, tokens.focusRingWidth));
        box.getImageCell().padRight(10f);
        box.getLabel().setAlignment(Align.left);
        box.setSelectedQuietly(checked);
        box.setDisabled(disabled);
        if (onChange != null) {
            final AdwaitaCheckBox ref = box;
            box.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    onChange.accept(ref.isChecked());
                }
            });
        }
        return box;
    }

    public AdwaitaSwitch switchControl(boolean checked, boolean disabled, Consumer<Boolean> onChange) {
        AdwaitaSwitch.SwitchStyle style = new AdwaitaSwitch.SwitchStyle();
        int knobBorder = ColorMath.mix(tokens.border, tokens.switchKnob, 0.15f);
        style.trackOff = drawables.fixedRounded(52, 30, 15f, tokens.switchTrackOff, tokens.border, 1f);
        style.trackOffOver = drawables.fixedRounded(52, 30, 15f, tokens.switchTrackOffHover, tokens.border, 1f);
        style.trackOn = drawables.fixedRounded(52, 30, 15f, tokens.switchTrackOn, tokens.accentBorder, 1f);
        style.trackOnOver = drawables.fixedRounded(52, 30, 15f, tokens.accentHover, tokens.accentBorder, 1f);
        style.trackDisabledOff = drawables.fixedRounded(52, 30, 15f, tokens.switchTrackDisabledOff, tokens.buttonDisabledBorder, 1f);
        style.trackDisabledOn = drawables.fixedRounded(52, 30, 15f, tokens.switchTrackDisabledOn, tokens.buttonDisabledBorder, 1f);
        style.knob = drawables.fixedRounded(24, 24, 12f, tokens.switchKnob, knobBorder, 1f);
        style.knobDisabled = drawables.fixedRounded(24, 24, 12f, tokens.switchKnobDisabled, tokens.buttonDisabledBorder, 1f);
        style.focusRing = drawables.focusRing(60, 38, 19f, tokens.focusRing, tokens.focusRingWidth);
        AdwaitaSwitch sw = new AdwaitaSwitch(checked, style);
        sw.setDisabled(disabled);
        if (onChange != null) {
            final AdwaitaSwitch ref = sw;
            sw.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    onChange.accept(ref.isChecked());
                }
            });
        }
        return sw;
    }

    public Table switchRow(String text, final boolean checked, final boolean disabled,
                           final Consumer<Boolean> onChange) {
        Table row = new Table();
        row.left();
        final AdwaitaSwitch sw = switchControl(checked, disabled, onChange);
        Label label = label(text == null ? "" : text);
        label.setTouchable(disabled ? Touchable.disabled : Touchable.enabled);
        if (!disabled) {
            label.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (!sw.isDisabled()) {
                        sw.toggle();
                    }
                }
            });
        }
        row.add(sw).size(64f, 48f).padRight(tokens.space8);
        row.add(label).expandX().left().fillX();
        row.setTouchable(Touchable.childrenOnly);
        return row;
    }

    // ------------------------------------------------------------------
    // Slider / ProgressBar
    // ------------------------------------------------------------------

    private static Drawable minSize(Drawable drawable, float minWidth, float minHeight) {
        return AdwaitaDrawables.minSized(drawable, minWidth, minHeight);
    }

    public AdwaitaSlider slider(float min, float max, float step, float initial, Consumer<Float> onChange) {
        SliderStyleHolder holder = buildSliderStyle();
        final AdwaitaSlider slider = new AdwaitaSlider(min, max, step, initial, holder.style,
                drawables.focusRing(34, 34, 17f, tokens.focusRing, tokens.focusRingWidth));
        if (onChange != null) {
            slider.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    onChange.accept(slider.getValue());
                }
            });
        }
        return slider;
    }

    private static final class SliderStyleHolder {
        final com.badlogic.gdx.scenes.scene2d.ui.Slider.SliderStyle style;

        SliderStyleHolder(com.badlogic.gdx.scenes.scene2d.ui.Slider.SliderStyle style) {
            this.style = style;
        }
    }

    private SliderStyleHolder buildSliderStyle() {
        com.badlogic.gdx.scenes.scene2d.ui.Slider.SliderStyle s =
                new com.badlogic.gdx.scenes.scene2d.ui.Slider.SliderStyle();
        float radius = 6f;
        Drawable track = minSize(drawables.roundedPadded(tokens.switchTrackOff, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        Drawable before = minSize(drawables.roundedPadded(tokens.accent, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        Drawable beforeOver = minSize(drawables.roundedPadded(tokens.accentHover, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        Drawable beforeDown = minSize(drawables.roundedPadded(tokens.accentPressed, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        Drawable beforeDisabled = minSize(drawables.roundedPadded(tokens.accentDisabled, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        int knobFill = tokens.mode == sheep.adwaita.theme.ThemeMode.LIGHT ? tokens.window : 0xFFF6F5F4;
        Drawable knob = drawables.fixedRounded(24, 24, 12f, knobFill, tokens.border, 1f);
        Drawable knobOver = drawables.fixedRounded(24, 24, 12f, knobFill, tokens.accentBorder, 1.5f);
        Drawable knobDown = drawables.fixedRounded(24, 24, 12f, knobFill, tokens.accent, 2f);
        Drawable knobDisabled = drawables.fixedRounded(24, 24, 12f, tokens.switchKnobDisabled, tokens.buttonDisabledBorder, 1f);
        s.background = track;
        s.backgroundOver = track;
        s.backgroundDown = track;
        s.knobBefore = before;
        s.knobBeforeOver = beforeOver;
        s.knobBeforeDown = beforeDown;
        s.knob = knob;
        s.knobOver = knobOver;
        s.knobDown = knobDown;
        s.disabledBackground = track;
        s.disabledKnobBefore = beforeDisabled;
        s.disabledKnob = knobDisabled;
        return new SliderStyleHolder(s);
    }

    public ProgressBar progressBar(float min, float max, float initial) {
        ProgressBar.ProgressBarStyle style = new ProgressBar.ProgressBarStyle();
        float radius = 6f;
        Drawable track = minSize(drawables.roundedPadded(tokens.switchTrackOff, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        Drawable before = minSize(drawables.roundedPadded(tokens.accent, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        Drawable beforeDisabled = minSize(drawables.roundedPadded(tokens.accentDisabled, 0, 0f, radius, 0f, 0, 0f, 0f), -1f, 12f);
        style.background = track;
        style.knobBefore = before;
        style.disabledBackground = track;
        style.disabledKnobBefore = beforeDisabled;
        ProgressBar bar = new ProgressBar(min, max, 0.01f, false, style);
        bar.setValue(initial);
        return bar;
    }

    // ------------------------------------------------------------------
    // SelectBox / ScrollPane
    // ------------------------------------------------------------------

    public AdwaitaSelectBox selectBox(String[] items, String selected, boolean disabled) {
        SelectBox.SelectBoxStyle style = new SelectBox.SelectBoxStyle();
        style.font = fonts.bodyFont();
        style.fontColor = color(tokens.text);
        style.overFontColor = color(tokens.text);
        style.disabledFontColor = color(tokens.inputDisabledText);
        float r = tokens.radiusInput;
        style.background = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.inputBackground, tokens.inputBorder, 1f, r, 0f, 0, 0f, 0f), 12f, 36f, 8f, 8f);
        style.backgroundOver = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.inputBackground, ColorMath.mix(tokens.inputBorder, tokens.accent, 0.65f), 1f, r, 0f, 0, 0f, 0f),
                12f, 36f, 8f, 8f);
        style.backgroundOpen = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.inputBackground, tokens.inputBorderFocused, 2f, r, 0f, 0, 0f, 0f), 12f, 36f, 8f, 8f);
        style.backgroundDisabled = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.inputDisabled, tokens.buttonDisabledBorder, 1f, r, 0f, 0, 0f, 0f), 12f, 36f, 8f, 8f);

        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.background = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.window, tokens.border, 1f, tokens.radiusInput, 0f, 0, 0f, 0f), 4f, 4f, 4f, 4f);
        scrollStyle.vScroll = minSize(drawables.roundedPadded(tokens.scrollTrack, 0, 0f, 4f, 0f, 0, 0f, 0f), 8f, 24f);
        scrollStyle.vScrollKnob = minSize(drawables.roundedPadded(tokens.scrollKnob, 0, 0f, 4f, 0f, 0, 0f, 0f), 8f, 32f);
        scrollStyle.hScroll = minSize(drawables.roundedPadded(tokens.scrollTrack, 0, 0f, 4f, 0f, 0, 0f, 0f), 24f, 8f);
        scrollStyle.hScrollKnob = minSize(drawables.roundedPadded(tokens.scrollKnob, 0, 0f, 4f, 0f, 0, 0f, 0f), 32f, 8f);
        style.scrollStyle = scrollStyle;

        ListStyleHolder listHolder = buildListStyle();
        style.listStyle = listHolder.style;

        AdwaitaSelectBox box = new AdwaitaSelectBox(style, items, selected,
                drawables.arrowDown(tokens.muted), 14f);
        box.setDisabled(disabled);
        return box;
    }

    private static final class ListStyleHolder {
        final com.badlogic.gdx.scenes.scene2d.ui.List.ListStyle style;

        ListStyleHolder(com.badlogic.gdx.scenes.scene2d.ui.List.ListStyle style) {
            this.style = style;
        }
    }

    private ListStyleHolder buildListStyle() {
        com.badlogic.gdx.scenes.scene2d.ui.List.ListStyle style =
                new com.badlogic.gdx.scenes.scene2d.ui.List.ListStyle();
        style.font = fonts.bodyFont();
        style.fontColorSelected = color(tokens.text);
        style.fontColorUnselected = color(tokens.text);
        style.selection = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.rowHover, 0, 0f, 6f, 0f, 0, 0f, 0f), 10f, 10f, 6f, 6f);
        style.background = AdwaitaDrawables.padded(drawables.roundedPadded(
                tokens.window, 0, 0f, 4f, 0f, 0, 0f, 0f), 2f, 2f, 2f, 2f);
        style.over = drawables.roundedPadded(tokens.rowHover, 0, 0f, 6f, 0f, 0, 0f, 0f);
        return new ListStyleHolder(style);
    }

    public ScrollPane scrollPane(Actor content) {
        ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
        style.vScroll = minSize(drawables.roundedPadded(tokens.scrollTrack, 0, 0f, 4f, 0f, 0, 0f, 0f), 8f, 24f);
        style.vScrollKnob = minSize(drawables.roundedPadded(tokens.scrollKnob, 0, 0f, 4f, 0f, 0, 0f, 0f), 8f, 32f);
        style.hScroll = minSize(drawables.roundedPadded(tokens.scrollTrack, 0, 0f, 4f, 0f, 0, 0f, 0f), 24f, 8f);
        style.hScrollKnob = minSize(drawables.roundedPadded(tokens.scrollKnob, 0, 0f, 4f, 0f, 0, 0f, 0f), 32f, 8f);
        ScrollPane pane = new ScrollPane(content, style);
        pane.setFadeScrollBars(false);
        pane.setScrollingDisabled(true, false);
        pane.setOverscroll(false, false);
        pane.setClamp(true);
        pane.setScrollbarsOnTop(true);
        pane.setFlickScroll(true);
        return pane;
    }

    // ------------------------------------------------------------------
    // Surfaces / cards / header / sidebar / banner / divider / badge / list rows
    // ------------------------------------------------------------------

    public AdwaitaCard card() {
        return card(tokens.cardPadding);
    }

    public AdwaitaCard panel() {
        return card(tokens.panelPadding);
    }

    public AdwaitaCard card(float padding) {
        Drawable bg = drawables.roundedCorners(tokens.card, tokens.border, tokens.borderWidth,
                tokens.radiusCard, tokens.radiusCard, tokens.radiusCard, tokens.radiusCard);
        Drawable shadow = drawables.shadow(tokens.radiusCard, tokens.shadowBlur, tokens.shadow, tokens.shadowAlpha);
        AdwaitaCard card = new AdwaitaCard(bg, shadow, tokens.shadowBlur, tokens.shadowOffsetY);
        card.pad(padding);
        return card;
    }

    /** Full window card (rounded 12, 1px border, soft shadow), zero internal padding. */
    public AdwaitaCard windowCard() {
        Drawable bg = drawables.roundedCorners(tokens.window, tokens.border, tokens.borderWidth,
                tokens.radiusWindow, tokens.radiusWindow, tokens.radiusWindow, tokens.radiusWindow);
        Drawable shadow = drawables.shadow(tokens.radiusWindow, tokens.shadowBlur, tokens.shadow, tokens.shadowAlpha);
        AdwaitaCard card = new AdwaitaCard(bg, shadow, tokens.shadowBlur, tokens.shadowOffsetY);
        card.pad(0f);
        return card;
    }

    public Drawable sidebarBackground() {
        return drawables.roundedCorners(tokens.sidebar, 0, 0f,
                0f, 0f, 0f, tokens.radiusWindow);
    }

    public Drawable contentBackground() {
        return drawables.roundedCorners(tokens.view, 0, 0f,
                0f, 0f, tokens.radiusWindow, 0f);
    }

    public AdwaitaHeaderBar headerBar(String title, String subtitle, Actor right) {
        Drawable bg = drawables.roundedCorners(tokens.headerbar, tokens.border, tokens.borderWidth,
                tokens.radiusWindow, tokens.radiusWindow, 0f, 0f);
        AdwaitaHeaderBar bar = new AdwaitaHeaderBar(bg);
        bar.pad(8f, tokens.space24, 8f, tokens.space24);
        Table left = new Table();
        left.left();
        if (title != null) {
            left.add(fonts.label(title, 20f, color(tokens.text), false)).left();
        }
        if (subtitle != null) {
            if (title != null) {
                left.row();
            }
            left.add(fonts.label(subtitle, tokens.fontSmall, color(tokens.muted), false)).left().padTop(2f);
        }
        bar.add(left).expandX().left();
        if (right != null) {
            bar.add(right).right();
        }
        return bar;
    }

    public AdwaitaCard sidebar() {
        AdwaitaCard table = new AdwaitaCard(sidebarBackground(), null, 0f, 0f);
        table.pad(tokens.space16);
        return table;
    }

    public Table banner(BannerKind kind, String title, String message) {
        BannerKind k = kind == null ? BannerKind.INFO : kind;
        int bg;
        int border;
        int dotColor;
        switch (k) {
            case SUCCESS:
                bg = tokens.successBg;
                border = tokens.successBorder;
                dotColor = tokens.success;
                break;
            case WARNING:
                bg = tokens.warningBg;
                border = tokens.warningBorder;
                dotColor = tokens.warning;
                break;
            case ERROR:
                bg = tokens.errorBg;
                border = tokens.errorBorder;
                dotColor = tokens.error;
                break;
            case INFO:
            default:
                bg = tokens.infoBg;
                border = tokens.infoBorder;
                dotColor = tokens.accent;
                break;
        }
        Table banner = new Table();
        banner.setBackground(drawables.roundedCorners(bg, border, tokens.borderWidth,
                tokens.radiusBanner, tokens.radiusBanner, tokens.radiusBanner, tokens.radiusBanner));
        banner.pad(tokens.space12, tokens.space16, tokens.space12, tokens.space16);
        Image dot = new Image(drawables.iconDot(dotColor, 10));
        banner.add(dot).top().padTop(6f).padRight(tokens.space12).size(10f);
        Table text = new Table();
        text.left();
        if (title != null && !title.isEmpty()) {
            text.add(fonts.label(title, 18f, color(tokens.text), false)).left().growX();
        }
        if (message != null && !message.isEmpty()) {
            if (title != null && !title.isEmpty()) {
                text.row();
            }
            Label msg = fonts.label(message, tokens.fontSmall, color(tokens.muted), true);
            text.add(msg).left().growX().padTop(2f);
        }
        banner.add(text).growX().left();
        return banner;
    }

    public Image divider() {
        Image image = new Image(drawables.flat(tokens.divider));
        return image;
    }

    public Table badge(String text, int backgroundColor, int textColor) {
        Table badge = new Table();
        badge.setBackground(drawables.roundedCorners(backgroundColor, 0, 0f,
                tokens.radiusSmall, tokens.radiusSmall, tokens.radiusSmall, tokens.radiusSmall));
        badge.pad(4f, 10f, 4f, 10f);
        badge.add(fonts.label(text == null ? "" : text, 14f, color(textColor), false));
        return badge;
    }

    public AdwaitaListRow listRow(String title, String subtitle, String trailing,
                                  boolean selected, boolean enabled, Runnable onClick) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        float r = tokens.radiusRow;
        int ring = tokens.focusRing;
        style.up = controlDrawable(0, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.over = controlDrawable(tokens.rowHover, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.down = controlDrawable(tokens.rowPressed, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.disabled = controlDrawable(0, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.focused = controlDrawable(0, 0, 0f, r, ring, 0f, 0f, 0f, 0f);
        style.checked = controlDrawable(tokens.rowSelected, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.checkedOver = controlDrawable(tokens.rowSelectedHover, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.checkedDown = controlDrawable(tokens.rowSelectedHover, 0, 0f, r, 0, 0f, 0f, 0f, 0f);
        style.checkedFocused = controlDrawable(tokens.rowSelected, 0, 0f, r, ring, 0f, 0f, 0f, 0f);

        AdwaitaListRow row = new AdwaitaListRow(style);
        row.pad(tokens.space8, tokens.space16, tokens.space8, tokens.space16);
        Table content = new Table();
        content.left();
        Label titleLabel = fonts.label(title == null ? "" : title, 18f,
                color(enabled ? tokens.text : tokens.muted), false);
        content.add(titleLabel).left().growX();
        if (trailing != null && !trailing.isEmpty()) {
            content.add(fonts.label(trailing, tokens.fontCaption, color(tokens.muted), false))
                    .right().padLeft(tokens.space12);
        }
        if (subtitle != null && !subtitle.isEmpty()) {
            content.row();
            Label subLabel = fonts.label(subtitle, tokens.fontSmall, color(tokens.muted), false);
            content.add(subLabel).colspan(trailing != null && !trailing.isEmpty() ? 2 : 1).left().padTop(2f);
        }
        row.add(content).growX().left();
        row.setSelectedQuietly(selected);
        row.setDisabled(!enabled);
        if (onClick != null) {
            addChangeListener(row, onClick);
        }
        return row;
    }

    // ------------------------------------------------------------------
    // Dialogs / Toast shortcuts
    // ------------------------------------------------------------------

    public String showInfoDialog(String title, String message, String okText, Runnable onOk) {
        return AdwaitaDialogs.showInfo(title, message, okText, onOk);
    }

    public String showConfirmDialog(String title, String message, String okText, String cancelText,
                                    boolean danger, Runnable onOk, Runnable onCancel) {
        return AdwaitaDialogs.showConfirm(title, message, okText, cancelText, danger, onOk, onCancel);
    }

    public String showInputDialog(String title, String message, String initialText, String hint,
                                  String okText, String cancelText, Consumer<String> onSubmit) {
        return AdwaitaDialogs.showInput(title, message, initialText, hint, okText, cancelText, onSubmit);
    }

    public void toast(String message) {
        AdwaitaToast.show(message, AdwaitaToast.Kind.INFO);
    }

    public void toast(String message, AdwaitaToast.Kind kind) {
        AdwaitaToast.show(message, kind);
    }
}
