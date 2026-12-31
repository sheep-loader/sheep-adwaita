package sheep.adwaita.ui;

import com.badlogic.gdx.scenes.scene2d.ui.TextField;

/** TextField wrapper with normal/focused and error style variants. */
public final class AdwaitaTextField extends TextField {
    private final TextFieldStyle normalStyle;
    private final TextFieldStyle errorStyle;
    private boolean error;

    public AdwaitaTextField(String text, TextFieldStyle normalStyle, TextFieldStyle errorStyle) {
        super(text == null ? "" : text, normalStyle);
        this.normalStyle = normalStyle;
        this.errorStyle = errorStyle;
        this.error = false;
    }

    public boolean hasError() {
        return error;
    }

    public void setError(boolean error) {
        if (this.error == error) {
            return;
        }
        this.error = error;
        setStyle(error ? errorStyle : normalStyle);
    }
}
