package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.avatar.AvatarColors
import com.pantrixui.android.components.elements.avatar.AvatarStyle
import com.pantrixui.android.components.elements.avatar.AvatarTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * An avatar is the picture of a person or a thing. It draws the initials it is given as they are written, two letters
 * of them, in the middle of its shape and at a share of its size, or an icon where it has none, on one of the theme's
 * roles. A picture fills it over them, cut to its shape. A screen reader hears an image by its description, or
 * nothing.
 */
@OptIn(ExperimentalTestApi::class)
@Suppress("LargeClass") // Every behaviour of the avatar, its letters, its icon and its picture.
@RunWith(RobolectricTestRunner::class)
class AvatarTest {
    @Test
    fun the_initials_are_drawn_as_they_are_written() = runComposeUiTest {
        setContent { TestTheme { PantrixAvatar(contentDescription = NAME, initials = "ik", tagKey = "member") } }
        // Not "IK": an i in upper case is one letter in Turkish and another everywhere else.
        onNodeWithTag("Avatar_member").assertTextEquals("ik")
    }

    @Test
    fun two_letters_are_kept_without_the_spaces_around_and_between_them() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixAvatar(contentDescription = NAME, initials = " Ada Lovelace ", tagKey = "name")
                    PantrixAvatar(contentDescription = NAME, initials = "A L", tagKey = "spaced")
                }
            }
        }
        onNodeWithTag("Avatar_name").assertTextEquals("Ad")
        // A space is not a letter: kept, it would take the second letter's place and push the first off the middle.
        onNodeWithTag("Avatar_spaced").assertTextEquals("AL")
    }

    /** Cut by chars, the rocket lost its second half and was drawn as an empty box. */
    @Test
    fun a_letter_written_in_two_chars_is_kept_whole() = runComposeUiTest {
        setContent {
            TestTheme { PantrixAvatar(contentDescription = NAME, initials = "A${ROCKET}x", tagKey = "team") }
        }
        onNodeWithTag("Avatar_team").assertTextEquals("A$ROCKET")
    }

    /**
     * A letter the theme's face has not got is drawn in another, which may rise higher than it. The line is then as
     * tall as the taller of the two, and the capital beside that letter still stands on the pixel it is put on.
     */
    @Test
    fun a_letter_of_another_face_leaves_the_capital_beside_it_on_its_pixel() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    Column { SIZES.forEach { size -> Letters("H$IDEOGRAPH", key = "after_$size", size = size.dp) } }
                    Column { SIZES.forEach { size -> Letters("${IDEOGRAPH}H", key = "before_$size", size = size.dp) } }
                }
            }
        }
        SIZES.forEach { size ->
            // The two letters are in the middle: two fifths of the avatar at the end the capital is at hold only it.
            val after = pixelsOf("after_$size")
            val before = pixelsOf("before_$size")
            val start = IntRect(0, 0, after.width * 2 / 5, after.height)
            val end = IntRect(before.width * 3 / 5, 0, before.width, before.height)
            val first = assertNotNull(after.boundsOfAnythingBut(TONE, start), "the capital that comes first, at $size")
            val last = assertNotNull(before.boundsOfAnythingBut(TONE, end), "the capital that comes last, at $size")
            val baseline = (after.height / 2f + after.height * LETTERS_SHARE * HALF_A_CAPITAL).roundToInt()
            assertEquals(baseline, first.bottom, "the pixel the capital stands on before the other letter, at $size")
            assertEquals(baseline, last.bottom, "the pixel the capital stands on after the other letter, at $size")
        }
    }

    @Test
    fun the_letters_are_a_share_of_the_avatar_which_its_style_sets() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("HH", key = "small", size = BIG / 2)
                    Letters("HH", key = "large", size = BIG)
                    Letters("HH", key = "half", size = BIG, style = SQUARE.merge(AvatarStyle(initialsScale = 0.2f)))
                }
            }
        }
        val small = assertNotNull(pixelsOf("small").boundsOfAnythingBut(TONE), "the small avatar's letters")
        val large = assertNotNull(pixelsOf("large").boundsOfAnythingBut(TONE), "the large avatar's letters")
        val half = assertNotNull(pixelsOf("half").boundsOfAnythingBut(TONE), "the letters at half the share")
        assertTrue(abs(large.height - small.height * 2) <= WHOLE_PIXELS, "${large.height} is not twice ${small.height}")
        // Android puts each letter on a whole pixel and its stems on the pixels: twice the size is twice as wide to a
        // pixel for each letter, at each of the two sizes.
        val rounding = WHOLE_PIXELS * 2
        assertTrue(abs(large.width - small.width * 2) <= rounding, "${large.width} is not twice ${small.width}")
        // Half the share of an avatar twice as large is the same size, and the same letters.
        assertEquals(small.width to small.height, half.width to half.height, "the letters at half the share")
    }

    /** A size from the modifier is what the avatar is laid out at, and what is in it is a share of that. */
    @Test
    fun an_avatar_sized_by_its_modifier_keeps_its_proportions() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("AL", key = "letters_by_size", size = BIG)
                    Letters("AL", key = "letters_by_modifier", size = BIG / 4, modifier = Modifier.size(BIG))
                    Mark(key = "icon_by_size", size = BIG)
                    Mark(key = "icon_by_modifier", size = BIG / 4, modifier = Modifier.size(BIG))
                }
            }
        }
        assertSamePixels(pixelsOf("letters_by_size"), pixelsOf("letters_by_modifier"), "the letters, sized either way")
        assertSamePixels(pixelsOf("icon_by_size"), pixelsOf("icon_by_modifier"), "the icon, sized either way")
    }

    /** Its letters and its icon are as large as in a square avatar of that side, and in the middle of it. */
    @Test
    fun what_is_in_an_avatar_that_is_not_square_is_a_share_of_its_shorter_side() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    Column {
                        Letters("AL", key = "letters")
                        Letters("AL", key = "wide_letters", modifier = Modifier.size(BIG * 2, BIG))
                        Mark(key = "icon")
                        Mark(key = "wide_icon", modifier = Modifier.size(BIG * 2, BIG))
                    }
                    Letters("AL", key = "tall_letters", modifier = Modifier.size(BIG, BIG * 2))
                    Mark(key = "tall_icon", modifier = Modifier.size(BIG, BIG * 2))
                }
            }
        }
        listOf("letters", "icon").forEach { what ->
            val square = pixelsOf(what)
            val side = square.width
            val wide = pixelsOf("wide_$what").part(left = side / 2, top = 0, width = side, height = side)
            val tall = pixelsOf("tall_$what").part(left = 0, top = side / 2, width = side, height = side)
            assertSamePixels(square, wide, "the middle of the wide avatar's $what")
            assertSamePixels(square, tall, "the middle of the tall avatar's $what")
        }
    }

    /** A screen with twice the pixels has an avatar of twice the pixels, and what is in it twice as large. */
    @Test
    fun an_avatar_is_the_same_at_every_pixel_density() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("AL", key = "letters")
                    Mark(key = "icon")
                    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density * 2)) {
                        Letters("AL", key = "dense_letters", size = BIG / 2)
                        Mark(key = "dense_icon", size = BIG / 2)
                    }
                }
            }
        }
        assertSamePixels(pixelsOf("letters"), pixelsOf("dense_letters"), "the letters at twice the density")
        assertSamePixels(pixelsOf("icon"), pixelsOf("dense_icon"), "the icon at twice the density")
    }

    /**
     * The narrow avatar shows the middle of what a wide one has room for: its letters are in the same size and the
     * same place, cut where the avatar ends, on both sides.
     */
    @Test
    fun letters_too_wide_for_the_avatar_are_cut_on_both_sides_and_end_in_no_ellipsis() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("WW", key = "narrow", style = WIDE_LETTERS, modifier = Modifier.size(NARROW))
                    Letters("WW", key = "wide", style = WIDE_LETTERS, modifier = Modifier.size(NARROW * 3, NARROW))
                }
            }
        }
        val narrow = pixelsOf("narrow")
        val wide = pixelsOf("wide")
        val letters = assertNotNull(wide.boundsOfAnythingBut(TONE), "the letters of the wide avatar")
        assertTrue(letters.width > narrow.width, "the letters fit the narrow avatar, which tests nothing")
        val middle = wide.part(left = narrow.width, top = 0, width = narrow.width, height = narrow.height)
        assertSamePixels(middle, narrow, "the middle of the letters")
    }

    @Test
    fun an_icon_stands_in_where_there_are_no_initials_at_its_share_of_the_avatar() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Mark(key = "icon", description = NAME)
                    Box(Modifier.testTag("drawn").size(BIG).background(TONE), contentAlignment = Alignment.Center) {
                        PantrixIcon(
                            imageVector = PantrixIcons.Person,
                            contentDescription = null,
                            size = BIG * ICON_SHARE,
                            tint = ON_TONE
                        )
                    }
                }
            }
        }
        val drawn = onNodeWithTag("drawn").captureToImage().toPixelMap()
        assertNotNull(drawn.boundsOf(ON_TONE), "no icon is drawn, which tests nothing")
        assertSamePixels(drawn, pixelsOf("icon"), "the avatar's icon")
        onNodeWithTag("Avatar_icon").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
    }

    @Test
    fun initials_go_before_an_icon_and_blank_ones_leave_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("AL", key = "letters")
                    Mark(key = "icon")
                    Mark(key = "both", initials = "AL", description = NAME)
                    Mark(key = "blank", initials = "  ", description = NAME)
                }
            }
        }
        assertSamePixels(pixelsOf("letters"), pixelsOf("both"), "initials given with an icon")
        assertSamePixels(pixelsOf("icon"), pixelsOf("blank"), "an icon given with blank initials")
        onNodeWithTag("Avatar_both").assertTextEquals("AL")
        onNodeWithTag("Avatar_blank").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
    }

    @Test
    fun with_neither_it_is_the_plain_shape_in_its_tone() = runComposeUiTest {
        setContent {
            TestTheme { PantrixAvatar(contentDescription = null, style = SQUARE, size = BIG, tagKey = "plain") }
        }
        assertNull(pixelsOf("plain").boundsOfAnythingBut(TONE), "what is drawn on a plain avatar")
    }

    @Test
    fun each_tone_fills_the_avatar_from_its_role_in_both_themes() = runComposeUiTest {
        setContent {
            Row {
                TestTheme { Tones(theme = "light") }
                TestTheme(dark = true) { Tones(theme = "dark") }
            }
        }
        mapOf("light" to PantrixColors.Light, "dark" to PantrixColors.Dark).forEach { (theme, colors) ->
            AvatarTone.entries.forEach { tone ->
                val role = colors.roleOf(tone)
                val pixels = pixelsOf("${theme}_${tone.name.lowercase()}")
                assertClose(role.color, pixels[1, 1], "the $tone avatar's fill in the $theme theme")
                assertNotNull(pixels.boundsOf(role.onColor), "no letter of the $tone avatar is in its content colour")
            }
        }
    }

    @Test
    fun the_default_tone_is_neutral() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("AL", key = "default")
                    PantrixAvatar(
                        contentDescription = null,
                        initials = "AL",
                        tone = AvatarTone.Neutral,
                        style = SQUARE,
                        size = BIG,
                        tagKey = "set"
                    )
                }
            }
        }
        assertSamePixels(pixelsOf("set"), pixelsOf("default"), "an avatar given no tone")
    }

    @Test
    fun a_picture_fills_the_avatar_whatever_size_it_asks_for() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixAvatar(contentDescription = null, size = BIG) { Box(Modifier.testTag("unsized")) }
                    PantrixAvatar(contentDescription = null, size = BIG) { Box(Modifier.testTag("small").size(8.dp)) }
                    PantrixAvatar(contentDescription = null, modifier = Modifier.size(BIG * 2, BIG)) {
                        Box(Modifier.testTag("wide"))
                    }
                }
            }
        }
        // The avatar merges what is in it, so a picture is a node of the unmerged tree.
        onNodeWithTag("unsized", useUnmergedTree = true).assertWidthIsEqualTo(BIG).assertHeightIsEqualTo(BIG)
        onNodeWithTag("small", useUnmergedTree = true).assertWidthIsEqualTo(BIG).assertHeightIsEqualTo(BIG)
        onNodeWithTag("wide", useUnmergedTree = true).assertWidthIsEqualTo(BIG * 2).assertHeightIsEqualTo(BIG)
    }

    @Test
    fun a_picture_covers_the_initials_and_the_tone() = runComposeUiTest {
        setContent {
            TestTheme { Letters("AL", key = "photo") { Box(Modifier.background(PICTURE)) } }
        }
        assertNull(pixelsOf("photo").boundsOfAnythingBut(PICTURE), "what shows of the avatar under its picture")
    }

    /** A picture that is loading, or that failed, draws nothing: the avatar is what it is without one. */
    @Test
    fun the_initials_show_while_a_picture_draws_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("AL", key = "letters")
                    Letters("AL", key = "loading") { Box(Modifier) }
                    Mark(key = "icon")
                    Mark(key = "failed") { Box(Modifier) }
                }
            }
        }
        assertSamePixels(pixelsOf("letters"), pixelsOf("loading"), "the initials under a picture that is not there")
        assertSamePixels(pixelsOf("icon"), pixelsOf("failed"), "the icon under a picture that is not there")
    }

    @Test
    fun the_avatar_is_a_circle_unless_its_style_says_otherwise_and_cuts_its_picture() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.background(PAGE)) {
                    Shaped(shape = null, key = "circle")
                    Shaped(shape = ShapeRole.Medium, key = "rounded")
                    Shaped(shape = ShapeSpec.Fixed(RectangleShape), key = "square")
                    Shaped(shape = null, key = "photo") { Box(Modifier.background(PICTURE)) }
                }
            }
        }
        // A tenth of the way in from the corner is outside a circle, and inside a corner of the medium step.
        val circle = pixelsOf("circle")
        assertClose(PAGE, circle[circle.width / CORNER, circle.height / CORNER], "beside a round avatar")
        assertClose(TONE, circle[circle.width / 2, circle.height / 2], "the middle of a round avatar")
        val rounded = pixelsOf("rounded")
        assertClose(PAGE, rounded[0, 0], "the corner of a rounded avatar")
        assertClose(TONE, rounded[rounded.width / CORNER, rounded.height / CORNER], "inside a rounded avatar's corner")
        assertClose(TONE, pixelsOf("square")[0, 0], "the corner of a square avatar")
        val photo = pixelsOf("photo")
        assertClose(PAGE, photo[photo.width / CORNER, photo.height / CORNER], "beside a round avatar's picture")
        assertClose(PICTURE, photo[photo.width / 2, photo.height / 2], "the middle of a round avatar's picture")
        assertNull(photo.boundsOf(TONE), "the tone under a round avatar's picture")
    }

    @Test
    fun an_avatar_is_as_large_as_its_style_says() = runComposeUiTest {
        setContent { TestTheme { PantrixAvatar(contentDescription = null, tagKey = "plain") } }
        onNodeWithTag("Avatar_plain").assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(40.dp)
    }

    @Test
    fun a_modifier_goes_over_a_size_a_size_over_a_style_and_a_style_over_the_theme_s() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvidePantrixStyles(pantrixStyles(AvatarStyle.override(AvatarStyle(size = 56.dp)))) {
                    Column {
                        PantrixAvatar(contentDescription = null, tagKey = "theme")
                        PantrixAvatar(contentDescription = null, style = AvatarStyle(size = 64.dp), tagKey = "style")
                        PantrixAvatar(null, style = AvatarStyle(size = 64.dp), size = 72.dp, tagKey = "size")
                        PantrixAvatar(null, modifier = Modifier.size(80.dp), size = 72.dp, tagKey = "modifier")
                        // No size at all is the style's, and not an avatar with nothing to it.
                        PantrixAvatar(contentDescription = null, size = Dp.Unspecified, tagKey = "unset")
                    }
                }
            }
        }
        mapOf("theme" to 56.dp, "style" to 64.dp, "size" to 72.dp, "modifier" to 80.dp, "unset" to 56.dp)
            .forEach { (key, size) ->
                onNodeWithTag("Avatar_$key").assertWidthIsEqualTo(size).assertHeightIsEqualTo(size)
            }
    }

    /** An avatar is a row's identity: a denser row has the same avatar, with less room around it. */
    @Test
    fun density_leaves_an_avatar_as_large_as_it_was() = runComposeUiTest {
        setContent {
            Column {
                PantrixDensity.entries.forEach { density ->
                    TestTheme(density = density) { PantrixAvatar(contentDescription = null, tagKey = density.name) }
                }
            }
        }
        PantrixDensity.entries.forEach { density ->
            onNodeWithTag("Avatar_${density.name.lowercase()}").assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(40.dp)
        }
    }

    /** A size of nothing leaves nothing to set letters in: the avatar draws nothing, and fails nothing. */
    @Test
    fun an_avatar_with_no_room_draws_nothing_and_fails_nothing() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.testTag("page").background(PAGE)) {
                    Letters("AL", key = "none", size = 0.dp)
                    Letters("AL", key = "flat", modifier = Modifier.size(width = BIG, height = 0.dp))
                    Mark(key = "narrow", modifier = Modifier.size(width = 0.dp, height = BIG))
                }
            }
        }
        onNodeWithTag("Avatar_none").assertWidthIsEqualTo(0.dp).assertHeightIsEqualTo(0.dp)
        onNodeWithTag("Avatar_flat").assertWidthIsEqualTo(BIG).assertHeightIsEqualTo(0.dp)
        val page = onNodeWithTag("page").captureToImage().toPixelMap()
        assertNull(page.boundsOfAnythingBut(PAGE), "what is drawn of avatars with no room")
    }

    @Test
    fun a_described_avatar_is_an_image_by_that_name() = runComposeUiTest {
        setContent {
            TestTheme { PantrixAvatar(contentDescription = "Ada Lovelace", initials = "AL", tagKey = "member") }
        }
        onNodeWithTag("Avatar_member")
            .assertContentDescriptionEquals("Ada Lovelace")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.HideFromAccessibility))
    }

    /**
     * Hidden, it says nothing at all, its initials neither. A row that is pressed as one takes in everything in it
     * says: an avatar with its initials for a text beside a name would be read as "AL, Ada Lovelace".
     */
    @Test
    fun an_undescribed_avatar_is_hidden_from_screen_readers_and_says_nothing() = runComposeUiTest {
        setContent { TestTheme { PantrixAvatar(contentDescription = null, initials = "AL", tagKey = "member") } }
        onNodeWithTag("Avatar_member")
            .assert(hiddenFromScreenReaders)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
    }

    /**
     * A screen reader that reads a node's children after its description would say the name and then its initials. The
     * initials are no node: they are the avatar's own text, which its description goes before.
     */
    @Test
    fun the_initials_are_no_node_of_their_own_for_a_screen_reader_to_read() = runComposeUiTest {
        setContent {
            TestTheme { PantrixAvatar(contentDescription = "Ada Lovelace", initials = "AL", tagKey = "member") }
        }
        onNodeWithTag("Avatar_member", useUnmergedTree = true).assertTextEquals("AL").onChildren().assertCountEquals(0)
        onAllNodes(hasText("AL"), useUnmergedTree = true).assertCountEquals(1)
    }

    /**
     * What a picture says of itself is not added to what the avatar says. Added, a screen reader read the avatar's
     * description and then what was in it, and the initials with them.
     */
    @Test
    fun the_avatar_is_one_node_and_its_picture_says_nothing_of_its_own() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixAvatar(contentDescription = "Ada Lovelace", initials = "AL", tagKey = "member") {
                        Box(Modifier.testTag("picture").semantics { contentDescription = "A photograph" })
                    }
                    PantrixAvatar(contentDescription = null, initials = "GH", tagKey = "hidden") {
                        Box(Modifier.testTag("unseen").semantics { contentDescription = "A photograph" })
                    }
                }
            }
        }
        onNodeWithTag("picture").assertDoesNotExist()
        onNodeWithTag("picture", useUnmergedTree = true).assertExists()
        onNodeWithTag("Avatar_member")
            .assertContentDescriptionEquals("Ada Lovelace")
            .assertTextEquals("AL")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
        onNodeWithTag("unseen").assertDoesNotExist()
        onNodeWithTag("Avatar_hidden")
            .assert(hiddenFromScreenReaders)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    @Test
    fun an_avatar_is_tagged_only_when_it_is_given_a_key() = runComposeUiTest {
        setContent { TestTheme { PantrixAvatar(contentDescription = "Ada Lovelace", initials = "AL") } }
        onNodeWithContentDescription("Ada Lovelace")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.TestTag))
    }

    /** What an avatar sits in takes the press and the focus: a list's row, a button. */
    @Test
    fun an_avatar_takes_no_press_and_no_focus() = runComposeUiTest {
        setContent {
            TestTheme { PantrixAvatar(contentDescription = "Ada Lovelace", initials = "AL", tagKey = "member") }
        }
        onNodeWithTag("Avatar_member")
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
    }

    /**
     * The letters say which way they run, and not the page they are on: Latin initials are the same in an Arabic app,
     * and Arabic ones in an English one.
     */
    @Test
    fun the_letters_are_where_they_are_whichever_way_the_layout_runs() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("AL", key = "latin_ltr")
                    Letters(ARABIC, key = "arabic_ltr")
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Letters("AL", key = "latin_rtl")
                        Letters(ARABIC, key = "arabic_rtl")
                    }
                }
            }
        }
        assertSamePixels(pixelsOf("latin_ltr"), pixelsOf("latin_rtl"), "Latin letters in a right-to-left layout")
        assertSamePixels(pixelsOf("arabic_ltr"), pixelsOf("arabic_rtl"), "Arabic letters in a right-to-left layout")
    }

    /** A sign and a digit say nothing of which way they run, and are set the way the page reads. */
    @Test
    fun letters_that_run_neither_way_follow_the_layout() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("+1", key = "ltr")
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Letters("+1", key = "rtl")
                    }
                }
            }
        }
        assertTrue(pixelsOf("ltr").differsFrom(pixelsOf("rtl")), "a sign and a digit are set the same either way")
    }

    /** An arrow that points along the reading direction turns with it, in an avatar as in an icon. */
    @Test
    fun an_icon_that_mirrors_is_mirrored_in_a_right_to_left_layout() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Mark(key = "ltr", icon = PantrixIcons.ArrowForward)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Mark(key = "rtl", icon = PantrixIcons.ArrowForward)
                    }
                }
            }
        }
        val ltr = pixelsOf("ltr")
        val rtl = pixelsOf("rtl")
        val mirrored = (0 until ltr.height).all { y ->
            (0 until ltr.width).all { x -> rtl[x, y].isCloseTo(ltr[ltr.width - 1 - x, y]) }
        }
        assertTrue(mirrored, "the arrow is not the mirror of itself in a right-to-left layout")
        assertTrue(ltr.differsFrom(rtl), "the arrow points the same way in a right-to-left layout")
    }

    /** What is drawn is kept from one frame to the next, and must not be kept past what it was drawn from. */
    @Test
    fun an_avatar_follows_its_initials_its_icon_its_tone_its_style_and_its_size() = runComposeUiTest {
        var member by mutableStateOf(Member(initials = "AL"))
        setContent {
            TestTheme {
                Column {
                    Changing(member = member, key = "kept")
                    // An avatar that is made anew each time: what the one above has to look like.
                    key(member) { Changing(member = member, key = "new") }
                }
            }
        }
        listOf(
            Member(initials = "ZK"),
            Member(initials = "ZK", tone = AvatarTone.Danger),
            Member(initials = "ZK", tone = AvatarTone.Danger, size = BIG / 2),
            Member(initials = "ZK", tone = AvatarTone.Danger, size = BIG / 2, style = WIDE_LETTERS),
            Member(initials = null, icon = PantrixIcons.Person),
            Member(initials = null, icon = PantrixIcons.Star)
        ).forEach { next ->
            val before = pixelsOf("kept")
            member = next
            waitForIdle()
            val after = pixelsOf("kept")
            assertSamePixels(pixelsOf("new"), after, "the avatar after it became $next")
            assertTrue(before.differsFrom(after), "the avatar looks as it did before it became $next")
        }
    }

    @Test
    fun an_avatar_follows_the_theme_when_it_turns_dark() = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent {
            TestTheme(dark = dark) {
                Column {
                    Letters("AL", key = "kept")
                    key(dark) { Letters("AL", key = "new") }
                }
            }
        }
        val light = pixelsOf("kept")
        dark = true
        waitForIdle()
        assertSamePixels(pixelsOf("new"), pixelsOf("kept"), "the avatar in the dark theme")
        assertClose(PantrixColors.Dark.neutral.color, pixelsOf("kept")[1, 1], "the avatar's fill in the dark theme")
        assertTrue(light.differsFrom(pixelsOf("kept")), "the avatar looks as it did in the light theme")
    }

    /** A sign and a digit are set the way the page reads: when the page turns, they are set again. */
    @Test
    fun an_avatar_follows_the_layout_when_it_turns() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Column {
                        Letters("+1", key = "kept")
                        key(direction) { Letters("+1", key = "new") }
                    }
                }
            }
        }
        val before = pixelsOf("kept")
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertSamePixels(pixelsOf("new"), pixelsOf("kept"), "the avatar after the layout turned")
        assertTrue(before.differsFrom(pixelsOf("kept")), "the avatar looks as it did before the layout turned")
    }

    /** A screen dragged to a monitor with other pixels: the avatar is laid out and drawn again at its density. */
    @Test
    fun an_avatar_follows_the_density_when_it_changes() = runComposeUiTest {
        var dense by mutableStateOf(false)
        setContent {
            TestTheme {
                val density = LocalDensity.current.density
                CompositionLocalProvider(LocalDensity provides Density(if (dense) density * 2 else density)) {
                    Column {
                        Letters("AL", key = "kept", size = BIG / 2)
                        key(dense) { Letters("AL", key = "new", size = BIG / 2) }
                    }
                }
            }
        }
        val before = pixelsOf("kept")
        dense = true
        waitForIdle()
        assertSamePixels(pixelsOf("new"), pixelsOf("kept"), "the avatar after the density changed")
        assertEquals(before.width * 2, pixelsOf("kept").width, "the width of the avatar at twice the density")
    }

    /** The letters are set in the theme's label type: a brand that changes the face changes the avatars with it. */
    @Test
    fun an_avatar_follows_the_theme_s_type() = runComposeUiTest {
        var spaced by mutableStateOf(false)
        setContent {
            TestTheme {
                val type = PantrixTheme.typography
                val label = if (spaced) type.label.copy(letterSpacing = WIDE_SPACING) else type.label
                CompositionLocalProvider(LocalPantrixTypography provides type.copy(label = label)) {
                    Column {
                        Letters("AL", key = "kept")
                        key(spaced) { Letters("AL", key = "new") }
                    }
                }
            }
        }
        val before = pixelsOf("kept")
        spaced = true
        waitForIdle()
        assertSamePixels(pixelsOf("new"), pixelsOf("kept"), "the avatar after the theme's type changed")
        assertTrue(before.differsFrom(pixelsOf("kept")), "the avatar looks as it did in the type it had")
    }

    /**
     * An avatar draws its initials itself, from a text it lays out, and Android lays a text out its own way: a line's
     * measures are whole pixels, and a size in sp goes through a table where fonts are scaled up. The letters stand
     * in the middle of the avatar, and keep their share of it at the font scales a user can set.
     */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun capital_letters_stand_in_the_middle_of_an_avatar_of_any_size() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    SIZES.forEach { size ->
                        PantrixAvatar(
                            contentDescription = null,
                            initials = "HH",
                            style = SQUARE,
                            size = size.dp,
                            tagKey = "of_$size"
                        )
                    }
                }
            }
        }
        SIZES.forEach { size ->
            val pixels = pixelsOf("of_$size")
            val ink = pixels.inkOn(TONE)
            val leftOver = ink.left - (pixels.width - ink.right)
            val above = ink.top - (pixels.height - ink.bottom)
            val set = pixels.height * LETTERS_SHARE
            assertTrue(abs(leftOver) <= WHOLE_PIXELS, "at $size the letters are $leftOver further from the left")
            assertTrue(
                abs(above) <= WHOLE_PIXELS + set * BETWEEN_FACES,
                "at $size the letters are $above further from the top, set in $set"
            )
            // Capitals stand on the baseline: it is on the whole pixel nearest to half a capital under the middle.
            val baseline = (pixels.height / 2f + set * HALF_A_CAPITAL).roundToInt()
            assertEquals(baseline, ink.bottom, "the pixel the letters of the avatar of $size stand on")
        }
    }

    /** Over a scale of 1.03 Android turns sp into pixels by a table, and not by one factor. */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun the_letters_keep_their_share_at_every_font_scale() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    FONT_SCALES.forEach { scale ->
                        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                            PantrixAvatar(
                                contentDescription = null,
                                initials = "HH",
                                style = SQUARE,
                                size = BIG,
                                tagKey = "scaled_${FONT_SCALES.indexOf(scale)}"
                            )
                        }
                    }
                }
            }
        }
        val asSet = pixelsOf("scaled_0").inkOn(TONE)
        FONT_SCALES.indices.drop(1).forEach { index ->
            val scaled = pixelsOf("scaled_$index").inkOn(TONE)
            assertEquals(asSet.toString(), scaled.toString(), "the letters at a font scale of ${FONT_SCALES[index]}")
        }
    }

    /** A size of nothing leaves nothing to set letters in: Android is asked for no text of no size. */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun an_avatar_with_no_room_fails_nothing() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    PantrixAvatar(contentDescription = null, initials = "HH", size = 0.dp, tagKey = "none")
                    PantrixAvatar(
                        contentDescription = null,
                        modifier = Modifier.size(width = BIG, height = 0.dp),
                        initials = "HH",
                        tagKey = "flat"
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithTag("Avatar_none").assertWidthIsEqualTo(0.dp).assertHeightIsEqualTo(0.dp)
        onNodeWithTag("Avatar_flat").assertWidthIsEqualTo(BIG).assertHeightIsEqualTo(0.dp)
    }

    /** An edge given in the colours is drawn around the avatar over a picture that fills it, and none unless given. */
    @Test
    fun an_edge_given_in_the_colours_is_drawn_over_the_picture() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Pictured(border = EDGE, key = "edged")
                    Pictured(border = Color.Unspecified, key = "bare")
                }
            }
        }
        val edged = pixelsOf("edged")
        val bare = pixelsOf("bare")
        val middle = edged.height / 2
        assertTrue(edged[0, middle].isCloseTo(EDGE), "the avatar's start is ${edged[0, middle]}, not its edge")
        assertTrue(edged[edged.width - 1, middle].isCloseTo(EDGE), "and its end")
        assertTrue(edged[edged.width / 2, middle].isCloseTo(PICTURE), "the picture inside the edge")
        assertTrue(bare[0, middle].isCloseTo(PICTURE), "no edge where none is given")
    }

    /** The initials are set in the label's weight unless the style gives another: a heavier one inks more of them. */
    @Test
    fun the_initials_take_the_weight_their_style_gives() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Letters("HH", key = "label")
                    Letters("HH", key = "heavy", style = SQUARE.merge(AvatarStyle(initialsWeight = FontWeight.Black)))
                }
            }
        }
        val label = pixelsOf("label").inked()
        val heavy = pixelsOf("heavy").inked()
        assertTrue(heavy > label, "the heavy letters ink $heavy pixels, and the label's $label")
    }

    /** The avatar [key] as it is drawn. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap =
        onNodeWithTag("Avatar_$key").captureToImage().toPixelMap()

    /** Where the letters are: the smallest rectangle that holds every pixel that is not [tone]. */
    private fun PixelMap.inkOn(tone: Color): Ink {
        val marked = (0 until height).flatMap { y ->
            (0 until width).filter { x -> !this[x, y].isCloseTo(tone) }.map { x -> x to y }
        }
        assertTrue(marked.isNotEmpty(), "no letter is drawn")
        return Ink(
            left = marked.minOf { it.first },
            top = marked.minOf { it.second },
            right = marked.maxOf { it.first } + 1,
            bottom = marked.maxOf { it.second } + 1
        )
    }

    private fun Color.isCloseTo(other: Color): Boolean = abs(red - other.red) <= TOLERANCE &&
        abs(green - other.green) <= TOLERANCE &&
        abs(blue - other.blue) <= TOLERANCE
}

