package com.pantrixui.android.components.elements.selection

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics

/**
 * Says of a header or a row that a press opens and closes what belongs to it: an accordion's section, a sidebar's.
 *
 * A screen reader is offered the action the press takes, to expand or to collapse, and never both. That is how the
 * state is told too: TalkBack reads what can be collapsed as expanded, and what can be expanded as collapsed, in its
 * own language.
 *
 * What is not [enabled] offers no action, and says nothing of its state.
 *
 * @param open whether what the press opens is open now.
 * @param enabled whether the press does anything.
 * @param onExpand what opening it does: the press itself.
 * @param onCollapse what closing it does, where that is another thing than the press.
 */
internal fun Modifier.disclosure(
    open: Boolean,
    enabled: Boolean,
    onExpand: () -> Unit,
    onCollapse: () -> Unit = onExpand
): Modifier = semantics {
    if (!enabled) return@semantics
    if (open) collapse { true.also { onCollapse() } } else expand { true.also { onExpand() } }
}
