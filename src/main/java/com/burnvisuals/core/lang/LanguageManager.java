package com.burnvisuals.core.lang;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import com.burnvisuals.BurnVisualsMod;
import com.burnvisuals.core.config.ConfigSection;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Bilingual (EN / RU) localisation engine. Both tables are kept in memory so
 * switching is instant and the ClickGUI search can match English and Russian
 * text at the same time.
 *
 * <p>UI code that caches translated strings (to stay allocation free while
 * rendering) should compare {@link #version()} against the version it cached.
 */
public final class LanguageManager implements ConfigSection {
    private static final LanguageManager INSTANCE = new LanguageManager();

    public static LanguageManager get() {
        return INSTANCE;
    }

    private final EnumMap<Language, Map<String, String>> tables = new EnumMap<>(Language.class);
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private Language current = Language.EN;
    private int version;

    private LanguageManager() {
        for (Language language : Language.values()) {
            tables.put(language, new HashMap<>());
        }
    }

    /** Reads every translation table from the mod jar. Safe to call repeatedly. */
    public void load() {
        for (Language language : Language.values()) {
            tables.put(language, readTable(language));
        }
        version++;
    }

    private static Map<String, String> readTable(Language language) {
        Map<String, String> table = new HashMap<>();
        try (InputStream stream = LanguageManager.class.getResourceAsStream(language.resourcePath())) {
            if (stream == null) {
                BurnVisualsMod.LOGGER.warn("Translation file {} not found", language.resourcePath());
                return table;
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonElement root = JsonParser.parseReader(reader);
                if (root.isJsonObject()) {
                    for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject().entrySet()) {
                        if (entry.getValue().isJsonPrimitive()) {
                            table.put(entry.getKey(), entry.getValue().getAsString());
                        }
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            BurnVisualsMod.LOGGER.error("Failed to read translation file {}", language.resourcePath(), e);
        }
        return table;
    }

    public Language current() {
        return current;
    }

    /** Incremented whenever the language or tables change. */
    public int version() {
        return version;
    }

    public void setLanguage(Language language) {
        if (language == null || language == current) {
            return;
        }
        current = language;
        version++;
        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    /** Flips between EN and RU (used by the pill toggle). */
    public void toggle() {
        setLanguage(current.next());
    }

    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    public void removeChangeListener(Runnable listener) {
        listeners.remove(listener);
    }

    /** Translates a key in the active language, falling back to English, then to the key itself. */
    public String tr(String key) {
        return tr(current, key);
    }

    public String tr(Language language, String key) {
        String value = tables.get(language).get(key);
        if (value == null && language != Language.EN) {
            value = tables.get(Language.EN).get(key);
        }
        return value != null ? value : key;
    }

    /** Translates a key and applies {@link String#format(String, Object...)}. Not for per-frame use. */
    public String tr(String key, Object... args) {
        try {
            return String.format(Locale.ROOT, tr(key), args);
        } catch (RuntimeException e) {
            return tr(key);
        }
    }

    public boolean has(String key) {
        return tables.get(current).containsKey(key) || tables.get(Language.EN).containsKey(key);
    }

    /**
     * True when the (already lower-cased) query appears in the translation of
     * {@code key} in ANY language. Used by the ClickGUI search bar so typing
     * "fps" or "прицел" both find the right module.
     */
    public boolean matchesAnyLanguage(String key, String lowerCaseQuery) {
        if (lowerCaseQuery == null || lowerCaseQuery.isEmpty()) {
            return true;
        }
        for (Language language : Language.values()) {
            String value = tables.get(language).get(key);
            if (value != null && value.toLowerCase(Locale.ROOT).contains(lowerCaseQuery)) {
                return true;
            }
        }
        return key.toLowerCase(Locale.ROOT).contains(lowerCaseQuery);
    }

    @Override
    public String sectionId() {
        return "language";
    }

    @Override
    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("code", current.code());
        return json;
    }

    @Override
    public void load(JsonObject json) {
        if (json.has("code") && json.get("code").isJsonPrimitive()) {
            setLanguage(Language.fromCode(json.get("code").getAsString(), current));
        }
    }
}
