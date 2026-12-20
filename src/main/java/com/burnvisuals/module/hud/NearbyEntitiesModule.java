package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the number of living entities within a short radius. */
public final class NearbyEntitiesModule extends Module {
    public NearbyEntitiesModule() {
        super("nearby_entities", Category.HUD, 0);
        setEnabled(true);
    }
}
