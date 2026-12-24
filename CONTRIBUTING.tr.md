# Pantrix UI Android'e Katkı

English: [CONTRIBUTING.md](./CONTRIBUTING.md)

Bu dosya, bir değişikliğin Pantrix UI Android'e nasıl geldiğini, neyi taşıdığını ve nasıl denetlendiğini söyler.
Kuralları projenin kendisinindir; her değişiklik, kim yazarsa yazsın, onlara uyar.

## Başlamadan önce

- Bir hata ya da bir fikir bir issue'yla başlar: ne görüldüğü ya da istendiği, hangi Android sürümlerinde ve
  cihazlarda, nasıl görüleceği.
- Daha büyük bir değişiklik koddan önce, issue'sunda bir kurgu önerisiyle başlar: yeni bir bileşen, yeni bir modül ya da
  genel API'de bir değişiklik. Öneri, değişikliğin ne için olduğunu, API'sinin bir taslağını ve yerini, tartılan
  seçenekleri ve açık soruları söyler. Kod, öneri üzerinde anlaşılınca gelir.
- Bir açık hiçbir zaman bir issue'da bildirilmez: [SECURITY.tr.md](./SECURITY.tr.md) nasıl bildirileceğini söyler.
- Katılan herkes [davranış kurallarına](./CODE_OF_CONDUCT.tr.md) uyar.

## Kurulum

- JDK 21 ya da üstü, platform 37.2'li Android SDK. Kütüphane API 24 ve üstünde çalışır.
- Yalnızca eşitlik denetimleri için, Pantrix UI'ın Compose Multiplatform kütüphanesi bunun yanında,
  `../pantrix-ui-cmp`'de (`gradle.properties`, `pantrix.cmp.dir`): dosyalarını okurlar. O kütüphane yoksa atlanırlar,
  derleme bunu söyler ve geri kalan her şey olduğu gibi çalışır.
- Gradle sarmalayıcısı (`./gradlew`) kendi Gradle'ını getirir.

## Kütüphanenin ölçüsü

- **Elle yazılır.** Pantrix UI'ın Compose Multiplatform kütüphanesi bunun ölçüsüdür: genel API'si (adlar, parametreler
  ve sıraları, varsayılanlar, dosya adları), KDoc'u, testleri, ekran görüntüleri, token'ları, sözcükleri ve etiketleri.
  Dosyaları hiçbir zaman kopyalanmaz, bir araçla dönüştürülmez.
- **Hiçbir şeyi bir bağımlılık değildir.** O kütüphanenin hiçbir modülü, yayını, aracı ya da testi burada kullanılmaz;
  bu projenin ihtiyacı olanı bu proje yazar. Eşitlik denetimi onun sabitlenen commit'teki dosyalarını okur, başka bir
  şeyini değil.
