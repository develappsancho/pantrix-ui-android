# samples/NestedThemeSamples.kt

> Tersi renkte bölüm
A part in the opposite colours

> Çevresinin tersi renkte bir bölüm: açık temada koyu, koyu temada açık. İçteki temaya yalnızca `darkTheme` verilir; yoğunluk, dokunma hedefi ve dil dıştaki temanınkidir. Satırlara bak: yalnızca "Renkler" değişti.
A part in the opposite colours to what is around it: dark in a light theme, light in a dark one. The inner theme is given only `darkTheme`; the density, the touch target and the language are the outer theme's. Look at the lines: only "Colours" has changed.

> Tema zemin çizmez. Bölümün zeminini içindeki `PantrixSurface` çizer: içteki temanın `surface` rengiyle. Yazı, checkbox ve satırlar da renklerini içteki temadan okur.
A theme draws no ground. The part's ground is drawn by the `PantrixSurface` inside it: in the inner theme's `surface` colour. The text, the checkbox and the lines read their colours from the inner theme too.

> Anahtarı kapat: bölüme çevresinin kendi rengi söylenir, tema dıştakinin renklerini korur ve hiçbir satır değişmez.
Turn the switch off: the part is told to be as dark as what is around it, the theme keeps the outer theme's colours, and no line changes.

> Bölümün içindeki `PantrixTheme.isDark` bölümün koyu olup olmadığını söyler: renklerini kendisi seçen bir uygulama teması, bir kod düzenleyicinin sözdizimi renkleri, onu okur ve çevresindeki koyu temaya uyar.
The section's own `PantrixTheme.isDark` says whether the section is dark: an app's theme that chooses its colours itself, a code editor's syntax colours, reads it and follows the dark theme around it.

> "Açık"
"Light"

> "Koyu"
"Dark"

> "Bölüm sayfanın tersi renkte olsun"
"Part in the opposite colours to the page"

> "$named bölüm: yalnızca renkler değişir"
"$named part: only the colours change"

> "PantrixTheme.isDark = ${PantrixTheme.isDark}"
"PantrixTheme.isDark = ${PantrixTheme.isDark}"

> "Bültene abone ol"
"Subscribe to the newsletter"

> "PantrixTheme(darkTheme = $dark) { PantrixSurface { … } }"
"PantrixTheme(darkTheme = $dark) { PantrixSurface { … } }"

> "Kaydet"
"Save"

> "Raporlanan olay: $reported"
"Events reported: $reported"

> "Son olay: $lastEvent"
"Last event: $lastEvent"

> "Sayfanın yoğunluğunda"
"At the page's density"

> "Compact"
"Compact"

> "Birinci"
"First"

> "İkinci"
"Second"

> "Dil: ${PantrixTheme.locale.languageTag} · Yön: ${LocalLayoutDirection.current.name}"
"Language: ${PantrixTheme.locale.languageTag} · Direction: ${LocalLayoutDirection.current.name}"

> "Sayfanın renklerinde"
"In the page's colours"

> "primary rolü değişmiş bir temada"
"In a theme whose primary role has changed"

> "Geri"
"Back"

> "İleri"
"Next"

> "Bitir"
"Finish"

> "Koyu tema"
"Dark theme"

> "Yalnız şekilleri hap"
"Only its shapes are pills"

> "2026-10-24T12:00:00Z"
"2026-10-24T12:00:00Z"

> "Onayla"
"Confirm"

> "Vazgeç"
"Cancel"

> "Filtre"
"Filter"

> "Renkler"
"Colours"

> "Yoğunluk"
"Density"

> "Boşluk (spacing.md)"
"Spacing (spacing.md)"

> "Dokunma hedefi"
"Touch target"

> "Dil"
"Language"

> "Bileşenin kendi metni"
"The component's own text"

> "$name: $now (değişti)"
"$name: $now (changed)"

> "${PantrixTheme.spacing.md.value.roundToInt()} dp"
"${PantrixTheme.spacing.md.value.roundToInt()} dp"

> "${PantrixTheme.platform.minTouchTarget.value.roundToInt()} dp"
"${PantrixTheme.platform.minTouchTarget.value.roundToInt()} dp"

> "LocalPantrixColors · PantrixTheme.colors ile ${if (sameColors) "aynı" else "farklı"}"
"LocalPantrixColors · ${if (sameColors) "the same as" else "not"} PantrixTheme.colors"

> "LocalPantrixTypography · body ${LocalPantrixTypography.current.body.fontSize.value.toInt()}sp"
"LocalPantrixTypography · body ${LocalPantrixTypography.current.body.fontSize.value.toInt()}sp"

