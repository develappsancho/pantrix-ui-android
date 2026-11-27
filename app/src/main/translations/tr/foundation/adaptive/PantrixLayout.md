# foundation/adaptive/PantrixLayout.kt

> The measures a page is laid out by in a window of one width class. `PantrixTheme.layout` gives those of the window in effect:
Tek bir genişlik sınıfındaki pencerede bir sayfanın düzenlendiği ölçüler. `PantrixTheme.layout` geçerli pencerenin ölçülerini verir:

> The margin and the gutter are air: the interface density scales them as it scales the spacing. The columns are a count and the content's widest is a measure of the content, and the density scales neither.
Kenar boşluğu ve sütun arası boşluktur: arayüz yoğunluğu onları boşluğu ölçeklediği gibi ölçekler. Sütunlar bir sayı, içeriğin en fazla genişliği içeriğin ölçüsüdür; yoğunluk ikisini de ölçeklemez.

> The room between the edge of the window, or of a pane, and the content: what a page pads its content by at its sides.
Pencerenin ya da bir panelin kenarı ile içerik arasındaki boşluk: bir sayfanın içeriğine yanlarında verdiği iç boşluk.

> The room between columns of a grid, and between panes that stand side by side.
Bir ızgaranın sütunları arasındaki ve yan yana duran paneller arasındaki boşluk.

> How many columns a page's grid has across its room: a part of the page spans some of them, and `spanWidth` says how wide that is. A phone has 4, a tablet 8 and a wider window 12.
Bir sayfanın ızgarasının yerinde kaç sütun olduğu: sayfanın bir parçası bunlardan birkaçına yayılır, ne kadar geniş olduğunu `spanWidth` söyler. Telefonda 4, tablette 8, daha geniş bir pencerede 12.

> How wide a page's content grows at the most: past it, the room of a wide window is left beside the content, since a line of text across a large tablet is not read. `Dp.Infinity` where the content takes all the room it has. `Modifier.maxContentWidth()` keeps content to it.
Bir sayfanın içeriğinin en fazla ne kadar genişlediği: ötesinde geniş bir pencerenin yeri içeriğin yanında boş kalır, çünkü büyük bir tabletin boyunca uzanan bir satır okunmaz. İçeriğin elindeki bütün yeri aldığı yerde `Dp.Infinity`. `Modifier.maxContentWidth()` içeriği ona göre tutar.

> These measures at an interface density: the margin and the gutter multiplied by `factor`, the columns and the content's widest as they are.
Bir arayüz yoğunluğunda bu ölçüler: kenar boşluğu ve sütun arası `factor` ile çarpılır, sütunlar ve içeriğin en fazla genişliği olduğu gibi kalır.

> the room the columns share, as wide as the page's content: within its margins.
sütunların paylaştığı yer, sayfanın içeriği kadar geniş: kenar boşluklarının içinde.

> how many of the columns the part spans, from 1 to `columns`.
parçanın kaç sütuna yayıldığı, 1'den `columns`'a kadar.

> How wide a part that spans `span` of the `columns` is in `available` room: its columns, and the gutters between them. The columns are as wide as each other, and a gutter stands between each two:
`span` kadar `columns`'a yayılan bir parçanın `available` yerde ne kadar geniş olduğu: sütunları ve aralarındaki sütun araları. Sütunlar birbiri kadar geniştir, her ikisinin arasında bir sütun arası durur:

> Room too narrow for its gutters leaves the columns no width: a part is then as wide as the gutters it spans.
Sütun aralarına dar gelen bir yer sütunlara genişlik bırakmaz: parça o zaman yayıldığı sütun araları kadar geniştir.

> The layout's measures for each width class of a window: what `PantrixTheme.layout` picks from.
Bir pencerenin her genişlik sınıfı için düzen ölçüleri: `PantrixTheme.layout` bunların arasından seçer.

> A phone has little width to give away and a large tablet has it to spare, so the margin and the gutter grow with the window. By default the margin is 16dp, 24dp from Medium and 32dp from Large; the gutter is 16dp, and 24dp from Expanded. Every one of them is a step of the spacing scale. The grid has 4 columns, 8 from Medium and 12 from Expanded, and the content grows without a bound until Large, where it stops at 1040dp.
Telefonun verecek genişliği azdır, büyük bir tabletin fazladır; bu yüzden kenar boşluğu ve sütun arası pencereyle büyür. Varsayılan kenar boşluğu 16dp, Medium'dan itibaren 24dp, Large'dan itibaren 32dp; sütun arası 16dp, Expanded'dan itibaren 24dp. Her biri boşluk ölçeğinin bir adımıdır. Izgara 4 sütundur, Medium'dan itibaren 8, Expanded'dan itibaren 12; içerik Large'a kadar sınırsız genişler, orada 1040dp'de durur.

> A product gives the theme its own for the classes it has designed, and the rest stay as they are:
Bir ürün, tasarladığı sınıflar için kendi ölçülerini temaya verir; gerisi olduğu gibi kalır:

> A class given its own measures has the columns and the widest content it is given: left out, they are a phone's, 4 columns and no bound. A product that gives a wider class its own measures gives them too:
Kendi ölçüleri verilen bir sınıfın sütunları ve en fazla içerik genişliği de verilendir: verilmezlerse bir telefonunkilerdir, 4 sütun ve sınırsız. Daha geniş bir sınıfa kendi ölçülerini veren bir ürün onları da verir:

> The measures of a window narrower than 600dp: a phone held upright.
600dp'den dar bir pencerenin ölçüleri: dikey tutulan bir telefon.

> The measures from 600dp: a tablet held upright, an open foldable.
600dp'den itibaren ölçüler: dikey tutulan bir tablet, açık bir katlanabilir.

> The measures from 840dp: a tablet on its side.
840dp'den itibaren ölçüler: yatay tutulan bir tablet.

> The measures from 1200dp: a large tablet on its side.
1200dp'den itibaren ölçüler: yatay tutulan büyük bir tablet.

> The measures from 1600dp. They are `large`'s unless given: few products design that width apart.
1600dp'den itibaren ölçüler. Verilmezse `large`'ın ölçüleridir: o genişliği ayrıca tasarlayan ürün azdır.

> The measures of a window whose width class is `widthClass`.
Genişlik sınıfı `widthClass` olan bir pencerenin ölçüleri.

> the interface density's scale: each class's margin and gutter are multiplied by it.
arayüz yoğunluğunun ölçeği: her sınıfın kenar boşluğu ve sütun arası onunla çarpılır.

> Density applies here, not at each call site, so one switch rescales the measures of every class.
Yoğunluk her çağrı yerinde değil, burada uygulanır; böylece tek bir anahtar her sınıfın ölçülerini yeniden ölçekler.
