package sheep.adwaita.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** Slider wrapper with a large touch area, keyboard support and knob focus ring. */
public final class AdwaitaSlider extends Slider {
    private final Drawable focusRing;
    private final float stepValue;

    public AdwaitaSlider(float min, float max, float step, float initial, SliderStyle style, Drawable focusRing) {
        super(min, max, step, false, style);
        this.focusRing = focusRing;
        this.stepValue = step <= 0f ? 1f : step;
        setValue(initial);
        FocusSupport.installTouchFocus(this);
        addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (isDisabled()) {
                    return false;
                }
                if (keycode == Input.Keys.LEFT || keycode == Input.Keys.RIGHT
                        || keycode == Input.Keys.A || keycode == Input.Keys.D) {
                    float delta = (keycode == Input.Keys.LEFT || keycode == Input.Keys.A) ? -stepValue : stepValue;
                    setValue(getValue() + delta);
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        if (hasKeyboardFocus() && !isDisabled() && focusRing != null && getStyle().knob != null) {
            float knobWidth = getStyle().knob.getMinWidth();
            float percent = getVisualPercent();
            float cx = getX() + knobWidth * 0.5f + (getWidth() - knobWidth) * percent;
            float cy = getY() + getHeight() * 0.5f;
            float ringW = focusRing.getMinWidth() > 0f ? focusRing.getMinWidth() : 38f;
            float ringH = focusRing.getMinHeight() > 0f ? focusRing.getMinHeight() : 38f;
            batch.setColor(1f, 1f, 1f, getColor().a * parentAlpha);
            focusRing.draw(batch, cx - ringW * 0.5f, cy - ringH * 0.5f, ringW, ringH);
        }
    }
}
