# samples/ImageSamples.kt

> Bir resim
A picture

> En yalın hâli: bir `Painter` ve bir boyut. Resim kendi renkleriyle çizilir ve verilen alana oranını koruyarak sığar.
At its plainest: a `Painter` and a size. The picture is drawn in its own colours and fits the area it is given, keeping its proportions.

> Açıklama verildi: resim ekran okuyucuya ne olduğuyla okunur.
It is given a description: the picture is read to a screen reader as what it is.

> "Pantrix UI'ın işareti"
"Pantrix UI's mark"

> "Resmi gizle"
"Hide picture"

> "Resmi göster"
"Show picture"

> "Fit"
"Fit"

> "Crop"
"Crop"

> "FillBounds"
"FillBounds"

> "CenterStart"
"CenterStart"

> "Center"
"Center"

> "CenterEnd"
"CenterEnd"

> "Yıldız, resim olarak"
"Star, as a picture"

> "Yıldız, ikon olarak"
"Star, as an icon"

> "Yıldız, boyanmış resim olarak"
"Star, as a tinted picture"

> "Dama tahtası, keskin pikseller"
"Checkerboard, sharp pixels"

> "Dama tahtası, yumuşatılmış pikseller"
"Checkerboard, smoothed pixels"

> "Pantrix UI"
"Pantrix UI"

> Kendi boyutunda
At its own size

> Boyut verilmeyen resim kaynağının kendi boyutundadır: bu çizim 450dp'lik bir karedir. Bulunduğu yer daha darsa oranını koruyarak oraya sığar.
A picture given no size is its source's own size: this illustration is a square of 450dp. Where the place it stands in is narrower, it fits that place, keeping its proportions.

> Düğmeye bas: resim görünür; yeniden basınca gizlenir.
Press the button: the picture appears; press it again and it is hidden.

> Anlatan resim ve süs
A picture that says something and a decorative one

> `contentDescription` resmi ekran okuyucuya anlatır: soldaki resim "Pantrix UI'ın işareti" diye okunur. Sağdakinin açıklaması `null`: süs olduğunu söyler ve ekran okuyucudan gizlenir. Bir şey anlatan resme açıklama verilir, yalnızca süsleyen resme `null`.
`contentDescription` describes the picture for screen readers: the one on the left is read as "Pantrix UI's mark". The one on the right is given `null`: it says it is decoration, and is hidden from screen readers. A picture that says something is given a description; one that only decorates is given `null`.

> Resim yalnızca `tagKey` verildiğinde bir test etiketi taşır: soldakinin etiketi `Image_logo`'dur, sağdakinin etiketi yoktur.
A picture carries a test tag only when it is given a `tagKey`: the left one's tag is `Image_logo`, and the right one has no tag.

> Sığdırma
Fitting

> `contentScale` resmin kendisine verilen alana nasıl sığacağını söyler. Üç alan aynı boyda, 120'ye 72 dp; resim karedir.
`contentScale` says how the picture fits the area it is given. The three areas are the same size, 120 by 72 dp; the picture is square.

> `Fit` (varsayılan) resmin tamamını gösterir, yanlarda boşluk kalır. `Crop` alanı doldurur, taşan üstü ve altı kesilir. `FillBounds` alanı doldurmak için resmi gerer, oranı bozulur.
`Fit` (the default) shows the whole picture, with room left at the sides. `Crop` fills the area, and the top and the bottom, which overflow, are cut off. `FillBounds` stretches the picture to fill the area, and its proportions are lost.

> Öteki değerler de verilebilir: `Inside` yalnızca alandan büyük bir resmi küçültür, `None` resmi hiç ölçeklemez.
The other values can be given too: `Inside` only shrinks a picture larger than the area, and `None` does not scale the picture at all.

> Hizalama
Alignment

