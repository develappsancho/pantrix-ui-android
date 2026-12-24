package com.pantrixui.android.components.data.carousel

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.rememberLead
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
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
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Slides one beside another, one of them on screen: pictures, cards, the steps of an introduction. A swipe turns
 * them; what is under them says where the carousel is, and turns them for a reader with no finger on the screen.
 *
 * Which slide is on screen is the screen's state: the carousel shows [currentPage] and goes to another when that
 * changes, turning there, or at once where the theme's motion is reduced. A swipe turns the slides by itself and
 * tells [onPageChange] where it ended; a press on a button or on the dots, and an arrow key, ask [onPageChange] for a
 * slide and turn nothing by themselves. A caller that keeps a slide the reader swiped away from is asked once, and
 * the carousel stays where the reader left it until [currentPage] changes. The carousel keeps no slide of its own
 * beyond that: one that comes back to the screen is on [currentPage].
 *
 * Under the slides a dot stands for each of them; a style counts the slides instead, or shows nothing. A dot is too
 * small a thing to touch, and the dots are one thing to press, as large as Android's touch target: a press before
 * their middle asks for the slide before, and one after it for the slide after. Where a style shows them, two buttons
 * turn the slides back and on: a press while the carousel is turning goes on from the slide it is heading for, so two
 * quick presses turn two slides. The slides take the keyboard's focus as one stop: the arrow keys turn them, mirrored
 * where the reading runs from the right, and Home and End go to the first and the last. A button at the end it turns
 * to cannot be pressed, and the focus it had goes to the slides; so does the focus of what is in a slide that an arrow
 * turns away. Of what is in the slides, Tab stops at what is in the one on screen alone.
 *
 * With [loop] the slides go round: the last goes on to the first and the first back to the last, by a swipe, a
 * button or an arrow, and neither button is ever at an end.
 *
 * With [autoAdvanceMillis] the carousel turns by itself: so long after it came to a slide, it asks [onPageChange] for
 * the slide after, and for the first after the last. It waits while the reader holds a slide, while a pointer is over
 * the carousel and while the focus is in it by the keyboard: the focus that a click leaves on a button does not hold it
 * once the pointer has gone. Beside the dots it has a button that stops it and lets it turn again, and that button is
 * the reader's last word: stopped, the carousel turns only when it is turned, and let to turn again it does so with the
 * focus on that button. Where the theme's motion is reduced the carousel does not turn by itself at all, and has no
 * such button.
 *
 * A screen reader is told the carousel's name, where it is given one, and where the carousel is whenever that
 * changes, as "Slide 2 of 5" in the theme's language; a carousel that is turning by itself does not break in at
 * every turn, and where it is can be read when the reader asks.
 *
 * The slides are as tall as the carousel is told to be, less what is under them, and a slide lower than that stands
 * at their top. Told nothing, as on a page that scrolls, the carousel is as tall as the slide on screen, and on the
 * way from a slide to a taller or a lower one as tall as the way between the two is far gone. A slide is as wide as
 * the carousel, less the style's `peek` at each side. A style puts the dots and the buttons over the slides
 * instead, as on a gallery of pictures, where they take no room of their own.
 *
 * @param pageCount how many slides there are.
 * @param currentPage the slide on screen, counted from zero, as a pager's is. One past either end is the nearest
 *   slide. A `PantrixPagination` counts its pages from one, as it writes them: its page is this and one.
 * @param onPageChange told the slide a swipe ended on, and the slide a button, the dots or a key asks for, or the
 *   carousel itself when it turns by itself.
 * @param modifier applied to the carousel: the slides and what is under them.
 * @param contentDescription what the carousel holds, for a screen reader: "Featured products".
 * @param swipeEnabled whether a swipe turns the slides. An introduction that goes on by its own button turns it off.
 * @param loop whether the slides go round, the last on to the first. A carousel of one slide has nowhere to go.
 * @param autoAdvanceMillis how long the carousel stays on a slide before it turns to the next by itself, or 0, the
 *   default, for a carousel that is turned by its reader alone. Long enough to read a slide in: five seconds or more.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this call's own colours for what is under the slides. Only the ones it sets change.
 * @param tagKey a locale-independent key for automation: the carousel's tag is `Carousel_<tagKey>`, and its parts
 *   are named inside it: `Carousel_<tagKey>.Slides_view`, which takes the keyboard's focus, `.Page_<index>`,
 *   `.Control_previous`, `.Control_next`, `.Control_pause` and `.Indicator_position`. Where the slides go round
 *   and a slide's neighbours show, a carousel of two slides has the same slide at both sides, twice under one tag.
 * @param page a slide, by its index.
 */
