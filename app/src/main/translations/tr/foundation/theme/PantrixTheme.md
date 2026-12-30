# foundation/theme/PantrixTheme.kt

> The theme built on `preset`, a brand's look in one place: light or dark as the system is.
Bir markanın tek yerde toplanmış görünüşü olan `preset` üstüne kurulan tema: sistem nasılsa öyle açık ya da koyudur.

> A call lands here by naming a preset. Every other call, `PantrixTheme { … }` among them, is the form that takes `PantrixColors`.
Preset veren çağrı buraya gelir. Öteki her çağrı, `PantrixTheme { … }` de içinde, `PantrixColors` alan biçimdir.

> The theme also tells its content the window it is drawn in, `PantrixTheme.window`: the one Compose reports unless `window` gives another, and inside another theme that theme's. `layouts` are the page's margin and gutter for each class of that window; `PantrixTheme.layout` gives the ones of the class it is in.
Tema, içeriğine içinde çizildiği pencereyi de söyler: `PantrixTheme.window`. Bu, `window` başka bir pencere vermedikçe Compose'un bildirdiği penceredir, başka bir temanın içindeyse o temanın penceresidir. `layouts`, o pencerenin her sınıfı için sayfanın kenar boşluğu ve sütun arasıdır. `PantrixTheme.layout` pencerenin bulunduğu sınıfınkileri verir.

> **Inside another theme** it takes from that one whatever it is not given, as the form that takes `PantrixColors` does. The preset's own, its colours, type, shapes and component overrides, are the preset's, and it is as dark as the theme around it: the preset's dark colours in a dark theme, whatever the system is set to.
**Başka bir temanın içinde**,  alan biçim gibi, kendisine verilmeyen her şeyi o temadan alır. Preset'e ait olanlar, yani renkler, tipografi, şekiller ve bileşen ayarları preset'indir. Tema çevresindeki tema kadar koyudur: sistem ne derse desin, koyu bir temada preset'in koyu renkleri kullanılır.

> the colour roles: `preset`'s, as dark as the theme around it, or as the system where there is none.
renk rolleri: `preset`'inkiler; çevresindeki tema kadar koyu, çevresinde tema yoksa sistem kadar.

> the type scale: `preset`'s.
yazı ölçeği: `preset`'inki.

> the interface density, which the components' air is scaled by: an enclosing theme's, or `Comfortable`.
bileşenlerin boşluğunu ölçekleyen arayüz yoğunluğu: dıştaki bir temanınki ya da `Comfortable`.

> the corner radii: `preset`'s.
köşe yarıçapları: `preset`'inkiler.

> the durations and easings: an enclosing theme's, or Pantrix's own, with every duration at nought while the system asks for less motion.
süreler ve yumuşatmalar: dıştaki bir temanınkiler ya da Pantrix'in kendileri; sistem daha az hareket isterken her süre sıfırdır.

> the spacing scale, before the density scales it: what an enclosing theme was given, or Pantrix's own.
boşluk ölçeği, yoğunluk onu ölçeklemeden önceki hâliyle: dıştaki bir temaya verilen ya da Pantrix'in kendisi.

> the depths of the shadows: an enclosing theme's, or Pantrix's own.
gölgelerin derinlikleri: dıştaki bir temanınkiler ya da Pantrix'in kendileri.

> the conventions the components follow, their touch target and their focus ring: what an enclosing theme was given, or the device's, the focus ring thickened while the system is in high contrast.
bileşenlerin uyduğu kurallar, dokunma hedefleri ve odak halkaları: dıştaki bir temaya verilen ya da cihazınki, sistem yüksek karşıtlıktayken kalınlaşan odak halkasıyla.

> the brand's token overrides of single components: `preset`'s.
markanın tek tek bileşenlere token ayarları: `preset`'inkiler.

> the style overrides the components take, on top of their presets: an enclosing theme's, or none.
bileşenlerin, ön ayarlarının üstüne aldığı stil ayarları: dıştaki bir temanınkiler ya da hiçbiri.

> the language the components speak and lay out in: an enclosing theme's, or the system's. Its `layoutDirection` alone is the direction everything inside the theme is laid out in, over a `LocalLayoutDirection` provided around the theme: a layout from the right is asked for with a locale written from the right, such as `PantrixLocale("en", LayoutDirection.Rtl)`. In a language that has both a dotless ı and an i, as Turkish has, `typography` draws no two letters as one, so that the i of an "fi" keeps its dot.
bileşenlerin konuştuğu ve yerleştiği dil: dıştaki bir temanınki ya da sistemin dili. Temanın içindeki her şeyin yerleşme yönü yalnızca onun `layoutDirection`'ıdır, temanın çevresinde verilen bir `LocalLayoutDirection`'ın üstünde: sağdan sola bir yerleşim, sağdan sola yazılan bir dille istenir, örneğin `PantrixLocale("en", LayoutDirection.Rtl)`. Hem noktasız ı'sı hem i'si olan bir dilde, Türkçede olduğu gibi, `typography` iki harfi tek harf olarak çizmez; böylece bir "fi"nin i'si noktasını korur.

