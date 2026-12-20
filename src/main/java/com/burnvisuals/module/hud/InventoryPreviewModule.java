package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Renders a compact, read-only preview of the player's hotbar and armour. */
public final class InventoryPreviewModule extends Module {
    private final Setting.BooleanValue showArmor = add(new Setting.BooleanValue("inventory_preview_armor", true));

    public InventoryPreviewModule() {
        super("inventory_preview", Category.HUD, 0);
        setEnabled(true);
    }

    public boolean showArmor() { return showArmor.get(); }
}
