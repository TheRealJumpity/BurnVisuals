package com.burnvisuals.ui.clickgui;

import com.burnvisuals.render.font.FontRenderer;
import java.util.List;
import java.util.Locale;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.module.Category;
import com.burnvisuals.render.Render2D;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Full-workspace configuration browser, styled consistently with the main ClickGUI. */
public final class ConfigScreen extends Screen {
    private static final Category[] NAV = {
            Category.HUD, Category.VISUALS, Category.WORLD, Category.UTILITIES, Category.CONFIGS
    };
    private String input = "my-config";
    private String selected;
    private int scroll;

    public ConfigScreen() {
        super(Component.literal("BurnVisuals Configurations"));
        selected = ConfigManager.get().activeName();
    }

    private int panelWidth() { return Math.min(1040, Math.max(320, width - 24)); }
    private int panelHeight() { return Math.min(680, Math.max(300, height - 24)); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int sidebarWidth() { return panelWidth() >= 740 ? 184 : 62; }
    private int mainX() { return left() + sidebarWidth() + 26; }
    private int mainW() { return panelWidth() - sidebarWidth() - 52; }

    private List<String> configs() { return ConfigManager.get().list(); }

    private void drawButton(GuiGraphics g, int x, int y, int w, int h, String label, boolean active) {
        Render2D.roundedRect(g, x, y, w, h, 7, active ? 0xFF4A2B1D : 0xFF242B35);
        Render2D.outline(g, x, y, w, h, 7, 1, active ? 0xFFFF8A3D : 0xFF39434F);
        g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2,
                active ? 0xFFFFC09A : 0xFFDDE2E9);
    }

