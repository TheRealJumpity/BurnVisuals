package com.burnvisuals;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.config.HudLayoutManager;
import com.burnvisuals.core.config.WaypointManager;
import com.burnvisuals.core.event.EventBus;
import com.burnvisuals.core.event.events.TickEvent;
import com.burnvisuals.core.event.events.WorldLoadEvent;
import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.module.hud.HudModuleRegistry;
import com.burnvisuals.ui.clickgui.AnubisWorkspaceScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.lwjgl.glfw.GLFW;
import java.util.HashMap;
import java.util.Map;

/** BurnVisuals client entry point. */
public final class BurnVisualsMod implements ClientModInitializer {
    public static final String MOD_ID = "burnvisuals";
    public static final String MOD_NAME = "BurnVisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);
    private static boolean rightShiftWasDown;
    private static final Map<String, Boolean> moduleKeyStates = new HashMap<>();

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initialising {} for Minecraft 1.21.11", MOD_NAME);

        LanguageManager languages = LanguageManager.get();
        languages.load();

        ConfigManager configs = ConfigManager.get();
        configs.init();
        configs.registerSection(languages);
        configs.registerSection(ThemeManager.get());
        configs.registerSection(ModuleManager.get());
        configs.registerSection(HudLayoutManager.get());
        configs.registerSection(WaypointManager.get());
        HudModuleRegistry.initialize();
        configs.loadActive();

        EventBus events = EventBus.get();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            events.post(TickEvent.INSTANCE);
            ModuleManager.get().tick();

            for (var module : ModuleManager.get().all()) {
                int key = module.keyCode();
                if (key <= 0) continue;
                boolean down = GLFW.glfwGetKey(client.getWindow().handle(), key) == GLFW.GLFW_PRESS;
                boolean wasDown = moduleKeyStates.getOrDefault(module.id(), false);
                if (module instanceof com.burnvisuals.module.visuals.ZoomModule) {
                    // Zoom is hold-to-use: pressing C zooms in and releasing C restores FOV.
                    boolean shouldZoom = down && client.screen == null;
                    if (module.enabled() != shouldZoom) module.setEnabled(shouldZoom);
                } else if (down && !wasDown && client.screen == null) {
                    module.toggle();
                }
                moduleKeyStates.put(module.id(), down);
            }

            boolean rightShiftDown = GLFW.glfwGetKey(client.getWindow().handle(),
                    GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (rightShiftDown && !rightShiftWasDown && client.screen == null) {
                client.setScreen(new AnubisWorkspaceScreen());
            }
            rightShiftWasDown = rightShiftDown;
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                events.post(WorldLoadEvent.INSTANCE.set(true)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                events.post(WorldLoadEvent.INSTANCE.set(false)));

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> configs.saveActive());
    }
}
