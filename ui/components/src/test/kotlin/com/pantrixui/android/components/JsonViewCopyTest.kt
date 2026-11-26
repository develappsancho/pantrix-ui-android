package com.pantrixui.android.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.testing.TestClipboard
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a JSON view's button puts on the clipboard, read back as a text: the whole document, as an open view writes it.
 * Against a clipboard of the test's own, which gives its text back.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class JsonViewCopyTest {
    /**
     * The button copies the whole document as an open view writes it, a value to a line and two spaces a level,
     * whatever is folded on the screen and however the text itself was written.
     */
    @Test
    fun the_button_copies_the_document_as_an_open_view_writes_it() = runComposeUiTest {
        val clipboard = TestClipboard()
        setContent { TestTheme(clipboard = clipboard) { JsonDoc(depth = 1) } }
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        onNodeWithTag(JSON_COPY).performClick()
        waitForIdle()
        assertEquals(PERSON_WRITTEN, clipboard.text())
    }

    /** A text that could not be read is copied as it came: there is no document to write out. */
    @Test
    fun the_button_copies_a_text_that_is_not_json_as_it_is() = runComposeUiTest {
        val clipboard = TestClipboard()
        val text = "{\n  \"a\": 1,\n}"
        setContent { TestTheme(clipboard = clipboard) { JsonDoc(json = text) } }
        onNodeWithTag(JSON_COPY).performClick()
        waitForIdle()
        assertEquals(text, clipboard.text())
    }

    private companion object {
        /** The tests' document, written out as an open view writes it. */
        val PERSON_WRITTEN = listOf(
            "{",
            "  \"id\": 42,",
            "  \"name\": \"Ada\",",
            "  \"tags\": [",
            "    \"a\",",
            "    true",
            "  ],",
            "  \"address\": {",
            "    \"city\": \"London\",",
            "    \"zip\": null",
            "  },",
            "  \"none\": {},",
            "  \"empty\": []",
            "}"
        ).joinToString("\n")
    }
}
