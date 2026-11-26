package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagColors
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.data.tag.TagVariant
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.color.PantrixColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a tag is drawn in, in colours told apart: each tone's role, in each variant, for the fill, the words, the
 * icon, the dot and the edge; on a fill; and in colours of its own. On the colour page a dp is four pixels, and a tag
 * on Android is 24dp, with 8dp before its mark.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TagColorsTest {
    /** A soft tag is its role's pale fill, written in the colour the theme pairs with it: each tone its own role. */
    @Test
    fun a_soft_tag_is_its_role_s_pale_fill_written_in_its_pair() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Tags(TagVariant.Soft) } }
        ROLES.forEach { (tone, role) ->
            assertClose(role.container, fillOf(tone), "$tone's fill")
            assertEquals(role.onContainer, inkOf(tone.name), "$tone's words")
        }
    }

    /** A solid tag is its role's full colour, written in its pair. */
    @Test
    fun a_solid_tag_is_its_role_s_full_colour_written_in_its_pair() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Tags(TagVariant.Solid) } }
        ROLES.forEach { (tone, role) ->
            assertClose(role.color, fillOf(tone), "$tone's fill")
            assertEquals(role.onColor, inkOf(tone.name), "$tone's words")
        }
    }

    /**
     * An outlined tag has no fill, and its edge and its words are its role's full colour, which reads on the theme's
     * grounds in both of its modes.
     */
    @Test
    fun an_outlined_tag_has_no_fill_and_an_edge_and_words_in_its_role_s_colour() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Tags(TagVariant.Outline) } }
        ROLES.forEach { (tone, role) ->
            val drawn = drawnAs(tagOf(tone))
            assertClose(role.color, drawn[EDGE, drawn.height / 2], "$tone's edge")
            assertClose(COLOR_PAGE, drawn[INSIDE_THE_EDGE, drawn.height / 2], "no fill inside $tone's edge")
            assertEquals(role.color, inkOf(tone.name), "$tone's words")
        }
    }

    /** A tag of no tone is the neutral role's, and a tag of no variant is soft. */
    @Test
    fun a_tag_told_nothing_is_neutral_and_soft() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { PantrixTag(text = "Draft", tagKey = "plain") } }
        val drawn = drawnAs("Tag_plain")
        assertClose(TOLD_APART.neutral.container, drawn[drawn.width - INSIDE_THE_EDGE, drawn.height / 2], "the fill")
        assertEquals(TOLD_APART.neutral.onContainer, inkOf("Draft"))
    }

    /**
     * The dot is the role's full colour on the pale fill and with no fill, and on the full colour, where it would not
     * show, the colour the theme pairs with it. It stands before the words, which is the right from the right.
     */
    @Test
    fun the_dot_is_the_role_s_full_colour_and_on_that_colour_its_pair() = runComposeUiTest {
        var variant by mutableStateOf(TagVariant.Soft)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    PantrixTag(text = "Late", tone = TagTone.Danger, variant = variant, dot = true, tagKey = "dot")
                }
            }
        }
        val danger = TOLD_APART.danger
        listOf(TagVariant.Soft to danger.color, TagVariant.Solid to danger.onColor, TagVariant.Outline to danger.color)
            .forEach { (drawnIn, dot) ->
                variant = drawnIn
                direction = LayoutDirection.Ltr
                waitForIdle()
                val drawn = drawnAs("Tag_dot")
                assertClose(dot, drawn[DOT_MIDDLE, drawn.height / 2], "the dot of a $drawnIn tag")
                direction = LayoutDirection.Rtl
                waitForIdle()
                val mirrored = drawnAs("Tag_dot")
                assertClose(dot, mirrored[mirrored.width - 1 - DOT_MIDDLE, mirrored.height / 2], "from the right")
            }
    }

    /** The icon is drawn in the words' colour, and where an icon is given the dot is not drawn. */
    @Test
    fun the_icon_is_drawn_in_the_words_colour_and_takes_the_dot_s_place() = runComposeUiTest {
        var dot by mutableStateOf(false)
        var icon by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixTag(
                    text = "Late",
                    tone = TagTone.Danger,
                    icon = if (icon) PantrixIcons.Check else null,
                    dot = dot,
                    tagKey = "icon"
                )
            }
        }
        val danger = TOLD_APART.danger
        assertTrue(drawnAs("Tag_icon").marksIn(danger.onContainer), "the icon, in the words' colour")
        dot = true
        waitForIdle()
        assertFalse(drawnAs("Tag_icon").marksIn(danger.color), "no dot beside an icon")
        icon = false
        waitForIdle()
        assertTrue(drawnAs("Tag_icon").marksIn(danger.color), "the dot, where no icon is given")
    }

    /**
     * On a fill that is not the theme's ground an outlined tag is written in what is written there, its edge and its
     * dot too. A soft and a solid tag bring their own grounds, and keep their role's colours.
     */
    @Test
    fun on_a_fill_an_outlined_tag_is_written_in_what_is_written_there() = runComposeUiTest {
        val fill = TOLD_APART.success
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSurface(color = fill.container) {
                    Column {
                        PantrixTag(text = "Out", tone = TagTone.Danger, variant = TagVariant.Outline, tagKey = "out")
                        PantrixTag(text = "Dot", tone = TagTone.Danger, variant = TagVariant.Outline, dot = true)
                        PantrixTag(text = "Soft", tone = TagTone.Danger, tagKey = "soft")
                        PantrixTag(text = "Solid", tone = TagTone.Danger, variant = TagVariant.Solid)
                    }
                }
            }
        }
        val outlined = drawnAs("Tag_out")
        assertEquals(fill.onContainer, inkOf("Out"))
        assertClose(fill.onContainer, outlined[EDGE, outlined.height / 2], "the edge")
        assertClose(fill.container, outlined[INSIDE_THE_EDGE, outlined.height / 2], "and no fill of its own")
        assertEquals(TOLD_APART.danger.onContainer, inkOf("Soft"))
        val soft = drawnAs("Tag_soft")
        assertClose(TOLD_APART.danger.container, soft[soft.width - INSIDE_THE_EDGE, soft.height / 2], "its own fill")
        assertEquals(TOLD_APART.danger.onColor, inkOf("Solid"))
    }

    /** On a fill the outlined tag's dot is written there too. */
    @Test
    fun on_a_fill_an_outlined_tag_s_dot_is_what_is_written_there() = runComposeUiTest {
        val fill = TOLD_APART.success
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSurface(color = fill.container) {
                    PantrixTag(
                        text = "Dot",
                        tone = TagTone.Danger,
                        variant = TagVariant.Outline,
                        dot = true,
                        tagKey = "dot"
                    )
                }
            }
        }
        val drawn = drawnAs("Tag_dot")
        assertClose(fill.onContainer, drawn[DOT_MIDDLE, drawn.height / 2], "the dot")
    }

    /** Colours given are the tag's: its fill, its words, its edge, which a soft tag draws once it is given, its dot. */
    @Test
    fun a_colour_given_is_the_tag_s() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixTag(
                    text = "Own",
                    dot = true,
                    colors = TagColors(
                        container = OWN_PURPLE,
                        content = OWN_AMBER,
                        border = OWN_TEAL,
                        dot = OWN_ORANGE
                    ),
                    tagKey = "own"
                )
            }
        }
        val drawn = drawnAs("Tag_own")
        assertClose(OWN_PURPLE, drawn[drawn.width - INSIDE_THE_EDGE, drawn.height / 2], "the fill")
        assertEquals(OWN_AMBER, inkOf("Own"))
        assertClose(OWN_TEAL, drawn[EDGE, drawn.height / 2], "the edge")
        assertClose(OWN_ORANGE, drawn[DOT_MIDDLE, drawn.height / 2], "the dot")
    }

    /**
     * A fill given that is a role's brings the colour the theme pairs with it, for the words and the dot; one of the
     * theme's grounds is written in its text; a fill no role has keeps the tone's words and dot.
     */
    @Test
    fun a_role_s_fill_given_brings_its_pair_and_another_fill_does_not() = runComposeUiTest {
        var given by mutableStateOf(TOLD_APART.success.container)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixTag(
                    text = "Given",
                    tone = TagTone.Danger,
                    dot = true,
                    colors = TagColors(container = given),
                    tagKey = "given"
                )
            }
        }
        val danger = TOLD_APART.danger
        listOf(
            TOLD_APART.success.container to (TOLD_APART.success.onContainer to TOLD_APART.success.onContainer),
            TOLD_APART.surface to (TOLD_APART.textPrimary to danger.color),
            OWN_PURPLE to (danger.onContainer to danger.color)
        ).forEach { (fill, inks) ->
            given = fill
            waitForIdle()
            assertEquals(inks.first, inkOf("Given"), "the words on $fill")
            val drawn = drawnAs("Tag_given")
            assertClose(inks.second, drawn[DOT_MIDDLE, drawn.height / 2], "the dot on $fill")
        }
    }

    private fun ComposeUiTest.fillOf(tone: TagTone): Color {
        val drawn = drawnAs(tagOf(tone))
        return drawn[drawn.width - INSIDE_THE_EDGE, drawn.height / 2]
    }
}

