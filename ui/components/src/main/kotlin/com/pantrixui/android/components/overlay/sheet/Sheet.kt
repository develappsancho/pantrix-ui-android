package com.pantrixui.android.components.overlay.sheet

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.WrittenOn
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.forSize
import com.pantrixui.android.components.elements.iconbutton.laidOutAsItsIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.overlay.common.bodyScroll
import com.pantrixui.android.components.overlay.common.keptWhileOpen
import com.pantrixui.android.components.overlay.common.lastWhileOpen
import com.pantrixui.android.components.overlay.modal.LocalModalReach
import com.pantrixui.android.components.overlay.modal.ModalHost
import com.pantrixui.android.components.overlay.modal.ModalPlacement
import com.pantrixui.android.components.overlay.modal.ModalPointer
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.toShadow
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * A panel over the app for a short task that belongs to the current screen: choosing how to sort, where to share, a
 * field or two, a list to pick from, the details of what was pressed.
 *
 * It lies along the [edge] it is given. Along the bottom edge it is as wide as the window up to the style's `maxWidth`
 * and as tall as what it holds, and a drag moves it. Along the end edge it is a side sheet: as tall as the window and
 * the style's `sideWidth` wide, with a button to close it, and a drag towards the edge closes it. It is modal either
 * way: nothing behind it takes a click, Tab never leaves it, and TalkBack stays inside it. It is shown while [visible]
 * is true and enters and leaves with the theme's motion; it never hides itself. Back, Escape, a click on the scrim, a
 * drag towards its edge and the side sheet's close button call [onDismissRequest] unless [dismissible] is false, and so
 * does a screen reader's dismiss action on a full-screen sheet, which can cover the scrim.
 *
 * The content spans the sheet's width, so the rows of a list reach its edges; give a form its own horizontal padding.
 * It scrolls under the title when the sheet is too short for it. A long list belongs in a `LazyColumn`, with
 * [scrollContent] off.
 *
 * **Close it to see it leave.** A sheet that has closed composes nothing, so leaving it in the tree with
 * `visible = false` is free, and it leaves with the theme's motion. An open one that is taken out of the composition
 * is gone without it, and that is all it costs: its window closes with it.
 *
 * @param visible whether the sheet is shown. It enters and leaves with the theme's motion.
 * @param onDismissRequest called for back, Escape, a click on the scrim, a drag towards the edge and the side sheet's
 *   close button while [dismissible]. The sheet stays until [visible] is false.
 * @param modifier applied to the sheet itself. The strip of scrim kept clear beside it is no part of it.
 * @param title what the sheet is for, as a short label: "Sort by". It is announced when the sheet appears and is its
 *   heading. Null or blank for none: no line is kept for it, the content starts under the handle, and a screen
 *   reader announces no name when the sheet appears. A side sheet's close button still stands at its top.
 * @param edge the edge of the window the sheet lies along: the bottom, the end, the start, or by the window's width
 *   ([SheetEdge.Adaptive]), full screen from the bottom in a narrow one. [halfOpen], [fullScreen], [coverStatusBar] and
 *   [overscrollMovesSheet] count for an adaptive sheet where it comes from the bottom.
 * @param dismissible whether back, Escape, a click on the scrim, a drag towards the edge, the side sheet's close
 *   button and a screen reader's dismiss action ask to close. Turn it off only when a control in [content] must close
 *   the sheet.
 * @param halfOpen whether the sheet first opens half open, its top at the middle of the window, when what it holds is
 *   taller than that. A drag up opens it fully, and so does focus moving into it; a drag down from half open closes
 *   it. Along the bottom edge only.
 * @param fullScreen whether the fully open sheet is as tall as the window under the status bar however short its
 *   content, with no scrim above it. Like every sheet along the bottom edge it reaches the window's bottom edge, under
 *   the system's navigation bar, and keeps what it holds above that bar. Along the bottom edge only.
 * @param coverStatusBar whether a [fullScreen] sheet reaches under the status bar too, fully open as tall as the whole
 *   window. Its top corners square off as it slides under the bar, its handle and title stay below the bar, and the
 *   bar's icons turn to read against the sheet where it is as wide as the window. Along the bottom edge and with
 *   [fullScreen] only.
 * @param overscrollMovesSheet whether a drag down on content that is already at its top goes on to move the sheet
 *   down: to half open, then closed. Turn it off for a list that should only scroll; the handle and the title still
 *   drag the sheet, and a drag up on the content still opens a half-open sheet. Along the bottom edge only.
 * @param scrollContent whether the sheet puts [content] in a scroll area under the title. Turn it off for content that
 *   scrolls itself, such as a `LazyColumn`, which cannot sit in a scroll area: [content] then gets the height left
 *   under the title, and its scrolling still opens a half-open sheet and moves the sheet down past its top. Give a
 *   `LazyColumn` `Modifier.fillMaxWidth()`: a list is only as wide as the rows on screen, and a drag beside them
 *   would not scroll it.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours. Only the ones it sets change; the rest stay the theme's.
 * @param tagKey a locale-independent key for automation: the sheet's tag is `Sheet_<tagKey>`, on the sheet as it is
 *   drawn, and the side sheet's close button is `SheetClose_<tagKey>`.
 * @param content what the sheet holds, under the title.
 */
