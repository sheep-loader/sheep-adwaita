package sheep.adwaita.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Scaling;

/** Styled SelectBox with a programmatic chevron overlay. */
public final class AdwaitaSelectBox extends Stack {
    private final SelectBox<String> selectBox;

    public AdwaitaSelectBox(SelectBox.SelectBoxStyle style, String[] items, String selected, Drawable arrow, float arrowPadRight) {
        super();
        this.selectBox = new SelectBox<String>(style);
        if (items != null) {
            this.selectBox.setItems(items);
        }
        if (selected != null) {
            this.selectBox.setSelected(selected);
        }
        this.selectBox.setMaxListCount(6);
        add(this.selectBox);

        Table arrowLayer = new Table();
        arrowLayer.setTouchable(Touchable.disabled);
        arrowLayer.right();
        if (arrow != null) {
            Image image = new Image(arrow);
            image.setScaling(Scaling.none);
            arrowLayer.add(image).padRight(arrowPadRight);
        }
        add(arrowLayer);
    }

    public SelectBox<String> box() {
        return selectBox;
    }

    public String selected() {
        return selectBox.getSelected();
    }

    public void setDisabled(boolean disabled) {
        selectBox.setDisabled(disabled);
    }

    public boolean isDisabled() {
        return selectBox.isDisabled();
    }
}
