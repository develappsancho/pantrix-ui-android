package com.pantrixui.android.demo

import com.pantrixui.android.demo.catalog.ApiContent
import com.pantrixui.android.demo.catalog.generatedUntranslated
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.CardPart
import com.pantrixui.android.foundation.testing.MAX_TAG_KEY_LENGTH
import com.pantrixui.android.foundation.testing.derivedTagKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Derleme sırasında kaynaklardan yazılan katalog: bir sayfanın özeti ve özellikleri `@DemoPage`'in açıklamasından,
 * örneklerinin metni ve kodu `@DemoExample` taşıyan composable'lardan, API'si kütüphanenin kendi kaynağından gelir.
 *
 * Burada üreticinin kendisi sınanmaz, yazdığı sınanır: üç sayfada, kaynakta ne yazıyorsa uygulamanın onu
 * gösterdiği. Bir kütüphane parametresinin adı ya da açıklaması değişirse bu testler de onunla değişir; olması
 * gereken de budur.
 */
class DemoCatalogTest {
    private val badge = DemoComponent.Badge.page
    private val button = DemoComponent.Button.page
    private val carousel = DemoComponent.Carousel.page

    /** Rozet sayfasının özeti ve özellikleri, yazıldıkları dilde: Türkçe. */
    private val summary = badge.summary.tr
    private val features = badge.features.map { it.tr }

    @Test
    fun a_page_s_summary_is_the_paragraphs_above_it_and_its_features_the_list() {
        assertTrue(summary.startsWith("Bir şeyin üstünde duran küçük bir işaret"), summary)
        assertTrue(features.size >= 5, "the features of the badge: ${features.size}")
        // Bir madde ile başlayan satır özete girmez, özelliğe girer; açıklamanın işaretleri metinde kalmaz.
        assertTrue(features.none { it.startsWith("- ") || it.contains(" * ") })
        assertTrue(summary.none { it == '*' }, summary)
        assertTrue(features.first().startsWith("**Sayı ya da nokta.**"), features.first())
    }

    /** Bir madde alt satırda sürer: iki satıra yazılan bir özellik tek bir maddedir. */
    @Test
    fun a_feature_written_over_two_lines_is_one_feature() {
        val overlap = features.single { it.startsWith("**Bir şeyin köşesinde.**") }
        assertTrue(overlap.endsWith("(`BadgeOverlap.Circular`)."), overlap)
    }

    @Test
    fun the_examples_stand_in_the_order_they_are_written_with_their_titles() {
        assertEquals("BadgeDotAndCount", badge.examples.first().key)
        assertEquals("Nokta ve sayı", badge.examples.first().title.tr)
        assertEquals(
            listOf("BadgeDotAndCount", "BadgeMaxCount", "BadgeCompact", "BadgeTones", "BadgeOnAnIcon"),
            badge.examples.take(5).map { it.key }
        )
    }

    @Test
    fun an_example_says_what_is_written_above_it_as_paragraphs() {
        val onAnIcon = badge.examples.single { it.key == "BadgeOnAnIcon" }
        val paragraphs = onAnIcon.description.tr.split("\n\n")
        assertEquals(2, paragraphs.size, onAnIcon.description.tr)
        assertTrue(paragraphs[0].startsWith("`PantrixBadgedBox` rozeti içeriğinin köşesine oturtur"), paragraphs[0])
        // Bir paragrafın satırları tek satıra iner.
        assertTrue(paragraphs.none { '\n' in it })
    }

    /** Gösterilen kod, çizilen composable'ın gövdesidir: satır satır aynı, girintisi alınmış. */
    @Test
    fun an_example_s_code_is_the_body_of_its_composable_moved_to_the_first_column() {
        val dots = badge.examples.single { it.key == "BadgeDotAndCount" }.code.tr
        val lines = dots.lines()
        assertEquals("Row(", lines.first())
        assertEquals("}", lines.last())
        assertTrue("    PantrixBadge(count = 3)" in lines, dots)
        // İmza ve bildirimler kodda yoktur.
        assertTrue("internal fun" !in dots && "@DemoExample" !in dots, dots)
    }

    /**
     * Gövdede adı geçen ama kendisi görünmeyen bir yardımcı bir şey anlatmaz: dosyasına özel bir yardımcı, adını anan
     * örneğin kodunun altına eklenir, örnek onu `uses`'ta saysın saymasın.
     */
    @Test
    fun what_an_example_uses_stands_under_its_code() {
        val featured = carousel.examples.single { it.key == "CarouselFeatured" }.code.tr
        val helper = featured.indexOf("private fun CarouselSlide(")
        assertTrue(helper > featured.indexOf("PantrixCarousel("), featured)
        // `uses`'ta saymayan ama adını anan bir örneğin kodunda da yardımcı vardır, bir kez.
        val offers = carousel.examples.single { it.key == "CarouselOffers" }.code.tr
        assertEquals(1, Regex.fromLiteral("private fun CarouselSlide(").findAll(offers).count(), offers)
    }

