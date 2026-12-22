package com.burnvisuals.ui.clickgui;

import com.burnvisuals.render.font.FontRenderer;
import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.core.theme.ColorUtils;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.module.setting.Setting;
import com.burnvisuals.render.Render2D;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Responsive module inspector with editable values, live enable state and keybind capture. */
public final class ModuleSettingsScreen extends Screen {
    private final Module module;
    private boolean listeningForKey;
    private int scroll;

    public ModuleSettingsScreen(Module module) {
        super(Component.literal(module.displayName()));
        this.module = module;
    }

    private int panelWidth() { return Math.min(720, Math.max(320, width - 24)); }
    private int panelHeight() { return Math.min(600, Math.max(300, height - 24)); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int listTop() { return top() + 112; }
    private int bindTop() { return top() + panelHeight() - 78; }
    private int listBottom() { return bindTop() - 14; }
    private int maxScroll() {
        return Math.max(0, module.settings().size() * 54 - Math.max(1, listBottom() - listTop()));
    }

    private int sharedBindingCount() {
        if (module.keyCode() <= 0) return 0;
        int count = 0;
        for (Module other : ModuleManager.get().all())
            if (other != module && other.keyCode() == module.keyCode()) count++;
        return count;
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

    private String fit(String value, int maxWidth) {
        String result = value;
        while (!result.isEmpty() && FontRenderer.width(result) > maxWidth)
            result = result.substring(0, result.length() - 1);
        return result;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int accent = ThemeManager.get().accent1();
        g.fill(0, 0, width, height, 0xD9000000);
        Render2D.shadow(g, x, y, w, h, 15, 1.0f);
        Render2D.roundedRect(g, x, y, w, h, 14, 0xF00F1319);
        Render2D.outline(g, x, y, w, h, 14, 1, 0xFF303844);
        Render2D.roundedGradientH(g, x + 16, y + 2, w - 32, 2, 1, accent, 0xFFFFA16D);

        FontRenderer.draw(g, "MODULE INSPECTOR", x + 22, y + 18, 0xFF7C8795, false);
        FontRenderer.draw(g, fit(module.displayName(), w - 230), x + 22, y + 39, 0xFFF2F4F7, false);
        FontRenderer.draw(g, fit(module.description(), w - 230), x + 22, y + 58, 0xFF8C97A5, false);

        int statusX = x + w - 132;
        Render2D.roundedRect(g, statusX, y + 31, 108, 29, 7,
                module.enabled() ? ColorUtils.mulAlpha(accent, 0.22f) : 0xFF252C35);
        Render2D.circle(g, statusX + 12, y + 45, 3, module.enabled() ? 0xFF78D69A : 0xFF778291);
        FontRenderer.draw(g, module.enabled() ? "ENABLED" : "DISABLED", statusX + 22, y + 41,
                module.enabled() ? 0xFFFFC09A : 0xFFB5BEC9, false);

        Render2D.rect(g, x + 18, y + 83, w - 36, 1, 0xFF2A323D);
        FontRenderer.draw(g, "SETTINGS", x + 22, y + 96, 0xFF7D8998, false);
        Render2D.pushClip(g, x + 14, listTop(), w - 28, Math.max(1, listBottom() - listTop()));
        int rowY = listTop() - scroll;
        int index = 0;
        for (Setting<?> setting : module.settings()) {
            if (rowY + 46 >= listTop() && rowY <= listBottom()) {
                Render2D.roundedRect(g, x + 18, rowY, w - 36, 46, 8, 0xFF1B222B);
                FontRenderer.draw(g, fit(LanguageManager.get().tr(setting.translationKey()), w - 210),
                        x + 30, rowY + 9, 0xFFE6EAF0, false);
                FontRenderer.draw(g, setting.id().toUpperCase(java.util.Locale.ROOT).replace('_', ' '),
                        x + 30, rowY + 26, 0xFF687484, false);

                int controlX = x + w - 194;
                int controlW = 162;
                if (setting instanceof Setting.NumberValue number) {
                    String value = number.get() == Math.rint(number.get())
                            ? Long.toString(Math.round(number.get()))
                            : String.format(java.util.Locale.ROOT, "%.2f", number.get());
                    FontRenderer.draw(g, value, controlX, rowY + 9, accent, false);
                    int barX = controlX, barY = rowY + 29, barW = 110;
                    Render2D.roundedRect(g, barX, barY, barW, 5, 3, 0xFF343D49);
                    float progress = (float) ((number.get() - number.min()) / (number.max() - number.min()));
                    Render2D.roundedRect(g, barX, barY, Math.max(2, barW * progress), 5, 3, accent);
                    Render2D.roundedRect(g, controlX + 120, rowY + 10, 22, 25, 5, 0xFF303A46);
                    Render2D.roundedRect(g, controlX + 146, rowY + 10, 22, 25, 5, 0xFF303A46);
                    g.drawCenteredString(font, "-", controlX + 131, rowY + 18, 0xFFE8ECF2);
                    g.drawCenteredString(font, "+", controlX + 157, rowY + 18, 0xFFE8ECF2);
                } else if (setting instanceof Setting.BooleanValue bool) {
                    Render2D.roundedRect(g, controlX + 105, rowY + 10, 58, 26, 7,
                            bool.get() ? ColorUtils.mulAlpha(accent, 0.75f) : 0xFF343D49);
                    g.drawCenteredString(font, bool.get() ? "ON" : "OFF", controlX + 134,
                            rowY + 19, bool.get() ? 0xFF11151B : 0xFFE8ECF2);
                } else if (setting instanceof Setting.ModeValue mode) {
                    Render2D.roundedRect(g, controlX + 60, rowY + 9, 104, 28, 6, 0xFF303A46);
                    g.drawCenteredString(font, fit(mode.get(), 90), controlX + 112, rowY + 19, accent);
                } else if (setting instanceof Setting.TextValue text) {
                    FontRenderer.draw(g, fit(text.get(), 158), controlX, rowY + 18, accent, false);
                } else if (setting instanceof Setting.ColorValue color) {
                    Render2D.roundedRect(g, controlX + 130, rowY + 10, 32, 26, 6, color.get());
                    Render2D.outline(g, controlX + 130, rowY + 10, 32, 26, 6, 1, 0xFFCBD2DB);
                }
            }
            rowY += 54;
            index++;
        }
        if (module.settings().isEmpty()) {
            FontRenderer.draw(g, "This module has no extra settings.", x + 30, listTop() + 18, 0xFF8994A2, false);
        }
        Render2D.popClip(g);

        int by = bindTop();
        Render2D.rect(g, x + 18, by - 8, w - 36, 1, 0xFF2A323D);
        FontRenderer.draw(g, "KEYBIND", x + 22, by + 3, 0xFF7D8998, false);
        int bindX = x + 22, bindW = w - 44;
        Render2D.roundedRect(g, bindX, by + 21, bindW, 34, 7,
                listeningForKey ? 0xFF293D4A : 0xFF202832);
        FontRenderer.draw(g, "TOGGLE KEY", bindX + 12, by + 33, 0xFFB8C0CD, false);
        String bindLabel = listeningForKey ? "PRESS A KEY..." : keyName(module.keyCode());
        FontRenderer.draw(g, bindLabel, x + w - 208, by + 33,
                listeningForKey ? accent : 0xFFE9EDF4, false);
        Render2D.roundedRect(g, x + w - 91, by + 25, 56, 26, 5, 0xFF303B48);
        g.drawCenteredString(font, "RESET", x + w - 63, by + 34, 0xFFE8ECF2);
        int shared = sharedBindingCount();
        FontRenderer.draw(g, shared == 0 ? "BACKSPACE CLEARS THE BIND"
                : "SHARED WITH " + shared + " OTHER MODULE(S)", x + 23, y + h - 13,
                shared == 0 ? 0xFF697687 : 0xFFFFB86B, false);
        FontRenderer.draw(g, "ESC  BACK", x + w - 88, y + h - 13, 0xFF697687, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int x = left(), y = top(), w = panelWidth();
        int by = bindTop();
        if (Render2D.hovered(event.x(), event.y(), x + w - 91, by + 25, 56, 26)) {
            module.setKeyCode(module.defaultKey());
            listeningForKey = false;
            ConfigManager.get().saveActive();
            return true;
        }
        if (Render2D.hovered(event.x(), event.y(), x + 22, by + 21, w - 125, 34)) {
            listeningForKey = true;
            return true;
        }

        int rowY = listTop() - scroll;
        for (Setting<?> setting : module.settings()) {
            if (event.y() >= rowY && event.y() <= rowY + 46) {
                int controlX = x + w - 194;
                if (setting instanceof Setting.NumberValue number) {
                    if (event.x() >= controlX + 120 && event.x() <= controlX + 142)
                        number.set(number.get() - number.step());
                    else if (event.x() >= controlX + 146 && event.x() <= controlX + 168)
                        number.set(number.get() + number.step());
                    else if (event.x() >= controlX && event.x() <= controlX + 110) {
                        double progress = Math.max(0, Math.min(1, (event.x() - controlX) / 110.0));
                        number.set(number.min() + (number.max() - number.min()) * progress);
                    }
                } else if (setting instanceof Setting.BooleanValue bool) {
                    bool.set(!bool.get());
                } else if (setting instanceof Setting.ModeValue mode) {
                    String[] modes = mode.modes();
                    int next = 0;
                    for (int i = 0; i < modes.length; i++) if (modes[i].equals(mode.get())) next = (i + 1) % modes.length;
                    mode.set(modes[next]);
                } else if (setting instanceof Setting.ColorValue color) {
                    color.set(color.get() == ThemeManager.get().accent1() ? 0xFFFFFFFF : ThemeManager.get().accent1());
                }
                ConfigManager.get().saveActive();
                return true;
            }
            rowY += 54;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (deltaY * 38)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (listeningForKey) {
            if (key == GLFW.GLFW_KEY_ESCAPE) { listeningForKey = false; return true; }
            module.setKeyCode(key == GLFW.GLFW_KEY_BACKSPACE ? 0 : key);
            listeningForKey = false;
            ConfigManager.get().saveActive();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) { minecraft.setScreen(new ClickGuiScreen()); return true; }
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(new ClickGuiScreen()); }
    @Override public boolean isPauseScreen() { return false; }
}
