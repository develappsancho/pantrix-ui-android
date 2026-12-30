package com.pantrixui.android.components.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.carousel.CarouselColors
import com.pantrixui.android.components.data.carousel.CarouselControls
import com.pantrixui.android.components.data.carousel.CarouselIndicator
import com.pantrixui.android.components.data.carousel.CarouselPlacement
import com.pantrixui.android.components.data.carousel.CarouselStyle
import com.pantrixui.android.components.data.carousel.PantrixCarousel
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeMarkAction
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.data.codeblock.codeLines
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeHighlight
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter
import com.pantrixui.android.components.data.codeeditor.CodeRangeMark
import com.pantrixui.android.components.data.codeeditor.CodeRangeStyle
import com.pantrixui.android.components.data.codeeditor.CodeSearch
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.components.data.datatable.DataTableColors
import com.pantrixui.android.components.data.datatable.DataTableColumn
import com.pantrixui.android.components.data.datatable.DataTableLayout
import com.pantrixui.android.components.data.datatable.DataTablePin
import com.pantrixui.android.components.data.datatable.DataTableSort
import com.pantrixui.android.components.data.datatable.DataTableTone
import com.pantrixui.android.components.data.datatable.DataTableVariant
import com.pantrixui.android.components.data.datatable.PantrixDataTable
import com.pantrixui.android.components.data.diffview.DiffKind
import com.pantrixui.android.components.data.diffview.DiffLayout
import com.pantrixui.android.components.data.diffview.DiffLine
import com.pantrixui.android.components.data.diffview.DiffViewColors
import com.pantrixui.android.components.data.diffview.DiffViewState
import com.pantrixui.android.components.data.diffview.PantrixDiffView
import com.pantrixui.android.components.data.graph.GraphDirection
import com.pantrixui.android.components.data.graph.GraphFoldButton
import com.pantrixui.android.components.data.graph.GraphGround
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphLinkShape
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.GraphState
import com.pantrixui.android.components.data.graph.GraphStyle
import com.pantrixui.android.components.data.graph.PantrixGraph
import com.pantrixui.android.components.data.jsonview.JsonViewColors
import com.pantrixui.android.components.data.jsonview.JsonViewStyle
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView
import com.pantrixui.android.components.data.listitem.ListItemControl
import com.pantrixui.android.components.data.listitem.ListItemDivider
import com.pantrixui.android.components.data.listitem.PantrixListItem
import com.pantrixui.android.components.data.pagination.PaginationColors
import com.pantrixui.android.components.data.pagination.PaginationLayout
import com.pantrixui.android.components.data.pagination.PaginationStyle
import com.pantrixui.android.components.data.pagination.PantrixPageJump
import com.pantrixui.android.components.data.pagination.PantrixPageSize
import com.pantrixui.android.components.data.pagination.PantrixPagination
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagTone
import com.pantrixui.android.components.data.tag.TagVariant
import com.pantrixui.android.components.data.treeview.PantrixTreeView
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeRowAction
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.ControlPosition
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.LocalPantrixMotion
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * A carousel five ways: four slides, the second on screen, with a dot for each and no buttons, as a swipe turns them;
 * cards whose neighbours show at the sides, counted, with the buttons and the first of them at rest on the first
 * slide; twelve slides, more than a row of dots tells, counted without buttons;
 * one on the brand's colour, its dots and buttons written in what the theme pairs with it; and one in colours of its
 * own on its last slide. Those that turn by themselves have a scene of their own, [CarouselTurningScene]: a picture is
 * as tall as its window, and all seven do not fit in one.
 */
@Composable
internal fun CarouselScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixCarousel(pageCount = 4, currentPage = 1, onPageChange = {}) { index -> Slide(index) }
        PantrixCarousel(
            pageCount = 4,
            currentPage = 0,
            onPageChange = {},
            style = CarouselStyle(
                peek = 24.dp,
                indicator = CarouselIndicator.Count,
                controls = CarouselControls.Always
            )
        ) { index -> Slide(index) }
        PantrixCarousel(
            pageCount = 12,
            currentPage = 6,
            onPageChange = {},
            style = CarouselStyle(controls = CarouselControls.Never)
        ) { index -> Slide(index) }
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixCarousel(
                pageCount = 3,
                currentPage = 1,
                onPageChange = {},
                modifier = Modifier.padding(PantrixTheme.spacing.md),
                style = CarouselStyle(controls = CarouselControls.Always)
            ) { index -> Slide(index) }
        }
        PantrixCarousel(
            pageCount = 3,
            currentPage = 2,
            onPageChange = {},
            style = CarouselStyle(controls = CarouselControls.Always),
            colors = CarouselColors(
                indicator = colors.success.color,
                indicatorTrack = colors.warning.color,
                control = colors.danger.color
            )
        ) { index -> Slide(index) }
    }
}

