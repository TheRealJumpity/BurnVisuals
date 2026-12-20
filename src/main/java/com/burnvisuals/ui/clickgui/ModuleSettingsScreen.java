package com.burnvisuals.ui.clickgui;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.module.setting.Setting;
import com.burnvisuals.render.Render2D;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Focused module settings editor, including an assignable toggle key. */
public final class ModuleSettingsScreen extends Screen {
    private final Module module;
    private boolean listeningForKey;

    public ModuleSettingsScreen(Module module) {
        super(Component.literal(module.displayName()));
        this.module = module;
    }

    private int sharedBindingCount() {
        if (module.keyCode() <= 0) return 0;
        int count = 0;
        for (Module other : ModuleManager.get().all()) {
            if (other != module && other.keyCode() == module.keyCode()) count++;
        }
        return count;
    }

    private int panelHeight() {
        return Math.min(390, 154 + module.settings().size() * 48);
    }

    private String keyName(int key) {
        if (key == 0) return "NONE";
        String name = GLFW.glfwGetKeyName(key, 0);
        if (name != null) return name.toUpperCase(java.util.Locale.ROOT);
        return switch (key) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RIGHT SHIFT";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LEFT SHIFT";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LEFT CTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RIGHT CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LEFT ALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RIGHT ALT";
            default -> "KEY " + key;
        };
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = 420, h = panelHeight();
        int x = (width - w) / 2, y = (height - h) / 2;
        g.fill(0, 0, width, height, 0x99000000);
        Render2D.shadow(g, x, y, w, h, 12, 1.0f);
        Render2D.roundedRect(g, x, y, w, h, 12, 0xF012151D);
        g.drawString(font, module.displayName(), x + 20, y + 18, 0xFFF4F6FA, false);
        g.drawString(font, "ESC  BACK", x + w - 92, y + 19, 0xFF8994A6, false);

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

        int bindY = y + h - 48;
        Render2D.roundedRect(g, x + 14, bindY, w - 28, 34, 7, listeningForKey ? 0xFF293D4A : 0xFF202735);
        g.drawString(font, "TOGGLE KEY", x + 26, bindY + 12, 0xFFB8C0CD, false);
        String bindLabel = listeningForKey ? "PRESS A KEY..." : keyName(module.keyCode()) + "  (CLICK)";
        g.drawString(font, bindLabel, x + w - 190, bindY + 12,
                listeningForKey ? ThemeManager.get().accent1() : 0xFFE9EDF4, false);
        Render2D.roundedRect(g, x + w - 82, bindY + 5, 62, 24, 5, 0xFF303B4B);
        g.drawString(font, "DEFAULT", x + w - 74, bindY + 13, 0xFFE9EDF4, false);
        int shared = sharedBindingCount();
        String hint = shared == 0 ? "BACKSPACE clears the key" : "WARNING: ALSO BOUND TO " + shared + " OTHER MODULE(S)";
        g.drawString(font, hint, x + 20, y + h - 10, shared == 0 ? 0xFF778397 : 0xFFFFB86B, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int w = 420, h = panelHeight();
        int x = (width - w) / 2, y = (height - h) / 2;
        int bindY = y + h - 48;
        if (Render2D.hovered(event.x(), event.y(), x + w - 84, bindY + 3, 66, 28)) {
            module.setKeyCode(module.defaultKey());
            listeningForKey = false;
            ConfigManager.get().saveActive();
            return true;
        }
        if (Render2D.hovered(event.x(), event.y(), x + 14, bindY, w - 104, 34)) {
            listeningForKey = true;
            return true;
        }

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
    public boolean keyPressed(KeyEvent event) {
        if (listeningForKey) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                listeningForKey = false;
            } else if (event.key() == GLFW.GLFW_KEY_BACKSPACE) {
                module.setKeyCode(0);
                listeningForKey = false;
                ConfigManager.get().saveActive();
            } else if (event.key() != GLFW.GLFW_KEY_UNKNOWN) {
                module.setKeyCode(event.key());
                listeningForKey = false;
                ConfigManager.get().saveActive();
            }
            return true;
        }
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
