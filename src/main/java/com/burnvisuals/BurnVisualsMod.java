package com.burnvisuals;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.event.EventBus;
import com.burnvisuals.core.event.events.TickEvent;
import com.burnvisuals.core.event.events.WorldLoadEvent;
import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.core.theme.ThemeManager;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/**
 * BurnVisuals client entry point. Later phases register their managers
 * (modules, ClickGUI, commands ...) from {@link #onInitializeClient()}.
 */
public final class BurnVisualsMod implements ClientModInitializer {
    public static final String MOD_ID = "burnvisuals";
    public static final String MOD_NAME = "BurnVisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initialising {} for Minecraft 1.21.11", MOD_NAME);

        // Localisation first: everything that renders text depends on it.
        LanguageManager languages = LanguageManager.get();
        languages.load();

        // Persistent state. Sections registered later (modules, HUD layout,
        // waypoints) automatically receive their saved data.
        ConfigManager configs = ConfigManager.get();
        configs.init();
        configs.registerSection(languages);
        configs.registerSection(ThemeManager.get());
        configs.loadActive();

        // Core event wiring.
        EventBus events = EventBus.get();
        ClientTickEvents.END_CLIENT_TICK.register(client -> events.post(TickEvent.INSTANCE));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                events.post(WorldLoadEvent.INSTANCE.set(true)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                events.post(WorldLoadEvent.INSTANCE.set(false)));

        // Persist the active config when the game closes.
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> configs.saveActive());
    }
}