    @Test
    fun the_api_of_a_composable_is_its_signature_and_what_the_library_says_of_each_parameter() {
        val composable = badge.api.first { it.name == "PantrixBadge" }
        assertEquals("fun", composable.kind)
        val opening = "@Composable\nfun PantrixBadge(\n    modifier: Modifier = Modifier,"
        assertTrue(composable.signature.startsWith(opening), composable.signature)
        assertTrue(composable.signature.endsWith(")"), composable.signature)
        val count = composable.parameter("count")
        assertEquals("Int?", count.type)
        assertEquals("null", count.default)
        assertEquals("the number to show, or null for a dot.", count.description.en)
        // Açıklamadaki bağlantılar kod olarak yazılır: uygulamada gidilecek bir yerleri yoktur.
        assertTrue("`PantrixBadgedBox`" in composable.description.en, composable.description.en)
        assertTrue('[' !in composable.description.en, composable.description.en)
    }

    @Test
    fun a_parameter_with_no_default_is_one_the_caller_gives() {
        val box = badge.api.first { it.name == "PantrixBadgedBox" }
        assertEquals(null, box.parameter("badge").default)
        assertEquals("@Composable () -> Unit", box.parameter("content").type)
        assertEquals("Alignment.TopEnd", box.parameter("alignment").default)
    }

    @Test
    fun a_function_with_two_forms_is_listed_once_for_each() {
        val forms = button.api.filter { it.name == "PantrixButton" }
        assertEquals(2, forms.size)
        assertEquals("text", forms[0].parameters.first().name)
        assertEquals("onClick", forms[1].parameters.first().name)
        // Çok satırlı bir varsayılan değer tek parça okunur ve virgülünden bölünmez.
        val shape = forms[0].parameter("shape")
        assertEquals("Shape", shape.type)
        assertEquals("PantrixTheme.style(key = ButtonStyle, override = style).shape.toShape()", shape.default)
    }

    @Test
    fun an_enum_lists_its_values_with_what_the_library_says_of_each() {
        val variants = button.api.single { it.name == "ButtonVariant" }
        assertEquals("enum", variants.kind)
        assertEquals(
            listOf("Solid", "Outline", "Soft", "Subtle", "Text", "Destructive"),
            variants.parameters.map { it.name }
        )
        assertEquals("The one primary action on a screen. The default.", variants.parameter("Solid").description.en)
        assertTrue(variants.parameters.all { it.type.isEmpty() && it.default == null })
        // Tek satıra yazılmış bir enum da okunur.
        assertEquals(5, button.api.single { it.name == "ButtonSize" }.parameters.size)
    }

    @Test
    fun a_class_lists_its_properties_and_an_extension_is_found_by_what_it_is_declared_on() {
        val colors = button.api.single { it.name == "ButtonColors" }
        assertEquals("class", colors.kind)
        assertEquals(listOf("container", "content", "border"), colors.parameters.map { it.name })
        assertEquals("Color.Unspecified", colors.parameter("border").default)
        assertTrue(colors.parameter("container").description.en.startsWith("The fill"))
        // Adı tek başına `colors` olan onlarca uzantıdan yalnızca düğmenin varyantınınki.
        val ofAVariant = button.api.single { it.name == "ButtonVariant.colors" }
        assertTrue("fun ButtonVariant.colors(): ButtonColors" in ofAVariant.signature, ofAVariant.signature)
        assertNotNull(button.api.singleOrNull { it.name == "PantrixColor.buttonColors" })
    }

    /**
     * Kütüphanenin açıklamaları kaynakta İngilizcedir; Türkçeleri uygulamanın yanında, paragraf paragraf tutulur
     * (`src/commonMain/translations/tr`) ve API sekmesi onları gösterir. Kod iki dilde de aynıdır.
     */
    @Test
    fun what_the_library_says_is_there_in_turkish_beside_the_english() {
        val composable = badge.api.first { it.name == "PantrixBadge" }
        val count = composable.parameter("count").description
        assertEquals("the number to show, or null for a dot.", count.en)
        assertTrue(count.tr.isNotBlank() && count.tr != count.en, count.tr)
        assertTrue("null" in count.tr, count.tr)
        assertTrue("`PantrixBadgedBox`" in composable.description.tr, composable.description.tr)
        assertEquals(composable.description.en.split("\n\n").size, composable.description.tr.split("\n\n").size)
    }

