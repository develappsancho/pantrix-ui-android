# components/overlay/sheet/SheetStyle.kt

> The edge of the window a `PantrixSheet` lies along.
Bir `PantrixSheet`'in boyunca durduğu pencere kenarı.

> The bottom edge. The sheet is as wide as the window up to the style's `maxWidth` and as tall as what it holds, and a drag down closes it.
Alt kenar. Sheet pencere kadar, en çok da stilin `maxWidth`'i kadar geniştir ve içeriği kadar yüksektir; aşağı sürüklemek onu kapatır.

> The end edge, the left one in a right-to-left layout. The sheet is as tall as the window and the style's `sideWidth` wide, and a drag towards the edge closes it.
Son kenar, sağdan sola bir düzende soldaki. Sheet pencere kadar yüksek ve stilin `sideWidth`'i kadar geniştir, kenara doğru sürüklemek onu kapatır.

> The start edge, the right one in a right-to-left layout: an app's menu, which a narrow window keeps in a sheet rather than beside its content. The sheet is as tall as the window and the style's `sideWidth` wide, and a drag towards the edge closes it.
Baş kenar, sağdan sola bir düzende sağdaki: dar bir pencerenin içeriğinin yanında değil bir sheet'te tuttuğu, uygulamanın menüsü. Sheet pencere kadar yüksek ve stilin `sideWidth`'i kadar geniştir, kenara doğru sürüklemek onu kapatır.

> The bottom edge in a narrow window, the `Compact` width class, as a full-screen sheet, and the end edge in every wider one: a form or the details of what was pressed, which fill a phone and stand beside the content on a tablet. The window is the one the sheet is shown over, and it is asked as the sheet opens: one that is open stays as it is when the window changes.
Dar bir pencerede, `Compact` genişlik sınıfında, tam ekran bir sheet olarak alt kenar; her daha geniş pencerede son kenar: bir form ya da basılanın ayrıntısı, telefonu doldurur ve tablette içeriğin yanında durur. Pencere, sheet'in üstünde gösterildiği penceredir ve sheet açılırken sorulur: açık olan, pencere değişince olduğu gibi kalır.

> `PantrixSheet`'s geometry.
`PantrixSheet`'in geometrisi.

> The space between the handle, the title and the content comes from the theme's spacing, so it follows density, and so do the room around the handle and the one at the title's sides. The margin, which is a target for a tap, the widths, the corners, the shadow and the handle itself do not. A sheet's colours are not part of its style: they are the theme's, and `SheetColors` where a call has its own.
Tutamak, başlık ve içerik arasındaki boşluk temanın boşluklarından gelir, bu yüzden yoğunluğu izler; tutamağın çevresindeki ve başlığın yanlarındaki boşluk da öyle. Scrim'e bırakılan pay bir dokunma hedefidir; o, genişlikler, köşeler, gölge ve tutamağın kendisi izlemez. Bir sheet'in renkleri stilinin parçası değildir: temanın renkleridir, bir çağrının kendi renkleri varsa `SheetColors`'tan gelir.

> The corners that face the app: the top two of a sheet along the bottom edge, the start two of one along the end edge. The corners at the window's edge are square. Large.
Uygulamaya bakan köşeler: alt kenardaki bir sheet'in üstteki iki köşesi, son kenardaki bir sheet'in baştaki iki köşesi. Pencerenin kenarındaki köşeler düzdür. Büyük.

> The widest a sheet along the bottom edge gets; in a wider window it stays in the middle of the edge.
Alt kenardaki bir sheet'in en çok genişliği; daha geniş bir pencerede sheet kenarın ortasında durur.

> How wide a sheet along the end edge is, where the window leaves it that room.
Son kenardaki bir sheet'in genişliği, pencere ona o kadar yer bırakıyorsa.

> Kept clear between the sheet and the far side of the window, so that the scrim still shows there and a tap on it closes the sheet: above a tall sheet along the bottom edge, beside a sheet along the end edge in a narrow window. It is a target for a tap, so it is Android's smallest touch target.
Sheet ile pencerenin karşı kenarı arasında açık bırakılan pay: böylece scrim orada görünmeye devam eder ve ona dokunmak sheet'i kapatır. Alt kenardaki yüksek bir sheet'in üstünde, dar bir pencerede son kenardaki bir sheet'in yanında kalır. Dokunulacak bir hedef olduğu için Android'in en küçük dokunma hedefi kadardır.

