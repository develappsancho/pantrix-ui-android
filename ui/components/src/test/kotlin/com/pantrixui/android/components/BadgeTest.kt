package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.badge.BadgeStyle
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.badgeLabel
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.LocalPantrixTypography
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A badge is a count or a dot on one of the theme's roles. A count is a circle around one digit and a pill around
 * more, with its number in the middle, and reads `99+` above the most it writes out. It grows with the font scale and
 * keeps its shape. A screen reader hears its description, or nothing.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class BadgeTest {
    @Test
    fun a_count_is_written_out_up_to_the_most_and_capped_above_it() {
        assertEquals("3", badgeLabel(count = 3, maxCount = 99))
        assertEquals("99", badgeLabel(count = 99, maxCount = 99))
        assertEquals("99+", badgeLabel(count = 100, maxCount = 99))
        assertEquals("9+", badgeLabel(count = 10, maxCount = 9))
        assertEquals("9", badgeLabel(count = 9, maxCount = 9))
        assertEquals("999+", badgeLabel(count = Long.MAX_VALUE, maxCount = 999))
    }

    /** Nothing to count is still a count: taking the badge away is the caller's to do. */
    @Test
    fun zero_is_written_as_zero_and_a_dot_has_no_number() {
        assertEquals("0", badgeLabel(count = 0, maxCount = 99))
        assertNull(badgeLabel(count = null, maxCount = 99))
    }

    /** A number a server got wrong is no reason to bring an app down. */
    @Test
    fun a_count_below_zero_is_written_as_zero() {
        assertEquals("0", badgeLabel(count = -1, maxCount = 99))
        assertEquals("0", badgeLabel(count = Long.MIN_VALUE, maxCount = 1))
    }

    /** The most is written by the developer and not counted: a wrong one is a mistake to hear of at once. */
    @Test
    fun a_most_that_is_not_positive_is_refused() {
        assertFailsWith<IllegalArgumentException> { badgeLabel(count = 3, maxCount = 0) }
        assertFailsWith<IllegalArgumentException> { badgeLabel(count = 3, maxCount = -1) }
        assertFailsWith<IllegalArgumentException> { badgeLabel(count = null, maxCount = 0) }
        assertEquals("1+", badgeLabel(count = 2, maxCount = 1))
    }

    /**
     * A compact badge writes its count short by the thousand, as a card writes its figure, whole below a thousand and
     * uncut by its most; in Turkish as Turkish writes a quantity short, and in Arabic in Arabic's digits.
     */
    @Test
    fun a_compact_count_is_written_short_by_the_thousand_in_the_language() {
        val english = PantrixStrings.English
        assertEquals("884.4K", badgeLabel(count = 884_400, maxCount = 99, compact = true, strings = english))
        assertEquals("999", badgeLabel(count = 999, maxCount = 9, compact = true, strings = english))
        assertEquals("3.2B", badgeLabel(count = 3_200_000_000, maxCount = 99, compact = true, strings = english))
        assertEquals("0", badgeLabel(count = -4, maxCount = 99, compact = true, strings = english))
        assertNull(badgeLabel(count = null, maxCount = 99, compact = true, strings = english))
        val turkish = PantrixStrings.Turkish
        assertEquals("884,4\u00A0B", badgeLabel(count = 884_400, maxCount = 99, compact = true, strings = turkish))
        val arabic = PantrixStrings.Arabic
        val written = badgeLabel(count = 884_400, maxCount = 99, compact = true, strings = arabic)
        assertEquals(arabic.compact(884_400), written)
        assertTrue(written.orEmpty().none { it in '0'..'9' }, "Arabic's digits: $written")
        assertEquals("\u0669\u0669+", badgeLabel(count = 120, maxCount = 99, strings = arabic))
    }

    /** A count as a Long draws the same badge as an Int, and one past an Int's range is written too. */
    @Test
    fun a_badge_of_a_long_count_and_a_compact_one_read_what_they_show() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixBadge(count = 884_400, contentDescription = UNREAD, compact = true, tagKey = "short")
                    PantrixBadge(count = 3L, contentDescription = UNREAD, tagKey = "long")
                    PantrixBadge(count = 3_200_000_000L, contentDescription = UNREAD, compact = true, tagKey = "huge")
                    PantrixBadge(count = 120L, maxCount = 99, contentDescription = UNREAD, tagKey = "capped")
                    PantrixBadge(count = null as Long?, contentDescription = UNREAD, tagKey = "dot")
                }
            }
        }
        onNodeWithTag("Badge_short").assertTextEquals("884.4K")
        onNodeWithTag("Badge_long").assertTextEquals("3")
        onNodeWithTag("Badge_huge").assertTextEquals("3.2B")
        onNodeWithTag("Badge_capped").assertTextEquals("99+")
        onNodeWithTag("Badge_dot").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
        onNodeWithTag("Badge_short").assertContentDescriptionEquals(UNREAD)
    }

    /** A described badge has its number for its text, which is how a test reads what it shows. */
    @Test
    fun a_badge_reads_its_count_and_a_dot_reads_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixBadge(count = 3, contentDescription = UNREAD, tagKey = "count")
                    PantrixBadge(count = 120, contentDescription = UNREAD, tagKey = "capped")
                    PantrixBadge(count = 10, maxCount = 9, contentDescription = UNREAD, tagKey = "low_cap")
                    PantrixBadge(count = -4, contentDescription = UNREAD, tagKey = "wrong")
                    PantrixBadge(contentDescription = UNREAD, tagKey = "dot")
                }
            }
        }
        onNodeWithTag("Badge_count").assertTextEquals("3")
        onNodeWithTag("Badge_capped").assertTextEquals("99+")
        onNodeWithTag("Badge_low_cap").assertTextEquals("9+")
        onNodeWithTag("Badge_wrong").assertTextEquals("0")
        onNodeWithTag("Badge_dot").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
    }

    @Test
    fun a_dot_and_a_digit_take_their_style_s_sizes() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixBadge(tagKey = "dot")
                    PantrixBadge(count = 3, tagKey = "count")
                }
            }
        }
        onNodeWithTag("Badge_dot").assertWidthIsEqualTo(6.dp).assertHeightIsEqualTo(6.dp)
        onNodeWithTag("Badge_count").assertWidthIsEqualTo(16.dp).assertHeightIsEqualTo(16.dp)
    }

    /** The theme's zero is wider than the room its padding leaves in a circle: by its width it made an oval. */
    @Test
    fun one_digit_sits_in_a_circle_whichever_digit_it_is() = runComposeUiTest {
        setContent {
            TestTheme { Column { DIGITS.forEach { digit -> PantrixBadge(count = digit, tagKey = "of_$digit") } } }
        }
        DIGITS.forEach { digit ->
            onNodeWithTag("Badge_of_$digit").assertWidthIsEqualTo(16.dp).assertHeightIsEqualTo(16.dp)
        }
    }

    @Test
    fun a_pill_is_as_wide_as_its_number_and_the_room_on_its_two_sides() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixBadge(count = 8, tagKey = "one")
                    PantrixBadge(count = 88, tagKey = "two")
                    PantrixBadge(count = 888, maxCount = 999, tagKey = "three")
                    PantrixBadge(count = 888, maxCount = 999, style = ROOMY, tagKey = "roomy")
                    PantrixBadge(count = 888, maxCount = 999, style = TIGHT, tagKey = "tight")
                }
            }
        }
        val one = widthOf("one")
        val two = widthOf("two")
        val three = widthOf("three")
        assertTrue(two > one && three > two, "the widths of one, two and three digits are $one, $two and $three")
        // With no room beside it a pill is as wide as its number: a third of that is a digit, and what a digit adds.
        val digit = widthOf("tight") / 3
        assertTrue(abs((three - two - digit).value) <= 1f, "a third digit adds ${three - two}, and a digit is $digit")
        assertEquals(three + 12.dp, widthOf("roomy"), "the width with 10dp beside the number and not 4dp")
        assertEquals(three - 8.dp, widthOf("tight"), "the width with nothing beside the number")
        listOf("one", "two", "three", "roomy", "tight").forEach { key ->
            onNodeWithTag("Badge_$key").assertHeightIsEqualTo(16.dp)
        }
    }

    @Test
    fun a_pill_is_as_wide_as_its_style_s_least_and_never_narrower_than_it_is_tall() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixBadge(count = 3, style = BadgeStyle(minWidth = 40.dp), tagKey = "wide")
                    PantrixBadge(count = 3, style = BadgeStyle(minWidth = 4.dp), tagKey = "narrow")
                    PantrixBadge(count = 3, style = BadgeStyle(height = 24.dp, minWidth = 4.dp), tagKey = "tall")
                }
            }
        }
        onNodeWithTag("Badge_wide").assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(16.dp)
        onNodeWithTag("Badge_narrow").assertWidthIsEqualTo(16.dp).assertHeightIsEqualTo(16.dp)
        onNodeWithTag("Badge_tall").assertWidthIsEqualTo(24.dp).assertHeightIsEqualTo(24.dp)
    }

    /**
     * A number is text, and grows when the user asks for larger text. The pill grows with it, and one digit stays in
     * a circle: taller alone, it was an oval standing on its end.
     */
    @Test
    fun a_number_set_larger_makes_the_badge_taller_and_one_digit_keeps_its_circle() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, LARGE_TYPE)) {
                    Column {
                        DIGITS.forEach { digit -> PantrixBadge(count = digit, tagKey = "of_$digit") }
                        PantrixBadge(count = 88, tagKey = "two")
                        PantrixBadge(tagKey = "dot")
                    }
                }
            }
        }
        DIGITS.forEach { digit ->
            val bounds = onNodeWithTag("Badge_of_$digit").getUnclippedBoundsInRoot()
            assertTrue(bounds.height > 20.dp, "the badge of $digit is ${bounds.height} tall at twice the font scale")
            assertEquals(bounds.height, bounds.width, "the width of the badge of $digit at twice the font scale")
        }
        val two = onNodeWithTag("Badge_two").getUnclippedBoundsInRoot()
        assertTrue(two.width > two.height, "two digits are in a badge ${two.width} wide and ${two.height} tall")
        // A dot has nothing to read, and stays the mark it is.
        onNodeWithTag("Badge_dot").assertWidthIsEqualTo(6.dp).assertHeightIsEqualTo(6.dp)
    }

    /** The room around a number is air, and a mark is not: a denser screen has the same dot. */
    @Test
    fun density_scales_the_pill_and_leaves_the_dot() = runComposeUiTest {
        setContent {
            Column {
                PantrixDensity.entries.forEach { density ->
                    TestTheme(density = density) {
                        PantrixBadge(count = 88, style = BadgeStyle(height = 40.dp), tagKey = "${density.name}_pill")
                        PantrixBadge(tagKey = "${density.name}_dot")
                    }
                }
            }
        }
        val comfortable = widthOf("comfortable_pill")
        PantrixDensity.entries.forEach { density ->
            val name = density.name.lowercase()
            onNodeWithTag("Badge_${name}_pill").assertHeightIsEqualTo(40.dp * density.scale)
            onNodeWithTag("Badge_${name}_dot").assertWidthIsEqualTo(6.dp).assertHeightIsEqualTo(6.dp)
        }
        // The pill is the height it has here, 40dp, at the least: wider where the height is more.
        assertEquals(40.dp, comfortable, "the width of a pill whose height is more than its number needs")
        val spacious = 40.dp * PantrixDensity.Spacious.scale
        assertEquals(spacious, widthOf("spacious_pill"), "the width at the spacious density")
    }

    @Test
    fun a_call_s_style_goes_over_the_theme_s_and_a_modifier_over_both() = runComposeUiTest {
        setContent {
            TestTheme {
                val theme = BadgeStyle(dotSize = 10.dp, height = 24.dp, minWidth = 24.dp)
                ProvidePantrixStyles(pantrixStyles(BadgeStyle.override(theme))) {
                    Column {
                        PantrixBadge(tagKey = "theme_dot")
                        PantrixBadge(count = 3, tagKey = "theme_count")
                        PantrixBadge(style = BadgeStyle(dotSize = 12.dp), tagKey = "call_dot")
                        PantrixBadge(count = 3, style = BadgeStyle(height = 32.dp), tagKey = "call_count")
                        PantrixBadge(modifier = Modifier.size(20.dp), tagKey = "sized_dot")
                        PantrixBadge(modifier = Modifier.size(48.dp, 36.dp), count = 3, tagKey = "sized_count")
                    }
                }
            }
        }
        onNodeWithTag("Badge_theme_dot").assertWidthIsEqualTo(10.dp).assertHeightIsEqualTo(10.dp)
        onNodeWithTag("Badge_theme_count").assertWidthIsEqualTo(24.dp).assertHeightIsEqualTo(24.dp)
        onNodeWithTag("Badge_call_dot").assertWidthIsEqualTo(12.dp).assertHeightIsEqualTo(12.dp)
        onNodeWithTag("Badge_call_count").assertWidthIsEqualTo(32.dp).assertHeightIsEqualTo(32.dp)
        onNodeWithTag("Badge_sized_dot").assertWidthIsEqualTo(20.dp).assertHeightIsEqualTo(20.dp)
        onNodeWithTag("Badge_sized_count").assertWidthIsEqualTo(48.dp).assertHeightIsEqualTo(36.dp)
    }

    @Test
    fun the_number_is_in_the_middle_of_the_pill_from_side_to_side() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.background(PAGE)) {
                    Magnified {
                        SYMMETRIC.forEach { count -> PantrixBadge(count = count, maxCount = 999, tagKey = "of_$count") }
                        PantrixBadge(modifier = Modifier.size(60.dp, 30.dp), count = 0, tagKey = "sized")
                    }
                }
            }
        }
        (SYMMETRIC.map { "of_$it" } + "sized").forEach { key ->
            val pixels = pixelsOf(key)
            val ink = pixels.number()
            val leftOver = ink.left - (pixels.width - ink.right)
            // A digit has a little more room on one side of it than on the other in its own width: a dp, at the most.
            assertTrue(
                abs(leftOver) <= WHOLE_PIXELS + MAGNIFIED,
                "the number of $key is $leftOver pixels further from the left"
            )
        }
        // In a badge that is given a size the number is in the middle top to bottom too.
        val sized = pixelsOf("sized")
        val above = sized.number().top - (sized.height - sized.number().bottom)
        assertTrue(abs(above) <= WHOLE_PIXELS * 2, "in a badge given a size the number is $above further from the top")
    }

    @Test
    fun a_pill_has_round_ends_and_a_dot_is_a_circle_with_nothing_on_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.background(PAGE)) {
                    Magnified {
                        PantrixBadge(count = 88, tagKey = "pill")
                        PantrixBadge(tagKey = "dot")
                    }
                }
            }
        }
        listOf("pill", "dot").forEach { key ->
            val pixels = pixelsOf(key)
            listOf(0 to 0, pixels.width - 1 to 0, 0 to pixels.height - 1, pixels.width - 1 to pixels.height - 1)
                .forEach { (x, y) -> assertClose(PAGE, pixels[x, y], "the corner $x, $y of the $key") }
            assertClose(TONE, pixels[1, pixels.height / 2], "the left end of the $key")
            assertClose(TONE, pixels[pixels.width - 2, pixels.height / 2], "the right end of the $key")
            assertClose(TONE, pixels[pixels.height / 2, 1], "the top of the $key")
        }
        // An eighth of the height in from a corner is outside an end that is half a circle, and inside any corner less
        // round than that.
        val pill = pixelsOf("pill")
        val eighth = pill.height / 8
        assertClose(PAGE, pill[eighth, eighth], "beside the round end of the pill")
        assertClose(PAGE, pill[pill.width - 1 - eighth, pill.height - 1 - eighth], "beside the pill's other end")
        assertNull(pixelsOf("dot").boundsOf(ON_TONE), "what is drawn on a dot")
        assertNotNull(pixelsOf("pill").boundsOf(ON_TONE), "no number is drawn on the pill")
    }

    @Test
    fun each_tone_fills_the_badge_from_its_role_in_both_themes() = runComposeUiTest {
        setContent {
            Row(Modifier.background(PAGE)) {
                TestTheme { Tones(theme = "light") }
                TestTheme(dark = true) { Tones(theme = "dark") }
            }
        }
        mapOf("light" to PantrixColors.Light, "dark" to PantrixColors.Dark).forEach { (theme, colors) ->
            BadgeTone.entries.forEach { tone ->
                val role = colors.roleOf(tone)
                val name = tone.name.lowercase()
                val pill = pixelsOf("${theme}_${name}_count")
                assertClose(role.color, pill[2, pill.height / 2], "the $tone badge's fill in the $theme theme")
                assertNotNull(pill.boundsOf(role.onColor), "no digit of the $tone badge is in its content colour")
                val dot = pixelsOf("${theme}_${name}_dot")
                assertClose(role.color, dot[dot.width / 2, dot.height / 2], "the $tone dot in the $theme theme")
            }
        }
    }

    /** What needs attention is what a badge is most often for, and what Android's own badge is coloured for. */
    @Test
    fun the_default_tone_is_danger() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.background(PAGE)) {
                    Magnified {
                        PantrixBadge(count = 7, tagKey = "default")
                        PantrixBadge(count = 7, tone = BadgeTone.Danger, tagKey = "set")
                    }
                }
            }
        }
        assertSamePixels(pixelsOf("set"), pixelsOf("default"), "a badge given no tone")
    }

    /**
     * Digits read from the left whichever way the page reads, and stand where they stand: a line that reads from the
     * right ends at its box's edge and starts a part of a pixel inside it, and a number placed by its box moved by
     * that part. A sign after the digits comes after them in the page's own direction: `99+` is `+99` to the eye in
     * a right-to-left layout.
     */
    @Test
    fun digits_are_the_same_in_a_right_to_left_layout_and_a_capped_count_turns() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.background(PAGE)) {
                    Magnified {
                        Column {
                            EITHER_WAY.forEach { PantrixBadge(count = it, maxCount = 999, tagKey = "ltr_$it") }
                            PantrixBadge(count = 120, tagKey = "capped_ltr")
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Column {
                                EITHER_WAY.forEach { PantrixBadge(count = it, maxCount = 999, tagKey = "rtl_$it") }
                                PantrixBadge(count = 120, tagKey = "capped_rtl")
                            }
                        }
                    }
                }
            }
        }
        EITHER_WAY.forEach { count ->
            assertNearlySamePixels(pixelsOf("ltr_$count"), pixelsOf("rtl_$count"), "$count in a right-to-left layout")
        }
        val ltr = pixelsOf("capped_ltr")
        val rtl = pixelsOf("capped_rtl")
        assertEquals(ltr.width to ltr.height, rtl.width to rtl.height, "the size of a capped count either way")
        assertTrue(ltr.differsFrom(rtl), "a capped count reads the same in a right-to-left layout")
    }

    /** What is drawn is kept from one frame to the next, and must not be kept past what it was drawn from. */
    @Test
    fun a_badge_follows_its_count_its_tone_and_its_style() = runComposeUiTest {
        var shown by mutableStateOf(Shown(count = 3))
        setContent {
            TestTheme {
                Column(Modifier.background(PAGE)) {
                    Magnified {
                        Changing(shown = shown, key = "kept")
                        // A badge that is made anew each time: what the one above has to look like.
                        key(shown) { Changing(shown = shown, key = "new") }
                    }
                }
            }
        }
        listOf(
            Shown(count = 4),
            Shown(count = 4, tone = BadgeTone.Success),
            Shown(count = 44, tone = BadgeTone.Success),
            Shown(count = 44, tone = BadgeTone.Success, style = BadgeStyle(height = 24.dp)),
            Shown(count = 120, tone = BadgeTone.Success),
            Shown(count = 120, tone = BadgeTone.Success, maxCount = 9),
            Shown(count = null, tone = BadgeTone.Success),
            Shown(count = null, tone = BadgeTone.Warning)
        ).forEach { next ->
            val before = pixelsOf("kept")
            shown = next
            waitForIdle()
            val after = pixelsOf("kept")
            assertSamePixels(pixelsOf("new"), after, "the badge after it became $next")
            assertTrue(before.differsFrom(after), "the badge looks as it did before it became $next")
        }
    }

    @Test
    fun a_badge_follows_the_theme_the_font_scale_and_the_density_when_they_change() = runComposeUiTest {
        var around by mutableStateOf(Around())
        setContent {
            TestTheme(dark = around.dark) {
                val density = Density(LocalDensity.current.density * around.density, around.fontScale)
                CompositionLocalProvider(LocalDensity provides density) {
                    Column(Modifier.background(PAGE)) {
                        PantrixBadge(count = 42, tagKey = "kept")
                        key(around) { PantrixBadge(count = 42, tagKey = "new") }
                    }
                }
            }
        }
        listOf(
            Around(dark = true),
            Around(dark = true, fontScale = LARGE_TYPE),
            Around(dark = true, fontScale = LARGE_TYPE, density = 3f)
        ).forEach { next ->
            val before = pixelsOf("kept")
            around = next
            waitForIdle()
            val after = pixelsOf("kept")
            assertSamePixels(pixelsOf("new"), after, "the badge after its surroundings became $next")
            assertTrue(before.differsFrom(after), "the badge looks as it did before its surroundings became $next")
        }
    }

    /** The number is set in the theme's caption type: a brand that changes the face changes the badges with it. */
    @Test
    fun a_badge_follows_the_theme_s_type() = runComposeUiTest {
        var spaced by mutableStateOf(false)
        setContent {
            TestTheme {
                val type = PantrixTheme.typography
                val caption = if (spaced) type.caption.copy(letterSpacing = WIDE_SPACING) else type.caption
                CompositionLocalProvider(LocalPantrixTypography provides type.copy(caption = caption)) {
                    Column(Modifier.background(PAGE)) {
                        PantrixBadge(count = 42, tagKey = "kept")
                        key(spaced) { PantrixBadge(count = 42, tagKey = "new") }
                    }
                }
            }
        }
        val before = pixelsOf("kept")
        spaced = true
        waitForIdle()
        assertSamePixels(pixelsOf("new"), pixelsOf("kept"), "the badge after the theme's type changed")
        assertTrue(pixelsOf("kept").width > before.width, "the badge is as wide as it was in the type it had")
    }

    /**
     * Hidden, it says nothing at all, its number neither. A tab or a row that is pressed as one takes in everything
     * in it says: a badge with its number for a text would be read as "Inbox, 3".
     */
    @Test
    fun an_undescribed_badge_is_hidden_from_screen_readers_and_says_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixBadge(count = 3, tagKey = "count")
                    PantrixBadge(tagKey = "dot")
                }
            }
        }
        onNodeWithTag("Badge_count")
            .assert(hiddenFromScreenReaders)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
        onNodeWithTag("Badge_dot").assert(hiddenFromScreenReaders)
    }

    /**
     * The number is the badge's own text and no node under it: a screen reader that reads a node's children after its
     * description would say "3 unread, 3".
     */
    @Test
    fun a_described_badge_says_its_description_and_is_one_node() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixBadge(count = 3, contentDescription = "3 unread", tagKey = "count")
                    PantrixBadge(tone = BadgeTone.Success, contentDescription = "Online", tagKey = "dot")
                }
            }
        }
        onNodeWithTag("Badge_count", useUnmergedTree = true)
            .assertContentDescriptionEquals("3 unread")
            .assertTextEquals("3")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.HideFromAccessibility))
            .onChildren()
            .assertCountEquals(0)
        onNodeWithTag("Badge_dot")
            .assertContentDescriptionEquals("Online")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.HideFromAccessibility))
    }

    @Test
    fun a_badge_is_tagged_only_when_it_is_given_a_key() = runComposeUiTest {
        setContent { TestTheme { PantrixBadge(count = 3, contentDescription = "3 unread") } }
        onNodeWithContentDescription("3 unread").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.TestTag))
    }

    /** What a badge sits on takes the press and the focus. */
    @Test
    fun a_badge_takes_no_press_and_no_focus() = runComposeUiTest {
        setContent { TestTheme { PantrixBadge(count = 3, contentDescription = "3 unread", tagKey = "count") } }
        onNodeWithTag("Badge_count")
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
    }

    private fun ComposeUiTest.widthOf(key: String): Dp = onNodeWithTag("Badge_$key").getUnclippedBoundsInRoot().width

    /**
     * A badge draws its number itself, from a text it lays out, and Android lays a text out its own way: a line's
     * measures are whole pixels, and a size in sp goes through a table where fonts are scaled up. The digits stand in
     * the middle of the pill, on the pixel they are put on, and one digit keeps its circle at the font scales a user
     * can set.
     */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun the_digits_stand_in_the_middle_of_the_pill_at_every_density() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column(Modifier.background(PAGE)) {
                    DENSITIES.forEachIndexed { index, density ->
                        CompositionLocalProvider(LocalDensity provides Density(density)) {
                            // In rows the window is wide enough for at four pixels to the dp: 400 of them.
                            FLAT_FOOTED.chunked(IN_A_ROW).forEach { row ->
                                Row { row.forEach { PantrixBadge(count = it, tagKey = "of_${it}_at_$index") } }
                            }
                        }
                    }
                }
            }
        }
        DENSITIES.forEachIndexed { index, density ->
            FLAT_FOOTED.forEach { count ->
                val pixels = pixelsOf("of_${count}_at_$index")
                val ink = pixels.numberRows()
                val set = pixels.height * TYPE_SHARE
                val above = ink.top - (pixels.height - ink.bottom)
                assertTrue(
                    abs(above) <= WHOLE_PIXELS + set * BETWEEN_FACES,
                    "at $density the digits of $count are $above further from the top, set in $set"
                )
                val baseline = (pixels.height / 2f + set * HALF_A_CAPITAL).roundToInt()
                assertEquals(baseline, ink.bottom, "the pixel the digits of $count stand on at $density")
            }
        }
    }

    /** Over a scale of 1.03 Android turns sp into pixels by a table, and not by one factor. */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun one_digit_keeps_its_circle_and_its_place_in_it_at_every_font_scale() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column(Modifier.background(PAGE)) {
                    FONT_SCALES.forEachIndexed { index, scale ->
                        CompositionLocalProvider(LocalDensity provides Density(FONT_SCALE_DENSITY, scale)) {
                            Row { ONE_DIGIT.forEach { PantrixBadge(count = it, tagKey = "of_${it}_scaled_$index") } }
                        }
                    }
                }
            }
        }
        val heights = FONT_SCALES.indices.map { index -> pixelsOf("of_1_scaled_$index").height }
        assertTrue(heights.last() > heights.first(), "the badge is as tall at every font scale: $heights")
        FONT_SCALES.forEachIndexed { index, scale ->
            ONE_DIGIT.forEach { count ->
                val pixels = pixelsOf("of_${count}_scaled_$index")
                assertEquals(pixels.height, pixels.width, "the width of the badge of $count at a font scale of $scale")
                val ink = pixels.numberRows()
                val above = ink.top - (pixels.height - ink.bottom)
                assertTrue(
                    abs(above) <= WHOLE_PIXELS + (ink.bottom - ink.top) * BETWEEN_FACES * 2,
                    "at a font scale of $scale the digit $count is $above further from the top"
                )
            }
        }
    }

    /** The badge [key] as it is drawn, with what is behind its round ends. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap =
        onNodeWithTag("Badge_$key").captureToImage().toPixelMap()

    /** Where the number is: every pixel nearer to the number's colour than to the pill's, inside its round ends. */
    private fun PixelMap.numberRows(): NumberRows {
        val columns = height / 4 until width - height / 4
        val rows = (0 until height).filter { y -> columns.any { x -> this[x, y].isNearerTo(ON_TONE, than = TONE) } }
        assertTrue(rows.isNotEmpty(), "no number is drawn on the badge")
        return NumberRows(top = rows.first(), bottom = rows.last() + 1)
    }

    private fun Color.isNearerTo(
        colour: Color,
        than: Color
    ): Boolean = distanceTo(colour) < distanceTo(than)

    private fun Color.distanceTo(other: Color): Float =
        abs(red - other.red) + abs(green - other.green) + abs(blue - other.blue)
}

