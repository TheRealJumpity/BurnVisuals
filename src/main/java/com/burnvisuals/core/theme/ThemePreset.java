package com.burnvisuals.core.theme;

/** Built-in colour palettes. Colours are packed ARGB. */
public enum ThemePreset {
    BURN_EMBER("theme.preset.burn_ember", 0xFFFF7A18, 0xFFDC143C, 0xE6141012, 0xFF241714, 0xFF4A2A22, 0xFFFFF1E8, 0xFFB59B8F),
    CYBER_VIOLET("theme.preset.cyber_violet", 0xFF9B5DE5, 0xFF00F5D4, 0xE60F0D17, 0xFF1A1626, 0xFF3A2F5C, 0xFFF2EEFF, 0xFF9C94B8),
    ARCTIC_ICE("theme.preset.arctic_ice", 0xFF4CC9F0, 0xFFFFFFFF, 0xE60C131A, 0xFF14202B, 0xFF2B4458, 0xFFEAF7FF, 0xFF8FA9BA),
    TOXIC_MINT("theme.preset.toxic_mint", 0xFF2ECC71, 0xFFB6FF3B, 0xE60C1511, 0xFF13211A, 0xFF275038, 0xFFEFFFF4, 0xFF8BB09A),
    MIDNIGHT_MONO("theme.preset.midnight_mono", 0xFF3A4556, 0xFFC0C6D0, 0xE60E0F12, 0xFF181A1F, 0xFF343944, 0xFFEDEFF3, 0xFF8A909C),
    CHERRY_BLOSSOM("theme.preset.cherry_blossom", 0xFFFF7EB6, 0xFFFFFFFF, 0xE6171015, 0xFF241823, 0xFF553049, 0xFFFFEEF6, 0xFFB898AB);

    private final String langKey;
    private final int accent1;
    private final int accent2;
    private final int background;
    private final int header;
    private final int border;
    private final int text;
    private final int muted;

    ThemePreset(String langKey, int accent1, int accent2, int background, int header, int border, int text, int muted) {
        this.langKey = langKey;
        this.accent1 = accent1;
        this.accent2 = accent2;
        this.background = background;
        this.header = header;
        this.border = border;
        this.text = text;
        this.muted = muted;
    }

    public String langKey() {
        return langKey;
    }

    public int accent1() {
        return accent1;
    }

    public int accent2() {
        return accent2;
    }

    public int background() {
        return background;
    }

    public int header() {
        return header;
    }

    public int border() {
        return border;
    }

    public int text() {
        return text;
    }

    public int muted() {
        return muted;
    }
}
