# components/chart/common/ChartPattern.kt

> A texture a chart's fill is drawn with besides its colour: what tells two series apart for a reader who cannot tell their colours apart, on a screen, in the legend, in the tooltip and in a file the chart is exported as.
Bir grafiğin dolgusunun renginin yanında çizildiği bir desen: renklerini ayırt edemeyen bir okuyucu için iki seriyi birbirinden ayıran şey; ekranda, lejantta, tooltip'te ve grafiğin dışa aktarıldığı dosyada.

> The texture is cut into the fill in the colour of what the chart stands on, as grooves are: a bar stays its colour, with lines or dots across it.
Desen, dolgunun içine grafiğin üstünde durduğu şeyin renginde oyuk gibi oyulur: bir çubuk kendi renginde kalır, üstünde çizgiler ya da noktalar olur.

> Where a chart's style turns patterns on (`ChartStyle.patterns`), each series, slice or tile that names none takes one in turn: the first none, and the next ones in the order these are declared, from `Diagonal`. One that names a pattern has it, whether the chart's patterns are on or off; `None` keeps a fill plain.
Bir grafiğin stili desenleri açtığında (`ChartStyle.patterns`), desen söylemeyen her seri, dilim ya da karo sırayla birini alır: ilki hiçbirini, sonrakiler `Diagonal`'dan başlayarak burada sayıldıkları sırayla. Desen söyleyen, grafiğin desenleri açık da olsa kapalı da olsa onu alır; `None` dolguyu düz bırakır.

> No texture: the fill is its colour alone.
Desen yok: dolgu yalnızca renginden ibarettir.

> Lines that rise from the left, a slash's way.
Soldan yükselen çizgiler, eğik çizgi yönünde.

> Dots in rows, every other row set half a step along.
Sıra sıra noktalar, her ikinci sıra yarım adım kaydırılmış.

> Lines across.
Yatay çizgiler.

> Lines that rise from the left and lines that fall, crossing.
Soldan yükselen ve alçalan çizgiler, kesişerek.

> Lines that fall from the left, a backslash's way.
Soldan alçalan çizgiler, ters eğik çizgi yönünde.

> Lines up and down.
Dikey çizgiler.

> Lines across and lines up and down.
Yatay ve dikey çizgiler.

> Rows of zigzags.
Sıra sıra zikzaklar.
