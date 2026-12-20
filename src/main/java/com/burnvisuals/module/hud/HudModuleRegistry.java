package com.burnvisuals.module.hud;

import com.burnvisuals.core.theme.ThemeManager;
import com.burnvisuals.core.theme.ColorUtils;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.module.visuals.CrosshairDotModule;
import com.burnvisuals.module.visuals.CrosshairTargetRingModule;
import com.burnvisuals.module.visuals.PlayerCardsModule;
import com.burnvisuals.module.visuals.JumpCirclesModule;
import com.burnvisuals.module.visuals.ZoomModule;
import com.burnvisuals.module.visuals.PlayerTrailModule;
import com.burnvisuals.module.visuals.WingsModule;
import com.burnvisuals.module.visuals.ChinaHatModule;
import com.burnvisuals.module.visuals.ParticleEffectsModule;
import com.burnvisuals.render.CosmeticVisualsRenderer;
import com.burnvisuals.render.JumpCircleRenderer;
import com.burnvisuals.module.world.WeatherModule;
import com.burnvisuals.module.world.ChunkModule;
import com.burnvisuals.module.world.DimensionModule;
import com.burnvisuals.module.world.WaypointsModule;
import com.burnvisuals.module.hud.PotionEffectsModule;
import com.burnvisuals.module.hud.HeldItemModule;
import com.burnvisuals.module.hud.NearbyEntitiesModule;
import com.burnvisuals.module.hud.TargetInfoModule;
import com.burnvisuals.core.config.HudLayoutManager;
import com.burnvisuals.core.config.WaypointManager;
import com.burnvisuals.render.Render2D;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Registers the first functional HUD modules and their single HUD render layer. */
public final class HudModuleRegistry {
    private static final com.burnvisuals.module.hud.PerformanceMonitor PERFORMANCE = new com.burnvisuals.module.hud.PerformanceMonitor();
    private HudModuleRegistry() { }

