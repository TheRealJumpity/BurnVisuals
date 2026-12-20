package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the number of totems in the player's inventory. */
public final class TotemCounterModule extends Module {
    public TotemCounterModule() {
        super("totem_counter", Category.HUD, 0);
        setEnabled(true);
    }
}
