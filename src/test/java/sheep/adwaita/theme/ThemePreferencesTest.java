package sheep.adwaita.theme;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sheep.api.core.ModConfig;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThemePreferencesTest {
    @TempDir
    Path tempDir;

    private ModConfig loadConfig() {
        return ModConfig.load(tempDir.resolve(ThemePreferences.CONFIG_FILE));
    }

    @Test
    void defaultsAreLightAndChineseAndPersisted() throws Exception {
        ModConfig config = loadConfig();
        ThemePreferences prefs = new ThemePreferences(config);
        assertEquals(ThemeMode.LIGHT, prefs.mode());
        assertEquals(ThemePreferences.LANG_ZH, prefs.language());
        assertTrue(prefs.ensureDefaults());

        Path file = tempDir.resolve(ThemePreferences.CONFIG_FILE);
        assertTrue(Files.isRegularFile(file));
        String json = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        assertTrue(json.contains("\"theme\""));
        assertTrue(json.contains("\"light\""));
        assertTrue(json.contains("\"language\""));
        assertTrue(json.contains("\"zh\""));
    }

    @Test
    void modeAndLanguageSurviveReload() {
        ThemePreferences prefs = new ThemePreferences(loadConfig());
        assertTrue(prefs.setMode(ThemeMode.DARK));
        assertEquals(ThemeMode.DARK, prefs.mode());
        assertEquals(ThemeMode.LIGHT, prefs.toggleMode());
        assertEquals(ThemeMode.LIGHT, prefs.mode());
        assertTrue(prefs.setLanguage(ThemePreferences.LANG_EN));

        ThemePreferences reloaded = new ThemePreferences(loadConfig());
        assertEquals(ThemeMode.LIGHT, reloaded.mode());
        assertEquals(ThemePreferences.LANG_EN, reloaded.language());

        assertTrue(reloaded.setMode(ThemeMode.DARK));
        ThemePreferences reloadedAgain = new ThemePreferences(loadConfig());
        assertEquals(ThemeMode.DARK, reloadedAgain.mode());
        assertEquals(ThemePreferences.LANG_EN, reloadedAgain.language());
    }

    @Test
    void invalidStoredValuesFallBackSafelyAndAreNormalized() {
        ModConfig config = loadConfig();
        config.set(ThemePreferences.KEY_THEME, "neon").set(ThemePreferences.KEY_LANGUAGE, "fr").save();

        ThemePreferences prefs = new ThemePreferences(config);
        assertEquals(ThemeMode.LIGHT, prefs.mode());
        assertEquals(ThemePreferences.LANG_ZH, prefs.language());
        assertTrue(prefs.ensureDefaults());

        ThemePreferences reloaded = new ThemePreferences(loadConfig());
        assertEquals(ThemeMode.LIGHT, reloaded.mode());
        assertEquals(ThemePreferences.LANG_ZH, reloaded.language());
    }

    @Test
    void languageParserAcceptsLocaleTags() {
        assertEquals(ThemePreferences.LANG_EN, ThemePreferences.normalizeLanguage("en_US"));
        assertEquals(ThemePreferences.LANG_EN, ThemePreferences.normalizeLanguage("en-GB"));
        assertEquals(ThemePreferences.LANG_ZH, ThemePreferences.normalizeLanguage("cn_sp"));
        assertEquals(ThemePreferences.LANG_ZH, ThemePreferences.normalizeLanguage(null));
    }

    @Test
    void saveFailureIsReportedAsFalse() throws Exception {
        Path blocker = tempDir.resolve("not-a-directory");
        Files.write(blocker, new byte[]{1, 2, 3});
        ModConfig config = ModConfig.load(blocker.resolve("config.json"));
        ThemePreferences prefs = new ThemePreferences(config);
        assertFalse(prefs.save());
    }
}