@PantrixComponent(
    name = "Carousel",
    category = "data",
    description = "Slides one beside another, turned by a swipe, by two buttons or by the arrow keys, round and " +
        "round and by themselves where that is asked for, with dots that say where the carousel is.",
    keywords = ["slider", "slideshow", "gallery", "pager", "swipe", "onboarding"]
)
@PantrixExample(
    title = "Featured products",
    code = """
var slide by rememberSaveable { mutableIntStateOf(0) }
PantrixCarousel(
    pageCount = products.size,
    currentPage = slide,
    onPageChange = { slide = it },
    modifier = Modifier.height(240.dp),
    contentDescription = stringResource(R.string.featured),
    tagKey = "featured"
) { index ->
    ProductCard(products[index], modifier = Modifier.fillMaxSize())
}
"""
)
@PantrixExample(
    title = "Cards whose neighbours show, counted instead of dotted",
    code = """
PantrixCarousel(
    pageCount = offers.size,
    currentPage = slide,
    onPageChange = { slide = it },
    style = CarouselStyle(peek = 24.dp, indicator = CarouselIndicator.Count),
    tagKey = "offers"
) { index ->
    OfferCard(offers[index])
}
"""
)
@PantrixExample(
    title = "A gallery that goes round by itself, its dots and buttons over the pictures",
    code = """
PantrixCarousel(
    pageCount = pictures.size,
    currentPage = slide,
    onPageChange = { slide = it },
    modifier = Modifier.height(240.dp),
    loop = true,
    autoAdvanceMillis = 6_000,
    style = CarouselStyle(placement = CarouselPlacement.Overlaid),
    tagKey = "gallery"
) { index ->
    Picture(pictures[index], modifier = Modifier.fillMaxSize())
}
"""
)
@Composable
public fun PantrixCarousel(
    pageCount: Int,
    currentPage: Int,
    onPageChange: (page: Int) -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    swipeEnabled: Boolean = true,
    loop: Boolean = false,
    autoAdvanceMillis: Int = 0,
    style: CarouselStyle? = null,
    colors: CarouselColors? = null,
    tagKey: String? = null,
    page: @Composable (index: Int) -> Unit
) {
    require(pageCount >= 0) { "A carousel has no fewer slides than none: pageCount was $pageCount" }
    require(autoAdvanceMillis >= 0) { "A carousel stays on a slide no less than no time: it was $autoAdvanceMillis" }
    val resolved = PantrixTheme.style(CarouselStyle, style)
    val overlaid = resolved.placement == CarouselPlacement.Overlaid
    val look = CarouselLook(resolved, colors.orTheme(overlaid), tagKey, remember { SlidesFocus() }, overlaid)
    val tag = rememberPantrixTestTag("Carousel", tagKey = tagKey)
    val ring = CarouselRing(pageCount, loop)
    val told = currentPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    val pager = rememberPager(ring, told)
    val tells = tells(onPageChange, tag)
    val asked = remember { Asked() }
    GoesWhereItIsTold(pager, ring, told, asked)
    TellsWhereTheReaderLeftIt(pager, ring, told, tells)
    val place = Place(ring.slideOf(pager.currentPage), ring.slideOf(pager.targetPage), ring)
    val ask: Ask = { slide, via, towards ->
        asked.keep(slide, towards)
        tells.change(slide, via)
    }
    val rest = rememberRest().takeIf { autoAdvanceMillis > 0 && pageCount > 1 && !PantrixTheme.motion.reduceMotion }
    TurnsByItself(autoAdvanceMillis, rest?.letsItTurn == true && !pager.isScrollInProgress, place, ask)
    val forward = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    val spacing = resolved.indicatorSpacing
    val lead = rememberLead()
    Layout(
        content = {
            Slides(pager, ring, look, tag, swipeEnabled, page)
            val withoutTouch = lead.pointer || lead.keys
            if (pageCount > 1) OnItsOwnFill(look) { Foot(place, look, tag, rest, withoutTouch, tells, ask) }
        },
        modifier = modifier
            .pantrixTestTag(tag)
            .then(lead.watched)
            .checkName("Carousel", contentDescription)
            .checkContrast("Carousel") {
                // The mark of the slide that is shown, among the marks of the others, on what they are drawn on.
                val ground = if (look.overlaid) look.colors.overlay else Color.Transparent
                listOf(ContrastPair("indicator on its ground", look.colors.indicator, ground, ContrastNeed.Mark))
            }
            // A group, read before what it holds by its own name where it has one.
            .semantics {
                isTraversalGroup = true
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .waitsWhileItIsHeld(rest)
            // After what is inside has had the key: a text field in a slide keeps its arrows.
            .onKeyEvent { event ->
                val to = event.turnsTo(ring.slideOf(pager.targetPage), forward, ring)
                if (to != null) {
                    // What has the focus in a slide would go off the screen with its slide: the slides take it.
                    if (look.focus.inASlide) look.focus.requester.requestFocus()
                    ask(to, "key", event.key.stepsAlong(forward))
                }
                to != null
            },
        measurePolicy = remember(spacing, overlaid) { carouselLayout(spacing, overlaid) }
    )
}

/** Asks the caller for [slide], by what the reader did, and by a step on or back where it was one. */
private typealias Ask = (slide: Int, via: String, towards: Int) -> Unit

/**
 * A pager on the page of the slide a carousel is [told]. Which slide is on screen is the caller's to keep: the
 * carousel saves none of its own, comes back on the slide it is told, and does not turn there from one it
 * remembers. The pages are counted from the slides, so a carousel of another number of slides, or one made a ring,
 * has another pager, on the slide it is told.
 */
@Composable
private fun rememberPager(
    ring: CarouselRing,
    told: Int
): PagerState = remember(ring) { PagerState(currentPage = ring.pageOf(told)) { ring.pages } }

/**
 * Where a carousel is among its slides: the slide that is [shown], which what is under the slides says, and the
 * slide it is [heading] for, which a button goes on from. They are one slide where the carousel rests; on its way
 * to a slide it is told, a second press goes on from that slide, and not from the one it has not left yet.
 */
@Immutable
private data class Place(
    val shown: Int,
    val heading: Int,
    val ring: CarouselRing
) {
    val count: Int
        get() = ring.count

    /** The slide after the one the carousel is heading for, and the first after the last, in a row as in a ring. */
    val after: Int
        get() = if (heading >= count - 1) 0 else heading + 1

    /** The slide [steps] from the one the carousel is heading for, or none at an end of a row. */
    fun beside(steps: Int): Int? = ring.beside(heading, steps).takeIf { it != heading }
}

/**
 * The slide a carousel last asked its caller for, and whether by a step on or back. A ring of two slides is as near
 * its other slide one way as the other, and goes there the way it was sent.
 */
private class Asked {
    private var slide = NO_SLIDE
    private var towards = 0

    fun keep(
        slide: Int,
        towards: Int
    ) {
        this.slide = slide
        this.towards = towards
    }

    /** The way the carousel was sent to [slide], where that is the slide it asked for; it is then forgotten. */
    fun wayTo(slide: Int): Int {
        val way = if (slide == this.slide) towards else 0
        this.slide = NO_SLIDE
        return way
    }
}

/**
 * The slides' own focus, which a button at its end hands its focus to, and whether the focus is on something in a
 * slide.
 */
@Stable
private class SlidesFocus {
    val requester = FocusRequester()
    var inASlide = false
}

/**
 * What a carousel's parts are made with: its style, its colours, its own key, which they are named by, the slides'
 * [focus], and whether what says where it is stands over the slides.
 */
@Immutable
private data class CarouselLook(
    val style: CarouselStyle,
    val colors: CarouselPaint,
    val tagKey: String?,
    val focus: SlidesFocus,
    val overlaid: Boolean
)

/**
 * The slide a key that goes down turns to: null for a key that turns nothing, and for one that would turn past an
 * end of a row or to the slide the carousel is on.
 */
private fun KeyEvent.turnsTo(
    current: Int,
    forward: Int,
    ring: CarouselRing
): Int? {
    if (type != KeyEventType.KeyDown) return null
    return key.turnedFrom(current, forward, ring).takeIf { it != current }
}

/**
 * The slide a key turns to from the slide [current], or null for a key that turns nothing. [forward] is one where
 * the reading runs from the left and minus one where it runs from the right: the right arrow goes on in the one and
 * back in the other. In a row an arrow at an end stays at that end; in a ring it goes round.
 */
internal fun Key.turnedFrom(
    current: Int,
    forward: Int,
    ring: CarouselRing
): Int? = when (this) {
    Key.DirectionRight -> ring.beside(current, forward)
    Key.DirectionLeft -> ring.beside(current, -forward)
    Key.MoveHome -> 0
    Key.MoveEnd -> (ring.count - 1).coerceAtLeast(0)
    else -> null
}

/** The step an arrow takes, on or back, and none for a key that picks a slide, as Home does. */
internal fun Key.stepsAlong(forward: Int): Int = when (this) {
    Key.DirectionRight -> forward
    Key.DirectionLeft -> -forward
    else -> 0
}

/**
 * Goes to the slide the carousel is [told] whenever that changes: turning there, or at once where the theme's
 * motion is reduced. A carousel that rests on that slide has nowhere to turn. One that was told another slide on
 * its way rests on none: it is between two, whichever of them it counts itself on, and turns to the slide it is
 * told from there. A ring goes the nearest way, or the way it [asked] for the slide.
 */
@Composable
private fun GoesWhereItIsTold(
    pager: PagerState,
    ring: CarouselRing,
    told: Int,
    asked: Asked
) {
    val atOnce = PantrixTheme.motion.reduceMotion
    val slides by rememberUpdatedState(ring)
    LaunchedEffect(pager, told) {
        val page = slides.pageOf(told, from = pager.currentPage, towards = asked.wayTo(told))
        if (atOnce) pager.scrollToPage(page) else pager.animateScrollToPage(page)
    }
}

/**
 * Tells the slide the carousel has come to rest on, where that is not the slide it was [told]: the reader turned it
 * there, with a swipe, a wheel or a screen reader's gesture. Turning to the slide it was told ends on that slide
 * and tells nothing.
 *
 * What is watched is where the carousel rests, and not the pager's own settled page. That one takes the slide a turn
 * was stopped on, when the carousel is told another slide on its way, for a slide the reader left it on; and it is
 * no other slide than before when a reader catches a slide on its way and takes it back, which the caller is to
 * hear of.
 */
@Composable
private fun TellsWhereTheReaderLeftIt(
    pager: PagerState,
    ring: CarouselRing,
    told: Int,
    tells: Tells
) {
    val expected by rememberUpdatedState(told)
    val tell by rememberUpdatedState(tells)
    val slides by rememberUpdatedState(ring)
    LaunchedEffect(pager) {
        snapshotFlow { pager.restsOn() }.collect { rested ->
            val slide = rested?.let { slides.slideOf(it) }
            if (slide != null && slide != expected) tell.change(slide, "swipe")
        }
    }
}

/** The page a pager rests on, or null while it turns. */
private fun PagerState.restsOn(): Int? = if (isScrollInProgress) null else currentPage

/**
 * Turns the carousel by itself: [millis] after it came to rest, while it is [running], it asks for the slide after.
 * A caller that keeps its slide is asked once, as for a swipe. Whatever stops it begins the wait anew, and so does a
 * turn, its own or the reader's: a carousel is not running while it turns.
 */
@Composable
private fun TurnsByItself(
    millis: Int,
    running: Boolean,
    place: Place,
    ask: Ask
) {
    val onTime by rememberUpdatedState { ask(place.after, "auto", 0) }
    LaunchedEffect(running, millis) {
        if (running) {
            delay(millis.toLong())
            onTime()
        }
    }
}

/**
 * Whether a carousel that turns by itself is let to. It waits while a pointer is over it, while the focus is in it
 * and a keyboard leads, and while a finger is on it: the focus a click leaves on a button is no reader's place in the
 * slides, and holds nothing once the pointer has gone. The reader's own word, by the button, goes over the first two: a
 * carousel the reader stopped stays stopped, and one the reader let turn again turns with the focus on that button
 * and the pointer over it. With no word from the reader, [choice] is null.
 */
@Stable
private class Rest(
    choice: MutableState<Boolean?>,
    private val inputMode: InputModeManager
) {
    var choice by choice
    var hovered by mutableStateOf(false)
    var focused by mutableStateOf(false)
    var pressed by mutableStateOf(false)

    /** Stopped by the button, until the button lets it turn again. */
    val stopped: Boolean
        get() = choice == false

    private val walked: Boolean
        get() = focused && inputMode.inputMode == InputMode.Keyboard

    val letsItTurn: Boolean
        get() = !stopped && !pressed && (choice == true || !(hovered || walked))
}

/** A [Rest] whose word from the reader is kept as the screen's own state is. */
@Composable
private fun rememberRest(): Rest {
    val choice = rememberSaveable { mutableStateOf<Boolean?>(null) }
    val inputMode = LocalInputModeManager.current
    return remember(inputMode) { Rest(choice, inputMode) }
}

/**
 * Tells [rest] while the carousel is held: by the keyboard's focus in it, by a pointer over it, and by a finger or
 * a button down on it. Nothing is taken from what is inside: the events are looked at, and left as they are. A
 * carousel that does not turn by itself has no [rest], and nothing to tell.
 */
private fun Modifier.waitsWhileItIsHeld(rest: Rest?): Modifier = if (rest == null) {
    this
} else {
    onFocusChanged { rest.focused = it.hasFocus }.pointerInput(rest) {
        try {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    // A finger comes and goes as a mouse does: it comes when it is put down, and goes when it is
                    // lifted, or taken away.
                    when (event.type) {
                        PointerEventType.Enter -> rest.hovered = true
                        PointerEventType.Exit -> rest.hovered = false
                    }
                    rest.pressed = event.changes.any { it.pressed }
                }
            }
        } finally {
            // A mouse that goes while nothing looks for it is not seen to go. A finger is: it is lifted for whoever
            // stops looking, before they stop.
            rest.hovered = false
        }
    }
}

