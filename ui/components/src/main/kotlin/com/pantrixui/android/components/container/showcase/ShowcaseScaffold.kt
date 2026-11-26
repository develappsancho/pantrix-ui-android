package com.pantrixui.android.components.container.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.common.FirstPane
import com.pantrixui.android.components.container.common.Scoped
import com.pantrixui.android.components.container.common.ScreenShown
import com.pantrixui.android.components.container.common.Span
import com.pantrixui.android.components.container.common.clearStrip
import com.pantrixui.android.components.container.common.twoPaneSpans
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberFoldsInNode
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/** The component's name, in its tags and its events. */
internal const val SHOWCASE_COMPONENT = "ShowcaseScaffold"

/**
 * A screen that stands outside the app's shell: sign in, sign up, a password reset, an invitation, a welcome, a page
 * not found. A showcase stands on one side, a picture, a quote or slides, and the form on the other; in a narrow room
 * only the form is left.
 *
 * - **Showcase.** [showcase] stands beside the form once the scaffold is as wide as [showcaseFrom], Expanded by
 *   default, on the side [showcaseSide] says. Narrower, it is not composed at all: its slides do not turn and its
 *   pictures are not loaded. The scaffold goes by its own width, not the window's. [showcaseBackground] fills the
 *   showcase to its edges, a picture or a gradient, under the system's bars, while what [showcase] holds keeps clear
 *   of them; [scrim] shades the background under what is written on it. The showcase is drawn in its own colours.
 * - **Form.** [content] is the form, no wider than the style's form width, in the middle of its side. [header] stands
 *   above it, a heading, and [footer] under it, a way to sign up instead. [formLayout] puts the header, the form and
 *   the footer together in the middle of the side's height, or apart: the header at the top and the footer at the
 *   foot.
 * - **Bars.** [topBar] is a row across the top of the form's side, a logo at its start and a language at its end;
 *   [bottomBar] is a row across its foot, a line of copyright. They stay where they are as the form scrolls between
 *   them. Where the showcase is not shown, a line parts each bar from the form; a bar with nothing in it takes no
 *   room. The bars and the form's parts are each told whether the showcase is shown, so that the logo the showcase
 *   carries in a wide window can stand in the top bar of a narrow one.
 * - **Frame.** With [ShowcaseFrame.Adaptive], from the Large class on, the scaffold is a card in the middle of the
 *   window, no wider and no taller than its style says, on its [backdrop]; a card with no showcase is the form's
 *   width and as tall as what it holds. Narrower, and with [ShowcaseFrame.Edge] at every width, it reaches the
 *   window's edges.
 * - **Folds.** Where a fold upright divides the room, a device held like a book, the showcase is in one half and the
 *   form in the other, and they meet at the fold. A fold across the room, a device on a table, leaves only the form.
 * - **Room.** The scaffold keeps clear of the system's bars and the display's cut-out itself, as [windowInsets] says:
 *   it stands outside the app's shell, where nothing else does. Only the form's side scrolls; it ends above the
 *   keyboard, and a field that takes the focus is brought into view.
 * - **What it remembers.** The form and the showcase are each composed in one place whatever the layout: what they
 *   remember, a typed address or a slide's place, stays as the room changes, a phone turned on its side or a window
 *   widened into a card. A showcase a narrow room hides forgets, as it is not composed there.
 * - **TalkBack and focus.** The form is read first, and takes the focus first, wherever the showcase stands; the
 *   showcase is read after it, as one group. The [title] is the screen's name as it comes into view, which TalkBack
 *   says. It is not drawn: the form has its own heading.
 * - **Reported shown.** A scaffold with a [tagKey] reports a `show` event to the theme's analytics each time it comes
 *   into the composition.
 * - **Automation.** The scaffold is tagged `ShowcaseScaffold_<tagKey>`, its sides `ShowcaseScaffold_<tagKey>.Pane_form`
 *   and `ShowcaseScaffold_<tagKey>.Pane_showcase`. What the app puts in it stands in `TestScope(tagKey)`: a button
 *   tagged `sign_in` there is `sign_in.Button_sign_in` on a scaffold keyed `sign_in`.
 * - **Reading direction.** The start and the end are the language's: [ShowcaseSide.Start] is on the right where the
 *   language is read from right to left.
 *
 * The scaffold takes the room it is given, which is to be bounded both ways: the window, or `Modifier.fillMaxSize()`.
 *
 * @param modifier the scaffold's modifier.
 * @param showcase what stands beside the form in a wide room: a quote, a picture's caption, slides. Null for a screen
 *   with only its form.
 * @param showcaseBackground what fills the showcase to its edges, under what it holds: a picture or a gradient.
 * @param title the screen's name for TalkBack. Not drawn.
 * @param topBar the row across the top of the form's side: a logo, a language, a way back.
 * @param header what stands above the form: a heading.
 * @param footer what stands under the form: another way in, as signing up instead.
 * @param bottomBar the row across the foot of the form's side: a line of copyright, the terms.
 * @param backdrop what the card stands on in a wide window, with [ShowcaseFrame.Adaptive]: a picture or a gradient.
 * @param showcaseSide which side the showcase stands on: the start or the end.
 * @param showcaseFrom the narrowest class of width the showcase is shown in.
 * @param frame whether the scaffold is a card on its backdrop in a wide window, or reaches the window's edges.
 * @param formLayout whether the header, the form and the footer stand together or apart.
 * @param scrim what shades the showcase's background, so that what is written on it reads.
 * @param windowInsets what the scaffold keeps clear of: the system's bars and the display's cut-out by default.
 * @param colors what the scaffold is painted with, over the theme's.
 * @param style the scaffold's geometry, over the theme's.
 * @param tagKey the screen's automation key, the same in every language: what the scaffold and its sides are tagged
 *   by, the [TestScope][com.pantrixui.android.foundation.testing.TestScope] of what it holds, and the screen its
 *   `show` event is of.
 * @param content the form, in a column.
 */