- **Değişiklikleri bir aşamanın sonunda gelir.** Sabitlenen commit (`gradle/libs.versions.toml`'da `pantrix-cmpCommit`)
  o zaman bilerek ilerletilir; iki commit'in dökümleri arasındaki fark, o aşamanın teslimine giren iştir.

## Kütüphanenin kuralları

- **Kütüphanede Material yok.** detekt'in `NoMaterialImport`'u onun bir import'unu bildirir. Onu kullanan tek modül
  köprüdür, `ui/material3`; başka hiçbir modül ona dayanmaz. Demo da Material kullanmaz.
- **Metin Pantrix'in kendi sarmalayıcılarından geçer**, `BasicText`, `BasicTextField` ya da `BasicSecureTextField`'dan
  değil. detekt'in `NoFoundationPrimitive`'i onları bildirir.
- **`tagKey` bir bileşenin son parametresidir.** Yeni bir genel parametre ya da alan onun hemen önüne girer; ondan sonra
  yalnızca bileşenin çizdiği içerik lambdası gelir, onu da çağrı parantezlerinin dışına yazar. Argümanlarını sırayla
  veren bir çağrı anahtara kadar çalışmayı sürdürür, anahtarı adıyla verir; anahtar almayan bir bildirimde yeni
  parametre sona gelir. detekt'in `TagKeyLast`'ı son olmayan bir anahtarı bildirir.
- **`PantrixStrings` yalnızca sözcük tutar.** Bir ayar bir bileşenin parametresidir; bir sözcük işlevi seçimi alır. Yeni
  bir alanın her yerleşik pakette, İngilizce, Türkçe ve Arapçada, sözcükleri vardır ve `PantrixStringsTest` her birinin
  ne dediğini tutar.
- **Otomasyon etiketleri `Component_key`'dir,** `tagKey`'den, test kapsamıyla nitelenir. Görünen metin hiçbir zaman bir
  etiketin kaynağı değildir.
- **KDoc bir şeyin ne için olduğunu tam cümlelerle söyler,** nasıl çizildiğini değil, ve her parametreyi ve özelliği
  anlatır.
- **Ölçüler ve renkler token'lardan ve stillerden gelir.** Bir bileşenin ölçüleri stilinde ya da kendi geometrisinin
  adlı bir sabitindedir; renkleri temadan ya da kendi renklerinden gelir.
- **Kardeş bileşenlerin ortak kodu** yanlarındaki bir `common` paketine gider.
- **Android'in kendi yolları:** kaynaklar `R`'den; pano, titreşim, dosyalar, sistem ayarları ve katlanma Android'in
  API'leriyle. API 24'ün üstündeki bir API denetimsiz çağrılmaz: Android lint'in `NewApi`'si derlemeyi durdurur.

detekt bu kuralların çoğunu projenin kendi kural takımıyla tutar, `tooling/detekt-rules`. Bir bulgu düzeltilir ya da
durduğu yerde, aynı satırda nedeniyle bastırılır. Taban çizgisi yok.

## Uyumluluk

1.0.0'dan başlayarak kütüphane [Semantic Versioning](https://semver.org/spec/v2.0.0.html)'e uyar ve 1.x içinde bir
uygulamaya, Compose Multiplatform kütüphanesi gibi, şunu söz verir:

- **Kaynak.** Bir sürümle derlenen bir uygulama, sonraki her sürümle olduğu gibi derlenir. Bir çağrının dayandığı bir
  ad, bir parametre, bir tip ya da bir varsayılan yalnızca 2.0.0'da kalkar. Kalkacak olan önce, yerini alanla birlikte,
  kullanımdan kaldırılır.
- **Derlenmiş hâl değil.** Bir sürüme karşı derlenmiş kodun başka bir sürümde koşacağı söz verilmez: yeni bir parametre,
  varsayılanı olsa da, fonksiyonun derlenmiş imzasını değiştirir; yeni bir alan da sınıfın kurucusununkini. Sürümü
  yükselten bir uygulama yeniden derlenir, Gradle bunu kendisi yapar. Pantrix üzerine yazılmış bir kütüphane, koşacağı
  her Pantrix sürümü için kendi sürümünü yayımlar. Derlenmiş hâli değişen genel bildirimleri sürümün notları adlarıyla
  yazar.
- **Otomasyon etiketleri** biçimlerini korur: bir uygulamanın testleri bileşenleri onlarla bulur.
- **Görünüş ve sözler** bir minor sürümde inceltilebilir; değişiklik günlüğü bunu söyler.

Bu yüzden yalnızca derlenmiş hâl için gizli bir aşırı yükleme ya da kurucu yazılmaz. Kaynak sözünü `updateKotlinAbi`
tutar: neyi denetlediğini ve neyi göremediğini
[API izleme rehberi](./docs/guide/api-surface-tracking/API_SURFACE_TRACKING_GUIDE.md) anlatır.

## Yeni bir bileşen

Aynı değişiklikte şunlarla gelir:

- Birincil aşırı yüklemesinde `@PantrixComponent`, iki ya da daha çok `@PantrixExample` ile; bir bileşenin parçası
  bunların yerine `@PantrixComponentPart(of = …)` taşır.
- Testleri ve açık ve koyu ekran görüntüleri, Compose Multiplatform kütüphanesinin aynı sahneye verdiği adla.
- Önizlemeleri, dosyasının yanındaki bir `…Previews.kt`'de: açık temada `…Preview`, koyu temada `…DarkPreview`.
- Rolleri ayırt eden renk testleri: açık tema birkaç role aynı rengi verir, yanlış rolü okuyan kod orada geçer.
- Demo'da bir sayfa, Maestro akışıyla.
- `UntaggedControl`'ün denetimlerinde (`tooling/detekt-rules`) yeri, bir kişinin eylediği bir denetim için, testinde
  bir durumla.
- Becerideki yeri, `ai/skills/pantrix-ui-android`, neyin ne için kullanılacağını söylediği yerde.

## Demo

- **Bir sayfa**,
  [`DemoComponent`](./app/src/main/kotlin/com/pantrixui/android/demo/navigation/DemoComponent.kt)'te bir satır ve
  [`samples/`](./app/src/main/kotlin/com/pantrixui/android/demo/samples)'ta bir dosyadır:
  - KDoc'u özet ve `- **Özellik.**` satırları olan bir nesnede `@DemoPage(component, api = […])`;
  - gösterildikleri sırayla her örnek composable'da `@DemoExample(component, title, uses = […], windowed = …,
    folds = …)`.

  Yapı kataloğu demo derlenmeden önce onlardan yazar; `./gradlew :app:generateDemoCatalog` yalnızca onu yazar.
- **Bir örneğin kodunda her genel ad.** Yeni bir genel fonksiyon, sınıf ya da aşırı yükleme en az bir örnekte çağrılır;
  yalnızca KDoc'unda anılmaz. `api`'de bir uzantı alıcısıyla yazılır: `"Modifier.clearFocusOnTap"`.
- **İki dil:**
  - Demo'nun metinleri Türkçe yazılır; İngilizceleri `app/src/main/translations/en`'dedir.
  - Kütüphanenin KDoc'u API sekmelerinde gösterilir; Türkçesi `app/src/main/translations/tr`'dedir.
  - Bir değişiklikten sonra eksik girişler `app/build/reports/demoCatalog/translations` altında listelenir;
    `DemoCatalogTest` ikisi de dolana dek düşer.
- **Her sayfa iki dilde:** `DemoPagesTest` her birini çizer.
- **Her sayfanın bir Maestro akışı vardır**, `app/maestro/flows/<bölüm>/<sayfa>.yaml`: sayfayı bağlantısıyla,
  `pantrixui-android://page/<anahtar>`, açar, her örneğin kartına sayfadaki sırayla uğrar, kodunu açar ve en az birinde
  bileşenin asıl davranışını sınar. `MaestroFlowsTest` bir sayfanın ya da bir örneğin akışı yokken düşer.

