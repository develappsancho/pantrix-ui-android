# 📦 Yayın Rehberi

Bu belge, Pantrix UI Android'in nereden dağıtıldığını, bir uygulamanın onu nasıl aldığını ve bir sürümün bu makineden nasıl yayımlandığını anlatır.

## 1. Nereden Dağıtılır

Kütüphane açık kaynaktır ve her şeyi tek bir depodadır: [`develappsancho/pantrix-ui-android`](https://github.com/develappsancho/pantrix-ui-android) (sahibinin kararı, 2026-12-24). Kaynak, sürüm etiketleri, sürüm sayfaları ve paketler orada durur; ayrı bir paket deposu yoktur.

| Yer | Ne için | Komut |
| :--- | :--- | :--- |
| Yerel Maven deposu | Kütüphaneyle aynı makinedeki bir uygulama | `./gradlew publishToMavenLocal` |
| GitHub Pages: `https://develappsancho.github.io/pantrix-ui-android/maven` | Herkes, hesapsız ve anahtarsız | Yayın betiği (5. bölüm) |
| GitHub Packages | Kütüphanelerini oradan okuyan bir ekip | `./gradlew publishAllPublicationsToGitHubPackagesRepository` |

*   **Maven Central'a çıkılmaz** (sahibi, 2026-12-24).
*   **GitHub Packages okumak için de anahtar ister**, depo açık olsa bile: `read:packages` yetkili bir "classic" kişisel erişim anahtarı. Yayımlamak için `write:packages` gerekir. Bir uygulamanın kütüphaneyi hesapsız alabilmesi için aynı paketler GitHub Pages'te de durur (sahibi, 2026-12-24).
*   **GitHub Pages'teki düz bir Maven deposudur:** deponun `gh-pages` dalındaki `maven/` klasörü. Her sürüm öncekilerin yanına eklenir, bir sürüm yaklaşık 11 MB'tır. `mcp` orada yoktur (25 MB; bir uygulamanın bağımlılığı değildir), JAR'ı sürümün sayfasındadır. GitHub bir Pages sitesine 1 GB'lık bir sınır önerir.

## 2. Ne Yayımlanır

Grup `com.pantrixui.android`, artifact'in adı modülün adıdır.

| Artifact | Tür | Ne |
| :--- | :--- | :--- |
| `components` | AAR | Bileşenler; `foundation` ve `annotations`'ı beraberinde getirir |
| `foundation` | AAR | Tema, token'lar, uyarlanan pencere, cihazın hizmetleri |
| `annotations` | AAR | Bileşenleri araçlara anlatan işaretler |
| `material3` | AAR | Material 3 ile köprü |
| `testing` | AAR | Bir uygulamanın testleri için yardımcılar |
| `detekt-rules` | JAR | detekt kuralları |
| `mcp` | JAR, ve `all` sınıflandırıcısıyla kendi başına çalışan JAR | Kodlama asistanlarının belgeleri ve MCP sunucusu |

*   Hepsinin kaynakları yanındadır (`-sources.jar`). AAR'lar release derlemesidir.
*   **Compose'un sürümleri yazılıdır.** Kütüphane Compose'u malzeme listesinin (BOM) sürümleriyle alır; listesi olmayan bir uygulama da derlensin diye her bağımlılık burada çözüldüğü sürümle yayımlanır (`versionMapping`).
*   `POM`: ad, açıklama (modülün `description`'ı), depo, lisans, geliştirici.
*   Eklenti `pantrix.publish`'tir (`build-logic/src/main/kotlin/com/pantrixui/android/plugins/publish/PublishPlugin.kt`); bir modül `alias(libs.plugins.pantrix.publish)` ile yayımlanan bir modül olur.

## 3. Bir Uygulama Nasıl Alır

`settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven("https://develappsancho.github.io/pantrix-ui-android/maven") {
            content { includeGroup("com.pantrixui.android") }
        }
        google()
        mavenCentral()
    }
}
```

GitHub Packages'tan alan bir uygulama `https://maven.pkg.github.com/develappsancho/pantrix-ui-android`'i `credentials(PasswordCredentials::class)` ile yazar. Anahtar uygulamanın dosyalarına değil, `~/.gradle/gradle.properties`'e girer; adları deponun adından gelir (`name = "GitHubPackages"` ise `GitHubPackagesUsername` ve `GitHubPackagesPassword`).

Bağımlılıklar becerinin [kurulum sayfasındadır](../../../ai/skills/pantrix-ui-android/references/setup.md).

## 4. Sürüm

*   Sürüm kökteki `version.properties`'tedir. Bir derleme `-PPANTRIX_VERSION=<sürüm>` ile başka bir sürüm adıyla yayımlayabilir.
*   Demo'nun ve örneklerin sürümü kütüphaneninkidir; Android'in sürüm kodu ondan hesaplanır (1.2.3 → 10203).
*   `./gradlew changeVersion -Ppantrix.release.to=<sürüm>` sürümü her yerde birlikte değiştirir: `version.properties`, iki değişiklik günlüğünün başlığı, README'lerin, rehberlerin ve becerinin kod blokları. Yapılmakta olan bir sürüme (`-SNAPSHOT`) geçerken README'ler ve rehberler son yayımlanan sürümde kalır: depo açıktır ve onları izleyen bir uygulama yayımlanmış bir sürüm almalıdır.

## 5. Bir Sürümü Yayımlamak

Betik [`tooling/release/release.sh`](../../../tooling/release/release.sh)'tir. Commit'i, etiketi ve göndermeyi sahibi yapar; betik kaynağın git'ine yazmaz. Kendi gönderdiği tek dal `gh-pages`'tir, `build/release` altındaki kendi kopyasından.

1.  **Hazırlık:** `tooling/release/release.sh prepare 1.1.0`. Değişen dosyalar okunur; README'nin sürüm tablosuna yeni satır elle eklenir.
2.  **Sahibi:** `[RELEASE][Prepare 1.1.0]` commit'i, `v1.1.0` etiketi, ikisinin gönderilmesi.
3.  **Kuru koşu:** `tooling/release/release.sh publish 1.1.0 --dry-run`. Etiketten önce de koşar: bir sorun çıkarsa etiket geri alınmaz. Her şeyi denetler ve derler, hiçbir şey göndermez; gönderilecekleri yazar.
4.  **Yayın:** `tooling/release/release.sh publish 1.1.0`. Paketler GitHub Packages'a ve `gh-pages` dalına; sürüm sayfası notlarıyla, demo'nun APK'sıyla, MCP sunucusunun JAR'ıyla ve beceriyle GitHub Releases'e gider.
5.  **Sonrası:** `tooling/release/release.sh next 1.2.0-SNAPSHOT` ve sahibinin commit'i.

*   **Betiğin istedikleri:** temiz bir çalışma ağacı, gönderilmiş bir etiket, girişi yapılmış `gh`, GitHub Packages anahtarı, yanında Compose Multiplatform deposu (karşılaştırma denetimleri bir sürümde atlanmaz), demo'nun imza anahtarı.
*   **Demo'nun imzası:** `local.properties`'te `storeFile`, `storePassword`, `keyAlias` ve `keyPassword`. Anahtar da sözleri de depoya girmez. Yoksa APK imzasız çıkar ve betik durur.
*   **GitHub Packages'a çıkan bir sürüm yeniden yazılamaz:** aynı sürümün ikinci yayını 409 ile reddedilir. GitHub Pages'te olan bir sürümü betik yeniden yazmaz. Yarım kalan bir yayın `--only pages,release` gibi kalan parçalarıyla sürer.

## 6. Doğrulama

Depodan bağımsız bir uygulamada denendi (2026-12-24): paketler boş bir Maven deposuna yayımlandı, uygulama yalnızca o depoya, Google'a ve Maven Central'a bakıyordu, Compose'un malzeme listesi yoktu.

| Ne | Sonuç |
| :--- | :--- |
| Uygulamanın derlenmesi, yalnızca `components` ve `activity-compose` ile | Derlendi |
| `testing` ile bir Robolectric testi | Geçti; uygulama modülü `ui-test-manifest`'i `debugImplementation`'da ister ([test rehberi](../testing/TESTING_GUIDE.md), 3.1) |
| `detekt-rules` ile detekt | Koştu |
| R8 ile küçültülmüş release derlemesi, bir telefonda (Galaxy S10e, Android 12) | Açıldı, düğmesi çalıştı; APK 1,02 MB |

1.0.0 yayımlandıktan sonra (2026-12-24):

| Ne | Sonuç |
| :--- | :--- |
| README'deki depo bloğuyla, anahtarsız, yeni bir uygulama | GitHub Pages'ten aldı, derlendi, testi geçti |
| GitHub Packages | Yedi paket de orada ve açık |
| Sürüm sayfasının üç dosyası | İndirilenler gönderilenlerle aynı |

1.1.0 yayımlandıktan sonra (2026-12-30), kuru koşu etiketten önce yapılarak:

| Ne | Sonuç |
| :--- | :--- |
| Pages'in deposuna ikinci bir sürüm | 1.1.0, 1.0.0'ın yanına girdi; `maven-metadata.xml` ikisini de sayıyor. Dosyalar, listede göründükten bir iki dakika sonra gelmeye başladı |
| Anahtarsız, yeni bir uygulama, yalnızca GitHub Pages'e, Google'a ve Maven Central'a bakarak | 1.1.0'ı aldı, derlendi, testi geçti; R8 ile küçültülmüş APK 1,13 MB. Bir cihazda açılmadı |
| GitHub Packages | Yedi paket de orada |
| Sürüm sayfasının üç dosyası | GitHub'ın SHA-256'ları gönderilenlerinkiyle aynı |
| Demo'nun APK'sı | 1.0.0'ınkiyle aynı anahtarla imzalı, sürüm kodu 10100 |

### Doğrulanmayanlar

*   GitHub Packages'tan bir uygulamanın alması: yayın denendi, okuma denenmedi.
*   Demo'nun 1.1.0'ı, telefondaki 1.0.0'ın üstüne: kurulmadı.
