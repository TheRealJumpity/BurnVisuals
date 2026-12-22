package com.burnvisuals.ui.clickgui;

import com.burnvisuals.render.font.FontRenderer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.lang.LanguageManager;
import com.burnvisuals.core.theme.ColorUtils;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.render.Render2D;
import com.burnvisuals.ui.hudeditor.HudEditorScreen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * BurnVisuals client workspace. The layout is a responsive two-column module
 * dashboard with a persistent navigation rail, live status header and
 * dedicated settings surfaces.
 */
public final class ClickGuiScreen extends Screen {
    private static final int CARD_H = 76;
    private static final int CARD_GAP = 10;
    private static final Category[] NAV = {
            Category.HUD, Category.VISUALS, Category.WORLD,
            Category.UTILITIES, Category.CONFIGS
    };

    private Category category = Category.HUD;
    private String search = "";
    private final List<Module> visible = new ArrayList<>();
    private final Map<String, Float> switchAnimations = new HashMap<>();
    private int scroll;
    private boolean searchFocused;
    private int lastLanguageVersion = -1;
    private final long openedAt = System.nanoTime();

    public ClickGuiScreen() { this(Category.HUD); }

    public ClickGuiScreen(Category initialCategory) {
        super(Component.literal("BurnVisuals"));
        this.category = initialCategory == Category.THEME || initialCategory == Category.CONFIGS
                ? Category.HUD : initialCategory;
    }

    private int panelWidth() { return Math.min(1080, Math.max(320, width - 24)); }
    private int panelHeight() { return Math.min(700, Math.max(300, height - 24)); }
    private int sidebarWidth() { return panelWidth() >= 760 ? 184 : panelWidth() >= 500 ? 112 : 62; }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int contentX() { return left() + sidebarWidth() + 26; }
    private int contentW() { return Math.max(1, panelWidth() - sidebarWidth() - 52); }
    private int contentTop() { return top() + (panelHeight() < 390 ? 164 : 184); }
    private int contentBottom() { return top() + panelHeight() - 43; }
    private int contentHeight() { return Math.max(1, contentBottom() - contentTop()); }
    private int columns() { return contentW() >= 620 ? 2 : 1; }
    private int cardW() { return Math.max(1, (contentW() - (columns() - 1) * CARD_GAP) / columns()); }
    private int rows() { return (visible.size() + columns() - 1) / columns(); }
    private int maxScroll() { return Math.max(0, rows() * (CARD_H + CARD_GAP) - CARD_GAP - contentHeight()); }
    private void clampScroll() { scroll = Math.max(0, Math.min(scroll, maxScroll())); }

    @Override protected void init() { scroll = 0; refresh(); }

    private void refresh() {
        visible.clear();
        String needle = search.toLowerCase(Locale.ROOT).trim();
        for (Module module : ModuleManager.get().all()) {
            if (module.category() != category) continue;
            if (needle.isEmpty() || module.id().contains(needle)
                    || module.displayName().toLowerCase(Locale.ROOT).contains(needle)
                    || module.description().toLowerCase(Locale.ROOT).contains(needle)) visible.add(module);
        }
        lastLanguageVersion = LanguageManager.get().version();
        clampScroll();
    }

    private String fitted(String value, int maxWidth) {
        if (maxWidth <= 0) return "";
        if (FontRenderer.width(value) <= maxWidth) return value;
        String result = value;
        while (!result.isEmpty() && FontRenderer.width(result + "...") > maxWidth)
            result = result.substring(0, result.length() - 1);
        return result.isEmpty() ? "" : result + "...";
    }

    private String code(Category value) {
        return switch (value) {
            case HUD -> "HUD";
            case VISUALS -> "VIS";
            case WORLD -> "WRL";
            case UTILITIES -> "UTL";
            case THEME -> "THM";
            case CONFIGS -> "CFG";
        };
    }

