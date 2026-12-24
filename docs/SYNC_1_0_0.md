# 🔄 Compose Multiplatform 1.0.0'a Eşitleme

Bu belge, bu kütüphanenin 0.4.0'dan (`59c25b16`) Compose Multiplatform kütüphanesinin 1.0.0'ına (`v1.0.0`, `3a3cef7b`) geçişinin planıdır: ne eksik, ne zaten var, ne Android'i ilgilendirmiyor, işin sırası ve sahibinin kararları. 12.8'in ilk adımıdır ([JETPACK_COMPOSE_LIBRARY.md](./JETPACK_COMPOSE_LIBRARY.md), 11. ve 13. bölüm); yayının kendisi bu plana dahil değildir ve sahibinin ayrı onayını bekler.

*   **Ölçü etikettir, klasör değil:** o deponun çalışma ağacı 1.1.0'a geçti. Her şey `git show v1.0.0:<dosya>` ve `git diff 59c25b16 v1.0.0 -- <yol>` ile okunur.
*   **Kural değişmedi:** kod elle yazılır; o kütüphanenin hiçbir modülü, aracı ya da testi bağımlılık olmaz.
*   **İşaretler:** ✅ bitti, ☐ açık.

## 1. Farkın büyüklüğü (2026-12-23)

| Ne | Fark |
| :--- | :--- |
| Genel API, foundation | 2 yeni sınıf, 5 değişen; +498 −234 üye |
| Genel API, components | 12 yeni sınıf, 9 kalkan, 56 değişen; +155 −190 üye |
| Genel API, testing, material3, annotations | Fark yok |
| Kütüphane kodu | foundation 38 dosya (+2.184 −844), components 376 dosya (+10.366 −3.811) |
| Ekran görüntüleri (Android) | 14 sahne, 28 görüntü |
| Token'lar | `tokens.json`'a iki yeni bölüm: ikon boyutları ve gölge rolleri; kütüphanede ayrıca `PantrixOpacity` |
| Testler | 33 yeni dosya, 114 değişen |
| Demo | 8 yeni örnek, `PantrixProgressCircle` "Elements"e taşındı; 146 çeviri dosyası |
| Maestro | 9 sayfanın akışı ve kabuğun açılışı |
| detekt kuralları | Yeni kural `DrawnPastTheFile`; `UntaggedControl` grafiklere bakıyor |

## 2. Eksikler, işin sırasıyla

### 2.1 foundation

*   ✅ **Kıran:** `PantrixStrings.English.copy { close = "…" }`; kurucu genel değil, sözcükler `PantrixStrings.Words`'te. Android'in üç eksik alanı (`dropFilesHere`, `orChooseFiles`, `saveFile`) eksik kalır.
*   ✅ Yeni sözcükler: `minusSign`, `named`, `valueRange`, `sentenceSeparator`, üç dilde; Arapçada eksi işaretinin yönü.
*   ✅ `PantrixOpacity`, `ShapeRole.ExtraLarge`, `ComponentTokenOverrides`'ın `flags` ve `millis`'i, `PantrixTimePoint.parseDateMath`'in farksız yazılmış anı.
*   ✅ `PantrixIcons`: `Home`, `Bell`, `Grid`, dokuz dolu ikon ve `all`.
*   ✅ Android'in erişilebilirlik ayarları uygulama açıkken izlenir (`ContentObserver`).
*   ✅ `contentColorFor(onSurface)`; penceresi boyutsuzken tanılamanın susması.

### 2.2 components: elements, inputs, container, navigation, overlay

