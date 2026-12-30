package com.pantrixui.android.foundation.keyboard

import android.annotation.SuppressLint
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.FocusTargetModifierNode
import androidx.compose.ui.focus.Focusability
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.TraversableNode.Companion.TraverseDescendantsAction
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.node.traverseAncestors
import androidx.compose.ui.node.traverseDescendants
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalFocusManager
import com.pantrixui.android.foundation.diagnostics.DiagnosticsDesk
import com.pantrixui.android.foundation.diagnostics.LocalDiagnosticsDesk
import com.pantrixui.android.foundation.diagnostics.LocalPantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixDiagnostics
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.SuspicionHolder
import com.pantrixui.android.foundation.diagnostics.TaggedNode
import com.pantrixui.android.foundation.diagnostics.boundsInWindowOrNull
import com.pantrixui.android.foundation.diagnostics.componentOf
import com.pantrixui.android.foundation.diagnostics.isOn
import com.pantrixui.android.foundation.testing.LocalTestScope
import kotlinx.coroutines.launch

/**
 * Runs [onTrigger] when [shortcut] is pressed while the focus is on this node or inside it, before the control that
 * has the focus is given the key: a field that has the focus does not type the letter of a shortcut it ran.
 *
 * A key is given only to the control that has the focus and to the nodes around it. For a shortcut of the whole
 * window, put this on the window's root with [shortcutRoot], which holds the focus while nothing else does: without
 * it a shortcut is not heard until something has been focused.
 *
 * ```
 * Box(Modifier.shortcutRoot().onShortcut(PantrixShortcut(Key.K, ctrl = true)) { palette = true }) { … }
 * ```
 *
 * Of two shortcuts one key presses, the outer one runs. The key going up after a shortcut ran is kept from the focused
 * control too, so that a button pressed by Enter does not take it for a press of its own. While the theme's
 * diagnostics are on, a shortcut that a node around this one hears as well is reported as
 * [PantrixCheck.ShadowedShortcut]: it never runs here.
 *
 * A shortcut that is a character, `PantrixShortcut('?')`, is heard last and not first: the control that has the focus
 * is given the key before it, so that a field types the character and the shortcut runs where nothing types. Of two
 * that one character presses, the inner one runs.
 *
 * @param shortcut the key and the modifiers that run it.
 * @param enabled whether it runs: one that is not lets its key through.
 * @param onTrigger what it runs.
 */
public fun Modifier.onShortcut(
    shortcut: PantrixShortcut,
    enabled: Boolean = true,
    onTrigger: () -> Unit
): Modifier = this then ShortcutElement(shortcut, enabled, onTrigger)

/**
 * Makes this node hold the focus while nothing inside it does, so that the shortcuts on it and around it are given the
 * keys pressed then.
 *
 * A key is given to the control that has the focus and to the nodes around that control. While nothing has the focus,
 * at first, before anything has been focused, and after the focus has been cleared, it is given to none of them, and
 * a shortcut on a window's root is not heard. This node takes the focus at those times, and gives it to whatever asks
 * for it. It draws nothing, says nothing to a screen reader and is no stop for Tab: Tab from it goes into what it
 * holds.
 *
 * Put it once on a window's root, with the window's shortcuts ([onShortcut]). A modal of Pantrix's is a window of its
 * own over this one, and the focus under it stays where it was while it is open. Where two roots stand side by side in
 * one window, as two screens do for a moment while one gives way to the other, the one that has the focus keeps it.
 */
public fun Modifier.shortcutRoot(): Modifier = this then ShortcutRootElement

private data class ShortcutElement(
    val shortcut: PantrixShortcut,
    val enabled: Boolean,
    val onTrigger: () -> Unit
) : ModifierNodeElement<ShortcutNode>() {
    override fun create(): ShortcutNode = ShortcutNode(shortcut, enabled, onTrigger)

    override fun update(node: ShortcutNode) {
        node.update(shortcut, enabled, onTrigger)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "onShortcut"
        properties["shortcut"] = shortcut
        properties["enabled"] = enabled
    }
}