/** What a badge that changes is given. */
private data class Shown(
    val count: Int?,
    val tone: BadgeTone = BadgeTone.Danger,
    val maxCount: Int = 99,
    val style: BadgeStyle? = null
)

/** What is around a badge and changes under it. */
private data class Around(
    val dark: Boolean = false,
    val fontScale: Float = 1f,
    val density: Float = 1f
)

/** A badge of [shown], in `Badge_[key]`. */
@Composable
private fun Changing(
    shown: Shown,
    key: String
) {
    PantrixBadge(count = shown.count, maxCount = shown.maxCount, tone = shown.tone, style = shown.style, tagKey = key)
}

/** A count and a dot in each tone, in `Badge_[theme]_<tone>_count` and `Badge_[theme]_<tone>_dot`. */
@Composable
private fun Tones(theme: String) {
    Magnified {
        Column {
            BadgeTone.entries.forEach { tone ->
                PantrixBadge(count = 7, tone = tone, tagKey = "${theme}_${tone.name}_count")
                PantrixBadge(tone = tone, tagKey = "${theme}_${tone.name}_dot")
            }
        }
    }
}

/** [content] with four times the pixels to the dp, so that a badge's digits cover whole pixels. */
@Composable
private fun Magnified(content: @Composable () -> Unit) {
    Scaled(by = MAGNIFIED, content = content)
}

