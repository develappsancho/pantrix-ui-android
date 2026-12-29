package com.pantrixui.android.components.data.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeRowAction
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.elements.checkbox.CheckboxMark
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.disclosure
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.elements.spinner.PantrixSpinner
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/**
 * A row of a tree: at its depth's indent its twisty, its checkbox where the tree has them, its icon, its label, what
 * stands at its end and what the tree draws there. Its fill spans the tree whatever its depth; only what it holds
 * moves in. It is never lower than Android's touch target, and its focus ring is inside its own edges: the rows
 * stand one under another. [modifier] comes first: what a list does to its items, and the guides beside the row.
 */
@Composable
internal fun TreeRowView(
    node: TreeNode,
    depth: Int,
    tree: TreeScene,
    modifier: Modifier = Modifier
) {
    val style = tree.look.style
    val paint = tree.look.paint
    val platform = PantrixTheme.platform
    val (fill, ink, quiet) = inksOf(node, tree)
    val shape = style.shape.toShape()
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pantrixTestTag(rememberPartTestTag(tree.look.tag, tree.look.tagKey, "Node", node.tagKey ?: node.key))
            .heightIn(min = max(style.rowHeight, platform.minTouchTarget))
            .focusRing(source, shape, if (fill == Color.Transparent) paint.ring else ink, platform.focusRingWidth, true)
            .clip(shape)
            .background(fill, shape)
            .underAPointer(source, ink)
            .walkedBy(node, tree)
            .twistyRoom(node, depth, tree)
            .pressedAs(node, tree, source, ink)
            .said(node, depth, tree)
            .padding(start = style.horizontalPadding + style.indent * depth, end = style.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Twisty(node, tree, quiet)
        if (tree.selection == TreeSelection.Checkbox) {
            // A picture of the row's state: the row is what is pressed, and what a screen reader is told of.
            CheckboxMark(state = tree.checks[node.key] ?: ToggleableState.Off, enabled = node.enabled)
        }
        node.icon?.let { icon ->
            PantrixIcon(imageVector = icon, contentDescription = null, size = style.iconSize.toDp(), tint = ink)
        }
        Label(node, tree, ink)
        node.trailing?.let { end ->
            PantrixText(text = end, style = PantrixTheme.typography.footnote, color = quiet, maxLines = 1)
        }
        tree.look.trailing?.let { end -> end(node) }
        tree.look.rowAction?.invoke(node)?.let { action -> RowAction(action, node, tree, quiet) }
    }
}

/**
 * The button of a row's [action] at its end, its icon in what is quieter on the row. The icon stands where what ends a
 * row stands, as large as the row's icon, and a pointer over the button or a press on it lights a circle a gap wider
 * than it; the button is pressed in as much as Android's touch target around the icon, reaching into the row's
 * end padding and over the gap before it. A press runs the action, reported as the tree's `action` with the node's
 * key, and leaves the row unchosen. It takes no focus and is not read apart from the row: Shift+Enter on the row runs
 * it, and a screen reader is offered it among the row's actions. It is drawn here and not as an icon button, which
 * would report a press of its own with no node in it.
 */
@Composable
private fun RowAction(
    action: TreeRowAction,
    node: TreeNode,
    tree: TreeScene,
    ink: Color
) {
    val style = tree.look.style
    val source = remember { MutableInteractionSource() }
    val acts = tree.acts
    val lit = style.iconSize.toDp() + style.gap * 2
    val reach = max(PantrixTheme.platform.minTouchTarget, lit)
    Box(
        modifier = Modifier
            .pantrixTestTag(rememberPartTestTag(tree.look.tag, tree.look.tagKey, "Action", node.tagKey ?: node.key))
            .pressedAround(icon = style.iconSize.toDp(), lit = lit, reach = reach, end = style.horizontalPadding)
            .focusProperties { canFocus = false }
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = node.enabled,
                role = Role.Button,
                onClick = {
                    acts.report(ACTION, node.key)
                    action.onClick()
                }
            )
            .semantics { hideFromAccessibility() }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = style.gap - style.horizontalPadding)
                .size(lit)
                .clip(CircleShape)
                .underAPointer(source, ink)
                .indication(source, pantrixPressIndicationWithColor(ink)),
            contentAlignment = Alignment.Center
        ) {
            PantrixIcon(imageVector = action.icon, contentDescription = null, size = style.iconSize.toDp(), tint = ink)
        }
    }
}