    /**
     * Bir fonksiyonun ne döndürdüğü kütüphanede açıklamasının `@return` satırında yazar. Katalog onu parametrelerin
     * yanında ayrı taşır, iki dilde; bunu söylemeyen bir fonksiyonda ve fonksiyon olmayan bir bildirimde boştur.
     */
    @Test
    fun what_a_function_returns_is_there_in_both_languages_beside_its_parameters() {
        val paths = DemoComponent.JsonView.page.api.single { it.name == "jsonViewPaths" }
        assertEquals("the paths, in the order the text writes them.", paths.returns.en)
        assertTrue(paths.returns.tr.isNotBlank() && paths.returns.tr != paths.returns.en, paths.returns.tr)
        // Parametrelerden biri değildir, açıklamanın bir paragrafı da değildir.
        assertEquals(listOf("json", "depth"), paths.parameters.map { it.name })
        assertTrue(paths.returns.en !in paths.description.en, paths.description.en)
        assertEquals("", badge.api.first { it.name == "PantrixBadge" }.returns.en)
        assertEquals("", button.api.single { it.name == "ButtonColors" }.returns.tr)
    }

    /**
     * Uygulamanın kaynaklardan gösterdiği her şey iki dilde de vardır: kütüphanenin İngilizce belgelerinin Türkçesi
     * (`translations/tr`), sayfaların ve örneklerin Türkçe metinlerinin İngilizcesi (`translations/en`). Kaynakta bir
     * paragraf ya da bir örnekteki bir metin değişince çevirisi kalmaz ve uygulama onu yazıldığı dilde gösterir. Bu
     * test o zaman düşer ve hangi dosyaya ne yazılacağını söyler: görev, her çeviri dosyasını olması gerektiği gibi
     * `app/shared/build/reports/demoCatalog/translations` altına yazar; çevirisi eksik girişin altı boştur.
     */
    @Test
    fun everything_the_pages_show_is_there_in_both_languages() {
        assertEquals(emptyList(), generatedUntranslated, "what has no translation, by the file it belongs in")
    }

    /**
     * Bir örneğin kodu, kütüphanenin değil bu uygulamanın olan bir adı çağırabilir: `LocalExampleEvents`, `ownColors`.
     * Kodu kopyalayanın elinde yokturlar; katalog hangileri olduğunu koddan okur ve kart kodun altında söyler. Adlar
     * burada sayılıdır: listeye yeni bir ad girerse, ya da bir sözcük yanlışlıkla ad sayılırsa, bu test düşer ve ona
     * bir kez bakılır.
     */
    @Test
    fun the_names_of_the_app_itself_that_the_examples_call_are_the_ones_known() {
        val examples = DemoComponent.entries.flatMap { it.page.examples }
        assertEquals(
            setOf(
                "HorizontalScrollFrame",
                "LocalDemoDarkTheme",
                "LocalDemoSettings",
                "LocalExampleEvents",
                "PlusJakartaSans",
                "Poppins",
                "TypographyStyle",
                "defaultTypography",
                "kotlinTokens",
                "JsonHighlighter",
                "ownColors",
                "ExportedFile",
                "said",
                "DemoIcons"
            ),
            examples.flatMap { example -> example.appNames.map { it.name } }.toSet()
        )
        // Olan biteni bildiren her örnek, bildirdiği yeri adıyla çağırır; bildirmeyen çağırmaz.
        examples.forEach { example ->
            assertEquals(example.events, example.appNames.any { it.name == "LocalExampleEvents" }, example.key)
        }
        // Her adın yanında uygulamanın onun için söylediği vardır, iki dilde: açıklamasız bir ad okuyana bir şey
        // anlatmaz.
        val unsaid = examples
            .flatMap { it.appNames }
            .filter { it.description.tr.isBlank() || it.description.en.isBlank() }
        assertEquals(emptyList(), unsaid.map { it.name }.distinct())
    }

    /**
     * Bir kartın parçaları otomasyon anahtarlarını bir ön ek ve örneğin adıyla kurar ([CardPart]), ve kütüphane bir
     * anahtarın ilk 32 harfini etikete taşır: adı uzun bir örnekte adın sonu kesilir. Aynı sayfanın iki örneği
     * kesilince aynı anahtara düşerse iki kart aynı etiketi taşır ve bir test birini ötekinin yerine bulur. Adı
     * kesilen örnek çoktur; aynı anahtara düşen yoktur, ve düşerse örneklerden birinin adı değişir.
     */
    @Test
    fun no_two_examples_of_a_page_come_to_the_same_key_once_a_long_name_is_cut() {
        val same = DemoComponent.entries.flatMap { component ->
            CardPart.entries.flatMap { part ->
                component.page.examples
                    // Tek başına bir parçanın anahtarı, etikete taşındığı hâliyle: küçük harf, ilk 32 harf.
                    .groupBy { example -> derivedTagKey(tagKey = "", part = part.keyOf(example.key)) }
                    .filterValues { examples -> examples.size > 1 }
                    .map { (key, examples) -> "${component.name}: $key is ${examples.map { it.key }}" }
            }
        }
        assertEquals(emptyList(), same, "the examples whose keys a tag cannot tell apart")
        // Kesilen adlar vardır: test, hiçbir ad kesilmediği için değil, kesilenler ayrı kaldığı için geçer.
        val cut = DemoComponent.entries
            .flatMap { it.page.examples }
            .count { example -> CardPart.View.keyOf(example.key).length > MAX_TAG_KEY_LENGTH }
        assertTrue(cut > 0, "no example has a name long enough to be cut")
    }

