# 🤖 Jetpack Compose Kütüphanesi: Kurgu

Bu belge, Pantrix UI'ın yalnızca Android için, Google'ın Compose kütüphaneleri (`androidx.compose.*`) üzerinde yazılacak yerel sürümünün kurgusudur: ne için olduğu, sahibinin kararları, bugünkü kütüphanede ölçülenler, projenin düzeni ve adımları. Pantrix UI'ın Compose Multiplatform kütüphanesinin yol haritasında (`pantrix-ui-cmp`'nin `docs/ROADMAP.md`'si) 12. bölümdür; bu belge o bölümün 12.1 adımıdır. Aynı belge o kütüphanenin `docs/` klasöründe de durur; ikisi birlikte değiştirilir.

## 1. Ne İçin

*   Kotlin Multiplatform kullanmayan, yalnızca Android olan bir proje Pantrix'i Google'ın Compose kütüphaneleriyle kullanabilsin. Bileşenler aynı adlarla, aynı parametrelerle, aynı token'lar, preset'ler ve otomasyon etiketleriyle gelsin.
*   Bir geliştirici kütüphaneyi projesinin türüne göre seçer: Compose Multiplatform projesi bugünkü kütüphaneyi (`com.pantrixui:…`), yerel bir Android projesi bunu (`com.pantrixui.android:…`), yerel bir iOS projesi Compose Multiplatform kütüphanesinin `docs/ROADMAP.md`'sinin 13. bölümündekini alır.
*   Bugünkü kütüphaneyi yerli bir Android uygulaması da ekleyebilir. Bu kütüphanenin ona göre getirdikleri: daha düşük bir minSdk (24, bugünkü 30), bağımlılık ağacında JetBrains'in paketleri olmaması ve Android'in `R` kaynakları.

## 2. Sahibinin Kararları

2026-10-27:

*   Ayrı bir kod tabanıdır, bu deponun dışında, kendi projesinde yazılır.
*   Google'ın Compose kütüphaneleri üzerine kurulur. Material yok; JetBrains'in Compose paketleri yok.
*   Web sitesinde "Later" olarak görünür; sürümü kurguyla belli olur.

2026-11-05, kurgunun on bir sorusuna:

| # | Soru | Karar |
| :--- | :--- | :--- |
| 1 | Kod nasıl kurulur | **Elle, sıfırdan yazılır.** Bugünkü kütüphaneden araçla taşınmaz. |
| 2 | API'nin ayrılmaması | **Her derlemede bir eşitlik denetimi:** ABI dökümü ve ekran görüntüleri bugünkü kütüphaneninkilerle karşılaştırılır (6. bölüm). |
| 3 | Paketler ve koordinatlar | **Ayrı paketler:** `com.pantrixui.android.…`. İki kütüphane aynı uygulamada bir arada durabilir. |
| 4 | En düşük Android sürümü | **API 24.** |
| 5 | Kaynaklar | **Yazı tipleri `res/font`'ta, lisanslar `assets`'te; `PantrixStrings` kodda kalır.** |
| 6 | Modüller | **annotations, foundation, components, testing, Material 3 köprüsü ve detekt kuralları yazılır.** Bugünkü kütüphanenin hiçbir modülü kullanılmaz: `com.pantrixui:annotations` yerine `com.pantrixui.android:annotations`, `com.pantrixui:detekt-rules` yerine `com.pantrixui.android:detekt-rules` (sahibi, 2026-11-05). |
| 7 | Testler | **JVM'de Robolectric ve Google'ın `runComposeUiTest`'i; Roborazzi ile açık ve koyu ekran görüntüleri; aynı Maestro akışları.** |
| 8 | Demo | **Bugünkü demo'nun sayfaları ve örnekleri, kendi Maestro akışlarıyla;** kabuk Android'e özgü. |
| 9 | Sürümler | **Kendi numaraları ve bir eşleme tablosu.** |
| 10 | Yayın | **Yeni bir paket deposu.** |
| 11 | Başlangıç noktası | **Bugünkü kütüphanenin başı, bir commit'e sabitlenir.** |

*   **Bir ilke (sahibi, 2026-11-05):** "android kütüphane projemizde cmp kütüphanemize ait modül kütüphane kullanmıyoruz. android kütüphanemize taşıyoruz." Yeni proje bugünkü kütüphanenin hiçbir modülüne ve yayınına dayanmaz: ne kodu, ne araçları, ne testleri. İhtiyacı olan her şey, detekt kuralları dahil, kendi içinde elle yazılır. Bugünkü kütüphaneden okunan tek şey eşitlik denetiminin karşılaştırdığı dosyalardır, `git show` ile (6. bölüm).

## 3. Bugünkü Kütüphanede Ölçülenler

2026-11-05'te `14642830` üzerinde ölçüldü.

