package com.pantrixui.android.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentPage
import com.pantrixui.android.demo.page.PAGE_API
import com.pantrixui.android.demo.page.PAGE_TABS
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.shell.demoCommandRoot
import com.pantrixui.android.demo.theme.AppTheme
import com.pantrixui.android.demo.theme.LocalDemoFindings
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Katalogdaki her sayfa, Robolectric'te, yatay tutulan bir tabletin penceresinde çizilerek: sayfa açılır, örnekleri
 * kurulur, "API" sekmesine geçilir ve bir örneğin kodu açılır. Hiçbir şeyin doğru göründüğünü söylemez; hiçbir sayfanın
 * çizilirken düşmediğini söyler. Elliden fazla sayfanın her birini her değişiklikte elle açmanın yerini tutar.
 *
 * Uygulamanın tanılaması açıktır: bir sayfa çizilince uygulamanın bulgularında hiçbir şey olmamalı. Tanılama sayfasının
 * bilerek bozulmuş örnekleri kendi alıcılarına bildirir, uygulamanınkine değil.
 *
 * Sayfalar bölüm bölüm, her bölüm kendi Compose testinde sırayla çizilir: düşen sayfanın adı hatanın başında yazar.
 * Bir Compose testinin bir dakikası vardır (`runComposeUiTest`, içindeki `runTest`'in süresi) ve bütün sayfalar yük altında bunu aşar; bir bölüm aşmaz.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class DemoPagesTest {
    /**
     * Bir örnek bir ViewModel kurduğunda onun kapsamı ana iş parçacığının dağıtıcısını ister. Masaüstü uygulamasında
     * onu Swing verir; bu modülün testlerinde Swing yoktur, yerine testin dağıtıcısı konur.
     */
    @BeforeTest
    fun a_main_dispatcher_for_view_models() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun the_main_dispatcher_is_put_back() = Dispatchers.resetMain()

    @Test
    fun every_page_draws_its_examples_its_api_and_the_code_of_an_example() = everyPageIn(DemoLanguage.Turkish)

    /**
     * İngilizcede çizilen, örneklerin derlemenin yazdığı ikizleridir: aynı kod, metinleri İngilizce. Bir ikiz
     * derlenip de çizilirken düşerse burada görülür: bir metnin çevirisi bir anahtarı bozmuş demektir.
     */
    @Test
    fun every_page_draws_in_english_too() = everyPageIn(DemoLanguage.English)

    private fun everyPageIn(language: DemoLanguage) {
        // Her sayfanın bulguları: hepsi bir arada söylenir, ilk bozuk sayfada durulmaz.
        val foundOnPages = mutableListOf<String>()
        DemoCategory.entries.forEach { category ->
            val pages = DemoComponent.entries.filter { it.category == category }
            if (pages.isNotEmpty()) foundOnPages += findingsOn(pages, language)
        }
        val found = foundOnPages.joinToString("\n")
        assertTrue(foundOnPages.isEmpty(), "what the diagnostics found in ${language.name}:\n$found")
    }

    /** [pages] drawn one after another in one Compose test, and what the diagnostics found on each. */
    private fun findingsOn(
        pages: List<DemoComponent>,
        language: DemoLanguage
    ): List<String> {
        val foundOnPages = mutableListOf<String>()
        runSizedComposeUiTest(width = WIDTH, height = HEIGHT) { drawEach(pages, language, foundOnPages) }
        return foundOnPages
    }

    private fun ComposeUiTest.drawEach(
        pages: List<DemoComponent>,
        language: DemoLanguage,
        foundOnPages: MutableList<String>
    ) {
        var shown by mutableStateOf(pages.first())
        var findings: PantrixFindings? = null
        setContent {
            AppTheme(settings = remember { DemoSettings(language = language) }) {
                findings = LocalDemoFindings.current
                // Uygulamanın kendi kısayolunun altında, uygulamadaki gibi: onu dinleyen bir sayfa gölgede kalır. Sayfa
                // kendi tembel listesidir: kaydıran odur, bir dış kaydırma değil.
                Box(modifier = Modifier.demoCommandRoot(onOpen = {}).fillMaxSize().padding(16.dp)) {
                    ComponentPage(component = shown, onOpenCatalogue = {})
                }
            }
        }
        pages.forEach { component ->
            val drawn = runCatching {
                findings?.clear()
                shown = component
                waitForIdle()
                val examples = component.page.examples
                assertTrue(examples.isNotEmpty(), "the page has no examples")
                // Sayfa tembel bir listedir: yalnızca ekrandaki kartlar kurulur. Her örnek sırayla ekrana getirilir ve
                // orada çizilir; her kartın kod düğmesi bir kez görülmelidir.
                val page = onNodeWithTag(PAGE)
                val seen = mutableSetOf<String>()
                examples.forEach { example ->
                    page.performScrollToKey(example.key)
                    waitForIdle()
                    onAllNodes(part(CODE)).fetchSemanticsNodes().forEach { node ->
                        seen += node.config.getOrNull(SemanticsProperties.TestTag).orEmpty()
                    }
                }
                assertEquals(examples.size, seen.size, "the examples drawn: $seen")
                // Bir örneğin kodu açılır ve yeniden örneğe dönülür.
                page.performScrollToIndex(0)
                waitForIdle()
                page.performScrollToKey(examples.first().key)
                waitForIdle()
                onAllNodes(part(CODE)).onFirst().performScrollTo().performClick()
                waitForIdle()
                onAllNodes(part(PREVIEW)).onFirst().performScrollTo().performClick()
                waitForIdle()
                if (component.page.api.isNotEmpty()) {
                    page.performScrollToKey(PAGE_TABS)
                    waitForIdle()
                    onNodeWithTag("Tabs_page.Tab_api").performScrollTo().performClick()
                    waitForIdle()
                    page.performScrollToKey(PAGE_API)
                    waitForIdle()
                    onNodeWithTag("Accordion_api").assertExists()
                    page.performScrollToKey(PAGE_TABS)
                    waitForIdle()
                    onNodeWithTag("Tabs_page.Tab_examples").performScrollTo().performClick()
                    waitForIdle()
                }
                findings?.all.orEmpty().forEach { finding ->
                    foundOnPages += "${component.name}: ${finding.check} ${finding.testTag} ${finding.message}"
                }
            }
            drawn.onFailure { cause ->
                throw AssertionError("${component.name} in ${language.name}: ${cause.message}", cause)
            }
        }
    }

    /**
     * Örnek kartlarındaki iki bölmeli düğmenin bir bölmesi. Bölmenin etiketi kartın anahtarını taşır
     * (`SegmentButton_view_<örnek>.Segment_code`); örnek ne olursa olsun aynı adla biter. Bir örneğin kendi içindeki
     * bölmeli düğme, bölmesinin anahtarı `code` olsa da, sayılmaz: onun düğmesi `view_` ile başlamaz.
     */
    private fun part(name: String) = SemanticsMatcher("the view switch's $name") { node ->
        val tag = node.config.getOrNull(SemanticsProperties.TestTag).orEmpty()
        "SegmentButton_view_" in tag && tag.endsWith(".$name")
    }

    private companion object {
        const val WIDTH = 1200
        const val HEIGHT = 1400
        const val CODE = "Segment_code"
        const val PAGE = "Page_examples"
        const val PREVIEW = "Segment_preview"
    }
}