@PantrixComponent(
    name = "Sheet",
    category = "overlay",
    description = "A panel for a short task over the app: along the bottom edge, where a drag moves it, or along the " +
        "end edge as a side sheet; modal until it closes.",
    keywords = ["bottom sheet", "side sheet", "drawer", "action sheet", "modal panel", "half sheet"]
)
@PantrixExample(
    title = "Choose how to sort",
    code = """
PantrixSheet(
    visible = sorting,
    onDismissRequest = { sorting = false },
    title = stringResource(R.string.sort_by),
    tagKey = "sort_by"
) {
    PantrixRadioGroup(
        options = sortOptions,
        selected = sort,
        onSelect = {
            sort = it
            sorting = false
        },
        modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
        tagKey = "sort"
    )
}
"""
)
@PantrixExample(
    title = "A form in a side sheet",
    code = """
PantrixSheet(
    visible = editing,
    onDismissRequest = { editing = false },
    title = stringResource(R.string.edit_profile),
    edge = SheetEdge.End,
    tagKey = "edit_profile"
) {
    Column(
        modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
    ) {
        PantrixTextField(state = name, label = stringResource(R.string.name), tagKey = "name")
        PantrixButton(text = stringResource(R.string.save), onClick = onSave, tagKey = "save")
    }
}
"""
)
@PantrixExample(
    title = "A long list that opens half open and only scrolls",
    code = """
PantrixSheet(
    visible = choosingCountry,
    onDismissRequest = { choosingCountry = false },
    title = stringResource(R.string.country),
    halfOpen = true,
    fullScreen = true,
    overscrollMovesSheet = false,
    scrollContent = false,
    tagKey = "country"
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = PantrixTheme.spacing.lg)
    ) {
        items(countries, key = { it.code }) { country ->
            CountryRow(country = country, onClick = { onCountry(country) })
        }
    }
}
"""
)
@Composable
public fun PantrixSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    edge: SheetEdge = SheetEdge.Bottom,
    dismissible: Boolean = true,
    halfOpen: Boolean = false,
    fullScreen: Boolean = false,
    coverStatusBar: Boolean = false,
    overscrollMovesSheet: Boolean = true,
    scrollContent: Boolean = true,
    style: SheetStyle? = null,
    colors: SheetColors? = null,
    tagKey: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    PantrixSheet(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = title,
        modifier = modifier,
        edge = edge,
        dismissible = dismissible,
        halfOpen = halfOpen,
        fullScreen = fullScreen,
        coverStatusBar = coverStatusBar,
        overscrollMovesSheet = overscrollMovesSheet,
        scrollContent = scrollContent,
        style = style,
        colors = colors,
        tagKey = tagKey,
        paneTitle = title,
        content = content
    )
}