/** What an avatar that changes is given. */
private data class Member(
    val initials: String?,
    val icon: ImageVector? = null,
    val tone: AvatarTone = AvatarTone.Neutral,
    val size: Dp = BIG,
    val style: AvatarStyle = SQUARE
)

/** A square avatar of [member], in `Avatar_[key]`. */
@Composable
private fun Changing(
    member: Member,
    key: String
) {
    PantrixAvatar(
        contentDescription = null,
        initials = member.initials,
        icon = member.icon,
        tone = member.tone,
        style = member.style,
        size = member.size,
        tagKey = key
    )
}

/**
 * A square avatar with [initials] in the default tone, and [image] over them where given, in `Avatar_[key]`: every
 * pixel of it is its own, with no page behind a round edge.
 */
@Composable
private fun Letters(
    initials: String,
    key: String,
    modifier: Modifier = Modifier,
    size: Dp = BIG,
    style: AvatarStyle = SQUARE,
    image: (@Composable () -> Unit)? = null
) {
    PantrixAvatar(
        contentDescription = null,
        modifier = modifier,
        initials = initials,
        style = style,
        size = size,
        tagKey = key,
        image = image
    )
}

/**
 * A square avatar with an icon in the default tone, and [initials], a [description] and [image] where given, in
 * `Avatar_[key]`.
 */