## Bir pull request açmadan önce

Değişikliğin etkileyebileceğini koşturun; pull request'te neyin doğrulandığını, hangi cihazlarda, neyin doğrulanmadığını
söyleyin.

- **Hepsi:** `./gradlew build`: derleme, testler, Android lint (uyarılar hata sayılır), detekt, ktlint, `checkKotlinAbi`
  ve `checkParity`.
- **Biçim ve statik analiz:** `./gradlew detekt lintKotlin`. `tooling/detekt-rules`'ta bir değişiklikten sonra detekt'i
  `--no-daemon` ile koşturun; sıcak bir daemon eski kuralları tutmasın.
- **Genel API:** genel bir bildirim değiştiyse `./gradlew checkKotlinAbi`; `./gradlew updateKotlinAbi` yalnızca değişiklik
  isteniyorsa, yeniden yazılan `api/<modül>.api` aynı değişiklikte.
  - `updateKotlinAbi` önce yeni bir parametrenin `tagKey`'in hemen önüne, anahtar almayan bir bildirimde sona gittiğini
    denetler (`checkParameterOrder`): yerini aldığı dökümün her fonksiyonunun, parametreleriyle başlayan ya da onları
    anahtarının hemen önünde yenileriyle birlikte alan bir karşılığı hâlâ vardır. Bir fonksiyonun anahtarını nerede
    aldığı modülün kaynaklarından okunur, çünkü döküm parametrelerin adını yazmaz. İstenen bir kırılma
    `-Ppantrix.abi.acceptBreakingSignatures=true` ile kabul edilir.