/**
 * The slides. They are one stop for the keyboard, with the focus ring inside their edges: a ring around them would
 * be cut where the carousel reaches the window's sides.
 *
 * In a room taller than a slide, of a height the carousel is to have, the pager is as tall as the room: a swipe
 * anywhere in it turns the slides, and a lower slide stands at its top.
 */
@Composable
private fun Slides(
    pager: PagerState,
    ring: CarouselRing,
    look: CarouselLook,
    tag: String?,
    swipeEnabled: Boolean,
    page: @Composable (index: Int) -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val ringColor = focusRingWhereItStands()
    val heights = remember { mutableStateMapOf<Int, Int>() }
    Box(
        modifier = Modifier
            .layoutId(CarouselPart.Slides)
            .pantrixTestTag(rememberPartTestTag(tag, look.tagKey, part = "Slides", key = "view"))
            .focusRing(source, RectangleShape, ringColor, PantrixTheme.platform.focusRingWidth, inset = true)
            .focusRequester(look.focus.requester)
            .focusable(interactionSource = source)
            // A slide on its way to a lower one is cut at the height the slides have come to.
            .clipToBounds(),
        propagateMinConstraints = true
    ) {
        HorizontalPager(
            state = pager,
            modifier = Modifier
                .asTallAsTheWayBetweenItsSlides(pager, ring, heights)
                .onFocusChanged { look.focus.inASlide = it.hasFocus }
                // A ring's pager has pages without end: a screen reader is told the slides there are.
                .semantics { collectionInfo = CollectionInfo(rowCount = 1, columnCount = ring.count) },
            contentPadding = PaddingValues(horizontal = look.style.peek),
            pageSpacing = look.style.pageSpacing,
            verticalAlignment = Alignment.Top,
            userScrollEnabled = swipeEnabled
        ) { index ->
            val slide = ring.slideOf(index)
            val its = rememberPartTestTag(tag, look.tagKey, part = "Page", key = slide.toString())
            val measured = Modifier.pantrixTestTag(its).onSizeChanged { heights[slide] = it.height }
            Box(measured.takesTheFocusOnScreenAlone(pager, index)) { page(slide) }
        }
    }
}

