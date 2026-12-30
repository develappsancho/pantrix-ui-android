# 📌 Açık Maddeler

Bu belge, geliştirme sırasında göze çarpan ama o an dokunulmayan maddeleri tutar: bir hata, bir risk, bir tutarsızlık,
yarım kalan ya da doğrulanamayan bir şey.

*   **Nasıl tutulur:** göze çarpan her madde, fark edildiği anda başlığının altına girer: nerede olduğu, ne olduğu ve
    önerilen düzeltme. Kapanan madde silinmez: işaretlenir ve ne zaman, neyle kapandığı yanına yazılır.
*   **İşaretler:** `[ ]` açık, `[x]` tamamlandı.

## 1. Yapı ve Araçlar

*   [ ] **Kotlin'in ABI denetimi AGP 9'un yerleşik Kotlin'iyle bir Android kütüphanesini görmüyor (2026-11-05).**
    *   Nerede: `build-logic/.../abi/AbiTasks.kt`.
    *   Ne: Kotlin 2.4.21'in `abiValidation()`'ı bir modülün sınıflarını Kotlin'in derlemelerinden bulur (Android için
        `release` adlı derlemeyi arar). AGP 9'un yerleşik Kotlin'i bu derlemeleri kurmaz: döküm boş kalır,
        `updateKotlinAbi` de değeri olmayan bir girdide durur. Bu yüzden `build-logic` dökümü kendisi yazar: sınıfları
        AGP'nin `release` değişkesinden alır, Kotlin'in ABI araçlarını (`org.jetbrains.kotlin:abi-tools`) ayrı bir sınıf
        yüklecisinde çalıştırır. Döküm biçimi Kotlin'in ABI denetimininkiyle, bugünkü kütüphanenin Android dökümleriyle
        aynıdır.
    *   Öneri: Kotlin her yükseltildiğinde `abiValidation()` yeniden denenir; yerleşik Kotlin'i gördüğü gün kendi görevler
        bırakılır, görev adları (`checkKotlinAbi`, `updateKotlinAbi`) aynı kaldığı için komutlar değişmez.
    *   Yeniden denendi (2026-12-24, Kotlin 2.5.0 ve 2.5.20-Beta1, projenin ayrı bir kopyasında, `ui/annotations`):
        ikisi de modülü görmüyor. Görev artık düşmüyor, hiçbir şey söylemeden boş bir döküm yazıyor: olduğu gibi
        kullanılsaydı bozulan bir API'yi geçirirdi. Kendi görevlerimiz kalıyor; sıradaki deneme 2.5.20 çıkınca.
*   [x] **Kapsamanın alt sınırı yok (2026-11-05).** Kover modüllerde ve kökte kurulu, ama ölçülecek kod yok: alt sınır
    (bugünkü kütüphanede %95) 12.3'te, ilk kodla birlikte kurulur. Sınırın kaç olacağı sahibinin kararı.
    *   12.3'te ölçülen (2026-11-05): `:ui:foundation` satırların %94,2'si (3957/4201), dalların %78,8'i. En düşükleri
        `token/style` %26, `theme/preset` %33, `analytics` %33, `token/shape` %62: bugünkü kütüphanede bunları
        bileşenlerin testleri kapsıyor, 12.4'te gelirler.
    *   Tamamlandı (2026-11-05): sahibinin kararıyla yüzde 94 (`KoverSetupPlugin.MIN_LINE_COVERAGE`), birleşik raporda
        `./gradlew :koverVerify`, bugünkü kütüphanedeki gibi elle koşulur. O gün birleşik rapor %94,19.
