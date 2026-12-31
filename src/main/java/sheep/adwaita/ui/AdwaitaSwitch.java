package sheep.adwaita.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/**
 * Adwaita-style toggle switch. Extends Button for checked/disabled/click
 * semantics and draws a pill track, circular knob and 2px focus ring.
 */
public final class AdwaitaSwitch extends Button {
    private static final float TRACK_WIDTH = 52f;
    private static final float TRACK_HEIGHT = 30f;
    private static final float KNOB_SIZE = 24f;
    private static final float KNOB_INSET = 3f;

    public static final class SwitchStyle {
        public Drawable trackOff;
        public Drawable trackOffOver;
        public Drawable trackOn;
        public Drawable trackOnOver;
        public Drawable trackDisabledOff;
        public Drawable trackDisabledOn;
        public Drawable knob;
        public Drawable knobDisabled;
        public Drawable focusRing;
    }

    private final SwitchStyle switchStyle;

    public AdwaitaSwitch(boolean checked, SwitchStyle style) {
        super(new ButtonStyle());
        if (style == null) {
            throw new NullPointerException("style");
        }
        this.switchStyle = style;
        setProgrammaticChangeEvents(false);
        setChecked(checked);
        setProgrammaticChangeEvents(true);
        setSize(64f, 48f);
        FocusSupport.installTouchFocus(this);
        FocusSupport.installButtonKeys(this);
    }

    @Override
    public float getPrefWidth() {
        return 64f;
    }

    @Override
    public float getPrefHeight() {
        return 48f;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float colorAlpha = getColor().a * parentAlpha;
        batch.setColor(1f, 1f, 1f, colorAlpha);

        float tx = getX() + (getWidth() - TRACK_WIDTH) * 0.5f;
        float ty = getY() + (getHeight() - TRACK_HEIGHT) * 0.5f;

        Drawable track;
        if (isDisabled()) {
            track = isChecked() ? switchStyle.trackDisabledOn : switchStyle.trackDisabledOff;
        } else if (isPressed()) {
            track = isChecked() ? switchStyle.trackOnOver : switchStyle.trackOffOver;
        } else if (isOver()) {
            track = isChecked() ? switchStyle.trackOnOver : switchStyle.trackOffOver;
        } else {
            track = isChecked() ? switchStyle.trackOn : switchStyle.trackOff;
        }
        if (track != null) {
            track.draw(batch, tx, ty, TRACK_WIDTH, TRACK_HEIGHT);
        }

        Drawable knob = isDisabled() ? switchStyle.knobDisabled : switchStyle.knob;
        if (knob != null) {
            float kx = tx + (isChecked() ? TRACK_WIDTH - KNOB_INSET - KNOB_SIZE : KNOB_INSET);
            float ky = ty + (TRACK_HEIGHT - KNOB_SIZE) * 0.5f;
            knob.draw(batch, kx, ky, KNOB_SIZE, KNOB_SIZE);
        }

        if (hasKeyboardFocus() && !isDisabled() && switchStyle.focusRing != null) {
            batch.setColor(1f, 1f, 1f, colorAlpha);
            switchStyle.focusRing.draw(batch, tx - 4f, ty - 4f, 60f, 38f);
        }
    }
}
