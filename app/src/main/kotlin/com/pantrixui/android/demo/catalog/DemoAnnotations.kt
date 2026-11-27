package com.pantrixui.android.demo.catalog

import com.pantrixui.android.demo.navigation.DemoComponent

/**
 * Bir bileşenin sayfasını tanıtır. Üstündeki açıklama sayfanın başında yazar: paragrafları bileşenin ne olduğunu
 * anlatan özettir, `- ` ile başlayan satırları "Özellikler" listesinin maddeleridir. Kod adları ters tırnak içinde
 * yazılır ve uygulamada kod olarak çizilir.
 *
 * Çalışırken okunmaz. Derleme sırasında `generateDemoCatalog` görevi kaynağı okur ve sayfanın içeriğini yazar
 * ([PageContent]); bu yüzden bir `object`'in üstünde durur, o da başka bir işe yaramaz.
 *
 * @property component sayfanın bileşeni.
 * @property api sayfanın "API" sekmesinde gösterilecek, kütüphanenin herkese açık bildirimlerinin adları:
 *   composable'lar, stil ve renk sınıfları, enum'lar. İmzaları ve açıklamaları kütüphanenin kendi kaynağından okunur;
 *   kütüphanede olmayan bir ad derlemeyi durdurur.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class DemoPage(
    val component: DemoComponent,
    val api: Array<String> = []
)

/**
 * Bir sayfanın örneklerinden biri: parametresiz, `private` olmayan bir composable. Üstündeki açıklama uygulamada
 * örneğin başlığının altında yazar; gövdesi "Kod" sekmesinde gösterilen koddur. Örnekler sayfada dosyada yazıldıkları
 * sırayla durur.
 *
 * @property component örneğin sayfası.
 * @property title örneğin başlığı.
 * @property uses aynı dosyadaki, kodun altında ötekilerden önce ve sayıldıkları sırayla gösterilecek bildirimlerin
 *   adları: bir yardımcı composable, bir veri listesi. Gövdede adı geçen ama kendisi görünmeyen bir şey okuyana bir
 *   şey anlatmaz; dosyaya özel (`private`) bir bildirim bu yüzden, kod onu andıkça, burada sayılmasa da gösterilir.
 *   Burada sayılması gereken, `private` olmayan bir yardımcı ya da sırası önemli olandır.
 * @property windowed örnek pencereye mi bakıyor: `PantrixTheme.window`, `responsive(...)`, `byWidth`. Öyleyse kartı
 *   bir pencere seçicisi taşır (Gerçek, Dar, Orta, Kısa, Geniş) ve örneği seçilen pencerenin genişliğinde, o pencereyi
 *   vererek çizer: telefonda geniş pencerenin, tablette dar pencerenin hâli pencereye dokunmadan görülür. Örnek kendi
 *   seçicisini kurmaz.
 * @property folds pencereye bakan örnek katlanmaya da mı bakıyor: duruşa, bir kat yerine. Öyleyse seçicisinde "Kitap"
 *   ile "Masa" da durur: yarı açık bir katlanabilirin iç ekranı, kat yeri birinde dikey, ötekinde yatay. Yedi düğme
 *   bir telefonda yana kayar; ötekilerin beşi kaymaz, bu yüzden yalnızca katlanmaya bakan kartlarda durur.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
annotation class DemoExample(
    val component: DemoComponent,
    val title: String,
    val uses: Array<String> = [],
    val windowed: Boolean = false,
    val folds: Boolean = false
)