@Composable
private fun Mark(
    key: String,
    modifier: Modifier = Modifier,
    initials: String? = null,
    description: String? = null,
    icon: ImageVector = PantrixIcons.Person,
    size: Dp = BIG,
    image: (@Composable () -> Unit)? = null
) {
    PantrixAvatar(
        contentDescription = description,
        modifier = modifier,
        initials = initials,
        icon = icon,
        style = SQUARE,
        size = size,
        tagKey = key,
        image = image
    )
}

/** A square avatar with initials under a picture of one colour, with an edge in [border], in `Avatar_[key]`. */
@Composable
private fun Pictured(
    border: Color,
    key: String
) {
    PantrixAvatar(
        contentDescription = null,
        initials = "HH",
        colors = AvatarColors(border = border),
        style = SQUARE,
        size = BIG,
        tagKey = key,
        image = { Box(Modifier.background(PICTURE)) }
    )
}

/** A square avatar with letters in each tone, in `Avatar_[theme]_<tone>`. */
@Composable
private fun Tones(theme: String) {
    Column {
        AvatarTone.entries.forEach { tone ->
            PantrixAvatar(
                contentDescription = null,
                initials = "HH",
                tone = tone,
                style = SQUARE,
                size = BIG,
                tagKey = "${theme}_${tone.name}"
            )
        }
    }
}

