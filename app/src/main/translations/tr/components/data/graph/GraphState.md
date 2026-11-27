# components/data/graph/GraphState.kt

> What a `PantrixGraph` holds from one composition to the next, for a screen that reads it or moves it: how close the graph is looked at, where it is moved to, and the way to look closer, further off, at all of it or at one card.
Bir `PantrixGraph`'ın bir kompozisyondan ötekine tuttukları, onu okuyan ya da kaydıran bir ekran için: grafiğe ne kadar yakından bakıldığı, nereye kaydırıldığı; yakınlaştırmanın, uzaklaştırmanın, hepsine ya da bir karta bakmanın yolu.

> One state is one graph's: two graphs given the same one would move each other.
Bir durum bir grafiğindir: aynı durumu alan iki grafik birbirini kaydırır.

> how close the graph is looked at when it is first shown: one is its own size.
grafik ilk gösterildiğinde ona ne kadar yakından bakıldığı: bir, kendi boyutudur.

> How far off and how close the graph can be looked at: from a quarter of its size to twice it by default.
Grafiğe ne kadar uzaktan ve ne kadar yakından bakılabildiği: varsayılan olarak boyutunun dörtte birinden iki katına kadar.

> How close the graph is looked at: one is its own size, a half half of it.
Grafiğe ne kadar yakından bakıldığı: bir kendi boyutu, yarım onun yarısıdır.

> Whether the graph can be looked at closer than it is.
Grafiğe şimdikinden daha yakından bakılıp bakılamayacağı.

> Whether it can be looked at from further off than it is.
Ona şimdikinden daha uzaktan bakılıp bakılamayacağı.

> Looks a step closer, about the middle of the view, as far as `zoomRange` allows.
Görünümün ortası çevresinde, `zoomRange`'in izin verdiği kadar bir adım yakınlaştırır.

> Looks a step further off, about the middle of the view, as far as `zoomRange` allows.
Görünümün ortası çevresinde, `zoomRange`'in izin verdiği kadar bir adım uzaklaştırır.

> Looks at the graph `zoom` times its size, about the middle of the view, within `zoomRange`.
Grafiğe, görünümün ortası çevresinde, `zoomRange` içinde, boyutunun `zoom` katıyla bakar.

> Fits the shown cards to the view, with the room around them, and sets them in its middle: a graph larger than its view is looked at from as far off as that takes, within `zoomRange`, and a smaller one at its own size. Asked before the graph is laid out, it is done once it is.
Gösterilen kartları çevrelerindeki boşlukla görünüme sığdırır ve ortasına koyar: görünümünden büyük bir grafiğe, `zoomRange` içinde, bunun gerektirdiği kadar uzaktan, daha küçüğüne kendi boyutunda bakılır. Grafik yerleşmeden istenirse yerleşince yapılır.

> Brings the card of `key` into view, with the room around the cards, by the shorter way and no further than it has to go, gliding there with the theme's motion: a card in view stays where it is, and one larger than the view shows its start. Nothing happens for a node that is not shown: one under a closed node.
`key`'in kartını, kartların çevresindeki boşlukla, kısa yoldan ve gerektiğinden öteye gitmeden, temanın hareketiyle kayarak görünüme getirir: görünürdeki bir kart yerinde kalır, görünümden büyük olanın başı gösterilir. Gösterilmeyen bir düğüm için, kapalı bir düğümün altındaki gibi, bir şey olmaz.

> A card that was opened to in the same moment is shown once the graph has been laid out with it: a screen brings it into view from an effect of that change, as `LaunchedEffect(key) { state.bringIntoView(key) }`. Asked before the graph is laid out, it waits for that.
Aynı anda açılarak gösterilen bir kart, grafik onunla yerleşince gösterilir: bir ekran onu o değişikliğin bir etkisinden görünüme getirir, `LaunchedEffect(key) { state.bringIntoView(key) }` gibi. Grafik yerleşmeden istenirse bunu bekler.

> A `GraphState` that is kept over what a saved state is kept over: a turn of the screen, a visit to another screen and back.
Kaydedilen bir durumun korunduğu şeyler boyunca korunan bir `GraphState`: ekranın dönmesi, başka bir ekrana gidip dönmek.

> how far off and how close the graph can be looked at: from a quarter of its size to twice it by default.
grafiğe ne kadar uzaktan ve ne kadar yakından bakılabildiği: varsayılan olarak boyutunun dörtte birinden iki katına kadar.