*   [x] **Paket boyutu denetimi yok (2026-11-05).** Bugünkü kütüphanenin `checkBundleSize`'ının karşılığı (her modülün
    AAR'ı bir bütçeyle) 12.3'te, tartılacak ilk kodla gelir.
    *   Tamamlandı (2026-11-05, 12.3): `build-logic/.../size/` (`checkBundleSize`, `updateBundleSize`), her kütüphane
        modülünün release AAR'ını `size-budget.txt`'sindeki bütçeyle tartıyor; bugünkü kütüphanedeki gibi `check`'in
        parçası değil. İlk bütçeler yazıldı: foundation 730,3 KB'a 803,3 KB, annotations 3,6 KB'a 3,9 KB, boş üç modül
        0,8–0,9 KB (12.4'te bileşenlerle yükselecek).
*   [x] **`updateKotlinAbi`'den önce parametre sırası denetimi yok (2026-11-05).** Bugünkü kütüphane bir döküm
    güncellenmeden önce sırayla verilen çağrıları kıran bir imzayı yakalar (`checkParameterOrder`). Burada izlenen
    API'yi eşitlik denetimi tutar; yalnızca bu kütüphaneye özgü bir API için gereken bu denetim 12.3'te yazılır.
    *   Tamamlandı (2026-11-05, 12.3): `build-logic/.../abi/CheckParameterOrderTask.kt` ve `DumpedFunction.kt`;
        `updateKotlinAbi` önce onu koşturuyor, istenen kırılma `-Ppantrix.abi.acceptBreakingSignatures=true` ile.
        Testleri `ParameterOrderTest`.
*   [x] **Bileşenler `navigationevent` 1.2.0'ı istiyor, etkinlik 1.1.0 getiriyor (2026-11-26, 3. aşama).**
    *   Nerede: `gradle/libs.versions.toml` (`navigationevent-compose`), `ui/components/build.gradle.kts`.
    *   Ne: bölmelerin ve sayfaların geri hareketi (`NavigationBackHandler`, `LocalNavigationEventDispatcherOwner`)
        1.2.0'ın API'si; `activity-compose` 1.1.0'ı getiriyor. Kütüphaneyi alan bir uygulamanın `navigationevent`'i
        böylece 1.2.0'a çıkıyor. Bugünkü kütüphane de aynı sürümü istiyor.
    *   Öneri: değişiklik günlüğü bunu söylüyor; etkinlik 1.2.0'ı getirdiğinde bağımlılık sürümü onunla eşitlenir.
    *   Kapandı (2026-12-24): 1.2.0 kalıyor. Beklenecek bir şey yok: etkinliğin 1.14.0-alpha03'ü bile 1.0.0 istiyor,
        1.1.0'ı Compose UI getiriyor. Kütüphane 1.1.1 ile de derleniyor ve geri hareketinin 206 testi geçiyor, ama 1.2.0
        kararlı (Ekim 2026), en düşük Android'i bizimkiyle aynı (API 24) ve kaldırılmış bir girdiye gelen olayı yok
        sayıyor; 1.1 orada `IllegalStateException` atar.

*   [x] **Compose 1.13'ün kullanımdan kaldırdığı API'ler sürüm derlemesinde uyarı veriyor (2026-11-26, 12.5'te
    görüldü).**
    *   Nerede: metin alanları (`inputs/textfield/TextField.kt`, `TextFit.kt`, `textarea`, `filledtextarea`,
        `filledtextfield`, `autoresizetextfield`, `filledautoresizetextfield`): `VisualTransformation`,
        `PasswordVisualTransformation`, `TransformedText` ve değer alan `BasicTextField`; `navigation/sidebar/Sidebar.kt`:
        `String.toUpperCase(LocaleList)`; `ui/testing`'in `TestClipboard.kt`'si: `NativeClipboard`.
    *   Ne: Compose 1.13 bunları kullanımdan kaldırdı; bugünkü kütüphane 1.12'de, orada uyarı yok. Hata vermiyorlar,
        yalnızca `compileReleaseKotlin`'de (ABI dökümü, paket boyutu) görünüyorlar.
    *   Öneri: metin alanlarının görünüşünü `OutputTransformation`'a, şifreyi `BasicSecureTextField`'a taşımak (bugünkü
        kütüphane Compose'u yükseltince aynı işi yapacak); `toUpperCase`'i bir `Locale` alan `uppercase`'le, panoyu
        `android.content.ClipboardManager`'la yazmak.
    *   Kısmen kapandı (2026-12-22, 0.4.0'a geçiş): `visualTransformation` alan aşırı yüklemeler yazılmıyor, alanlar
        `outputTransformation` alıyor, şifre alanının noktaları da onunla çiziliyor. Kalanlar: tek satırlı bir alanın
        satır sonlarını boşluk olarak çizen `OnOneLine` (`inputs/textfield/TextField.kt`), `Sidebar.kt`'nin
        `toUpperCase(LocaleList)`'i ve `TestClipboard.kt`'nin `NativeClipboard`'ı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): `toUpperCase(LocaleList)` yerine `uppercase`, `NativeClipboard` yerine
        `android.content.ClipboardManager` yazıldı. Tek satırlı bir değer alanının satır sonlarını boşluk olarak çizen
        `OnOneLine` kalıyor: Compose'un değer alan `BasicTextField`'ının başka bir yolu yok, 1.0.0'da bugünkü
        kütüphanede de aynısı var. Uyarısı gerekçesiyle bastırıldı.

*   [x] **Değişiklik günlüğünde detekt kuralları yok (2026-11-27).**
    *   Nerede: `CHANGELOG.md` ve `CHANGELOG.tr.md`'nin `Unreleased`'ı.
    *   Ne: README `com.pantrixui.android:detekt-rules`'u yayımlanan bir modül olarak sayıyor; günlük annotations,
        foundation, components, material3, testing ve (12.7'de) mcp'yi anlatıyor, detekt kurallarını anmıyor.
    *   Öneri: `Unreleased`'a bir `#### detekt rules` bölümü: `PantrixUIRule`'un kuralları ve bir uygulamanın uydukları.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): iki günlükte `Detekt kuralları` bölümü: bir uygulamada açık gelen üç
        kural ve açılmadıkça kapalı duranlar.
*   [x] **Adaptive kuralların görseli taşınmadı (2026-11-27).**
    *   Nerede: `docs/guide/adaptive/adaptive-rules.md`.
    *   Ne: Compose Multiplatform kütüphanesinin kuralları bir görselle (`adaptive-rules.png`, kaynağı
        `adaptive-rules.html`) özetleniyor; o görsel dört platformu anlatıyordu. 12.7'de kurallar Android için yeniden
        yazıldı, görsel ve kaynağı taşınmadı.
    *   Öneri: HTML'i Android'in kurallarıyla yeniden yazıp görseli aynı yolla üretmek; sahibinin kararı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): görsel Android'in kurallarıyla Türkçe ve İngilizce yapıldı
        (`docs/guide/adaptive-rules/adaptive-rules.png` ve `.en.png`, kaynakları yanlarındaki HTML). Kurallar bugünkü
        kütüphanedeki gibi kendi klasörüne geçti ve İngilizcesi yazıldı.

## 2. Eşitlik

*   [x] **Ekran görüntülerinin ve token'ların karşılaştırması henüz yok (2026-11-05).** Kurgunun 6. bölümündeki iki
    karşılaştırma, bugünkü kütüphanenin Android görüntüleriyle ve tasarım sisteminin `tokens.json`'uyla, 12.3'te ilk
    token'lar ve ilk sahnelerle yazılır. Bugün yalnızca ABI karşılaştırılıyor.
    *   Token'lar tamamlandı (2026-11-05, 12.3): `pantrix.parity.tokens` dosyayı izlenen commit'ten build'e yazıyor,
        `:ui:foundation`'ın `DesignTokensTest`'i renkleri, paletleri, tipografiyi, aralığı, köşeyi, yükseltiyi, gölgeyi,
        yoğunluğu, süreleri ve eğrileri karşılaştırıyor (11 test; üç değer bozulunca üç test düşüyor, denendi).
    *   Ekran görüntüleri açık: bugünkü kütüphanenin foundation'ında görüntü yok (`ui/foundation/screenshots`'ın iki
        klasörü boş), ilk sahneler 12.4'te bileşenlerle gelir.
    *   Tamamlandı (2026-11-05, 12.4'ün 1. aşaması): `checkImageParity` (`build-logic/.../parity/ImageParity.kt`,
        `CheckImageParityTask.kt`, testleri `ImageParityTest`), `check`'in parçası. Modülün `screenshots/`'taki her
        görüntüsünü bugünkü kütüphanenin aynı adlı Android görüntüsüyle (`ui/<modül>/screenshots/androidHostTest`,
        izlenen commit'ten `git show` ile) piksel piksel karşılaştırıyor; fark, `parity/known-image-differences.txt`
        gerekçesiyle söylemiyorsa düşürüyor. Aşamanın 23 sahnesinin 46 görüntüsü piksel piksel aynı, dosya yok.
*   [x] **Görüntü denetimi, bugünkü kütüphanede olup burada olmayan bir sahneyi görmüyor (2026-11-25).**
    *   Nerede: `build-logic/.../parity/CheckImageParityTask.kt`.
    *   Ne: denetim bu modülün görüntülerinden yola çıkıyor; bitmiş bir paketin bileşeninin sahnesi burada hiç yoksa
        (0.2.1'le gelen `PantrixKeycaps`'inki yazılmasaydı) bir şey söylemiyor. Önizlemeleri `ComponentPreviewsTest`,
        ABI'yi `checkParity` tutuyor; sahneyi tutan yok.
    *   Öneri: denetim, izlenen commit'in Android görüntülerinden adı `Pantrix<Ad>` olup ABI dökümünde `Pantrix<Ad>`
        fonksiyonu `parity/complete.txt`'deki bir pakette duranları da okusun; burada karşılığı olmayan her biri bir
        bulgu olsun.
    *   Örnek (2026-11-26, 3. aşama): bugünkü kütüphanenin `PantrixNavigationBarUpright`'ı burada yok, çünkü dikey bar
        düştü (bilinen farklar); denetim bunu da kendiliğinden söylemezdi.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): `checkImageParity` artık öteki kütüphanenin Android görüntülerinden
        burada karşılığı olmayanları da bulgu sayıyor (`ImageDifference.NotHere`). Bilerek olmayan
        `PantrixNavigationBarUpright` nedeniyle `known-image-differences.txt`'de.
*   [x] **İki sahne, 5. aşamanın bileşenlerinin yerine bir benzerini çiziyor (2026-11-26, 3. aşama).** Kapandı
    (2026-11-26, 5. aşama): iki sahne ve durum çubuğunun önizlemesi asıl `PantrixListItem` ve `PantrixTag`'i çiziyor;
    dört görüntü bugünkülerle piksel piksel aynı, `parity/known-image-differences.txt`'in iki satırı silindi.
    *   Nerede: `ui/components/src/test/.../screenshot/OverlayScenes.kt` (`ModalScene`, `ModalRow`) ve
        `ContainerScenes.kt` (`StatusBarSample`); `parity/known-image-differences.txt`'in iki satırı.
    *   Ne: bugünkü kütüphanenin kipli pencere sahnesi `PantrixListItem`, durum çubuğu sahnesi `PantrixTag` çiziyor;
        ikisi de veri bileşenleri. Burada yerlerinde bir ikonla bir ad ve başarı renginde bir sözcük duruyor, iki
        görüntü bu yüzden farklı. Durum çubuğunun önizlemesi de aynı yer tutucuyu kullanıyor.
    *   Öneri: 5. aşama iki sahneyi ve önizlemeyi asıl bileşenlere döndürür; görüntüler aynı olunca iki satır bayatlar
        ve denetim onları sildirir.

## 3. Temel

*   [x] **Sistem ayarları değişince okunmuyor (2026-11-05).**
    *   Nerede: `ui/foundation/.../platform/PlatformDetection.kt` (`systemIsInHighContrast`, `systemReduceMotion`,
        `systemDifferentiatesWithoutColor`), onları okuyan `rememberPantrixPlatform` ve temanın hareketi; bugünkü
        kütüphanenin `PlatformDetection.android.kt`'si de aynı.
    *   Ne: üçü de ayarı (`Settings.Secure`, `Settings.Global`) bileşim sırasında bir kez okur ve değişimini izlemez.
        Uygulama açıkken "yüksek karşıtlıklı metin" ya da animasyon ölçeği değişirse halka ve hareket, ekran yeniden
        kurulana dek eskisi gibi kalır: bu ayarlar bir yapılandırma değişikliği doğurmaz. Emülatörde halkanın 3 dp'ye
        kalınlaştığı ancak uygulama yeniden açılınca görüldü; açıkken değiştirmek denenmedi.
    *   Öneri: bir `ContentObserver` ile ayarın adresini (`Settings.Secure.getUriFor`) izleyip değeri bir duruma koymak,
        iki kütüphanede birlikte; ya da rehberde yeniden açılınca geçerli olduğunu söylemek. Sahibinin kararı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): üç ayar bir `ContentObserver` ile izleniyor (1.0.0'da iki kütüphanede
        birlikte); `SystemSettingsTest`.
*   [x] **KDoc'taki rehber başvuruları bu projede yok (2026-11-05).** Kapandı (2026-11-27, 12.7): 26'sı uygulamalar
    için, 6'sı deponun kendisi için 32 rehber `docs/guide/` altında yazıldı; kodun ve demo'nun andığı her rehber var.
    *   Nerede: foundation'ın KDoc'u, bugünkü kütüphanenin rehberlerine (`docs/guide/<anahtar>/…`) başvuruyor.
    *   Ne: rehberler 12.7'de bu projeye gelir; o zamana dek başvurular burada var olmayan dosyaları gösteriyor.
    *   Öneri: 12.7'de rehberler yazılırken başvurular onlara bağlanır, olmayan bir rehber kalmaz.
    *   12.6'da görülen (2026-11-27): başvurular foundation'la sınırlı değil. Bileşenlerde `DatePicker.kt` ve
        `TimePicker.kt`, köprüde `MaterialThemes.kt`, demo'da `AnalyticsSamples.kt` ve `AnalyticsConnectorSamples.kt`
        da bir rehber adlıyor; demo'nun API sekmelerinin Türkçesi de (`app/src/main/translations/tr/…`) onları
        taşıyor. 12.7'de hepsi birlikte bağlanır.