/** An avatar of the style's size in [shape], or in its style's own, with [image] over it, in `Avatar_[key]`. */
@Composable
private fun Shaped(
    shape: ShapeSpec?,
    key: String,
    image: (@Composable () -> Unit)? = null
) {
    PantrixAvatar(
        contentDescription = null,
        style = shape?.let { AvatarStyle(shape = it) },
        tagKey = key,
        image = image
    )
}

/** The role [tone] names, said again here: what the avatar is held to. */
private fun PantrixColors.roleOf(tone: AvatarTone): PantrixColor = when (tone) {
    AvatarTone.Primary -> primary
    AvatarTone.Info -> info
    AvatarTone.Success -> success
    AvatarTone.Warning -> warning
    AvatarTone.Danger -> danger
    AvatarTone.Neutral -> neutral
}

/** The part of this image [width] by [height] pixels from the pixel [left], [top] on, as an image of its own. */
private fun PixelMap.part(
    left: Int,
    top: Int,
    width: Int,
    height: Int
): PixelMap = PixelMap(buffer, width, height, bufferOffset = bufferOffset + top * stride + left, stride = stride)

/** How many pixels of this image are not the default tone's: the letters' ink. */
private fun PixelMap.inked(): Int =
    (0 until height).sumOf { y -> (0 until width).count { x -> !this[x, y].isCloseTo(TONE) } }

