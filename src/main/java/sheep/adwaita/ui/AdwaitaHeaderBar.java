package sheep.adwaita.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** Top header bar table with the themed header background. */
public final class AdwaitaHeaderBar extends Table {
    public AdwaitaHeaderBar(Drawable background) {
        super();
        left();
        if (background != null) {
            setBackground(background);
        }
    }
}
