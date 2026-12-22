package com.burnvisuals.render.font;

import java.util.HashMap;
import java.util.Map;

import com.burnvisuals.core.theme.ColorUtils;
import com.burnvisuals.core.theme.HudStyle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/**
 * Text drawing for every BurnVisuals screen and HUD widget.
 *
 * <p>The glyph atlas is baked by Minecraft itself from the bundled
 * Pixelify Sans TrueType font (Latin + Cyrillic), see
 * {@code assets/burnvisuals/font/ui.json}. This class adds caching (so no
 * {@link Component} is created per frame for text that was drawn before),
 * scaled text and per-glyph theme gradients.
 */
public final class FontRenderer {
    private static final int GLYPH_CACHE_SIZE = 0x600; // Basic Latin ... Cyrillic
    private static final int TEXT_CACHE_LIMIT = 1024;

    private static final Style CUSTOM_STYLE = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("burnvisuals", "ui")));

    private static boolean customFont = true;

    private static final Map<String, Component> CUSTOM_TEXT = new HashMap<>();
    private static final Map<String, Component> VANILLA_TEXT = new HashMap<>();
    private static final Component[] CUSTOM_GLYPHS = new Component[GLYPH_CACHE_SIZE];
    private static final Component[] VANILLA_GLYPHS = new Component[GLYPH_CACHE_SIZE];

    private FontRenderer() {
    }

    public static boolean isCustomFont() {
        return customFont;
    }

    public static void setCustomFont(boolean enabled) {
        customFont = enabled;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    // =====================================================================
    // Cached components
    // =====================================================================

    private static Component component(String text) {
        Map<String, Component> cache = customFont ? CUSTOM_TEXT : VANILLA_TEXT;
        Component component = cache.get(text);
        if (component == null) {
            if (cache.size() >= TEXT_CACHE_LIMIT) {
                cache.clear();
            }
            component = customFont
                    ? Component.literal(text).withStyle(CUSTOM_STYLE)
                    : Component.literal(text);
            cache.put(text, component);
        }
        return component;
    }

    private static Component glyph(char c) {
        Component[] cache = customFont ? CUSTOM_GLYPHS : VANILLA_GLYPHS;
        if (c >= GLYPH_CACHE_SIZE) {
            String s = String.valueOf(c);
            return customFont ? Component.literal(s).withStyle(CUSTOM_STYLE) : Component.literal(s);
        }
        Component component = cache[c];
        if (component == null) {
            String s = String.valueOf(c);
            component = customFont ? Component.literal(s).withStyle(CUSTOM_STYLE) : Component.literal(s);
            cache[c] = component;
        }
        return component;
    }

    // =====================================================================
    // Metrics
    // =====================================================================

    /** Width of the text in GUI pixels at scale 1. */
    public static int width(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return font().width(component(text));
    }

    public static float width(String text, float scale) {
        return width(text) * scale;
    }

    /** Line height in GUI pixels at scale 1. */
    public static int height() {
        return font().lineHeight;
    }

    public static float height(float scale) {
        return font().lineHeight * scale;
    }

    /** Cuts the text and appends an ellipsis so it fits {@code maxWidth} pixels. */
    public static String trim(String text, int maxWidth) {
        if (width(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int limit = maxWidth - width(ellipsis);
        int end = text.length();
        while (end > 0 && width(text.substring(0, end)) > limit) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }

    // =====================================================================
    // Drawing
    // =====================================================================

    /** Draws text with its top-left corner at (x, y). Returns the x position after the text. */
    public static int draw(GuiGraphics g, String text, int x, int y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return x;
        }
        Component component = component(text);
        g.drawString(font(), component, x, y, color, shadow);
        return x + font().width(component);
    }

    /** Same default as vanilla {@code drawString}: with shadow. */
    public static int draw(GuiGraphics g, String text, int x, int y, int color) {
        return draw(g, text, x, y, color, true);
    }

    public static int draw(GuiGraphics g, String text, float x, float y, int color, boolean shadow) {
        return draw(g, text, Math.round(x), Math.round(y), color, shadow);
    }

    public static void drawCentered(GuiGraphics g, String text, int centerX, int y, int color, boolean shadow) {
        draw(g, text, centerX - width(text) / 2, y, color, shadow);
    }

    public static void drawRight(GuiGraphics g, String text, int rightX, int y, int color, boolean shadow) {
        draw(g, text, rightX - width(text), y, color, shadow);
    }

    /** Draws text scaled around its own top-left corner. */
    public static void drawScaled(GuiGraphics g, String text, float x, float y, float scale, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        if (scale == 1f) {
            draw(g, text, Math.round(x), Math.round(y), color, shadow);
            return;
        }
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        draw(g, text, 0, 0, color, shadow);
        g.pose().popMatrix();
    }

    /**
     * Draws text with the animated theme accent applied per glyph, so the
     * wave / gradient / rainbow modes flow across the letters.
     *
     * @param style widget style whose colours to use, or {@code null} for the global theme
     */
    public static int drawAccent(GuiGraphics g, String text, int x, int y, HudStyle style, boolean shadow) {
        return drawAccent(g, text, x, y, style, shadow, 1f);
    }

    public static int drawAccent(GuiGraphics g, String text, int x, int y, HudStyle style, boolean shadow, float alphaMultiplier) {
        if (text == null || text.isEmpty()) {
            return x;
        }
        Font font = font();
        float total = Math.max(1, font.width(component(text)));
        int cursor = x;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            Component glyph = glyph(c);
            float phase = (cursor - x) / total;
            int color = style != null
                    ? style.accent(phase)
                    : com.burnvisuals.core.theme.ThemeManager.get().accent(phase);
            if (alphaMultiplier != 1f) {
                color = ColorUtils.mulAlpha(color, alphaMultiplier);
            }
            g.drawString(font, glyph, cursor, y, color, shadow);
            cursor += font.width(glyph);
        }
        return cursor;
    }
}