/** [content] with [by] times the pixels to the dp. */
@Composable
private fun Scaled(
    by: Float,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density * by), content = content)
}

/**
 * Where a badge's number is: the smallest rectangle that holds every pixel in the content colour of the default tone,
 * or nearly, inside the pill's round ends.
 */
private fun PixelMap.number(): IntRect {
    val within = IntRect(height / 4, 0, width - height / 4, height)
    return assertNotNull(boundsWhere(within) { it.isNearerTo(ON_TONE, than = TONE) }, "no number is drawn on the badge")
}

/** Whether this colour is nearer to [colour] [than] to the other: on which side of a soft edge between them it is. */
private fun Color.isNearerTo(
    colour: Color,
    than: Color
): Boolean = distanceTo(colour) < distanceTo(than)

private fun Color.distanceTo(other: Color): Float =
    abs(red - other.red) + abs(green - other.green) + abs(blue - other.blue)

/** The smallest rectangle that holds every pixel of [within] that [matches], or null when none does. */
private fun PixelMap.boundsWhere(
    within: IntRect,
    matches: (Color) -> Boolean
): IntRect? {
    val marked = (within.top until within.bottom).flatMap { y ->
        (within.left until within.right).filter { x -> matches(this[x, y]) }.map { x -> x to y }
    }
    if (marked.isEmpty()) return null
    return IntRect(
        left = marked.minOf { it.first },
        top = marked.minOf { it.second },
        right = marked.maxOf { it.first } + 1,
        bottom = marked.maxOf { it.second } + 1
    )
}

