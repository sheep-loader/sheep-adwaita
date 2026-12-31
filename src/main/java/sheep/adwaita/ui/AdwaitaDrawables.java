package sheep.adwaita.ui;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import sheep.adwaita.theme.ColorMath;
import sheep.adwaita.theme.ThemeTokens;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Procedural drawable factory: rounded rectangles, outlines, focus rings,
 * dividers, shadows, switch tracks/knobs and small check/plus/arrow icons are
 * generated from signed-distance fields into Pixmap/Texture atlases at runtime.
 * No external image assets are used. Every generated Texture is cached and
 * released together via {@link #dispose()}.
 */
public final class AdwaitaDrawables {
    private final ThemeTokens tokens;
    private final Map<String, Drawable> cache = new HashMap<String, Drawable>();
    private final List<Texture> textures = new ArrayList<Texture>();

    public AdwaitaDrawables(ThemeTokens tokens) {
        if (tokens == null) {
            throw new NullPointerException("tokens");
        }
        this.tokens = tokens;
    }

    public ThemeTokens tokens() {
        return tokens;
    }

    public int textureCount() {
        return textures.size();
    }

    /** Releases every generated Texture. Must run on the main thread. */
    public void dispose() {
        for (Texture texture : textures) {
            try {
                texture.dispose();
            } catch (Throwable ignored) {
            }
        }
        textures.clear();
        cache.clear();
    }

    // ------------------------------------------------------------------
    // Public shape API
    // ------------------------------------------------------------------

    /** Flat 1x1 colored drawable (dividers, scrim, solid fills). */
    public Drawable flat(int color) {
        String key = "flat:" + color;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        try {
            pixmap.drawPixel(0, 0, color);
            Texture texture = toTexture(pixmap);
            TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
            cache.put(key, drawable);
            return drawable;
        } finally {
            pixmap.dispose();
        }
    }

    public Drawable rounded(int fill, float radius) {
        return roundedPadded(fill, 0, 0f, radius, 0f, 0, 0f, 0f);
    }

    public Drawable rounded(int fill, int border, float borderWidth, float radius) {
        return roundedPadded(fill, border, borderWidth, radius, 0f, 0, 0f, 0f);
    }

    /**
     * Nine-patch rounded rect with optional border and outer focus ring. The
     * same outerPad should be used for all states of a control so the visual
     * body stays the same size when focused.
     */
    public Drawable roundedPadded(int fill, int border, float borderWidth, float radius,
                                  float outerPad, int ringColor, float ringWidth, float ringGap) {
        int pad = (int) Math.ceil(Math.max(0f, outerPad));
        int r = Math.max(1, (int) Math.ceil(radius));
        String key = "rounded:" + fill + ":" + border + ":" + borderWidth + ":" + radius + ":" + pad
                + ":" + ringColor + ":" + ringWidth + ":" + ringGap;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        int split = Math.max(1, r + pad);
        int size = split * 2 + 2;
        float[] radii = new float[]{radius, radius, radius, radius};
        Texture texture = renderTexture(size, size, radii, fill, border, borderWidth, ringColor, ringWidth, ringGap, pad, 0f, 0f, 0);
        NinePatch patch = new NinePatch(texture, split, split, split, split);
        NinePatchDrawable drawable = new NinePatchDrawable(patch);
        drawable.setMinHeight(Math.max(0f, 2f * (radius + outerPad)));
        cache.put(key, drawable);
        return drawable;
    }

    /** Per-corner radii variant for header bars / sidebars with window rounding. */
    public Drawable roundedCorners(int fill, int border, float borderWidth,
                                   float rTopLeft, float rTopRight, float rBottomRight, float rBottomLeft) {
        float max = Math.max(Math.max(rTopLeft, rTopRight), Math.max(rBottomRight, rBottomLeft));
        int split = Math.max(1, (int) Math.ceil(max));
        String key = "corners:" + fill + ":" + border + ":" + borderWidth + ":" + rTopLeft + ":" + rTopRight
                + ":" + rBottomRight + ":" + rBottomLeft;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        int size = split * 2 + 2;
        float[] radii = new float[]{rTopLeft, rTopRight, rBottomRight, rBottomLeft};
        Texture texture = renderTexture(size, size, radii, fill, border, borderWidth, 0, 0f, 0f, 0, 0f, 0f, 0);
        NinePatchDrawable drawable = new NinePatchDrawable(new NinePatch(texture, split, split, split, split));
        drawable.setMinHeight(max * 2f);
        cache.put(key, drawable);
        return drawable;
    }

    /** Soft drop shadow nine-patch with transparent blur margin on all sides. */
    public Drawable shadow(float radius, float blur, int color, float alpha) {
        int margin = Math.max(1, (int) Math.ceil(blur));
        int split = Math.max(1, (int) Math.ceil(radius) + margin);
        int size = split * 2 + 2;
        String key = "shadow:" + radius + ":" + blur + ":" + color + ":" + alpha;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        float[] radii = new float[]{radius, radius, radius, radius};
        Texture texture = renderTexture(size, size, radii, 0, 0, 0f, 0, 0f, 0f, margin, blur, alpha, color);
        NinePatchDrawable drawable = new NinePatchDrawable(new NinePatch(texture, split, split, split, split));
        drawable.setMinHeight(0f);
        cache.put(key, drawable);
        return drawable;
    }

    /** Fixed-size rounded pill/circle (switch track, knob) or rounded box. */
    public Drawable fixedRounded(int width, int height, float radius, int fill, int border, float borderWidth) {
        String key = "fixed:" + width + "x" + height + ":" + radius + ":" + fill + ":" + border + ":" + borderWidth;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        float[] radii = new float[]{radius, radius, radius, radius};
        Texture texture = renderTexture(width, height, radii, fill, border, borderWidth, 0, 0f, 0f, 0, 0f, 0f, 0);
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
        drawable.setMinWidth(width);
        drawable.setMinHeight(height);
        cache.put(key, drawable);
        return drawable;
    }

    /** Fixed-size rounded square with optional antialiased checkmark. */
    public Drawable box(int size, float radius, int fill, int border, float borderWidth,
                        boolean checked, int checkColor) {
        String key = "box:" + size + ":" + radius + ":" + fill + ":" + border + ":" + borderWidth + ":" + checked + ":" + checkColor;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        try {
            float[] radii = new float[]{radius, radius, radius, radius};
            float halfW = size * 0.5f;
            float[] pixel = new float[4];
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float px = x + 0.5f;
                    float py = y + 0.5f;
                    shapePixel(pixel, px, py, halfW, halfW, radii, size * 0.5f, size * 0.5f,
                            fill, border, borderWidth, 0, 0f, 0f);
                    if (checked) {
                        float s1 = lineCoverage(px, py, size * 0.25f, size * 0.52f, size * 0.43f, size * 0.70f, size * 0.085f);
                        float s2 = lineCoverage(px, py, size * 0.43f, size * 0.70f, size * 0.77f, size * 0.31f, size * 0.085f);
                        float cov = Math.max(s1, s2);
                        if (cov > 0f) {
                            composite(pixel, checkColor, cov);
                        }
                    }
                    writePixel(pixmap, x, y, pixel);
                }
            }
            Texture texture = toTexture(pixmap, true);
            TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
            drawable.setMinWidth(size);
            drawable.setMinHeight(size);
            cache.put(key, drawable);
            return drawable;
        } finally {
            pixmap.dispose();
        }
    }

    /** Fixed outline ring used for focus rings around checkboxes, switches, slider knobs. */
    public Drawable focusRing(int width, int height, float radius, int color, float ringWidth) {
        String key = "ring:" + width + "x" + height + ":" + radius + ":" + color + ":" + ringWidth;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        try {
            float[] radii = new float[]{radius, radius, radius, radius};
            float[] pixel = new float[4];
            float cx = width * 0.5f;
            float cy = height * 0.5f;
            float hw = width * 0.5f - 1f;
            float hh = height * 0.5f - 1f;
            float rIn = Math.max(1f, radius - 1f);
            float rOut = Math.max(1.5f, rIn + ringWidth);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    float px = x + 0.5f;
                    float py = y + 0.5f;
                    float sdOuter = sdRounded(px, py, cx, cy, hw, hh, new float[]{rOut, rOut, rOut, rOut});
                    float sdInner = sdRounded(px, py, cx, cy, hw - ringWidth, hh - ringWidth,
                            new float[]{rIn, rIn, rIn, rIn});
                    float cov = clamp01(0.5f - sdOuter) - clamp01(0.5f - sdInner);
                    pixel[0] = 0;
                    pixel[1] = 0;
                    pixel[2] = 0;
                    pixel[3] = 0;
                    if (cov > 0f) {
                        composite(pixel, color, cov);
                    }
                    writePixel(pixmap, x, y, pixel);
                }
            }
            Texture texture = toTexture(pixmap, true);
            TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
            drawable.setMinWidth(width);
            drawable.setMinHeight(height);
            cache.put(key, drawable);
            return drawable;
        } finally {
            pixmap.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Small programmatic icons (no external images / icon fonts)
    // ------------------------------------------------------------------

    public Drawable arrowDown(int color) {
        return strokeIcon("arrowDown:" + color, 14, 10, new float[]{
                3f, 3f, 7f, 7f,
                7f, 7f, 11f, 3f
        }, color, 2.0f);
    }

    public Drawable iconPlus(int color) {
        return strokeIcon("iconPlus:" + color, 16, 16, new float[]{
                8f, 3f, 8f, 13f,
                3f, 8f, 13f, 8f
        }, color, 2.2f);
    }

    public Drawable iconCheck(int color) {
        return strokeIcon("iconCheck:" + color, 16, 16, new float[]{
                3f, 8.5f, 6.8f, 12f,
                6.8f, 12f, 13f, 4.5f
        }, color, 2.4f);
    }

    public Drawable iconDot(int color, int size) {
        String key = "iconDot:" + color + ":" + size;
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        try {
            float[] pixel = new float[4];
            float c = size * 0.5f;
            float radius = size * 0.5f - 1f;
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float d = (float) Math.sqrt((x + 0.5f - c) * (x + 0.5f - c) + (y + 0.5f - c) * (y + 0.5f - c)) - radius;
                    float cov = clamp01(0.5f - d);
                    pixel[0] = 0;
                    pixel[1] = 0;
                    pixel[2] = 0;
                    pixel[3] = 0;
                    if (cov > 0f) {
                        composite(pixel, color, cov);
                    }
                    writePixel(pixmap, x, y, pixel);
                }
            }
            Texture texture = toTexture(pixmap, true);
            TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
            drawable.setMinWidth(size);
            drawable.setMinHeight(size);
            cache.put(key, drawable);
            return drawable;
        } finally {
            pixmap.dispose();
        }
    }

    private Drawable strokeIcon(String key, int width, int height, float[] segments, int color, float thickness) {
        Drawable cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        try {
            float[] pixel = new float[4];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    float px = x + 0.5f;
                    float py = y + 0.5f;
                    float cov = 0f;
                    for (int i = 0; i + 3 < segments.length; i += 4) {
                        float c = lineCoverage(px, py, segments[i], segments[i + 1],
                                segments[i + 2], segments[i + 3], thickness * 0.5f);
                        if (c > cov) {
                            cov = c;
                        }
                    }
                    pixel[0] = 0;
                    pixel[1] = 0;
                    pixel[2] = 0;
                    pixel[3] = 0;
                    if (cov > 0f) {
                        composite(pixel, color, cov);
                    }
                    writePixel(pixmap, x, y, pixel);
                }
            }
            Texture texture = toTexture(pixmap, true);
            TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
            drawable.setMinWidth(width);
            drawable.setMinHeight(height);
            cache.put(key, drawable);
            return drawable;
        } finally {
            pixmap.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Padding / min-size wrappers (never mutate shared cached drawables)
    // ------------------------------------------------------------------

    public static Drawable padded(Drawable drawable, float left, float right, float top, float bottom) {
        return new PaddedDrawable(drawable, left, right, top, bottom, -1f, -1f);
    }

    public static Drawable minSized(Drawable drawable, float minWidth, float minHeight) {
        float l = drawable.getLeftWidth();
        float r = drawable.getRightWidth();
        float t = drawable.getTopHeight();
        float b = drawable.getBottomHeight();
        return new PaddedDrawable(drawable, l, r, t, b, minWidth, minHeight);
    }

    private static final class PaddedDrawable extends BaseDrawable {
        private final Drawable inner;

        PaddedDrawable(Drawable inner, float left, float right, float top, float bottom,
                       float minWidth, float minHeight) {
            this.inner = inner;
            setLeftWidth(left);
            setRightWidth(right);
            setTopHeight(top);
            setBottomHeight(bottom);
            setMinWidth(minWidth >= 0f ? minWidth : inner.getMinWidth());
            setMinHeight(minHeight >= 0f ? minHeight : inner.getMinHeight());
        }

        @Override
        public void draw(com.badlogic.gdx.graphics.g2d.Batch batch, float x, float y, float width, float height) {
            inner.draw(batch, x, y, width, height);
        }
    }

    // ------------------------------------------------------------------
    // Rendering internals
    // ------------------------------------------------------------------

    private Texture renderTexture(int width, int height, float[] radii, int fill, int border, float borderWidth,
                                  int ringColor, float ringWidth, float ringGap, int outerPad,
                                  float blur, float shadowAlpha, int shadowColor) {
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        try {
            float halfW = width * 0.5f - outerPad;
            float halfH = height * 0.5f - outerPad;
            float cx = width * 0.5f;
            float cy = height * 0.5f;
            float[] pixel = new float[4];
            boolean shadowMode = ColorMath.alpha(shadowColor) != 0 && shadowAlpha > 0f && blur > 0f;
            boolean ringMode = ringColor != 0 && ringWidth > 0f;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    float px = x + 0.5f;
                    float py = y + 0.5f;
                    pixel[0] = 0;
                    pixel[1] = 0;
                    pixel[2] = 0;
                    pixel[3] = 0;
                    if (shadowMode) {
                        float sd = sdRounded(px, py, cx, cy, halfW, halfH, radii);
                        float cov = clamp01(0.5f - sd / (blur * 1.25f));
                        if (cov > 0f) {
                            composite(pixel, shadowColor, cov * shadowAlpha);
                        }
                    }
                    if (fill != 0 || border != 0 || ringMode) {
                        shapePixel(pixel, px, py, halfW, halfH, radii, cx, cy, fill, border, borderWidth,
                                ringMode ? ringColor : 0, ringMode ? ringWidth : 0f, ringMode ? ringGap : 0f);
                    }
                    writePixel(pixmap, x, y, pixel);
                }
            }
            return toTexture(pixmap, false);
        } finally {
            pixmap.dispose();
        }
    }

    private static void shapePixel(float[] out, float px, float py, float halfW, float halfH, float[] radii,
                                   float cx, float cy, int fill, int border, float borderWidth,
                                   int ringColor, float ringWidth, float ringGap) {
        float sd = sdRounded(px, py, cx, cy, halfW, halfH, radii);
        float fillCov = clamp01(0.5f - sd);
        if (fill != 0 && fillCov > 0f) {
            composite(out, fill, fillCov);
        }
        if (border != 0 && borderWidth > 0f) {
            float bw = Math.min(borderWidth, Math.min(halfW, halfH) * 0.8f);
            float innerW = Math.max(0.5f, halfW - bw);
            float innerH = Math.max(0.5f, halfH - bw);
            float[] innerR = new float[4];
            for (int i = 0; i < 4; i++) {
                innerR[i] = Math.max(0f, radii[i] - bw);
            }
            float innerCov = clamp01(0.5f - sdRounded(px, py, cx, cy, innerW, innerH, innerR));
            float borderCov = fillCov - innerCov;
            if (borderCov > 0.001f) {
                composite(out, border, borderCov);
            }
        }
        if (ringColor != 0 && ringWidth > 0f) {
            float expandIn = Math.max(0f, ringGap);
            float expandOut = expandIn + ringWidth;
            float[] rOutR = new float[4];
            float[] rInR = new float[4];
            for (int i = 0; i < 4; i++) {
                rOutR[i] = radii[i] + expandOut;
                rInR[i] = radii[i] + expandIn;
            }
            float outerCov = clamp01(0.5f - sdRounded(px, py, cx, cy, halfW + expandOut, halfH + expandOut, rOutR));
            float innerCov = clamp01(0.5f - sdRounded(px, py, cx, cy, halfW + expandIn, halfH + expandIn, rInR));
            float ringCov = outerCov - innerCov;
            if (ringCov > 0.001f) {
                composite(out, ringColor, ringCov);
            }
        }
    }

    private static float sdRounded(float px, float py, float cx, float cy, float halfW, float halfH, float[] radii) {
        float qx = px - cx;
        float qy = py - cy;
        boolean left = qx < 0f;
        boolean top = qy < 0f;
        float radius;
        if (top) {
            radius = left ? radii[0] : radii[1];
        } else {
            radius = left ? radii[3] : radii[2];
        }
        radius = Math.max(0f, Math.min(radius, Math.min(halfW, halfH)));
        float dx = Math.abs(qx) - (halfW - radius);
        float dy = Math.abs(qy) - (halfH - radius);
        float ax = Math.max(dx, 0f);
        float ay = Math.max(dy, 0f);
        return (float) Math.sqrt(ax * ax + ay * ay) + Math.min(Math.max(dx, dy), 0f) - radius;
    }

    private static float lineCoverage(float px, float py, float x1, float y1, float x2, float y2, float halfThickness) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len2 = dx * dx + dy * dy;
        float t = len2 <= 1e-6f ? 0f : ((px - x1) * dx + (py - y1) * dy) / len2;
        t = Math.max(0f, Math.min(1f, t));
        float nx = px - (x1 + t * dx);
        float ny = py - (y1 + t * dy);
        float dist = (float) Math.sqrt(nx * nx + ny * ny) - halfThickness;
        return clamp01(0.5f - dist);
    }

    /** Composites a straight-alpha layer onto float RGBA (0..255 r/g/b, 0..1 a). */
    private static void composite(float[] dst, int color, float coverage) {
        if (coverage <= 0f || ColorMath.alpha(color) <= 0) {
            return;
        }
        float sa = (ColorMath.alpha(color) / 255f) * Math.max(0f, Math.min(1f, coverage));
        float da = dst[3];
        float outA = sa + da * (1f - sa);
        if (outA <= 1e-6f) {
            return;
        }
        dst[0] = (dst[0] * da * (1f - sa) + ColorMath.red(color) * sa) / outA;
        dst[1] = (dst[1] * da * (1f - sa) + ColorMath.green(color) * sa) / outA;
        dst[2] = (dst[2] * da * (1f - sa) + ColorMath.blue(color) * sa) / outA;
        dst[3] = outA;
    }

    private static void writePixel(Pixmap pixmap, int x, int y, float[] pixel) {
        int a = Math.round(clamp01(pixel[3]) * 255f);
        if (a <= 0) {
            pixmap.drawPixel(x, y, 0);
            return;
        }
        int r = Math.round(Math.max(0f, Math.min(255f, pixel[0])));
        int g = Math.round(Math.max(0f, Math.min(255f, pixel[1])));
        int b = Math.round(Math.max(0f, Math.min(255f, pixel[2])));
        pixmap.drawPixel(x, y, ColorMath.argb(a, r, g, b));
    }

    private Texture toTexture(Pixmap pixmap) {
        return toTexture(pixmap, false);
    }

    private Texture toTexture(Pixmap pixmap, boolean linearFilter) {
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        textures.add(texture);
        return texture;
    }

    private static float clamp01(float value) {
        return value < 0f ? 0f : (value > 1f ? 1f : value);
    }
}
