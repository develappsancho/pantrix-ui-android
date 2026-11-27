package com.pantrixui.android.demo.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/**
 * Bir bileşen sayfasının içeriği. `generateDemoCatalog` görevi her sayfa için kaynaklardan yazar: özet ve özellikler
 * [DemoPage] taşıyan bildirimin açıklamasından, örnekler [DemoExample] taşıyan composable'lardan, API kütüphanenin
 * kendi kaynağından gelir. Hepsi iki dildedir ([Bilingual]).
 *
 * Metinlerde iki işaret vardır ve uygulama ikisini de çizer: ters tırnak arasındaki ad koddur, `- ` ile başlayan
 * blok bir liste maddesidir. Bloklar boş bir satırla ayrılır.
 *
 * @property summary bileşenin ne olduğu: sayfanın başındaki paragraflar.
 * @property features bileşenin özellikleri, madde madde.
 * @property examples sayfanın örnekleri, kaynakta yazıldıkları sırayla.
 * @property api sayfanın belgelediği, kütüphanenin herkese açık bildirimleri.
 */
@Immutable
class PageContent(
    val summary: Bilingual,
    val features: List<Bilingual>,
    val examples: List<ExampleContent>,
    val api: List<ApiContent>
)

/**
 * Bir örneğin kodunun çağırdığı, kütüphanenin değil bu uygulamanın olan bir ad.
 *
 * @property name kodda yazıldığı gibi adı.
 * @property description uygulamanın onun için söylediği: bildirildiği yerdeki açıklamasının ilk paragrafı, iki dilde.
 *   Açıklaması yoksa boştur.
 */
@Immutable
class AppName(
    val name: String,
    val description: Bilingual = Bilingual.None
)

/**
 * Bir örnek: çizilen composable ve onun kendi kodu, iki dilde.
 *
 * Örnekler bir kez, Türkçe yazılır ve içlerindeki metinler düz birer string'dir, bir uygulamada olacağı gibi. Derleme
 * her örnek dosyasının İngilizce bir ikizini de yazar: aynı kod, metinleri İngilizce. Kart o anki dilin ikizini çizer
 * ve onun kodunu gösterir; gösterilen kod iki dilde de çizilen koddur.
 *
 * @property key örneğin composable'ının adı: dilden bağımsızdır, örneğin test etiketi ondan kurulur.
 * @property title örneğin başlığı.
 * @property description başlığın altındaki açıklama.
 * @property code "Kod" sekmesinde gösterilen kod: composable'ın gövdesi ve varsa kullandığı bildirimler.
 * @property events örnek olan biteni kartına bildiriyor mu (`LocalExampleEvents`): öyleyse kartı "Son olay" satırını
 *   çizer. Kodundan okunur, ayrıca söylenmez.
 * @property windowed örnek pencereye mi bakıyor: öyleyse kartı bir pencere seçicisi taşır.
 * @property folds örnek katlanmaya da mı bakıyor: öyleyse seçicisinde katlanan iki pencere de durur.
 * @property appNames kodun çağırdığı, kütüphanenin değil bu uygulamanın olan adlar (`LocalExampleEvents`, `ownColors`):
 *   kodu kopyalayanın elinde yokturlar ve kart bunu kodun altında, her birinin ne olduğuyla birlikte söyler. Kodundan
 *   okunur, ayrıca söylenmez.
 * @property content örneğin kendisi, yazıldığı gibi: Türkçe.
 * @property english örneğin İngilizce ikizi; verilmezse [content]'in kendisi.
 */
@Immutable
class ExampleContent(
    val key: String,
    val title: Bilingual,
    val description: Bilingual,
    val code: Bilingual,
    val events: Boolean = false,
    val windowed: Boolean = false,
    val folds: Boolean = false,
    val appNames: List<AppName> = emptyList(),
    val content: @Composable () -> Unit,
    val english: @Composable () -> Unit = content
) {
    /** Örneğin [language] dilindeki hâli. */
    fun contentIn(language: DemoLanguage): @Composable () -> Unit =
        if (language == DemoLanguage.English) english else content
}

/**
 * Kütüphanenin bir bildirimi: bir composable, bir sınıf ya da bir enum.
 *
 * @property name bildirimin adı. Aynı adı taşıyan birden çok fonksiyonun (overload) her biri ayrı bir kayıttır.
 * @property kind ne olduğu: `fun`, `class`, `enum`, `object`, `interface`, `val`.
 * @property description kütüphanedeki açıklaması.
 * @property signature kaynakta yazıldığı gibi imzası; çağıranın göremediği bir sabitin yerinde değeri durur.
 * @property parameters bir fonksiyonun parametreleri, bir enum'un değerleri, ya da bir sınıfın, nesnenin ve arayüzün
 *   herkese açık özellikleri ve fonksiyonları.
 * @property returns bir fonksiyonun ne döndürdüğü: kütüphanedeki açıklamasının `@return` satırı. Bunu söylemeyen bir
 *   fonksiyonda ve fonksiyon olmayan bir bildirimde boştur.
 */
@Immutable
class ApiContent(
    val name: String,
    val kind: String,
    val description: Bilingual,
    val signature: String,
    val parameters: List<ApiParameter>,
    val returns: Bilingual = Bilingual.None
)

/**
 * Bir parametre, bir özellik, bir enum değeri ya da bir türün bir fonksiyonu.
 *
 * @property name adı. Bir fonksiyonda, kaynakta yazıldığı gibi imzasının tamamı.
 * @property type türü; bir enum değerinde ve bir fonksiyonda boştur.
 * @property default varsayılan değeri, kaynakta yazıldığı gibi; zorunlu bir parametrede null. Çağıranın göremediği
 *   bir sabitin yerinde değeri durur: `DEFAULT_MAX_COUNT` değil, `99`.
 * @property description kütüphanedeki açıklaması.
 * @property defaultNote varsayılanı çağıranın göremediği bir fonksiyonu çağırıyorsa (`tone.icon()`), kütüphanenin o
 *   fonksiyon için söylediği: okuyanın o adı arayıp bulabileceği başka bir yer yoktur.
 * @property returns bir türün bir fonksiyonunun ne döndürdüğü: kütüphanedeki açıklamasının `@return` satırı. Bunu
 *   söylemeyen bir fonksiyonda ve fonksiyon olmayan her satırda boştur.
 */
@Immutable
class ApiParameter(
    val name: String,
    val type: String,
    val default: String?,
    val description: Bilingual,
    val defaultNote: Bilingual = Bilingual.None,
    val returns: Bilingual = Bilingual.None
)