> `alignment` resmin alanın neresinde duracağını söyler; varsayılanı ortasıdır. Burada resim alana `Fit` ile sığıyor ve yanlarda yer kalıyor: `CenterStart` resmi satırın başladığı yana, `CenterEnd` bittiği yana yaslar.
`alignment` says where in the area the picture stands; the default is its centre. Here the picture fits the area with `Fit` and room is left at the sides: `CenterStart` rests the picture against the side where a line starts, and `CenterEnd` against the side where it ends.

> `Crop` ile kırpılan bir resimde `alignment` hangi parçanın görüneceğini seçer.
In a picture cropped with `Crop`, `alignment` picks which part shows.

> Renk süzgeci ve saydamlık
Colour filter and transparency

> Resim kendi renklerini korur; onları `colorFilter` değiştirir. Sırayla: resmin kendisi, `ColorFilter.tint` ile tek bir renge boyanmış hâli, doygunluğu sıfıra indiren bir renk matrisiyle gri tonlu hâli ve `alpha = 0.4f` ile soluk hâli.
A picture keeps its own colours; `colorFilter` changes them. In order: the picture itself, the picture painted in a single colour with `ColorFilter.tint`, in greyscale with a colour matrix that brings its saturation down to zero, and faded with `alpha = 0.4f`.

> Bir vektörden: ikonla farkı
From a vector: how it differs from an icon

> İkinci biçim bir `ImageVector` alır ve vektörün kendi renklerini çizer: ilk resim iki renkli bir çizim, bir drawable'dan okunmuş vektör (`ImageVector.vectorResource`).
The second overload takes an `ImageVector` and draws the vector's own colours: the first picture is an illustration of two colours, a vector read from a drawable (`ImageVector.vectorResource`).

> `PantrixIcons.Star` siyah çizilmiş bir ikondur. `PantrixImage` onu olduğu gibi, siyah çizer; koyu temada zeminden zor ayrılır. Yanındaki `PantrixIcon` aynı vektörü bulunduğu yerin içerik rengine boyar. Tek renkli bir işaret `PantrixIcon` ile, kendi renkleri olan bir çizim `PantrixImage` ile çizilir; bir resmi boyamak gerekirse `colorFilter` verilir, sondaki gibi.
`PantrixIcons.Star` is an icon drawn in black. `PantrixImage` draws it as it is, black; in the dark theme it is hard to tell from the ground. The `PantrixIcon` beside it paints the same vector in the content colour of where it sits. A mark in one colour is drawn with `PantrixIcon`, and an illustration with colours of its own with `PantrixImage`; where a picture has to be painted, it is given a `colorFilter`, as the last one is.

> Bir bitmap'ten ve örnekleme
From a bitmap, and sampling

> Üçüncü biçim bir `ImageBitmap` alır ve kendine ait bir parametresi vardır: `filterQuality`, bitmap kendi boyutundan büyük ya da küçük çizilirken nasıl örnekleneceğini söyler.
The third overload takes an `ImageBitmap` and has a parameter of its own: `filterQuality` says how the bitmap is sampled when it is drawn larger or smaller than its own size.

> Buradaki bitmap sekize sekiz piksellik bir dama tahtası ve 96dp'ye büyütülüyor. Soldakine `FilterQuality.None` verildi: pikseller keskin kalır. Sağdaki varsayılanda: pikseller kenarlarında birbirine karışır.
The bitmap here is a checkerboard of eight by eight pixels, enlarged to 96dp. The one on the left is given `FilterQuality.None`: the pixels stay sharp. The one on the right has the default: the pixels blend into each other at their edges.

> Şekil ve zemin
Shape and ground

> Resmin şekil, zemin ya da iç boşluk parametresi yoktur: üçünü de `modifier` verir. Burada `clip` alanı keser, `background` kesilen alanı boyar, `padding` resmi kenarlardan içeri alır.
A picture has no parameter for a shape, a ground or a padding: `modifier` gives all three. Here `clip` cuts the area, `background` paints the area that was cut, and `padding` brings the picture in from the edges.

> Soldaki bir daire (`shapes.full`), sağdaki yuvarlak köşeli bir kare (`shapes.lg`).
The one on the left is a circle (`shapes.full`), the one on the right a square with round corners (`shapes.lg`).

