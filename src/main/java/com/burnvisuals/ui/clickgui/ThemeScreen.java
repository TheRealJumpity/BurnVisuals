package com.burnvisuals.ui.clickgui;

import com.burnvisuals.render.font.FontRenderer;
import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.theme.ColorMode;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.core.theme.ThemePreset;
import com.burnvisuals.render.Render2D;
import com.burnvisuals.module.Category;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Full visual studio for palette presets, accent animation and interface controls. */
public final class ThemeScreen extends Screen {
    private static final Category[] NAV = {
            Category.HUD, Category.VISUALS, Category.WORLD, Category.UTILITIES, Category.CONFIGS
    };

    public ThemeScreen() { super(Component.literal("BurnVisuals Theme Studio")); }

    private int panelWidth() { return Math.min(960, Math.max(320, width - 24)); }
    private int panelHeight() { return Math.min(640, Math.max(300, height - 24)); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int sidebarWidth() { return panelWidth() >= 740 ? 184 : 62; }
    private int mainX() { return left() + sidebarWidth() + 26; }
    private int mainW() { return panelWidth() - sidebarWidth() - 52; }

    private void button(GuiGraphics g, int x, int y, int w, int h, String label, boolean selected, int accent) {
        Render2D.roundedRect(g, x, y, w, h, 7, selected ? 0xFF40291F : 0xFF202832);
        Render2D.outline(g, x, y, w, h, 7, 1, selected ? accent : 0xFF35404C);
        g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2,
                selected ? 0xFFFFC09A : 0xFFDDE2E9);
    }

