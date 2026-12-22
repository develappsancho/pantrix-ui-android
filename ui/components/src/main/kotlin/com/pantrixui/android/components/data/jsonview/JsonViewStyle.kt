package com.pantrixui.android.components.data.jsonview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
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
 * [PantrixJsonView]'s geometry: the room around its lines, how far a level is set in, and the edge.
 *
 * The lines are a document's and not a list's rows: they stand close, as lines of code do. A line has 4dp over and
 * under its words, for a finger, which makes it 28dp tall in the theme's code type. A level is set in by a letter and
 * a half of that type, since a phone's line is short.
 *
 * The corners are the card's: medium.
 *
 * The paddings, the indent and the gap follow the density, since they are the room around the words. The chevron's
 * size, the widths of the edge and of the guides, and the shape do not.
 *
 * @property shape The corners of the view: a step of the brand's shape scale, or a fixed shape.
 * @property horizontalPadding The room between the view's sides and its lines. A pointer's mark and a press are drawn
 *   across it, to the sides.
 * @property verticalPadding The room over the first line and under the last.
 * @property linePadding The room over and under the words of each line.
 * @property indent How far each level is set in from the one that holds it. Where lines go on under themselves, a
 *   line is set in by no more than half the room it has, however deep it is.
 * @property chevronSize The width and height of the chevron before a line that folds.
 * @property chevronGap Between that chevron and the line's words. Every line leaves the chevron's room, so that the
 *   names of one level start under one another.
 * @property borderWidth The width of the edge around the view. Zero draws none.
 * @property guideWidth The width of the lines that run down from an open object or array, under its chevron, past
 *   everything it holds: what tells one level from the next where the indent is narrow. Zero draws none.
 */