> "LocalPantrixTextStyle · ${LocalPantrixTextStyle.current.fontSize.value.toInt()}sp"
"LocalPantrixTextStyle · ${LocalPantrixTextStyle.current.fontSize.value.toInt()}sp"

> "LocalPantrixSpacing · lg ${LocalPantrixSpacing.current.lg.value.toInt()}dp"
"LocalPantrixSpacing · lg ${LocalPantrixSpacing.current.lg.value.toInt()}dp"

> "LocalPantrixElevation · lg ${LocalPantrixElevation.current.lg.value.toInt()}dp"
"LocalPantrixElevation · lg ${LocalPantrixElevation.current.lg.value.toInt()}dp"

> "LocalPantrixMotion · normal ${LocalPantrixMotion.current.normal} ms"
"LocalPantrixMotion · normal ${LocalPantrixMotion.current.normal} ms"

> "LocalPantrixDensity · ${LocalPantrixDensity.current.name}"
"LocalPantrixDensity · ${LocalPantrixDensity.current.name}"

> "LocalPantrixPlatform · dokunma hedefi ${LocalPantrixPlatform.current.minTouchTarget.value.toInt()}dp"
"LocalPantrixPlatform · touch target ${LocalPantrixPlatform.current.minTouchTarget.value.toInt()}dp"

> "LocalPantrixLayouts · compact ${LocalPantrixLayouts.current.compact.margin.value.toInt()}dp"
"LocalPantrixLayouts · compact ${LocalPantrixLayouts.current.compact.margin.value.toInt()}dp"

> "LocalPantrixLocale · ${LocalPantrixLocale.current.languageTag}"
"LocalPantrixLocale · ${LocalPantrixLocale.current.languageTag}"

> "LocalPantrixStrings · ${LocalPantrixStrings.current.close}"
"LocalPantrixStrings · ${LocalPantrixStrings.current.close}"

> "button.shape"
"button.shape"

> // Bölüm çevresinin tersidir: adı da çevresine göre söylenir.
// The part is the opposite of what is around it, and its name goes by that too.

> // Bölüm çevresinin dilinde değildir: dili de çevresine göre seçilir.
// The part is not in the language of what is around it: its language is picked by that too.

> Dıştaki temaya giden olaylar
Events that go to the outer theme

> Dıştaki temaya yalnızca bileşenlerin olaylarını sayan bir `analytics` verildi. Satırlar onun içinde yazar: renkler, yoğunluk ve dil uygulamanın temasından gelir, hiçbiri değişmedi.
The outer theme was given only an `analytics` that counts the components' events. The lines are written inside it: the colours, the density and the language come from the app's theme, and none of them has changed.

> Onun içindeki bölüm de bir temadır ve ona yalnızca `darkTheme` verildi. "Kaydet"e bas: olay, bölümün temasının içinden, dıştaki temanın sayacına gider. Bölümün teması `analytics` vermez; dıştakininkini alır.
The part inside it is a theme too, and it was given only `darkTheme`. Press "Save": the event goes from inside the part's theme to the outer theme's counter. The part's theme gives no `analytics`; it takes the outer one's.

> Sıkışık bölüm: yalnızca yoğunluk değişir
A compact part: only the density changes

> Aynı kontroller, önce sayfanın yoğunluğunda, sonra `Compact` bir bölümde: sıkışık bir tablo ya da bir araç çubuğu için. İçteki temaya yalnızca `density` verilir. Yoğunluk havayı ölçekler: boşlukları ve yükseklikleri. Renkler ve dil dıştaki temanınkidir.
The same controls, first at the page's density and then in a `Compact` part: for a compact table or a toolbar. The inner theme is given only `density`. Density scales the air: the spacing and the heights. The colours and the language are the outer theme's.

> Yoğunluk bir kez uygulanır, dıştakinin üstüne değil: uygulamanın yoğunluğu "Ferah" iken de sıkışık bölümün boşluğu `Compact`'in boşluğudur. "Ayarlar"da yoğunluğu değiştirip satırlara bak.
The density is applied once, not on top of the outer one: even while the app's density is "Spacious", the compact part's spacing is the spacing of `Compact`. Change the density in "Settings" and look at the lines.

> Dokunma hedefi ayrı durur: `Spacious` onu büyütür, `Compact` küçültmez. 48dp bir tabandır; sıkışık bir bölümde de parmağın basacağı yer küçülmez.
The touch target stands apart: `Spacious` makes it larger, `Compact` does not make it smaller. 48dp is a floor; in a compact part too, the place a finger presses gets no smaller.