/**
 * Lets the focus into what is in a slide while the slide is the one on screen, and not otherwise. A pager makes its
 * next page for the keyboard when Tab finds nothing more in the one on screen, and brings it on screen: Tab would
 * walk through every slide, and turn the carousel, before it came to what is under the slides. From the slide on
 * screen it goes there at once. A neighbour that shows at the side is seen, and is no stop either.
 */
private fun Modifier.takesTheFocusOnScreenAlone(
    pager: PagerState,
    page: Int
): Modifier = focusProperties { onEnter = { if (page != pager.currentPage) cancelFocusChange() } }.focusGroup()

/**
 * Makes a pager as tall as the slide on screen, and on its way from one slide to another as tall as the way between
 * the two is far gone, by the [heights] its slides were measured at. A pager is as tall as the tallest slide it
 * shows: left to itself it jumps to the taller of two slides as a turn begins, and drops from it as a turn ends,
 * and what is under the carousel with it.
 */
private fun Modifier.asTallAsTheWayBetweenItsSlides(
    pager: PagerState,
    ring: CarouselRing,
    heights: Map<Int, Int>
): Modifier = layout { measurable, constraints ->
    val whole = measurable.measure(constraints)
    val gone = pager.currentPageOffsetFraction
    val from = heights[ring.slideOf(pager.currentPage)]
    val to = heights[ring.slideOf(pager.currentPage + if (gone > 0f) 1 else -1)]
    val tall = if (from == null) {
        whole.height
    } else {
        lerp(from, to ?: from, abs(gone)).coerceIn(constraints.minHeight, whole.height)
    }
    layout(whole.width, tall) { whole.place(0, 0) }
}

