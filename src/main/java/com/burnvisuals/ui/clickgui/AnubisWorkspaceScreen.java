package com.burnvisuals.ui.clickgui;

import com.burnvisuals.render.font.FontRenderer;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.render.Render2D;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Floating-panel workspace inspired by Anubis' panel-based module browser.
 * This is an original implementation using BurnVisuals' own modules/settings.
 */
public final class AnubisWorkspaceScreen extends Screen {
    private static final Category[] PANELS = {
            Category.HUD, Category.VISUALS, Category.WORLD, Category.UTILITIES
    };
    private static final int PANEL_W = 214;
    private static final int HEADER_H = 31;
    private static final int ROW_H = 25;

    private final Map<Category, Integer> panelX = new EnumMap<>(Category.class);
    private final Map<Category, Integer> panelY = new EnumMap<>(Category.class);
    private final Map<Category, Integer> panelScroll = new EnumMap<>(Category.class);
    private final Map<Category, Boolean> collapsed = new EnumMap<>(Category.class);
    private final Map<Category, Integer> customHeight = new EnumMap<>(Category.class);
    private boolean resizing;
    private Category resizingCategory;
    private int resizeStartY;
    private int resizeStartHeight;
    private String search = "";
    private boolean searchFocused;
    private Category dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public AnubisWorkspaceScreen() {
        super(Component.literal("BurnVisuals Workspace"));
        for (int i = 0; i < PANELS.length; i++) {
            Category category = PANELS[i];
            panelX.put(category, 18 + i * 228);
            panelY.put(category, 76);
            panelScroll.put(category, 0);
            collapsed.put(category, false);
        }
    }

    private int accent() { return ThemeManager.get().accent1(); }

    @Override
    protected void init() {
        int total = PANELS.length * PANEL_W + (PANELS.length - 1) * 14;
        int start = Math.max(12, (width - total) / 2);
        for (int i = 0; i < PANELS.length; i++) {
            Category category = PANELS[i];
            panelX.put(category, Math.min(Math.max(8, panelX.get(category)), Math.max(8, width - PANEL_W - 8)));
            panelY.put(category, Math.min(Math.max(52, panelY.get(category)), Math.max(52, height - 180)));
        }
    }

    private boolean matches(Module module) {
        if (search.isBlank()) return true;
        String q = search.toLowerCase(Locale.ROOT);
        return module.id().toLowerCase(Locale.ROOT).contains(q)
                || module.displayName().toLowerCase(Locale.ROOT).contains(q)
                || module.description().toLowerCase(Locale.ROOT).contains(q);
    }

    private int moduleCount(Category category) {
        int count = 0;
        for (Module module : ModuleManager.get().byCategory(category)) if (matches(module)) count++;
        return count;
    }

    private int panelHeight(Category category) {
        if (collapsed.getOrDefault(category, false)) return HEADER_H;
        int fallback = Math.min(Math.max(HEADER_H + 36, height - panelY.get(category) - 12), 440);
        return Math.min(Math.max(HEADER_H + 48, customHeight.getOrDefault(category, fallback)),
                Math.max(HEADER_H + 48, height - panelY.get(category) - 8));
    }

