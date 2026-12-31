package sheep.adwaita.theme;

/** Light / dark Adwaita-inspired theme mode. */
public enum ThemeMode {
    LIGHT("light"),
    DARK("dark");

    private final String key;

    ThemeMode(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public ThemeMode other() {
        return this == LIGHT ? DARK : LIGHT;
    }

    /** Case-insensitive parse with a safe fallback for invalid config values. */
    public static ThemeMode parse(String value, ThemeMode fallback) {
        if (value != null) {
            String normalized = value.trim().toLowerCase(java.util.Locale.ROOT);
            if ("light".equals(normalized)) {
                return LIGHT;
            }
            if ("dark".equals(normalized)) {
                return DARK;
            }
        }
        return fallback == null ? LIGHT : fallback;
    }
}
