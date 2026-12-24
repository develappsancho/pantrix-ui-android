# components/chart/common/ChartDecimation.kt

> What a chart does with a line, or with the band of a range, that has more points in view than it can draw apart: given to a chart as its `decimation`, it draws the line, or both lines of the band, through some of them, straight from one to the next, and the points have no marks. A chart given none draws every point, as many as there are.
Görünen noktaları ayrı ayrı çizilemeyecek kadar çok olan bir çizgiye ya da bir aralığın bandına grafiğin ne yaptığı: grafiğe `decimation` olarak verilince çizgiyi, bandın da iki çizgisini, onların bir kısmından, birinden ötekine düz olarak geçirir ve noktaların işaretleri çizilmez. Hiçbiri verilmeyen grafik her noktayı, kaç tane olursa olsun, çizer.

> How many places of a line may be in view before it is thinned. Left out, twice as many as the plot is pixels wide.
Bir çizginin kaç yeri görünürken seyreltileceği. Verilmezse, çizim alanının piksel genişliğinin iki katı.

> Which of the points are kept.
Noktalardan hangilerinin tutulacağı.

> How a line with more points in view than its plot has room for is drawn through fewer of them.
Görünen noktaları çizim alanının yer bulduğundan çok olan bir çizginin, onların daha azından nasıl çizileceği.

> Of the points that stand in one column of the plot's pixels, the first, the highest, the lowest and the last: the line covers every pixel the whole line would, its peaks and its dips among them.
Çizim alanının bir piksel kolonunda duran noktalardan ilki, en yükseği, en düşüğü ve sonuncusu: çizgi, bütün noktalardan geçen çizginin boyayacağı her pikseli boyar, tepeleri ve çukurları da.

> As many points as the plot is pixels wide, each the one of its share of the points that makes the largest triangle with the point kept before it and the share after it (Largest-Triangle-Three-Buckets, Steinarsson, 2013): the line keeps its shape with a point to a pixel, though a peak between two kept points is cut off.
Çizim alanı kaç piksel genişse o kadar nokta; her biri, payına düşen noktalardan, kendinden önce tutulan noktayla ve sonraki payla en büyük üçgeni kuran (Largest-Triangle-Three-Buckets, Steinarsson, 2013): çizgi piksel başına bir noktayla şeklini korur, ama tutulan iki nokta arasındaki bir tepe kesilir.
