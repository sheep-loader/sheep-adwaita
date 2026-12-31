package sheep.adwaita.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** Rounded card/panel table that draws a soft drop shadow underneath its background. */
public final class AdwaitaCard extends Table {
    private final Drawable shadow;
    private final float shadowMargin;
    private final float shadowOffsetY;

    public AdwaitaCard(Drawable background, Drawable shadow, float shadowMargin, float shadowOffsetY) {
        super();
        this.shadow = shadow;
        this.shadowMargin = Math.max(0f, shadowMargin);
        this.shadowOffsetY = shadowOffsetY;
        if (background != null) {
            setBackground(background);
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (shadow != null && shadowMargin > 0f) {
            Color color = getColor();
            batch.setColor(1f, 1f, 1f, color.a * parentAlpha);
            shadow.draw(batch,
                    getX() - shadowMargin,
                    getY() - shadowMargin + shadowOffsetY,
                    getWidth() + shadowMargin * 2f,
                    getHeight() + shadowMargin * 2f);
        }
        super.draw(batch, parentAlpha);
    }
}
