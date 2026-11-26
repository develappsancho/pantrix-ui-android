package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewColors
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a tree is drawn in, either of the two of one kind of row, in colours told apart: the chosen row's fill and
 * what is written on it, the rows' labels, what stands at their ends, a row that cannot be chosen, the guides, what a
 * filter found, and all of it on a fill. On the colour page a dp is four pixels, and a row on Android is 48dp.
 */
@OptIn(ExperimentalTestApi::class)
abstract class TreeColorsBehaviourTest {
    /** The tree under test. */
    internal abstract val kind: TreeKind

    private val tree = listOf(
        TreeNode(
            "a",
            "Alpha",
            listOf(
                TreeNode("a1", "Apple", trailing = "12"),
                TreeNode("a2", "Avocado", enabled = false),
                TreeNode("a3", "Apricot")
            )
        ),
        TreeNode("b", "Beta")
    )

    @Composable
    private fun Tree(
        nodes: List<TreeNode> = tree,
        filter: String = "",
        colors: TreeViewColors? = null,
        guides: Boolean = true,
        selection: TreeSelection = TreeSelection.Single,
        style: TreeViewStyle? = null
    ) {
        Box(Modifier.width(240.dp)) {
            kind.Draw(
                nodes = nodes,
                expanded = setOf("a"),
                onExpandedChange = {},
                selection = selection,
                selected = setOf("a1"),
                onSelectionChange = {},
                filter = filter,
                guides = guides,
                style = style,
                colors = colors,
                tagKey = KEY
            )
        }
    }