*   [x] **Robolectric'te bir durum değişikliği, saat ilerletilince duyurulmuyor (2026-11-05).** Kapandı (2026-11-27,
    12.7): test rehberi (`docs/guide/testing/TESTING_GUIDE.md`, 3.5 ve 7) `advanceTimeBy` ile `advanceTimeByFrame`'i ve
    tutulan saatin tuzağını yazdı.
    *   Nerede: foundation'ın testleri (`src/test/.../TestClock.kt`), ileride `ui/testing`'in uygulamalar için saat
        yardımcıları.
    *   Ne: testin değiştirdiği bir durumu Compose, ana döngüye koyduğu bir iletiyle duyurur; Robolectric o iletiyi ancak
        döngü boşaltılınca koşturur. `mainClock.advanceTimeBy` döngüyü boşaltmadığından kareler hiçbir şey değişmemiş
        gibi çizilir. Bugünkü kütüphanenin masaüstündeki testlerinde bu yok. Tanılamanın yedi testi bu yüzden
        düşüyordu; `advanceTimeBy` ve `advanceTimeByFrame` yardımcıları önce `Snapshot.sendApplyNotifications()` diyor.
        Ayrıca saat, adımın tam sonuna düşen işi koşturmuyor (gün dönümü testi bir saniye fazla ilerletiyor).
    *   Öneri: `ui/testing` yazılırken uygulamaların testlerine aynı yardımcı verilir ve test rehberine yazılır.
    *   Kısmen (2026-11-05, 12.4'ün 1. aşaması): `ui/testing`'in herkese açık `advanceTimeBy` ve `advanceTimeByFrame`'i
        (`MainClock.kt`) uygulamalara verildi; bileşenlerin testleri `mainClock`'un yerine onları kullanıyor. Test
        rehberi 12.7'de yazılır; madde o gün kapanır.

## 4. Bileşenler

*   [x] **Sonraki aşamaların bileşenlerini kullanan testler bekliyor (2026-11-05).** Kapandı (2026-11-26, 5. aşama):
    `PointerOverTest`'in sayfalaması, `IntrinsicHeightTest`'in liste satırı ve `TypedTextIsNeverReportedTest`'in JSON
    görünümü geldi; bekleyen test kalmadı.
    *   Nerede: bugünkü kütüphanenin `ui/components/src/commonTest`'i; bu projenin `ui/components/src/test`'i.
    *   Ne: 1. aşamada bugünkü kütüphanenin `common`, `container.surface` ve `elements` testlerinin hepsi geldi; birkaç
        test ise henüz yazılmamış bileşenlerle birlikte sınıyor ve dosyasının o testleri sonraya kaldı:
        *   bütünüyle: `PointerOverTest` (kart, sekmeler, sayfalama);
        *   `IntrinsicHeightTest`'in liste satırı; `TypedTextIsNeverReportedTest`'in tarih ve saat alanları,
            seçicileri, komut paleti, esnek tarih seçicisi ve JSON görünümü;
        *   `BadgeColorsTest`'in sekmedeki rozeti, `ContentColorTest`'in karttaki ikonu, `TextColorTest`'in dokuz
            testinden beşi (kart, iskele, sekmeler);
        *   `FocusRingColorTest`'in kenar çubuğu, menü ve kendi dolgusu olan denetim testleri, `STANDING`'in kart,
            sekme ve katlanan iz örnekleri;
        *   ekran görüntülerinde `LinesOnAFillScene` (kart, sekmeler, menü).
    *   Öneri: her aşama, getirdiği bileşenlerin kullandığı bu parçaları da getirir; sonuncusu kapanınca madde kapanır.
    *   Kısmen (2026-11-25, 2. aşama): metin alanlarını bekleyen parçalar geldi: `IntrinsicHeightTest` liste satırı
        dışında, `TypedTextIsNeverReportedTest`'in altı alanı, `ComponentDiagnosticsTest`'in iki testi,
        `EdgeOfNoWidthTest`'in metin alanı, `TextSpansTest`'in alandaki vurgusu ve `TextColorTest`'in iki testi.
    *   Kısmen (2026-11-26, 3. aşama): kapları, gezinmeyi ve katmanları bekleyenler geldi: `PointerOverTest` sayfalama
        dışında, `BadgeColorsTest`'in sekmedeki rozeti, `ContentColorTest`'in karttaki ikonu, `TextColorTest`'in kalan
        beş testi, `FocusRingColorTest`'in kenar çubuğu, menü ve kendi dolgusu olan denetim testleri ile `STANDING`'in
        kart, sekme ve katlanan iz örnekleri, `TypedTextIsNeverReportedTest`'in seçimi, çoklu seçimi ve komut paleti,
        `LinesOnAFillScene` (görüntüleri bugünkülerle piksel piksel aynı). Kalanlar: `PointerOverTest`'in sayfalaması,
        `IntrinsicHeightTest`'in liste satırı ve `TypedTextIsNeverReportedTest`'in JSON görünümü (5. aşama); aynı
        testin tarih ve saat alanları ile esnek tarih seçicisi ve bütünüyle `OverlayPresentationTest` (tarih alanını
        katmanlarda sunar; 4. aşama).
    *   Kısmen (2026-11-26, 4. aşama): tarihleri bekleyenler geldi: `TypedTextIsNeverReportedTest`'in dört tarih ve
        saat alanı ile esnek tarih seçicisi ve bütünüyle `OverlayPresentationTest`. Kalanlar 5. aşamanın:
        `PointerOverTest`'in sayfalaması, `IntrinsicHeightTest`'in liste satırı ve `TypedTextIsNeverReportedTest`'in
        JSON görünümü.
*   [x] **0.2.1'in 1. aşamaya getirdiği iç parçaların bir kısmı, onları kullanan bileşenlerle gelir (2026-11-25).**
    Kapandı (2026-11-26, 3. aşama): `common/PressReach.kt` ve iki düğmenin `inner`'ı durum çubuğuyla yazıldı. Maddenin
    "`inner`'ı araç çubuğu kullanır" sözü yanlıştı: ikisini de durum çubuğu kullanıyor. Basılabilen etiket (5. aşama)
    `PressReach`'i hazır bulacak.
    *   Nerede: bugünkü kütüphanenin `components/common/PressReach.kt`'si; `LabelledButton`'ın ve `IconOnlyButton`'ın
        `inner` parametresi (`elements/button`, `elements/iconbutton`).
    *   Ne: ikisi de 1. aşamanın paketlerinde, ama onları yalnızca sonraki aşamaların bileşenleri kullanıyor:
        `PressReach`'i durum çubuğu (3. aşama) ve basılabilen etiket (5. aşama), `inner`'ı araç çubuğu (3. aşama).
        Kullanılmayan iç kod olarak şimdi yazılmadılar.
    *   Öneri: 3. ve 5. aşama onları bileşenleriyle birlikte yazar; sonuncusu gelince madde kapanır.
*   [x] **Bileşenlerin ve `ui/testing`'in boyut bütçesi boş modülünki (2026-11-05).** Kapandı (2026-11-05): sahibinin
    kararıyla `updateBundleSize`, bileşenler 835113 bayt, `ui/testing` 34111 bayt; `e98927a`'yla girdi.
    *   Nerede: `ui/components/size-budget.txt`, `ui/testing/size-budget.txt`.
    *   Ne: `checkBundleSize` iki modülde düşüyor: bileşenler 741,3 KB (bütçe 0,8 KB), `ui/testing` 30,3 KB (0,8 KB).
        Bütçeler 12.3'te modüller boşken yazılmıştı.
    *   Öneri: `./gradlew :ui:components:updateBundleSize :ui:testing:updateBundleSize`; bütçeyi yükseltmek sahibinin
        kararı.
*   [x] **`ui/testing` 0.2.1'le bütçesini aştı (2026-11-25).** Kapandı (2026-11-25): sahibinin kararıyla
    `updateBundleSize`, 38285 bayt (37,4 KB); 2. aşamanın teslimine girdi.
    *   Nerede: `ui/testing/size-budget.txt`.
    *   Ne: `TestShareSheet` ve `SharedText` modülü 34,0 KB'a çıkardı, bütçe 33,3 KB (694 bayt fazla; ilk ölçümde 568).
        Bugünkü kütüphane aynı ikiliyle kendi bütçesini 0.2.1'de yükseltti.
    *   Öneri: `./gradlew :ui:testing:updateBundleSize`; bütçeyi yükseltmek sahibinin kararı.
*   [x] **Bugünkü kütüphanenin metin alanı testlerinden altısı Android'de tutmuyordu (2026-11-25, 2. aşamada).**
    *   Nerede: bugünkü kütüphanenin `ui/components/src/commonTest`'i: `SecureTextFieldTest`'in iki,
        `FilledSecureTextFieldTest`'in iki, `SecureTextFieldFormTest`'in bir testi ve `FilledTextFieldTest`'in
        `a_large_font_scale_makes_the_box_taller_and_keeps_the_room_around_its_lines`'ı; aynı dosyada kullanılmayan
        `ONE_INK` (`FilledAutoResizeTextFieldTest`).
    *   Ne: ortak testler orada Android'de hiç koşmaz. Beşi Tab'la gösterme düğmesine varmayı dokunma kipindeki bir
        pencerede bekliyor; Android'de tıklanabilir bir şey yalnızca klavye kipinde odak alır. Biri yazı ölçeğini
        doğrusal sayıyor; Android 14'ten bu yana büyük bir boyut küçükten az büyür. Bileşen doğru, testler Android'i
        bilmiyor. Burada ilk beşi `setKeyboardContent`'le, sonuncusu ölçeğin kendi çevirisiyle yazıldı; `ONE_INK`
        silindi. `commonTest`'in detekt görevi olmadığından ölü sabiti orada kimse görmüyor.
    *   Öneri: bugünkü kütüphanede `ONE_INK`'i silmek; altı testin beklentisini platformdan bağımsız yazmak (klavye
        kipini istemek, satır yüksekliğini yoğunluktan okumak) ya da olduğu gibi bırakmak, sahibinin kararı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): burada yapılacak bir şey yok, testler Android'e göre yazıldı. O
        kütüphanenin 1.0.0'ında `commonTest`'in satırlarını ktlint 120 sütunda tutuyor.