/** A tag in each tone, in [variant], each named and tagged by its tone. */
@Composable
private fun Tags(variant: TagVariant) {
    TagTone.entries.forEach { tone ->
        PantrixTag(text = tone.name, tone = tone, variant = variant, tagKey = tone.name)
    }
}

private fun tagOf(tone: TagTone): String = "Tag_${tone.name.lowercase()}"

/** Each tone's role, written out here, so that a tone that took another role's colours is told. */
private val ROLES: List<Pair<TagTone, PantrixColor>> = listOf(
    TagTone.Primary to TOLD_APART.primary,
    TagTone.Info to TOLD_APART.info,
    TagTone.Success to TOLD_APART.success,
    TagTone.Warning to TOLD_APART.warning,
    TagTone.Danger to TOLD_APART.danger,
    TagTone.Neutral to TOLD_APART.neutral
)

/** Whether the mark before the words, the icon's or the dot's room past the tag's own, shows [color] anywhere. */
private fun PixelMap.marksIn(color: Color): Boolean = (MARK_START until MARK_START + ICON_PIXELS).any { x ->
    (0 until height).any { y -> this[x, y].isCloseTo(color) }
}

/** Inside the 1dp edge, at the middle of the tag's height. */
private const val EDGE = 1

/** Past the edge, in the room before the mark: 2dp in. */
private const val INSIDE_THE_EDGE = 8

/** Where the mark starts: the tag's 8dp of room. */
private const val MARK_START = 32

/** The middle of the 6dp dot, from the tag's side. */
private const val DOT_MIDDLE = MARK_START + 12

/** The 14dp icon. */
private const val ICON_PIXELS = 56
