package com.burnvisuals.ui.clickgui;

import java.util.List;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.render.Render2D;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Local profile manager for creating, saving, loading and deleting configs. */
public final class ConfigScreen extends Screen {
    private String input = "my-config";
    private String selected;
    private int scroll;

    public ConfigScreen() { super(Component.literal("BurnVisuals Configs")); }

    private List<String> configs() { return ConfigManager.get().list(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = 520, h = 390, x = (width - w) / 2, y = (height - h) / 2;
        g.fill(0, 0, width, height, 0xB9000000);
        Render2D.shadow(g, x, y, w, h, 14, 0.9f);
        Render2D.roundedRect(g, x, y, w, h, 13, 0xF011151C);
        Render2D.roundedGradientH(g, x + 14, y + 2, w - 28, 2, 1, 0xFFFF7A18, 0xFFDC143C);
        g.drawString(font, "CONFIGURATION MANAGER", x + 20, y + 18, 0xFFF3F5F8, false);
        g.drawString(font, "Save and switch complete local profiles", x + 20, y + 36, 0xFF8F9AAA, false);
        g.drawString(font, "ESC  BACK", x + w - 83, y + 20, 0xFF8994A6, false);

        Render2D.roundedRect(g, x + 20, y + 66, 300, 34, 7, 0xFF202732);
        Render2D.outline(g, x + 20, y + 66, 300, 34, 7, 1, 0xFF3A4553);
        g.drawString(font, input.isEmpty() ? "Config name..." : input, x + 32, y + 78, 0xFFE8ECF2, false);
        drawButton(g, x + 332, y + 66, 78, 34, "SAVE");
        drawButton(g, x + 418, y + 66, 82, 34, "CREATE");

        g.drawString(font, "SAVED PROFILES", x + 22, y + 116, 0xFF8994A6, false);
        g.drawString(font, "ACTIVE: " + ConfigManager.get().activeName(), x + 250, y + 116, 0xFF72D69A, false);
        List<String> names = configs();
        int listY = y + 136;
        for (int i = scroll; i < names.size() && i < scroll + 5; i++) {
            String name = names.get(i);
            int rowY = listY + (i - scroll) * 37;
            boolean active = name.equals(ConfigManager.get().activeName());
            boolean chosen = name.equals(selected);
            Render2D.roundedRect(g, x + 20, rowY, 480, 31, 6,
                    chosen ? 0xFF303A48 : 0xFF1B222B);
            if (chosen) Render2D.roundedRect(g, x + 20, rowY + 6, 2, 19, 1, 0xFFFF8A3D);
            g.drawString(font, name, x + 32, rowY + 11, 0xFFE8ECF2, false);
            g.drawString(font, active ? "ACTIVE" : "PROFILE", x + 430, rowY + 11,
                    active ? 0xFF72D69A : 0xFF8994A6, false);
        }
        drawButton(g, x + 20, y + 335, 100, 32, "LOAD");
        drawButton(g, x + 130, y + 335, 100, 32, "DELETE");
        drawButton(g, x + 380, y + 335, 120, 32, "OPEN FOLDER");
        g.drawString(font, "Profiles are stored locally in .minecraft/burnvisuals/configs",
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
        if (Render2D.hovered(event.x(), event.y(), x + 332, y + 66, 78, 34)) {
            String name = input.trim().isEmpty() ? ConfigManager.DEFAULT_NAME : input.trim();
            ConfigManager.get().save(name);
            selected = ConfigManager.get().activeName();
            return true;
        }
        if (Render2D.hovered(event.x(), event.y(), x + 418, y + 66, 82, 34)) {
            if (!input.trim().isEmpty() && ConfigManager.get().create(input.trim())) selected = input.trim();
            return true;
        }
        List<String> names = configs();
        int listY = y + 136;
        for (int i = scroll; i < names.size() && i < scroll + 5; i++) {
            int rowY = listY + (i - scroll) * 37;
            if (Render2D.hovered(event.x(), event.y(), x + 20, rowY, 480, 31)) {
                selected = names.get(i);
                input = selected;
                return true;
            }
        }
        if (Render2D.hovered(event.x(), event.y(), x + 20, y + 335, 100, 32) && selected != null) {
            ConfigManager.get().load(selected);
            return true;
        }
        if (Render2D.hovered(event.x(), event.y(), x + 130, y + 335, 100, 32) && selected != null
                && !selected.equals(ConfigManager.DEFAULT_NAME)) {
            ConfigManager.get().delete(selected);
            selected = null;
            return true;
        }
        if (Render2D.hovered(event.x(), event.y(), x + 380, y + 335, 120, 32)) {
            ConfigManager.get().openFolder();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scroll = Math.max(0, Math.min(Math.max(0, configs().size() - 5), scroll - (int) Math.signum(deltaY)));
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
        if (event.key() == GLFW.GLFW_KEY_ENTER && !input.trim().isEmpty()) {
            if (ConfigManager.get().create(input.trim())) selected = input.trim();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(new ClickGuiScreen()); }
    @Override public boolean isPauseScreen() { return false; }
}
