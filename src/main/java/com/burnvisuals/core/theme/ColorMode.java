package com.burnvisuals.core.theme;

/** How accent colours are animated across HUD borders, bars and text. */
public enum ColorMode {
    STATIC("theme.mode.static"),
    GRADIENT("theme.mode.gradient"),
    WAVE("theme.mode.wave"),
    PULSE("theme.mode.pulse"),
    RAINBOW("theme.mode.rainbow");

    private final String langKey;

    ColorMode(String langKey) {
        this.langKey = langKey;
    }

    public String langKey() {
        return langKey;
    }
}
