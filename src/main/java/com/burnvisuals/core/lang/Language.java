package com.burnvisuals.core.lang;

/** Languages supported by the BurnVisuals UI. */
public enum Language {
    EN("en", "EN", "English", "en_us"),
    RU("ru", "RU", "Русский", "ru_ru");

    private final String code;
    private final String shortName;
    private final String displayName;
    private final String fileName;

    Language(String code, String shortName, String displayName, String fileName) {
        this.code = code;
        this.shortName = shortName;
        this.displayName = displayName;
        this.fileName = fileName;
    }

    public String code() {
        return code;
    }

    /** Two letter label used on the EN | RU pill toggle. */
    public String shortName() {
        return shortName;
    }

    public String displayName() {
        return displayName;
    }

    /** Resource path of the translation table inside the mod jar. */
    public String resourcePath() {
        return "/assets/burnvisuals/lang/" + fileName + ".json";
    }

    public Language next() {
        Language[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    public static Language fromCode(String code, Language fallback) {
        if (code != null) {
            for (Language language : values()) {
                if (language.code.equalsIgnoreCase(code) || language.name().equalsIgnoreCase(code)) {
                    return language;
                }
            }
        }
        return fallback;
    }
}