> the components' own words: an enclosing theme's where it speaks `locale`'s language, or Pantrix's pack for that language.
bileşenlerin kendi sözleri: `locale`'in dilini konuşuyorsa dıştaki bir temanınkiler, değilse Pantrix'in o dile ait paketi.

> whether the components put their automation tags into the semantics tree: an enclosing theme's, or `TestTagPolicy.Stable`.
bileşenlerin otomasyon etiketlerini anlam ağacına koyup koymadığı: dıştaki bir temanınki ya da `TestTagPolicy.Stable`.

> where the components report what the user does with them: an enclosing theme's, or nowhere (`PantrixAnalytics.NoOp`).
bileşenlerin kullanıcının onlarla yaptığını bildirdiği yer: dıştaki bir temanınki ya da hiçbir yer (`PantrixAnalytics.NoOp`).

> what plays the components' haptics: an enclosing theme's, or the device's own.
bileşenlerin dokunsal geri bildirimini çalan: dıştaki bir temanınki ya da cihazın kendisi.

> where the checks of the running screen send their findings, colours that do not read and touch targets too small among them: an enclosing theme's, or off.
çalışan ekranın denetimlerinin bulgularını gönderdiği yer; okunmayan renkler ve fazla küçük dokunma alanları da bu bulgulardandır: dıştaki bir temanınki ya da kapalı.

> whether the outermost theme makes the icons of the status bar and the navigation bar follow its colours rather than the system's dark mode. A theme inside another changes nothing of it. An app that sets them itself, or whose bars are coloured, turns it off. docs/guide/system-bars/SYSTEM_BARS_GUIDE.md has the whole of it.
En dıştaki temanın durum çubuğunun ve gezinme çubuğunun simgelerini sistemin koyu modu yerine kendi renklerine uydurup uydurmadığı. Başka bir temanın içindeki tema buna dokunmaz. Bunları kendisi ayarlayan ya da çubukları renkli olan bir uygulama bunu kapatır. Tamamı docs/guide/system-bars/SYSTEM_BARS_GUIDE.md'dedir.

> the sizes icons are drawn at, which the density does not scale, as it does not scale type: an enclosing theme's, or Pantrix's own.
ikonların çizildiği boyutlar; yoğunluk yazıyı ölçeklemediği gibi bunları da ölçeklemez: kapsayan bir temanınkiler ya da Pantrix'in kendisininkiler.

> the shadows the components' styles ask a step of, drawn as a page's are: an enclosing theme's, or Pantrix's own.
bileşenlerin stillerinin bir basamağını istediği, bir sayfanınkiler gibi çizilen gölgeler: çevreleyen bir temanınkiler ya da Pantrix'in kendisininkiler.

> what the theme is in effect for.
temanın geçerli olduğu içerik.

> The theme without a preset, in Pantrix's own look: light or dark as `darkTheme` says, and as the system is when it is left out.
Preset'i olmayan tema, Pantrix'in kendi görünüşünde: `darkTheme` ne diyorsa öyle açık ya da koyudur, verilmezse sistem nasılsa öyle.

> `PantrixTheme { … }` lands here, as does every call that names no preset. The form that takes a `DesignPreset` has no default for its preset, so no call fits both.
`PantrixTheme { … }` buraya gelir, preset vermeyen her çağrı da. `DesignPreset` alan biçimde preset'in varsayılanı yoktur, bu yüzden hiçbir çağrı ikisine birden uymaz.

> `window` and `layouts` are as in the form that takes a `DesignPreset`.
`window` ve `layouts`, `DesignPreset` alan biçimdeki gibidir.

