package com.pantrixui.android.demo

import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.CardPart
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Maestro'nun flow'ları (`app/maestro`) kataloğun sayfalarıyla birlikte kalır: her sayfanın bölümünün klasöründe bir
 * flow'u vardır, flow sayfayı bağlantısıyla açar ve sayfanın her örneğinin kartına, sayfadaki sırayla uğrayıp kodunu
 * açar. Bir sayfa ya da bir örnek eklenip flow'u yazılmazsa, bir örneğin adı değişip flow'u geride kalırsa bu test
 * düşer; cihazda koşmadan.
 */
class MaestroFlowsTest {
    @Test
    fun every_page_has_a_flow_in_its_section_s_folder_that_opens_it_by_its_link() {
        val missing = DemoComponent.entries.filterNot { flowOf(it).isFile }.map { "${it.section}/${it.key}.yaml" }
        assertEquals(emptyList(), missing, "pages with no flow")
        DemoComponent.entries.forEach { page ->
            val flow = flowOf(page).readText()
            assertTrue(OPEN_PAGE in flow && "PAGE: \"${page.key}\"" in flow, "${page.key}'s flow does not open it")
        }
    }

    /** Bir bölümün flow'ları o bölümün adıyla ve `page` ile etiketlidir: biri, ya da biri dışında hepsi koşulabilir. */
    @Test
    fun a_page_s_flow_is_tagged_page_and_with_its_section() {
        DemoComponent.entries.forEach { page ->
            val tags = tagsOf(flowOf(page).readText())
            assertTrue(PAGE_TAG in tags && page.section in tags, "${page.key}'s flow is tagged $tags")
        }
    }

    /**
     * Flow her örneğin kartına sayfadaki sırayla uğrar ve kodunu açar: kartlar yukarıdan aşağı gezilir, her biri bir
     * öncekinin altındadır.
     */
    @Test
    fun a_page_s_flow_switches_every_example_to_its_code_in_the_page_s_order() {
        DemoComponent.entries.forEach { page ->
            val flow = flowOf(page).readText()
            var after = -1
            page.page.examples.forEach { example ->
                val view = pantrixTestTagOf("SegmentButton", CardPart.View.keyOf(example.key))
                val code = pantrixTestTagOf("CodeBlock", CardPart.Copy.keyOf(example.key))
                val at = flow.indexOf("VIEW: \"$view\"", after + 1)
                assertTrue(at > after, "${page.key}'s flow does not visit ${example.key} after the example before it")
                val opened = "CODE: \"$code\"" in flow.substring(at)
                assertTrue(opened, "${page.key}'s flow does not open ${example.key}'s code")
                after = at
            }
            val visits = Regex("""VIEW: "SegmentButton_view_""").findAll(flow).count()
            assertEquals(page.page.examples.size, visits, "${page.key}'s flow visits examples the page does not have")
        }
    }

    /** Bölümlerin klasörlerindeki her flow bir sayfanındır: sayfası kalkan flow geride kalmaz. */
    @Test
    fun every_flow_in_a_section_s_folder_is_a_page_s() {
        val pages = DemoComponent.entries.map { flowOf(it).canonicalFile }.toSet()
        val strays = File(FLOWS).walkTopDown()
            .filter { it.isFile && it.extension == "yaml" }
            .filterNot { it.parentFile?.name in OWN_FOLDERS || it.canonicalFile in pages }
            .map { it.relativeTo(File(FLOWS)).path }
            .toList()
        assertEquals(emptyList(), strays, "flows of no page")
    }

    private val DemoComponent.section: String get() = category.name.lowercase()

    private fun flowOf(page: DemoComponent): File = File(FLOWS, "${page.section}/${page.key}.yaml")

    /** Bir flow'un başındaki `tags:` listesi. */
    private fun tagsOf(flow: String): List<String> = flow.substringBefore("\n---").substringAfter("tags:\n", "")
        .lines()
        .takeWhile { it.startsWith("  - ") }
        .map { it.removePrefix("  - ").trim() }

    private companion object {
        /** Testler modülün klasöründe koşar: `app`. */
        const val FLOWS = "maestro/flows"

        /** Bir sayfanın olmayan flow'ların klasörleri: uygulamanın kabuğu ve katlanan telefonun pencereleri. */
        val OWN_FOLDERS = setOf("shell", "fold")
        const val OPEN_PAGE = "file: ../../subflows/open_page.yaml"
        const val PAGE_TAG = "page"
    }
}