*   ✅ **Kıran:** `TabBadge` ve `NavigationBadge` yerine `ItemBadge`; `showLabels` yerine `NavigationLabels`; `PantrixDialog` ve `PantrixSheet`'te `title` `modifier`'dan sonra; `PantrixProgressCircle` `elements.progresscircle`'da; bölücünün `DefaultThickness` ve `DefaultStartIndent`'i kalkar; yan menü rayının tooltip etiketi `Sidebar_<anahtar>.Tooltip_<öğe>`.
*   ✅ Yeni API: rayın `footer` ve `alignment`'ı, `TabItem`'ın `leading` ve `trailing`'i, `PantrixTopBar`'ın `expandedTitleStyle`'ı, `pantrixTextLinkStyles`, katman renklerinin `content`'i, `PantrixPopover`'ın `passesPresses`'i.
*   ✅ Davranış: gezinmede ok tuşları; basıştan sonra okla yürürken odak halkası; çıpası görünümden kayan katmanın kapanması; hatalı ilk alanın dokunma kipinde görünüme gelmesi; klavye açılırken tek satırlı alanın bütünüyle görünür kalması; Enter'ın `keyboardActions`'ı.
*   ✅ Görünüş: kart, dialog ve popover içindeki yazı `body`; ikon düğmesindeki rozetin kesilmemesi; düğme grubunun çizgisi; rayda ikonsuz satırın ilk harfi; `PantrixKeycaps`'in eşit boyu.

### 2.3 components: data ve date

*   ✅ `PantrixGraph`'ın `panning`'i (`GraphPanning.TwoFingers`) ve kendi düğmelerinin altında kalmayan kartları.
*   ✅ Kod bileşenlerinde sekmenin dört boşluk genişliği ve sekme olarak kopyalanması.
*   ✅ Android'e bağlı fare ve klavye: tablonun başlık ucunu sürüklemek, kaydırma çubukları, carousel'in düğmeleri, satırların oklarla kayması; basılı tutulan okun basıldığı kadar kaydırması.
*   ✅ Ağaçta hızlı basılan her okun bir adım atması; iki ağaçta `trailing` ve `rowAction` `style`'dan önce (**kıran**).
*   ✅ `annotation` rengi, kopyanın ikinci kez söylenmesi, tooltip'li kopyalama düğmesi, takvimde seçilemeyen aralığın iki ucu.
*   ✅ Saat seçici, seçim yokken seçilebilen ilk değerden açılır; Elastic seçicinin kutuları dilin rakamlarıyla yazılır, sözleri saatle birlikte ilerler.

### 2.4 components: chart

*   ✅ **Kıran:** `stacking` ve `orientation`; bütün grafiklerde tek parametre sırası; `RadialGrid`, `ChartColorScale`, `ChartColorBand`, `ChartDecimationAlgorithm`, `BubbleSizes`, `SankeyAlign.Start` ve `End`.
*   ✅ `ChartDataLabels`'ın `priority`'si; tuşla gidilen yerin ve yakınlaştırılan bölümün ekran okuyucuya söylenmesi.
*   ✅ Çizim: çok noktalı grafiklerin hızı, çizginin üstüne binmeyen etiketler, Sankey'in düzeni ve son iki sütununun adları, Gantt'ta üst üste binen adlar, pastanın dışındaki sözlerin kayması, tooltip'te uzun değer.

### 2.5 Çevresi

*   ✅ Testler, 14 sahnenin görüntüsü, ABI dökümleri, bilinen farklar, token denetimi.
*   ✅ detekt kuralları, demo'nun örnekleri ve çevirileri, Maestro akışları.
*   ✅ Rehberler, beceri, README, değişiklik günlüğü; sabitleme `v1.0.0`'a.

## 3. Burada zaten olanlar

Bu kütüphanede bulunup düzeltilen ve 1.0.0'la o kütüphaneye de giren şeyler; yalnızca iki yazılışın aynı davrandığına bakılır:

*   klavyeyle açılan seçim listesinin seçili satırda, saat seçicisinin saatte başlaması;
*   duran bir farenin, grafiğin tuşlarla gittiği yeri geri almaması (`StillMouse`);
*   `visualTransformation` alan metin alanlarının ve gizli kurucuların olmaması: bilinen farkların 34 satırı silinir.

## 4. Android'i ilgilendirmeyenler

*   iPhone Duo'nun dikey barı, VoiceOver'ın kayıt okuması, tarayıcının yazı tipleri ve sayfayı durduran karşılaştırma, Apple işaretlerinin kalınlığı, masaüstünde ve tarayıcıda farenin basışıyla gelen odak.
*   `PantrixText`'in ortadan ve baştan kesilmesi: Android'de Compose bunu kendisi yapar. Demo'nun örneği yine gelir.

## 5. Kendi açık maddelerimiz