/**
 * A carousel that turns by itself, two ways: a gallery that goes round, its buttons at the slides' sides and its dots
 * at their foot, on the carousel's own fill, with the button that stops it; and one with that button under the slides,
 * beside the dots.
 *
 * They are drawn where the theme moves, which a scene's theme does not: a carousel does not turn by itself where
 * motion is reduced, and has no button to stop it. They stay a minute on a slide, and are not caught turning.
 */
@Composable
internal fun CarouselTurningScene() {
    PageFrame {
        CompositionLocalProvider(LocalPantrixMotion provides PantrixMotion(reduceMotion = false)) {
            PantrixCarousel(
                pageCount = 4,
                currentPage = 1,
                onPageChange = {},
                loop = true,
                autoAdvanceMillis = CAROUSEL_STAY_MILLIS,
                style = CarouselStyle(controls = CarouselControls.Always, placement = CarouselPlacement.Overlaid)
            ) { index -> Slide(index, height = CAROUSEL_GALLERY_HEIGHT) }
            PantrixCarousel(
                pageCount = 3,
                currentPage = 0,
                onPageChange = {},
                autoAdvanceMillis = CAROUSEL_STAY_MILLIS,
                style = CarouselStyle(controls = CarouselControls.Always)
            ) { index -> Slide(index) }
        }
    }
}

/**
 * A code block four ways. A part of a file, numbered from where it started there, coloured by the tokens it is
 * given, with a finding under the line it is about and a band behind another. Code on a fill of the brand's, which
 * writes it in the one colour that reads there. A command too long for its line, which goes on under itself. And a
 * line with two tabs at its header's start, nearer the side than the line, a heavier line under the header and the
 * code in a smaller type.
 */
@Composable
internal fun CodeBlockScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixCodeBlock(
            lines = codeLines(CODE_REVIEWED, CODE_REVIEWED.tokens()).map { line ->
                val finding = CodeMark(CodeTone.Danger, "It may be null here.", "kotlin:S2259")
                when {
                    "!!" in line.text -> line.copy(mark = finding)
                    "keep" in line.text -> line.copy(mark = CodeMark(CodeTone.Primary))
                    else -> line
                }
            },
            title = "AuthRepository.kt",
            language = "Kotlin",
            icon = PantrixIcons.Folder,
            lineNumbers = true,
            firstLineNumber = 98
        )
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixCodeBlock(
                code = CODE_REVIEWED,
                modifier = Modifier.padding(PantrixTheme.spacing.sm),
                tokens = CODE_REVIEWED.tokens(),
                colors = CodeBlockColors(container = Color.Transparent)
            )
        }
        PantrixCodeBlock(code = CODE_COMMAND, language = "Shell", softWrap = true, selectable = false)
        val type = PantrixTheme.typography
        PantrixCodeBlock(
            code = CODE_DEPENDENCY,
            style = CodeBlockStyle(headerLineWidth = 2.dp, headerHorizontalPadding = PantrixTheme.spacing.xs),
            leading = {
                PantrixText(text = "Kotlin", style = type.label)
                PantrixText(text = "Groovy", style = type.label, color = colors.textSecondary)
            },
            textStyle = type.caption.copy(fontFamily = type.code.fontFamily)
        )
    }
}

/**
 * A code editor three ways. A file of settings coloured by the app's highlighter, its lines numbered, a line of it
 * marked with its message under it, where the caret is, and a stretch underlined with a dot before its line. The find
 * bar open over the same file, its search's matches filled and ticked on the scroll bar, the first one selected. And a
 * disabled editor without line numbers.
 */
@Composable
internal fun CodeEditorScene() {
    val marked = remember {
        CodeEditorState(EDITOR_SETTINGS, initialSelection = TextRange(EDITOR_SETTINGS.indexOf("3,")))
    }
    val name = EDITOR_SETTINGS.indexOf("\"Formatico\"")
    val found = remember {
        CodeEditorState(EDITOR_SETTINGS).apply {
            find.search = CodeSearch("e")
            find.open()
        }
    }
    PageFrame {
        PantrixCodeEditor(
            state = marked,
            modifier = Modifier.height(EDITOR_HEIGHT),
            highlighter = SceneJsonHighlighter,
            lineMarks = mapOf(2 to CodeMark(CodeTone.Warning, "Version 3 is no longer read.")),
            rangeMarks = listOf(
                CodeRangeMark(name, name + EDITOR_NAME_LENGTH, CodeMark(CodeTone.Danger, "At most eight letters."))
            )
        )
        PantrixCodeEditor(state = found, modifier = Modifier.height(EDITOR_HEIGHT), highlighter = SceneJsonHighlighter)
        PantrixCodeEditor(
            state = remember { CodeEditorState(EDITOR_SETTINGS) },
            modifier = Modifier.height(EDITOR_HEIGHT),
            highlighter = SceneJsonHighlighter,
            lineNumbers = false,
            enabled = false
        )
    }
}

/**
 * A code editor whose long lines wrap: a file with a long line that goes on under itself, its number by its first
 * row, on the band of a mark with a sign in the gutter, and its value highlighted over the row where it wraps.
 */
