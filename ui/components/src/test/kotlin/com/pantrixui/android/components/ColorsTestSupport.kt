@file:Suppress("MagicNumber") // Each colour here is its own, told from the theme's and the page's: a name says no more.

package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.motion.PantrixMotion

/**
 * Colours no theme has, light or dark, each told from the others and from the page: what a component's own colours
 * are set to in the tests of them, so that a part drawn in one of them was drawn in its own colour and not the
 * theme's.
 */
internal val OWN_PURPLE = Color(0xFF6A1B9A)
internal val OWN_AMBER = Color(0xFFFFB300)
internal val OWN_TEAL = Color(0xFF00695C)
internal val OWN_ORANGE = Color(0xFFD84315)
internal val OWN_BROWN = Color(0xFF5D4037)
internal val OWN_PINK = Color(0xFFC2185B)

/**
 * The line a component draws on a fill written in this colour, where it is given no line of its own: three tenths of
 * the colour, and of how solid it already is. Written out here and not asked of the code that is tested, so that the
 * share is held.
 */
internal fun Color.asALine(): Color = copy(alpha = alpha * LINE_SHARE)

private const val LINE_SHARE = 0.3f

/** The page the components are put on to be looked at: a colour no theme has, and none of the tests' own. */
internal val COLOR_PAGE = Color(0xFF00C853)

/** The light theme's colours: what a colour that is left out stays. */
internal val LIGHT_THEME = PantrixColors.Light

/**
 * The light theme with each colour that two of its roles share told apart. The built-in themes give `onSurface`,
 * `textPrimary` and the neutral role's `onContainer` one colour, `disabledContent`, `textDisabled` and `borderHover`
 * another, `textSecondary` the neutral role's own, `divider` the disabled container's, and `textInverse` the
 * surface's. A test in them cannot say which of two such roles a part took: in this set it can, and `ToldApartTest`
 * holds that it stays so. The surface and every role's `onColor` are white here as they are there.
 */
internal val TOLD_APART: PantrixColors = PantrixColors.Light.copy(
    onSurface = Color(0xFFEC407A),
    textPrimary = Color(0xFF33691E),
    textSecondary = Color(0xFF9E9D24),
    textDisabled = Color(0xFF00838F),
    textInverse = Color(0xFFE6EE9C),
    disabledContent = Color(0xFF7E57C2),
    divider = Color(0xFFFFAB91)
)

/**
 * A page for looking at what a component is drawn in: [COLOR_PAGE] behind it, so that a part with no fill shows the
 * page and not a theme's surface, and four pixels to a dp, so that an icon's lines and an edge cover whole pixels.
 * The light theme's colours unless [colors] are others, as [TOLD_APART] are.
 */
@Composable
internal fun ColorPage(
    motion: PantrixMotion = PantrixMotion(reduceMotion = true),
    colors: PantrixColors = LIGHT_THEME,
    content: @Composable ColumnScope.() -> Unit
) {
    TestTheme(motion = motion, colors = colors) {
        CompositionLocalProvider(LocalDensity provides Density(COLOR_PAGE_PIXELS)) {
            Column(
                modifier = Modifier.background(COLOR_PAGE).padding(COLOR_PAGE_MARGIN),
                verticalArrangement = Arrangement.spacedBy(COLOR_PAGE_MARGIN),
                content = content
            )
        }
    }
}

/** The node tagged [tag] as it is drawn. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.drawnAs(tag: String): PixelMap = onNodeWithTag(tag).captureToImage().toPixelMap()

/** Whether anything in this image is drawn in [color]. */
internal fun PixelMap.shows(color: Color): Boolean = boundsOf(color) != null

/** How many of this image's pixels are drawn in [color]. */
internal fun PixelMap.countOf(color: Color): Int =
    (0 until height).sumOf { y -> (0 until width).count { x -> this[x, y].isCloseTo(color) } }

/**
 * What the focus ring of the node tagged [focus] is drawn in: the colours, among [among], that the node tagged
 * [stand] shows more of once the other has the focus. [stand] holds the ring, around the control or inside it.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.ringOf(
    stand: String,
    focus: String,
    among: List<Color>
): Set<Color> {
    // Android keeps something focused while a keyboard is in use, and gives the focus to the first control it finds
    // when what had it goes: away from the stand, where a page has somewhere else for it.
    if (onAllNodesWithTag(AWAY).fetchSemanticsNodes().isNotEmpty()) onNodeWithTag(AWAY).requestFocus()
    waitForIdle()
    val before = drawnAs(stand)
    onNodeWithTag(focus).requestFocus()
    waitForIdle()
    val after = drawnAs(stand)
    return among.filter { after.countOf(it) > before.countOf(it) + A_FEW_PIXELS }.toSet()
}

/** More pixels than an edge that is drawn a little otherwise, and fewer than the shortest ring. */
private const val A_FEW_PIXELS = 12

/** The colour the text [text] is drawn in. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.inkOf(text: String): Color =
    onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

/** The colour the text [text] is drawn in inside the node tagged [within], where the page writes it elsewhere too. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.inkOf(
    text: String,
    within: String
): Color = onNode(hasText(text) and hasAnyAncestor(hasTestTag(within)), useUnmergedTree = true)
    .textLayout()
    .layoutInput
    .style
    .color

private const val COLOR_PAGE_PIXELS = 4f
private val COLOR_PAGE_MARGIN = 8.dp

/** The tag of [FocusAway]. */
internal const val AWAY = "away"

/**
 * Somewhere for the focus to be that is no part of what a test looks at: the first control of a page, which Android
 * gives the focus to when a control that had it goes. [ringOf] moves the focus here before it looks.
 */
@Composable
internal fun FocusAway() {
    Box(Modifier.testTag(AWAY).size(1.dp).focusable())
}

/** More than an overlay's medium corners, a popover's or a menu's, on the colour page: 16dp. */
internal const val OVERLAY_CORNERS_PX = 64

/**
 * Every pixel of this image but those in the squares of [corner] pixels at its four corners: outside its round corners
 * an overlay draws nothing, and its window is captured on the test's window background there.
 */
internal fun PixelMap.outsideTheCorners(corner: Int): List<Color> = (0 until height).flatMap { y ->
    val inACornerRow = y < corner || y >= height - corner
    (0 until width).filterNot { x -> inACornerRow && (x < corner || x >= width - corner) }.map { x -> this[x, y] }
}
