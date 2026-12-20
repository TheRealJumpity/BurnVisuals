package com.burnvisuals.ui.clickgui;

import java.util.ArrayList;
import java.util.List;

import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.render.Render2D;
import com.burnvisuals.ui.hudeditor.HudEditorScreen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Main BurnVisuals interface. All module state changes are local client settings. */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 650;
    private static final int PANEL_H = 410;
    private Category category = Category.HUD;
    private String search = "";
    private final List<Module> visible = new ArrayList<>();
    private int scroll;
    private int lastLanguageVersion = -1;

    public ClickGuiScreen() {
        super(Component.literal("BurnVisuals"));
    }

    @Override
    protected void init() {
        scroll = 0;
        refresh();
    }

    private void refresh() {
        visible.clear();
        String needle = search.toLowerCase(java.util.Locale.ROOT);
        for (Module module : ModuleManager.get().all()) {
            if (module.category() != category) continue;
            if (needle.isEmpty() || module.id().contains(needle)
                    || module.displayName().toLowerCase(java.util.Locale.ROOT).contains(needle)
                    || module.description().toLowerCase(java.util.Locale.ROOT).contains(needle)) {
                visible.add(module);
            }
        }
        lastLanguageVersion = LanguageManager.get().version();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2;
        g.fill(0, 0, width, height, 0x99000000);
        Render2D.shadow(g, x, y, PANEL_W, PANEL_H, 14, 1.0f);
        Render2D.roundedRect(g, x, y, PANEL_W, PANEL_H, 14, 0xF012151D);
        Render2D.roundedRect(g, x, y, 184, PANEL_H, 14, 0xFF171C27);
        Render2D.rect(g, x + 172, y + 12, 12, PANEL_H - 24, 0xFF171C27);
        Render2D.roundedRect(g, x + 18, y + 18, 34, 34, 10, ThemeManager.get().accent1());
        g.drawString(font, "B", x + 30, y + 27, 0xFF10131A, false);
        g.drawString(font, "BurnVisuals", x + 62, y + 21, 0xFFF4F6FA, false);
        g.drawString(font, "CLIENT SETTINGS", x + 62, y + 36, 0xFF8994A6, false);
        Render2D.roundedRect(g, x + 12, y + PANEL_H - 48, 158, 30, 8, 0xFF263243);
        g.drawString(font, "Edit HUD", x + 24, y + PANEL_H - 38, 0xFFBFEFE7, false);

        int navY = y + 78;
        for (Category item : Category.values()) {
            if (item == Category.THEME || item == Category.CONFIGS) continue;
            boolean selected = item == category;
            int rowY = navY + item.ordinal() * 38;
            if (selected) Render2D.roundedRect(g, x + 12, rowY, 158, 30, 8, 0xFF293345);
            g.drawString(font, LanguageManager.get().tr(item.translationKey()),
                    x + 24, rowY + 10, selected ? ThemeManager.get().accent1() : 0xFFB8C0CD, false);
        }

        int contentX = x + 204;
        g.drawString(font, LanguageManager.get().tr(category.translationKey()), contentX, y + 25, 0xFFF4F6FA, false);
        g.drawString(font, "Right Shift  •  ESC to close", x + PANEL_W - 190, y + 27, 0xFF778397, false);
        Render2D.roundedRect(g, contentX, y + 52, PANEL_W - 228, 30, 7, 0xFF202735);
        g.drawString(font, search.isEmpty() ? "Search modules..." : search, contentX + 10, y + 62, 0xFFAEB8C8, false);
        g.drawString(font, "EN | RU", x + PANEL_W - 70, y + 62, 0xFFB8C0CD, false);

        if (lastLanguageVersion != LanguageManager.get().version()) refresh();
        Render2D.pushClip(g, contentX, y + 94, PANEL_W - 226, PANEL_H - 112);
        if (visible.isEmpty()) {
            String empty = ModuleManager.get().all().isEmpty()
                    ? "Feature modules are being added."
                    : "No modules match this search.";
            g.drawString(font, empty, contentX + 4, y + 110, 0xFF7F8A9B, false);
        } else {
            int rowY = y + 98 - scroll;
            for (Module module : visible) {
                if (rowY > y + PANEL_H - 12 || rowY + 48 < y + 94) {
                    rowY += 56;
                    continue;
                }
                Render2D.roundedRect(g, contentX, rowY, PANEL_W - 226, 48, 8, 0xFF1C2330);
                g.drawString(font, module.displayName(), contentX + 12, rowY + 8, 0xFFE9EDF4, false);
                g.drawString(font, module.description(), contentX + 12, rowY + 25, 0xFF8995A7, false);
                if (!module.settings().isEmpty()) {
                    g.drawString(font, "SET", x + PANEL_W - 118, rowY + 18, 0xFF8995A7, false);
                }
                int sx = x + PANEL_W - 74;
                Render2D.roundedRect(g, sx, rowY + 13, 34, 20, 10,
                        module.enabled() ? ThemeManager.get().accent1() : 0xFF3A4352);
                Render2D.circle(g, module.enabled() ? sx + 24 : sx + 10, rowY + 23, 7, 0xFFF5F7FA);
                rowY += 56;
            }
        }
        Render2D.popClip(g);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2;
        if (button == 0) {
            if (Render2D.hovered(mouseX, mouseY, x + 12, y + PANEL_H - 48, 158, 30)) {
                minecraft.setScreen(new HudEditorScreen());
                return true;
            }
            int navY = y + 78;
            for (Category item : Category.values()) {
                if (item == Category.THEME || item == Category.CONFIGS) continue;
                int rowY = navY + item.ordinal() * 38;
                if (Render2D.hovered(mouseX, mouseY, x + 12, rowY, 158, 30)) {
                    category = item;
                    scroll = 0;
                    refresh();
                    return true;
                }
            }
            if (Render2D.hovered(mouseX, mouseY, x + PANEL_W - 82, y + 52, 68, 30)) {
                LanguageManager.get().toggle();
                refresh();
                return true;
            }
            int contentX = x + 204;
            if (Render2D.hovered(mouseX, mouseY, contentX, y + 52, PANEL_W - 228, 30)) {
                search = "";
                return true;
            }
            int rowY = y + 98 - scroll;
            for (Module module : visible) {
                if (Render2D.hovered(mouseX, mouseY, contentX, rowY, PANEL_W - 226, 48)) {
                    if (!module.settings().isEmpty() && mouseX >= x + PANEL_W - 132) {
                        minecraft.setScreen(new ModuleSettingsScreen(module));
                    } else {
                        module.toggle();
                    }
                    return true;
                }
                rowY += 56;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scroll = Math.max(0, Math.min(Math.max(0, visible.size() * 56 - (PANEL_H - 120)),
                scroll - (int) (deltaY * 28)));
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int codePoint = event.codepoint();
        if (event.isAllowedChatCharacter() && search.length() < 48) {
            search += new String(Character.toChars(codePoint));
            scroll = 0;
            refresh();
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            refresh();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
