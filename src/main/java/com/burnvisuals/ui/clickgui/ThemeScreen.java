package com.burnvisuals.ui.clickgui;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.theme.ColorMode;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.core.theme.ThemePreset;
import com.burnvisuals.render.Render2D;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Dedicated visual studio for palettes, animation modes and HUD styling. */
public final class ThemeScreen extends Screen {
    public ThemeScreen() { super(Component.literal("BurnVisuals Theme Studio")); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = 520, h = 390, x = (width - w) / 2, y = (height - h) / 2;
        ThemeManager theme = ThemeManager.get();
        g.fill(0, 0, width, height, 0xB9000000);
        Render2D.shadow(g, x, y, w, h, 14, 0.9f);
        Render2D.roundedRect(g, x, y, w, h, 13, 0xF011151C);
        Render2D.roundedGradientH(g, x + 14, y + 2, w - 28, 2, 1, theme.accent1(), theme.accent2());
        g.drawString(font, "VISUAL STUDIO", x + 20, y + 18, 0xFFF3F5F8, false);
        g.drawString(font, "Palettes, animation and interface styling", x + 20, y + 36, 0xFF8F9AAA, false);
        g.drawString(font, "ESC  BACK", x + w - 83, y + 20, 0xFF8994A6, false);

        ThemePreset[] presets = ThemePreset.values();
        for (int i = 0; i < presets.length; i++) {
            ThemePreset preset = presets[i];
            int col = i % 3, row = i / 3;
            int px = x + 20 + col * 160, py = y + 70 + row * 72;
            boolean selected = theme.preset() == preset;
            Render2D.roundedRect(g, px, py, 150, 60, 8, selected ? 0xFF2A303A : 0xFF1C222B);
            Render2D.outline(g, px, py, 150, 60, 8, 1, selected ? theme.accent1() : 0xFF343D49);
            Render2D.roundedGradientH(g, px + 10, py + 9, 42, 8, 4, preset.accent1(), preset.accent2());
            g.drawString(font, preset.name().replace('_', ' '), px + 10, py + 27, 0xFFE8ECF2, false);
            g.drawString(font, selected ? "ACTIVE" : "APPLY", px + 10, py + 42,
                    selected ? theme.accent1() : 0xFF8994A6, false);
        }

        int controlsY = y + 230;
        Render2D.rect(g, x + 20, controlsY, w - 40, 1, 0xFF303844);
        g.drawString(font, "ACCENT ANIMATION", x + 22, controlsY + 14, 0xFF8994A6, false);
        Render2D.roundedRect(g, x + 22, controlsY + 33, 210, 34, 7, 0xFF202732);
        g.drawString(font, theme.colorMode().name(), x + 34, controlsY + 45, theme.accent1(), false);
        g.drawString(font, "CLICK TO CHANGE", x + 132, controlsY + 45, 0xFF8994A6, false);

        g.drawString(font, "HUD CORNERS", x + 255, controlsY + 14, 0xFF8994A6, false);
        Render2D.roundedRect(g, x + 255, controlsY + 33, 42, 34, 7, 0xFF202732);
        Render2D.roundedRect(g, x + 304, controlsY + 33, 42, 34, 7, 0xFF202732);
        g.drawString(font, "-", x + 272, controlsY + 45, 0xFFE8ECF2, false);
        g.drawString(font, "+", x + 320, controlsY + 45, 0xFFE8ECF2, false);
        g.drawString(font, String.format(java.util.Locale.ROOT, "%.0f px", theme.hudCornerRadius()),
                x + 355, controlsY + 45, 0xFFE8ECF2, false);

        g.drawString(font, "HUD SHADOW", x + 22, controlsY + 83, 0xFF8994A6, false);
        Render2D.roundedRect(g, x + 112, controlsY + 76, 54, 26, 6, theme.hudShadow() ? theme.accent1() : 0xFF303844);
        g.drawString(font, theme.hudShadow() ? "ON" : "OFF", x + 126, controlsY + 84, 0xFFFFFFFF, false);
        g.drawString(font, "GUI SCALE", x + 255, controlsY + 83, 0xFF8994A6, false);
        g.drawString(font, String.format(java.util.Locale.ROOT, "%.0f%%", theme.guiScale() * 100),
                x + 330, controlsY + 83, 0xFFE8ECF2, false);
        Render2D.roundedRect(g, x + 410, controlsY + 76, 32, 26, 6, 0xFF202732);
        Render2D.roundedRect(g, x + 450, controlsY + 76, 32, 26, 6, 0xFF202732);
        g.drawCenteredString(font, "-", x + 426, controlsY + 84, 0xFFE8ECF2);
        g.drawCenteredString(font, "+", x + 466, controlsY + 84, 0xFFE8ECF2);
        g.drawString(font, "BURNVISUALS  /  THEME STUDIO", x + 20, y + h - 19, 0xFF687484, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int w = 520, h = 390, x = (width - w) / 2, y = (height - h) / 2;
        ThemeManager theme = ThemeManager.get();
        for (int i = 0; i < ThemePreset.values().length; i++) {
            int px = x + 20 + (i % 3) * 160, py = y + 70 + (i / 3) * 72;
            if (Render2D.hovered(event.x(), event.y(), px, py, 150, 60)) {
                theme.applyPreset(ThemePreset.values()[i]);
                ConfigManager.get().saveActive();
                return true;
            }
        }
        int controlsY = y + 230;
        if (Render2D.hovered(event.x(), event.y(), x + 22, controlsY + 33, 210, 34)) {
            ColorMode[] modes = ColorMode.values();
            theme.setColorMode(modes[(theme.colorMode().ordinal() + 1) % modes.length]);
        } else if (Render2D.hovered(event.x(), event.y(), x + 255, controlsY + 33, 42, 34)) {
            theme.setHudCornerRadius(theme.hudCornerRadius() - 1);
        } else if (Render2D.hovered(event.x(), event.y(), x + 304, controlsY + 33, 42, 34)) {
            theme.setHudCornerRadius(theme.hudCornerRadius() + 1);
        } else if (Render2D.hovered(event.x(), event.y(), x + 112, controlsY + 76, 54, 26)) {
            theme.setHudShadow(!theme.hudShadow());
        } else if (Render2D.hovered(event.x(), event.y(), x + 410, controlsY + 76, 32, 26)) {
            theme.setGuiScale(theme.guiScale() - 0.05f);
        } else if (Render2D.hovered(event.x(), event.y(), x + 450, controlsY + 76, 32, 26)) {
            theme.setGuiScale(theme.guiScale() + 0.05f);
        }
        ConfigManager.get().saveActive();
        return true;
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) { minecraft.setScreen(new ClickGuiScreen()); return true; }
        if (event.key() == GLFW.GLFW_KEY_MINUS) { ThemeManager.get().setGuiScale(ThemeManager.get().guiScale() - 0.05f); ConfigManager.get().saveActive(); return true; }
        if (event.key() == GLFW.GLFW_KEY_EQUAL) { ThemeManager.get().setGuiScale(ThemeManager.get().guiScale() + 0.05f); ConfigManager.get().saveActive(); return true; }
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(new ClickGuiScreen()); }
    @Override public boolean isPauseScreen() { return false; }
}