@PantrixComponent(
    name = "ShowcaseScaffold",
    category = "container",
    description = "A screen outside the app's shell, sign in or sign up: a showcase on one side and the form on " +
        "the other, only the form in a narrow room.",
    keywords = ["sign in", "login", "sign up", "auth screen", "onboarding", "split screen", "marketing"]
)
@PantrixExample(
    title = "Sign in beside a quote",
    code = """
PantrixShowcaseScaffold(
    showcase = { Testimonial(quote) },
    title = stringResource(R.string.sign_in),
    topBar = {
        if (!showcaseShown) AppLogo()
        Spacer(Modifier.weight(1f))
        LanguageMenu(language, onLanguageChange)
    },
    footer = { SignUpInstead(onSignUp) },
    bottomBar = { if (!showcaseShown) Copyright() },
    tagKey = "sign_in"
) {
    SignInForm(form, onSignIn)
}
"""
)
@PantrixExample(
    title = "A card on a picture, the showcase at the end",
    code = """
PantrixShowcaseScaffold(
    showcase = { Highlights(features) },
    showcaseBackground = { Image(painterResource(R.drawable.mountains), null, contentScale = ContentScale.Crop) },
    backdrop = { Image(painterResource(R.drawable.mountains), null, contentScale = ContentScale.Crop) },
    showcaseSide = ShowcaseSide.End,
    scrim = ShowcaseScrim.Bottom,
    tagKey = "sign_up"
) {
    SignUpForm(form, onSignUp)
}
"""
)
@Composable
public fun PantrixShowcaseScaffold(
    modifier: Modifier = Modifier,
    showcase: (@Composable BoxScope.() -> Unit)? = null,
    showcaseBackground: (@Composable BoxScope.() -> Unit)? = null,
    title: String? = null,
    topBar: (@Composable ShowcaseBarScope.() -> Unit)? = null,
    header: (@Composable ShowcaseScaffoldScope.() -> Unit)? = null,
    footer: (@Composable ShowcaseScaffoldScope.() -> Unit)? = null,
    bottomBar: (@Composable ShowcaseBarScope.() -> Unit)? = null,
    backdrop: (@Composable BoxScope.() -> Unit)? = null,
    showcaseSide: ShowcaseSide = ShowcaseSide.Start,
    showcaseFrom: WindowWidthClass = WindowWidthClass.Expanded,
    frame: ShowcaseFrame = ShowcaseFrame.Adaptive,
    formLayout: ShowcaseFormLayout = ShowcaseFormLayout.Centered,
    scrim: ShowcaseScrim = ShowcaseScrim.None,
    windowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    colors: ShowcaseScaffoldColors? = null,
    style: ShowcaseScaffoldStyle? = null,
    tagKey: String? = null,
    content: @Composable ShowcaseScaffoldScope.() -> Unit
) {
    val tag = rememberPantrixTestTag(SHOWCASE_COMPONENT, tagKey = tagKey)
    ScreenShown(SHOWCASE_COMPONENT, tagKey = tagKey, tag = tag, outer = LocalTestScope.current)
    val parts = ShowcaseParts(
        showcase = showcase,
        showcaseBackground = showcaseBackground,
        topBar = topBar,
        header = header,
        footer = footer,
        bottomBar = bottomBar,
        backdrop = backdrop,
        showcaseSide = showcaseSide,
        formLayout = formLayout,
        scrim = scrim,
        style = PantrixTheme.style(ShowcaseScaffoldStyle, style),
        colors = colors.orTheme(),
        tagKey = tagKey,
        formTag = rememberPartTestTag(tag, tagKey, part = "Pane", key = "form"),
        showcaseTag = rememberPartTestTag(tag, tagKey, part = "Pane", key = "showcase"),
        topBarTag = rememberPartTestTag(tag, tagKey, part = "Bar", key = "top"),
        bottomBarTag = rememberPartTestTag(tag, tagKey, part = "Bar", key = "bottom"),
        content = content
    )
    val breakpoints = PantrixTheme.window.breakpoints
    val folds = rememberFoldsInNode()
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(folds.modifier)
            .pantrixTestTag(tag)
            .semantics {
                // The form and the showcase are read in the order this group gives them, not by where they stand.
                isTraversalGroup = true
                if (title != null) paneTitle = title
            }
    ) {
        val widthClass = breakpoints.widthClassOf(maxWidth)
        val fold = folds.separatingFold
        val book = fold?.orientation == FoldOrientation.Vertical
        val shown = showcase != null && fold?.orientation != FoldOrientation.Horizontal &&
            (book || widthClass >= showcaseFrom)
        val framed = frame == ShowcaseFrame.Adaptive && fold == null && widthClass >= WindowWidthClass.Large
        val strip = if (book) clearStrip(fold.bounds.left, fold.bounds.right) else null
        val pieces = rememberShowcasePieces()
        if (framed) {
            Card(parts, pieces, shown, windowInsets)
        } else {
            Box(modifier = Modifier.fillMaxSize().background(parts.colors.form)) {
                if (shown) Sides(parts, pieces, strip, windowInsets) else pieces.form(parts, false, windowInsets)
            }
        }
    }
}

