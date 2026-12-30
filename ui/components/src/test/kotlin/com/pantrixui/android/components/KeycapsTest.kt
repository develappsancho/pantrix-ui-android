package com.pantrixui.android.components

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.getAlignmentLinePosition
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.keycaps.KeycapsSize
import com.pantrixui.android.components.elements.keycaps.PantrixKeycaps
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A shortcut's keycaps: heard once by a screen reader, as Android writes the shortcut, and never a stop of Tab or
 * pressed; tagged only with a key; on the line of the words beside them; smaller at the small size, and no narrower
 * than the least width.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class KeycapsTest {
    /** One node says the shortcut as it is written, and no cap says its own key. */
    @Test
    fun a_screen_reader_hears_the_shortcut_once_as_it_is_written() = runComposeUiTest {
        setContent { TestTheme { PantrixKeycaps(shortcut = SHORTCUT, tagKey = KEY) } }
        onNodeWithTag(TAG).assertContentDescriptionEquals("Ctrl+Alt+Shift+F")
        assertEquals(0, onAllNodesWithText("Ctrl").fetchSemanticsNodes().size, "a cap read on its own")
    }

    /** A shortcut that is a character is one cap with it, and is heard as it. */
    @Test
    fun a_character_is_a_cap_of_its_own() = runComposeUiTest {
        setContent { TestTheme { PantrixKeycaps(shortcut = PantrixShortcut('?'), tagKey = KEY) } }
        onNodeWithTag(TAG).assertContentDescriptionEquals("?")
        val cap = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
        assertTrue(cap.right - cap.left in 22.dp..30.dp, "one cap of one character: $cap")
    }

    /** The space bar's cap is written, and heard, in the theme's language. */
    @Test
    fun the_space_bar_s_cap_is_in_the_theme_s_language() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.Turkish)
        setContent {
            TestTheme(locale = locale) { PantrixKeycaps(shortcut = PantrixShortcut(Key.Spacebar), tagKey = KEY) }
        }

        fun width() = onNodeWithTag(TAG).getUnclippedBoundsInRoot().let { it.right - it.left }
        onNodeWithTag(TAG).assertContentDescriptionEquals("Boşluk")
        val turkish = width()
        locale = PantrixLocale.English
        waitForIdle()
        onNodeWithTag(TAG).assertContentDescriptionEquals("Space")
        assertTrue(turkish != width(), "the cap is drawn with another word")
    }

    /** The caps are not pressed and are no stop of Tab: the keys run the shortcut, not a press on its caps. */
    @Test
    fun the_caps_are_not_pressed_and_take_no_stop_of_tab() = runComposeUiTest {
        setContent { TestTheme { PantrixKeycaps(shortcut = SHORTCUT, tagKey = KEY) } }
        onNodeWithTag(TAG).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnClick))
        onNodeWithTag(TAG).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
    }

    /** Without a key the caps carry no tag of their own. */
    @Test
    fun the_caps_are_tagged_only_with_a_key() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.testTag("row")) { PantrixKeycaps(shortcut = SHORTCUT) }
            }
        }
        val tagged = SemanticsMatcher("tagged as keycaps") { node ->
            node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("Keycaps") == true
        }
        assertEquals(0, onAllNodes(tagged).fetchSemanticsNodes().size)
    }

    /** In a row that lines its children up by their baselines, the caps' keys stand on the words' line. */
    @Test
    fun the_caps_stand_on_the_line_of_the_words_beside_them() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    PantrixText(text = "or press", modifier = Modifier.alignByBaseline().testTag(WORDS))
                    PantrixKeycaps(
                        shortcut = SHORTCUT,
                        modifier = Modifier.alignByBaseline(),
                        size = KeycapsSize.Small,
                        tagKey = KEY
                    )
                }
            }
        }
        val words = onNodeWithTag(WORDS)
        val caps = onNodeWithTag(TAG)
        val wordsLine = words.getUnclippedBoundsInRoot().top + words.getAlignmentLinePosition(FirstBaseline)
        val capsLine = caps.getUnclippedBoundsInRoot().top + caps.getAlignmentLinePosition(FirstBaseline)
        assertTrue(abs((wordsLine - capsLine).value) <= 1f, "the words' line at $wordsLine, the keys' at $capsLine")
    }

    /** The small caps are shorter than the medium ones, and a cap of one character is no narrower than its least. */
    @Test
    fun small_caps_are_smaller_and_one_character_s_cap_keeps_its_least_width() = runComposeUiTest {
        var size by mutableStateOf(KeycapsSize.Medium)
        val one = PantrixShortcut(Key.K)
        setContent {
            TestTheme { PantrixKeycaps(shortcut = one, size = size, tagKey = KEY) }
        }
        val medium = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
        assertTrue(medium.right - medium.left >= 22.dp, "a cap of one character is 22dp wide at the least: $medium")
        size = KeycapsSize.Small
        waitForIdle()
        val small = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
        assertTrue(small.bottom - small.top < medium.bottom - medium.top, "small $small, medium $medium")
        assertTrue(small.right - small.left >= 18.dp, "a small cap of one character is 18dp wide at the least")
    }

    private companion object {
        const val KEY = "k"
        const val TAG = "Keycaps_k"
        const val WORDS = "words"

        /** Ctrl, Alt, Shift and F. */
        val SHORTCUT = PantrixShortcut(Key.F, ctrl = true, shift = true, alt = true)
    }
}
