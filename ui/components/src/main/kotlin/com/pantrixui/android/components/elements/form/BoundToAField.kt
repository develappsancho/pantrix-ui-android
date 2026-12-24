package com.pantrixui.android.components.elements.form

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.relocation.bringIntoView
import kotlinx.coroutines.launch

/**
 * Binds the component this stands on to [field]: the field's focus goes to it, and a submit that finds the field in
 * error brings it into view.
 *
 * The focus alone does not bring every component into view. Where the app is used by touch a control that is only
 * pressed, a select's box or a check box, takes no focus, and a form that sent it there would leave the user with a
 * submit that does nothing and an error out of sight.
 */
internal fun Modifier.boundTo(field: FormField<*>): Modifier =
    focusRequester(field.focusRequester).then(BoundFieldElement(field))

private data class BoundFieldElement(val field: FormField<*>) : ModifierNodeElement<BoundFieldNode>() {
    override fun create(): BoundFieldNode = BoundFieldNode(field)

    override fun update(node: BoundFieldNode) {
        node.bind(field)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "boundTo"
        properties["field"] = field.id
    }
}

/** Where the component bound to a [field] stands, for the form to bring it into view. */
internal class BoundFieldNode(private var field: FormField<*>) : Modifier.Node() {
    override fun onAttach() {
        field.place = this
    }

    override fun onDetach() {
        leave()
    }

    fun bind(to: FormField<*>) {
        if (to === field) return
        leave()
        field = to
        to.place = this
    }

    /** Scrolls what the component stands in until all of it is in view, as little as that takes. */
    fun show() {
        coroutineScope.launch { bringIntoView() }
    }

    private fun leave() {
        if (field.place === this) field.place = null
    }
}