/**
 * Gives what stands over the slides the colour that is written on the carousel's own fill there, as any fill gives
 * its content one: a text takes it, and a focus ring. Under the slides the carousel has no fill, and what is
 * written there is what was written around the carousel.
 */
@Composable
private fun OnItsOwnFill(
    look: CarouselLook,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPantrixContentColor provides look.colors.written, content = content)
}

/**
 * What stands under the slides, or over them: the two buttons where the style shows them, and between them what
 * says where the carousel is, with the button that stops a carousel that turns by itself. Nothing at all where
 * there is none of them.
 */
@Composable
private fun Foot(
    place: Place,
    look: CarouselLook,
    tag: String?,
    rest: Rest?,
    withoutTouch: Boolean,
    tells: Tells,
    ask: Ask
) {
    val controls = when (look.style.controls) {
        CarouselControls.Always -> true
        CarouselControls.Never -> false
        CarouselControls.WithoutTouch, null -> withoutTouch
    }
    val strings = PantrixTheme.strings
    if (controls) {
        val previous = rememberPartTestTag(tag, look.tagKey, part = "Control", key = "previous")
        val back = place.beside(-1)
        Control(PantrixIcons.ChevronBack, strings.previousSlide, back != null, look, previous, CarouselPart.Previous) {
            if (back != null) ask(back, "previous", -1)
        }
    }
    Middle(place, look, tag, rest, tells, ask)
    if (controls) {
        val next = rememberPartTestTag(tag, look.tagKey, part = "Control", key = "next")
        val on = place.beside(1)
        Control(PantrixIcons.ChevronForward, strings.nextSlide, on != null, look, next, CarouselPart.Next) {
            if (on != null) ask(on, "next", 1)
        }
    }
}

