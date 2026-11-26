package com.pantrixui.android.components

import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Build
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.nativeClipboardManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * What a JSON view's button puts on Android's clipboard, read the way Android reads it: the first item of the
 * system's primary clip, under its description. Android alone carries a name for what was copied, and it is the
 * view's to give. From Android 13 on the system shows every copy itself, and the button then says nothing more to a
 * screen reader; before that it is the button's to say.
 *
 * The clipboard is Compose's own, over the system's: Robolectric keeps that one in the test's memory. The common
 * tests of the view do not run here, and no other target has a name on its clipboard to look at.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = QUALIFIERS)
class JsonViewOnAndroidTest {
    @Test
    fun the_button_puts_the_document_on_the_system_s_clipboard_under_the_name_json() = runComposeUiTest {
        val system = systemClipboardWith(""" {"a":[1,"é"],"b":{}} """)
        onNodeWithTag(COPY).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        val clip = checkNotNull(system.primaryClip) { "the system's clipboard is empty" }
        assertEquals(1, clip.itemCount)
        // The whole document as an open view writes it, though the view shows its first level alone.
        assertEquals("{\n  \"a\": [\n    1,\n    \"é\"\n  ],\n  \"b\": {}\n}", clip.getItemAt(0).text.toString())
        assertEquals("JSON", clip.description.label.toString())
        assertEquals(ClipDescription.MIMETYPE_TEXT_PLAIN, clip.description.getMimeType(0))
    }

    /** The system shows the copy from Android 13 on: the button shows that it copied and announces nothing. */
    @Test
    fun where_the_system_shows_a_copy_the_button_announces_nothing() = runComposeUiTest {
        assertEquals(ROBOLECTRIC_SDK, Build.VERSION.SDK_INT)
        systemClipboardWith("[1]")
        onNodeWithTag(COPY).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        onNodeWithTag(COPY).assertContentDescriptionEquals("Copied")
        assertNull(liveRegionOfTheButton())
    }

    /** Before Android 13 nothing else says that a text was copied: the button tells a screen reader. */
    @Test
    @Config(sdk = [Build.VERSION_CODES.R], qualifiers = QUALIFIERS)
    fun before_android_13_the_button_announces_the_copy_itself() = runComposeUiTest {
        assertEquals(Build.VERSION_CODES.R, Build.VERSION.SDK_INT)
        systemClipboardWith("[1]")
        onNodeWithTag(COPY).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        onNodeWithTag(COPY).assertContentDescriptionEquals("Copied")
        assertEquals(LiveRegionMode.Polite, liveRegionOfTheButton())
    }

    /** Shows a view of [json], folded to its first level, and gives the system's clipboard it copies to. */
    private fun ComposeUiTest.systemClipboardWith(json: String): ClipboardManager {
        lateinit var system: ClipboardManager
        setContent {
            PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = true)) {
                system = LocalClipboard.current.nativeClipboardManager
                PantrixJsonView(json = json, expandedDepth = 1, tagKey = "doc")
            }
        }
        waitForIdle()
        return system
    }

    private fun ComposeUiTest.liveRegionOfTheButton(): LiveRegionMode? =
        onNodeWithTag(COPY).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)
}

private const val COPY = "JsonView_doc.Button_copy"
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
private const val ROBOLECTRIC_SDK = 34
