# samples/ColorsSamples.kt

> Altı rol
Six roles

> Her satır bir rol, her kutu o rolün bir dolgusu. Soldaki `color`, rolün tam gücüdür: dolu bir düğmenin dolgusu. Sağdaki `container`, rolün yumuşağıdır: yumuşak bir düğmenin ya da renklendirilmiş bir alanın dolgusu. Kutunun içindeki iki satır o dolgunun üstünde okunan renkle yazıldı: `color`'ın üstünde `onColor`, `container`'ın üstünde `onContainer`.
Each row is a role, and each box one of that role's fills. On the left, `color` is the role at full strength: a solid button's fill. On the right, `container` is the role softened: the fill of a soft button or of a tinted area. The two lines inside a box are written in the colour that reads on that fill: `onColor` on `color`, `onContainer` on `container`.

> Renklerin hiçbiri burada yazılı değil, hepsi `PantrixTheme.colors`'tan okunur. "Ayarlar"da temayı koyuya çevir: aynı altı rol, koyu zeminde okunan renkleriyle gelir.
None of the colours is written here: all of them are read from `PantrixTheme.colors`. Switch the theme to dark in "Settings": the same six roles come back, in the colours that read on a dark ground.

> "primary"
"primary"

> "success"
"success"

> "info"
"info"

> "warning"
"warning"

> "danger"
"danger"

> "neutral"
"neutral"

> "color"
"color"

> "onColor"
"onColor"

> "container"
"container"

> "onContainer"
"onContainer"

> "background"
"background"

> "surface"
"surface"

> "textPrimary"
"textPrimary"

> "textSecondary"
"textSecondary"

> "textDisabled"
"textDisabled"

> "onSurface"
"onSurface"

> "textInverse"
"textInverse"

> "onSurface dolgusunun üstünde"
"on the onSurface fill"

> "border"
"border"

> "borderHover"
"borderHover"

> "borderStrong"
"borderStrong"

> "Boş kutunun kenarı: borderStrong"
"The empty box's edge: borderStrong"

> "Profil"
"Profile"

> "Güvenlik"
"Security"

> "Aradaki çizgiler: divider"
"The lines between: divider"

> "disabledContainer"
"disabledContainer"

> "disabledContent"
"disabledContent"

> "Devre dışı düğme"
"Disabled button"

> "Devre dışı etiket: textDisabled"
"Disabled label: textDisabled"

> "focusRing"
"focusRing"

> "scrim'in altındaki yazı"
"Text under the scrim"

> "primary.color"
"primary.color"

> "success.container"
"success.container"

> "Temada olmayan bir renk"
"A colour the theme does not have"

> "Kampanyaya katıl"
"Join the campaign"

> "Ayrıntılar"
"Details"

> "Vazgeç"
"Cancel"

> "Kaydet"
"Save"

> "Önizle"
"Preview"

> "Koşulları kabul ediyorum"
"I accept the terms"

> "Bildirim gönder"
"Send notifications"

> "Kaydedildi"
"Saved"

> "Taslak"
"Draft"

> "Zeminde"
"On the ground"

> "contentColorFor(success.color) onColor mı: ${if (onFill == colors.success.onColor) "evet" else "hayır"}"
"Is contentColorFor(success.color) onColor: ${if (onFill == colors.success.onColor) "yes" else "no"}"

> "PantrixColors.Dark"
"PantrixColors.Dark"

> "PantrixColors.Light"
"PantrixColors.Light"

> "Devam"
"Continue"

> "dark_set"
"dark_set"

> "light_set"
"light_set"

> "Bu yazıya, ikona ve çizgiye renk verilmedi."
"This text, this icon and this line were given no colour."

> Zeminler ve yazı renkleri
Grounds and text colours