@Immutable
public class JsonViewStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val linePadding: Dp = Dp.Unspecified,
    public val indent: Dp = Dp.Unspecified,
    public val chevronSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val chevronGap: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val guideWidth: Dp = Dp.Unspecified
) : PantrixStyle<JsonViewStyle> {
    override fun merge(other: JsonViewStyle?): JsonViewStyle = if (other == null) {
        this
    } else {
        JsonViewStyle(
            shape = other.shape.takeOrElse { shape },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            linePadding = other.linePadding.takeOrElse { linePadding },
            indent = other.indent.takeOrElse { indent },
            chevronSize = other.chevronSize.takeOrElse { chevronSize },
            chevronGap = other.chevronGap.takeOrElse { chevronGap },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            guideWidth = other.guideWidth.takeOrElse { guideWidth }
        )
    }

    override fun scaled(scale: Float): JsonViewStyle = if (scale == 1f) {
        this
    } else {
        JsonViewStyle(
            shape = shape,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            linePadding = linePadding.scaledForDensity(scale),
            indent = indent.scaledForDensity(scale),
            chevronSize = chevronSize,
            chevronGap = chevronGap.scaledForDensity(scale),
            borderWidth = borderWidth,
            guideWidth = guideWidth
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is JsonViewStyle &&
            shape == other.shape && horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding && linePadding == other.linePadding &&
            indent == other.indent && chevronSize == other.chevronSize && chevronGap == other.chevronGap &&
            borderWidth == other.borderWidth && guideWidth == other.guideWidth
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        horizontalPadding,
        verticalPadding,
        linePadding,
        indent,
        chevronSize,
        chevronGap,
        borderWidth,
        guideWidth
    ).contentHashCode()

    override fun toString(): String = "JsonViewStyle(shape=$shape, horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, linePadding=$linePadding, indent=$indent, chevronSize=$chevronSize, " +
        "chevronGap=$chevronGap, borderWidth=$borderWidth, guideWidth=$guideWidth)"

    /** The JSON view's style key: `PantrixTheme.style(JsonViewStyle)`. */
    public companion object : PantrixStyleKey<JsonViewStyle>("jsonView") {
        override val preset: JsonViewStyle = JsonViewStyle(
            shape = ShapeRole.Medium,
            horizontalPadding = 12.dp,
            verticalPadding = 8.dp,
            linePadding = 4.dp,
            indent = 12.dp,
            chevronSize = IconSizeRole.Medium,
            chevronGap = 4.dp,
            borderWidth = 1.dp,
            guideWidth = 1.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): JsonViewStyle? {
            return if (overrides.hasOverridesFor(name)) {
                JsonViewStyle(
                    shape = overrides.shape("jsonView.shape"),
                    horizontalPadding = overrides.dimension("jsonView.horizontalPadding"),
                    verticalPadding = overrides.dimension("jsonView.verticalPadding"),
                    linePadding = overrides.dimension("jsonView.linePadding"),
                    indent = overrides.dimension("jsonView.indent"),
                    chevronSize = overrides.iconSize("jsonView.chevronSize"),
                    chevronGap = overrides.dimension("jsonView.chevronGap"),
                    borderWidth = overrides.dimension("jsonView.borderWidth"),
                    guideWidth = overrides.dimension("jsonView.guideWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixJsonView] is painted with, for a view that does not take the theme's colours: a colour that is set
 * is used, and one that is left out stays the theme's.
 *
 * ```
 * // No fill and no edge of its own, in a card that has both:
 * PantrixJsonView(
 *     json = response,
 *     colors = JsonViewColors(container = Color.Transparent, border = Color.Transparent)
 * )
 * ```
 *
 * On the theme's own grounds each kind of value has a colour of its own, from the theme's roles, so that a number is
 * told from a string that holds digits before its quotes are read. On another fill those colours are not known to
 * read. A [container] that is one of the theme's role colours, and a transparent one on a fill that gives what stands
 * on it a colour, write the whole document in the one colour that reads there; a fill the theme does not have writes
 * it in the theme's text colour. Each colour given here is used wherever the view stands.
 *
 * @property container The fill behind the lines: the theme's `surface`. [Color.Transparent] leaves what is behind the
 *   view to show.
 * @property key A member's name. A pointer's mark and a press on a line that folds are drawn in it too. The
 *   theme's `textPrimary`.
 * @property string A string. The theme's success role.
 * @property number A number. The theme's warning role.
 * @property literal `true`, `false` and `null`. The theme's primary role.
 * @property punctuation The brackets, the colons and the commas, the ellipsis of what is folded and how many things
 *   it holds, the chevron before a line that folds, and a text that is not JSON. The theme's `textSecondary`.
 * @property border The edge around the view. The theme's `divider` on the theme's own grounds, and on a fill, where
 *   that line would not read, a share of what is written there.
 * @property guide The lines that run down from an open object or array. The theme's `divider` on the theme's own
 *   grounds, and on a fill a share of what is written there. That is what [border] is too where it is given nothing,
 *   but the two are apart: a colour given to [border] does not change the guides.
 * @property match What is laid behind the letters a search found. The theme's warning role softened, written in what
 *   the theme pairs with it; on a fill a share of what is written there, under letters that keep their colour. A
 *   colour given here that is one of the theme's role colours brings its pair too.
 * @property selectedContainer The fill of the line that is selected, from side to side, as a tree's chosen row has
 *   it: the primary role's `container`.
 * @property selectedContent Everything written on the selected line, its name and its value, its brackets, its
 *   chevron and its number, in the one colour that reads on [selectedContainer]: the primary role's `onContainer`. A
 *   [selectedContainer] given here that is one of the theme's role colours brings its pair, unless this is given.
 */
@Immutable
public data class JsonViewColors(
    public val container: Color = Color.Unspecified,
    public val key: Color = Color.Unspecified,
    public val string: Color = Color.Unspecified,
    public val number: Color = Color.Unspecified,
    public val literal: Color = Color.Unspecified,
    public val punctuation: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val guide: Color = Color.Unspecified,
    public val match: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified
)

/**
 * What a JSON view is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property container The fill, which is transparent where the view has none of its own.
 * @property fault The note over a text that is not JSON: the theme's danger role on the theme's grounds, and on a
 *   fill what is written there.
 * @property ring The focus ring inside a line: the theme's on the theme's grounds, and on a fill what is written
 *   there.
 * @property onMatch The letters a search found, on [match]: what the theme pairs with that colour, or
 *   [Color.Unspecified] where it pairs nothing and the letters keep their own.
 * @property selectedContainer The fill of the selected line.
 * @property selectedContent What is written on the selected line.
 */
@Immutable
internal data class JsonViewPaint(
    val container: Color,
    val key: Color,
    val string: Color,
    val number: Color,
    val literal: Color,
    val punctuation: Color,
    val border: Color,
    val guide: Color,
    val match: Color,
    val onMatch: Color,
    val fault: Color,
    val ring: Color,
    val selectedContainer: Color,
    val selectedContent: Color
) {
    /**
     * These colours for the line that is selected: all it writes, and its ring and its press, in [selectedContent].
     * What a search found keeps its own mark.
     */
    fun forTheSelected(): JsonViewPaint = copy(
        key = selectedContent,
        string = selectedContent,
        number = selectedContent,
        literal = selectedContent,
        punctuation = selectedContent,
        ring = selectedContent
    )
}

/** These colours with the theme's where one is not set: what a JSON view is drawn in where it stands. */
@Composable
@ReadOnlyComposable
internal fun JsonViewColors?.orTheme(): JsonViewPaint {
    val theme = PantrixTheme.colors
    val own = this ?: JsonViewColors()
    val around = LocalPantrixContentColor.current
    // A fill of its own covers what is behind the view. Without one the view stands on that, and is written as what
    // stands there is.
    val filled = own.container != Color.Transparent
    val ownGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val onAGround = if (filled) ownGround else !around.isSpecified
    val written = if (filled) {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    } else {
        around.takeOrElse { theme.textPrimary }
    }
    // The theme draws its line for its own grounds. On a fill a line is told by what is written there.
    val line = if (onAGround) theme.divider else written.asLineOnAFill()
    val match = own.match.takeOrElse { if (onAGround) theme.warning.container else line }

    val primary = theme.primary

    // A colour of the theme's own where the view stands on one of its grounds, and on a fill what is written there.
    fun themed(role: Color): Color = if (onAGround) role else written
    return JsonViewPaint(
        container = own.container.takeOrElse { theme.surface },
        key = own.key.takeOrElse { written },
        string = own.string.takeOrElse { themed(theme.success.color) },
        number = own.number.takeOrElse { themed(theme.warning.color) },
        literal = own.literal.takeOrElse { themed(theme.primary.color) },
        punctuation = own.punctuation.takeOrElse { themed(theme.textSecondary) },
        border = own.border.takeOrElse { line },
        guide = own.guide.takeOrElse { line },
        match = match,
        // A role's fill is written in the role's own pair, which is known to read on it. What no role has, a share
        // of the text's own colour among it, is laid under letters that stay as they are.
        onMatch = theme.contentColorFor(match),
        fault = themed(theme.danger.color),
        ring = themed(theme.focusRing),
        selectedContainer = own.selectedContainer.takeOrElse { primary.container },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = primary.container, otherwise = primary.onContainer)
        }
    )
}