/**
 * [actual] is [expected] but for a pixel here and there. The digits of a line that reads from the right are placed
 * from its right edge, and come to the same places to a hair: the soft edge of a digit can round the other way in a
 * few pixels. A number that is a part of a pixel off differs along every edge of every digit.
 */
private fun assertNearlySamePixels(
    expected: PixelMap,
    actual: PixelMap,
    what: String
) {
    assertEquals(expected.width to expected.height, actual.width to actual.height, "the sizes of the two, $what")
    val different = (0 until expected.height).sumOf { y ->
        (0 until expected.width).count { x -> !actual[x, y].isCloseTo(expected[x, y]) }
    }
    val few = expected.width * expected.height / A_PIXEL_HERE_AND_THERE
    assertTrue(different <= few, "$what, $different pixels differ, and $few may")
}

/** Whether any pixel of this image is not what it is in [other], an image of the same size. */
private fun PixelMap.differsFrom(other: PixelMap): Boolean = width != other.width ||
    height != other.height ||
    (0 until height).any { y -> (0 until width).any { x -> !this[x, y].isCloseTo(other[x, y]) } }

/** The role [tone] names, said again here: what the badge is held to. */
private fun PantrixColors.roleOf(tone: BadgeTone): PantrixColor = when (tone) {
    BadgeTone.Primary -> primary
    BadgeTone.Info -> info
    BadgeTone.Success -> success
    BadgeTone.Warning -> warning
    BadgeTone.Danger -> danger
    BadgeTone.Neutral -> neutral
}

