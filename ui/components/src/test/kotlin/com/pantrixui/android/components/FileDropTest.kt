package com.pantrixui.android.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.filedrop.DropLook
import com.pantrixui.android.components.elements.filedrop.FileDropColors
import com.pantrixui.android.components.elements.filedrop.FileDropStyle
import com.pantrixui.android.components.elements.filedrop.FileDropZone
import com.pantrixui.android.components.elements.filedrop.FileRejection
import com.pantrixui.android.components.elements.filedrop.PantrixFileDrop
import com.pantrixui.android.components.elements.filedrop.RejectedFile
import com.pantrixui.android.components.elements.filedrop.dropWordsOf
import com.pantrixui.android.components.elements.filedrop.orTheme
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.files.FilePickRequest
import com.pantrixui.android.foundation.files.FilePicker
import com.pantrixui.android.foundation.files.PantrixFile
import com.pantrixui.android.foundation.files.PantrixFileType
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * A drop zone: a press, or Enter or Space, opens the picker for the kinds and the number asked for; what the picker
 * gives is screened, the rest handed over and the refused told with why; the words are the platform's; a screen
 * reader hears one button, its error, and how many files were taken. A drop cannot be injected by Compose's tests:
 * the zone something is over is drawn by itself, and the drop's way in is the platform's, tested in foundation.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FileDropTest {
    /** A zone given nothing takes one file of any kind, takes a press, and shows no error. */
    @Test
    fun a_zone_given_nothing_takes_one_file_of_any_kind() = runComposeUiTest {
        val picker = FakePicker()
        setContent { TestTheme { PantrixFileDrop(onFiles = {}, picker = picker, tagKey = KEY) } }
        onNodeWithTag(ZONE).assertIsEnabled().assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        onNodeWithTag(ZONE).performClick()
        assertEquals(listOf(FilePickRequest(listOf(PantrixFileType.Any), multiple = false)), picker.asked)
    }

    /** A zone of no size at all takes the files of no bytes, and refuses the rest for their size. */
    @Test
    fun a_zone_of_no_size_takes_only_empty_files() = runComposeUiTest {
        val picker = FakePicker(listOf(PantrixFile("empty.txt", ByteArray(0)), PantrixFile("one.txt", ByteArray(1))))
        val taken = mutableListOf<String>()
        val refused = mutableListOf<FileRejection>()
        setContent {
            Zone(
                picker = picker,
                multiple = true,
                maxSize = 0,
                onFiles = { files -> taken += files.map { it.name } },
                onRejected = { files -> refused += files.map { it.reason } }
            )
        }
        onNodeWithTag(ZONE).performClick()
        assertEquals(listOf("empty.txt"), taken)
        assertEquals(listOf(FileRejection.Size), refused)
    }

    /** A pick of nothing but refused files hands nothing over, and a single refusal is told. */
    @Test
    fun a_pick_of_refused_files_alone_hands_nothing_over() = runComposeUiTest {
        var handed = 0
        val refused = mutableListOf<List<RejectedFile>>()
        val picker = FakePicker(listOf(PantrixFile("notes.txt", ByteArray(1))))
        setContent {
            Zone(
                picker = picker,
                accept = listOf(PantrixFileType.Pdf),
                onFiles = { handed++ },
                onRejected = { refused += it }
            )
        }
        onNodeWithTag(ZONE).performClick()
        assertEquals(0, handed)
        assertEquals(listOf(listOf("notes.txt")), refused.map { files -> files.map { it.file.name } })
    }

    /** A press opens the picker for the kinds and the number the zone takes, once for each press. */
    @Test
    fun a_press_opens_the_picker_for_the_kinds_and_number_taken() = runComposeUiTest {
        val picker = FakePicker()
        setContent { Zone(picker = picker, accept = listOf(PantrixFileType.Pdf), multiple = true) }
        onNodeWithTag(ZONE).performClick()
        onNodeWithTag(ZONE).performClick()
        assertEquals(List(2) { FilePickRequest(listOf(PantrixFileType.Pdf), multiple = true) }, picker.asked)
    }

    /** Enter and Space on the zone that has the focus open the picker: the keyboard's way in. */
    @Test
    fun enter_and_space_open_the_picker() = runComposeUiTest {
        val picker = FakePicker()
        setKeyboardContent { Zone(picker = picker) }
        onNodeWithTag(ZONE).requestFocus()
        onNodeWithTag(ZONE).performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag(ZONE).performKeyInput { pressKey(Key.Spacebar) }
        assertEquals(2, picker.asked.size)
    }

    /**
     * What the picker gives is screened in its order: a file of another kind, one too large and, where one is taken,
     * each after the first are refused with why; the rest are handed over.
     */
    @Test
    fun what_is_chosen_is_screened_by_kind_size_and_number() = runComposeUiTest {
        val picker = FakePicker(
            listOf(
                PantrixFile("notes.txt", ByteArray(1)),
                PantrixFile("big.pdf", ByteArray(BIG)),
                PantrixFile("first.pdf", ByteArray(1)),
                PantrixFile("second.pdf", ByteArray(1)),
                PantrixFile("third.pdf", ByteArray(0))
            )
        )
        val taken = mutableListOf<List<PantrixFile>>()
        val refused = mutableListOf<List<RejectedFile>>()
        setContent {
            Zone(
                picker = picker,
                accept = listOf(PantrixFileType.Pdf),
                maxSize = MAX_SIZE,
                onFiles = { taken += it },
                onRejected = { refused += it }
            )
        }
        onNodeWithTag(ZONE).performClick()
        assertEquals(listOf(listOf("first.pdf")), taken.map { files -> files.map { it.name } })
        assertEquals(
            listOf(
                "notes.txt" to FileRejection.Type,
                "big.pdf" to FileRejection.Size,
                "second.pdf" to FileRejection.Count,
                "third.pdf" to FileRejection.Count
            ),
            refused.single().map { it.file.name to it.reason }
        )
    }

    /** Where several are taken, every file that fits is, in its order, and nothing is refused for its number. */
    @Test
    fun several_files_that_fit_are_all_taken() = runComposeUiTest {
        val picker = FakePicker(listOf(PantrixFile("a.png", ByteArray(1)), PantrixFile("b.pdf", ByteArray(BIG - 1))))
        val taken = mutableListOf<List<PantrixFile>>()
        var refusals = 0
        setContent {
            Zone(
                picker = picker,
                accept = listOf(PantrixFileType.Pdf, PantrixFileType.Images),
                multiple = true,
                maxSize = MAX_SIZE,
                onFiles = { taken += it },
                onRejected = { refusals++ }
            )
        }
        onNodeWithTag(ZONE).performClick()
        assertEquals(listOf(listOf("a.png", "b.pdf")), taken.map { files -> files.map { it.name } })
        assertEquals(0, refusals, "a file of exactly the most bytes is taken")
    }

    /** A picker closed with nothing chosen hands nothing over, refuses nothing and says nothing. */
    @Test
    fun a_picker_closed_with_nothing_does_nothing() = runComposeUiTest {
        var calls = 0
        setContent { Zone(picker = FakePicker(), onFiles = { calls++ }, onRejected = { calls++ }) }
        onNodeWithTag(ZONE).performClick()
        assertEquals(0, calls)
        assertEquals(null, saidPolitely())
    }

    /**
     * A screen reader is told politely how many files were taken and how many were not, each time: a second pick of
     * the same is said again.
     */
    @Test
    fun a_screen_reader_is_told_how_many_files_were_taken_and_refused() = runComposeUiTest {
        val picker = FakePicker(listOf(PantrixFile("a.pdf", ByteArray(1)), PantrixFile("b.txt", ByteArray(1))))
        setContent { Zone(picker = picker, accept = listOf(PantrixFileType.Pdf), multiple = true) }
        onNodeWithTag(ZONE).performClick()
        assertEquals("Files added: 1. Files not accepted: 1", saidPolitely())
        picker.files = listOf(PantrixFile("c.txt", ByteArray(1)))
        onNodeWithTag(ZONE).performClick()
        assertEquals("Files not accepted: 1", saidPolitely())
        picker.files = listOf(PantrixFile("d.pdf", ByteArray(1)))
        onNodeWithTag(ZONE).performClick()
        assertEquals("Files added: 1", saidPolitely())
    }

    /** The zone is one button, named by its words, that a press runs. */
    @Test
    fun the_zone_is_one_button_named_by_its_words() = runComposeUiTest {
        setContent { Zone() }
        onNodeWithTag(ZONE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
            .assertIsEnabled()
        assertEquals(listOf(CHOOSE_FILES, OR_DROP_HERE), wordsOf(ZONE))
    }

    /** A phone's zone puts the picker first and the drop after it; a label of its own takes the first line. */
    @Test
    fun the_words_put_the_picker_first_and_a_label_takes_the_first_line() = runComposeUiTest {
        var label by mutableStateOf<String?>(null)
        setContent { Zone(label = label) }

        fun words() = wordsOf(ZONE)
        assertEquals(listOf(CHOOSE_FILES, OR_DROP_HERE), words())
        label = "Choose a photo"
        assertEquals(listOf("Choose a photo", OR_DROP_HERE), words())
    }

    /** The caller's words take each line in place of the theme's; a line not given keeps its own. */
    @Test
    fun the_caller_s_words_take_each_line() = runComposeUiTest {
        var action by mutableStateOf<String?>("or choose a file")
        setContent { Zone(label = "Drop a file here", actionLabel = action) }
        assertEquals(listOf("Drop a file here", "or choose a file"), wordsOf(ZONE))
        action = null
        assertEquals(listOf("Drop a file here", OR_DROP_HERE), wordsOf(ZONE))
    }

    /** The words a zone says while something is over it are the caller's, where given. */
    @Test
    fun a_zone_something_is_over_says_the_caller_s_words() = runComposeUiTest {
        setContent { OverZone(over = true, dragOverLabel = "Let go to open it") }
        onNodeWithText("Let go to open it", useUnmergedTree = true).assertExists()
        onNodeWithText("Drop to add", useUnmergedTree = true).assertDoesNotExist()
    }

    /** The words are the language's. */
    @Test
    fun the_words_are_the_language_s() = runComposeUiTest {
        setContent { Zone(locale = PantrixLocale.Turkish) }
        onNodeWithText("Dosya seçin", useUnmergedTree = true).assertExists()
        onNodeWithText("ya da buraya bırakın", useUnmergedTree = true).assertExists()
    }

    /** Something over the zone: it says so, and its second line keeps its place without being seen. */
    @Test
    fun a_zone_something_is_over_says_drop_to_add() = runComposeUiTest {
        setContent { OverZone(over = true) }
        onNodeWithText("Drop to add", useUnmergedTree = true).assertExists()
        val hidden = onNodeWithText(OR_DROP_HERE, useUnmergedTree = true).captureToImage().toPixelMap()
        val fill = hidden[0, 0]
        assertTrue(
            (0 until hidden.width).all { x -> (0 until hidden.height).all { y -> hidden[x, y].isCloseTo(fill) } },
            "the second line is not drawn"
        )
        val over = onNodeWithTag(OVER).getUnclippedBoundsInRoot()
        assertEquals(PHONE_MIN_HEIGHT, over.bottom - over.top, "the zone is as tall as it is")
    }

    /** A zone that shows an error says its supporting text to a screen reader as the error, and writes it under it. */
    @Test
    fun an_error_is_the_supporting_text_said_as_the_error() = runComposeUiTest {
        setContent { Zone(error = true, supportingText = "Too large") }
        onNodeWithTag(ZONE).assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Too large"))
        onNodeWithText("Too large").assertExists()
    }

    /** A zone with no error has none to say, and its supporting text stands under it all the same. */
    @Test
    fun a_zone_with_no_error_says_none() = runComposeUiTest {
        setContent { Zone(supportingText = "PDF, up to 10 MB") }
        onNodeWithTag(ZONE).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        val zone = onNodeWithTag(ZONE).getUnclippedBoundsInRoot()
        val text = onNodeWithText("PDF, up to 10 MB").getUnclippedBoundsInRoot()
        assertEquals(zone.bottom + SPACING_XS, text.top, "under the zone, the theme's least room away")
    }

    /** A zone that takes nothing opens no picker, and says it cannot be pressed. */
    @Test
    fun a_zone_that_takes_nothing_opens_no_picker() = runComposeUiTest {
        val picker = FakePicker()
        setContent { Zone(picker = picker, enabled = false) }
        onNodeWithTag(ZONE).assertIsNotEnabled().performClick()
        assertEquals(emptyList(), picker.asked)
    }

    /** A press is reported, and so are the files it brought: how many, how many refused, and that a picker did. */
    @Test
    fun a_press_and_its_files_are_reported_with_no_names() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val picker = FakePicker(listOf(PantrixFile("secret.pdf", ByteArray(1)), PantrixFile("b.txt", ByteArray(1))))
        setContent { Zone(picker = picker, accept = listOf(PantrixFileType.Pdf), analytics = analytics) }
        onNodeWithTag(ZONE).performClick()
        assertEquals(
            listOf(
                PantrixUiEvent("FileDrop", "browse", testTag = ZONE, screen = null),
                PantrixUiEvent(
                    "FileDrop",
                    "files",
                    testTag = ZONE,
                    screen = null,
                    props = mapOf("count" to "1", "rejected" to "1", "via" to "picker")
                )
            ),
            analytics.events
        )
        assertTrue(analytics.events.none { event -> event.props.values.any { "secret" in it } })
    }

    /** The zone fills the width it is given and is as tall as its style's least height. */
    @Test
    fun the_zone_fills_its_width_and_is_the_style_s_height() = runComposeUiTest {
        setContent { Box(Modifier.width(WIDE)) { Zone() } }
        val zone = onNodeWithTag(ZONE).getUnclippedBoundsInRoot()
        assertEquals(PHONE_MIN_HEIGHT, zone.bottom - zone.top)
        assertEquals(WIDE, zone.right - zone.left)
    }

    /** A zone takes files of no fewer than none bytes. */
    @Test
    fun a_zone_is_refused_a_size_below_none() = runComposeUiTest {
        assertFailsWith<IllegalArgumentException> { setContent { Zone(maxSize = -1) } }
    }

    @Composable
    private fun Zone(
        picker: FilePicker = FakePicker(),
        accept: List<PantrixFileType> = listOf(PantrixFileType.Any),
        multiple: Boolean = false,
        maxSize: Long? = null,
        onFiles: (List<PantrixFile>) -> Unit = {},
        onRejected: (List<RejectedFile>) -> Unit = {},
        label: String? = null,
        actionLabel: String? = null,
        supportingText: String? = null,
        enabled: Boolean = true,
        error: Boolean = false,
        locale: PantrixLocale = PantrixLocale.English,
        analytics: PantrixAnalytics = PantrixAnalytics.NoOp
    ) {
        TestTheme(locale = locale, analytics = analytics) {
            PantrixFileDrop(
                onFiles = onFiles,
                accept = accept,
                multiple = multiple,
                maxSize = maxSize,
                onRejected = onRejected,
                label = label,
                supportingText = supportingText,
                enabled = enabled,
                error = error,
                picker = picker,
                actionLabel = actionLabel,
                tagKey = KEY
            )
        }
    }

    /** The zone alone, drawn as something [over] it is or not. */
    @Composable
    private fun OverZone(
        over: Boolean,
        dragOverLabel: String? = null
    ) {
        TestTheme {
            FileDropZone(
                look = DropLook(PantrixTheme.style(FileDropStyle), (null as FileDropColors?).orTheme(), OVER),
                words = dropWordsOf(null, over = dragOverLabel),
                over = over,
                enabled = true,
                errorWords = null,
                source = remember { MutableInteractionSource() },
                onBrowse = {},
                onOver = {},
                onDropped = {}
            )
        }
    }

    /** The words of the node tagged [tag], as a screen reader reads them. */
    private fun ComposeUiTest.wordsOf(tag: String): List<String> =
        onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }

    /** What the zone says politely to a screen reader, or null where it says nothing. */
    private fun ComposeUiTest.saidPolitely(): String? = onAllNodes(
        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
        useUnmergedTree = true
    ).fetchSemanticsNodes().singleOrNull()?.config?.getOrNull(SemanticsProperties.ContentDescription)?.singleOrNull()
}

/** A picker that gives [files], as a user who chose them would, and keeps what it was asked for. */
internal class FakePicker(
    var files: List<PantrixFile> = emptyList()
) : FilePicker {
    val asked = mutableListOf<FilePickRequest>()

    override fun pick(
        request: FilePickRequest,
        onPicked: (List<PantrixFile>) -> Unit
    ) {
        asked += request
        if (files.isNotEmpty()) onPicked(files)
    }
}

private const val KEY = "attachments"
private const val ZONE = "FileDrop_attachments"
private const val OVER = "over"
private const val CHOOSE_FILES = "Choose files"
private const val OR_DROP_HERE = "or drop them here"
private const val MAX_SIZE = 100L
private const val BIG = 101
private val PHONE_MIN_HEIGHT = 140.dp
private val WIDE = 300.dp
private val SPACING_XS = 4.dp