    private float entrance() {
        float duration = 300.0f / ThemeManager.get().guiAnimationSpeed();
        float t = Math.min(1.0f, (System.nanoTime() - openedAt) / (duration * 1_000_000.0f));
        return 1.0f - (float) Math.pow(1.0f - t, 3.0);
    }

    private void drawSwitch(GuiGraphics g, int x, int y, float progress, int accent) {
        int track = ColorUtils.lerp(0xFF303640, accent, progress);
        Render2D.roundedRect(g, x, y, 34, 19, 10, track);
        Render2D.circle(g, x + 10 + 14 * progress, y + 9.5f, 6, 0xFFF7F8FA);
    }

    private void drawNav(GuiGraphics g, int x, int y, int sw, int ph, int accent, int mouseX, int mouseY) {
        Render2D.roundedRect(g, x, y, sw, ph, 15, 0xFF11151B);
        Render2D.rect(g, x + sw - 1, y + 16, 1, ph - 32, 0xFF2A303A);
        Render2D.roundedGradientH(g, x + 18, y + 20, 38, 38, 10, accent, 0xFFFFA16D);
        g.drawCenteredString(font, "B", x + 37, y + 33, 0xFF17191E);
        if (sw > 130) {
            FontRenderer.draw(g, "BURNVISUALS", x + 66, y + 23, 0xFFF2F4F7, false);
            FontRenderer.draw(g, "CLIENT FRAMEWORK", x + 66, y + 39, 0xFF737D8B, false);
        }
        Render2D.rect(g, x + 15, y + 72, sw - 30, 1, 0xFF2B313A);
        FontRenderer.draw(g, "LIBRARY", x + 19, y + 88, 0xFF737D8B, false);

        int gap = Math.min(sw > 130 ? 49 : 43, Math.max(34, (ph - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            Category item = NAV[i];
            int rowY = y + 108 + i * gap;
            boolean selected = category == item;
            boolean hovered = Render2D.hovered(mouseX, mouseY, x + 10, rowY, sw - 20, 37);
            if (selected) {
                Render2D.roundedRect(g, x + 10, rowY, sw - 20, 37, 8, 0xFF35251F);
                Render2D.roundedRect(g, x + 10, rowY + 8, 3, 21, 2, accent);
                Render2D.glow(g, x + 10, rowY, sw - 20, 37, 8, accent, 0.22f, 3);
            } else if (hovered) {
                Render2D.roundedRect(g, x + 10, rowY, sw - 20, 37, 8, 0xFF202630);
            }
            Render2D.roundedRect(g, x + 18, rowY + 8, 29, 21, 5,
                    selected ? ColorUtils.mulAlpha(accent, 0.22f) : 0xFF252B34);
            g.drawCenteredString(font, code(item), x + 32, rowY + 14,
                    selected ? 0xFFFFC09A : 0xFF929BA8);
            if (sw > 130) {
                FontRenderer.draw(g, LanguageManager.get().tr(item.translationKey()),
                        x + 56, rowY + 14, selected ? 0xFFFFC09A : 0xFFB7BEC8, false);
                int count = item == Category.THEME || item == Category.CONFIGS
                        ? 0 : ModuleManager.get().byCategory(item).size();
                if (count > 0) FontRenderer.draw(g, Integer.toString(count),
                        x + sw - 29 - FontRenderer.width(Integer.toString(count)), rowY + 14, 0xFF687382, false);
            }
        }

        int footerY = y + ph - 91;
        if (ph >= 430) {
            Render2D.rect(g, x + 15, footerY, sw - 30, 1, 0xFF2B313A);
            FontRenderer.draw(g, "QUICK TOOLS", x + 19, footerY + 9, 0xFF737D8B, false);
            drawRailButton(g, x + 12, footerY + 26, sw - 24, 27, "HUD EDITOR", "LAY", accent);
            drawRailButton(g, x + 12, footerY + 58, sw - 24, 27, "WAYPOINTS", "WPT", accent);
        }
    }

    private void drawRailButton(GuiGraphics g, int x, int y, int w, int h, String label, String icon, int accent) {
        Render2D.roundedRect(g, x, y, w, h, 6, 0xFF202630);
        Render2D.roundedRect(g, x + 6, y + 5, 27, h - 10, 4, 0xFF38271F);
        g.drawCenteredString(font, icon, x + 19, y + 10, 0xFFFFB68A);
        if (w > 115) FontRenderer.draw(g, label, x + 40, y + 10, 0xFFDDE2E9, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (lastLanguageVersion != LanguageManager.get().version()) refresh();
        int x = left(), y = top(), pw = panelWidth(), ph = panelHeight();
        int sw = sidebarWidth(), cx = contentX(), cw = contentW();
        int accent = ThemeManager.get().accent1();
        float t = entrance();
        float pulse = 0.78f + 0.22f * (float) Math.sin(System.nanoTime() / 420_000_000.0);

        g.fill(0, 0, width, height, 0xD9000000);
        Render2D.pushTranslate(g, 0, Math.round((1.0f - t) * 12));
        Render2D.shadow(g, x, y, pw, ph, 16, 1.0f);
        Render2D.roundedRect(g, x, y, pw, ph, 15, 0xF00D1015);
        Render2D.outline(g, x, y, pw, ph, 15, 1, 0xFF303640);
        drawNav(g, x, y, sw, ph, accent, mouseX, mouseY);
        Render2D.roundedGradientH(g, x + sw + 18, y + 2, pw - sw - 36, 2, 1,
                ColorUtils.mulAlpha(accent, pulse), ColorUtils.mulAlpha(0xFFFFA16D, pulse));

        // Main title and live module statistics.
        FontRenderer.draw(g, "MODULE CONTROL", cx, y + 23, 0xFF737D8B, false);
        FontRenderer.draw(g, LanguageManager.get().tr(category.translationKey()), cx, y + 42, 0xFFF3F5F8, false);
        FontRenderer.draw(g, "Configure your client, one module at a time.", cx, y + 61, 0xFF858F9D, false);

        int enabled = 0;
        int total = ModuleManager.get().byCategory(category).size();
        for (Module module : ModuleManager.get().byCategory(category)) if (module.enabled()) enabled++;
        int chipY = y + 28;
        int chipW = 88;
        int chipX = x + pw - 18 - chipW;
        Render2D.roundedRect(g, chipX, chipY, chipW, 27, 7, 0xFF20262F);
        Render2D.circle(g, chipX + 11, chipY + 13, 3, enabled > 0 ? 0xFF72D69A : 0xFF727C89);
        FontRenderer.draw(g, enabled + " ACTIVE", chipX + 20, chipY + 10, 0xFFDDE2E9, false);
        chipX -= 98;
        Render2D.roundedRect(g, chipX, chipY, 88, 27, 7, 0xFF20262F);
        FontRenderer.draw(g, total + " MODULES", chipX + 10, chipY + 10, 0xFFADB6C2, false);

        // Search and quick actions.
        int searchY = y + 91;
        int searchW = Math.max(70, cw - 150);
        Render2D.roundedRect(g, cx, searchY, searchW, 36, 8, searchFocused ? 0xFF262D37 : 0xFF1A2028);
        Render2D.outline(g, cx, searchY, searchW, 36, 8, 1, searchFocused ? accent : 0xFF303844);
        Render2D.circle(g, cx + 15, searchY + 16, 4, 0xFF8993A1);
        Render2D.circle(g, cx + 15, searchY + 16, 2, 0xFF1A2028);
        Render2D.line(g, cx + 18, searchY + 19, cx + 21, searchY + 22, 0xFF8993A1);
        FontRenderer.draw(g, search.isEmpty() ? "Search modules..." : fitted(search, searchW - 38),
                cx + 29, searchY + 14, search.isEmpty() ? 0xFF737D8B : 0xFFE7EAF0, false);
        int resetX = cx + cw - 139;
        Render2D.roundedRect(g, resetX, searchY, 64, 36, 8, 0xFF242B35);
        g.drawCenteredString(font, "CLEAR", resetX + 32, searchY + 14, 0xFFB7C0CC);
        int themeX = cx + cw - 67;
        Render2D.roundedRect(g, themeX, searchY, 67, 36, 8, 0xFF242B35);
        Render2D.roundedGradientH(g, themeX + 10, searchY + 10, 14, 14, 4, accent, 0xFFFFA16D);
        FontRenderer.draw(g, "THEME", themeX + 29, searchY + 14, 0xFFDDE2E9, false);

        int countY = y + 145;
        FontRenderer.draw(g, "AVAILABLE MODULES", cx, countY, 0xFF737D8B, false);
        FontRenderer.draw(g, visible.size() + " FOUND", cx + cw - 61, countY, 0xFF737D8B, false);

        // Responsive module grid.
        Render2D.pushClip(g, cx, contentTop(), cw, contentHeight());
        if (visible.isEmpty()) {
            Render2D.roundedRect(g, cx, contentTop() + 8, cw, 78, 9, 0xFF1B2028);
            FontRenderer.draw(g, search.isEmpty() ? "No modules in this section" : "No matching modules",
                    cx + 16, contentTop() + 22, 0xFFE1E5EB, false);
            FontRenderer.draw(g, search.isEmpty() ? "Select another section from the navigation rail."
                    : "Try a shorter search term.", cx + 16, contentTop() + 43, 0xFF858E9B, false);
        } else {
            int columns = columns(), cardWidth = cardW();
            for (int i = 0; i < visible.size(); i++) {
                Module module = visible.get(i);
                int col = i % columns, row = i / columns;
                int cardX = cx + col * (cardWidth + CARD_GAP);
                int cardY = contentTop() + row * (CARD_H + CARD_GAP) - scroll;
                if (cardY + CARD_H < contentTop() || cardY > contentBottom()) continue;
                boolean hovered = Render2D.hovered(mouseX, mouseY, cardX, cardY, cardWidth, CARD_H);
                Render2D.roundedRect(g, cardX, cardY, cardWidth, CARD_H, 9,
                        hovered ? 0xFF252C36 : 0xFF1B2028);
                Render2D.outline(g, cardX, cardY, cardWidth, CARD_H, 9, 1,
                        hovered ? 0xFF4A5665 : 0xFF2B333E);
                if (module.enabled()) {
                    Render2D.roundedRect(g, cardX + 1, cardY + 10, 3, CARD_H - 20, 2, accent);
                    Render2D.glow(g, cardX, cardY, cardWidth, CARD_H, 9, accent, hovered ? 0.18f : 0.08f, 2);
                }
                int iconX = cardX + 14, iconY = cardY + 17;
                Render2D.roundedRect(g, iconX, iconY, 38, 38, 8,
                        module.enabled() ? ColorUtils.mulAlpha(accent, 0.22f) : 0xFF252C36);
                g.drawCenteredString(font, fitted(module.displayName(), 30).substring(0,
                        Math.min(2, fitted(module.displayName(), 30).length())).toUpperCase(Locale.ROOT),
                        iconX + 19, iconY + 15, module.enabled() ? 0xFFFFC09A : 0xFF9AA5B3);
                int switchX = cardX + cardWidth - 48;
                int settingsX = switchX - 39;
                int textX = cardX + 62;
                int textW = Math.max(36, settingsX - textX - 8);
                FontRenderer.draw(g, fitted(module.displayName(), textW), textX, cardY + 18, 0xFFF0F2F6, false);
                FontRenderer.draw(g, fitted(module.description(), textW), textX, cardY + 39, 0xFF8993A0, false);

                float target = module.enabled() ? 1.0f : 0.0f;
                float progress = switchAnimations.getOrDefault(module.id(), target);
                progress += (target - progress) * 0.24f;
                if (Math.abs(target - progress) < 0.01f) progress = target;
                switchAnimations.put(module.id(), progress);
                drawSwitch(g, switchX, cardY + 28, progress, accent);
                if (!module.settings().isEmpty()) {
                    Render2D.roundedRect(g, settingsX, cardY + 26, 29, 24, 6,
                            hovered ? 0xFF394351 : 0xFF2A313B);
                    g.drawCenteredString(font, "···", settingsX + 14, cardY + 33, 0xFFD0D6DE);
                }
                FontRenderer.draw(g, module.enabled() ? "ENABLED" : "DISABLED",
                        textX, cardY + 57, module.enabled() ? 0xFF80D8A2 : 0xFF6F7A89, false);
            }
        }
        Render2D.popClip(g);

        // Footer remains visible regardless of the number of modules.
        Render2D.rect(g, cx, y + ph - 27, cw, 1, 0xFF2A303A);
        FontRenderer.draw(g, "BURNVISUALS  /  " + ConfigManager.get().activeName().toUpperCase(Locale.ROOT),
                cx, y + ph - 17, 0xFF697483, false);
        String help = "RIGHT SHIFT  OPEN  ·  ESC  CLOSE";
        FontRenderer.draw(g, fitted(help, 190), x + pw - 18 - Math.min(190, FontRenderer.width(help)),
                y + ph - 17, 0xFF697483, false);
        Render2D.popTransform(g);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        int x = left(), y = top(), sw = sidebarWidth(), ph = panelHeight();

        if (ph >= 430) {
            int footerY = y + ph - 91;
            if (Render2D.hovered(mx, my, x + 12, footerY + 26, sw - 24, 27)) {
                minecraft.setScreen(new HudEditorScreen());
                return true;
            }
            if (Render2D.hovered(mx, my, x + 12, footerY + 58, sw - 24, 27)) {
                minecraft.setScreen(new WaypointsScreen());
                return true;
            }
        }

        int navGap = Math.min(sw > 130 ? 49 : 43, Math.max(34, (ph - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            int rowY = y + 108 + i * navGap;
            if (Render2D.hovered(mx, my, x + 10, rowY, sw - 20, 37)) {
                        if (NAV[i] == Category.CONFIGS) { minecraft.setScreen(new ConfigScreen()); return true; }
                category = NAV[i];
                scroll = 0;
                searchFocused = false;
                refresh();
                return true;
            }
        }

        int cx = contentX(), cw = contentW(), searchY = y + 91;
        int searchW = Math.max(70, cw - 150);
        if (Render2D.hovered(mx, my, cx, searchY, searchW, 36)) {
            searchFocused = true;
            return true;
        }
        if (Render2D.hovered(mx, my, cx + cw - 139, searchY, 64, 36)) {
            search = "";
            searchFocused = false;
            refresh();
            return true;
        }
        if (Render2D.hovered(mx, my, cx + cw - 67, searchY, 67, 36)) {
            minecraft.setScreen(new ThemeScreen());
            return true;
        }

        searchFocused = false;
        int columns = columns(), cardWidth = cardW();
        for (int i = 0; i < visible.size(); i++) {
            Module module = visible.get(i);
            int col = i % columns, row = i / columns;
            int cardX = cx + col * (cardWidth + CARD_GAP);
            int cardY = contentTop() + row * (CARD_H + CARD_GAP) - scroll;
            if (Render2D.hovered(mx, my, cardX, cardY, cardWidth, CARD_H)) {
                int switchX = cardX + cardWidth - 48;
                int settingsX = switchX - 39;
                if (!module.settings().isEmpty() && mx >= settingsX - 4 && mx <= settingsX + 34) {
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
            scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (deltaY * 44)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (searchFocused && event.isAllowedChatCharacter() && search.length() < 48) {
            search += new String(Character.toChars(event.codepoint()));
            scroll = 0;
            refresh();
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (searchFocused) { searchFocused = false; return true; }
            onClose();
            return true;
        }
        if (searchFocused && key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            refresh();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(null); }
    @Override public boolean isPauseScreen() { return false; }
}