/**
 * Takes the room of an [icon] in the row, and as tall as the circle that is [lit] around it, but is pressed in a
 * square [reach] wide whose end is the row's own, past its [end] padding: the row keeps its height and its icon's
 * place, and a finger that lands a little beside the icon still presses it.
 */
private fun Modifier.pressedAround(
    icon: Dp,
    lit: Dp,
    reach: Dp,
    end: Dp
): Modifier = layout { measurable, _ ->
    val side = reach.roundToPx()
    val placeable = measurable.measure(Constraints.fixed(side, side))
    val room = icon.roundToPx()
    val tall = lit.roundToPx()
    layout(room, tall) { placeable.placeRelative(room + end.roundToPx() - side, (tall - side) / 2) }
}

/**
 * What the row of [node] is filled with, written in, and what is quieter on it, the twisty and what stands at its
 * end: the chosen row's fill and its pair, and else no fill, the tree's content and its quieter colour; a node that
 * cannot be chosen is written in the disabled colour.
 */
private fun inksOf(
    node: TreeNode,
    tree: TreeScene
): Triple<Color, Color, Color> {
    val paint = tree.look.paint
    return when {
        !node.enabled -> Triple(Color.Transparent, paint.disabled, paint.disabled)
        isChosen(node, tree) -> Triple(paint.selectedContainer, paint.selectedContent, paint.selectedContent)
        else -> Triple(Color.Transparent, paint.content, paint.quiet)
    }
}

/** Whether [node] is the chosen row of a tree that chooses one: the row drawn in the selection's fill and its pair. */
private fun isChosen(
    node: TreeNode,
    tree: TreeScene
): Boolean = tree.selection == TreeSelection.Single && node.key in tree.selected && node.enabled

/**
 * Lets the focus stand on a row: by the tree's own keys, and by Tab where the row is the tree's stop. A key that
 * walks the tree is taken here; Enter and Space are the row's press.
 */
@Composable
private fun Modifier.walkedBy(
    node: TreeNode,
    tree: TreeScene
): Modifier {
    val requester = remember { FocusRequester() }
    val walk = tree.walk
    val wanted = walk.wanted == node.key
    // A key on another row sent the focus here: the row takes it as soon as it is built.
    LaunchedEffect(wanted) {
        if (wanted) {
            requester.requestFocus()
            walk.arrived()
        }
    }
    val current by rememberUpdatedState(tree)
    val now by rememberUpdatedState(node)
    // Shift+Enter is the row's action before the row's press sees Enter: the press would choose the row.
    return walkingShowsTheFocus()
        .onPreviewKeyEvent { event -> current.acted(event, now) }
        .onKeyEvent { event -> current.keyed(event, node.key) }
        .focusRequester(requester)
        // Where the focus came by itself, Tab comes again: to this row.
        .onFocusChanged { if (it.isFocused) walk.stoppedOn(node.key) else walk.leftBy(node.key) }
        // One stop for Tab in the whole tree; the other rows take the focus when they are sent it.
        .focusProperties { canFocus = tree.stop == node.key || wanted }
}

/** Whether [event] is Shift+Enter going down on the row of [node] with an action, which it runs. */
private fun TreeScene.acted(
    event: KeyEvent,
    node: TreeNode
): Boolean {
    val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
    val action = if (enter && event.isShiftPressed && node.enabled) look.rowAction?.invoke(node) else null
    if (action != null && event.type == KeyEventType.KeyDown) {
        acts.report(ACTION, node.key)
        action.onClick()
    }
    return action != null
}

/**
 * What [event], pressed on the row [at], does to the tree: true where it was the tree's. The focus follows a key a
 * frame later, so a key that comes in the same frame is still pressed on the row before: it goes on from the row that
 * the focus is on its way to.
 */
