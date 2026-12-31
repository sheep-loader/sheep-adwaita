package sheep.adwaita;

import com.badlogic.gdx.Gdx;
import sheep.adwaita.theme.ThemeMode;
import sheep.adwaita.theme.ThemePreferences;
import sheep.adwaita.theme.ThemeTokens;
import sheep.adwaita.ui.AdwaitaDrawables;
import sheep.api.SheepApi;
import sheep.api.core.ModConfig;
import sheep.api.ui.UiTheme;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Public theme entry point. Owns the active Light/Dark mode, language,
 * persisted ThemePreferences, resource cache and change listeners.
 *
 * Other mods can read {@link #tokens()} and create widgets through
 * {@code new AdwaitaUi(ctx)}. All mutating methods must run on the main thread.
 */
public final class AdwaitaTheme {
    public static final String MOD_ID = "sheep.theme.adwaita";
    public static final String CONFIG_FILE = ThemePreferences.CONFIG_FILE;
    public static final String VERSION = "1.0.0";
    public static final String DISPLAY_NAME = "Sheep Adwaita Theme (GTK4)";

    private static final AdwaitaTheme INSTANCE = new AdwaitaTheme();

    private final List<Listener> listeners = new ArrayList<Listener>();
    private final Map<ThemeMode, AdwaitaDrawables> drawables = new EnumMap<ThemeMode, AdwaitaDrawables>(ThemeMode.class);

    private ThemeMode mode = ThemeMode.LIGHT;
    private String language = ThemePreferences.LANG_ZH;
    private ThemeTokens tokens = ThemeTokens.light();
    private ThemePreferences preferences;

    private AdwaitaTheme() {
    }

    public static AdwaitaTheme get() {
        return INSTANCE;
    }

    public interface Listener {
        void onThemeChanged(ThemeMode mode, ThemeTokens tokens, String language);
    }

    /** Loads persisted mode/language. Called once from the mod initializer. */
    public void initialize(ModConfig config) {
        if (config == null) {
            AdwaitaLog.warn("initialize called with null config; using defaults");
            return;
        }
        preferences = new ThemePreferences(config);
        if (!preferences.ensureDefaults()) {
            AdwaitaLog.warn("Unable to write default theme config (continuing in memory)");
        }
        ModeAndLanguage current = readCurrent();
        this.mode = current.mode;
        this.language = current.language;
        this.tokens = ThemeTokens.forMode(mode);
        AdwaitaLog.info("config loaded: theme=" + mode.key() + " language=" + language);
        notifyListeners();
    }

    private static final class ModeAndLanguage {
        final ThemeMode mode;
        final String language;

        ModeAndLanguage(ThemeMode mode, String language) {
            this.mode = mode;
            this.language = language;
        }
    }

    private ModeAndLanguage readCurrent() {
        if (preferences != null) {
            preferences.reload();
            return new ModeAndLanguage(preferences.mode(), preferences.language());
        }
        return new ModeAndLanguage(mode, language);
    }

    public ThemeMode mode() {
        return mode;
    }

    public ThemeTokens tokens() {
        return tokens;
    }

    public String language() {
        return language;
    }

    public boolean isChinese() {
        return ThemePreferences.LANG_ZH.equals(language);
    }

    public ThemePreferences preferences() {
        return preferences;
    }

    public void setMode(ThemeMode newMode) {
        ThemeMode accepted = newMode == null ? ThemeMode.LIGHT : newMode;
        if (this.mode == accepted) {
            return;
        }
        String previous = this.mode.key();
        this.mode = accepted;
        this.tokens = ThemeTokens.forMode(accepted);
        if (preferences != null && !preferences.setMode(accepted)) {
            AdwaitaLog.warn("Unable to persist theme mode to config.json");
        }
        AdwaitaLog.info("theme switched: " + previous + " -> " + accepted.key());
        notifyListeners();
    }

    public void toggleMode() {
        setMode(mode.other());
    }

    public void setLanguage(String newLanguage) {
        String accepted = ThemePreferences.normalizeLanguage(newLanguage);
        if (accepted.equals(this.language)) {
            return;
        }
        String previous = this.language;
        this.language = accepted;
        if (preferences != null && !preferences.setLanguage(accepted)) {
            AdwaitaLog.warn("Unable to persist language to config.json");
        }
        AdwaitaLog.info("language switched: " + previous + " -> " + accepted);
        notifyListeners();
    }

    public void toggleLanguage() {
        setLanguage(ThemePreferences.LANG_ZH.equals(language) ? ThemePreferences.LANG_EN : ThemePreferences.LANG_ZH);
    }

    public void subscribe(Listener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unsubscribe(Listener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        if (listeners.isEmpty()) {
            return;
        }
        List<Listener> snapshot = new ArrayList<Listener>(listeners);
        for (Listener listener : snapshot) {
            try {
                listener.onThemeChanged(mode, tokens, language);
            } catch (Throwable t) {
                AdwaitaLog.error("Theme listener failed", t);
            }
        }
    }

    /** Lazily creates the procedural drawable cache for the active mode. */
    public AdwaitaDrawables drawables() {
        AdwaitaDrawables cache = drawables.get(tokens.mode());
        if (cache == null) {
            cache = new AdwaitaDrawables(tokens);
            drawables.put(tokens.mode(), cache);
        }
        return cache;
    }

    /** Releases all generated textures. Called on game shutdown. */
    public void disposeResources() {
        int released = 0;
        for (AdwaitaDrawables cache : drawables.values()) {
            try {
                released += cache.textureCount();
                cache.dispose();
            } catch (Throwable t) {
                AdwaitaLog.warn("Failed to dispose drawables: " + t.getMessage());
            }
        }
        drawables.clear();
        if (released > 0) {
            AdwaitaLog.info("released " + released + " procedural textures");
        }
    }

    /**
     * Configures the shared UiTheme to use the game's bundled CJK font at 24px
     * before the first UI frame is created.
     */
    public static void configureDefaultFont() {
        try {
            if (Gdx.files == null) {
                return;
            }
            UiTheme theme = SheepApi.ui().theme();
            if (theme.fontPath == null || theme.fontPath.trim().isEmpty()) {
                theme.useDefaultCjkFont(24);
                AdwaitaLog.info("CJK font configured via UiTheme.useDefaultCjkFont(24): " + theme.fontPath);
            }
        } catch (Throwable t) {
            AdwaitaLog.warn("Unable to configure default CJK font: " + t.getMessage());
        }
    }
}