> How high the sheet floats over the scrim, which is how large its shadow is.
Sheet'in, scrim'in üstünde ne kadar yüksekte durduğu, yani gölgesinin ne kadar büyük olduğu.

> How long the drag handle is, which a sheet along the bottom edge draws while a drag can move it.
Tutamağın uzunluğu; tutamağı alt kenardaki bir sheet, sürüklenebildiği sürece çizer.

> How thick the drag handle is: `handleWidth` is how long it is.
Sürükleme tutamacının ne kadar kalın olduğu: ne kadar uzun olduğu `handleWidth`'tir.

> Above and below the handle.
Tutamağın üstündeki ve altındaki boşluk.

> The sheet's shadow, drawn as a page draws one, in place of `elevation`. Unspecified keeps the elevation.
Alt sayfanın `elevation`'ın yerine bir sayfanın çizdiği gibi çizilen gölgesi. Belirsiz olursa yükseltiyi korur.

> What a `PantrixSheet` is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir çağrı için bir `PantrixSheet`'in boyandığı renkler: verilen renk kullanılır, verilmeyen temanın kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for the title, the handle and the close icon, unless those are given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen `container` temanın rol renklerinden biriyse başlık, tutamak ve kapatma ikonu, kendilerine ayrıca renk verilmedikçe, temanın o renkle eşlediği rengi alır. Hiçbir rolde olmayan bir zeminde bu olmaz: üstünde okunan rengi çağıran verir.

> The sheet's fill. The theme's `surface`.
Sheet'in zemini. Temanın `surface` rengi.

> The title. The theme's `textPrimary`.
Başlık. Temanın `textPrimary`'si.

> The drag handle of a sheet along the bottom edge, as it is drawn, with its own alpha. The theme's `textSecondary` at 40%: faint, and seen on any surface.
Alt kenardaki bir sheet'in tutamağı: çizildiği hâliyle, kendi alfasıyla birlikte. Temanın `textSecondary` renginin %40'ı: soluktur ve her yüzeyde görünür.

> The icon of the close button of a sheet along the end edge. The theme's `onSurface`.
Son kenardaki bir sheet'in kapatma düğmesinin ikonu. Temanın `onSurface` rengi.

> The dimming laid over the app behind the sheet, with its own alpha. The theme's `scrim`.
Sheet'in arkasında uygulamanın üstüne serilen scrim, kendi alfasıyla birlikte. Temanın `scrim` rengi.

> What the sheet holds is written in, where it gives no colour of its own. On the theme's own grounds each thing in it keeps the theme's default; on a fill, the colour the theme pairs with it, and the `title`'s where no role has that fill.
Sheet'in tuttuğunun, kendi rengini vermediği yerde yazıldığı renk. Temanın kendi zeminlerinde içindeki her şey temanın varsayılanında kalır; bir dolguda temanın onunla eşlediği renktir, hiçbir rolün olmayan bir dolguda da `title`'ınki.

> How far the title and the close button stand from the sheet's sides: the theme's `lg` spacing unless given. What the sheet holds has its own.
Başlığın ve kapatma düğmesinin sheet'in kenarlarından uzaklığı: verilmezse temanın `lg` boşluğu. Sheet'in içindekinin kendi boşluğu vardır.

> The shape of the button the cross of a sheet along a side edge stands in, drawn as an outlined `PantrixIconButton` and as large as the theme's. Unspecified draws the cross alone.
Yan kenardaki bir sheet'in çarpısının içinde durduğu düğmenin şekli; düğme çerçeveli bir `PantrixIconButton` gibi ve temadaki boyutunda çizilir. Belirtilmezse çarpı tek başına çizilir.

> The fill of the button the cross stands in, where the style has a `closeButtonShape`: none unless given.
Stilin bir `closeButtonShape`'i olduğunda çarpının içinde durduğu düğmenin dolgusu: verilmezse yoktur.

> The edge of that button. The theme's `border`, or the colour the theme pairs with a `container` that is one of its role colours.
O düğmenin kenarı. Temanın `border` rengi, ya da `container` temanın rol renklerinden biriyse temanın onunla eşlediği renk.
