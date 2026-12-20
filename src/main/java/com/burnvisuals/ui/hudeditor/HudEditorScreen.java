package com.burnvisuals.ui.hudeditor;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.burnvisuals.render.Render2D;

/** Lightweight HUD layout editor canvas. Drag the sample widget to choose its position. */
public final class HudEditorScreen extends Screen {
    private int widgetX = 12;
    private int widgetY = 12;
    private boolean dragging;
    private double grabX, grabY;

    public HudEditorScreen() { super(Component.literal("BurnVisuals HUD Editor")); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x88000000);
        g.drawString(font, "HUD EDITOR", 14, 14, 0xFFF2F4F8, false);
        g.drawString(font, "Drag the preview widget. ESC closes the editor.", 14, 30, 0xFF9AA6B7, false);
        Render2D.roundedRect(g, widgetX, widgetY, 150, 30, 7, 0xE51A202B);
        Render2D.outline(g, widgetX, widgetY, 150, 30, 7, 1, 0xFF55D6C2);
        g.drawString(font, "BurnVisuals  |  HUD", widgetX + 10, widgetY + 11, 0xFFF4F6FA, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == 0 && Render2D.hovered(mouseX, mouseY, widgetX, widgetY, 150, 30)) {
            dragging = true;
            grabX = mouseX - widgetX;
            grabY = mouseY - widgetY;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (dragging && button == 0) {
            widgetX = Math.max(0, Math.min(width - 150, (int) (mouseX - grabX)));
            widgetY = Math.max(0, Math.min(height - 30, (int) (mouseY - grabY)));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        int button = event.button();
        if (button == 0) dragging = false;
        return super.mouseReleased(event);
    }

    @Override public void onClose() { minecraft.setScreen(null); }
    @Override public boolean isPauseScreen() { return false; }
}