> Temanın iki zemini var. `background` uygulamanın arka zeminidir, her şeyin arkasında durur. `surface` öne çıkan ya da gruplanan alanın zeminidir: bir kart, bir sheet, bir dialog, bir menü. İkisinin üstünde de yazı aynı renklerle yazılır: asıl metin `textPrimary`, yardım metni `textSecondary`, kullanılamayan bir şeyin metni `textDisabled`. Yazı olmayan, başka bir şeyin renk vermediği bir ikon gibi, `onSurface` ile çizilir.
The theme has two grounds. `background` is the app's backdrop, behind everything. `surface` is the ground of a raised or grouped area: a card, a sheet, a dialog, a menu. Text is written in the same colours on both: the main text in `textPrimary`, supporting text in `textSecondary`, the text of what cannot be used in `textDisabled`. What is not text, such as an icon nothing else gives a colour, is drawn in `onSurface`.

> Alttaki kutu temanın tersi tonda bir dolgudur: üstündeki yazı `textInverse`'tür, açık temada beyaz, koyuda siyaha yakın. Tooltip böyle çizilir: dolgusu `onSurface`, yazısı `textInverse`.
The box below is a fill of the theme's opposite tone: the text on it is `textInverse`, white in the light theme and all but black in the dark. A tooltip is drawn this way: its fill is `onSurface`, its text `textInverse`.

> Kenarlar ve çizgiler
Edges and lines

> `border` bir kutunun kenarıdır: bir metin alanının, bir chip'in. Bilerek yumuşaktır: `divider`'dan güçlü, yazıdan çok daha sessiz. `borderHover` aynı kenarın imlecin altındaki hâlidir, bir basamak güçlüsü. `borderStrong` yalnızca işaretinden ibaret bir kontrolün işaretidir: bir checkbox'ın kutusu, bir radio button'ın halkası, kapalı bir switch. Durduğu zemine karşı 3:1'dir (WCAG 1.4.11): kontrol seçilmeden önce de görünür. Alttaki checkbox'ın boş kutusu onunla çizilir.
`border` is the edge of a box: a text field's, a chip's. It is soft by design: stronger than `divider` and far quieter than text. `borderHover` is that edge under a pointer, a notch stronger. `borderStrong` is the mark of a control that is nothing but its mark: a checkbox's box, a radio button's ring, a switch that is off. It is at 3:1 against what it stands on (WCAG 1.4.11), so that the control is seen before it is chosen. The empty box of the checkbox below is drawn in it.

> `border` o 3:1'in altındadır. Alanlarının kenarı için bunu karşılaması gereken bir ürün temasına burada daha güçlü bir renk verir.
`border` is below that 3:1. A product that has to meet it for the edges of its fields gives its theme a stronger colour here.

> `divider` öğelerin ya da bölümlerin arasındaki çizgidir, `border`'dan açıktır: ayırır, bir kontrolün kenarı değildir. Renk verilmeyen bir `PantrixHorizontalDivider` temanın zeminlerinde onunla çizilir.
`divider` is the line between items or sections, lighter than `border`: it separates, and is no control's edge. A `PantrixHorizontalDivider` that is given no colour is drawn in it on the theme's grounds.

> Devre dışı, odak halkası ve scrim
Disabled, focus ring and scrim

> Kullanılamayan bir kontrolün dolgusu `disabledContainer`, üstündeki yazı ve ikon `disabledContent`'tir: yanındaki devre dışı düğme o ikisiyle çizilir. Bir dolgunun üstünde durmayan devre dışı metin `textDisabled`'dır: devre dışı bir checkbox'ın etiketi.
The fill of a control that cannot be used is `disabledContainer`, and the text and icon on it are `disabledContent`: the disabled button beside the box is drawn in those two. Disabled text that stands on no fill is `textDisabled`: a disabled checkbox's label.

