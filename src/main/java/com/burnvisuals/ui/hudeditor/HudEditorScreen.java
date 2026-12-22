package com.burnvisuals.ui.hudeditor;

import com.burnvisuals.render.font.FontRenderer;
import com.burnvisuals.core.config.HudLayoutManager;
import com.burnvisuals.core.config.ConfigManager;
import com.burnvisuals.render.Render2D;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Drag the real HUD widgets; positions are persisted by HudLayoutManager. */
public final class HudEditorScreen extends Screen {
    private static final String[] IDS = {"watermark", "fps", "fps_graph", "coordinates", "direction", "biome", "ping", "speed", "totem_counter", "armor_status", "potion_effects", "held_item", "weather", "chunk", "dimension", "nearby_entities", "target_info", "keystrokes", "compass", "inventory_preview", "cps"};
    private static final String[] LABELS = {"B  BurnVisuals", "144 FPS", "FPS GRAPH  AVG  MIN  MAX", "XYZ  120  64  -32", "Facing  NORTH", "Biome  plains", "Ping  42 ms", "Speed  4.20 m/s", "Totems  2", "Armor  100%  85%  62%  91%", "Effects  3 active", "Held Item  Diamond Pickaxe  82%", "Weather  Clear", "Chunk  12, -4", "Dimension  Overworld", "Nearby  5", "Zombie  12.4 m", "W A S D  SPACE", "NORTH  0.0°", "Inventory preview", "LMB 0  RMB 0"};
    private static final int[] WIDTHS = {150, 90, 160, 170, 130, 130, 110, 150, 120, 200, 140, 220, 130, 130, 180, 110, 150, 100, 154, 190, 150};
    private static final int HEIGHT = 24;

    private String draggingId;
    private double grabX;
    private double grabY;
    private boolean gridSnap = true;

    public HudEditorScreen() { super(Component.literal("BurnVisuals HUD Editor")); }

    private int drawX(String id) {
        int stored = HudLayoutManager.get().position(id).x();
        return stored < 0 ? width + stored : stored;
    }

    private int drawY(String id) {
        int stored = HudLayoutManager.get().position(id).y();
        return stored < 0 ? height + stored : stored;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99000000);
        FontRenderer.draw(g, "HUD EDITOR", 14, 14, 0xFFF2F4F8, false);
        FontRenderer.draw(g, "Drag widgets | Scroll / +/-: resize HUD (" + Math.round(HudLayoutManager.get().hudScale() * 100) + "%) | G: grid snap | ESC: save", 14, 30, 0xFF9AA6B7, false);
        int resetX = width - 126;
        Render2D.roundedRect(g, resetX, 10, 112, 24, 6, 0xFF263341);
        Render2D.outline(g, resetX, 10, 112, 24, 6, 1, 0xFF55D6C2);
        FontRenderer.draw(g, "RESET LAYOUT", resetX + 12, 18, 0xFFF4F6FA, false);

        float scale = HudLayoutManager.get().hudScale();
        Render2D.pushScale(g, width * 0.5f, height * 0.5f, scale);
        for (int i = 0; i < IDS.length; i++) {
            int px = drawX(IDS[i]);
            int py = drawY(IDS[i]);
            Render2D.roundedRect(g, px, py, WIDTHS[i], HEIGHT, 7, 0xE51A202B);
            Render2D.outline(g, px, py, WIDTHS[i], HEIGHT, 7, 1, 0xFF55D6C2);
            FontRenderer.draw(g, LABELS[i], px + 10, py + 8, 0xFFF4F6FA, false);
        }
        Render2D.popTransform(g);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = (event.x() - width * 0.5) / HudLayoutManager.get().hudScale() + width * 0.5;
            double my = (event.y() - height * 0.5) / HudLayoutManager.get().hudScale() + height * 0.5;
            int resetX = width - 126;
            if (Render2D.hovered(event.x(), event.y(), resetX, 10, 112, 24)) {
                draggingId = null;
                HudLayoutManager.get().resetPositions();
                ConfigManager.get().saveActive();
                return true;
            }
            for (int i = 0; i < IDS.length; i++) {
                int px = drawX(IDS[i]);
                int py = drawY(IDS[i]);
                if (Render2D.hovered(mx, my, px, py, WIDTHS[i], HEIGHT)) {
                    draggingId = IDS[i];
                    grabX = mx - px;
                    grabY = my - py;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingId != null && event.button() == 0) {
            double mx = (event.x() - width * 0.5) / HudLayoutManager.get().hudScale() + width * 0.5;
            double my = (event.y() - height * 0.5) / HudLayoutManager.get().hudScale() + height * 0.5;
            int x = Math.max(0, Math.min(width - 40, (int) (mx - grabX)));
            int y = Math.max(0, Math.min(height - HEIGHT, (int) (my - grabY)));
            if (gridSnap) {
                x = Math.round(x / 4.0f) * 4;
                y = Math.round(y / 4.0f) * 4;
            }
            HudLayoutManager.get().setPosition(draggingId, x, y);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) draggingId = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        HudLayoutManager.get().setHudScale(HudLayoutManager.get().hudScale() + (float) deltaY * 0.05f);
        ConfigManager.get().saveActive();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_EQUAL || event.key() == GLFW.GLFW_KEY_KP_ADD) {
            HudLayoutManager.get().setHudScale(HudLayoutManager.get().hudScale() + 0.05f);
            ConfigManager.get().saveActive();
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_MINUS || event.key() == GLFW.GLFW_KEY_KP_SUBTRACT) {
            HudLayoutManager.get().setHudScale(HudLayoutManager.get().hudScale() - 0.05f);
            ConfigManager.get().saveActive();
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_G) {
            gridSnap = !gridSnap;
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public void onClose() {
        ConfigManager.get().saveActive();
        minecraft.setScreen(null);
    }
    @Override public boolean isPauseScreen() { return false; }
}
