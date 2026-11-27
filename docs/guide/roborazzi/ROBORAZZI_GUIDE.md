# 📸 Roborazzi Rehberi

Bu belge, kütüphanenin ekran görüntüsü testlerinin nasıl kurulduğunu, görüntülerin nasıl kaydedilip denetlendiğini ve yeni bir bileşenin sahnesinin nasıl eklendiğini anlatır. Görüntüler Robolectric altında, Android'in kendi çizicisiyle çizilir.

## 1. Kurulum

*   `pantrix.codequality` eklentisi kütüphanenin her modülüne `RoborazziSetupPlugin`'i uygular: Roborazzi'yi kurar, görüntülerin klasörünü `screenshots/` yapar ve testlere `roborazzi`'yi ve `roborazzi-compose`'u ekler.
*   Robolectric Android'in kendi çizicisiyle çizer: `AndroidComposePlugin` testlere `robolectric.graphicsMode=NATIVE` verir.
*   `captureRoboImage`'a verilen dosya adı modülün kendisine değil `screenshots/`'a düşer: testler `roborazzi.record.filePathStrategy=relativePathFromRoborazziContextOutputDirectory` ile koşar.
*   API düzeyi modülün `robolectric.properties`'indedir: `sdk=34`, Compose Multiplatform kütüphanesinin Android görüntülerini çizdiği düzey.

## 2. Sahneler

*   Sahneler `ui/components/src/test/kotlin/com/pantrixui/android/components/screenshot/` altındadır: `ComponentScenes.kt`, `ContainerScenes.kt`, `DataScenes.kt`, `DateScenes.kt`, `NavigationScenes.kt`, `OverlayScenes.kt`, `ChartScenes.kt`.
*   `ComponentScreenshotTest` her sahneyi iki kez çizer, açık ve koyu temada: `PantrixButton.png` ve `PantrixButtonDark.png`. Her sahne Compose Multiplatform kütüphanesinin aynı adla çizdiği sahnedir; eşitlik denetimi ikisini yan yana koyabilsin diye ([parity](../parity/PARITY_GUIDE.md) rehberi).
*   Pencere `@Config(qualifiers = "w400dp-h800dp-mdpi")`'dir; geniş bir sahne `w900dp-h600dp-mdpi` alır.

## 3. Kaydetmek ve Denetlemek

```bash
./gradlew :ui:components:recordRoborazziDebug
./gradlew :ui:components:verifyRoborazziDebug
```

*   Tek bir sahne `--tests` ile kaydedilir: `--tests 'com.pantrixui.android.components.screenshot.ComponentScreenshotTest.button'`.
*   **Koyu görüntülere de bakılır:** kayıt, ne çizerse çizsin başarılıdır.
*   Bir değişiklik başka bir sahneyi de değiştirdiyse yeni görüntü eskisiyle karşılaştırılır; yalnızca istenen değişiklik yeniden kaydedilir ve aynı teslime girer.

## 4. Yeni Bir Bileşen

1.  Sahnesi, öbür kütüphanedeki sahnenin aynısı olarak bir `…Scenes.kt`'ye yazılır.
2.  `ComponentScreenshotTest`'e bir test eklenir: `fun badge() = capture("PantrixBadge") { BadgeScene() }`.
3.  İki görüntü kaydedilir ve bakılır.
4.  `./gradlew :ui:components:checkImageParity` onları öbür kütüphanenin Android görüntüleriyle karşılaştırır.

## 5. Tuzaklar

*   **Sürümler.** Yeni bir Compose ya da Robolectric bir gölgeyi ya da bir çizgiyi bir piksel kaydırabilir: görüntüler sürümü getiren değişiklikte yeniden kaydedilir ve karşılaştırılır.
*   **Kaynaklar.** Kütüphanenin yazı tipleri ve simgeleri Android kaynaklarıdır: testler `isIncludeAndroidResources` ile koşar, yoksa yazılar yedek yazı tipiyle çizilir.
*   **Önizlemeler ayrıdır.** `…Previews.kt`'deki önizlemeleri `ComponentPreviewsTest` çizer, görüntü kaydetmez.
