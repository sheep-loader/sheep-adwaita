package sheep.adwaita.theme;

/**
 * Complete design tokens for the Sheep Adwaita Theme. Pure Java data with no
 * Scene2D/GL dependency so tokens can be switched, diffed and unit tested.
 */
public final class ThemeTokens {
    // ------------------------------------------------------------------
    // Base palette (ARGB ints)
    // ------------------------------------------------------------------
    public final ThemeMode mode;

    public final int window;
    public final int view;
    public final int headerbar;
    public final int sidebar;
    public final int border;
    public final int text;
    public final int muted;
    public final int accent;
    public final int selection;
    public final int success;
    public final int warning;
    public final int error;

    // ------------------------------------------------------------------
    // Derived palette
    // ------------------------------------------------------------------
    public final int card;
    public final int cardHover;
    public final int cardPressed;
    public final int divider;
    public final int focusRing;
    public final int scrim;
    public final int shadow;
    public final float shadowAlpha;

    public final int buttonNormal;
    public final int buttonHover;
    public final int buttonPressed;
    public final int buttonDisabled;
    public final int buttonBorder;
    public final int buttonDisabledBorder;
    public final int onButton;

    public final int accentHover;
    public final int accentPressed;
    public final int accentDisabled;
    public final int onAccent;
    public final int onAccentDisabled;
    public final int accentBorder;

    public final int dangerNormal;
    public final int dangerHover;
    public final int dangerPressed;
    public final int dangerDisabled;
    public final int onDanger;
    public final int onDangerDisabled;
    public final int dangerBorder;

    public final int inputBackground;
    public final int inputBorder;
    public final int inputBorderFocused;
    public final int inputBorderError;
    public final int inputDisabled;
    public final int inputDisabledText;
    public final int placeholder;
    public final int cursor;

    public final int rowHover;
    public final int rowPressed;
    public final int rowSelected;
    public final int rowSelectedHover;
    public final int sidebarHover;
    public final int sidebarPressed;
    public final int sidebarSelected;
    public final int sidebarSelectedHover;
    public final int sidebarText;
    public final int sidebarMutedText;

    public final int switchTrackOff;
    public final int switchTrackOffHover;
    public final int switchTrackOn;
    public final int switchKnob;
    public final int switchKnobDisabled;
    public final int switchTrackDisabledOff;
    public final int switchTrackDisabledOn;
    public final int scrollTrack;
    public final int scrollKnob;

    public final int toastBackground;
    public final int toastText;
    public final int toastBorder;

    public final int infoBg;
    public final int infoBorder;
    public final int infoText;
    public final int successBg;
    public final int successBorder;
    public final int successText;
    public final int warningBg;
    public final int warningBorder;
    public final int warningText;
    public final int errorBg;
    public final int errorBorder;
    public final int errorText;

    // ------------------------------------------------------------------
    // Shape / border
    // ------------------------------------------------------------------
    public final float radiusWindow;
    public final float radiusCard;
    public final float radiusButton;
    public final float radiusInput;
    public final float radiusSmall;
    public final float radiusRow;
    public final float radiusBanner;
    public final float borderWidth;
    public final float focusRingWidth;
    public final float focusRingGap;

    // ------------------------------------------------------------------
    // Spacing / sizes (8px rhythm with 4px half-step)
    // ------------------------------------------------------------------
    public final float space4;
    public final float space8;
    public final float space12;
    public final float space16;
    public final float space24;
    public final float space32;

    public final float touchTarget;
    public final float buttonHeight;
    public final float inputHeight;
    public final float listRowHeight;
    public final float navRowHeight;
    public final float cardPadding;
    public final float panelPadding;
    public final float windowPadding;
    public final float headerBarHeight;

    // ------------------------------------------------------------------
    // Typography (logical px)
    // ------------------------------------------------------------------
    public final float fontTitle;
    public final float fontSection;
    public final float fontBodyLarge;
    public final float fontBody;
    public final float fontButton;
    public final float fontCaption;
    public final float fontSmall;

    // ------------------------------------------------------------------
    // Shadow / state factors
    // ------------------------------------------------------------------
    public final float shadowBlur;
    public final float shadowOffsetY;
    public final float disabledAlpha;
    public final float hoverMix;
    public final float pressedMix;

