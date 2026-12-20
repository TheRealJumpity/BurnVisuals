package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays remaining durability for equipped armour pieces. */
public final class ArmorStatusModule extends Module {
    public ArmorStatusModule() {
        super("armor_status", Category.HUD, 0);
        setEnabled(true);
    }
}
