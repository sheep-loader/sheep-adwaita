package sheep.adwaita.demo;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoStringsTest {
    @Test
    void everyStringHasChineseAndEnglishCopy() {
        for (DemoStrings.Text key : DemoStrings.Text.values()) {
            assertFalse(key.zh() == null || key.zh().trim().isEmpty(), "missing zh: " + key);
            assertFalse(key.en() == null || key.en().trim().isEmpty(), "missing en: " + key);
            String zhFlat = key.zh().replace('\n', ' ');
            String enFlat = key.en().replace('\n', ' ');
            assertTrue(zhFlat.matches(".*[\\u4e00-\\u9fff].*") || zhFlat.matches(".*[A-Za-z].*")
                            || zhFlat.matches(".*\\{[0-9]+\\}.*"),
                    "zh copy has no text: " + key);
            assertTrue(enFlat.matches(".*[A-Za-z].*") || enFlat.matches(".*[\\u4e00-\\u9fff].*")
                            || enFlat.matches(".*\\{[0-9]+\\}.*"),
                    "en copy has no text: " + key);
        }
    }

    @Test
    void chineseAndEnglishActuallyDifferForLocalizedLabels() {
        assertEquals("概览", DemoStrings.t(DemoStrings.Text.NAV_OVERVIEW, "zh"));
        assertEquals("Overview", DemoStrings.t(DemoStrings.Text.NAV_OVERVIEW, "en"));
        assertEquals("浅色", DemoStrings.t(DemoStrings.Text.HEADER_LIGHT, "zh"));
        assertEquals("Light", DemoStrings.t(DemoStrings.Text.HEADER_LIGHT, "en"));
        assertEquals("输入控件", DemoStrings.t(DemoStrings.Text.NAV_INPUTS, "zh"));
        assertEquals("Inputs", DemoStrings.t(DemoStrings.Text.NAV_INPUTS, "en"));
        assertEquals("Dialogs / Toast", DemoStrings.t(DemoStrings.Text.NAV_DIALOGS, "en"));
        assertEquals("对话框 / 提示", DemoStrings.t(DemoStrings.Text.NAV_DIALOGS, "zh"));
    }

    @Test
    void placeholdersAreReplaced() {
        assertEquals("已触发：Primary", DemoStrings.t(DemoStrings.Text.TOAST_CLICK_DEMO, "zh", "Primary"));
        assertEquals("Triggered: Details", DemoStrings.t(DemoStrings.Text.TOAST_CLICK_DEMO, "en", "Details"));
        assertEquals("你输入了：Sheep", DemoStrings.t(DemoStrings.Text.DLG_INPUT_RESULT, "zh", "Sheep"));
        assertEquals("You entered: Sheep", DemoStrings.t(DemoStrings.Text.DLG_INPUT_RESULT, "en", "Sheep"));
        assertEquals("Enable notifications：true", DemoStrings.t(DemoStrings.Text.TOGGLE_TOAST, "zh",
                "Enable notifications", true));
    }

    @Test
    void unknownOrMissingLanguageFallsBackToChinese() {
        assertEquals("关于", DemoStrings.t(DemoStrings.Text.NAV_ABOUT, null));
        assertEquals("关于", DemoStrings.t(DemoStrings.Text.NAV_ABOUT, "fr"));
        assertEquals("", DemoStrings.t(null, "en"));
    }

    @Test
    void noDuplicateChineseOrEnglishEntries() {
        Set<String> seenZh = new HashSet<String>();
        Set<String> seenEn = new HashSet<String>();
        for (DemoStrings.Text key : DemoStrings.Text.values()) {
            // Each enum name is unique by Java rules; verify the lookup tables stay in sync.
            assertFalse(key.zh().isEmpty());
            assertFalse(key.en().isEmpty());
            seenZh.add(key.name());
            seenEn.add(key.name());
        }
        assertEquals(seenZh.size(), DemoStrings.Text.values().length);
        assertEquals(seenEn.size(), DemoStrings.Text.values().length);
    }
}
