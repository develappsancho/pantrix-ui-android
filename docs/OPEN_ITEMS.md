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

## 3. Temel

*   [ ] **Sistem ayarları değişince okunmuyor (2026-11-05).**
    *   Nerede: `ui/foundation/.../platform/PlatformDetection.kt` (`systemIsInHighContrast`, `systemReduceMotion`,
        `systemDifferentiatesWithoutColor`), onları okuyan `rememberPantrixPlatform` ve temanın hareketi; bugünkü
        kütüphanenin `PlatformDetection.android.kt`'si de aynı.
    *   Ne: üçü de ayarı (`Settings.Secure`, `Settings.Global`) bileşim sırasında bir kez okur ve değişimini izlemez.
        Uygulama açıkken "yüksek karşıtlıklı metin" ya da animasyon ölçeği değişirse halka ve hareket, ekran yeniden
        kurulana dek eskisi gibi kalır: bu ayarlar bir yapılandırma değişikliği doğurmaz. Emülatörde halkanın 3 dp'ye
        kalınlaştığı ancak uygulama yeniden açılınca görüldü; açıkken değiştirmek denenmedi.
    *   Öneri: bir `ContentObserver` ile ayarın adresini (`Settings.Secure.getUriFor`) izleyip değeri bir duruma koymak,
        iki kütüphanede birlikte; ya da rehberde yeniden açılınca geçerli olduğunu söylemek. Sahibinin kararı.
*   [ ] **KDoc'taki rehber başvuruları bu projede yok (2026-11-05).**
    *   Nerede: foundation'ın KDoc'u, bugünkü kütüphanenin rehberlerine (`docs/guide/<anahtar>/…`) başvuruyor.
    *   Ne: rehberler 12.7'de bu projeye gelir; o zamana dek başvurular burada var olmayan dosyaları gösteriyor.
    *   Öneri: 12.7'de rehberler yazılırken başvurular onlara bağlanır, olmayan bir rehber kalmaz.
*   [ ] **Robolectric'te bir durum değişikliği, saat ilerletilince duyurulmuyor (2026-11-05).**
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

*   [ ] **Sonraki aşamaların bileşenlerini kullanan testler bekliyor (2026-11-05).**
    *   Nerede: bugünkü kütüphanenin `ui/components/src/commonTest`'i; bu projenin `ui/components/src/test`'i.
    *   Ne: 1. aşamada bugünkü kütüphanenin `common`, `container.surface` ve `elements` testlerinin hepsi geldi; birkaç
        test ise henüz yazılmamış bileşenlerle birlikte sınıyor ve dosyasının o testleri sonraya kaldı:
        *   bütünüyle: `IntrinsicHeightTest` (liste satırı, metin alanları), `PointerOverTest` (kart, sekmeler,
            sayfalama), `TypedTextIsNeverReportedTest` (alanlar, seçiciler, komut paleti, JSON görünümü);
        *   `BadgeColorsTest`'in sekmedeki rozeti, `ComponentDiagnosticsTest`'in metin alanlı iki testi,
            `ContentColorTest`'in karttaki ikonu, `EdgeOfNoWidthTest`'in metin alanı, `TextSpansTest`'in alandaki
            vurgusu, `TextColorTest`'in dokuz testinden yedisi (kart, iskele, sekmeler, alanlar);
        *   `FocusRingColorTest`'in kenar çubuğu, menü ve kendi dolgusu olan denetim testleri, `STANDING`'in kart,
            sekme ve katlanan iz örnekleri;
        *   ekran görüntülerinde `LinesOnAFillScene` (kart, sekmeler, menü).
    *   Öneri: her aşama, getirdiği bileşenlerin kullandığı bu parçaları da getirir; sonuncusu kapanınca madde kapanır.
*   [ ] **Bileşenlerin ve `ui/testing`'in boyut bütçesi boş modülünki (2026-11-05).**
    *   Nerede: `ui/components/size-budget.txt`, `ui/testing/size-budget.txt`.
    *   Ne: `checkBundleSize` iki modülde düşüyor: bileşenler 741,3 KB (bütçe 0,8 KB), `ui/testing` 30,3 KB (0,8 KB).
        Bütçeler 12.3'te modüller boşken yazılmıştı.
    *   Öneri: `./gradlew :ui:components:updateBundleSize :ui:testing:updateBundleSize`; bütçeyi yükseltmek sahibinin
        kararı.

## 5. Demo

*   [ ] **Demo'nun simgesi şablonunki (2026-11-05).** Bugünkü demo'nun simgesi (sitenin #2264FF üstündeki P'si) 12.6'da
    gelir.

## 6. Notlar

*   **Bugünkü kütüphanenin masaüstünde koşan testleri Robolectric'te (2026-11-05):** onun `commonTest`'i JVM'de,
    masaüstünde koşar; burada Android'in penceresinde. Taşınırken iki fark çıktı ve testlerin yardımcıları onları
    karşılıyor (`ui/components/src/test/.../TestSupport.kt`, `ColorsTestSupport.kt`):
    *   Pencere dokunma kipinde başlar: odağa bakan ya da tuşa basan bir test içeriğini `setKeyboardContent` ile,
        klavye kipindeki bir pencerede gösterir. Android, pencere dokunma kipinden çıkınca odağı ilk denetime verir ve
        odaktaki denetim gidince de verir: halkasına bakılan bir yerin dışında odak için `FocusAway` durur.
    *   Bir pencere yalnızca istenince çizilir: çizilmiş olana dayanan bir test (bölme düğmesinin hapı) önce bir kez
        yakalar. Uzun basışın büyüteci Robolectric'te yüzeysiz kaldığından seçimin testi Android 8.1'de koşar.
*   **`lifecycle`'ın lint kuralları (2026-11-05):** etkinlik ve Compose `lifecycle` 2.9.4 getiriyor; onun lint jar'ı AGP
    9.5'in lint'inde yüklenemiyor ve uyarılar hata sayıldığı için demo'nun lint'i duruyordu. Demo 2.11.0'ı açıkça
    istiyor (`gradle/libs.versions.toml`); `lifecycle`'ın kütüphaneleri kendi aralarında tek sürümde kalıyor.
