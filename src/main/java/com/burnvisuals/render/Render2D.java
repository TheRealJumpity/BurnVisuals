package com.burnvisuals.render;

import com.burnvisuals.core.theme.ColorUtils;
import com.burnvisuals.core.theme.GradientAngle;
import com.burnvisuals.core.theme.HudStyle;

import net.minecraft.client.gui.GuiGraphics;

/**
 * 2D drawing toolkit built purely on the vanilla {@link GuiGraphics} renderer
 * (no custom shaders): rounded rectangles, gradients, themed outlines,
 * glow, shadow, circles, wedges and scissor clipping.
 *
 * <p>Rounded corners are produced with pre-computed per-row insets, so every
 * method is allocation free and safe to call every frame.
 */
public final class Render2D {
    public static final int MAX_RADIUS = 16;

    /** INSET[r][i] = horizontal inset in pixels of corner row {@code i} for radius {@code r}. */
    private static final int[][] INSET = new int[MAX_RADIUS + 1][];

    static {
        for (int r = 0; r <= MAX_RADIUS; r++) {
            INSET[r] = new int[r];
            for (int i = 0; i < r; i++) {
                double dy = r - (i + 0.5);
                double dx = Math.sqrt(Math.max(0.0, (double) r * r - dy * dy));
                INSET[r][i] = (int) Math.round(r - dx);
            }
        }
    }

    private Render2D() {
    }

    private static int clampRadius(float radius, int width, int height) {
        int r = Math.round(radius);
        if (r < 0) {
            r = 0;
        }
        r = Math.min(r, Math.min(width, height) / 2);
        return Math.min(r, MAX_RADIUS);
    }

    // =====================================================================
    // Plain fills
    // =====================================================================

    public static void rect(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    /** Filled rectangle with rounded corners. */
    public static void roundedRect(GuiGraphics g, float x, float y, float w, float h, float radius, int color) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(w);
        int ih = Math.round(h);
        if (iw <= 0 || ih <= 0 || ColorUtils.alpha(color) == 0) {
            return;
        }
        int r = clampRadius(radius, iw, ih);
        if (r == 0) {
            g.fill(ix, iy, ix + iw, iy + ih, color);
            return;
        }
        int[] inset = INSET[r];
        for (int i = 0; i < r; i++) {
            int in = inset[i];
            g.fill(ix + in, iy + i, ix + iw - in, iy + i + 1, color);
            g.fill(ix + in, iy + ih - 1 - i, ix + iw - in, iy + ih - i, color);
        }
        g.fill(ix, iy + r, ix + iw, iy + ih - r, color);
    }

    // =====================================================================
    // Gradients
    // =====================================================================

