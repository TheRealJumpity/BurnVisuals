package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleIds;

/** Displays the client's current frame rate. */
public final class FpsModule extends Module {
    public FpsModule() {
        super("fps", Category.HUD, 0);
        setEnabled(true);
    }
}
