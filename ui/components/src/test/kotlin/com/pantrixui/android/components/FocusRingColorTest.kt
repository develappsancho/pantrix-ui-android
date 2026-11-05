package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonColors
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.pantrixTextLinkStyles
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a focus ring is drawn in. The theme's ring is a colour for the theme's own grounds: on a fill it is what is
 * written on that fill, as a line is, since on a fill of the brand's colour the theme's ring is hardly told from the
 * fill. A ring around a control follows what the control stands on; a ring inside a control with colours of its own
 * follows those.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FocusRingColorTest {
    /**
     * Each control whose ring is drawn on what is around it, or inside it where it has no fill of its own: on a
     * ground the theme's ring, and on a fill what the fill says is written on it.
     */
    @Test
    fun a_ring_on_what_a_control_stands_on_is_the_theme_s_on_a_ground_and_what_is_written_on_a_fill() =
        runComposeUiTest {
            var shown by mutableStateOf(STANDING.first())
            var filled by mutableStateOf(false)
            setKeyboardContent {
                TestTheme(colors = TOLD_APART) { key(shown, filled) { Stand(filled) { shown.content() } } }
            }
            STANDING.forEach { control ->
                listOf(false, true).forEach { onAFill ->
                    shown = control
                    filled = onAFill
                    waitForIdle()
                    val expected = if (onAFill) WRITTEN else TOLD_APART.focusRing
                    val where = if (onAFill) "on a fill" else "on a ground"
                    assertEquals(setOf(expected), ringOf(STAND, control.focus, RINGS), "${control.name} $where")
                }
            }
        }

    /**
     * A ground that tells its content one of the theme's own inks is a ground still: a text field does that for the
     * icons in its slots, and a card on the theme's background for its texts. The ring there is the theme's.
     */
    @Test
    fun a_ring_where_the_theme_s_own_ink_is_written_is_the_theme_s() = runComposeUiTest {
        var ink by mutableStateOf(Color.Unspecified)
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    FocusAway()
                    key(ink) {
                        Box(Modifier.testTag(STAND).background(PantrixTheme.colors.surface).padding(12.dp)) {
                            ProvidePantrixContentColor(ink) {
                                PantrixButton(text = "Save", onClick = {}, tagKey = "ring")
                            }
                        }
                    }
                }
            }
        }
        val theme = TOLD_APART
        listOf(theme.onSurface, theme.textPrimary, theme.textSecondary).forEach { own ->
            ink = own
            waitForIdle()
            assertEquals(setOf(theme.focusRing), ringOf(STAND, "Button_ring", RINGS + own), "where $own is written")
        }
        ink = OWN_PINK
        waitForIdle()
        assertEquals(setOf(OWN_PINK), ringOf(STAND, "Button_ring", RINGS + OWN_PINK), "where another is written")
    }

    /** A chip's cross has its ring inside the chip: on the chip's own fill it is what the chip writes there. */
    @Test
    fun the_ring_of_a_chip_s_cross_is_what_is_written_on_the_chip_s_own_fill() = runComposeUiTest {
        var own by mutableStateOf<ChipColors?>(null)
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                key(own) {
                    Stand(filled = false) {
                        PantrixChip(label = "Kotlin", onClick = null, onRemove = {}, colors = own, tagKey = "ring")
                    }
                }
            }
        }
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(STAND, "ChipRemove_ring", RINGS + OWN_PINK))
        own = ChipColors(container = FILL, content = OWN_TEAL, icon = OWN_PINK)
        waitForIdle()
        assertEquals(setOf(OWN_PINK), ringOf(STAND, "ChipRemove_ring", RINGS + OWN_PINK))
    }

    /**
     * A segment's ring is inside the segment, on the pill or on the track: the theme's on the theme's two fills, and
     * on a fill of the caller's what the segment is written in there.
     */
    @Test
    fun a_segment_s_ring_is_what_the_segment_is_written_in_on_a_fill_of_its_own() = runComposeUiTest {
        var colors by mutableStateOf<SegmentButtonColors?>(null)
        var chosen by mutableStateOf<String?>("day")
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                key(colors, chosen) {
                    Stand(filled = false) {
                        PantrixSegmentButton(
                            options = listOf(SegmentOption("day", "Day"), SegmentOption("week", "Week")),
                            selected = chosen,
                            onSelect = {},
                            modifier = Modifier.width(200.dp),
                            colors = colors,
                            tagKey = "ring"
                        )
                    }
                }
            }
        }
        val among = RINGS + listOf(OWN_PINK, OWN_TEAL)
        val first = "SegmentButton_ring.Segment_0"
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(STAND, first, among), "on the theme's pill")
        chosen = null
        waitForIdle()
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(STAND, first, among), "on the theme's track")
        colors = SegmentButtonColors(pill = OWN_PURPLE, selectedContent = OWN_PINK)
        chosen = "day"
        waitForIdle()
        assertEquals(setOf(OWN_PINK), ringOf(STAND, first, among), "on a pill of its own")
        chosen = null
        waitForIdle()
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(STAND, first, among), "on the theme's track beside that pill")
        colors = SegmentButtonColors(track = FILL, unselectedContent = OWN_TEAL)
        waitForIdle()
        assertEquals(setOf(OWN_TEAL), ringOf(STAND, first, among), "on a track of its own")
        chosen = "day"
        waitForIdle()
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(STAND, first, among), "on the theme's pill on that track")
    }

    /** A link's mark of the focus is a tint of the ring, and so of what is written where the link stands. */
    @Test
    fun a_link_s_mark_of_the_focus_follows_what_it_stands_on() = runComposeUiTest {
        lateinit var onAGround: TextLinkStyles
        lateinit var onAFill: TextLinkStyles
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                onAGround = pantrixTextLinkStyles()
                PantrixSurface(color = FILL, contentColor = WRITTEN) { onAFill = pantrixTextLinkStyles() }
            }
        }
        val ground = onAGround.focusedStyle!!.background
        val fill = onAFill.focusedStyle!!.background
        assertEquals(TOLD_APART.focusRing, ground.copy(alpha = 1f))
        assertEquals(WRITTEN, fill.copy(alpha = 1f))
        assertEquals(ground.alpha, fill.alpha, "as faint on a fill as on a ground")
    }
}