    /** Vertical gradient (top to bottom) with rounded corners. */
    public static void roundedGradientV(GuiGraphics g, float x, float y, float w, float h, float radius, int top, int bottom) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(w);
        int ih = Math.round(h);
        if (iw <= 0 || ih <= 0) {
            return;
        }
        int r = clampRadius(radius, iw, ih);
        int[] inset = r > 0 ? INSET[r] : null;
        for (int row = 0; row < ih; row++) {
            int in = 0;
            if (r > 0) {
                if (row < r) {
                    in = inset[row];
                } else if (row >= ih - r) {
                    in = inset[ih - 1 - row];
                }
            }
            int color = ColorUtils.lerp(top, bottom, (row + 0.5f) / ih);
            g.fill(ix + in, iy + row, ix + iw - in, iy + row + 1, color);
        }
    }

    /** Horizontal gradient (left to right) with rounded corners. */
    public static void roundedGradientH(GuiGraphics g, float x, float y, float w, float h, float radius, int left, int right) {
        roundedGradientColumns(g, x, y, w, h, radius, left, right, left, right);
    }

    /**
     * Diagonal gradient: {@code topLeft} fades to {@code bottomRight}. Each
     * column is a vertical gradient between the two diagonal phases.
     */
    public static void roundedGradientDiagonal(GuiGraphics g, float x, float y, float w, float h, float radius, int topLeft, int bottomRight) {
        roundedGradientColumns(g, x, y, w, h, radius, topLeft, bottomRight, -1, -1);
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

    /**
     * Column based gradient. When {@code flatLeft/flatRight} are given
     * (not -1) the gradient is purely horizontal; otherwise it is diagonal.
     */
    private static void roundedGradientColumns(GuiGraphics g, float x, float y, float w, float h, float radius,
                                               int from, int to, int flatLeft, int flatRight) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(w);
        int ih = Math.round(h);
        if (iw <= 0 || ih <= 0) {
            return;
        }
        boolean horizontal = flatLeft != -1 || flatRight != -1;
        int r = clampRadius(radius, iw, ih);
        int[] inset = r > 0 ? INSET[r] : null;
        for (int col = 0; col < iw; col++) {
            int in = 0;
            if (r > 0) {
                if (col < r) {
                    in = inset[col];
                } else if (col >= iw - r) {
                    in = inset[iw - 1 - col];
                }
            }
            float px = (col + 0.5f) / iw;
            int top = iy + in;
            int bottom = iy + ih - in;
            if (horizontal) {
                g.fill(ix + col, top, ix + col + 1, bottom, ColorUtils.lerp(from, to, px));
            } else {
                int colorTop = ColorUtils.lerp(from, to, px * 0.5f);
                int colorBottom = ColorUtils.lerp(from, to, 0.5f + px * 0.5f);
                g.fillGradient(ix + col, top, ix + col + 1, bottom, colorTop, colorBottom);
            }
        }
    }

    // =====================================================================
    // Outlines
    // =====================================================================

    /** Single colour outline of the given thickness inside the rectangle bounds. */
    public static void outline(GuiGraphics g, float x, float y, float w, float h, float radius, int thickness, int color) {
        outlineImpl(g, Math.round(x), Math.round(y), Math.round(w), Math.round(h), radius, thickness, color, null);
    }

    /**
     * Outline coloured by the animated theme accent (gradient / wave / pulse /
     * rainbow) following the widget's {@link HudStyle}.
     */
    public static void accentOutline(GuiGraphics g, float x, float y, float w, float h, float radius, int thickness, HudStyle style) {
        outlineImpl(g, Math.round(x), Math.round(y), Math.round(w), Math.round(h), radius, thickness, 0, style);
    }

    private static int segmentColor(int flat, HudStyle style, float px, float py, int w, int h) {
        return style != null ? style.accentAt(px, py, w, h) : flat;
    }

    private static void outlineImpl(GuiGraphics g, int x, int y, int w, int h, float radius, int thickness, int flat, HudStyle style) {
        if (w <= 0 || h <= 0 || thickness <= 0) {
            return;
        }
        if (style == null && ColorUtils.alpha(flat) == 0) {
            return;
        }
        int t = Math.min(thickness, Math.min(w, h) / 2);
        int r = clampRadius(radius, w, h);
        int innerR = Math.max(0, r - t);
        for (int row = 0; row < h; row++) {
            int outerIn = 0;
            if (r > 0) {
                if (row < r) {
                    outerIn = INSET[r][row];
                } else if (row >= h - r) {
                    outerIn = INSET[r][h - 1 - row];
                }
            }
            int left = x + outerIn;
            int right = x + w - outerIn;
            if (row < t || row >= h - t) {
                // Full span rows (top and bottom edges), coloured per column.
                if (style == null) {
                    g.fill(left, y + row, right, y + row + 1, flat);
                } else {
                    int step = 2;
                    for (int cx = left; cx < right; cx += step) {
                        int end = Math.min(cx + step, right);
                        int color = style.accentAt((cx + end) * 0.5f - x, row + 0.5f, w, h);
                        g.fill(cx, y + row, end, y + row + 1, color);
                    }
                }
            } else {
                // Side rows: left and right bands.
                int innerIn = t;
                int innerRow = row - t;
                int innerH = h - 2 * t;
                if (innerR > 0) {
                    if (innerRow < innerR) {
                        innerIn = t + INSET[innerR][innerRow];
                    } else if (innerRow >= innerH - innerR) {
                        innerIn = t + INSET[innerR][innerH - 1 - innerRow];
                    }
                }
                int leftEnd = x + Math.max(innerIn, outerIn + 1);
                int rightStart = x + w - Math.max(innerIn, outerIn + 1);
                int colorL = segmentColor(flat, style, 0f, row + 0.5f, w, h);
                int colorR = segmentColor(flat, style, w, row + 0.5f, w, h);
                g.fill(left, y + row, leftEnd, y + row + 1, colorL);
                g.fill(rightStart, y + row, right, y + row + 1, colorR);
            }
        }
    }

    // =====================================================================
    // Effects: shadow, glow, frosted glass
    // =====================================================================

    /** Soft drop shadow built from stacked translucent rounded rects. */
    public static void shadow(GuiGraphics g, float x, float y, float w, float h, float radius, float strength) {
        strength = ColorUtils.clamp01(strength);
        if (strength <= 0f) {
            return;
        }
        for (int k = 4; k >= 1; k--) {
            int alpha = Math.round(34f * strength / k);
            roundedRect(g, x - k, y - k + 2, w + 2 * k, h + 2 * k, radius + k, ColorUtils.argb(alpha, 0, 0, 0));
        }
    }

    /** Neon glow: concentric 1px outlines that fade out away from the widget. */
    public static void glow(GuiGraphics g, float x, float y, float w, float h, float radius, int color, float intensity, int size) {
        intensity = ColorUtils.clamp01(intensity);
        if (intensity <= 0f || size <= 0) {
            return;
        }
        int base = ColorUtils.alpha(color);
        for (int k = 1; k <= size; k++) {
            float falloff = 1f - (k - 1f) / size;
            int alpha = Math.round(base * intensity * 0.32f * falloff * falloff);
            if (alpha <= 0) {
                continue;
            }
            outline(g, x - k, y - k, w + 2 * k, h + 2 * k, radius + k, 1, ColorUtils.withAlpha(color, alpha));
        }
    }

    /**
     * Cheap "frosted glass" look used instead of a real blur shader: the
     * panel fill plus a soft light sheen on the upper half. {@code amount}
     * (0..1) controls how strong the sheen is.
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
            glow(g, x, y, w, h, radius, style.accentAt(w * 0.5f, h * 0.5f, w, h), style.glowIntensity(), 5);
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
        int r = Math.round(radius);
        int icx = Math.round(cx);
        int icy = Math.round(cy);
        for (int dy = -r; dy < r; dy++) {
            double yy = dy + 0.5;
            int dx = (int) Math.round(Math.sqrt(Math.max(0.0, (double) r * r - yy * yy)));
            g.fill(icx - dx, icy + dy, icx + dx, icy + dy + 1, color);
        }
    }

    public static void ring(GuiGraphics g, float cx, float cy, float outerRadius, float thickness, int color) {
        int ro = Math.round(outerRadius);
        int ri = Math.max(0, Math.round(outerRadius - thickness));
        int icx = Math.round(cx);
        int icy = Math.round(cy);
        for (int dy = -ro; dy < ro; dy++) {
            double yy = dy + 0.5;
            int dxo = (int) Math.round(Math.sqrt(Math.max(0.0, (double) ro * ro - yy * yy)));
            if (Math.abs(yy) >= ri) {
                g.fill(icx - dxo, icy + dy, icx + dxo, icy + dy + 1, color);
            } else {
                int dxi = (int) Math.round(Math.sqrt((double) ri * ri - yy * yy));
                g.fill(icx - dxo, icy + dy, icx - dxi, icy + dy + 1, color);
                g.fill(icx + dxi, icy + dy, icx + dxo, icy + dy + 1, color);
            }
        }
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
                        && sx * py - sy * px >= 0f   // left of the start edge
                        && ex * py - ey * px <= 0f;  // right of the end edge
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
