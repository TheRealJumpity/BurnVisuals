package com.burnvisuals.core.theme;

import com.burnvisuals.core.config.ConfigSection;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Global colour / style engine. Every HUD widget and the ClickGUI read their
 * colours from here unless a widget enables its own {@link HudStyle} override.
 *
 * <p>All colour queries ({@link #accent(float)} and friends) are
 * allocation-free so they can be called per glyph inside render loops.
 */
public final class ThemeManager implements ConfigSection {
    public static final int MAX_RECENT = 12;
    public static final int MAX_FAVORITES = 12;

    private static final ThemeManager INSTANCE = new ThemeManager();
    private static final long START_NANOS = System.nanoTime();
    private static final double TAU = Math.PI * 2.0;

    public static ThemeManager get() {
        return INSTANCE;
    }

    // ---- palette -------------------------------------------------------
    private int accent1;
    private int accent2;
    private int background;
    private int header;
    private int border;
    private int text;
    private int muted;
    private float backgroundOpacity = 0.90f;
    private ThemePreset preset = ThemePreset.BURN_EMBER;

    // ---- animation -----------------------------------------------------
    private ColorMode colorMode = ColorMode.GRADIENT;
    private GradientAngle gradientAngle = GradientAngle.DIAGONAL;
    private float waveSpeed = 0.35f;
    private float waveScale = 1.0f;
    private float pulseSpeed = 0.6f;
    private float rainbowSpeed = 0.12f;
    private float rainbowSaturation = 0.55f;
    private float rainbowBrightness = 1.0f;

    // ---- HUD defaults (used when a widget has no custom style) ---------
    private float hudCornerRadius = 6f;
    private boolean hudBlur = false;
    private float hudBlurRadius = 6f;
    private boolean hudGlow = false;
    private float hudGlowIntensity = 0.5f;
    private boolean hudShadow = true;

    // ---- ClickGUI look & feel ------------------------------------------
    private float guiScale = 1.0f;
    private GuiAnimation guiAnimation = GuiAnimation.ZOOM_FADE;
    private float guiAnimationSpeed = 1.0f;
    private boolean uiSounds = true;
    private float uiVolume = 0.5f;

    // ---- colour picker history -----------------------------------------
    private final int[] recent = new int[MAX_RECENT];
    private int recentCount;
    private final int[] favorites = new int[MAX_FAVORITES];
    private int favoriteCount;

    private int version;

    /** Public so tools such as the starter-config generator can build scratch themes. */
    public ThemeManager() {
        applyPreset(ThemePreset.BURN_EMBER);
    }

    // =====================================================================
    // Presets
    // =====================================================================

    public void applyPreset(ThemePreset preset) {
        this.preset = preset;
        this.accent1 = preset.accent1();
        this.accent2 = preset.accent2();
        this.background = preset.background();
        this.header = preset.header();
        this.border = preset.border();
        this.text = preset.text();
        this.muted = preset.muted();
        this.backgroundOpacity = ColorUtils.alpha(preset.background()) / 255f;
        version++;
    }

    public ThemePreset preset() {
        return preset;
    }

    // =====================================================================
    // Time
    // =====================================================================

    /** Seconds since the mod was loaded (double precision so long sessions stay smooth). */
    public static double timeSeconds() {
        return (System.nanoTime() - START_NANOS) / 1.0e9;
    }

    // =====================================================================
    // Colour queries (allocation free)
    // =====================================================================

    /** Animated accent colour for the given phase (0..1 across a widget; may exceed 1 for text offsets). */
    public int accent(float phase) {
        return accent(phase, accent1, accent2);
    }

    /** Same as {@link #accent(float)} but with caller supplied base colours (per-widget overrides). */
    public int accent(float phase, int color1, int color2) {
        switch (colorMode) {
            case STATIC:
                return color1;
            case GRADIENT:
                return ColorUtils.lerp(color1, color2, phase);
            case WAVE: {
                double wave = 0.5 + 0.5 * Math.sin(TAU * (phase * waveScale - timeSeconds() * waveSpeed));
                return ColorUtils.lerp(color1, color2, (float) wave);
            }
            case PULSE: {
                double pulse = 0.5 + 0.5 * Math.sin(TAU * timeSeconds() * pulseSpeed);
                float factor = 0.65f + 0.35f * (float) pulse;
                int scaled = ColorUtils.scaleRgb(color1, factor);
                return ColorUtils.mulAlpha(scaled, 0.75f + 0.25f * (float) pulse);
            }
            case RAINBOW: {
                float hue = (float) (phase * waveScale * 0.5 + timeSeconds() * rainbowSpeed);
                return ColorUtils.hsb(hue, rainbowSaturation, rainbowBrightness, ColorUtils.alpha(color1));
            }
            default:
                return color1;
        }
    }

    /** Accent colour at a pixel position inside a widget of the given size, honouring the gradient angle. */
    public int accentAt(float x, float y, float width, float height) {
        return accentAt(x, y, width, height, accent1, accent2);
    }

    public int accentAt(float x, float y, float width, float height, int color1, int color2) {
        float px = width <= 0f ? 0f : x / width;
        float py = height <= 0f ? 0f : y / height;
        float phase;
        switch (gradientAngle) {
            case VERTICAL:
                phase = py;
                break;
            case DIAGONAL:
                phase = (px + py) * 0.5f;
                break;
            case HORIZONTAL:
            default:
                phase = px;
                break;
        }
        return accent(phase, color1, color2);
    }

    /** Panel background with the configured opacity applied. */
    public int backgroundColor() {
        return ColorUtils.withAlpha(background, Math.round(ColorUtils.clamp01(backgroundOpacity) * 255f));
    }

    // =====================================================================
    // Getters / setters
    // =====================================================================

    public int accent1() {
        return accent1;
    }

    public int accent2() {
        return accent2;
    }

    public int background() {
        return background;
    }

    public int header() {
        return header;
    }

    public int border() {
        return border;
    }

    public int text() {
        return text;
    }

    public int muted() {
        return muted;
    }

    public float backgroundOpacity() {
        return backgroundOpacity;
    }

    public ColorMode colorMode() {
        return colorMode;
    }

    public GradientAngle gradientAngle() {
        return gradientAngle;
    }

    public float waveSpeed() {
        return waveSpeed;
    }

    public float waveScale() {
        return waveScale;
    }

    public float pulseSpeed() {
        return pulseSpeed;
    }

    public float rainbowSpeed() {
        return rainbowSpeed;
    }

    public float rainbowSaturation() {
        return rainbowSaturation;
    }

    public float rainbowBrightness() {
        return rainbowBrightness;
    }

    public float hudCornerRadius() {
        return hudCornerRadius;
    }

    public boolean hudBlur() {
        return hudBlur;
    }

    public float hudBlurRadius() {
        return hudBlurRadius;
    }

    public boolean hudGlow() {
        return hudGlow;
    }

    public float hudGlowIntensity() {
        return hudGlowIntensity;
    }

    public boolean hudShadow() {
        return hudShadow;
    }

    public float guiScale() {
        return guiScale;
    }

    public GuiAnimation guiAnimation() {
        return guiAnimation;
    }

    public float guiAnimationSpeed() {
        return guiAnimationSpeed;
    }

    public boolean uiSounds() {
        return uiSounds;
    }

    public float uiVolume() {
        return uiVolume;
    }

    /** Incremented on every change; lets caches (e.g. pre-computed gradients) invalidate themselves. */
    public int version() {
        return version;
    }

    public void setAccent1(int color) {
        this.accent1 = color;
        version++;
    }

    public void setAccent2(int color) {
        this.accent2 = color;
        version++;
    }

    public void setBackground(int color) {
        this.background = color;
        this.backgroundOpacity = ColorUtils.alpha(color) / 255f;
        version++;
    }

    public void setHeader(int color) {
        this.header = color;
        version++;
    }

    public void setBorder(int color) {
        this.border = color;
        version++;
    }

    public void setText(int color) {
        this.text = color;
        version++;
    }

    public void setMuted(int color) {
        this.muted = color;
        version++;
    }

    public void setBackgroundOpacity(float opacity) {
        this.backgroundOpacity = ColorUtils.clamp01(opacity);
        version++;
    }

    public void setColorMode(ColorMode mode) {
        this.colorMode = mode;
        version++;
    }

    public void setGradientAngle(GradientAngle angle) {
        this.gradientAngle = angle;
        version++;
    }

    public void setWaveSpeed(float value) {
        this.waveSpeed = clamp(value, 0.02f, 3f);
        version++;
    }

    public void setWaveScale(float value) {
        this.waveScale = clamp(value, 0.1f, 5f);
        version++;
    }

    public void setPulseSpeed(float value) {
        this.pulseSpeed = clamp(value, 0.05f, 4f);
        version++;
    }

    public void setRainbowSpeed(float value) {
        this.rainbowSpeed = clamp(value, 0.01f, 1f);
        version++;
    }

    public void setRainbowSaturation(float value) {
        this.rainbowSaturation = ColorUtils.clamp01(value);
        version++;
    }

    public void setRainbowBrightness(float value) {
        this.rainbowBrightness = ColorUtils.clamp01(value);
        version++;
    }

    public void setHudCornerRadius(float value) {
        this.hudCornerRadius = clamp(value, 0f, 16f);
        version++;
    }

    public void setHudBlur(boolean value) {
        this.hudBlur = value;
        version++;
    }

    public void setHudBlurRadius(float value) {
        this.hudBlurRadius = clamp(value, 1f, 20f);
        version++;
    }

    public void setHudGlow(boolean value) {
        this.hudGlow = value;
        version++;
    }

    public void setHudGlowIntensity(float value) {
        this.hudGlowIntensity = ColorUtils.clamp01(value);
        version++;
    }

    public void setHudShadow(boolean value) {
        this.hudShadow = value;
        version++;
    }

    public void setGuiScale(float value) {
        this.guiScale = clamp(value, 0.75f, 1.5f);
        version++;
    }

    public void setGuiAnimation(GuiAnimation animation) {
        this.guiAnimation = animation;
        version++;
    }

    public void setGuiAnimationSpeed(float value) {
        this.guiAnimationSpeed = clamp(value, 0.25f, 3f);
        version++;
    }

    public void setUiSounds(boolean value) {
        this.uiSounds = value;
        version++;
    }

    public void setUiVolume(float value) {
        this.uiVolume = ColorUtils.clamp01(value);
        version++;
    }

    // =====================================================================
    // Recent / favourite colour swatches
    // =====================================================================

    public int recentCount() {
        return recentCount;
    }

    public int recent(int index) {
        return recent[index];
    }

    /** Pushes a colour to the front of the recent list (deduplicated, newest first). */
    public void pushRecent(int color) {
        int existing = -1;
        for (int i = 0; i < recentCount; i++) {
            if (recent[i] == color) {
                existing = i;
                break;
            }
        }
        int last = existing >= 0 ? existing : Math.min(recentCount, MAX_RECENT - 1);
        for (int i = last; i > 0; i--) {
            recent[i] = recent[i - 1];
        }
        recent[0] = color;
        if (existing < 0 && recentCount < MAX_RECENT) {
            recentCount++;
        }
    }

    public int favoriteCount() {
        return favoriteCount;
    }

    public int favorite(int index) {
        return favorites[index];
    }

    public boolean isFavorite(int color) {
        for (int i = 0; i < favoriteCount; i++) {
            if (favorites[i] == color) {
                return true;
            }
        }
        return false;
    }

    /** Adds the colour to favourites, or removes it if it is already there. Returns the new state. */
    public boolean toggleFavorite(int color) {
        for (int i = 0; i < favoriteCount; i++) {
            if (favorites[i] == color) {
                for (int j = i; j < favoriteCount - 1; j++) {
                    favorites[j] = favorites[j + 1];
                }
                favoriteCount--;
                return false;
            }
        }
        if (favoriteCount < MAX_FAVORITES) {
            favorites[favoriteCount++] = color;
            return true;
        }
        return false;
    }

    // =====================================================================
    // Persistence
    // =====================================================================

    @Override
    public String sectionId() {
        return "theme";
    }

    @Override
    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("preset", preset.name());
        json.addProperty("accent1", ColorUtils.toHex(accent1, true));
        json.addProperty("accent2", ColorUtils.toHex(accent2, true));
        json.addProperty("background", ColorUtils.toHex(background, true));
        json.addProperty("backgroundOpacity", backgroundOpacity);
        json.addProperty("header", ColorUtils.toHex(header, true));
        json.addProperty("border", ColorUtils.toHex(border, true));
        json.addProperty("text", ColorUtils.toHex(text, true));
        json.addProperty("muted", ColorUtils.toHex(muted, true));
        json.addProperty("colorMode", colorMode.name());
        json.addProperty("gradientAngle", gradientAngle.name());
        json.addProperty("waveSpeed", waveSpeed);
        json.addProperty("waveScale", waveScale);
        json.addProperty("pulseSpeed", pulseSpeed);
        json.addProperty("rainbowSpeed", rainbowSpeed);
        json.addProperty("rainbowSaturation", rainbowSaturation);
        json.addProperty("rainbowBrightness", rainbowBrightness);
        json.addProperty("hudCornerRadius", hudCornerRadius);
        json.addProperty("hudBlur", hudBlur);
        json.addProperty("hudBlurRadius", hudBlurRadius);
        json.addProperty("hudGlow", hudGlow);
        json.addProperty("hudGlowIntensity", hudGlowIntensity);
        json.addProperty("hudShadow", hudShadow);
        json.addProperty("guiScale", guiScale);
        json.addProperty("guiAnimation", guiAnimation.name());
        json.addProperty("guiAnimationSpeed", guiAnimationSpeed);
        json.addProperty("uiSounds", uiSounds);
        json.addProperty("uiVolume", uiVolume);

        JsonArray recentArray = new JsonArray();
        for (int i = 0; i < recentCount; i++) {
            recentArray.add(ColorUtils.toHex(recent[i], true));
        }
        json.add("recent", recentArray);
        JsonArray favoriteArray = new JsonArray();
        for (int i = 0; i < favoriteCount; i++) {
            favoriteArray.add(ColorUtils.toHex(favorites[i], true));
        }
        json.add("favorites", favoriteArray);
        return json;
    }

    @Override
    public void load(JsonObject json) {
        preset = enumOf(ThemePreset.class, str(json, "preset"), preset);
        accent1 = color(json, "accent1", accent1);
        accent2 = color(json, "accent2", accent2);
        background = color(json, "background", background);
        backgroundOpacity = ColorUtils.clamp01(number(json, "backgroundOpacity", backgroundOpacity));
        header = color(json, "header", header);
        border = color(json, "border", border);
        text = color(json, "text", text);
        muted = color(json, "muted", muted);
        colorMode = enumOf(ColorMode.class, str(json, "colorMode"), colorMode);
        gradientAngle = enumOf(GradientAngle.class, str(json, "gradientAngle"), gradientAngle);
        waveSpeed = clamp(number(json, "waveSpeed", waveSpeed), 0.02f, 3f);
        waveScale = clamp(number(json, "waveScale", waveScale), 0.1f, 5f);
        pulseSpeed = clamp(number(json, "pulseSpeed", pulseSpeed), 0.05f, 4f);
        rainbowSpeed = clamp(number(json, "rainbowSpeed", rainbowSpeed), 0.01f, 1f);
        rainbowSaturation = ColorUtils.clamp01(number(json, "rainbowSaturation", rainbowSaturation));
        rainbowBrightness = ColorUtils.clamp01(number(json, "rainbowBrightness", rainbowBrightness));
        hudCornerRadius = clamp(number(json, "hudCornerRadius", hudCornerRadius), 0f, 16f);
        hudBlur = bool(json, "hudBlur", hudBlur);
        hudBlurRadius = clamp(number(json, "hudBlurRadius", hudBlurRadius), 1f, 20f);
        hudGlow = bool(json, "hudGlow", hudGlow);
        hudGlowIntensity = ColorUtils.clamp01(number(json, "hudGlowIntensity", hudGlowIntensity));
        hudShadow = bool(json, "hudShadow", hudShadow);
        guiScale = clamp(number(json, "guiScale", guiScale), 0.75f, 1.5f);
        guiAnimation = enumOf(GuiAnimation.class, str(json, "guiAnimation"), guiAnimation);
        guiAnimationSpeed = clamp(number(json, "guiAnimationSpeed", guiAnimationSpeed), 0.25f, 3f);
        uiSounds = bool(json, "uiSounds", uiSounds);
        uiVolume = ColorUtils.clamp01(number(json, "uiVolume", uiVolume));

        if (json.has("recent") && json.get("recent").isJsonArray()) {
            recentCount = 0;
            JsonArray array = json.getAsJsonArray("recent");
            for (int i = 0; i < array.size() && recentCount < MAX_RECENT; i++) {
                JsonElement element = array.get(i);
                if (element.isJsonPrimitive()) {
                    recent[recentCount++] = ColorUtils.parseHex(element.getAsString(), 0xFFFFFFFF);
                }
            }
        }
        if (json.has("favorites") && json.get("favorites").isJsonArray()) {
            favoriteCount = 0;
            JsonArray array = json.getAsJsonArray("favorites");
            for (int i = 0; i < array.size() && favoriteCount < MAX_FAVORITES; i++) {
                JsonElement element = array.get(i);
                if (element.isJsonPrimitive()) {
                    favorites[favoriteCount++] = ColorUtils.parseHex(element.getAsString(), 0xFFFFFFFF);
                }
            }
        }
        version++;
    }

    // ---- JSON helpers (shared with HudStyle) ------------------------------

    static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    static String str(JsonObject json, String key) {
        return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsString() : null;
    }

    static float number(JsonObject json, String key, float fallback) {
        if (json.has(key) && json.get(key).isJsonPrimitive()) {
            try {
                return json.get(key).getAsFloat();
            } catch (NumberFormatException e) {
                return fallback;
            }
        }
        return fallback;
    }

    static boolean bool(JsonObject json, String key, boolean fallback) {
        if (json.has(key) && json.get(key).isJsonPrimitive()) {
            return json.get(key).getAsBoolean();
        }
        return fallback;
    }

    static int color(JsonObject json, String key, int fallback) {
        return ColorUtils.parseHex(str(json, key), fallback);
    }

    static <E extends Enum<E>> E enumOf(Class<E> type, String name, E fallback) {
        if (name == null) {
            return fallback;
        }
        for (E constant : type.getEnumConstants()) {
            if (constant.name().equalsIgnoreCase(name)) {
                return constant;
            }
        }
        return fallback;
    }
}