/** What a showcase scaffold was given, its style and colours resolved: what each of its parts draws from. */
@Suppress("LongParameterList") // One field for each part the scaffold was given, and the tags of its sides and bars.
private class ShowcaseParts(
    val showcase: (@Composable BoxScope.() -> Unit)?,
    val showcaseBackground: (@Composable BoxScope.() -> Unit)?,
    val topBar: (@Composable ShowcaseBarScope.() -> Unit)?,
    val header: (@Composable ShowcaseScaffoldScope.() -> Unit)?,
    val footer: (@Composable ShowcaseScaffoldScope.() -> Unit)?,
    val bottomBar: (@Composable ShowcaseBarScope.() -> Unit)?,
    val backdrop: (@Composable BoxScope.() -> Unit)?,
    val showcaseSide: ShowcaseSide,
    val formLayout: ShowcaseFormLayout,
    val scrim: ShowcaseScrim,
    val style: ShowcaseScaffoldStyle,
    val colors: ShowcaseScaffoldColors,
    val tagKey: String?,
    val formTag: String,
    val showcaseTag: String,
    val topBarTag: String,
    val bottomBarTag: String,
    val content: @Composable ShowcaseScaffoldScope.() -> Unit
)

/**
 * The form's side and the showcase as content that keeps what it remembers wherever it is composed: the layouts of a
 * narrow room, of two sides and of a card each put them in a place of their own.
 *
 * @property form the form's side, given the parts, whether the showcase is shown, and the insets it keeps clear of,
 *   or none in a card as tall as what it holds.
 * @property showcase the showcase, given the parts and the insets it keeps clear of.
 */
