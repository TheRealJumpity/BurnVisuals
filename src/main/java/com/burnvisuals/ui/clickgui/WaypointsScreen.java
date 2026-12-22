package com.burnvisuals.ui.clickgui;

import com.burnvisuals.render.font.FontRenderer;
import java.util.List;
import java.util.Locale;

import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.core.config.WaypointManager;
import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.module.Category;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.render.Render2D;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Full Marks workspace for locally saved coordinates and waypoint HUD controls. */
public final class WaypointsScreen extends Screen {
    private static final Category[] NAV = {
            Category.HUD, Category.VISUALS, Category.WORLD, Category.UTILITIES, Category.CONFIGS
    };
    private String input = "Waypoint";
    private String selected;
    private int scroll;

    public WaypointsScreen() { super(Component.literal("BurnVisuals Marks")); }

    private int panelWidth() { return Math.min(960, Math.max(320, width - 24)); }
    private int panelHeight() { return Math.min(640, Math.max(300, height - 24)); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int sidebarWidth() { return panelWidth() >= 740 ? 184 : 62; }
    private int mainX() { return left() + sidebarWidth() + 26; }
    private int mainW() { return panelWidth() - sidebarWidth() - 52; }

    private void button(GuiGraphics g, int x, int y, int w, int h, String label, boolean active) {
        Render2D.roundedRect(g, x, y, w, h, 7, active ? 0xFF4A2B1D : 0xFF242B35);
        Render2D.outline(g, x, y, w, h, 7, 1, active ? 0xFFFF8A3D : 0xFF39434F);
        g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2,
                active ? 0xFFFFC09A : 0xFFDDE2E9);
    }

