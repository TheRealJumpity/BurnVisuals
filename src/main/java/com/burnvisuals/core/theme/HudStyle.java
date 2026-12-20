package com.burnvisuals.core.theme;

import com.google.gson.JsonObject;

/**
 * Per-widget style override. Every HUD module owns one. While
 * {@link #custom} is false the widget inherits all values from the global
 * {@link ThemeManager}; when true the widget's own values are used.
 */
public final class HudStyle {
    private boolean custom;
    private int accent1;
    private int accent2;
    private int background;
    private float backgroundOpacity;
    private float cornerRadius;
    private boolean blur;
    private float blurRadius;
    private boolean glow;
    private float glowIntensity;
    private boolean shadow;

    public HudStyle() {
        reset();
    }

    /** Copies the current global theme into the override values (so enabling "Custom Style" starts from what the user sees). */
    public void reset() {
        ThemeManager theme = ThemeManager.get();
        accent1 = theme.accent1();
        accent2 = theme.accent2();
        background = theme.background();
        backgroundOpacity = theme.backgroundOpacity();
        cornerRadius = theme.hudCornerRadius();
        blur = theme.hudBlur();
        blurRadius = theme.hudBlurRadius();
        glow = theme.hudGlow();
        glowIntensity = theme.hudGlowIntensity();
        shadow = theme.hudShadow();
    }

    // ---- effective values ------------------------------------------------

    public boolean isCustom() {
        return custom;
    }

    public int accent1() {
        return custom ? accent1 : ThemeManager.get().accent1();
    }

    public int accent2() {
        return custom ? accent2 : ThemeManager.get().accent2();
    }

    /** Animated accent at the given phase using this widget's colours and the global colour mode. */
    public int accent(float phase) {
        ThemeManager theme = ThemeManager.get();
        return custom ? theme.accent(phase, accent1, accent2) : theme.accent(phase);
    }

    public int accentAt(float x, float y, float width, float height) {
        ThemeManager theme = ThemeManager.get();
        return custom ? theme.accentAt(x, y, width, height, accent1, accent2) : theme.accentAt(x, y, width, height);
    }

    public int backgroundColor() {
        if (!custom) {
            return ThemeManager.get().backgroundColor();
        }
        return ColorUtils.withAlpha(background, Math.round(ColorUtils.clamp01(backgroundOpacity) * 255f));
    }

    public float cornerRadius() {
        return custom ? cornerRadius : ThemeManager.get().hudCornerRadius();
    }

    public boolean blur() {
        return custom ? blur : ThemeManager.get().hudBlur();
    }

    public float blurRadius() {
        return custom ? blurRadius : ThemeManager.get().hudBlurRadius();
    }

    public boolean glow() {
        return custom ? glow : ThemeManager.get().hudGlow();
    }

    public float glowIntensity() {
        return custom ? glowIntensity : ThemeManager.get().hudGlowIntensity();
    }

    public boolean shadow() {
        return custom ? shadow : ThemeManager.get().hudShadow();
    }

    // ---- raw override values (what the settings UI edits) ----------------

    public int rawAccent1() {
        return accent1;
    }

    public int rawAccent2() {
        return accent2;
    }

    public int rawBackground() {
        return background;
    }

    public float rawBackgroundOpacity() {
        return backgroundOpacity;
    }

    public float rawCornerRadius() {
        return cornerRadius;
    }

    public boolean rawBlur() {
        return blur;
    }

    public float rawBlurRadius() {
        return blurRadius;
    }

    public boolean rawGlow() {
        return glow;
    }

    public float rawGlowIntensity() {
        return glowIntensity;
    }

    public boolean rawShadow() {
        return shadow;
    }

    public void setCustom(boolean custom) {
        this.custom = custom;
    }

    public void setAccent1(int color) {
        this.accent1 = color;
    }

    public void setAccent2(int color) {
        this.accent2 = color;
    }

    public void setBackground(int color) {
        this.background = color;
        this.backgroundOpacity = ColorUtils.alpha(color) / 255f;
    }

    public void setBackgroundOpacity(float value) {
        this.backgroundOpacity = ColorUtils.clamp01(value);
    }

    public void setCornerRadius(float value) {
        this.cornerRadius = ThemeManager.clamp(value, 0f, 16f);
    }

    public void setBlur(boolean value) {
        this.blur = value;
    }

    public void setBlurRadius(float value) {
        this.blurRadius = ThemeManager.clamp(value, 1f, 20f);
    }

    public void setGlow(boolean value) {
        this.glow = value;
    }

    public void setGlowIntensity(float value) {
        this.glowIntensity = ColorUtils.clamp01(value);
    }

    public void setShadow(boolean value) {
        this.shadow = value;
    }

    // ---- persistence -----------------------------------------------------

    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("custom", custom);
        json.addProperty("accent1", ColorUtils.toHex(accent1, true));
        json.addProperty("accent2", ColorUtils.toHex(accent2, true));
        json.addProperty("background", ColorUtils.toHex(background, true));
        json.addProperty("backgroundOpacity", backgroundOpacity);
        json.addProperty("cornerRadius", cornerRadius);
        json.addProperty("blur", blur);
        json.addProperty("blurRadius", blurRadius);
        json.addProperty("glow", glow);
        json.addProperty("glowIntensity", glowIntensity);
        json.addProperty("shadow", shadow);
        return json;
    }

    public void load(JsonObject json) {
        custom = ThemeManager.bool(json, "custom", custom);
        accent1 = ThemeManager.color(json, "accent1", accent1);
        accent2 = ThemeManager.color(json, "accent2", accent2);
        background = ThemeManager.color(json, "background", background);
        backgroundOpacity = ColorUtils.clamp01(ThemeManager.number(json, "backgroundOpacity", backgroundOpacity));
        cornerRadius = ThemeManager.clamp(ThemeManager.number(json, "cornerRadius", cornerRadius), 0f, 16f);
        blur = ThemeManager.bool(json, "blur", blur);
        blurRadius = ThemeManager.clamp(ThemeManager.number(json, "blurRadius", blurRadius), 1f, 20f);
        glow = ThemeManager.bool(json, "glow", glow);
        glowIntensity = ColorUtils.clamp01(ThemeManager.number(json, "glowIntensity", glowIntensity));
        shadow = ThemeManager.bool(json, "shadow", shadow);
    }
}
