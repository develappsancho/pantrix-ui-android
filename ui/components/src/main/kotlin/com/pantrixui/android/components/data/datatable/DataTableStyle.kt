package com.pantrixui.android.components.data.datatable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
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

/** How much a [PantrixDataTable] draws around its rows. */
public enum class DataTableVariant {
    /** A line between one row and the next, and nothing around the table: for a table inside a card or on a page. */
    Plain,

    /** One edge around the whole table, in the style's shape, with a line between the rows inside it. */
    Bordered,

    /** That edge, and a line between the columns as well: for a dense report the eye reads down as much as along. */
    Grid
}

/** Whether a [PantrixDataTable] is drawn as a table or as a list of records. */
public enum class DataTableLayout {
    /**
     * A table where there is room for one, and a list where the table itself is narrower than the style's
     * `compactWidth`: what a table of six columns has to become on a phone.
     */
    Auto,

    /** Always a table, however narrow its place: its columns keep their least widths and scroll sideways. */
    Table,

    /** Always a list: each record a block of its own, a column's header before each of its values. */
    List
}

/** How many rows of a [PantrixDataTable] can be chosen at a time. */
public enum class DataTableSelection {
    /** Any number of rows, each by a checkbox of its own, and all of them at once by the checkbox in the header. */
    Multiple,

    /** One row, by a radio button: choosing another lets the first go. */
    Single
}

/** How many rows of a [PantrixDataTable] can be open at a time. */
public enum class DataTableExpansion {
    /** Any number of rows: a row stays open until its own chevron closes it. */
    Multiple,

    /** One row: opening another closes the one that was open. */
    Single
}

/** Where the button that opens a row of a [PantrixDataTable] stands. */
public enum class DataTableExpander {
    /** Before the first column, after the box that chooses the row. */
    Start,

    /**
     * After the last column, at the row's end, where a list's row has its chevron. It stays there while the columns
     * scroll.
     */
    End
}

/** What the header of a column that sorts shows in a [PantrixDataTable] while the rows are not in its order. */
public enum class DataTableSortMark {
    /** Nothing until a pointer or the focus is on it, when the arrow shows faintly which way a press would order. */
    OnHover,

    /**
     * A mark of both ways, a chevron up over a chevron down, on every header that sorts: a report whose reader is to
     * see at a glance which of its columns order the rows.
     */
    Always
}

/** Where the arrow of a column's order stands by its name in a [PantrixDataTable]'s header. */
public enum class DataTableSortArrowPlace {
    /**
     * On the side of the name away from the column's edge: after it, and before it in a column that ends at its end,
     * so that the name stands over the column's values.
     */
    Inner,

    /** After the name in every column, as the name is read: at the end of a column that ends at its end. */
    AfterName
}

/** Which way the chevron that opens a row of a [PantrixDataTable] points. */
public enum class DataTableChevron {
    /** Down while the row is closed, and up once it is open, as a disclosure under a list's row points. */
    Down,

    /** Along the row, towards its end, while it is closed, and down once it is open, as a tree's branch points. */
    Along
}

/**
 * What a row of a [PantrixDataTable] means, or the header of a column: drawn as the soft fill of one of the
 * theme's roles, written in the colour the theme pairs with it.
 *
 * A tint says nothing to someone who cannot see it: what it means stands in the row as words too.
 */
public enum class DataTableTone {
    /** Something worth knowing that is neither good nor bad. */
    Info,

    /** Something that worked or is well. */
    Success,

    /** Something to look at before it becomes a problem. */
    Warning,

    /** Something that failed, or is overdue. */
    Danger,

    /** Set apart without a judgement in it: a row of totals, a column of another kind. */
    Neutral
}

/** The role of the theme this tone is drawn in. */
internal fun DataTableTone.of(theme: PantrixColors): PantrixColor = when (this) {
    DataTableTone.Info -> theme.info
    DataTableTone.Success -> theme.success
    DataTableTone.Warning -> theme.warning
    DataTableTone.Danger -> theme.danger
    DataTableTone.Neutral -> theme.neutral
}

