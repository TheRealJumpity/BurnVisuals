package com.burnvisuals.ui.clickgui;

import java.util.List;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.config.WaypointManager;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.render.Render2D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Local waypoint editor with persistent named coordinates and no world modification. */
public final class WaypointsScreen extends Screen {
    private String input = "Waypoint";
    private String selected;
    private int scroll;

    public WaypointsScreen() { super(Component.literal("BurnVisuals Waypoints")); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = 520, h = 390, x = (width - w) / 2, y = (height - h) / 2;
        g.fill(0, 0, width, height, 0xB9000000);
        Render2D.shadow(g, x, y, w, h, 14, 0.9f);
        Render2D.roundedRect(g, x, y, w, h, 13, 0xF011151C);
        Render2D.roundedGradientH(g, x + 14, y + 2, w - 28, 2, 1, 0xFFFF7A18, 0xFFDC143C);
        g.drawString(font, "WAYPOINTS", x + 20, y + 18, 0xFFF3F5F8, false);
        g.drawString(font, "Save locations and see their distance while exploring", x + 20, y + 36, 0xFF8F9AAA, false);
        g.drawString(font, "ESC  BACK", x + w - 83, y + 20, 0xFF8994A6, false);

        Render2D.roundedRect(g, x + 20, y + 66, 300, 34, 7, 0xFF202732);
        Render2D.outline(g, x + 20, y + 66, 300, 34, 7, 1, 0xFF3A4553);
        g.drawString(font, input, x + 32, y + 78, 0xFFE8ECF2, false);
        drawButton(g, x + 332, y + 66, 168, 34, "SAVE CURRENT POSITION");

        g.drawString(font, "SAVED LOCATIONS  (" + WaypointManager.get().all().size() + "/32)",
                x + 22, y + 116, 0xFF8994A6, false);
        List<WaypointManager.Waypoint> points = WaypointManager.get().all();
        int rowY = y + 136;
        for (int i = scroll; i < points.size() && i < scroll + 5; i++) {
            var point = points.get(i);
            int py = rowY + (i - scroll) * 37;
            boolean chosen = point.name().equals(selected);
            Render2D.roundedRect(g, x + 20, py, 480, 31, 6, chosen ? 0xFF303A48 : 0xFF1B222B);
            if (chosen) Render2D.roundedRect(g, x + 20, py + 6, 2, 19, 1, 0xFFFF8A3D);
            g.drawString(font, point.name(), x + 32, py + 5, 0xFFE8ECF2, false);
            String coords = point.x() + "  " + point.y() + "  " + point.z() + "   /   " + point.dimension();
            g.drawString(font, coords, x + 32, py + 17, 0xFF8994A6, false);
        }
        drawButton(g, x + 20, y + 335, 100, 32, "DELETE");
        drawButton(g, x + 130, y + 335, 150, 32,
                ModuleManager.get().get("waypoints").enabled() ? "HUD: ON" : "HUD: OFF");
        g.drawString(font, "Coordinates are saved locally and are visible only to you.",
                x + 20, y + h - 18, 0xFF687484, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawButton(GuiGraphics g, int x, int y, int w, int h, String label) {
        Render2D.roundedRect(g, x, y, w, h, 6, 0xFF29323E);
        Render2D.outline(g, x, y, w, h, 6, 1, 0xFF3A4553);
        g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, 0xFFE8ECF2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int w = 520, h = 390, x = (width - w) / 2, y = (height - h) / 2;
        if (Render2D.hovered(event.x(), event.y(), x + 332, y + 66, 168, 34)) {
            var player = Minecraft.getInstance().player;
            var level = Minecraft.getInstance().level;
            if (player != null && level != null && WaypointManager.get().add(input,
                    player.getBlockX(), player.getBlockY(), player.getBlockZ(), level.dimension().toString())) {
                ConfigManager.get().saveActive();
                input = "Waypoint " + (WaypointManager.get().all().size() + 1);
            }
            return true;
        }
        List<WaypointManager.Waypoint> points = WaypointManager.get().all();
        for (int i = scroll; i < points.size() && i < scroll + 5; i++) {
            int py = y + 136 + (i - scroll) * 37;
            if (Render2D.hovered(event.x(), event.y(), x + 20, py, 480, 31)) {
                selected = points.get(i).name();
                input = selected;
                return true;
            }
        }
        if (Render2D.hovered(event.x(), event.y(), x + 20, y + 335, 100, 32) && selected != null) {
            WaypointManager.get().remove(selected);
            ConfigManager.get().saveActive();
            selected = null;
            return true;
        }
        if (Render2D.hovered(event.x(), event.y(), x + 130, y + 335, 150, 32)) {
            if (ModuleManager.get().get("waypoints") != null) ModuleManager.get().get("waypoints").toggle();
            ConfigManager.get().saveActive();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scroll = Math.max(0, Math.min(Math.max(0, WaypointManager.get().all().size() - 5),
                scroll - (int) Math.signum(deltaY)));
        return true;
    }

    @Override public boolean charTyped(CharacterEvent event) {
        if (event.isAllowedChatCharacter() && input.length() < 24) {
            input += new String(Character.toChars(event.codepoint()));
            return true;
        }
        return super.charTyped(event);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) { minecraft.setScreen(new ClickGuiScreen()); return true; }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !input.isEmpty()) { input = input.substring(0, input.length() - 1); return true; }
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(new ClickGuiScreen()); }
    @Override public boolean isPauseScreen() { return false; }
}
