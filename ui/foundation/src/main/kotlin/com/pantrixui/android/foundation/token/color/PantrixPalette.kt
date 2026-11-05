package com.pantrixui.android.foundation.token.color

import androidx.compose.ui.graphics.Color

/**
 * The raw colour scales the colour sets are drawn from. A set's roles pick their shades from here; components read
 * the roles, never these.
 */
@Suppress("MagicNumber")
public data object PantrixPalette {
    // --- neutrals ---------------------------------------------------------

    /** Cool grey with a blue cast: the default `neutral`, and the surfaces, text and lines. */
    public val Slate: PantrixColorScale = scale(
        0xF8FAFC,
        0xF1F5F9,
        0xE2E8F0,
        0xCBD5E1,
        0x94A3B8,
        0x64748B,
        0x475569,
        0x334155,
        0x1E293B,
        0x0F172A,
        0x020617
    )

    /** Neutral grey with a faint warm cast. */
    public val Zinc: PantrixColorScale = scale(
        0xFAFAFA,
        0xF4F4F5,
        0xE4E4E7,
        0xD4D4D8,
        0xA1A1AA,
        0x71717A,
        0x52525B,
        0x3F3F46,
        0x27272A,
        0x18181B,
        0x09090B
    )

    /** Pure achromatic grey. */
    public val Neutral: PantrixColorScale = scale(
        0xFAFAFA,
        0xF5F5F5,
        0xE5E5E5,
        0xD4D4D4,
        0xA3A3A3,
        0x737373,
        0x525252,
        0x404040,
        0x262626,
        0x171717,
        0x0A0A0A
    )

    // --- warm -------------------------------------------------------------

    /** The default `danger`. */
    public val Red: PantrixColorScale = scale(
        0xFEF2F2,
        0xFEE2E2,
        0xFECACA,
        0xFCA5A5,
        0xF87171,
        0xEF4444,
        0xDC2626,
        0xB91C1C,
        0x991B1B,
        0x7F1D1D,
        0x450A0A
    )

    /** Orange, between red and amber: the chart's second colour. */
    public val Orange: PantrixColorScale = scale(
        0xFFF7ED,
        0xFFEDD5,
        0xFED7AA,
        0xFDBA74,
        0xFB923C,
        0xF97316,
        0xEA580C,
        0xC2410C,
        0x9A3412,
        0x7C2D12,
        0x431407
    )

    /** The default `warning`. */
    public val Amber: PantrixColorScale = scale(
        0xFFFBEB,
        0xFEF3C7,
        0xFDE68A,
        0xFCD34D,
        0xFBBF24,
        0xF59E0B,
        0xD97706,
        0xB45309,
        0x92400E,
        0x78350F,
        0x451A03
    )

    /** Yellow, lighter than amber. No role and no chart colour takes it by default. */
    public val Yellow: PantrixColorScale = scale(
        0xFEFCE8,
        0xFEF9C3,
        0xFEF08A,
        0xFDE047,
        0xFACC15,
        0xEAB308,
        0xCA8A04,
        0xA16207,
        0x854D0E,
        0x713F12,
        0x422006
    )

    // --- green ------------------------------------------------------------

    /** The default `success`. */
    public val Green: PantrixColorScale = scale(
        0xF0FDF4,
        0xDCFCE7,
        0xBBF7D0,
        0x86EFAC,
        0x4ADE80,
        0x22C55E,
        0x16A34A,
        0x15803D,
        0x166534,
        0x14532D,
        0x052E16
    )

    /** A green with a blue cast: the chart's third colour. */
    public val Emerald: PantrixColorScale = scale(
        0xECFDF5,
        0xD1FAE5,
        0xA7F3D0,
        0x6EE7B7,
        0x34D399,
        0x10B981,
        0x059669,
        0x047857,
        0x065F46,
        0x064E3B,
        0x022C22
    )

    /** A blue-green between emerald and cyan: one of the chart's colours. */
    public val Teal: PantrixColorScale = scale(
        0xF0FDFA,
        0xCCFBF1,
        0x99F6E4,
        0x5EEAD4,
        0x2DD4BF,
        0x14B8A6,
        0x0D9488,
        0x0F766E,
        0x115E59,
        0x134E4A,
        0x042F2E
    )

    // --- blue -------------------------------------------------------------

    /** The default `info`. */
    public val Cyan: PantrixColorScale = scale(
        0xECFEFF,
        0xCFFAFE,
        0xA5F3FC,
        0x67E8F9,
        0x22D3EE,
        0x06B6D4,
        0x0891B2,
        0x0E7490,
        0x155E75,
        0x164E63,
        0x083344
    )

