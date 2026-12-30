# components/chart/common/ChartStyle.kt

> What a chart is painted with, for a chart that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Temanın renklerini almayan bir grafik için, onun neyle boyandığı: verilen renk kullanılır, verilmeyen temanınki kalır.

> A chart has no fill of its own: it is drawn on what it stands on. On the theme's own grounds its lines and its words are the theme's. On a fill, which gives what stands on it a colour, the theme's are not known to read: the words are written in that colour and the lines drawn in a share of it. The colours of the series are drawn as they are given wherever the chart stands, and on a fill it is the caller who knows which read there.
Bir grafiğin kendi dolgusu yoktur: üstünde durduğu şeyin üstüne çizilir. Temanın kendi zeminlerinde çizgileri ve yazıları temanındır. Üstünde durana bir renk veren bir dolguda temanınkilerin okunacağı bilinmez: yazılar o renkle yazılır, çizgiler onun bir payıyla çizilir. Serilerin renkleri, grafik nerede dursa da verildikleri gibi çizilir; bir dolguda hangilerinin okunduğunu bilen çağırandır.

> The colours the series are drawn in, in the order they are handed out, for the series that name none of their own. Empty, they are the theme's chart colours.
Serilerin çizildiği renkler, dağıtıldıkları sırayla, kendi rengini söylemeyen seriler için. Boşsa temanın grafik renkleridir.

> The lines drawn across the chart at the marks of an axis. The theme's `divider`.
Bir eksenin işaretlerinde grafik boyunca çizilen çizgiler. Temanın `divider`'ı.

> The line along an axis. The theme's `border`.
Bir eksen boyunca çizilen çizgi. Temanın `border`'ı.

> What is written beside the axes: the values, the places and the axes' titles, and the names in the legend. The theme's `textSecondary`.
Eksenlerin yanına yazılanlar: değerler, yerler ve eksenlerin başlıkları, bir de lejanttaki adlar. Temanın `textSecondary`'si.

> The line that marks the place pointed at. The theme's `borderHover`: stronger than the grid it crosses, and quieter than the series it stands behind.
Gösterilen yeri işaretleyen çizgi. Temanın `borderHover`'ı: içinden geçtiği kılavuz çizgilerinden güçlü, arkasında durduğu serilerden sessiz.

> The tooltip's fill. The theme's `surface`.
Tooltip'in dolgusu. Temanın `surface`'i.

> The tooltip's edge. The theme's `border`.
Tooltip'in kenarı. Temanın `border`'ı.

> The tooltip's heading and its values. The theme's `textPrimary`.
Tooltip'in başlığı ve değerleri. Temanın `textPrimary`'si.

> The names of the series in the tooltip. The theme's `textSecondary`.
Tooltip'teki seri adları. Temanın `textSecondary`'si.

> What a value that goes up is drawn in: a step of a waterfall that adds. The theme's `success`.
Yukarı giden bir değerin çizildiği renk: bir şelalenin ekleyen adımı. Temanın `success`'i.

> What a value that goes down is drawn in: a step of a waterfall that takes away. The theme's `danger`.
Aşağı giden bir değerin çizildiği renk: bir şelalenin götüren adımı. Temanın `danger`'ı.

> A chart's geometry: how tall it is where nothing says, how thick its lines and how large its marks are, and the room between its parts; and whether its fills have textures besides their colours.
Bir grafiğin geometrisi: hiçbir şey söylemediğinde ne kadar yüksek olduğu, çizgilerinin ne kadar kalın, işaretlerinin ne kadar büyük olduğu ve parçalarının arasındaki boşluk; ve dolgularının renklerinin yanında desen alıp almadığı.

> A chart is as tall as leaves room on a phone's screen for what is around it, and its values' lines stand a finger apart.
Bir grafik telefon ekranında çevresindekilere yer bırakacak kadar yüksektir ve değerlerinin çizgileri bir parmak arayla durur.

> The rooms between the parts follow the density, the gaps between bars and between slices among them. The height, the widths of the lines, the sizes of the marks and of the bubbles, a bar's width and corners, how far a pointed slice stands out, how thick a gauge's arc is, how tall a meter's bar, a tracker's blocks and a navigator's strip are, and the tooltip's corners and shadow do not: a chart's lines are as thick in a dense layout as in a roomy one.
Parçaların arasındaki boşluklar yoğunlukla ölçeklenir, çubukların ve dilimlerin arasındakiler de. Yükseklik, çizgilerin kalınlıkları, işaretlerin ve balonların boyutları, bir çubuğun genişliği ile köşeleri, gösterilen dilimin ne kadar dışarı taştığı, bir göstergenin yayının kalınlığı, bir ölçüm grubunun çubuğunun, bir durum izleyicinin bloklarının ve bir gezgin şeridinin yüksekliği ve tooltip'in köşeleriyle gölgesi ölçeklenmez: bir grafiğin çizgileri sık bir düzende de ferah bir düzende de aynı kalınlıktadır.

