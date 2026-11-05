package com.pantrixui.android.foundation.token.typography

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The type scale as it is built: each role's weight, size, line height and tracking, and the family it is set in. A
 * role that changes changes every text in it, on every screen: the numbers are held here, one by one.
 */
class TypeScaleTest {
    @Test
    fun each_role_has_its_weight_its_size_its_line_height_and_its_tracking() {
        val scale = buildPantrixTypography()
        val expected = mapOf(
            "display" to role(FontWeight.Bold, size = 36, lineHeight = 42, tracking = -0.75f),
            "headline" to role(FontWeight.Bold, size = 28, lineHeight = 34, tracking = -0.5f),
            "title" to role(FontWeight.SemiBold, size = 22, lineHeight = 28, tracking = -0.2f),
            "callout" to role(FontWeight.Medium, size = 18, lineHeight = 26),
            "body" to role(FontWeight.Medium, size = 16, lineHeight = 24),
            "label" to role(FontWeight.Medium, size = 14, lineHeight = 20),
            "footnote" to role(FontWeight.Medium, size = 12, lineHeight = 16),
            "caption" to role(FontWeight.Medium, size = 11, lineHeight = 14, tracking = 0.1f),
            "code" to role(FontWeight.Medium, size = 14, lineHeight = 20)
        )
        assertEquals(expected, scale.roles().mapValues { (_, style) -> style.asRole() })
    }

    /** Largest to smallest, as the scale says of itself: no role is larger than the one before it. */
    @Test
    fun the_roles_go_from_the_largest_to_the_smallest() {
        val sizes = buildPantrixTypography().roles().filterKeys { it != "code" }.values.map { it.fontSize.value }
        assertEquals(sizes.sortedDescending(), sizes)
        assertTrue(sizes.toSet().size == sizes.size, "two roles are one size: $sizes")
    }

    /** A brand keeps the scale and changes the face: its heading family for the three headings, its mono for code. */
    @Test
    fun headings_are_set_in_the_heading_family_and_code_in_the_mono_family() {
        val scale = buildPantrixTypography(
            fontFamily = FontFamily.SansSerif,
            headingFontFamily = FontFamily.Serif,
            monoFamily = FontFamily.Cursive
        )
        val expected = mapOf(
            "display" to FontFamily.Serif,
            "headline" to FontFamily.Serif,
            "title" to FontFamily.Serif,
            "callout" to FontFamily.SansSerif,
            "body" to FontFamily.SansSerif,
            "label" to FontFamily.SansSerif,
            "footnote" to FontFamily.SansSerif,
            "caption" to FontFamily.SansSerif,
            "code" to FontFamily.Cursive
        )
        assertEquals(expected, scale.roles().mapValues { (_, style) -> style.fontFamily })
        // Given one family, the headings are set in it too, and code in the system's monospace.
        val plain = buildPantrixTypography(fontFamily = FontFamily.Serif).roles()
        val one = expected.mapValues { (role, _) -> if (role == "code") FontFamily.Monospace else FontFamily.Serif }
        assertEquals(one, plain.mapValues { (_, style) -> style.fontFamily })
    }
}

/** What the scale sets of a role, in sp. */
private data class Role(
    val weight: FontWeight,
    val size: Int,
    val lineHeight: Int,
    val tracking: Float
)

/** A role as the scale is expected to set it. The tracking goes through a unit, as the scale's own does. */
private fun role(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    tracking: Float = 0f
): Role = Role(weight, size, lineHeight, tracking.sp.value)

private fun TextStyle.asRole(): Role = Role(
    weight = fontWeight ?: FontWeight.Normal,
    size = fontSize.value.toInt(),
    lineHeight = lineHeight.value.toInt(),
    tracking = letterSpacing.value
)

/** The nine roles by their names, in the order the scale declares them. */
private fun PantrixTypography.roles(): Map<String, TextStyle> = mapOf(
    "display" to display,
    "headline" to headline,
    "title" to title,
    "callout" to callout,
    "body" to body,
    "label" to label,
    "footnote" to footnote,
    "caption" to caption,
    "code" to code
)