@Composable
internal fun CodeEditorWrapScene() {
    val state = remember { CodeEditorState(EDITOR_WRAPPED) }
    val value = EDITOR_WRAPPED.indexOf("\"A line")
    PageFrame {
        PantrixCodeEditor(
            state = state,
            modifier = Modifier.height(EDITOR_WRAPPED_HEIGHT),
            highlighter = SceneJsonHighlighter,
            lineMarks = mapOf(2 to CodeMark(CodeTone.Warning, gutter = "~")),
            rangeMarks = listOf(
                CodeRangeMark(value, value + EDITOR_WRAPPED_VALUE, CodeMark(CodeTone.Warning), CodeRangeStyle.Highlight)
            ),
            softWrap = true
        )
    }
}

/** Keys before a colon, strings, numbers and words: as much of JSON as the scene shows. */
private object SceneJsonHighlighter : CodeHighlighter<Unit> {
    override val initialState = Unit

    override fun highlight(
        line: String,
        state: Unit
    ): CodeHighlight<Unit> {
        val tokens = Regex("\"[^\"]*\"\\s*:|\"[^\"]*\"|-?\\d+|true|false|null").findAll(line).map { match ->
            val key = match.value.endsWith(":")
            val kind = when {
                key -> CodeTokenKind.Property
                match.value.startsWith("\"") -> CodeTokenKind.StringLiteral
                match.value.first().isLetter() -> CodeTokenKind.Keyword
                else -> CodeTokenKind.Number
            }
            // A key's run ends at its closing quote, and leaves the colon to the punctuation.
            val end = if (key) match.range.first + match.value.lastIndexOf('"') + 1 else match.range.last + 1
            CodeToken(match.range.first, end, kind)
        }
        return CodeHighlight(tokens.toList(), state)
    }
}

/** How tall each editor of the scene is: the whole file, and room under it for a mark's message. */
private val EDITOR_HEIGHT = 160.dp

/** How long the quoted name the stretch is drawn under is. */
private const val EDITOR_NAME_LENGTH = 11

/** How tall the editor whose lines wrap is: its file whole, the long line's rows among it. */
private val EDITOR_WRAPPED_HEIGHT = 240.dp

/** How long the value that is highlighted is. */
private const val EDITOR_WRAPPED_VALUE = 70

private const val EDITOR_WRAPPED =
    "{\n" +
        "  \"name\": \"Formatico\",\n" +
        "  \"about\": \"A line too long for the window goes on under itself when lines wrap.\",\n" +
        "  \"version\": 3\n" +
        "}"

private const val EDITOR_SETTINGS =
    "{\n" +
        "  \"name\": \"Formatico\",\n" +
        "  \"version\": 3,\n" +
        "  \"telemetry\": false\n" +
        "}"

/**
 * A tree view two ways, one under the other. Folders and files, one file chosen, the files' sizes at their rows'
 * ends and a guide down each open branch. Permissions by checkboxes under a filter: the branch it opened, the letters
 * it found marked, the branch partly checked, and a permission that cannot be checked.
 *
 * No taller than the shortest of the three windows it is drawn in: a row is 48dp on Android, and a scene that is
 * taller than its window is cut.
 */
@Composable
internal fun TreeViewScene() {
    PageFrame {
        PantrixTreeView(
            nodes = TREE_FILES,
            expanded = setOf("app", "app/src"),
            onExpandedChange = {},
            selection = TreeSelection.Single,
            selected = setOf("app/src/App.kt"),
            onSelectionChange = {},
            guides = true
        )
        PantrixTreeView(
            nodes = TREE_PERMISSIONS,
            expanded = emptySet(),
            onExpandedChange = {},
            selection = TreeSelection.Checkbox,
            selected = setOf("users.view"),
            onSelectionChange = {},
            filter = "user"
        )
    }
}

/**
 * A graph from the start to the end: an order's root, its parts with their keys over the links, one part open on
 * two items and one closed, the chosen card marked, its own zoom buttons in its corner, on a ground of dots. Under it
 * a graph from the top down whose steps two links come to, laid out in layers, its links at right angles with heads,
 * one passing a layer and one that closes a circle drawn back in dashes, on a plain ground. Both are fitted to their
 * views before they are laid out.
 */
@Composable
internal fun GraphScene() {
    PageFrame {
        PantrixGraph(
            nodes = GRAPH_ORDER.map { GraphNode(key = it, label = it, size = DpSize(104.dp, 32.dp)) },
            links = GRAPH_ORDER_LINKS,
            modifier = Modifier.fillMaxWidth().height(200.dp),
            state = remember { GraphState().apply { fit() } },
            selectedKey = "customer",
            onSelect = {},
            expanded = setOf("order", "items"),
            onExpandedChange = {}
        ) { node ->
            Row(
                modifier = Modifier.fillMaxHeight().padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrixText(text = node.label, modifier = Modifier.weight(1f))
                GraphFoldButton()
            }
        }
        PantrixGraph(
            nodes = GRAPH_STEPS.map { GraphNode(key = it, label = it, size = DpSize(72.dp, 28.dp)) },
            links = GRAPH_STEP_LINKS,
            modifier = Modifier.fillMaxWidth().height(260.dp),
            state = remember { GraphState().apply { fit() } },
            direction = GraphDirection.TopToBottom,
            ground = GraphGround.Plain,
            zoomButtons = false,
            style = GraphStyle(linkShape = GraphLinkShape.Elbow, arrowSize = 6.dp, layerGap = 32.dp)
        ) { node ->
            Box(Modifier.fillMaxSize().padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                PantrixText(text = node.label)
            }
        }
    }
}

