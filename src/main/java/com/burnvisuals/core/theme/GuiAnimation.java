package com.burnvisuals.core.theme;

/** Open/close animation of the ClickGUI window. */
public enum GuiAnimation {
    ZOOM_FADE("theme.anim.zoom_fade"),
    SLIDE_UP("theme.anim.slide_up"),
    ELASTIC_POP("theme.anim.elastic_pop"),
    NONE("theme.anim.none");

    private final String langKey;

    GuiAnimation(String langKey) {
        this.langKey = langKey;
    }

    public String langKey() {
        return langKey;
    }
}
