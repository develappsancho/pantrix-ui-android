# samples/ComponentStylesSamples.kt

> Uygulamanın stilleri
The app's styles

> Uygulamanın tamamına stiller: dıştaki `PantrixTheme`'e `styles = pantrixStyles(…)` verilir. Burada içteki tema aynı şeyi bir bölüme yapıyor: düğmelerin köşesi küçük (`ShapeRole.Small`), ikonlar 28dp. Hiçbir bileşene parametre verilmedi; ikinci satır stilleri değişmemiş hâliyle aynı bileşenler.
Styles for the whole app: the outer `PantrixTheme` is given `styles = pantrixStyles(…)`. Here an inner theme does the same for a section: the buttons' corners are small (`ShapeRole.Small`), the icons 28dp. No component was given a parameter; the second row is the same components with their styles unchanged.

> "Bölümün dışında"
"Outside the section"

> "Kartın köşesi stilin kendisinden"
"The card's corner, from the style itself"

> "Bölümün içinde"
"Inside the section"

> "Kartın köşesi bu bölümün stilinden"
"The card's corners come from this section's style"

> "Bildirimler"
"Notifications"

> "Orta düğmenin yüksekliği: ${button.medium.height.value.toInt()}dp"
"A medium button's height: ${button.medium.height.value.toInt()}dp"

> "Kış indirimi: kargo bedava"
"Winter sale: free shipping"

> "Bugün sipariş verene ertesi gün teslim"
"Order today, delivered tomorrow"

> "Kaydet"
"Save"

> "Vazgeç"
"Cancel"

> "Yıldız"
"Star"

> "Basıldı: $count"
"Pressed: $count"

> "button.shape"
"button.shape"

> "icon.size"
"icon.size"

> "switch.thumbAlwaysLight"
"switch.thumbAlwaysLight"

> "tooltip.pointerRestMillis"
"tooltip.pointerRestMillis"

> "promo"
"promo"

> "promo.padding"
"promo.padding"

> "promo.shape"
"promo.shape"

> Bir bölümün stilleri
A section's styles

> Bir bölüm. `ProvidePantrixStyles` stilleri yalnızca içindekilere verir, dıştaki stillerin üstüne: içteki kartın köşesi küçük (`ShapeRole.Small`), dıştaki kart stilin orta köşesini korur.
A section. `ProvidePantrixStyles` gives the styles to what is in it alone, on top of the outer styles: the inner card's corner is small (`ShapeRole.Small`), and the outer card keeps the style's medium corner.

> Markanın yolları
The brand's paths

> Bir markanın değişiklikleri yolla söylenir: ilk parça stilin adı, gerisi alanı. `ComponentTokenOverrides` onları şekiller, ölçüler, açılıp kapananlar (`flags`) ve süreler (`millis`) olarak taşır; bir markanın hazır ayarı (`DesignPreset`) da böyle verir. Burada düğmeler `"button.shape"` ile orta yuvarlak, ikonlar `"icon.size"` ile 16dp, anahtarın topu `"switch.thumbAlwaysLight"` ile her durumda beyaz. `PantrixTheme.style(ButtonStyle)` geçerli stili okur.
A brand's changes are told by path: the first part is the style's name and the rest its field. `ComponentTokenOverrides` carries them as shapes, sizes, what is turned on or off (`flags`) and times (`millis`); a brand's preset (`DesignPreset`) gives them so too. Here the buttons are medium round by `"button.shape"`, the icons 16dp by `"icon.size"`, and the switch's thumb white in every state by `"switch.thumbAlwaysLight"`. `PantrixTheme.style(ButtonStyle)` reads the style in force.

> Kendi bileşenin stili
Your own component's style