private val GRAPH_ORDER = listOf("order", "customer", "items", "shipping", "first", "second")

private val GRAPH_ORDER_LINKS = listOf(
    GraphLink("order", "customer", "customer"),
    GraphLink("order", "items", "items"),
    GraphLink("order", "shipping", "shipping"),
    GraphLink("items", "first", "[0]"),
    GraphLink("items", "second", "[1]"),
    GraphLink("shipping", "first")
)

private val GRAPH_STEPS = listOf("code", "build", "unit", "ui", "sign", "ship")

private val GRAPH_STEP_LINKS = listOf(
    GraphLink("code", "build"),
    GraphLink("build", "unit"),
    GraphLink("build", "ui"),
    GraphLink("unit", "sign"),
    GraphLink("ui", "sign"),
    GraphLink("build", "sign"),
    GraphLink("sign", "ship"),
    GraphLink("ship", "unit")
)

/**
 * A tree of many rows in a room of its own, as a document's values stand: the keys in the theme's primary colour and
 * the code's type, each value's kind at its row's end, a link's action after it, a guide down each open branch beside
 * every row, and one value chosen. The room is six rows on Android, and the rows under it are out of view.
 */
@Composable
internal fun LazyTreeViewScene() {
    PageFrame {
        val key = PantrixTheme.colors.primary.color
        PantrixLazyTreeView(
            nodes = documentOf(key),
            expanded = setOf("$", "$.tags"),
            onExpandedChange = {},
            modifier = Modifier.height(288.dp),
            selection = TreeSelection.Single,
            selected = setOf("$.tags[0]"),
            onSelectionChange = {},
            guides = true,
            trailing = { node -> DOCUMENT_KINDS[node.key]?.let { PantrixTag(text = it) } },
            style = TreeViewStyle(labelRole = TypeRole.Code),
            rowAction = { node ->
                if (node.key == "$.web") TreeRowAction(PantrixIcons.ExternalLink, "Open link") {} else null
            }
        )
    }
}

/** A document of a person for a lazy tree's scene, its keys drawn in [key]: more rows than its room shows. */
private fun documentOf(key: Color): List<TreeNode> {
    fun value(
        at: String,
        name: String,
        value: String = "",
        children: List<TreeNode> = emptyList()
    ) = TreeNode(
        key = at,
        label = if (value.isEmpty()) name else "$name: $value",
        children = children,
        styledLabel = buildAnnotatedString {
            withStyle(SpanStyle(color = key)) { append(name) }
            if (value.isNotEmpty()) append(": $value")
        }
    )
    val tags = listOf(value("$.tags[0]", "0", "\"maths\""), value("$.tags[1]", "1", "\"engines\""))
    val rest = (1..DOCUMENT_NOTES).map { value("$.note$it", "note$it", "\"…\"") }
    return listOf(
        value(
            "$",
            "person",
            children = listOf(
                value("$.name", "name", "\"Ada\""),
                value("$.web", "web", "\"ada.example\""),
                value("$.tags", "tags", children = tags),
                value("$.born", "born", "1815")
            ) + rest
        )
    )
}

/** How many notes a lazy tree's scene's document holds after its values: more than its room shows. */
private const val DOCUMENT_NOTES = 6

/** The kind of each value of a lazy tree's scene, by its key. */
private val DOCUMENT_KINDS = mapOf(
    "$" to "object",
    "$.name" to "string",
    "$.web" to "link",
    "$.tags" to "array",
    "$.born" to "number"
)

/** The folders and files of a tree view's scene. */
private val TREE_FILES = listOf(
    TreeNode(
        key = "app",
        label = "app",
        icon = PantrixIcons.Folder,
        children = listOf(
            TreeNode(
                key = "app/src",
                label = "src",
                icon = PantrixIcons.Folder,
                children = listOf(
                    TreeNode(key = "app/src/App.kt", label = "App.kt", trailing = "4 KB"),
                    TreeNode(key = "app/src/Theme.kt", label = "Theme.kt", trailing = "2 KB")
                )
            ),
            TreeNode(key = "app/test", label = "test", icon = PantrixIcons.Folder, hasChildren = true)
        )
    ),
    TreeNode(key = "docs", label = "docs", icon = PantrixIcons.Folder, hasChildren = true)
)