*   [x] **Bileşenler 12.4'ün 2. aşamasıyla bütçesini aştı (2026-11-25).** Kapandı (2026-11-25): sahibinin kararıyla
    `updateBundleSize`, 1265064 bayt (1235,4 KB); 2. aşamanın teslimine girdi.
    *   Nerede: `ui/components/size-budget.txt`.
    *   Ne: release AAR'ı 1123,0 KB, bütçe 815,5 KB (307,4 KB fazla). 1. aşamanın sonunda 741,3 KB'tı; artışın çoğu
        sekiz metin alanı (ortak motorları, stilleri, renkleri ve önizlemeleriyle), kalanı 0.2.1'in getirdikleri
        (`PantrixKeycaps`, kaydırma çubuğu, `FileDrop`'un yeni sözleri). Bütçe 1. aşamada yüzde 10 payla yazılmıştı; her
        aşama yeni bileşen getirdikçe aşılacak.
    *   Öneri: `./gradlew :ui:components:updateBundleSize`; bütçeyi yükseltmek sahibinin kararı. Bütçenin her aşamanın
        sonunda yeniden yazılması da bir seçenek.
*   [x] **Bileşenler 12.4'ün 3. aşamasıyla bütçesini aştı (2026-11-26).** Kapandı (2026-11-26): sahibinin kararıyla
    `updateBundleSize`, 3586444 bayt (3502,4 KB); 3. aşamanın teslimine girdi.
    *   Nerede: `ui/components/size-budget.txt`.
    *   Ne: release AAR'ı 3183,6 KB, bütçe 1235,4 KB (1948,2 KB fazla). 2. aşamanın sonunda 1123,0 KB'tı; artış 32
        bileşen (kaplar, gezinme, katmanlar, ortak bölme ve katman kodlarıyla). Oran bugünkü kütüphaneninkine yakın:
        onun 108 bileşenlik JVM jar'ı 8,47 MB, buranın 66 bileşenlik AAR'ı 3,18 MB.
    *   Öneri: `./gradlew :ui:components:updateBundleSize`; bütçeyi yükseltmek sahibinin kararı.
*   [x] **Bileşenler 12.4'ün 4. aşamasıyla bütçesini aştı (2026-11-26).** Kapandı (2026-11-26): sahibinin kararıyla
    `updateBundleSize`, 4423887 bayt (4320,2 KB); 4. aşamanın teslimine girdi.
    *   Nerede: `ui/components/size-budget.txt`.
    *   Ne: release AAR'ı 3927,5 KB, bütçe 3502,4 KB (425,1 KB fazla). 3. aşamanın sonunda 3183,6 KB'tı; artış yedi
        bileşen (takvim, saat seçicisi, dört alan ve esnek tarih seçicisi, ortak alan ve seçici kodlarıyla).
    *   Öneri: `./gradlew :ui:components:updateBundleSize`; bütçeyi yükseltmek sahibinin kararı.
*   [x] **Bileşenler 12.4'ün 5. aşamasıyla bütçesini aştı (2026-11-26).** Kapandı (2026-11-26): sahibinin kararıyla
    `updateBundleSize`, 6585929 bayt (6431,6 KB); 5. aşamanın teslimine girdi.
    *   Nerede: `ui/components/size-budget.txt`.
    *   Ne: release AAR'ı 5846,9 KB, bütçe 4320,2 KB (1526,7 KB fazla). 4. aşamanın sonunda 3927,5 KB'tı; artış 14
        bileşen (veri bileşenleri: kod düzenleyici, tablo, JSON ve fark görünümleri, grafik ve diğerleri, ortak
        kodlarıyla ve önizlemeleriyle).
    *   Öneri: `./gradlew :ui:components:updateBundleSize`; bütçeyi yükseltmek sahibinin kararı.
*   [x] **Bölme tutamacının şeridine gelen ilk fare hareketi alttaki bölmeyle paylaşılıyor (2026-11-26, 3. aşama).**
    *   Nerede: `container/common/PaneHandle.kt` (`SharingNode`); bugünkü kütüphanenin Android'inde ve iOS'unda da.
    *   Ne: şerit işaretçinin türünü ilk olayda bilmez, dokunuş sayar ve olayı bölmeyle paylaşır; bölme bir sonraki
        harekette bırakılır. Testi şeride iki hareketle giriyor.
    *   Öneri: bölmelerin odasının son işaretçi türünü ilk geçişte yazması, iki kütüphanede birlikte; ya da olduğu gibi
        bırakmak, zararı bir karelik hover.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): sahibi bugünkü kütüphanede olduğu gibi bırakmayı seçti (2026-12-23);
        burada da aynı.
*   [x] **`PantrixSheet` ve `PantrixDialog` `modifier`'dan önce `title` alıyor (2026-11-26, 3. aşama).**
    *   Nerede: `overlay/sheet/Sheet.kt`, `overlay/dialog/Dialog.kt`; bugünkü kütüphanede de aynı.
    *   Ne: Android lint'i (`ModifierParameter`) `modifier`'ı ilk isteğe bağlı parametre ister. İmza bugünkü
        kütüphaneninki olduğu için kural gerekçesiyle bastırıldı. Lint'in bu aşamada bastırılan öteki bulguları da
        aynı türden: iç fonksiyonların adı `modifier` olmayan değiştiricileri, araç çubuğunun yürüyüşünün değiştiricisi
        ve bugünkü kütüphanenin ortak testlerinden gelenler (`RememberReturnType`, test yardımcılarının sırası).
    *   Öneri: iki kütüphanede birlikte, bir sonraki kıran sürümde `modifier`'ı öne almak ya da olduğu gibi bırakmak;
        sahibinin kararı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): 1.0.0'da iki kütüphanede birlikte `title` `modifier`'dan sonraya geçti;
        bastırmalar kalktı.
*   [x] **Bugünkü kütüphanenin Android'inde klavyeyle açılan seçim listesi ilk satırda başlıyor (2026-11-26, 3.
    aşamada).**
    *   Nerede: bugünkü kütüphanenin `overlay/menu/Menu.kt`'si, `walkedByTheKeyboard`; seçimin ve çoklu seçimin
        listesi, menünün satırları.
    *   Ne: dokunma kipinin dışında açılan bir pencereye Android ilk yerleşiminde kendiliğinden odak verir
        (`ViewRootImpl.performTraversals` → `restoreDefaultFocus` → Compose'un `requestFocus(FOCUS_DOWN)`'ı): odak
        listenin ilk satırına gider, panelin `onEnter`'ı hiç sorulmaz ve katmanın kendi odak isteği "odak zaten içeride"
        diye bir şey yapmaz. Klavyeyle açılan bir seçimde odak seçili seçenekte değil ilk satırda olur; masaüstünde bu
        yol yok. Burada `walkedByTheKeyboard`, odak satırlara ilk girdiğinde onu yürüyüşün başladığı satıra taşıyor.
    *   Öneri: aynı düzeltmeyi bugünkü kütüphaneye almak ve klavyeli bir emülatörde (`adb shell input keyevent`)
        denemek.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): bugünkü kütüphane düzeltmeyi 1.0.0'da aldı.
*   [x] **Bugünkü kütüphanenin Android'inde klavyeyle açılan saat seçicisinde odak dakikaya gidebiliyor (2026-11-26, 4.
    aşamada).**
    *   Nerede: bugünkü kütüphanenin `date/timepicker/TimeColumn.kt`'si, `rememberColumnScroll`; saat alanlarının
        seçicisi, bir popover'da ya da bir pencereye ilk yerleşen bir sayfada `PantrixTimePicker`.
    *   Ne: sütun seçili değere ilk kaydırmasını yerleştikten sonra bir `LaunchedEffect`'te yapıyor. Dokunma kipinin
        dışında açılan bir pencereye Android ilk yerleşiminde kendiliğinden odak verir (menüdeki maddeyle aynı yol):
        Compose o anki yerlere bakarak en üstteki durağı seçer, sütunlar henüz kaydırılmamıştır. Dakikanın sırası
        saatinkinden küçükse (20:05, ya da boş bir alanda 14:12) odak saatte değil dakikada başlar. Burada sütunun ilk
        yeri `ScrollState`'in kendi başlangıcı oldu: ilk yerleşimde duraklar aynı satırda ve odak saatte. Emülatörde
        iki derlemeyle görüldü: klavye kullanımdayken Alt+↓ ile 20:05'te açılan seçicide düzeltmesiz halka 05'te,
        düzeltmeyle 20'de. İlk karede sütunun sıçraması da kalktı.
    *   Öneri: aynı düzeltmeyi bugünkü kütüphaneye almak; ekran görüntüleri değişmez.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): bugünkü kütüphane düzeltmeyi 1.0.0'da aldı.
*   [x] **Dokunuşla açılan aranabilir listenin "alan dokunuşu bekler" testi Robolectric'te tutmuyor (2026-11-26).**
    *   Nerede: `SelectSearchTest` (test bırakıldı); bugünkü kütüphanenin `SelectOnAndroidTest`'i aynı notu taşır.
    *   Ne: Robolectric yeni bir pencereyi ilk yerleşiminde dokunma kipinde saymıyor; Android ona varsayılan odağı
        veriyor ve arama alanı, dokunma kipinde de odak alabildiği için onu alıyor. Cihazda pencere dokunma kipinde
        başlar ve alan bir dokunuşu bekler (bugünkü kütüphanenin cihaz denemesi).
    *   Öneri: aşamanın cihaz adımında emülatörde görmek; Robolectric bir pencereyi dokunma kipinde başlatabilirse testi
        geri almak.
    *   Kapandı (2026-12-24): nedeni Robolectric'in sahte pencere yöneticisi. Android 13'ten beri yeni bir pencere
        dokunma kipini ona sorar (`IWindowManager.isInTouchMode`) ve o hep hayır der; 12L'de soru pencerenin oturumuna
        gider ve doğru yanıtlanır. Test 12L'de koşuyor:
        `SelectSearchTest.opened_by_a_finger_the_field_waits_for_a_press`.
