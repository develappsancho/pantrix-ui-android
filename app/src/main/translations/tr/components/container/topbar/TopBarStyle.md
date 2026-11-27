# components/container/topbar/TopBarStyle.kt

> Where a `PantrixTopBar` puts its title.
Bir `PantrixTopBar`'ın başlığını nereye koyduğu.

> At the start, after the navigation icon: Android's top bars.
Başta, gezinme ikonundan sonra: Android'in üst bar'ları.

> In the middle of the bar, whatever stands beside it, while it fits there.
Yanında ne durursa dursun, sığdığı sürece bar'ın ortasında.

> The icon a `PantrixBackButton` draws.
Bir `PantrixBackButton`'ın çizdiği ikon.

> An arrow: Android's back button.
Ok: Android'in geri düğmesi.

> A chevron, for a brand whose bars go back by one.
Ok başı, bar'ları bir adım geri giden bir marka için.

> `PantrixTopBar`'s geometry, and the icon `PantrixBackButton` draws.
`PantrixTopBar`'ın geometrisi ve `PantrixBackButton`'ın çizdiği ikon.

> `titleInset` keeps the title clear of an edge that has nothing beside it; next to a navigation icon or the actions the title is `titleGap` away from them. The bar is taller than `height` only where what it holds needs it. The heights and the room in the bar follow the density; where the title stands and which icon goes back do not. A top bar's colours are not part of its style: they are the theme's, and `TopBarColors` where a bar has its own.
`titleInset`, başlığı yanında bir şey olmayan kenardan uzak tutar. Gezinme ikonunun ya da eylemlerin yanında başlık onlardan `titleGap` kadar uzaktadır. Bar yalnızca içindeki gerektirdiğinde `height`'tan yüksektir. Yükseklikler ve bar'ın içindeki boşluklar yoğunlukla ölçeklenir. Başlığın yeri ve geri ikonunun hangisi olduğu yoğunluğa bağlı değildir. Bir üst bar'ın renkleri stilinin parçası değildir: temanın renkleridir, bar'ın kendi renkleri varsa `TopBarColors`'tır.

> How tall the bar is, under the insets it keeps clear: 54dp.
Bar'ın, açık bıraktığı payların altındaki yüksekliği: 54dp.

> How tall a bar with a collapsing title is before it collapses: `height`, and under it the band that holds the title in a large type. 106dp: a band of 52dp. A band is taller only where its lines need it, and a style that sets this no higher than `height` has no band: its bar is of one height, with a state or without.
Çöken başlıklı bir bar'ın çökmeden önceki yüksekliği: `height` ve onun altında, başlığı büyük yazan bant. 106dp: bant 52dp'dir. Bant yalnızca içindeki satırlar gerektirdiğinde daha yüksek olur. Bunu `height`'tan yüksek vermeyen bir stilin bandı yoktur: bar'ı, durum verilse de verilmese de tek yüksekliktedir.

> The room between the bar's edges and the navigation icon and the actions: 8dp.
Bar'ın kenarları ile gezinme ikonu ve eylemler arasındaki boşluk: 8dp.

> How far the title stands from the bar's start edge where there is no navigation icon, and from its end edge where there are no actions: 16dp. The title is never nearer an edge than `horizontalPadding`.
Gezinme ikonu yokken başlığın bar'ın başlangıç kenarına, eylemler yokken bitiş kenarına uzaklığı: 16dp. Başlık hiçbir kenara `horizontalPadding`'den yakın olmaz.

> The room between the navigation icon and the title, and between the title and the actions: 8dp.
Gezinme ikonu ile başlık ve başlık ile eylemler arasındaki aralık: 8dp.

> Where the title stands: at the start.
Başlığın yeri: başta.

> What a `PantrixBackButton` draws: an arrow.
Bir `PantrixBackButton`'ın ne çizdiği: ok.

> What a `PantrixTopBar` is painted with, for a bar that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir bar için `PantrixTopBar`'ın neyle boyandığı: verilen renk kullanılır, verilmeyen temanınki olarak kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for what the bar holds, unless `content` is given too. A fill no role has does not: what reads on it is the caller's to give.
Buraya verilen `container` temanın rol renklerinden biriyse, bar'ın içindekiler için temanın onunla eşleştirdiği renk kendiliğinden gelir, `content` de verilmediği sürece. Hiçbir rolde olmayan bir dolguda gelmez: üstünde okunan rengi çağıran verir.

> The bar's fill, which runs behind the insets the bar keeps clear. The theme's `surface`.
Bar'ın dolgusu. Bar'ın açık bıraktığı payların arkasına uzanır. Temanın `surface`'ıdır.

> The title, the subtitle, and the icons of the navigation icon and the actions that give no colour of their own. On the theme's own fill the title is the theme's `textPrimary`, the subtitle its `textSecondary`, and an icon its own default.
Başlık, alt başlık ve gezinme ikonu ile eylemlerdeki ikonlardan kendi rengini vermeyenler. Temanın kendi dolgusunda başlık temanın `textPrimary`, alt başlık `textSecondary` rengindedir, ikon da kendi varsayılanındadır.

> The line along the bar's bottom edge while content is scrolled under it. The theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of `content`: the edge a subtle button has.
İçerik bar'ın altına kaymışken alt kenarı boyunca çizilen çizgi. Temanın kendi zeminlerinde temanın `divider` rengidir. Bir dolgunun üstünde, o çizginin okunmayacağı yerde, `content`'in bir payıdır: Subtle bir düğmenin kenarı gibi.
