package com.pantrixui.android.demo

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.height
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The page "Theme: Inside Another Theme": a part of a screen in a theme of its own, which is given the one thing that
 * differs and takes the rest from the theme around it. The page's examples say so of themselves, line by line, and the
 * lines are what is held here.
 *
 * The app's theme in these tests is given a language and a density no theme has by itself, so that a part that kept
 * them is told from a part that went back to a theme's defaults.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NestedThemeSamplesTest {
    /**
     * The lines called the page's stand in a theme that is given only its analytics: what the app told its theme is
     * still that theme's.
     */
    @Test
    fun the_page_keeps_what_the_app_told_its_theme() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        assertEquals("Renkler: Açık", textOf("Text_page_colors"))
        assertEquals("Yoğunluk: Spacious", textOf("Text_page_density"))
        assertEquals("Dil: tr", textOf("Text_page_language"))
        assertEquals("Bileşenin kendi metni: ${PantrixStrings.Turkish.loading}", textOf("Text_page_loading"))
    }

    @Test
    fun the_dark_part_changes_the_colours_and_nothing_else() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        onNodeWithText("Koyu bölüm: yalnızca renkler değişir").assertExists()
        assertEquals("Renkler: Koyu (değişti)", textOf("Text_dark_part_colors"))
        assertSameAsThePage(part = "dark_part", lines = EVERY_LINE - "colors")
    }

    /** The part is the opposite of the page: in an app that is dark it is the light one. */
    @Test
    fun the_part_of_a_dark_app_is_light() = runComposeUiTest {
        setContent { AppLike(dark = true) { Examples() } }
        onNodeWithText("Açık bölüm: yalnızca renkler değişir").assertExists()
        onNodeWithText("PantrixTheme(darkTheme = false) { PantrixSurface { … } }").assertExists()
        assertEquals("Renkler: Koyu", textOf("Text_page_colors"))
        assertEquals("Renkler: Açık (değişti)", textOf("Text_dark_part_colors"))
    }

    /** Told to be as dark as the page is, the part keeps the page's colours: nothing in it differs. */
    @Test
    fun a_part_told_the_page_s_own_colours_keeps_them() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        onNodeWithTag("SwitchButton_opposite_colors").performScrollTo().performClick()
        assertSameAsThePage(part = "dark_part", lines = EVERY_LINE)
        // What the part's theme was told is written under it as it is now.
        onNodeWithText("PantrixTheme(darkTheme = false) { PantrixSurface { … } }").assertExists()
    }

    /**
     * A press in a dark part is counted by the theme around it: the part's theme gives no analytics and takes that
     * one's.
     */
    @Test
    fun a_press_in_the_dark_part_is_reported_to_the_page() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        assertEquals("Raporlanan olay: 0", textOf("Text_reported"))

        onNodeWithTag("Button_save_in_dark_part").performScrollTo().performClick()
        assertEquals("Raporlanan olay: 1", textOf("Text_reported"))
        assertEquals("Son olay: Button · click", textOf("Text_last_event"))
    }

    /**
     * The dense part changes the density and what a density scales, once: from what the app's spacing is by itself,
     * and not on top of the app's own density. The colours and the language are the page's.
     */
    @Test
    fun the_dense_part_scales_once_and_keeps_the_rest() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        assertEquals("Yoğunluk: Compact (değişti)", textOf("Text_dense_part_density"))
        // 12dp at 0.85. On top of the page's 1.15 it would be 12.
        assertEquals("Boşluk (spacing.md): 14 dp", textOf("Text_page_spacing"))
        assertEquals("Boşluk (spacing.md): 10 dp (değişti)", textOf("Text_dense_part_spacing"))
        // A compact density does not shrink a touch target: the page's roomy 55dp is Android's own 48 again.
        assertEquals("Dokunma hedefi: 55 dp", textOf("Text_page_touch_target"))
        assertEquals("Dokunma hedefi: 48 dp (değişti)", textOf("Text_dense_part_touch_target"))
        assertSameAsThePage(part = "dense_part", lines = setOf("colors", "language", "loading"))

        val roomy = onNodeWithTag("Button_confirm_page_density").getUnclippedBoundsInRoot().height
        val dense = onNodeWithTag("Button_confirm_compact").getUnclippedBoundsInRoot().height
        assertTrue(dense < roomy, "a compact button of $dense is not shorter than the page's of $roomy")
    }

    @Test
    fun the_part_in_another_language_speaks_it() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        assertEquals("Dil: en (değişti)", textOf("Text_language_part_language"))
        assertEquals(
            "Bileşenin kendi metni: ${PantrixStrings.English.loading} (değişti)",
            textOf("Text_language_part_loading")
        )
        assertSameAsThePage(part = "language_part", lines = EVERY_LINE - "language" - "loading")
    }

    /**
     * The part's language is the one the app is not in: in an app that speaks English the part is the Turkish one.
     * Given English there, it would be given what it already has and no line of it would differ.
     */
    @Test
    fun the_part_of_an_english_app_speaks_turkish() = runComposeUiTest {
        setContent { AppLike(language = DemoLanguage.English) { Examples() } }
        assertTrue(textOf("Text_page_language").endsWith(": en"), "the page is not in English")
        val language = textOf("Text_language_part_language")
        assertTrue(": tr " in language, "the part of an English app is not Turkish: $language")
        val loading = textOf("Text_language_part_loading")
        assertTrue(PantrixStrings.Turkish.loading in loading, "the part's own text is not Turkish: $loading")
        assertSameAsThePage(part = "language_part", lines = EVERY_LINE - "language" - "loading")
    }

    /**
     * A part in a language written from right to left is laid out from the right: the direction is the language's, and
     * the first button of its row stands to the right of the second.
     */
    @Test
    fun the_part_in_a_right_to_left_language_starts_at_the_right() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        assertEquals("Dil: ar · Yön: Rtl", textOf("Text_rtl_part"))
        val first = onNodeWithTag("Button_rtl_first").getUnclippedBoundsInRoot()
        val second = onNodeWithTag("Button_rtl_second").getUnclippedBoundsInRoot()
        assertTrue(second.right <= first.left, "$first is not to the right of $second")
        // The row of a part that keeps the app's language still starts at the left.
        val back = onNodeWithTag("Button_row_back").getUnclippedBoundsInRoot()
        val next = onNodeWithTag("Button_row_next").getUnclippedBoundsInRoot()
        assertTrue(back.right <= next.left, "$next is not to the right of $back")
    }

    /** The two buttons in a theme of their own are children of the row the theme stands in: beside the first one. */
    @Test
    fun the_buttons_of_a_theme_in_a_row_stand_in_the_row() = runComposeUiTest {
        setContent { AppLike { Examples() } }
        val back = onNodeWithTag("Button_row_back").getUnclippedBoundsInRoot()
        val next = onNodeWithTag("Button_row_next").getUnclippedBoundsInRoot()
        val finish = onNodeWithTag("Button_row_finish").getUnclippedBoundsInRoot()
        assertTrue(back.right <= next.left, "$next is not beside $back")
        assertTrue(next.right <= finish.left, "$finish is not beside $next")
        assertTrue(next.top < back.bottom && finish.top < back.bottom, "the three are not on one row")
    }

    /** Each of [lines] of [part] reads as the page's own does: with no mark of a change. */
    private fun ComposeUiTest.assertSameAsThePage(
        part: String,
        lines: Set<String>
    ) {
        for (line in lines) {
            assertEquals(textOf("Text_page_$line"), textOf("Text_${part}_$line"), "the $line of $part")
        }
    }

    /** What a text says. The page's nodes are all there, scrolled into view or not. */
    private fun ComposeUiTest.textOf(tag: String): String {
        val said = onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text]
        return said.joinToString(separator = "") { it.text }
    }
}

/** The lines a theme's values are shown in, by the keys of their tags. */
private val EVERY_LINE = setOf("colors", "density", "spacing", "touch_target", "language", "loading")

/** The page's examples, each in its card, in a column that scrolls. */
@Composable
private fun Examples() {
    ComponentExamples(DemoComponent.ThemeInsideAnother, Modifier.verticalScroll(rememberScrollState()))
}

/**
 * A theme as the app's own is: its language given, and here its density too, a roomy one that no theme has by
 * itself.
 */
@Composable
private fun AppLike(
    dark: Boolean = false,
    language: DemoLanguage = DemoLanguage.Turkish,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDemoLanguage provides language) {
        PantrixTheme(
            darkTheme = dark,
            density = PantrixDensity.Spacious,
            locale = language.locale,
            content = content
        )
    }
}
