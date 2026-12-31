package sheep.adwaita.theme;

import sheep.api.core.ModConfig;

/**
 * Persisted theme preferences backed by the mod-isolated config.json. Does not
 * touch the GL/UI runtime so persistence can be unit tested directly.
 */
public final class ThemePreferences {
    public static final String CONFIG_FILE = "config.json";
    public static final String KEY_THEME = "theme";
    public static final String KEY_LANGUAGE = "language";

    public static final String LANG_ZH = "zh";
    public static final String LANG_EN = "en";

    private final ModConfig config;
    private ThemeMode mode;
    private String language;

    public ThemePreferences(ModConfig config) {
        if (config == null) {
            throw new NullPointerException("config");
        }
        this.config = config;
        this.mode = loadMode(config);
        this.language = loadLanguage(config);
    }

    private static ThemeMode loadMode(ModConfig config) {
        String raw = config.getString(KEY_THEME, ThemeMode.LIGHT.key());
        return ThemeMode.parse(raw, ThemeMode.LIGHT);
    }

    private static String loadLanguage(ModConfig config) {
        return normalizeLanguage(config.getString(KEY_LANGUAGE, LANG_ZH));
    }

    public static String normalizeLanguage(String raw) {
        if (raw == null) {
            return LANG_ZH;
        }
        String normalized = raw.trim().toLowerCase(java.util.Locale.ROOT);
        if ("en".equals(normalized) || normalized.startsWith("en_") || normalized.startsWith("en-")) {
            return LANG_EN;
        }
        return LANG_ZH;
    }

    public ModConfig config() {
        return config;
    }

    public ThemeMode mode() {
        return mode;
    }

    public String language() {
        return language;
    }

    /**
     * Ensures both keys exist with valid values and saves when anything was
     * missing or invalid. Returns true if the file was written successfully.
     */
    public boolean ensureDefaults() {
        boolean dirty = false;
        String rawMode = config.getString(KEY_THEME, null);
        if (rawMode == null || ThemeMode.parse(rawMode, null) == null || !rawMode.equals(mode.key())) {
            config.set(KEY_THEME, mode.key());
            dirty = true;
        }
        String rawLang = config.getString(KEY_LANGUAGE, null);
        if (rawLang == null || !rawLang.equals(language)) {
            config.set(KEY_LANGUAGE, language);
            dirty = true;
        }
        return !dirty || save();
    }

    public boolean setMode(ThemeMode newMode) {
        ThemeMode accepted = newMode == null ? ThemeMode.LIGHT : newMode;
        if (accepted == mode) {
            return true;
        }
        mode = accepted;
        config.set(KEY_THEME, mode.key());
        return save();
    }

    public ThemeMode toggleMode() {
        setMode(mode.other());
        return mode;
    }

    public boolean setLanguage(String newLanguage) {
        String accepted = normalizeLanguage(newLanguage);
        if (accepted.equals(language)) {
            return true;
        }
        language = accepted;
        config.set(KEY_LANGUAGE, language);
        return save();
    }

    public String toggleLanguage() {
        setLanguage(LANG_ZH.equals(language) ? LANG_EN : LANG_ZH);
        return language;
    }

    public boolean save() {
        config.set(KEY_THEME, mode.key());
        config.set(KEY_LANGUAGE, language);
        return config.trySave();
    }

    /** Reloads values from the underlying ModConfig map (e.g. after external edit). */
    public void reload() {
        this.mode = loadMode(config);
        this.language = loadLanguage(config);
    }
}