/** The permissions of a tree view's scene: deleting users cannot be granted. */
private val TREE_PERMISSIONS = listOf(
    TreeNode(
        key = "users",
        label = "Users",
        children = listOf(
            TreeNode(key = "users.view", label = "View users"),
            TreeNode(key = "users.edit", label = "Edit users"),
            TreeNode(key = "users.delete", label = "Delete users", enabled = false)
        )
    ),
    TreeNode(key = "billing", label = "Invoices", children = listOf(TreeNode(key = "billing.pay", label = "Pay")))
)

/**
 * Rows of a list: an inbox's, each led by an avatar with the time at the end of its title's line, the second one
 * chosen, parted by lines from where their text starts; settings that lead on, led by an icon, with a value and a
 * chevron at their end and a line across, and one that is a switch as a whole; a row to be chosen, a checkbox as a
 * whole with its box at the start; a row of three lines with a tag at its end, read and not pressed; and a row that
 * cannot be pressed.
 */
@Composable
internal fun ListItemScene() {
    ScreenshotFrame {
        Column {
            listOf("Ayşe Demir" to "AD", "Mert Kaya" to "MK").forEachIndexed { index, (name, initials) ->
                PantrixListItem(
                    headline = name,
                    supportingText = if (index == 0) "The agenda of Monday's meeting" else "The design files are ready",
                    trailingText = if (index == 0) "12:40" else "11:05",
                    leading = { PantrixAvatar(contentDescription = null, initials = initials) },
                    selected = index == 1,
                    onClick = {},
                    divider = ListItemDivider.Inset
                )
            }
            PantrixListItem(
                headline = "Downloads",
                trailingText = "Wi-Fi only",
                leading = { PantrixIcon(PantrixIcons.Download, contentDescription = null) },
                chevron = true,
                onClick = {},
                divider = ListItemDivider.Full
            )
            PantrixListItem(
                headline = "Dark mode",
                checked = true,
                onCheckedChange = {},
                supportingText = "Easier on the eyes at night",
                leading = { PantrixIcon(PantrixIcons.Moon, contentDescription = null) },
                divider = ListItemDivider.Full
            )
            PantrixListItem(
                headline = "Invoice",
                checked = true,
                onCheckedChange = {},
                control = ListItemControl.Checkbox,
                controlPosition = ControlPosition.Start,
                divider = ListItemDivider.Full
            )
            PantrixListItem(
                headline = "Order 1042",
                overline = "28 October",
                supportingText = "Two books and a notebook. Shipped, and expected to arrive tomorrow.",
                trailing = { PantrixTag(text = "On its way", tone = TagTone.Info) },
                divider = ListItemDivider.Full
            )
            PantrixListItem(
                headline = "Backup",
                supportingText = "Not in your plan",
                leading = { PantrixIcon(PantrixIcons.Upload, contentDescription = null) },
                chevron = true,
                onClick = {},
                enabled = false
            )
        }
    }
}

/**
 * A tag in each tone in each variant, one variant to a row; an icon and a dot before the words, on the pale fill, on
 * the full colour and with no fill; on a fill that is not the theme's ground, where an outlined tag is written as
 * what is written there; and words cut where the room ends.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TagScene() {
    ScreenshotFrame {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.xs)
        TagVariant.entries.forEach { variant ->
            FlowRow(horizontalArrangement = between, verticalArrangement = between) {
                TagTone.entries.forEach { tone -> PantrixTag(text = tone.name, tone = tone, variant = variant) }
            }
        }
        FlowRow(horizontalArrangement = between, verticalArrangement = between) {
            PantrixTag(text = "Verified", tone = TagTone.Success, icon = PantrixIcons.Check)
            PantrixTag(text = "Online", tone = TagTone.Success, dot = true)
            PantrixTag(text = "Outage", tone = TagTone.Danger, variant = TagVariant.Solid, dot = true)
            PantrixTag(text = "Live", tone = TagTone.Info, variant = TagVariant.Outline, dot = true)
        }
        PantrixSurface(color = PantrixTheme.colors.primary.color) {
            Row(modifier = Modifier.padding(PantrixTheme.spacing.sm), horizontalArrangement = between) {
                PantrixTag(text = "New", tone = TagTone.Success)
                PantrixTag(text = "Limited", tone = TagTone.Warning, variant = TagVariant.Solid)
                PantrixTag(text = "Version 2.4", variant = TagVariant.Outline, dot = true)
            }
        }
        PantrixTag(
            text = "Three changes are waiting for review",
            modifier = Modifier.widthIn(max = TAG_NARROW),
            tone = TagTone.Warning
        )
    }
}

/** The room of a tag whose words are cut in a tag's scene. */
private val TAG_NARROW = 160.dp

/** The runs of this code that the scene colours, found by their words: a scene has no reader of a language. */
private fun String.tokens(): List<CodeToken> = listOf(
    "suspend" to CodeTokenKind.Keyword,
    "fun" to CodeTokenKind.Keyword,
    "String" to CodeTokenKind.Type,
    "val" to CodeTokenKind.Keyword,
    "// Fresh for an hour." to CodeTokenKind.Comment,
    "3600" to CodeTokenKind.Number,
    "return" to CodeTokenKind.Keyword
).map { (word, kind) -> CodeToken(indexOf(word), indexOf(word) + word.length, kind) }

