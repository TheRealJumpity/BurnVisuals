package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleIds;
import com.burnvisuals.module.setting.Setting;

/** Small client-side identity label. */
public final class WatermarkModule extends Module {
    private final Setting.TextValue label = add(new Setting.TextValue("label", "BurnVisuals", 24));
    private final Setting.BooleanValue background = add(new Setting.BooleanValue("watermark_background", true));
    private final Setting.BooleanValue accentBar = add(new Setting.BooleanValue("watermark_accent_bar", true));
    private final Setting.BooleanValue icon = add(new Setting.BooleanValue("watermark_icon", true));

    public WatermarkModule() {
        super(ModuleIds.WATERMARK, Category.HUD, 0);
        setEnabled(true);
    }

    public String label() { return label.get(); }
    public boolean background() { return background.get(); }
    public boolean accentBar() { return accentBar.get(); }
    public boolean icon() { return icon.get(); }
}
