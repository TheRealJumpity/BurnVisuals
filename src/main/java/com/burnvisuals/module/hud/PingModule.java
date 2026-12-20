package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the local player's server-reported latency. */
public final class PingModule extends Module {
    public PingModule() {
        super("ping", Category.HUD, 0);
        setEnabled(true);
    }
}
