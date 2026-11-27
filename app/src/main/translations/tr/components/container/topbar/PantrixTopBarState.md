# components/container/topbar/PantrixTopBarState.kt

> A `PantrixTopBarState` that survives a configuration change, for a `PantrixTopBar` with a collapsing title.
Çöken başlıklı bir `PantrixTopBar` için, yapılandırma değişikliğinde kaybolmayan bir `PantrixTopBarState`.

> How far a `PantrixTopBar` with a collapsing title has collapsed, and the scroll that collapses it.
Çöken başlıklı bir `PantrixTopBar`'ın ne kadar çöktüğü ve onu çökerten kaydırma.

> A bar given a state is `TopBarStyle.expandedHeight` tall, with its title in a large type in a band under the navigation icon and the actions. As the content under it scrolls up the band closes, the title comes into the row, and the bar is `TopBarStyle.height` tall. The content hands the bar its scroll with `topBarScroll`: the bar collapses before the content moves, and opens again only once the content is back at its top, so the large title does not come back in the middle of a list. A finger that leaves the bar between its two heights is followed by the bar going on to the nearer, and a mouse wheel by the bar going on the way the wheel was last turned.
Durum verilen bar `TopBarStyle.expandedHeight` yüksekliğindedir ve başlığını gezinme ikonu ile eylemlerin altındaki bir bantta büyük yazar. Altındaki içerik yukarı kaydıkça bant kapanır, başlık satıra geçer ve bar `TopBarStyle.height` yüksekliğine iner. İçerik kaydırmasını bar'a `topBarScroll` ile verir: bar içerik yerinden oynamadan önce çöker ve ancak içerik başına dönünce yeniden açılır, böylece büyük başlık bir listenin ortasında geri gelmez. Parmak bar'ı iki yüksekliğinin arasında bırakırsa bar yakın olana gider. Fare tekerleğinden sonra ise tekerleğin son çevrildiği yöne gider.

> The state is the app's, as a scroll state is: keep it with `rememberPantrixTopBarState`, which survives a configuration change, and read `collapsedFraction` for anything else that follows the bar.
Durum uygulamanındır, bir kaydırma durumu gibi: `rememberPantrixTopBarState` ile tutulur ve yapılandırma değişikliğinde kaybolmaz. Bar'ı izleyen başka her şey için `collapsedFraction` okunur.

> how far the bar is collapsed to begin with: 0, all open, unless it is told.
Bar'ın başlangıçta ne kadar çökmüş olduğu. Verilmezse 0'dır: bar tümüyle açıktır.

> 0 while the bar is all open, 1 once it has collapsed. Set, it is kept between the two: set to 0, as a screen that has just gone back to its top does, it opens the bar.
Bar tümüyle açıkken 0, çöktüğünde 1'dir. Verilen değer bu ikisinin arasında tutulur. 0 verilirse bar açılır: başına yeni dönmüş bir ekran böyle yapar.

> Keeps how far the bar had collapsed across a configuration change.
Bar'ın ne kadar kapandığını bir yapılandırma değişikliği boyunca saklar.

> Hands the scroll of the content this is on to `state`, so that the top bar over it collapses as the content scrolls up, and opens again once the content is back at its top. It watches a mouse wheel over the content too: a wheel says nothing of when its scroll is over, and content at its top has no use for a wheel turned up.
Uygulandığı içeriğin kaydırmasını `state`'e verir: böylece içeriğin üstündeki üst bar, içerik yukarı kaydıkça çöker ve içerik başına dönünce yeniden açılır. İçeriğin üstünde çevrilen fare tekerleğini de izler: tekerlek kaydırmasının ne zaman bittiğini söylemez, başındaki içeriğin de yukarı çevrilen tekerlekle yapacağı bir şey yoktur.