> **Inside another theme** it takes from that one whatever it is not given: a dark part of a light screen is `PantrixTheme(darkTheme = true) { … }`, and nothing but the colours changes in it. The conventions the app told its theme, the density, the language and its strings, the styles, the place events are reported to and the one findings go to are the outer theme's inside it, and what it is given is its own. It is as dark as the theme around it unless `darkTheme` says otherwise, and keeps that theme's colours while it is. Told to be dark in a light theme, it takes the dark colours of the preset that theme's look is built on, Pantrix's own dark set where it is built on none, or the `colors` it is given. A theme draws no ground: the dark part's own is a surface or a card inside it. Nor is it a layout: what stands in it is laid out by what the theme stands in, as if the theme were not there.
**Başka bir temanın içinde**, kendisine verilmeyen her şeyi o temadan alır: açık bir ekranın koyu bölümü `PantrixTheme(darkTheme = true) { … }`'dir ve içinde renklerden başka hiçbir şey değişmez. Uygulamanın temasına söylediği kurallar, yoğunluk, dil ve metinleri, stiller, olayların bildirildiği yer ve bulguların gittiği yer içteki temada da dıştakinindir. Ona verilen ise kendisinindir. `darkTheme` aksini söylemedikçe çevresindeki tema kadar koyudur ve öyle olduğu sürece o temanın renklerini korur. Açık bir temanın içinde koyu olması söylenirse o temanın görünüşünün üstüne kurulduğu preset'in koyu renklerini, görünüş bir preset üstüne kurulmamışsa Pantrix'in kendi koyu setini ya da kendisine verilen `colors`'ı alır. Tema zemin çizmez: koyu bölümün zemini, içindeki bir yüzey ya da bir karttır. Tema bir düzen de değildir: içindekileri, temanın içinde durduğu şey yerleştirir, tema orada yokmuş gibi.

> the type scale: an enclosing theme's, or Pantrix's own.
yazı ölçeği: dıştaki bir temanınki ya da Pantrix'in kendisi.

> the corner radii: an enclosing theme's, or Pantrix's own.
köşe yarıçapları: dıştaki bir temanınkiler ya da Pantrix'in kendileri.

> the brand's token overrides of single components: an enclosing theme's, or none.
markanın tek tek bileşenlere token ayarları: dıştaki bir temanınkiler ya da hiçbiri.

> The theme's values where a composable reads them, `PantrixTheme.colors.primary` or `PantrixTheme.spacing.md`: each is what the nearest enclosing `PantrixTheme { … }` provides.
Temanın değerleri, bir composable'ın onları okuduğu yerde: `PantrixTheme.colors.primary` ya da `PantrixTheme.spacing.md`. Her biri, çevredeki en yakın `PantrixTheme { … }` ne sağlıyorsa odur.

> The colour roles in effect: `PantrixTheme.colors.primary.color`, `PantrixTheme.colors.surface`.
Geçerli renk rolleri: `PantrixTheme.colors.primary.color`, `PantrixTheme.colors.surface`.

> Whether the nearest theme is dark, its colours' ground a dark one; outside every theme, whether the system is in its dark mode. It is what a theme told nothing of the dark is: an app's own theme that chooses colours of its own by it, a code editor's syntax, follows a dark theme around it, in a preview or a test as in the app.
En yakın temanın koyu olup olmadığı, renklerinin zemini koyu bir zemin mi; bütün temaların dışında, sistemin koyu kipinde olup olmadığı. Koyuluğu hakkında hiçbir şey söylenmeyen bir temanın ne olduğu budur: renklerini buna göre kendisi seçen bir uygulama teması, bir kod düzenleyicinin sözdizimi, uygulamadaki gibi bir önizlemede ve bir testte de çevresindeki koyu temaya uyar.

> The type scale in effect: `PantrixTheme.typography.body`.
Geçerli yazı ölçeği: `PantrixTheme.typography.body`.

> The interface density in effect, which the components' air is scaled by.
Bileşenlerin boşluğunu ölçekleyen geçerli arayüz yoğunluğu.

> The corner radii in effect: `PantrixTheme.shapes.md`.
Geçerli köşe yarıçapları: `PantrixTheme.shapes.md`.

> The durations and easings in effect, every duration at nought while the system asks for less motion.
Geçerli süreler ve yumuşatmalar; sistem daha az hareket isterken her süre sıfırdır.

> The spacing scale in effect, scaled by the density: `PantrixTheme.spacing.md`.
Yoğunlukla ölçeklenmiş geçerli boşluk ölçeği: `PantrixTheme.spacing.md`.

> The icon size scale in effect, which the density does not scale: `PantrixTheme.iconSizes.md`.
Yoğunluğun ölçeklemediği, geçerli ikon boyutu ölçeği: `PantrixTheme.iconSizes.md`.

> The shadow scale in effect, drawn as a page's shadows are: `PantrixTheme.shadows.sm`.
Geçerli gölge ölçeği, bir sayfanın gölgeleri gibi çizilir: `PantrixTheme.shadows.sm`.

> The depths of the shadows in effect.
Gölgelerin geçerli derinlikleri.

> The conventions in effect: the touch target and the focus ring.
Geçerli kurallar: dokunma hedefi ve odak halkası.