/**
 * A JSON view four ways: a document open to its first level, with a value of every kind and an array and an object
 * folded behind how many things they hold, its lines numbered and what a search found marked, in a name's value and
 * on the folded object that holds some of it; one on the brand's colour with no fill of its own, written in what the
 * theme pairs with it inside an edge that is a share of that; one in colours of its own, its lines closer and its
 * levels further in, without the button that copies; and a text that is not JSON, as it is under the note that says
 * where the reading stopped. A guide runs down from every open value, and the button stands in each view's corner.
 *
 * No taller than the shortest of the three windows it is drawn in: a line is 28dp on a phone, and a scene that is
 * taller than its window is cut.
 */
@Composable
internal fun JsonViewScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        // What is open is given, so that the search opens nothing: the object that holds "London" stays folded.
        PantrixJsonView(
            json = JSON_PERSON,
            expanded = setOf(""),
            onExpandedChange = {},
            search = "lo",
            lineNumbers = true
        )
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixJsonView(
                json = JSON_PLAN,
                modifier = Modifier.padding(PantrixTheme.spacing.sm),
                colors = JsonViewColors(container = Color.Transparent)
            )
        }
        PantrixJsonView(
            json = JSON_READINGS,
            copyable = false,
            style = JsonViewStyle(linePadding = 1.dp, indent = 28.dp),
            colors = JsonViewColors(
                container = colors.background,
                key = colors.info.color,
                string = colors.danger.color,
                number = colors.success.color,
                literal = colors.warning.color,
                punctuation = colors.textPrimary,
                border = colors.borderStrong,
                guide = colors.borderStrong
            )
        )
        PantrixJsonView(json = JSON_BROKEN)
    }
}

/**
 * Two versions of a small file compared. Side by side under their names, with how many lines were put in and taken
 * out: a line written otherwise, its changed words on a stronger share of each side's fill, a line taken out across
 * from crossed room, one put in, and the first change shown with its bar. Under it the same in one column, a
 * change's lines taken out over the lines it put in, each with both texts' numbers, in the view's own colours. Last,
 * two lines side by side with marks: an unchanged one on an info band, and one put in with a finding's bar, its
 * message, what said so under it and an action.
 */
@Composable
internal fun DiffViewScene() {
    val shown = remember { DiffViewState().apply { shownChange = 0 } }
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixDiffView(
            before = DIFF_BEFORE,
            after = DIFF_AFTER,
            layout = DiffLayout.SideBySide,
            beforeTitle = "saved.json",
            afterTitle = "edited.json",
            state = shown
        )
        PantrixDiffView(
            before = DIFF_BEFORE,
            after = DIFF_AFTER,
            layout = DiffLayout.Unified,
            colors = DiffViewColors(removed = colors.warning.container, added = colors.info.container)
        )
        PantrixDiffView(lines = remember { MARKED_DIFF }, layout = DiffLayout.SideBySide)
    }
}

/** An unchanged line on an info band, and a line put in marked with a finding and an action. */
private val MARKED_DIFF = listOf(
    DiffLine(DiffKind.Unchanged, "{", "{", 1, 1).copy(afterMark = CodeMark(CodeTone.Info)),
    DiffLine(DiffKind.Added, null, "  \"team\": \"engines\"", afterNumber = 2).copy(
        afterMark = CodeMark(
            CodeTone.Danger,
            message = "A team is set without a review.",
            source = "policy",
            actions = listOf(CodeMarkAction("Review") {})
        )
    )
)

/**
 * Data tables as a page draws them, each a table at the frame's width but the last. One inside an edge, ordered by
 * two columns, its first row closed and fainter, its second chosen and its third in the danger tone, with what is
 * chosen written over the header. A grid on stripes under a band of the neutral role, its first row opened by the
 * chevron at its end, whose columns do not fit: the name stays at the start and the others scroll under it, by the
 * bar a pointer is given, and the header of the total is in the info tone. One that is waiting for its rows, its
 * headers in small letters set apart. Last, the list a narrow table becomes: a record's values under one another,
 * and the names of the columns that sort over them.
 *
 * No taller than the lowest of the three windows it is drawn in: a table that is told a height scrolls its rows in
 * it, and a scene taller than its window would show the last table lower than it is.
 */