/**
 * Hears [shortcut] before the focused control does, or after it where the shortcut is a character.
 *
 * While the diagnostics where it stands are on, it suspects a [PantrixCheck.ShadowedShortcut] where a shortcut node
 * around it hears the same shortcut, and it has the ones inside it that hear its own look again when it comes, changes
 * or goes.
 */
private class ShortcutNode(
    var shortcut: PantrixShortcut,
    var enabled: Boolean,
    var onTrigger: () -> Unit
) : Modifier.Node(),
    KeyInputModifierNode,
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode,
    TraversableNode,
    SuspicionHolder {
    /** The key of the shortcut that ran last, until it goes up. */
    private var ran: Key? = null

    override var sink: PantrixDiagnostics = PantrixDiagnostics.Off
        private set

    override val reportAfterNanos: Long
        get() = 0L

    override val traverseKey: Any
        get() = TraverseKey

    private var desk: DiagnosticsDesk? = null

    /** Whether it is being taken away, and so no longer hears what the nodes inside it hear. */
    var leaving = false
        private set

    fun update(
        shortcut: PantrixShortcut,
        enabled: Boolean,
        onTrigger: () -> Unit
    ) {
        val changed = shortcut != this.shortcut || enabled != this.enabled
        val before = this.shortcut
        this.shortcut = shortcut
        this.enabled = enabled
        this.onTrigger = onTrigger
        if (changed && isAttached) {
            look()
            lookInside(before)
            lookInside(shortcut)
        }
    }

    override fun onAttach() {
        leaving = false
        look()
        lookInside(shortcut)
    }

    override fun onDetach() {
        leaving = true
        withdraw()
        lookInside(shortcut)
    }

    override fun onObservedReadsChanged() {
        look()
    }

    /** Suspects a shadowed shortcut while a node around this one hears its shortcut first. */
    fun look() {
        withdraw()
        if (!isAttached || leaving) return
        var diagnostics = PantrixDiagnostics.Off
        var window: DiagnosticsDesk? = null
        observeReads {
            diagnostics = currentValueOf(LocalPantrixDiagnostics)
            window = currentValueOf(LocalDiagnosticsDesk)
        }
        var shadowed = false
        // A character comes to the inner node first: the outer one takes it from nobody.
        if (diagnostics.isOn && enabled && shortcut.character == null) {
            traverseAncestors(TraverseKey) { around ->
                shadowed = (around as ShortcutNode).hears(shortcut)
                !shadowed
            }
        }
        if (!shadowed) return
        sink = diagnostics
        desk = window?.also { it.raise(this, this) }
    }

    private fun withdraw() {
        desk?.drop(this, this)
        desk = null
    }

    override fun finding(): PantrixFinding? {
        if (!isAttached) return null
        val written = shortcut.written()
        val tag = (findNearestAncestor(TaggedNode.Key) as? TaggedNode)?.tag
        return PantrixFinding(
            check = PantrixCheck.ShadowedShortcut,
            component = tag?.let(::componentOf),
            testTag = tag,
            screen = currentValueOf(LocalTestScope),
            message = "The shortcut $written is heard first by a node around this one that has it too, and never " +
                "runs here. Give one of the two another shortcut, or turn the outer one off where this one is to run.",
            values = mapOf(SHORTCUT to written)
        )
    }

    override fun boundsInWindow(): Rect? = boundsInWindowOrNull()

    /** What a shortcut node looks for to find the ones around it and inside it. */
    companion object TraverseKey

    override fun onPreKeyEvent(event: KeyEvent): Boolean {
        if (event.type == KeyEventType.KeyUp && event.key == ran) {
            ran = null
            return true
        }
        val pressed = shortcut.character == null && enabled && shortcut.isPressedBy(event)
        if (pressed) {
            ran = shortcut.key
            onTrigger()
        }
        return pressed
    }

    /** A character is heard here, once the focused control and the nodes inside this one have left it. */
    override fun onKeyEvent(event: KeyEvent): Boolean {
        val typed = shortcut.character != null && enabled && shortcut.isPressedBy(event)
        if (typed) onTrigger()
        return typed
    }
}

/** Whether a key this node is given first stops at it: it is on, heard as [heard], and not being taken away. */
private fun ShortcutNode.hears(heard: PantrixShortcut): Boolean = enabled && !leaving && shortcut == heard

