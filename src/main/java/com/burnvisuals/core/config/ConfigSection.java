package com.burnvisuals.core.config;

import com.google.gson.JsonObject;

/**
 * A self-contained piece of persistent state (language, theme, modules, HUD
 * layout, waypoints ...). Sections register themselves with
 * {@link ConfigManager} and are written to / read from a config file under
 * their {@link #sectionId()}.
 */
public interface ConfigSection {
    /** Stable JSON key, e.g. {@code "theme"} or {@code "modules"}. */
    String sectionId();

    /** Serialises the current state. */
    JsonObject save();

    /** Restores state. Missing keys must fall back to the current/default value. */
    void load(JsonObject json);
}