*   [x] **Dokunma kipinde bir seçimin kutusu odak almıyor (2026-11-26).**
    *   Nerede: `PantrixSelect` ve `PantrixMultiSelect`'in form alanına bağlı aşırı yüklemeleri; bugünkü kütüphanede de
        aynı.
    *   Ne: kutu bir tıklanabilir; Android'de dokunma kipinde odak almaz. Hatalı alanına odak gönderen bir form, onu
        dokunarak kullanan birinde seçime hiçbir şey yapmaz; metin alanları odağı alır. Testler klavye kipinde.
    *   Öneri: dokunma kipinde odak yerine kutuyu görünüme getirmek ya da olduğu gibi bırakmak; sahibinin kararı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): formun gönderilmesi, odak almayan ilk hatalı alanı görünüme getiriyor
        (1.0.0'da iki kütüphanede birlikte); `FormInTouchModeTest`.
*   [x] **Bugünkü kütüphanenin tarih testlerinden üçü Android'de tutmuyordu, biri 120 sütunu aşıyor (2026-11-26, 4.
    aşamada).**
    *   Nerede: bugünkü kütüphanenin `ui/components/src/commonTest`'i: `TimePickerTest`'in
        `minutes_are_one_to_sixty_apart`'ı, `ElasticDatePickerTest`'in alana ve yanına basan testleri
        (`one_press_on_the_open_panel_s_button_closes_it`, `one_press_on_update_takes_the_edit_and_closes_the_panel`,
        `a_press_beside_the_picker_closes_the_panel_and_is_the_app_s_too`), `CalendarMonthTest`'in 121 sütunluk
        KDoc'u.
    *   Ne: ortak testler orada Android'de hiç koşmaz. Birincisi bir testte iki kez `setContent` diyor; Android'in
        etkinliği içeriğini bir kez alır. Basan testler panelin kapanışını popover'ın dışarıya basışı duymasına
        bağlıyor; Android'de bu basış popover'ın penceresine ayrıca söylenir. Burada birincisi her değeri kendi
        `runComposeUiTest`'inde gösteriyor, basanlar `pressBesideThePopup`'la basıyor (parmak iner, açılır pencereye
        dışarıda dendiği söylenir, parmak kalkar). Bileşen doğru. `commonTest`'in detekt görevi olmadığından uzun satırı
        orada kimse görmüyor.
    *   Öneri: bugünkü kütüphanede birincisini her değer için ayrı bir testle yazmak ve satırı bölmek; basanlar
        masaüstünün yolunu sınıyor, olduğu gibi kalabilir.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): burada yapılacak bir şey yok, testler Android'e göre yazıldı. Uzun
        satırı o kütüphanede artık ktlint görüyor.
*   [x] **Dolgulu tarih ve saat alanlarının durum alan aşırı yüklemesinin testi yok (2026-11-26, 4. aşama).**
    *   Nerede: `PantrixDateFilledTextField(state = …)` ve `PantrixTimeFilledTextField(state = …)`
        (`date/datefilledtextfield`, `date/timefilledtextfield`); bugünkü kütüphanede de.
    *   Ne: Kover'a göre ikisinin gövdesi hiç koşmuyor (106 ve 81 satır); çerçevesiz alanların durumlu aşırı yüklemesi
        sınanıyor. Tarih paketinin satır kapsaması bu yüzden %94,4.
    *   Öneri: iki kütüphanede de birer test: durumun yazılan tarihi ve saati alması, `clear`'ı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): iki aşırı yüklemenin testleri yazıldı: durumun yazılanı alması ve
        `clear`.
*   [x] **Bağlı katmanın kendi Escape'i Android'de duyulmuyor (2026-11-26).**
    *   Nerede: `overlay/anchored/AnchoredOverlay.kt`'nin `OverlayContent`'i; bugünkü kütüphanenin Android'i.
    *   Ne: kapatılabilen bir katmanın penceresi Escape'i geri gibi kökünde, içeriği duymadan alır
        (`PopupLayout.dispatchKeyEvent`); içeriğin `onKeyEvent`'indeki Escape oraya hiç varmaz. Testler tuşu Compose'a
        doğrudan verdiği için bu yolu görüyordu; artık pencerenin yoluyla basılıyor (`pressAsTheWindowDoes`).
    *   Öneri: Escape dalını silmek ya da pencereye bağlı olmayan bir katman için bırakmak.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): dal bilerek duruyor: cihazda Escape'i pencere alır, ama bir uygulamanın
        testinde `performKeyInput` tuşu doğrudan Compose'a verir ve katmanı yalnızca bu dal kapatır. KDoc'u bunu
        söylüyor. Pencerenin yolunu `pressAsTheWindowDoes` sınıyor.

*   [x] **Android hep dokunmayla kullanılıyor sayıldığından bir klavye ve bir fare veri bileşenlerinde eksik kalıyor
    (2026-11-26, 5. aşama).**
    *   Nerede: `data/codeblock`, `data/datatable`, `data/diffview`, `data/codeeditor`, `data/carousel`; bugünkü
        kütüphanenin Android'inde de aynısı (oradaki `isTouch`).
    *   Ne: bugünkü kütüphane işaretçinin yönettiği yerde (masaüstü, web) kodun, tablonun ve farkın satırlarını
        Tab'ın bir durağı yapıp oklarla, Page Up/Down'la, Home/End'le kaydırır (`ScrolledByKeys`), tablonun başlık ucunu
        fareyle sürükletir ve sütunların altına bir kaydırma şeridi koyar, düzenleyicinin adına tuşlarını ekler ("Tab
        indents…"), carousel'in iki düğmesini gösterir. Android'de bunların hiçbiri yok: Android'e bağlı bir klavyeyle
        kod ve tablo oklarla kaydırılamıyor, bir fare başlığın ucunu sürükleyemiyor. Testleri bu yüzden gelmedi
        (aşağıdaki madde).
    *   Öneri: karar platformdan değil, giriş kipinden (`LocalInputModeManager`, klavye kipi) ve işaretçinin türünden
        okunsun; iki kütüphanede birlikte. Sahibinin kararı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): karar platformdan değil, bileşeni gösteren fareden ve klavye kipinden
        okunuyor (`common/Lead.kt`): tablonun başlık ucu, şeridi ve kaydırma çubukları, carousel'in düğmeleri, tuşla
        kaydırma, düzenleyicinin söylediği tuşlar. `LeadTest`, `KeyboardLeadsTest`.
*   [x] **Tablonun odağı geri getirdiği sütun adı seçim kutusunun 2dp altında kalıyor (2026-11-26, 5. aşama).**
    *   Nerede: `data/datatable/DataTableScroll.kt` (`SidewaysIntoViewNode`), `DataTableHeader.kt`;
        `DataTableTest.the_box_stays_at_the_strip_s_start_while_the_names_scroll`.
    *   Ne: kutunun arkasından odakla geri getirilen ilk sütunun başlığı 48dp'de değil 46dp'de duruyor; masaüstünde
        48dp. Başlığın 2dp'si kutunun altında. Nedeni bulunamadı (Android'deki görünüre getirme zinciri, başlığın odak
        halkası ya da kaydırmanın kendisi). Test şimdilik 46..48dp'yi kabul ediyor.
    *   Öneri: zinciri Android'de izlemek; bugünkü kütüphanenin Android'inde de aynı mı, bakmak.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): ortada bir kusur yok. Ad tam 48dp'ye geliyor; test animasyon bitmeden
        ölçüyordu. Test animasyonun sonunu bekliyor ve 48dp istiyor.
*   [x] **Koddaki bir sekme cihazda bir karakter kadar dar (2026-11-26, 5. aşama, emülatörde görüldü).**
    *   Nerede: `data/codeblock`, `data/codeeditor`, `data/diffview` (`common/CodeTabs.kt`'nin sözü); bugünkü
        kütüphanenin Android'inde de aynısı.
    *   Ne: bir sekme Android'in kendi duraklarına dizilir: metin düzeninin (`android.text.Layout`) 20 piksellik
        adımları. 2,6'lık bir ekranda bu 8dp kadar, bir harften biraz geniş: sekmeyle girintilenmiş kod neredeyse
        girintisiz görünüyor. Masaüstünde, iOS'ta ve web'de bir sekme dört boşluk genişliğinde.
    *   Öneri: Android'de de dört boşluk genişliği (bir sekmenin yerine çizimde boşluklar, ya da dört boşlukluk bir
        yer tutucu); iki kütüphanede birlikte. Sahibinin kararı.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): bir sekme dört boşluk genişliğinde ve sekme olarak kopyalanıyor
        (1.0.0'da iki kütüphanede birlikte); `CodeTabsTest`.
*   [x] **Bugünkü kütüphanenin veri testlerinden bir kısmı gelmedi (2026-11-26, 5. aşama).**
    *   Nerede: bugünkü kütüphanenin `jvmTest`'i (`CodeBlockDesktopTest`, `CodeEditorDesktopTest`,
        `CodeEditorWrapDesktopTest`, `JsonViewDesktopTest`, `PaginationDesktopTest`), `webTest`'i
        (`CodeEditorOnTheWebTest`, `PaginationOnTheWebTest`) ve `commonTest`'inin masaüstü kipindeki testleri.
    *   Ne: gelmeyenler Android'de olmayan davranışı sınıyor: farenin seçimi ve Ctrl+C'si, masaüstünün tekerleği,
        klavye düzeninin eğik çizgisi, farenin bastığı sayfanın odağı ve halkası, tarayıcının tuşları; ortak testlerde
        bir sekmenin dört boşluk genişliği (2), satırların ve tablonun penceresinin durağı ve halkası (6), sütunların
        şeridi ve onu sürükleyen fare, işaretçi altında duran kaydırma başparmakları (Android'de dokunmada başparmak
        yok; yerlerine "durgunken yok" testleri yazıldı), başlık ucunun fareyle sürüklenmesi ve 40dp'lik kutu.
        Masaüstünün testlerinden kopyalama düğmesininkiler `CodeBlockCopyTest` ve `JsonViewCopyTest`, AltGr ile satır
        kaydırmalı aşağı ok `CodeEditorKeyboardTest` olarak geldi. Başlık ucunun genişliği sürüklemenin yerine ekran
        okuyucunun ayarıyla (`SetProgress`) sınanıyor.
    *   Öneri: yukarıdaki dokunma maddesi kapanırsa (klavye kipinde durak, fareyle sürükleme) o testler de gelir.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): klavye ve fare maddesi kapandı, o testler de geldi: satırların durağı ve
        halkası, şeridi ve başlık ucunu sürükleyen fare, kaydırma çubukları, dört boşlukluk sekme. Gelmeyenler yalnızca
        masaüstünün ve tarayıcınındır.