/** The fill and the content colour of the default tone in the light theme. */
private val TONE = PantrixColors.Light.danger.color
private val ON_TONE = PantrixColors.Light.danger.onColor

/** A colour no theme has, behind the badges: the light theme's surfaces are the white its numbers are written in. */
private val PAGE = Color(0xFF00C853)

private val DIGITS = (0..9).toList()

/** What a badge is described by where a test reads its text: only a described badge has one. */
private const val UNREAD = "unread"

/** A style with more room beside the number than the preset's 4dp, and one with none. */
private val ROOMY = BadgeStyle(horizontalPadding = 10.dp)
private val TIGHT = BadgeStyle(horizontalPadding = 0.dp)

/** Counts of one, two and three digits, whose widths end on different parts of a pixel. */
private val EITHER_WAY = listOf(1, 4, 7, 8, 11, 27, 42, 88, 114, 808)

/** One pixel in this many may differ between two drawings of the same digits placed from the two ends of a line. */
private const val A_PIXEL_HERE_AND_THERE = 200

/** Room between digits wide enough to make a number wider whatever the face. */
private val WIDE_SPACING = 6.sp

/** Counts whose digits look the same from both sides, so that their middle is the middle of what is drawn. */
private val SYMMETRIC = listOf(0, 8, 88, 808)