/**
 * [PantrixDataTable]'s geometry: how tall a header and a row are at the least, the room a cell has around what it
 * shows, and the edge.
 *
 * The rows are Material's data table rows, 52dp under a header of 56dp with 16dp at a cell's sides.
 *
 * The heights, and the room in a cell, follow the density: a table is where a compact screen earns its name. The
 * sort arrow's size, the line's width, the shape and the widths the layout goes by do not.
 *
 * @property shape The corners of the edge around the table in [DataTableVariant.Bordered] and
 *   [DataTableVariant.Grid]: a step of the brand's shape scale, or a fixed shape.
 * @property headerMinHeight The least height of the header. A header's name on two lines makes it taller.
 * @property rowMinHeight The least height of a row. What a cell shows makes its row taller, and a row that holds a
 *   control is no lower than Android's touch target.
 * @property cellPadding The room between a cell's sides and what it shows.
 * @property cellVerticalPadding The room over and under what a cell shows, where that needs more than the least
 *   height.
 * @property columnMinWidth The least width of a column that shares the table's width and names no least of its
 *   own. The columns keep it where the table is too narrow for them, and the table scrolls sideways.
 * @property sortIconSize The width and height of the arrow beside the header of the column the rows are in the
 *   order of.
 * @property borderWidth The width of the lines between the rows and the columns, and of the edge. Zero draws none.
 * @property compactWidth Narrower than this, a table of [DataTableLayout.Auto] is drawn as a list of records.
 * @property expander Where the button that opens a row stands: at the row's end, as a list's chevron does. Null
 *   leaves it as it is.
 * @property edgePadding How far what a row shows stands from the table's sides: the [cellPadding] of the cells
 *   nearest them unless given. A table whose columns stand further apart or closer together than its rows stand from
 *   its card's edges gives it, as one inside a card's own room gives none, and its header's fill and its lines still
 *   run to the sides.
 * @property rowDash How the lines between the rows are broken into dashes, or null for solid lines. The header's line,
 *   the lines down the columns and the edge stay solid.
 * @property sortMark What the header of a column that sorts shows while the rows are not in its order: nothing until
 *   a pointer or the focus is on it unless given.
 * @property sortArrowPlace Where the arrow of a column's order stands by its name: on the side away from the column's
 *   edge unless given.
 * @property expanderChevron Which way the chevron that opens a row points: down unless given.
 * @property accentWidth How wide the mark at a row's start edge is, where the table's `rowAccent` gives the row one.
 * @property accentInset How far that mark stands from the row's top and from its foot: nought runs it the row's
 *   whole height.
 * @property accentCorner How round the mark's two corners away from the edge are: nought keeps them square.
 * @property groupMinHeight The least height of a group's heading, where the table's `rowGroup` gives its rows one: the
 *   [rowMinHeight] unless given. A table whose rows are tall gives a lower one, so that the heading does not weigh as
 *   much as a row. The [cellVerticalPadding] stands over and under what it holds, as in a cell.
 */
