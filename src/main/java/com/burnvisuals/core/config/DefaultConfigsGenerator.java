package com.burnvisuals.core.config;

import java.util.Set;

import com.burnvisuals.BurnVisualsMod;
import com.burnvisuals.core.theme.ColorMode;
import com.burnvisuals.core.theme.GradientAngle;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.core.theme.ThemePreset;
import com.burnvisuals.module.ModuleIds;
import com.google.gson.JsonObject;

/**
 * Writes the three starter configs on first launch. Existing files are never
 * overwritten, so user edits survive updates. Starter configs only contain
 * the {@code theme} and {@code modules} sections, so loading one never
 * changes the language.
 */
final class DefaultConfigsGenerator {
    private DefaultConfigsGenerator() {
    }

    private static final String[] ALL_MODULES = {
            "watermark", "fps", "fps_graph", "coordinates", "direction", "biome", "ping", "speed",
            "totem_counter", "armor_status", "potion_effects", "held_item", "nearby_entities",
            "target_info", "crosshair_dot", "target_ring", "player_cards", "jump_circles", "zoom",
            "weather", "chunk", "dimension", "keystrokes", "compass", "inventory_preview", "cps",
            "waypoints"
    };

    static void generateIfMissing(ConfigManager manager) {
        if (!manager.exists("default")) {
            write(manager, "default", defaultConfig());
        }
        if (!manager.exists("pvp_minimal")) {
            write(manager, "pvp_minimal", pvpMinimalConfig());
        }
        if (!manager.exists("neon_night")) {
            write(manager, "neon_night", neonNightConfig());
        }
    }

    private static void write(ConfigManager manager, String name, JsonObject root) {
        if (!manager.writeRaw(name, root)) {
            BurnVisualsMod.LOGGER.warn("Could not generate starter config {}", name);
        }
    }

    /** Balanced signature look: Burn Ember gradient, core HUD and quality-of-life visuals. */
    private static JsonObject defaultConfig() {
        ThemeManager theme = new ThemeManager();
        theme.applyPreset(ThemePreset.BURN_EMBER);
        theme.setColorMode(ColorMode.GRADIENT);
        theme.setGradientAngle(GradientAngle.DIAGONAL);
        theme.setHudCornerRadius(6f);
        theme.setHudShadow(true);
        return build("default", theme, Set.of(
                "watermark", "fps", "keystrokes", "coordinates", "armor_status", "potion_effects",
                "inventory_preview", "cps", "jump_circles"));
    }

    /** Ultra-clean competitive layout: mono palette, TargetHUD + totem counter, almost nothing else. */
    private static JsonObject pvpMinimalConfig() {
        ThemeManager theme = new ThemeManager();
        theme.applyPreset(ThemePreset.MIDNIGHT_MONO);
        theme.setColorMode(ColorMode.STATIC);
        theme.setAccent1(0xFFE8ECF2);
        theme.setBackgroundOpacity(0.95f);
        theme.setHudCornerRadius(3f);
        theme.setHudShadow(false);
        return build("pvp_minimal", theme, Set.of(
                "fps", "keystrokes", "armor_status", "potion_effects", "coordinates"));
    }

    /** Vibrant cyberpunk gradient theme with the full set of visual effects enabled. */
    private static JsonObject neonNightConfig() {
        ThemeManager theme = new ThemeManager();
        theme.applyPreset(ThemePreset.CYBER_VIOLET);
        theme.setColorMode(ColorMode.WAVE);
        theme.setGradientAngle(GradientAngle.HORIZONTAL);
        theme.setWaveSpeed(0.45f);
        theme.setWaveScale(1.4f);
        theme.setHudCornerRadius(10f);
        theme.setHudGlow(true);
        theme.setHudGlowIntensity(0.7f);
        theme.setHudBlur(true);
        return build("neon_night", theme, Set.of(
                "watermark", "fps", "fps_graph", "keystrokes", "coordinates", "direction", "biome", "ping",
                "speed", "totem_counter", "armor_status", "potion_effects", "held_item", "nearby_entities",
                "target_info", "crosshair_dot", "target_ring", "player_cards", "jump_circles",
                "compass", "inventory_preview", "cps", "waypoints"));
    }

    private static JsonObject build(String name, ThemeManager theme, Set<String> enabled) {
        JsonObject root = new JsonObject();
        root.addProperty("version", ConfigManager.FORMAT_VERSION);
        root.addProperty("name", name);
        root.add("theme", theme.save());

        JsonObject modules = new JsonObject();
        for (String id : ALL_MODULES) {
            JsonObject module = new JsonObject();
            module.addProperty("enabled", enabled.contains(id));
            modules.add(id, module);
        }
        root.add("modules", modules);
        return root;
    }
}