/** Has the nodes inside this one that hear [heard] look again at what is around them. */
private fun ShortcutNode.lookInside(heard: PantrixShortcut) {
    if (!node.isAttached) return
    traverseDescendants(ShortcutNode.TraverseKey) { inside ->
        val found = inside as ShortcutNode
        if (found.shortcut == heard) found.look()
        TraverseDescendantsAction.ContinueTraversal
    }
}

private object ShortcutRootElement : ModifierNodeElement<ShortcutRootNode>() {
    override fun create(): ShortcutRootNode = ShortcutRootNode()

    override fun update(node: ShortcutRootNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = NAME
    }

    override fun hashCode(): Int = NAME.hashCode()

    override fun equals(other: Any?): Boolean = other === this

    private const val NAME = "shortcutRoot"
}

/**
 * A focus target that takes the focus while nothing inside it has it, and is no stop for Tab while something does.
 * Tab and Shift+Tab from it go to the first control inside it and to the last.
 *
 * It leaves the focus to another root of its window that has it, one not around it: two roots side by side, as two
 * screens of one window in a moment of a change between them, would otherwise take it from each other for ever.
 */
private class ShortcutRootNode :
    DelegatingNode(),
    KeyInputModifierNode,
    CompositionLocalConsumerModifierNode,
    TraversableNode {
    private val target = delegate(
        FocusTargetModifierNode(focusability = Focusability.Always, onFocusChange = { _, state -> changed(state) })
    )

    /** The window this root is in, by its focus manager, while it is attached. */
    private var window: FocusManager? = null

    override val traverseKey: Any get() = RootKey

    // The focus manager is the window's: it does not change while the root stands in the window.
    @SuppressLint("SuspiciousCompositionLocalModifierRead")
    override fun onAttach() {
        val focus = currentValueOf(LocalFocusManager)
        window = focus
        roots.getOrPut(focus) { mutableListOf() } += this
        takeIfNothingHasIt()
    }

    override fun onDetach() {
        val focus = window ?: return
        roots[focus]?.let { attached ->
            attached -= this
            if (attached.isEmpty()) roots -= focus
        }
        window = null
    }

    override fun onPreKeyEvent(event: KeyEvent): Boolean = false

    // A search for the next control looks among the siblings of the one that has the focus, and none are beside the
    // root: from the root itself, Tab is taken here and into what it holds.
    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown || event.key != Key.Tab || !target.focusState.isFocused) return false
        val focus = currentValueOf(LocalFocusManager)
        focus.moveFocus(FocusDirection.Enter)
        if (event.isShiftPressed) focus.moveFocus(FocusDirection.Previous)
        return true
    }

    private fun changed(state: FocusState) {
        // Something inside has the focus: Tab's way from it passes the root by. So does its way round from the last
        // control to the first, which lets the focus go before it looks for the first: the root waits for that.
        if (state.hasFocus && !state.isFocused) target.focusability = Focusability.Never
        if (!state.hasFocus) takeIfNothingHasIt()
    }

    /**
     * Takes the focus once the focus has settled, if nothing inside has taken it in the meantime and no other root of
     * the window, one not around this one, has it.
     */
    private fun takeIfNothingHasIt() {
        coroutineScope.launch {
            if (!target.focusState.hasFocus && !anotherRootHasIt()) {
                target.focusability = Focusability.Always
                target.requestFocus()
            }
        }
    }

    /** Whether a root of this window that is not this one, nor one around it, has the focus. */
    private fun anotherRootHasIt(): Boolean {
        val around = mutableSetOf<ShortcutRootNode>()
        traverseAncestors(RootKey) { ancestor ->
            around += ancestor as ShortcutRootNode
            true
        }
        return roots[window].orEmpty().any { it !== this && it !in around && it.target.focusState.hasFocus }
    }

    /** What a root looks for to find the roots around it. */
    private object RootKey
}

/** The roots attached in each window, by the window's focus manager: a root leaves the focus to another that has it. */
private val roots = mutableMapOf<FocusManager, MutableList<ShortcutRootNode>>()

private const val SHORTCUT = "shortcut"
