package com.burnvisuals.test;

import java.util.function.Supplier;

import com.burnvisuals.core.lang.Language;
import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.ui.clickgui.AnubisWorkspaceScreen;
import com.burnvisuals.ui.clickgui.ClickGuiScreen;
import com.burnvisuals.ui.clickgui.ThemeScreen;
import com.burnvisuals.ui.hudeditor.HudEditorScreen;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.Screen;

/** Launches the real client on a software GPU and screenshots the HUD and every main screen. */
public class BurnClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(mc -> {
            org.lwjgl.glfw.GLFW.glfwSetWindowSize(mc.getWindow().handle(), 1280, 720);
            mc.options.guiScale().set(2);
        });
        context.waitTicks(10);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            context.waitTicks(40);
            context.takeScreenshot("01_hud");

            show(context, AnubisWorkspaceScreen::new, "02_workspace");
            show(context, ClickGuiScreen::new, "03_clickgui");
            show(context, HudEditorScreen::new, "04_hud_editor");
            show(context, ThemeScreen::new, "05_theme");

            context.runOnClient(mc -> LanguageManager.get().setLanguage(Language.RU));
            show(context, AnubisWorkspaceScreen::new, "06_workspace_ru");
            context.takeScreenshot("07_hud_ru");
            context.runOnClient(mc -> LanguageManager.get().setLanguage(Language.EN));
        }
    }

    private static void show(ClientGameTestContext context, Supplier<Screen> screen, String name) {
        context.runOnClient(mc -> mc.setScreen(screen.get()));
        context.waitTicks(20);
        context.takeScreenshot(name);
        context.runOnClient(mc -> mc.setScreen(null));
        context.waitTick();
    }
}
