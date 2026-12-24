package com.pantrixui.android.components.data.diffview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockPaint
import com.pantrixui.android.components.data.codeblock.orTheme
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixDiffView]'s geometry: the room around its rows and in them, the room before the lines where they are
 * numbered, the edge, the bar of the change shown, and the row of the titles.
 *
 * The rows stand close, as lines of code do: a line of the theme's code type is 20dp tall, with 2dp over and under
 * its words. A row of folded lines is pressed, and is as tall as Android's touch target.
 *
 * @property shape The corners of the view: a step of the brand's shape scale, or a fixed shape.
 * @property horizontalPadding The room between a column's sides and what it holds; the fills of the changes are drawn
 *   across it, to the sides.
 * @property verticalPadding The room over the first row and under the last, and over and under the titles.
 * @property linePadding The room over and under the words of each line.
 * @property gutterGap Between a line's number, its sign and its words.
 * @property borderWidth The width of the edge around the view, of the line between its two columns and of the line
 *   under its titles. Zero draws none.
 * @property barWidth The width of the bar down the start of the change shown. Zero draws none.
 * @property iconSize The width and height of the icon of a row of folded lines.
 */
@Immutable
public class DiffViewStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val linePadding: Dp = Dp.Unspecified,
    public val gutterGap: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val barWidth: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified
) : PantrixStyle<DiffViewStyle> {
    override fun merge(other: DiffViewStyle?): DiffViewStyle = if (other == null) {
        this
    } else {
        DiffViewStyle(
            shape = other.shape.takeOrElse { shape },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            linePadding = other.linePadding.takeOrElse { linePadding },
            gutterGap = other.gutterGap.takeOrElse { gutterGap },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            barWidth = other.barWidth.takeOrElse { barWidth },
            iconSize = other.iconSize.takeOrElse { iconSize }
        )
    }

    override fun scaled(scale: Float): DiffViewStyle = if (scale == 1f) {
        this
    } else {
        DiffViewStyle(
            shape = shape,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            linePadding = linePadding.scaledForDensity(scale),
            gutterGap = gutterGap.scaledForDensity(scale),
            borderWidth = borderWidth,
            barWidth = barWidth,
            iconSize = iconSize
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is DiffViewStyle && shape == other.shape && horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding && linePadding == other.linePadding &&
            gutterGap == other.gutterGap && borderWidth == other.borderWidth && barWidth == other.barWidth &&
            iconSize == other.iconSize
    }

    override fun hashCode(): Int =
        arrayOf(shape, horizontalPadding, verticalPadding, linePadding, gutterGap, borderWidth, barWidth, iconSize)
            .contentHashCode()

    override fun toString(): String = "DiffViewStyle(shape=$shape, horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, linePadding=$linePadding, gutterGap=$gutterGap, " +
        "borderWidth=$borderWidth, barWidth=$barWidth, iconSize=$iconSize)"

    /** The comparison view's style key: `PantrixTheme.style(DiffViewStyle)`. */
    public companion object : PantrixStyleKey<DiffViewStyle>("diffView") {
        override val preset: DiffViewStyle = DiffViewStyle(
            shape = ShapeRole.Medium,
            horizontalPadding = 12.dp,
            verticalPadding = 8.dp,
            linePadding = 2.dp,
            gutterGap = 8.dp,
            borderWidth = 1.dp,
            barWidth = 3.dp,
            iconSize = IconSizeRole.Medium
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): DiffViewStyle? =
            if (overrides.hasOverridesFor(name)) {
                DiffViewStyle(
                    shape = overrides.shape("diffView.shape"),
                    horizontalPadding = overrides.dimension("diffView.horizontalPadding"),
                    verticalPadding = overrides.dimension("diffView.verticalPadding"),
                    linePadding = overrides.dimension("diffView.linePadding"),
                    gutterGap = overrides.dimension("diffView.gutterGap"),
                    borderWidth = overrides.dimension("diffView.borderWidth"),
                    barWidth = overrides.dimension("diffView.barWidth"),
                    iconSize = overrides.iconSize("diffView.iconSize")
                )
            } else {
                null
            }
    }
}

/**
 * What a [PantrixDiffView] is painted with, for a view that does not take the theme's colours: a colour that is set
 * is used, and one that is left out stays the theme's.
 *
 * The unchanged lines are drawn as a code block draws its lines, each kind of token in its own colour on the theme's
 * grounds. A line that is taken out or put in is drawn on the soft fill of its role, and all of it is written in the
 * one colour that reads there, as a code block's marked line is; its changed words are laid on a stronger share of
 * the role. A [removed] or an [added] given here that is one of the theme's role colours brings what the theme writes
 * on it, unless [removedContent] or [addedContent] is given too.
 *
 * @property container The fill behind the rows: the theme's `surface`.
 * @property text What no token colours. The theme's `textPrimary`.
 * @property comment A comment, which is slanted too. The theme's `textSecondary`.
 * @property keyword A word of the language. The theme's primary role.
 * @property type The name of a type. The theme's info role.
 * @property string A string. The theme's success role.
 * @property number A number. The theme's warning role.
 * @property punctuation Brackets, commas and semicolons. The theme's `textSecondary`.
 * @property annotation A name that says something about what follows it. The theme's `textSecondary`, as a
 *   comment's, and upright where a comment is slanted.
 * @property property The name of a member or a setting. The colour of a [type] where it is not set.
 * @property tag The name of an element of a markup. The colour of a [keyword] where it is not set.
 * @property lineNumber The line numbers and the signs of the unchanged lines, the titles' summary and the scroll bars.
 *   The theme's `textSecondary`.
 * @property border The edge around the view, the line between its two columns and the line under its titles. The
 *   theme's `divider`.
 * @property removed The fill of a line the text after took out: the danger role's `container`.
 * @property removedContent What is written on [removed]: the danger role's `onContainer`.
 * @property removedWord What is laid behind the words a changed line took out: a stronger share of the danger role,
 *   or on a [removed] of the caller's own a share of what is written there.
 * @property added The fill of a line the text after put in: the success role's `container`.
 * @property addedContent What is written on [added]: the success role's `onContainer`.
 * @property addedWord What is laid behind the words a changed line put in: a stronger share of the success role, or on
 *   an [added] of the caller's own a share of what is written there.
 * @property gap The lines across the side of a row that one text alone has a line on: the theme's `divider`.
 * @property fold The fill of a row of folded lines: the theme's `background`, a step from the view's `surface`.
 * @property foldContent What a row of folded lines says, and its icon: the theme's `textSecondary`.
 * @property shown The bar down the start of the change shown: the primary role's colour.
 */
@Immutable
public data class DiffViewColors(
    public val container: Color = Color.Unspecified,
    public val text: Color = Color.Unspecified,
    public val comment: Color = Color.Unspecified,
    public val keyword: Color = Color.Unspecified,
    public val type: Color = Color.Unspecified,
    public val string: Color = Color.Unspecified,
    public val number: Color = Color.Unspecified,
    public val punctuation: Color = Color.Unspecified,
    public val annotation: Color = Color.Unspecified,
    public val property: Color = Color.Unspecified,
    public val tag: Color = Color.Unspecified,
    public val lineNumber: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val removed: Color = Color.Unspecified,
    public val removedContent: Color = Color.Unspecified,
    public val removedWord: Color = Color.Unspecified,
    public val added: Color = Color.Unspecified,
    public val addedContent: Color = Color.Unspecified,
    public val addedWord: Color = Color.Unspecified,
    public val gap: Color = Color.Unspecified,
    public val fold: Color = Color.Unspecified,
    public val foldContent: Color = Color.Unspecified,
    public val shown: Color = Color.Unspecified
)

/**
 * How one side of a change is drawn.
 *
 * @property fill The fill of its lines.
 * @property content What is written on them, and their numbers and signs.
 * @property word What is laid behind its changed words.
 */
@Immutable
internal data class DiffSidePaint(
    val fill: Color,
    val content: Color,
    val word: Color
)

/**
 * What a comparison view is drawn in: the caller's colours, the theme's where one is not set.
 *
 * @property code The colours of the unchanged lines, the fill and the numbers, as a code block has them.
 * @property ring The focus ring of a row of folded lines.
 */
@Immutable
internal data class DiffViewPaint(
    val code: CodeBlockPaint,
    val border: Color,
    val removed: DiffSidePaint,
    val added: DiffSidePaint,
    val gap: Color,
    val fold: Color,
    val foldContent: Color,
    val shown: Color,
    val ring: Color
)

/** These colours with the theme's where one is not set: what a comparison view is drawn in. */
@Composable
@ReadOnlyComposable
internal fun DiffViewColors?.orTheme(): DiffViewPaint {
    val theme = PantrixTheme.colors
    val own = this ?: DiffViewColors()
    val code = CodeBlockColors(
        container = own.container,
        text = own.text,
        comment = own.comment,
        keyword = own.keyword,
        type = own.type,
        string = own.string,
        number = own.number,
        punctuation = own.punctuation,
        annotation = own.annotation,
        lineNumber = own.lineNumber,
        border = own.border,
        property = own.property,
        tag = own.tag
    ).orTheme()
    return DiffViewPaint(
        code = code,
        border = code.border,
        removed = side(theme.danger, own.removed, own.removedContent, own.removedWord),
        added = side(theme.success, own.added, own.addedContent, own.addedWord),
        gap = own.gap.takeOrElse { code.border },
        fold = own.fold.takeOrElse { theme.background },
        foldContent = own.foldContent.takeOrElse { theme.textSecondary },
        shown = own.shown.takeOrElse { theme.primary.color },
        ring = code.ring
    )
}

/**
 * A side of a change in [role]'s colours where none is given: its soft fill, what the theme writes there, and a
 * stronger share of the role under the changed words. A fill given that is one of the theme's role colours brings
 * what the theme writes on it.
 */
@Composable
@ReadOnlyComposable
private fun side(
    role: PantrixColor,
    fill: Color,
    content: Color,
    word: Color
): DiffSidePaint {
    val theme = PantrixTheme.colors
    val drawnFill = fill.takeOrElse { role.container }
    val drawnContent = content.takeOrElse {
        theme.contentOn(fill, usual = role.container, otherwise = role.onContainer)
    }
    // On the role's own fill a stronger share of the role; on a fill of the caller's, a share of what is written on it.
    val own = fill.isSpecified && fill != role.container
    val mark = if (own) {
        drawnContent.copy(alpha = drawnContent.alpha * OWN_WORD_SHARE)
    } else {
        role.color.copy(alpha = WORD_SHARE)
    }
    return DiffSidePaint(
        fill = drawnFill,
        content = drawnContent,
        word = word.takeOrElse { mark.compositeOver(drawnFill) }
    )
}

/** How much of a role's colour is laid behind a changed word, over the soft fill of its line. */
private const val WORD_SHARE = 0.3f

/** How much of what is written on a fill of the caller's own is laid behind a changed word on it. */
private const val OWN_WORD_SHARE = 0.18f