    private void drawSidebar(GuiGraphics g, int x, int y, int w, int h, int mouseX, int mouseY) {
        Render2D.roundedRect(g, x, y, w, h, 14, 0xFF11151B);
        Render2D.rect(g, x + w - 1, y + 16, 1, h - 32, 0xFF2A303A);
        Render2D.roundedGradientH(g, x + 18, y + 20, 38, 38, 10, 0xFFFF7A18, 0xFFFFA16D);
        g.drawCenteredString(font, "B", x + 37, y + 33, 0xFF17191E);
        if (w > 130) {
            FontRenderer.draw(g, "BURNVISUALS", x + 66, y + 23, 0xFFF2F4F7, false);
            FontRenderer.draw(g, "CONFIG MANAGER", x + 66, y + 39, 0xFF737D8B, false);
        }
        Render2D.rect(g, x + 15, y + 72, w - 30, 1, 0xFF2B313A);
        FontRenderer.draw(g, "WORKSPACE", x + 19, y + 88, 0xFF737D8B, false);
        int gap = Math.min(w > 130 ? 49 : 43, Math.max(34, (h - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            int rowY = y + 108 + i * gap;
            boolean selectedNav = NAV[i] == Category.CONFIGS;
            boolean hovered = Render2D.hovered(mouseX, mouseY, x + 10, rowY, w - 20, 37);
            if (selectedNav) {
                Render2D.roundedRect(g, x + 10, rowY, w - 20, 37, 8, 0xFF35251F);
                Render2D.roundedRect(g, x + 10, rowY + 8, 3, 21, 2, 0xFFFF7A18);
            } else if (hovered) Render2D.roundedRect(g, x + 10, rowY, w - 20, 37, 8, 0xFF202630);
            Render2D.roundedRect(g, x + 18, rowY + 8, 29, 21, 5,
                    selectedNav ? 0xFF69402B : 0xFF252B34);
            String code = switch (NAV[i]) {
                case HUD -> "HUD"; case VISUALS -> "VIS"; case WORLD -> "MRK";
                case UTILITIES -> "UTL"; default -> "CFG";
            };
            g.drawCenteredString(font, code, x + 32, rowY + 14,
                    selectedNav ? 0xFFFFC09A : 0xFF929BA8);
            if (w > 130) {
                String label = switch (NAV[i]) {
                    case WORLD -> "Marks";
                    case CONFIGS -> "Configs";
                    default -> NAV[i].translationKey().replace("category.", "").toUpperCase(Locale.ROOT);
                };
                FontRenderer.draw(g, label, x + 56, rowY + 14,
                        selectedNav ? 0xFFFFC09A : 0xFFB7BEC8, false);
            }
        }
        int footer = y + h - 66;
        if (h > 430) {
            Render2D.rect(g, x + 15, footer, w - 30, 1, 0xFF2B313A);
            FontRenderer.draw(g, "ACTIVE PROFILE", x + 19, footer + 10, 0xFF737D8B, false);
            FontRenderer.draw(g, ConfigManager.get().activeName(), x + 19, footer + 28,
                    0xFF80D8A2, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int sw = sidebarWidth(), mx = mainX(), mw = mainW();
        g.fill(0, 0, width, height, 0xD9000000);
        Render2D.shadow(g, x, y, w, h, 15, 1.0f);
        Render2D.roundedRect(g, x, y, w, h, 15, 0xF00D1015);
        Render2D.outline(g, x, y, w, h, 15, 1, 0xFF303640);
        drawSidebar(g, x, y, sw, h, mouseX, mouseY);
        Render2D.roundedGradientH(g, x + sw + 18, y + 2, w - sw - 36, 2, 1, 0xFFFF7A18, 0xFFFFA16D);

        FontRenderer.draw(g, "PROFILE LIBRARY", mx, y + 24, 0xFF737D8B, false);
        FontRenderer.draw(g, "Configurations", mx, y + 44, 0xFFF3F5F8, false);
        FontRenderer.draw(g, "Save, switch and organize your client setup.", mx, y + 64, 0xFF858F9D, false);

        int formY = y + 91;
        boolean compact = mw < 500;
        int detailsW = compact ? 0 : Math.max(190, Math.min(250, mw / 3));
        int listW = compact ? mw : mw - detailsW - 14;
        int inputW = compact ? Math.max(70, listW - 132) : listW;
        Render2D.roundedRect(g, mx, formY, inputW, 40, 8, 0xFF1B222B);
        Render2D.outline(g, mx, formY, inputW, 40, 8, 1, 0xFF35404C);
        FontRenderer.draw(g, input.isEmpty() ? "Enter profile name..." : fit(input, inputW - 24),
                mx + 13, formY + 16, input.isEmpty() ? 0xFF737D8B : 0xFFE8ECF2, false);
        if (compact) {
            drawButton(g, mx + inputW + 5, formY, 58, 40, "SAVE", true);
            drawButton(g, mx + inputW + 68, formY, 59, 40, "NEW", false);
        } else {
            drawButton(g, mx + listW + 8, formY, 64, 40, "SAVE", true);
            drawButton(g, mx + listW + 78, formY, Math.max(72, detailsW - 78), 40, "CREATE", false);
        }

        int sectionY = y + 150;
        FontRenderer.draw(g, "SAVED CONFIGURATIONS", mx, sectionY, 0xFF7D8998, false);
        List<String> names = configs();
        int listTop = sectionY + 23;
        int rowH = 55;
        int listBottom = compact ? y + h - 88 : y + h - 42;
        int visibleRows = Math.max(1, Math.min(7, (listBottom - listTop) / rowH));
        Render2D.pushClip(g, mx, listTop, listW, listBottom - listTop);
        for (int i = scroll; i < names.size() && i < scroll + visibleRows; i++) {
            String name = names.get(i);
            int rowY = listTop + (i - scroll) * rowH;
            boolean active = name.equals(ConfigManager.get().activeName());
            boolean chosen = name.equals(selected);
            Render2D.roundedRect(g, mx, rowY, listW, 47, 8,
                    chosen ? 0xFF30251F : 0xFF1B222B);
            Render2D.outline(g, mx, rowY, listW, 47, 8, 1,
                    chosen ? 0xFF8B4A27 : 0xFF2C3540);
            if (active) Render2D.roundedRect(g, mx + 1, rowY + 8, 3, 31, 2, 0xFFFF7A18);
            FontRenderer.draw(g, name, mx + 14, rowY + 10, 0xFFE8ECF2, false);
            FontRenderer.draw(g, active ? "CURRENTLY ACTIVE" : "LOCAL PROFILE",
                    mx + 14, rowY + 28, active ? 0xFF80D8A2 : 0xFF778392, false);
            Render2D.roundedRect(g, mx + listW - 75, rowY + 12, 60, 23, 6,
                    active ? 0xFF244333 : 0xFF29323D);
            g.drawCenteredString(font, active ? "ACTIVE" : "SELECT", mx + listW - 45,
                    rowY + 20, active ? 0xFF80D8A2 : 0xFFB9C2CE);
        }
        Render2D.popClip(g);

        if (compact) {
            int actionY = y + h - 73;
            int compactGap = 5;
            int buttonW = Math.max(40, (mw - compactGap * 3) / 4);
            drawButton(g, mx, actionY, buttonW, 32, "LOAD", true);
            drawButton(g, mx + buttonW + compactGap, actionY, buttonW, 32, "SAVE", false);
            drawButton(g, mx + (buttonW + compactGap) * 2, actionY, buttonW, 32, "DEL", false);
            drawButton(g, mx + (buttonW + compactGap) * 3, actionY, buttonW, 32, "FOLDER", false);
        } else {
            int dx = mx + listW + 14;
            int dy = sectionY;
            Render2D.roundedRect(g, dx, dy, detailsW, h - (dy - y) - 43, 10, 0xFF171D25);
            Render2D.outline(g, dx, dy, detailsW, h - (dy - y) - 43, 10, 1, 0xFF2D3641);
            FontRenderer.draw(g, "SELECTED PROFILE", dx + 14, dy + 16, 0xFF7D8998, false);
            String shown = selected == null ? "No profile selected" : selected;
            FontRenderer.draw(g, fit(shown, detailsW - 28), dx + 14, dy + 39, 0xFFF0F2F6, false);
            boolean isActive = selected != null && selected.equals(ConfigManager.get().activeName());
            Render2D.roundedRect(g, dx + 14, dy + 59, detailsW - 28, 29, 7,
                    isActive ? 0xFF244333 : 0xFF252D37);
            g.drawCenteredString(font, isActive ? "ACTIVE PROFILE" : "SAVED LOCALLY",
                    dx + detailsW / 2, dy + 69, isActive ? 0xFF80D8A2 : 0xFFB9C2CE);
    
            int actionY = dy + 112;
            drawButton(g, dx + 14, actionY, detailsW - 28, 34, "LOAD PROFILE", true);
            drawButton(g, dx + 14, actionY + 43, detailsW - 28, 34, "SAVE TO PROFILE", false);
            drawButton(g, dx + 14, actionY + 86, detailsW - 28, 34, "DELETE PROFILE", false);
            drawButton(g, dx + 14, actionY + 129, detailsW - 28, 34, "OPEN CONFIG FOLDER", false);
            FontRenderer.draw(g, "Profiles are stored locally in .minecraft/burnvisuals/configs",
                    dx + 14, dy + h - (dy - y) - 59, 0xFF687484, false);
        }

        Render2D.rect(g, mx, y + h - 27, mw, 1, 0xFF2A303A);
        FontRenderer.draw(g, "BURNVISUALS  /  CONFIGS", mx, y + h - 17, 0xFF697483, false);
        FontRenderer.draw(g, "ESC  BACK", x + w - 91, y + h - 17, 0xFF697483, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private String fit(String value, int maxWidth) {
        String result = value;
        while (!result.isEmpty() && FontRenderer.width(result) > maxWidth) result = result.substring(0, result.length() - 1);
        return result;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int x = left(), y = top(), w = panelWidth(), sw = sidebarWidth();
        int gap = Math.min(sw > 130 ? 49 : 43, Math.max(34, (panelHeight() - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            int rowY = y + 108 + i * gap;
            if (Render2D.hovered(event.x(), event.y(), x + 10, rowY, sw - 20, 37)) {
                if (NAV[i] == Category.CONFIGS) return true;
                minecraft.setScreen(new ClickGuiScreen(NAV[i]));
                return true;
            }
        }

        int mx = mainX(), mw = mainW(), formY = y + 91;
        boolean compact = mw < 500;
        int detailsW = compact ? 0 : Math.max(190, Math.min(250, mw / 3));
        int listW = compact ? mw : mw - detailsW - 14;
        int inputW = compact ? Math.max(70, listW - 132) : listW;
        if (Render2D.hovered(event.x(), event.y(), mx, formY, inputW, 40)) return true;
        if (compact && Render2D.hovered(event.x(), event.y(), mx + inputW + 5, formY, 58, 40)) {
            String name = input.trim().isEmpty() ? ConfigManager.DEFAULT_NAME : input.trim();
            if (ConfigManager.get().save(name)) selected = name;
            return true;
        }
        if (compact && Render2D.hovered(event.x(), event.y(), mx + inputW + 68, formY, 59, 40)) {
            if (!input.trim().isEmpty() && ConfigManager.get().create(input.trim())) selected = input.trim();
            return true;
        }
        if (!compact && Render2D.hovered(event.x(), event.y(), mx + listW + 8, formY, 64, 40)) {
            String name = input.trim().isEmpty() ? ConfigManager.DEFAULT_NAME : input.trim();
            if (ConfigManager.get().save(name)) selected = name;
            return true;
        }
        if (!compact && Render2D.hovered(event.x(), event.y(), mx + listW + 78, formY, Math.max(72, detailsW - 78), 40)) {
            if (!input.trim().isEmpty() && ConfigManager.get().create(input.trim())) selected = input.trim();
            return true;
        }

        int sectionY = y + 150, listTop = sectionY + 23, rowH = 55;
        List<String> names = configs();
        int listBottom = compact ? y + panelHeight() - 88 : y + panelHeight() - 42;
        int visibleRows = Math.max(1, Math.min(7, (listBottom - listTop) / rowH));
        for (int i = scroll; i < names.size() && i < scroll + visibleRows; i++) {
            int rowY = listTop + (i - scroll) * rowH;
            if (Render2D.hovered(event.x(), event.y(), mx, rowY, listW, 47)) {
                selected = names.get(i);
                input = selected;
                return true;
            }
        }

        if (compact) {
            int actionY = y + panelHeight() - 73;
            int compactGap = 5;
            int buttonW = Math.max(40, (mw - compactGap * 3) / 4);
            if (selected != null && Render2D.hovered(event.x(), event.y(), mx, actionY, buttonW, 32)) {
                ConfigManager.get().load(selected); return true;
            }
            if (selected != null && Render2D.hovered(event.x(), event.y(), mx + buttonW + compactGap, actionY, buttonW, 32)) {
                ConfigManager.get().save(selected); return true;
            }
            if (selected != null && !selected.equals(ConfigManager.DEFAULT_NAME)
                    && Render2D.hovered(event.x(), event.y(), mx + (buttonW + compactGap) * 2, actionY, buttonW, 32)) {
                ConfigManager.get().delete(selected); selected = ConfigManager.get().activeName(); return true;
            }
            if (Render2D.hovered(event.x(), event.y(), mx + (buttonW + compactGap) * 3, actionY, buttonW, 32)) {
                ConfigManager.get().openFolder(); return true;
            }
        } else {
            int dx = mx + listW + 14, dy = sectionY;
            if (selected != null && Render2D.hovered(event.x(), event.y(), dx + 14, dy + 112, detailsW - 28, 34)) {
                ConfigManager.get().load(selected);
                return true;
            }
            if (selected != null && Render2D.hovered(event.x(), event.y(), dx + 14, dy + 155, detailsW - 28, 34)) {
                ConfigManager.get().save(selected);
                return true;
            }
            if (selected != null && !selected.equals(ConfigManager.DEFAULT_NAME)
                    && Render2D.hovered(event.x(), event.y(), dx + 14, dy + 198, detailsW - 28, 34)) {
                ConfigManager.get().delete(selected);
                selected = ConfigManager.get().activeName();
                return true;
            }
            if (Render2D.hovered(event.x(), event.y(), dx + 14, dy + 241, detailsW - 28, 34)) {
                ConfigManager.get().openFolder();
                return true;
            }
    
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scroll = Math.max(0, Math.min(Math.max(0, configs().size() - 1), scroll - (int) Math.signum(deltaY)));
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
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !input.isEmpty()) {
            input = input.substring(0, input.length() - 1);
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ENTER && !input.trim().isEmpty()) {
            if (ConfigManager.get().create(input.trim())) selected = input.trim();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(new ClickGuiScreen()); }
    @Override public boolean isPauseScreen() { return false; }
}