/** Whether any pixel of this image is not what it is in [other], an image of the same size. */
private fun PixelMap.differsFrom(other: PixelMap): Boolean = width != other.width ||
    height != other.height ||
    (0 until height).any { y -> (0 until width).any { x -> !this[x, y].isCloseTo(other[x, y]) } }

/** What an avatar is described by where a test reads its text: only a described avatar has one. */
private const val NAME = "Ada Lovelace"

/** A rocket: one letter to a reader, and two chars. */
private val ROCKET = charArrayOf(Char(0xD83D), Char(0xDE80)).concatToString()

/** An ideograph, which the theme's face has not got. */
private val IDEOGRAPH = Char(0x6F22)

/** Two letters that run from right to left: an ain and a meem. */
private val ARABIC = charArrayOf(Char(0x639), Char(0x645)).concatToString()

/** The fill and the content colour of the default tone in the light theme. */
private val TONE = PantrixColors.Light.neutral.color

/** An edge's colour, which no role of the theme has and the picture has not. */
private val EDGE = Color.Cyan
private val ON_TONE = PantrixColors.Light.neutral.onColor
private val PAGE = PantrixColors.Light.background

/** A colour no theme has, for a picture. */
private val PICTURE = Color.Magenta

/** Corners that keep every pixel of an avatar its own. */
private val SQUARE = AvatarStyle(shape = ShapeSpec.Fixed(RectangleShape))