private class ShowcasePieces(
    val form: @Composable (ShowcaseParts, Boolean, WindowInsets?) -> Unit,
    val showcase: @Composable (ShowcaseParts, WindowInsets) -> Unit
)

/**
 * The form's side and the showcase as one piece each, wherever the layout puts them: what they remember, a typed
 * address or a slide's place, goes with them as the room changes from one layout to another.
 */
@Composable
private fun rememberShowcasePieces(): ShowcasePieces = remember {
    ShowcasePieces(
        form = movableContentOf { at: ShowcaseParts, isShown: Boolean, insets: WindowInsets? ->
            FormSide(at, isShown, insets)
        },
        showcase = movableContentOf { at: ShowcaseParts, insets: WindowInsets -> Showcase(at, insets) }
    )
}

/**
 * The scaffold as a card in the middle of its backdrop, inside the window's insets and the style's margin: the two
 * sides in a card no larger than the style says, or the form alone in a card as wide as the form and as tall as what
 * it holds.
 */
@Composable
private fun Card(
    parts: ShowcaseParts,
    pieces: ShowcasePieces,
    shown: Boolean,
    windowInsets: WindowInsets
) {
    val style = parts.style
    Box(modifier = Modifier.fillMaxSize().background(parts.colors.backdrop)) {
        parts.backdrop?.let { backdrop -> Box(Modifier.matchParentSize()) { Scoped(parts.tagKey) { backdrop() } } }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(windowInsets)
                .padding(style.cardMargin),
            contentAlignment = Alignment.Center
        ) {
            val size = if (shown) {
                Modifier.sizeIn(maxWidth = style.cardMaxWidth, maxHeight = style.cardMaxHeight).fillMaxSize()
            } else {
                Modifier.widthIn(max = style.formMaxWidth + style.formPadding * 2).fillMaxWidth()
            }
            PantrixSurface(
                modifier = size,
                color = parts.colors.form,
                shape = style.cardShape.toShape(),
                elevation = style.cardElevation
            ) {
                // Inside the card the window's insets are kept clear of already.
                if (shown) Sides(parts, pieces, strip = null, WindowInsets(0)) else pieces.form(parts, false, null)
            }
        }
    }
}

/**
 * The showcase and the form side by side, split as [ShowcaseScaffoldStyle.showcaseShare] says or at the fold's
 * [strip]. Each keeps clear of [windowInsets] along the window's edges it stands at; the form comes first in the
 * scaffold's order, for TalkBack and for the focus.
 */