    private void sidebar(GuiGraphics g, int x, int y, int w, int h, int mouseX, int mouseY) {
        Render2D.roundedRect(g, x, y, w, h, 14, 0xFF11151B);
        Render2D.rect(g, x + w - 1, y + 16, 1, h - 32, 0xFF2A303A);
        Render2D.roundedGradientH(g, x + 18, y + 20, 38, 38, 10,
                ThemeManager.get().accent1(), ThemeManager.get().accent2());
        g.drawCenteredString(font, "B", x + 37, y + 33, 0xFF17191E);
        if (w > 130) {
            FontRenderer.draw(g, "BURNVISUALS", x + 66, y + 23, 0xFFF2F4F7, false);
            FontRenderer.draw(g, "MARK MANAGER", x + 66, y + 39, 0xFF737D8B, false);
        }
        Render2D.rect(g, x + 15, y + 72, w - 30, 1, 0xFF2B313A);
        if (h > 300) FontRenderer.draw(g, "WORKSPACE", x + 19, y + 88, 0xFF737D8B, false);
        int navGap = Math.min(w > 130 ? 49 : 43, Math.max(34, (h - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            int rowY = y + 108 + i * navGap;
            boolean active = NAV[i] == Category.WORLD;
            boolean hover = Render2D.hovered(mouseX, mouseY, x + 10, rowY, w - 20, 37);
            if (active) {
                Render2D.roundedRect(g, x + 10, rowY, w - 20, 37, 8, 0xFF35251F);
                Render2D.roundedRect(g, x + 10, rowY + 8, 3, 21, 2, ThemeManager.get().accent1());
            } else if (hover) Render2D.roundedRect(g, x + 10, rowY, w - 20, 37, 8, 0xFF202630);
            Render2D.roundedRect(g, x + 18, rowY + 8, 29, 21, 5,
                    active ? 0xFF69402B : 0xFF252B34);
            String code = switch (NAV[i]) {
                case HUD -> "HUD"; case VISUALS -> "VIS"; case WORLD -> "MRK";
                case UTILITIES -> "UTL"; default -> "CFG";
            };
            g.drawCenteredString(font, code, x + 32, rowY + 14,
                    active ? 0xFFFFC09A : 0xFF929BA8);
            if (w > 130) {
                String label = NAV[i] == Category.WORLD ? "Marks" :
                        NAV[i] == Category.CONFIGS ? "Configs" :
                                NAV[i].translationKey().replace("category.", "").toUpperCase(Locale.ROOT);
                FontRenderer.draw(g, label, x + 56, rowY + 14,
                        active ? 0xFFFFC09A : 0xFFB7BEC8, false);
            }
        }
        if (h > 430) {
            int footer = y + h - 66;
            Render2D.rect(g, x + 15, footer, w - 30, 1, 0xFF2B313A);
            FontRenderer.draw(g, "LOCAL MARKS", x + 19, footer + 10, 0xFF737D8B, false);
            FontRenderer.draw(g, WaypointManager.get().all().size() + " / 32 SAVED",
                    x + 19, footer + 28, 0xFF80D8A2, false);
        }
    }

    private boolean compact() { return mainW() < 500; }
    private int detailsWidth() { return compact() ? 0 : Math.max(190, Math.min(250, mainW() / 3)); }
    private int listWidth() { return compact() ? mainW() : mainW() - detailsWidth() - 14; }
    private int listTop() { return top() + 173; }
    private int listBottom() { return top() + panelHeight() - (compact() ? 82 : 42); }
    private int visibleRows() { return Math.max(1, Math.min(7, (listBottom() - listTop()) / 56)); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int sw = sidebarWidth(), mx = mainX(), mw = mainW();
        int accent = ThemeManager.get().accent1();
        boolean small = compact();
        int detailsW = detailsWidth(), listW = listWidth();
        g.fill(0, 0, width, height, 0xD9000000);
        Render2D.shadow(g, x, y, w, h, 15, 1.0f);
        Render2D.roundedRect(g, x, y, w, h, 15, 0xF00D1015);
        Render2D.outline(g, x, y, w, h, 15, 1, 0xFF303640);
        sidebar(g, x, y, sw, h, mouseX, mouseY);
        Render2D.roundedGradientH(g, x + sw + 18, y + 2, w - sw - 36, 2, 1,
                accent, ThemeManager.get().accent2());

        FontRenderer.draw(g, "LOCATION LIBRARY", mx, y + 24, 0xFF737D8B, false);
        FontRenderer.draw(g, "Marks & Waypoints", mx, y + 44, 0xFFF3F5F8, false);
        FontRenderer.draw(g, "Save coordinates and track your nearest saved location.",
                mx, y + 64, 0xFF858F9D, false);

        int formY = y + 91;
        int inputW = small ? Math.max(50, listW - 140) : Math.max(80, listW - 150);
        int saveW = small ? listW - inputW - 6 : 140;
        Render2D.roundedRect(g, mx, formY, inputW, 40, 8, 0xFF1B222B);
        Render2D.outline(g, mx, formY, inputW, 40, 8, 1, 0xFF35404C);
        FontRenderer.draw(g, input, mx + 13, formY + 16, 0xFFE8ECF2, false);
        button(g, mx + inputW + 6, formY, saveW, 40, "SAVE CURRENT", true);

        int sectionY = y + 150;
        FontRenderer.draw(g, "SAVED MARKS  (" + WaypointManager.get().all().size() + "/32)",
                mx, sectionY, 0xFF7D8998, false);
        List<WaypointManager.Waypoint> points = WaypointManager.get().all();
        int listY = listTop();
        Render2D.pushClip(g, mx, listY, listW, Math.max(1, listBottom() - listY));
        for (int i = scroll; i < points.size() && i < scroll + visibleRows(); i++) {
            var point = points.get(i);
            int py = listY + (i - scroll) * 56;
            boolean chosen = point.name().equals(selected);
            Render2D.roundedRect(g, mx, py, listW, 48, 8, chosen ? 0xFF30251F : 0xFF1B222B);
            Render2D.outline(g, mx, py, listW, 48, 8, 1, chosen ? 0xFF8B4A27 : 0xFF2C3540);
            if (chosen) Render2D.roundedRect(g, mx + 1, py + 8, 3, 32, 2, accent);
            FontRenderer.draw(g, point.name(), mx + 14, py + 9, 0xFFE8ECF2, false);
            FontRenderer.draw(g, point.x() + "  " + point.y() + "  " + point.z(),
                    mx + 14, py + 27, 0xFF9AA5B3, false);
            if (!small) {
                String dimension = point.dimension().replace("minecraft:", "").toUpperCase(Locale.ROOT);
                FontRenderer.draw(g, dimension, mx + listW - 104, py + 17, 0xFF737D8B, false);
            }
        }
        Render2D.popClip(g);

        if (small) {
            int actionY = y + h - 68;
            int compactGap = 8;
            int buttonW = Math.max(50, (mw - compactGap) / 2);
            button(g, mx, actionY, buttonW, 32, "DELETE MARK", false);
            boolean hudOn = ModuleManager.get().get("waypoints") != null
                    && ModuleManager.get().get("waypoints").enabled();
            button(g, mx + buttonW + compactGap, actionY, buttonW, 32,
                    hudOn ? "HUD: ON" : "HUD: OFF", hudOn);
        } else {
            int dx = mx + listW + 14, dy = sectionY;
            int dh = h - (dy - y) - 43;
            Render2D.roundedRect(g, dx, dy, detailsW, dh, 10, 0xFF171D25);
            Render2D.outline(g, dx, dy, detailsW, dh, 10, 1, 0xFF2D3641);
            FontRenderer.draw(g, "MARK DETAILS", dx + 14, dy + 16, 0xFF7D8998, false);
            WaypointManager.Waypoint point = points.stream()
                    .filter(p -> p.name().equals(selected)).findFirst().orElse(null);
            if (point == null) {
                FontRenderer.draw(g, "Select a saved mark", dx + 14, dy + 45, 0xFFADB6C2, false);
                FontRenderer.draw(g, "to inspect its details.", dx + 14, dy + 61, 0xFF778392, false);
            } else {
                FontRenderer.draw(g, point.name(), dx + 14, dy + 43, 0xFFF0F2F6, false);
                FontRenderer.draw(g, "X  " + point.x() + "   Y  " + point.y() + "   Z  " + point.z(),
                        dx + 14, dy + 65, 0xFFB8C1CC, false);
                FontRenderer.draw(g, point.dimension().replace("minecraft:", ""),
                        dx + 14, dy + 84, 0xFF7D8998, false);
                Minecraft client = Minecraft.getInstance();
                if (client.player != null && client.level != null
                        && point.dimension().equals(client.level.dimension().toString())) {
                    double distance = Math.sqrt(Math.pow(point.x() + 0.5 - client.player.getX(), 2)
                            + Math.pow(point.y() - client.player.getY(), 2)
                            + Math.pow(point.z() + 0.5 - client.player.getZ(), 2));
                    FontRenderer.draw(g, String.format(Locale.ROOT, "%.1f blocks away", distance),
                            dx + 14, dy + 107, accent, false);
                }
            }
            int actionY = dy + 140;
            button(g, dx + 14, actionY, detailsW - 28, 34, "DELETE MARK", false);
            boolean hudOn = ModuleManager.get().get("waypoints") != null
                    && ModuleManager.get().get("waypoints").enabled();
            button(g, dx + 14, actionY + 43, detailsW - 28, 34,
                    hudOn ? "WAYPOINT HUD: ON" : "WAYPOINT HUD: OFF", hudOn);
            FontRenderer.draw(g, "Marks are stored locally on this client.", dx + 14,
                    dy + dh - 24, 0xFF687484, false);
        }

        Render2D.rect(g, mx, y + h - 27, mw, 1, 0xFF2A303A);
        FontRenderer.draw(g, "BURNVISUALS  /  MARKS", mx, y + h - 17, 0xFF697483, false);
        FontRenderer.draw(g, "ESC  BACK", x + w - 91, y + h - 17, 0xFF697483, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int x = left(), y = top(), sw = sidebarWidth();
        int navGap = Math.min(sw > 130 ? 49 : 43, Math.max(34, (panelHeight() - 250) / 4));
        for (int i = 0; i < NAV.length; i++) {
            int rowY = y + 108 + i * navGap;
            if (Render2D.hovered(event.x(), event.y(), x + 10, rowY, sw - 20, 37)) {
                minecraft.setScreen(NAV[i] == Category.CONFIGS
                        ? new ConfigScreen() : new ClickGuiScreen(NAV[i]));
                return true;
            }
        }

        int mx = mainX(), mw = mainW(), formY = y + 91;
        boolean small = compact();
        int listW = listWidth();
        int inputW = small ? Math.max(50, listW - 140) : Math.max(80, listW - 150);
        int saveW = small ? listW - inputW - 6 : 140;
        if (Render2D.hovered(event.x(), event.y(), mx, formY, inputW, 40)) return true;
        if (Render2D.hovered(event.x(), event.y(), mx + inputW + 6, formY, saveW, 40)) {
            Minecraft client = Minecraft.getInstance();
            var player = client.player;
            var level = client.level;
            if (player != null && level != null && WaypointManager.get().add(input,
                    player.getBlockX(), player.getBlockY(), player.getBlockZ(), level.dimension().toString())) {
                ConfigManager.get().saveActive();
                selected = input.trim();
                input = "Waypoint " + (WaypointManager.get().all().size() + 1);
            }
            return true;
        }

        List<WaypointManager.Waypoint> points = WaypointManager.get().all();
        for (int i = scroll; i < points.size() && i < scroll + visibleRows(); i++) {
            int rowY = listTop() + (i - scroll) * 56;
            if (Render2D.hovered(event.x(), event.y(), mx, rowY, listW, 48)) {
                selected = points.get(i).name();
                input = selected;
                return true;
            }
        }

        if (small) {
            int actionY = y + panelHeight() - 68;
            int compactGap = 8;
            int buttonW = Math.max(50, (mw - compactGap) / 2);
            if (selected != null && Render2D.hovered(event.x(), event.y(), mx, actionY, buttonW, 32)) {
                WaypointManager.get().remove(selected);
                ConfigManager.get().saveActive();
                selected = null;
                return true;
            }
            if (Render2D.hovered(event.x(), event.y(), mx + buttonW + compactGap, actionY, buttonW, 32)) {
                var module = ModuleManager.get().get("waypoints");
                if (module != null) module.toggle();
                ConfigManager.get().saveActive();
                return true;
            }
        } else {
            int dx = mx + listW + 14, dy = y + 150;
            int detailsW = detailsWidth();
            if (selected != null && Render2D.hovered(event.x(), event.y(), dx + 14, dy + 140, detailsW - 28, 34)) {
                WaypointManager.get().remove(selected);
                ConfigManager.get().saveActive();
                selected = null;
                return true;
            }
            if (Render2D.hovered(event.x(), event.y(), dx + 14, dy + 183, detailsW - 28, 34)) {
                var module = ModuleManager.get().get("waypoints");
                if (module != null) module.toggle();
                ConfigManager.get().saveActive();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scroll = Math.max(0, Math.min(Math.max(0, WaypointManager.get().all().size() - visibleRows()),
                scroll - (int) Math.signum(deltaY)));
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
        return super.keyPressed(event);
    }

    @Override public void onClose() { minecraft.setScreen(new ClickGuiScreen()); }
    @Override public boolean isPauseScreen() { return false; }
}
