package com.burnvisuals.render;

import com.burnvisuals.core.theme.ColorUtils;
import com.burnvisuals.core.theme.GradientAngle;
import com.burnvisuals.core.theme.HudStyle;

import net.minecraft.client.gui.GuiGraphics;

/**
 * 2D drawing toolkit. Rounded shapes, gradients, outlines, glow and shadow are
 * rendered on the GPU by the {@code burnvisuals:core/shape} shader (see
 * {@link Shapes}), so every edge is smoothly anti-aliased at any GUI scale.
 */
public final class Render2D {
    public static final int MAX_RADIUS = 64;

    private Render2D() {
    }

    // =====================================================================
    // Plain fills
    // =====================================================================

    public static void rect(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    /** Filled rectangle with rounded corners. */
    public static void roundedRect(GuiGraphics g, float x, float y, float w, float h, float radius, int color) {
        fill(g, x, y, w, h, radius, color, color, color, color);
    }

    private static void fill(GuiGraphics g, float x, float y, float w, float h, float radius,
                             int tl, int tr, int br, int bl) {
        if (w <= 0f || h <= 0f) {
            return;
        }
        if (ColorUtils.alpha(tl) == 0 && ColorUtils.alpha(tr) == 0 && ColorUtils.alpha(br) == 0 && ColorUtils.alpha(bl) == 0) {
            return;
        }
        Shapes.submit(g, x, y, x + w, y + h, x + w * 0.5f, y + h * 0.5f, w * 0.5f, h * 0.5f,
                radius, 0f, Shapes.MODE_FILL, tl, tr, br, bl);
    }

    // =====================================================================
    // Gradients (vertex colours are interpolated by the GPU)
    // =====================================================================

    /** Vertical gradient (top to bottom) with rounded corners. */
    public static void roundedGradientV(GuiGraphics g, float x, float y, float w, float h, float radius, int top, int bottom) {
        fill(g, x, y, w, h, radius, top, top, bottom, bottom);
    }

    /** Horizontal gradient (left to right) with rounded corners. */
    public static void roundedGradientH(GuiGraphics g, float x, float y, float w, float h, float radius, int left, int right) {
        fill(g, x, y, w, h, radius, left, right, right, left);
    }

    /** Diagonal gradient: {@code topLeft} fades to {@code bottomRight}. */
    public static void roundedGradientDiagonal(GuiGraphics g, float x, float y, float w, float h, float radius, int topLeft, int bottomRight) {
        int mid = ColorUtils.lerp(topLeft, bottomRight, 0.5f);
        fill(g, x, y, w, h, radius, topLeft, mid, bottomRight, mid);
    }

    /** Gradient in the requested direction. */
    public static void roundedGradient(GuiGraphics g, float x, float y, float w, float h, float radius, int c1, int c2, GradientAngle angle) {
        switch (angle) {
            case VERTICAL:
                roundedGradientV(g, x, y, w, h, radius, c1, c2);
                break;
            case DIAGONAL:
                roundedGradientDiagonal(g, x, y, w, h, radius, c1, c2);
                break;
            case HORIZONTAL:
            default:
                roundedGradientH(g, x, y, w, h, radius, c1, c2);
                break;
        }
    }

    // =====================================================================
    // Outlines
    // =====================================================================

    /** Single colour outline of the given thickness inside the rectangle bounds. */
    public static void outline(GuiGraphics g, float x, float y, float w, float h, float radius, int thickness, int color) {
        if (w <= 0f || h <= 0f || thickness <= 0 || ColorUtils.alpha(color) == 0) {
            return;
        }
        Shapes.submit(g, x, y, x + w, y + h, x + w * 0.5f, y + h * 0.5f, w * 0.5f, h * 0.5f,
                radius, thickness, Shapes.MODE_OUTLINE, color, color, color, color);
    }

    /**
     * Outline coloured by the animated theme accent (gradient / wave / pulse /
     * rainbow) following the widget's {@link HudStyle}. Long outlines are split
     * into slabs so wave and rainbow modes flow along the border.
     */
    public static void accentOutline(GuiGraphics g, float x, float y, float w, float h, float radius, int thickness, HudStyle style) {
        if (w <= 0f || h <= 0f || thickness <= 0) {
            return;
        }
        int slabs = Math.max(1, Math.min(32, (int) Math.ceil(w / 24f)));
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        for (int i = 0; i < slabs; i++) {
            float l = w * i / slabs;
            float r = w * (i + 1) / slabs;
            int tl = style.accentAt(l, 0f, w, h);
            int tr = style.accentAt(r, 0f, w, h);
            int br = style.accentAt(r, h, w, h);
            int bl = style.accentAt(l, h, w, h);
            Shapes.submit(g, x + l, y, x + r, y + h, cx, cy, w * 0.5f, h * 0.5f,
                    radius, thickness, Shapes.MODE_OUTLINE, tl, tr, br, bl);
        }
    }

    // =====================================================================
    // Effects: shadow, glow, frosted glass, themed panel
    // =====================================================================

    /** Soft drop shadow below the rectangle. */
    public static void shadow(GuiGraphics g, float x, float y, float w, float h, float radius, float strength) {
        strength = ColorUtils.clamp01(strength);
        if (strength <= 0f || w <= 0f || h <= 0f) {
            return;
        }
        float soft = 6f;
        float pad = soft + 2f;
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f + 2f;
        int color = ColorUtils.argb(Math.round(130f * strength), 0, 0, 0);
        Shapes.submit(g, cx - w * 0.5f - pad, cy - h * 0.5f - pad, cx + w * 0.5f + pad, cy + h * 0.5f + pad,
                cx, cy, w * 0.5f, h * 0.5f, radius, soft, Shapes.MODE_SHADOW, color, color, color, color);
    }

    /** Neon glow that fades out away from the rectangle edge. */
    public static void glow(GuiGraphics g, float x, float y, float w, float h, float radius, int color, float intensity, int size) {
        intensity = ColorUtils.clamp01(intensity);
        if (intensity <= 0f || size <= 0 || w <= 0f || h <= 0f) {
            return;
        }
        float soft = size * 0.6f;
        float pad = soft * 2f + 2f;
        int c = ColorUtils.mulAlpha(color, intensity * 0.85f);
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        Shapes.submit(g, x - pad, y - pad, x + w + pad, y + h + pad,
                cx, cy, w * 0.5f, h * 0.5f, radius, soft, Shapes.MODE_GLOW, c, c, c, c);
    }

    /**
     * Glass-style panel: the fill plus a soft light sheen on the upper half.
     * {@code amount} (0..1) controls how strong the sheen is.
     */
    public static void frosted(GuiGraphics g, float x, float y, float w, float h, float radius, int background, float amount) {
        roundedRect(g, x, y, w, h, radius, background);
        amount = ColorUtils.clamp01(amount);
        if (amount <= 0f) {
            return;
        }
        int top = ColorUtils.argb(Math.round(26f * amount), 255, 255, 255);
        int bottom = ColorUtils.argb(0, 255, 255, 255);
        roundedGradientV(g, x, y, w, h * 0.55f, radius, top, bottom);
    }

    /**
     * Complete themed panel: shadow, optional glow, background (frosted when
     * the style asks for blur) and accent outline.
     */
    public static void panel(GuiGraphics g, float x, float y, float w, float h, HudStyle style, int outlineThickness) {
        float radius = style.cornerRadius();
        if (style.shadow()) {
            shadow(g, x, y, w, h, radius, 1f);
        }
        if (style.glow()) {
            glow(g, x, y, w, h, radius, style.accentAt(w * 0.5f, h * 0.5f, w, h), style.glowIntensity(), 8);
        }
        if (style.blur()) {
            frosted(g, x, y, w, h, radius, style.backgroundColor(), Math.min(1f, style.blurRadius() / 10f));
        } else {
            roundedRect(g, x, y, w, h, radius, style.backgroundColor());
        }
        if (outlineThickness > 0) {
            accentOutline(g, x, y, w, h, radius, outlineThickness, style);
        }
    }

    // =====================================================================
    // Circles, rings, wedges, lines
    // =====================================================================

    public static void circle(GuiGraphics g, float cx, float cy, float radius, int color) {
        roundedRect(g, cx - radius, cy - radius, radius * 2f, radius * 2f, radius, color);
    }

    public static void ring(GuiGraphics g, float cx, float cy, float outerRadius, float thickness, int color) {
        if (outerRadius <= 0f || thickness <= 0f || ColorUtils.alpha(color) == 0) {
            return;
        }
        Shapes.submit(g, cx - outerRadius, cy - outerRadius, cx + outerRadius, cy + outerRadius,
                cx, cy, outerRadius, outerRadius, outerRadius, thickness, Shapes.MODE_OUTLINE, color, color, color, color);
    }

    /**
     * Annular wedge between {@code startAngle} and {@code endAngle} (radians,
     * 0 = right, increasing clockwise on screen, wedge must be at most 180
     * degrees). Used by the radial quick-swap wheel.
     */
    public static void sector(GuiGraphics g, float cx, float cy, float innerRadius, float outerRadius,
                              float startAngle, float endAngle, int color) {
        int ro = (int) Math.ceil(outerRadius);
        float ri2 = innerRadius * innerRadius;
        float ro2 = outerRadius * outerRadius;
        float sx = (float) Math.cos(startAngle);
        float sy = (float) Math.sin(startAngle);
        float ex = (float) Math.cos(endAngle);
        float ey = (float) Math.sin(endAngle);
        int icx = Math.round(cx);
        int icy = Math.round(cy);
        for (int dy = -ro; dy < ro; dy++) {
            float py = dy + 0.5f;
            int runStart = Integer.MIN_VALUE;
            for (int dx = -ro; dx <= ro; dx++) {
                float px = dx + 0.5f;
                float d2 = px * px + py * py;
                boolean inside = d2 >= ri2 && d2 <= ro2
                        && sx * py - sy * px >= 0f
                        && ex * py - ey * px <= 0f;
                if (inside) {
                    if (runStart == Integer.MIN_VALUE) {
                        runStart = dx;
                    }
                } else if (runStart != Integer.MIN_VALUE) {
                    g.fill(icx + runStart, icy + dy, icx + dx, icy + dy + 1, color);
                    runStart = Integer.MIN_VALUE;
                }
            }
            if (runStart != Integer.MIN_VALUE) {
                g.fill(icx + runStart, icy + dy, icx + ro + 1, icy + dy + 1, color);
            }
        }
    }

    /** 1px line between two points (axis aligned lines use a single fill). */
    public static void line(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        if (x1 == x2) {
            g.fill(x1, Math.min(y1, y2), x1 + 1, Math.max(y1, y2) + 1, color);
            return;
        }
        if (y1 == y2) {
            g.fill(Math.min(x1, x2), y1, Math.max(x1, x2) + 1, y1 + 1, color);
            return;
        }
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;
        int x = x1;
        int y = y1;
        while (true) {
            g.fill(x, y, x + 1, y + 1, color);
            if (x == x2 && y == y2) {
                break;
            }
            int e2 = err * 2;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
    }

    // =====================================================================
    // Clipping and transforms
    // =====================================================================

    /** Starts clipping to the rectangle. Vanilla keeps a scissor stack, so calls may be nested. */
    public static void pushClip(GuiGraphics g, int x, int y, int w, int h) {
        g.enableScissor(x, y, x + w, y + h);
    }

    public static void popClip(GuiGraphics g) {
        g.disableScissor();
    }

    /** Scales everything drawn until {@link #popTransform} around the point (px, py). */
    public static void pushScale(GuiGraphics g, float px, float py, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(px, py);
        g.pose().scale(scale, scale);
        g.pose().translate(-px, -py);
    }

    public static void pushTranslate(GuiGraphics g, float dx, float dy) {
        g.pose().pushMatrix();
        g.pose().translate(dx, dy);
    }

    public static void popTransform(GuiGraphics g) {
        g.pose().popMatrix();
    }

    // =====================================================================
    // Small helpers
    // =====================================================================

    public static boolean hovered(double mouseX, double mouseY, float x, float y, float w, float h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