@Composable
private fun Sides(
    parts: ShowcaseParts,
    pieces: ShowcasePieces,
    strip: Span?,
    windowInsets: WindowInsets
) {
    val reversed = (parts.showcaseSide == ShowcaseSide.End) xor (LocalLayoutDirection.current == LayoutDirection.Rtl)
    // The showcase stands on the left unless the split is reversed; each side keeps clear of the insets at its edges.
    val showcaseEdge = if (reversed) WindowInsetsSides.Right else WindowInsetsSides.Left
    val formEdge = if (reversed) WindowInsetsSides.Left else WindowInsetsSides.Right
    val policy = remember(parts.style.showcaseShare, strip, reversed) {
        SidesPolicy(parts.style.showcaseShare, strip, reversed)
    }
    Layout(
        contents = listOf(
            { pieces.form(parts, true, windowInsets.only(WindowInsetsSides.Vertical + formEdge)) },
            { pieces.showcase(parts, windowInsets.only(WindowInsetsSides.Vertical + showcaseEdge)) }
        ),
        modifier = Modifier.fillMaxSize(),
        measurePolicy = policy
    )
}

/**
 * Measures the form and the showcase to their spans across the room and to all its height, and places each where its
 * span is on the screen: the reading direction is already in the spans.
 */
private class SidesPolicy(
    private val share: Float,
    private val strip: Span?,
    private val reversed: Boolean
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        check(width != Constraints.Infinity && height != Constraints.Infinity) {
            "PantrixShowcaseScaffold lays its sides out in a room bounded both ways: give it a width and a height"
        }
        val spans = twoPaneSpans(width, FirstPane.Share(share), gap = 0, fold = strip, reversed = reversed)
        val (form, showcase) = measurables
        val showcasePlaced = showcase.map { it.measure(Constraints.fixed(spans.first.length, height)) }
        val formPlaced = form.map { it.measure(Constraints.fixed(spans.second.length, height)) }
        return layout(width, height) {
            // The form is placed first, as it is composed first: it comes first wherever the order is taken from.
            formPlaced.forEach { it.place(spans.second.start, 0) }
            showcasePlaced.forEach { it.place(spans.first.start, 0) }
        }
    }
}

/**
 * The showcase: its fill and its background to its edges, the scrim over them, and what it holds inside the style's
 * room and clear of [insets]. Inset by the style, it stands as a panel of its own, clear of the insets as a whole.
 */
@Composable
private fun Showcase(
    parts: ShowcaseParts,
    insets: WindowInsets
) {
    val style = parts.style
    val inset = style.showcaseInset
    val panel = inset > 0.dp
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (panel) Modifier.windowInsetsPadding(insets).padding(inset) else Modifier)
            .pantrixTestTag(parts.showcaseTag)
            .semantics {
                isTraversalGroup = true
                traversalIndex = 1f
            }
    ) {
        PantrixSurface(
            modifier = Modifier.fillMaxSize(),
            color = parts.colors.showcase,
            contentColor = parts.colors.showcaseContent,
            shape = if (panel) style.showcaseShape.toShape() else RectangleShape
        ) {
            parts.showcaseBackground?.let { background ->
                Box(Modifier.matchParentSize()) { Scoped(parts.tagKey) { background() } }
            }
            Scrim(parts.scrim, parts.colors.scrim)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (panel) Modifier else Modifier.windowInsetsPadding(insets))
                    .padding(style.showcasePadding)
            ) {
                parts.showcase?.let { showcase -> Scoped(parts.tagKey) { showcase() } }
            }
        }
    }
}

/** The shade [scrim] says over the showcase's background, in [color]: none, along the foot, or over all of it. */
@Composable
private fun BoxScope.Scrim(
    scrim: ShowcaseScrim,
    color: Color
) {
    val shade = when (scrim) {
        ShowcaseScrim.None -> return

        ShowcaseScrim.Bottom -> Brush.verticalGradient(
            0f to Color.Transparent,
            SCRIM_FROM to Color.Transparent,
            1f to color
        )

        ShowcaseScrim.Full -> SolidColor(color)
    }
    Box(Modifier.matchParentSize().background(shade))
}

/** How far down the showcase the shade along its foot starts: a little above the middle. */
private const val SCRIM_FROM = 0.4f

