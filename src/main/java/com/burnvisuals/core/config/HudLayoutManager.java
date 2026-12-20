package com.burnvisuals.core.config;

import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonObject;

/** Persistent screen positions for BurnVisuals HUD widgets. */
public final class HudLayoutManager implements ConfigSection {
    private static final HudLayoutManager INSTANCE = new HudLayoutManager();
    public static HudLayoutManager get() { return INSTANCE; }

    public record Position(int x, int y) { }
    private final Map<String, Position> positions = new LinkedHashMap<>();
    private float hudScale = 1.0f;
    public float hudScale() { return hudScale; }
    public void setHudScale(float scale) { hudScale = Math.max(0.5f, Math.min(1.75f, scale)); }

    private HudLayoutManager() { resetPositions(); }

    /** Restore every built-in HUD widget to its original position. */
    public void resetPositions() {
        positions.clear();
        hudScale = 1.0f;
        positions.put("watermark", new Position(8, 8));
        positions.put("fps", new Position(8, 33));
        positions.put("fps_graph", new Position(8, 58));
        positions.put("coordinates", new Position(8, -52));
        positions.put("direction", new Position(8, 58));
        positions.put("biome", new Position(8, 83));
        positions.put("ping", new Position(8, 108));
        positions.put("speed", new Position(8, 133));
        positions.put("totem_counter", new Position(8, 158));
        positions.put("armor_status", new Position(8, 183));
        positions.put("potion_effects", new Position(8, 208));
        positions.put("held_item", new Position(8, 233));
        positions.put("weather", new Position(8, 258));
        positions.put("chunk", new Position(8, 283));
        positions.put("dimension", new Position(8, 308));
        positions.put("nearby_entities", new Position(8, 333));
        positions.put("target_info", new Position(8, 358));
        positions.put("keystrokes", new Position(8, 383));
        positions.put("compass", new Position(8, 462));
        positions.put("inventory_preview", new Position(8, 510));
        positions.put("cps", new Position(8, -28));
    }

    public Position position(String id) {
        return positions.getOrDefault(id, new Position(8, 8));
    }

    public void setPosition(String id, int x, int y) {
        positions.put(id, new Position(Math.max(0, x), y));
    }

    @Override public String sectionId() { return "hud_layout"; }

    @Override public JsonObject save() {
        JsonObject root = new JsonObject();
        root.addProperty("hud_scale", hudScale);
        for (Map.Entry<String, Position> entry : positions.entrySet()) {
            JsonObject point = new JsonObject();
            point.addProperty("x", entry.getValue().x());
            point.addProperty("y", entry.getValue().y());
            root.add(entry.getKey(), point);
        }
        return root;
    }

    @Override public void load(JsonObject root) {
        // Older configs placed coordinates at the bottom-left. Reserve that slot
        // for the newly added CPS widget while preserving explicitly edited layouts.
        if (!root.has("cps") && root.has("coordinates") && root.get("coordinates").isJsonObject()) {
            JsonObject oldCoordinates = root.getAsJsonObject("coordinates");
            if (oldCoordinates.has("y") && oldCoordinates.get("y").getAsInt() == -28) {
                oldCoordinates.addProperty("y", -52);
            }
        }
        if (root.has("hud_scale") && root.get("hud_scale").isJsonPrimitive()) {
            try { setHudScale(root.get("hud_scale").getAsFloat()); } catch (RuntimeException ignored) { }
        }
        for (String id : positions.keySet()) {
            if (!root.has(id) || !root.get(id).isJsonObject()) continue;
            JsonObject point = root.getAsJsonObject(id);
            Position fallback = position(id);
            int x = point.has("x") ? point.get("x").getAsInt() : fallback.x();
            int y = point.has("y") ? point.get("y").getAsInt() : fallback.y();
            setPosition(id, x, y);
        }
    }
}