/**
 * One of the two buttons: named for a screen reader, and unable to be pressed at the end it would turn past.
 *
 * What cannot be pressed takes no focus, and the focus of a button that reaches its end would be dropped, for Tab to
 * begin again at the window's start. The slides take it instead: the arrows turn them from there.
 *
 * Over the slides a button stands on the carousel's own fill, with its focus ring inside it: around it, the ring
 * would be drawn on the slide. A button that cannot be pressed is not drawn there at all.
 */
@Composable
private fun Control(
    icon: ImageVector,
    name: String,
    enabled: Boolean,
    look: CarouselLook,
    tag: String?,
    part: CarouselPart,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    if (!enabled && focused) SideEffect { look.focus.requester.requestFocus() }
    IconOnlyButton(
        imageVector = icon,
        contentDescription = name,
        onClick = onClick,
        modifier = Modifier
            .layoutId(part)
            .onFocusChanged { focused = it.isFocused }
            .thenIf(look.overlaid && !enabled) { alpha(0f) },
        variant = ButtonVariant.Text,
        size = ButtonSize.Small,
        enabled = enabled,
        shape = PantrixTheme.shapes.full,
        colors = ButtonColors(container = look.colors.overlay, content = look.colors.control),
        tag = tag,
        touchTarget = PantrixTheme.platform.minTouchTarget,
        interactionSource = null,
        insetRing = look.overlaid,
        style = PantrixTheme.style(IconButtonStyle),
        disabledContent = look.colors.disabledControl
    )
}

