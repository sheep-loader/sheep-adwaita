package sheep.adwaita.theme;

/**
 * Shared logical layout calculations for the 1920x1080 FitViewport. Kept pure
 * Java so 1920x1080 and phone letterboxed fit layouts can be unit tested.
 */
public final class LayoutSpec {
    public static final float LOGICAL_WIDTH = 1920f;
    public static final float LOGICAL_HEIGHT = 1080f;

    public static final float OUTER_MARGIN = 40f;
    public static final float DEMO_MAX_WIDTH = 1560f;
    public static final float DEMO_MAX_HEIGHT = 920f;
    public static final float HEADER_HEIGHT = 68f;
    public static final float SIDEBAR_WIDTH = 300f;
    public static final float CONTENT_PADDING = 24f;
    public static final float CARD_GAP = 16f;
    public static final float DIALOG_MAX_WIDTH = 680f;
    public static final float DIALOG_MIN_WIDTH = 520f;
    public static final float DIALOG_PADDING = 24f;
    public static final float TOAST_MAX_WIDTH = 640f;
    public static final float TOAST_BOTTOM_MARGIN = 48f;
    public static final float MIN_TOUCH = 48f;
    public static final float FIT_REFERENCE_HEIGHT = 1080f;

    private LayoutSpec() {
    }

    public static final class Rect {
        public final float x;
        public final float y;
        public final float width;
        public final float height;

        public Rect(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public float right() {
            return x + width;
        }

        public float top() {
            return y + height;
        }

        public boolean contains(float px, float py) {
            return px >= x && px <= right() && py >= y && py <= top();
        }

        public boolean inside(Rect bounds) {
            return x >= bounds.x && y >= bounds.y && right() <= bounds.right() && top() <= bounds.top();
        }
    }

    /** Centered standalone demo window within the logical viewport. */
    public static Rect demoWindow(float viewportWidth, float viewportHeight) {
        float width = Math.min(DEMO_MAX_WIDTH, Math.max(640f, viewportWidth - OUTER_MARGIN * 2f));
        float height = Math.min(DEMO_MAX_HEIGHT, Math.max(480f, viewportHeight - OUTER_MARGIN * 2f));
        float x = Math.round((viewportWidth - width) * 0.5f);
        float y = Math.round((viewportHeight - height) * 0.5f);
        return new Rect(x, y, width, height);
    }

    public static float demoBodyHeight(float windowHeight) {
        return Math.max(0f, windowHeight - HEADER_HEIGHT);
    }

    public static float demoContentWidth(float windowWidth) {
        return Math.max(0f, windowWidth - SIDEBAR_WIDTH - CONTENT_PADDING * 2f);
    }

    public static float sidebarInnerWidth() {
        return SIDEBAR_WIDTH - 24f * 2f;
    }

    public static float dialogWidth(float viewportWidth) {
        float preferred = Math.max(DIALOG_MIN_WIDTH, Math.min(DIALOG_MAX_WIDTH, viewportWidth - 160f));
        // Never let a dialog exceed the viewport with a safe 32px margin on both sides.
        float max = Math.max(320f, viewportWidth - 64f);
        return Math.min(preferred, max);
    }

    public static float dialogTextWidth(float dialogWidth) {
        return Math.max(200f, dialogWidth - DIALOG_PADDING * 2f);
    }

    public static int gridColumns(float contentWidth, float minCellWidth, float gap) {
        if (contentWidth <= 0f || minCellWidth <= 0f) {
            return 1;
        }
        int cols = (int) Math.floor((contentWidth + gap) / (minCellWidth + gap));
        return Math.max(1, Math.min(4, cols));
    }

    /** Uniform FitViewport scale for a physical screen size. */
    public static float fitScale(float screenWidth, float screenHeight) {
        if (screenWidth <= 0f || screenHeight <= 0f) {
            return 1f;
        }
        return Math.min(screenWidth / LOGICAL_WIDTH, screenHeight / LOGICAL_HEIGHT);
    }

    /** Letterboxed drawing area of the 1920x1080 viewport inside a screen. */
    public static Rect fitViewport(float screenWidth, float screenHeight) {
        float scale = fitScale(screenWidth, screenHeight);
        float w = LOGICAL_WIDTH * scale;
        float h = LOGICAL_HEIGHT * scale;
        return new Rect(Math.round((screenWidth - w) * 0.5f), Math.round((screenHeight - h) * 0.5f), w, h);
    }

    /** Physical pixel size of a logical touch target after FitViewport scaling. */
    public static float touchTargetPx(float logicalSize, float scale) {
        return logicalSize * (scale <= 0f ? 1f : scale);
    }
}
