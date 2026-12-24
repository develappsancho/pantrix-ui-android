package com.pantrixui.android.components.inputs.textfield

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusProperties
import androidx.compose.ui.focus.FocusPropertiesModifierNode
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo

/**
 * Keeps the whole of a field of one line in view while it has the focus: its label, its box and what is under the
 * box, the error or the help it is typed by.
 *
 * Compose keeps the caret in view alone. As the keyboard comes up and what scrolls gets shorter, the caret's line
 * stays over the keyboard and the box's lower edge goes behind it, with the help under it. What a scroll area keeps
 * is asked of the focused element (`FocusProperties.focusRect`), and the field says here that it is all of it. As the
 * focus comes to a field, Compose brings all of it into view by itself.
 *
 * A field of several lines is left with the caret's line, which is what is typed at: all of it can be taller than what
 * the keyboard leaves. This is the last modifier of the text field, whose own bounds hold the label and the help.
 */
internal fun Modifier.wholeInView(singleLine: Boolean): Modifier = if (singleLine) then(WholeInViewElement) else this

private data object WholeInViewElement : ModifierNodeElement<WholeInViewNode>() {
    override fun create(): WholeInViewNode = WholeInViewNode()

    override fun update(node: WholeInViewNode): Unit = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "wholeInView"
    }
}

private class WholeInViewNode :
    Modifier.Node(),
    FocusPropertiesModifierNode,
    LayoutAwareModifierNode {
    private var bounds: Rect? = null

    override fun onPlaced(coordinates: LayoutCoordinates) {
        bounds = Rect(0f, 0f, coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
    }

    override fun applyFocusProperties(focusProperties: FocusProperties) {
        bounds?.let { focusProperties.focusRect = it }
    }
}