/**
 * What stands between the two buttons: the button that stops a carousel that turns by itself, where it does, and
 * what says where the carousel is. Over the slides the two stand in one capsule of the carousel's own fill.
 */
@Composable
private fun Middle(
    place: Place,
    look: CarouselLook,
    tag: String?,
    rest: Rest?,
    tells: Tells,
    ask: Ask
) {
    val indicator = look.style.indicator
    if (rest == null && indicator == CarouselIndicator.None) return
    val gap = look.style.indicatorGap
    val capsule = PantrixTheme.shapes.full
    Row(
        modifier = Modifier
            .layoutId(CarouselPart.Middle)
            .thenIf(look.overlaid) { background(look.colors.overlay, capsule).padding(gap, gap / 2) },
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (rest != null) {
            val pause = rememberPartTestTag(tag, look.tagKey, part = "Control", key = "pause")
            RestButton(rest, look, pause, tells)
        }
        val position = rememberPartTestTag(tag, look.tagKey, part = "Indicator", key = "position")
        Indicator(indicator, place, look, position, quiet = rest?.letsItTurn == true, ask = ask)
    }
}

/**
 * The button that stops a carousel that turns by itself, and lets it turn again: it is named for what a press on it
 * does. No room is kept around it for a finger: what is around a small thing is its own to press there.
 */
@Composable
private fun RestButton(
    rest: Rest,
    look: CarouselLook,
    tag: String?,
    tells: Tells
) {
    val strings = PantrixTheme.strings
    IconOnlyButton(
        imageVector = if (rest.stopped) PantrixIcons.Play else PantrixIcons.Pause,
        contentDescription = if (rest.stopped) strings.playSlides else strings.pauseSlides,
        onClick = {
            val again = rest.stopped
            rest.choice = again
            tells.turning(again)
        },
        modifier = Modifier,
        variant = ButtonVariant.Text,
        size = ButtonSize.ExtraSmall,
        enabled = true,
        shape = PantrixTheme.shapes.full,
        colors = ButtonColors(container = Color.Transparent, content = look.colors.control),
        tag = tag,
        touchTarget = 0.dp,
        interactionSource = null,
        insetRing = look.overlaid,
        style = PantrixTheme.style(IconButtonStyle)
    )
}

