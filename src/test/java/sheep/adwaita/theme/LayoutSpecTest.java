package sheep.adwaita.theme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutSpecTest {
    @Test
    void demoWindowFits1920x1080WithMargins() {
        LayoutSpec.Rect window = LayoutSpec.demoWindow(1920f, 1080f);
        LayoutSpec.Rect viewport = new LayoutSpec.Rect(0f, 0f, 1920f, 1080f);
        assertTrue(window.inside(viewport));
        assertTrue(window.width <= 1560f);
        assertTrue(window.height <= 920f);
        assertTrue(window.x >= LayoutSpec.OUTER_MARGIN);
        assertTrue(viewport.right() - window.right() >= LayoutSpec.OUTER_MARGIN);
        assertTrue(window.y >= LayoutSpec.OUTER_MARGIN);
        assertTrue(viewport.top() - window.top() >= LayoutSpec.OUTER_MARGIN);
        assertTrue(LayoutSpec.demoBodyHeight(window.height) > 0f);
        assertTrue(LayoutSpec.demoContentWidth(window.width) > 900f);
    }

    @Test
    void sidebarAndContentFitInsideDemoWindow() {
        LayoutSpec.Rect window = LayoutSpec.demoWindow(1920f, 1080f);
        float sidebar = LayoutSpec.SIDEBAR_WIDTH;
        float content = window.width - sidebar;
        assertTrue(sidebar > 240f && sidebar < 360f);
        assertTrue(content > 1000f);
        assertTrue(LayoutSpec.sidebarInnerWidth() >= 200f);
        assertTrue(LayoutSpec.HEADER_HEIGHT >= 64f);
        assertTrue(LayoutSpec.HEADER_HEIGHT + LayoutSpec.demoBodyHeight(window.height) == window.height);
    }

    @Test
    void dialogAndTouchTargetsStayBounded() {
        float desktopDialog = LayoutSpec.dialogWidth(1920f);
        assertTrue(desktopDialog >= LayoutSpec.DIALOG_MIN_WIDTH && desktopDialog <= LayoutSpec.DIALOG_MAX_WIDTH);
        assertTrue(desktopDialog <= 1920f - 64f);
        float narrowDialog = LayoutSpec.dialogWidth(600f);
        assertTrue(narrowDialog <= 600f - 64f);
        assertTrue(LayoutSpec.dialogTextWidth(desktopDialog) > 400f);
        assertTrue(ThemeTokens.light().touchTarget >= 44f);
        assertTrue(ThemeTokens.light().buttonHeight >= 44f);
        assertTrue(ThemeTokens.light().navRowHeight >= 44f);
        assertTrue(ThemeTokens.light().listRowHeight >= 44f);
        assertTrue(ThemeTokens.dark().inputHeight >= 44f);
    }

    @Test
    void fitViewportHandlesDesktopAndPhoneAspects() {
        assertEquals(1f, LayoutSpec.fitScale(1920f, 1080f), 1e-4f);
        assertEquals(2f / 3f, LayoutSpec.fitScale(1280f, 720f), 1e-4f);
        // 20:9 phone landscape letterboxes left/right with scale 1.0.
        assertEquals(1f, LayoutSpec.fitScale(2400f, 1080f), 1e-4f);
        LayoutSpec.Rect phone = LayoutSpec.fitViewport(2400f, 1080f);
        assertEquals(240f, phone.x, 0.01f);
        assertEquals(1920f, phone.width, 0.01f);
        assertEquals(1080f, phone.height, 0.01f);
        LayoutSpec.Rect small = LayoutSpec.fitViewport(1280f, 720f);
        assertEquals(1920f * (2f / 3f), small.width, 0.01f);
        assertEquals(1080f * (2f / 3f), small.height, 0.01f);
        assertEquals(48f * (2f / 3f), LayoutSpec.touchTargetPx(48f, 2f / 3f), 0.001f);
    }

    @Test
    void gridColumnsAdaptToWidth() {
        assertEquals(3, LayoutSpec.gridColumns(1100f, 300f, 16f));
        assertEquals(2, LayoutSpec.gridColumns(700f, 300f, 16f));
        assertEquals(1, LayoutSpec.gridColumns(250f, 300f, 16f));
    }
}