/**
 * [PantrixSheet], with [paneTitle] the name a screen reader announces when it appears, which needs no [title] on show:
 * what a control opens in a sheet of its own with nothing over what it holds, as a date picker's panel does.
 *
 * A control that shows what it would show beside itself in a sheet instead, a menu or a popover in a narrow window,
 * names the sheet as itself ([component]: its tag is `<component>_<tagKey>`). Such a sheet is the control's overlay and
 * reports nothing of its own: the control reports its opening and its closing as it does beside itself.
 */
@Composable
internal fun PantrixSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String?,
    modifier: Modifier = Modifier,
    edge: SheetEdge = SheetEdge.Bottom,
    dismissible: Boolean = true,
    halfOpen: Boolean = false,
    fullScreen: Boolean = false,
    coverStatusBar: Boolean = false,
    overscrollMovesSheet: Boolean = true,
    scrollContent: Boolean = true,
    style: SheetStyle? = null,
    colors: SheetColors? = null,
    tagKey: String? = null,
    paneTitle: String?,
    component: String = COMPONENT,
    titleTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val resolved = PantrixTheme.style(SheetStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag(component, tagKey = tagKey)
    val closeTag = rememberPantrixTestTag("SheetClose", tagKey = tagKey)
    val report = sheetReport(tag, visible, reported = component == COMPONENT)
    // A sheet leaves as it was last asked for: a caller that uses one sheet for several things and forgets which it was
    // as it closes would see it change its edge on the way out.
    val asked = lastWhileOpen(visible, Asked(edge, halfOpen, fullScreen))
    // An adaptive sheet takes its edge as it opens, and fills the window from the bottom.
    val shown = asked.edge.shownAs(visible)
    val traits = sheetTraits(
        edge = shown,
        dismissible = dismissible,
        halfOpen = asked.halfOpen,
        fullScreen = asked.fullScreen || (asked.edge == SheetEdge.Adaptive && shown == SheetEdge.Bottom),
        coverStatusBar = coverStatusBar,
        overscrollMovesSheet = overscrollMovesSheet,
        scrollContent = scrollContent
    )
    val dismiss: (via: String) -> Unit = { via ->
        report("dismiss", via)
        onDismissRequest()
    }
    val pointer = remember { ModalPointer() }
    val drag = rememberSheetDragState(
        visible = visible,
        edge = shown,
        pointer = pointer,
        halfOpen = traits.halfOpen,
        dismissible = dismissible,
        overscrollMovesSheet = overscrollMovesSheet,
        onDismiss = { dismiss("drag") }
    )
    // The strip of scrim kept clear: above a sheet along the bottom edge, unless it fills the window, and at the start
    // of one along the end edge.
    val margin = if (traits.fullScreen) 0.dp else resolved.margin

    ModalHost(
        visible = visible,
        onDismissRequest = { dismissal -> dismiss(dismissal.name.lowercase()) },
        scrimColor = paint.scrim,
        placement = traits.placement,
        margin = traits.stripOf(margin),
        dismissOnScrimClick = dismissible,
        dismissOnBack = dismissible,
        paneTitle = paneTitle?.takeIf { it.isNotBlank() },
        modifier = modifier.pantrixTestTag(tag).checkedAsASheet(paint, title, paneTitle),
        frameModifier = Modifier.sheetPlacement(drag, shown, margin),
        pointer = pointer
    ) {
        SheetSurface(
            title = title,
            titleTrailing = titleTrailing,
            style = resolved,
            colors = paint,
            traits = traits,
            drag = drag,
            onClose = { dismiss("close") }.takeIf { traits.closeButton },
            onScreenReaderDismiss = { dismiss("back") }.takeIf { traits.ownDismissAction },
            closeTag = closeTag,
            content = content
        )
    }
}

/**
 * What a sheet was asked to be, once what does not apply along its edge has been set aside: a side sheet is never half
 * open, full screen or under the status bar, and only a side sheet has a close button.
 *
 * @property draggable whether a drag can do something: close the sheet, or move it between half open and fully open.
 * @property halfOpen whether a sheet along the bottom edge may first open half open.
 * @property fullScreen whether a sheet along the bottom edge is as tall as the window under the status bar.
 * @property underStatusBar whether a full-screen sheet reaches under the status bar too.
 * @property closeButton whether the sheet has a button to close it: a side sheet that may be closed.
 * @property ownDismissAction whether the sheet offers a screen reader's dismiss action itself: fully open, a
 *   full-screen sheet can cover the scrim, and the scrim's close action with it.
 */