| Ne | Ölçülen |
| :--- | :--- |
| Ortak kod | `ui/foundation` 89 dosya, 12.842 satır; `ui/components` 539 dosya, 112.343 satır; `ui/testing` 699, `ui/material3` 357 satır |
| Ortak testler | `ui/foundation` 64 dosya, 11.990 satır; `ui/components` 369 dosya, 145.174 satır |
| Android'e özgü kod | `ui/foundation` 21 dosya, 730 satır; `ui/components` 5 dosya, 190 satır |
| Bileşenler | 102 (97 dosyada `@PantrixComponent`): elements 20, inputs 8, date 7, container 14, navigation 4, overlay 11, data 12, chart 21 |
| Ortak kodun dayandıkları | Yalnızca `androidx.compose.*`, `androidx.navigationevent`, `kotlin.*`, `kotlinx.coroutines` |
| Compose Multiplatform'a özgü | Yalnızca `PantrixTypeface.kt` (iki yazı tipi, `Res.font`). Örneklerin ve KDoc'un içinde 337 `Res.string`; bunlar yazıdır, kod değil. |
| Platforma göre ayrılan | 26 dosyada 41 `expect` bildirimi; Android tarafları yazılı |
| Android sürüm denetimi | `androidMain`'de bir tane: pano için API 33 (`TIRAMISU`) |
| Google'ın en düşük sürümleri | `androidx.compose.foundation`/`ui` 1.12.1: API 23; `navigationevent` 1.2.0: API 24; `window` 1.5.1: API 23 |
| Google'ın Compose'u | Kararlı 1.12.1, BOM 2026.09.00 (bugünkü kütüphanenin dayandığı sürüm); 1.13.0 rc01'de |
| Bugünkü kütüphaneyi ekleyen yerli uygulamanın aldıkları | `org.jetbrains.compose.*` (Android'de Google'ınkilere yönlenir), `org.jetbrains.compose.components:components-resources`, minSdk 30 |
| Eşitlik denetiminin dayanakları | Android ABI dökümleri (`ui/foundation/api/android/foundation.api` 2.108 satır, `ui/components/api/android/components.api` 5.340 satır); Android ekran görüntüleri (`ui/components/screenshots/androidHostTest`, 240 görüntü) |
| Bileşen gruplarının birbirine dayanışı | elements → inputs → container, navigation ve overlay (üçü birbirine dayanır) → date, data, chart |
| Demo | 121 örnek dosyası, 127 Maestro akışı |
| detekt kuralları | Hiçbiri Pantrix'in paket adlarını sabit yazmıyor; bileşen adlarına ve çağrılara bakıyorlar |

## 4. Proje

| Ne | Değer |
| :--- | :--- |
| Proje | `pantrix-ui-android`, `/Users/developersancho/AndroidStudioProjects/pantrix-ui-android` |
| Depo | `develappsancho/pantrix-ui-android`: ayrı ve bu kütüphaneninki gibi özel |
| Demo uygulaması | `:app`, paketi ve uygulama kimliği `com.pantrixui.android.demo`, adı "Pantrix UI Android" |
| Android | minSdk 24, compileSdk 37.2, targetSdk 36 |
| Araçlar | AGP 9.5.3, Kotlin 2.5.0, Gradle 9.9.4, Compose BOM 2026.12.00 (Compose 1.13.1); sürümler bugünkü kütüphaneninkileri izler: 1.0.0 aynı AGP, Kotlin ve Gradle'da, Compose Multiplatform 1.13.0 ile Google'ın Compose 1.13.0'ındadır |
| Yapı | `build-logic`'te Kotlin sınıfı olarak eklentiler (`Plugin<Project>`), önceden derlenen `.gradle.kts` eklentisi yok; sürümler `gradle/libs.versions.toml`'da |

Modüller ve koordinatlar:

| Modül | Kotlin paketi | Yayın | Bugünkü kütüphanedeki karşılığı |
| :--- | :--- | :--- | :--- |
| `:ui:annotations` | `com.pantrixui.android.annotations` | `com.pantrixui.android:annotations` | `com.pantrixui:annotations` |
| `:ui:foundation` | `com.pantrixui.android.foundation` | `com.pantrixui.android:foundation` | `com.pantrixui:foundation` |
| `:ui:components` | `com.pantrixui.android.components` | `com.pantrixui.android:components` | `com.pantrixui:components` |
| `:ui:testing` | `com.pantrixui.android.testing` | `com.pantrixui.android:testing` | `com.pantrixui:testing` |
| `:ui:material3` | `com.pantrixui.android.material3` | `com.pantrixui.android:material3` | `com.pantrixui:material3` |
| `:tooling:detekt-rules` | `com.pantrixui.android.detekt` | `com.pantrixui.android:detekt-rules` | `com.pantrixui:detekt-rules` |

*   Alt paketler bugünkünün aynısıdır: `com.pantrixui.components.elements.button` burada `com.pantrixui.android.components.elements.button`'dır. Bir uygulamanın kodu iki kütüphane arasında yalnızca import'larıyla ayrılır.
*   Android'in ad alanları (`namespace`) paketlerin aynısıdır.
*   Yeni projenin hiçbir modülü, testi ya da aracı bugünkü kütüphanenin bir yayınına dayanmaz. `@PantrixComponent`, `@PantrixExample` ve `@PantrixComponentPart` kendi `:ui:annotations`'ındadır: öbür modüller gibi bir Android kütüphanesi, Kotlin Multiplatform değil. detekt kuralları `:tooling:detekt-rules`'tadır: bir JVM modülü, çünkü detekt'in kuralları JVM'de çalışır.
*   Paketler ayrı olduğu için iki kütüphane bir uygulamada bir arada durabilir.
*   Material 3 köprüsü Material'a dayanan tek modüldür; başka hiçbir modül ona dayanmaz.
*   Android Studio'nun "Empty Activity" şablonu Material 3 ve bir `ui/theme` ekler. İskelet bunları kaldırır: demo Material kullanmaz.

## 5. Kodun Yazılışı

