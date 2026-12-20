package com.burnvisuals.ui.clickgui;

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
 * BurnVisuals' full client workspace: persistent category rail, animated
 * module tiles, searchable module collection and a dedicated HUD-editor entry.
 */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL_BASE_W = 860;
    private static final int PANEL_BASE_H = 540;
    private static final int CARD_H = 48;
    private static final int CARD_GAP = 6;

    private Category category = Category.HUD;
    private String search = "";
    private final List<Module> visible = new ArrayList<>();
    private final Map<String, Float> switchAnimations = new HashMap<>();
    private int scroll;
    private boolean searchFocused;
    private int lastLanguageVersion = -1;
    private final long openedAt = System.nanoTime();

    public ClickGuiScreen() {
        super(Component.literal("BurnVisuals"));
    }

    private int panelWidth() { return Math.min(Math.round(PANEL_BASE_W * ThemeManager.get().guiScale()), Math.max(300, width - 24)); }
    private int panelHeight() { return Math.min(Math.round(PANEL_BASE_H * ThemeManager.get().guiScale()), Math.max(280, height - 24)); }
    private int sidebarWidth() { return panelWidth() >= 650 ? 172 : panelWidth() >= 460 ? 112 : 72; }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int contentX() { return left() + sidebarWidth() + 24; }
    private int contentW() { return panelWidth() - sidebarWidth() - 48; }
    private int contentTop() { return top() + 151; }
    private int navGap() { return Math.min(43, Math.max(24, (panelHeight() - 150) / 5)); }
    private int navRowY(Category item) { return top() + 103 + visibleCategoryIndex(item) * navGap(); }
    private int contentBottom() { return top() + panelHeight() - 36; }
    private int contentHeight() { return Math.max(1, contentBottom() - contentTop()); }
    private int columns() { return 1; }
    private int cardW() { return Math.max(1, (contentW() - (columns() - 1) * CARD_GAP) / columns()); }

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

    private int contentRows() { return (visible.size() + columns() - 1) / columns(); }
    private int maxScroll() {
        int total = contentRows() * (CARD_H + CARD_GAP) - CARD_GAP;
        return Math.max(0, total - contentHeight());
    }
    private void clampScroll() { scroll = Math.max(0, Math.min(scroll, maxScroll())); }

    private String fitted(String value, int maxWidth) {
        if (maxWidth <= 0) return "";
        if (font.width(value) <= maxWidth) return value;
        String result = value;
        while (!result.isEmpty() && font.width(result + "...") > maxWidth)
            result = result.substring(0, result.length() - 1);
        return result.isEmpty() ? "" : result + "...";
    }

    private String shortCode(Category value) {
        return switch (value) {
            case HUD -> "HUD";
            case VISUALS -> "VIS";
            case WORLD -> "WRL";
            case UTILITIES -> "UTL";
            case THEME -> "THM";
            case CONFIGS -> "CFG";
            default -> "CFG";
        };
    }

    private void drawSwitch(GuiGraphics g, int x, int y, float progress, int accent) {
        int track = ColorUtils.lerp(0xFF303640, accent, progress);
        Render2D.roundedRect(g, x, y, 34, 19, 10, track);
        Render2D.circle(g, x + 10 + 14 * progress, y + 9.5f, 6, 0xFFF7F8FA);
    }

    private float animation(float durationMs) {
        float adjustedDuration = durationMs / ThemeManager.get().guiAnimationSpeed();
        return Math.min(1.0f, (System.nanoTime() - openedAt) / (adjustedDuration * 1_000_000.0f));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (lastLanguageVersion != LanguageManager.get().version()) refresh();

        int x = left(), y = top(), pw = panelWidth(), ph = panelHeight();
        int sw = sidebarWidth(), cx = contentX(), cw = contentW();
        int accent = ThemeManager.get().accent1();
        float intro = animation(280);
        float eased = 1.0f - (float) Math.pow(1.0f - intro, 3.0);
        float pulse = 0.76f + 0.24f * (float) Math.sin(System.nanoTime() / 470_000_000.0);

        g.fill(0, 0, width, height, 0xC9000000);
        Render2D.pushTranslate(g, 0, Math.round((1.0f - eased) * 14.0f));
        Render2D.shadow(g, x, y, pw, ph, 14, 1.0f);
        Render2D.roundedRect(g, x, y, pw, ph, 14, 0xF00D0F13);
        Render2D.roundedRect(g, x, y, sw, ph, 14, 0xFF12151B);
        Render2D.rect(g, x + sw - 12, y + 12, 12, ph - 24, 0xFF12151B);
        Render2D.rect(g, x + sw, y + 18, 1, ph - 36, 0xFF292E37);
        Render2D.roundedGradientH(g, x + 16, y + 2, pw - 32, 2, 1,
                ColorUtils.mulAlpha(accent, pulse), ColorUtils.mulAlpha(0xFFFFA16D, pulse));

        // Brand rail
        Render2D.roundedGradientH(g, x + 18, y + 20, 36, 36, 10, accent, 0xFFFFA16D);
        g.drawString(font, "B", x + 31, y + 33, 0xFF17191E, false);
        if (sw > 130) {
            g.drawString(font, "BURN", x + 64, y + 22, 0xFFF2F4F7, false);
            g.drawString(font, "VISUALS", x + 64, y + 35, 0xFF9AA1AC, false);
        }
        Render2D.rect(g, x + 17, y + 68, sw - 34, 1, 0xFF292E37);

        g.drawString(font, "WORKSPACE", x + 19, y + 83, 0xFF737D8B, false);
        for (Category item : new Category[]{Category.HUD, Category.VISUALS, Category.WORLD, Category.UTILITIES, Category.THEME, Category.CONFIGS}) {
            int rowY = navRowY(item);
            boolean selected = item == category;
            boolean hovered = Render2D.hovered(mouseX, mouseY, x + 11, rowY, sw - 22, 35);
            if (selected) {
                Render2D.roundedRect(g, x + 11, rowY, sw - 22, 35, 8, 0xFF35251F);
                Render2D.roundedRect(g, x + 11, rowY + 8, 3, 19, 2, accent);
                Render2D.glow(g, x + 11, rowY, sw - 22, 35, 8, accent, 0.24f, 3);
            } else if (hovered) {
                Render2D.roundedRect(g, x + 11, rowY, sw - 22, 35, 8, 0xFF20252D);
            }
            Render2D.roundedRect(g, x + 20, rowY + 8, 25, 19, 5,
                    selected ? ColorUtils.mulAlpha(accent, 0.24f) : 0xFF252A33);
            g.drawString(font, shortCode(item), x + 24, rowY + 14,
                    selected ? 0xFFFFC09A : 0xFF8F98A5, false);
            if (sw > 130) {
                g.drawString(font, fitted(LanguageManager.get().tr(item.translationKey()), sw - 88),
                        x + 53, rowY + 13, selected ? 0xFFFFC09A : 0xFFB7BEC8, false);
            }
        }

        // Rail footer stays out of the way on short screens.
        if (ph >= 480) {
            int footerY = y + ph - 120;
            Render2D.rect(g, x + 17, footerY, sw - 34, 1, 0xFF292E37);
            g.drawString(font, "CUSTOMIZE", x + 19, footerY + 8, 0xFF737D8B, false);
            Render2D.roundedRect(g, x + 12, footerY + 23, sw - 24, 31, 7, 0xFF242A33);
            Render2D.roundedRect(g, x + 19, footerY + 29, 19, 19, 5, 0xFF3B2A22);
            g.drawString(font, "WP", x + 21, footerY + 35, 0xFFFFB68A, false);
            g.drawString(font, sw > 130 ? "WAYPOINTS" : "MARK", x + (sw > 130 ? 45 : 41),
                    footerY + 35, 0xFFE0E4EA, false);
            Render2D.roundedRect(g, x + 12, footerY + 60, sw - 24, 31, 7, 0xFF242A33);
            Render2D.roundedRect(g, x + 19, footerY + 66, 19, 19, 5, 0xFF3B2A22);
            g.drawString(font, "HUD", x + 21, footerY + 72, 0xFFFFB68A, false);
            g.drawString(font, sw > 130 ? "HUD EDITOR" : "EDIT", x + (sw > 130 ? 45 : 41),
                    footerY + 72, 0xFFE0E4EA, false);
        }

        // Workspace heading
        g.drawString(font, LanguageManager.get().tr(category.translationKey()), cx, y + 23,
                0xFFF3F5F8, false);
        g.drawString(font, "Manage your client modules", cx, y + 42, 0xFF858E9B, false);

        int enabled = 0;
        for (Module module : ModuleManager.get().all()) if (module.category() == category && module.enabled()) enabled++;
        int badgeX = x + pw - 112;
        Render2D.roundedRect(g, badgeX, y + 21, 91, 25, 7, 0xFF20262E);
        Render2D.circle(g, badgeX + 11, y + 33, 3, enabled > 0 ? 0xFF72D69A : 0xFF737D89);
        g.drawString(font, enabled + " ACTIVE", badgeX + 20, y + 30, 0xFFD5DBE3, false);

        // Search and count row
        int searchY = y + 75;
        int searchW = Math.max(72, cw - 104);
        Render2D.roundedRect(g, cx, searchY, searchW, 34, 8,
                searchFocused ? 0xFF292F39 : 0xFF1B2028);
        Render2D.outline(g, cx, searchY, searchW, 34, 8, 1,
                searchFocused ? accent : 0xFF303743);
        Render2D.circle(g, cx + 14, searchY + 16, 4, 0xFF8993A1);
        Render2D.circle(g, cx + 14, searchY + 16, 2, 0xFF1B2028);
        Render2D.line(g, cx + 17, searchY + 19, cx + 20, searchY + 22, 0xFF8993A1);
        g.drawString(font, search.isEmpty() ? "Search modules..." : fitted(search, searchW - 34),
                cx + 27, searchY + 13, search.isEmpty() ? 0xFF737D8B : 0xFFE7EAF0, false);

        int langX = cx + cw - 91;
        Render2D.roundedRect(g, langX, searchY, 91, 34, 8, 0xFF1B2028);
        Render2D.outline(g, langX, searchY, 91, 34, 8, 1, 0xFF303743);
        g.drawString(font, LanguageManager.get().current().name(), langX + 12, searchY + 13,
                0xFFDCE1E8, false);
        g.drawString(font, visible.size() + " ITEMS", cx, y + 126, 0xFF77818F, false);
        g.drawString(font, "SCROLL TO EXPLORE", cx + cw - 117, y + 126, 0xFF626C79, false);

        // Compact module rows, matching the reference's dense settings-list layout.
        Render2D.pushClip(g, cx, contentTop(), cw, contentHeight());
        if (visible.isEmpty()) {
            Render2D.roundedRect(g, cx, contentTop() + 5, cw, 72, 8, 0xFF191E25);
            g.drawString(font, search.isEmpty() ? "Nothing here yet" : "No matching modules",
                    cx + 14, contentTop() + 17, 0xFFE1E5EB, false);
            g.drawString(font, search.isEmpty() ? "Choose another section from the left rail."
                    : "Try a different search term.", cx + 14, contentTop() + 37, 0xFF858E9B, false);
        } else {
            for (int i = 0; i < visible.size(); i++) {
                Module module = visible.get(i);
                int cardX = cx;
                int cardY = contentTop() + i * (CARD_H + CARD_GAP) - scroll;
                if (cardY + CARD_H < contentTop() || cardY > contentBottom()) continue;
                boolean hovered = Render2D.hovered(mouseX, mouseY, cardX, cardY, cw, CARD_H);
                Render2D.roundedRect(g, cardX, cardY, cw, CARD_H, 7,
                        hovered ? 0xFF242A33 : 0xFF1B2027);
                Render2D.outline(g, cardX, cardY, cw, CARD_H, 7, 1,
                        hovered ? 0xFF46505E : 0xFF2B313B);
                if (module.enabled()) {
                    Render2D.roundedRect(g, cardX + 1, cardY + 8, 2, CARD_H - 16, 1, accent);
                }

                int textX = cardX + 14;
                int switchX = cardX + cw - 48;
                int titleW = Math.max(48, switchX - textX - 12);
                g.drawString(font, fitted(module.displayName(), titleW), textX, cardY + 9,
                        0xFFF0F2F6, false);
                g.drawString(font, fitted(module.description(), titleW), textX, cardY + 27,
                        0xFF8993A0, false);

                float target = module.enabled() ? 1.0f : 0.0f;
                float progress = switchAnimations.getOrDefault(module.id(), target);
                progress += (target - progress) * 0.22f;
                if (Math.abs(target - progress) < 0.01f) progress = target;
                switchAnimations.put(module.id(), progress);
                drawSwitch(g, switchX, cardY + 14, progress, accent);

                if (!module.settings().isEmpty()) {
                    int settingsX = switchX - 35;
                    Render2D.roundedRect(g, settingsX, cardY + 13, 27, 22, 5,
                            hovered ? 0xFF343C48 : 0xFF292F38);
                    g.drawString(font, "...", settingsX + 9, cardY + 18, 0xFFB7C0CC, false);
                }
                if (module.enabled()) {
                    Render2D.circle(g, cardX + cw - 60, cardY + 24, 2.5f, 0xFF79D69B);
                }
            }
        }
        Render2D.popClip(g);

        // Bottom status strip
        Render2D.rect(g, cx, y + ph - 25, cw, 1, 0xFF292E37);
        g.drawString(font, "BURNVISUALS  /  CLIENT WORKSPACE", cx, y + ph - 16, 0xFF65707E, false);
        g.drawString(font, "RIGHT SHIFT  •  ESC", x + pw - 132, y + ph - 16, 0xFF65707E, false);
        Render2D.popTransform(g);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int visibleCategoryIndex(Category target) {
        int index = 0;
        for (Category item : new Category[]{Category.HUD, Category.VISUALS, Category.WORLD, Category.UTILITIES, Category.THEME, Category.CONFIGS}) {
            if (item == target) return index;
            index++;
        }
        return index;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        int x = left(), y = top(), sw = sidebarWidth();
        if (panelHeight() >= 480) {
            int footerY = y + panelHeight() - 120;
            if (Render2D.hovered(mx, my, x + 12, footerY + 23, sw - 24, 31)) {
                minecraft.setScreen(new WaypointsScreen());
                return true;
            }
            if (Render2D.hovered(mx, my, x + 12, footerY + 60, sw - 24, 31)) {
                minecraft.setScreen(new HudEditorScreen());
                return true;
            }
        }

        for (Category item : new Category[]{Category.HUD, Category.VISUALS, Category.WORLD, Category.UTILITIES, Category.THEME, Category.CONFIGS}) {
            int rowY = navRowY(item);
            if (Render2D.hovered(mx, my, x + 11, rowY, sw - 22, 35)) {
                if (item == Category.THEME) { minecraft.setScreen(new ThemeScreen()); return true; }
                if (item == Category.CONFIGS) { minecraft.setScreen(new ConfigScreen()); return true; }
                category = item;
                scroll = 0;
                searchFocused = false;
                refresh();
                return true;
            }
        }

        int cx = contentX(), searchY = y + 75, cw = contentW();
        int searchW = Math.max(72, cw - 104);
        if (Render2D.hovered(mx, my, cx, searchY, searchW, 34)) {
            searchFocused = true;
            return true;
        }
        if (Render2D.hovered(mx, my, cx + cw - 91, searchY, 91, 34)) {
            LanguageManager.get().toggle();
            refresh();
            return true;
        }

        searchFocused = false;
        int cardWidth = contentW();
        for (int i = 0; i < visible.size(); i++) {
            Module module = visible.get(i);
            int cardX = cx;
            int cardY = contentTop() + i * (CARD_H + CARD_GAP) - scroll;
            if (Render2D.hovered(mx, my, cardX, cardY, cardWidth, CARD_H)) {
                if (!module.settings().isEmpty() && mx >= cardX + cardWidth - 88 && mx < cardX + cardWidth - 48) {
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
            scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (deltaY * 38)));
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
    public void onClose() { minecraft.setScreen(null); }

    @Override
    public boolean isPauseScreen() { return false; }
}