> Başka dilde bölüm: bileşenlerin kendi metinleri değişir
A part in another language: the components' own texts change

> Uygulamanın konuşmadığı dilde bir bölüm: uygulama Türkçeyken İngilizce, İngilizceyken Türkçe. İçteki temaya yalnızca `locale` verilir: bileşenlerin kendiliğinden söyledikleri ("Yükleniyor", "Kapat") o dilinkilerdir. Satırlarda dil ve bileşenin kendi metni değişti; renkler, yoğunluk ve gerisi dıştaki temanınkidir.
A part in the language the app does not speak: English while the app is Turkish, Turkish while it is English. The inner theme is given only `locale`: what the components say by themselves ("Loading", "Close") is in that language. In the lines, the language and the component's own text have changed; the colours, the density and the rest are the outer theme's.

> Uygulamanın kendi yazdığı metinleri tema çevirmez: satırların adları uygulamanın dilinde kaldı.
The theme does not translate the texts the app writes itself: the names of the lines stayed in the app's language.

> Sağdan sola bölüm
A right-to-left part

> Yazı yönü dilden gelir: tema, kendisine verilen dilin yönünü içindekilere söyler. `PantrixLocale.Arabic` sağdan sola yazılır; bu bölümde satırın başı sağdadır ve "Birinci" düğmesi orada durur. Satıra ve düğmelere yön verilmedi: bir bileşen dile bakmaz, yönü temanın söylediği yerden, Compose'un `LocalLayoutDirection`'ından okur.
The reading direction comes from the language: the theme tells what is inside it the direction of the language it is given. `PantrixLocale.Arabic` is written from right to left; in this part the row starts on the right, and the "First" button stands there. The row and the buttons were given no direction: a component does not look at the language, it reads the direction from where the theme says it, Compose's `LocalLayoutDirection`.

> Bölümün içeriği temanın içindeki bir `Column`'dadır. Tema bir düzen olmadığı için yönü içindeki düzenler okur: sütun satırlarını, satır düğmelerini sağdan başlatır. Alttaki satır temanın dilini ve o noktadaki yazı yönünü yazar.
The part's content is in a `Column` inside the theme. Because a theme is not a layout, it is the layouts inside it that read the direction: the column starts its rows from the right, and the row its buttons. The line at the bottom writes the theme's language and the reading direction at that point.

> Kendi renginde bölüm
A part in its own colour

> `colors` verilen tema içindekilere o seti verir. Burada dıştaki temanın renkleri alınır ve yalnızca `primary` rolü uygulamanın kendi moruyla değiştirilir: `PantrixTheme.colors.copy(primary = …)`. Bölümdeki düğmelere ve chip'e renk verilmedi; `primary`'yi okuyan, moru alır.
A theme that is given `colors` gives that set to what is inside it. Here the outer theme's colours are taken and only the `primary` role is replaced, by the app's own purple: `PantrixTheme.colors.copy(primary = …)`. The buttons and the chip in the part were given no colour; whatever reads `primary` gets the purple.

> Yoğunluk, dil ve gerisi dıştaki temanınkidir: iki satırdaki kontroller yalnızca renkleriyle ayrılır.
The density, the language and the rest are the outer theme's: the controls in the two rows differ only in their colours.

> Tema bir düzen değildir
A theme is not a layout

> İçteki temanın içeriğini, temanın içinde durduğu düzen yerleştirir: tema araya bir kutu koymaz. "İleri" ve "Bitir" bir temanın içindedir ama "Geri" ile aynı `Row`'un çocuklarıdır; yan yana dizilirler ve aralarını `Row` verir.
What the inner theme holds is laid out by the layout the theme stands in: the theme puts no box in between. "Next" and "Finish" are inside a theme, but they are children of the same `Row` as "Back"; they stand side by side, and the `Row` gives the gaps between them.

> Sıkışık olan yalnızca içteki temanın iki düğmesidir.
Only the inner theme's two buttons are compact.

> Bir markanın hazır ayarı
A brand's preset

> Bir markanın görünüşü tek bir yerde: bir `DesignPreset` renklerini (açık ve koyu), tipografisini, şekillerini ve bileşen ayarlarını verir. `PantrixTheme(preset = Harbor)` bölümü o markaya sokar; gerisi, dil, yoğunluk, olaylar, dıştaki temanındır. Bölüm çevresi kadar koyudur: koyu bir sayfada markanın koyu renkleriyle çizilir.
A brand's look in one place: a `DesignPreset` gives its colours (light and dark), its type, its shapes and its component settings. `PantrixTheme(preset = Harbor)` puts the section in that brand; the rest, the language, the density, the events, is the outer theme's. The section is as dark as what is around it: on a dark page it is drawn in the brand's dark colours.