@Immutable
internal data class SheetTraits(
    val edge: SheetEdge,
    val draggable: Boolean,
    val halfOpen: Boolean,
    val fullScreen: Boolean,
    val underStatusBar: Boolean,
    val overscrollMovesSheet: Boolean,
    val scrollContent: Boolean,
    val closeButton: Boolean,
    val ownDismissAction: Boolean
) {
    val bottom: Boolean get() = edge == SheetEdge.Bottom

    /** Whether the sheet is as tall as its window, however short what it holds is. */
    val fillsTheHeight: Boolean get() = !bottom || fullScreen

    /** Whether the sheet lies along the start edge, where a drag towards it is against the end's way. */
    val atStart: Boolean get() = edge == SheetEdge.Start

    val placement: ModalPlacement
        get() = when {
            atStart -> ModalPlacement.Start
            !bottom -> ModalPlacement.End
            underStatusBar -> ModalPlacement.BottomUnderStatusBar
            else -> ModalPlacement.Bottom
        }

    /**
     * The insets the sheet's surface reaches under along the edges it meets, the keyboard among them along the bottom
     * one: what it holds stays clear of them.
     */
    val reachedInsets: WindowInsetsSides
        get() = when {
            bottom -> WindowInsetsSides.Bottom
            atStart -> WindowInsetsSides.Start + WindowInsetsSides.Vertical
            else -> WindowInsetsSides.End + WindowInsetsSides.Vertical
        }

    /**
     * The strip of scrim of [strip] kept clear beside the sheet: above it along the bottom edge, on the side away from
     * its edge else.
     */
    fun stripOf(strip: Dp): PaddingValues = when {
        bottom -> PaddingValues(top = strip)
        atStart -> PaddingValues(end = strip)
        else -> PaddingValues(start = strip)
    }
}

/**
 * The height of the status bar a sheet reaches under, in pixels, and 0 for one that never does. Nearing the top, a
 * sheet that fills the whole window slides under the bar: its header keeps clear of it, its top corners square off,
 * and the bar's icons turn to read against it. One that keeps to the lower half of a fold, or to a frame, never
 * reaches the bar.
 */
@Composable
private fun statusBarInset(traits: SheetTraits): Int {
    val reachesTheBar = traits.underStatusBar && LocalModalReach.current.top
    return if (reachesTheBar) WindowInsets.safeDrawing.getTop(LocalDensity.current) else 0
}

/**
 * The edge a sheet asked to lie along so lies along while it is [visible] and while it leaves: as it was asked, or
 * where it was asked to be [SheetEdge.Adaptive], by its window as it was when it opened.
 */
@Composable
private fun SheetEdge.shownAs(visible: Boolean): SheetEdge {
    val asItOpened = keptWhileOpen(visible, inThisWindow())
    return if (this == SheetEdge.Adaptive) asItOpened else this
}

/** This edge as a sheet shown now lies along it: an adaptive one by the width class of its window. */
@Composable
private fun SheetEdge.inThisWindow(): SheetEdge {
    if (this != SheetEdge.Adaptive) return this
    val compact = rememberOverlayWindow().window.widthClass == WindowWidthClass.Compact
    return if (compact) SheetEdge.Bottom else SheetEdge.End
}

/**
 * What tells the theme's analytics what the sheet does: that it opened, which it tells as the sheet becomes [visible],
 * or that it was asked to close and by what, `via`. A sheet that is not [reported], another control's overlay, tells
 * nothing.
 */
@Composable
private fun sheetReport(
    tag: String?,
    visible: Boolean,
    reported: Boolean
): (action: String, via: String?) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val report: (action: String, via: String?) -> Unit = { action, via ->
        val event = PantrixUiEvent(
            component = COMPONENT,
            action = action,
            testTag = tag,
            screen = screen,
            props = if (via == null) emptyMap() else mapOf("via" to via)
        )
        if (reported) analytics.track(event)
    }
    LaunchedEffect(visible) {
        if (visible) report("open", null)
    }
    return report
}

