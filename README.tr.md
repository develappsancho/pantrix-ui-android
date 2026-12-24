# Pantrix UI Android

English: [README.md](./README.md)

Yalnızca Android için Pantrix UI: Google'ın Compose'u (`androidx.compose.*`) üzerinde, Material'a ve JetBrains'in
Compose'una dayanmayan bir tasarım sistemi. Bileşenler, adları, token'lar, preset'ler ve otomasyon etiketleri Pantrix
UI'ın Compose Multiplatform kütüphanesininkilerdir; bu kütüphane Android için, Android'in kaynaklarıyla ve en az Android
7.0 (API 24) için yazılır.

Hangi kütüphanenin alınacağı projeye göre değişir:

| Proje | Kütüphane |
| :--- | :--- |
| Compose Multiplatform | Pantrix UI, `com.pantrixui:…` |
| Yalnızca Android, Jetpack Compose'la | Pantrix UI Android, `com.pantrixui.android:…` |
| Yalnızca iOS, SwiftUI'la | Pantrix UI'ın SwiftUI kütüphanesi (planlanıyor) |

**Durum:** yazılıyor, henüz yayımlanmadı. `ui/annotations`, `ui/foundation`, `ui/testing` ve Material 3 köprüsü
`ui/material3` yazıldı; `ui/components` 108 bileşenin hepsini tutuyor; demo'da her birinin ve temellerin birer sayfası
var, hepsi 127, yanında iki örnek uygulamayla; rehberler ve kodlama asistanlarının belgeleri yazıldı. Yayın
[kurgunun](./docs/JETPACK_COMPOSE_LIBRARY.md) 13. bölümündeki son aşamayla gelir.

## Başlarken

En küçük uygulama: içeriği `PantrixTheme`'in içinde duran, kenardan kenara çizilen bir etkinlik.

```kotlin
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.res.stringResource
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.theme.PantrixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PantrixTheme {
                PantrixButton(text = stringResource(R.string.save), onClick = {}, tagKey = "save")
            }
        }
    }
}
```

Kütüphane `./gradlew publishToMavenLocal` ile yerel Maven deposuna yayımlanır; bir uygulama onu Google'ınkinin ve Maven
Central'ın yanında adlandırır:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.pantrixui.android:components:1.0.0-SNAPSHOT")
}
```

Becerinin [kurulumu](./ai/skills/pantrix-ui-android/references/setup.md) test bağımlılıklarını ve bir uygulamanın kendi
detekt'inin uyduğu kuralları verir.

## Modüller

| Modül | Yayın | Ne tutar |
| :--- | :--- | :--- |
| `ui/annotations` | `com.pantrixui.android:annotations` | Bir bileşenin, örneklerinin ve parçalarının işaretleri |
| `ui/foundation` | `com.pantrixui.android:foundation` | Tema, preset'ler ve token'lar, erişilebilirlik, uyarlanabilir pencere, diller, platform hizmetleri |
| `ui/components` | `com.pantrixui.android:components` | Bileşenler |
| `ui/testing` | `com.pantrixui.android:testing` | Bir uygulamanın testleri için yardımcılar |
| `ui/material3` | `com.pantrixui.android:material3` | Pantrix'in temasıyla Material 3'ünkü arasındaki köprü |
| `tooling/detekt-rules` | `com.pantrixui.android:detekt-rules` | detekt kuralları: kütüphanenin kuralları ve bir uygulamanın da uydukları |
| `ai/mcp` | `com.pantrixui.android:mcp` | Kodlama asistanlarının belgeleri ve onların MCP sunucusu; beceri `ai/skills/pantrix-ui-android`'dedir |
| `app` | — | Demo: her bileşenin ve temelin bir sayfası, Türkçe ve İngilizce, her biri `app/maestro`'daki Maestro akışıyla |
| `samples/pantrix-analytics` | — | Bir örnek uygulama: bileşenlerin olaylarıyla bir analitik ürünü arasındaki bağlayıcı, izleme planı, bir ödeme ekranı ve testleri |
| `samples/pantrix-material3` | — | Bir örnek uygulama: Material'ın ya da Pantrix'in tek bir teması, köprüyle ötekine çevrilmiş, iki sistemin bileşenleriyle tek bir form ve testleri |

## Derlemek ve denetlemek

JDK 21 ve platform 37.2'li Android SDK.

| Ne | Komut |
| :--- | :--- |
| Hepsi: derleme, testler, Android lint, detekt, ktlint, genel API, eşitlik | `./gradlew build` |
| Biçim ve statik analiz | `./gradlew detekt lintKotlin` |
| Genel API | `./gradlew checkKotlinAbi`; istenen bir değişiklikte `./gradlew updateKotlinAbi` |
| Compose Multiplatform kütüphanesiyle eşitlik | `./gradlew checkParity` |
| Yapının kendi kodu ve detekt kuralları | `./gradlew :build-logic:test :tooling:detekt-rules:test` |
| Demo'nun testleri | `./gradlew :app:testDebugUnitTest` |
| Demo'nun Maestro akışları, bir emülatörde | `./gradlew :app:maestroTest -Pmaestro.device=<seri>` |
| Örneklerin testleri | `./gradlew :samples:pantrix-analytics:shared:testDebugUnitTest :samples:pantrix-material3:shared:testDebugUnitTest` |
| Kodlama asistanlarının belgeleri ve onların MCP sunucusu | `./gradlew :ai:mcp:test` |

## Demo'yu çalıştırmak

```bash
./gradlew :app:installDebug
```

Hata ayıklama derlemesi sürüm derlemesinin yanına, `com.pantrixui.android.demo.debug` olarak kurulur. Bir sayfa
bağlantısıyla açılır, `pantrixui-android-debug://page/<anahtar>` (sürüm derlemesinde `pantrixui-android://page/<anahtar>`):

