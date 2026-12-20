package com.burnvisuals.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.module.setting.Setting;
import com.google.gson.JsonObject;

public abstract class Module {
    private final String id;
    private final Category category;
    private final int defaultKey;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int keyCode;

    protected Module(String id, Category category, int defaultKey) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Module id cannot be blank");
        this.id = id;
        this.category = category;
        this.defaultKey = defaultKey;
        this.keyCode = defaultKey;
    }

    public final String id() { return id; }
    public final Category category() { return category; }
    public final boolean enabled() { return enabled; }
    public final int keyCode() { return keyCode; }
    public final int defaultKey() { return defaultKey; }
    public final List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }

    protected final <T extends Setting<?>> T add(T setting) { settings.add(setting); return setting; }

    public final void setKeyCode(int keyCode) { this.keyCode = Math.max(0, keyCode); }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public final void toggle() { setEnabled(!enabled); }

    protected void onEnable() { }
    protected void onDisable() { }
    public void onTick() { }

    public final String displayName() { return LanguageManager.get().tr("module." + id + ".name"); }
    public final String description() { return LanguageManager.get().tr("module." + id + ".desc"); }

    public final JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("key", keyCode);
        JsonObject values = new JsonObject();
        for (Setting<?> setting : settings) setting.write(values);
        json.add("settings", values);
        return json;
    }

    public final void load(JsonObject json) {
        if (json.has("key") && json.get("key").isJsonPrimitive()) setKeyCode(json.get("key").getAsInt());
        if (json.has("settings") && json.get("settings").isJsonObject()) {
            JsonObject values = json.getAsJsonObject("settings");
            for (Setting<?> setting : settings) setting.read(values);
        }
        setEnabled(json.has("enabled") && json.get("enabled").getAsBoolean());
    }
}
