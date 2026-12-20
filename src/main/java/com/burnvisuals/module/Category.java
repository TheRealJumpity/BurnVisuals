package com.burnvisuals.module;

public enum Category {
    HUD("category.hud"),
    VISUALS("category.visuals"),
    WORLD("category.world"),
    UTILITIES("category.utilities"),
    THEME("category.theme"),
    CONFIGS("category.configs");

    private final String translationKey;

    Category(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }
}