@Composable
internal fun DataTableScene() {
    val order = listOf(DataTableSort("city"), DataTableSort("total", descending = true))
    PageFrame {
        PantrixDataTable(
            rows = TABLE_ROWS,
            columns = TABLE_COLUMNS,
            rowKey = { it.name },
            rowEnabled = { it.name != "Ada" },
            rowTone = { guest -> DataTableTone.Danger.takeIf { guest.name == "Alan" } },
            sort = order,
            onSortChange = {},
            selected = setOf("Grace"),
            onSelectionChange = {},
            toolbar = { PantrixText(PantrixTheme.strings.selectedCount(1)) },
            variant = DataTableVariant.Bordered,
            layout = DataTableLayout.Table
        )
        PantrixDataTable(
            rows = TABLE_ROWS.take(2),
            columns = TABLE_WIDE_COLUMNS,
            rowKey = { it.name },
            expanded = setOf("Ada"),
            onExpandedChange = {},
            rowDetail = { PantrixText("${it.name} lives in ${it.city}.") },
            variant = DataTableVariant.Grid,
            striped = true,
            layout = DataTableLayout.Table,
            colors = DataTableColors(headerContainer = PantrixTheme.colors.neutral.container)
        )
        PantrixDataTable(
            rows = TABLE_ROWS,
            columns = TABLE_COLUMNS,
            loading = true,
            loadingRows = 1,
            layout = DataTableLayout.Table,
            headerTextStyle = PantrixTheme.typography.caption.copy(letterSpacing = TABLE_HEADER_SPACING)
        )
        PantrixDataTable(
            rows = TABLE_ROWS.take(1),
            columns = TABLE_COLUMNS,
            rowKey = { it.name },
            sort = order.take(1),
            onSortChange = {},
            onSelectionChange = {},
            variant = DataTableVariant.Bordered
        )
    }
}

/** A slide of a carousel in a scene: a card of one of the theme's soft fills, with its number in it. */
@Composable
private fun Slide(
    index: Int,
    height: Dp = CAROUSEL_SLIDE_HEIGHT
) {
    val colors = PantrixTheme.colors
    val fills = listOf(colors.info, colors.success, colors.warning, colors.danger)
    val role = fills[index % fills.size]
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = role.container, contentColor = role.onContainer) {
        Box(modifier = Modifier.fillMaxWidth().height(height), contentAlignment = Alignment.Center) {
            PantrixText(text = "Slide ${index + 1}")
        }
    }
}

/**
 * A pagination nine ways: twenty pages on the fifth, by numbers where the frame has the room and as previous, the
 * page's place and next where it has not; forty pages with the buttons that go to the first and to the last, which
 * leave the numbers less room, so that the row shows no page beside the one on screen; three pages on the second,
 * every item one that is pressed; the page on
 * screen between two gaps; the short row a style asks for, on its first page, where previous cannot be pressed; a
 * row that cannot be pressed at all; one on the brand's colour, written in what the theme pairs with it; one in
 * colours of its own with smaller round items further apart; and one read from the right, its arrows turned.
 */
@Composable
internal fun PaginationScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixPagination(page = 5, pageCount = 20, onPageChange = {})
        PantrixPagination(page = 12, pageCount = 40, onPageChange = {}, firstAndLast = true)
        PantrixPagination(page = 2, pageCount = 3, onPageChange = {})
        PantrixPagination(page = 10, pageCount = 20, onPageChange = {}, siblingCount = 0, boundaryCount = 0)
        PantrixPagination(
            page = 1,
            pageCount = 10,
            onPageChange = {},
            style = PaginationStyle(layout = PaginationLayout.Compact)
        )
        PantrixPagination(page = 2, pageCount = 3, onPageChange = {}, enabled = false)
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixPagination(
                page = 2,
                pageCount = 3,
                onPageChange = {},
                modifier = Modifier.padding(PantrixTheme.spacing.sm)
            )
        }
        PantrixPagination(
            page = 3,
            pageCount = 3,
            onPageChange = {},
            style = PaginationStyle(itemSize = 28.dp, itemShape = ShapeRole.Full, itemGap = 8.dp),
            colors = PaginationColors(
                content = colors.success.color,
                control = colors.warning.color,
                selectedContainer = colors.danger.color,
                selectedContent = colors.danger.onColor
            )
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(modifier = Modifier.fillMaxWidth()) {
                PantrixPagination(page = 2, pageCount = 3, onPageChange = {})
            }
        }
    }
}

/**
 * A choice of page size five ways: twenty-five rows of the sizes a row has by itself; a size that is none of the
 * three it is given, shown as the choice all the same; one that cannot be used; one on the brand's colour, its words
 * written in what the theme pairs with it; and one read from the right, its words at the right.
 */
@Composable
internal fun PageSizeScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixPageSize(pageSize = 25, onPageSizeChange = {})
        PantrixPageSize(pageSize = 15, onPageSizeChange = {}, pageSizes = PAGE_SIZES_OF_A_LIST)
        PantrixPageSize(pageSize = 10, onPageSizeChange = {}, enabled = false)
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixPageSize(pageSize = 50, onPageSizeChange = {}, modifier = Modifier.padding(PantrixTheme.spacing.sm))
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(modifier = Modifier.fillMaxWidth()) { PantrixPageSize(pageSize = 25, onPageSizeChange = {}) }
        }
    }
}

/**
 * A field that goes to a page five ways: one of forty pages, as wide as two digits need; one of twelve thousand,
 * wider by its five; one that cannot be used; one on the brand's colour; and one read from the right.
 */
