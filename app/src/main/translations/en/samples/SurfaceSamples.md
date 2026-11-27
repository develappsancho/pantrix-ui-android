# samples/SurfaceSamples.kt

> En yalın hâli
At its plainest

> En az yazılan hâli: içeriğiyle bir `PantrixSurface`. Rengi temanın `surface`'ı, şekli temanın `md` şeklidir; kenarı ve gölgesi yoktur. Yüzey içeriği kadar yer kaplar ve kendi iç boşluğu yoktur: boşluğu içindeki yazı verir.
The least there is to write: a `PantrixSurface` with its content. Its colour is the theme's `surface` and its shape is the theme's `md` shape; it has no border and no shadow. The surface takes as much room as its content and has no padding of its own: the padding comes from the text inside.

> "Varsayılan yüzey"
"Default surface"

> "primary.color: içindekiler onColor ile çizilir"
"primary.color: what is inside is drawn in onColor"

> "primary.container: içindekiler onContainer ile çizilir"
"primary.container: what is inside is drawn in onContainer"

> "success.container: kural her rolde aynıdır"
"success.container: the rule is the same for every role"

> "surface: içerik rengi yok"
"surface: no content colour"

> "background: içerik rengi yok"
"background: no content colour"

> "Temanın bilmediği renk: içerik rengi yok"
"A colour the theme does not know: no content colour"

> "Aynı renk: contentColor verildi"
"The same colour: contentColor given"

> "Dolgunun üstünde"
"On the fill"

> "İçteki yüzeyde: yeniden zemin"
"On the inner surface: a ground again"

> "none"
"none"

> "sm"
"sm"

> "md"
"md"

> "xl"
"xl"

> "full"
"full"

> "Bandın köşelerini yüzeyin şekli kesti"
"The surface's shape cut the band's corners"

> "divider renginde kenar"
"A border in the divider colour"

> "Dolgu ve rolün renginde kenar"
"A fill, and a border in the role's colour"

> "lg"
"lg"

> "TopStart"
"TopStart"

> "Center"
"Center"

> "BottomEnd"
"BottomEnd"

> Bir rolün dolgusunda
On a role's fill

> `color` bir rolün dolgusu olduğunda yüzey, içindekilere o dolguyla eşleşen rengi verir: rolün `color`'ı üstünde `onColor`, `container`'ı üstünde `onContainer`. Satırlardaki ikona ve yazıya renk verilmedi; ikisi de yüzeyin verdiğini alır.
Where `color` is a role's fill, the surface gives its content the colour paired with that fill: `onColor` on the role's `color`, `onContainer` on its `container`. The icon and the text in the rows are given no colour; both take what the surface gives.

> Zeminlerde ve temanın bilmediği renkte
On the grounds and on a colour the theme does not know

> Temanın kendi zeminlerinde, `surface` ve `background`, yüzey içerik rengi vermez: her bileşen kendi varsayılanıyla çizilir, yazı `textPrimary`, ikon `onSurface` ile.
On the theme's own grounds, `surface` and `background`, the surface gives no content colour: each component draws in its own default, a text in `textPrimary` and an icon in `onSurface`.

> Hiçbir rolde olmayan bir dolguda da öyledir: tema o rengin üstünde ne okunduğunu bilemez. Üçüncü yüzey uygulamanın kendi moruyla boyandı ve içindekiler yine varsayılanlarıyla çizildi. Dördüncüsüne `contentColor` verildi: üstünde okunan rengi böyle bir dolguda çağıran söyler.
It is the same on a fill no role has: the theme cannot know what reads on that colour. The third surface is painted in the app's own purple, and its content is again drawn in its own defaults. The fourth is given `contentColor`: on a fill like this it is the caller who says what colour reads on it.

> Dolgunun içinde bir zemin
A ground inside a fill

> Bir dolgunun üstündeki zemin renkli yüzey yeniden bir zemindir. Dıştaki yüzey içindekilere `onColor` verir; içteki yüzey temanın `surface`'ıdır ve o rengi içeri taşımaz: içindeki yazı yeniden `textPrimary`, ikon `onSurface` ile çizilir. Dolgunun verdiği renk o zeminde okunmazdı.
A ground-coloured surface on a fill is a ground again. The outer surface gives its content `onColor`; the inner one is the theme's `surface` and does not pass that colour on: the text inside it is drawn in `textPrimary` again, and the icon in `onSurface`. The colour the fill gave would not read on that ground.

> İçerik rengini okumak
Reading the content colour

> İçerik rengi `LocalPantrixContentColor` ile taşınır; kendi çizdiğin bir şey de onu okuyabilir. Buradaki nokta bir `Box`'tır ve rengini oradan alır. Zeminlerde değer `Color.Unspecified`'dır: nokta orada kendi varsayılanını seçer.
The content colour is carried by `LocalPantrixContentColor`; something you draw yourself can read it too. The dot here is a `Box`, and takes its colour from there. On the grounds the value is `Color.Unspecified`: there the dot picks its own default.

> Şekil ve kırpma
Shape and clipping

> `shape` yüzeyin köşeleridir: temanın şekillerinden biri ya da herhangi bir `Shape`. Kare yüzeyler temanın şekillerinden beşini gösterir; varsayılan `md`'dir.
`shape` is the surface's corners: one of the theme's shapes, or any `Shape`. The square surfaces show five of the theme's shapes; the default is `md`.