private fun TreeScene.keyed(
    event: KeyEvent,
    at: String
): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    val key = walk.wanted ?: at
    val typed = event.utf16CodePoint.toChar()
    // The star is a letter typed on one key or another of each keyboard, and the number pad's own key.
    val star = typed == '*' || event.key == Key.NumPadMultiply
    val held = event.isCtrlPressed || event.isMetaPressed || event.isAltPressed
    val typedMove = when {
        held -> null
        star -> shape.typedOn('*', key, language)
        typed.isLetterOrDigit() -> shape.typedOn(typed, key, language)
        else -> null
    }
    val move = shape.moveFor(event.key, key, look.rtl) ?: typedMove
    move?.to?.let { walk.goTo(it) }
    move?.opens?.takeIf { it.isNotEmpty() }?.let { setOpen(it, open = true) }
    move?.closes?.let { setOpen(listOf(it), open = false) }
    return move != null
}

/**
 * What a press on the row does: it chooses or checks the row where the tree chooses and the node can be, it opens or
 * closes a branch where the tree does not choose, and it does nothing on a leaf that is not chosen. A row that is not
 * pressed holds the focus all the same: the keys walk over every row.
 */
@Composable
private fun Modifier.pressedAs(
    node: TreeNode,
    tree: TreeScene,
    source: MutableInteractionSource,
    ink: Color
): Modifier {
    val press = pantrixPressIndicationWithColor(ink)
    // A press that cannot be made takes no focus of its own: the row is given one.
    val unpressed = if (tree.chooses) !node.enabled else !node.hasChildren
    return when {
        tree.chooses && tree.selection == TreeSelection.Checkbox -> triStateToggleable(
            state = tree.checks[node.key] ?: ToggleableState.Off,
            interactionSource = source,
            indication = press,
            enabled = node.enabled,
            onClick = { tree.acts.choose(node) }
        )

        tree.chooses -> selectable(
            selected = node.key in tree.selected,
            interactionSource = source,
            indication = press,
            enabled = node.enabled,
            onClick = { tree.acts.choose(node) }
        )

        node.hasChildren -> clickable(source, press, onClick = { tree.toggle(node) })

        else -> this
    }.thenIf(unpressed) { focusable(interactionSource = source) }
}

/**
 * What a screen reader is told of a row besides its label and what stands at its end, which it reads as they are
 * written: how many children a closed branch has and how deep the row stands; the act that opens or closes a branch,
 * which says whether it is open; and the row's [TreeRowAction], under its label.
 */
@Composable
private fun Modifier.said(
    node: TreeNode,
    depth: Int,
    tree: TreeScene
): Modifier {
    val strings = PantrixTheme.strings
    val open = node.key in tree.shape.open
    // A branch whose children are still to come says how many it will have, where the node knows.
    val count = (node.childCount ?: tree.shape.childCountOf(node)).takeIf { node.hasChildren && !open && it > 0 }
    val words = listOfNotNull(count?.let { strings.itemCount(it) }, strings.level(depth + 1))
    val action = tree.look.rowAction?.invoke(node)?.takeIf { node.enabled }
    // Over the act's own: of two states on one node the outer is said, and the words here say all of it. One
    // thing to a screen reader with what is written in it, a row that is not pressed too; its action is one of its own.
    return semantics(mergeDescendants = true) {
        stateDescription = words.joinToString(strings.listSeparator)
        if (action != null) {
            customActions = listOf(
                CustomAccessibilityAction(action.label) {
                    tree.acts.report(ACTION, node.key)
                    action.onClick()
                    true
                }
            )
        }
    }
        .thenIf(node.hasChildren) { disclosure(open = open, enabled = true, onExpand = { tree.toggle(node) }) }
}

/**
 * Where the tree chooses, a press of its own that opens and closes a branch: on the row's start, all its height, up
 * to its twisty and half a gap past it. The twisty is drawn small, and that is room for a finger; a press anywhere
 * else is the row's. A screen reader is offered nothing here: the row offers to open and close the branch.
 */
@Composable
private fun Modifier.twistyRoom(
    node: TreeNode,
    depth: Int,
    tree: TreeScene
): Modifier {
    if (!tree.chooses || !node.hasChildren) return this
    val style = tree.look.style
    val rtl = tree.look.rtl
    val toggle by rememberUpdatedState({ tree.toggle(node) })
    val reach = style.horizontalPadding + style.indent * depth + style.iconSize.toDp() + style.gap / 2
    return pointerInput(reach, rtl) {
        awaitEachGesture {
            // Before the row's own press sees it: a press taken here is not the row's.
            val down = awaitFirstDown(pass = PointerEventPass.Initial)
            val along = if (rtl) size.width - down.position.x else down.position.x
            if (along <= reach.toPx()) {
                down.consume()
                waitForUpOrCancellation(pass = PointerEventPass.Initial)?.let { up ->
                    up.consume()
                    toggle()
                }
            }
        }
    }
}