/**
 * The form's side: its top bar, a column that scrolls and ends above the keyboard, where the header, the form and the
 * footer are laid out as [ShowcaseParts.formLayout] says, and its bottom bar. Given [insets], it keeps clear of them;
 * given none, it stands in a card as tall as what it holds.
 */
@Composable
private fun FormSide(
    parts: ShowcaseParts,
    shown: Boolean,
    insets: WindowInsets?
) {
    val fills = insets != null
    val density = LocalDensity.current
    // What the bottom bar takes at the foot, which the keyboard covers before it reaches the form.
    var foot by remember { mutableStateOf(0.dp) }
    Column(
        modifier = Modifier
            .then(if (fills) Modifier.fillMaxSize().windowInsetsPadding(insets) else Modifier.fillMaxWidth())
            .pantrixTestTag(parts.formTag)
            .semantics {
                isTraversalGroup = true
                traversalIndex = 0f
            }
    ) {
        parts.topBar?.let { bar -> FormBar(parts, BarEdge.Top, shown, bar) }
        // The column ends above the keyboard, and the bottom bar is behind the keyboard while it is up. Filling its
        // side, the column is at least as tall as the room above the keyboard: what it holds is laid out in that room,
        // and scrolls when it does not fit. In a card it is as tall as what it holds. One call either way, so that
        // what the form remembers stays when the card comes or goes.
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f, fill = fills)
                .fillMaxWidth()
                .consumeWindowInsets(PaddingValues(bottom = foot))
                .imePadding()
        ) {
            FormColumn(parts, shown, least = if (fills) maxHeight else 0.dp)
        }
        parts.bottomBar?.let { bar ->
            FormBar(
                parts = parts,
                edge = BarEdge.Bottom,
                shown = shown,
                bar = bar,
                modifier = Modifier.onSizeChanged { size -> foot = with(density) { size.height.toDp() } }
            )
        }
    }
}

/** Which edge of the form's side a bar stands at. */
private enum class BarEdge { Top, Bottom }

/**
 * A bar across the form's side at [edge]: [bar] in a row, the style's form room at its sides and its bar room above
 * and below. Where the showcase is not [shown], a line parts it from the form, across the whole side. A bar whose row
 * holds nothing takes no room and draws no line.
 */
@Composable
private fun FormBar(
    parts: ShowcaseParts,
    edge: BarEdge,
    shown: Boolean,
    bar: @Composable ShowcaseBarScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    val style = parts.style
    val policy = remember(edge, style.formPadding, style.barPadding) {
        FormBarPolicy(edge, style.formPadding, style.barPadding)
    }
    Layout(
        contents = listOf(
            { if (!shown) PantrixHorizontalDivider() },
            {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val scope = remember(this, shown) { BarScope(this, shown) }
                    Scoped(parts.tagKey) { scope.bar() }
                }
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .pantrixTestTag(if (edge == BarEdge.Top) parts.topBarTag else parts.bottomBarTag),
        measurePolicy = policy
    )
}

/**
 * Measures a bar's row inside its rooms and its line across the whole width, and lays the line out between the row
 * and the form: under the row of a top bar, over the row of a bottom bar. A row of no height leaves the bar none.
 */
private class FormBarPolicy(
    private val edge: BarEdge,
    private val sides: Dp,
    private val ends: Dp
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        val (line, row) = measurables
        val side = sides.roundToPx()
        val end = ends.roundToPx()
        val width = constraints.maxWidth
        val inner = Constraints(maxWidth = (width - side * 2).coerceAtLeast(0))
        val rowPlaced = row.map { it.measure(inner) }
        val rowHeight = rowPlaced.maxOfOrNull { it.height } ?: 0
        if (rowHeight == 0) return layout(width, 0) {}
        val linePlaced = line.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
        val lineHeight = linePlaced.maxOfOrNull { it.height } ?: 0
        val height = lineHeight + end * 2 + rowHeight
        return layout(width, height) {
            val rowAt = if (edge == BarEdge.Top) end else lineHeight + end
            rowPlaced.forEach { it.placeRelative(side, rowAt) }
            linePlaced.forEach { it.placeRelative(0, if (edge == BarEdge.Top) height - lineHeight else 0) }
        }
    }
}

