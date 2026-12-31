package sheep.adwaita.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;

/** Small shared focus helpers for keyboard/touch focusable Scene2D widgets. */
final class FocusSupport {
    private FocusSupport() {
    }

    /** Sets keyboard focus on touch down so the focused style (focus ring) is visible. */
    static void installTouchFocus(final Actor actor) {
        actor.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                Stage stage = actor.getStage();
                if (stage != null && event.getTarget() != null) {
                    stage.setKeyboardFocus(actor);
                }
                return false;
            }
        });
    }

    /** Allows Enter/Space to activate a focused button (toggles like a click). */
    static void installButtonKeys(final Button button) {
        button.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (button.isDisabled()) {
                    return false;
                }
                if (keycode == Input.Keys.ENTER || keycode == Input.Keys.NUMPAD_ENTER || keycode == Input.Keys.SPACE) {
                    button.toggle();
                    return true;
                }
                return false;
            }
        });
    }
}