*   **Elle, sıfırdan:** bileşenler ve temel bu projede yeniden yazılır. Bugünkü kütüphanenin dosyaları kopyalanmaz, araçla dönüştürülmez.
*   **Ölçü bugünkü kütüphanedir:**
    *   genel API'si: adlar, parametreler ve sıraları, varsayılan değerler, dosyaların adları (ABI dökümündeki `ButtonKt` gibi sınıflar onlardan gelir);
    *   KDoc'u: ne için olduğu, parametreleri;
    *   davranışı: testleri;
    *   görünüşü: ekran görüntüleri;
    *   token'larının ve preset'lerinin değerleri, `PantrixStrings`'in üç dili, `Component_key` etiketleri.
*   **Android'in kendi yolları:** kaynaklar `R`'den gelir; pano, titreşim, dosyalar, sistem ayarları, katlanma (WindowManager) Android'in API'leriyle yazılır. Bugünkü kütüphanede `expect` olan her şey burada doğrudan yazılmış Android işlevidir.
*   **Düşen parçalar** (yalnızca web, iOS ya da masaüstünde anlamlı olanlar):
    *   web yazı tipi kapısı (`areFontsLoaded`, `areFallbacksInstalled`);
    *   tarayıcının yapıştırması ve kendi kısayolları (`pasteFromBrowser`, `pasteAsTheBrowser`, `guardFromBrowser`);
    *   sayfanın dili (`DocumentLanguage`);
    *   iOS'un katlanma köprüsü;
    *   masaüstünün pencereleri (`PlatformModalWindow`);
    *   Android'de hiçbir şey yapmayan web ve masaüstü API'leri (sahibi, 2026-11-05): `PantrixWindowTitle` ve biçimi, `Modifier.keepFromBrowser`, yazı tipi kapısı (`PantrixTypefaceGate`, `areTypefacesLoaded`, `isPantrixTypefaceLoaded`), `PantrixTypeface.fallbacks` ve onunla Pantrix Symbols yazı tipi. İleride çıkacak benzerleri de aynı kurala girer.
    *   metin alanının kutusunu sürükleyerek uzatan tutamaç, `PantrixTextArea`'nın ve `PantrixFilledTextArea`'nın `resizable`'ı (2026-11-25): bugünkü kütüphane onu yalnızca işaretçiyle kullanılan platformlarda çizer, Android'de hiçbir şey yapmaz.
    *   iOS'un katlanan telefonun dış ekranındaki dikey barı (2026-11-26): `NavigationBarOrientation`, `PantrixNavigationBar`'ın `orientation`'ı, `NavigationBarStyle.uprightIndicatorWidth` ve `ScaffoldNavigationPlacement.VerticalBar`. Gezinme çubuğu Android'de yalnızca altta durur.
    *   `BreadcrumbStyle.linkUnderline` (2026-11-26): Android'de her bağlantının altı çizilidir, `PantrixLink` gibi.
    *   sayfaların pencereye verdiği başlık: `PantrixPageScaffold` ve `PantrixShowcaseScaffold` başlıklarını yalnızca TalkBack'e ekranın adı olarak verir (`PantrixWindowTitle` yukarıda düştü).
    *   bugünkü kütüphanenin eski sürümleriyle derlenmiş kod için gizlediği kurucular ve işlevler (`DeprecationLevel.HIDDEN`; 0.4.0'da 30 tane): bu kütüphanenin eski bir sürümü yok.
    *   metin alanlarının `visualTransformation` alan dört aşırı yüklemesi (2026-12-22): bugünkü kütüphane onları 0.3.0'dan beri kullanımdan kalkmış sayıyor ve yerlerine `outputTransformation`'ı koyuyor; burada yayımlanmış bir sürüm olmadığından yalnızca yenisi var.

    Hangilerinin düştüğü, eşitlik denetiminin bilinen farklar listesinde gerekçesiyle yazılıdır.
*   **Platform kavramı yok (sahibi, 2026-11-05):** "compose multiplatform gibi platform bazlı değil sıfırdan android kütüphanesi yazıyoruz." `PlatformType`, `OperatingSystem`, `PlatformPresets`, temanın platform parametresi, `PantrixPlatform`'un `type`'ı ve `isTouch`'ı ve dört platformluk `override(android, ios, desktop, web)` yazılmaz. Her stilin tek bir preset'i olur (`PantrixStyleKey.preset`, bugünkü kütüphanenin Android değerleri) ve `override(style)` tek bir stil alır; kısayollar `Ctrl` ile yazılır (`PantrixShortcut(ctrl = …)`, `written()`). Android'de okunmayan sözcükler de yazılmaz (`dropFilesHere`, `orChooseFiles`, `saveFile`).
*   **Dosya adları Android'in (sahibi, 2026-11-05):** `X.android.kt` yoktur, dosya `X.kt`'dir. Eşitlik denetimi bugünkü kütüphanenin `X_androidKt` sınıflarını `XKt` diye okur ve aynı dosyanın ortak sınıfıyla birleştirir; KDoc başka platformları anlatmaz.
*   **Örnekler Android'in:** `@PantrixExample`'larda ve KDoc'ta `stringResource(Res.string.x)` yerine `stringResource(R.string.x)` (`androidx.compose.ui.res`), import'lar `com.pantrixui.android.…`.
*   **Kurallar:** bu deponun `CONTRIBUTING.md`'si o projenin başlangıç noktasıdır: Material yok, metinler Pantrix'in sarmalayıcılarından, `tagKey` son parametre ve yeni parametre onun hemen önüne, `PantrixStrings` yalnızca sözcük, KDoc tam cümle, ölçüler ve renkler token'lardan. Kendi `CONTRIBUTING.md`'si iskelette yazılır.

## 6. Eşitlik Denetimi

Elle yazılan iki kod tabanı her derlemede karşılaştırılır. Fark, bilinen farklar listesinde değilse derlemeyi durdurur.

*   **İzlenen sürüm:** bugünkü kütüphanenin bir commit'i, tek bir yerde (`gradle/libs.versions.toml`'da `pantrix-cmp`). Kütüphane bu commit'te `/Users/developersancho/AndroidStudioProjects/pantrix-ui-cmp`'den okunur, yalnızca okuyan git'le (`git show <commit>:<yol>`).
*   **ABI:** yeni kütüphanenin her modülünün (annotations da) Android ABI dökümü, izlenen commit'teki `ui/<modül>/api/android/<modül>.api`'yle karşılaştırılır; önce `com/pantrixui/` → `com/pantrixui/android/` eşlemesi yapılır.
    *   Eksik bir sınıf ya da imza, henüz yazılmamış bir parçadır: denetim, her aşamanın iş listesini de verir.
    *   Fazlası ya da farklısı ya bir hatadır ya da `parity/known-differences.txt`'de gerekçesiyle durur. Örnekler: düşen web parçaları, Android'e özgü bir aşırı yükleme.
