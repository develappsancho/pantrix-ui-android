# components/container/page/PageScaffoldStyle.kt

> `PantrixPageScaffold`'s geometry: the room around what a page holds and between its parts.
`PantrixPageScaffold`'un geometrisi: sayfanın tuttuklarının çevresindeki ve parçalarının arasındaki yer.

> The room at a page's sides is the theme's page margin, `PantrixTheme.layout.margin`, which grows with the window's class, unless `horizontalPadding` sets one: the bar's title starts where the content does, at that room. The rooms follow the density. A page's colours are the theme's: its background, and the bar's surface.
Sayfanın yanlarındaki yer, `horizontalPadding` bir tane vermedikçe temanın sayfa kenar boşluğudur, `PantrixTheme.layout.margin`; pencerenin sınıfıyla büyür. Bar'ın başlığı içeriğin başladığı yerden, o boşluktan başlar. Yerler yoğunluğu izler. Sayfanın renkleri temanındır: zemini ve bar'ın yüzeyi.

> The room between the page's sides and what it holds, past the scaffold's padding: unspecified, the theme's page margin, unless it is set.
Sayfanın yanlarıyla tuttukları arasındaki yer, scaffold'un payından sonra: verilmezse belirsizdir, yani temanın sayfa kenar boşluğudur.

> The room above what the page holds and below it: 16dp.
Sayfanın tuttuklarının üstündeki ve altındaki yer: 16dp.

> The room between the page's heading, its header and its content: 16dp.
Sayfanın başlığı, üst kısmı ve içeriği arasındaki yer: 16dp.

> The room between two of the page's actions, and between them and what stands beside them: 8dp.
Sayfanın iki eylemi arasındaki ve eylemlerle yanlarındaki arasındaki yer: 8dp.

> The page's bar's own geometry, over the theme's. The bar's title starts at `horizontalPadding` unless this sets where.
Sayfanın bar'ının kendi geometrisi, temanınkinin üstünde. Bu bir yer vermedikçe bar'ın başlığı `horizontalPadding`'den başlar.

> The room between the title of a heading in the page's content and the line under it: unspecified, none.
Sayfanın içeriğindeki bir başlığın başlığıyla altındaki satır arasındaki boşluk: belirtilmezse hiç.

> How wide the line under that heading's title runs at most, so that a sentence there is read in one sweep in a wide window: unspecified, as wide as the heading.
O başlığın altındaki satırın en çok ne kadar geniş olduğu, oradaki bir cümle geniş bir pencerede bir bakışta okunsun diye: belirtilmezse başlık kadar geniş.

> Where the actions after that heading stand against its lines: unspecified, in their middle; `Alignment.Bottom` sets them down by the line under the title, as a design that lines a page's button up with its last line draws them.
O başlıktan sonraki eylemlerin satırlarına göre nerede durduğu: belirsizse ortalarında; `Alignment.Bottom` onları başlığın altındaki satırın hizasına indirir, bir sayfanın düğmesini son satırıyla hizalayan bir tasarımın çizdiği gibi.

> How wide what a page of `PageWidth.Content` or `PageWidth.Centered` shows runs at most: unspecified, the theme's content width, `PantrixTheme.layout.maxContentWidth`. A page whose design draws one column of its own width, as a form's narrower than the theme's pages, gives it here; the page's margins stay around it where the room is narrower.
`PageWidth.Content` ya da `PageWidth.Centered` bir sayfanın gösterdiğinin en çok ne kadar geniş olduğu: belirtilmezse temanın içerik genişliği, `PantrixTheme.layout.maxContentWidth`. Tasarımı kendi genişliğinde tek bir sütun çizen bir sayfa, temanın sayfalarından dar bir formunki gibi, onu burada verir; oda daha darsa sayfanın kenar payları onun çevresinde kalır.