*   [x] **Bugünkü kütüphanenin Android'inde duran bir fare, grafiğin klavyeyle gittiği yeri geri alıyor (2026-11-26, 6.
    aşamada).**
    *   Nerede: bugünkü kütüphanenin `chart/cartesian/PlotHand.kt`'si ve pastanın, dağılımın, dairesel grafiklerin,
        karolu grafiklerin ve durum izleyicisinin elleri (`hover`); burada `chart/common/StillMouse.kt`.
    *   Ne: Android'de Compose, duran bir farenin son hareketini her yerleşimden sonra yeniden gönderir
        (`AndroidComposeView`'ın `resendMotionEventOnLayout`'u). Grafik bir şeyi gösterince ipucu ya da alt yazı için
        yeniden yerleşir ve el, kıpırdamamış farenin altındaki yeri yeniden gösterir: oklarla gidilen seri, Enter'ın
        bastığı değer, ekran okuyucunun bastığı blok, aynı durumu paylaşan öteki grafiğin yeri geri alınıyordu. Ortak
        testlerden sekizi bu yüzden düşüyordu. Burada fare son yerinde, orada bulduğu şeyin üstündeyse hareket yeniden
        gönderilmiş sayılıyor; grafik altında değiştiyse fare yeni şeyi gösteriyor.
    *   Öneri: aynı düzeltmeyi bugünkü kütüphaneye almak (orada `OPEN_ITEMS.md`'nin 3. başlığı).
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): bugünkü kütüphane `StillMouse`'u aldı (1.0.0).
*   [x] **Bugünkü kütüphanenin grafik testlerinden ikisi yazı tiplerine ve yuvarlamaya bağlı; Android'in odağı tuşlarla
    taşıması testleri değiştirdi (2026-11-26, 6. aşamada).**
    *   Nerede: bugünkü kütüphanenin `ui/components/src/commonTest`'i: `ChartExportKindsTest`, `ChartTest`,
        `ChartPointingTest`, `RadarChartTest`, `ScatterChartPointingTest`, `TreemapTest`, `ChartZoomToolsTest`,
        `GaugeTest`, iki stil testi ve basışta odak alan beş test; `androidHostTest`'in `ChartExportOnAndroidTest`'i.
    *   Ne: ortak testler orada Android'de hiç koşmaz, çoğu masaüstünün temasıyla yazılmış. Renk ölçeği testi satırın
        başını yarımı çifte yuvarlayarak bekliyor, resim yarımı yukarı yuvarlıyor; Android'in yazı genişlikleri tam
        bir yarım verince düşüyordu. Yerlerin sağdan dizilişini sınayan test değerlerin 20dp'den geniş yazıldığını
        varsayıyor, Arapçanın rakamları Android'de daha dar. İkisi burada resmin yuvarlamasıyla ve planın uzak
        ucundaki yerle karşılaştırılıyor. Kimsenin almadığı bir ok, sayfa tuşu, Enter ya da Escape Android'de odağı
        taşır (Compose'un `FocusInteropUtils.android.kt`'si): "grafiğin işine yaramayan tuş" testleri her tuştan önce
        odağı plana geri veriyor. Ağaç haritasının ok testi 280dp'lik karolarda (masaüstünün yüksekliği) koşuyor,
        Android'in 220dp'sinde armut elmanın altında değil. Basışta odak alan beş test ve gezginin testi Android'de
        basışın odağı yerinde bıraktığını sınıyor; platform değiştiren iki test Android'in yüksekliğiyle kaldı.
        `ChartExportOnAndroidTest`'in "SVG ve PDF burada yapılamaz" sözü düştü: `java.nio` açılınca
        (`AndroidComposePlugin`) dışa aktarmanın bütün testleri Robolectric'te koşuyor. Masaüstünün Skia'yla okunan PNG
        testi (`ChartExportDesktopTest`) gelmedi; aynısını `ChartExportOnAndroidTest` Android'in bitmap'iyle sınıyor.
    *   Öneri: bugünkü kütüphanede ilk iki testi aynı biçimde yazmak ve Android host testlerinde `java.nio`'yu açmak
        (orada `OPEN_ITEMS.md`'nin 5. başlığı).
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): burada yapılacak bir şey yok, testler Android'e göre yazıldı. O
        kütüphanenin derlemesi `java.nio`'yu Android host testlerine 1.0.0'da açtı.

*   [x] **Üstünde gezinen bir kalem tutamaçlarda yeniden boyutlandırma imleci almıyor (2026-11-27).**
    *   Nerede: `container/common/PaneHandle.kt` (`PantrixTwoPane`, `PantrixListDetailScaffold`,
        `PantrixSupportingPaneScaffold`), `chart/cartesian/PlotNavigator.kt`.
    *   Ne: Compose UI 1.13.0'da `pointerHoverIcon` kalemi ve silgiyi dışarıda bırakır
        (`PointerHoverIconModifierNode.isRelevantPointerType`); kalemin imleci `stylusHoverIcon`'dandır. Tutamaçlar
        yalnızca `pointerHoverIcon` veriyor. `PantrixPointerIcons`'un KDoc'u ve demo'nun metni kalemin de gördüğünü
        söylüyordu: 12.7'de düzeltildi.
    *   Öneri: `PaneHandle`'a ve gezgine aynı imleçle `.stylusHoverIcon(…)`; testte `StylusHoverIconModifierElement`'in
        eşitliğiyle bir `showsStylusPointer` yardımcısı; değişiklik günlüğüne bir satır.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): `PaneHandle` ve `PlotNavigator` aynı imleci kaleme de veriyor
        (`stylusHoverIcon`); `showsStylusPointer` ile `TwoPaneHandleTest` ve `ChartTurnedZoomTest`. Emülatörde kalemle
        denenmedi.
*   [x] **Takvimin ay düğmeleri cihazda 48dp'den alçak (2026-11-27).**
    *   Nerede: `date/datepicker/` (ayın başlık satırı), demo'nun Date Picker sayfası.
    *   Ne: emülatörde (API 34, 411dp) temanın tanılaması, sayfadaki iki takvimin (`DatePicker_leave`,
        `DatePicker_arrival`) önceki ve sonraki ay düğmeleri için `SmallTouchTarget` bildirdi: 48×46dp. `DemoPagesTest`
        Robolectric'te o sayfada bulgu bulmuyor: satırın yüksekliği yazının cihazdaki ölçüsünden geliyor.
    *   Öneri: ay satırını en az dokunma hedefi kadar yapmak; takvim için tanılaması açık bir test (`assertNoFindings`),
        ve bir cihazda tanılamayla sayfalara bakmak.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): ayın başlık satırı hücrenin boyunda, dar bir takvimde de düğmelerin
        dokunma hedefi 48dp; `the_arrows_of_a_narrow_calendar_keep_their_touch_target`. Aynı kusur bugünkü kütüphanenin
        Android'inde de var, onun açık maddelerine yazıldı.

## 5. Demo

*   [x] **Demo'nun simgesi şablonunki (2026-11-05).** Bugünkü demo'nun simgesi (sitenin #2264FF üstündeki P'si) 12.6'da
    gelir.
    *   Tamamlandı (2026-11-27, 12.6): bugünkü demo'nun simgesi, `mipmap-anydpi-v26`'da uyarlanabilir; API 26'nın
        altında aynı iki katman üst üste (`mipmap-anydpi`). Şablonun yeşil simgeleri kalktı.
*   [x] **`ui/testing`, bir uygulamanın testine Pantrix'in katmanlarını Robolectric'te açmanın yolunu vermiyor
    (2026-11-27, 12.6).**
    *   Nerede: `app/src/test/.../Windows.kt`; kütüphanede `ui/components/src/test/.../TestSupport.kt`.
    *   Ne: Robolectric'te bir diyalog ya da sheet penceresinin ilk çizimini bekler ve 500 ms sonra girer; bir açılır
        pencerenin dışına basış o pencereye `ACTION_OUTSIDE` olarak söylenmelidir; Escape `ViewRootImpl`'in adımlarından
        geçer; bir tuş pencereleri dokunma kipinden çıkarır. Kütüphanenin testleri bunları `TestSupport.kt`'nin
        yardımcılarıyla karşılıyor; demo'nun testleri aynılarını (`untilShown`, `pressOutsideThePopup`,
        `pressBesideThePopup`, `pressAsTheWindowDoes`, `leaveTouchModeAsAKeyDoes`) kopyalamak zorunda kaldı. Pantrix'i
        kullanan her uygulamanın testi aynı yere düşer.
    *   Öneri: dördü `ui/testing`'e genel API olarak girer (`advanceTimeBy` gibi), test rehberine yazılır (12.7); demo'nun
        ve kütüphanenin kopyaları kalkar. Bugünkü kütüphanenin `ui/testing`'inde karşılığı yok: masaüstünde gerekmiyor.
        Genel API olduğu için sahibinin kararı.
    *   12.7'de (2026-11-27): test rehberi overlay penceresinin yarım saniyesini ve dokunma kipini tuzak olarak yazdı;
        yardımcılar genel API olmadıkça madde açık kalır.
    *   Kapandı (2026-12-24, 1.0.0'a eşitleme): beş yardımcı `ui/testing`'in genel API'si oldu (`Windows.kt`; sahibi,
        2026-12-23), demo'nun ve kütüphanenin kopyaları kalktı, test rehberine ve beceriye yazıldı. `WindowsTest`.