    /**
     * The chosen row is filled with the primary role's soft fill across the tree and written in its pair; the other
     * rows are written in the theme's text, what stands at their ends in its second text, and a row that cannot be
     * chosen in its disabled text.
     */
    @Test
    fun the_chosen_row_is_filled_and_the_rest_written_in_the_theme_s_texts() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Tree() } }
        val apple = drawnAs(row("a1"))
        assertClose(TOLD_APART.primary.container, apple[apple.width - 8, apple.height / 2], "the chosen row's fill")
        assertEquals(TOLD_APART.primary.onContainer, inkOf("Apple"))
        assertEquals(TOLD_APART.primary.onContainer, inkOf("12"), "what stands at its end, on its fill")
        assertEquals(TOLD_APART.textPrimary, inkOf("Alpha"))
        assertEquals(TOLD_APART.textDisabled, inkOf("Avocado"))
        // The rows under the window's foot cannot be drawn apart: Alpha's is the row that is not chosen here.
        val alpha = drawnAs(row("a"))
        assertClose(COLOR_PAGE, alpha[alpha.width - 8, alpha.height / 2], "no fill under a row that is not chosen")
        // Alpha's twisty is the theme's second text.
        val twisty = twistyOf("a")
        assertTrue(twisty.shows(TOLD_APART.textSecondary), "the twisty")
    }

    /**
     * A styled label keeps its colours on a row that is neither chosen nor faint. The chosen row writes all of it in
     * the selection's pair, and a row that cannot be chosen in the disabled text; both keep its other styles.
     */
    @Test
    fun a_styled_label_gives_up_its_colours_on_the_chosen_row_and_on_a_faint_one() = runComposeUiTest {
        fun styled(key: String, label: String, enabled: Boolean = true) = TreeNode(
            key,
            label,
            enabled = enabled,
            styledLabel = buildAnnotatedString {
                withStyle(SYNTAX) { append(label.dropLast(1)) }
                withStyle(MARK) { append(label.last()) }
            }
        )
        val fruit = listOf(styled("a1", "Apple"), styled("a2", "Avocado", enabled = false), styled("a3", "Apricot"))
        val nodes = listOf(TreeNode("a", "Alpha", fruit))
        setContent { ColorPage(colors = TOLD_APART) { Tree(nodes = nodes) } }

        fun spansOf(text: String) = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsProperties.Text].single().spanStyles.map { it.item }

        fun spanOf(text: String) = spansOf(text).first()
        assertEquals(listOf(SYNTAX, MARK), spansOf("Apricot"), "a row neither chosen nor faint")
        assertTrue(drawnAs(row("a3")).shows(SYNTAX.color), "Apricot in its own colour")
        assertEquals(SYNTAX.copy(color = Color.Unspecified), spanOf("Apple"), "the chosen row")
        assertEquals(TOLD_APART.primary.onContainer, inkOf("Apple"))
        assertTrue(!drawnAs(row("a1")).shows(SYNTAX.color), "Apple in the selection's pair")
        assertEquals(MARK, spansOf("Apple").last(), "a mark on a fill of its own keeps its colour on the chosen row")
        assertEquals(SYNTAX.copy(color = Color.Unspecified), spanOf("Avocado"), "a row that cannot be chosen")
        assertEquals(TOLD_APART.textDisabled, inkOf("Avocado"))
        assertTrue(!drawnAs(row("a2")).shows(SYNTAX.color), "Avocado in the disabled text")
    }

    /**
     * The guide runs down from an open branch's twisty along what it holds, in the theme's divider: in the middle of
     * the twisty's column, past the rows that are not filled.
     */
    @Test
    fun the_guide_runs_down_from_the_twisty_in_the_divider() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Tree() } }
        // The row's padding is 8dp, and the twisty 20dp: its middle is 18dp in, 72 pixels.
        val apricot = drawnAs(row("a3"))
        assertClose(TOLD_APART.divider, apricot[72, apricot.height / 2], "the guide beside Apricot")
        assertClose(COLOR_PAGE, apricot[80, apricot.height / 2], "a line, and no more")
        val alpha = drawnAs(row("a"))
        assertTrue(!alpha.shows(TOLD_APART.divider), "none in the branch's own row")
    }

    /**
     * A guide a level down stands a level's indent further in, under that branch's twisty; from the right it stands
     * as far in from the right. A tree draws none unless it is asked to, and a guide as wide as nothing is none.
     */
    @Test
    fun the_guides_stand_under_their_twisties_and_only_where_asked_for() = runComposeUiTest {
        var guides by mutableStateOf(true)
        var style by mutableStateOf<TreeViewStyle?>(null)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        val deep = listOf(TreeNode("a", "Alpha", listOf(TreeNode("a1", "Apple", listOf(TreeNode("a1x", "Apple pie"))))))
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    kind.Draw(
                        nodes = deep,
                        expanded = setOf("a", "a1"),
                        onExpandedChange = {},
                        guides = guides,
                        style = style,
                        tagKey = KEY
                    )
                }
            }
        }
        // Apple pie is two levels down: Apple's guide is 8 + 24 + 10 = 42dp in, 168 pixels, and Alpha's at 72.
        val jam = drawnAs(row("a1x"))
        assertClose(TOLD_APART.divider, jam[168, jam.height / 2], "under Apricot's twisty")
        assertClose(TOLD_APART.divider, jam[72, jam.height / 2], "and under Alpha's")
        direction = LayoutDirection.Rtl
        waitForIdle()
        val mirrored = drawnAs(row("a1x"))
        assertClose(TOLD_APART.divider, mirrored[mirrored.width - 1 - 72, mirrored.height / 2], "from the right")
        direction = LayoutDirection.Ltr
        style = TreeViewStyle(guideWidth = 0.25.dp)
        waitForIdle()

        // In Apple's indent, where nothing but Alpha's guide is drawn: a pixel's line is softened into the page.
        fun guideIn(drawn: PixelMap) = drawn.boundsOfAnythingBut(COLOR_PAGE, within = IntRect(64, 0, 80, drawn.height))
        assertTrue(guideIn(drawnAs(row("a1"))) != null, "a pixel wide")
        style = TreeViewStyle(guideWidth = 0.dp)
        waitForIdle()
        assertTrue(guideIn(drawnAs(row("a1"))) == null, "as wide as nothing: none")
        style = null
        guides = false
        waitForIdle()
        assertTrue(guideIn(drawnAs(row("a1"))) == null, "not asked for")
    }

    /** A tree draws no guides unless it is told to, and writes its labels in the theme's body type. */
    @Test
    fun a_tree_told_nothing_draws_no_guides_and_writes_in_the_body_type() = runComposeUiTest {
        var body: TextStyle? = null
        setContent {
            ColorPage(colors = TOLD_APART) {
                body = PantrixTheme.typography.body
                kind.Draw(nodes = tree, expanded = setOf("a"), onExpandedChange = {}, tagKey = KEY)
            }
        }
        val apricot = drawnAs(row("a3"))
        assertTrue(apricot.boundsOfAnythingBut(COLOR_PAGE, within = IntRect(64, 0, 80, apricot.height)) == null)
        val written = onNodeWithText("Alpha", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(body?.fontSize, written.fontSize)
        assertEquals(body?.fontWeight, written.fontWeight)
    }

    /**
     * What a filter found is laid on the warning role's soft fill and written in its pair. In a row that cannot be
     * chosen it is laid on a share of that fill, as faint as the row, and its letters keep the row's faint colour.
     */
    @Test
    fun what_a_filter_found_is_marked_in_the_warning_role() = runComposeUiTest {
        var filter by mutableStateOf("ric")
        setContent { ColorPage(colors = TOLD_APART) { Tree(filter = filter) } }
        val mark = markIn("Apricot")
        assertEquals(2 until 5, mark.start until mark.end)
        assertEquals(TOLD_APART.warning.container, mark.item.background)
        assertEquals(TOLD_APART.warning.onContainer, mark.item.color)
        filter = "vo"
        waitForIdle()
        val faint = markIn("Avocado")
        assertEquals(1 until 3, faint.start until faint.end)
        val soft = TOLD_APART.warning.container
        assertEquals(soft.copy(alpha = soft.alpha * 0.38f), faint.item.background, "a share of the fill")
        assertEquals(Color.Unspecified, faint.item.color, "letters that keep the row's colour")
        assertEquals(TOLD_APART.textDisabled, inkOf("Avocado"))
    }

    /** The one mark a filter laid in the label [text]. */
    private fun ComposeUiTest.markIn(text: String) = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
        .config[SemanticsProperties.Text].single().spanStyles.single()

    /**
     * On a fill the tree is written in what the fill gives what stands on it, its guides in a share of that, and its
     * second text and disabled text too.
     */
    @Test
    fun on_a_fill_the_tree_is_written_in_what_the_fill_gives() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSurface(color = TOLD_APART.success.color) { Tree() }
            }
        }
        val on = TOLD_APART.success.onColor
        assertEquals(on, inkOf("Alpha"))
        val apricot = drawnAs(row("a3"))
        val guide = on.asLineOnAFill().compositeOver(TOLD_APART.success.color)
        assertClose(guide, apricot[72, apricot.height / 2], "a guide, a share of it")
        assertTrue(twistyOf("a").shows(on), "the twisty in the fill's own pair")
        val avocado = inkOf("Avocado")
        assertEquals(on.copy(alpha = on.alpha * 0.38f), avocado, "a share of it for a row that cannot be chosen")
    }

    /**
     * A fill of the tree's own covers what is behind it, and the theme's own ground is written as the theme writes
     * there, wherever the tree stands.
     */
    @Test
    fun a_fill_of_its_own_is_the_tree_s_ground() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSurface(color = TOLD_APART.success.color) {
                    Tree(colors = TreeViewColors(container = TOLD_APART.surface))
                }
            }
        }
        val alpha = drawnAs(row("a"))
        assertClose(TOLD_APART.surface, alpha[alpha.width - 8, alpha.height / 2], "its own fill")
        assertEquals(TOLD_APART.textPrimary, inkOf("Alpha"))
        assertTrue(twistyOf("a").shows(TOLD_APART.textSecondary), "the theme's second text for the twisty")
    }

    /**
     * The focus ring is drawn inside a row: in the theme's ring colour on a row with no fill, and in what is written
     * on a chosen row. A checkbox is drawn where the tree has them, and only there.
     */
    @Test
    fun the_ring_and_the_checkbox_are_drawn_as_the_row_is() = runComposeUiTest {
        var selection by mutableStateOf(TreeSelection.Single)
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                FocusAway()
                // Composed anew for each way of choosing, so that nothing has the focus before Apple takes it.
                key(selection) { Tree(selection = selection) }
            }
        }
        val rings = listOf(TOLD_APART.focusRing, TOLD_APART.primary.onContainer)
        // Apple is chosen, and the row Tab comes to.
        assertEquals(setOf(TOLD_APART.primary.onContainer), ringOf(row("a1"), row("a1"), rings), "on the chosen row")
        assertTrue(!drawnAs(row("a")).shows(TOLD_APART.primary.color), "no checkbox where one row is chosen")
        selection = TreeSelection.Checkbox
        waitForIdle()
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(row("a1"), row("a1"), rings), "on a row with no fill")
        assertTrue(drawnAs(row("a1")).shows(TOLD_APART.primary.color), "a checked box where the tree has them")
    }

    /** A colour given here is the tree's: the chosen row's fill, and what is written on it, that fill's pair. */
    @Test
    fun a_colour_given_is_the_tree_s() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Tree(colors = TreeViewColors(selectedContainer = TOLD_APART.success.container))
            }
        }
        val apple = drawnAs(row("a1"))
        assertClose(TOLD_APART.success.container, apple[apple.width - 8, apple.height / 2], "its own fill")
        assertEquals(TOLD_APART.success.onContainer, inkOf("Apple"), "and that fill's pair")
    }

    /** The twisty of the row of [key] as it is drawn: a part of its row to a screen reader, and found apart. */
    private fun ComposeUiTest.twistyOf(key: String): PixelMap =
        onNodeWithTag(twisty(key), useUnmergedTree = true).captureToImage().toPixelMap()

    private fun row(key: String): String = "${kind.component}_$KEY.Node_$key"

    private fun twisty(key: String): String = "${kind.component}_$KEY.Twisty_$key"

    private companion object {
        const val KEY = "c"
    }
}

/** A label's own style, a colour no role of [TOLD_APART] has, in bold. */
private val SYNTAX = SpanStyle(color = Color(0xFF00AA55), fontWeight = FontWeight.Bold)

/** The app's own mark on a label: a colour on a fill of its own, as a search marks what it found. */
private val MARK = SpanStyle(color = Color(0xFF221100), background = Color(0xFFFFAA00))
