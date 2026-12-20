package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the currently held item's name and durability when applicable. */
public final class HeldItemModule extends Module {
    public HeldItemModule() {
        super("held_item", Category.HUD, 0);
        setEnabled(true);
    }
}
