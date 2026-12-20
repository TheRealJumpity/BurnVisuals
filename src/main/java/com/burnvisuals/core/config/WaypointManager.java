package com.burnvisuals.core.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/** Persistent named world coordinates; markers are local and never alter the world. */
public final class WaypointManager implements ConfigSection {
    public record Waypoint(String name, int x, int y, int z, String dimension) { }

    private static final WaypointManager INSTANCE = new WaypointManager();
    public static WaypointManager get() { return INSTANCE; }

    private final Map<String, Waypoint> points = new LinkedHashMap<>();
    private WaypointManager() { }

    public List<Waypoint> all() { return Collections.unmodifiableList(new ArrayList<>(points.values())); }
    public boolean contains(String name) { return points.containsKey(normalize(name)); }

    public boolean add(String name, int x, int y, int z, String dimension) {
        String key = normalize(name);
        if (key.isEmpty() || points.containsKey(key) || points.size() >= 32) return false;
        points.put(key, new Waypoint(key, x, y, z, dimension == null ? "unknown" : dimension));
        return true;
    }

    public boolean remove(String name) { return points.remove(normalize(name)) != null; }

    private String normalize(String value) {
        if (value == null) return "";
        String clean = value.trim().replaceAll("[^A-Za-z0-9 _-]", "");
        return clean.substring(0, Math.min(24, clean.length()));
    }

    @Override public String sectionId() { return "waypoints"; }

    @Override public JsonObject save() {
        JsonObject root = new JsonObject();
        JsonArray array = new JsonArray();
        for (Waypoint point : points.values()) {
            JsonObject item = new JsonObject();
            item.addProperty("name", point.name());
            item.addProperty("x", point.x());
            item.addProperty("y", point.y());
            item.addProperty("z", point.z());
            item.addProperty("dimension", point.dimension());
            array.add(item);
        }
        root.add("points", array);
        return root;
    }

    @Override public void load(JsonObject root) {
        points.clear();
        if (!root.has("points") || !root.get("points").isJsonArray()) return;
        JsonArray array = root.getAsJsonArray("points");
        for (int i = 0; i < array.size() && points.size() < 32; i++) {
            if (!array.get(i).isJsonObject()) continue;
            JsonObject item = array.get(i).getAsJsonObject();
            String name = normalize(item.has("name") ? item.get("name").getAsString() : "");
            if (name.isEmpty() || points.containsKey(name)) continue;
            try {
                int x = item.get("x").getAsInt(), y = item.get("y").getAsInt(), z = item.get("z").getAsInt();
                String dimension = item.has("dimension") ? item.get("dimension").getAsString() : "unknown";
                points.put(name, new Waypoint(name, x, y, z, dimension));
            } catch (RuntimeException ignored) { }
        }
    }
}
