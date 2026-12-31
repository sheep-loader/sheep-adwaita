package sheep.adwaita.theme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorMathTest {
    @Test
    void channelsRoundTrip() {
        int color = ColorMath.argb(0x80, 0x12, 0x34, 0x56);
        assertEquals(0x80, ColorMath.alpha(color));
        assertEquals(0x12, ColorMath.red(color));
        assertEquals(0x34, ColorMath.green(color));
        assertEquals(0x56, ColorMath.blue(color));
        assertEquals("#80123456", ColorMath.toHex(color));
        assertEquals("#123456", ColorMath.toHex(0xFF123456));
    }

    @Test
    void mixEndpointsAndMidpoint() {
        int black = 0xFF000000;
        int white = 0xFFFFFFFF;
        assertEquals(black, ColorMath.mix(black, white, 0f));
        assertEquals(white, ColorMath.mix(black, white, 1f));
        int mid = ColorMath.mix(black, white, 0.5f);
        assertEquals(128, ColorMath.red(mid));
        assertEquals(128, ColorMath.green(mid));
        assertEquals(128, ColorMath.blue(mid));
    }

    @Test
    void alphaHelpersClamp() {
        int c = ColorMath.withAlpha(0xFF336699, 0.5f);
        assertEquals(0x80, ColorMath.alpha(c));
        assertEquals(0x336699, c & 0xFFFFFF);
        assertEquals(0x40, ColorMath.alpha(ColorMath.multiplyAlpha(0x80336699, 0.5f)));
        assertEquals(0, ColorMath.alpha(ColorMath.withAlpha(0xFFFFFFFF, -3f)));
        assertEquals(255, ColorMath.alpha(ColorMath.withAlpha(0x00000000, 5f)));
    }

    @Test
    void luminanceAndContrast() {
        assertEquals(0.0, ColorMath.luminance(0xFF000000), 1e-9);
        assertEquals(1.0, ColorMath.luminance(0xFFFFFFFF), 1e-9);
        assertEquals(21.0, ColorMath.contrastRatio(0xFF000000, 0xFFFFFFFF), 1e-6);
        assertEquals(1.0, ColorMath.contrastRatio(0xFF3584E4, 0xFF3584E4), 1e-6);
        assertTrue(ColorMath.contrastRatio(0xFF2E3436, 0xFFFFFFFF) > 10.0);
    }
}
