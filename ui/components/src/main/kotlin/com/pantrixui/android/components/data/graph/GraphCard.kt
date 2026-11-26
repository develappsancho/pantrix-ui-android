package com.pantrixui.android.components.data.graph

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponentPart
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.style.toShape

/**
 * What a card of a [PantrixGraph] knows of itself while its content is drawn: whether it is the chosen one, whether
 * the keys are on it, and whether what its links lead to is shown, with the way to show it or hide it.
 *
 * ```
 * PantrixGraph(…) { node ->
 *     Row(Modifier.fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
 *         PantrixText(text = node.label, modifier = Modifier.weight(1f))
 *         GraphFoldButton()
 *     }
 * }
 * ```
 */
@Stable
public interface GraphNodeScope {
    /** Whether the card is the graph's chosen one, which its edge marks: a card may mark its head as well. */
    public val selected: Boolean

    /** Whether the keys are on the card: the graph has the focus, and the arrows go on from this card. */
    public val focused: Boolean

    /** Whether what the card's links lead to is shown. A card the graph does not let close is always open. */
    public val expanded: Boolean

    /** Whether the card has links that lay nodes out after it, which closing it hides. */
    public val hasChildren: Boolean

    /**
     * Closes the card where it is open, and opens it where it is closed: tells the graph's `onExpandedChange` the
     * keys that are to be open. Nothing happens on a card without children, or in a graph that does not fold.
     */
    public fun toggle()
}

/**
 * The button that closes a card of a [PantrixGraph] and opens it again, for the card's head: a chevron that points on
 * along the way the graph goes while the card is closed, and turns to point down, at what it shows, while it is open.
 * A card without children, or in a graph that does not fold, has none.
 *
 * A press on it opens or closes the card without choosing it. It is drawn for a finger and a pointer: the keys and a
 * screen reader open and close the card itself, which is offered that, so the button is not a stop of Tab, is not
 * read and has no tag of its own. What it does is reported as the graph's `expand` or `collapse`.
 *
 * @param modifier the button's modifier: where it stands in the card's head.
 */
@PantrixComponentPart(of = "Graph")
@Composable
public fun GraphNodeScope.GraphFoldButton(modifier: Modifier = Modifier) {
    val card = this as? CardScope
    if (!hasChildren || card?.folds == false) return
    val motion = PantrixTheme.motion
    val look = card?.look
    // The chevron is mirrored from the right; a quarter turn the other way brings it down there too.
    val down = if (look?.rtl == true) -QUARTER_TURN else QUARTER_TURN
    val turn by animateFloatAsState(
        targetValue = if (expanded) down else 0f,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "GraphFold"
    )
    // The press finds the card's toggle as it is when it lands: the card is drawn again as the graph moves.
    val turnNow by rememberUpdatedState(::toggle)
    Box(
        modifier = modifier
            .size(FOLD)
            .pointerHoverIcon(PointerIcon.Hand)
            .pointerInput(Unit) { detectTapGestures { turnNow() } },
        contentAlignment = Alignment.Center
    ) {
        PantrixIcon(
            imageVector = PantrixIcons.ChevronForward,
            contentDescription = null,
            modifier = Modifier.rotate(turn),
            size = FOLD_ICON,
            tint = PantrixTheme.colors.textSecondary
        )
    }
}

/**
 * What a card of the graph is: what the graph knows of it, how it is drawn, and what its button or a key does. Two
 * that say the same are equal, so a card the graph moves is not composed again.
 *
 * @property key The key of the card's node.
 * @property look How the graph is drawn.
 * @property acts What opening and closing the card does.
 */
internal data class CardScope(
    override val selected: Boolean,
    override val focused: Boolean,
    override val expanded: Boolean,
    override val hasChildren: Boolean,
    val key: String,
    val look: GraphLook,
    val acts: GraphActs
) : GraphNodeScope {
    /** Whether the graph lets cards close. */
    val folds: Boolean get() = acts.folds

    override fun toggle() {
        if (folds && hasChildren) acts.toggle(key)
    }
}

/**
 * A card of the graph: the frame the graph gives it, its shadow, its fill, its edge, thicker and in the marking colour
 * while it is chosen, the focus ring while the keys are on it, and inside them what the app draws for its node.
 *
 * To a screen reader the card is one thing: its node's label, whether it is chosen, its place among its siblings and
 * its level, in the order the reader goes through the graph. It is offered to be chosen, and to be opened or closed
 * where it can be, which TalkBack reads as whether it is open. What the app draws in it is for the eye.
 *
 * @param choose what a press on the card does: chooses it. Null where the graph's cards are not chosen.
 */
@Composable
internal fun GraphCard(
    node: GraphNode,
    said: CardWords,
    scope: CardScope,
    graphSource: InteractionSource,
    choose: ((String) -> Unit)?,
    content: @Composable GraphNodeScope.(GraphNode) -> Unit
) {
    val look = scope.look
    val style = look.style
    val paint = look.paint
    val shape = style.shape.toShape()
    val press = remember { MutableInteractionSource() }
    val edge = if (scope.selected) style.selectedBorderWidth else style.borderWidth
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clearAndSetSemantics {
                said.tag?.let { testTag = it }
                contentDescription = node.label
                stateDescription = said.words
                traversalIndex = said.order.toFloat()
                selected = scope.selected
                role = Role.Button
                if (choose != null) onClick { true.also { choose(node.key) } }
                if (scope.folds && scope.hasChildren) {
                    val turn = { true.also { scope.toggle() } }
                    if (scope.expanded) collapse(action = turn) else expand(action = turn)
                }
            }
            .thenIf(scope.focused) {
                focusRing(graphSource, shape, paint.focusRing, PantrixTheme.platform.focusRingWidth)
            }
            .shadow(style.elevation, shape, clip = false)
            .clip(shape)
            .background(paint.node)
            .border(edge, if (scope.selected) paint.selectedBorder else paint.border, shape)
            .thenIf(choose != null) {
                pointerHoverIcon(PointerIcon.Hand).clickable(
                    interactionSource = press,
                    indication = pantrixPressIndicationWithColor(paint.content),
                    onClick = { choose?.invoke(node.key) }
                )
            }
    ) {
        CompositionLocalProvider(LocalPantrixContentColor provides paint.content) {
            Box(modifier = Modifier.fillMaxSize()) { scope.content(node) }
        }
    }
}

/**
 * What a screen reader is told of a card besides its label, and where it reads it.
 *
 * @property tag The card's automation tag.
 * @property words Its place among its siblings and its level, in the theme's words.
 * @property order Its place in the order the reader goes through the graph.
 */
internal data class CardWords(
    val tag: String?,
    val words: String,
    val order: Int
)

/** A quarter of a turn, in degrees: what turns a chevron that points on to point down. */
private const val QUARTER_TURN = 90f

/** How large the fold button is, as tall as a card's head, and its chevron. */
private val FOLD = 32.dp
private val FOLD_ICON = 16.dp

/** The tag of [node]'s card in the graph [look] draws: none in a graph without a key. */
internal fun cardTag(
    look: GraphLook,
    node: GraphNode
): String? = look.tagKey?.let { "${look.tag}.${pantrixTestTagOf("Node", node.tagKey ?: node.key)}" }
