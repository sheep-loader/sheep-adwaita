package sheep.adwaita.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Button;

/** Clickable list/navigation row with hover, pressed, selected and focused states. */
public final class AdwaitaListRow extends Button {
    public AdwaitaListRow(ButtonStyle style) {
        super(style);
        FocusSupport.installTouchFocus(this);
        FocusSupport.installButtonKeys(this);
    }

    public void setSelectedQuietly(boolean selected) {
        setProgrammaticChangeEvents(false);
        setChecked(selected);
        setProgrammaticChangeEvents(true);
    }
}