> İçerik yüzeyin şekline kırpılır. En alttaki yüzeyin içindeki bant kenardan kenara bir dikdörtgendir; köşelerini yüzeyin `xl` şekli kesti.
The content is clipped to the surface's shape. The band inside the bottom surface is a rectangle from edge to edge; its corners were cut by the surface's `xl` shape.

> Kenar
Border

> `border` bir renk aldığında yüzeyin çevresine, şeklini izleyen 1dp'lik bir çizgi çizilir; verilmezse kenar yoktur. Bir panelin kenarı çoğunlukla temanın `divider` rengidir. Kalınlık değişmez: yalnızca rengi verilir.
When `border` is given a colour, a 1dp line that follows the surface's shape is drawn around it; without one there is no border. A panel's border is usually the theme's `divider` colour. The thickness does not change: only the colour is given.

> Gölge
Shadow

> `elevation` yüzeyin altına, şeklini izleyen bir gölge koyar. Burada temanın yükseklik ölçeğinin beş basamağı var: `PantrixTheme.elevation`, 0dp'den 8dp'ye. Gölge yüzeyin sınırlarının dışına çizilir: çevresinde ona yer gerekir.
`elevation` puts a shadow under the surface, following its shape. Here are the five steps of the theme's elevation scale: `PantrixTheme.elevation`, from 0dp to 8dp. The shadow is drawn outside the surface's bounds: it needs room around the surface.

> İçerik bir kutudadır
The content is in a box

> `content` bir `BoxScope`'tur: çocuklar alt alta dizilmez, üst üste durur ve her biri `Modifier.align` ile yerini seçer. Alt alta dizmek için içine bir `Column` konur.
`content` is a `BoxScope`: the children are not laid out one under another, they stand one on top of another, and each picks its place with `Modifier.align`. To lay them out one under another, put a `Column` inside.

> Bir rengi bir şeklin içine boyayan ve içeriğini o şekle kırpan en yalın kapsayıcı; istenirse 1dp'lik bir kenarı ve bir gölgesi olur. Bir panel, renkli bir bant, bir slaydın zemini.
The plainest container: it paints a colour in a shape and clips its content to that shape, with an optional 1dp border and a shadow. A panel, a coloured band, the ground of a slide.

> Asıl işi içerik rengidir. Kütüphanenin kuralı şudur: bir dolgu, üstüne ne renkle yazıldığını söyler; temanın kendi zeminleri söylemez. Bir rolün dolgusuyla boyanan yüzeyin içindeki `PantrixText` ve `PantrixIcon`, o dolguda okunan rengi kendilerine söylenmeden alır.
Its real work is the content colour. The library's rule is this: a fill says what colour is written on it; the theme's own grounds do not. A `PantrixText` and a `PantrixIcon` inside a surface painted with a role's fill take the colour that reads on that fill without being told.

> **Dolgu.** `color` yüzeyin rengidir; verilmezse temanın `surface`'ıdır.
**Fill.** `color` is the surface's colour; left out, it is the theme's `surface`.

> **Bir rolün dolgusunda.** Rolün `color`'ı üstünde içindekiler `onColor` ile, `container`'ı üstünde `onContainer` ile çizilir.
**On a role's fill.** The content is drawn in `onColor` on the role's `color`, and in `onContainer` on its `container`.

> **Zeminlerde.** Temanın `surface`'ı ve `background`'u üstünde yüzey içerik rengi vermez: her bileşen kendi varsayılanıyla çizilir, yazı `textPrimary`, ikon `onSurface` ile.
**On the grounds.** On the theme's `surface` and its `background` the surface gives no content colour: each component draws in its own default, a text in `textPrimary` and an icon in `onSurface`.

> **Temanın bilmediği renkte.** Hiçbir rolde olmayan bir dolguda da yüzey renk vermez; üstünde okunan renk `contentColor` ile verilir.
**On a colour the theme does not know.** On a fill no role has, the surface gives no colour either; the colour that reads on it is given with `contentColor`.

> **Dolgunun içindeki zemin.** Bir dolgunun üstünde duran zemin renkli yüzey yeniden bir zemindir: dolgunun içindekilere verdiği renk orada biter.
**A ground inside a fill.** A ground-coloured surface that stands on a fill is a ground again: the colour the fill gave its content ends there.

> **Şekil.** `shape` köşeleri belirler, varsayılanı temanın `md` şeklidir. İçerik o şekle kırpılır.
**Shape.** `shape` sets the corners; its default is the theme's `md` shape. The content is clipped to that shape.

> **Kenar.** `border` bir renk aldığında yüzeyin çevresine 1dp'lik bir çizgi çizilir.
**Border.** When `border` is given a colour, a 1dp line is drawn around the surface.

> **Gölge.** `elevation` yüzeyin altına bir gölge koyar; varsayılanı sıfırdır.
**Shadow.** `elevation` puts a shadow under the surface; its default is zero.

> **İçerik bir kutudadır.** `content` bir `BoxScope`'tur: çocuklar üst üste durur ve `Modifier.align` ile yerleşir. Yüzeyin kendi iç boşluğu yoktur.
**The content is in a box.** `content` is a `BoxScope`: the children stand one on top of another and are placed with `Modifier.align`. The surface has no padding of its own.
