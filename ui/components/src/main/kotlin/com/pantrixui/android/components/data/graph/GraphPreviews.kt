package com.pantrixui.android.components.data.graph

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.components.elements.text.PantrixText

@Preview
@Composable
private fun GraphPreview() {
    GraphSample(dark = false)
}

@Preview
@Composable
private fun GraphDarkPreview() {
    GraphSample(dark = true)
}

/** An order's structure from the start: its root, two of its parts open, one closed, and the chosen one marked. */
@Composable
private fun GraphSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixGraph(
            nodes = NODES,
            links = LINKS,
            modifier = Modifier.size(width = 520.dp, height = 220.dp),
            selectedKey = "customer",
            onSelect = {},
            expanded = setOf("order", "items"),
            onExpandedChange = {}
        ) { node ->
            PreviewRow(
                modifier = Modifier.fillMaxHeight().padding(start = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrixText(text = node.label, modifier = Modifier.weight(1f))
                GraphFoldButton()
            }
        }
    }
}

private val CARD = DpSize(120.dp, 32.dp)

private val NODES = listOf("order", "customer", "items", "shipping", "first", "second", "address").map {
    GraphNode(key = it, label = it, size = CARD)
}

private val LINKS = listOf(
    GraphLink("order", "customer", "customer"),
    GraphLink("order", "items", "items"),
    GraphLink("order", "shipping", "shipping"),
    GraphLink("items", "first", "[0]"),
    GraphLink("items", "second", "[1]"),
    GraphLink("shipping", "address", "address")
)