    /** A light blue between cyan and blue: the chart's last colour. */
    public val Sky: PantrixColorScale = scale(
        0xF0F9FF,
        0xE0F2FE,
        0xBAE6FD,
        0x7DD3FC,
        0x38BDF8,
        0x0EA5E9,
        0x0284C7,
        0x0369A1,
        0x075985,
        0x0C4A6E,
        0x082F49
    )

    /** The default `primary` and `focusRing`. */
    public val Blue: PantrixColorScale = scale(
        0xEFF6FF,
        0xDBEAFE,
        0xBFDBFE,
        0x93C5FD,
        0x60A5FA,
        0x3B82F6,
        0x2563EB,
        0x1D4ED8,
        0x1E40AF,
        0x1E3A8A,
        0x172554
    )

    /** A deep blue with a violet cast: one of the chart's colours. */
    public val Indigo: PantrixColorScale = scale(
        0xEEF2FF,
        0xE0E7FF,
        0xC7D2FE,
        0xA5B4FC,
        0x818CF8,
        0x6366F1,
        0x4F46E5,
        0x4338CA,
        0x3730A3,
        0x312E81,
        0x1E1B4B
    )

    // --- purple / pink ----------------------------------------------------

    /** A blue purple. No role and no chart colour takes it by default. */
    public val Violet: PantrixColorScale = scale(
        0xF5F3FF,
        0xEDE9FE,
        0xDDD6FE,
        0xC4B5FD,
        0xA78BFA,
        0x8B5CF6,
        0x7C3AED,
        0x6D28D9,
        0x5B21B6,
        0x4C1D95,
        0x2E1065
    )

    /** A purple between violet and pink. No role and no chart colour takes it by default. */
    public val Purple: PantrixColorScale = scale(
        0xFAF5FF,
        0xF3E8FF,
        0xE9D5FF,
        0xD8B4FE,
        0xC084FC,
        0xA855F7,
        0x9333EA,
        0x7E22CE,
        0x6B21A8,
        0x581C87,
        0x3B0764
    )

    /** Pink: one of the chart's colours. */
    public val Pink: PantrixColorScale = scale(
        0xFDF2F8,
        0xFCE7F3,
        0xFBCFE8,
        0xF9A8D4,
        0xF472B6,
        0xEC4899,
        0xDB2777,
        0xBE185D,
        0x9D174D,
        0x831843,
        0x500724
    )

    /** A pink red: one of the chart's colours. */
    public val Rose: PantrixColorScale = scale(
        0xFFF1F2,
        0xFFE4E6,
        0xFECDD3,
        0xFDA4AF,
        0xFB7185,
        0xF43F5E,
        0xE11D48,
        0xBE123C,
        0x9F1239,
        0x881337,
        0x4C0519
    )

    /** Every scale defined here, by the name of its property: for a catalogue and for tests. */
    public val all: Map<String, PantrixColorScale> =
        mapOf(
            "Slate" to Slate,
            "Zinc" to Zinc,
            "Neutral" to Neutral,
            "Red" to Red,
            "Orange" to Orange,
            "Amber" to Amber,
            "Yellow" to Yellow,
            "Green" to Green,
            "Emerald" to Emerald,
            "Teal" to Teal,
            "Cyan" to Cyan,
            "Sky" to Sky,
            "Blue" to Blue,
            "Indigo" to Indigo,
            "Violet" to Violet,
            "Purple" to Purple,
            "Pink" to Pink,
            "Rose" to Rose
        )

    private fun scale(
        s50: Long,
        s100: Long,
        s200: Long,
        s300: Long,
        s400: Long,
        s500: Long,
        s600: Long,
        s700: Long,
        s800: Long,
        s900: Long,
        s950: Long
    ): PantrixColorScale {
        return PantrixColorScale(
            shade50 = opaque(rgb = s50),
            shade100 = opaque(rgb = s100),
            shade200 = opaque(rgb = s200),
            shade300 = opaque(rgb = s300),
            shade400 = opaque(rgb = s400),
            shade500 = opaque(rgb = s500),
            shade600 = opaque(rgb = s600),
            shade700 = opaque(rgb = s700),
            shade800 = opaque(rgb = s800),
            shade900 = opaque(rgb = s900),
            shade950 = opaque(rgb = s950)
        )
    }

    private fun opaque(rgb: Long): Color = Color(rgb or 0xFF000000L)
}