> `focusRing` klavye odağını alan bileşenin çevresindeki halkanın rengidir. Buradaki kutunun kenarı o renkle ve halkanın kalınlığıyla (`PantrixTheme.platform.focusRingWidth`) çizildi. `scrim` bir modalın, bir dialog'un ya da bir sheet'in arkasında uygulamanın üstüne serilen renktir: son kutunun yazısı onun altında kalır.
`focusRing` is the colour of the ring around the component that has keyboard focus. The edge of the box here is drawn in that colour and at the ring's width (`PantrixTheme.platform.focusRingWidth`). `scrim` is the dimming laid over the app behind a modal, a dialog or a sheet: the text of the last box lies under it.

> Dolgunun söylediği içerik rengi
The content colour a fill provides

> Bir dolgu, üstüne ne renkle yazıldığını içindekilere söyler. `PantrixSurface` bir rolün rengiyle doldurulduğunda temanın o renkle eşlediğini içerik rengi olarak verir: `color` için `onColor`, `container` için `onContainer`. İlk iki kutunun içindeki ikona, yazıya ve çizgiye renk verilmedi; üçü de o rengi aldı. Çizgi o rengin yüzde otuzudur.
A fill tells everything inside it which colour is written on it. Filled with a role's colour, a `PantrixSurface` provides the one the theme pairs with it as the content colour: `onColor` for `color`, `onContainer` for `container`. The icon, the text and the line in the first two boxes were given no colour; all three took that one. The line is thirty per cent of it.

> Temanın kendi zeminleri bir içerik rengi vermez. Üçüncü kutu `surface` ile dolu: içindeki her bileşen kendi varsayılanıyla çizilir, yazı `textPrimary`, ikon `onSurface`, çizgi `divider` ile.
The theme's own grounds provide no content colour. The third box is filled with `surface`: each component in it is drawn in its own default, the text in `textPrimary`, the icon in `onSurface`, the line in `divider`.

> Son kutunun dolgusu temanın hiçbir rolünde yok. Tema onun üstünde neyin okunduğunu bilemez: içerik rengini çağıran verir, `contentColor` ile.
The fill of the last box is in none of the theme's roles. The theme cannot know what reads on it: the content colour is the caller's to give, with `contentColor`.

> Grafik renkleri
Chart colours

> `chart`, bir grafiğin serilerine dağıttığı renklerdir: ilk seri ilkini alır, ikinci ikincisini. Seri sayısı renk sayısını geçerse `chartColor(index)` baştan başlar. Varsayılan setlerde on renk vardır.
`chart` holds the colours a chart hands out to its series: the first series takes the first, the second the second. With more series than colours, `chartColor(index)` starts again at the first. The default sets have ten.

> Üç şey gözetilerek seçildiler. Her biri temanın iki zemininde de bir çizginin ya da bir çubuğun görünmesine yetecek kadar ayrışır: en az 3:1. Açık set ile koyu set aynı renk ailelerini aynı sırada taşır: tema değişince bir seri rengini değil, yalnızca tonunu değiştirir. Sıra da, yan yana gelen iki rengin kırmızıyla yeşili ya da maviyle sarıyı ayırmayan bir göz için de ayrı kalacağı biçimde kuruldu; basamakların bir kısmının komşusundan bir açık ya da bir koyu olması bundandır.
Three things decided them. Each stands out on both of the theme's grounds as far as a line or a bar needs to be seen: at least 3:1. The light set and the dark set carry the same hues in the same order: when the theme turns, a series changes its shade and not its colour. And the order was built so that two colours next to each other stay apart for an eye that does not tell red from green, or blue from yellow; that is why some steps are one lighter or one darker than their neighbour's.

> Yine de on seriyi yalnızca renk taşımaz, hiçbir göz için: çok serili bir grafik serilerini renkten fazlasıyla işaretler. Kendi markanın renkleri için `PantrixTheme.colors.copy(chart = listOf(…))` yeter.
Even so, colour alone does not carry ten series, to any eye: a chart of many series marks them by more than colour. For your own brand's colours, `PantrixTheme.colors.copy(chart = listOf(…))` is enough.