    private void drawPanel(GuiGraphics g, Category category, int mouseX, int mouseY) {
        int x = panelX.get(category);
        int y = panelY.get(category);
        int h = panelHeight(category);
        int accent = accent();
        boolean hover = Render2D.hovered(mouseX, mouseY, x, y, PANEL_W, HEADER_H);
        Render2D.shadow(g, x, y, PANEL_W, h, 9, 0.72f);
        Render2D.roundedRect(g, x, y, PANEL_W, h, 8, 0xF012161D);
        Render2D.outline(g, x, y, PANEL_W, h, 8, 1, 0xFF343D49);
        Render2D.roundedRect(g, x, y, PANEL_W, HEADER_H, 8, hover ? 0xFF27313E : 0xFF202833);
        Render2D.rect(g, x + 1, y + HEADER_H - 1, PANEL_W - 2, 1, 0xFF343D49);
        Render2D.roundedRect(g, x + 9, y + 9, 4, 13, 2, accent);
        String title = category.name();
        FontRenderer.draw(g, title, x + 21, y + 11, 0xFFF0F3F8, false);
        String count = Integer.toString(moduleCount(category));
        FontRenderer.draw(g, count, x + PANEL_W - 39 - FontRenderer.width(count), y + 11, 0xFF9BA7B6, false);
        FontRenderer.draw(g, collapsed.get(category) ? "+" : "−", x + PANEL_W - 17, y + 10, 0xFFD4DAE3, false);
        if (collapsed.get(category)) return;

        int bodyY = y + HEADER_H + 5;
        int bodyH = h - HEADER_H - 10;
        Render2D.pushClip(g, x + 5, bodyY, PANEL_W - 10, bodyH);
        int index = 0;
        int scroll = panelScroll.get(category);
        for (Module module : ModuleManager.get().byCategory(category)) {
            if (!matches(module)) continue;
            int rowY = bodyY + index * ROW_H - scroll;
            index++;
            if (rowY + ROW_H < bodyY || rowY > bodyY + bodyH) continue;
            boolean rowHover = Render2D.hovered(mouseX, mouseY, x + 6, rowY, PANEL_W - 12, ROW_H - 1);
            if (rowHover) Render2D.roundedRect(g, x + 6, rowY, PANEL_W - 12, ROW_H - 1, 4, 0xFF252E39);
            if (module.enabled()) {
                Render2D.roundedRect(g, x + 9, rowY + 6, 3, 12, 1, accent);
                FontRenderer.draw(g, trim(module.displayName(), 122), x + 18, rowY + 8, 0xFF77B8FF, false);
                FontRenderer.draw(g, "ON", x + PANEL_W - 32, rowY + 8, accent, false);
            } else {
                FontRenderer.draw(g, trim(module.displayName(), 145), x + 18, rowY + 8, 0xFFCDD4DE, false);
            }
            if (!module.settings().isEmpty()) {
                FontRenderer.draw(g, "⚙", x + PANEL_W - 17, rowY + 8, 0xFF8793A2, false);
            }
        }
        Render2D.popClip(g);
        // Visible resize grip; drag the lower-right corner to change panel height.
        Render2D.roundedRect(g, x + PANEL_W - 13, y + h - 10, 8, 5, 2, 0xFF657386);
    }

    private String trim(String value, int maxWidth) {
        if (FontRenderer.width(value) <= maxWidth) return value;
        String out = value;
        while (!out.isEmpty() && FontRenderer.width(out + "...") > maxWidth) out = out.substring(0, out.length() - 1);
        return out + "...";
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99070A0F);
        Render2D.roundedRect(g, 14, 12, Math.min(width - 28, 440), 48, 8, 0xE0161C25);
        Render2D.outline(g, 14, 12, Math.min(width - 28, 440), 48, 8, 1, 0xFF343D49);
        FontRenderer.draw(g, "BURNVISUALS", 27, 21, 0xFFF2F5F9, false);
        FontRenderer.draw(g, "MODULE WORKSPACE  /  RIGHT SHIFT TO TOGGLE", 27, 37, 0xFF8592A2, false);
        int searchX = Math.min(width - 250, 470);
        Render2D.roundedRect(g, searchX, 18, 226, 34, 6, searchFocused ? 0xFF27313D : 0xE0161C25);
        Render2D.outline(g, searchX, 18, 226, 34, 6, 1, searchFocused ? accent() : 0xFF343D49);
        FontRenderer.draw(g, search.isEmpty() ? "Search all panels..." : trim(search, 190),
                searchX + 10, 30, search.isEmpty() ? 0xFF7F8B9A : 0xFFE7ECF3, false);

        for (Category category : PANELS) drawPanel(g, category, mouseX, mouseY);