> How tall a chart's plot is, with its axes, where the chart's modifier gives it no height. A legend above or under the plot adds its own.
Grafiğin modifier'ı ona bir yükseklik vermediğinde çizim alanının, eksenleriyle birlikte, ne kadar yüksek olduğu. Çizim alanının üstündeki ya da altındaki bir lejant kendi yüksekliğini ekler.

> The width of a series' line.
Bir serinin çizgisinin kalınlığı.

> The width and height of the mark on a point.
Bir noktadaki işaretin genişliği ve yüksekliği.

> The same of the mark on the point that is pointed at.
Aynısı, gösterilen noktadaki işaret için.

> The width of the grid's lines, of the lines along the axes and of the line that marks the place pointed at. Zero draws none.
Kılavuz çizgilerinin, eksenler boyunca çizilen çizgilerin ve gösterilen yeri işaretleyen çizginin kalınlığı. Sıfır hiçbirini çizmez.

> Between the plot and what is written beside it and under it, and between that and an axis' title.
Çizim alanıyla yanına ve altına yazılanın arası, ve onunla bir eksenin başlığının arası.

> The least room between two values marked along the axis of values: what decides how many are marked where the axis does not say.
Değerlerin ekseni boyunca işaretlenen iki değerin arasındaki en az boşluk: eksen söylemediğinde kaç tanesinin işaretleneceğine karar veren şey.

> Between the legend and the chart it stands beside.
Lejantla yanında durduğu grafiğin arası.

> Between one entry of the legend and the next.
Lejantın bir kaydıyla sonrakinin arası.

> How wide the sample of a series is in the legend and in the tooltip: a short run of its line, or a patch of its fill.
Bir serinin lejanttaki ve tooltip'teki örneğinin ne kadar geniş olduğu: çizgisinin kısa bir parçası ya da dolgusunun bir yaması.

> Between that sample and the name after it.
O örnekle ardındaki adın arası.

> The tooltip's corners: a step of the brand's shape scale, or a fixed shape.
Tooltip'in köşeleri: markanın şekil ölçeğinin bir basamağı ya da sabit bir şekil.

> Between the tooltip's sides and what it holds.
Tooltip'in yanlarıyla içindekinin arası.

> Between its top and bottom and what it holds, and between its heading and rows.
Üstü ve altıyla içindekinin arası, ve başlığıyla satırlarının arası.

> Between the place pointed at and the tooltip beside it.
Gösterilen yerle yanındaki tooltip'in arası.

> The tooltip's shadow.
Tooltip'in gölgesi.

> Between two bars that stand side by side at a place. Bars too thin for it stand closer.
Bir yerde yan yana duran iki çubuğun arası. Bunun için fazla ince olan çubuklar daha yakın durur.

> The widest a bar is, however much room its place has: a chart of three places is not three slabs.
Bir çubuğun en fazla ne kadar geniş olduğu, yerinin ne kadar yeri olursa olsun: üç yerli bir grafik üç kalas değildir.

> How round the corners of a bar's end are, the end away from nought. A funnel's, a Sankey's, a Gantt's, a heatmap's and a treemap's tiles, a meter group's parts and a status tracker's blocks take it too.
Bir çubuğun ucunun, sıfırdan uzak ucunun, köşelerinin ne kadar yuvarlak olduğu. Huninin, Sankey'in, Gantt'ın, heatmap'in ve treemap'in karoları, ölçüm grubunun parçaları ve durum izleyicinin blokları da onu alır.

> Between two slices of a pie that lie side by side, the same from the pie's middle to its rim. It parts a polar chart's, a gauge's and a meter group's parts and the tiles of a heatmap and a treemap too.
Bir pastanın yan yana duran iki dilimi arasında; pastanın ortasından kenarına kadar aynı genişlikte. Polar grafiğin, göstergenin ve ölçüm grubunun parçalarını, heatmap'in ve treemap'in karolarını da ayırır.