*   [ ] **33 sayfanın Maestro akışı 1.0.0'dan önce koşmadı (2026-12-24).**
    *   Nerede: `app/maestro/flows`: `elements`'in 12'si (auto-text, avatar, badge, button-group, button, chip, icon-button,
        icon, image, keycaps, skeleton, spinner), `form`'un 9'u (auto-resize-text-field, checkbox,
        filled-auto-resize-text-field, filled-secure-text-field, filled-text-area, filled-text-field, multi-select,
        radio-button, segment-button), `foundations`'ın 5'i (motion, shapes, spacing, theme-inside-another, typography),
        `navigation`'ın breadcrumb'ı, `overlays`'in 6'sı (command-palette, diagnostics-inspector, menu, modal, snackbar,
        tooltip).
    *   Ne: öteki 101 akış 1.0.0'a eşitlemeden sonra geçti; bunlar sahibinin kararıyla atlandı. Sayfaları Robolectric'te
        iki dilde sınanıyor.
    *   Öneri: 1.1.0'dan önce, bilgisayar boşken bütün takımı bir kez koşturmak.
    *   1.1.0'da (2026-12-30): sahibinin kararıyla yine atlandı ("bu adımı atlayalım"). 1.1.0'ın hiçbir değişikliği bir
        cihazda ya da emülatörde koşmadı; değişen üç akış da (`data/list-item`, `charts/status-tracker`,
        `platform/clipboard`) yeni hâliyle denenmedi.

*   [x] **1.0.0'ın iOS kütüphanesi yazılırken bulunan hataları burada da var; 1.1.0'da Compose Multiplatform 1.1.0'a
    eşitlenerek düzelecek (2026-12-29).**
    *   Nerede: listenin tamamı `pantrix-ui-ios`'un `docs/PANTRIX_FINDINGS.md`'sinde, 22 açık madde. Burada kod okunarak
        doğrulananlar aşağıda; takvimin boyundan başkası çalıştırılarak denenmedi.
    *   Tarih ve saat alanları (`elements/form/FormField.kt`, `componentRule`): yarım yazılmış ya da aralığın dışındaki,
        zorunlu olmayan bir tarih hatasını gösteriyor ama formu geçiyor; form tarihsiz gönderiliyor. En önemlisi bu.
        **Beklenmeden düzeltildi (2026-12-29):** alan, yazılanı `componentRule` ile forma söylüyor
        (`PickerFieldBindings.kt`, `KeepsTheFormToWhatIsTyped`; `PickerFieldFormTest`). Öteki kütüphane sıfırlamayı ve
        `enabled = false`'u aynı biçimde düzeltti (onun oturumunun bildirdiği, 2026-12-29); eşitlemede karşılaştırılır.
    *   `date/datepicker/DatePicker.kt`, `heightFor`: takvim, yerleştirilmeden önce sorulan boyunu
        (`height(IntrinsicSize…)`) başlık satırını bir günün boyunda sayarak söylüyor; başlık 1.0.0'dan beri hücrenin
        boyunda. Dar bir takvim söylediğinden uzun çıkıyor ve altındakinin üstüne taşıyor: ölçülen, 300 dp'de 10 dp,
        260 dp'de 16 dp; 400 dp'de fark yok. Öteki kütüphanenin 1.1.0'ında boy şöyle: iç boşluk, `cellSize`, ara,
        haftanın günleri ve genişliğin yedide birinin altı katı, yukarı yuvarlanmış.
    *   `chart/cartesian/PlotCanvas.kt`, `PlotStrips`: `ChartTooltip(shared = false)` iken ekran okuyucu yalnız ilk
        seriye basabiliyor.
    *   `container/listdetail/ListDetailScaffold.kt`: düz açılmış bir katlanan telefonda, ray yer alınca iki panel
        gelmiyor.
    *   `container/twopane/TwoPane.kt`: paneller kendi yerlerini pencere olarak vermiyor (`PaneRoom`).
    *   `data/datatable/DataTableList.kt`, `RecordLine`: seçili hücrenin çerçevesi üstteki satırın yazısına biniyor.
    *   Arapçada saat alanının, Elastic seçicinin kutularının ve yenilemesinin, rozetli bir gezinme hedefinin adı
        `strings.listSeparator` yerine Latin virgülüyle birleşiyor.
    *   `UntaggedControl` basılan `PantrixCard`'ı ve `PantrixTag`'i saymıyor; Elastic seçicinin dar yerdeki
        `IconButton_<tagKey>_update` etiketi KDoc'ta yok; demo'nun `ButtonLoadingAndDisabled`'ında "Kaydedildi" haberi
        görünmeden silinebiliyor; rayın, dolgulu alanın ve sheet'in on stil ve renk alanı yok.
    *   Bakılmayanlar: analitik örneğinin dört eksiği, ölçüm çubuğunun açıklamasının hizası, Navigation 3'ün yarıda
        kesilen dönüşü, demo'nun metinlerinin çoğu.
    *   Karar (sahibi, 2026-12-29): Compose Multiplatform 1.1.0 çıkınca sabitleme ona ilerletilir ve hepsi tek seferde
        Android 1.1.0'da yayımlanır: yeni stil ve renk alanları bir ara sürüm ister. O eşitlemede
        `known-image-differences.txt`'in `PantrixDatePicker*.png` satırı da kalkar: o kütüphane takvimin başlık satırını
        aynı sürümde düzeltiyor.
    *   Tamamlandı (2026-12-29, sahibinin kararı: "android eşitlemesine başlayabilirsin"): sabitleme Compose
        Multiplatform'un 1.1.0'dan önceki son commit'ine, `4866816d`'ye ilerletildi ve yukarıdakilerin hepsi geçti: her
        serinin basılması, `PantrixTwoPane`'in panellerinin penceresi, düz duran kat yeri, seçili hücrenin çerçevesi,
        dilin kendi ayracı, `UntaggedControl`, on stil ve renk alanı, `heightFor`, ölçüm çubuğunun açıklaması, analitik
        örneğinin dört eksiği ve demo'nun metinleri. 1.1.0 yayımlanınca sabitleme onun etiketine ilerletilir ve arada
        değişen olursa o da geçer. Navigation 3'ün dönüşü aşağıda, kendi maddesinde.

*   [x] **Etkin olmayan bir metin alanı, sınırını aşan metniyle formu tutuyor (2026-12-29).**
    *   Nerede: `inputs/common/TextAreaSupport.kt`, `BindsTheLimit`; `PantrixTextArea` ve `PantrixFilledTextArea`,
        `overLimit = TextLimit.Allow` (varsayılan) iken.
    *   Ne: `enabled = false` iken de sınırın kuralı forma veriliyor: kullanıcı düzeltemeyeceği bir metin yüzünden formu
        gönderemiyor. Denendi: `maxLength = 3`, etkin olmayan alan, uzun metin; form geçerli değil. 1.0.0'da da böyleydi.
        Tarih ve saat alanları artık etkin değilken kural vermiyor, ikisi ayrı davranıyor.
    *   Öneri: etkin olmayan alan kural vermesin. Üç kütüphanede birlikte değişir, sahibinin kararı; Compose
        Multiplatform'un `docs/OPEN_ITEMS.md`'sinde de açık.
    *   Tamamlandı (2026-12-29, sahibinin kararı: "evet 1.1.0 a girsin"): `BindsTheLimit` alanın `enabled`'ını alıyor ve
        etkin olmayan alan kural vermiyor; salt okunur alan veriyor. `TextAreaTest` ve `FilledTextAreaTest`,
        `an_area_that_is_not_enabled_keeps_its_limit_from_the_form`. Compose Multiplatform'un oturumuna yazıldı.

*   [x] **`PantrixTwoPane`, boyu yerleştirilmeden önce sorulan bir yerde artık çöküyor (2026-12-29, 1.1.0'a eşitlenirken
    bulundu).**
    *   Nerede: `container/twopane/TwoPane.kt`; panellere kendi yerlerini söyleyen `PaneRoom`
        (`container/common/ScaffoldPane.kt`), içeriği ölçülürken kurar (`BoxWithConstraints`).
    *   Ne: `Modifier.height(IntrinsicSize.Min)` içindeki yan yana bir çift 1.0.0'da çalışıyordu; şimdi
        "Asking for intrinsic measurements of SubcomposeLayout layouts is not supported" ile düşüyor. Geçici bir testle
        görüldü. Compose Multiplatform'un `4866816d`'sinde de aynı kod var. Panel iskeletleri baştan beri böyle.
    *   Öneri: sahibinin kararı. Böyle bırakılırsa KDoc, rehber ve değişiklik günlüğü söylüyor (yazıldı). Bırakılmazsa
        panelin penceresi ölçülmeden, son bilinen genişlikten verilir: çökmez, ama genişlik değiştiğinde panel yeni
        sınıfını bir kare geç öğrenir. İki kütüphanede birlikte.
    *   Tamamlandı (2026-12-29, sahibinin kararı: "onaylıyorum düzelt"): panellerin içeriği çiftle birlikte kuruluyor,
        `PaneRoom`'da değil. Panelin penceresi (`TwoPane.kt`, `PaneWindow`) yerini önce pencereyi dolduran bir çiftinki
        olarak hesaplıyor, başkaysa yerleştirildiği yerden okuyor. `TwoPaneTest`:
        `a_pair_asked_its_height_before_it_is_laid_out_answers` ve pencerenin söylediğine bakan altı test. Panel
        iskeletleri baştan beri olduğu gibi: içerikleri ölçülürken kurulur.