> Uygulamanın kendi bileşeni de stillenir. `PromoStyle` bir `PantrixStyle`'dır: her alanının bir "verilmedi" değeri vardır, `merge` verilenleri üstüne alır, `scaled` havasını yoğunlukla çarpar (`scaledForDensity`). Eşlik eden nesnesi `PantrixStyleKey`'idir: hazır ayarını (`preset`) ve markanın yollarını (`"promo.padding"`) okur. Bileşen stilini `PantrixTheme.style(PromoStyle)` ile alır, şeklini `toShape()` ile.
The app's own component takes a style too. `PromoStyle` is a `PantrixStyle`: each of its fields has a "not given" value, `merge` takes what is given on top, and `scaled` multiplies its air by the density (`scaledForDensity`). Its companion object is its `PantrixStyleKey`: it holds its preset (`preset`) and reads the brand's paths (`"promo.padding"`). The component takes its style with `PantrixTheme.style(PromoStyle)`, and its shape with `toShape()`.

> Üstteki kutu hazır ayarındadır; alttakinin bölümü onu `PromoStyle.override(…)` ile hap biçimine sokar.
The upper box is at its preset; the lower one's section turns it into a pill with `PromoStyle.override(…)`.

> Kendi kontrolünün hâlleri
The states of a control of your own

> Kendi çizdiğin bir kontrol bir basışa ve bir fareye kütüphaneninkiler gibi yanıt verir: `PantrixOpacity` onların kullandığı payları verir. Kutunun içerik rengi, basılıyken `Press`, takılı bir fare üstündeyken `Hover` kadar üstüne serilir; kenarı bir dolgunun üstündeki çizgiler gibi `LineOnFill` kadardır. Kutuya bas.
A control you draw yourself answers a press and a mouse as the library's do: `PantrixOpacity` gives the shares they use. The box's content colour is laid over it as much as `Press` says while it is pressed, and as `Hover` says while a connected mouse is over it; its edge has as much of it as `LineOnFill`, like the lines on a fill. Press the box.

> Bir bileşenin ölçüleri ve biçimi, stilidir: yüksekliği, iç boşluğu, köşesi, ikonunun boyu. Her stilin bir hazır ayarı vardır; üstüne sırayla markanınki, temanınki ve bir bölümünki biner. Bir bileşenin kendi parametresi hepsinden önce gelir.
A component's measures and form are its style: its height, its padding, its corners, its icon's size. Each style has a preset; on top of it come the brand's, the theme's and a section's, in that order. A component's own parameter comes before all of them.

> **Uygulamanın tamamı.** `PantrixTheme(styles = pantrixStyles(…))` stilleri içindeki her yere verir. Bir stilin ezmesini anahtarı kurar: `ButtonStyle.override(ButtonStyle(…))`; her biri yalnızca değiştirdiği alanları söyler.
**The whole app.** `PantrixTheme(styles = pantrixStyles(…))` gives the styles to everywhere in it. A style's override is built by its key: `ButtonStyle.override(ButtonStyle(…))`; each names only the fields it changes.

> **Bir bölüm.** `ProvidePantrixStyles(styles) { … }` stilleri yalnızca içindekilere verir, dıştakilerin üstüne.
**A section.** `ProvidePantrixStyles(styles) { … }` gives the styles to what is in it alone, on top of the outer ones.

> **Markanın yolları.** `ComponentTokenOverrides` bir markanın değişikliklerini yolla söyler: `"button.shape"`, `"icon.size"`. Bir hazır ayar onları taşır; `PantrixTheme(componentOverrides = …)` da verir.
**The brand's paths.** `ComponentTokenOverrides` says a brand's changes by path: `"button.shape"`, `"icon.size"`. A preset carries them; `PantrixTheme(componentOverrides = …)` gives them too.

> **Okumak.** `PantrixTheme.style(ButtonStyle)` bir stilin o yerde geçerli hâlidir: hazır ayar, marka, tema, bölüm ve yoğunluk birlikte.
**Reading.** `PantrixTheme.style(ButtonStyle)` is a style as it holds at that place: the preset, the brand, the theme, the section and the density together.

> **Kendi bileşenin.** Bir `PantrixStyle` ve onun `PantrixStyleKey`'i uygulamanın kendi bileşenini de aynı düzene sokar: bir hazır ayarı olur, temada ve bölümde ezilir, yoğunlukla ölçeklenir.
**Your own component.** A `PantrixStyle` and its `PantrixStyleKey` put the app's own component in the same order: it has a preset, is overridden in a theme and in a section, and scales with the density.