        Render2D.roundedRect(g, 14, height - 34, 350, 22, 5, 0xD9161C25);
        FontRenderer.draw(g, "DRAG HEADERS  ·  CLICK MODULE TO TOGGLE  ·  ESC CLOSE",
                23, height - 27, 0xFF8793A2, false);
        Render2D.roundedRect(g, width - 164, height - 36, 72, 25, 5, 0xFF202833);
        Render2D.outline(g, width - 164, height - 36, 72, 25, 5, 1, 0xFF394552);
        g.drawCenteredString(font, "THEMES", width - 128, height - 28, 0xFFDDE5EF);
        Render2D.roundedRect(g, width - 84, height - 36, 70, 25, 5, 0xFF202833);
        Render2D.outline(g, width - 84, height - 36, 70, 25, 5, 1, 0xFF394552);
        g.drawCenteredString(font, "CONFIGS", width - 49, height - 28, 0xFFDDE5EF);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int mx = (int) event.x();
        int my = (int) event.y();
        if (Render2D.hovered(mx, my, width - 164, height - 36, 72, 25)) {
            minecraft.setScreen(new ThemeScreen());
            return true;
        }
        if (Render2D.hovered(mx, my, width - 84, height - 36, 70, 25)) {
            minecraft.setScreen(new ConfigScreen());
            return true;
        }
        int searchX = Math.min(width - 250, 470);
        if (Render2D.hovered(mx, my, searchX, 18, 226, 34)) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        for (int i = PANELS.length - 1; i >= 0; i--) {
            Category category = PANELS[i];
            int x = panelX.get(category), y = panelY.get(category);
            int h = panelHeight(category);
            if (!collapsed.get(category) && Render2D.hovered(mx, my, x + PANEL_W - 17, y + h - 15, 17, 15)) {
                resizing = true;
                resizingCategory = category;
                resizeStartY = my;
                resizeStartHeight = h;
                return true;
            }
        }

        for (int i = PANELS.length - 1; i >= 0; i--) {
            Category category = PANELS[i];
            int x = panelX.get(category), y = panelY.get(category);
            if (!Render2D.hovered(mx, my, x, y, PANEL_W, HEADER_H)) continue;
            if (mx >= x + PANEL_W - 23) {
                collapsed.put(category, !collapsed.get(category));
            } else {
                dragging = category;
                dragOffsetX = mx - x;
                dragOffsetY = my - y;
            }
            return true;
        }

        for (int i = PANELS.length - 1; i >= 0; i--) {
            Category category = PANELS[i];
            if (collapsed.get(category)) continue;
            int x = panelX.get(category), y = panelY.get(category);
            int bodyY = y + HEADER_H + 5;
            int bodyH = panelHeight(category) - HEADER_H - 10;
            if (!Render2D.hovered(mx, my, x + 5, bodyY, PANEL_W - 10, bodyH)) continue;
            int index = 0;
            for (Module module : ModuleManager.get().byCategory(category)) {
                if (!matches(module)) continue;
                int rowY = bodyY + index * ROW_H - panelScroll.get(category);
                index++;
                if (!Render2D.hovered(mx, my, x + 6, rowY, PANEL_W - 12, ROW_H - 1)) continue;
                if (!module.settings().isEmpty() && mx >= x + PANEL_W - 25) {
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
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (resizing && resizingCategory != null && event.button() == 0) {
            int next = resizeStartHeight + (int) event.y() - resizeStartY;
            customHeight.put(resizingCategory, Math.max(HEADER_H + 48,
                    Math.min(height - panelY.get(resizingCategory) - 8, next)));
            return true;
        }
        if (dragging != null && event.button() == 0) {
            int x = (int) event.x() - dragOffsetX;
            int y = (int) event.y() - dragOffsetY;
            panelX.put(dragging, Math.max(4, Math.min(width - PANEL_W - 4, x)));
            panelY.put(dragging, Math.max(58, Math.min(height - HEADER_H - 8, y)));
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        resizing = false;
        resizingCategory = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        for (Category category : PANELS) {
            int x = panelX.get(category), y = panelY.get(category);
            if (collapsed.get(category) || !Render2D.hovered(mouseX, mouseY, x, y, PANEL_W, panelHeight(category))) continue;
            int total = moduleCount(category) * ROW_H;
            int max = Math.max(0, total - (panelHeight(category) - HEADER_H - 10));
            panelScroll.put(category, Math.max(0, Math.min(max, panelScroll.get(category) - (int) (deltaY * 36))));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (searchFocused && event.isAllowedChatCharacter() && search.length() < 48) {
            search += new String(Character.toChars(event.codepoint()));
            panelScroll.replaceAll((category, value) -> 0);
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
            panelScroll.replaceAll((category, value) -> 0);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(null); }
    @Override public boolean isPauseScreen() { return false; }
}
