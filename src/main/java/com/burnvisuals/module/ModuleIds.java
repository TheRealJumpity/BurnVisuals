package com.burnvisuals.module;

/**
 * Stable string ids of every BurnVisuals module. These are the keys used in
 * config files, {@code .bind} commands and language keys
 * ({@code module.<id>.name} / {@code module.<id>.desc}), so they must never be
 * renamed once released.
 */
public final class ModuleIds {
    private ModuleIds() {
    }

    // ---- HUD ----
    public static final String WATERMARK = "watermark";
    public static final String FPS = "fps";
    public static final String COORDINATES = "coordinates";
    public static final String TARGET_HUD = "targethud";
    public static final String KEYBINDS = "keybinds";
    public static final String INVENTORY_HUD = "inventory_hud";
    public static final String ARMOR_HUD = "armor_hud";
    public static final String POTION_HUD = "potion_hud";
    public static final String COORDINATES_HUD = "coordinates_hud";
    public static final String NEAR_PLAYERS = "near_players";
    public static final String NOTIFICATIONS = "notifications";
    public static final String CPS = "cps";
    public static final String KEYSTROKES = "keystrokes";
    public static final String COMPASS = "compass";
    public static final String INVENTORY_PREVIEW = "inventory_preview";

    // ---- Visuals ----
    public static final String FREELOOK = "freelook";
    public static final String VIEWMODEL = "viewmodel";
    public static final String INTERFACE_ANIMATIONS = "interface_animations";
    public static final String HIT_COLOR = "hit_color";
    public static final String HIT_SOUNDS = "hit_sounds";
    public static final String END_CRYSTAL = "end_crystal";
    public static final String JUMP_CIRCLES = "jump_circles";
    public static final String TARGET_INDICATOR = "target_indicator";
    public static final String COSMETICS = "cosmetics";
    public static final String HIT_PARTICLES = "hit_particles";
    public static final String CAMERA = "camera";
    public static final String ZOOM = "zoom";
    public static final String CROSSHAIR = "crosshair";
    public static final String NO_RENDER = "no_render";

    // ---- World ----
    public static final String FULLBRIGHT = "fullbright";
    public static final String CHUNK_ANIMATOR = "chunk_animator";
    public static final String WORLD_TIME_WEATHER = "world_time_weather";
    public static final String SKY_FOG = "sky_fog";
    public static final String BLOCK_OVERLAY = "block_overlay";
    public static final String ITEM_PHYSICS = "item_physics";

    // ---- Utilities ----
    public static final String SHULKER_PREVIEW = "shulker_preview";
    public static final String STREAMER_MODE = "streamer_mode";
    public static final String AUTO_COMMAND = "auto_command";
    public static final String WAYPOINTS = "waypoints";
    public static final String RADIAL_MENU = "radial_menu";
    public static final String QUICK_CONNECT = "quick_connect";
}
