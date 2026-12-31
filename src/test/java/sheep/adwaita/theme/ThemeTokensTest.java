package sheep.adwaita.theme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThemeTokensTest {
    @Test
    void lightPaletteMatchesSpecification() {
        ThemeTokens t = ThemeTokens.light();
        assertEquals(ThemeMode.LIGHT, t.mode);
        assertEquals("#FFFFFF", ColorMath.toHex(t.window));
        assertEquals("#F6F5F4", ColorMath.toHex(t.view));
        assertEquals("#EBEBEB", ColorMath.toHex(t.headerbar));
        assertEquals("#F2F1F0", ColorMath.toHex(t.sidebar));
        assertEquals("#DADADA", ColorMath.toHex(t.border));
        assertEquals("#2E3436", ColorMath.toHex(t.text));
        assertEquals("#6E7175", ColorMath.toHex(t.muted));
        assertEquals("#3584E4", ColorMath.toHex(t.accent));
        assertEquals("#D6E6F8", ColorMath.toHex(t.selection));
        assertEquals("#2EC27E", ColorMath.toHex(t.success));
        assertEquals("#E5A50A", ColorMath.toHex(t.warning));
        assertEquals("#C01C28", ColorMath.toHex(t.error));
    }

    @Test
    void darkPaletteMatchesSpecification() {
        ThemeTokens t = ThemeTokens.dark();
        assertEquals(ThemeMode.DARK, t.mode);
        assertEquals("#242424", ColorMath.toHex(t.window));
        assertEquals("#1E1E1E", ColorMath.toHex(t.view));
        assertEquals("#303030", ColorMath.toHex(t.headerbar));
        assertEquals("#282828", ColorMath.toHex(t.sidebar));
        assertEquals("#3A3A3A", ColorMath.toHex(t.border));
        assertEquals("#FFFFFF", ColorMath.toHex(t.text));
        assertEquals("#B0B0B0", ColorMath.toHex(t.muted));
        assertEquals("#78AEED", ColorMath.toHex(t.accent));
        assertEquals("#2A4A6B", ColorMath.toHex(t.selection));
        assertEquals("#26A269", ColorMath.toHex(t.success));
        assertEquals("#F5C211", ColorMath.toHex(t.warning));
        assertEquals("#E01B24", ColorMath.toHex(t.error));
    }

    @Test
    void switchingReturnsStableCanonicalInstances() {
        assertTrue(ThemeTokens.forMode(ThemeMode.LIGHT) == ThemeTokens.light());
        assertTrue(ThemeTokens.forMode(ThemeMode.DARK) == ThemeTokens.dark());
        assertEquals(ThemeMode.LIGHT, ThemeMode.parse("LIGHT", ThemeMode.DARK));
        assertEquals(ThemeMode.DARK, ThemeMode.parse(" dark ", ThemeMode.LIGHT));
        assertEquals(ThemeMode.LIGHT, ThemeMode.parse("unknown", ThemeMode.LIGHT));
        assertEquals(ThemeMode.DARK, ThemeMode.LIGHT.other());
        assertEquals(ThemeMode.LIGHT, ThemeMode.DARK.other());
    }

    @Test
    void shapeSpacingAndTypographyFollowSpecification() {
        ThemeTokens t = ThemeTokens.light();
        assertTrue(t.radiusWindow >= 12f && t.radiusCard >= 12f);
        assertTrue(t.radiusButton >= 6f && t.radiusButton <= 8f);
        assertTrue(t.radiusInput >= 6f && t.radiusInput <= 8f);
        assertEquals(1f, t.borderWidth);
        assertEquals(2f, t.focusRingWidth);
        assertEquals(4f, t.space4);
        assertEquals(8f, t.space8);
        assertEquals(12f, t.space12);
        assertEquals(16f, t.space16);
        assertEquals(24f, t.space24);
        assertTrue(t.fontTitle >= 28f && t.fontTitle <= 32f);
        assertTrue(t.fontSection >= 22f && t.fontSection <= 24f);
        assertTrue(t.fontBody >= 18f && t.fontBody <= 20f);
        assertTrue(t.fontCaption >= 14f && t.fontCaption <= 16f);
        assertTrue(t.touchTarget >= 44f);
        assertTrue(t.listRowHeight >= 44f);
    }

    @Test
    void derivedStatesAreDistinctAndReadable() {
        for (ThemeMode mode : ThemeMode.values()) {
            ThemeTokens t = ThemeTokens.forMode(mode);
            assertNotEquals(t.buttonNormal, t.buttonHover);
            assertNotEquals(t.buttonHover, t.buttonPressed);
            assertNotEquals(t.buttonPressed, t.buttonDisabled);
            assertNotEquals(t.rowHover, t.rowPressed);
            assertNotEquals(t.rowSelected, t.rowSelectedHover);
            assertNotEquals(t.accent, t.accentHover);
            assertNotEquals(t.accentHover, t.accentPressed);
            assertNotEquals(t.dangerNormal, t.dangerHover);
            assertNotEquals(t.switchTrackOff, t.switchTrackOn);
            assertTrue(ColorMath.contrastRatio(t.text, t.window) >= 7.0, mode + " text/window");
            assertTrue(ColorMath.contrastRatio(t.text, t.view) >= 7.0, mode + " text/view");
            assertTrue(ColorMath.contrastRatio(t.muted, t.window) >= 4.0, mode + " muted/window");
            assertTrue(ColorMath.contrastRatio(t.onAccent, t.accent) >= 3.0, mode + " onAccent/accent");
            assertTrue(ColorMath.contrastRatio(t.onDanger, t.dangerNormal) >= 3.0, mode + " onDanger/danger");
            assertTrue(ColorMath.contrastRatio(t.toastText, t.toastBackground) >= 4.5, mode + " toast");
            assertTrue(ColorMath.contrastRatio(t.rowSelected == t.selection ? t.text : t.text, t.rowSelected) >= 4.5, mode + " selected text");
        }
    }
}
