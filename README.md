# BurnVisuals

Client-side visual and HUD enhancement mod for **Minecraft 1.21.11 (Fabric)**, inspired by ReallyVisuals and tailored for ReallyWorld.

- Minecraft `1.21.11`, Fabric Loader `0.18.1`, Fabric API `0.139.4+1.21.11`
- Java 21, Fabric Loom 1.14, official Mojang mappings
- English / Russian language manager and persistent JSON configurations
- Vanilla-renderer 2D/3D drawing utilities
- Module and setting foundation, Right Shift ClickGUI, draggable persistent HUD editor

## Build

Windows: `gradlew.bat build`

Linux / macOS: `./gradlew build`

The mod jar is written to `build/libs/`. GitHub Actions builds pushes to `main`; use the Actions tab to download the `BurnVisuals-jar` artifact.

Run `python build_and_zip.py` (or `make_source_zip.bat`) to package the source and Gradle Wrapper.

## Development status

| Phase | Contents | Status |
|---|---|---|
| 1 | Build system, wrapper, CI, event bus, language engine, theme engine, config manager | Implemented |
| 2 | Render2D, Render3D, font renderer | Implemented; vanilla GUI renderer, no custom GLSL |
| 3 | Module/setting foundation, ClickGUI, language toggle, HUD editor preview | Implemented; module settings editor connected to ClickGUI |
| 4 | HUD and visual/player modules | Watermark, FPS, Coordinates, Direction, Biome, Ping, Speed, Totem Counter, Armor Status, Potion Effects, Held Item, Nearby Entities and Target Info HUD widgets; persistent draggable layouts; configurable Crosshair Dot visual with saved size, shape and colour settings |
| 5 | World and utility modules, client mixin integration, complete EN/RU translations | Implemented; Weather, Chunk Coordinates and Dimension HUD modules with configurable display formats; target name and distance HUD; screen-transition event bridge; World Time and Light Level intentionally excluded |
| 6 | Target feedback and crosshair visuals | Implemented; configurable target ring, target health readout and health bar, saved settings, EN/RU translations |
| 7 | Module keybinds and input customization | Implemented; assignable per-module toggle keys, live keybind capture in module settings, Backspace clears a binding, keybinds work during gameplay, shared-key warnings, restoring module default bindings, a one-click HUD layout reset, and toggleable 4-pixel grid snapping |
| 8 | Performance HUD and monitoring | Implemented; rolling FPS graph, live/average/minimum/maximum FPS, average frame time in milliseconds, HUD editor placement, and English/Russian translations |
| 9 | Visual module polish and customization | In progress; redesigned compact watermark with monogram icon, refined panel, optional background/accent/icon controls, optional dark crosshair-dot outline, and English/Russian settings |

## Visual suite expansion

The current rebuild adds a larger set of usable client features:

- **Input HUD:** live WASD / jump indicators and left/right mouse CPS.
- **Inventory HUD:** live hotbar item preview, selected-slot highlight and armour row with durability bars.
- **Compass:** directional strip with optional heading degrees.
- **Effects HUD:** active effect names, amplifier levels and remaining durations, with configurable row count.
- **World presentation:** animated, depth-tested jump circles that remain occluded by terrain.
- **Camera:** configurable zoom on the C key, restoring the user's original FOV when disabled.
- **Waypoints:** up to 32 named local coordinates, persistent per-config storage and nearest-waypoint distance display.
- **Visual Studio:** six built-in palettes, animated accent modes, GUI scale and adjustable entrance speed.
- **Config manager:** create, save, load and delete local profiles from the ClickGUI.

The HUD editor includes the new draggable widgets. Theme Studio, Configs and Waypoints have dedicated screens. These features are being built and verified in the visual-suite rebuild pull request.

## Safety scope

BurnVisuals is intended for client-side presentation and quality-of-life features. It does not implement combat automation, reach modification, packet manipulation, or rendering entities through opaque blocks.
