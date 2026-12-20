BurnVisuals fonts
=================

Phase 2 adds the bundled UI font here (a pixel-style, Minecraft-like font with
full Basic Latin + Cyrillic coverage, licensed for redistribution).

If the bundled font file is missing or cannot be loaded, BurnVisuals falls back
to a system font that contains Cyrillic glyphs, in this order:
  1. Segoe UI        (Windows)
  2. Arial Unicode MS / Arial
  3. DejaVu Sans     (Linux)
  4. Helvetica Neue  (macOS)
