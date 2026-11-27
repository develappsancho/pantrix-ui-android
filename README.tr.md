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
var, hepsi 126, yanında iki örnek uygulamayla. Belgeler ve yayın [kurgunun](./docs/JETPACK_COMPOSE_LIBRARY.md) 13.
bölümündeki son aşamalarla gelir.

## Modüller

| Modül | Yayın | Ne tutar |
| :--- | :--- | :--- |
| `ui/annotations` | `com.pantrixui.android:annotations` | Bir bileşenin, örneklerinin ve parçalarının işaretleri |
| `ui/foundation` | `com.pantrixui.android:foundation` | Tema, preset'ler ve token'lar, erişilebilirlik, uyarlanabilir pencere, diller, platform hizmetleri |
| `ui/components` | `com.pantrixui.android:components` | Bileşenler |
| `ui/testing` | `com.pantrixui.android:testing` | Bir uygulamanın testleri için yardımcılar |
| `ui/material3` | `com.pantrixui.android:material3` | Pantrix'in temasıyla Material 3'ünkü arasındaki köprü |
| `tooling/detekt-rules` | `com.pantrixui.android:detekt-rules` | detekt kuralları: kütüphanenin kuralları ve bir uygulamanın da uydukları |
| `app` | — | Demo: her bileşenin ve temelin bir sayfası, Türkçe ve İngilizce, her biri `app/maestro`'daki Maestro akışıyla |
| `samples/pantrix-analytics` | — | Bir örnek uygulama: bileşenlerin olaylarıyla bir analitik ürünü arasındaki bağlayıcı, izleme planı, bir ödeme ekranı ve testleri |
| `samples/pantrix-material3` | — | Bir örnek uygulama: Material'ın ya da Pantrix'in tek bir teması, köprüyle ötekine çevrilmiş, iki sistemin bileşenleriyle tek bir form ve testleri |

## Derlemek ve denetlemek

JDK 21 ve platform 37.1'li Android SDK.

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

## Demo'yu çalıştırmak

```bash
./gradlew :app:installDebug
```

Hata ayıklama derlemesi sürüm derlemesinin yanına, `com.pantrixui.android.demo.debug` olarak kurulur. Bir sayfa
bağlantısıyla açılır, `pantrixui-android-debug://page/<anahtar>` (sürüm derlemesinde `pantrixui-android://page/<anahtar>`):

```bash
adb shell am start -a android.intent.action.VIEW -d pantrixui-android-debug://page/checkbox
```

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
| 0.1.0 (gelecek) | sabitlenen commit'inki (bugün `7a2606c9`, `0.2.1`) |

## Lisans

[Apache License 2.0](./LICENSE).
