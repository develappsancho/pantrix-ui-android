package com.pantrixui.android.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.demo.catalog.AppName
import com.pantrixui.android.demo.catalog.Bilingual
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.ExampleContent
import com.pantrixui.android.demo.page.ExampleCard
import com.pantrixui.android.demo.page.LocalExampleEvents
import com.pantrixui.android.demo.shell.DemoSettings
import com.pantrixui.android.demo.theme.AppTheme
import com.pantrixui.android.demo.theme.TypographyStyle
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.rememberFoldsInNode
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Örnek kartının örneklerin yerine üstlendiği iki şey: "Son olay" satırı ve pencere seçicisi. Katalogdaki bir sayfaya
 * değil, burada kurulan bir örneğe bakar: kartın sözü sayfalardan bağımsızdır.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ExampleCardTest {
    @Test
    fun an_example_that_reports_has_the_line_and_it_says_the_last_thing_reported() = card(Reporting) {
        onNodeWithTag(LINE).assertTextEquals("Son olay: henüz yok")
        onNodeWithTag("Button_save").performClick()
        onNodeWithTag(LINE).assertTextEquals("Son olay: Kaydet'e basıldı")
        onNodeWithTag("Button_delete").performClick()
        onNodeWithTag(LINE).assertTextEquals("Son olay: Sil'e basıldı")
        // Satır, basılan düğmenin dışında bir yerde değişir: ekran okuyucuya değiştiğini kendisi haber verir.
        onNodeWithTag(LINE).assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    /** Kodun kopyalama düğmesi örneğin adını taşır: bir sayfadaki iki kartın düğmeleri birbirine karışmaz. */
    @Test
    fun the_code_has_its_copy_button_under_the_example_s_own_key() = card(Reporting) {
        onNodeWithTag(COPY).assertDoesNotExist()
        onNodeWithTag("SegmentButton_view_probe.Segment_code").performClick()
        onNodeWithTag(COPY).assertExists()
    }

    /** Koda geçilince örnek kompozisyondan çıkar ve dönünce baştan kurulur: eski olay yeni örneğin olayı değildir. */
    @Test
    fun the_line_starts_again_when_the_example_is_built_again() = card(Reporting) {
        onNodeWithTag("Button_save").performClick()
        onNodeWithTag("SegmentButton_view_probe.Segment_code").performClick()
        onNodeWithTag(LINE).assertDoesNotExist()
        onNodeWithTag("SegmentButton_view_probe.Segment_preview").performClick()
        onNodeWithTag(LINE).assertTextEquals("Son olay: henüz yok")
    }

    @Test
    fun an_example_that_reports_nothing_has_no_line_and_no_window_selector() = card(Plain) {
        onNodeWithTag(LINE).assertDoesNotExist()
        onNodeWithTag(SELECTOR).assertDoesNotExist()
        onNodeWithTag(NOW).assertDoesNotExist()
        onNodeWithTag("plain").assertExists()
    }

    /** "Gerçek" seçiliyken örnek uygulamanın penceresini görür ve kartın genişliğindedir. */
    @Test
    fun a_windowed_example_starts_in_the_real_window_as_wide_as_its_card() = card(Windowed) {
        onNodeWithTag("$SELECTOR.Segment_real").assertExists()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Large genişlik · Medium yükseklik")
        onNodeWithTag("Text_seen").assertTextEquals("1200 × 700 · Large")
        val content = onNodeWithTag("stage").getUnclippedBoundsInRoot()
        // Kartın iki yanındaki boşluk ve çerçevenin iç boşluğu düşülünce kalan.
        assertEquals(CARD_WIDTH.dp - MARGIN.dp * 2 - INSET.dp * 2, content.right - content.left)
        onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
    }

    @Test
    fun a_narrow_window_draws_the_example_as_wide_as_a_phone_and_tells_it_so() = card(Windowed) {
        onNodeWithTag("$SELECTOR.Segment_narrow").performClick()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Compact genişlik · Medium yükseklik")
        onNodeWithTag("Text_seen").assertTextEquals("360 × 800 · Compact")
        val content = onNodeWithTag("stage").getUnclippedBoundsInRoot()
        assertEquals(360.dp, content.right - content.left)
        // Kartın başından başlar, ortalanmaz.
        assertEquals(MARGIN.dp + INSET.dp + EDGE.dp, content.left)
        onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
    }

    /** "Orta" dik tutulan bir tablettir: genişliği `Medium`, yüksekliği sabit pencerelerin içinde tek `Expanded`. */
    @Test
    fun a_medium_window_is_a_tablet_held_upright() = card(Windowed) {
        onNodeWithTag("$SELECTOR.Segment_medium").performClick()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Medium genişlik · Expanded yükseklik")
        onNodeWithTag("Text_seen").assertTextEquals("768 × 1024 · Medium")
        val content = onNodeWithTag("stage").getUnclippedBoundsInRoot()
        assertEquals(768.dp, content.right - content.left)
        onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
    }

    /** "Kısa" yatay tutulan bir telefondur: çoğu telefonun yatayı gibi genişliği `Expanded`, yüksekliği `Compact`. */
    @Test
    fun a_short_window_is_a_phone_on_its_side_wide_enough_to_be_expanded() = card(Windowed) {
        onNodeWithTag("$SELECTOR.Segment_short").performClick()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Expanded genişlik · Compact yükseklik")
        onNodeWithTag("Text_seen").assertTextEquals("880 × 400 · Expanded")
    }

    /**
     * Katlanmaya bakan bir örneğin seçicisinde "Kitap" ile "Masa" da durur: yarı açık bir katlanabilirin iç ekranı,
     * kat yeri birinde dikey, ötekinde yatay. Ötekinin seçicisinde ikisi yoktur.
     */
    @Test
    fun a_card_that_reads_the_fold_offers_a_book_and_a_table() = card(Folding) {
        onNodeWithTag("$SELECTOR.Segment_book").performClick()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Expanded genişlik · Medium yükseklik · kitap duruşu")
        onNodeWithTag("Text_seen").assertTextEquals("841 × 701 · Expanded")
        onNodeWithTag("$SELECTOR.Segment_tabletop").performClick()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Medium genişlik · Medium yükseklik · masa duruşu")
        onNodeWithTag("Text_seen").assertTextEquals("701 × 841 · Medium")
        onNodeWithTag("$SELECTOR.Segment_narrow").performClick()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Compact genişlik · Medium yükseklik")
    }

    @Test
    fun a_card_that_reads_no_fold_offers_the_five_windows_alone() = card(Windowed) {
        onNodeWithTag("$SELECTOR.Segment_wide").assertExists()
        onNodeWithTag("$SELECTOR.Segment_book").assertDoesNotExist()
        onNodeWithTag("$SELECTOR.Segment_tabletop").assertDoesNotExist()
    }

    /**
     * Katlanan pencerenin kat yeri o pencerenin köşesinden ölçülür, kart sayfada nerede olursa olsun: kitapta 841
     * dp'lik pencerenin tam ortasında, 420,5 dp'de; "Gerçek"te kat yeri yoktur. Pencere küçültülerek çizildiğinde de
     * kat yeri içerikle birlikte küçülür ve yine ortadadır.
     */
    @Test
    fun the_fold_of_a_window_that_folds_is_measured_from_its_corner() {
        // 700 dp'lik kartta 841 dp'lik pencere küçültülerek çizilir.
        for (width in listOf(CARD_WIDTH, 700)) {
            card(Folding, width = width) {
                onNodeWithTag("Text_fold").assertTextEquals("kat yeri yok")
                onNodeWithTag("$SELECTOR.Segment_book").performClick()
                onNodeWithTag("Text_fold").assertTextEquals("kat yeri 420.5 dp")
                onNodeWithTag("$SELECTOR.Segment_tabletop").performClick()
                onNodeWithTag("Text_fold").assertTextEquals("kat yeri yok")
            }
        }
    }

    /** Dört sabit pencere dört ayrı genişlik sınıfıdır: `Expanded` da artık yalnızca "Gerçek"te görülmez. */
    @Test
    fun the_four_fixed_windows_are_four_width_classes() = card(Windowed) {
        val classes = FIXED.map { window ->
            onNodeWithTag("$SELECTOR.Segment_$window").performClick()
            seen().substringAfter(" · ")
        }
        assertEquals(listOf("Compact", "Medium", "Expanded", "Large"), classes)
    }

    /** Karta sığmayan pencere sıkıştırılmaz: kendi genişliğinde çizilir, yana kayar ve altında çubuğu çıkar. */
    @Test
    fun a_window_far_wider_than_the_card_scrolls_sideways_under_a_scrollbar() = card(Windowed, width = 500) {
        onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
        onNodeWithTag("$SELECTOR.Segment_wide").performClick()
        onNodeWithTag(NOW).assertTextEquals("Şu an: Large genişlik · Medium yükseklik")
        onNodeWithTag("Text_seen").assertTextEquals("1280 × 800 · Large")
        val content = onNodeWithTag("stage").getUnclippedBoundsInRoot()
        assertEquals(1280.dp, content.right - content.left)
        onNodeWithTag(SCROLL_BAR).assertExists()
        // Çerçevenin içi 1280 dp ve iki yanındaki 12 dp'dir; kartın ona ayırdığı yer 428 dp.
        assertEquals(1304f - 428f, onNodeWithTag("stage").fetchSemanticsNode().roomToScroll())
        // Çubuğu sürüklemek içeriği kaydırır: tutamak sona giderken içeriğin başı kartın dışına çıkar.
        val before = onNodeWithTag("stage").getUnclippedBoundsInRoot().left
        onNodeWithTag(SCROLL_BAR).performTouchInput { swipeLeft() }
        assertEquals(before, onNodeWithTag("stage").getUnclippedBoundsInRoot().left, "a drag to the start stays")
        onNodeWithTag(SCROLL_BAR).performTouchInput { swipe(center, centerRight) }
        val after = onNodeWithTag("stage").getUnclippedBoundsInRoot().left
        assertTrue(after < before, "the content was at $before and is at $after")
        // Kayan pencereden sığan bir pencereye geçilince çubuk kalmaz; kayana dönülünce yine çıkar.
        onNodeWithTag("$SELECTOR.Segment_narrow").performClick()
        onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
        assertEquals(0f, onNodeWithTag("stage").fetchSemanticsNode().roomToScroll())
        onNodeWithTag("$SELECTOR.Segment_wide").performClick()
        onNodeWithTag(SCROLL_BAR).assertExists()
    }

    /**
     * Kartından biraz geniş bir pencere yana kaymaz: örnek pencerenin tam genişliğinde kurulur ve karta sığan küçük
     * bir resmi çizilir. Masaüstünde "Geniş" böyledir: sayfa 1040 dp'de durur, pencere 1280 dp'dir.
     */
    @Test
    fun a_window_a_little_wider_than_its_card_is_drawn_smaller_and_not_scrolled() = card(Windowed, width = 1040) {
        onNodeWithTag("$SELECTOR.Segment_wide").performClick()
        // Kart 1000 dp'dir ve pencerenin kenarının içinde örneğe 944 dp kalır: 944 / 1280.
        onNodeWithTag(NOW).assertTextEquals("Şu an: Large genişlik · Medium yükseklik · %74\u00A0ölçek")
        onNodeWithTag("Text_seen").assertTextEquals("1280 × 800 · Large")
        val stage = onNodeWithTag("stage").fetchSemanticsNode()
        assertEquals(1280, stage.size.width, "the example is laid out as wide as its window")
        // Çizilen resim kenarın içini bir uçtan ötekine doldurur ve dışına taşmaz.
        val start = (MARGIN + INSET + EDGE).toFloat()
        assertEquals(start, stage.boundsInRoot.left, absoluteTolerance = 0.5f)
        assertEquals(1040 - start, stage.boundsInRoot.right, absoluteTolerance = 0.5f)
        onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
        assertEquals(0f, stage.roomToScroll(), "the example has nowhere to scroll to")
    }

    /** Küçük çizilen bir örnek yine basılır: işaretçinin yeri de resimle birlikte ölçeklenir. */
    @Test
    fun a_click_on_a_button_of_a_window_drawn_smaller_arrives() = card(Windowed, width = 1040) {
        onNodeWithTag("$SELECTOR.Segment_wide").performClick()
        onNodeWithTag("Button_count").performClick()
        onNodeWithTag("Text_counted").assertTextEquals("1")
        // Düğmenin ekranda çizildiği yere basan bir fare ona basar.
        val button = onNodeWithTag("Button_count").fetchSemanticsNode()
        val drawn = button.boundsInRoot
        assertTrue(drawn.width < button.size.width, "the button is drawn $drawn, smaller than ${button.size}")
        onRoot().performMouseInput { click(drawn.center) }
        onNodeWithTag("Text_counted").assertTextEquals("2")
        // Küçülmeden önce kaplayacağı ama resminin kaplamadığı yer düğme değildir.
        onRoot().performMouseInput { click(drawn.centerLeft.copy(x = drawn.left + button.size.width * 0.9f)) }
        onNodeWithTag("Text_counted").assertTextEquals("2")
    }

    /** Küçük çizilen örnek resminin yüksekliği kadar yer tutar: altında, küçülmemiş hâlinin boşluğu kalmaz. */
    @Test
    fun a_window_drawn_smaller_takes_no_more_height_than_its_picture() = card(Windowed, width = 1040) {
        // Resmin altında, küçülmeyen bir pencerede olduğu gibi, yalnızca pencerenin kenarı ile kartın boşluğu vardır.
        for (window in listOf("narrow", "wide")) {
            onNodeWithTag("$SELECTOR.Segment_$window").performClick()
            val last = onNodeWithTag("Text_counted").fetchSemanticsNode().boundsInRoot
            val card = onNodeWithTag("Card_probe").fetchSemanticsNode().boundsInRoot
            assertEquals((EDGE + INSET).toFloat(), card.bottom - last.bottom, absoluteTolerance = 1f, "under $window")
        }
    }

    /** Küçültmenin sonu %60'tır: ondan küçük çizilecek pencere küçültülmez, kendi boyutunda kalır ve yana kayar. */
    @Test
    fun a_window_is_drawn_no_smaller_than_sixty_percent() {
        // Pencerenin kenarının içinde örneğe 768 dp kalan kart: 768 / 1280, tam %60.
        card(Windowed, width = 864) {
            onNodeWithTag("$SELECTOR.Segment_wide").performClick()
            onNodeWithTag(NOW).assertTextEquals("Şu an: Large genişlik · Medium yükseklik · %60\u00A0ölçek")
            onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
        }
        // Bir dp dar kartta pencere küçülmez: kayar, ve satır bir ölçek söylemez.
        card(Windowed, width = 863) {
            onNodeWithTag("$SELECTOR.Segment_wide").performClick()
            onNodeWithTag(NOW).assertTextEquals("Şu an: Large genişlik · Medium yükseklik")
            onNodeWithTag(SCROLL_BAR).assertExists()
            val drawn = onNodeWithTag("Button_count").fetchSemanticsNode()
            assertEquals(drawn.size.width.toFloat(), drawn.boundsInRoot.width, "the button is drawn in its own size")
        }
    }

    /**
     * Kartına birkaç dp ile sığmayan pencere de küçültülür ve satır bunu söyler: yüze yuvarlanan bir ölçek %99
     * yazar, yüzde yüz bir küçültme değildir. Sığan pencere için satır bir ölçek söylemez.
     */
    @Test
    fun a_window_two_dp_too_wide_is_drawn_at_99_percent_and_one_that_fits_at_no_scale() {
        // Pencerenin kenarının içinde örneğe 1278 dp kalan kart: 1278 / 1280.
        card(Windowed, width = 1374) {
            onNodeWithTag("$SELECTOR.Segment_wide").performClick()
            onNodeWithTag(NOW).assertTextEquals("Şu an: Large genişlik · Medium yükseklik · %99\u00A0ölçek")
            onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
        }
        // İki dp geniş kartta pencere sığar.
        card(Windowed, width = 1376) {
            onNodeWithTag("$SELECTOR.Segment_wide").performClick()
            onNodeWithTag(NOW).assertTextEquals("Şu an: Large genişlik · Medium yükseklik")
            val stage = onNodeWithTag("stage").fetchSemanticsNode()
            assertEquals(1280f, stage.boundsInRoot.width, "the example is drawn in its own size")
            onNodeWithTag(SCROLL_BAR).assertDoesNotExist()
        }
    }

    /**
     * Ölçüler piksele yuvarlanır ve ayrı ayrı yuvarlanan iki ölçü bir piksel ayrı düşebilir. Kaymayan bir pencere o
     * bir piksel için kaymaz ve çubuk çizmez: tarayıcının %110 yakınlaştırmasında "Gerçek" böyle bir çubuk çiziyordu.
     * Küçültülen pencerenin resmi de kenarının içinde biter.
     */
    @Test
    fun a_window_that_does_not_scroll_keeps_to_its_room_to_the_pixel_at_any_density() {
        val wrong = mutableListOf<String>()
        for (density in DENSITIES) {
            card(Windowed, width = 1040, density = density) {
                for (window in WINDOWS) {
                    onNodeWithTag("$SELECTOR.Segment_$window").performClick()
                    if (exists(SCROLL_BAR)) wrong += "a scrollbar under $window at $density"
                    if (exists(SELECTOR_BAR)) wrong += "a scrollbar under the selector with $window at $density"
                }
                // "Geniş" seçili kaldı ve bu kartta küçültülür. Resmin bittiği yer, kartın boşluğu ile pencerenin
                // kenarı piksele yuvarlandıktan sonra kalan yerin sonudur.
                val card = onNodeWithTag("Card_probe").fetchSemanticsNode().boundsInRoot
                val inside = card.right - (INSET * density).roundToInt() - (EDGE * density).roundToInt()
                val past = onNodeWithTag("stage").fetchSemanticsNode().boundsInRoot.right - inside
                if (past > ROUNDING) wrong += "the picture ends $past px outside its frame at $density"
                if (past < -1f) wrong += "the picture ends ${-past} px short of its frame at $density"
            }
        }
        assertEquals(emptyList(), wrong)
    }

    /**
     * Pencere değişince örnek yeniden kurulmaz: hatırladığı kalır. Durumu gösteren örnekler buna dayanır. Kendi
     * boyutunda duran, küçültülen ve yana kayan pencereler arasında da böyledir: 1000 dp'lik kartta "Geniş"
     * küçültülür, 460 dp'lik kartta "Orta", "Kısa" ve "Geniş" yana kayar.
     */
    @Test
    fun what_the_example_remembers_survives_a_change_of_window() {
        for (width in listOf(1040, 500)) {
            card(Windowed, width = width) {
                onNodeWithTag("Button_count").performClick()
                onNodeWithTag("Button_count").performClick()
                onNodeWithTag("Text_counted").assertTextEquals("2")
                for (window in FIXED + "real") {
                    onNodeWithTag("$SELECTOR.Segment_$window").performClick()
                    onNodeWithTag("Text_counted").assertTextEquals("2")
                }
            }
        }
    }

    /**
     * Beş düğmeli seçici 360 dp genişliğindeki bir pencereye sığar: iki dilde de hiçbir etiketi kesilmez ve hepsi,
     * yana kaydırmadan, görünür. "Ayarlar"ın sunduğu her yazı tipinde ve her yoğunlukta bakılır: en geniş yazı tipi
     * ile en ferah yoğunluk birlikte en az yeri bırakır.
     */
    @Test
    fun no_label_of_the_selector_is_cut_in_a_window_360dp_wide() {
        val wrong = mutableListOf<String>()
        val settings = DemoSettings()
        onAPhone(settings = settings) {
            for (language in DemoLanguage.entries) {
                for (typography in TypographyStyle.entries) {
                    for (density in PantrixDensity.entries) {
                        settings.language = language
                        settings.typography = typography
                        settings.density = density
                        waitForIdle()
                        val where = "${language.name}, ${typography.name}, ${density.name}"
                        wrong += cutSegments().map { "$it is cut ($where)" }
                        wrong += hiddenSegments().map { "$it is out of sight ($where)" }
                    }
                }
            }
        }
        assertEquals(emptyList(), wrong)
    }

    /**
     * Telefonların bir dp'si tam sayıda piksel değildir. Seçicinin boşlukları piksele yuvarlanınca satırından bir
     * piksel de taşmaz: taşsaydı, o bir piksel için yana kayar ve altına bir çubuk çizerdi.
     */
    @Test
    fun the_selector_of_a_phone_fits_its_row_to_the_pixel_at_any_density() {
        val wrong = mutableListOf<String>()
        for (density in DENSITIES) {
            for (language in DemoLanguage.entries) {
                onAPhone(settings = DemoSettings(language = language), density = density) {
                    val where = "${language.name}, at $density"
                    wrong += cutSegments().map { "$it is cut ($where)" }
                    wrong += hiddenSegments().map { "$it is out of sight ($where)" }
                    if (exists(SELECTOR_BAR)) wrong += "the selector scrolls ($where)"
                }
            }
        }
        assertEquals(emptyList(), wrong)
    }

    /**
     * Telefonda eşit paylar en uzun etiketi keserdi. Her düğme kendi etiketi kadar yer alır, etiketlerden artan yer
     * düğmelerin iki yanına bölünür ve seçici yine satırını doldurur.
     */
    @Test
    fun on_a_phone_each_button_of_the_selector_is_as_wide_as_its_label_needs() = onAPhone {
        val widths = WINDOWS.zip(segmentWidths()).toMap()
        assertTrue(widths.getValue("real") > widths.getValue("narrow"), "\"Gerçek\" is no wider than \"Dar\": $widths")
        // Satırın tamamı, düğmelerin iki yanına eşit bölünemeyen birkaç piksel dışında.
        val row = PHONE_WIDTH - PAGE_MARGIN * 2 - INSET * 2
        val selector = onNodeWithTag(SELECTOR).fetchSemanticsNode().size.width
        assertTrue(row - selector in 0 until WINDOWS.size * 2, "the selector is $selector wide in a row of $row")
    }

    /** Geniş bir kartta seçici yerini doldurur ve düğmeleri onu eşit paylaşır. */
    @Test
    fun in_a_wide_card_the_buttons_of_the_selector_share_its_width_equally() = card(Windowed) {
        val widths = segmentWidths()
        assertTrue(widths.max() - widths.min() <= 1, "the buttons are $widths wide")
        val selector = onNodeWithTag(SELECTOR).getUnclippedBoundsInRoot()
        assertEquals(CARD_WIDTH.dp - MARGIN.dp * 2 - INSET.dp * 2, selector.right - selector.left)
        onNodeWithTag(SELECTOR_BAR).assertDoesNotExist()
    }

    /**
     * Seçici hiçbir genişlikte bir etiketi kesmez: yeri eşit paylaşırken de, her düğme kendi etiketi kadarken de, yana
     * kayarken de. 360 dp'lik bir penceredeki kartın genişliğinden itibaren kaymaz da. İki dilde, bir telefondan dar
     * karttan geniş bir tabletinkine kadar bakılır.
     */
    @Test
    fun the_selector_cuts_no_label_at_any_width_and_scrolls_in_no_card_a_phone_has() {
        val wrong = mutableListOf<String>()
        val settings = DemoSettings()
        var width by mutableIntStateOf(CARD_WIDTH)
        runSizedComposeUiTest(width = CARD_WIDTH, height = HEIGHT) {
            setContent {
                AppTheme(settings = settings) {
                    Box(modifier = Modifier.width(width.dp)) { ExampleCard(example = Windowed) }
                }
            }
            for (language in DemoLanguage.entries) {
                for (card in NARROWEST_CARD..CARD_WIDTH step WIDTH_STEP) {
                    settings.language = language
                    width = card
                    waitForIdle()
                    val where = "${language.name}, a card of $card"
                    wrong += cutSegments().map { "$it is cut ($where)" }
                    if (card >= PHONE_CARD && exists(SELECTOR_BAR)) wrong += "the selector scrolls ($where)"
                }
            }
        }
        assertEquals(emptyList(), wrong)
    }

    /**
     * Yazı iki katına büyüdüğünde düğmeler telefona en dar boşlukla da sığmaz: seçici yana kayar, çubuğu çıkar ve
     * etiketleri bütün kalır.
     */
    @Test
    fun a_selector_too_wide_for_its_row_scrolls_sideways_with_its_labels_whole() = onAPhone(fontScale = 2f) {
        assertEquals(emptyList(), cutSegments())
        onNodeWithTag(SELECTOR_BAR).assertExists()
        assertTrue("wide" in hiddenSegments(), "the last button is out of sight: ${hiddenSegments()}")
        // Çubuk sonuna sürüklenince sondaki düğme görünür.
        onNodeWithTag(SELECTOR_BAR).performTouchInput { swipe(centerLeft, centerRight) }
        assertTrue("wide" !in hiddenSegments(), "the last button is in sight: ${hiddenSegments()}")
    }

    /**
     * 360 dp'lik bir telefonda "Dar" küçültülerek çizilir ve "Şu an" satırı ölçeği de taşır. Satır iki dilde de tek
     * satırda kalır ve hiçbir şeyi kesilmez: yerine sığmayan bir satır bunu yazısı küçülerek yapar.
     */
    @Test
    fun on_a_phone_the_line_that_also_says_the_scale_stays_on_one_line() {
        listOf(DemoLanguage.Turkish, DemoLanguage.English).forEach { language ->
            onAPhone(settings = DemoSettings(language = language)) {
                val plain = onNodeWithTag(NOW, useUnmergedTree = true).fetchSemanticsNode().textLayouts().single()
                onNodeWithTag("$SELECTOR.Segment_narrow").performClick()
                val scaled = onNodeWithTag(NOW, useUnmergedTree = true).fetchSemanticsNode()
                assertTrue("%" in scaled.said(), scaled.said())
                val layout = scaled.textLayouts().single()
                val seen = "$language: ${scaled.said()}, ${layout.size} beside ${plain.size}"
                assertEquals(1, layout.lineCount, seen)
                assertTrue(!layout.isCut(), seen)
            }
        }
    }

    /** Yazı iki katına büyüdüğünde satır en küçük boyunda da sığmaz: ikinci satıra iner, yine kesilmez. */
    @Test
    fun a_line_too_long_for_its_smallest_size_takes_a_second_line_and_is_not_cut() = onAPhone(fontScale = 2f) {
        onNodeWithTag("$SELECTOR.Segment_narrow").performClick()
        val layout = onNodeWithTag(NOW, useUnmergedTree = true).fetchSemanticsNode().textLayouts().single()
        assertEquals(2, layout.lineCount)
        assertTrue((0 until layout.lineCount).none { layout.isLineEllipsized(it) }, "no line ends in an ellipsis")
    }

    /**
     * Kart uygulamanın dilindeki örneği çizer ve onun kodunu gösterir; kendi sözleri de o dildedir. İngilizce örnek
     * ayrı bir composable'dır (derlemenin yazdığı ikiz): dil değişince öteki kurulur ve baştan başlar.
     */
    @Test
    fun the_card_draws_and_shows_the_example_of_the_app_s_language() {
        val settings = DemoSettings(language = DemoLanguage.English)
        card(TwoLanguages, settings = settings) {
            onNodeWithTag("Button_press").assertTextEquals("Press")
            onNodeWithTag(LINE).assertTextEquals("Last event: none yet")
            onNodeWithTag("Button_press").performClick()
            onNodeWithTag(LINE).assertTextEquals("Last event: Pressed")
            onNodeWithText("Probe").assertExists()
            onNodeWithText("An example that tests the card.").assertExists()
            onNodeWithTag("SegmentButton_view_probe.Segment_code").assertTextEquals("Code").performClick()
            onNodeWithText("Press()", substring = true).assertExists()

            settings.language = DemoLanguage.Turkish
            waitForIdle()
            onNodeWithText("Bas()", substring = true).assertExists()
            onNodeWithTag("SegmentButton_view_probe.Segment_preview").assertTextEquals("Önizleme").performClick()
            onNodeWithTag("Button_press").assertTextEquals("Bas")
            onNodeWithTag(LINE).assertTextEquals("Son olay: henüz yok")
            onNodeWithText("Deneme").assertExists()
        }
    }

    /**
     * Örnek ekrandayken dil değişirse bildirdiği de onunla gider: İngilizce örneğin söylediği, Türkçe kartın
     * satırında kalmaz.
     */
    @Test
    fun what_an_example_reported_does_not_outlive_its_language() {
        val settings = DemoSettings(language = DemoLanguage.English)
        card(TwoLanguages, settings = settings) {
            onNodeWithTag("Button_press").performClick()
            onNodeWithTag(LINE).assertTextEquals("Last event: Pressed")

            settings.language = DemoLanguage.Turkish
            waitForIdle()
            onNodeWithTag("Button_press").assertTextEquals("Bas")
            onNodeWithTag(LINE).assertTextEquals("Son olay: henüz yok")
            onNodeWithTag("Button_press").performClick()
            onNodeWithTag(LINE).assertTextEquals("Son olay: Basıldı")
        }
    }

    /**
     * Kodu, kütüphanenin değil bu uygulamanın olan bir adı çağıran örnek: kodun altında bunu söyleyen not durur,
     * uygulamanın dilinde, ve her adı ne olduğuyla birlikte sayar. Önizlemede not yoktur; öyle bir ad çağırmayan
     * örneğin kodunun altında da yoktur.
     */
    @Test
    fun the_code_of_an_example_that_calls_the_app_s_own_names_says_so_under_it() {
        val settings = DemoSettings()
        card(Borrowing, settings = settings) {
            onNodeWithTag(OWN).assertDoesNotExist()
            onNodeWithTag("SegmentButton_view_probe.Segment_code").performClick()
            assertEquals(
                "Bu kodda demo'nun olan, kütüphanenin olmayan adlar var; kendi uygulamanda yerlerine kendi kodun " +
                    "gelir:",
                onNodeWithTag(OWN).fetchSemanticsNode().said()
            )
            onNodeWithText(" LocalExampleEvents : Örneğin olanı bildirdiği yer.").assertExists()
            // Açıklaması olmayan bir ad da sayılır, yalnızca adıyla.
            onNodeWithText(" ownColors ").assertExists()

            settings.language = DemoLanguage.English
            waitForIdle()
            assertEquals(
                "This code calls names that are the demo's, not the library's; in your own app, your own code " +
                    "takes their place:",
                onNodeWithTag(OWN).fetchSemanticsNode().said()
            )
            onNodeWithText(" LocalExampleEvents : Where the example tells what happened.").assertExists()
        }
        card(Plain) {
            onNodeWithTag("SegmentButton_view_probe.Segment_code").performClick()
            onNodeWithText("Probe()", substring = true).assertExists()
            onNodeWithTag(OWN).assertDoesNotExist()
        }
    }

    /** Pencere seçicisinin düğmeleri ve altındaki satır da uygulamanın dilindedir; satırın söylediği ölçek de. */
    @Test
    fun the_window_selector_speaks_the_app_s_language() =
        card(Windowed, settings = DemoSettings(language = DemoLanguage.English)) {
            val names = WINDOWS.map { onNodeWithTag("$SELECTOR.Segment_$it").fetchSemanticsNode().said() }
            assertEquals(listOf("Real", "Narrow", "Medium", "Short", "Wide"), names)
            onNodeWithTag(NOW).assertTextEquals("Now: Large width · Medium height")
            // 1160 dp'lik kartta pencerenin kenarının içinde örneğe 1104 dp kalır: 1104 / 1280.
            onNodeWithTag("$SELECTOR.Segment_wide").performClick()
            onNodeWithTag(NOW).assertTextEquals("Now: Large width · Medium height · 86%\u00A0scale")
        }

    /**
     * Kartı [width] dp genişliğinde bir pencerede, iki yanında [MARGIN] boşlukla kurar. [density], bir dp'nin kaç
     * piksel olduğudur: pencere o kadar pikselle büyür ve dp olarak aynı kalır.
     */
    private fun card(
        example: ExampleContent,
        width: Int = CARD_WIDTH,
        settings: DemoSettings = DemoSettings(),
        density: Float = 1f,
        test: ComposeUiTest.() -> Unit
    ) = runSizedComposeUiTest(
        width = (width * density).roundToInt(),
        height = (HEIGHT * density).roundToInt()
    ) {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density)) {
                AppTheme(settings = settings) {
                    Box(modifier = Modifier.padding(MARGIN.dp)) { ExampleCard(example = example) }
                }
            }
        }
        test()
    }

    /**
     * Pencereye bakan örneğin kartını 360 dp genişliğinde bir pencerede, sayfanın onu çizdiği gibi kurar: iki yanında
     * temanın dar bir pencere için verdiği sayfa kenar boşluğu, dp'si [density] piksel olan bir ekran ve [fontScale]
     * kat büyütülmüş yazı.
     */
    private fun onAPhone(
        settings: DemoSettings = DemoSettings(),
        density: Float = 1f,
        fontScale: Float = 1f,
        test: ComposeUiTest.() -> Unit
    ) = runSizedComposeUiTest(
        width = (PHONE_WIDTH * density).roundToInt(),
        height = (HEIGHT * density).roundToInt()
    ) {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = density, fontScale = fontScale)) {
                // Tema pencereyi testin yüzeyinden okur ve yüzey pikselle büyür: telefonun penceresi temaya verilir.
                AppTheme(settings = settings) {
                    PantrixTheme(window = PantrixWindow(DpSize(PHONE_WIDTH.dp, HEIGHT.dp))) {
                        Box(modifier = Modifier.padding(horizontal = PantrixTheme.layout.margin)) {
                            ExampleCard(example = Windowed)
                        }
                    }
                }
            }
        }
        test()
    }

    /** Pencereye bakan örneğin gördüğü pencere, yazdığı gibi. */
    private fun ComposeUiTest.seen(): String = onNodeWithTag("Text_seen").fetchSemanticsNode().said()

    private fun ComposeUiTest.exists(tag: String): Boolean =
        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, tag)).fetchSemanticsNodes().isNotEmpty()

    /** Seçicinin düğmelerinin genişlikleri, [WINDOWS] sırasıyla ve piksel olarak. */
    private fun ComposeUiTest.segmentWidths(): List<Int> =
        WINDOWS.map { onNodeWithTag("$SELECTOR.Segment_$it").fetchSemanticsNode().size.width }

    /** Seçicinin, etiketi kendisine sığmayan düğmeleri. */
    private fun ComposeUiTest.cutSegments(): List<String> = WINDOWS.filter { window ->
        val segment = onNodeWithTag("$SELECTOR.Segment_$window", useUnmergedTree = true).fetchSemanticsNode()
        val layouts = segment.textLayouts()
        assertTrue(layouts.isNotEmpty(), "the button of $window has a label")
        layouts.any { it.isCut() }
    }

    /** Seçicinin, bir kısmı görünmeyen düğmeleri: yana kayan bir seçicide çerçevenin dışında kalanlar. */
    private fun ComposeUiTest.hiddenSegments(): List<String> = WINDOWS.filter { window ->
        val segment = onNodeWithTag("$SELECTOR.Segment_$window").fetchSemanticsNode()
        segment.boundsInRoot.width < segment.size.width
    }

    /** Bu düğümün yazdığı. */
    private fun SemanticsNode.said(): String = config[SemanticsProperties.Text].single().text

    /** Bu düğümü çevreleyen, yana kayan yerin kayabileceği kadarı, piksel olarak: içeriği sığan bir yerde sıfır. */
    private fun SemanticsNode.roomToScroll(): Float = generateSequence(parent) { it.parent }
        .firstNotNullOf { it.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange) }
        .maxValue()

    /** Bu düğümün ve altındakilerin yazıları, ekrana dizildikleri hâlleriyle. */
    private fun SemanticsNode.textLayouts(): List<TextLayoutResult> {
        val own = mutableListOf<TextLayoutResult>()
        config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(own)
        return own + children.flatMap { it.textLayouts() }
    }

    /**
     * Yazı yerine sığmadı mı: bir satırı üç noktayla bitti, ya da sözcüklerinin istediğinden dar bir yere dizildi.
     * `hasVisualOverflow`'a bakılmaz: buradan okunan dizilim yazıya verilen yerin tamamında yeniden kurulur ve
     * kendisine verilenden dar duran her yazı, kesilmediği hâlde, taşmış görünür.
     */
    private fun TextLayoutResult.isCut(): Boolean =
        (0 until lineCount).any { isLineEllipsized(it) } || size.width < ceil(multiParagraph.maxIntrinsicWidth)

    private companion object {
        const val CARD_WIDTH = 1200
        const val HEIGHT = 700
        const val MARGIN = 20

        /** Bir telefonun penceresi, ve temanın o pencerede sayfanın iki yanında bıraktığı boşluk. */
        const val PHONE_WIDTH = 360
        const val PAGE_MARGIN = 16

        /** O telefonun sayfasındaki bir kartın genişliği, ve genişlikleri taranan kartların en darı ile adımı. */
        const val PHONE_CARD = PHONE_WIDTH - PAGE_MARGIN * 2
        const val NARROWEST_CARD = 200
        const val WIDTH_STEP = 7

        /** Kartın örneğin çevresinde bıraktığı boşluk: temanın `lg` boşluğu. */
        const val INSET = 16
        const val LINE = "Text_log_probe"
        const val COPY = "CodeBlock_copy_probe.Button_copy"
        const val OWN = "Text_own_probe"
        const val SELECTOR = "SegmentButton_win_probe"
        const val NOW = "AutoText_now_probe"
        const val SCROLL_BAR = "ScrollBar_win_probe"

        /** Seçicinin kendi çubuğu: düğmeleri satırına sığmadığında. */
        const val SELECTOR_BAR = "ScrollBar_sel_probe"

        /** Bir dp'nin kaç piksel olduğu: Android ekranlarının yoğunlukları, ldpi'den xxxhdpi'ye ve aradakiler. */
        val DENSITIES = listOf(0.75f, 1f, 1.33125f, 1.5f, 1.75f, 2f, 2.625f, 2.75f, 3f, 3.5f, 4f)

        /** Ölçeklenen bir yerin kesirli sayıyla hesaplanırken kayabileceği kadar: bir pikselin yüzde biri. */
        const val ROUNDING = 0.01f

        /** Seçicinin düğmeleri, sırasıyla; ve içlerinden sabit birer boyut olanlar, dardan genişe. */
        val WINDOWS = listOf("real", "narrow", "medium", "short", "wide")
        val FIXED = WINDOWS - "real"

        /** Sabit bir pencerenin kenarı ile örnek arasındaki boşluk: temanın `md` boşluğu. */
        const val EDGE = 12

        val Reporting = probe(events = true) {
            val report = LocalExampleEvents.current
            PantrixButton(text = "Kaydet", onClick = { report("Kaydet'e basıldı") }, tagKey = "save")
            PantrixButton(text = "Sil", onClick = { report("Sil'e basıldı") }, tagKey = "delete")
        }

        val Plain = probe { Box(modifier = Modifier.fillMaxWidth().height(20.dp).testTag("plain")) }

        /** Kodu bu uygulamanın iki adını çağıran bir örnek: katalog onları kodundan okur, burada elle verilir. */
        val Borrowing = probe(
            appNames = listOf(
                AppName(
                    "LocalExampleEvents",
                    Bilingual(tr = "Örneğin olanı bildirdiği yer.", en = "Where the example tells what happened.")
                ),
                AppName("ownColors")
            )
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(20.dp))
        }

        /** Gördüğü pencereyi yazan, bir de sayan bir örnek. */
        val Windowed = probe(windowed = true) {
            val window = PantrixTheme.window
            var count by remember { mutableIntStateOf(0) }
            Box(modifier = Modifier.fillMaxWidth().height(20.dp).testTag("stage"))
            PantrixText(
                text = "${window.size.width.value.toInt()} × ${window.size.height.value.toInt()} · " +
                    window.widthClass.name,
                tagKey = "seen"
            )
            PantrixButton(text = "Say", onClick = { count++ }, tagKey = "count")
            PantrixText(text = count.toString(), tagKey = "counted")
        }

        /**
         * Katlanmaya da bakan bir örnek: gördüğü pencereyi ve yan yana iki paneli ayıran dikey kat yerinin kendi
         * kutusundaki yerini yazar.
         */
        val Folding = probe(windowed = true, folds = true) {
            val window = PantrixTheme.window
            val folds = rememberFoldsInNode()
            val density = LocalDensity.current
            PantrixText(
                text = "${window.size.width.value.toInt()} × ${window.size.height.value.toInt()} · " +
                    window.widthClass.name,
                tagKey = "seen"
            )
            Box(modifier = Modifier.fillMaxWidth().height(20.dp).then(folds.modifier))
            val fold = folds.separatingFold?.takeIf { it.orientation == FoldOrientation.Vertical }
            val at = fold?.let { with(density) { it.bounds.left.toDp().value } }
            PantrixText(text = if (at == null) "kat yeri yok" else "kat yeri $at dp", tagKey = "fold")
        }

        /** İki dilde başka şey çizen ve başka şey bildiren bir örnek: Türkçesi ve İngilizce ikizi. */
        val TwoLanguages = ExampleContent(
            key = "Probe",
            title = Bilingual(tr = "Deneme", en = "Probe"),
            description = Bilingual(tr = "Kartın kendisini sınayan bir örnek.", en = "An example that tests the card."),
            code = Bilingual(tr = "Bas()", en = "Press()"),
            events = true,
            content = {
                val report = LocalExampleEvents.current
                PantrixButton(text = "Bas", onClick = { report("Basıldı") }, tagKey = "press")
            },
            english = {
                val report = LocalExampleEvents.current
                PantrixButton(text = "Press", onClick = { report("Pressed") }, tagKey = "press")
            }
        )

        fun probe(
            events: Boolean = false,
            windowed: Boolean = false,
            folds: Boolean = false,
            appNames: List<AppName> = emptyList(),
            content: @Composable () -> Unit
        ) = ExampleContent(
            key = "Probe",
            title = Bilingual(tr = "Deneme", en = "Probe"),
            description = Bilingual(tr = "Kartın kendisini sınayan bir örnek.", en = "An example that tests the card."),
            code = Bilingual(tr = "Probe()", en = "Probe()"),
            events = events,
            windowed = windowed,
            folds = folds,
            appNames = appNames,
            content = content
        )
    }
}