/** What a sheet along [edge] is, of what it was asked to be. */
internal fun sheetTraits(
    edge: SheetEdge,
    dismissible: Boolean,
    halfOpen: Boolean = false,
    fullScreen: Boolean = false,
    coverStatusBar: Boolean = false,
    overscrollMovesSheet: Boolean = true,
    scrollContent: Boolean = true
): SheetTraits {
    val bottom = edge == SheetEdge.Bottom
    return SheetTraits(
        edge = edge,
        draggable = dismissible || (bottom && halfOpen),
        halfOpen = bottom && halfOpen,
        fullScreen = bottom && fullScreen,
        underStatusBar = bottom && fullScreen && coverStatusBar,
        overscrollMovesSheet = overscrollMovesSheet,
        scrollContent = scrollContent,
        closeButton = !bottom && dismissible,
        ownDismissAction = bottom && fullScreen && dismissible
    )
}

/**
 * The sheet itself, without the window it is shown in: the surface that a drag moves, and on it the header and what
 * the sheet holds.
 */
@Composable
internal fun SheetSurface(
    title: String?,
    style: SheetStyle,
    colors: SheetColors,
    traits: SheetTraits,
    drag: SheetDragState,
    onClose: (() -> Unit)?,
    onScreenReaderDismiss: (() -> Unit)?,
    closeTag: String?,
    titleTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val bottom = traits.bottom
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    // The drag state outlives an opening; once the sheet has left, the next opening starts at its first stop.
    DisposableEffect(drag) { onDispose { drag.reset() } }
    val topInset = statusBarInset(traits)
    val cornerScale by remember(drag, topInset) {
        derivedStateOf { if (topInset > 0) topCornerScale(drag.offset, topInset) else 1f }
    }
    val underBar by remember(drag, topInset) { derivedStateOf { statusBarOverlap(drag.offset, topInset) > 0 } }
    // How wide the sheet is in its window: a bar's icons are chosen by the sheet's fill only where they stand on it.
    val widths = remember { mutableStateOf(SheetWidths.Unknown) }
    SheetBarGrounds(
        container = colors.container,
        bottom = bottom,
        underStatusBar = underBar,
        widths = widths,
        strip = style.margin
    )
    PantrixSurface(
        modifier = Modifier
            .widthIn(max = if (bottom) style.maxWidth else style.sideWidth)
            .fillMaxWidth()
            .thenIf(condition = traits.fillsTheHeight) { fillMaxHeight() }
            .sheetWidths(into = widths)
            .sheetGestures(drag, traits, rightToLeft)
            .sheetActions(drag, scope, onDismiss = onScreenReaderDismiss)
            // Focus moving into a half-open sheet, from Tab or a text field, opens it fully.
            .onFocusChanged { if (it.hasFocus && drag.stop == SheetStop.Half) scope.launch { drag.expand() } },
        color = colors.container,
        shape = style.shape.toShape().forSheetAlong(traits.edge, cornerScale),
        elevation = if (style.shadow == ShadowSpec.Unspecified) style.elevation else 0.dp,
        shadow = style.shadow.toShadow()
    ) {
        Column(
            modifier = Modifier
                .thenIf(condition = traits.fillsTheHeight) { fillMaxHeight() }
                .windowInsetsPadding(WindowInsets.safeDrawing.only(traits.reachedInsets))
        ) {
            SheetHeader(
                title = title,
                titleTrailing = titleTrailing,
                style = style,
                colors = colors,
                handle = bottom && traits.draggable,
                onClose = onClose,
                closeTag = closeTag,
                modifier = Modifier
                    // Where the content must not move the sheet down, the header still does.
                    .sheetDraggable(
                        state = drag,
                        edge = traits.edge,
                        rightToLeft = rightToLeft,
                        enabled = bottom && traits.draggable && !traits.overscrollMovesSheet
                    )
                    .thenIf(traits.underStatusBar) { statusBarClearance { statusBarOverlap(drag.offset, topInset) } }
            )
            SheetBody(colors, scroll = traits.scrollContent, fill = traits.fillsTheHeight, content = content)
        }
    }
}

