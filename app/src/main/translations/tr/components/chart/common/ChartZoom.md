# components/chart/common/ChartZoom.kt

> What lets a reader look closer at a part of a chart: given to a chart as its `zoom`, it lets them bring a part of the chart's places into view, as wide as the chart, and move along the rest.
Okuyucunun bir grafiğin bir kısmına yakından bakmasını sağlayan şey: grafiğe `zoom` olarak verilir ve okuyucu grafiğin yerlerinin bir kısmını, grafik genişliğinde, görünüme getirir ve geri kalanı boyunca kaydırır.

> The part in view is kept in the chart's `ChartState`, as its `window`: a screen reads it there, and sets it with `zoomTo` and `resetZoom`. Two charts given one state show the same part of their places, so that the one is looked at closer as the other is. A Gantt chart given a zoom looks closer at its time the same way, and a scatter chart at its two values, the part up its side kept as the state's `valueWindow`; neither has a navigator.
Görünen kısım grafiğin `ChartState`'inde, `window` olarak tutulur: ekran onu oradan okur ve `zoomTo` ile `resetZoom` ile söyler. Aynı durumu alan iki grafik yerlerinin aynı kısmını gösterir; böylece birine yakından bakılınca ötekine de bakılır. `zoom` verilen bir Gantt grafiği zamanına aynı yolla yakından bakar, bir scatter grafik de iki değerine; dikeydeki kısım durumun `valueWindow`'unda tutulur. İkisinin de gezgin şeridi yoktur.

> With a mouse: a wheel turned while Ctrl is held looks closer about the place under the pointer, and a wheel turned along the places moves along them: sideways, or up and down a chart whose places go down its side; so does a drag, while a part of them is in view. Any other turn is left to the page, and so is one that moves the part in view no further, at an end of the places.
Fareyle: Ctrl basılıyken çevrilen tekerlek imlecin altındaki yere yakınlaşır, yerler boyunca çevrilen tekerlek yerler boyunca kaydırır: yana, ya da yerleri yanından aşağı dizilen grafikte yukarı ve aşağı; yerlerin bir kısmı görünürken sürüklemek de öyle. Başka her çevirme sayfaya bırakılır; görünen kısmı daha öteye götürmeyen, yerlerin bir ucundaki çevirme de.

> With fingers: two moved apart look closer about the point between them, and two moved along the chart take the places with them. One finger points at a place, as in any chart.
Parmakla: birbirinden uzaklaşan iki parmak aralarındaki noktaya yakınlaşır, grafik boyunca birlikte kayan iki parmak yerleri de götürür. Tek parmak her grafikteki gibi bir yeri gösterir.

> With the keyboard, on the chart: plus looks closer and minus further off, about the place that is pointed at, nought shows all the places again, and the arrows bring the place they go to into view.
Klavyeyle, grafiğin üstünde: artı yakınlaştırır, eksi uzaklaştırır, ikisi de gösterilen yerin çevresinde; sıfır bütün yerleri yeniden gösterir, oklar gittikleri yeri görünüme getirir.

> With the `buttons`, for whoever has none of those, or would rather not drag: back and on along the places, further off, closer, and all the places again.
Düğmelerle (`buttons`), bunların hiçbiri olmayan ya da sürüklemek istemeyen için: yerler boyunca geri ve ileri, uzaklaştır, yakınlaştır ve bütün yerler.

> With the `navigator`, a strip under the chart, or beside one whose places go down its side, that all the places lie on: the part in view is marked on it, dragged along it, and made wider and narrower by its two ends.
Gezgin şeridiyle (`navigator`), grafiğin altında, yerleri yanından aşağı dizilen grafikte ise yanında, bütün yerlerin üstünde durduğu bir şerit: görünen kısım onun üstünde işaretlidir, şerit boyunca sürüklenir ve iki ucundan genişletilip daraltılır.

> The axes of values stay as all the values have them, so that they hold still while the reader moves along the places; where the chart is to `fitValues`, they are made again for the values in view as it is looked at closer, and a stretch that changes little fills the plot. The navigator's lines stay on the axes of all the values.
Değer eksenleri bütün değerlerin gerektirdiği gibi kalır; böylece okuyucu yerler boyunca kaydırırken oynamazlar. Grafik `fitValues` ile değerlere oturacaksa, yakından bakıldıkça eksenler görünen değerlere göre yeniden kurulur ve az değişen bir bölüm çizim alanını doldurur. Gezgin şeridinin çizgileri bütün değerlerin eksenlerinde kalır.

> How many times closer than all its places the chart may be looked at, at the most: twenty shows a twentieth of them. One or more.
Grafiğe, bütün yerlerine göre en çok kaç kat yakından bakılabileceği: yirmi, yerlerin yirmide birini gösterir. Bir ya da daha çok.

> Whether the chart has its row of buttons, above its plot at the side lines end at.
Grafiğin düğme satırı olup olmadığı: çizim alanının üstünde, satırların bittiği yanda.

> Whether the chart has the strip under its plot, or beside it where its places go down its side. It is as tall, or as wide, as the chart's style says, its `navigatorHeight`.
Grafiğin, çizim alanının altındaki, yerleri yanından aşağı dizilen grafikte ise yanındaki şeridi olup olmadığı. Şerit grafiğin stilinin söylediği kadar yüksek, yandaysa o kadar geniştir: `navigatorHeight`.

> Whether the axes of values are made for the values of the places in view, and the marks, while a part of the places is in view: as an axis is made for all of them, from nought where it takes nought in and between the ends it is given where it has them.
Yerlerin bir kısmı görünürken değer eksenlerinin görünen yerlerin değerlerine ve işaretlere göre kurulup kurulmadığı: bütün yerler için kurulan bir eksen gibi, sıfırı içine alan eksende sıfırdan, uçları verilmiş eksende o uçlar arasında.
