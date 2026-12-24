package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.dialog.DialogColors
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.dialog.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A dialog's own colours. One that is set is what that part is drawn in, and one that is left out stays the theme's:
 * the surface, the two text colours, the brand's colour for the icon, and the theme's scrim.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DialogColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: DialogColors
        lateinit var changed: List<DialogColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: DialogColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(DialogColors()).orTheme() }
            }
        }
        untilShown()
        val theme = DialogColors(
            container = TOLD_APART.surface,
            // A text's own colours on the theme's surface, and not what an icon is drawn in there.
            title = TOLD_APART.textPrimary,
            message = TOLD_APART.textSecondary,
            icon = TOLD_APART.primary.color,
            scrim = TOLD_APART.scrim,
            iconContainer = TOLD_APART.primary.container
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    /**
     * What it holds is written in no colour of its own on the theme's grounds, in the role's pair on a role's fill, and
     * as the title is on a fill no role has, unless it is given one.
     */
    @Test
    fun what_it_holds_is_written_as_its_fill_asks() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val given = listOf(
            DialogColors(container = TOLD_APART.background) to Color.Unspecified,
            DialogColors(container = primary.color) to primary.onColor,
            DialogColors(container = OWN_PURPLE, title = OWN_AMBER) to OWN_AMBER,
            DialogColors(container = OWN_PURPLE, content = OWN_TEAL) to OWN_TEAL
        )
        lateinit var written: List<Color>
        setContent { TestTheme(colors = TOLD_APART) { written = given.map { (own) -> own.orTheme().content } } }
        assertEquals(given.map { it.second }, written)
    }

    /**
     * A fill that is one of the theme's role colours brings the colour the theme pairs with it for all that is drawn
     * on it: the theme's text colours and the brand's colour would not read there.
     */
    @Test
    fun a_fill_that_is_a_role_s_takes_the_content_paired_with_it() = runComposeUiTest {
        lateinit var onRole: DialogColors
        lateinit var onRoleWithItsOwnTitle: DialogColors
        setContent {
            TestTheme {
                onRole = DialogColors(container = LIGHT_THEME.primary.color).orTheme()
                onRoleWithItsOwnTitle =
                    DialogColors(container = LIGHT_THEME.danger.container, title = OWN_AMBER).orTheme()
            }
        }
        untilShown()
        val onPrimary = LIGHT_THEME.primary.onColor
        assertEquals(listOf(onPrimary, onPrimary, onPrimary), listOf(onRole.title, onRole.message, onRole.icon))
        val onDanger = LIGHT_THEME.danger.onContainer
        assertEquals(
            listOf(OWN_AMBER, onDanger, onDanger),
            listOf(onRoleWithItsOwnTitle.title, onRoleWithItsOwnTitle.message, onRoleWithItsOwnTitle.icon)
        )
    }

    /** On the theme's other ground a text is still a text: the two text colours, and the brand's for the icon. */
    @Test
    fun a_fill_that_is_the_theme_s_background_keeps_the_text_colours() = runComposeUiTest {
        lateinit var onBackground: DialogColors
        setContent {
            TestTheme(colors = TOLD_APART) { onBackground = DialogColors(container = TOLD_APART.background).orTheme() }
        }
        untilShown()
        assertEquals(
            listOf(TOLD_APART.textPrimary, TOLD_APART.textSecondary, TOLD_APART.primary.color),
            listOf(onBackground.title, onBackground.message, onBackground.icon)
        )
    }

    @Test
    fun every_part_of_a_dialog_is_drawn_in_its_own_colours() = runComposeUiTest {
        setContent { ColorPage { ColouredDialog(OWN) } }
        untilShown()
        assertEquals(OWN_AMBER, inkOf(TITLE))
        assertEquals(OWN_TEAL, inkOf(MESSAGE))
        val drawn = drawnAs(DIALOG)
        assertTrue(drawn.shows(OWN_PURPLE), "the card's fill")
        // The icon stands in the middle of the card, which is the middle of the tagged dialog.
        val icon = assertNotNull(drawn.boundsOf(OWN_ORANGE), "the icon")
        assertTrue(abs((icon.left + icon.right) / 2 - drawn.width / 2) <= 1, "$icon is not in the middle")
        // The window's corner is nothing but scrim.
        assertEquals(OWN_BROWN, onNode(isDialog()).captureToImage().toPixelMap()[1, 1])
        assertTrue(!drawn.shows(LIGHT_THEME.surface), "the theme's surface is nowhere")
    }

    /** What a caller puts in the content takes the colour that reads on a role's fill, as it does on a surface. */
    @Test
    fun the_content_of_a_dialog_filled_with_a_role_s_colour_reads_on_it() = runComposeUiTest {
        val colors = DialogColors(container = LIGHT_THEME.primary.color)
        setContent { ColorPage { ColouredDialog(colors) { PantrixText(text = "Report.pdf") } } }
        untilShown()
        assertEquals(LIGHT_THEME.primary.onColor, inkOf("Report.pdf"))
    }

    /**
     * Left to the theme, the dialog is the theme's surface, and the app behind it is dimmed by the theme's scrim:
     * black at its own alpha over whatever is there. The dialog is a window of its own, captured alone: its scrim is
     * the theme's at that alpha, and Android lays the window over the app's.
     */
    @Test
    fun the_theme_s_scrim_dims_the_app_behind_the_dialog() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.fillMaxSize().background(COLOR_PAGE))
                ColouredDialog(colors = null)
            }
        }
        untilShown()
        assertTrue(drawnAs(DIALOG).shows(LIGHT_THEME.surface), "the card's fill")
        val window = onNode(isDialog()).captureToImage().toPixelMap()
        assertClose(LIGHT_THEME.scrim, window[1, 1], where = "the scrim over the page")
    }
}

/** A dialog with an icon, a title, a message and an action, in [colors]. */
@Composable
private fun ColouredDialog(
    colors: DialogColors?,
    content: (@Composable () -> Unit)? = null
) {
    PantrixDialog(
        visible = true,
        onDismissRequest = {},
        title = TITLE,
        message = MESSAGE,
        icon = PantrixIcons.Warning,
        colors = colors,
        actions = { PantrixButton(text = "Cancel", onClick = {}, variant = ButtonVariant.Text) },
        tagKey = "delete",
        content = content?.let { inside -> { inside() } }
    )
}

/** Every colour a dialog takes, each one no theme has, and the scrim with no alpha, so that its pixel is its own. */
private val OWN = DialogColors(
    container = OWN_PURPLE,
    title = OWN_AMBER,
    message = OWN_TEAL,
    icon = OWN_ORANGE,
    scrim = OWN_BROWN,
    iconContainer = OWN_PINK
)

/** One colour set at a time, each to a colour of the tests' own. */
private val CHANGES: List<(DialogColors) -> DialogColors> = listOf(
    // On a fill no role has, what it holds is written as its title is.
    { it.copy(container = OWN_PURPLE, content = TOLD_APART.textPrimary) },
    { it.copy(title = OWN_AMBER) },
    { it.copy(message = OWN_TEAL) },
    { it.copy(icon = OWN_ORANGE) },
    { it.copy(scrim = OWN_BROWN) },
    { it.copy(iconContainer = OWN_PINK) },
    { it.copy(content = OWN_AMBER) }
)

private const val TITLE = "Delete this file?"
private const val MESSAGE = "It cannot be undone."
private const val DIALOG = "Dialog_delete"
