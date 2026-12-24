# samples/IconSamples.kt

> Süs olan ve adı olan ikon
A decorative icon and a named one

> En az yazılan hâli: bir vektör ve `contentDescription`. Açıklamanın varsayılanı yoktur, her ikonda yazılır.
The least it takes: a vector and `contentDescription`. The description has no default, and is written for every icon.

> İlk satırda ikonun yanında ne olduğunu söyleyen bir etiket var. İkon süstür: `contentDescription = null` verildi ve ekran okuyucudan gizlendi, okuyucu yalnızca "Kaydedildi" der. İkinci satırdaki ikon tek başına durur ve anlamı kendisi taşır: açıklaması "Uyarı"dır, okuyucu onu okur. Açıklama ikonun neye benzediğini değil, ne dediğini söyler.
In the first row a label beside the icon says what it is. The icon is decoration: it was given `contentDescription = null` and is hidden from screen readers, and a reader says only "Saved". The icon in the second row stands alone and carries the meaning itself: its description is "Warning", and a reader reads it out. A description says what the icon means, not what it looks like.

> "Kaydedildi"
"Saved"

> "Uyarı"
"Warning"

> "Yenile"
"Refresh"

> "aynalanır"
"mirrors"

> "Geri"
"Back"

> "Önceki"
"Previous"

> "Sonraki"
"Next"

> "İleri"
"Forward"

> "Ara"
"Search"

> "Oynat"
"Play"

> Boyutlar
Sizes

> `size` ikonun genişliği ve yüksekliğidir: 16, 20, 24, 32 ve 48 dp. Ortadaki ikona boyut verilmedi: temanın ikon stilindeki boyuttadır, 24dp.
`size` is the icon's width and height: 16, 20, 24, 32 and 48 dp. The icon in the middle was given no size: it is the size in the theme's icon style, 24dp.

> İkon, kaynağının kendi boyutu ne olursa olsun bu boyutta çizilir. Çizgisi ızgarasına göredir, 24 birimde 2 birim: ikonla birlikte kalınlaşır ve incelir.
An icon is drawn at this size whatever its source's own size. Its stroke is relative to its grid, 2 units in 24: it grows thicker and thinner with the icon.

> Renk ve durduğu yerin rengi
Tint and the colour of where it sits

> İlk satır: renk verilmeyen ikon sayfada temanın `onSurface` rengiyle çizilir; `tint` ona bir rolün rengini verir.
The first row: an icon given no colour is drawn on the page in the theme's `onSurface` colour; `tint` gives it a role's colour.

> İkinci satırdaki ikonların hiçbirine `tint` verilmedi. Her biri durduğu yerin içerik rengini aldı: `primary` ile doldurulmuş bir yüzeyde o dolgunun üstünde okunan rengi, bir düğmenin içinde etiketin rengini, devre dışı bir düğmede onun soluk rengini.
None of the icons in the second row was given a `tint`. Each took the content colour of where it sits: on a surface filled with `primary`, the colour that reads on that fill; inside a button, the label's colour; in a disabled button, that button's faded colour.

> Üç kaynak: vektör, bitmap, painter
Three sources: vector, bitmap, painter

> Üç kaynak, aynı boyutta ve aynı renkte: bir vektör, bir bitmap ve bir `painter`. Bitmap burada kodla çizildi; bir uygulamada bir kaynaktan ya da bir görsel yükleyiciden gelir.
Three sources, at the same size and in the same colour: a vector, a bitmap and a `painter`. The bitmap here is drawn in code; in an app it comes from a resource or from an image loader.

> Üçüncü ikonun kaynağı Pantrix'in iki renkli işaretidir, bir drawable (`painterResource(R.drawable.pantrix_mark)`). `PantrixIcon` onu tek renge boyar ve kendi boyutuna getirir. Yanındaki, aynı kaynağın `PantrixImage` ile çizilmiş hâlidir: resim kendi renklerini korur.
The third icon's source is Pantrix's mark of two colours, a drawable (`painterResource(R.drawable.pantrix_mark)`). `PantrixIcon` paints it in one colour and brings it to its own size. The one beside it is the same source drawn with `PantrixImage`: a picture keeps its own colours.

> Sağdan sola aynalanan ikonlar
Icons that mirror in right-to-left layouts

> Geriyi ve ileriyi gösteren ikonlar okuma yönünü izler: sağdan sola bir düzende aynalanırlar. Arama merceği ve oynatma üçgeni aynalanmaz: her dilde aynı çizilirler.
The icons that point back or forward follow the reading direction: they mirror in a right-to-left layout. The search lens and the play triangle do not: they are drawn the same in every language.

> İki satırda da aynı altı ikon aynı sırayla yazıldı. İkinci satır sağdan sola düzendedir: ikonlar sağdan sola dizilir ve oklar ters yöne bakar; arama ve oynatma ikonları ise olduğu gibi çizilir.
Both rows are written with the same six icons in the same order. The second row is in a right-to-left layout: the icons run from right to left and the arrows point the other way, while the search and play icons are drawn as they are.

> Bütün ikonlar
All the icons

