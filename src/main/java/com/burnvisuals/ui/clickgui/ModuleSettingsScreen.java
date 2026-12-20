package com.burnvisuals.ui.clickgui;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;
import com.burnvisuals.render.Render2D;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Small focused editor for a module's live settings. */
public final class ModuleSettingsScreen extends Screen {
    private final Module module;

    public ModuleSettingsScreen(Module module) {
        super(Component.literal(module.displayName()));
        this.module = module;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = 420, h = Math.min(330, 112 + module.settings().size() * 48);
        int x = (width - w) / 2, y = (height - h) / 2;
        g.fill(0, 0, width, height, 0x99000000);
        Render2D.shadow(g, x, y, w, h, 12, 1.0f);
        Render2D.roundedRect(g, x, y, w, h, 12, 0xF012151D);
        g.drawString(font, module.displayName(), x + 20, y + 18, 0xFFF4F6FA, false);
        g.drawString(font, "ESC  BACK", x + w - 92, y + 19, 0xFF8994A6, false);
        if (module.settings().isEmpty()) {
            g.drawString(font, "This module has no editable settings.", x + 20, y + 62, 0xFF8994A6, false);
        }
        int rowY = y + 52;
        for (Setting<?> setting : module.settings()) {
            Render2D.roundedRect(g, x + 14, rowY, w - 28, 40, 7, 0xFF1C2330);
            g.drawString(font, LanguageManager.get().tr(setting.translationKey()), x + 26, rowY + 14, 0xFFE9EDF4, false);
            if (setting instanceof Setting.NumberValue number) {
                String value = String.format(java.util.Locale.ROOT, "%.2f", number.get());
                g.drawString(font, value, x + w - 112, rowY + 14, ThemeManager.get().accent1(), false);
                Render2D.roundedRect(g, x + w - 74, rowY + 8, 26, 24, 5, 0xFF303B4B);
                Render2D.roundedRect(g, x + w - 42, rowY + 8, 26, 24, 5, 0xFF303B4B);
                g.drawString(font, "-", x + w - 65, rowY + 14, 0xFFFFFFFF, false);
                g.drawString(font, "+", x + w - 34, rowY + 14, 0xFFFFFFFF, false);
            } else if (setting instanceof Setting.BooleanValue bool) {
                String value = bool.get() ? "ON" : "OFF";
                g.drawString(font, value, x + w - 58, rowY + 14, bool.get() ? ThemeManager.get().accent1() : 0xFF8994A6, false);
            } else if (setting instanceof Setting.ModeValue mode) {
                g.drawString(font, mode.get(), x + w - 120, rowY + 14, ThemeManager.get().accent1(), false);
            } else if (setting instanceof Setting.TextValue text) {
                g.drawString(font, text.get(), x + w - 150, rowY + 14, ThemeManager.get().accent1(), false);
            } else if (setting instanceof Setting.ColorValue color) {
                g.drawString(font, String.format("#%08X", color.get()), x + w - 112, rowY + 14, ThemeManager.get().accent1(), false);
            }
            rowY += 48;
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int w = 420, h = Math.min(330, 112 + module.settings().size() * 48);
        int x = (width - w) / 2, y = (height - h) / 2;
        int rowY = y + 52;
        for (Setting<?> setting : module.settings()) {
            if (event.y() >= rowY && event.y() <= rowY + 40) {
                if (setting instanceof Setting.NumberValue number) {
                    if (event.x() >= x + w - 76 && event.x() <= x + w - 48) number.set(number.get() - number.step());
                    else if (event.x() >= x + w - 44 && event.x() <= x + w - 14) number.set(number.get() + number.step());
                } else if (setting instanceof Setting.BooleanValue bool) {
                    bool.set(!bool.get());
                } else if (setting instanceof Setting.ModeValue mode) {
                    String[] modes = mode.modes();
                    int next = 0;
                    for (int i = 0; i < modes.length; i++) if (modes[i].equals(mode.get())) next = (i + 1) % modes.length;
                    mode.set(modes[next]);
                }
                ConfigManager.get().saveActive();
                return true;
            }
            rowY += 48;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(new ClickGuiScreen());
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ConfigManager.get().saveActive();
        minecraft.setScreen(new ClickGuiScreen());
    }

    @Override public boolean isPauseScreen() { return false; }
}
