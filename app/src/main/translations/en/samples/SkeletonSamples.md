# samples/SkeletonSamples.kt

> Bir paragrafın yerinde
In place of a paragraph

> En yalın hâli: yüklenen bir paragrafın yerini tutan üç satır. `lines` satır sayısıdır; son satır ötekilerden kısadır, böylece blok bir paragraf gibi okunur.
At its plainest: three lines standing in for a paragraph that is loading. `lines` is the number of lines; the last line is shorter than the others, so the block reads as a paragraph.

> Üstünden geçen bant bir şeyin yüklendiğini söyler; Android animasyonları kaldırdığında bant durur. TalkBack üç satır için bir kez "Yükleniyor" der.
The band that moves across them says something is loading; when Android has removed animations the band keeps still. TalkBack says "Loading" once for the three lines.

> "AY"
"AY"

> "Ayşe Yılmaz"
"Ayşe Yılmaz"

> "Tasarım ekibi"
"Design team"

> "İçeriği getir"
"Bring in the content"

> "Yeniden yükle"
"Reload"

> Kendi renginde
In its own colour

> `colors` iskelete temanın değil, verilen renkleri verir. İki renk vardır: `base` bloğun kendi rengi, `highlight` üstünden geçen bant. Burada ikisi de uygulamanın kendi morunun soluk birer hâli: zemin ne olursa olsun görünür. Android animasyonları kaldırdığında bant durur ve yalnızca `base` görünür.
`colors` puts the skeleton in the colours it is given, not the theme's. There are two: `base` is the block's own colour, `highlight` the band that moves across it. Here both are pale versions of the app's own purple: they show whatever the ground is. When Android has removed animations the band keeps still and only `base` shows.

> Yalnızca verilen renk değişir; verilmeyen temanın rolünde kalır.
Only a colour that is set changes; one that is left out stays the theme's role.

> Tek bir blok ve şekli
A single block and its shape

> `PantrixSkeleton` tek bir bloktur ve kendi boyutu yoktur: boyutunu `modifier` verir, yerini tuttuğu içeriğinki kadar. `shape` bloğun köşeleridir.
`PantrixSkeleton` is a single block and has no size of its own: `modifier` gives it its size, that of the content it stands in for. `shape` is the block's corners.

> Sırayla: bir avatarın dairesi (`shapes.full`), bir resmin dikdörtgeni (`shapes.md`), bir düğmenin hapı ve şekil verilmeyen bir satır. Varsayılan şekil temanın en küçük yuvarlağıdır: `shapes.xs`.
In order: an avatar's circle (`shapes.full`), an image's rectangle (`shapes.md`), a button's pill, and a line that is given no shape. The default shape is the theme's smallest rounding: `shapes.xs`.

> Satır yüksekliği
Line height

> `lineHeight` her satırın yüksekliğidir; varsayılanı `PantrixTheme.spacing.md`, 12dp. Yerini tuttuğu yazının boyuna göre seçilir: üstte küçük bir yazı için 8dp, ortada varsayılan, altta bir başlık için 20dp. Satırların arasındaki boşluk değişmez.
`lineHeight` is the height of each line; its default is `PantrixTheme.spacing.md`, 12dp. It is chosen to suit the size of the text it stands in for: 8dp at the top for small text, the default in the middle, and 20dp at the bottom for a heading. The space between the lines does not change.

> Bir kez duyurulan satır
A row announced once

> Bir avatar ve iki satır: bir liste satırının iskeleti. İki parçanın ikisi de "Yükleniyor" deseydi TalkBack aynı satır için iki kez söylerdi.
An avatar and two lines: the skeleton of a list row. If both parts said "Loading", TalkBack would say it twice for the same row.

> Parçalara `contentDescription = null` verildi. Yüklendiğini satırın tamamı bir kez söyler, temanın kendi metniyle: `PantrixTheme.strings.loading`.
The parts are given `contentDescription = null`. The row as a whole says once that it is loading, in the theme's own string: `PantrixTheme.strings.loading`.

> Bir dolgunun üstünde
On a fill

> İskelet çevresindeki içerik rengine bakmaz: temanın zemini olmayan bir dolguda renklerini çağıran verir. Buradaki yüzey `info` rolünün `container`'ında.
A skeleton does not look at the content colour around it: on a fill that is not one of the theme's grounds, the caller gives its colours. The surface here is in the `info` role's `container`.

> `base` o yüzeyde yazılan rengin (`onContainer`) soluk bir hâli, `highlight` yüzeyin kendi rengi: bant, satırların içinden geçen bir açıklık gibi görünür.
`base` is a pale version of the colour written on that surface (`onContainer`), and `highlight` is the surface's own colour: the band looks like an opening that passes through the lines.

> İçerik gelene kadar
Until the content arrives