@Immutable
public class DataTableStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val headerMinHeight: Dp = Dp.Unspecified,
    public val rowMinHeight: Dp = Dp.Unspecified,
    public val cellPadding: Dp = Dp.Unspecified,
    public val cellVerticalPadding: Dp = Dp.Unspecified,
    public val columnMinWidth: Dp = Dp.Unspecified,
    public val sortIconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val compactWidth: Dp = Dp.Unspecified,
    public val expander: DataTableExpander? = null,
    public val edgePadding: Dp = Dp.Unspecified,
    public val rowDash: DividerDash? = null,
    public val sortMark: DataTableSortMark? = null,
    public val sortArrowPlace: DataTableSortArrowPlace? = null,
    public val expanderChevron: DataTableChevron? = null,
    public val accentWidth: Dp = Dp.Unspecified,
    public val accentInset: Dp = Dp.Unspecified,
    public val accentCorner: Dp = Dp.Unspecified,
    public val groupMinHeight: Dp = Dp.Unspecified
) : PantrixStyle<DataTableStyle> {
    override fun merge(other: DataTableStyle?): DataTableStyle = if (other == null) {
        this
    } else {
        DataTableStyle(
            shape = other.shape.takeOrElse { shape },
            headerMinHeight = other.headerMinHeight.takeOrElse { headerMinHeight },
            rowMinHeight = other.rowMinHeight.takeOrElse { rowMinHeight },
            cellPadding = other.cellPadding.takeOrElse { cellPadding },
            cellVerticalPadding = other.cellVerticalPadding.takeOrElse { cellVerticalPadding },
            columnMinWidth = other.columnMinWidth.takeOrElse { columnMinWidth },
            sortIconSize = other.sortIconSize.takeOrElse { sortIconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            compactWidth = other.compactWidth.takeOrElse { compactWidth },
            expander = other.expander ?: expander,
            edgePadding = other.edgePadding.takeOrElse { edgePadding },
            rowDash = other.rowDash ?: rowDash,
            sortMark = other.sortMark ?: sortMark,
            sortArrowPlace = other.sortArrowPlace ?: sortArrowPlace,
            expanderChevron = other.expanderChevron ?: expanderChevron,
            accentWidth = other.accentWidth.takeOrElse { accentWidth },
            accentInset = other.accentInset.takeOrElse { accentInset },
            accentCorner = other.accentCorner.takeOrElse { accentCorner },
            groupMinHeight = other.groupMinHeight.takeOrElse { groupMinHeight }
        )
    }

    override fun scaled(scale: Float): DataTableStyle = if (scale == 1f) {
        this
    } else {
        DataTableStyle(
            shape = shape,
            headerMinHeight = headerMinHeight.scaledForDensity(scale),
            rowMinHeight = rowMinHeight.scaledForDensity(scale),
            cellPadding = cellPadding.scaledForDensity(scale),
            cellVerticalPadding = cellVerticalPadding.scaledForDensity(scale),
            columnMinWidth = columnMinWidth,
            sortIconSize = sortIconSize,
            borderWidth = borderWidth,
            compactWidth = compactWidth,
            expander = expander,
            edgePadding = edgePadding.scaledForDensity(scale),
            rowDash = rowDash,
            sortMark = sortMark,
            sortArrowPlace = sortArrowPlace,
            expanderChevron = expanderChevron,
            accentWidth = accentWidth,
            accentInset = accentInset,
            accentCorner = accentCorner,
            groupMinHeight = groupMinHeight.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is DataTableStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    private fun fields(): Array<Any?> = arrayOf(
        shape,
        headerMinHeight,
        rowMinHeight,
        cellPadding,
        cellVerticalPadding,
        columnMinWidth,
        sortIconSize,
        borderWidth,
        compactWidth,
        expander,
        edgePadding,
        rowDash,
        sortMark,
        sortArrowPlace,
        expanderChevron,
        accentWidth,
        accentInset,
        accentCorner,
        groupMinHeight
    )

    override fun toString(): String = "DataTableStyle(shape=$shape, headerMinHeight=$headerMinHeight, " +
        "rowMinHeight=$rowMinHeight, cellPadding=$cellPadding, cellVerticalPadding=$cellVerticalPadding, " +
        "columnMinWidth=$columnMinWidth, sortIconSize=$sortIconSize, borderWidth=$borderWidth, " +
        "compactWidth=$compactWidth, expander=$expander, edgePadding=$edgePadding, rowDash=$rowDash, " +
        "sortMark=$sortMark, sortArrowPlace=$sortArrowPlace, expanderChevron=$expanderChevron, " +
        "accentWidth=$accentWidth, accentInset=$accentInset, accentCorner=$accentCorner, " +
        "groupMinHeight=$groupMinHeight)"

    /** The data table's style key: `PantrixTheme.style(DataTableStyle)`. */
    public companion object : PantrixStyleKey<DataTableStyle>("dataTable") {
        override val preset: DataTableStyle = DataTableStyle(
            shape = ShapeRole.Medium,
            headerMinHeight = 56.dp,
            rowMinHeight = 52.dp,
            cellPadding = 16.dp,
            cellVerticalPadding = 8.dp,
            columnMinWidth = 96.dp,
            sortIconSize = IconSizeRole.Medium,
            borderWidth = 1.dp,
            compactWidth = 600.dp,
            expander = DataTableExpander.End,
            accentWidth = 3.dp,
            accentInset = 0.dp,
            accentCorner = 0.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): DataTableStyle? {
            return if (overrides.hasOverridesFor(name)) {
                DataTableStyle(
                    shape = overrides.shape("dataTable.shape"),
                    headerMinHeight = overrides.dimension("dataTable.headerMinHeight"),
                    rowMinHeight = overrides.dimension("dataTable.rowMinHeight"),
                    cellPadding = overrides.dimension("dataTable.cellPadding"),
                    cellVerticalPadding = overrides.dimension("dataTable.cellVerticalPadding"),
                    columnMinWidth = overrides.dimension("dataTable.columnMinWidth"),
                    sortIconSize = overrides.iconSize("dataTable.sortIconSize"),
                    borderWidth = overrides.dimension("dataTable.borderWidth"),
                    compactWidth = overrides.dimension("dataTable.compactWidth"),
                    edgePadding = overrides.dimension("dataTable.edgePadding"),
                    accentWidth = overrides.dimension("dataTable.accentWidth"),
                    accentInset = overrides.dimension("dataTable.accentInset"),
                    accentCorner = overrides.dimension("dataTable.accentCorner"),
                    groupMinHeight = overrides.dimension("dataTable.groupMinHeight")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixDataTable] is painted with, for a table that does not take the theme's colours: a colour that is
 * set is used, and one that is left out stays the theme's.
 *
 * ```
 * // The grey band a report's header usually has, written in what the theme pairs with it.
 * PantrixDataTable(…, colors = DataTableColors(headerContainer = PantrixTheme.colors.neutral.container))
 * ```
 *
 * A [container] or a [headerContainer] given here that is one of the theme's role colours brings the colour the
 * theme pairs with it, unless [content] or [headerContent] is given too. A fill no role has does not: what reads on
 * it is the caller's to give.
 *
 * @property container The fill behind the whole table. None unless given: a table stands on what is behind it, a
 *   card's surface or a page.
 * @property content What a cell is given for what it shows, where that gives no colour of its own, and what a row's
 *   own marks are drawn in: the chevron that opens it, the mark of a pointer over it. The theme's `textPrimary`, or
 *   on a fill that is not the table's, the colour that fill gives what stands on it.
 * @property headerContainer The fill behind the header. None unless given.
 * @property headerContent The headers' names and the sort arrow. The theme's `textSecondary` on the theme's own
 *   grounds, the colour paired with [headerContainer] where that is a role's, and [content] elsewhere.
 * @property stripe The fill behind every other row of a striped table: a faint share of [content] unless given.
 * @property selected The fill behind a chosen row: a faint share of the theme's `primary` on the theme's own
 *   grounds, and of [content] on a fill.
 * @property divider The lines between the rows and the columns, and the edge. The theme's `divider` on the theme's
 *   own grounds. On a fill, where that line would not read, a share of [content]: the edge a subtle button has.
 * @property sortedHeaderContent The name and the arrow of the column the rows are in the order of: [headerContent]
 *   unless given, as a design that marks the sorting column in its brand's colour gives it. A column with a tone keeps
 *   the colour the theme pairs with its fill.
 */
@Immutable
public data class DataTableColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val headerContainer: Color = Color.Unspecified,
    public val headerContent: Color = Color.Unspecified,
    public val stripe: Color = Color.Unspecified,
    public val selected: Color = Color.Unspecified,
    public val divider: Color = Color.Unspecified,
    public val sortedHeaderContent: Color = Color.Unspecified
)

/**
 * What a table is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property container The fill, or transparent where the table has none of its own.
 * @property ink What a row's own marks are drawn in: its chevron, the mark of a pointer and of a press.
 * @property quiet A record's labels in the list layout, and the word a table without rows says.
 * @property slots What a cell, the toolbar and the foot are given for what they hold: none on the theme's grounds,
 *   where a text and an icon have their own colours, and [ink] elsewhere and where the caller gave one.
 * @property header The fill behind the header, or transparent.
 * @property headerInk The headers' names and the sort arrow.
 * @property sortedHeaderInk The name and the arrow of a column the rows are in the order of.
 * @property ring The focus ring inside a row and a header: the theme's on the theme's grounds, and what is written
 *   on a fill.
 * @property headerRing The same inside the header, which may stand on a fill of its own.
 * @property cellFrame The frame round the chosen cell: the theme's primary colour on the theme's grounds, and what is
 *   written on a fill.
 */
@Immutable
internal data class DataTablePaint(
    val container: Color,
    val ink: Color,
    val quiet: Color,
    val slots: Color,
    val header: Color,
    val headerInk: Color,
    val stripe: Color,
    val selected: Color,
    val divider: Color,
    val ring: Color,
    val headerRing: Color,
    val cellFrame: Color,
    val sortedHeaderInk: Color
)

/** These colours with the theme's where one is not set: what a table is drawn in. */
@Composable
@ReadOnlyComposable
internal fun DataTableColors?.orTheme(): DataTablePaint {
    val theme = PantrixTheme.colors
    val own = this ?: DataTableColors()
    val around = LocalPantrixContentColor.current
    // A fill of its own covers what is behind it. Without one the table stands on that, and is written as what
    // stands there is.
    val filled = own.container.isSpecified
    val onAGround = (!filled || theme.isAGround(own.container)) && (filled || !around.isSpecified)
    val content = own.content.takeOrElse {
        val written = if (filled) theme.textPrimary else around.takeOrElse { theme.textPrimary }
        // The table has no fill unless it is given one: there is no usual fill for a given one to be.
        theme.contentOn(own.container, usual = Color.Unspecified, otherwise = written)
    }
    val themes = onAGround && !own.content.isSpecified
    val quiet = if (themes) theme.textSecondary else content
    val headerInk = own.headerInk(theme, quiet)
    // The header stands on the table's ground unless it has a band of its own.
    val banded = own.headerContainer.isSpecified
    val headerOnAGround = if (banded) theme.isAGround(own.headerContainer) else onAGround
    // The focus ring and the chosen cell's frame: the theme's on its grounds, and what is written on a fill.
    val marks = if (onAGround) theme.focusRing to theme.primary.color else content to content
    return DataTablePaint(
        container = own.container.takeOrElse { Color.Transparent },
        ink = content,
        quiet = quiet,
        slots = if (themes) Color.Unspecified else content,
        header = own.headerContainer.takeOrElse { Color.Transparent },
        headerInk = headerInk,
        stripe = own.stripe.takeOrElse { content.copy(alpha = content.alpha * STRIPE_SHARE) },
        selected = own.selected.takeOrElse {
            val tint = if (onAGround) theme.primary.color else content
            tint.copy(alpha = tint.alpha * SELECTED_SHARE)
        },
        // The theme draws its line for its own grounds. On a fill the line is told by what is written there.
        divider = own.divider.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() },
        ring = marks.first,
        headerRing = if (headerOnAGround) theme.focusRing else headerInk,
        cellFrame = marks.second,
        sortedHeaderInk = own.sortedHeaderContent.takeOrElse { headerInk }
    )
}

/** Whether [fill] is one of the theme's own grounds, which the theme's texts and lines are made for. */
private fun PantrixColors.isAGround(fill: Color): Boolean = fill == surface || fill == background

/**
 * What the headers' names are written in: the caller's colour, or else what is [quiet] on the table where the header
 * has no band of its own. On a band that is one of the theme's grounds they are the theme's second text, whatever
 * the table itself is written in: a white band on a table filled in the brand's colour is not written in white. On
 * a band that is a role's they are the colour the theme pairs with it.
 */
private fun DataTableColors.headerInk(
    theme: PantrixColors,
    quiet: Color
): Color = headerContent.takeOrElse {
    when {
        !headerContainer.isSpecified -> quiet
        theme.isAGround(headerContainer) -> theme.textSecondary
        else -> theme.contentOn(headerContainer, usual = Color.Unspecified, otherwise = quiet)
    }
}

/** How much of what is written on the table is laid behind every other row of a striped one. */
private const val STRIPE_SHARE = 0.04f

/** How much of the tint is laid behind a chosen row: enough to tell it, and little enough to read the row on. */
private const val SELECTED_SHARE = 0.1f
