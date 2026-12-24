# foundation/adaptive/WindowSizeClass.kt

> How wide a window is, as one of five classes a layout chooses by: the shape of its navigation, the number of its panes, the columns of a grid.
Bir pencerenin ne kadar geniş olduğu, beş sınıftan biri olarak. Bir düzen bu sınıfa göre seçer: gezinmesinin biçimini, panel sayısını, bir ızgaranın sütunlarını.

> The classes are in order, so a rule that holds from a width on is a comparison: `widthClass >= WindowWidthClass.Expanded`. `PantrixBreakpoints` says where each begins.
Sınıflar sıralıdır, bu yüzden bir genişlikten itibaren geçerli olan kural bir karşılaştırmadır: `widthClass >= WindowWidthClass.Expanded`. Her birinin nerede başladığını `PantrixBreakpoints` söyler.

> Narrower than 600dp: a phone held upright, a foldable's cover screen, a narrow window of a split screen.
600dp'den dar: dikey tutulan bir telefon, bir katlanabilirin kapak ekranı, bölünmüş ekranın dar bir penceresi.

> From 600dp: an open foldable, a tablet held upright, a split screen.
600dp'den itibaren: açık bir katlanabilir, dikey tutulan bir tablet, bölünmüş ekran.

> From 840dp: a tablet on its side, and most phones on theirs (see `WindowHeightClass.Compact`).
840dp'den itibaren: yatay tutulan bir tablet ve yatay tutulan çoğu telefon (bkz. `WindowHeightClass.Compact`).

> From 1200dp: a large tablet on its side, a window of a desktop mode.
1200dp'den itibaren: yatay tutulan büyük bir tablet, bir masaüstü kipinin penceresi.

> From 1600dp: an external display.
1600dp'den itibaren: harici bir ekran.

> How tall a window is, as one of three classes.
Bir pencerenin ne kadar yüksek olduğu, üç sınıftan biri olarak.

> A layout follows the width first. The height says when there is no room to stack things: a `Compact` window is a phone on its side, as wide as a tablet and less than half as tall, where each bar laid across the screen takes a seventh of it.
Bir düzen önce genişliğe bakar. Yükseklik, üst üste dizecek yer kalmadığını söyler: `Compact` bir pencere yatay tutulan bir telefondur, bir tablet kadar geniştir ve yüksekliği onun yarısından azdır. Orada ekran boyunca uzanan her bar ekranın yedide birini alır.

> Shorter than 480dp: a phone on its side.
480dp'den kısa: yatay tutulan bir telefon.

> From 480dp: most phones held upright, a tablet on its side.
480dp'den itibaren: dikey tutulan çoğu telefon, yatay tutulan bir tablet.

> From 900dp: a tablet held upright, and a tall phone held upright.
900dp'den itibaren: dikey tutulan bir tablet ve dikey tutulan uzun bir telefon.

> Where each window class begins: the least width of a Medium, Expanded, Large and ExtraLarge window, and the least height of a Medium and an Expanded one. A window narrower than `medium` is Compact, as is one shorter than `heightMedium`.
Her pencere sınıfının başladığı yer: Medium, Expanded, Large ve ExtraLarge bir pencerenin en küçük genişliği, Medium ve Expanded bir pencerenin en küçük yüksekliği. `medium`'dan dar bir pencere Compact'tır, `heightMedium`'dan kısa olan da öyle.

> The defaults are Android's window size classes. A product whose layouts change elsewhere gives its own to `rememberPantrixWindow`.
Varsayılanlar Android'in pencere boyutu sınıflarıdır. Düzenleri başka yerlerde değişen bir ürün kendi sınırlarını `rememberPantrixWindow`'a verir.

> `IllegalArgumentException` when the widths, or the heights, do not rise from each to the next.
`IllegalArgumentException`, genişlikler ya da yükseklikler birinden ötekine artmıyorsa.

> The least width of a `WindowWidthClass.Medium` window.
`WindowWidthClass.Medium` bir pencerenin en küçük genişliği.

> The least width of a `WindowWidthClass.Expanded` window.
`WindowWidthClass.Expanded` bir pencerenin en küçük genişliği.

> The least width of a `WindowWidthClass.Large` window.
`WindowWidthClass.Large` bir pencerenin en küçük genişliği.

> The least width of a `WindowWidthClass.ExtraLarge` window.
`WindowWidthClass.ExtraLarge` bir pencerenin en küçük genişliği.

> The least height of a `WindowHeightClass.Medium` window.
`WindowHeightClass.Medium` bir pencerenin en küçük yüksekliği.

> The least height of a `WindowHeightClass.Expanded` window.
`WindowHeightClass.Expanded` bir pencerenin en küçük yüksekliği.

> The class of a window `width` wide: the highest one whose least width it has reached. A width not known yet, zero or unspecified, is Compact.
`width` genişliğindeki bir pencerenin sınıfı: en küçük genişliğine ulaştığı en yüksek sınıf. Henüz bilinmeyen bir genişlik, sıfır ya da belirtilmemiş, Compact'tır.

> The class of a window `height` tall: the highest one whose least height it has reached. A height not known yet, zero or unspecified, is Compact.
`height` yüksekliğindeki bir pencerenin sınıfı: en küçük yüksekliğine ulaştığı en yüksek sınıf. Henüz bilinmeyen bir yükseklik, sıfır ya da belirtilmemiş, Compact'tır.

> 600, 840, 1200 and 1600dp wide; 480 and 900dp tall.
600, 840, 1200 ve 1600dp genişlikte; 480 ve 900dp yükseklikte.