/**
 * Lets a drag move the sheet. Along the bottom edge what scrolls inside moves it too, up before the content scrolls and
 * down past its top; a drag on the sheet itself moves it anywhere on it, unless the content must not move it down:
 * then only the header does. Along the end edge a drag anywhere on it moves it towards that edge.
 */
private fun Modifier.sheetGestures(
    drag: SheetDragState,
    traits: SheetTraits,
    rightToLeft: Boolean
): Modifier = this
    .sheetNestedScroll(drag, enabled = traits.bottom && traits.draggable)
    .sheetDraggable(
        state = drag,
        edge = traits.edge,
        rightToLeft = rightToLeft,
        enabled = traits.draggable && (!traits.bottom || traits.overscrollMovesSheet)
    )

/**
 * The top of the sheet: the drag handle of a sheet a drag can move, the title, and the close button of a side sheet.
 * A [title] that is null or blank keeps no line: the close button alone stands on it, and with no close button there
 * is none, the content starting under the handle, or at the room a title's line would have stood at.
 *
 * The title stands at the sheet's padding from the start, the style's `horizontalPadding`, and the close icon ends at
 * the same padding from the end, on the title's line. The button around the icon is larger than the icon, by its own
 * container and by the touch target: laid out as it is, it would push the icon in from the end and the title down from
 * the top.
 */
@Composable
internal fun SheetHeader(
    title: String?,
    style: SheetStyle,
    colors: SheetColors,
    handle: Boolean,
    onClose: (() -> Unit)?,
    closeTag: String?,
    modifier: Modifier = Modifier,
    titleTrailing: (@Composable () -> Unit)? = null
) {
    val spacing = PantrixTheme.spacing
    val sides = style.horizontalPadding.takeOrElse { spacing.lg }
    val named = title?.takeIf { it.isNotBlank() }
    Column(modifier.fillMaxWidth()) {
        if (handle) DragHandle(style = style, color = colors.handle)
        // With no line here and no handle, the content stands at the sheet's padding from its top, as a title would.
        if (named == null && onClose == null && !handle) Spacer(Modifier.height(spacing.lg - spacing.sm))
        if (named == null && onClose == null) return@Column
        Row(
            modifier = Modifier.padding(top = if (handle) spacing.sm else spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (named != null) {
                PantrixText(
                    text = named,
                    modifier = Modifier.weight(1f).padding(horizontal = sides),
                    style = PantrixTheme.typography.title,
                    color = colors.title,
                    role = TextRole.Heading(level = TITLE_HEADING_LEVEL)
                )
                // What the title's line holds at its end, in the title's type and colour, and read after it.
                titleTrailing?.let { end ->
                    Box(Modifier.padding(end = if (onClose != null) spacing.sm else sides)) {
                        ProvidePantrixContentColor(colors.title) {
                            ProvidePantrixTextStyle(PantrixTheme.typography.title, end)
                        }
                    }
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
            if (onClose != null) {
                SheetCloseButton(style, colors, onClose, closeTag, Modifier.padding(end = sides))
            }
        }
    }
}

/**
 * What closes a side sheet: the cross, laid out as large as its icon, or where the style has a `closeButtonShape` an
 * outlined button of that shape with the cross in it, laid out as large as it is drawn. What is seen of it ends where
 * the header does, and the rest of the room a finger needs hangs over what is around it.
 */
@Composable
private fun SheetCloseButton(
    style: SheetStyle,
    colors: SheetColors,
    onClose: () -> Unit,
    tag: String?,
    modifier: Modifier
) {
    val button = PantrixTheme.style(IconButtonStyle)
    val sizes = button.forSize(CloseButtonSize)
    val outlined = style.closeButtonShape != ShapeSpec.Unspecified
    IconOnlyButton(
        imageVector = PantrixIcons.Close,
        contentDescription = PantrixTheme.strings.close,
        onClick = onClose,
        modifier = modifier.laidOutAsItsIcon(if (outlined) sizes.size else sizes.iconSize.toDp()),
        variant = if (outlined) ButtonVariant.Outline else ButtonVariant.Text,
        size = CloseButtonSize,
        enabled = true,
        shape = if (outlined) style.closeButtonShape.toShape() else PantrixTheme.shapes.full,
        colors = ButtonColors(
            container = if (outlined) colors.closeContainer else Color.Transparent,
            content = colors.closeIcon,
            border = if (outlined) colors.closeBorder else Color.Unspecified
        ),
        // The sheet's own name for it: a press is reported under it, as automation finds the button by it.
        tag = tag,
        touchTarget = PantrixTheme.platform.minTouchTarget,
        interactionSource = null,
        insetRing = false,
        style = button
    )
}

/**
 * What the sheet holds, under the header: in a scroll area of the sheet's own, so that the title stays in view in a
 * short sheet, or with the height left under the title for content that scrolls itself, which a scroll area would
 * take away. Either way it is as wide as the sheet whatever its own width: a drag beside short rows reaches it. What
 * gives no colour of its own is written in what [colors] pair with the sheet's fill.
 */
@Composable
private fun ColumnScope.SheetBody(
    colors: SheetColors,
    scroll: Boolean,
    fill: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = fill)
            .padding(top = spacing.sm)
            .thenIf(condition = scroll) {
                // Under what it holds there is room already.
                bodyScroll(rememberScrollState(), atFoot = false).padding(bottom = spacing.lg)
            }
    ) {
        WrittenOn(colors.container, colors.content) { content() }
    }
}

/** How a sheet was asked to lie: along its [edge], half open at first, and over the whole window. */
@Immutable
private data class Asked(
    val edge: SheetEdge,
    val halfOpen: Boolean,
    val fullScreen: Boolean
)

/**
 * A pill that says the sheet can be dragged. It is decorative: a screen reader uses the scrim and the sheet's own
 * actions.
 */
@Composable
private fun DragHandle(
    style: SheetStyle,
    color: Color
) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = style.handlePadding),
        contentAlignment = Alignment.Center
    ) {
        // Drawn, and not given a background in a shape: that would make a node of it for a screen reader to find.
        Box(
            Modifier.size(width = style.handleWidth, height = style.handleHeight).drawBehind {
                drawRoundRect(color, cornerRadius = CornerRadius(size.minDimension / 2))
            }
        )
    }
}