@Composable
internal fun PageJumpScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixPageJump(pageCount = 40, onPageChange = {})
        PantrixPageJump(pageCount = 12000, onPageChange = {})
        PantrixPageJump(pageCount = 40, onPageChange = {}, enabled = false)
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixPageJump(pageCount = 40, onPageChange = {}, modifier = Modifier.padding(PantrixTheme.spacing.sm))
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(modifier = Modifier.fillMaxWidth()) { PantrixPageJump(pageCount = 40, onPageChange = {}) }
        }
    }
}

/** A row of a table in a scene: a name, which is its key, a city and a total. */
private data class TableGuest(
    val name: String,
    val city: String,
    val total: Int
)

private val TABLE_ROWS = listOf(
    TableGuest(name = "Ada", city = "London", total = 1240),
    TableGuest(name = "Grace", city = "New York", total = 320),
    TableGuest(name = "Alan", city = "London", total = 8750)
)

/**
 * Three columns narrow enough to stand side by side in the frame, beside a box: the last two sort, and have a
 * little more of the width for the arrow and the place in the order beside their names.
 */
private val TABLE_COLUMNS = listOf(
    DataTableColumn.text<TableGuest>(key = "name", header = "Name", weight = 0.8f, minWidth = 60.dp) { it.name },
    DataTableColumn.text(key = "city", header = "City", weight = 1.1f, minWidth = 60.dp, sortable = true) {
        it.city
    },
    DataTableColumn.text(
        key = "total",
        header = "Total",
        weight = 1.1f,
        minWidth = 60.dp,
        alignment = Alignment.End,
        comparator = compareBy { it.total }
    ) { it.total.toString() }
)

/** A name pinned at the start and three columns that do not fit beside it. */
private val TABLE_WIDE_COLUMNS = listOf(
    DataTableColumn.text<TableGuest>(key = "name", header = "Name", width = 90.dp, pin = DataTablePin.Start) {
        it.name
    },
    DataTableColumn.text(key = "city", header = "City", width = 110.dp) { it.city },
    DataTableColumn.text(
        key = "total",
        header = "Total",
        width = 110.dp,
        alignment = Alignment.End,
        tone = DataTableTone.Info
    ) { it.total.toString() },
    DataTableColumn.text(key = "country", header = "Country", width = 110.dp) { "United Kingdom" }
)

/** How far apart the letters of the third table's headers stand. */
private val TABLE_HEADER_SPACING = 0.8.sp

/** One line of a build file, in the form its tabs choose. */
private const val CODE_DEPENDENCY = """implementation("com.pantrixui:components:0.1.0")"""

private val CAROUSEL_SLIDE_HEIGHT = 56.dp

/** A slide tall enough for the buttons at its sides and the dots at its foot to stand apart. */
private val CAROUSEL_GALLERY_HEIGHT = 120.dp

/** A minute: long enough for a carousel that turns by itself not to be caught turning. */
private const val CAROUSEL_STAY_MILLIS = 60_000

/** A list's own sizes of a page: fifteen rows, the size the scene shows as chosen, is none of them. */
private const val PAGE_SIZE_SMALL = 5

private const val PAGE_SIZE_MIDDLE = 10

private const val PAGE_SIZE_LARGE = 20

private val PAGE_SIZES_OF_A_LIST = listOf(PAGE_SIZE_SMALL, PAGE_SIZE_MIDDLE, PAGE_SIZE_LARGE)

/** A small file before it was edited, and after: its age written otherwise, its city taken out, a team put in. */
private const val DIFF_BEFORE = "{\n  \"age\": 36,\n  \"city\": \"London\",\n  \"active\": true\n}"

private const val DIFF_AFTER = "{\n  \"age\": 37,\n  \"active\": true,\n  \"team\": \"engines\"\n}"

/** A document with a value of every kind: a string, a number, a word that is no number, and what folds. */

private const val JSON_PERSON =
    """{"id":42,"name":"Ada Lovelace","active":true,"manager":null,""" +
        """"tags":["math","engine","notes"],"address":{"city":"London","zip":"W1"},"notes":{}}"""

/** A short document, for a fill. */
private const val JSON_PLAN = """{"plan":"team","seats":12}"""

/** A document two levels deep, all open: what a wider indent sets in. */
private const val JSON_READINGS = """{"unit":"kPa","readings":[-1.5e3,null]}"""

/** A text with a comma after its last member, which JSON does not have. */
private const val JSON_BROKEN = """{"retries": 3,}"""

private const val CODE_REVIEWED =
    "suspend fun token(): String {\n" +
        "    val cached = cache.token!!\n" +
        "    // Fresh for an hour.\n" +
        "    cache.keep(cached, seconds = 3600)\n" +
        "    return cached.value\n" +
        "}"

private const val CODE_COMMAND =
    "./gradlew :ui:components:jvmTest --tests 'com.pantrixui.components.CodeBlockTest' --offline --console=plain"