> Markanın renkleri temanın dışında da okunur: `rememberPantrixColors(Harbor)` sistemin açık ya da koyu oluşuna göre markanın setini verir, bir bildirimin ya da bir widget'ın rengi için. Alttaki çizgi onun ana rengidir.
The brand's colours are read outside a theme too: `rememberPantrixColors(Harbor)` gives the brand's set as the system is light or dark, for the colour of a notification or a widget. The line underneath is its primary colour.

> Okurun seçtiği koyuluk
The dark the reader chose

> Okur koyu ya da açık temayı uygulamanın kendi ayarından seçer: preset'in o koyuluktaki seti `rememberPantrixColors(Harbor, darkTheme = dark)` ile alınır ve temaya verilir. Sistemin modu ne derse desin bölüm seçilen koyuluktadır.
The reader chooses the dark or the light theme in the app's own setting: the preset's set in that dark is taken with `rememberPantrixColors(Harbor, darkTheme = dark)` and given to the theme. Whatever the system's mode says, the part is as dark as was chosen.

> Uygulamanın kökündeki, en dıştaki tema durum çubuğunun ve gezinme çubuğunun simgelerini de bu seçime uydurur: koyu bir zeminde açık, açık bir zeminde koyu. Buradaki tema içte durduğu için çubuklara dokunmaz. Çubuklarını kendisi boyayan bir uygulama en dıştaki temaya `followSystemBars = false` verir.
The outermost theme, at the app's root, makes the icons of the status bar and the navigation bar follow that choice too: light on a dark background, dark on a light one. The theme here stands inside, and leaves the bars alone. An app that paints its bars itself gives its outermost theme `followSystemBars = false`.

> Temanın yerelleri
The theme's locals

> Temanın her değeri bir `CompositionLocal`'dır: `PantrixTheme.spacing` `LocalPantrixSpacing`'i okur, `PantrixTheme.colors` `LocalPantrixColors`'ı. Satırlar aynı değerleri doğrudan yerellerden okur. Bir önizleme ya da bir test bir yereli tek başına da verebilir: alttaki düğme `LocalPantrixShapes provides PantrixShapes.Pill` ile çizildi. Uygulamada bir bölümü değiştirmenin yolu yine iç içe bir temadır: tema verdiği değerleri birbirine uydurur, boşlukları yoğunlukla ölçekler; tek bir yerel bunu yapmaz.
Each of the theme's values is a `CompositionLocal`: `PantrixTheme.spacing` reads `LocalPantrixSpacing`, `PantrixTheme.colors` reads `LocalPantrixColors`. The lines read the same values straight from the locals. A preview or a test can also give one local on its own: the button underneath was drawn with `LocalPantrixShapes provides PantrixShapes.Pill`. In an app, the way to change a section is still a nested theme: a theme fits the values it gives to each other and scales the spacing by the density; a single local does not.

> Bir önizlemenin teması
A preview's theme

> Bir ekranın önizlemesi: `PantrixPreviewTheme` koyuluğu, pencereyi ve saati sabitler; uygulamanın teması, burada Harbor preset'i, onun içine konur ve onları korur. Bölüm koyu, 412 × 915 dp'lik bir telefonun penceresinde ve 24 Ekim 2026 öğlesindedir: hangi cihazda çizilirse çizilsin aynıdır. Bir `@Preview` aynı satırları yazar; ekran görüntüsü testi aynı hâli `PantrixTestTheme`'de çizer.
A screen's preview: `PantrixPreviewTheme` fixes the dark, the window and the clock, and the app's theme, here the Harbor preset, goes inside it and keeps them. The part is dark, in the window of a phone of 412 × 915 dp, at noon on 24 October 2026: the same whatever device draws it. A `@Preview` writes the same lines; a screenshot test draws the same state in `PantrixTestTheme`.

> İç içe tema: ekranın bir bölümü farklı görünecekse o bölüm ikinci bir `PantrixTheme` ile sarılır ve yalnızca değişen şey verilir. İçteki tema, kendisine verilmeyen her ayarı dıştakinden alır; verilen onun olur.
A theme inside another: where a part of the screen is to look different, that part is wrapped in a second `PantrixTheme`, and only what changes is given. The inner theme takes every setting it is not given from the outer one; what it is given is its own.