- **Eşitlik:** `./gradlew checkParity`. İstenen bir fark modülün `parity/known-differences.txt`'sinde nedeniyle bir satır
  alır; biten bir paket `parity/complete.txt`'de satırını alır. Token'ları aynı commit'teki tasarım sisteminin
  `tokens.json`'una `:ui:foundation`'ın testlerindeki `DesignTokensTest` bağlar.
- **Paket boyutu:** bir kütüphane modülü değiştiyse `./gradlew checkBundleSize`: her modülün release AAR'ını kendi
  `size-budget.txt`'sindeki bütçeyle tartar. `build`'in parçası değildir; pull request her modülün ne kadar büyüdüğünü
  söyler. Bir bütçeyi `updateBundleSize` ile yükseltmek sahibinin kararıdır; yeni `size-budget.txt` o zaman aynı
  değişikliğe girer.
- **Kapsama:** kütüphane kodu değiştiyse `./gradlew :koverVerify :updateLineCoverage`: birleşik modüllerin satır
  kapsaması en az yüzde 94'te tutulur, ve yeniden yazılan `line-coverage.txt`, demo'nun genel bakışının gösterdiği
  sayı, aynı değişikliğe girer. İkisi de `build`'in parçası değildir.
- **Demo:** demo değiştiyse `./gradlew :app:testDebugUnitTest`.
- **Maestro:** değişikliğin eriştiği akışlar, Android emülatöründe:
  `./gradlew :app:maestroTest -Pmaestro.flows=flows/form/checkbox.yaml -Pmaestro.device=<seri>`.
  - Yeni ya da değişen bir sayfa: onun akışı. Birkaç bileşenin paylaştığı bir parça: onların bölümleri
    (`-Pmaestro.flows=flows/form,flows/date`). Demo'nun kabuğu: `flows/shell`.
  - Bir sürümden önce ve Compose'un yükseltilmesiyle: bütün takım.
  - Katlanabilirin akışları, `flows/fold`, açık bir katlanabilirde ve yalnızca istendiklerinde koşar.
- **Örnekler:** bir örnek ya da köprü değiştiyse `./gradlew :samples:pantrix-analytics:shared:testDebugUnitTest` ve
  `./gradlew :samples:pantrix-material3:shared:testDebugUnitTest`.
- **Yapının kodu ve kurallar:** `./gradlew :build-logic:test :tooling:detekt-rules:test`.
- **Kodlama asistanlarının belgeleri ve MCP sunucusu:** kütüphanenin genel API'si, bir bileşenin işaretleri, demo,
  `ai/skills`'teki beceri, README'nin ilk örneği, `docs`'taki bir rehber, sunucu ya da bağımlılıkları değişince
  `./gradlew :ai:mcp:test`. Derlemeleri hiçbir sayfanın belgelemediği bir bileşende, kütüphaneyi olmadığı gibi anan bir
  örnekte ya da becerede, İngilizcesi olmayan bir demo metninde, İngilizcesi olmayan ya da İngilizcesi Türkçesinden
  ayrılmış, uygulamalar için bir rehberde ve sunucunun jar'ının paketlediği, lisans bildiriminin listelemediği bir
  modülde durur ([kodlama asistanları rehberi](./docs/guide/ai/AI_GUIDE.md)).
  - Becerinin kodundaki kütüphanenin her adı orada import edilir.
  - Uygulamalar için yeni bir rehber `ai/mcp`'nin `PantrixToolsTest`'indeki `GUIDES`'i artırır.
- **Cihazda:** görülen ya da dokunulan bir değişiklik Android emülatöründe denenir.

## Açık maddeler

- Bir değişiklik sırasında göze çarpan ve onun dışında kalan şey, bir hata, bir risk, bir tutarsızlık, denetlenemeyen
  bir şey, [docs/OPEN_ITEMS.md](./docs/OPEN_ITEMS.md)'de başlığının altına girer: nerede olduğu, ne olduğu ve önerilen
  düzeltme. Pull request onu anar.
- Değişikliğin içindeki küçük bir şey onun yerine o değişiklikte düzeltilir.
- Kapanan bir madde işaretlenir ve neyle kapandığıyla tarihlenir; hiçbir zaman silinmez.

## Değişiklik günlüğü

