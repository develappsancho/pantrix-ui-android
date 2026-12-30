# Değişiklik Günlüğü

English: [CHANGELOG.md](./CHANGELOG.md)

Pantrix UI Android'de nelerin değiştiği, kütüphaneyi kullanan biri için.

- **Biçim:** bu dosya [Keep a Changelog](https://keepachangelog.com/tr-TR/1.1.0/)'a, sürümler [Semantic
  Versioning](https://semver.org/lang/tr/)'e uyar.
- **Sürümler:** kütüphanenin kendi numaraları vardır. Her sürüm, Pantrix UI'ın Compose Multiplatform kütüphanesinin
  hangi sürümünün API'sini izlediğini söyler (`README.tr.md`, "Sürümler").
- **Kıran değişiklikler:** 1.x içinde bir sürümle derlenen bir uygulama sonraki her sürümle olduğu gibi derlenir;
  [CONTRIBUTING.tr.md](./CONTRIBUTING.tr.md#uyumluluk) bunun sözünü verir. Bunu kıran bir değişiklik 2.0.0'ı bekler ve
  **Kıran** diye işaretlenir.
- **Neyin satır aldığı:** [CONTRIBUTING.tr.md](./CONTRIBUTING.tr.md#değişiklik-günlüğü) hangi değişikliğin satır
  aldığını ve satırın nasıl yazıldığını söyler.

## [Yayınlanmamış]

## [1.1.0] - 2026-12-30

1.1.0, 1.0.0 üstüne kurulan uygulamaların istediklerini getirir ve Pantrix UI'ın Compose Multiplatform kütüphanesinin
1.1.0'ının API'sini izler. Bir listenin satırı bütünüyle bir anahtar ya da onay kutusu olabiliyor, paylaşım sayfası
dosya alıyor, bir veri tablosunun satırları başlıkların altında gruplar hâlinde duruyor ve bir kısayol, yazılan karakter
olabiliyor. Sankey grafiğinin, yığılmış çubukların, durum izleyicinin, liste ve ayrıntının, gezinme rayının, kenar
çubuğunun, sheet'in ve dolgulu metin alanının daha ince ayarları var. Yarım bir tarih formun gönderilmesini engelliyor,
TalkBack bir grafiğin her serisine basıyor, bir modal açıldığı sayfanın yazı boyunu koruyor ve Türkçe bir "fi" noktasını
koruyor. 1.0.0'daki bir uygulama onunla olduğu gibi derlenir; yalnızca `HapticType` üzerindeki `else`'siz bir `when`
yeni bir değeri saymalıdır.

Şunların derlenmiş biçimi değişti, bu yüzden Pantrix üstüne kurulu bir kütüphane 1.1.0 için kendi sürümünü yayımlar:
`PantrixDataTable`, `PantrixListItem`, `PantrixSankeyChart` ve `PantrixStatusTracker`; `ChartStyle`, `DataTableStyle`,
`FilledTextFieldStyle`, `ListDetailScaffoldStyle`, `NavigationRailStyle`, `SheetStyle`, `SidebarStyle`, `SankeyLink`,
`StatusBlock` ve `TestShareSheet`'in kurucuları; `FilledTextFieldColors` ve `SheetColors`'ın kurucusu ve `copy`'si; ve
`PantrixShortcut`'ın `keys` ve `written`'ı.

### Eklenenler

#### Foundation

`com.pantrixui.android:foundation`

- `ShareSheet.share` dosya da gönderiyor, bir resim de, yanlarında bir metinle; `ShareSheet.takesFiles` sayfanın bunu
  yapıp yapmadığını söylüyor: Android'in seçicisi yapıyor. Dosyaları seçilen uygulamaya kütüphanenin kendi sağlayıcısı
  ödünç veriyor, `<uygulamanın kimliği>.com.pantrixui.android.shared`; onu uygulamaya `foundation`'ın manifesti ekliyor.
- `PantrixShortcut('?')`, hangi tuşta olursa olsun, yazılan karakterle bir kısayol: `PantrixKeycaps` onu bir kapağa
  yazıyor, `Modifier.onShortcut` bir alanın yazmadığı yerde çalıştırıyor.
- `HapticType.KeyPress`, uygulamanın çizdiği bir klavyenin tuşu için: Android'in klavye dokunuşu. Uygulamanın
  `HapticType` üzerindeki `else`'siz bir `when`'i onu da saymalı.
- `PantrixStrings.spaceKey`, boşluk tuşunun bir kapakta nasıl anıldığı, ve onun için `PantrixShortcut.keys` ile
  `written`'ın `strings`'i: Türkçe bir sayfa "Boşluk" diyor.

#### Bileşenler

`com.pantrixui.android:components`

- `PantrixSankeyChart` `labels` alıyor: her düğümün saydığı miktar, adından sonra, `ChartDataLabels`'ının `format`'ının
  yazdığı gibi, örneğin bütünün bir payı olarak. İkisine birden yer yoksa ad kısalıyor, değer duruyor.
- `SankeyLink.color`: bir akışın, bandında ve tooltip'teki satırında, çıktığı düğümünki yerine kendi rengi.
- `PantrixDataTable` `rowGroup` alıyor, bir satırın içinde olduğu `DataTableGroup`: art arda gelen satırlarının üstünde,
  kolonları boydan boya geçen, grubun adını ve sayısını yazan bir başlık duruyor; tabloda da, dar bir tablonun dönüştüğü
  listede de. `groupHeader` ikisinin yerine başlığın içini çiziyor, `DataTableStyle.groupMinHeight` onu bir satırdan
  alçak ya da yüksek yapıyor.
- `PantrixListItem` `supportingLeading` alıyor: açıklamasından önce, onun ilk satırının ortasında bir etiket, küçük bir
  ikon ya da bir nokta. İkisine yer yoksa açıklama kesiliyor.
- `NavigationRailStyle.indicatorHoldsLabel` ile bir `PantrixNavigationRail`'in hapı bulunulan hedefin ikonunu ve
  etiketini birlikte sarıyor; `indicatorShape` hapın şekli.
- `FilledTextFieldStyle`'da yazılanın ve yer tutucunun kalınlığı için `textWeight` ve `placeholderWeight`, etiketin boş
  bir alanın üstünde de küçük durduğu ve yer tutucunun altında kaldığı `keepsLabelRaised` var.
  `FilledTextFieldColors.outline` dinlenirken çizilen çerçeve.
- `SheetStyle`'da başlığın ve çarpının sheet'in kenarlarından uzaklığı olan `horizontalPadding`, bir yan sheet'in
  çarpısını çerçeveli bir düğmenin içine alan `closeButtonShape` var. `SheetColors`'ın `closeContainer`'ı ve
  `closeBorder`'ı o düğmenin.
- `PantrixListItem` `checked` ve `onCheckedChange` alıyor: bütünüyle bir anahtar ya da onay kutusu olan
  (`ListItemControl`) bir satır. Neresine basılsa çevriliyor, TalkBack'e tek bir denetim ve bir yere götüren satırlarla
  aynı hizada. `controlPosition` denetimi satırın sonuna ya da başına koyuyor.
- `StatusBlock.fraction` bir `PantrixStatusTracker`'ın bloğunu kısmen dolduruyor, `highlighted` bloklarının bir
  aralığının altına çizgi çiziyor.
- `ChartStyle.stackGap` yığılmış çubukların parçalarını birbirinden ayırıyor.
- `ListDetailScaffoldStyle.besideFrom`, `SupportingPaneScaffoldStyle`'daki gibi, listeyle ayrıntının hangi genişlik
  sınıfından başlayarak yan yana durduğu: dik tutulan bir tablet için `Medium`, geniş bir yere kadar tek panel için
  `Large`.
- `SidebarStyle.headerDivider` bir `PantrixSidebar`'ın başlığının altındaki çizgiyi kaldırıyor.

#### Testler

`com.pantrixui.android:testing`

- `TestShareSheet` bir ekranın gönderdiği dosyaları, her paylaşımı metni ve başlığıyla, `sharedFiles`'ta (`SharedFiles`)
  tutuyor; `TestShareSheet(takesFiles = false)` hiç dosya almayan bir sayfa. `performShortcut`, bir karakter olan
  kısayolu Android'in kendi klavyesinde hangi tuşlardaysa onlarla yazıyor.

### Değişenler

#### Bileşenler

`com.pantrixui.android:components`

- `PantrixElasticDatePicker`'ın `timeWindowButtons`'ı, alanın yanında durunca aralığın sözlerine yer kalmıyorsa,
  telefonda olduğu gibi, alanın altına iniyor.
- `PantrixTwoPane` her panelin içeriğine panelin yerini pencere olarak söylüyor: `PantrixTheme.window` ve
  `PantrixTheme.layout` dar bir panelde de bütün pencereyi söylüyordu, panel iskeletlerinde ise hiç öyle değildi.
- Kat yeri yerinin içinden dik geçen, düz açılmış bir katlanabilirde `PantrixListDetailScaffold` listeyi ve ayrıntıyı en
  az genişliklerinden, `minListWidth` ve `minDetailWidth`'ten başlayarak yan yana gösteriyor: yanında bir ray duran
  böyle bir ekran ona tek panel bırakıyordu.
- Yalnızca okunan, `onClick`'i ya da `onCheckedChange`'i olmayan bir `PantrixCheckbox`, `PantrixRadioButton` ve
  `PantrixSwitchButton` dokunma hedefi ayırmıyor: kendisi basılan bir karttaki, kartın koyduğu yerde duruyor. Devre dışı
  olan hedefini koruyor.

#### Araçlar

`com.pantrixui.android:detekt-rules`

- `UntaggedControl`, `onClick` verilip `tagKey` verilmeyen `PantrixCard` ve `PantrixTag`'i de bildiriyor.
- `UntaggedControl`, `onCheckedChange` verilip `tagKey` verilmeyen bir `PantrixListItem`'ı bildiriyor.

#### Kodlama asistanları

`com.pantrixui.android:mcp`

- `PantrixMcp.server()`, protokolün Kotlin SDK'sının 0.16.0 yerine 0.17.0'ının `Server`'ını veriyor. Kendi başına
  çalışan jar da 19 MB yerine 23 MB: SDK'nın artık getirdiklerini, lisanslarıyla birlikte paketliyor.

### Düzeltilenler

#### Foundation

`com.pantrixui.android:foundation`

- `PantrixStrings.timeWords`'ün sözleri paketlerinin `digits`'iyle sayıyor: 0–9 rakamları verilen bir Arapça paket "15
  gün önce"yi Arapçanın kendi rakamlarıyla yazıyordu.
- `locale`'i Türkçe, Azerbaycanca, Kırım Tatarcası, Gagavuzca, Kazakça ya da Tatarca olan bir temada "fi"nin i'si, başka
  bir dile ayarlı bir cihazda da, noktasını koruyor: Plus Jakarta Sans, birçok yazı tipi gibi, ikisini noktasız bir
  i'yle tek harf olarak çiziyor; o dillerde bu başka bir harf ve "grafik", "grafık" diye okunuyordu.
  `PantrixTheme.typography`'nin rolleri harflerin ayrı çizilmesini `fontFeatureSettings` ile istiyor, bir stilin kendi
  istediğinin yanında.

#### Bileşenler

`com.pantrixui.android:components`

- Bir formun alanına bağlı `PantrixDateTextField`, `PantrixDateFilledTextField`, `PantrixTimeTextField` ve
  `PantrixTimeFilledTextField`, yazılan kabul ettikleri bir gün ya da saat etmediği sürece formu tutuyor: zorunlu
  olmayan bir tarih yarım yazıldığında ya da alanın sınırlarının dışında kaldığında form tarihsiz gönderiliyordu.
  `FormState.reset` böyle rakamları da siliyor.
- `enabled` olmayan bir `PantrixTextArea` ve `PantrixFilledTextArea`, `maxLength`'ini aşan metniyle formu tutmuyor: onu
  kimse kısaltamazdı. Hatası da, bir tarih ya da saat alanınınki gibi, alan kapanınca gidiyor.
- Bir cihaz katlanınca ya da döndürülünce daralan `scrollable` bir `PantrixTabs` satırı seçili sekmesini görünürde
  tutuyor: sekme satırın kenarının dışında kalıyordu.
- `PantrixDataTable`'ın `fitsContent` olan bir kolonunda, satırlar onun sırasında olsun olmasın başlığına ve birkaç
  kolonlu bir sıradaki yerine yer var: `sortedHeaderTextStyle`'ı daha dar olan bir başlık kesiliyordu.
- Yedi günden dar bir takvim, yerleştirilmeden önce sorulduğunda, `Modifier.height(IntrinsicSize.Min)`'in sorduğu gibi,
  ne kadar yüksek olduğunu doğru söylüyor: kapladığından azını söylüyor ve altındakinin üstüne taşıyordu.
- TalkBack bir `PantrixChart`'ta ve yuvarlak grafiklerde bir yerin her serisine basabiliyor, ötekilere o yerin adlarıyla
  anılan eylemleri olarak; `ChartTooltip(shared = false)` iken gösterdiği yer de o serinin: yalnız ilk seriye
  basılabiliyordu.
- Liste olarak gösterilen bir `PantrixDataTable`'ın `selectedCell`'inin çerçevesi bir kaydın iki satırının arasından
  fazla taşmıyor: üstündeki sözlerden geçiyordu.
- `PantrixMeterGroup`'un açıklaması çubuk boyunca `ChartLegendAlignment`'ının dediği yerde, söylenmedikçe ortada
  duruyor: hep başta duruyordu.
- Bir bileşenin TalkBack'e birkaç parçada söyledikleri dilinin kendi işaretiyle, `listSeparator`'la ayrılıyor: saat
  alanlarında, `PantrixElasticDatePicker`'da, rozetli bir gezinme hedefinde, `PantrixDataTable`'da,
  `PantrixDiffView`'da, ağaçlarda, `PantrixJsonView`'da ve `PantrixGraph`'ta. Arapçaya Latin virgülü veriliyordu.
- Bir `PantrixDialog`'un, `PantrixSheet`'in ve `PantrixPopover`'ın içeriği ilk ve son denetiminin odak halkasını bütün
  gösteriyor: kaydırma, halkanın kenardaki yanını kesiyordu.
- Bir `PantrixDialog`'un, `PantrixSheet`'in ya da başka bir modalın içindekiler açıldığı yerin `LocalDensity`'siyle
  çiziliyor: uygulamanın kendi yazı ölçeği orada unutuluyordu.
- `PantrixTextField`'ın KDoc'undaki arama alanı örneği derleniyor.
- `SupportingPaneScaffoldStyle.besideFrom` destek panelini, dediği gibi, adını verdiği sınıfa kadar ana içeriğin üstünde
  tutuyor: `Large` verilen bir stil onu Expanded bir yerde de yanına koyuyordu. Yeri bölen bir kat yeri onu yine yanına
  koyuyor.

#### Araçlar

`com.pantrixui.android:detekt-rules`

- `UntaggedControl`, `modifier`'ı etiketini `Modifier.pantrixTestTag` ile koyan bir kontrolü de, Compose'un
  `testTag`'iyle etiketlenen gibi kabul ediyor: kütüphanenin kendi modifier'ını bildiriyordu.

## [1.0.0] - 2026-12-24

İlk sürüm. Pantrix UI'ın Compose Multiplatform kütüphanesinin 1.0.0'ının API'sini izler.

### Eklenenler

#### Açıklamalar

`com.pantrixui.android:annotations`

- `@PantrixComponent`, `@PantrixExample` ve `@PantrixComponentPart`: bir bileşeni, örneklerini ve parçalarını, Pantrix
  UI'ın Compose Multiplatform kütüphanesinin kendininkileri işaretlediği gibi işaretler.

#### Foundation

`com.pantrixui.android:foundation`

- `PantrixTheme`, bir `DesignPreset` üstünde ya da Pantrix'in kendi görünüşünde, sistem nasılsa açık ya da koyu;
  renkleri, yazı ölçeği, ikon boyutları, şekilleri, aralıkları, yükseltisi, gölgeleri, hareketi, yoğunluğu ve bileşen
  stilleriyle: Pantrix UI'ın tasarım sisteminin token'ları, Compose Multiplatform kütüphanesinin değerleriyle.
  `PantrixTheme.isDark` en yakın temanın koyu olup olmadığını söyler; `PantrixPreviewTheme` bir önizlemenin ekranı
  gösterdiği temadır.
- `xs` 12dp'den `xl` 24dp'ye ikon boyutu ölçeği, `PantrixTheme.iconSizes`, ve bir sayfanın çizdiği gibi çizilen
  gölgelerin ölçeği, `PantrixTheme.shadows` (`Modifier.pantrixShadow`). Bir bileşenin stili ikisinin de bir adımını
  `IconSizeRole` ya da `ShadowRole` ile, ölçeğin dışındakini `IconSizeSpec.Fixed` ya da `ShadowSpec.Fixed` ile ister ve
  başka bir ölçek verilen temayı izler. `PantrixOpacity`, bileşenlerin bir rengin ne kadarını üstlerine ve altlarına
  serdiğini uygulamanın kendi kontrolüne verir; `ComponentTokenOverrides` bir markanın şekillerini, boyutlarını, açıp kapattıklarını
  (`flags`) ve sürelerini (`millis`) bütün stillerde tek seferde ayarlar. `LocalPantrixGround` ve
  `ProvidePantrixGround`, uygulamanın kendi yarı saydam dolgusunun neyin üstünde durduğunu kontrast denetimine söyler.
- Temanın yazı tipi Plus Jakarta Sans, kütüphanenin kaynaklarından (`PantrixTypeface.Default`). Android 7.0 ve 7.1'de
  tek dosya her ağırlığın yerini tutar ve kalını Android kendisi çizer.
- İngilizce, Türkçe ve Arapça `PantrixStrings`, adları her dilin bağladığı gibi bağlayan listeleriyle
  (`PantrixStrings.list`, `ListConjunction`) ve uygulamanın bunlardan birinden yalnızca değişen sözcüklerle kurduğu
  kendi paketi, `PantrixStrings.English.copy { close = "Schließen" }`; metinlerin sırası, rakamları, sayıların yazılışı
  ve bir aramanın harfleri nasıl karşılaştırdığıyla (`fold`, `contains`) `PantrixLocale`; `PantrixDate`, `PantrixTime`,
  `PantrixTimePoint` ve `PantrixClock`'un günleri ve saatleri.
- Uyarlanan pencere: genişlik ve yükseklik sınıflarıyla ve Jetpack WindowManager'ın bildirdiği katlanma çizgilerinden
  duruşuyla `PantrixTheme.window`, `BoxWithPantrixWindow`, `PantrixLayout`, bölmeler ve `Modifier.keepClearOfFolds`.
- Erişilebilirlik: Android'in 48dp dokunma hedefi, klavyenin gördüğü ve yüksek karşıtlıklı metinde kalınlaşan odak
  halkası, cihazın azaltılmış hareketinin, yüksek karşıtlıklı metninin ve renk düzeltmesinin uygulama çalışırken
  izlenmesi, `PantrixModalLayer`, kaydırılan içerikte halkaya yer (`Modifier.scrollPadding`) ve çizdiğinin dışından da
  basılan bir kontrolün dokunma hedefi (`Modifier.checkTouchTarget`).
- Cihazın hizmetleri: pano (`PantrixClipboard`), titreşim, sayılar için klavye, Ctrl+V ile yapıştırma
  (`Modifier.onPaste`), Ctrl ile yazılan kısayollar (`PantrixShortcut`), sistemin pencereleriyle dosya seçici ve
  kaydedici, başka bir uygulamadan bırakılan dosyalar, bir metni başka bir uygulamaya gönderen sistem sayfası
  (`ShareSheet`, `rememberShareSheet`), sistem çubuklarının ikonları ve işaretçi ikonları.
- Otomasyon etiketleri (`Modifier.pantrixTestTag`, `TestTagPolicy`), UI otomasyonuna kaynak kimliği olarak gösterilir;
  çalışan bir ekranın tanılaması (`PantrixDiagnostics`, `Modifier.checkGraphCycles`'la), bileşenlerin olayları
  (`PantrixAnalytics`) ve bazıları bulunulan hedef için dolu çizilen (`HomeFilled`), bütün seti `PantrixIcons.all`'da
  duran `PantrixIcons`.

#### Bileşenler

`com.pantrixui.android:components`

- Öğeler, her biri Pantrix UI'ın Compose Multiplatform kütüphanesinin Android'de çizdiği gibi: rolleriyle `PantrixText`,
  `PantrixAutoText`, `PantrixLink`, `PantrixIcon`, `PantrixImage`, `PantrixDivider`, `PantrixSpinner`,
  `PantrixProgressCircle`, `PantrixSkeleton` ve `PantrixSkeletonText`, `PantrixSurface`, `PantrixAvatar`, `PantrixBadge`
  ve `PantrixBadgedBox`; düğmeler, `PantrixButton`, `PantrixIconButton`, `PantrixButtonGroup` ve `PantrixSegmentButton`;
  seçimler, `PantrixCheckbox`, `PantrixTriStateCheckbox`, `PantrixRadioButton`, `PantrixRadioGroup`,
  `PantrixSwitchButton`, `PantrixChip` ve birinin seçildiği bir sıranın çipi `PantrixChoiceChip`, denetimli ya da bir
  formun alanına bağlı (`rememberFormState`, `Rules`); `PantrixFileDrop` ve `PantrixFileItem`; bir kısayolun tuşları,
  `PantrixKeycaps`; ve bir sütunun ya da listenin kaydırma çubuğu (`Modifier.pantrixVerticalScroll`,
  `Modifier.pantrixScrollBar`). Bir bağlantının altı, Android'deki gibi hep çizilidir; `pantrixTextLinkStyles` onun
  görünüşünü uygulamanın kendi metninin içindeki bir bağlantıya verir.
- Metin alanları, her biri Pantrix UI'ın Compose Multiplatform kütüphanesinin Android'de çizdiği gibi, bir
  `TextFieldState`'te, bir değerde ya da bir formun alanına bağlı: `PantrixTextField` ve `PantrixFilledTextField`; metni
  gösteren düğmesiyle `PantrixSecureTextField` ve `PantrixFilledSecureTextField`; kutusuna sığmayan metni küçülten
  `PantrixAutoResizeTextField` ve `PantrixFilledAutoResizeTextField`; ve sınırı aşılabilen, aşımı sözcüklerle sayan,
  birkaç satırlık `PantrixTextArea` ve `PantrixFilledTextArea` (`TextLimit`). Android dokunarak kullanıldığından bir
  metin alanının onu uzatmak için sürüklenen bir tutamacı yoktur. Bir etiket, alanının boş kalabileceğini ya da
  doldurulması gerektiğini söyler (`optional`, `required`); tek satırlık bir alan metninin yanında sözler tutar
  (`prefix`, `suffix`). Bir metnin nasıl gösterileceği `TextFieldState` alan aşırı yüklemelerin
  `outputTransformation`'ıdır; bir değer alanlar onu olduğu gibi çizer.
- Kaplar, her biri Pantrix UI'ın Compose Multiplatform kütüphanesinin Android'de çizdiği gibi: `PantrixCard` ve
  `PantrixCardSkeleton`, `PantrixAlert`, `PantrixAccordion`, `PantrixEmptyState` ve `PantrixTabs`; bir ekranın
  çerçeveleri, gezinmesi dar bir pencerede altta, geniş birinde başlangıç kenarı boyunca duran `PantrixScaffold`,
  `PantrixBackButton`'ı ve içerik kaydıkça daralan barıyla `PantrixTopBar` (`PantrixTopBarState`,
  `Modifier.topBarScroll`), `PantrixPageScaffold` ve `PantrixLazyPageScaffold`, `PantrixShowcaseScaffold`,
  `PantrixToolbar` ve `PantrixStatusBar`; ve geniş bir pencerenin ve bir katlamanın bölmeleri, sistemin geri hareketiyle
  AndroidX'in navigationevent 1.2.0'ı üzerinden geri giden `PantrixTwoPane`, `PantrixListDetailScaffold`,
  `PantrixSupportingPaneScaffold` ve `PantrixTabletopLayout`. Bir iskeletin gezinmesi, iOS'unki olan dikey bir barda
  durmaz.
- Bir tasarımın hazır ayarların ötesinde istediği yuvalar ve boyutlar: çiplerde, segmentlerde, sekmelerde, etiketlerde,
  menü satırlarında, seçeneklerde ve komutlarda `leading` ve `trailing`; bir sayfanın kendi `heading`'i ve `overline`'ı,
  bir üst barın kendi başlığı; dörder adımlı `TagSize` ve `ListItemSize`; satır içi bir `PantrixButton`; büyük bir
  sayıyı kısa yazan (`compact`) ya da bir şey canlıyken atan (`pulse`) rozetler; kesikli kenarlar ve çizgiler
  (`DividerDash`); stillerde sözlerin yazısı ve kalınlığı, yükseltinin yerine bir gölge, ve `ButtonStyle`'dan ayrı
  `IconButtonStyle`.
- Gezinme: yalnızca altta duran `PantrixNavigationBar`; başlığı, alt yuvası ve hedeflerinin hizasıyla
  `PantrixNavigationRail`; rayı ve kartlarıyla `PantrixSidebar`; ve bağlantılarının altı Android'deki gibi hep çizili
  olan `PantrixBreadcrumb`. Bir bar ve bir ray her etiketi, yalnızca bulunulan hedefinkini ya da hiçbirini yazar
  (`NavigationLabels`); bir sekme ve bir hedef aynı rozeti alır (`ItemBadge`); bağlı bir klavyenin ok tuşları hedeflerde
  seçmeden dolaşır.
- Katmanlar: `PantrixDialog`, `PantrixModal`, `PantrixSheet`, `PantrixPopover`, `PantrixTooltip`, `PantrixMenu` ve
  `PantrixMenuItem`, `PantrixSnackbarHost`, `PantrixSelect` ve `PantrixMultiSelect`, komutlarının kısayollarıyla
  `PantrixCommandPalette` (`PantrixCommand`, `Modifier.commandShortcuts`), gruplarının sayıları ve notları
  (`CommandGroup`) ve uygulamanın kendi bulduğu komutlarla (`searching`), ve temanın tanılamasının bulduklarını bir hata
  ayıklama derlemesinin üstünde gösteren `PantrixDiagnosticsInspector`. Bir seçimin seçenekleri gruplarında, altlarında
  bir not, önlerinde bir işaret ve kutusundan geniş bir listeyle durur. Bir katman katlamanın üstünde durmaz, bir popup
  yanında durduğu şey kaydırılıp görünmez olunca kapanmak ister ve bir popover dışına basışı bastığı şeye geçirebilir
  (`passesPresses`).
- Tarihler ve saatler: bir günü ya da bir gün aralığını seçen ve yıllarında gezinen bir ay takvimi, `PantrixDatePicker`;
  sütunları yirmi dört ya da on iki saatlik `PantrixTimePicker`; rakamları dilin sırasıyla alan (`DateFieldFormat`,
  `DateTextFieldState`, `TimeTextFieldState`) ve seçicisini bir popover'da, bir sheet'te ya da bir dialog'da açan
  (`DatePickerPresentation`) `PantrixDateTextField`, `PantrixDateFilledTextField`, `PantrixTimeTextField` ve
  `PantrixTimeFilledTextField`; ve uçları bir an, şimdiden bir uzaklık ya da şimdi olan bir zaman aralığını seçen,
  Elastic UI'ınki gibi `PantrixElasticDatePicker`: hızlı menüsü (`PantrixQuickRange`, `ElasticQuickPanel`), son
  kullanılan aralıkları (`PantrixRecentRanges`) ve kendiliğinden yenilemesiyle (`PantrixAutoRefresh`).
- Veriler: `PantrixListItem`, `PantrixTag`, `PantrixPagination`, `PantrixPageSize` ve `PantrixPageJump`; kendiliğinden
  dönen, başa saran ve slaytları bir kaydırma çevirdiğinden iki düğmesini bir stilin istediği yerde gösteren
  `PantrixCarousel`; `PantrixTreeView` ve `PantrixLazyTreeView` (`TreeNode`, `TreeSource`, `TreeViewState`);
  `PantrixCodeBlock` (`CodeLine`, `CodeMark`, `codeLines`), bulma çubuğu ve tuş sırasıyla `PantrixCodeEditor`
  (`CodeEditorState`, `CodeKey`), `PantrixJsonView` (`JsonViewState`) ve `PantrixDiffView` (`DiffViewState`); sütunları
  ok tuşlarıyla ve ekran okuyucuyla genişleyen ya da içeriğine uyan, hücreleri başkalarına yayılan, satırları bir ton,
  bir dolgu, bir işaret ya da daha sessiz bir yazı alan `PantrixDataTable` (`DataTableColumn`, `DataTableState`); ve bir
  parmağın, ya da tek parmak sayfayı kaydırsın diye iki parmağın taşıdığı `PantrixGraph` (`GraphState`, `GraphPanning`).
  Koddaki bir sekme dört boşluk genişliğindedir ve sekme olarak kopyalanır. Kod, tablo ve fark görünümü parmakla ve
  bağlı bir klavyenin ok tuşlarıyla kaydırılır; bağlı bir fare tablonun kaydırma çubuklarını, sütunlarının tutamaçlarını
  ve carousel'in düğmelerini kullanır.
- Grafikler: `PantrixLineChart`, `PantrixAreaChart`, `PantrixBarChart`, `PantrixRangeChart`, `PantrixWaterfallChart` ve
  `PantrixCandlestickChart`'ın serilerini eksenlerinde işaretler, ipucu, veri etiketleri ve zaman ekseniyle
  (`ChartAxis`, `ChartReferenceLine`, `ChartTooltip`, `ChartDataLabels`, `ChartTime`) bir arada çizen `PantrixChart`.
  Çubuklar ve alanlar oldukları gibi ya da pay olarak yığılır (`ChartStacking`); çubuklar, aralıklar ve şelaleler yan
  yatar (`ChartOrientation`). `PantrixPieChart`, `PantrixPolarChart`, `PantrixGauge`, `PantrixMeterGroup`,
  `PantrixStatusTracker` ve `PantrixSparkline`; balonları neyi ölçtüğünü söyleyen `PantrixScatterChart` (`BubbleSizes`),
  `PantrixRadarChart`, `PantrixHeatmap` ve `PantrixTreemap`; ve `PantrixFunnelChart`, `PantrixSankeyChart` ve
  `PantrixGanttChart`. Bütün etiketlerine yeri olmayan bir grafikte hangilerinin önce yazılacağını
  `ChartDataLabelPriority` söyler. Değerlerini parmak, fare, tuşlar ve ekran okuyucu gösterir (`ChartState`), ok
  tuşlarının gittiği yer ekran okuyucuya söylenir; iki parmak, Ctrl'le fare tekerleği, bir düğme sırası ve bir gezgin
  yakınlaştırır (`ChartZoom`); sık seriler seyreltilir (`ChartDecimation`); ve bir grafik uygulamadan PNG, SVG ya da PDF
  olarak çıkarılır (`ChartExport`). Bir ipucu basılan yerde açık kalabilir (`ChartTooltip.pin`), bir eksen her yeri
  kendi biçimiyle yazabilir (`ChartPlaceLabel`), bir ısı haritasının ölçeği adlı bantlara bölünebilir
  (`ChartColorScale`, `ChartColorBand`), bir huni her adımın kaybettiğiyle basamaklar hâlinde durabilir (`FunnelLoss`).
  Grafiğe basmak odağı yerinde bırakır, Android'de bir dokunuşun yaptığı gibi.
- Bir bileşenin `tagKey`'i son parametresidir; ondan sonra yalnızca çizdiği içerik gelir.

#### Material 3

`com.pantrixui.android:material3`

- Pantrix'in temasıyla Material 3'ünkü arasında iki yönlü bir köprü: `PantrixThemeFromMaterial` bir Material temasının
  içindeki Pantrix bileşenlerine onun renklerini, yazılarını ve şekillerini, `followSystemBars = false` denmedikçe
  sistem çubuklarının simgelerine de onun koyuluğunu verir; `MaterialThemeFromPantrix` bir Pantrix temasının içindeki
  Material bileşenlerine Pantrix'inkileri. `toPantrixColors`, `toColorScheme`, `toPantrixTypography`,
  `toMaterialTypography`, `toPantrixShapes` ve `toMaterialShapes` bir temanın değerlerini ötekininkine çevirir;
  `PantrixContentFromMaterial` ve `MaterialContentFromPantrix`, karışık bir ekranda bir sistemin içerik rengini ve yazı
  stilini ötekinin bileşenlerine geçirir. Compose'un malzeme listesindeki Material 3 1.5.0'a göre derlenir; uygulamanın
  daha yeni Material 3'ü kullanılan olur.

#### Testler

`com.pantrixui.android:testing`

- `PantrixTestTheme`, etiketle bulma (`onPantrixNode`, `hasPantrixTag`), cihazın hizmetlerinin yerine geçenler
  (`TestClipboard`, `TestFilePicker`, `TestFileSaver`, `TestShareSheet`, `RecordingAnalytics`, `RecordingHaptics`,
  `TestClock`), doğrulamalar (`assertNoFindings`, `assertTouchTargetOf`, `performShortcut`, `performPaste`) ve testin
  değiştirdiğini saat ilerlemeden önce kompozisyona bildiren `advanceTimeBy` ile `advanceTimeByFrame`: Robolectric bunu
  bildirmez.
- Android'in bir cihazda bir katmanın penceresine söylediği, Robolectric'in söylemediği: `untilShown` bir dialog'un ya
  da sheet'in gelmesini bekler, `pressOutsideThePopup` ve `pressBesideThePopup` bir menüye ya da popover'a yanındaki
  basışı söyler, `pressAsTheWindowDoes` bir tuşa pencerenin kendi adımlarıyla basar, `leaveTouchModeAsAKeyDoes` ekranı
  klavye kullanılan bir ekran yapar.

#### Detekt kuralları

`com.pantrixui.android:detekt-rules`

- `PantrixUIRule` kural takımı, bir uygulamanın da tuttuğu kurallarla: `UntaggedControl`, `tagKey`'i olmayan bir
  kontrolü ya da `onSelect` verilmiş bir grafiği; `ImageWithoutDescription`, ne gösterdiğini de süs olduğunu da
  söylemeyen bir görseli; `FixedSideLayout`, dil sağdan okununca dönmeyen, yanları sabit bir yerleşimi bildirir.
  Kütüphanenin kendi kuralları da içindedir, açılmadıkça kapalı: `NoMaterialImport` bir Material import'unu,
  `DrawnPastTheFile` bir grafiğin çizdiği, SVG ve PDF dosyasının tutmayacağı şeyi bildirir.

#### Kodlama asistanları

`com.pantrixui.android:mcp`

- Kütüphanenin KDoc'undan, bileşenlerinin işaretlerinden ve demo'nun derlenmiş örneklerinden yazılan, kodlama
  asistanları için belgeler: `llms.txt`, `llms-full.txt`, her bileşen için bir sayfa, modüllerin API'si, uygulamalar
  için rehberler ve JSON olarak kütüphane (`pantrix-ui-android.json`, şemasıyla), İngilizce ve Türkçe;
  `pantrix-ui-android` becerisi; ve bir asistana onlardan stdio ya da HTTP üstünden cevap veren MCP sunucusu
  (`PantrixMcp.server()`, `PantrixMcp.http()`), kendi başına çalışan bir jar olarak da.