/**
 * What says where the carousel is. To a screen reader it is one thing, which says the slide's number and how many
 * there are in the theme's language, and says it again whenever the slide changes: the dots are a picture of that.
 * A carousel that is turning by itself is [quiet]: it does not break in on the reader at every turn, and says where
 * it is when it is asked.
 */
@Composable
private fun Indicator(
    kind: CarouselIndicator?,
    place: Place,
    look: CarouselLook,
    tag: String?,
    quiet: Boolean,
    ask: Ask
) {
    val said = PantrixTheme.strings.slidePosition(position = place.shown + 1, count = place.count)
    val spoken: SemanticsPropertyReceiver.() -> Unit = {
        contentDescription = said
        if (!quiet) liveRegion = LiveRegionMode.Polite
    }
    val tagged = Modifier.pantrixTestTag(tag)
    val counted = kind == CarouselIndicator.Count || place.count > MOST_DOTS
    when {
        kind == CarouselIndicator.None -> Unit

        // The count is a text: what it is said as stands for what is written, and is said anew as it changes.
        counted -> PantrixText(
            text = PantrixTheme.strings.run { "${number(place.shown + 1)} / ${number(place.count)}" },
            modifier = tagged.semantics(properties = spoken),
            style = PantrixTheme.typography.footnote
        )

        // The dots are one thing to read, and none of them a thing of its own.
        else -> Dots(place, look, tagged.clearAndSetSemantics(spoken), ask)
    }
}

/**
 * The dots, one for each slide. A dot is too small a thing to touch: the dots are one thing to press, which Android
 * makes as large as its touch target, and a press before their middle asks for the slide before, one after it for
 * the slide after.
 */
@Composable
private fun Dots(
    place: Place,
    look: CarouselLook,
    modifier: Modifier,
    ask: Ask
) {
    val forward = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    val step by rememberUpdatedState { steps: Int ->
        val to = place.beside(steps)
        if (to != null) ask(to, "indicator", steps)
    }
    val halves = Modifier.pointerInput(forward) {
        detectTapGestures { at -> step(if (at.x < size.width / 2f) -forward else forward) }
    }
    Row(modifier = modifier.then(halves)) {
        repeat(place.count) { index -> Dot(current = index == place.shown, look = look) }
    }
}

/** A dot, in the middle of a room that reaches half way to the dots beside it. It takes no focus. */
@Composable
private fun Dot(
    current: Boolean,
    look: CarouselLook
) {
    val style = look.style
    Box(modifier = Modifier.size(style.indicatorSize + style.indicatorGap), contentAlignment = Alignment.Center) {
        val color = if (current) look.colors.indicator else look.colors.indicatorTrack
        Box(Modifier.size(style.indicatorSize).clip(CircleShape).background(color))
    }
}

/**
 * What a carousel tells of what its reader does: to who listens to the theme's analytics, and to its caller. It is
 * made anew with the carousel, so it reports to who listens now and calls what the caller asks for now.
 */
private class Tells(
    private val analytics: PantrixAnalytics,
    private val screen: String?,
    private val tag: String?,
    private val onPageChange: (Int) -> Unit
) {
    /** A slide was asked for, by [via], or a swipe ended on it. */
    fun change(
        slide: Int,
        via: String
    ) {
        report("change", mapOf("page" to slide.toString(), "via" to via))
        onPageChange(slide)
    }

    /** The reader stopped a carousel that turns by itself, or let it turn [again]. */
    fun turning(again: Boolean) {
        report(if (again) "play" else "pause", emptyMap())
    }

    private fun report(
        action: String,
        props: Map<String, String>
    ) {
        analytics.track(PantrixUiEvent("Carousel", action, testTag = tag, screen = screen, props = props))
    }
}

@Composable
private fun tells(
    onPageChange: (Int) -> Unit,
    tag: String?
): Tells = Tells(PantrixTheme.analytics, LocalTestScope.current, tag, onPageChange)

/** The most slides a row of dots stands for: more are counted, as a row of dots that long tells nothing at a glance. */
private const val MOST_DOTS = 10

/** No slide's index: what a carousel that has asked for nothing has asked for. */
private const val NO_SLIDE = -1