    /**
     * Sayfalar Türkçe yazılır; özetin, özelliklerin, örnek başlıklarının ve açıklamalarının İngilizcesi uygulamanın
     * yanında tutulur. Kod iki dilde de koddur: ters tırnak arasındakiler aynı kalır.
     */
    @Test
    fun a_page_says_in_english_what_it_says_in_turkish() {
        assertTrue(badge.summary.en.isNotBlank() && badge.summary.en != summary, badge.summary.en)
        assertEquals(summary.split("\n\n").size, badge.summary.en.split("\n\n").size)
        assertEquals(features.size, badge.features.size)
        assertTrue(badge.features.all { it.en != it.tr }, badge.features.map { it.en }.toString())
        val onAnIcon = badge.examples.single { it.key == "BadgeOnAnIcon" }
        assertTrue(onAnIcon.title.en != onAnIcon.title.tr, onAnIcon.title.en)
        assertTrue("`PantrixBadgedBox`" in onAnIcon.description.en, onAnIcon.description.en)
    }

    /**
     * Bir örneğin İngilizcesi ayrı bir composable'dır: derleme, örnek dosyasının metinleri İngilizce bir ikizini
     * yazar. Gösterilen kod da o ikizin kodudur: aynı satırlar, yalnızca içindeki metinler başka.
     */
    @Test
    fun an_example_has_its_code_in_english_with_nothing_but_its_words_changed() {
        val turkish = carousel.examples.single { it.key == "CarouselFeatured" }.code.tr
        val english = carousel.examples.single { it.key == "CarouselFeatured" }.code.en
        assertTrue(english != turkish, english)
        assertEquals(turkish.lines().size, english.lines().size)
        // Metin olmayan her satır aynıdır: çağrılar, parametre adları, anahtarlar.
        assertTrue("PantrixCarousel(" in english && "private fun CarouselSlide(" in english, english)
        val keys = Regex("""tagKey = "[^"]*"""")
        assertEquals(keys.findAll(turkish).map { it.value }.toList(), keys.findAll(english).map { it.value }.toList())
    }

    /** Çağıranın göremediği bir sabit varsayılan olarak adıyla değil değeriyle gösterilir: okuyan adı arayamaz. */
    @Test
    fun a_constant_callers_cannot_see_is_shown_as_its_value() {
        val composable = badge.api.first { it.name == "PantrixBadge" }
        assertEquals("99", composable.parameter("maxCount").default)
        assertTrue("maxCount: Int = 99," in composable.signature, composable.signature)
        val everything = DemoComponent.entries.flatMap { it.page.api }
        val named = Regex("""= [A-Z][A-Z0-9]*_[A-Z0-9_]+\b""")
        val hidden = everything.filter { api -> named.containsMatchIn(api.signature) }
        assertEquals(emptyList(), hidden.map { it.name }, "the signatures that give a constant's name for a default")
    }

    /**
     * Varsayılanı çağıranın göremediği bir fonksiyonu çağıran parametre, kütüphanenin o fonksiyon için söylediğini
     * de taşır: `tone.icon()` tek başına hangi ikonun geldiğini söylemez.
     */
    @Test
    fun a_default_that_calls_what_callers_cannot_see_carries_what_the_library_says_of_it() {
        val icon = DemoComponent.Alert.page.api.first { it.name == "PantrixAlert" }.parameter("icon")
        assertEquals("tone.icon()", icon.default)
        assertTrue(icon.defaultNote.en.startsWith("`icon`: The tone's own icon"), icon.defaultNote.en)
        assertTrue(icon.defaultNote.tr.startsWith("`icon`: ") && icon.defaultNote.tr != icon.defaultNote.en)
        // Herkesin çağırabildiği bir fonksiyonu çağıran varsayılanın notu yoktur: o fonksiyonun kendi sayfası var.
        val shape = button.api.first { it.name == "PantrixButton" }.parameter("shape")
        assertEquals("", shape.defaultNote.en)
        assertEquals("", badge.api.first { it.name == "PantrixBadge" }.parameter("count").defaultNote.en)
    }

    private fun ApiContent.parameter(name: String) = parameters.single { it.name == name }
}
