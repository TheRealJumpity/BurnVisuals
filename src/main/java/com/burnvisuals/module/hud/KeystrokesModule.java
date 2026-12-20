package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** On-screen keyboard and mouse input display. */
public final class KeystrokesModule extends Module {
    private final Setting.BooleanValue showMouse = add(new Setting.BooleanValue("keystrokes_mouse", true));
    private final Setting.BooleanValue showSpace = add(new Setting.BooleanValue("keystrokes_space", true));

    public KeystrokesModule() {
        super("keystrokes", Category.HUD, 0);
        setEnabled(true);
    }

    public boolean showMouse() { return showMouse.get(); }
    public boolean showSpace() { return showSpace.get(); }
}
