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
*   [ ] **Görüntü denetimi, bugünkü kütüphanede olup burada olmayan bir sahneyi görmüyor (2026-11-25).**
    *   Nerede: `build-logic/.../parity/CheckImageParityTask.kt`.
    *   Ne: denetim bu modülün görüntülerinden yola çıkıyor; bitmiş bir paketin bileşeninin sahnesi burada hiç yoksa
        (0.2.1'le gelen `PantrixKeycaps`'inki yazılmasaydı) bir şey söylemiyor. Önizlemeleri `ComponentPreviewsTest`,
        ABI'yi `checkParity` tutuyor; sahneyi tutan yok.
    *   Öneri: denetim, izlenen commit'in Android görüntülerinden adı `Pantrix<Ad>` olup ABI dökümünde `Pantrix<Ad>`
        fonksiyonu `parity/complete.txt`'deki bir pakette duranları da okusun; burada karşılığı olmayan her biri bir
        bulgu olsun.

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
*   [ ] **0.2.1'in 1. aşamaya getirdiği iç parçaların bir kısmı, onları kullanan bileşenlerle gelir (2026-11-25).**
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
*   [ ] **Bugünkü kütüphanenin metin alanı testlerinden altısı Android'de tutmuyordu (2026-11-25, 2. aşamada).**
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
*   [x] **Bileşenler 12.4'ün 2. aşamasıyla bütçesini aştı (2026-11-25).** Kapandı (2026-11-25): sahibinin kararıyla
    `updateBundleSize`, 1265064 bayt (1235,4 KB); 2. aşamanın teslimine girdi.
    *   Nerede: `ui/components/size-budget.txt`.
    *   Ne: release AAR'ı 1123,0 KB, bütçe 815,5 KB (307,4 KB fazla). 1. aşamanın sonunda 741,3 KB'tı; artışın çoğu
        sekiz metin alanı (ortak motorları, stilleri, renkleri ve önizlemeleriyle), kalanı 0.2.1'in getirdikleri
        (`PantrixKeycaps`, kaydırma çubuğu, `FileDrop`'un yeni sözleri). Bütçe 1. aşamada yüzde 10 payla yazılmıştı; her
        aşama yeni bileşen getirdikçe aşılacak.
    *   Öneri: `./gradlew :ui:components:updateBundleSize`; bütçeyi yükseltmek sahibinin kararı. Bütçenin her aşamanın
        sonunda yeniden yazılması da bir seçenek.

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