> İskelet, yerini tuttuğu içeriğe benzer: avatarın yerinde aynı boyda bir daire, iki satır yazının yerinde iki satır. Düğmeye bas: içerik gelir ve iskeletin yerini alır. İkisinden hangisinin çizileceğine çağıran karar verir.
A skeleton resembles the content it stands in for: a circle of the same size in place of the avatar, two lines in place of two lines of text. Press the button: the content arrives and takes the skeleton's place. The caller decides which of the two is drawn.

> Yüklenirken dairenin açıklaması yoktur; "Yükleniyor"u yanındaki satırlar bir kez söyler. Satırların etiketi (`tagKey`) bir testin beklediğidir: `SkeletonText_profile` gidince içerik gelmiştir.
While it loads, the circle has no description; the lines beside it say "Loading" once. The lines' tag (`tagKey`) is what a test waits on: once `SkeletonText_profile` is gone, the content has arrived.

> Henüz gelmemiş içeriğin yerini tutan soluk bir blok: yüklenen bir paragrafın satırları, bir avatarın dairesi, bir resmin dikdörtgeni. Gelecek içeriğin şeklini ve yerini önceden gösterir; üstünden geçen bir bant, bir şeyin yüklendiğini söyler.
A pale block that stands in for content that has not arrived yet: the lines of a paragraph that is loading, an avatar's circle, an image's rectangle. It shows the shape and the place of the content to come ahead of time; a band moving across it says something is loading.

> İki bileşendir: `PantrixSkeleton` tek bir blok, `PantrixSkeletonText` bir paragrafın satırları. Bir kartın tamamının yer tutucusu ayrı bir bileşendir: `PantrixCardSkeleton`.
It is two components: `PantrixSkeleton` is a single block, `PantrixSkeletonText` the lines of a paragraph. The placeholder for a whole card is a component of its own: `PantrixCardSkeleton`.

> **Boyutu çağıran verir.** `PantrixSkeleton`'ın kendi boyutu yoktur: `modifier` ile, yerini tuttuğu içeriğin boyutunda verilir.
**The caller gives the size.** `PantrixSkeleton` has no size of its own: it is given with `modifier`, the size of the content it stands in for.

> **Şekil.** `shape` bloğun köşeleridir. Varsayılanı temanın en küçük yuvarlağıdır (`shapes.xs`); bir avatarın yerinde `shapes.full` bir daire çizer.
**Shape.** `shape` is the block's corners. Its default is the theme's smallest rounding (`shapes.xs`); in place of an avatar, `shapes.full` draws a circle.

> **Satırlar.** `PantrixSkeletonText` `lines` kadar satır çizer. Son satır ötekilerden kısadır: blok bir paragraf gibi okunur. `lineHeight` satırların yüksekliğidir.
**Lines.** `PantrixSkeletonText` draws as many lines as `lines` says. The last line is shorter than the others: the block reads as a paragraph. `lineHeight` is the height of the lines.

> **Bant.** Bloğun üstünden başka tonda bir bant geçer, bir uçtan ötekine gidip gelir: açık temada bloktan açık, koyu temada ondan koyu. Android animasyonları kaldırdığında bant durur ve blok yalnızca kendi rengindedir.
**Band.** A band of another shade moves across the block, from one end to the other and back: lighter than the block in the light theme, darker in the dark one. When Android has removed animations the band keeps still, and the block is in its own colour alone.

> **Renkler.** `SkeletonColors` iki renktir: bloğun kendi rengi (`base`) ve üstünden geçen bant (`highlight`). Verilmeyen renk temanın rolünde kalır: `disabledContent` ve `divider`.
**Colours.** `SkeletonColors` is two colours: the block's own (`base`) and the band that moves across it (`highlight`). A colour that is left out stays the theme's role: `disabledContent` and `divider`.

> **Dolgunun üstünde.** İskelet çevresindeki içerik rengine bakmaz: temanın zemini olmayan bir dolguda renklerini çağıran verir.
**On a fill.** A skeleton does not look at the content colour around it: on a fill that is not one of the theme's grounds, the caller gives its colours.

> **Ekran okuyucu.** Her iskelet `contentDescription`'ını söyler; varsayılanı temanın dilindeki "Yükleniyor"dur. `PantrixSkeletonText` bütün satırları için bir kez söyler.
**Screen reader.** Every skeleton says its `contentDescription`; the default is "Loading" in the theme's language. `PantrixSkeletonText` says it once for all its lines.

> **Bir kez duyurmak.** Birkaç iskeletten oluşan bir yer tutucuda parçalara `contentDescription = null` verilir ve yüklendiğini onları saran öğe bir kez söyler.
**Announcing once.** In a placeholder made of several skeletons the parts are given `contentDescription = null`, and the parent around them says once that it is loading.