> Paletin skalaları
The palette's scales

> `PantrixPalette` temanın renklerinin seçildiği ham skalalardır: on sekiz renk, her biri on bir basamakta, soldan sağa 50, 100, 200 ve yüzer yüzer 900'e, sonra 950. Hepsi `PantrixPalette.all` ile adlarıyla birlikte gelir.
`PantrixPalette` holds the raw scales the theme's colours are picked from: eighteen colours, each in eleven steps, from left to right 50, 100, 200 and on by hundreds to 900, then 950. `PantrixPalette.all` gives them all, with their names.

> Varsayılan temalarda bir rolün `color`'ı açık temada skalasının 600'ü ya da 700'üdür, koyuda 400'ü; `container`'ı açık temada 100'ü, koyuda 900'üdür, `neutral` için 800'ü. Orada `primary` rolü `Blue`, `success` rolü `Green`, `info` rolü `Cyan`, `warning` rolü `Amber`, `danger` rolü `Red` skalasındandır; `neutral` rolü, zeminler, yazı ve çizgiler `Slate` skalasından. Açık temadaki beyazlar hiçbir skalanın basamağı değildir: `surface`, `textInverse` ve rollerin `onColor`'ı.
In the default themes a role's `color` is its scale's 600 or 700 in the light theme and its 400 in the dark; its `container` is the 100 in the light theme and the 900 in the dark, the 800 for `neutral`. There the `primary` role is from the `Blue` scale, `success` from `Green`, `info` from `Cyan`, `warning` from `Amber` and `danger` from `Red`; the `neutral` role, the grounds, the text and the lines are from `Slate`. The whites of the light theme are no step of any scale: `surface`, `textInverse` and the roles' `onColor`.

> Bir bileşen paleti okumaz, rolleri okur. Palet, bir temanın rollerini kurarken basamak seçmek içindir.
A component does not read the palette: it reads the roles. The palette is for picking steps when a theme's roles are built.

> Paletten kurulan kendi rolün
A role of your own, built from the palette

> Temanın altı rolünde olmayan bir renk gerektiğinde rol paletten kurulur: bir `PantrixColor`, dört rengiyle. Burada `Violet` skalasından, temanın kendi rollerinin basamaklarıyla: açık temada 600 ve üstünde beyaz, koyu temada 400 ve üstünde 950. Böylece renk iki temada da zeminden ayrılır ve üstündeki yazı okunur. Uygulama temasının koyu olup olmadığını kendisi bilir; bu uygulamada `LocalDemoDarkTheme` söyler.
When a colour is needed that is in none of the theme's six roles, a role is built from the palette: a `PantrixColor`, with its four colours. Here it is from the `Violet` scale, at the steps of the theme's own roles: 600 with white on it in the light theme, 400 with 950 on it in the dark. That way the colour stands out from the ground in both themes, and the text on it reads. An app knows for itself whether its theme is dark; in this app `LocalDemoDarkTheme` says so.

> Kurulan rol temanın rolleri gibi kullanılır: `buttonColors(variant)` ondan bir düğmenin renklerini çıkarır. Öteki sayfalardaki "uygulamanın kendi rengi" örnekleri bu mordur.
A role built this way is used as the theme's roles are: `buttonColors(variant)` makes a button's colours from it. The "app's own colour" examples on the other pages are in this purple.

> Markanın rengini değiştiren tema
A theme that changes the brand's colour

> Markanın rengi `primary` rolüdür ve onu tema verir. `PantrixColors` bir `data class` olduğu için `copy` ile tek bir rol değiştirilir; `PantrixTheme(colors = …)` yeni seti içindekilere verir. Buradaki düğmelere, checkbox'a ve switch'e renk verilmedi: `primary`'yi okurlar ve temanın verdiği morla çizilirler.
The brand's colour is the `primary` role, and the theme gives it. `PantrixColors` is a `data class`, so `copy` changes a single role; `PantrixTheme(colors = …)` gives the new set to what is inside it. The buttons, the checkbox and the switch here were given no colour: they read `primary` and are drawn in the purple the theme gives.

