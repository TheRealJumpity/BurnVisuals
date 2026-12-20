package com.burnvisuals.ui.clickgui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.burnvisuals.core.config.ConfigManager;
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

/**
 * BurnVisuals ClickGUI. A compact, charcoal-and-ember interface with a
 * category rail, searchable module grid and inline module controls.
 */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL_BASE_W = 700;
    private static final int PANEL_BASE_H = 420;
    private static final int SIDEBAR_W = 142;
    private static final int CARD_H = 58;
    private static final int CARD_GAP = 10;

    private Category category = Category.HUD;
    private String search = "";
    private final List<Module> visible = new ArrayList<>();
    private int scroll;
    private boolean searchFocused;
    private int lastLanguageVersion = -1;
    private final long openedAt = System.nanoTime();
    private final java.util.Map<String, Float> switchAnimations = new java.util.HashMap<>();

    public ClickGuiScreen() {
        super(Component.literal("BurnVisuals"));
    }

    private int panelWidth() { return Math.min(PANEL_BASE_W, Math.max(320, width - 24)); }
    private int panelHeight() { return Math.min(PANEL_BASE_H, Math.max(280, height - 24)); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int contentX() { return left() + SIDEBAR_W + 22; }
    private int contentW() { return panelWidth() - SIDEBAR_W - 42; }
    private int contentTop() { return top() + 112; }
    private int contentBottom() { return top() + panelHeight() - 18; }
    private int contentHeight() { return contentBottom() - contentTop(); }
    private int columns() { return contentW() >= 440 ? 2 : 1; }
    private int cardW() { return (contentW() - (columns() - 1) * CARD_GAP) / columns(); }

    @Override
    protected void init() {
        scroll = 0;
        refresh();
    }

    private void refresh() {
        visible.clear();
        String needle = search.toLowerCase(Locale.ROOT).trim();
        for (Module module : ModuleManager.get().all()) {
            if (module.category() != category) continue;
            if (needle.isEmpty() || module.id().contains(needle)
                    || module.displayName().toLowerCase(Locale.ROOT).contains(needle)
                    || module.description().toLowerCase(Locale.ROOT).contains(needle)) {
                visible.add(module);
            }
        }
        lastLanguageVersion = LanguageManager.get().version();
        clampScroll();
    }

    private int contentRows() {
        return (visible.size() + columns() - 1) / columns();
    }

    private int maxScroll() {
        int total = contentRows() * (CARD_H + CARD_GAP) - CARD_GAP;
        return Math.max(0, total - contentHeight());
    }

    private void clampScroll() {
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    private String fitted(String value, int maxWidth) {
        if (font.width(value) <= maxWidth) return value;
        String result = value;
        while (!result.isEmpty() && font.width(result + "...") > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result.isEmpty() ? "" : result + "...";
    }

    private void drawSwitch(GuiGraphics g, int x, int y, float progress) {
        int track = com.burnvisuals.core.theme.ColorUtils.lerp(0xFF343943, ThemeManager.get().accent1(), progress);
        Render2D.roundedRect(g, x, y, 34, 19, 10, track);
        Render2D.circle(g, x + 10 + 14 * progress, y + 9.5f, 6, 0xFFF5F5F5);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = left(), y = top();
        float intro = Math.min(1.0f, (System.nanoTime() - openedAt) / 260_000_000.0f);
        float eased = 1.0f - (float) Math.pow(1.0f - intro, 3.0);
        int accent = ThemeManager.get().accent1();
        g.fill(0, 0, width, height, 0xB8000000);
        Render2D.pushTranslate(g, 0, Math.round((1.0f - eased) * 12.0f));

        Render2D.shadow(g, x, y, panelWidth(), panelHeight(), 13, 1.0f);
        Render2D.roundedRect(g, x, y, panelWidth(), panelHeight(), 13, 0xF00F1116);
        Render2D.roundedRect(g, x, y, SIDEBAR_W, panelHeight(), 13, 0xFF14171D);
        Render2D.rect(g, x + SIDEBAR_W - 12, y + 12, 12, panelHeight() - 24, 0xFF14171D);
        Render2D.rect(g, x + SIDEBAR_W, y + 18, 1, panelHeight() - 36, 0xFF282C34);

        // Animated top accent and brand block
        float pulse = 0.72f + 0.28f * (float) Math.sin(System.nanoTime() / 420_000_000.0);
        Render2D.roundedGradientH(g, x + 14, y + 2, panelWidth() - 28, 2, 1,
                com.burnvisuals.core.theme.ColorUtils.mulAlpha(accent, pulse),
                com.burnvisuals.core.theme.ColorUtils.mulAlpha(0xFFFFA36C, pulse));
        Render2D.roundedRect(g, x + 17, y + 18, 32, 32, 9, accent);
        g.drawString(font, "B", x + 28, y + 29, 0xFF17191E, false);
        g.drawString(font, "BurnVisuals", x + 58, y + 21, 0xFFF4F5F7, false);
        g.drawString(font, "CLIENT", x + 58, y + 36, 0xFF858B96, false);

        // Category rail
        g.drawString(font, "WORKSPACE", x + 18, y + 72, 0xFF6F7783, false);
        int navY = y + 91;
        for (Category item : Category.values()) {
            if (item == Category.THEME || item == Category.CONFIGS) continue;
            int rowY = navY + visibleCategoryIndex(item) * 39;
            boolean selected = item == category;
            if (selected) {
                Render2D.roundedRect(g, x + 11, rowY, SIDEBAR_W - 22, 31, 7, 0xFF3A281F);
                Render2D.roundedRect(g, x + 11, rowY + 7, 3, 17, 2, accent);
            }
            String label = LanguageManager.get().tr(item.translationKey());
            g.drawString(font, label, x + 25, rowY + 11,
                    selected ? 0xFFFFB27D : 0xFFB6BBC4, false);
        }

        // Bottom action
        int editY = y + panelHeight() - 54;
        Render2D.roundedRect(g, x + 12, editY, SIDEBAR_W - 24, 35, 7, 0xFF252A33);
        g.drawString(font, "HUD EDITOR", x + 25, editY + 13, 0xFFD9DDE4, false);
        g.drawString(font, "Drag HUD elements", x + 18, editY - 17, 0xFF747C88, false);

        // Main header and search
        int cx = contentX();
        g.drawString(font, LanguageManager.get().tr(category.translationKey()), cx, y + 21, 0xFFF4F5F7, false);
        g.drawString(font, visible.size() + " MODULES", cx, y + 39, 0xFF7F8793, false);

        int searchX = cx, searchY = y + 62, searchW = contentW() - 76;
        Render2D.roundedRect(g, searchX, searchY, searchW, 30, 7,
                searchFocused ? 0xFF292D36 : 0xFF20242C);
        Render2D.outline(g, searchX, searchY, searchW, 30, 7, 1,
                searchFocused ? accent : 0xFF303640);
        g.drawString(font, search.isEmpty() ? "Search modules..." : fitted(search, searchW - 22),
                searchX + 11, searchY + 11, search.isEmpty() ? 0xFF747D89 : 0xFFE5E8ED, false);

        int langX = x + panelWidth() - 83;
        Render2D.roundedRect(g, langX, searchY, 66, 30, 7, 0xFF20242C);
        g.drawString(font, LanguageManager.get().current().name(), langX + 13, searchY + 11,
                0xFFE0E3E8, false);

        if (lastLanguageVersion != LanguageManager.get().version()) refresh();

        // Module grid
        Render2D.pushClip(g, cx, contentTop(), contentW(), contentHeight());
        if (visible.isEmpty()) {
            g.drawString(font, search.isEmpty() ? "No modules in this category yet."
                    : "No modules match this search.", cx + 4, contentTop() + 12, 0xFF7D8591, false);
        } else {
            int cardWidth = cardW();
            for (int i = 0; i < visible.size(); i++) {
                Module module = visible.get(i);
                int col = i % columns();
                int row = i / columns();
                int cardX = cx + col * (cardWidth + CARD_GAP);
                int cardY = contentTop() + row * (CARD_H + CARD_GAP) - scroll;
                if (cardY + CARD_H < contentTop() || cardY > contentBottom()) continue;

                boolean hovered = Render2D.hovered(mouseX, mouseY, cardX, cardY, cardWidth, CARD_H);
                Render2D.roundedRect(g, cardX, cardY, cardWidth, CARD_H, 8,
                        hovered ? 0xFF20252E : 0xFF1B1F26);
                Render2D.outline(g, cardX, cardY, cardWidth, CARD_H, 8, 1,
                        hovered ? 0xFF414854 : 0xFF292E37);

                if (module.enabled()) {
                    Render2D.roundedRect(g, cardX + 10, cardY + 11, 3, 36, 2, accent);
                }
                int textX = cardX + 20;
                g.drawString(font, fitted(module.displayName(), cardWidth - 92),
                        textX, cardY + 12, 0xFFF0F2F5, false);
                g.drawString(font, fitted(module.description(), cardWidth - 34),
                        textX, cardY + 31, 0xFF858D99, false);

                int switchX = cardX + cardWidth - 47;
                float target = module.enabled() ? 1.0f : 0.0f;
                float progress = switchAnimations.getOrDefault(module.id(), target);
                progress += (target - progress) * 0.24f;
                if (Math.abs(target - progress) < 0.01f) progress = target;
                switchAnimations.put(module.id(), progress);
                drawSwitch(g, switchX, cardY + 10, progress);
                if (!module.settings().isEmpty()) {
                    g.drawString(font, "SET", switchX + 5, cardY + 39, 0xFF929AA6, false);
                }
            }
        }
        Render2D.popClip(g);

        g.drawString(font, "RIGHT SHIFT  /  ESC", x + panelWidth() - 142, y + panelHeight() - 17,
                0xFF68717D, false);
        Render2D.popTransform(g);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int visibleCategoryIndex(Category target) {
        int index = 0;
        for (Category item : Category.values()) {
            if (item == Category.THEME || item == Category.CONFIGS) continue;
            if (item == target) return index;
            index++;
        }
        return index;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        int x = left(), y = top();
        int editY = y + panelHeight() - 54;

        if (Render2D.hovered(mx, my, x + 12, editY, SIDEBAR_W - 24, 35)) {
            minecraft.setScreen(new HudEditorScreen());
            return true;
        }

        int navY = y + 91;
        for (Category item : Category.values()) {
            if (item == Category.THEME || item == Category.CONFIGS) continue;
            int rowY = navY + visibleCategoryIndex(item) * 39;
            if (Render2D.hovered(mx, my, x + 11, rowY, SIDEBAR_W - 22, 31)) {
                category = item;
                scroll = 0;
                searchFocused = false;
                refresh();
                return true;
            }
        }

        int cx = contentX(), searchY = y + 62;
        int searchW = contentW() - 76;
        if (Render2D.hovered(mx, my, cx, searchY, searchW, 30)) {
            searchFocused = true;
            return true;
        }
        if (Render2D.hovered(mx, my, x + panelWidth() - 83, searchY, 66, 30)) {
            LanguageManager.get().toggle();
            refresh();
            return true;
        }

        searchFocused = false;
        int cardWidth = cardW();
        for (int i = 0; i < visible.size(); i++) {
            Module module = visible.get(i);
            int col = i % columns();
            int row = i / columns();
            int cardX = cx + col * (cardWidth + CARD_GAP);
            int cardY = contentTop() + row * (CARD_H + CARD_GAP) - scroll;
            if (Render2D.hovered(mx, my, cardX, cardY, cardWidth, CARD_H)) {
                if (!module.settings().isEmpty() && mx >= cardX + cardWidth - 60) {
                    minecraft.setScreen(new ModuleSettingsScreen(module));
                } else {
                    module.toggle();
                    ConfigManager.get().saveActive();
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (mouseX >= contentX() && mouseX <= contentX() + contentW()
                && mouseY >= contentTop() && mouseY <= contentBottom()) {
            scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (deltaY * 32)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int codePoint = event.codepoint();
        if (searchFocused && event.isAllowedChatCharacter() && search.length() < 48) {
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
            if (searchFocused) {
                searchFocused = false;
                return true;
            }
            onClose();
            return true;
        }
        if (searchFocused && keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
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
