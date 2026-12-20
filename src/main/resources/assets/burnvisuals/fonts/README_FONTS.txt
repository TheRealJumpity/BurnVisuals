BurnVisuals fonts
=================

The UI font is "Pixelify Sans" (SIL Open Font License 1.1, see
assets/burnvisuals/font/OFL.txt). It contains Basic Latin and the full
Cyrillic block, so Russian text renders correctly.

How it is used
--------------
The font is registered as the Minecraft font "burnvisuals:ui"
(assets/burnvisuals/font/ui.json). Minecraft bakes the TrueType outlines into
its own glyph atlas at load time, so text stays sharp at every GUI scale.
Glyphs missing from the TTF fall back to the vanilla font (reference provider).

Tuning
------
Open assets/burnvisuals/font/ui.json and change "size" (glyph height in GUI
pixels), "shift" ([x, y] offset) or "oversample" (sharpness) to taste.

Swapping the font
-----------------
Replace assets/burnvisuals/font/pixelify.ttf with another TTF that contains
Cyrillic glyphs (keep the file name, or edit "file" in ui.json). In the mod you
can also turn the custom font off (falls back to the vanilla font) from the
Theme tab.