/** The densities of an mdpi screen, of phones, and one no screen has, where every edge is on a whole pixel or not. */
private val DENSITIES = listOf(1f, 2f, 2.625f, 3f, 4f)
private const val MAGNIFIED = 4f
private const val LARGE_TYPE = 2f

/** The caption type's size as a share of the height of an Android badge: 11sp in 16dp. */
private const val TYPE_SHARE = 11f / 16f

/** What the badge takes for half the height of a digit, as a share of the size it is set in. */
private const val HALF_A_CAPITAL = 0.36f

/** What rounding to whole pixels leaves between two measures of the same thing. */
private const val WHOLE_PIXELS = 2

/** Twice what one face's digits differ from another's by, as a share of the size: once above and once below. */
private const val BETWEEN_FACES = 0.03f

/** The rows a badge's number is drawn in, the bottom one past the last. */
private data class NumberRows(
    val top: Int,
    val bottom: Int
)

/** Counts whose digits have flat feet: their lowest pixels are on the baseline. */
private val ONE_DIGIT = listOf(1, 2, 4, 7)
private val FLAT_FOOTED = ONE_DIGIT + listOf(11, 27, 114)

private const val IN_A_ROW = 4

private const val FONT_SCALE_DENSITY = 3f

/** The font scales a user can set: as set, under the one Android scales by a table from, and over it. */
private val FONT_SCALES = listOf(1f, 1.02f, 1.3f, 2f)

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