    private ThemeTokens(Builder b) {
        this.mode = b.mode;

        this.window = b.window;
        this.view = b.view;
        this.headerbar = b.headerbar;
        this.sidebar = b.sidebar;
        this.border = b.border;
        this.text = b.text;
        this.muted = b.muted;
        this.accent = b.accent;
        this.selection = b.selection;
        this.success = b.success;
        this.warning = b.warning;
        this.error = b.error;

        this.shadow = b.shadow;
        this.shadowAlpha = b.shadowAlpha;
        this.shadowBlur = b.shadowBlur;
        this.shadowOffsetY = b.shadowOffsetY;

        this.hoverMix = 0.06f;
        this.pressedMix = 0.12f;

        this.card = b.window;
        this.cardHover = ColorMath.mix(b.window, b.text, this.hoverMix);
        this.cardPressed = ColorMath.mix(b.window, b.text, this.pressedMix);
        this.divider = ColorMath.mix(b.border, b.window, 0.25f);
        this.focusRing = b.accent;
        this.scrim = b.scrim;

        this.buttonNormal = b.buttonNormal;
        this.buttonHover = ColorMath.mix(b.buttonNormal, b.text, this.hoverMix);
        this.buttonPressed = ColorMath.mix(b.buttonNormal, b.text, this.pressedMix);
        this.buttonDisabled = ColorMath.mix(b.buttonNormal, b.window, 0.45f);
        this.buttonBorder = b.buttonBorder;
        this.buttonDisabledBorder = ColorMath.mix(b.buttonBorder, b.window, 0.5f);
        this.onButton = b.text;

        this.accentHover = ColorMath.mix(b.accent, b.mode == ThemeMode.LIGHT ? 0xFFFFFFFF : 0xFF000000, 0.12f);
        this.accentPressed = ColorMath.mix(b.accent, b.mode == ThemeMode.LIGHT ? 0xFF000000 : 0xFFFFFFFF, 0.14f);
        this.accentDisabled = ColorMath.mix(b.accent, b.window, 0.55f);
        this.onAccent = b.mode == ThemeMode.LIGHT ? 0xFFFFFFFF : 0xFF1E1E1E;
        this.onAccentDisabled = ColorMath.mix(this.onAccent, this.accentDisabled, 0.45f);
        this.accentBorder = ColorMath.mix(b.accent, b.mode == ThemeMode.LIGHT ? 0xFF000000 : 0xFFFFFFFF, 0.18f);

        this.dangerNormal = b.error;
        this.dangerHover = ColorMath.mix(b.error, b.mode == ThemeMode.LIGHT ? 0xFFFFFFFF : 0xFF000000, 0.12f);
        this.dangerPressed = ColorMath.mix(b.error, b.mode == ThemeMode.LIGHT ? 0xFF000000 : 0xFFFFFFFF, 0.16f);
        this.dangerDisabled = ColorMath.mix(b.error, b.window, 0.55f);
        this.onDanger = 0xFFFFFFFF;
        this.onDangerDisabled = ColorMath.mix(0xFFFFFFFF, this.dangerDisabled, 0.45f);
        this.dangerBorder = ColorMath.mix(b.error, 0xFF000000, 0.18f);

        this.inputBackground = b.window;
        this.inputBorder = b.border;
        this.inputBorderFocused = b.accent;
        this.inputBorderError = b.error;
        this.inputDisabled = b.view;
        this.inputDisabledText = ColorMath.mix(b.muted, b.view, 0.35f);
        this.placeholder = b.muted;
        this.cursor = b.accent;

        this.rowHover = ColorMath.mix(b.window, b.text, this.hoverMix);
        this.rowPressed = ColorMath.mix(b.window, b.text, this.pressedMix);
        this.rowSelected = b.selection;
        this.rowSelectedHover = ColorMath.mix(b.selection, b.accent, 0.12f);
        this.sidebarHover = ColorMath.mix(b.sidebar, b.text, this.hoverMix);
        this.sidebarPressed = ColorMath.mix(b.sidebar, b.text, this.pressedMix);
        this.sidebarSelected = b.selection;
        this.sidebarSelectedHover = ColorMath.mix(b.selection, b.accent, 0.10f);
        this.sidebarText = b.text;
        this.sidebarMutedText = b.muted;

        this.switchTrackOff = ColorMath.mix(b.view, b.text, 0.14f);
        this.switchTrackOffHover = ColorMath.mix(b.view, b.text, 0.20f);
        this.switchTrackOn = b.accent;
        this.switchKnob = b.mode == ThemeMode.LIGHT ? b.window : 0xFFF6F5F4;
        this.switchKnobDisabled = ColorMath.mix(this.switchKnob, b.view, 0.45f);
        this.switchTrackDisabledOff = ColorMath.mix(this.switchTrackOff, b.window, 0.5f);
        this.switchTrackDisabledOn = this.accentDisabled;
        this.scrollTrack = ColorMath.withAlpha(b.border, b.mode == ThemeMode.LIGHT ? 0.35f : 0.30f);
        this.scrollKnob = ColorMath.mix(b.muted, b.window, 0.25f);

        this.toastBackground = b.mode == ThemeMode.LIGHT ? 0xFF2E3436 : 0xFF3A3A3A;
        this.toastText = 0xFFFFFFFF;
        this.toastBorder = b.mode == ThemeMode.LIGHT ? 0xFF1E2426 : 0xFF555555;

        this.infoBg = ColorMath.withAlpha(ColorMath.mix(b.window, b.accent, 0.12f), 1f);
        this.infoBorder = ColorMath.mix(b.border, b.accent, 0.55f);
        this.infoText = b.text;
        this.successBg = ColorMath.withAlpha(ColorMath.mix(b.window, b.success, 0.14f), 1f);
        this.successBorder = ColorMath.mix(b.border, b.success, 0.55f);
        this.successText = b.text;
        this.warningBg = ColorMath.withAlpha(ColorMath.mix(b.window, b.warning, 0.16f), 1f);
        this.warningBorder = ColorMath.mix(b.border, b.warning, 0.55f);
        this.warningText = b.text;
        this.errorBg = ColorMath.withAlpha(ColorMath.mix(b.window, b.error, 0.14f), 1f);
        this.errorBorder = ColorMath.mix(b.border, b.error, 0.55f);
        this.errorText = b.text;

        this.radiusWindow = 12f;
        this.radiusCard = 12f;
        this.radiusButton = 8f;
        this.radiusInput = 8f;
        this.radiusSmall = 6f;
        this.radiusRow = 8f;
        this.radiusBanner = 8f;
        this.borderWidth = 1f;
        this.focusRingWidth = 2f;
        this.focusRingGap = 2f;

        this.space4 = 4f;
        this.space8 = 8f;
        this.space12 = 12f;
        this.space16 = 16f;
        this.space24 = 24f;
        this.space32 = 32f;

        this.touchTarget = 48f;
        this.buttonHeight = 48f;
        this.inputHeight = 48f;
        this.listRowHeight = 56f;
        this.navRowHeight = 48f;
        this.cardPadding = 20f;
        this.panelPadding = 24f;
        this.windowPadding = 24f;
        this.headerBarHeight = 68f;

        this.fontTitle = 30f;
        this.fontSection = 23f;
        this.fontBodyLarge = 20f;
        this.fontBody = 19f;
        this.fontButton = 18f;
        this.fontCaption = 15f;
        this.fontSmall = 14f;

        this.disabledAlpha = 0.55f;
    }