[CHANGELOG.md](./CHANGELOG.md) ve Türkçe kopyası [CHANGELOG.tr.md](./CHANGELOG.tr.md), kütüphaneyi kullanan biri için
neyin değiştiğini söyler.

- **Neyin satır aldığı:** kütüphanenin bir kullanıcısının görebileceği bir değişiklik, aynı commit'te `Unreleased`
  altında bir satır alır: yeni ya da değişen bir genel API, davranışta ya da görünüşte bir değişiklik, bir kullanıcının
  fark edeceği bir düzeltme. Yalnızca yapı mantığı, testler, demo ve belgeler satır almaz.
- **Nereye:** satır türünün bölümüne gider: `Added`, `Changed`, `Deprecated`, `Removed`, `Fixed` ya da `Security`.
- **Nasıl:** ilgili genel API'yi anar ve kullanıcı için neyin değiştiğini bir cümleyle söyler. Bir çağrıyı ya da bir
  davranışı kıran bir değişiklik **Kıran:** ile başlar.
- **İki dosya:** aynı satır Türkçe kopyaya, kendi bölümüne gider.
- **Henüz yayımlanmamış bir satır** güncel tutulur: `Unreleased` altındaki bir satırın saydığı değişirse, `Changed` ya da
  `Removed` altına yeni bir satır eklenmez, o satır güncellenir.

## Commit'ler

Bir commit mesajı tek satırdır, `[TYPE][Summary]`, başka hiçbir şey değil: gövde ve imza yok.

| Tür | Ne için |
| :--- | :--- |
| `DEV` | Yeni ya da değişen davranış: özellikler, API, yeniden düzenlemeler, yapı mantığı, bağımlılıklar, araçlar, demo |
| `FIX` | Yanlış olup şimdi doğru olan davranış |
| `TEST` | Yalnızca testler ve koştukları kurulum |
| `DOCS` | Yalnızca belgeler |
| `CI` | Yalnızca CI hizmetinin koşturdukları |
| `RELEASE` | Bir sürümü hazırlamak ya da işaretlemek |

- Karışık bir commit ana amacının türünü alır; bir kerede teslim edilen iş tek mesajlı tek bir commit'tir.
- Özet İngilizcedir, emir kipindedir ve büyük harfle başlayan bir fiille başlar; bileşenleri ve API'leri genel adlarıyla
  anar; birkaç değişiklik, her biri kendi fiiliyle, virgüllerle ve sonuncusundan önce `and` ile sıralanır. Nokta almaz.

## Diller

- **Kod, KDoc ve commit mesajları** İngilizcedir.
- **Kökteki dosyalar** (bu dosya, README, değişiklik günlüğü, güvenlik politikası ve davranış kuralları) İngilizcedir,
  her birinin yanında bir Türkçe kopyası vardır (`*.tr.md`); ikisi birlikte değiştirilir.
- **`docs/`'taki kurgu ve açık maddeler** Türkçedir.
- **Demo'nun metinleri**, sayfalarının KDoc'u da, Türkçe yazılır; İngilizceleri çeviri dosyalarındadır.
- **Rehberler** Türkçe yazılır, her biri `docs/guide/` altında anahtarıyla adlandırılan kendi klasöründe
  (`docs/guide/date-time/DATE_TIME_GUIDE.md`). Uygulamalar için bir rehberin İngilizcesi yanındadır
  (`DATE_TIME_GUIDE.en.md`) ve ikisi birlikte değiştirilir:
  - Her biri öbürüne başlıktan sonraki üçüncü satırında bağlanır.
  - İngilizce Türkçenin biçimindedir: numaralarıyla aynı başlıklar, aynı tablolar ve kod blokları, aynı liste öğeleri
    ve resimler.
  - Yalnızca deponun kendi derlenmesi üstüne rehberler Türkçe kalır ve `generateAiDocs` onları adlarıyla bilir:
    `AiDocsPlugin`'deki `REPOSITORY_GUIDES`.
  - Yeni bir rehber `README.md`'deki rehberler listesinde bir satır alır.

## Lisans

Pantrix UI Android [Apache License 2.0](./LICENSE) ile lisanslanır. Bir katkı aynı lisansla yapılır: imzalanacak ayrı bir
sözleşme ve commit'lerde bir onay satırı yoktur.