> Örneklerde temanın o noktadaki değerleri satır satır yazar. Dıştaki temanınkinden farklı olan satırın sonunda "(değişti)" durur: içteki temanın neyi değiştirdiği, neyi dıştakinden aldığı oradan okunur.
The examples write the theme's values at that point, line by line. A line that differs from the outer theme's ends with "(changed)": what the inner theme changed, and what it took from the outer one, is read there.

> **Yalnızca verilen değişir.** Uygulamanın temasına söylediği dokunma hedefi, yoğunluk, dil ve metinleri, stiller ve olayların gittiği yer içteki temada da dıştakinindir.
**Only what is given changes.** The touch target the app told its theme, the density, the language and its strings, the styles and the place events are reported to are the outer theme's in the inner one too.

> **Koyu ya da açık bölüm.** `darkTheme` verilmeyen bir tema, çevresindeki kadar koyudur ve onun renklerini korur. Açık bir temanın içinde koyu olması söylenirse dıştaki temanın kurulduğu preset'in koyu renklerini, preset yoksa Pantrix'in kendi koyu setini alır.
**A dark or a light part.** A theme that is not given `darkTheme` is as dark as the theme around it, and keeps that theme's colours. Told to be dark inside a light theme, it takes the dark colours of the preset the outer theme is built on, or Pantrix's own dark set where there is no preset.

> **Kendi renkleri.** `colors` verilen bölüm o setle çizilir: tek bir rolü değişmiş bir set de olabilir.
**Its own colours.** A part that is given `colors` is drawn with that set: it can be a set with a single role changed.

> **Yoğunluk bir kez uygulanır.** `density` boşlukları ve yükseklikleri içteki temanın yoğunluğuyla ölçekler: dıştakinin üstüne değil, onun yerine. `Compact` dokunma hedefini küçültmez.
**The density is applied once.** `density` scales the spacing and the heights by the inner theme's density: not on top of the outer one's, but in its place. `Compact` does not make the touch target smaller.

> **Dil ve yazı yönü.** `locale` verilen bölümde bileşenlerin kendiliğinden söyledikleri o dildedir ve yazı yönü o dilin yönüdür.
**Language and reading direction.** In a part that is given `locale`, what the components say by themselves is in that language, and the reading direction is that language's.

> **Olaylar.** `analytics` verilmeyen bir bölümün bileşenleri olaylarını dıştaki temanın verdiği yere bildirir.
**Events.** The components of a part that is given no `analytics` report their events to the place the outer theme gives.

> **Preset.** `PantrixTheme(preset = …)` bir bölümü bir markanın görünüşüne sokar: renkler, tipografi, şekiller ve bileşen ayarları preset'indir, gerisi dıştaki temanın. Bölüm, sistem ne derse desin, çevresindeki tema kadar koyudur.
**Preset.** `PantrixTheme(preset = …)` puts a part in a brand's look: the colours, the typography, the shapes and the component overrides are the preset's, and the rest the outer theme's. The part is as dark as the theme around it, whatever the system says.

> **Okurun seçtiği koyuluk.** `rememberPantrixColors(preset, darkTheme)` preset'in açık ya da koyu setini verir. En dıştaki tema durum çubuğunun ve gezinme çubuğunun simgelerini kendi koyuluğuna uydurur; çubuklarını kendisi ayarlayan uygulama `followSystemBars = false` verir.
**The dark the reader chose.** `rememberPantrixColors(preset, darkTheme)` gives the preset's light or dark set. The outermost theme makes the icons of the status bar and the navigation bar follow its own dark; an app that sets its bars itself gives it `followSystemBars = false`.

> **Tema zemin çizmez.** Koyu bir bölümün zeminini, temanın içine konan bir `PantrixSurface` ya da bir kart çizer.
**A theme draws no ground.** A dark part's ground is drawn by a `PantrixSurface` or a card put inside the theme.

> **Tema bir düzen değildir.** İçindekileri, temanın içinde durduğu düzen yerleştirir: tema orada yokmuş gibi.
**A theme is not a layout.** What is inside it is laid out by the layout the theme stands in: as if the theme were not there.

> **Önizlemenin teması.** `PantrixPreviewTheme` bir önizlemeyi verilen koyulukta, pencerede ve saatte çizer; uygulamanın teması onun içine konur ve bunları korur.
**A preview's theme.** `PantrixPreviewTheme` draws a preview in the dark or the light, in the window and at the moment it is given; the app's theme goes inside it and keeps them.
