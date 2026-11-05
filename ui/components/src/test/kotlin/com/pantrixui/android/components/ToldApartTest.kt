package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * [TOLD_APART] is what the tests that run in it take it for: the roles the built-in light theme gives one colour have
 * each their own there. A role that shared a colour again would fail none of those tests: they would pass whichever
 * of the two roles a part was drawn in.
 */
@RunWith(RobolectricTestRunner::class)
class ToldApartTest {
    @Test
    fun the_roles_the_light_theme_gives_one_colour_have_each_their_own() {
        SHARED.forEach { roles ->
            val told = roles.map { role -> role(TOLD_APART) }
            assertEquals(roles.size, told.toSet().size, "two of them are one colour: $told")
        }
    }
}

/**
 * The roles the built-in light theme gives one colour, a list for each such colour. The surface and every role's
 * `onColor` are white there, and stay so here: the inverse text alone is told from them.
 */
private val SHARED: List<List<(PantrixColors) -> Color>> = listOf(
    listOf({ it.onSurface }, { it.textPrimary }, { it.neutral.onContainer }),
    listOf({ it.textSecondary }, { it.neutral.color }),
    listOf({ it.disabledContent }, { it.textDisabled }, { it.borderHover }),
    listOf({ it.divider }, { it.disabledContainer }),
    listOf({ it.textInverse }, { it.surface }),
    listOf({ it.textInverse }, { it.primary.onColor })
)
