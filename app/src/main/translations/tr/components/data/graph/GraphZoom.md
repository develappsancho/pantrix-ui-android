# components/data/graph/GraphZoom.kt

> The buttons that look at a `PantrixGraph` from further off, closer, and at all of it, with how close it is looked at between them, for a screen's own toolbar: the graph's `state` is the one they share. A graph draws the same row in a corner of its own unless its call turns that off.
Bir `PantrixGraph`'a daha uzaktan, daha yakından ve hepsine bakan düğmeler, aralarında ona ne kadar yakından bakıldığıyla, bir ekranın kendi araç çubuğu için: paylaştıkları, grafiğin `state`'idir. Bir grafik, çağrısı bunu kapatmadıkça aynı satırı kendi köşesine çizer.

> A button that has nothing to do, as the one that looks closer has at the closest the state allows, is drawn faint and does nothing. The percentage is written as the theme's language writes one.
Yapacak bir şeyi olmayan bir düğme, durumun izin verdiği en yakında yakınlaştıran düğme gibi, soluk çizilir ve bir şey yapmaz. Yüzde, temanın dilinin yazdığı gibi yazılır.

> the state of the graph the buttons move.
düğmelerin hareket ettirdiği grafiğin durumu.

> the row's modifier.
satırın modifier'ı.

> the row's automation key: it is `GraphZoom_<tagKey>`, and its buttons stand in `TestScope(tagKey)`, `IconButton_zoom_out`, `IconButton_zoom_in` and `IconButton_fit`, reported as icon buttons are.
satırın otomasyon anahtarı: satır `GraphZoom_<tagKey>` olur, düğmeleri `TestScope(tagKey)` içinde durur: `IconButton_zoom_out`, `IconButton_zoom_in` ve `IconButton_fit`; simge düğmeleri gibi bildirilirler.
