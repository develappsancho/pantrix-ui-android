package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.pagination.PantrixPageJump
import com.pantrixui.android.components.data.pagination.PantrixPageSize
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What the words beside a page size's select and a page jump's field are written in: a text's colour where the row
 * stands, and where the row cannot be used the theme's disabled text on a ground and a share of what is written on
 * a fill. The two rows are one in this, and are looked at together. Read in [TOLD_APART], where no two of the
 * theme's roles are one colour, and from the pixels: the words are for the eye alone, and say nothing to a test.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PageSizeColorsTest {
    @Test
    fun on_a_ground_the_words_are_a_text_and_the_disabled_text_of_a_row_that_cannot_be_used() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        setContent { ColorPage(colors = TOLD_APART) { Rows(enabled) } }
        WORDS.forEach { words -> assertEquals(setOf(TOLD_APART.textPrimary), inksOf(words, THEME_INKS), words) }
        enabled = false
        waitForIdle()
        WORDS.forEach { words -> assertEquals(setOf(TOLD_APART.textDisabled), inksOf(words, THEME_INKS), words) }
    }

    /** A fill says what is written on it: the theme's texts are colours for the theme's own grounds. */
    @Test
    fun on_a_fill_the_words_are_what_is_written_there_and_a_share_of_it_once_disabled() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        setContent { ColorPage(colors = TOLD_APART) { OnAFill { Rows(enabled) } } }
        WORDS.forEach { words -> assertEquals(setOf(OWN_AMBER), inksOf(words, THEME_INKS + OWN_AMBER), words) }
        enabled = false
        waitForIdle()
        // Fainter than what is written there, and no theme's disabled text: none of it is as strong as the amber.
        val faded = OWN_AMBER.copy(alpha = DISABLED_SHARE).compositeOver(OWN_BROWN)
        WORDS.forEach { words -> assertEquals(setOf(faded), inksOf(words, THEME_INKS + faded + OWN_AMBER), words) }
    }

    /** A card writes in the theme's own ink on the theme's ground: the row in it is on a ground still. */
    @Test
    fun where_what_is_written_is_the_theme_s_own_ink_the_row_is_on_a_ground() = runComposeUiTest {
        var ink by mutableStateOf(TOLD_APART.textPrimary)
        var enabled by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalPantrixContentColor provides ink) { Rows(enabled) }
            }
        }
        val theme = TOLD_APART
        listOf(
            theme.textPrimary to theme.textPrimary,
            theme.onSurface to theme.onSurface,
            theme.textSecondary to theme.textSecondary,
            Color.Unspecified to theme.textPrimary
        ).forEach { (own, text) ->
            ink = own
            enabled = true
            waitForIdle()
            // As any text there: in what the ground writes with, or the primary text where it says nothing.
            WORDS.forEach { words -> assertEquals(setOf(text), inksOf(words, THEME_INKS), "$words in $own") }
            enabled = false
            waitForIdle()
            WORDS.forEach { words ->
                assertEquals(setOf(theme.textDisabled), inksOf(words, THEME_INKS), "$words in $own, disabled")
            }
        }
    }

    /** The colours among [inks] that the node tagged [tag] shows. */
    private fun ComposeUiTest.inksOf(
        tag: String,
        inks: List<Color>
    ): Set<Color> = drawnAs(tag).let { image -> inks.filter { image.shows(it) }.toSet() }

    private companion object {
        /** The words of the two rows. */
        val WORDS = listOf("PageSize_orders.Text_label", "PageJump_orders.Text_label")

        /** What a text may be written in on the theme's grounds, each told from the others. */
        val THEME_INKS = listOf(
            TOLD_APART.textPrimary,
            TOLD_APART.textSecondary,
            TOLD_APART.textDisabled,
            TOLD_APART.disabledContent,
            TOLD_APART.onSurface
        )

        const val DISABLED_SHARE = 0.38f
    }
}

/** A fill that is no ground of the theme's, and says what is written on it: [OWN_AMBER]. */
@Composable
private fun OnAFill(content: @Composable ColumnScope.() -> Unit) {
    PantrixSurface(color = OWN_BROWN, contentColor = OWN_AMBER) { Column(content = content) }
}

/** The two rows, one under the other. */
@Composable
private fun Rows(enabled: Boolean) {
    PantrixPageSize(pageSize = 25, onPageSizeChange = {}, enabled = enabled, tagKey = "orders")
    PantrixPageJump(pageCount = 20, onPageChange = {}, enabled = enabled, tagKey = "orders")
}
