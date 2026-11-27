# 🛠️ Geliştirme Akışı Rehberi

Bu belge, Pantrix UI Android'de bir geliştirmenin, yeni bir bileşenin, bir bileşenin yeni bir davranışının ya da genel bir API'nin, başından teslimine kadar hangi adımlardan geçtiğini ve her adımın hangi komutla denetlendiğini sırayla verir. Kurallar [CONTRIBUTING.md](../../../CONTRIBUTING.md)'dedir; bu belge onları bir iş sırasına dizer. Bir kuralla bu belge ayrılırsa CONTRIBUTING.md geçerlidir.

Her geliştirme her adımdan geçmez: bir adımın "Ne zaman" sütunu onu hangi değişikliğin gerektirdiğini söyler. Ama bir adım atlanıyorsa teslimde bu söylenir.

## 1. Akışın Özeti

| # | Adım | Komut ya da yer | Ne zaman | Kuralı |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Öneri ve kararlar | Sorun kaydı, sahibinin yanıtları | Yeni bileşen, yeni modül, genel API | [Başlamadan önce](../../../CONTRIBUTING.md#before-you-start) |
| 2 | Ölçü: Compose Multiplatform kütüphanesi | `checkParity`, `checkImageParity` | Her zaman | [Kütüphanenin ölçüsü](../../../CONTRIBUTING.md#the-librarys-measure) |
| 3 | Kod ve KDoc | Kütüphanenin kuralları | Her zaman | [Kütüphanenin kuralları](../../../CONTRIBUTING.md#the-librarys-rules) |
| 4 | Davranış testleri | `testDebugUnitTest`, Robolectric | Her zaman | [PR'dan önce](../../../CONTRIBUTING.md#before-you-open-a-pull-request) |
| 5 | Ekran görüntüleri | `recordRoborazziDebug`, `verifyRoborazziDebug` | Yeni bileşen, görünüşü değişen bileşen | [Yeni bir bileşen](../../../CONTRIBUTING.md#a-new-component) |
| 6 | Demo sayfası ve çeviriler | `:app:generateDemoCatalog`, `:app:testDebugUnitTest` | Yeni bileşen, yeni genel API, KDoc | [Demo](../../../CONTRIBUTING.md#the-demo) |
| 7 | Maestro akışı | `app/maestro`, `:app:maestroTest` | Yeni sayfa, yeni örnek, kabuğa dokunan değişiklik | [Demo](../../../CONTRIBUTING.md#the-demo) |
| 8 | Statik analiz | `./gradlew detekt lintKotlin` | Kotlin değişince | [PR'dan önce](../../../CONTRIBUTING.md#before-you-open-a-pull-request) |
| 9 | Genel API | `checkKotlinAbi`, `updateKotlinAbi` | Genel bir bildirim değişince | [PR'dan önce](../../../CONTRIBUTING.md#before-you-open-a-pull-request) |
| 10 | Paket boyutu | `checkBundleSize` | Kütüphane modülü değişince | [PR'dan önce](../../../CONTRIBUTING.md#before-you-open-a-pull-request) |
| 11 | Kapsama | `:koverVerify`, `:updateLineCoverage` | Kütüphane kodu değişince | [PR'dan önce](../../../CONTRIBUTING.md#before-you-open-a-pull-request) |
| 12 | Kodlama asistanlarının belgeleri | `./gradlew :ai:mcp:test`, `ai/skills` | Genel API, demo, rehber değişince | [PR'dan önce](../../../CONTRIBUTING.md#before-you-open-a-pull-request) |
| 13 | Değişiklik günlüğü | `CHANGELOG.md`, `CHANGELOG.tr.md` | Kullanıcının göreceği değişiklik | [Değişiklik günlüğü](../../../CONTRIBUTING.md#the-changelog) |
| 14 | Cihazda deneme | Android emülatörü | Görünen ya da dokunulan her değişiklik | [PR'dan önce](../../../CONTRIBUTING.md#before-you-open-a-pull-request) |
| 15 | Açık maddeler | `docs/OPEN_ITEMS.md` | İşin dışında göze çarpan her şey | [Açık maddeler](../../../CONTRIBUTING.md#open-items) |
| 16 | Teslim | Rapor, tek commit mesajı | Her zaman | [Commit'ler](../../../CONTRIBUTING.md#commits) |

## 2. Başlamadan

*   Büyük bir değişiklik koddan önce bir öneriyle başlar: ne için olduğu, API'sinin taslağı, tartılan seçenekler, açık sorular. Sahibiyle çalışılırken bunlar sorular hâlinde sorulur; yanıtlar kodun ve testlerin ölçüsüdür.
*   **Ölçü Compose Multiplatform kütüphanesidir.** Bir bileşen ondaki karşılığının API'sini ve görünüşünü taşır; ayrıldığı yer `parity/known-differences.txt`'te gerekçesiyle yazılır ([parity](../parity/PARITY_GUIDE.md) rehberi).
*   **Yalnızca Android kavramları.** Platform kavramı, `X.android.kt` ya da başka bir platformun sözü yoktur; KDoc yalnızca Android'i anlatır.
*   Platformun kaynağı okunur: Compose'un nasıl davrandığı Gradle önbelleğindeki kaynak jar'larında yazılıdır. Bir davranışa dayanan kod, dayandığı yeri KDoc'unda ya da rehberinde anar.

## 3. Kod

*   **Yeni genel parametre `tagKey`'in hemen önüne;** `tagKey` hep sondadır, ondan sonra yalnızca bileşenin çizdiği içerik lambdası gelir. detekt'in `TagKeyLast`'ı ve `updateKotlinAbi`'nin `checkParameterOrder`'ı bunu denetler.
*   **`PantrixStrings` yalnızca sözcük tutar.** Yeni bir alanın üç dilde sözü olur (İngilizce, Türkçe, Arapça) ve `PantrixStringsTest` her dilde ne dediğini sabitler.
*   **Kardeş bileşenlerin ortak kodu** yanlarındaki bir `common` paketine gider.
*   **Metinler Android kaynaklarındadır** (`stringResource`); kütüphanenin yazı tipleri ve simgeleri de.

## 4. Testler

*   **Davranış:** her modülün `src/test`'inde, Robolectric altında, `runComposeUiTest` ile.
*   **Renkler `TOLD_APART`'ta:** bir bileşenin "verilmeyen renk temada kalır", devre dışı ve basış testleri `TestTheme(colors = TOLD_APART)` ile koşar.
*   **API düzeyi ve pencere** modülün `robolectric.properties`'indedir: `sdk=34` ve `qualifiers`.

```bash
./gradlew :ui:foundation:testDebugUnitTest :ui:components:testDebugUnitTest
```

## 5. Ekran Görüntüleri

*   Yeni bir bileşen `ComponentScreenshotTest`'te bir sahne ve iki görüntü getirir, açık ve koyu temada ([roborazzi](../roborazzi/ROBORAZZI_GUIDE.md) rehberi).
*   Koyu görüntülere de bakılır: kayıt, ne çizerse çizsin başarılıdır.
*   `checkImageParity` görüntüleri Compose Multiplatform kütüphanesinin Android görüntüleriyle karşılaştırır.

## 6. Demo ve Maestro

*   Bir sayfa `DemoComponent`'te bir satır ve `samples/`'ta bir dosyadır: `@DemoPage` ve sırayla `@DemoExample`'lar. Her genel ad bir örneğin kodunda çağrılır.
*   Çeviriler: eksikler `app/build/reports/demoCatalog/translations` altında listelenir; doldurulan dosya `app/src/main/translations/` altındaki karşılığının yerini alır.
*   Her sayfanın bir akışı vardır (`app/maestro/flows/<bölüm>/<sayfa>.yaml`); yazılan ya da değişen akış emülatörde koşturulur ([test](../testing/TESTING_GUIDE.md) rehberi).

```bash
./gradlew :app:generateDemoCatalog :app:testDebugUnitTest
./gradlew :app:maestroTest -Pmaestro.flows=flows/form/text-area.yaml -Pmaestro.device=<seri>
```

## 7. Statik Analiz, Genel API, Boyut ve Kapsama

*   `./gradlew detekt lintKotlin` ([detekt](../detekt/DETEKT_GUIDE.md) ve [kotlinter](../kotlinter/KOTLINTER_GUIDE.md) rehberleri). Bir bulgu düzeltilir ya da yerinde, gerekçesiyle aynı satırda bastırılır.
*   **Genel API:** `./gradlew checkKotlinAbi`; değişiklik istenmişse `./gradlew updateKotlinAbi` ve yeni dökümler aynı teslime ([api-surface-tracking](../api-surface-tracking/API_SURFACE_TRACKING_GUIDE.md) rehberi).
*   **Paket boyutu:** `./gradlew checkBundleSize`; bütçeyi yükseltmek sahibinin kararıdır.
*   **Kapsama:** `./gradlew :koverVerify :updateLineCoverage`; `line-coverage.txt` teslime girer ([kover](../kover/KOVER_GUIDE.md) rehberi).

## 8. Belgeler

*   **Değişiklik günlüğü:** kullanıcının göreceği her değişiklik iki dilde, aynı teslimde. İlk sürümden önce `Unreleased` ilk sürümü anlatır.
*   **Rehber:** `docs/guide/<anahtar>/X_GUIDE.md`, Türkçe; uygulamalar içinse yanında aynı biçimde İngilizcesi. Depo içi bir rehber (bu belge gibi) yalnızca Türkçedir ve adı `AiDocsPlugin`'deki `REPOSITORY_GUIDES`'tadır.
*   **Kodlama asistanlarının belgeleri:** `./gradlew :ai:mcp:test` ([ai](../ai/AI_GUIDE.md) rehberi). Beceri (`ai/skills/pantrix-ui-android`) yeni bileşeni anar; kod bloklarında kütüphanenin her adı import edilir.

## 9. Cihazda Denemek

*   Görünen ya da dokunulan her değişiklik Android emülatöründe, demo'nun sayfası açılarak (`pantrixui-android-debug://page/<anahtar>`) denenir: klavye, odak, ekran okuyucu ağacı, sistem çubukları.
*   Görülen, rehberin ve teslimin "doğrulandı" dediği şeydir; görülmeyen ayrıca yazılır.

## 10. Teslim

*   **Rapor** sahibine Türkçedir: ne yapıldı, ne doğrulandı, ne doğrulanmadı, hangi açık maddeler eklendi, boyut ve kapsama nasıl değişti.
*   **Commit'i sahibi atar.** Teslim tek satırlık tek bir mesajla (`[TYPE][Özet]`), eklenecek yeni dosyalarla ve yola göre bir commit komutuyla hazırlanır. Hiçbir git yazma komutu çalıştırılmaz.
*   Teslimde atlanan bir adım varsa nedeniyle söylenir.
