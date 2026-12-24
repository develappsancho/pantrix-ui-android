package com.pantrixui.android.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarState
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.page.CodeBlock
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.theme.AppTheme
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.LocalClipboardTraits
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Kod bloğunun kopyalama düğmesi: kodu panoya koyar ve olanı snackbar ile söyler. Bir de kodun temadan aldığı
 * renkler: bir sayı, kütüphanenin JSON görünümünün yazdığı renktedir.
 *
 * Pano burada sahtedir. Masaüstünde gerçeği sistemin panosudur; onu kullanan bir test, bu makinede o sırada
 * kopyalanmış ne varsa üstüne yazardı.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeBlockTest {
    @Test
    fun the_copy_button_puts_the_code_on_the_clipboard_and_says_so() {
        val clipboard = RecordingClipboard()
        block(clipboard) { snackbars ->
            onNodeWithTag(COPY).performClick()
            waitForIdle()
            assertEquals(listOf(CODE), clipboard.texts)
            assertEquals("Kod panoya kopyalandı", snackbars.current?.message)
        }
    }

    /** Tarayıcı panoya yazmayı reddedebilir: o zaman "kopyalandı" demek yalan olur. */
    @Test
    fun a_clipboard_that_refuses_is_reported_as_one() {
        val clipboard = RecordingClipboard(refuses = true)
        block(clipboard) { snackbars ->
            onNodeWithTag(COPY).performClick()
            waitForIdle()
            assertEquals(emptyList(), clipboard.texts)
            assertEquals("Kod panoya kopyalanamadı", snackbars.current?.message)
        }
    }

    /**
     * Android 13 ve üstünde sistem, panoya konanı kendisi gösterir: uygulama da söylerse aynı şey iki kez söylenmiş
     * olur. Kopyalanamayan orada da söylenir, onu sistem göstermez.
     */
    @Test
    fun a_copy_the_system_shows_itself_is_not_told_twice() {
        val shown = ClipboardTraits(announcedBySystem = true)
        val clipboard = RecordingClipboard()
        block(clipboard, shown) { snackbars ->
            onNodeWithTag(COPY).performClick()
            waitForIdle()
            assertEquals(listOf(CODE), clipboard.texts)
            assertEquals(null, snackbars.current)
        }
        block(RecordingClipboard(refuses = true), shown) { snackbars ->
            onNodeWithTag(COPY).performClick()
            waitForIdle()
            assertEquals("Kod panoya kopyalanamadı", snackbars.current?.message)
        }
    }

    /**
     * Düz http ile sunulan bir sayfada tarayıcının panosu yoktur ve Compose yazmayı sessizce atlar: pano hata
     * fırlatmadığı halde "kopyalandı" denmez.
     */
    @Test
    fun a_page_that_has_no_clipboard_says_the_code_was_not_copied() {
        val clipboard = RecordingClipboard()
        block(clipboard, ClipboardTraits(writable = false)) { snackbars ->
            onNodeWithTag(COPY).performClick()
            waitForIdle()
            assertEquals(emptyList(), clipboard.texts)
            assertEquals("Kod panoya kopyalanamadı", snackbars.current?.message)
        }
    }

    /**
     * Bir sayı kodda da kütüphanenin JSON görünümünde de aynı renktedir: katalogda ikisi aynı sayfada durur ve bir
     * sayı iki ayrı şey gibi okunmamalıdır. `@` ile başlayan bir ad o renkte değildir: temanın `textSecondary`'sidir.
     */
    @Test
    fun a_number_is_written_as_the_json_view_writes_one_and_an_annotation_is_not() =
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
            lateinit var theme: PantrixColors
            setContent {
                AppTheme {
                    theme = PantrixTheme.colors
                    Column {
                        CodeBlock(code = ANNOTATED)
                        PantrixJsonView(json = "{\"answer\": $NUMBER}")
                    }
                }
            }
            // Blok her satırı kendi metniyle çizer.
            val code = inksOf(ANNOTATION) + inksOf(ASSIGNED)
            val json = inksOf("\"answer\": $NUMBER")
            assertEquals(json.getValue(NUMBER), code[NUMBER], "a number, in a JSON document and in the code")
            assertEquals(theme.textSecondary, code[ANNOTATION], "an annotation")
        }

    /** İngilizce uygulamada snackbar olanı İngilizce söyler: kopyalananı da, kopyalanamayanı da. */
    @Test
    fun the_snackbar_says_what_happened_in_the_app_s_language() {
        val english = DemoSettings(language = DemoLanguage.English)
        block(RecordingClipboard(), settings = english) { snackbars ->
            onNodeWithTag(COPY).performClick()
            waitForIdle()
            assertEquals("Code copied to the clipboard", snackbars.current?.message)
        }
        block(RecordingClipboard(refuses = true), settings = english) { snackbars ->
            onNodeWithTag(COPY).performClick()
            waitForIdle()
            assertEquals("The code could not be copied", snackbars.current?.message)
        }
    }

    /**
     * Kendi başına duran bir kod bloğunun çerçevesi vardır; bir örnek kartının içindeki blok çerçevesizdir, çerçeve
     * kartındır. `framed` verilmezse blok çerçevelidir.
     */
    @Test
    fun a_block_has_its_frame_unless_it_is_told_it_stands_in_one() = runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
        lateinit var theme: PantrixColors
        setContent {
            AppTheme {
                theme = PantrixTheme.colors
                Column {
                    CodeBlock(code = CODE, modifier = Modifier.testTag("usual"))
                    CodeBlock(code = CODE, modifier = Modifier.testTag("framed"), framed = true)
                    CodeBlock(code = CODE, modifier = Modifier.testTag("bare"), framed = false)
                }
            }
        }

        fun topEdge(tag: String): Color = onNodeWithTag(tag).captureToImage().toPixelMap().let { it[it.width / 2, 0] }
        assertEquals(theme.divider, topEdge("framed"), "the edge of a framed block")
        assertEquals(theme.divider, topEdge("usual"), "the edge of a block that was told nothing")
        assertEquals(theme.surface, topEdge("bare"), "where a block in a card would have its edge")
    }

    private fun block(
        clipboard: Clipboard,
        traits: ClipboardTraits = ClipboardTraits(),
        settings: DemoSettings = DemoSettings(),
        test: ComposeUiTest.(PantrixSnackbarState) -> Unit
    ) = runSizedComposeUiTest(width = WIDTH, height = HEIGHT) {
        val snackbars = PantrixSnackbarState()
        setContent {
            AppTheme(settings) {
                CompositionLocalProvider(
                    LocalClipboard provides clipboard,
                    LocalClipboardTraits provides traits,
                    LocalPantrixSnackbars provides snackbars
                ) {
                    CodeBlock(code = CODE, tagKey = "copy_probe")
                }
            }
        }
        test(snackbars)
    }

    /** [text] yazan metnin boyanan parçaları, yazıldıkları gibi, renkleriyle. Boyanmayan bir parça haritada yoktur. */
    private fun ComposeUiTest.inksOf(text: String): Map<String, Color> {
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertTrue(it(results)) }
        val written = results.single().layoutInput.text
        return written.spanStyles.associate { written.text.substring(it.start, it.end) to it.item.color }
    }

    /** Konan her şeyin düz metnini tutan, ya da her yazmayı reddeden bir pano. */
    private class RecordingClipboard(private val refuses: Boolean = false) : Clipboard {
        val texts = mutableListOf<String>()

        override suspend fun getClipEntry(): ClipEntry? = null

        @OptIn(ExperimentalComposeUiApi::class)
        override suspend fun setClipEntry(clipEntry: ClipEntry?) {
            check(!refuses) { "NotAllowedError: Write permission denied." }
            texts += clipEntry?.clipData?.getItemAt(0)?.text.toString()
        }
    }

    private companion object {
        const val WIDTH = 600
        const val HEIGHT = 400
        const val COPY = "CodeBlock_copy_probe.Button_copy"
        const val CODE = "PantrixBadge(count = 3)\nPantrixText(\"\$count adet\")"
        const val NUMBER = "42"
        const val ANNOTATION = "@Composable"
        const val ASSIGNED = "val answer = $NUMBER"
        const val ANNOTATED = "$ANNOTATION\n$ASSIGNED"
    }
}
