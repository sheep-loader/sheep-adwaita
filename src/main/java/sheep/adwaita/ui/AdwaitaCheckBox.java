package sheep.adwaita.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** CheckBox wrapper with rounded box visuals and a 2px focus ring around the box. */
public final class AdwaitaCheckBox extends CheckBox {
    private final Drawable focusRing;

    public AdwaitaCheckBox(String text, CheckBoxStyle style, Drawable focusRing) {
        super(text == null ? "" : text, style);
        this.focusRing = focusRing;
        FocusSupport.installTouchFocus(this);
        FocusSupport.installButtonKeys(this);
    }

    public void setSelectedQuietly(boolean selected) {
        setProgrammaticChangeEvents(false);
        setChecked(selected);
        setProgrammaticChangeEvents(true);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        if (hasKeyboardFocus() && !isDisabled() && focusRing != null) {
            Image image = getImage();
            if (image != null) {
                float cx = getX() + image.getX() + image.getWidth() * 0.5f;
                float cy = getY() + image.getY() + image.getHeight() * 0.5f;
                batch.setColor(1f, 1f, 1f, getColor().a * parentAlpha);
                focusRing.draw(batch, cx - 16f, cy - 16f, 32f, 32f);
            }
        }
    }
}