    private void sidebar(GuiGraphics g, int x, int y, int w, int h, int mouseX, int mouseY) {
        Render2D.roundedRect(g, x, y, w, h, 14, 0xFF11151B);
        Render2D.rect(g, x + w - 1, y + 16, 1, h - 32, 0xFF2A303A);
        Render2D.roundedGradientH(g, x + 18, y + 20, 38, 38, 10,
                ThemeManager.get().accent1(), ThemeManager.get().accent2());
        g.drawCenteredString(font, "B", x + 37, y + 33, 0xFF17191E);
        if (w > 130) {
            FontRenderer.draw(g, "BURNVISUALS", x + 66, y + 23, 0xFFF2F4F7, false);
            FontRenderer.draw(g, "VISUAL STUDIO", x + 66, y + 39, 0xFF737D8B, false);
        }
        Render2D.rect(g, x + 15, y + 72, w - 30, 1, 0xFF2B313A);
        FontRenderer.draw(g, "WORKSPACE", x + 19, y + 88, 0xFF737D8B, false);
        int gap = Math.min(w > 130 ? 49 : 43, Math.max(34, (h - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            int rowY = y + 108 + i * gap;
            boolean chosen = false;
            boolean hover = Render2D.hovered(mouseX, mouseY, x + 10, rowY, w - 20, 37);
            if (hover) Render2D.roundedRect(g, x + 10, rowY, w - 20, 37, 8, 0xFF202630);
            Render2D.roundedRect(g, x + 18, rowY + 8, 29, 21, 5, 0xFF252B34);
            String code = switch (NAV[i]) {
                case HUD -> "HUD"; case VISUALS -> "VIS"; case WORLD -> "MRK";
                case UTILITIES -> "UTL"; default -> "CFG";
            };
            g.drawCenteredString(font, code, x + 32, rowY + 14, 0xFF929BA8);
            if (w > 130) {
                String label = NAV[i] == Category.WORLD ? "Marks" :
                        NAV[i] == Category.CONFIGS ? "Configs" :
                                NAV[i].translationKey().replace("category.", "").toUpperCase(java.util.Locale.ROOT);
                FontRenderer.draw(g, label, x + 56, rowY + 14, 0xFFB7BEC8, false);
            }
        }
        int themeY = y + 108 + NAV.length * gap + 12;
        if (themeY + 37 < y + h - 20) {
            Render2D.roundedRect(g, x + 10, themeY, w - 20, 37, 8, 0xFF35251F);
            Render2D.roundedRect(g, x + 10, themeY + 8, 3, 21, 2, ThemeManager.get().accent1());
            Render2D.roundedRect(g, x + 18, themeY + 8, 29, 21, 5, 0xFF69402B);
            g.drawCenteredString(font, "THM", x + 32, themeY + 14, 0xFFFFC09A);
            if (w > 130) FontRenderer.draw(g, "Theme", x + 56, themeY + 14, 0xFFFFC09A, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int sw = sidebarWidth(), mx = mainX(), mw = mainW();
        ThemeManager theme = ThemeManager.get();
        int accent = theme.accent1();
        g.fill(0, 0, width, height, 0xD9000000);
        Render2D.shadow(g, x, y, w, h, 15, 1.0f);
        Render2D.roundedRect(g, x, y, w, h, 15, 0xF00D1015);
        Render2D.outline(g, x, y, w, h, 15, 1, 0xFF303640);
        sidebar(g, x, y, sw, h, mouseX, mouseY);
        Render2D.roundedGradientH(g, x + sw + 18, y + 2, w - sw - 36, 2, 1, accent, theme.accent2());

        FontRenderer.draw(g, "APPEARANCE", mx, y + 24, 0xFF737D8B, false);
        FontRenderer.draw(g, "Theme Studio", mx, y + 44, 0xFFF3F5F8, false);
        FontRenderer.draw(g, "Choose a palette and tune the client interface.", mx, y + 64, 0xFF858F9D, false);

        int gap = 12;
        int cardW = Math.max(100, (mw - gap * 2) / 3);
        int presetY = y + 96;
        ThemePreset[] presets = ThemePreset.values();
        for (int i = 0; i < presets.length; i++) {
            ThemePreset preset = presets[i];
            int col = i % 3, row = i / 3;
            int px = mx + col * (cardW + gap), py = presetY + row * 76;
            boolean selected = theme.preset() == preset;
            Render2D.roundedRect(g, px, py, cardW, 64, 8, selected ? 0xFF292F39 : 0xFF1B222B);
            Render2D.outline(g, px, py, cardW, 64, 8, 1, selected ? accent : 0xFF343D49);
            Render2D.roundedGradientH(g, px + 10, py + 10, Math.min(70, cardW - 20), 9, 4,
                    preset.accent1(), preset.accent2());
            String name = preset.name().replace('_', ' ');
            FontRenderer.draw(g, name, px + 10, py + 30, 0xFFE8ECF2, false);
            FontRenderer.draw(g, selected ? "ACTIVE PALETTE" : "APPLY PALETTE",
                    px + 10, py + 46, selected ? accent : 0xFF8994A6, false);
        }

        int controlY = presetY + 170;
        Render2D.roundedRect(g, mx, controlY, mw, h - (controlY - y) - 48, 10, 0xFF171D25);
        Render2D.outline(g, mx, controlY, mw, h - (controlY - y) - 48, 10, 1, 0xFF2D3641);
        FontRenderer.draw(g, "INTERFACE CONTROLS", mx + 16, controlY + 15, 0xFF7D8998, false);

        int colW = (mw - 48) / 2;
        FontRenderer.draw(g, "ACCENT ANIMATION", mx + 16, controlY + 44, 0xFF9AA5B3, false);
        button(g, mx + 16, controlY + 61, Math.min(220, colW), 34,
                theme.colorMode().name(), true, accent);
        FontRenderer.draw(g, "Cycles through the selected colour behaviour.", mx + 16,
                controlY + 103, 0xFF687484, false);

        int rx = mx + 32 + colW;
        FontRenderer.draw(g, "GUI SCALE", rx, controlY + 44, 0xFF9AA5B3, false);
        button(g, rx, controlY + 61, 38, 34, "-", false, accent);
        button(g, rx + 44, controlY + 61, 38, 34, "+", false, accent);
        FontRenderer.draw(g, String.format(java.util.Locale.ROOT, "%.0f%%", theme.guiScale() * 100),
                rx + 94, controlY + 73, 0xFFE8ECF2, false);

        FontRenderer.draw(g, "OPEN ANIMATION SPEED", mx + 16, controlY + 130, 0xFF9AA5B3, false);
        button(g, mx + 16, controlY + 147, 38, 30, "-", false, accent);
        button(g, mx + 60, controlY + 147, 38, 30, "+", false, accent);
        FontRenderer.draw(g, String.format(java.util.Locale.ROOT, "%.2fx", theme.guiAnimationSpeed()),
                mx + 112, controlY + 157, accent, false);

        FontRenderer.draw(g, "BURNVISUALS  /  THEME STUDIO", mx, y + h - 18, 0xFF697483, false);
        FontRenderer.draw(g, "ESC  BACK", x + w - 91, y + h - 18, 0xFF697483, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int sw = sidebarWidth();
        int gap = Math.min(sw > 130 ? 49 : 43, Math.max(34, (h - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            int rowY = y + 108 + i * gap;
            if (Render2D.hovered(event.x(), event.y(), x + 10, rowY, sw - 20, 37)) {
                minecraft.setScreen(new ClickGuiScreen(NAV[i]));
                return true;
            }
        }
        int mx = mainX(), mw = mainW(), presetY = y + 96;
        int cardW = Math.max(100, (mw - 24) / 3);
        for (int i = 0; i < ThemePreset.values().length; i++) {
            int px = mx + (i % 3) * (cardW + 12), py = presetY + (i / 3) * 76;
            if (Render2D.hovered(event.x(), event.y(), px, py, cardW, 64)) {
                ThemeManager.get().applyPreset(ThemePreset.values()[i]);
                ConfigManager.get().saveActive();
                return true;
            }
        }
        int controlY = presetY + 170, colW = (mw - 48) / 2, rx = mx + 32 + colW;
        ThemeManager theme = ThemeManager.get();
        if (Render2D.hovered(event.x(), event.y(), mx + 16, controlY + 61, Math.min(220, colW), 34)) {
            ColorMode[] modes = ColorMode.values();
            theme.setColorMode(modes[(theme.colorMode().ordinal() + 1) % modes.length]);
        } else if (Render2D.hovered(event.x(), event.y(), rx, controlY + 61, 38, 34)) {
            theme.setGuiScale(theme.guiScale() - 0.05f);
        } else if (Render2D.hovered(event.x(), event.y(), rx + 44, controlY + 61, 38, 34)) {
            theme.setGuiScale(theme.guiScale() + 0.05f);
        } else if (Render2D.hovered(event.x(), event.y(), mx + 16, controlY + 147, 38, 30)) {
            theme.setGuiAnimationSpeed(theme.guiAnimationSpeed() - 0.1f);
        } else if (Render2D.hovered(event.x(), event.y(), mx + 60, controlY + 147, 38, 30)) {
            theme.setGuiAnimationSpeed(theme.guiAnimationSpeed() + 0.1f);
        } else return super.mouseClicked(event, doubleClick);
        ConfigManager.get().saveActive();
        return true;
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) { minecraft.setScreen(new ClickGuiScreen()); return true; }
        return super.keyPressed(event);
    }
    @Override public void onClose() { minecraft.setScreen(new ClickGuiScreen()); }
    @Override public boolean isPauseScreen() { return false; }
}
