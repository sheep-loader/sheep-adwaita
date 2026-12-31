package sheep.adwaita.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import sheep.adwaita.AdwaitaLog;
import sheep.api.ui.FontManager;
import sheep.api.ui.UiTheme;

/**
 * Typography helper backed by the game's bundled CJK fonts through FontManager
 * (cached & disposed by sheep-api) with the shared skin fonts as fallback. No
 * font files are bundled in this mod.
 */
public final class AdwaitaFonts {
    private static final int BODY_SIZE = 19;
    private static boolean fallbackLogged;

    private final BitmapFont bodyFont;
    private final float bodyBase;
    private final BitmapFont titleFont;
    private final float titleBase;

    public AdwaitaFonts(Skin skin, UiTheme theme) {
        float skinSize = theme != null && theme.fontSize > 0 ? theme.fontSize : 24f;

        BitmapFont skinDefault = null;
        BitmapFont skinTitle = null;
        if (skin != null) {
            try {
                skinDefault = skin.getFont("default-font");
            } catch (Throwable ignored) {
            }
            try {
                skinTitle = skin.getFont("title-font");
            } catch (Throwable ignored) {
            }
            if (skinDefault == null) {
                try {
                    Label.LabelStyle style = skin.get("default", Label.LabelStyle.class);
                    if (style != null) {
                        skinDefault = style.font;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (skinDefault == null) {
            skinDefault = new BitmapFont();
        }
        if (skinTitle == null) {
            skinTitle = skinDefault;
        }

        BitmapFont loadedBody = null;
        try {
            if (FontManager.isAvailable() && Gdx.files != null) {
                loadedBody = FontManager.loadDefaultCjkFont(BODY_SIZE);
            }
        } catch (Throwable t) {
            if (!fallbackLogged) {
                fallbackLogged = true;
                AdwaitaLog.warn("Bundled 19px CJK font unavailable, using shared skin font: " + t.getMessage());
            }
        }

        if (loadedBody != null) {
            this.bodyFont = loadedBody;
            this.bodyBase = BODY_SIZE;
        } else {
            this.bodyFont = skinDefault;
            this.bodyBase = Math.max(1f, skinSize);
        }
        this.titleFont = skinTitle;
        if (skinTitle == skinDefault) {
            this.titleBase = Math.max(1f, skinSize);
        } else {
            this.titleBase = Math.max(1f, Math.max(skinSize + 8f, Math.round(skinSize * 1.6f)));
        }
    }

    /** Body font already sized for text fields / select boxes / list rows (19px when available). */
    public BitmapFont bodyFont() {
        return bodyFont;
    }

    public float bodyBaseSize() {
        return bodyBase;
    }

    public BitmapFont titleFont() {
        return titleFont;
    }

    public float titleBaseSize() {
        return titleBase;
    }

    public float scale(float targetSize) {
        return Math.max(0.1f, targetSize / bodyBase);
    }

    public float scaleFor(Label.LabelStyle style, float targetSize) {
        float base = style != null && style.font == titleFont ? titleBase : bodyBase;
        return Math.max(0.1f, targetSize / base);
    }

    public Label.LabelStyle style(float targetSize, Color color) {
        BitmapFont font = targetSize >= 22f ? titleFont : bodyFont;
        return new Label.LabelStyle(font, color);
    }

    public Label label(String text, float targetSize, Color color, boolean wrap) {
        Label.LabelStyle style = style(targetSize, color);
        Label label = new Label(text == null ? "" : text, style);
        label.setFontScale(scaleFor(style, targetSize));
        if (wrap) {
            label.setWrap(true);
        }
        return label;
    }

    public void applyScale(Label label, float targetSize) {
        if (label != null) {
            label.setFontScale(scaleFor(label.getStyle(), targetSize));
        }
    }
}
