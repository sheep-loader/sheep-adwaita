package sheep.adwaita.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Scaling;

/**
 * Themeable TextButton wrapper supporting primary/secondary/danger/nav styles
 * and optional leading icon. Hover/pressed/disabled/focused/checked visuals are
 * provided by the TextButtonStyle drawables.
 */
public final class AdwaitaButton extends TextButton {
    public AdwaitaButton(String text, TextButtonStyle style) {
        super(text == null ? "" : text, style);
        FocusSupport.installTouchFocus(this);
        FocusSupport.installButtonKeys(this);
    }

    /** Creates a button with a leading icon followed by the label. */
    public AdwaitaButton(String text, TextButtonStyle style, Drawable icon) {
        this(text, style);
        if (icon != null) {
            Label label = getLabel();
            clearChildren();
            Image image = new Image(icon);
            image.setScaling(Scaling.none);
            add(image).padRight(8f);
            add(label).expandX().center();
        }
    }

    public void setSelectedQuietly(boolean selected) {
        setProgrammaticChangeEvents(false);
        setChecked(selected);
        setProgrammaticChangeEvents(true);
    }
}