*   **Ekran görüntüleri:** her sahne, bugünkü kütüphanenin aynı sahnesinin Android görüntüsüyle (`ui/components/screenshots/androidHostTest`, `ui/foundation/screenshots/androidHostTest`), açık ve koyu temada, piksel piksel karşılaştırılır (`checkImageParity`, `check`'in parçası). Fark bir bulgudur: düzeltilir ya da gerekçesiyle listeye girer (`parity/known-image-differences.txt`).
*   **Token'lar:** bir test, yeni kütüphanenin değerlerini bugünkü kütüphanenin tasarım sisteminin `tooling/design-system/project/tokens.json`'uyla karşılaştırır, izlenen commit'te `git show` ile okunan: renkler (iki tema), paletler, tipografi, aralık, köşe, yükselti, gölge, yoğunluk, süre, eğriler. O dosyanın değerleri bugünkü kütüphanenin kendisinden yazılır ve onun `DesignSystemTest`'i bunu denetler. Dosyayı `pantrix.parity.tokens` eklentisinin `cmpDesignTokens` görevi build'e yazar ve birim testlerine adını verir; karşılaştıran `:ui:foundation`'ın `DesignTokensTest`'idir. Durum opaklıkları bileşenlerin kendi sabitleridir, karşılaştırılmaz; dosyada yeni bir aile çıkarsa test durur.
*   **Sözcükler:** `PantrixStrings`'in üç dilinin her alanını yeni projenin kendi `PantrixStringsTest`'i sabitler, bugünkü kütüphanenin aynı adlı testindeki sözlerle. Bugünkü kütüphanede sözcüklerin okunacak bir veri dosyası yok; görünen sözcükleri ekran görüntüleri de karşılaştırır.
*   **İzlenen commit ilerleyince:** eski ve yeni commit'in ABI dökümleri arasındaki fark, yeni kütüphanenin yapılacaklar listesidir. Bugünkü kütüphanedeki değişiklikler yeni kütüphaneye **her aşamanın sonunda** geçirilir: sabitleme o zaman bilerek ilerletilir ve aradaki fark aynı aşamanın teslimine girer (sahibi, 2026-11-05). İlk ilerletme 2. aşamanın başında yapıldı (2026-11-25): `65ec1d8e`'den 0.2.1'e (`7a2606c9`); foundation'ın, testing'in ve 1. aşamanın farkı 2. aşamanın teslimine girer. 3. aşamanın sonunda (2026-11-26) 0.2.1'den sonraki commit'ler (`302a48cb`'ye kadar) kütüphaneye dokunmuyordu (`ui/` altında ve token'larda fark yok): sabitleme 0.2.1'de kaldı. 4. aşamanın sonunda da (2026-11-26) `3a11862c`'ye kadarki commit'ler kütüphaneye dokunmuyordu: sabitleme 0.2.1'de kaldı. 5. aşamanın sonunda da (2026-11-26) `2ca6d9db`'ye kadarki commit'ler kütüphaneye dokunmuyordu: sabitleme 0.2.1'de kaldı. 6. aşamanın sonunda da (2026-11-26) `cfe0eb58`'e kadarki commit'ler kütüphaneye dokunmuyordu: sabitleme 0.2.1'de kaldı. 12.7'den sonra (2026-12-22) sabitleme 0.4.0'a (`59c25b16`) ilerletildi: 0.2.1 ile 0.4.0 arasındaki API, davranış, görünüş, demo ve belge farkı tek bir teslimle geçti. 12.8'in ilk adımında (2026-12-24) 1.0.0'a (`v1.0.0`, `3a3cef7b`) ilerletildi: planı ve listesi [SYNC_1_0_0.md](./SYNC_1_0_0.md). 1.1.0 için (2026-12-29) o kütüphanenin 1.1.0'ından önceki son commit'ine (`4866816d`), 1.1.0 yayımlanınca (2026-12-30) etiketinin commit'ine (`v1.1.0`, `af43e98b`) ilerletildi; aradaki yeni API, düzeltmeler, demo ve belge farkı onunla geçti.

## 7. Kaynaklar

*   **Yazı tipleri:** Plus Jakarta Sans `ui/foundation/src/main/res/font`'ta, `Font(R.font.…)` ile. Android'de yazı tipi beklenmeden yüklenir; web'deki yazı tipi kapısı yoktur. Pantrix Symbols düşen parçalardandır (5. bölüm). API 24–25'te değişken yazı tipinin ağırlıkları yoktur: dosya bir kez Normal ağırlıkla kaydedilir ve kalını Android taklit eder (sahibi, 2026-11-05).
*   **Lisanslar:** OFL metinleri `assets/licenses`'ta.
*   **Sözcükler:** `PantrixStrings` kodda kalır: aynı alanlar, İngilizce, Türkçe ve Arapça paketler, `PantrixStringsTest`. Bir uygulama kendi paketini bugünkü gibi verir.
*   **İkonlar:** `PantrixIcons` kodda çizilmiş vektörlerdir, kaynak değildir; olduğu gibi yazılır.

## 8. Testler

*   **Davranış:** bugünkü kütüphanenin ortak testleri, bu projenin JVM testleri olarak yazılır: Robolectric 4.17 ve Google'ın `runComposeUiTest`'i (`androidx.compose.ui:ui-test`, etkinliği `ui-test-manifest` verir).
*   **Renkler:** `TOLD_APART`'ta, bugünkü gibi.
*   **Ekran görüntüleri:** Roborazzi, açık ve koyu tema; sahneler bugünkü kütüphanenin sahneleriyle aynı adda (6. bölümdeki karşılaştırma için).
*   **Cihaz:** Android emülatöründe (Pixel 7 Pro) dokunarak deneme, her aşamanın sonunda.
*   **Maestro:** bugünkü akışlar aynı etiketlerle koşar. Değişen, uygulama kimliği (`com.pantrixui.android.demo`) ve sayfaları açan bağlantı (`pantrixui-android://page/<anahtar>`). İki demo aynı cihazda dururken bağlantıları çakışmasın diye şema ayrıdır.

## 9. Demo

*   `:app` modülü, sihirbazın açtığı uygulama.
*   Bugünkü demo'nun sayfaları ve örnekleri, aynı sırayla: bileşen başına bir sayfa, `@DemoPage` ve `@DemoExample` ile.
*   Metinler Türkçe yazılır, İngilizceleri yanında; bugünkü demo'nun Türkçe metinleri ve İngilizce çevirileri olduğu gibi kullanılır.
*   Kabuk Android'e özgüdür: liste ve sayfa, sistem çubukları, geri hareketi, katlanabilirler.
*   Her sayfanın bir Maestro akışı vardır; bugünkü `MaestroFlowsTest`'in karşılığı, bir sayfanın ya da örneğin akışsız kalmasını yakalar.
*   **Sahibinin kararları (2026-11-26):**
    *   12.6 tek bir teslimdir: kabuk, sayfa üreticisi, bütün sayfalar ve akışlar bir commit'te.
    *   Sayfalar arasında Google'ın Navigation 3'üyle (`androidx.navigation3`) gezilir: bugünkü demo'nun kullandığı JetBrains kopyasının aslı.
    *   Bugünkü demo'nun sayfa üreticisi (`generateDemoCatalog`) build-logic'e taşınır: örneklerin kodu, API sekmeleri ve eksik çevirilerin raporu kaynaklardan yazılır.
    *   İki örnek uygulama, analitik (`samples/pantrix-analytics`) ve Material 3 (`samples/pantrix-material3`), uygulamalarıyla ve testleriyle 12.6'da gelir; yayımlanmazlar.
*   **12.6'da yazılanlar (2026-11-27):**
    *   Kabuk: genel bakış, katalog, bir bileşenin sayfası (örnekleri ve API sekmesi) ve "Ayarlar"; 600dp'den dar pencerede alt bar, genişte yan menü. Sayfalar Navigation 3'ün yığınındadır; yığın etkinlik yeniden kurulunca kaydedildiği gibi geri okunur. Bir sayfa bağlantısıyla açılır: `pantrixui-android://page/<anahtar>`, hata ayıklama derlemesinde `pantrixui-android-debug://page/<anahtar>`.
    *   127 sayfa: 108 bileşenin ve 19 temel, platform ve uyarlanabilirlik konusunun; Türkçe ve İngilizce, bugünkü demo'nun çevirileriyle. Platforma bakan örnekler Android'in karşılığına çevrildi: sürüme ve bağlı klavyeye göre görünen parçalar, bir bölümün kuralları, kısayolun yazılışı; örnek kartının "Kitap" ve "Masa" pencereleri katlanabilirin 841 × 701 dp'lik iç ekranıdır.
    *   Sayfa üreticisi build-logic'te (`pantrix.demo.catalog`, `generateDemoCatalog`). İki farkı var: çevirisi eksik girişleri bin girişlik parçalarla yazar (bugünkü kütüphanenin üreticisi tek bir listeyle sınırı aşabiliyor; orada açık madde), Android'in `R`'sini uygulamanın kendi adı saymaz.
    *   Testler: bugünkü demo'nun 27 test sınıfı Robolectric'te, 306 test. Masaüstüne ve web'e özgü olanlar gelmedi; Android'in ölçülerine göre uyarlananlar `OPEN_ITEMS.md`'nin notlarında.
    *   Maestro: 134 akış (127 sayfa, kabuğun dördü, katlanabilirin üçü) ve 13 ortak adım, yalnızca Android'in; `./gradlew :app:maestroTest`. Hepsi emülatörde koştu ve geçti (2026-11-27): 130'u Android 14'lü, 411dp'lik bir telefonda (2 sa 53 dk), katlanabilirin üçü aynı emülatör katlanabilirin açık ekranına çevrilip menteşesi yarı açılınca.
    *   Demo'nun simgesi bugünkü demo'nunki; iki örnek uygulama (analitikte 22, Material 3'te 4 test) Android'in uygulamalarıyla.
        *   Aynı gün, 12.7'den sonra, sahibinin kararıyla simgeler ayrıldı: iki kütüphanenin uygulamaları aynı cihazda aynı simgelerle duruyordu. Bu kütüphanenin demosunun ve iki örneğinin simgesi, mavi zeminde bir altıgen çerçevenin içindeki P, A ve M3'tür; tematik simgede de altıgen görünür. Menünün başındaki işaret simgeninkidir (`demo_mark`). Uygulamaların adında Pantrix "Px"e kısalır: demo "Px Android", örnekler "Px Analytics" ve "Px Material 3"tür. Launcher on harften sonrasını kesiyordu: "Pantrix UI Android" "Pantrix UI …" olup bugünkü demo'nun "PantrixUI"sine benziyor, "Pantrix Android" ile "Pantrix Analytics" ikisi de "Pantrix An…" oluyordu.

## 10. Araçlar ve Belgeler

*   **Statik analiz:** detekt 1.23.8 ve projenin kendi kural takımı `:tooling:detekt-rules` (`com.pantrixui.android:detekt-rules`): bugünkü kütüphanenin on altı kuralı (2026-11-25'te `TagKeyLast` eklendi), adları ve yapılandırmalarıyla aynı, testleriyle, elle yazılır. Kotlinter 5.7.0; Android lint, özellikle `NewApi` (minSdk 24'ü o tutar).
*   **Genel API:** `checkKotlinAbi` ve `updateKotlinAbi`, dökümler modülün `api/`'sinde. Kotlin 2.4.21'in kendi ABI denetimi (`abiValidation()`) AGP 9'un yerleşik Kotlin'iyle bir Android kütüphanesinin sınıflarını bulamıyor; bu yüzden `build-logic` dökümü kendisi yazar: sınıfları AGP'nin `release` değişkesinden alır, Kotlin'in ABI araçlarını (`org.jetbrains.kotlin:abi-tools`) kullanır. Döküm biçimi bugünkü kütüphanenin Android dökümleriyle aynıdır.
*   **Boyut ve kapsama:** her modülün release AAR'ı modülün `size-budget.txt`'sindeki bütçeyle tartılır (`checkBundleSize`, `updateBundleSize`); bugünkü kütüphanedeki gibi `check`'in parçası değildir, elle koşulur. Kover'ın alt sınırı birleşik raporda satırların yüzde 94'üdür (sahibi, 2026-11-05), `./gradlew :koverVerify` ile.
*   **Parametre sırası:** `updateKotlinAbi` önce `checkParameterOrder`'ı koşturur: yerini aldığı dökümün her fonksiyonunun parametreleriyle başlayan ya da onları `tagKey`'inin hemen önünde yenileriyle birlikte alan bir fonksiyon hâlâ vardır; bir fonksiyonun anahtarını nerede aldığını modülün kaynaklarından okur. İstenen kırılma `-Ppantrix.abi.acceptBreakingSignatures=true` ile. detekt'in `TagKeyLast`'ı son olmayan bir `tagKey`'i bildirir.
*   **Rehberler:** uygulamalar için olanların çoğu iki kütüphanede aynıdır; ayrılanlar yazılır, iki dilde: kurulum, yazı tipleri ve kaynaklar, yerli Android'e özgü konular.
*   **Web sitesi:** Kurulum sayfasında bir "Android (Jetpack Compose)" sekmesi; yol haritasında bu maddenin durumu.
*   **Kodlama asistanları:** MCP sunucusu ve beceri yerli kütüphaneyi tanır: koordinatları, import eşlemesi (`com.pantrixui.…` → `com.pantrixui.android.…`). Nasıl tanıyacağı 12.7'de karara bağlanır: yerli projenin kendi `pantrix-ui-android.json`'u mu, sunucuya bir kütüphane seçimi mi.
*   **Sahibinin kararları (2026-11-27):**
    *   Rehberler: konusu bu kütüphanede olan her uygulama rehberi, Android'in import'larıyla ve davranışıyla, Türkçe ve İngilizce, `docs/guide/<anahtar>/`'da; `web-fonts`, `web-compatibility` ve `window-title` gelmez. Depo rehberleri yalnızca Türkçedir: geliştirme akışı, genel API, eşitlik, Roborazzi, Kover, Kotlinter. İki dilin biçimini bir görev denetler; KDoc'un başvuruları bu rehberlere bağlanır.
    *   Kodlama asistanları: projenin kendi `ai/`'si. Belge üreticisi build-logic'e taşınır; `pantrix-ui-android.json` ve şeması, kendi MCP sunucusu `com.pantrixui.android:mcp` (tek başına çalışan `all` jar'ı ve paketlediklerinin lisanslarıyla) ve `pantrix-ui-android` becerisi elle yazılır. Bugünkü kütüphaneyle hiçbir şey paylaşılmaz.
    *   Web sitesi: 12.7'de site deposunda yazılır ve test edilir: kurulumun Jetpack Compose sekmesi, yol haritasının durumu, bu kütüphanenin sunucusunun ikinci adresi. Sitenin sürümü ve yayını 12.8'de, 1.0.0 yayımlanınca ve sahibinin onayıyla.
    *   12.7 tek bir teslimdir; her depo için bir commit mesajı.
*   **12.7'de yazılanlar (2026-11-27):**
    *   Rehberler: 32 rehber `docs/guide/<anahtar>/`'da. Uygulamalar için 26'sı Türkçe ve İngilizce, Android'in import'larıyla ve davranışıyla yeniden yazıldı; Doğrulama bölümleri yalnızca bu depoda ya da emülatörde görüleni söyler. Deponun kendisi için 6'sı yalnızca Türkçe: geliştirme akışı, genel API, eşitlik, Roborazzi, Kover, Kotlinter. İki dilin biçimini ve bağlantıları `generateAiDocs`'un `GuideCheck`'i denetler; kodun ve demo'nun andığı her rehber var. Adaptive kuralların görseli taşınmadı (`OPEN_ITEMS.md`).
    *   Kodlama asistanları: `ai/`. Üretici build-logic'te (`pantrix.ai`, `generateAiDocs`): `pantrix-ui-android.json` ve şeması, `llms.txt`, `llms-full.txt`, 127 sayfa, modüllerin API'si ve 27 rehber, iki dilde; `pantrix-ui-android` becerisi, elle; MCP sunucusu `com.pantrixui.android.mcp`, on iki araç, stdio ve HTTP, kendi başına çalışan `allJar`'ı ve paketlediklerinin lisanslarıyla. Becerinin bekçisi Compose Multiplatform kütüphanesinin bir import'unu da yakalar. `:ai:mcp`'nin 46 testi ve build-logic'in 198 testi geçti.
    *   Kökteki belgeler: README'lerde en küçük uygulama, rehberlerin listesi, kodlama asistanları ve `ai/mcp`; CONTRIBUTING'lerde `:ai:mcp:test` ve rehberlerin kuralları; CLAUDE.md ve AGENTS.md'nin haritasında `ai` ve rehberler; değişiklik günlüğünde `com.pantrixui.android:mcp`.
    *   Emülatörde görülenler (Android 14, 411dp'lik bir telefon): klavyeyi kapatmak, sayı klavyesi, sistem çubuklarının simgeleri, alfabeye göre sıralama, semantik ağacın boyu ve kareler, kaydırma payı, grafiğin dışa aktarılması, pano (sistemin önizlemesi, okuma, Ctrl+V), dosya seçici ve yeni belge penceresi, Ctrl+K, takvimin günleri, saat alanı, tanılamanın listesi ve Logcat'i, Material 3 örneği; Analytics Connector, Pano ve Dosyalar sayfalarının Maestro akışları. Demo'da iki düzeltme: "Panodan yapıştırmak" örneğinin kartı bir dokunuşla odak alır, dosya satırı boyutu `PantrixStrings.fileSize` ile yazar. Bulgular `OPEN_ITEMS.md`'de: üstünde gezinen kalemin imleci, takvimin ay düğmelerinin cihazdaki 46dp'si.
    *   Web sitesi (`pantrix-ui-site`): Kurulum sayfasında bağımlılığın ve temanın Jetpack Compose sekmeleri ve gerekenlerde bir satır; yol haritasında 12 adımdan 11'i. Bu kütüphanenin MCP sunucusunun ikinci adresi yazılmadı: sitenin sunucusu onu yayımlanmış `com.pantrixui.android:mcp` paketinden alır, paket 12.8'de gelir.

## 11. Sürümler

*   Yeni kütüphanenin kendi numaraları vardır. İlk yayını `1.0.0`'dır ve bugünkü kütüphanenin 1.0.0'ı yayımlandıktan sonra çıkar (sahibi, 2026-12-22); 0.x sürümü yayımlanmaz.
*   Yayından önce sabitleme bugünkü kütüphanenin 1.0.0'ına ilerletilir ve aradaki fark kütüphaneye geçirilir.
*   Her sürüm hangi bugünkü kütüphane sürümünün (ve commit'inin) API'sini izlediğini söyler. Eşleme tablosu `README.md`'de ve `CHANGELOG.md`'nin her sürümündedir.

| pantrix-ui-android | pantrix-ui-cmp |
| :--- | :--- |
| 1.0.0 | 1.0.0 (`v1.0.0`, `3a3cef7b`) |

## 12. Yayın

*   Kütüphane açık kaynaktır (sahibi, 2026-12-24): `develappsancho/pantrix-ui-android` herkese açılır.
*   mavenLocal, GitHub Packages ve anahtar istemeyen bir Maven deposu, deponun kendi GitHub Pages'inde; Maven Central'a çıkılmaz (sahibi, 2026-12-24). Rehberi [PUBLISHING_GUIDE.md](./guide/publishing/PUBLISHING_GUIDE.md).
*   GitHub Packages kaynağın kendi deposundan: kaynak açık olduğu için ayrı bir paket deposu gerekmez (2026-12-24'te değişti; önceki karar `develappsancho/pantrix-ui-android-package`'ti). `main`'e zorla gönderim yok, sürüm etiketleri yerinden oynamaz. Sürümün sayfasında demo'nun APK'sı da durur.
*   Yayın betiği yeni projede, bugünkü `tooling/release/release.sh`'in (`prepare`, `publish`, `next`) yerli kütüphaneye göre yazılmışıdır.

## 13. Adımlar

| # | Adım | İçindekiler | Denetimi |
| :--- | :--- | :--- | :--- |
| 12.1 | Kurgu | Bu belge ve sahibinin cevapları | Tamamlandı (2026-11-05) |
| 12.2 | İskelet | Sihirbazın projesinden: Material'sız şablon, `build-logic`, boş modüller, projenin kendi detekt kuralları (`:tooling:detekt-rules`, on beş kural ve testleri), denetimler, kök dosyalar, eşitlik denetiminin kendisi | `./gradlew build`, detekt, `lintKotlin`, Android lint; eşitlik denetimi koşar ve her şeyi "eksik" diye listeler |
| 12.3 | Temel | `:ui:annotations` ve `:ui:foundation`'ın tamamı | İkisinin ABI'si eşit; token ve sözcük testleri; foundation'ın testleri ve görüntüleri; emülatör |
| 12.4 | Bileşenler | Altı aşama, bileşenlerin birbirine dayanışının sırasıyla | Her aşamada o aşamanın ABI'si eşit; testler; görüntüler bugünkülerle aynı; detekt'in `UntaggedControl` listesi; emülatör |
| 12.5 | Material 3 köprüsü | `:ui:material3` | ABI'si eşit; testleri |
| 12.6 | Demo | Sayfalar, örnekler, kabuk, Maestro akışları | Her sayfa iki dilde çizilir; her sayfanın akışı emülatörde |
| 12.7 | Belgeler | README, rehberler, web sitesi, MCP ve beceri | İki dil; sitenin ve MCP'nin kendi testleri |
| 12.8 | Yayın, bugünkü kütüphanenin 1.0.0'ından sonra | Sabitlemenin 1.0.0'a ilerletilmesi, sürüm, eşleme tablosu, paket deposu, yayın betiği | mavenLocal'den ve GitHub Packages'tan çeken bir deneme uygulaması |

12.4'ün aşamaları:

| Aşama | Gruplar | Bileşen |
| :--- | :--- | :--- |
| 1 | `common`, `container.surface` ve `elements`; başında `:ui:testing`'in tamamı (sahibi, 2026-11-05), bileşenlerin testleri onun üzerinde koştuğu için | 26 |
| 2 | `inputs` | 8 |
| 3 | `container`, `navigation`, `overlay` (üçü birbirine dayanır) | 32 |
| 4 | `date` | 7 |
| 5 | `data` | 14 |
| 6 | `chart` | 21 |

*   Sayılar 0.2.1'in (`7a2606c9`) 108 bileşenidir, 0.4.0'da (`59c25b16`) ve 1.0.0'da (`3a3cef7b`) da 108'dir; `PantrixProgressCircle` 1.0.0'da `chart`'tan `elements`'e geçti; 1. aşama `PantrixKeycaps`'i, 3. aşama `PantrixToolbar`, `PantrixStatusBar` ve `PantrixEmptyState`'i, 5. aşama `PantrixGraph` ve `PantrixDiffView`'u o sürümle aldı.
*   Her aşama bir teslimdir, tek bir commit mesajıyla. Bileşenler KDoc'ları, `@PantrixComponent` ve `@PantrixExample`'ları, önizlemeleri, testleri ve ekran görüntüleriyle gelir. Değişiklik günlüğü aşamanın satırını alır.
*   Bir aşama, eşitlik denetimi o aşamanın sınıflarında temiz olmadan bitmez.
*   12.2–12.3 ve 12.5 orta, 12.4 çok büyük, 12.6 büyük, 12.7–12.8 orta büyüklükte.

## 14. Açık Kalanlar

Kurgunun açık soruları kapandı (sahibi, 2026-11-05):

*   **Depo:** `develappsancho/pantrix-ui-android`, ayrı; 1.0.0'la birlikte açık kaynak (2026-12-24).
*   **Paket deposu:** yok, paketler kaynağın deposunda (2026-12-24).
*   **Bugünkü kütüphanedeki değişiklikler:** her aşamanın sonunda geçirilir (6. bölüm).

Proje `/Users/developersancho/AndroidStudioProjects/pantrix-ui-android`'de açıldı (2026-11-05). 12.2 ve 12.3 tamamlandı; 12.4'ün 1. aşaması 2026-11-05'te, 2. aşaması, sabitlemenin 0.2.1'e ilerletilmesiyle birlikte, 2026-11-25'te, 3. aşaması (32 bileşen, 108'in 66'sı yazıldı), 4. aşaması (`date`'in 7 bileşeni, 108'in 73'ü yazıldı), 5. aşaması (`data`'nın 14 bileşeni, 108'in 87'si yazıldı) ve 6. aşaması (`chart`'ın 21 bileşeni, 108'in hepsi yazıldı) 2026-11-26'da tamamlandı; 12.4 bitti. Aynı gün 12.5 de tamamlandı: Material 3 köprüsü `:ui:material3`, Compose'un malzeme listesindeki Material 3 1.5.0'a göre derlenir. 12.6, demo, iki örnek uygulamasıyla 2026-11-27'de tamamlandı (9. bölüm). 12.7, belgeler, aynı gün yazıldı (10. bölüm); sitenin bu kütüphane için ikinci MCP adresi, yayımlanmış paketi istediğinden 12.8'e kaldı. 2026-12-22'de sabitleme 0.2.1'den 0.4.0'a (`59c25b16`) ilerletildi ve aradaki fark, kodu, testleri, görüntüleri, demo'su ve belgeleriyle, kütüphaneye geçirildi (6. bölüm). Bugünkü kütüphanenin 1.0.0'ı 2026-12-23'te yayımlandı; 12.8'in ilk adımı, sabitlemenin 1.0.0'a (`3a3cef7b`) ilerletilmesi ve farkın geçirilmesi, 2026-12-24'te yapıldı ([SYNC_1_0_0.md](./SYNC_1_0_0.md)). 1.0.0 aynı gün yayımlandı (`v1.0.0`, `28fa70b`): kaynak açıldı, paketler GitHub Packages'a ve deponun GitHub Pages'indeki Maven deposuna, demo'nun APK'sı sürüm sayfasına çıktı; 12.8 tamamlandı.