/**
 * The row's twisty: a chevron that points along the row while its branch is closed and turns to point down as it
 * opens, a spinner while its children load, and nothing on a leaf.
 */
@Composable
private fun Twisty(
    node: TreeNode,
    tree: TreeScene,
    tint: Color
) {
    val style = tree.look.style
    val open = node.key in tree.shape.open
    Box(
        modifier = Modifier
            .size(style.iconSize.toDp())
            .pantrixTestTag(rememberPartTestTag(tree.look.tag, tree.look.tagKey, "Twisty", node.tagKey ?: node.key)),
        contentAlignment = Alignment.Center
    ) {
        when {
            node.key in tree.loading -> PantrixSpinner(size = style.iconSize.toDp(), color = tint)
            node.hasChildren -> Chevron(open, tree.look, tint)
        }
    }
}

/** The chevron of a branch: forward along the row while closed, turned a quarter to point down while open. */
@Composable
private fun Chevron(
    open: Boolean,
    look: TreeLook,
    tint: Color
) {
    val motion = PantrixTheme.motion
    // The chevron is mirrored from the right; a quarter turn the other way brings it down there too.
    val down = if (look.rtl) -QUARTER_TURN else QUARTER_TURN
    val turn by animateFloatAsState(
        targetValue = if (open) down else 0f,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "TreeTwisty"
    )
    PantrixIcon(
        imageVector = PantrixIcons.ChevronForward,
        contentDescription = null,
        modifier = Modifier.rotate(turn),
        size = look.style.iconSize.toDp(),
        tint = tint
    )
}

/**
 * The row's label in the room the row has left, in the type of the style's role: one line, cut where the room ends,
 * in the node's own styles where it has them, what a filter found marked over them. On the chosen row and on one that
 * cannot be chosen, those styles keep all but their colours, and the label is written in [ink]: the colours of a
 * document's syntax would hide the selection's pair, and a faint row is faint. A stretch on a fill of its own, the
 * app's own mark, keeps its colour, which is the one that reads on that fill.
 */
@Composable
private fun RowScope.Label(
    node: TreeNode,
    tree: TreeScene,
    ink: Color
) {
    val paint = tree.look.paint
    val found = tree.shape.found[node.key]
    val styled = node.styledLabel
    val label = when {
        styled == null -> AnnotatedString(node.label)
        isChosen(node, tree) || !node.enabled -> styled.withoutItsColours()
        else -> styled
    }
    val text = if (found == null) {
        label
    } else {
        buildAnnotatedString {
            append(label)
            val mark = if (node.enabled) {
                SpanStyle(color = paint.onMatch.takeOrElse { Color.Unspecified }, background = paint.match)
            } else {
                // A row that cannot be chosen is faint all through: its letters keep its colour, on a faint mark.
                SpanStyle(background = paint.disabledMatch)
            }
            found.forEach { addStyle(mark, it.first, it.last + 1) }
        }
    }
    PantrixText(
        text = text,
        modifier = Modifier.weight(1f),
        style = PantrixTheme.typography[tree.look.style.labelRole ?: TypeRole.Body],
        color = ink,
        maxLines = 1,
        role = TextRole.Label
    )
}

/**
 * This text with its styles, every one of them but the colour it writes in, so that a row's own colour writes it; a
 * style that fills its stretch's ground keeps its colour, which is the one that reads on that ground.
 */
private fun AnnotatedString.withoutItsColours(): AnnotatedString = AnnotatedString(
    text = text,
    spanStyles = spanStyles.map { span ->
        val item = if (span.item.background.isSpecified) span.item else span.item.copy(color = Color.Unspecified)
        AnnotatedString.Range(item, span.start, span.end)
    },
    paragraphStyles = paragraphStyles
)

private const val QUARTER_TURN = 90f

/** What a row's action is reported as: the tree's event when it runs, with the node's key. */
private const val ACTION = "action"
