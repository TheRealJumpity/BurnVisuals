package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Shows information about the entity currently under the crosshair. */
public final class TargetInfoModule extends Module {
    public TargetInfoModule() {
        super("target_info", Category.HUD, 0);
        setEnabled(true);
    }
}
