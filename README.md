# BurnVisuals

Client-side visual & HUD enhancement mod for **Minecraft 1.21.11 (Fabric)**, inspired by ReallyVisuals and tailored for ReallyWorld.
100% legit: no combat, movement or packet cheats, and nothing is rendered through walls.

- Minecraft `1.21.11`, Fabric Loader `0.18.1`, Fabric API `0.139.4+1.21.11`
- Java 21, Fabric Loom `1.14`, official Mojang mappings
- Bilingual UI (EN / RU), themeable HUD, bundled config manager

## Build

Windows: `gradlew.bat build`
Linux / macOS: `./gradlew build`

The mod jar is written to `build/libs/`. Every push to `main` is also built by GitHub Actions
(Actions tab, "Build BurnVisuals", artifact `BurnVisuals-jar`). Pushing a tag like `v1.0.0` publishes a GitHub Release with the jar.

`python build_and_zip.py` (or `make_source_zip.bat`) packages the clean source plus Gradle Wrapper into `BurnVisuals-1.21.11-Project.zip`.

## Development status

| Phase | Contents | Status |
|-------|----------|--------|
| 1 | Build system, wrapper, CI, event bus, EN/RU language engine, theme engine, config manager | done |
| 2 | Render2D/Render3D, Cyrillic font renderer | planned |
| 3 | Module + setting system, ClickGUI, color picker, HUD editor, radial menu | planned |
| 4 | HUD modules and visual/player modules (incl. FreeLook) | planned |
| 5 | World modules, utilities, mixins, full EN/RU translation files | planned |

Note: no custom GLSL shaders are used. Rounded corners, glow and blur-style effects are drawn with the vanilla GUI renderer.
