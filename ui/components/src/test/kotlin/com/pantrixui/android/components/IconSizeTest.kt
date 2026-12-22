package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.PantrixIconSizes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * An icon is as large as it is asked to be, by its size or by a size in its modifier, whatever the size of what it
 * draws: a vector has 24dp of its own, and an icon button asks for less.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class IconSizeTest {
    @Test
    fun a_vector_icon_is_drawn_at_the_size_it_is_given() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    Box(Modifier.testTag("default")) { PantrixIcon(PantrixIcons.Check, contentDescription = null) }
                    Box(Modifier.testTag("small")) {
                        PantrixIcon(PantrixIcons.Check, contentDescription = null, size = 16.dp)
                    }
                    Box(Modifier.testTag("large")) {
                        PantrixIcon(PantrixIcons.Check, contentDescription = null, size = 40.dp)
                    }
                }
            }
        }
        onNodeWithTag("default").assertWidthIsEqualTo(24.dp).assertHeightIsEqualTo(24.dp)
        onNodeWithTag("small").assertWidthIsEqualTo(16.dp).assertHeightIsEqualTo(16.dp)
        onNodeWithTag("large").assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(40.dp)
    }

    @Test
    fun a_size_in_the_modifier_makes_a_vector_icon_smaller_too() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Box(Modifier.testTag("icon")) {
                    PantrixIcon(PantrixIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
        onNodeWithTag("icon").assertWidthIsEqualTo(16.dp).assertHeightIsEqualTo(16.dp)
    }

    /** An icon given no size is the theme's largest step: a theme that draws its icons larger draws this one larger. */
    @Test
    fun an_icon_given_no_size_is_the_largest_step_of_the_theme_s_scale() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false, iconSizes = PantrixIconSizes(xl = 30.dp)) {
                Box(Modifier.testTag("icon")) { PantrixIcon(PantrixIcons.Check, contentDescription = null) }
            }
        }
        onNodeWithTag("icon").assertWidthIsEqualTo(30.dp).assertHeightIsEqualTo(30.dp)
    }
}
