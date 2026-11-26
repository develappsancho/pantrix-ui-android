package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composer
import androidx.compose.runtime.currentComposer
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.lang.reflect.Method
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Every component's previews, as the IDE draws them: each one found among the module's sources, called as the IDE
 * calls a preview, through the function the Compose compiler made of it, and drawn without failing. Every component
 * has two, `…Preview` in the light theme and `…DarkPreview` in the dark one, in a `…Previews.kt` beside its file.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ComponentPreviewsTest {
    private val sources = File("src/main/kotlin")

    /** Each preview, by the class its file compiles to and its name. */
    private val previews: List<Pair<String, String>> = sources.walk()
        .filter { it.name.endsWith("Previews.kt") }
        .flatMap { file ->
            val text = file.readText()
            val pkg = PACKAGE.find(text)!!.groupValues[1]
            PREVIEW.findAll(text).map { "$pkg.${file.nameWithoutExtension}Kt" to it.groupValues[1] }
        }
        .toList()

    @Test
    fun every_component_has_a_light_and_a_dark_preview() {
        val components = sources.walk().filter { it.extension == "kt" }.flatMap { file ->
            val text = file.readText()
            COMPONENT.findAll(text).map { FUNCTION.find(text, it.range.last)!!.groupValues[1] }
        }.toList()
        assertEquals(COMPONENTS, components.size, "the components the library counts")
        val names = previews.map { it.second }.toSet()
        val missing = components.map { it.removePrefix("Pantrix") }
            .flatMap { listOf("${it}Preview", "${it}DarkPreview") }
            .filter { it !in names }
        assertEquals(emptyList(), missing)
    }

    @Test
    fun every_preview_draws() {
        assertTrue(previews.size >= COMPONENTS * 2, "${previews.size} previews")
        previews.forEach { (owner, name) ->
            val method = Class.forName(owner)
                .getDeclaredMethod(name, Composer::class.java, Int::class.javaPrimitiveType)
                .apply { isAccessible = true }
            runComposeUiTest {
                setContent { Call(method) }
                waitForIdle()
            }
        }
    }

    private companion object {
        /**
         * The components of the library: those of `common`, `container`, `date`, `elements`, `inputs`, `navigation`,
         * `overlay`, `data` and `chart`.
         */
        const val COMPONENTS = 108

        val PACKAGE = Regex("""^package ([\w.]+)""", RegexOption.MULTILINE)
        val PREVIEW = Regex("""@Preview\s+@Composable\s+private fun (\w+)\(\)""")
        val COMPONENT = Regex("""^@PantrixComponent\(""", RegexOption.MULTILINE)
        val FUNCTION = Regex("""^(?:public )?fun (?:<[^>]*>\s*)?(\w+)\(""", RegexOption.MULTILINE)
    }
}

/** Calls [method], a preview the Compose compiler made, with this composition's composer: what the IDE does. */
@Composable
private fun Call(method: Method) {
    val preview = remember { method }
    preview.invoke(null, currentComposer, 0)
}
