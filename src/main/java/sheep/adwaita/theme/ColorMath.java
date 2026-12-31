package sheep.adwaita.theme;

/**
 * Pure Java ARGB color helpers used by ThemeTokens and the demo swatches.
 * Colors are stored as 0xAARRGGBB ints so the theme core can be unit tested
 * without any libGDX native/GL context.
 */
public final class ColorMath {
    private ColorMath() {
    }

    public static int argb(int a, int r, int g, int b) {
        return (clamp255(a) << 24) | (clamp255(r) << 16) | (clamp255(g) << 8) | clamp255(b);
    }

    public static int rgb(int r, int g, int b) {
        return argb(255, r, g, b);
    }

    public static int alpha(int color) {
        return (color >>> 24) & 0xFF;
    }

    public static int red(int color) {
        return (color >>> 16) & 0xFF;
    }

    public static int green(int color) {
        return (color >>> 8) & 0xFF;
    }

    public static int blue(int color) {
        return color & 0xFF;
    }

    public static int withAlpha(int color, float alpha) {
        float a = clamp(alpha, 0f, 1f);
        return (color & 0x00FFFFFF) | (Math.round(a * 255f) << 24);
    }

    /** Multiplies the existing alpha channel by the supplied factor. */
    public static int multiplyAlpha(int color, float factor) {
        float a = alpha(color) / 255f * clamp(factor, 0f, 1f);
        return withAlpha(color, a);
    }

    /** Linear interpolation of all ARGB channels. */
    public static int mix(int from, int to, float t) {
        float f = clamp(t, 0f, 1f);
        int a = Math.round(alpha(from) + (alpha(to) - alpha(from)) * f);
        int r = Math.round(red(from) + (red(to) - red(from)) * f);
        int g = Math.round(green(from) + (green(to) - green(from)) * f);
        int b = Math.round(blue(from) + (blue(to) - blue(from)) * f);
        return argb(a, r, g, b);
    }

    public static int lighten(int color, float amount) {
        return mix(color, argb(alpha(color), 255, 255, 255), amount);
    }

    public static int darken(int color, float amount) {
        return mix(color, argb(alpha(color), 0, 0, 0), amount);
    }

    private static double linearChannel(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** WCAG relative luminance in [0, 1], alpha ignored. */
    public static double luminance(int color) {
        return 0.2126 * linearChannel(red(color))
                + 0.7152 * linearChannel(green(color))
                + 0.0722 * linearChannel(blue(color));
    }

    /** WCAG contrast ratio in [1, 21], alpha ignored. */
    public static double contrastRatio(int a, int b) {
        double la = luminance(a);
        double lb = luminance(b);
        double lighter = Math.max(la, lb);
        double darker = Math.min(la, lb);
        return (lighter + 0.05) / (darker + 0.05);
    }

    /** Returns #RRGGBB, or #AARRGGBB when the color is not fully opaque. */
    public static String toHex(int color) {
        if (alpha(color) == 255) {
            return String.format(java.util.Locale.ROOT, "#%06X", color & 0x00FFFFFF);
        }
        return String.format(java.util.Locale.ROOT, "#%08X", color);
    }

    public static int clamp255(int value) {
        return value < 0 ? 0 : (value > 255 ? 255 : value);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }
}