Eşitlemeyle kapananlar ([OPEN_ITEMS.md](./OPEN_ITEMS.md)): sistem ayarlarının izlenmesi, `title`'ın yeri, dokunma kipinde odak almayan seçim, fare ve klavye, sekmenin genişliği ve bunların bekleyen testleri.

1.0.0'dan önce ayrıca kapatılabilecekler:

*   ✅ takvimin ay düğmeleri cihazda 48 dp'den alçak;
*   ✅ kalem tutamaçlarda yeniden boyutlandırma imleci almıyor;
*   ✅ tablonun odakla gelen sütun adı kutunun 2 dp altında kalıyor;
*   ✅ dolgulu tarih ve saat alanlarının durum alan biçiminin testi yok;
*   ✅ görüntü denetimi, burada hiç yazılmamış bir sahneyi görmüyor;
*   ✅ Compose 1.13'ün kullanımdan kaldırdığı üç API; duyulmayan Escape dalı;
*   ✅ değişiklik günlüğünde detekt kuralları yok;
*   ✅ adaptive kuralların görseli yok;
*   ✅ katman pencerelerinin test yardımcıları `ui/testing`'de değil.

Başkasını bekleyenler açık kalır: Kotlin'in ABI denetimi, `navigationevent`'in sürümü, Robolectric'in dokunma kipi.

## 6. Doğrulama

*   Bütün testler, `checkParity`, `checkImageParity`, `verifyRoborazzi`, lint, detekt, Kotlinter, `:ai:mcp:test`, kapsama ve boyut.
*   Emülatörde değişen sayfaların akışları; bütün akışlar yayından önce bir kez.

Sonuç (2026-12-24):

*   Kütüphanenin 6.528 testi (foundation 588, components 5.873, testing 40, material3 27), demo'nun 314'ü, iki örneğin 26'sı, build-logic'in 202'si, detekt kurallarının 30'u ve `:ai:mcp`'nin 46'sı geçti. Satır kapsaması %97,8 (51.170/52.342).
*   `checkParity`, `checkImageParity`, `checkKotlinAbi`, `verifyRoborazzi`, Android lint, detekt ve Kotlinter temiz.
*   Boyut: foundation 800,1 KB'tan 825,1 KB'a, components 8.148,1 KB'tan 8.371,9 KB'a, testing 34,0 KB'tan 40,7 KB'a çıktı. foundation'ın ve testing'in bütçesi yükseltildi, components bütçesinin içinde.
*   Emülatörde (Android 14, 411 dp) değişen sayfaların 45 akışı, aynı emülatör yarı açık katlanabilirken üç akış geçti. `component_page` ilk koşuda boş ekranla düştü: uygulama verisi temizlendikten bir saniye dolmadan açılıyordu; `launch_fresh.yaml` artık bekliyor ve akış geçti.
*   Eşitlemeden sonra 134 akışın 101'i geçti: 36'sı gerçek bir telefonda (Galaxy S10e, Android 12), 85'i emülatörde, 20'si ikisinde de. Kalan 33'ü koşturulmadı, sahibi beklememeyi seçti (2026-12-24). Koşmayanların sayfaları Robolectric'te iki dilde sınanıyor: düğmeler, chip, rozet, ikon, seçim kontrolleri, dolgulu alanlar, menü, modal, snackbar, tooltip, komut paleti, tanılama, breadcrumb ve temellerin beş sayfası.
*   Üstünde gezinen bir kalemle, donanım klavyesiyle ve TalkBack'in sesiyle denenmedi.

## 7. Sahibinin kararları

2026-12-23'te soruldu ve yanıtlandı:

| Konu | Karar |
| :--- | :--- |
| Uyum sözü | Compose Multiplatform kütüphanesininkinin aynısı: 1.x'te kaynak uyumu tutulur, derlenmiş hâlin uyumu tutulmaz. `CONTRIBUTING.md`'ye yazılır |
| Kendi açık maddelerimiz | 5. bölümdekilerin hepsi 1.0.0'dan önce kapanır, adaptive kuralların görseli de Türkçe ve İngilizce |
| Katman pencerelerinin test yardımcıları | 1.0.0'da `ui/testing`'in genel API'si; o kütüphanede karşılığı olmadığından bilinen fark |
| Boyut bütçesi | Aşan modülünki yeni boyutuna göre yükselir, ne kadar büyüdüğü raporda söylenir |