> Bir içeriğin arkasında, süs olarak
Behind content, as decoration

> Bir başlığın arkasındaki soluk logo gibi: resim yüzeyi `fillMaxSize()` ile kaplar, `ContentScale.Crop` taşan kısmını keser, `alpha` onu yazının arkasında soluk bırakır.
Like a faded logo behind a heading: the picture covers the surface with `fillMaxSize()`, `ContentScale.Crop` cuts off what overflows, and `alpha` leaves it faded behind the text.

> Açıklaması `null`'dır: süstür, ekran okuyucu yalnızca yazıyı okur.
Its description is `null`: it is decoration, and a screen reader reads the text alone.

> Bir resim: bir fotoğraf, bir çizim, bir logo. `PantrixIcon`'dan farkı renklerdir: ikon bulunduğu yerin tek rengine boyanır, resim kendi renklerini korur.
A picture: a photo, an illustration, a logo. What sets it apart from `PantrixIcon` is its colours: an icon is painted in the one colour of where it sits, and a picture keeps its own.

> Resmi kendisi yüklemez: hazır bir `Painter`, bir `ImageVector` ya da bir `ImageBitmap` alır. Bir drawable'ın `Painter`'ını `painterResource`, vektörünü `ImageVector.vectorResource` verir.
It does not load the picture itself: it takes a ready-made `Painter`, an `ImageVector` or an `ImageBitmap`. `painterResource` gives a drawable's `Painter`, and `ImageVector.vectorResource` its vector.

> **Üç kaynak.** Bir `Painter`, bir `ImageVector` ya da bir `ImageBitmap`: her biri için bir `PantrixImage` vardır, öteki parametreleri aynıdır.
**Three sources.** A `Painter`, an `ImageVector` or an `ImageBitmap`: there is a `PantrixImage` for each, and their other parameters are the same.

> **Kendi renkleri.** Resim çevresindeki içerik rengine boyanmaz. Renklerini yalnızca `colorFilter` değiştirir.
**Its own colours.** A picture is not painted in the content colour around it. Only `colorFilter` changes its colours.

> **Anlatan ya da süsleyen.** `contentDescription` resmi ekran okuyucuya anlatır. Süs olan resim bunu `contentDescription = null` ile söyler ve okuyucudan gizlenir.
**Saying something, or decorating.** `contentDescription` describes the picture for screen readers. A picture that only decorates says so with `contentDescription = null`, and is hidden from them.

> **Boyut.** Boyutu `modifier` verir. Verilmezse resim kaynağının kendi boyutundadır.
**Size.** `modifier` gives the size. Given none, the picture is its source's own size.

> **Sığdırma.** `contentScale` resmin kendisine verilen alana nasıl sığacağını söyler. Varsayılanı `Fit`'tir: resmin tamamı, oranı korunarak görünür.
**Fitting.** `contentScale` says how the picture fits the area it is given. The default is `Fit`: the whole picture shows, with its proportions kept.

> **Hizalama.** `alignment` resmin alanın neresinde duracağını söyler; varsayılanı ortasıdır.
**Alignment.** `alignment` says where in the area the picture stands; the default is its centre.

> **Saydamlık.** `alpha` resmi soluk çizer.
**Transparency.** `alpha` draws the picture faded.

> **Örnekleme.** `ImageBitmap` alan biçimde `filterQuality`, bitmap kendi boyutundan büyük ya da küçük çizilirken nasıl örnekleneceğini söyler.
**Sampling.** In the overload that takes an `ImageBitmap`, `filterQuality` says how the bitmap is sampled when it is drawn larger or smaller than its own size.

> **Otomasyon.** Resim yalnızca `tagKey` verildiğinde bir test etiketi taşır: `tagKey = "logo"` için `Image_logo`.
**Automation.** A picture carries a test tag only when it is given a `tagKey`: `Image_logo` for `tagKey = "logo"`.
