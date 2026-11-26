package com.pantrixui.android.components.data.lazytreeview

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.TypeRole

@Preview
@Composable
private fun LazyTreeViewPreview() {
    LazyTreeViewSample(dark = false)
}

@Preview
@Composable
private fun LazyTreeViewDarkPreview() {
    LazyTreeViewSample(dark = true)
}

/**
 * A document's values in a room of their own: the keys in the theme's primary colour and the code's type, each
 * value's kind at its row's end, a guide down each open branch and one value chosen.
 */
@Composable
private fun LazyTreeViewSample(dark: Boolean) {
    PreviewPage(dark) {
        val key = PantrixTheme.colors.primary.color
        PantrixLazyTreeView(
            nodes = documentOf(key),
            expanded = setOf("$", "$.tags"),
            onExpandedChange = {},
            modifier = Modifier.height(240.dp),
            selection = TreeSelection.Single,
            selected = setOf("$.tags[0]"),
            onSelectionChange = {},
            guides = true,
            trailing = { node -> KINDS[node.key]?.let { PantrixTag(text = it) } },
            style = TreeViewStyle(labelRole = TypeRole.Code)
        )
    }
}

/** A document of a person, its keys drawn in [key]. */
private fun documentOf(key: Color): List<TreeNode> {
    fun value(
        at: String,
        name: String,
        value: String,
        children: List<TreeNode> = emptyList()
    ) = TreeNode(
        key = at,
        label = if (value.isEmpty()) name else "$name: $value",
        children = children,
        styledLabel = styled(name, value, key)
    )
    return listOf(
        value(
            "$",
            "person",
            "",
            listOf(
                value("$.name", "name", "\"Ada\""),
                value("$.born", "born", "1815"),
                value(
                    "$.tags",
                    "tags",
                    "",
                    listOf(value("$.tags[0]", "0", "\"maths\""), value("$.tags[1]", "1", "\"engines\""))
                ),
                value("$.alive", "alive", "false")
            )
        )
    )
}

/** [name] in [key]'s colour, and its [value] after it as it is. */
private fun styled(
    name: String,
    value: String,
    key: Color
): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = key)) { append(name) }
    if (value.isNotEmpty()) append(": $value")
}

/** The kind of each value, by its key. */
private val KINDS = mapOf(
    "$" to "object",
    "$.name" to "string",
    "$.born" to "number",
    "$.tags" to "array",
    "$.alive" to "boolean"
)
