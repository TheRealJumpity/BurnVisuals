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
            ModuleIds.WATERMARK, ModuleIds.TARGET_HUD, ModuleIds.KEYBINDS, ModuleIds.INVENTORY_HUD,
            ModuleIds.ARMOR_HUD, ModuleIds.POTION_HUD, ModuleIds.COORDINATES_HUD, ModuleIds.NEAR_PLAYERS,
            ModuleIds.NOTIFICATIONS,
            ModuleIds.FREELOOK, ModuleIds.VIEWMODEL, ModuleIds.INTERFACE_ANIMATIONS, ModuleIds.HIT_COLOR,
            ModuleIds.HIT_SOUNDS, ModuleIds.END_CRYSTAL, ModuleIds.JUMP_CIRCLES, ModuleIds.TARGET_INDICATOR,
            ModuleIds.COSMETICS, ModuleIds.HIT_PARTICLES, ModuleIds.CAMERA, ModuleIds.CROSSHAIR,
            ModuleIds.NO_RENDER,
            ModuleIds.FULLBRIGHT, ModuleIds.CHUNK_ANIMATOR, ModuleIds.WORLD_TIME_WEATHER, ModuleIds.SKY_FOG,
            ModuleIds.BLOCK_OVERLAY, ModuleIds.ITEM_PHYSICS,
            ModuleIds.SHULKER_PREVIEW, ModuleIds.STREAMER_MODE, ModuleIds.AUTO_COMMAND, ModuleIds.WAYPOINTS,
            ModuleIds.RADIAL_MENU, ModuleIds.QUICK_CONNECT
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
                ModuleIds.WATERMARK, ModuleIds.TARGET_HUD, ModuleIds.KEYBINDS, ModuleIds.ARMOR_HUD,
                ModuleIds.POTION_HUD, ModuleIds.COORDINATES_HUD, ModuleIds.NOTIFICATIONS,
                ModuleIds.FREELOOK, ModuleIds.CAMERA, ModuleIds.NO_RENDER, ModuleIds.HIT_SOUNDS,
                ModuleIds.BLOCK_OVERLAY, ModuleIds.SHULKER_PREVIEW));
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
                ModuleIds.TARGET_HUD, ModuleIds.ARMOR_HUD, ModuleIds.KEYBINDS, ModuleIds.NOTIFICATIONS,
                ModuleIds.FREELOOK, ModuleIds.CAMERA, ModuleIds.NO_RENDER, ModuleIds.HIT_SOUNDS,
                ModuleIds.CROSSHAIR));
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
                ModuleIds.WATERMARK, ModuleIds.TARGET_HUD, ModuleIds.KEYBINDS, ModuleIds.INVENTORY_HUD,
                ModuleIds.ARMOR_HUD, ModuleIds.POTION_HUD, ModuleIds.COORDINATES_HUD, ModuleIds.NEAR_PLAYERS,
                ModuleIds.NOTIFICATIONS, ModuleIds.FREELOOK, ModuleIds.VIEWMODEL,
                ModuleIds.INTERFACE_ANIMATIONS, ModuleIds.HIT_COLOR, ModuleIds.HIT_SOUNDS,
                ModuleIds.JUMP_CIRCLES, ModuleIds.TARGET_INDICATOR, ModuleIds.COSMETICS,
                ModuleIds.HIT_PARTICLES, ModuleIds.CAMERA, ModuleIds.FULLBRIGHT, ModuleIds.CHUNK_ANIMATOR,
                ModuleIds.SKY_FOG, ModuleIds.BLOCK_OVERLAY, ModuleIds.SHULKER_PREVIEW));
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
