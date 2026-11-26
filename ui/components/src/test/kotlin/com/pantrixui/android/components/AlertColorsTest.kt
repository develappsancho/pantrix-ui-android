package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.container.alert.AlertColors
import com.pantrixui.android.components.container.alert.AlertStyle
import com.pantrixui.android.components.container.alert.AlertTone
import com.pantrixui.android.components.container.alert.AlertVariant
import com.pantrixui.android.components.container.alert.PantrixAlert
import com.pantrixui.android.components.container.alert.orToneOf
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * An alert's colours. Its tone names the role they come from and its variant says which of them it is drawn in; one
 * that is set is drawn on its part of the alert and on no other, and one that is left out stays the tone's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AlertColorsTest {
    /** A filled alert is its role's container and what is paired with it; an outlined one has no fill of its own. */
    @Test
    fun the_tone_names_the_role_and_the_variant_what_is_drawn_in_it() = runComposeUiTest {
        val drawn = mutableMapOf<Pair<AlertTone, AlertVariant>, AlertColors>()
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: AlertColors? = null
                AlertTone.entries.forEach { tone ->
                    AlertVariant.entries.forEach { variant -> drawn[tone to variant] = nothing.orToneOf(tone, variant) }
                }
            }
        }
        assertEquals(AlertTone.entries.size * AlertVariant.entries.size, drawn.size)
        assertEquals(AlertTone.entries.toSet(), TOLD_APART.byTone().keys, "a tone is not looked at")
        TOLD_APART.byTone().forEach { (tone, role) ->
            val filled = AlertColors(container = role.container, content = role.onContainer, accent = role.color)
            assertEquals(filled, drawn[tone to AlertVariant.Soft], "$tone, soft")
            assertEquals(filled, drawn[tone to AlertVariant.Accent], "$tone, accented")
            // No fill, and so no colour for what it holds: a text there is a text on what the alert stands on.
            val edged = AlertColors(Color.Transparent, Color.Unspecified, accent = role.color, border = role.color)
            assertEquals(edged, drawn[tone to AlertVariant.Outline], "$tone, outlined")
        }
    }

    @Test
    fun the_dark_theme_s_roles_are_the_ones_read_in_the_dark() = runComposeUiTest {
        lateinit var dark: AlertColors
        setContent {
            TestTheme(dark = true) {
                val nothing: AlertColors? = null
                dark = nothing.orToneOf(AlertTone.Warning, AlertVariant.Soft)
            }
        }
        val role = PantrixColors.Dark.warning
        assertEquals(AlertColors(role.container, role.onContainer, role.color), dark)
    }

    @Test
    fun a_colour_that_is_set_is_used_and_one_that_is_left_out_stays_the_tone_s() = runComposeUiTest {
        lateinit var empty: AlertColors
        lateinit var changed: List<AlertColors>
        lateinit var all: AlertColors
        setContent {
            TestTheme(colors = TOLD_APART) {
                empty = AlertColors().orToneOf(AlertTone.Info, AlertVariant.Soft)
                changed = CHANGES.map { change -> change(AlertColors()).orToneOf(AlertTone.Info, AlertVariant.Soft) }
                all = OWN.orToneOf(AlertTone.Danger, AlertVariant.Outline)
            }
        }
        val info = TOLD_APART.info
        val tones = AlertColors(container = info.container, content = info.onContainer, accent = info.color)
        assertEquals(tones, empty)
        assertEquals(CHANGES.map { change -> change(tones) }, changed)
        assertEquals(CHANGES.size + 1, (changed + tones).toSet().size, "every change shows")
        assertEquals(OWN, all, "an alert's own colours, in any tone and variant")
    }

    /**
     * A fill that is another role's brings what that role pairs with it, for the text and for the marks: the tone's
     * own colour may not read there. A ground brings the text's colour and leaves the marks the tone's, which read
     * on a ground. The alert's usual fill, given again, changes nothing, and neither does a fill no role has.
     */
    @Test
    fun a_fill_that_is_another_role_s_brings_that_role_s_pair_for_the_text_and_the_marks() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val info = TOLD_APART.info
        val fills = listOf(primary.color, primary.container, TOLD_APART.surface, info.container, OWN.container)
        lateinit var soft: List<AlertColors>
        lateinit var edged: AlertColors
        lateinit var given: AlertColors
        setContent {
            TestTheme(colors = TOLD_APART) {
                soft = fills.map { fill -> AlertColors(container = fill).orToneOf(AlertTone.Info, AlertVariant.Soft) }
                edged = AlertColors(container = primary.container).orToneOf(AlertTone.Info, AlertVariant.Outline)
                given = AlertColors(container = primary.color, content = OWN.content, accent = OWN.accent)
                    .orToneOf(AlertTone.Info, AlertVariant.Soft)
            }
        }
        val expected = listOf(
            AlertColors(primary.color, content = primary.onColor, accent = primary.onColor),
            AlertColors(primary.container, content = primary.onContainer, accent = primary.onContainer),
            AlertColors(TOLD_APART.surface, content = TOLD_APART.textPrimary, accent = info.color),
            AlertColors(info.container, content = info.onContainer, accent = info.color),
            AlertColors(OWN.container, content = info.onContainer, accent = info.color)
        )
        assertEquals(expected, soft)
        assertEquals(
            AlertColors(primary.container, primary.onContainer, primary.onContainer, border = primary.onContainer),
            edged
        )
        assertEquals(OWN.content to OWN.accent, given.content to given.accent, "what is given goes before the pair")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_alert() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixAlert(
                    message = "The file was saved",
                    variant = AlertVariant.Accent,
                    title = "Saved",
                    onDismiss = {},
                    style = SQUARE,
                    colors = OWN,
                    tagKey = "own"
                )
            }
        }
        val alert = drawnAs("Alert_own")
        val middle = alert.height / 2
        assertEquals(OWN.accent, alert[BAR_PX / 2, middle], "the bar")
        assertEquals(OWN.container, alert[BAR_PX + 1, middle], "the fill after the bar")
        assertEquals(OWN.border, alert[alert.width - 1, middle], "the edge at the end")
        assertEquals(OWN.container, alert[alert.width - 1 - HAIRLINE_PX, middle], "the fill inside the edge")
        assertNotNull(alert.boundsOf(OWN.accent, within = iconsPlace(after = BAR_PX)), "no icon in its colour")
        assertEquals(OWN.content, inkOf("Saved"))
        assertEquals(OWN.content, inkOf("The file was saved"))
        val cross = drawnAs("AlertClose_own")
        assertTrue(cross.shows(OWN.content), "the cross is not in the colour of what the alert holds")
        assertFalse(cross.shows(OWN.accent), "the cross is drawn as the marks are")
        // The button has no fill of its own: over the cross, inside its round, is the alert's.
        assertEquals(OWN.container, cross[cross.width / 2, OVER_THE_CROSS_PX], "the button around the cross")
        val info = LIGHT_THEME.info
        assertFalse(alert.shows(info.container) || alert.shows(info.color), "the tone's colours are somewhere")
    }

    /** The icon marks the tone, in the role's own colour; the cross is drawn as the text is written. */
    @Test
    fun the_icon_is_in_the_tone_s_own_colour_and_the_cross_in_the_text_s() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixAlert(
                    message = "Not sent",
                    tone = AlertTone.Danger,
                    onDismiss = {},
                    style = SQUARE,
                    tagKey = "x"
                )
            }
        }
        val danger = LIGHT_THEME.danger
        val alert = drawnAs("Alert_x")
        val icon = iconsPlace()
        assertNotNull(alert.boundsOf(danger.color, within = icon), "no icon in the tone's own colour")
        assertNull(alert.boundsOf(danger.onContainer, within = icon), "the icon is drawn as the text is written")
        val cross = drawnAs("AlertClose_x")
        assertTrue(cross.shows(danger.onContainer), "the cross is not in the text's colour")
        assertFalse(cross.shows(danger.color), "the cross is in the tone's own colour")
        assertEquals(danger.onContainer, inkOf("Not sent"))
    }

    /** A soft alert draws no line: with no icon in it, nothing of it is in the tone's own colour. */
    @Test
    fun a_soft_alert_is_its_fill_to_its_edge() = runComposeUiTest {
        setContent { ColorPage { PantrixAlert(message = "Saved", icon = null, style = SQUARE, tagKey = "soft") } }
        val alert = drawnAs("Alert_soft")
        val middle = alert.height / 2
        assertEquals(LIGHT_THEME.info.container, alert[0, middle], "the start edge")
        assertEquals(LIGHT_THEME.info.container, alert[alert.width - 1, middle], "the end edge")
        assertEquals(LIGHT_THEME.info.container, alert[alert.width / 2, 0], "the top edge")
        assertFalse(alert.shows(LIGHT_THEME.info.color), "a line on a soft alert")
    }

    /**
     * An outlined alert shows what it stands on, inside an edge in the tone's colour. Nothing in it is on a fill: its
     * text is the primary text and its cross what marks a surface, which [TOLD_APART] tells from each other.
     */
    @Test
    fun an_outlined_alert_is_an_edge_in_the_tone_s_colour_around_what_it_stands_on() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixAlert(
                    message = "This record is read only",
                    tone = AlertTone.Warning,
                    variant = AlertVariant.Outline,
                    onDismiss = {},
                    style = SQUARE,
                    tagKey = "note"
                )
                PantrixAlert(
                    message = "Round",
                    tone = AlertTone.Warning,
                    variant = AlertVariant.Outline,
                    tagKey = "round"
                )
            }
        }
        val edge = TOLD_APART.warning.color
        // The edge goes round the alert's own corners: the page shows at the corner of what the alert is laid out in.
        val round = drawnAs("Alert_round")
        assertEquals(COLOR_PAGE, round[0, 0], "the corner of a round alert")
        assertEquals(edge, round[round.width / 2, 0], "its edge between the corners")
        val alert = drawnAs("Alert_note")
        val middle = alert.height / 2
        assertEquals(edge, alert[0, middle], "the edge at the start")
        assertEquals(edge, alert[HAIRLINE_PX - 1, middle], "the edge is a hairline wide")
        assertEquals(COLOR_PAGE, alert[HAIRLINE_PX, middle], "inside the edge")
        assertEquals(edge, alert[alert.width - 1, middle], "the edge at the end")
        assertEquals(edge, alert[alert.width / 2, 0], "the edge at the top")
        assertEquals(edge, alert[alert.width / 2, alert.height - 1], "the edge at the bottom")
        assertFalse(alert.shows(TOLD_APART.warning.container), "the tone's fill in an alert that has none")
        assertNotNull(alert.boundsOf(edge, within = iconsPlace()), "no icon in the tone's own colour")
        assertEquals(TOLD_APART.textPrimary, inkOf("This record is read only"))
        val cross = drawnAs("AlertClose_note")
        assertTrue(cross.shows(TOLD_APART.onSurface), "the cross is not what marks a surface")
        assertFalse(cross.shows(TOLD_APART.textPrimary), "the cross is drawn as a text is written")
    }

    /** On a fill, an alert without one of its own is written and marked in what reads on that fill. */
    @Test
    fun an_outlined_alert_in_a_filled_card_is_written_in_what_reads_on_the_card() = runComposeUiTest {
        var given = Color.Red
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixCard(variant = CardVariant.Filled) {
                    PantrixAlert(
                        message = "In a card",
                        variant = AlertVariant.Outline,
                        action = { given = LocalPantrixContentColor.current },
                        onDismiss = {},
                        tagKey = "carded"
                    )
                }
            }
        }
        val onTheCard = TOLD_APART.neutral.onContainer
        assertEquals(onTheCard, inkOf("In a card"))
        assertEquals(onTheCard, given, "what the action is given")
        assertTrue(drawnAs("AlertClose_carded").shows(onTheCard), "the cross is not in what reads on the card")
    }

    /**
     * What the action holds is given the colour of what the alert holds, so that a text or an icon there reads on the
     * alert's fill. An alert without a fill gives none: on the page nothing has been given.
     */
    @Test
    fun what_the_action_holds_is_given_the_colour_that_reads_on_the_alert_s_fill() = runComposeUiTest {
        var onAFill = Color.Red
        var onNoFill = Color.Red
        setContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    PantrixAlert(
                        message = "Sent",
                        tone = AlertTone.Success,
                        action = { onAFill = LocalPantrixContentColor.current }
                    )
                    PantrixAlert(
                        message = "Read only",
                        variant = AlertVariant.Outline,
                        action = { onNoFill = LocalPantrixContentColor.current }
                    )
                }
            }
        }
        assertEquals(TOLD_APART.success.onContainer, onAFill)
        assertEquals(Color.Unspecified, onNoFill)
    }

    /**
     * The bar is at the leading edge, as wide as the style says and as tall as the alert, in the tone's own colour;
     * what the alert holds starts after it, and the alert's round corner cuts it as it cuts the fill.
     */
    @Test
    fun an_accented_alert_has_a_bar_down_its_leading_edge_inside_its_corners() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixAlert(message = "Sent", tone = AlertTone.Success, variant = AlertVariant.Accent, tagKey = "bar")
                PantrixAlert(
                    message = "Squared",
                    tone = AlertTone.Success,
                    variant = AlertVariant.Accent,
                    icon = null,
                    style = SQUARE,
                    tagKey = "square"
                )
            }
        }
        val bar = LIGHT_THEME.success.color
        val fill = LIGHT_THEME.success.container
        val round = drawnAs("Alert_bar")
        assertEquals(COLOR_PAGE, round[0, 0], "the top corner, which the alert's shape cuts")
        assertEquals(COLOR_PAGE, round[0, round.height - 1], "the bottom corner")
        assertEquals(bar, round[0, round.height / 2], "the bar between the corners")
        val square = drawnAs("Alert_square")
        assertEquals(IntRect(0, 0, BAR_PX, square.height), square.boundsOf(bar), "the bar")
        assertEquals(fill, square[BAR_PX, square.height / 2], "after the bar")
        // The text starts the alert's padding after the bar.
        val alert = onNodeWithTag("Alert_square").fetchSemanticsNode().boundsInRoot
        val text = onNodeWithText("Squared", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertEquals(BAR_PX + PADDING_PX, (text.left - alert.left).toInt(), "where the text starts")
    }

    /**
     * A border colour draws an edge all the way round in any variant: over a soft alert's fill, beside an accented
     * one's bar, and round an outlined one in place of the colour of its icon, which keeps the accent.
     */
    @Test
    fun a_border_colour_draws_an_edge_in_it_round_any_variant_and_leaves_the_icon_the_accent() = runComposeUiTest {
        val edge = AlertColors(border = OWN_ORANGE)
        setContent {
            ColorPage(colors = TOLD_APART) {
                AlertVariant.entries.forEach { variant ->
                    PantrixAlert(
                        message = variant.name,
                        tone = AlertTone.Warning,
                        variant = variant,
                        icon = if (variant == AlertVariant.Outline) PantrixIcons.Star else null,
                        style = SQUARE,
                        colors = edge,
                        tagKey = variant.name.lowercase()
                    )
                }
            }
        }
        val warning = TOLD_APART.warning
        AlertVariant.entries.forEach { variant ->
            val alert = drawnAs("Alert_${variant.name.lowercase()}")
            val middle = alert.height / 2
            assertEquals(OWN_ORANGE, alert[alert.width - 1, middle], "the end edge, $variant")
            assertEquals(OWN_ORANGE, alert[alert.width / 2, 0], "the top edge, $variant")
            assertEquals(OWN_ORANGE, alert[alert.width / 2, alert.height - 1], "the bottom edge, $variant")
            val inside = alert[alert.width - 1 - HAIRLINE_PX, middle]
            assertEquals(if (variant == AlertVariant.Outline) COLOR_PAGE else warning.container, inside, "$variant")
        }
        val accented = drawnAs("Alert_accent")
        assertEquals(warning.color, accented[BAR_PX - 1, accented.height / 2], "the bar inside the edge")
        assertNotNull(drawnAs("Alert_outline").boundsOf(warning.color, within = iconsPlace()), "the icon's accent")
    }

    @Test
    fun right_to_left_the_bar_is_at_the_right() = runComposeUiTest {
        setContent {
            ColorPage {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PantrixAlert(
                        message = "Sent",
                        tone = AlertTone.Success,
                        variant = AlertVariant.Accent,
                        icon = null,
                        style = SQUARE,
                        tagKey = "mirrored"
                    )
                }
            }
        }
        val alert = drawnAs("Alert_mirrored")
        val bar = IntRect(alert.width - BAR_PX, 0, alert.width, alert.height)
        assertEquals(bar, alert.boundsOf(LIGHT_THEME.success.color), "the bar")
        assertEquals(LIGHT_THEME.success.container, alert[0, alert.height / 2], "the left edge")
    }
}

