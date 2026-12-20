package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Shows information about the entity currently under the crosshair. */
public final class TargetInfoModule extends Module {
    private final Setting.BooleanValue showDistance = add(new Setting.BooleanValue("target_info_distance", true));
    private final Setting.BooleanValue showHealth = add(new Setting.BooleanValue("target_info_health", true));

    public TargetInfoModule() {
        super("target_info", Category.HUD, 0);
        setEnabled(true);
    }

    public boolean showDistance() { return showDistance.get(); }
    public boolean showHealth() { return showHealth.get(); }
}