/** A control, and the tag of the part of it that takes the focus. */
private class Standing(
    val name: String,
    val focus: String,
    val content: @Composable () -> Unit
)

/** What a control stands on: the theme's surface, or a fill that says [WRITTEN] is written on it. */
@Composable
private fun Stand(
    filled: Boolean,
    content: @Composable () -> Unit
) {
    Column {
        FocusAway()
        if (filled) {
            PantrixSurface(modifier = Modifier.testTag(STAND), color = FILL, contentColor = WRITTEN) {
                Box(Modifier.padding(12.dp)) { content() }
            }
        } else {
            Box(Modifier.testTag(STAND).background(PantrixTheme.colors.surface).padding(12.dp)) { content() }
        }
    }
}

private const val STAND = "stand"
private val FILL = OWN_BROWN
private val WRITTEN = OWN_AMBER

/** What a ring could be drawn in: the theme's, or what is written on the fill. */
private val RINGS = listOf(TOLD_APART.focusRing, WRITTEN)

private val STANDING = listOf(
    Standing("a button", "Button_ring") { PantrixButton(text = "Save", onClick = {}, tagKey = "ring") },
    Standing("an icon button", "IconButton_ring") {
        PantrixIconButton(imageVector = PantrixIcons.Star, contentDescription = "Star", onClick = {}, tagKey = "ring")
    },
    Standing("a chip", "Chip_ring") { PantrixChip(label = "Kotlin", onClick = {}, tagKey = "ring") },
    Standing("a chip's cross", "ChipRemove_ring") {
        PantrixChip(label = "Kotlin", onClick = null, onRemove = {}, tagKey = "ring")
    },
    Standing("a checkbox", "Checkbox_ring") { PantrixCheckbox(checked = false, onCheckedChange = {}, tagKey = "ring") },
    Standing("a radio button", "RadioButton_ring") {
        PantrixRadioButton(selected = false, onClick = {}, tagKey = "ring")
    },
    Standing("a switch", "SwitchButton_ring") {
        PantrixSwitchButton(checked = false, onCheckedChange = {}, tagKey = "ring")
    }
)
