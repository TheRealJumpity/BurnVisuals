package com.burnvisuals.core.theme;

import java.util.Locale;

/**
 * Allocation-free colour helpers. All colours are packed ARGB ints
 * ({@code 0xAARRGGBB}), the format used by Minecraft's GUI drawing.
 */
public final class ColorUtils {
    private ColorUtils() {
    }

    public static int argb(int a, int r, int g, int b) {
        return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | (b & 0xFF);
    }

    public static int alpha(int color) {
        return color >>> 24;
    }

    public static int red(int color) {
        return color >> 16 & 0xFF;
    }

    public static int green(int color) {
        return color >> 8 & 0xFF;
    }

    public static int blue(int color) {
        return color & 0xFF;
    }

    public static float clamp01(float value) {
        return value < 0f ? 0f : Math.min(value, 1f);
    }

    public static int clamp255(int value) {
        return value < 0 ? 0 : Math.min(value, 255);
    }

    public static int withAlpha(int color, int alpha) {
        return (alpha & 0xFF) << 24 | (color & 0x00FFFFFF);
    }

    /** Multiplies the alpha channel by {@code factor} (0..1+). */
    public static int mulAlpha(int color, float factor) {
        int a = clamp255(Math.round(alpha(color) * factor));
        return withAlpha(color, a);
    }

    /** Multiplies the RGB channels by {@code factor}, keeping alpha. */
    public static int scaleRgb(int color, float factor) {
        int r = clamp255(Math.round(red(color) * factor));
        int g = clamp255(Math.round(green(color) * factor));
        int b = clamp255(Math.round(blue(color) * factor));
        return argb(alpha(color), r, g, b);
    }

    /** Linear interpolation of every channel including alpha. */
    public static int lerp(int from, int to, float t) {
        t = clamp01(t);
        int a = Math.round(alpha(from) + (alpha(to) - alpha(from)) * t);
        int r = Math.round(red(from) + (red(to) - red(from)) * t);
        int g = Math.round(green(from) + (green(to) - green(from)) * t);
        int b = Math.round(blue(from) + (blue(to) - blue(from)) * t);
        return argb(a, r, g, b);
    }

    /** HSB (all 0..1, hue wraps) to packed ARGB with the given alpha. */
    public static int hsb(float hue, float saturation, float brightness, int alpha) {
        saturation = clamp01(saturation);
        brightness = clamp01(brightness);
        float h = (hue - (float) Math.floor(hue)) * 6f;
        int sector = (int) h;
        float f = h - sector;
        float p = brightness * (1f - saturation);
        float q = brightness * (1f - saturation * f);
        float t = brightness * (1f - saturation * (1f - f));
        float r;
        float g;
        float b;
        switch (sector) {
            case 0 -> {
                r = brightness;
                g = t;
                b = p;
            }
            case 1 -> {
                r = q;
                g = brightness;
                b = p;
            }
            case 2 -> {
                r = p;
                g = brightness;
                b = t;
            }
            case 3 -> {
                r = p;
                g = q;
                b = brightness;
            }
            case 4 -> {
                r = t;
                g = p;
                b = brightness;
            }
            default -> {
                r = brightness;
                g = p;
                b = q;
            }
        }
        return argb(alpha, Math.round(r * 255f), Math.round(g * 255f), Math.round(b * 255f));
    }

    /** Converts RGB to HSB, writing hue/saturation/brightness (0..1) into {@code out[0..2]}. */
    public static void toHsb(int color, float[] out) {
        float r = red(color) / 255f;
        float g = green(color) / 255f;
        float b = blue(color) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        float hue;
        if (delta == 0f) {
            hue = 0f;
        } else if (max == r) {
            hue = ((g - b) / delta) / 6f;
        } else if (max == g) {
            hue = (2f + (b - r) / delta) / 6f;
        } else {
            hue = (4f + (r - g) / delta) / 6f;
        }
        if (hue < 0f) {
            hue += 1f;
        }
        out[0] = hue;
        out[1] = max == 0f ? 0f : delta / max;
        out[2] = max;
    }

    /**
     * Parses {@code #RGB}, {@code #RRGGBB} or {@code #RRGGBBAA} (the leading
     * {@code #} is optional) into packed ARGB. Returns {@code fallback} on bad input.
     */
    public static int parseHex(String text, int fallback) {
        if (text == null) {
            return fallback;
        }
        String s = text.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        try {
            switch (s.length()) {
                case 3 -> {
                    int r = Integer.parseInt(s.substring(0, 1), 16) * 17;
                    int g = Integer.parseInt(s.substring(1, 2), 16) * 17;
                    int b = Integer.parseInt(s.substring(2, 3), 16) * 17;
                    return argb(255, r, g, b);
                }
                case 6 -> {
                    return 0xFF000000 | Integer.parseInt(s, 16);
                }
                case 8 -> {
                    long value = Long.parseLong(s, 16);
                    int rgb = (int) (value >> 8) & 0x00FFFFFF;
                    int a = (int) (value & 0xFF);
                    return a << 24 | rgb;
                }
                default -> {
                    return fallback;
                }
            }
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Formats as {@code #RRGGBB}, or {@code #RRGGBBAA} when {@code withAlpha} is set. */
    public static String toHex(int color, boolean withAlpha) {
        if (withAlpha) {
            return String.format(Locale.ROOT, "#%02X%02X%02X%02X", red(color), green(color), blue(color), alpha(color));
        }
        return String.format(Locale.ROOT, "#%02X%02X%02X", red(color), green(color), blue(color));
    }
}
