package com.burnvisuals.core.theme;

/** Direction in which the two-colour gradient / wave travels across a widget. */
public enum GradientAngle {
    HORIZONTAL("theme.angle.horizontal"),
    VERTICAL("theme.angle.vertical"),
    DIAGONAL("theme.angle.diagonal");

    private final String langKey;

    GradientAngle(String langKey) {
        this.langKey = langKey;
    }

    public String langKey() {
        return langKey;
    }
}