/**
 * What a screen reader does where a finger drags. It cannot drag: it opens a half-open sheet fully, and brings it
 * back, with these actions. And fully open, a full-screen sheet can cover the whole scrim, where a screen reader
 * skips a covered node and the scrim's close action with it: the sheet offers [onDismiss] itself.
 */
private fun Modifier.sheetActions(
    drag: SheetDragState,
    scope: CoroutineScope,
    onDismiss: (() -> Unit)?
): Modifier {
    val halfOpenNow = drag.hasHalfStop && drag.stop == SheetStop.Half
    val collapsible = drag.hasHalfStop && drag.stop == SheetStop.Full
    return semantics {
        if (halfOpenNow) {
            expand {
                scope.launch { drag.expand() }
                true
            }
        }
        if (collapsible) {
            collapse {
                scope.launch { drag.collapse() }
                true
            }
        }
        if (onDismiss != null) {
            dismiss {
                onDismiss()
                true
            }
        }
    }
}

/** The size of a side sheet's close button. The room its icon is laid out in is that size's icon. */
private val CloseButtonSize = ButtonSize.Medium

/** A sheet's title is the heading of what it holds, one level under a page's own. */
private const val TITLE_HEADING_LEVEL = 2

/** The name a sheet's tags and its events carry. */
private const val COMPONENT = "Sheet"

/** Tells the theme's diagnostics what a sheet is called and read by: its name, and its title on its container. */
private fun Modifier.checkedAsASheet(
    paint: SheetColors,
    title: String?,
    paneTitle: String?
): Modifier = checkName("Sheet", paneTitle ?: title).checkContrast("Sheet") {
    listOfNotNull(
        ContrastPair("title on container", paint.title, paint.container, ContrastNeed.Text).takeIf { title != null }
    )
}