/** Letters nine tenths of the avatar tall: two of them are wider than it. */
private val WIDE_LETTERS = AvatarStyle(shape = ShapeSpec.Fixed(RectangleShape), initialsScale = 0.9f)

/** Large enough for its letters to cover whole pixels. */
private val BIG = 100.dp
private val NARROW = 80.dp
private val SIZES = listOf(24, 32, 40, 64, 96, 200)

/** The shares the presets give the initials and the icon. */
private const val LETTERS_SHARE = 0.4f
private const val ICON_SHARE = 0.6f

/** What the avatar takes for half the height of a capital, as a share of the size it is set in. */
private const val HALF_A_CAPITAL = 0.36f

/** Room between letters wide enough to move them whatever the face. */
private val WIDE_SPACING = 12.sp

/** What rounding to whole pixels leaves between two measures of the same thing. */
private const val WHOLE_PIXELS = 2

/** Twice what one face's capitals differ from another's by, as a share of the size: once above and once below. */
private const val BETWEEN_FACES = 0.03f

/** A tenth of an avatar's side: the pixel there is outside a circle and inside a rounded corner. */
private const val CORNER = 10

/** The edges of what is drawn on an avatar, the right and the bottom one past the last pixel. */
private data class Ink(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
)

/** The font scales a user can set: as set, under the one Android scales by a table from, and over it. */
private val FONT_SCALES = listOf(1f, 1.02f, 1.3f, 2f)

/** What rounding to 8 bits and antialiasing leave in a channel. */
private const val TOLERANCE = 0.02f

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