    private static ThemeTokens LIGHT;
    private static ThemeTokens DARK;

    public static synchronized ThemeTokens light() {
        if (LIGHT == null) {
            LIGHT = new Builder(ThemeMode.LIGHT)
                    .bg(0xFFFFFFFF, 0xFFF6F5F4, 0xFFEBEBEB, 0xFFF2F1F0, 0xFFDADADA)
                    .fg(0xFF2E3436, 0xFF6E7175)
                    .states(0xFF3584E4, 0xFFD6E6F8, 0xFF2EC27E, 0xFFE5A50A, 0xFFC01C28)
                    .button(0xFFF6F5F4, 0xFFD0D0D0)
                    .shadow(0xFF000000, 0.16f, 12f, -3f)
                    .scrim(0x73000000)
                    .build();
        }
        return LIGHT;
    }

    public static synchronized ThemeTokens dark() {
        if (DARK == null) {
            DARK = new Builder(ThemeMode.DARK)
                    .bg(0xFF242424, 0xFF1E1E1E, 0xFF303030, 0xFF282828, 0xFF3A3A3A)
                    .fg(0xFFFFFFFF, 0xFFB0B0B0)
                    .states(0xFF78AEED, 0xFF2A4A6B, 0xFF26A269, 0xFFF5C211, 0xFFE01B24)
                    .button(0xFF303030, 0xFF4A4A4A)
                    .shadow(0xFF000000, 0.50f, 12f, -3f)
                    .scrim(0x99000000)
                    .build();
        }
        return DARK;
    }

    public static ThemeTokens forMode(ThemeMode mode) {
        return mode == ThemeMode.DARK ? dark() : light();
    }

    public ThemeMode mode() {
        return mode;
    }

    private static final class Builder {
        final ThemeMode mode;
        int window, view, headerbar, sidebar, border;
        int text, muted, accent, selection, success, warning, error;
        int buttonNormal, buttonBorder;
        int shadow, scrim;
        float shadowAlpha, shadowBlur, shadowOffsetY;

        Builder(ThemeMode mode) {
            this.mode = mode;
        }

        Builder bg(int window, int view, int headerbar, int sidebar, int border) {
            this.window = window;
            this.view = view;
            this.headerbar = headerbar;
            this.sidebar = sidebar;
            this.border = border;
            return this;
        }

        Builder fg(int text, int muted) {
            this.text = text;
            this.muted = muted;
            return this;
        }

        Builder states(int accent, int selection, int success, int warning, int error) {
            this.accent = accent;
            this.selection = selection;
            this.success = success;
            this.warning = warning;
            this.error = error;
            return this;
        }

        Builder button(int normal, int border) {
            this.buttonNormal = normal;
            this.buttonBorder = border;
            return this;
        }

        Builder shadow(int color, float alpha, float blur, float offsetY) {
            this.shadow = color;
            this.shadowAlpha = alpha;
            this.shadowBlur = blur;
            this.shadowOffsetY = offsetY;
            return this;
        }

        Builder scrim(int scrim) {
            this.scrim = scrim;
            return this;
        }

        ThemeTokens build() {
            return new ThemeTokens(this);
        }
    }
}