```bash
adb shell am start -a android.intent.action.VIEW -d pantrixui-android-debug://page/checkbox
```

## Rehberler

Uygulamalar için rehberler, Türkçe, yanlarında İngilizceleriyle:

- [Adaptive (Pencereye Uyum) Rehberi](./docs/guide/adaptive/ADAPTIVE_GUIDE.md)
- [Adaptive Kurallar](./docs/guide/adaptive-rules/ADAPTIVE_RULES_GUIDE.md)
- [Adaptive Kullanım Rehberi: Hangi Yardımcı, Ne Zaman](./docs/guide/adaptive-usage/ADAPTIVE_USAGE_GUIDE.md)
- [Kodlama Asistanları Rehberi](./docs/guide/ai/AI_GUIDE.md)
- [Analitik Rehberi](./docs/guide/analytics/ANALYTICS_GUIDE.md)
- [Grafiği Dosya Olarak Dışa Aktarma](./docs/guide/chart-export/CHART_EXPORT_GUIDE.md)
- [Pano Rehberi](./docs/guide/clipboard/CLIPBOARD_GUIDE.md)
- [Tarih ve Saat Rehberi](./docs/guide/date-time/DATE_TIME_GUIDE.md)
- [Detekt Rehberi](./docs/guide/detekt/DETEKT_GUIDE.md)
- [Çalışma Anı Tanılaması Rehberi](./docs/guide/diagnostics/DIAGNOSTICS_GUIDE.md)
- [Dosya Seçme, Bırakma ve Kaydetme](./docs/guide/files/FILES_GUIDE.md)
- [Klavyeyi Kapatma](./docs/guide/keyboard-dismissal/KEYBOARD_DISMISSAL_GUIDE.md)
- [Klavye Kısayolları Rehberi](./docs/guide/keyboard-shortcuts/KEYBOARD_SHORTCUTS_GUIDE.md)
- [Dil Rehberi](./docs/guide/language/LANGUAGE_GUIDE.md)
- [Material 3 Köprüsü Rehberi](./docs/guide/material3/MATERIAL3_GUIDE.md)
- [Uygulamanın Kendi Modal Katmanı](./docs/guide/modal/MODAL_GUIDE.md)
- [Sayı Biçimleme Rehberi](./docs/guide/number-format/NUMBER_FORMAT_GUIDE.md)
- [Sayı Alanı ve Eylem Tuşu](./docs/guide/number-keyboard/NUMBER_KEYBOARD_GUIDE.md)
- [Yeniden Boyutlandırma İmleci Rehberi](./docs/guide/pointer-icons/POINTER_ICONS_GUIDE.md)
- [Önizleme Rehberi](./docs/guide/previews/PREVIEWS_GUIDE.md)
- [Bar'ın Altından Kayan İçerikte Odak](./docs/guide/scroll-padding/SCROLL_PADDING_GUIDE.md)
- [Semantik Ağacın Boyu](./docs/guide/semantics-tree/SEMANTICS_TREE_GUIDE.md)
- [Paylaşma Rehberi](./docs/guide/sharing/SHARING_GUIDE.md)
- [Sistem Çubukları Rehberi](./docs/guide/system-bars/SYSTEM_BARS_GUIDE.md)
- [Bir Ekranı Test Etmek](./docs/guide/testing/TESTING_GUIDE.md)
- [Dilin Alfabesine Göre Sıralama](./docs/guide/text-order/TEXT_ORDER_GUIDE.md)
- [Tipografi Kılavuzu](./docs/guide/typography/TYPOGRAPHY_GUIDE.md)

Bu deponun kendi derlenmesi üstüne rehberler:

- [Geliştirme Akışı Rehberi](./docs/guide/development-workflow/DEVELOPMENT_WORKFLOW_GUIDE.md)
- [Genel API'yi İzleme Rehberi](./docs/guide/api-surface-tracking/API_SURFACE_TRACKING_GUIDE.md)
- [Eşitlik Rehberi](./docs/guide/parity/PARITY_GUIDE.md)
- [Roborazzi Rehberi](./docs/guide/roborazzi/ROBORAZZI_GUIDE.md)
- [Kover Rehberi](./docs/guide/kover/KOVER_GUIDE.md)
- [Kotlinter Rehberi](./docs/guide/kotlinter/KOTLINTER_GUIDE.md)

## Kodlama asistanları

Kütüphanenin kodlama asistanları için belgeleri (`llms.txt`, her bileşen için bir sayfa, API, rehberler, JSON olarak
kütüphane) ve `pantrix-ui-android` becerisi her derlemede KDoc'tan, bileşenlerin işaretlerinden ve demo'nun derlenmiş
örneklerinden yeniden yazılır. Onların MCP sunucusu, `ai/mcp`, bir asistana onlardan stdio ya da HTTP üstünden cevap verir:
[kodlama asistanları rehberi](./docs/guide/ai/AI_GUIDE.md) bir asistana nasıl verildiklerini anlatır.

## Eşitlik

Kütüphane elle yazılır; ölçüsü Pantrix UI'ın Compose Multiplatform kütüphanesidir. `checkParity`, her modülün genel
API'sini öteki kütüphanenin aynı adlı modülününkiyle, `gradle/libs.versions.toml`'da sabitlenen bir commit'te
(`pantrix-cmpCommit`) karşılaştırır: henüz yazılmamış olanlar modülün `build/reports/parity/parity.txt`'sinde listelenir,
ayrılan her şey de `parity/known-differences.txt` nedenini söylemedikçe derlemeyi durdurur. Öteki kütüphane bunun yanındaki
kopyasından okunur (`gradle.properties`'te `pantrix.cmp.dir`); hiçbir şeyi bir bağımlılık değildir.

## Sürümler

Kütüphanenin kendi numaraları vardır. Her sürüm Compose Multiplatform kütüphanesinin bir sürümünün API'sini izler:

| Pantrix UI Android | Pantrix UI (Compose Multiplatform) |
| :--- | :--- |
| 1.0.0, ilk sürüm (gelecek) | 1.0.0 (`v1.0.0`, commit `3a3cef7b`) |

## Lisans

[Apache License 2.0](./LICENSE).
