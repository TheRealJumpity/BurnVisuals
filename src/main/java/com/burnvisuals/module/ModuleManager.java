package com.burnvisuals.module;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.burnvisuals.core.config.ConfigSection;
import com.google.gson.JsonObject;

public final class ModuleManager implements ConfigSection {
    private static final ModuleManager INSTANCE = new ModuleManager();
    public static ModuleManager get() { return INSTANCE; }

    private final Map<String, Module> modules = new LinkedHashMap<>();
    private ModuleManager() { }

    public void register(Module module) {
        if (modules.putIfAbsent(module.id(), module) != null)
            throw new IllegalArgumentException("Duplicate module id: " + module.id());
    }

    public Module get(String id) { return modules.get(id); }
    public Collection<Module> all() { return Collections.unmodifiableCollection(modules.values()); }

    public List<Module> byCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules.values()) if (module.category() == category) result.add(module);
        return result;
    }

    public List<Module> search(String query) {
        String needle = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        List<Module> result = new ArrayList<>();
        for (Module module : modules.values()) {
            if (needle.isEmpty() || module.displayName().toLowerCase(Locale.ROOT).contains(needle)
                    || module.description().toLowerCase(Locale.ROOT).contains(needle)
                    || module.id().contains(needle)) result.add(module);
        }
        return result;
    }

    public void tick() {
        for (Module module : modules.values()) if (module.enabled()) module.onTick();
    }

    @Override public String sectionId() { return "modules"; }

    @Override public JsonObject save() {
        JsonObject json = new JsonObject();
        for (Module module : modules.values()) json.add(module.id(), module.save());
        return json;
    }

    @Override public void load(JsonObject json) {
        for (Module module : modules.values()) {
            JsonObject saved = json.has(module.id()) && json.get(module.id()).isJsonObject()
                    ? json.getAsJsonObject(module.id()) : legacyEntry(json, module.id());
            if (saved != null) module.load(saved);
        }
    }

    /** Read earlier profile keys so existing installs keep their module state. */
    private JsonObject legacyEntry(JsonObject json, String id) {
        String legacy = switch (id) {
            case "keystrokes" -> "keybinds";
            case "inventory_preview" -> "inventory_hud";
            case "armor_status" -> "armor_hud";
            case "potion_effects" -> "potion_hud";
            case "coordinates" -> "coordinates_hud";
            case "player_cards" -> "near_players";
            case "target_info" -> "targethud";
            case "crosshair_dot" -> "crosshair";
            default -> null;
        };
        return legacy != null && json.has(legacy) && json.get(legacy).isJsonObject()
                ? json.getAsJsonObject(legacy) : null;
    }
}
