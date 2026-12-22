BurnVisuals fonts
=================

The UI font is "Inter" (SIL Open Font License 1.1, see assets/burnvisuals/font/OFL.txt),
a clean sans-serif close to the system UI fonts of modern desktop clients. It contains
Basic Latin and the full Cyrillic block, so Russian text renders correctly.

It is registered as the Minecraft font "burnvisuals:ui" (assets/burnvisuals/font/ui.json);
Minecraft rasterises the outlines itself, so text stays sharp at every GUI scale.
Glyphs missing from the font fall back to the vanilla font.

Tuning: edit "size", "shift" and "oversample" in assets/burnvisuals/font/ui.json.
