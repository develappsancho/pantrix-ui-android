package com.pantrixui.android.demo

import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.catalog.generatedComponentCount
import com.pantrixui.android.demo.catalog.generatedLineCoverage
import com.pantrixui.android.demo.navigation.DemoCategory
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.navigation.DemoLinks
import com.pantrixui.android.demo.navigation.DemoRoute
import com.pantrixui.android.demo.navigation.back
import com.pantrixui.android.demo.navigation.link
import com.pantrixui.android.demo.page.PAGE_TABS
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.ceil
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/**
 * Uygulamanın kabuğu, Robolectric'te çizilerek: dar pencerede alt bar ve katalog, geniş pencerede yan menü; bir
 * bileşenin sayfasında örnek ile kodu arasında geçiş ve API sekmesi; üst bar'daki düğmeler ve "Ayarlar".
 *
 * Pencerenin genişliği testin yüzeyinin genişliğidir: uygulama gezinmesinin yerini ondan seçer.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DemoShellTest {
    @Test
    fun a_narrow_window_has_the_bar_at_its_foot_and_opens_on_the_overview() = narrow {
        onNodeWithTag("NavigationBar_demo").assertExists()
        onNodeWithTag("Sidebar_demo").assertDoesNotExist()
        onNodeWithTag("NavigationBar_demo.Item_overview").assertIsSelected()
        onNodeWithText("Bileşenlere göz at").assertExists()
    }

    /** Genel bakışın ilk kartı kütüphanenin bileşen sayısıdır, kaynağından sayılan; ardından sayfaların sayısı. */
    @Test
    fun the_overview_counts_the_components_and_the_pages() = wide {
        onNodeWithText(generatedComponentCount.toString()).assertExists()
        onNodeWithText("bileşen").assertExists()
        onNodeWithText(DemoComponent.entries.size.toString()).assertExists()
        val components = generatedComponentCount
        assertTrue(components in 1 until DemoComponent.entries.size, "$components components")
    }

    /**
     * Genel bakışın son kartı kütüphanenin testlerinin satır kapsamasıdır, Kover'ın ölçtüğü: Türkçede yüzde işareti
     * sayıdan önce gelir, ondalık virgülle ayrılır.
     */
    @Test
    fun the_overview_says_the_line_coverage_of_the_library_s_tests() = wide {
        assertTrue(generatedLineCoverage in 0..1000, "$generatedLineCoverage tenths of a percent")
        onNodeWithText("%${generatedLineCoverage / 10},${generatedLineCoverage % 10}").assertExists()
        onNodeWithText("test kapsaması").assertExists()
    }

    @Test
    fun a_page_is_reached_through_the_catalogue_and_left_by_the_back_button() = narrow {
        onNodeWithTag("NavigationBar_demo.Item_components").performClick()
        onNodeWithTag("NavigationBar_demo.Item_components").assertIsSelected()
        // Kart aranarak listenin başına getirilir: kaydırılarak getirilen bir kart alt bar'ın altında durabilir.
        onNodeWithTag("TextField_search").performTextInput("Badge")
        onNodeWithTag("Card_badge").performClick()
        // Sayfanın adı üst bar'da, sayfanın başında ve ekmek kırıntısının sonunda yazar.
        val titles = onAllNodesWithText("Badge").fetchSemanticsNodes().size
        assertTrue(titles >= 2, "the page's name is written $titles times")
        // Sayfa "Bileşenler"dedir: bar'da o bölüm seçili kalır.
        onNodeWithTag("NavigationBar_demo.Item_components").assertIsSelected()
        onNodeWithContentDescription("Geri").performClick()
        onNodeWithTag("TextField_search").assertExists()
        onNodeWithContentDescription("Geri").assertDoesNotExist()
    }

    /** Arama sayfanın adına, özetine ve belgelediği API adlarına bakar: bir composable'ın adı sayfasını bulur. */
    @Test
    fun the_catalogue_finds_a_page_by_a_name_of_its_api() = narrow {
        onNodeWithTag("NavigationBar_demo.Item_components").performClick()
        onNodeWithTag("TextField_search").performTextInput("PantrixBadgedBox")
        onNodeWithTag("Card_badge").assertExists()
        onNodeWithTag("Card_button").assertDoesNotExist()
        onNodeWithTag("Alert_no_results").assertDoesNotExist()
    }

    @Test
    fun a_search_that_finds_nothing_says_so() = narrow {
        onNodeWithTag("NavigationBar_demo.Item_components").performClick()
        onNodeWithTag("TextField_search").performTextInput("böyle bir bileşen yok")
        onNodeWithTag("Alert_no_results").assertExists()
        onNodeWithTag("Card_badge").assertDoesNotExist()
    }

    /**
     * Uygulamayı açan bağlantı (DemoLinks): `onCreate`'te, uygulama kurulmadan gelir ve uygulama kurulunca sayfasını
     * açar. Sayfanın altında katalog vardır: geri oraya döner.
     */
    @Test
    fun the_link_that_opens_the_app_shows_its_page_above_the_catalogue() {
        DemoLinks.open("pantrixui-android://page/badge")
        narrow {
            onNodeWithTag("Breadcrumb_page.Item_badge").assertExists()
            onNodeWithTag("NavigationBar_demo.Item_components").assertIsSelected()
            onNodeWithContentDescription("Geri").performClick()
            onNodeWithTag("TextField_search").assertExists()
        }
    }

    /**
     * Uygulama açıkken gelen bağlantı açık sayfanın yerini alır; "Ayarlar"ın bağlantısı onları açık sayfanın üstüne
     * açar.
     */
    @Test
    fun a_link_that_comes_while_the_app_is_open_takes_the_open_page_s_place() = narrow(DemoComponent.Badge) {
        DemoLinks.open("pantrixui-android://page/tabs")
        waitForIdle()
        onNodeWithTag("Breadcrumb_page.Item_tabs").assertExists()
        onNodeWithTag("Breadcrumb_page.Item_badge").assertDoesNotExist()
        DemoLinks.open("pantrixui-android://page/settings")
        waitForIdle()
        onNodeWithTag("NavigationBar_demo.Item_settings").assertIsSelected()
        onNodeWithTag("NavigationBar_demo.Item_settings").performClick()
        onNodeWithTag("NavigationBar_demo.Item_components").performClick()
        onNodeWithTag("Breadcrumb_page.Item_tabs").assertExists()
    }

    /** Bir sayfadaki bölüm etiketi kataloğu o bölüme süzülmüş olarak açar. */
    @Test
    fun a_page_s_category_opens_the_catalogue_at_that_category() = narrow(DemoComponent.Badge) {
        onNodeWithTag("Chip_category").performClick()
        onNodeWithTag("Chip_elements").assertIsSelected()
        // Katalog tembel bir listedir: aşağıdaki bir kart ancak oraya kaydırılınca kurulur.
        val catalogue = onNodeWithTag("Page_catalogue")
        catalogue.performScrollToNode(hasTestTag("Card_badge"))
        assertFails("the catalogue has a page of another category") {
            catalogue.performScrollToNode(hasTestTag("Card_carousel"))
        }
        // "Tümü" süzgeci kaldırır.
        catalogue.performScrollToNode(hasTestTag("Chip_all"))
        onNodeWithTag("Chip_all").performClick()
        onNodeWithTag("Card_carousel").assertDoesNotExist()
        catalogue.performScrollToNode(hasTestTag("Card_carousel"))
        onNodeWithTag("Card_colors").assertDoesNotExist()
    }

    @Test
    fun a_wide_window_has_the_side_menu_and_a_page_is_one_press_away() = wide {
        onNodeWithTag("Sidebar_demo").assertExists()
        onNodeWithTag("NavigationBar_demo").assertDoesNotExist()
        onNodeWithTag("Sidebar_demo.Item_overview").assertIsSelected()
        // Bir kategori açılır, içindeki sayfa seçilir.
        onNodeWithTag("Sidebar_demo.Item_badge").assertDoesNotExist()
        onNodeWithTag("Sidebar_demo.Section_category_elements").performClick()
        onNodeWithTag("Sidebar_demo.Item_badge").performClick()
        onNodeWithTag("Sidebar_demo.Item_badge").assertIsSelected()
        onNodeWithText("Nokta ve sayı").assertExists()
        // Yan menü görünürken her sayfa bir basış uzaktadır: geri düğmesi yoktur.
        onNodeWithContentDescription("Geri").assertDoesNotExist()
        // Menüden başka bir sayfaya geçilir.
        onNodeWithTag("Sidebar_demo.Item_button").performClick()
        onNodeWithTag("Sidebar_demo.Item_button").assertIsSelected()
        onNodeWithText("Varyantlar").assertExists()
    }

    /** Adresiyle açılan bir sayfanın kategorisi menüde kendiliğinden açıktır: sayfa nerede olduğunu gösterir. */
    @Test
    fun the_side_menu_opens_the_category_of_the_page_that_is_shown() = wide(DemoComponent.Carousel) {
        onNodeWithTag("Sidebar_demo.Item_carousel").assertIsSelected()
        onNodeWithTag("Sidebar_demo.Item_badge").assertDoesNotExist()
    }

    @Test
    fun the_settings_stand_at_the_foot_of_the_side_menu() = wide {
        onNodeWithTag("Sidebar_demo.Item_settings").performClick()
        onNodeWithTag("Sidebar_demo.Item_settings").assertIsSelected()
        onNodeWithTag("SegmentButton_theme").assertExists()
    }

    @Test
    fun an_example_changes_between_itself_and_its_code() = wide(DemoComponent.Badge) {
        val code = "PantrixBadge(count = 128)"
        onNodeWithText(code, substring = true).assertDoesNotExist()
        onNodeWithTag("SegmentButton_view_badgedotandcount.Segment_code").performScrollTo().performClick()
        onNodeWithText(code, substring = true).assertExists()
        onNodeWithTag("SegmentButton_view_badgedotandcount.Segment_preview").performClick()
        onNodeWithText(code, substring = true).assertDoesNotExist()
    }

    /**
     * API sekmesi kütüphanenin bir parametre için söylediğini Türkçesiyle gösterir; kaynaktaki İngilizcesi katalogda
     * durur ama sayfada yazmaz.
     */
    @Test
    fun the_api_tab_shows_what_the_library_says_of_a_parameter() = wide(DemoComponent.Badge) {
        val count = DemoComponent.Badge.page.api.first { it.name == "PantrixBadge" }
            .parameters.single { it.name == "count" }
        assertEquals("the number to show, or null for a dot.", count.description.en)
        val told = count.description.tr
        onNodeWithText(told).assertDoesNotExist()
        onNodeWithTag("Tabs_page.Tab_api").performScrollTo().performClick()
        onNodeWithText(told).assertExists()
        onNodeWithText(count.description.en).assertDoesNotExist()
        // Çağıranın göremediği sabitin adı değil değeri yazar.
        onNodeWithText("= 99").assertExists()
        // Örnekler o sekmede değildir.
        onNodeWithText("Nokta ve sayı").assertDoesNotExist()
        onNodeWithTag("Tabs_page.Tab_examples").performScrollTo().performClick()
        onNodeWithText("Nokta ve sayı").assertExists()
    }

    /** Özellikler geniş pencerede açık başlar; telefonda kapalıdır ve başlığına basınca açılır. */
    @Test
    fun the_features_start_open_in_a_wide_window_and_closed_in_a_narrow_one() {
        val feature = "Sıfır da bir sayıdır."
        wide(DemoComponent.Badge) {
            onNodeWithText(feature, substring = true).assertExists()
        }
        narrow(DemoComponent.Badge) {
            onNodeWithText(feature, substring = true).assertDoesNotExist()
            onNodeWithTag("Accordion_features.Header_features").performClick()
            onNodeWithText(feature, substring = true).assertExists()
        }
    }

    @Test
    fun the_theme_button_turns_the_theme_and_says_what_it_will_turn_it_to() = narrow {
        onNodeWithContentDescription("Koyu temaya geç").performClick()
        onNodeWithContentDescription("Açık temaya geç").assertExists()
        // Ayarlardaki seçim onu izler.
        onNodeWithTag("NavigationBar_demo.Item_settings").performClick()
        onNodeWithTag("SegmentButton_theme.Segment_dark").assertIsSelected()
        onNodeWithTag("SegmentButton_theme.Segment_light").performClick()
        onNodeWithContentDescription("Koyu temaya geç").assertExists()
    }

    @Test
    fun the_menu_in_the_bar_changes_the_font_and_the_settings_show_it() = narrow {
        onNodeWithTag("overview.IconButton_appearance").performClick()
        untilShown()
        onNodeWithText("Poppins").performClick()
        onNodeWithTag("NavigationBar_demo.Item_settings").performClick()
        onNodeWithTag("SegmentButton_typography.Segment_poppins").assertIsSelected()
    }

    /** Sağdan sola çizilen uygulamada üst bar'ın düğmeleri pencerenin sol yarısındadır. */
    @Test
    fun right_to_left_mirrors_the_whole_app() = narrow {
        val middle = NARROW.dp / 2
        val before = onNodeWithTag("overview.IconButton_theme").getUnclippedBoundsInRoot()
        assertTrue(before.left > middle, "left to right, the button is at $before")
        onNodeWithTag("overview.IconButton_appearance").performClick()
        untilShown()
        onNodeWithText("Sağdan sola yaz").performClick()
        val mirrored = onNodeWithTag("overview.IconButton_theme").getUnclippedBoundsInRoot()
        assertTrue(mirrored.right < middle, "right to left, the button is at $mirrored")
        // Menüdeki satır artık geri dönmeyi önerir.
        onNodeWithTag("overview.IconButton_appearance").performClick()
        untilShown()
        onNodeWithText("Soldan sağa yaz").performClick()
        val back = onNodeWithTag("overview.IconButton_theme").getUnclippedBoundsInRoot()
        assertTrue(back.left > middle, "left to right again, the button is at $back")
    }

    /**
     * Bir sayfadan ötekine geçilirken iki sayfa birlikte durur: geçişin hiçbir karesinde bir etiket iki kez
     * bulunmaz. Her sayfanın bar'ındaki düğmeler durdukları sayfanın adıyla bulunur; genel bakışın bölüm kartları da
     * kataloğun sayfa kartlarından ayrı adlar taşır (`Card_category_form` ile `Card_form`). Geçişler kare kare
     * oynatılır: genel bakıştan kataloğa ve katalogdan bir sayfaya.
     */
    @Test
    fun while_one_page_gives_way_to_another_no_tag_is_carried_twice() = wide {
        onNodeWithTag("Card_category_form").assertExists()
        pageChange(from = "overview", to = "components") {
            onNodeWithTag("Sidebar_demo.Item_components").performClick()
        }
        onNodeWithTag("Sidebar_demo.Section_category_elements").performClick()
        waitForIdle()
        pageChange(from = "components", to = "badge") { onNodeWithTag("Sidebar_demo.Item_badge").performClick() }
    }

    @Test
    fun settings_open_over_a_page_and_leaving_them_uncovers_it() = narrow(DemoComponent.Badge) {
        onNodeWithTag("NavigationBar_demo.Item_settings").performClick()
        onNodeWithTag("SegmentButton_theme").assertExists()
        onNodeWithTag("NavigationBar_demo.Item_components").performClick()
        assertEquals(true, onAllNodesWithText("Badge").fetchSemanticsNodes().isNotEmpty())
        onNodeWithContentDescription("Geri").assertExists()
    }

    /**
     * Tanılama "Ayarlar"dan kapatılıp yeniden açılınca uygulama yeniden kurulmaz: "Ayarlar" açık kalır, altındaki
     * sayfa da yerindedir.
     */
    @Test
    fun the_diagnostics_switch_leaves_the_app_where_it_is() = narrow(DemoComponent.Badge) {
        onNodeWithTag("NavigationBar_demo.Item_settings").performClick()
        onNodeWithTag("SwitchButton_diagnostics").performSemanticsAction(SemanticsActions.OnClick)
        onNodeWithTag("SwitchButton_diagnostics").assertIsOff()
        onNodeWithTag("SegmentButton_theme").assertExists()
        onNodeWithTag("SwitchButton_diagnostics").performSemanticsAction(SemanticsActions.OnClick)
        onNodeWithTag("SwitchButton_diagnostics").assertIsOn()
        onNodeWithTag("SegmentButton_theme").assertExists()
        onNodeWithTag("NavigationBar_demo.Item_components").performClick()
        onNodeWithContentDescription("Geri").assertExists()
    }

    /**
     * Üst bar'daki dil düğmesi uygulamanın her sözünü birlikte çevirir: yan menünün satırları, sayfanın başlığı,
     * özeti, örnek kartlarının başlıkları ve düğmeleri. Düğmenin üstünde geçilecek dilin kısaltması yazar.
     */
    @Test
    fun the_language_button_turns_the_whole_app_to_english_and_back() = wide(DemoComponent.Badge) {
        val first = DemoComponent.Badge.page.examples.first().title
        // Düğmenin üstündeki kısaltma ekran okuyucuya okunmaz; ona düğmenin ne yapacağı söylenir.
        onNodeWithContentDescription("İngilizceye geç").assertExists()
        onNodeWithText("EN", useUnmergedTree = true).assertExists()
        onNodeWithTag("Sidebar_demo.Item_components").assertTextEquals("Bileşenler")
        onNodeWithTag("Breadcrumb_page.Item_components").assertTextEquals("Bileşenler")
        onNodeWithText(first.tr).assertExists()
        onNodeWithText("Örnekler (${DemoComponent.Badge.page.examples.size})").assertExists()

        onNodeWithTag("badge.Button_language").performClick()
        onNodeWithText("TR", useUnmergedTree = true).assertExists()
        // Kabuk: yan menü ve sayfanın çerçevesi.
        onNodeWithTag("Sidebar_demo.Item_components").assertTextEquals("Components")
        onNodeWithTag("Breadcrumb_page.Item_components").assertTextEquals("Components")
        assertTrue(onAllNodesWithText("Bileşenler").fetchSemanticsNodes().isEmpty(), "no Turkish name is left")
        onNodeWithText("Examples (${DemoComponent.Badge.page.examples.size})").assertExists()
        // Sayfa: örneğin başlığı ve kartının düğmeleri.
        onNodeWithText(first.en).assertExists()
        onNodeWithText(first.tr).assertDoesNotExist()
        assertTrue(onAllNodesWithText("Preview").fetchSemanticsNodes().isNotEmpty(), "the cards' view switch")
        // Seçili sayfa ve açık bölüm yerinde kalır: anahtarlar dilden bağımsızdır.
        onNodeWithTag("Sidebar_demo.Item_badge").assertIsSelected()

        onNodeWithTag("badge.Button_language").performClick()
        onNodeWithText("EN", useUnmergedTree = true).assertExists()
        onNodeWithTag("Sidebar_demo.Item_components").assertTextEquals("Bileşenler")
        onNodeWithText(first.tr).assertExists()
    }

    /** "Ayarlar"daki seçici aynı ayarı değiştirir; bir dilin adı orada kendi dilinde yazar. */
    @Test
    fun the_settings_page_chooses_the_language_too() = wide {
        onNodeWithTag("Sidebar_demo.Item_settings").performClick()
        onNodeWithText("Dil").assertExists()
        onNodeWithTag("SegmentButton_language.Segment_turkish").assertIsSelected()
        onNodeWithTag("SegmentButton_language.Segment_english").performClick()
        onNodeWithText("Language").assertExists()
        onNodeWithText("Dil").assertDoesNotExist()
        // Öteki ayarların adları ve seçenekleri de çevrilir; dillerin adları değişmez.
        onNodeWithText("Density").assertExists()
        onNodeWithText("Comfortable").assertExists()
        onNodeWithText("Türkçe").assertExists()
        onNodeWithText("TR", useUnmergedTree = true).assertExists()
    }

    /** API sekmesi kütüphanenin sözünü uygulamanın dilinde gösterir: İngilizcede kaynaktaki hâliyle. */
    @Test
    fun the_api_tab_follows_the_language() = wide(DemoComponent.Badge) {
        val count = DemoComponent.Badge.page.api.first { it.name == "PantrixBadge" }
            .parameters.single { it.name == "count" }
        onNodeWithTag("badge.Button_language").performClick()
        onNodeWithTag("Tabs_page.Tab_api").performScrollTo().performClick()
        onNodeWithText(count.description.en).assertExists()
        onNodeWithText(count.description.tr).assertDoesNotExist()
        onNodeWithText("Signature").assertExists()
    }

    /**
     * API sekmesi bir fonksiyonun ne döndürdüğünü de söyler: kütüphanedeki açıklamasının `@return` satırı,
     * parametrelerinin altında, kendi başlığıyla ve uygulamanın dilinde.
     */
    @Test
    fun the_api_tab_says_what_a_function_returns_under_its_parameters() = wide(DemoComponent.JsonView) {
        val api = DemoComponent.JsonView.page.api
        val paths = api.single { it.name == "jsonViewPaths" }
        val returns = paths.returns
        assertEquals("the paths, in the order the text writes them.", returns.en)
        onNodeWithTag("Page_examples").performScrollToKey(PAGE_TABS)
        onNodeWithTag("Tabs_page.Tab_api").performScrollTo().performClick()
        // Yalnızca ilk bölüm açık başlar: fonksiyonun bölümü açılana dek içi çizilmez.
        onNodeWithText(returns.tr).assertDoesNotExist()
        onNodeWithTag("Accordion_api.Header_api_${api.indexOf(paths)}").performScrollTo().performClick()
        onNodeWithText(returns.tr).assertExists()
        onNodeWithText(returns.en).assertDoesNotExist()
        // Başlığı son parametrenin açıklamasının altındadır, metni de başlığının. Bir kod parçasının iki yanına boşluk
        // çizilir: açıklama, son kod parçasından sonraki sözleriyle aranır.
        val lastWords = paths.parameters.last().description.tr.substringAfterLast('`').trim()
        val lastParameter = onNodeWithText(lastWords, substring = true).getUnclippedBoundsInRoot()
        val label = onNodeWithText("Döndürdüğü").getUnclippedBoundsInRoot()
        assertTrue(label.top >= lastParameter.bottom, "the label is at $label, the last parameter at $lastParameter")
        val told = onNodeWithText(returns.tr).getUnclippedBoundsInRoot()
        assertTrue(told.top >= label.bottom, "what it returns is at $told, its label at $label")

        onNodeWithTag("json-view.Button_language").performClick()
        onNodeWithText("Returns").assertExists()
        onNodeWithText(returns.en).assertExists()
        onNodeWithText(returns.tr).assertDoesNotExist()
        onNodeWithText("Döndürdüğü").assertDoesNotExist()
    }

    /**
     * Yan menü, en uzun sayfa adını ("Filled Auto Resize Text Field") kesmeden yazacak kadar geniştir: bir bileşenin
     * adı üç noktayla biterse okuyan hangi sayfaya gideceğini bilemez. "Ayarlar"ın sunduğu her yazı tipinde ve her
     * yoğunlukta bakılır: en geniş yazı tipi ile en ferah yoğunluk birlikte en az yeri bırakır. Yeni bir sayfanın adı
     * sığmazsa burada görülür.
     */
    @Test
    fun no_name_in_the_side_menu_is_cut() = wide {
        val cut = mutableListOf<String>()
        onNodeWithTag("Sidebar_demo.Item_settings").performClick()
        TypographyStyle.entries.forEach { typography ->
            onNodeWithTag("SegmentButton_typography.Segment_${typography.name.lowercase()}").performClick()
            PantrixDensity.entries.forEach { density ->
                onNodeWithTag("SegmentButton_density.Segment_${density.name.lowercase()}").performClick()
                DemoCategory.entries.forEach { category ->
                    // Bir bölüm açılınca alttaki başlıklar menünün görünen yerinden çıkabilir: başlık önce görünür
                    // yere getirilir, yoksa basış boşa gider ve bölüm açılmaz.
                    onNodeWithTag("Sidebar_demo.Section_${category.key.asTag()}").performScrollTo().performClick()
                    category.components.forEach { component ->
                        val row = onNodeWithTag("Sidebar_demo.Item_${component.key.asTag()}", useUnmergedTree = true)
                        val layouts = row.fetchSemanticsNode().textLayouts()
                        assertTrue(layouts.isNotEmpty(), "the row of ${component.title.tr} has a text")
                        val where = "${component.title.tr} (${typography.name}, ${density.name})"
                        if (layouts.any { it.isCut() }) cut += where
                    }
                }
            }
        }
        assertEquals(emptyList(), cut, "the names the side menu cuts")
    }

    /**
     * Sayfanın içeriği alt bar'ın arkasından kayar. Klavyeyle odaklanan bir öğe kaydırma alanının kenarına getirilir,
     * ve o kenar bar'ın arkasıdır: halka orada görünmezdi. İçerik, sonunda bar'ın payı kadar boşluk bıraktığını söyler
     * (`Modifier.scrollPadding`): odaklanan öğe, halkasıyla birlikte, bar'ın üstünde durur.
     */
    @Test
    fun what_takes_the_focus_far_down_a_page_is_shown_above_the_bar_at_the_foot() = narrow(DemoComponent.Pagination) {
        val far = "Pagination_large.Step_next"
        // Sayfa tembel bir listedir: kart önce kurulur; sonra liste kaydırılır ve düğme pencerenin dibinde, bar'ın
        // arkasında kalır.
        val page = showCardWith(DemoComponent.Pagination, far).fetchSemanticsNode()
        // The button can be below the window, where its bounds in the root are cut to nothing: its own are read.
        val top = with(density) { onNodeWithTag(far).getUnclippedBoundsInRoot().top.toPx() } - page.boundsInRoot.top
        onNodeWithTag("Page_examples").performSemanticsAction(SemanticsActions.ScrollBy) {
            assertTrue(it(0f, top - page.size.height * FOOT))
        }
        waitForIdle()
        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(far).requestFocus()
        waitForIdle()
        onNodeWithTag(far).assertIsFocused()
        val bar = onNodeWithTag("NavigationBar_demo").fetchSemanticsNode().boundsInRoot
        val focused = onNodeWithTag(far).fetchSemanticsNode().boundsInRoot
        val ring = with(density) { RING_REACH.toPx() }
        val said = "the focused button ends at ${focused.bottom}, the bar starts at ${bar.top}"
        assertTrue(focused.bottom + ring <= bar.top, said)
        assertTrue(focused.top >= 0f, "the focused button starts at ${focused.top}")
    }

    /**
     * Yana kayan çerçeve iki ucunda bir odak halkasının yeri kadar taşar: içeriğinin en başındaki ve en sonundaki
     * öğenin halkası kesilmez. İçerik çerçevenin dışındaki yazıyla aynı hizada başlar; kayan alanın kenarı ondan bir
     * halka uzaktadır.
     */
    @Test
    fun a_frame_that_scrolls_sideways_has_room_for_a_ring_at_both_ends() = narrow(DemoComponent.Pagination) {
        val first = "Pagination_around_siblings.Step_previous"
        val last = "Pagination_around_siblings.Step_next"
        val ring = with(density) { RING_REACH.toPx() }
        // Sayfalamanın öğesi dokunma hedefinin ortasında çizilir: hedefin kenarı öğeden bu kadar dışarıdadır.
        val room = with(density) { ((TOUCH_TARGET - PAGINATION_ITEM) / 2).toPx() }
        // Çerçevedeki satır, çerçevesiz bir örneğin satırıyla aynı hizada başlar. Sayfa tembel bir listedir: ikisinin
        // kartı sırayla ekrana getirilir.
        showCardWith(DemoComponent.Pagination, "Pagination_plain.Step_previous")
        val outside = onNodeWithTag("Pagination_plain.Step_previous").fetchSemanticsNode().positionInRoot.x
        showCardWith(DemoComponent.Pagination, first)
        val inTheFrame = onNodeWithTag(first).fetchSemanticsNode().positionInRoot.x
        assertEquals(outside, inTheFrame, "where the frame's row starts")
        // The ring is the keyboard's: the screen is taken out of touch mode, as a key that is pressed does.
        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(first).requestFocus()
        waitForIdle()
        val atTheStart = onNodeWithTag(first).fetchSemanticsNode()
        val frame = atTheStart.scrolledSideways().boundsInRoot
        assertEquals(ring + room, atTheStart.positionInRoot.x - frame.left, "before the first button of the frame")
        // Çerçevedeki satır pencereden geniştir: sonuncusu görünmez, odağı alınca çerçeve sonuna kadar kayar.
        onNodeWithTag(last).requestFocus()
        waitForIdle()
        val atTheEnd = onNodeWithTag(last).fetchSemanticsNode()
        val end = atTheEnd.positionInRoot.x + atTheEnd.size.width
        assertEquals(ring + room, frame.right - end, "after the last button of the frame")
    }

    /**
     * Sayfanın tembel listesinde [component]'in örneklerinden [tag]'i tutanın kartını ekrana getirir: kartlar sırayla,
     * etiket kurulana dek. Listeyi verir.
     */
    private fun ComposeUiTest.showCardWith(
        component: DemoComponent,
        tag: String
    ): SemanticsNodeInteraction {
        val page = onNodeWithTag("Page_examples")
        component.page.examples.forEach { example ->
            page.performScrollToKey(example.key)
            waitForIdle()
            if (onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) return page
        }
        throw AssertionError("no card of ${component.name} holds $tag")
    }

    /** Bu düğümü yana kaydıran kap: üstündekilerden, yana kaydığını söyleyen ilki. */
    private fun SemanticsNode.scrolledSideways(): SemanticsNode =
        generateSequence(parent) { it.parent }.first { SemanticsProperties.HorizontalScrollAxisRange in it.config }

    /** Bir anahtarın test etiketindeki yazılışı: kütüphane harf ve rakam olmayanı alt çizgi yapar. */
    private fun String.asTag(): String = replace('-', '_')

    /** Bu düğümün ve altındakilerin yazıları, ekrana dizildikleri hâlleriyle. */
    private fun SemanticsNode.textLayouts(): List<TextLayoutResult> {
        val own = mutableListOf<TextLayoutResult>()
        config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.let { lay -> assertTrue(lay(own)) }
        return own + children.flatMap { it.textLayouts() }
    }

    /**
     * Yazı yerine sığmadı mı: bir satırı üç noktayla bitti, ya da sözcüklerinin istediğinden dar bir yere dizildi.
     * `hasVisualOverflow`'a bakılmaz: buradan okunan dizilim yazıya verilen yerin tamamında yeniden kurulur ve
     * kendisine verilenden dar duran her yazı, kesilmediği hâlde, taşmış görünür. Üç noktaya da tek başına
     * güvenilmez: yeniden kurulan dizilim kesilen bir satırı üç noktasız verebilir.
     */
    private fun TextLayoutResult.isCut(): Boolean =
        (0 until lineCount).any { isLineEllipsized(it) } || size.width < ceil(multiParagraph.maxIntrinsicWidth)

    private fun narrow(
        page: DemoComponent? = null,
        test: ComposeUiTest.() -> Unit
    ) = app(NARROW, page, test)

    private fun wide(
        page: DemoComponent? = null,
        test: ComposeUiTest.() -> Unit
    ) = app(WIDE, page, test)

    /**
     * [change]'in açtığı geçişi kare kare oynatır ve her karede pencerenin etiketlerini sayar: biri iki kez bulunursa
     * test düşer. [from] ile [to]'nun bar'ları bir karede birlikte görülmezse de düşer: o zaman sayılan bir geçiş
     * değildir.
     */
    private fun ComposeUiTest.pageChange(
        from: String,
        to: String,
        change: () -> Unit
    ) {
        mainClock.autoAdvance = false
        change()
        var together = false
        repeat(PAGE_CHANGE_FRAMES) { frame ->
            mainClock.advanceTimeByFrame()
            val tags = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .map { it.config[SemanticsProperties.TestTag] }
            val twice = tags.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            assertTrue(twice.isEmpty(), "from $from to $to, frame ${frame + 1}: $twice carried twice")
            if ("$from.Button_language" in tags && "$to.Button_language" in tags) together = true
        }
        assertTrue(together, "$from and $to never stood together: no change of page was seen")
        mainClock.autoAdvance = true
        waitForIdle()
    }

    /** Uygulamayı [width] genişliğinde bir pencerede, verildiyse [page]'in bağlantısıyla açılmış gibi kurar. */
    private fun app(
        width: Int,
        page: DemoComponent?,
        test: ComposeUiTest.() -> Unit
    ) = runSizedComposeUiTest(width = width, height = HEIGHT) {
        // Sistem uygulamayı açan bağlantıyı etkinliğe uygulama kurulmadan verir: uygulama kurulunca alır.
        page?.let { DemoLinks.open(DemoRoute.Component(it.name).link) }
        // Uygulama cihazın dilinde açılır; bu testler Türkçe metinlere bakar ve dili kendileri verir.
        setContent { App(settings = remember { DemoSettings() }) }
        test()
    }

    private companion object {
        /** Bir telefonun genişliği: gezinme alt bar'dadır. */
        const val NARROW = 420

        /** Yan menünün sütun olarak açıldığı geniş bir pencere: yatay tutulan bir tablet. */
        const val WIDE = 1400
        const val HEIGHT = 900

        /** Bir odak halkasının öğeden taştığı kadar: 2dp'lik halka ve öğeyle arasındaki 2dp. */
        val RING_REACH = 4.dp

        /** Android'in dokunma hedefi, ve sayfalamanın içinde çizilen öğesi. */
        val TOUCH_TARGET = 48.dp
        val PAGINATION_ITEM = 40.dp

        /** Where, as a share of the page's height, a button is left before it takes the focus: behind the bar. */
        const val FOOT = 0.95f

        /** Bir sayfanın yerini ötekine bıraktığı kareler, fazlasıyla: iki sayfa iki kare birlikte durur. */
        const val PAGE_CHANGE_FRAMES = 6
    }
}
