package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.card.PantrixCardSkeleton
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.skeleton.SkeletonColors
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A card's skeleton is the card's own surface with bars in it: it says it is loading once for all of them, takes no
 * press, and its footer and its media take the room the card's will.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CardSkeletonTest {
    @Test
    fun a_skeleton_says_it_is_loading_once_for_the_whole_card() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCardSkeleton(
                    modifier = Modifier.width(CARD_WIDTH).testTag(SKELETON),
                    lines = 3,
                    footerButtons = 2,
                    mediaHeight = MEDIA_HEIGHT
                )
            }
        }
        onNodeWithTag(SKELETON).assertContentDescriptionEquals("Loading").assertHasNoClickAction()
        // Not once for each bar: a dozen announcements would make a loading list unusable.
        onAllNodesWithContentDescription("Loading", useUnmergedTree = true).assertCountEquals(1)
    }

    /** A test waits for a card's data by its skeleton's tag; the bars in it have none of their own. */
    @Test
    fun a_skeleton_carries_the_tag_of_its_key_and_its_bars_none() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCardSkeleton(
                    modifier = Modifier.width(CARD_WIDTH),
                    lines = 2,
                    footerButtons = 1,
                    mediaHeight = MEDIA_HEIGHT,
                    tagKey = "order"
                )
            }
        }
        onNodeWithTag("CardSkeleton_order").assertContentDescriptionEquals("Loading")
        val skeletonTags = SemanticsMatcher("tagged as a skeleton") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.contains("Skeleton") == true
        }
        onAllNodes(skeletonTags, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun inside_something_that_says_so_it_says_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCardSkeleton(modifier = Modifier.width(CARD_WIDTH).testTag(SKELETON), contentDescription = null)
            }
        }
        onNodeWithTag(SKELETON).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
        onAllNodesWithContentDescription("Loading", useUnmergedTree = true).assertCountEquals(0)
    }

    /** The room kept for a line of text, and for a button's label, is blank type: none of it is there to be read. */
    @Test
    fun the_room_kept_for_what_is_coming_has_no_text_to_read() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixCardSkeleton(
                    modifier = Modifier.width(CARD_WIDTH).testTag(SKELETON),
                    lines = 2,
                    footerButtons = 1
                )
            }
        }
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .assertCountEquals(0)
    }

    @Test
    fun the_skeleton_is_filled_and_edged_as_the_card_it_stands_in_for() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column {
                    CardVariant.entries.forEach { variant ->
                        PantrixCardSkeleton(
                            modifier = Modifier.width(CARD_WIDTH).testTag(variant.name),
                            variant = variant,
                            shape = RectangleShape,
                            showHeader = false,
                            lines = 1
                        )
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
            // Inside the padding, clear of the bars: the card's own fill.
            assertClose(fill, pixels[pixels.width / 2, PADDING_PX / 2], "$variant's fill")
            assertClose(edge, pixels[0, pixels.height / 2], "$variant's start edge")
        }
    }

    /**
     * A title for a header, a paragraph of body text and medium buttons: the card the skeleton's bars stand in for.
     * Each bar takes the room of its line of text, measured in the theme's own type, so the card's frame is the same
     * before its data arrives and after.
     */
    @Test
    fun the_skeleton_is_as_tall_as_the_card_it_stands_in_for() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixCard(
                        modifier = Modifier.width(CARD_WIDTH).testTag("card"),
                        header = { PantrixText(text = "Order #1042", style = PantrixTheme.typography.title) },
                        footer = { PantrixButton(text = "Track", onClick = {}) }
                    ) { PantrixText(text = "Two items,\narriving on Thursday") }
                    PantrixCardSkeleton(
                        modifier = Modifier.width(CARD_WIDTH).testTag("skeleton"),
                        lines = 2,
                        footerButtons = 1
                    )
                    PantrixCard(modifier = Modifier.width(CARD_WIDTH).testTag("plain card")) {
                        PantrixText(text = "One\ntwo\nthree")
                    }
                    PantrixCardSkeleton(
                        modifier = Modifier.width(CARD_WIDTH).testTag("plain skeleton"),
                        showHeader = false,
                        lines = 3
                    )
                }
            }
        }
        assertEquals(heightOf("card"), heightOf("skeleton"))
        assertEquals(heightOf("plain card"), heightOf("plain skeleton"))
    }

    /** A card with a header and nothing under it: no room is held, and no gap left, for a body that is not coming. */
    @Test
    fun a_skeleton_without_lines_holds_no_room_for_a_body() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixCard(
                        modifier = Modifier.width(CARD_WIDTH).testTag("card"),
                        header = { PantrixText(text = "Order #1042", style = PantrixTheme.typography.title) }
                    ) {}
                    PantrixCardSkeleton(modifier = Modifier.width(CARD_WIDTH).testTag("skeleton"), lines = 0)
                }
            }
        }
        assertEquals(heightOf("card"), heightOf("skeleton"))
    }

    /**
     * The footer's bars take the room the buttons will: a medium button reserves the platform's touch target, which on
     * a phone is taller than the button it draws. A bar only as tall as the button would leave the card to grow when
     * its buttons arrive.
     */
    @Test
    fun the_footer_takes_the_room_its_buttons_will() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixCard(modifier = Modifier.width(CARD_WIDTH).testTag("card")) { Box(Modifier.size(LINE)) }
                    PantrixCard(
                        modifier = Modifier.width(CARD_WIDTH).testTag("card with a footer"),
                        footer = { PantrixButton(text = "Save", onClick = {}) }
                    ) { Box(Modifier.size(LINE)) }
                    PantrixCardSkeleton(
                        modifier = Modifier.width(CARD_WIDTH).testTag("skeleton"),
                        showHeader = false,
                        lines = 1
                    )
                    PantrixCardSkeleton(
                        modifier = Modifier.width(CARD_WIDTH).testTag("skeleton with a footer"),
                        showHeader = false,
                        lines = 1,
                        footerButtons = 1
                    )
                }
            }
        }
        val footerOfTheCard = heightOf("card with a footer") - heightOf("card")
        val footerOfTheSkeleton = heightOf("skeleton with a footer") - heightOf("skeleton")
        assertEquals(footerOfTheCard, footerOfTheSkeleton)
    }

    /**
     * A skeleton given a height, as the cards of a row are given the tallest one's, has its footer's bars at its foot,
     * where the actions of the card it stands in for will be: as far from its bottom as in a skeleton as tall as its
     * bars.
     */
    @Test
    fun a_skeleton_given_a_height_has_its_footer_s_bars_at_its_foot() = runComposeUiTest {
        setContent {
            TestTheme {
                val bars = SkeletonColors(base = Color.Red, highlight = Color.Red)
                Column {
                    val heights = listOf("own height" to Modifier, "given a height" to Modifier.height(TALL))
                    heights.forEach { (tag, sized) ->
                        PantrixCardSkeleton(
                            modifier = Modifier.width(CARD_WIDTH).then(sized).testTag(tag),
                            skeletonColors = bars,
                            showHeader = false,
                            lines = 0,
                            footerButtons = 1
                        )
                    }
                }
            }
        }
        val fromTheBottom = listOf("own height", "given a height").map { tag ->
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            val lowest = (pixels.height - 1 downTo 0).first { y ->
                (0 until pixels.width).any { x -> pixels[x, y] == Color.Red }
            }
            pixels.height - lowest
        }
        assertEquals(fromTheBottom.first(), fromTheBottom.last(), "the bars' distance from the bottom, in pixels")
        assertEquals(TALL, heightOf("given a height"))
    }

    /**
     * A button is as tall as its label where a reader's larger type outgrows the height of its style, and the bar that
     * stands in for it grows as the button does: the card keeps its frame at that type too.
     */
    @Test
    fun in_a_reader_s_larger_type_the_footer_still_takes_the_room_its_buttons_will() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    Column {
                        PantrixCard(
                            modifier = Modifier.width(CARD_WIDTH).testTag("card"),
                            footer = { PantrixButton(text = "Save", onClick = {}, tagKey = "save") }
                        ) { PantrixText(text = "One") }
                        PantrixCardSkeleton(
                            modifier = Modifier.width(CARD_WIDTH).testTag("skeleton"),
                            showHeader = false,
                            lines = 1,
                            footerButtons = 1
                        )
                    }
                }
            }
        }
        val button = heightOf("Button_save")
        assertTrue(button > BUTTON, "the button grew with its label: $button")
        assertEquals(heightOf("card"), heightOf("skeleton"))
    }

    @Test
    fun the_media_s_bar_is_as_tall_as_asked_and_as_wide_as_the_card() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixCardSkeleton(modifier = Modifier.width(CARD_WIDTH).testTag("plain"), lines = 2)
                    PantrixCardSkeleton(
                        modifier = Modifier.width(CARD_WIDTH).testTag("with media"),
                        lines = 2,
                        mediaHeight = MEDIA_HEIGHT
                    )
                }
            }
        }
        assertEquals(MEDIA_HEIGHT, heightOf("with media") - heightOf("plain"))
        assertEquals(CARD_WIDTH, onNodeWithTag("with media").getBoundsInRoot().width)
    }

    private fun ComposeUiTest.heightOf(tag: String): Dp = onNodeWithTag(tag).getBoundsInRoot().height

    private companion object {
        const val SKELETON = "skeleton"

        /** The card's default padding, `spacing.lg`, in the test window's pixels: a dp is a pixel there. */
        const val PADDING_PX = 16
        val CARD_WIDTH = 300.dp

        /** The room a medium button takes on Android: the platform's touch target, taller than the button it draws. */
        val BUTTON = 48.dp

        /** A reader's largest type: a medium button's label is taller than the button and than its touch target. */
        const val LARGE_TYPE = 3f
        val MEDIA_HEIGHT = 80.dp
        val LINE = 12.dp
    }
}

private val TALL = 400.dp