> How far the slice of a pie that is pointed at stands out past the pie's rim. The pie keeps this much room about itself, so that the slice has where to stand.
Bir pastanın gösterilen diliminin, pastanın kenarından ne kadar dışarı taştığı. Pasta çevresinde bu kadar yer bırakır: dilimin duracağı yer olsun.

> How thick the arc of a gauge is. An arc is no thicker than half its radius.
Bir göstergenin yayının kalınlığı. Bir yay, yarıçapının yarısından kalın olmaz.

> How tall the bar of a meter group is.
Bir ölçüm grubunun çubuğunun yüksekliği.

> How tall the blocks of a status tracker are.
Bir durum izleyicinin bloklarının yüksekliği.

> How far across the smallest bubble of a scatter chart is: a point whose size is nothing, or too little to be seen as an area, is still a point.
Bir saçılım grafiğinin en küçük balonunun genişliği: büyüklüğü hiç olmayan ya da bir alan olarak görülemeyecek kadar az olan nokta da bir noktadır.

> How far across its largest bubble is: the one whose size is the most of the chart's.
En büyük balonunun genişliği: büyüklüğü grafiğin en büyüğü olanın.

> How tall the strip under a chart's plot is, on which the part of the chart that is in view is marked and moved, in a chart whose zoom has one: how wide, beside a plot whose places go down its side.
Zoom'unda gezgin şeridi olan bir grafikte, çizim alanının altındaki şeridin yüksekliği: grafiğin görünen kısmı onun üstünde işaretlenir ve kaydırılır. Yerleri yanından aşağı dizilen grafikte şerit çizim alanının yanında durur ve bu onun genişliğidir.

> How much of a place's band its bars take, more than nought and one at the most: the rest is the room between one place's bars and the next's. Bars are no wider than `barMaxWidth` all the same.
Bir yerin çubuklarının bandından aldığı pay, sıfırdan çok ve en fazla bir: kalanı bir yerin çubuklarıyla sonrakininkiler arasındaki boşluktur. Çubuklar yine de `barMaxWidth`'ten geniş olmaz.

> The width of a mark's line: a target, a limit, a day. Zero draws none, and the mark's words are written all the same.
Bir işaretin çizgisinin kalınlığı: bir hedefin, bir sınırın, bir günün. Sıfır çizgi çizmez; işaretin yazısı yine yazılır.

> How much of its colour a mark's band is drawn in, from nought to one: a band lies behind the series, and is a tint.
Bir işaretin bandının renginin ne kadarıyla çizildiği, sıfırdan bire: bant serilerin arkasında durur ve bir tondur.

> Whether the fills of a chart's series, slices and tiles are drawn with textures besides their colours, and its lines broken in turn (`ChartPattern`): what tells them apart for a reader who cannot tell the colours apart. Left out, as the system is set: on where Android's colour correction is turned on, and off otherwise.
Bir grafiğin serilerinin, dilimlerinin ve karolarının dolgularının renklerinin yanında desenlerle, çizgilerinin de sırayla kesik çizilip çizilmediği (`ChartPattern`): renkleri ayırt edemeyen bir okuyucu için onları ayıran şey. Verilmezse sistemin ayarına uyulur: Android'in renk düzeltmesi açıksa açık, değilse kapalı.

> How wide a node of a sankey is.
Bir sankey düğümünün ne kadar geniş olduğu.

> Between two nodes of a column of a sankey.
Bir sankey kolonunun iki düğümü arası.

> The dash the grid's lines are drawn in: none unless given, which draws them whole. A design whose grid is a dotted guide behind the data gives one.
Izgaranın çizgilerinin çizildiği kesik: verilmedikçe yok, bu da onları bütün çizer. Izgarası verinin arkasında noktalı bir kılavuz olan bir tasarım bir tane verir.

> How much of a series' colour a gradient fill has at its line, from nought to one, where it is strongest: Pantrix's own share unless given.
Bir serinin renginden, geçişli bir dolgunun en güçlü olduğu çizgisinin yanında ne kadar aldığı, sıfırdan bire: verilmedikçe Pantrix'in kendi payı.

> Between two parts of a stack of bars, which lets the ground part two fills for a reader who cannot tell their colours apart: nought in the preset, where the parts touch. It is taken from the part further from nought, a thin one gives less of itself, and the stack ends where it would.
Üst üste duran çubukların iki parçasının arası: zemin iki dolguyu, renklerini ayırt edemeyen bir okur için de ayırır. Hazır stilde sıfırdır, parçalar birbirine değer. Boşluk sıfırdan uzaktaki parçadan alınır, ince bir parça kendinden daha azını verir ve yığın biteceği yerde biter.
