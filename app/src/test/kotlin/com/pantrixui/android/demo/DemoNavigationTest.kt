package com.pantrixui.android.demo

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.StateRestorationTester
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.navigation.DemoRoute
import com.pantrixui.android.demo.navigation.DemoSection
import com.pantrixui.android.demo.navigation.back
import com.pantrixui.android.demo.navigation.demoNavigationConfiguration
import com.pantrixui.android.demo.navigation.demoRouteAtLink
import com.pantrixui.android.demo.navigation.demoRouteForKey
import com.pantrixui.android.demo.navigation.go
import com.pantrixui.android.demo.navigation.link
import com.pantrixui.android.demo.navigation.open
import com.pantrixui.android.demo.navigation.route
import com.pantrixui.android.demo.navigation.select
import com.pantrixui.android.demo.navigation.show
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Geri yığınının kuralları: kökte genel bakış, üstünde katalog, onun üstünde bir bileşenin sayfası; "Ayarlar" ne
 * açıksa onun üstünde. Her sayfanın kendine ait, geri okunabilen bir anahtarı ve bağlantısı vardır ve bir bağlantı
 * sayfasını açar: uygulama onunla açıldığında da, açıkken geldiğinde de.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DemoNavigationTest {
    private val home = DemoRoute.Overview
    private val list = DemoRoute.Components
    private val settings = DemoRoute.Settings
    private val checkbox = DemoRoute.Component(DemoComponent.Checkbox.name)
    private val tabs = DemoRoute.Component(DemoComponent.Tabs.name)

    @Test
    fun a_component_opens_above_the_catalogue_and_back_returns_through_it() {
        val stack = stackOf(home, list)
        stack.open(DemoComponent.Checkbox)
        assertEquals(listOf<NavKey>(home, list, checkbox), stack)
        stack.back()
        assertEquals(listOf<NavKey>(home, list), stack)
        stack.back()
        assertEquals(listOf<NavKey>(home), stack)
    }

    /** Genel bakıştaki bir bağlantıdan da açılsa, sayfanın altında katalog vardır: geri oraya döner. */
    @Test
    fun a_component_opened_from_the_overview_has_the_catalogue_under_it() {
        val stack = stackOf(home)
        stack.open(DemoComponent.Checkbox)
        assertEquals(listOf<NavKey>(home, list, checkbox), stack)
    }

    @Test
    fun back_at_the_root_does_nothing() {
        val stack = stackOf(home)
        stack.back()
        assertEquals(listOf<NavKey>(home), stack)
    }

    /** Yan menüde bir sayfadan ötekine geçilir: yeni sayfa açık olanın yerini alır, üstüne yığılmaz. */
    @Test
    fun a_component_takes_the_place_of_the_one_that_is_open() {
        val stack = stackOf(home, list, checkbox)
        stack.open(DemoComponent.Tabs)
        assertEquals(listOf<NavKey>(home, list, tabs), stack)
        // Zaten açık olan sayfa olduğu gibi kalır.
        stack.open(DemoComponent.Tabs)
        assertEquals(listOf<NavKey>(home, list, tabs), stack)
    }

    @Test
    fun settings_open_above_what_is_shown_and_coming_back_uncovers_it() {
        val stack = stackOf(home, list, checkbox)
        stack.select(DemoSection.Settings)
        assertEquals(listOf<NavKey>(home, list, checkbox, settings), stack)
        stack.select(DemoSection.Components)
        assertEquals(listOf<NavKey>(home, list, checkbox), stack)
    }

    @Test
    fun leaving_settings_for_a_section_that_is_not_under_them_opens_its_start() {
        val overAPage = stackOf(home, list, checkbox, settings)
        overAPage.select(DemoSection.Overview)
        assertEquals(listOf<NavKey>(home), overAPage)
        val overTheOverview = stackOf(home, settings)
        overTheOverview.select(DemoSection.Components)
        assertEquals(listOf<NavKey>(home, list), overTheOverview)
    }

    @Test
    fun a_component_opened_from_settings_closes_them() {
        val stack = stackOf(home, list, checkbox, settings)
        stack.open(DemoComponent.Tabs)
        assertEquals(listOf<NavKey>(home, list, tabs), stack)
    }

    @Test
    fun the_open_section_s_own_button_returns_to_its_first_page() {
        val onAPage = stackOf(home, list, checkbox)
        onAPage.select(DemoSection.Components)
        assertEquals(listOf<NavKey>(home, list), onAPage)
        // İlk sayfasında olan bir bölüm olduğu yerde kalır.
        onAPage.select(DemoSection.Components)
        assertEquals(listOf<NavKey>(home, list), onAPage)
        val onSettings = stackOf(home, list, checkbox, settings)
        onSettings.select(DemoSection.Settings)
        assertEquals(listOf<NavKey>(home, list, checkbox, settings), onSettings)
        val atHome = stackOf(home)
        atHome.select(DemoSection.Overview)
        assertEquals(listOf<NavKey>(home), atHome)
    }

    @Test
    fun the_overview_s_button_leaves_only_the_overview() {
        val stack = stackOf(home, list, checkbox)
        stack.select(DemoSection.Overview)
        assertEquals(listOf<NavKey>(home), stack)
    }

    /** Yığın kuralların kurmadığı bir şekle girmiş olsa da kurallar geçerlidir. */
    @Test
    fun a_stack_out_of_shape_is_put_right_by_the_next_press() {
        val pageOverSettings = stackOf(home, settings, checkbox)
        pageOverSettings.select(DemoSection.Components)
        assertEquals(listOf<NavKey>(home, list), pageOverSettings)
        val twoSettings = stackOf(home, settings, list, settings)
        twoSettings.select(DemoSection.Overview)
        assertEquals(listOf<NavKey>(home), twoSettings)
    }

    @Test
    fun the_root_is_never_lost() {
        val settingsAlone = stackOf(settings)
        settingsAlone.select(DemoSection.Components)
        assertEquals(listOf<NavKey>(home, list), settingsAlone)
        val noRoot = stackOf(list, checkbox)
        noRoot.select(DemoSection.Settings)
        assertEquals(listOf<NavKey>(home, list, checkbox, settings), noRoot)
        val empty = stackOf()
        empty.select(DemoSection.Overview)
        assertEquals(listOf<NavKey>(home), empty)
    }

    /** Yan menüdeki bir satır: bir bileşeninki sayfasını açar, bir bölümünki düğmesine basılmış gibidir. */
    @Test
    fun a_row_of_the_side_menu_goes_to_its_page() {
        val stack = stackOf(home)
        stack.go(checkbox)
        assertEquals(listOf<NavKey>(home, list, checkbox), stack)
        stack.go(settings)
        assertEquals(listOf<NavKey>(home, list, checkbox, settings), stack)
        stack.go(list)
        assertEquals(listOf<NavKey>(home, list, checkbox), stack)
        stack.go(list)
        assertEquals(listOf<NavKey>(home, list), stack)
        stack.go(home)
        assertEquals(listOf<NavKey>(home), stack)
    }

    @Test
    fun the_selected_section_is_the_section_of_the_page_on_top() {
        assertEquals(DemoSection.Overview, home.section)
        assertEquals(DemoSection.Components, list.section)
        assertEquals(DemoSection.Components, checkbox.section)
        assertEquals(DemoSection.Settings, settings.section)
        assertEquals(DemoSection.entries, DemoSection.entries.map { it.route.section })
    }

    @Test
    fun every_page_has_an_address_of_its_own_that_reads_back_to_it() {
        val pages = everyPage()
        assertEquals(pages.size, pages.map { it.key }.toSet().size, "two pages share an address")
        pages.forEach { page -> assertEquals(page, demoRouteForKey(page.key), "the page of the key ${page.key}") }
        assertNull(demoRouteForKey("no-such-page"))
    }

    /** Yan menüde bir kategorinin anahtarı bir satırınkiyle aynı olsaydı ikisi birlikte seçili görünürdü. */
    @Test
    fun a_category_s_key_is_no_page_s_address() {
        val addresses = everyPage().map { it.key }.toSet()
        DemoCategory.entries.forEach { category ->
            assertEquals(false, category.key in addresses, "the key of ${category.name}")
        }
        assertEquals(DemoCategory.entries.size, DemoCategory.entries.map { it.key }.toSet().size)
    }

    @Test
    fun every_page_is_in_one_category_and_every_category_has_a_page() {
        assertEquals(DemoComponent.entries.toSet(), DemoCategory.entries.flatMap { it.components }.toSet())
        DemoCategory.entries.forEach { category ->
            assertEquals(true, category.components.isNotEmpty(), "the pages of ${category.name}")
        }
    }

    @Test
    fun an_address_is_the_name_in_lower_case_with_its_words_apart() {
        assertEquals("auto-resize-text-field", DemoComponent.AutoResizeTextField.key)
        assertEquals("tabs", DemoComponent.Tabs.key)
        assertEquals("button-group", DemoRoute.Component(DemoComponent.ButtonGroup.name).key)
    }

    @Test
    fun a_component_s_page_takes_its_title_from_the_component() {
        assertEquals(DemoComponent.Checkbox.title, checkbox.title)
        assertEquals(DemoComponent.Checkbox, checkbox.component)
    }

    /** Bir sayfa dışarıdan bir bağlantıyla açılır (DemoLinks): bağlantı sayfanın anahtarını taşır. */
    @Test
    fun every_page_has_a_link_of_its_own_that_reads_back_to_it() {
        assertEquals("pantrixui-android://page/checkbox", checkbox.link)
        assertEquals("pantrixui-android://page/settings", settings.link)
        everyPage().forEach { page -> assertEquals(page, demoRouteAtLink(page.link), "the page at ${page.link}") }
        // Sonundaki eğik çizgi, sorgu ve parça sayfayı değiştirmez; düzen büyük harfle de yazılabilir.
        listOf(
            "pantrixui-android://page/checkbox/",
            "pantrixui-android://page/checkbox?x=1",
            "PantrixUI-Android://Page/checkbox#a"
        ).forEach { assertEquals(checkbox, demoRouteAtLink(it), "the page at `$it`") }
        // Hata ayıklama derlemesi kendi düzenini dinler: aynı sayfayı açar.
        assertEquals(checkbox, demoRouteAtLink("pantrixui-android-debug://page/checkbox"))
    }

    @Test
    fun a_link_no_page_has_reads_as_none() {
        listOf(
            "",
            "pantrixui-android://page/",
            "pantrixui-android://page/no-such-page",
            "pantrixui-android://page/Checkbox",
            "pantrixui-android://other/checkbox",
            "pantrixui://page/checkbox",
            "https://page/checkbox",
            "#checkbox"
        ).forEach { assertNull(demoRouteAtLink(it), "the page at `$it`") }
    }

    @Test
    fun a_component_s_address_shows_its_page_above_the_catalogue_alone() {
        val onAnotherPage = stackOf(home, list, tabs)
        onAnotherPage.show(checkbox)
        assertEquals(listOf<NavKey>(home, list, checkbox), onAnotherPage)
        // Ayarlar açıkken de: sayfa onların altında kalmaz.
        val underSettings = stackOf(home, list, tabs, settings)
        underSettings.show(checkbox)
        assertEquals(listOf<NavKey>(home, list, checkbox), underSettings)
        // Geri düğmesi kataloğa döner.
        underSettings.back()
        assertEquals(listOf<NavKey>(home, list), underSettings)
    }

    @Test
    fun the_overview_s_address_and_one_no_page_has_leave_only_the_overview() {
        val toTheOverview = stackOf(home, list, checkbox, settings)
        toTheOverview.show(home)
        assertEquals(listOf<NavKey>(home), toTheOverview)
        val unknown = stackOf(home, list, checkbox)
        unknown.show(null)
        assertEquals(listOf<NavKey>(home), unknown)
    }

    @Test
    fun the_catalogue_s_address_shows_it_above_the_overview() {
        val stack = stackOf(home, list, checkbox, settings)
        stack.show(list)
        assertEquals(listOf<NavKey>(home, list), stack)
    }

    @Test
    fun the_settings_address_opens_them_as_their_button_does() {
        val stack = stackOf(home, list, checkbox)
        stack.show(settings)
        assertEquals(listOf<NavKey>(home, list, checkbox, settings), stack)
        // Açık olan sayfanın adresi yığını olduğu gibi bırakır.
        stack.show(settings)
        assertEquals(listOf<NavKey>(home, list, checkbox, settings), stack)
    }

    @Test
    fun showing_the_open_page_again_leaves_one_copy_of_it() {
        val stack = stackOf(home, list, checkbox)
        stack.show(checkbox)
        assertEquals(listOf<NavKey>(home, list, checkbox), stack)
        val atHome = stackOf(home)
        atHome.show(home)
        assertEquals(listOf<NavKey>(home), atHome)
    }

    /** Uygulamayı açan bağlantı, yeni kurulan yığına gelir: kökte genel bakış, sayfa kuralların koyduğu yerde. */
    @Test
    fun the_app_opened_by_a_link_shows_the_stack_its_page_has() {
        fun openedAt(route: DemoRoute?): List<NavKey> = stackOf(home).apply { show(route) }
        assertEquals(listOf<NavKey>(home), openedAt(home))
        assertEquals(listOf<NavKey>(home, list), openedAt(list))
        assertEquals(listOf<NavKey>(home, list, checkbox), openedAt(checkbox))
        assertEquals(listOf<NavKey>(home, settings), openedAt(settings))
        // Tanınmayan bir bağlantıda: genel bakış.
        assertEquals(listOf<NavKey>(home), openedAt(null))
    }

    /**
     * Etkinlik yeniden kurulunca (ekran dönünce, süreç kapatılıp geri gelince) yığın kaydedildiği gibi geri okunur: her
     * sayfa türünün serileştiricisi [demoNavigationConfiguration]'dadır.
     */
    @Test
    fun a_stack_is_read_back_as_it_was_saved_when_the_activity_is_made_again() = runComposeUiTest {
        val restoration = StateRestorationTester(this)
        var stack: NavBackStack<NavKey>? = null
        restoration.setContent {
            stack = rememberNavBackStack(demoNavigationConfiguration, home)
        }
        runOnIdle {
            checkNotNull(stack).run {
                open(DemoComponent.Checkbox)
                select(DemoSection.Settings)
            }
        }
        restoration.emulateSaveAndRestore()
        assertEquals(listOf<NavKey>(home, list, checkbox, settings), checkNotNull(stack).toList())
    }

    /** Katalogdaki her sayfanın içeriği yazılmış: özeti, en az bir örneği ve her örneğin kodu var. */
    @Test
    fun every_page_has_a_summary_and_examples_with_their_code() {
        DemoComponent.entries.forEach { component ->
            val page = component.page
            assertEquals(true, page.summary.tr.isNotBlank(), "the summary of ${component.name}")
            assertEquals(true, page.examples.isNotEmpty(), "the examples of ${component.name}")
            page.examples.forEach { example ->
                assertEquals(true, example.title.tr.isNotBlank(), "the title of ${component.name}.${example.key}")
                assertEquals(true, example.description.tr.isNotBlank(), "what ${component.name}.${example.key} says")
                assertEquals(true, example.code.tr.isNotBlank(), "the code of ${component.name}.${example.key}")
            }
            val keys = page.examples.map { it.key }
            assertEquals(keys.size, keys.toSet().size, "two examples of ${component.name} share a key")
        }
    }

    private fun everyPage(): List<DemoRoute> =
        DemoSection.entries.map { it.route } + DemoComponent.entries.map { DemoRoute.Component(it.name) }

    private fun stackOf(vararg pages: NavKey): MutableList<NavKey> = mutableListOf(*pages)
}