> Uygulamanın tamamı için aynı şey en dıştaki temada yapılır. `focusRing` ayrı bir renktir: `primary` değişince o değişmez, istenirse o da verilir.
For the whole app the same is done in the outermost theme. `focusRing` is a colour of its own: it does not change when `primary` does, and is given as well where that is wanted.

> Kendi bileşeninin içerik rengi
Your own component's content colour

> Uygulamanın kendi bileşeni de içerik rengini temadan bulur. `Pill` bir dolgu alır ve üstüne çizeceğinin rengini `contentOn` ile sorar: dolgu bir rolün rengiyse onunla eşlenen renk (`contentColorFor`'un bulduğu), temanın zeminiyse `textPrimary`, temanın bilmediği bir renkse bileşenin kendi varsayılanı. `ProvidePantrixContentColor` o rengi içindekilere verir: yazıya ve ikona renk verilmedi, ikisi de onu aldı.
The app's own component finds its content colour from the theme too. `Pill` takes a fill and asks with `contentOn` for the colour of what it draws on it: the colour paired with the fill where it is a role's (what `contentColorFor` finds), `textPrimary` where it is the theme's ground, and the component's own default where the theme does not know the colour. `ProvidePantrixContentColor` gives that colour to what is inside: the text and the icon were given no colour, and both took it.

> Alttaki satır `contentColorFor`'u doğrudan sorar: başarının dolgusunda `onColor` verir.
The line underneath asks `contentColorFor` directly: on success's fill it gives `onColor`.

> Pantrix'in iki seti
Pantrix's two sets

> Pantrix'in kendi iki seti: `rememberPantrixColors(darkTheme)` açık ya da koyu olanı verir, uygulamanın markası ne olursa olsun. İkisi `PantrixColors.Light` ve `PantrixColors.Dark` olarak da okunur: bir uygulama kendi setini onlardan `copy` ile kurar. Burada iki bölüm iki seti alıyor; her biri zeminini kendi `surface`'iyle çizer.
Pantrix's own two sets: `rememberPantrixColors(darkTheme)` gives the light or the dark one, whatever the app's brand. The two are also read as `PantrixColors.Light` and `PantrixColors.Dark`: an app builds its own set from them with `copy`. Here two sections take the two sets; each draws its ground with its own `surface`.

> Temanın renkleri: `PantrixTheme.colors`. Bir bileşen rengini adıyla değil işiyle ister: ana iş `primary`'dir, bir hata `danger`, bir kartın zemini `surface`. O işin hangi renk olduğunu tema söyler; açık temadan koyuya geçildiğinde bileşenin kodu değişmez, rengi değişir.
The theme's colours: `PantrixTheme.colors`. A component asks for a colour by its job, not by its name: the main action is `primary`, an error `danger`, a card's ground `surface`. The theme says which colour that job is; going from the light theme to the dark changes the component's colour, and not its code.

> Rollerin, zeminlerin ve çizgilerin örnekleri renklerini `PantrixTheme.colors`'tan okur, bir renk kodu yazmaz: "Ayarlar"da tema açıktan koyuya çevrildiğinde onunla birlikte değişirler. Palet temaya bakmaz: skalaları iki temada da aynıdır.
The examples of the roles, the grounds and the lines read their colours from `PantrixTheme.colors` and write no colour code: they change with the theme when it is switched from light to dark in "Settings". The palette does not look at the theme: its scales are the same in both.

> **Altı rol.** `primary` markanın rolüdür: ana iş ve seçili olan. `success`, `info`, `warning` ve `danger` bir durumu söyler; `neutral` kendi rengi olmayan, göze batmaması gerekenin rolüdür.
**Six roles.** `primary` is the brand's role: the main action, and what is selected. `success`, `info`, `warning` and `danger` convey a status; `neutral` is the role with no hue of its own, for what should not draw the eye.

> **Bir rolün dört rengi.** Her rol bir `PantrixColor`'dır: `color` rolün tam gücü, `container` yumuşağı; `onColor` ve `onContainer` onların üstüne çizilen yazının ve ikonun rengi.
**A role's four colours.** Each role is a `PantrixColor`: `color` is the role at full strength and `container` the role softened; `onColor` and `onContainer` are the colours of the text and icons drawn on them.

> **İki zemin.** `background` uygulamanın arka zeminidir; `surface` öne çıkan ya da gruplanan alanın: bir kart, bir sheet, bir dialog, bir menü.
**Two grounds.** `background` is the app's backdrop; `surface` is the ground of a raised or grouped area: a card, a sheet, a dialog, a menu.

> **Yazı renkleri.** Zeminlerin üstünde asıl metin `textPrimary`, yardım metni `textSecondary`, kullanılamayanın metni `textDisabled` ile yazılır. `textInverse` temanın tersi tonda bir dolgunun üstündeki yazıdır.
**Text colours.** On the grounds the main text is written in `textPrimary`, supporting text in `textSecondary` and the text of what cannot be used in `textDisabled`. `textInverse` is the text on a fill of the theme's opposite tone.

> **Kenarlar ve çizgiler.** `border` bir kutunun yumuşak kenarı, `borderHover` imlecin altındaki hâli, `borderStrong` yalnızca işaretinden ibaret bir kontrolün işareti, `divider` öğelerin arasındaki çizgidir.
**Edges and lines.** `border` is a box's soft edge, `borderHover` that edge under a pointer, `borderStrong` the mark of a control that is nothing but its mark, and `divider` the line between items.

> **Devre dışı, odak, scrim.** `disabledContainer` ve `disabledContent` kullanılamayan bir kontrolün dolgusu ve üstündekidir; `focusRing` klavye odağındakinin çevresindeki halka, `scrim` bir modalın arkasına serilen renk.
**Disabled, focus, scrim.** `disabledContainer` and `disabledContent` are the fill of a control that cannot be used and what is drawn on it; `focusRing` is the ring around what has keyboard focus, and `scrim` the dimming laid behind a modal.

> **İçerik rengi.** Bir dolgu, üstüne ne renkle yazıldığını içindekilere söyler: renk verilmeyen yazı ve ikon onu alır. `contentColorFor` bir dolgunun eşini temadan bulur.
**Content colour.** A fill tells everything inside it which colour is written on it: text and icons that are given no colour take it. `contentColorFor` finds a fill's pair in the theme.

> **Grafik renkleri.** `chart`, bir grafiğin serilerini birbirinden ayırdığı renklerdir, dağıtıldıkları sırayla. Bir rol değildirler: serinin ne olduğunu söylemezler, yalnızca onu ötekilerden ayırırlar.
**Chart colours.** `chart` holds the colours a chart tells its series apart by, in the order they are handed out. They are no role: they do not say what a series is, only tell it from the others.

> **Palet.** `PantrixPalette` on sekiz rengin her birini on bir basamakta verir. Roller basamaklarını oradan seçer; bileşenler rolleri okur, paleti değil.
**Palette.** `PantrixPalette` gives each of eighteen colours in eleven steps. The roles pick their steps from it; components read the roles, not the palette.

> **Kendi renklerin.** `PantrixColors` bir `data class`'tır: `PantrixColors.Light` ve `PantrixColors.Dark` hazır iki settir, `copy` bir setin tek bir rolünü değiştirir, `PantrixTheme(colors = …)` seti temaya verir.
**Your own colours.** `PantrixColors` is a `data class`: `PantrixColors.Light` and `PantrixColors.Dark` are the two ready-made sets, `copy` changes a single role of a set, and `PantrixTheme(colors = …)` gives the set to the theme.
