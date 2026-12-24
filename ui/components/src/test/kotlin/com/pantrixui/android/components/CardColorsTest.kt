package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardColors
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.card.PantrixCardSkeleton
import com.pantrixui.android.components.container.card.orTheme
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.divider.lineWhereItStands
import com.pantrixui.android.components.elements.skeleton.SkeletonColors
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A card's own colours. One that is set is drawn on its part of the card and on no other, one that is left out stays
 * the variant's, and a card with an action it cannot run gives what it holds the theme's disabled colour whatever the
 * card is given. A card's skeleton takes the same colours, and its bars their own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CardColorsTest {
    /**
     * In [TOLD_APART], where the surface, the divider and the neutral role's pair are each a colour no other role
     * has. The light theme gives each of them another role's colour, and a card that took that role would be the same
     * card there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_variant_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: List<CardColors>
        lateinit var changed: List<List<CardColors>>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: CardColors? = null
                none = CardVariant.entries.map { variant -> nothing.orTheme(variant) }
                changed = CardVariant.entries.map { variant ->
                    CHANGES.map { change -> change(CardColors()).orTheme(variant) }
                }
            }
        }
        // On the theme's surface a card gives what it holds no colour.
        val surface = CardColors(container = TOLD_APART.surface, content = Color.Unspecified)
        val variants = listOf(
            // Elevated, filled, outlined: only the last has an edge that it was not given.
            surface,
            CardColors(container = TOLD_APART.neutral.container, content = TOLD_APART.neutral.onContainer),
            surface.copy(border = TOLD_APART.divider)
        )
        assertEquals(variants, none)
        assertEquals(variants.map { variant -> CHANGES.map { change -> change(variant) } }, changed)
    }

    /**
     * A fill no role has changes the fill alone where a card has no edge. An outlined card's edge follows it: the
     * theme draws its line for its own grounds, and on a fill the edge is a share of what is written there, a text's
     * own colour where the card names none. A fill that is a role's brings the role's pair, and the edge is a share
     * of that. An edge that is given is used, and on the theme's own grounds the edge is the theme's line still.
     */
    @Test
    fun an_outlined_card_s_edge_follows_a_fill_that_is_no_ground_of_the_theme_s() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val given = listOf(
            CardColors(container = OWN_PURPLE),
            CardColors(container = OWN_PURPLE, content = OWN_AMBER),
            CardColors(container = primary.container),
            CardColors(container = OWN_PURPLE, border = OWN_TEAL),
            CardColors(container = TOLD_APART.surface),
            CardColors(container = TOLD_APART.background)
        )
        lateinit var outlined: List<CardColors>
        lateinit var others: List<CardColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                outlined = given.map { it.orTheme(CardVariant.Outlined) }
                others = listOf(CardVariant.Elevated, CardVariant.Filled).map { variant ->
                    CardColors(container = OWN_PURPLE).orTheme(variant)
                }
            }
        }
        val text = TOLD_APART.textPrimary
        val soft = primary.onContainer
        val expected = listOf(
            CardColors(container = OWN_PURPLE, content = text, border = text.asALine()),
            CardColors(container = OWN_PURPLE, content = OWN_AMBER, border = OWN_AMBER.asALine()),
            CardColors(container = primary.container, content = soft, border = soft.asALine()),
            CardColors(container = OWN_PURPLE, content = text, border = OWN_TEAL),
            CardColors(container = TOLD_APART.surface, border = TOLD_APART.divider),
            // On the theme's other ground what the card holds is written as a text is there.
            CardColors(container = TOLD_APART.background, content = text, border = TOLD_APART.divider)
        )
        assertEquals(expected, outlined)
        // A card without an edge has none on a fill either.
        val edgeless = listOf(
            CardColors(container = OWN_PURPLE, content = text),
            CardColors(container = OWN_PURPLE, content = TOLD_APART.neutral.onContainer)
        )
        assertEquals(edgeless, others)
    }

    /**
     * On a fill no role has, a line in a card is drawn as the card's own edge is, a share of what is written there, and
     * on the theme's grounds as the theme's line is.
     */
    @Test
    fun a_line_in_a_card_is_drawn_as_the_card_s_edge_is() = runComposeUiTest {
        val lines = mutableMapOf<Color, Color>()
        val fills = listOf(OWN_PURPLE, TOLD_APART.surface, TOLD_APART.background)
        setContent {
            TestTheme(colors = TOLD_APART) {
                fills.forEach { fill ->
                    PantrixCard(variant = CardVariant.Outlined, colors = CardColors(container = fill)) {
                        lines[fill] = lineWhereItStands()
                    }
                }
            }
        }
        val theme = TOLD_APART.divider
        assertEquals(listOf(TOLD_APART.textPrimary.asALine(), theme, theme), fills.map(lines::getValue))
    }

    /**
     * A fill that is one of the theme's own colours brings the colour the theme pairs with it, as a surface's does: a
     * caller that fills with a role's colour and says no more means the role's content with it.
     */
    @Test
    fun a_fill_that_is_the_theme_s_own_takes_the_content_paired_with_it() = runComposeUiTest {
        lateinit var paired: CardColors
        lateinit var given: CardColors
        setContent {
            TestTheme {
                val fill = CardColors(container = LIGHT_THEME.primary.color)
                paired = fill.orTheme(CardVariant.Elevated)
                given = fill.copy(content = OWN_AMBER).orTheme(CardVariant.Filled)
            }
        }
        assertEquals(LIGHT_THEME.primary.onColor, paired.content)
        assertEquals(OWN_AMBER, given.content, "a content of its own goes before the pair")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_card() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixCard(shape = RectangleShape, colors = OWN, tagKey = "own") { PantrixText(text = "Held") }
            }
        }
        val card = drawnAs("Card_own")
        // The hairline goes around the card, which was given one though it is not outlined, and the fill is inside it.
        assertEquals(IntRect(0, 0, card.width, card.height), card.boundsOf(OWN.border), "the hairline")
        assertEquals(OWN.border, card[0, card.height / 2], "the start edge")
        assertEquals(OWN.container, card[2 * HAIRLINE_PX, 2 * HAIRLINE_PX], "the fill inside the edge")
        assertFalse(card.shows(LIGHT_THEME.surface) || card.shows(LIGHT_THEME.divider), "the theme's fill or edge")
        assertEquals(OWN.content, inkOf("Held"))
    }

    /**
     * A card on the theme's background gives what it holds the theme's own ink, and is a ground still: a line in it is
     * the theme's, and not a share of what is written there, as on a fill.
     */
    @Test
    fun a_line_in_a_card_on_the_theme_s_background_is_the_theme_s() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCard(
                    shape = RectangleShape,
                    colors = CardColors(container = TOLD_APART.background),
                    tagKey = "ground"
                ) {
                    PantrixHorizontalDivider(thickness = 4.dp)
                }
            }
        }
        assertTrue(drawnAs("Card_ground").shows(TOLD_APART.divider), "the theme's line")
    }

    /**
     * A fill no role has names nothing for what the card holds: an outlined card gives none and a filled one the
     * neutral role's, as on their own fills. The outlined card's edge is a share of a text's colour, drawn over the
     * fill, and not the theme's line.
     */
    @Test
    fun on_a_fill_of_its_own_a_card_keeps_its_variant_s_content_and_its_edge_is_a_share_of_it() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCard(variant = CardVariant.Outlined, shape = RectangleShape, colors = FILL, tagKey = "edged") {
                    PantrixText(text = "Edged")
                }
                PantrixCard(variant = CardVariant.Filled, shape = RectangleShape, colors = FILL, tagKey = "plain") {
                    PantrixText(text = "Plain")
                }
            }
        }
        val edged = drawnAs("Card_edged")
        val plain = drawnAs("Card_plain")
        val edge = TOLD_APART.textPrimary.asALine().compositeOver(OWN_AMBER)
        assertClose(edge, edged[0, edged.height / 2], "an outlined card's edge")
        assertClose(edge, edged[edged.width / 2, edged.height - 1], "the edge under the card")
        assertFalse(edged.shows(TOLD_APART.divider), "the theme's line on a fill")
        assertEquals(OWN_AMBER, edged[2 * HAIRLINE_PX, 2 * HAIRLINE_PX], "its fill")
        assertEquals(OWN_AMBER, plain[0, plain.height / 2], "a card without an edge is its fill to its edge")
        assertFalse(plain.shows(TOLD_APART.divider), "a hairline on a card that is not outlined")
        // An outlined card gives none, and the text is its own colour; a filled one gives the neutral role's, which
        // the light theme gives the colour of a text and `TOLD_APART` one of its own.
        assertEquals(TOLD_APART.textPrimary, inkOf("Edged"))
        assertEquals(TOLD_APART.neutral.onContainer, inkOf("Plain"))
    }

    @Test
    fun a_card_that_cannot_be_pressed_holds_the_theme_s_disabled_colour_on_its_own_fill() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixCard(onClick = {}, enabled = false, shape = RectangleShape, colors = OWN, tagKey = "closed") {
                    PantrixText(text = "Closed")
                }
                // A card that is no button has nothing it cannot do: it ignores `enabled`, and keeps its content.
                PantrixCard(enabled = false, colors = OWN, tagKey = "plain") { PantrixText(text = "Plain") }
            }
        }
        val closed = drawnAs("Card_closed")
        assertEquals(LIGHT_THEME.disabledContent, inkOf("Closed"))
        assertEquals(OWN.container, closed[2 * HAIRLINE_PX, 2 * HAIRLINE_PX], "the fill of a card that cannot be run")
        assertEquals(OWN.content, inkOf("Plain"))
    }

    @Test
    fun a_card_s_skeleton_takes_the_card_s_colours_and_its_bars_their_own() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.width(SKELETON_WIDTH)) {
                    PantrixCardSkeleton(
                        modifier = Modifier.testTag("skeleton"),
                        shape = RectangleShape,
                        colors = OWN,
                        skeletonColors = BARS,
                        contentPadding = PaddingValues(SKELETON_PADDING),
                        lines = 1,
                        footerButtons = 1,
                        mediaHeight = SKELETON_PADDING
                    )
                }
            }
        }
        val skeleton = drawnAs("skeleton")
        assertEquals(IntRect(0, 0, skeleton.width, skeleton.height), skeleton.boundsOf(OWN.border), "the hairline")
        assertTrue(skeleton.shows(OWN.container), "the card's fill")
        assertTrue(skeleton.shows(BARS.base), "the bars")
        // Not one of them: the media's, the header's, the line's and the button's.
        assertFalse(skeleton.shows(LIGHT_THEME.disabledContent), "a bar in the theme's colour")
        assertFalse(skeleton.shows(LIGHT_THEME.surface), "the theme's fill")
    }
}

private val OWN = CardColors(container = OWN_PURPLE, content = OWN_AMBER, border = OWN_TEAL)
private val FILL = CardColors(container = OWN_AMBER)
private val BARS = SkeletonColors(base = OWN_PINK)

/**
 * One colour set at a time, each to a colour of the tests' own. A fill is not among them: an outlined card's edge
 * follows it, and it has a test of its own.
 */
private val CHANGES: List<(CardColors) -> CardColors> = listOf(
    { it.copy(content = OWN_AMBER) },
    { it.copy(border = OWN_TEAL) }
)

/** A card's hairline on the page of the test, where a dp is four pixels. */
private const val HAIRLINE_PX = 4
private val SKELETON_WIDTH = 160.dp
private val SKELETON_PADDING = 8.dp
