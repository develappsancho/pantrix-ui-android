package com.pantrixui.android.components.container.page

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.container.topbar.TopBarStyle
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixPageScaffold]'s geometry: the room around what a page holds and between its parts.
 *
 * The room at a page's sides is the theme's page margin, `PantrixTheme.layout.margin`, which grows with the window's
 * class, unless [horizontalPadding] sets one: the bar's title starts where the content does, at that room. The rooms
 * follow the density. A page's colours are the theme's: its background, and the bar's surface.
 *
 * @property horizontalPadding The room between the page's sides and what it holds, past the scaffold's padding:
 *   unspecified, the theme's page margin, unless it is set.
 * @property verticalPadding The room above what the page holds and below it: 16dp.
 * @property sectionGap The room between the page's heading, its header and its content: 16dp.
 * @property actionGap The room between two of the page's actions, and between them and what stands beside them: 8dp.
 * @property topBar The page's bar's own geometry, over the theme's. The bar's title starts at [horizontalPadding]
 *   unless this sets where.
 * @property headingGap The room between the title of a heading in the page's content and the line under it:
 *   unspecified, none.
 * @property subtitleMaxWidth How wide the line under that heading's title runs at most, so that a sentence there is
 *   read in one sweep in a wide window: unspecified, as wide as the heading.
 * @property headingActionsAlignment Where the actions after that heading stand against its lines: unspecified, in
 *   their middle; `Alignment.Bottom` sets them down by the line under the title, as a design that lines a page's
 *   button up with its last line draws them.
 * @property maxContentWidth How wide what a page of `PageWidth.Content` or `PageWidth.Centered` shows runs at most:
 *   unspecified, the theme's content width, `PantrixTheme.layout.maxContentWidth`. A page whose design draws one
 *   column of its own width, as a form's narrower than the theme's pages, gives it here; the page's margins stay
 *   around it where the room is narrower.
 */
@Immutable
public class PageScaffoldStyle(
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val sectionGap: Dp = Dp.Unspecified,
    public val actionGap: Dp = Dp.Unspecified,
    public val topBar: TopBarStyle? = null,
    public val headingGap: Dp = Dp.Unspecified,
    public val subtitleMaxWidth: Dp = Dp.Unspecified,
    public val headingActionsAlignment: Alignment.Vertical? = null,
    public val maxContentWidth: Dp = Dp.Unspecified
) : PantrixStyle<PageScaffoldStyle> {
    override fun merge(other: PageScaffoldStyle?): PageScaffoldStyle {
        return if (other == null) {
            this
        } else {
            PageScaffoldStyle(
                horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
                verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
                sectionGap = other.sectionGap.takeOrElse { sectionGap },
                actionGap = other.actionGap.takeOrElse { actionGap },
                topBar = topBar?.merge(other.topBar) ?: other.topBar,
                headingGap = other.headingGap.takeOrElse { headingGap },
                subtitleMaxWidth = other.subtitleMaxWidth.takeOrElse { subtitleMaxWidth },
                headingActionsAlignment = other.headingActionsAlignment ?: headingActionsAlignment,
                maxContentWidth = other.maxContentWidth.takeOrElse { maxContentWidth }
            )
        }
    }

    /**
     * The rooms are air, and follow the density. The bar's style is scaled where the bar takes it, the line's width
     * and the content's are widths that are read, which a density does not change, and an alignment has no size.
     */
    override fun scaled(scale: Float): PageScaffoldStyle = if (scale == 1f) {
        this
    } else {
        PageScaffoldStyle(
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            sectionGap = sectionGap.scaledForDensity(scale),
            actionGap = actionGap.scaledForDensity(scale),
            topBar = topBar,
            headingGap = headingGap.scaledForDensity(scale),
            subtitleMaxWidth = subtitleMaxWidth,
            headingActionsAlignment = headingActionsAlignment,
            maxContentWidth = maxContentWidth
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is PageScaffoldStyle &&
            horizontalPadding == other.horizontalPadding && verticalPadding == other.verticalPadding &&
            sectionGap == other.sectionGap && actionGap == other.actionGap && topBar == other.topBar &&
            headingGap == other.headingGap && subtitleMaxWidth == other.subtitleMaxWidth &&
            headingActionsAlignment == other.headingActionsAlignment && maxContentWidth == other.maxContentWidth
    }

    override fun hashCode(): Int = arrayOf(
        horizontalPadding,
        verticalPadding,
        sectionGap,
        actionGap,
        topBar,
        headingGap,
        subtitleMaxWidth,
        headingActionsAlignment,
        maxContentWidth
    ).contentHashCode()

    override fun toString(): String = "PageScaffoldStyle(horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, sectionGap=$sectionGap, actionGap=$actionGap, topBar=$topBar, " +
        "headingGap=$headingGap, subtitleMaxWidth=$subtitleMaxWidth, " +
        "headingActionsAlignment=$headingActionsAlignment, maxContentWidth=$maxContentWidth)"

    /** The page scaffold's style key: `PantrixTheme.style(PageScaffoldStyle)`. */
    public companion object : PantrixStyleKey<PageScaffoldStyle>("pageScaffold") {
        override val preset: PageScaffoldStyle = PageScaffoldStyle(
            verticalPadding = 16.dp,
            sectionGap = 16.dp,
            actionGap = 8.dp
        )
    }
}