    public static void initialize() {
        ModuleManager modules = ModuleManager.get();
        modules.register(new WatermarkModule());
        modules.register(new FpsModule());
        modules.register(new FpsGraphModule());
        modules.register(new CoordinatesModule());
        modules.register(new DirectionModule());
        modules.register(new BiomeModule());
        modules.register(new PingModule());
        modules.register(new SpeedModule());
        modules.register(new TotemCounterModule());
        modules.register(new ArmorStatusModule());
        modules.register(new PotionEffectsModule());
        modules.register(new HeldItemModule());
        modules.register(new NearbyEntitiesModule());
        modules.register(new TargetInfoModule());
        modules.register(new CrosshairDotModule());
        modules.register(new CrosshairTargetRingModule());
        modules.register(new PlayerCardsModule());
        modules.register(new JumpCirclesModule());
        modules.register(new ZoomModule());
        modules.register(new PlayerTrailModule());
        modules.register(new WingsModule());
        modules.register(new ChinaHatModule());
        modules.register(new ParticleEffectsModule());
        CosmeticVisualsRenderer.initialize();
        JumpCircleRenderer.initialize();
        modules.register(new WeatherModule());
        modules.register(new ChunkModule());
        modules.register(new DimensionModule());
        modules.register(new KeystrokesModule());
        modules.register(new CompassModule());
        modules.register(new InventoryPreviewModule());
        modules.register(new CpsModule());
        modules.register(new WaypointsModule());

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("burnvisuals", "custom_hud"),
                (graphics, deltaTracker) -> render(graphics)
        );
    }

    private static int resolveX(HudLayoutManager.Position pos, int screenWidth) {
        return pos.x() < 0 ? screenWidth + pos.x() : pos.x();
    }

    private static int resolveY(HudLayoutManager.Position pos, int screenHeight) {
        return pos.y() < 0 ? screenHeight + pos.y() : pos.y();
    }

    private static void drawKey(net.minecraft.client.gui.GuiGraphics graphics, Minecraft client,
                                 int x, int y, int width, String label, boolean pressed, int accent) {
        Render2D.roundedRect(graphics, x, y, width, 18, 4, pressed ? accent : 0xD9151B26);
        Render2D.outline(graphics, x, y, width, 18, 4, 1, pressed ? ColorUtils.mulAlpha(accent, 0.9f) : 0x553F4A59);
        graphics.drawCenteredString(client.font, label, x + width / 2, y + 5,
                pressed ? 0xFF10151C : 0xFFE8ECF2);
    }

    private static void render(net.minecraft.client.gui.GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) return;

        int accent = ThemeManager.get().accent1();
        int text = ThemeManager.get().text();
        int muted = ThemeManager.get().muted();
        float hudScale = HudLayoutManager.get().hudScale();
        graphics.pose().pushMatrix();
        graphics.pose().translate(client.getWindow().getGuiScaledWidth() * 0.5f, client.getWindow().getGuiScaledHeight() * 0.5f);
        graphics.pose().scale(hudScale, hudScale);
        graphics.pose().translate(-client.getWindow().getGuiScaledWidth() * 0.5f, -client.getWindow().getGuiScaledHeight() * 0.5f);

        if (ModuleManager.get().get("crosshair_dot") instanceof CrosshairDotModule dot && dot.enabled()) {
            float centerX = client.getWindow().getGuiScaledWidth() * 0.5f;
            float centerY = client.getWindow().getGuiScaledHeight() * 0.5f;
            if (dot.square()) {
                float size = dot.radius() * 2.0f;
                if (dot.outline()) {
                    Render2D.rect(graphics, Math.round(centerX - dot.radius() - 1),
                            Math.round(centerY - dot.radius() - 1), Math.round(size + 2),
                            Math.round(size + 2), 0xFF000000);
                }
                Render2D.rect(graphics, Math.round(centerX - dot.radius()),
                        Math.round(centerY - dot.radius()), Math.round(size), Math.round(size), dot.color());
            } else {
                if (dot.outline()) Render2D.circle(graphics, centerX, centerY, dot.radius() + 1.0f, 0xFF000000);
                Render2D.circle(graphics, centerX, centerY, dot.radius(), dot.color());
            }
        }


        if (ModuleManager.get().get("target_ring") instanceof CrosshairTargetRingModule ring && ring.enabled()
                && client.crosshairPickEntity != null && client.crosshairPickEntity.isAlive()) {
            float centerX = client.getWindow().getGuiScaledWidth() * 0.5f;
            float centerY = client.getWindow().getGuiScaledHeight() * 0.5f;
            Render2D.ring(graphics, centerX, centerY, ring.radius(), ring.thickness(), ring.color());
        }

        if (ModuleManager.get().get("watermark") instanceof WatermarkModule watermark && watermark.enabled()) {
            String label = watermark.label();
            var pos = HudLayoutManager.get().position("watermark");
            boolean showIcon = watermark.icon();
            int textX = pos.x() + (showIcon ? 29 : 10);
            int width = client.font.width(label) + (showIcon ? 37 : 20);
            int height = 24;
            if (watermark.background()) {
                Render2D.shadow(graphics, pos.x(), pos.y(), width, height, 7, 0.55f);
                Render2D.roundedRect(graphics, pos.x(), pos.y(), width, height, 7, 0xD9101520);
                Render2D.outline(graphics, pos.x(), pos.y(), width, height, 7, 1, 0x403D4B60);
                Render2D.rect(graphics, pos.x() + 7, pos.y() + 2, Math.max(1, width - 14), 1, 0x18FFFFFF);
            }
            if (watermark.accentBar()) {
                Render2D.roundedRect(graphics, pos.x(), pos.y() + 5, 2, 14, 1, accent);
            }
            if (showIcon) {
                int iconX = pos.x() + 8;
                int iconY = pos.y() + 5;
                Render2D.circle(graphics, iconX + 7, iconY + 7, 7, 0xFF263448);
                Render2D.circle(graphics, iconX + 7, iconY + 7, 5, accent);
                graphics.drawString(client.font, "B", iconX + 4, iconY + 3, 0xFFFFFFFF, true);
            }
            graphics.drawString(client.font, label, textX, pos.y() + 8, text, true);
        }

        if (ModuleManager.get().get("fps") instanceof FpsModule fps && fps.enabled()) {
            String value = client.getFps() + " FPS";
            var pos = HudLayoutManager.get().position("fps");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 18, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 5, muted, false);
        }


        if (ModuleManager.get().get("fps_graph") instanceof FpsGraphModule graph && graph.enabled()) {
            PERFORMANCE.recordFrame(client.getFps());
            var pos = HudLayoutManager.get().position("fps_graph");
            int graphWidth = 160;
            int graphHeight = 48;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), graphWidth, graphHeight, 5, 0xB9151B26);
            graphics.drawString(client.font, "FPS", pos.x() + 6, pos.y() + 4, muted, false);
            graphics.drawString(client.font, Integer.toString(client.getFps()), pos.x() + 34, pos.y() + 4, text, false);
            graphics.drawString(client.font, String.format(java.util.Locale.ROOT, "%.1f ms", PERFORMANCE.averageFrameTimeMs()),
                    pos.x() + 82, pos.y() + 4, muted, false);
            graphics.drawString(client.font, "AVG " + PERFORMANCE.averageFps()
                    + "  MIN " + PERFORMANCE.minimumFps()
                    + "  MAX " + PERFORMANCE.maximumFps(), pos.x() + 6, pos.y() + 17, muted, false);
            for (int index = 0; index < PERFORMANCE.sampleCount(); index++) {
                int sample = PERFORMANCE.sampleAt(index);
                int barHeight = Math.max(1, Math.round(Math.min(240, sample) / 240.0f * 11.0f));
                int barX = pos.x() + 6 + index * 3;
                Render2D.rect(graphics, barX, pos.y() + 45 - barHeight, 2, barHeight, accent);
            }
        }

        if (ModuleManager.get().get("coordinates") instanceof CoordinatesModule coordinates && coordinates.enabled()) {
            var player = client.player;
            String value = "XYZ  " + player.getBlockX() + "  " + player.getBlockY() + "  " + player.getBlockZ();
            int width = client.font.width(value) + 16;
            var pos = HudLayoutManager.get().position("coordinates");
            int drawY = pos.y() < 0 ? client.getWindow().getGuiScaledHeight() + pos.y() : pos.y();
            Render2D.roundedRect(graphics, pos.x(), drawY, width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, drawY + 6, text, false);
        }
        if (ModuleManager.get().get("direction") instanceof DirectionModule direction && direction.enabled()) {
            String value = "Facing  " + client.player.getDirection().getName().toUpperCase(java.util.Locale.ROOT);
            var pos = HudLayoutManager.get().position("direction");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, text, false);
        }

        if (ModuleManager.get().get("biome") instanceof BiomeModule biome && biome.enabled()) {
            String biomeKey = client.level.getBiome(client.player.blockPosition()).unwrapKey()
                    .map(Object::toString).orElse("unknown");
            String biomeName = biomeKey.replaceAll("^.* / ", "").replace("]", "").replace("minecraft:", "").replace('_', ' ');
            String value = "Biome  " + biomeName;
            var pos = HudLayoutManager.get().position("biome");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("ping") instanceof PingModule ping && ping.enabled()) {
            var info = client.getConnection() == null ? null
                    : client.getConnection().getPlayerInfo(client.player.getUUID());
            String value = "Ping  " + (info == null ? "--" : info.getLatency() + " ms");
            var pos = HudLayoutManager.get().position("ping");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("speed") instanceof SpeedModule speed && speed.enabled()) {
            var movement = client.player.getDeltaMovement();
            double blocksPerSecond = Math.sqrt(movement.x * movement.x + movement.z * movement.z) * 20.0;
            String value = String.format(java.util.Locale.ROOT, "Speed  %.2f m/s", blocksPerSecond);
            var pos = HudLayoutManager.get().position("speed");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("keystrokes") instanceof KeystrokesModule keys && keys.enabled()) {
            var pos = HudLayoutManager.get().position("keystrokes");
            int kx = resolveX(pos, client.getWindow().getGuiScaledWidth());
            int ky = resolveY(pos, client.getWindow().getGuiScaledHeight());
            int tile = 18, gap = 3;
            drawKey(graphics, client, kx + tile + gap, ky, tile, "W", client.options.keyUp.isDown(), accent);
            drawKey(graphics, client, kx, ky + tile + gap, tile, "A", client.options.keyLeft.isDown(), accent);
            drawKey(graphics, client, kx + tile + gap, ky + tile + gap, tile, "S", client.options.keyDown.isDown(), accent);
            drawKey(graphics, client, kx + (tile + gap) * 2, ky + tile + gap, tile, "D", client.options.keyRight.isDown(), accent);
            if (keys.showSpace()) {
                Render2D.roundedRect(graphics, kx, ky + (tile + gap) * 2, tile * 3 + gap * 2, 10, 4,
                        client.options.keyJump.isDown() ? accent : 0xD9151B26);
                graphics.drawCenteredString(client.font, "SPACE", kx + (tile * 3 + gap * 2) / 2,
                        ky + (tile + gap) * 2 + 1, 0xFFF2F4F7);
            }
            if (keys.showMouse()) {
                boolean leftDown = org.lwjgl.glfw.GLFW.glfwGetMouseButton(client.getWindow().handle(), 0) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
                boolean rightDown = org.lwjgl.glfw.GLFW.glfwGetMouseButton(client.getWindow().handle(), 1) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
                int mouseY = ky + (tile + gap) * 2 + (keys.showSpace() ? 13 : 0);
                drawKey(graphics, client, kx, mouseY, 29, "LMB", leftDown, accent);
                drawKey(graphics, client, kx + 32, mouseY, 29, "RMB", rightDown, accent);
            }
        }

        if (ModuleManager.get().get("waypoints") instanceof WaypointsModule waypoints && waypoints.enabled()) {
            var nearest = WaypointManager.get().all().stream()
                    .filter(point -> point.dimension().equals(client.level.dimension().toString()))
                    .min(java.util.Comparator.comparingDouble(point -> {
                        double dx = point.x() + 0.5 - client.player.getX();
                        double dz = point.z() + 0.5 - client.player.getZ();
                        return dx * dx + dz * dz;
                    })).orElse(null);
            if (nearest != null) {
                double dx = nearest.x() + 0.5 - client.player.getX();
                double dz = nearest.z() + 0.5 - client.player.getZ();
                double distance = Math.sqrt(dx * dx + dz * dz);
                int panelX = client.getWindow().getGuiScaledWidth() - 190;
                int panelY = 8;
                Render2D.roundedRect(graphics, panelX, panelY, 180, waypoints.showCoordinates() ? 42 : 28, 7, 0xD9151B26);
                Render2D.roundedRect(graphics, panelX, panelY + 6, 2, 16, 1, accent);
                graphics.drawString(client.font, nearest.name(), panelX + 10, panelY + 6, text, false);
                graphics.drawString(client.font, String.format(java.util.Locale.ROOT, "%.1f m away", distance),
                        panelX + 10, panelY + 19, muted, false);
                if (waypoints.showCoordinates()) {
                    graphics.drawString(client.font, nearest.x() + "  " + nearest.y() + "  " + nearest.z(),
                            panelX + 10, panelY + 30, muted, false);
                }
            }
        }

        if (ModuleManager.get().get("cps") instanceof CpsModule cps && cps.enabled()) {
            var pos = HudLayoutManager.get().position("cps");
            int cpsX = resolveX(pos, client.getWindow().getGuiScaledWidth());
            String value = "LMB " + CpsModule.leftCps() + "   RMB " + CpsModule.rightCps();
            int width = client.font.width(value) + 18;
            int drawY = pos.y() < 0 ? client.getWindow().getGuiScaledHeight() + pos.y() : pos.y();
            Render2D.roundedRect(graphics, cpsX, drawY, width, 22, 6, 0xD9151B26);
            Render2D.roundedRect(graphics, cpsX + 6, drawY + 7, 3, 8, 1, accent);
            graphics.drawString(client.font, value, cpsX + 14, drawY + 7, text, false);
        }

        if (ModuleManager.get().get("compass") instanceof CompassModule compass && compass.enabled()) {
            var pos = HudLayoutManager.get().position("compass");
            int compassX = resolveX(pos, client.getWindow().getGuiScaledWidth());
            int compassY = resolveY(pos, client.getWindow().getGuiScaledHeight());
            float yaw = client.player.getYRot();
            int base = Math.floorMod(Math.round(yaw / 45.0f), 8);
            String[] points = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            Render2D.roundedRect(graphics, compassX, compassY, 180, 42, 7, 0xD9151B26);
            graphics.drawString(client.font, "COMPASS", compassX + 8, compassY + 5, muted, false);
            if (compass.showDegrees()) {
                graphics.drawString(client.font, String.format(java.util.Locale.ROOT, "%.1f°",
                        (yaw % 360.0f + 360.0f) % 360.0f), compassX + 132, compassY + 5, text, false);
            }
            Render2D.roundedRect(graphics, compassX + 8, compassY + 18, 164, 1, 1, 0x554B5665);
            for (int offset = -4; offset <= 4; offset++) {
                int pointIndex = Math.floorMod(base + offset, 8);
                int markerX = compassX + 90 + offset * 18;
                int color = offset == 0 ? accent : muted;
                graphics.drawCenteredString(client.font, points[pointIndex], markerX, compassY + 23, color);
                Render2D.roundedRect(graphics, markerX, compassY + 35, 1, offset == 0 ? 5 : 3, 1, color);
            }
            Render2D.roundedRect(graphics, compassX + 89, compassY + 17, 2, 3, 1, accent);
        }

        if (ModuleManager.get().get("inventory_preview") instanceof InventoryPreviewModule preview && preview.enabled()) {
            var pos = HudLayoutManager.get().position("inventory_preview");
            int inventoryX = resolveX(pos, client.getWindow().getGuiScaledWidth());
            int inventoryY = resolveY(pos, client.getWindow().getGuiScaledHeight());
            int slots = 9, slotSize = 20, panelWidth = slots * slotSize + 10;
            Render2D.roundedRect(graphics, inventoryX, inventoryY, panelWidth, 30, 7, 0xD9151B26);
            for (int slot = 0; slot < slots; slot++) {
                int slotX = inventoryX + 5 + slot * slotSize;
                boolean selected = client.player.getInventory().getSelectedSlot() == slot;
                Render2D.roundedRect(graphics, slotX, inventoryY + 5, 19, 19, 4,
                        selected ? ColorUtils.mulAlpha(accent, 0.48f) : 0x55353D49);
                var stack = client.player.getInventory().getItem(slot);
                if (!stack.isEmpty()) {
                    graphics.renderItem(stack, slotX + 1, inventoryY + 6);
                    graphics.renderItemDecorations(client.font, stack, slotX + 1, inventoryY + 6);
                }
            }
            if (preview.showArmor()) {
                int armorY = inventoryY + 34;
                var armorPieces = java.util.List.of(
                        client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD),
                        client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST),
                        client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS),
                        client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET));
                for (int i = 0; i < armorPieces.size(); i++) {
                    var stack = armorPieces.get(i);
                    int slotX = inventoryX + 5 + i * 22;
                    Render2D.roundedRect(graphics, slotX, armorY, 21, 21, 4, 0xD9151B26);
                    if (!stack.isEmpty()) {
                        graphics.renderItem(stack, slotX + 2, armorY + 2);
                        if (stack.isDamageableItem()) {
                            float remaining = 1.0f - stack.getDamageValue() / (float) stack.getMaxDamage();
                            Render2D.roundedRect(graphics, slotX + 3, armorY + 18, 15, 2, 1, 0xFF303640);
                            Render2D.roundedRect(graphics, slotX + 3, armorY + 18, 15 * remaining, 2, 1,
                                    remaining > 0.5f ? 0xFF58D68D : remaining > 0.25f ? 0xFFFFC45E : 0xFFFF6470);
                        }
                    }
                }
            }
        }

        if (ModuleManager.get().get("totem_counter") instanceof TotemCounterModule totems && totems.enabled()) {
            int count = 0;
            var inventory = client.player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                var stack = inventory.getItem(slot);
                if (stack.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) count += stack.getCount();
            }
            var offhandStack = client.player.getOffhandItem();
            if (offhandStack.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) count += offhandStack.getCount();
            String value = "Totems  " + count;
            var pos = HudLayoutManager.get().position("totem_counter");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("armor_status") instanceof ArmorStatusModule armor && armor.enabled()) {
            var pieces = java.util.List.of(
                    client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD),
                    client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST),
                    client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS),
                    client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET));
            StringBuilder value = new StringBuilder("Armor  ");
            boolean found = false;
            for (var stack : pieces) {
                if (stack.isEmpty()) continue;
                if (found) value.append("  ");
                int remaining = stack.getMaxDamage() - stack.getDamageValue();
                int percent = stack.getMaxDamage() <= 0 ? 100 : Math.round(remaining * 100f / stack.getMaxDamage());
                value.append(percent).append('%');
                found = true;
            }
            if (!found) value.append("--");
            String label = value.toString();
            var pos = HudLayoutManager.get().position("armor_status");
            int width = client.font.width(label) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, label, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("weather") instanceof WeatherModule weather && weather.enabled()) {
            String state = client.level.isThundering() ? (weather.shortLabel() ? "Storm" : "Thunder")
                    : client.level.isRaining() ? "Rain" : (weather.shortLabel() ? "Dry" : "Clear");
            String value = weather.shortLabel() ? state : "Weather  " + state;
            var pos = HudLayoutManager.get().position("weather");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("chunk") instanceof ChunkModule chunk && chunk.enabled()) {
            int chunkX = Math.floorDiv(client.player.getBlockX(), 16);
            int chunkZ = Math.floorDiv(client.player.getBlockZ(), 16);
            String value = chunk.showVertical()
                    ? "Chunk  " + chunkX + ", " + Math.floorDiv(client.player.getBlockY(), 16) + ", " + chunkZ
                    : "Chunk  " + chunkX + ", " + chunkZ;
            var pos = HudLayoutManager.get().position("chunk");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("dimension") instanceof DimensionModule dimension && dimension.enabled()) {
            String dimensionName = client.level.dimension() == net.minecraft.world.level.Level.OVERWORLD
                    ? (dimension.shortName() ? "OW" : "Overworld")
                    : client.level.dimension() == net.minecraft.world.level.Level.NETHER
                    ? (dimension.shortName() ? "Nether" : "Nether")
                    : client.level.dimension() == net.minecraft.world.level.Level.END
                    ? (dimension.shortName() ? "End" : "The End") : "Custom";
            String value = dimension.shortName() ? dimensionName : "Dimension  " + dimensionName;
            var pos = HudLayoutManager.get().position("dimension");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("potion_effects") instanceof PotionEffectsModule effects && effects.enabled()) {
            var pos = HudLayoutManager.get().position("potion_effects");
            int row = 0;
            for (var effect : client.player.getActiveEffects()) {
                if (row >= effects.maxRows()) break;
                String name = net.minecraft.network.chat.Component.translatable(effect.getDescriptionId()).getString();
                if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
                int ticks = effect.getDuration();
                String time = effect.isInfiniteDuration() ? "∞"
                        : String.format(java.util.Locale.ROOT, "%d:%02d", ticks / 1200, (ticks / 20) % 60);
                String value = name + "  " + time;
                int rowY = pos.y() + row * 23;
                int width = Math.max(112, client.font.width(value) + 22);
                Render2D.roundedRect(graphics, pos.x(), rowY, width, 20, 5, 0xD9151B26);
                Render2D.roundedRect(graphics, pos.x(), rowY + 5, 2, 10, 1, accent);
                graphics.drawString(client.font, name, pos.x() + 8, rowY + 6, text, false);
                graphics.drawString(client.font, time, pos.x() + width - client.font.width(time) - 8,
                        rowY + 6, muted, false);
                row++;
            }
            if (row == 0) {
                Render2D.roundedRect(graphics, pos.x(), pos.y(), 120, 20, 5, 0xD9151B26);
                graphics.drawString(client.font, "No active effects", pos.x() + 8, pos.y() + 6, muted, false);
            }
        }

        if (ModuleManager.get().get("held_item") instanceof HeldItemModule held && held.enabled()) {
            var stack = client.player.getMainHandItem();
            String value = stack.isEmpty() ? "Held Item  Empty" : "Held Item  " + stack.getHoverName().getString();
            if (!stack.isEmpty() && stack.isDamageableItem()) {
                int remaining = stack.getMaxDamage() - stack.getDamageValue();
                int percent = Math.round(remaining * 100f / stack.getMaxDamage());
                value += "  " + percent + "%";
            }
            var pos = HudLayoutManager.get().position("held_item");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("nearby_entities") instanceof NearbyEntitiesModule nearby && nearby.enabled()) {
            int count = client.level.getEntitiesOfClass(
                    net.minecraft.world.entity.LivingEntity.class,
                    client.player.getBoundingBox().inflate(32.0),
                    entity -> entity != client.player && entity.isAlive()
            ).size();
            String value = "Nearby  " + count;
            var pos = HudLayoutManager.get().position("nearby_entities");
            int width = client.font.width(value) + 16;
            Render2D.roundedRect(graphics, pos.x(), pos.y(), width, 20, 5, 0xB9151B26);
            graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 6, muted, false);
        }

        if (ModuleManager.get().get("target_info") instanceof TargetInfoModule target && target.enabled()) {
            var entity = client.crosshairPickEntity;
            if (entity != null && entity.isAlive()) {
                String name = entity.getName().getString();
                double distance = client.player.distanceTo(entity);
                StringBuilder label = new StringBuilder(name);
                if (target.showDistance()) label.append("  ").append(String.format(java.util.Locale.ROOT, "%.1f m", distance));
                if (target.showHealth() && entity instanceof net.minecraft.world.entity.LivingEntity living) {
                    label.append("  ").append(String.format(java.util.Locale.ROOT, "%.1f", living.getHealth()))
                            .append(" HP");
                }
                String value = label.toString();
                var pos = HudLayoutManager.get().position("target_info");
                int width = Math.max(120, client.font.width(value) + 16);
                int panelHeight = target.showHealth() && entity instanceof net.minecraft.world.entity.LivingEntity ? 26 : 20;
                Render2D.roundedRect(graphics, pos.x(), pos.y(), width, panelHeight, 5, 0xB9151B26);
                graphics.drawString(client.font, value, pos.x() + 8, pos.y() + 5, text, false);
                if (target.showHealth() && entity instanceof net.minecraft.world.entity.LivingEntity living) {
                    float health = Math.max(0f, Math.min(1f, living.getHealth() / Math.max(1f, living.getMaxHealth())));
                    Render2D.roundedRect(graphics, pos.x() + 8, pos.y() + 19, width - 16, 3, 1, 0x80333333);
                    Render2D.roundedRect(graphics, pos.x() + 8, pos.y() + 19, (width - 16) * health, 3, 1,
                            health > 0.5f ? 0xFF55D68B : health > 0.25f ? 0xFFFFC857 : 0xFFFF5C68);
                }
            }
        }

        if (ModuleManager.get().get("player_cards") instanceof PlayerCardsModule players && players.enabled()) {
            int cardX = client.getWindow().getGuiScaledWidth() - 148;
            int cardY = 42;
            int shown = 0;
            for (var other : client.level.players()) {
                if (other == client.player || !other.isAlive() || !client.player.hasLineOfSight(other)) continue;
                double distance = client.player.distanceTo(other);
                if (distance > players.maxDistance() || shown >= 5) continue;
                String name = other.getName().getString();
                String detail = String.format(java.util.Locale.ROOT, "%.1fm", distance);
                int rowY = cardY + shown * 30;
                Render2D.roundedRect(graphics, cardX, rowY, 138, 25, 6, 0xD9151922);
                Render2D.roundedRect(graphics, cardX, rowY, 2, 25, 1, accent);
                graphics.drawString(client.font, name, cardX + 9, rowY + 4, text, false);
                if (players.showHealth()) {
                    float health = Math.max(0f, Math.min(1f, other.getHealth() / Math.max(1f, other.getMaxHealth())));
                    graphics.drawString(client.font, detail + "  " + Math.round(other.getHealth()) + " HP", cardX + 9, rowY + 14, muted, false);
                    Render2D.roundedRect(graphics, cardX + 91, rowY + 18, 38, 3, 1, 0xFF303640);
                    Render2D.roundedRect(graphics, cardX + 91, rowY + 18, 38 * health, 3, 1, health > 0.5f ? 0xFF55D68B : 0xFFFFB35C);
                } else {
                    graphics.drawString(client.font, detail, cardX + 9, rowY + 14, muted, false);
                }
                shown++;
            }
        }
        graphics.pose().popMatrix();
    }
}
