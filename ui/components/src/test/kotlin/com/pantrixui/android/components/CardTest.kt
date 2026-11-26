package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A card is a container until it is given an action. Then the whole card is one button: read as one, reported by its
 * identity, and telling its user when it cannot be pressed. Its parts sit where the card says: the media edge to edge,
 * the footer at the end edge, and the card itself no wider than what it holds.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CardTest {
    @Test
    fun a_plain_card_is_no_button_and_what_it_holds_is_read_on_its_own() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) { PantrixCard(tagKey = "plain") { PantrixText(text = "Content") } }
        }
        // A card that only looks pressable invites taps that do nothing, and announces a button without an action.
        onNodeWithTag("Card_plain")
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
        onNodeWithText("Content").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.TestTag))
        assertTrue(analytics.events.isEmpty(), "a plain card reported ${analytics.events}")
    }

    @Test
    fun a_card_with_an_action_is_one_button_that_says_what_it_holds() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme {
                PantrixCard(onClick = { clicks++ }, tagKey = "order") {
                    PantrixText(text = "Order #42")
                    PantrixText(text = "Delivered")
                }
            }
        }
        onNodeWithTag("Card_order")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .assertTextEquals("Order #42", "Delivered")
            .performClick()
        assertEquals(1, clicks, "the whole card is the target, so one tap is one click")
    }

    @Test
    fun a_description_says_what_the_card_opens() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCard(onClick = {}, contentDescription = "Open order 42", tagKey = "order") {
                    PantrixText(text = "Order #42")
                }
            }
        }
        onNodeWithTag("Card_order").assertContentDescriptionEquals("Open order 42")
    }

    @Test
    fun a_click_is_reported_by_the_card_s_identity_and_never_its_content() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Orders") {
                    PantrixCard(onClick = {}, variant = CardVariant.Outlined, tagKey = "order") {
                        PantrixText(text = "Order #42")
                    }
                }
            }
        }
        onNodeWithTag("Orders.Card_order").performClick()
        assertEquals(
            PantrixUiEvent(
                component = "Card",
                action = "click",
                testTag = "Orders.Card_order",
                screen = "Orders",
                props = mapOf("variant" to "Outlined")
            ),
            analytics.events.single()
        )
    }

    /**
     * A card on the theme's surface gives what it holds no colour, and so has none of its own to draw a press in: the
     * press is drawn in the colour of what marks a surface. [TOLD_APART] tells that colour from the text's.
     */
    @Test
    fun a_press_on_a_card_on_the_surface_is_drawn_in_the_colour_of_a_surface_s_marks() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixCard(onClick = {}, shape = RectangleShape, tagKey = "open") { Box(Modifier.size(SWATCH)) }
            }
        }
        onNodeWithTag("Card_open").performTouchInput { down(center) }
        waitForIdle()
        val pixels = onNodeWithTag("Card_open").captureToImage().toPixelMap()
        val pressed = TOLD_APART.onSurface.copy(alpha = PRESS_ALPHA).compositeOver(TOLD_APART.surface)
        assertClose(pressed, pixels[pixels.width / 2, pixels.height / 2], "the middle of a pressed card")
        onNodeWithTag("Card_open").performTouchInput { up() }
    }

    @Test
    fun a_card_that_cannot_be_pressed_says_so_and_does_nothing() = runComposeUiTest {
        lateinit var colors: PantrixColors
        val analytics = RecordingAnalytics()
        var clicks = 0
        setContent {
            TestTheme(analytics = analytics) {
                colors = PantrixTheme.colors
                Column {
                    PantrixCard(onClick = { clicks++ }, enabled = false, tagKey = "closed") {
                        PantrixText(text = "Closed")
                    }
                    PantrixCard(onClick = { clicks++ }, tagKey = "open") { PantrixText(text = "Open") }
                    // Without an action there is nothing to be unable to do: enabled means nothing here.
                    PantrixCard(enabled = false) { PantrixText(text = "Plain") }
                }
            }
        }
        onNodeWithTag("Card_closed").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
        assertTrue(analytics.events.isEmpty(), "a card that cannot be pressed reported ${analytics.events}")
        // What it holds says so too, in the colour of anything disabled.
        assertEquals(colors.disabledContent, textColorOf("Closed"))
        assertEquals(colors.textPrimary, textColorOf("Open"))
        assertEquals(colors.textPrimary, textColorOf("Plain"))
    }

    /**
     * An elevated and an outlined card are the theme's surface, a ground: each child draws there in its own default.
     * A filled card is the neutral role's container, and gives what it holds the colour that reads on it.
     */
    @Test
    fun a_card_on_the_surface_gives_what_it_holds_no_colour_and_a_filled_one_its_fill_s_pair() = runComposeUiTest {
        lateinit var colors: PantrixColors
        val provided = mutableMapOf<CardVariant, Color>()
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column {
                    CardVariant.entries.forEach { variant ->
                        PantrixCard(variant = variant) { provided[variant] = LocalPantrixContentColor.current }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(
            mapOf(
                CardVariant.Elevated to Color.Unspecified,
                CardVariant.Filled to colors.neutral.onContainer,
                CardVariant.Outlined to Color.Unspecified
            ),
            provided
        )
    }

    /**
     * The dark theme fills a disabled control with the neutral container's colour. A card that looked up what to draw
     * by the colour of its fill would find the disabled content colour there: text too faint to read, in a card that
     * is not disabled. The card knows which role its fill is, and takes that role's.
     */
    @Test
    fun a_filled_card_s_content_is_the_neutral_role_s_in_the_dark_theme_too() = runComposeUiTest {
        lateinit var colors: PantrixColors
        val provided = mutableMapOf<CardVariant, Color>()
        setContent {
            TestTheme(dark = true) {
                colors = PantrixTheme.colors
                Column {
                    CardVariant.entries.forEach { variant ->
                        PantrixCard(variant = variant) { provided[variant] = LocalPantrixContentColor.current }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(
            mapOf(
                CardVariant.Elevated to Color.Unspecified,
                CardVariant.Filled to colors.neutral.onContainer,
                CardVariant.Outlined to Color.Unspecified
            ),
            provided
        )
    }

    @Test
    fun each_variant_fills_and_edges_the_card_its_own_way() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column {
                    CardVariant.entries.forEach { variant ->
                        PantrixCard(
                            modifier = Modifier.testTag(variant.name),
                            variant = variant,
                            shape = RectangleShape
                        ) { Box(Modifier.size(SWATCH)) }
                    }
                }
            }
        }
        val fills = mapOf(
            CardVariant.Elevated to colors.surface,
            CardVariant.Filled to colors.neutral.container,
            CardVariant.Outlined to colors.surface
        )
        fills.forEach { (variant, fill) ->
            val pixels = onNodeWithTag(variant.name).captureToImage().toPixelMap()
            val edge = if (variant == CardVariant.Outlined) colors.divider else fill
            assertClose(fill, pixels[pixels.width / 2, pixels.height / 2], "$variant's middle")
            assertClose(edge, pixels[0, pixels.height / 2], "$variant's start edge")
        }
    }

    @Test
    fun a_card_clips_what_it_holds_to_its_shape() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.background(Color.White).testTag(FRAME)) {
                    PantrixCard(variant = CardVariant.Filled, shape = CircleShape, contentPadding = NO_PADDING) {
                        Box(Modifier.size(SWATCH).background(Color.Red))
                    }
                }
            }
        }
        val pixels = onNodeWithTag(FRAME).captureToImage().toPixelMap()
        assertClose(Color.White, pixels[1, 1], "the corner outside the circle")
        assertClose(Color.Red, pixels[pixels.width / 2, pixels.height / 2], "the middle")
    }

    @Test
    fun the_corners_come_from_the_style_unless_a_shape_is_given() = runComposeUiTest {
        val pill = CardStyle(shape = ShapeRole.Full)
        setContent {
            TestTheme {
                Column(Modifier.background(Color.White)) {
                    Box(Modifier.testTag("styled")) {
                        PantrixCard(variant = CardVariant.Filled, style = pill, contentPadding = NO_PADDING) {
                            Box(Modifier.size(SWATCH).background(Color.Red))
                        }
                    }
                    Box(Modifier.testTag("given")) {
                        PantrixCard(
                            variant = CardVariant.Filled,
                            style = pill,
                            shape = RectangleShape,
                            contentPadding = NO_PADDING
                        ) { Box(Modifier.size(SWATCH).background(Color.Red)) }
                    }
                }
            }
        }
        val styled = onNodeWithTag("styled").captureToImage().toPixelMap()
        val given = onNodeWithTag("given").captureToImage().toPixelMap()
        assertClose(Color.White, styled[1, 1], "the corner the style rounds off")
        assertClose(Color.Red, given[1, 1], "the corner the given shape keeps square")
    }

    @Test
    fun the_media_spans_the_card_and_the_rest_keeps_its_padding() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCard(
                    modifier = Modifier.width(CARD_WIDTH).testTag(CARD),
                    media = { Box(Modifier.height(MEDIA_HEIGHT).testTag(MEDIA)) }
                ) { Box(Modifier.size(SWATCH).testTag(CONTENT)) }
            }
        }
        // Edge to edge without being told to: in a card given a width, the media is as wide as the card.
        assertEquals(DpRect(0.dp, 0.dp, CARD_WIDTH, MEDIA_HEIGHT), onNodeWithTag(MEDIA).getBoundsInRoot())
        val content = onNodeWithTag(CONTENT).getBoundsInRoot()
        assertEquals(PADDING, content.left)
        assertEquals(MEDIA_HEIGHT + PADDING, content.top)
        assertEquals(MEDIA_HEIGHT + PADDING + SWATCH + PADDING, onNodeWithTag(CARD).getBoundsInRoot().height)
    }

    @Test
    fun the_header_the_body_and_the_footer_stand_a_small_gap_apart() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCard(
                    modifier = Modifier.width(CARD_WIDTH),
                    header = { Box(Modifier.size(SWATCH).testTag(HEADER)) },
                    footer = { Box(Modifier.size(SWATCH).testTag(FOOTER)) }
                ) {
                    Box(Modifier.size(SWATCH).testTag("first"))
                    Box(Modifier.size(SWATCH).testTag("second"))
                }
            }
        }
        val tops = listOf(HEADER, "first", "second", FOOTER).map { onNodeWithTag(it).getBoundsInRoot().top }
        assertEquals(listOf(PADDING, PADDING + STEP, PADDING + STEP * 2, PADDING + STEP * 3), tops)
    }

    @Test
    fun the_footer_sits_at_the_end_edge_the_left_one_right_to_left() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    FooterCard(tag = "ltr", direction = LayoutDirection.Ltr)
                    FooterCard(tag = "rtl", direction = LayoutDirection.Rtl)
                }
            }
        }
        assertEquals(CARD_WIDTH - PADDING, onNodeWithTag("ltr").getBoundsInRoot().right)
        assertEquals(PADDING, onNodeWithTag("rtl").getBoundsInRoot().left)
    }

    /** A footer that filled the width would make every card with actions as wide as the space it is in. */
    @Test
    fun a_card_is_as_wide_as_what_it_holds_with_a_footer_or_without() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(CARD_WIDTH)) {
                    PantrixCard(modifier = Modifier.testTag("plain")) { Box(Modifier.size(SWATCH)) }
                    PantrixCard(
                        modifier = Modifier.testTag("with a footer"),
                        footer = { Box(Modifier.size(SWATCH / 2)) }
                    ) { Box(Modifier.size(SWATCH)) }
                    PantrixCard(
                        modifier = Modifier.testTag("with a wide footer"),
                        footer = { Box(Modifier.size(width = SWATCH * 2, height = SWATCH)) }
                    ) { Box(Modifier.size(SWATCH)) }
                }
            }
        }
        assertEquals(SWATCH + PADDING * 2, onNodeWithTag("plain").getBoundsInRoot().width)
        assertEquals(SWATCH + PADDING * 2, onNodeWithTag("with a footer").getBoundsInRoot().width)
        assertEquals(SWATCH * 2 + PADDING * 2, onNodeWithTag("with a wide footer").getBoundsInRoot().width)
    }

    /**
     * Cards given the height of the tallest in their row are filled by their bodies: each one's footer stands at its
     * foot. A card told no height is as tall as what it holds, with its footer a small gap under its body.
     */
    @Test
    fun cards_of_one_height_in_a_row_have_their_footers_at_their_foot() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.width(CARD_WIDTH * 3).height(IntrinsicSize.Min)) {
                    PantrixCard(
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("short"),
                        footer = { Box(Modifier.size(SWATCH).testTag("short footer")) }
                    ) { Box(Modifier.size(SWATCH)) }
                    PantrixCard(
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("tall"),
                        footer = { Box(Modifier.size(SWATCH).testTag("tall footer")) }
                    ) { Box(Modifier.size(SWATCH * 3)) }
                    PantrixCard(
                        modifier = Modifier.weight(1f).testTag("told no height"),
                        footer = { Box(Modifier.size(SWATCH).testTag("its footer")) }
                    ) { Box(Modifier.size(SWATCH)) }
                }
            }
        }
        val tall = onNodeWithTag("tall").getBoundsInRoot()
        assertEquals(PADDING + SWATCH * 3 + GAP + SWATCH + PADDING, tall.height, "the tallest, as tall as it holds")
        assertEquals(tall.height, onNodeWithTag("short").getBoundsInRoot().height, "the shorter card, as tall as it")
        assertEquals(tall.bottom - PADDING, onNodeWithTag("short footer").getBoundsInRoot().bottom, "its footer")
        assertEquals(tall.bottom - PADDING, onNodeWithTag("tall footer").getBoundsInRoot().bottom, "the tall one's")
        val loose = onNodeWithTag("told no height").getBoundsInRoot()
        assertEquals(PADDING + SWATCH + GAP + SWATCH + PADDING, loose.height, "a card told no height")
        assertEquals(PADDING + SWATCH + GAP, onNodeWithTag("its footer").getBoundsInRoot().top, "under its body")
    }

    /**
     * A child of the body given a weight takes what the card's height leaves under its media, and what follows it
     * stands at the card's foot.
     */
    @Test
    fun a_child_given_a_weight_takes_the_room_the_card_s_height_leaves() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCard(
                    modifier = Modifier.width(CARD_WIDTH).height(TALL).testTag(CARD),
                    media = { Box(Modifier.fillMaxWidth().height(MEDIA_HEIGHT)) }
                ) {
                    Box(Modifier.size(SWATCH).testTag("top"))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(SWATCH).testTag("bottom"))
                }
            }
        }
        assertEquals(MEDIA_HEIGHT + PADDING, onNodeWithTag("top").getBoundsInRoot().top, "the first, under the media")
        assertEquals(TALL - PADDING, onNodeWithTag("bottom").getBoundsInRoot().bottom, "the last, at the card's foot")
        val between = onNodeWithTag("bottom").getBoundsInRoot().top - onNodeWithTag("top").getBoundsInRoot().bottom
        assertEquals(TALL - MEDIA_HEIGHT - PADDING * 2 - SWATCH * 2, between, "the room between, with its two gaps")
    }

    @Test
    fun the_padding_given_is_the_room_around_the_content_and_not_the_media() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCard(
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                    media = { Box(Modifier.size(SWATCH).testTag(MEDIA)) }
                ) { Box(Modifier.size(SWATCH).testTag(CONTENT)) }
            }
        }
        assertEquals(DpRect(0.dp, 0.dp, SWATCH, SWATCH), onNodeWithTag(MEDIA).getBoundsInRoot())
        assertEquals(
            DpRect(left = 4.dp, top = SWATCH + 10.dp, right = 4.dp + SWATCH, bottom = SWATCH * 2 + 10.dp),
            onNodeWithTag(CONTENT).getBoundsInRoot()
        )
    }

    @Test
    fun a_button_in_the_footer_takes_its_own_press() = runComposeUiTest {
        var cardClicks = 0
        var buttonClicks = 0
        setContent {
            TestTheme {
                PantrixCard(
                    onClick = { cardClicks++ },
                    footer = { PantrixButton(text = "Track", onClick = { buttonClicks++ }, tagKey = "track") },
                    tagKey = "order"
                ) { PantrixText(text = "Order #42") }
            }
        }
        onNodeWithTag("Button_track").performClick()
        assertEquals(0 to 1, cardClicks to buttonClicks)
        // The button is still a target of its own: its label is not read as the card's.
        onNodeWithTag("Card_order").assertTextEquals("Order #42")
    }

    @Test
    fun enter_presses_a_card_that_has_focus() = runComposeUiTest {
        var clicks = 0
        setKeyboardContent {
            TestTheme { PantrixCard(onClick = { clicks++ }, tagKey = "order") { PantrixText(text = "Order #42") } }
        }
        onNodeWithTag("Card_order").requestFocus()
        onNodeWithTag("Card_order").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        assertEquals(1, clicks)
    }

    /** The colour the text [text] was drawn in, read from its own node inside whatever merged it. */
    private fun ComposeUiTest.textColorOf(text: String): Color = onNodeWithText(text, useUnmergedTree = true)
        .textLayout()
        .layoutInput
        .style
        .color
}

/** A card of [CARD_WIDTH] in [direction], with one tagged box in its footer. */
@Composable
private fun FooterCard(
    tag: String,
    direction: LayoutDirection
) {
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        PantrixCard(
            modifier = Modifier.width(CARD_WIDTH),
            footer = { Box(Modifier.size(SWATCH).testTag(tag)) }
        ) { Box(Modifier.size(SWATCH)) }
    }
}

private val CARD_WIDTH = 300.dp
private val SWATCH = 40.dp
private val MEDIA_HEIGHT = 80.dp
private val TALL = 400.dp

/** The card's default padding, `spacing.lg`, and the gap between its header, body and footer, `spacing.sm`. */
private val PADDING = 16.dp
private val GAP = 8.dp

/** From the top of one swatch in the padded column to the top of the next. */
private val STEP: Dp = SWATCH + GAP
private val NO_PADDING = PaddingValues(0.dp)

/** How strong a press is drawn at its fullest: a tenth of the colour it is drawn in. */
private const val PRESS_ALPHA = 0.1f
private const val CARD = "card"
private const val FRAME = "frame"
private const val MEDIA = "media"
private const val HEADER = "header"
private const val CONTENT = "content"
private const val FOOTER = "footer"
