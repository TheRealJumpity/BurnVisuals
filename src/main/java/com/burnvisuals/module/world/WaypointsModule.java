package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Shows the nearest saved waypoint as a compact on-screen navigation card. */
public final class WaypointsModule extends Module {
    private final Setting.BooleanValue showCoordinates = add(new Setting.BooleanValue("waypoints_coordinates", true));

    public WaypointsModule() {
        super("waypoints", Category.UTILITIES, 0);
        setEnabled(true);
    }

    public boolean showCoordinates() { return showCoordinates.get(); }
}