> `PantrixIcons.all`, kütüphanenin bütün ikonları, adlarıyla. Ad kodda yazıldığı gibidir: `PantrixIcons.Check`. Adı `Filled` ile bitenler bir gezinme bar'ında bulunulan hedef içindir. Altında "aynalanır" yazanlar sağdan sola düzende ters çevrilir; bu bilgi ikonun kendisinden, `autoMirror` alanından okunur.
`PantrixIcons.all`, every icon of the library, by its name. The name is as it is written in code: `PantrixIcons.Check`. Those that end in `Filled` are for the destination an app is at in a navigation bar. The ones with "mirrored" under them are turned round in a right-to-left layout; that is read from the icon itself, its `autoMirror` field.

> Adları altlarında yazdığı için ikonlar süstür ve ekran okuyucudan gizlidir.
As their names are written under them, the icons are decoration and are hidden from screen readers.

> Stille varsayılan boyut
A default size by style

> İkonun boyutu bir parametre değil, stilidir: `IconStyle` boyut verilmeyen ikonun boyutunu taşır. `ProvidePantrixStyles` onu ağacın bir bölümü için değiştirir; `PantrixTheme`'in `styles` parametresi uygulamanın tamamı için. Burada ilk ikon boyutunu stilden alır, ikincisine `size` verildi: parametre stilin üstündedir.
An icon's size is not a parameter but its style: `IconStyle` carries the size of an icon that is given none. `ProvidePantrixStyles` changes it for a part of the tree; `PantrixTheme`'s `styles` parameter for the whole app. Here the first icon takes its size from the style, the second is given a `size`: the parameter comes before the style.

> Tek renkle çizilen, kare bir ikon. Rengini çoğunlukla kendisi bulur: durduğu yerin içerik rengini alır, bir düğmenin içinde düğmenin etiketiyle aynı renkte çizilir.
A square icon, drawn in one colour. It mostly finds its colour itself: it takes the content colour of where it sits, and inside a button it is drawn in the same colour as the button's label.

> İkon bir resim değildir: kaynağının kendi renkleri kullanılmaz, hepsi tek renge boyanır. Kendi renkleriyle çizilecek bir fotoğraf, bir çizim ya da bir logo `PantrixImage`'dır.
An icon is not a picture: its source's own colours are not used, and all of it is painted in one colour. A photo, an illustration or a logo to be drawn in its own colours is a `PantrixImage`.

> **Üç kaynak.** Bir vektör (`imageVector`), bir bitmap (`bitmap`) ya da herhangi bir `painter`: üçü de aynı boyutta ve tek renkle çizilir.
**Three sources.** A vector (`imageVector`), a bitmap (`bitmap`) or any `painter`: all three are drawn at the same size and in one colour.

> **Boyut.** `size` ikonun genişliği ve yüksekliğidir; verilmezse temanın `IconStyle`'ındaki boyut, ikon boyutu ölçeğinin `xl`'i, Pantrix'in kendi ölçeğinde 24dp. Kaynağın kendi boyutu ne olursa olsun ikon bu boyutta çizilir.
**Size.** `size` is the icon's width and height; left out, it is the size in the theme's `IconStyle`, the icon size scale's `xl`, 24dp on Pantrix's own. The icon is drawn at this size whatever the source's own size.

> **Renk.** `tint` verilmeyen ikon durduğu yerin içerik rengini alır: bir düğmenin etiketinin rengini, devre dışı bir kontrolün soluk rengini. Hiçbir şeyin renk vermediği yerde temanın `onSurface` rengiyle çizilir.
**Colour.** An icon given no `tint` takes the content colour of where it sits: a button's label colour, a disabled control's faded colour. Where nothing gives a colour it is drawn in the theme's `onSurface` colour.

> **Ekran okuyucu.** `contentDescription` her ikonda verilen bir karardır: bir söz verilirse okuyucu onu okur; yanındaki etiket ne olduğunu zaten söylüyorsa null verilir ve ikon okuyucudan gizlenir.
**Screen reader.** `contentDescription` is a decision made for every icon: given words, a screen reader reads them; where a label beside the icon already says what it is, null is given and the icon is hidden from the reader.

> **Kütüphanenin ikonları.** `PantrixIcons` bileşenlerin kendi ikonlarını ve bir uygulamanın ekranları için birkaçını taşır: 24 birimlik ızgarada, 2 birim kalınlığında, uçları ve köşeleri yuvarlak çizgiler.
**The library's icons.** `PantrixIcons` holds the components' own icons and a few for an app's screens: drawn on a 24-unit grid with a 2-unit stroke, round at its ends and corners.

> **Sağdan sola.** Geriyi ve ileriyi gösteren altı ikon sağdan sola düzende aynalanır: `ChevronBack`, `ChevronForward`, `FirstPage`, `LastPage`, `ArrowBack` ve `ArrowForward`. Ötekiler her dilde aynı çizilir.
**Right to left.** The six icons that point back or forward mirror in a right-to-left layout: `ChevronBack`, `ChevronForward`, `FirstPage`, `LastPage`, `ArrowBack` and `ArrowForward`. The others are drawn the same in every language.

> **Otomasyon.** `tagKey` verilen ikon `Icon_<tagKey>` etiketini taşır. Anahtar verilmeyen ikon etiketlenmez.
**Automation.** An icon given a `tagKey` carries the tag `Icon_<tagKey>`. An icon given no key is not tagged.