*   [x] **Compose Multiplatform 1.1.0'ın etiketine eşitlemek (2026-12-30).**
    *   Ne: `4866816d`'den sonra o kütüphaneye giren: bütünüyle bir anahtar ya da onay kutusu olan liste satırı
        (`ListItemControl`), dosya gönderen paylaşım sayfası, bir karakterle kısayol, kısmen dolu blok ve işaretli aralık
        (`PantrixStatusTracker`), `stackGap`, `besideFrom`, `headerDivider`, `KeyPress`, `spaceKey`; modalın açıldığı yerin
        yoğunluğunu tutması, bir kaplamanın içindeki ilk ve son odak halkasının bütün çizilmesi, yalnızca okunan bir
        denetimin dokunma hedefi ayırmaması ve `UntaggedControl`.
    *   Tamamlandı (2026-12-30, sahibinin sözü: "bizim android kütüphanesine taşıyacağımız düzeltmeleri alabilirsin"):
        sabitleme `af43e98b`'de (`v1.1.0`) ve hepsi geçti. Geçmeyen: Pantrix Symbols'ün okları; bu kütüphane o yazı tipini
        taşımaz, okları sistemin yazı tipi çizer.

*   [x] **Türkçe bir temada "fi"nin i'si noktasını kaybediyor (2026-12-30, Compose Multiplatform'un oturumu buldu).**
    *   Nerede: `foundation/theme/PantrixTheme.kt`; yazı tipi, `res/font/plus_jakarta_sans.ttf`, `f` ile `i`'yi noktasız
        tek bir harfle çiziyor.
    *   Ne: yazı tipi Türkçe bir metinde noktayı koruyor, ama Android ona temanın değil cihazın dilini söylüyor:
        İngilizce bir cihazda Türkçe bir tema "grafik"i "grafık" diye yazıyordu. 1.0.0'da da böyleydi; bir testle
        görüldü.
    *   Tamamlandı (2026-12-30, sahibinin sözü: "Android 1.1.0'da mı düzelsin"): dilinde noktasız ı olan bir temanın
        yazısı harfleri ayrı istiyor (`LettersApart.kt`, `LettersApartTest`). Compose Multiplatform'da 1.2.0'da
        (`334e06c4`), aynı yolla.

*   [x] **`besideFrom`'a `Large` ya da `ExtraLarge` vermek hiçbir şey değiştirmiyor (2026-12-30, 1.1.0'a eşitlenirken
    görüldü).**
    *   Nerede: `container/listdetail/ListDetailScaffold.kt`, `standBesideIn`, ve
        `container/supportingpane/SupportingPaneScaffold.kt`, `besideIn`: ikisi de `paneCount`'un `Expanded`'dan başlayan
        ikisini her durumda sayıyor.
    *   Ne: KDoc "yan yana durdukları en dar genişlik sınıfı" diyor; `Large` veren bir uygulama `Expanded` bir yerde de iki
        panel görüyor. Kod okunarak bulundu. Compose Multiplatform 1.1.0'da da aynı kod var.
    *   Öneri: iki kütüphanede birlikte: ya sayım `besideFrom`'a uysun, ya KDoc yalnızca daraltabildiğini söylesin.
    *   Tamamlandı (2026-12-30, sahibinin kararı, Compose Multiplatform'un oturumunda: "Düzelt"): iki iskele de adı
        verilen sınıfa kadar tek panelde kalıyor; bir kat yeri yine iki panel yapıyor. `ListDetailScaffoldTest`,
        `a_style_keeps_one_pane_up_to_a_wider_class`, ve `SupportingPaneScaffoldTest`,
        `a_style_keeps_the_pane_over_the_main_content_up_to_a_wider_class`. Compose Multiplatform'da 1.2.0'da.

*   [ ] **Yarıda kesilen bir dönüşten sonra açılan sayfa, o bir geçişte alttan gelebilir (2026-12-29).**
    *   Nerede: demo'nun `app/src/main/kotlin/com/pantrixui/android/demo/navigation/PageTransitions.kt`'si; hata
        Navigation 3'ün `NavDisplay`'inde (`navigation3-ui` 1.2.0).
    *   Ne: bir sayfa daha gelirken parmakla geri dönülüp kapatılır, ardından bir sayfa açılırsa yeni sayfa altta
        kalanın altından gelir; sonraki geçiş doğrudur. Compose Multiplatform oturumu kendi demosunda geçici bir testle
        gördü. Burada denenmedi: Android'in geçişi sayfayı kaydırmaz, soldurur, görünürse bir an görünür.
    *   Öneri: düzeltmesi Navigation 3'tedir ve dışarıdan verilemez; sürümü her yükseltildiğinde yeniden bakmak.

## 6. Notlar

*   **Bugünkü kütüphanenin masaüstünde koşan testleri Robolectric'te (2026-11-05):** onun `commonTest`'i JVM'de,
    masaüstünde koşar; burada Android'in penceresinde. Taşınırken iki fark çıktı ve testlerin yardımcıları onları
    karşılıyor (`ui/components/src/test/.../TestSupport.kt`, `ColorsTestSupport.kt`):
    *   Pencere dokunma kipinde başlar: odağa bakan ya da tuşa basan bir test içeriğini `setKeyboardContent` ile,
        klavye kipindeki bir pencerede gösterir. Android, pencere dokunma kipinden çıkınca odağı ilk denetime verir ve
        odaktaki denetim gidince de verir: halkasına bakılan bir yerin dışında odak için `FocusAway` durur.
    *   Bir pencere yalnızca istenince çizilir: çizilmiş olana dayanan bir test (bölme düğmesinin hapı) önce bir kez
        yakalar. Uzun basışın büyüteci Robolectric'te yüzeysiz kaldığından seçimin testi Android 8.1'de koşar.
    *   Katmanların pencereleri (2026-11-26, 3. aşama): bir diyalog Robolectric'te çizilmez, bu yüzden 500 ms'lik ilk
        çizim beklemesinin sonunda girer (`untilShown`); hiçbir pencerenin pencere odağı yoktur; dokunma kipi her
        pencerede ayrı tutulur; bir testin tuşu ve dokunuşu pencereyi atlayıp Compose'a gider. Yardımcılar bunu
        karşılar: `pressAsTheWindowDoes` tuşu `ViewRootImpl`'in adımlarıyla basar (dokunma kipinden çıkış, kimsenin
        almadığı tuşun dinleyicileri, pencerenin kökü), `leaveTouchModeAsAKeyDoes` bütün pencereleri dokunma kipinden
        çıkarır, `pressOutsideThePopup` dışarıya basışı açılır pencereye söyler, `boundsOnTheScreen` pencerenin yerini
        katar. Bir diyalog penceresi tek başına yakalanır (perde kendi saydamlığıyla), açılır pencerenin yuvarlak
        köşelerinin dışı pencere zeminidir, imleç bir pencereden ötekine geçerken ayrıldığı pencereye çıkış elle
        verilir.
    *   Ölçüler (2026-11-26, 3. aşama): yarım yoğunlukta çizilen bir çerçevede metnin genişliği küçük piksel
        boyutlarında doğrusal değil (gövde stili 124 yerine 118); böyle bir test kısa sözcüklerle ve en küçük
        genişlikle yazıldı. Android 14'ün doğrusal olmayan yazı ölçeği büyük bir metni daha az büyütür. Pencere
        sınırları (`boundsInWindow`) pencereyle kırpılır: bir açılır pencerenin içi ekranda okunur (`boundsInRoot` ve
        pencerenin yeri). Bir katlanmanın bölmelerin kaçındığı şeridi burada `WindowFold.bounds`'un kendisi.
    *   Tarihler (2026-11-26, 4. aşama): metin dolu bir alana dokunmak bir büyüteç bırakıyor ve Robolectric'te yüzeysiz
        olduğu için test kapanırken düşüyor: alana odak bir dokunuşla değil `requestFocus`'la veriliyor. Popover'ın
        dışına basış ona `pressBesideThePopup`'la söyleniyor; pencere genişliği `LocalWindowInfo` yerine testin
        `@Config(qualifiers = …)`'ıyla veriliyor, açılır pencere de onu görsün diye.
*   **Demo'nun testleri Robolectric'te (2026-11-27, 12.6):** bugünkü demo'nun masaüstünde koşan 27 test sınıfı
    taşındı (306 test). Taşınırken çıkanlar:
    *   Klavye kipine geçen Android odağı hemen ilk denetime verir: o denetime sonra `requestFocus` demek hiçbir şey
        istemez. Bir ucu sınayan test (`HorizontalScrollFrameTest`) önce başka bir düğmeye odaklanıyor.
    *   Penceresinin dışında kalan bir düğümün `boundsInRoot`'u hiçe kırpılır: uzağa kaydıran test düğümün
        kırpılmamış sınırlarını okuyor. Yana kayan bir çerçevenin içindeki bir düğüme `performScrollTo` sayfayı
        kaydırmıyor: kartı önce görünür yere getiriliyor.
    *   Masaüstüne ya da web'e özgü testler gelmedi: web yazı tiplerinin ön yüklemesi (`WebFontPreloadTest`), başka bir
        platformun ölçüleriyle çizim (`PlatformType`), web adresleri ve tarayıcı geçmişi (yerine bağlantılar,
        Navigation 3'ün yığını ve onun kaydedilip geri okunması sınanıyor), dilden ve tanılamadan önceki ayar kayıtları
        (Android demo'sunun eski bir kaydı yok).
    *   Ölçüler Android'inkiler: sayfalamanın öğesi 40 dp, çevresinde 48 dp'lik dokunma hedefi; kartın "Kitap" penceresi
        katlanabilirin 841 × 701 dp'lik iç ekranı, kat yeri ortada ve kalınlıksız; telefonların yoğunlukları ldpi'den
        xxxhdpi'ye.
*   **`lifecycle`'ın lint kuralları (2026-11-05):** etkinlik ve Compose `lifecycle` 2.9.4 getiriyor; onun lint jar'ı AGP
    9.5'in lint'inde yüklenemiyor ve uyarılar hata sayıldığı için demo'nun lint'i duruyordu. Demo 2.11.0'ı açıkça
    istiyor (`gradle/libs.versions.toml`); `lifecycle`'ın kütüphaneleri kendi aralarında tek sürümde kalıyor.
