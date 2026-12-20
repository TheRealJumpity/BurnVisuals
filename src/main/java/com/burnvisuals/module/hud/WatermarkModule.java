package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleIds;
import com.burnvisuals.module.setting.Setting;

/** Small client-side identity label. */
public final class WatermarkModule extends Module {
    private final Setting.TextValue label = add(new Setting.TextValue("label", "BurnVisuals", 24));

    public WatermarkModule() {
        super(ModuleIds.WATERMARK, Category.HUD, 0);
        setEnabled(true);
    }

    public String label() { return label.get(); }
}