> The window the content is drawn in: the class of its width and of its height, its size and how its device is folded. A layout chooses by it, `PantrixTheme.window.widthClass >= WindowWidthClass.Expanded`, and is composed again when the class changes.
İçeriğin çizildiği pencere: genişlik ve yükseklik sınıfı, boyutu ve cihazının nasıl katlandığı. Bir düzen ona göre seçer, `PantrixTheme.window.widthClass >= WindowWidthClass.Expanded`, ve sınıf değişince yeniden kurulur.

> The measures a page is laid out by in the window in effect: the margin at its sides and the gutter between its columns, as the class of the window's width has them. A phone's margin is 16dp and a large tablet's 32dp.
Geçerli pencerede bir sayfanın yerleştirildiği ölçüler: yanlardaki kenar boşluğu ve sütun arası, pencerenin genişlik sınıfına göre. Bir telefonun kenar boşluğu 16dp, büyük bir tabletinki 32dp'dir.

> The reader is composed again when the class changes, and not as the window is resized within it. The theme's `layouts` are where the measures come from, and its density scales them.
Okuyan, sınıf değişince yeniden kurulur; pencere sınıfın içinde boyut değiştirirken kurulmaz. Ölçüler temanın `layouts`'ından gelir ve temanın yoğunluğu onları ölçekler.

> The measures for `window` and not for the window in effect: what a component asks of its own box, whose room is not the window's.
Geçerli pencerenin değil `window`'un ölçüleri: bir bileşen bunu kendi kutusu için sorar, çünkü kutunun yeri pencereninki değildir.

> The language in effect: the one the components speak and lay out in.
Geçerli dil: bileşenlerin konuştuğu ve yerleştiği dil.

> The components' own words in effect, in `locale`'s language.
Bileşenlerin geçerli kendi sözleri, `locale`'in dilinde.

> Where the components report what the user does with them.
Bileşenlerin kullanıcının onlarla yaptığını bildirdiği yer.

> What plays the components' haptics.
Bileşenlerin dokunsal geri bildirimini çalan.

> Whether a modal overlay is shown over the content this is read in: a dialog, a sheet, or an app's own in a `PantrixModalLayer`. What lies under one takes no key and no click until it closes, and should not look as if it did. The focus stays where it was under it, so that it is there again when the overlay closes, and no focus ring is drawn there meanwhile.
Bunun okunduğu içeriğin üstünde modal bir katman gösteriliyor mu: bir dialog, bir sheet ya da uygulamanın bir `PantrixModalLayer` içindeki kendi katmanı. Böyle bir katmanın altında kalan, katman kapanana kadar ne tuş ne tıklama alır ve alıyormuş gibi de görünmemelidir. Odak katmanın altında olduğu yerde kalır, böylece katman kapanınca yine oradadır. O sırada orada odak halkası çizilmez.

> The content of an overlay is not under it, and is under one opened after it.
Bir katmanın içeriği o katmanın altında değildir, ondan sonra açılan bir katmanın ise altındadır.

> The brand's component overrides in effect. A theme inside this one keeps them unless it is given others.
Markanın geçerli bileşen ayarları. Bu temanın içindeki bir tema, kendisine başkaları verilmedikçe onları korur.

> The style overrides in effect: the theme's `styles` and every enclosing `ProvidePantrixStyles`'.
Geçerli stil ayarları: temanın `styles`'ı ve çevredeki her `ProvidePantrixStyles`'ın ayarları.

> `key`'s style, with the brand's, the theme's and every enclosing `ProvidePantrixStyles`' overrides applied: `PantrixTheme.style(ButtonStyle).pressedScale`.
`key`'in stili, markanın, temanın ve çevredeki her `ProvidePantrixStyles`'ın ayarları uygulanmış hâliyle: `PantrixTheme.style(ButtonStyle).pressedScale`.

> `key`'s style with `override` on top of every other layer: what a component that takes its style as a parameter draws with, as `PantrixButton(style = ButtonStyle(…))` does.
`key`'in stili, `override` öteki her katmanın üstünde olmak üzere. Stilini parametre olarak alan bir bileşen bununla çizer, `PantrixButton(style = ButtonStyle(…))` gibi.

> The override goes where a `ProvidePantrixStyles` around the call would put it, over the brand's, the theme's and every enclosing one's, and it comes before the density: a height given here is scaled like any other. Only the fields it sets change, and `null` changes nothing.
Verilen stil, çağrının çevresindeki bir `ProvidePantrixStyles` onu nereye koyacaksa oraya konur: markanın, temanın ve çevredeki her birinin ayarlarını ezer. Yoğunluktan önce gelir: burada verilen bir yükseklik de ötekiler gibi ölçeklenir. Yalnızca verdiği alanlar değişir, `null` hiçbir şeyi değiştirmez.