/** The role each tone names. */
private fun PantrixColors.byTone(): Map<AlertTone, PantrixColor> = mapOf(
    AlertTone.Info to info,
    AlertTone.Success to success,
    AlertTone.Warning to warning,
    AlertTone.Danger to danger,
    AlertTone.Primary to primary,
    AlertTone.Neutral to neutral
)

/** Where the icon is in an alert of the Android preset: its padding in from the start, [after] a bar, and the top. */
private fun iconsPlace(after: Int = 0): IntRect =
    IntRect(after + PADDING_PX, PADDING_PX, after + PADDING_PX + ICON_PX, PADDING_PX + ICON_PX)

/** A colour for each part of an alert, every one unlike the others and unlike the theme's. */
private val OWN = AlertColors(container = OWN_PURPLE, content = OWN_AMBER, accent = OWN_TEAL, border = OWN_ORANGE)

/** Each colour set by itself: what one change makes of an alert's colours. */
private val CHANGES: List<(AlertColors) -> AlertColors> = listOf(
    { it.copy(container = OWN.container) },
    { it.copy(content = OWN.content) },
    { it.copy(accent = OWN.accent) },
    { it.copy(border = OWN.border) }
)

/** Square corners, so that an edge and a bar reach the alert's own corners. */
private val SQUARE = AlertStyle(shape = ShapeSpec.Fixed(RectangleShape))

/** The Android preset on the colour page, at four pixels to a dp: a 12dp padding, a 24dp icon, a 4dp bar. */
private const val PADDING_PX = 48
private const val ICON_PX = 96
private const val BAR_PX = 16
private const val HAIRLINE_PX = 4

/** Inside the close button's round, in the middle of its width and well over its cross. */
private const val OVER_THE_CROSS_PX = 12
