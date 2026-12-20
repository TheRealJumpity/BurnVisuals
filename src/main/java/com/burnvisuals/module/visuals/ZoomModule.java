package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleIds;
import com.burnvisuals.module.setting.Setting;
import net.minecraft.client.Minecraft;

/** Temporary client camera zoom with the original FOV restored on disable. */
public final class ZoomModule extends Module {
    private final Setting.NumberValue zoomFov = add(new Setting.NumberValue("zoom_fov", 30, 15, 70, 1));
    private int previousFov = -1;

    public ZoomModule() { super(ModuleIds.ZOOM, Category.VISUALS, org.lwjgl.glfw.GLFW.GLFW_KEY_C); }

    public int zoomFov() { return zoomFov.get().intValue(); }

    @Override protected void onEnable() {
        var option = Minecraft.getInstance().options.fov();
        previousFov = option.get();
        option.set(zoomFov());
    }

    @Override public void onTick() {
        Minecraft.getInstance().options.fov().set(zoomFov());
    }

    @Override protected void onDisable() {
        if (previousFov >= 0) Minecraft.getInstance().options.fov().set(previousFov);
        previousFov = -1;
    }
}