/**
 * The header, the form and the footer in a column at least [least] tall, which scrolls: each in the middle of the side
 * and no wider than the style's form width, placed as [FormArrangement] says.
 */
@Composable
private fun FormColumn(
    parts: ShowcaseParts,
    shown: Boolean,
    least: Dp
) {
    val style = parts.style
    val slots = listOfNotNull(
        parts.header?.let { FormRole.Header to it },
        FormRole.Form to parts.content,
        parts.footer?.let { FormRole.Footer to it }
    )
    val arrangement = remember(slots.map { it.first }, parts.formLayout, style.sectionGap) {
        FormArrangement(slots.map { it.first }, parts.formLayout, style.sectionGap)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = least)
            .padding(style.formPadding),
        verticalArrangement = arrangement,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        slots.forEach { (_, slot) ->
            Column(modifier = Modifier.widthIn(max = style.formMaxWidth).fillMaxWidth()) {
                val scope = remember(this, shown) { ShowcaseScope(this, shown) }
                Scoped(parts.tagKey) { scope.slot() }
            }
        }
    }
}

/** What each part of the form's side is, for [FormArrangement] to place it by. */
private enum class FormRole { Header, Form, Footer }

/**
 * Where the form's side places its parts in a column taller than they are, a gap apart at the least.
 * [ShowcaseFormLayout.Centered] puts the header, the form and the footer together in the middle of the column;
 * [ShowcaseFormLayout.Spread] puts the header at the top, the footer at the foot and the form in the middle of the
 * room between them.
 */
private class FormArrangement(
    private val roles: List<FormRole>,
    private val layout: ShowcaseFormLayout,
    private val gap: Dp
) : Arrangement.Vertical {
    override val spacing: Dp get() = gap

    override fun Density.arrange(
        totalSize: Int,
        sizes: IntArray,
        outPositions: IntArray
    ) {
        val space = gap.roundToPx()
        when (layout) {
            ShowcaseFormLayout.Centered -> {
                val block = sizes.sum() + space * (sizes.size - 1).coerceAtLeast(0)
                var at = ((totalSize - block) / 2).coerceAtLeast(0)
                sizes.indices.forEach { index ->
                    outPositions[index] = at
                    at += sizes[index] + space
                }
            }

            ShowcaseFormLayout.Spread -> {
                spread(totalSize, space, sizes, outPositions)
            }
        }
    }

    /** The header at the top, the footer at the end of [room], the form in the middle of what is between them. */
    private fun spread(
        room: Int,
        space: Int,
        sizes: IntArray,
        outPositions: IntArray
    ) {
        val header = roles.indexOf(FormRole.Header)
        val form = roles.indexOf(FormRole.Form)
        val footer = roles.indexOf(FormRole.Footer)
        val top = if (header >= 0) sizes[header] + space else 0
        val end = if (footer >= 0) room - sizes[footer] - space else room
        if (header >= 0) outPositions[header] = 0
        if (footer >= 0) outPositions[footer] = (room - sizes[footer]).coerceAtLeast(top + sizes[form] + space)
        outPositions[form] = (top + (end - top - sizes[form]) / 2).coerceAtLeast(top)
    }
}

/** Where a part of the form's side is laid out: a column, told whether the showcase is shown. */
private class ShowcaseScope(
    column: ColumnScope,
    override val showcaseShown: Boolean
) : ShowcaseScaffoldScope,
    ColumnScope by column

/** Where a bar of the form's side is laid out: a row, told whether the showcase is shown. */
private class BarScope(
    row: RowScope,
    override val showcaseShown: Boolean
) : ShowcaseBarScope,
    RowScope by row
