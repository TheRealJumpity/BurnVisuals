package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays a compact rolling graph of recent client FPS samples. */
public final class FpsGraphModule extends Module {
    public FpsGraphModule() {
        super("fps_graph", Category.HUD, 0);
        setEnabled(false);
    }
}
