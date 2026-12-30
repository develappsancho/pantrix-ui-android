# samples/BarChartSamples.kt

> Tek bir miktar
A single amount

> En yalın hâli: satırlar, satırın yerini veren `x` ve tek bir değer. Tek serili grafiğin lejantı yoktur.
At its plainest: the rows, the `x` that gives a row's place, and a single value. A chart of one series has no legend.

> Bir aya dokun ya da imleci üstüne getir: ayın bandı gölgelenir ve tooltip o ayın satışını yazar.
Touch a month or move the pointer over it: its band is shaded and the tooltip writes that month's sales.

> "İnternet"
"Online"

> "Aylara göre internet satışı"
"Online sales by month"

> "Üst üste"
"Stacked"

> "Mağazalar"
"Stores"

> "Bayiler"
"Dealers"

> "Aylara göre üç kanalın satışı"
"Sales of three channels by month"

> "Kâr"
"Profit"

> "Aylara göre kâr ve zarar"
"Profit and loss by month"

> "Aylara göre internet ve mağaza satışı"
"Online and store sales by month"

> "Bir çubuğa bas"
"Press a bar"

> "Sipariş"
"Orders"

> "$it. gün"
"Day $it"

> "Son otuz günün günlük sipariş sayısı"
"Daily orders of the last thirty days"

> "Satış (adet)"
"Sold (units)"

> "En çok satan sekiz ürünün bu ayki satışı"
"This month's sales of the eight best-selling products"

> "Hedef"
"Target"

> "En çok satan sekiz ürünün bu ayki satışı, yatay çubuklarla"
"This month's sales of the eight best-selling products, as horizontal bars"

> "Aylara göre üç kanalın satışı, yatay ve yığılı çubuklarla"
"Sales of three channels by month, as horizontal stacked bars"

> "Mağaza"
"Stores"

> "Kırk ilin mağaza sayısı, büyükten küçüğe"
"The number of stores in forty provinces, from the most to the fewest"

> "Aylara göre internet ve mağaza satışı, değerleriyle"
"Online and store sales by month, with their values"

> "Aylara göre üç kanalın satıştaki payı"
"Each channel's share of sales by month"

> "İnternetin payı"
"Online share"

> "Aylara göre internet satışı ve satışın içindeki payı"
"Online sales by month, and their share of all sales"

> "Oca"
"Jan"

> "Şub"
"Feb"

> "Mar"
"Mar"

> "Nis"
"Apr"

> "May"
"May"

> "Haz"
"Jun"

> "Kablosuz kulaklık"
"Wireless headphones"

> "Akıllı saat"
"Smart watch"

> "Taşınabilir şarj aleti"
"Portable charger"

> "Bluetooth hoparlör"
"Bluetooth speaker"

> "Oyun faresi"
"Gaming mouse"

> "Mekanik klavye"
"Mechanical keyboard"

> "Yüksek çözünürlüklü web kamerası"
"High-resolution webcam"

> "USB-C çoklayıcı"
"USB-C hub"

> "İstanbul Ankara İzmir Bursa Antalya Konya Adana Gaziantep Şanlıurfa Kocaeli "
"İstanbul Ankara İzmir Bursa Antalya Konya Adana Gaziantep Şanlıurfa Kocaeli "

> "Mersin Diyarbakır Hatay Manisa Kayseri Samsun Balıkesir Kahramanmaraş Van Aydın "
"Mersin Diyarbakır Hatay Manisa Kayseri Samsun Balıkesir Kahramanmaraş Van Aydın "

> "Tekirdağ Sakarya Denizli Muğla Eskişehir Mardin Trabzon Malatya Ordu Erzurum "
"Tekirdağ Sakarya Denizli Muğla Eskişehir Mardin Trabzon Malatya Ordu Erzurum "

> "Afyonkarahisar Sivas Tokat Zonguldak Adıyaman Elazığ Batman Çorum Kütahya Şırnak"
"Afyonkarahisar Sivas Tokat Zonguldak Adıyaman Elazığ Batman Çorum Kütahya Şırnak"

> "Kendi"
"Auto"

> "Dışı"
"Out"

> "Ucu"
"End"

> "Ortası"
"Middle"

> "Dibi"
"Base"

> Yan yana ya da yığılı
Side by side or stacked

> Üç satış kanalı, her ay yan yana: her ayda hangisinin önde olduğu okunur. Anahtarı çevir: çubuklar üst üste biner (`stacking`) ve her ayın toplamı da okunur; kanalların payı renklerden görülür. Parçaların arasında 2dp boşluk var (`ChartStyle.stackGap`): verilmezse birbirine değerler.
Three sales channels, side by side each month: which of them leads in each month is read. Turn the switch: the bars go on one another (`stacking`) and each month's total is read too; the channels' shares are seen from the colours. There are 2dp between the parts (`ChartStyle.stackGap`): not given, they touch.

> Lejanttaki bir ada bas: kanal çıkar, kalan çubuklar genişler ya da yığın alçalır.
Press a name in the legend: the channel goes, and the bars that stay widen or the stack gets shorter.

> Sıfırın altına inen değerler
Values that go below zero

> Sıfırın iki yanında değerler: bir ayın kârı ya da zararı. Kâr sıfırdan yukarı, zarar sıfırdan aşağı iner; sıfırda bir çizgi çizilir. Değerler kısa yazılıyor (`format`).
Values on both sides of zero: a month's profit or loss. A profit goes up from zero and a loss down from it; a line is drawn at zero. The values are written short (`format`).

> Tek tek okunan çubuklar
Bars read one at a time

> Tooltip serileri ayırıyor (`shared = false`): imlecin ya da parmağın altındaki çubuk bir halkayla işaretlenir ve tooltip yalnızca onun değerini yazar. Bağlı bir klavyede yukarı ve aşağı oklar bir çubuktan ötekine geçer. Bir çubuğa bas: alttaki satır basılanı yazar.
The tooltip tells the series apart (`shared = false`): the bar under the pointer or the finger is marked by a ring and the tooltip writes its value alone. On a keyboard plugged in the arrows up and down go from one bar to the other. Press a bar: the row underneath writes what was pressed.

> Çok yer
Many places

> Otuz gün. Her günün bandı dardır ve çubuklar ona göre incelir; günlerin adları bir kuralla atlanır. Değerlerin hepsi yerinde durur: parmakla ya da imleçle her günün değeri gösterilir.
Thirty days. Each day's band is narrow and the bars are thin to match; the days' names are left out by a rule. All the values stay where they are: the value of every day is shown with a finger or a pointer.

> Uzun adlar
Long names

> Uzun adlı yerler: bir mağazanın en çok satan sekiz ürünü. Adlar yan yana sığmayınca, eğik yazıldıklarında daha çoğu sığıyorsa sekizde bir tur eğik yazılır ve uçları yerlerinin altında durur; eğik de sığmayan olursa yine her ikinci, her üçüncü yazılır. İlk ve son ad hep yazılır. Çok uzun bir ad, grafiğin yüksekliğinin üçte birinden aşağı inmeyecek kadar, kutunun kenarına gelen ad da kutuda kalacak kadar kısaltılır. Kısa adlar düz kalır.
Places with long names: a shop's eight best-selling products. Where the names do not fit side by side, and more of them fit turned, they are written turned an eighth, each ending under its place; where they do not fit turned either, every second or third is written, as before. The first and the last name are always written. A very long name is cut short so that it reaches no further down than a third of the chart's height, and a name at the box's edge so that it stays inside. Short names stay flat.

> Yatay çubuklar
Horizontal bars

> Aynı sekiz ürün, yatay çubuklarla (`orientation = ChartOrientation.Horizontal`): adlar grafiğin yanında, her biri kendi satırında, yatay yazılır; çubuklar soldan uzanır ve değerleri uçlarına yazılır (`labels`). Hedef çizgisi (`marks`) değer ekseninde durduğu için grafiği yukarıdan aşağı keser.
The same eight products, as horizontal bars (`orientation = ChartOrientation.Horizontal`): the names stand beside the chart, each on its own line, written across; the bars go from the left and their values are written at their ends (`labels`). The target line (`marks`) stands on the axis of values, so it cuts the chart from top to bottom.

> Bir ürüne dokun ya da imleci üstüne getir: satırı gölgelenir ve tooltip değerini yazar. Bağlı bir klavyede grafiğe gelince aşağı ve yukarı oklar ürünler arasında gezer.
Touch a product or move the pointer over it: its row is shaded and the tooltip writes its value. On a keyboard plugged in, on the chart, the down and up arrows go from product to product.

> Yatay ve yığılı
Horizontal and stacked

> Yatay çubuklar da yan yana ya da yığılı durur: burada üç kanalın aylık satışı, yığılı. Lejant bir kanalı çıkarır; yığının toplamı her çubuğun ucuna yazılır (`total`).
Horizontal bars stand side by side or stacked too: here three channels' monthly sales, stacked. The legend takes a channel out; each stack's total is written at the end of its bar (`total`).

> Uzun bir sıralama
A long ranking

> Kırk ilin mağaza sayısı, büyükten küçüğe: bu kadar satır grafiğin yüksekliğine sığmaz. Yakından bakılan yatay grafikte (`zoom`) ilk on il çizim alanını doldurur (`ChartState.zoomTo`); gezgin şeridi (`navigator = true`) grafiğin sağında dikey durur ve bütün illeri gösterir, görünen kısım şeritte sürüklenir ya da uçlarından büyütülür.
The number of stores in forty provinces, from the most to the fewest: this many rows do not fit in the chart's height. In a horizontal chart that is looked at closer (`zoom`) the first ten provinces fill the plot (`ChartState.zoomTo`); the navigator (`navigator = true`) stands upright at the chart's right and shows all the provinces, and the part in view is dragged along it or made larger by its ends.

> Grafiği parmakla yukarı aşağı sürükle ya da iki parmağı açıp kapat: açmak yakınlaştırır. Bağlı bir farede tekerlek kaydırır, Ctrl ile tekerlek yakınlaştırır. Düğmeler yukarı ve aşağı götürür, uzaklaştırır, yakınlaştırır ve bütün illeri yeniden gösterir. Bağlı bir klavyede aşağı ok bir sonraki ile gider; görünmeyen bir ile gelince görünen kısım kayar.
Drag the chart up and down with a finger, or move two fingers apart or together: apart looks closer. On a mouse plugged in the wheel scrolls, and the wheel with Ctrl looks closer or further off. The buttons go up and down, look further off and closer, and show all the provinces again. On a keyboard plugged in the arrow down goes to the next province; reaching one that is out of view moves the part in view.

> Değerleri çubukların üstünde
Values over the bars

> Değerler çubukların yanına yazılır (`labels`): tek başına duran çubuğun ucunun üstüne, sıfırın altına inen çubuğun altına. Anahtarı çevir: yığılı çubuklarda değer çubuğun içine, çubuğun renginde daha iyi okunan siyahla ya da beyazla yazılır, yığının toplamı da ucunun üstüne (`total`). Çizgi, hiçbir ayın ulaşmadığı bir hedefi gösteriyor (`marks`); bir etiketin içinden geçtiği yerde etiket bir zeminin üstüne yazılır ve çizgi orada örtülür. Hedefin yazısı çizginin başında (`labelPosition`): sonunda, en yüksek ayların etiketlerinin yerini alırdı.
Values are written beside the bars (`labels`): over the end of a bar that stands by itself, under a bar that goes below zero. Turn the switch: in stacked bars a value is written inside its bar, in the black or white that reads better on the bar's colour, and the stack's total over its end (`total`). The line marks a target no month reaches (`marks`); where it runs through a label, the label is written on a plate that covers the line there. The target's words stand at the line's start (`labelPosition`): at its end they would take the place of the highest months' labels.

> Düğmelerden biriyle etiketin yerini seç (`position`): "Kendi" yeri olan yerdir; ötekiler çubuğun dışı, ucu, ortası ve dibidir. Yığılı çubuğun dışı bir sonraki çubuktur: orada etiket kendi çubuğunun ucuna yazılır.
Pick where the labels go with the buttons (`position`): "Auto" is wherever there is room; the others are past the bar's end, inside its end, its middle and its base. Past the end of a stacked bar is the next bar: there the label is written inside the end of its own bar.

> Bir etiket yeri olan yerde yazılır: başka bir etiketin üstüne gelecek, grafikten taşacak ya da çubuğuna sığmayacak etiket atlanır; değer tooltip'te ve ekran okuyucuda durur. `ChartDataLabels(format = …)` değerin nasıl yazılacağını söyler; verilmezse eksenin yazımı geçerlidir.
A label is written where it has room: one that would stand on another label, reach out of the chart or not fit its bar is left out; the value is still in the tooltip and with the screen reader. `ChartDataLabels(format = …)` says how a value is written; left out, the axis' way of writing is used.

> Paylar olarak yığılı
Stacked as shares

> Üç kanalın her aydaki payı: her ayın çubuğu yüzde yüzdür ve kanallar ondan paylarını alır (`stacking = ChartStacking.Percent`). Satışın kendisi değil, nasıl paylaşıldığı okunur: hangi ayda internetin payı arttı. Eksen yüzde yazar, etiketler payı; tooltip her kanalın satışını payıyla birlikte, ardından da ayın toplamını yazar.
Each channel's share of every month: each month's bar is a hundred percent and the channels take their shares of it (`stacking = ChartStacking.Percent`). What reads is not the sales themselves but how they are shared: in which month the online share grew. The axis writes percentages and the labels the shares; the tooltip writes each channel's sales with its share, and then the month's total.

> İkinci eksen
Second axis

> İki türlü bir değer: satış bin lira, internetin payı yüzde. Pay ikinci eksenle okunur (`ChartValue(axis = ChartYAxis.Second)`); o eksen grafiğin öbür yanında, kendi yazımıyla durur (`secondYAxis`). İki eksen de sıfırdan başlar ve sıfırları aynı çizgidedir.
Two kinds of value: sales in thousands of lira, the online share in percent. The share is read by the second axis (`ChartValue(axis = ChartYAxis.Second)`), which stands at the chart's other side and writes its values its own way (`secondYAxis`). Both axes start at zero, and their zeros are on one line.

> Kendi ölçülerin
Your own sizes

> Bir grafiğin kendi ölçüleri: çubukların ucu köşeli (`barRadius`), en fazla yirmi dört dp genişliğinde (`barMaxWidth`), yan yana duranların arası açık (`barGap`) ve bir ayın bandının onda dokuzunu alıyorlar (`barBandShare`). Verilmeyen alan temanınki kalır.
A chart's own sizes: the bars have square ends (`barRadius`), are no wider than twenty-four dp (`barMaxWidth`), stand further apart side by side (`barGap`) and take nine tenths of a month's band (`barBandShare`). A field that is not given stays the theme's.

> Bir kez verilen satırlardan bir çubuk grafiği: satırların adını verdiği her yerde, satırlardan okunan her değer için bir çubuk. Yer yer karşılaştırılan miktarlar içindir: ayların satışı, kanalların payı.
A bar chart of rows that are given once: at each place the rows name, a bar for each value read from the rows. It is for amounts compared place by place: the sales of the months, the shares of the channels.

> Serilerinin hepsi çubuk olan ve hepsi aynı satırlardan okunan bir `PantrixChart`'ın kısa yazılışıdır. Eksenler, lejant, tooltip, durum, klavye ve ekran okuyucu "Chart" sayfasında anlatıldığı gibidir.
It is the short way of writing a `PantrixChart` whose series are all bars and all read from the same rows. The axes, the legend, the tooltip, the state, the keyboard and the screen reader are as told on the "Chart" page.

> **Yan yana ya da yığılı.** Bir yerin çubukları yan yana durur; `stacking` ile üst üste biner, `values`'ın sırasıyla. Yan yana, her yerde karşılaştırılan birkaç değere uyar; yığılı, bir bütünün parçalarına: bütün de okunur. Yığının tooltip'i değerlerin ardından toplamı yazar. `ChartStyle.stackGap` parçaların arasına boşluk koyar: renkleri ayırt edemeyen bir göz de onları ayırır.
**Side by side or stacked.** The bars of a place stand side by side; with a `stacking` they stand on one another, in the order of `values`. Side by side suits a few values compared at each place; stacked, the parts of a whole: the whole is read as well. A stack's tooltip writes the total after the values. `ChartStyle.stackGap` puts a gap between the parts: an eye that does not tell the colours apart parts them too.

> **Paylar.** `stacking = ChartStacking.Percent` her yığını yüzde yüz sayar: bütün değil, parçaların payı okunur. Eksen yüzde yazar, tooltip her değerin yanına payını ekler, etiket payı yazar.
**Shares.** `stacking = ChartStacking.Percent` counts every stack as a hundred percent: the parts' shares read, not the whole. The axis writes percentages, the tooltip adds each value's share beside it, and a label writes the share.

> **Sıfır.** Çubuk grafiğinin değer ekseni sıfırdan başlar: bir çubuğun boyu miktar olarak okunur. Sıfırın altındaki değer sıfırdan aşağı iner; yığında, aşağı inen ötekilerin altına.
**Zero.** A bar chart's value axis starts at zero: a bar's length is read as an amount. A value below zero goes down from zero; in a stack, under the others that go down.

> **Bant.** Her yerin, grafiğin genişliğinden bir bandı vardır ve çubukları o bandın ortasında durur. Bir çubuk, ne kadar yeri olursa olsun belli bir genişliği aşmaz (`ChartStyle.barMaxWidth`); dar yerde çubuklar incelir.
**Band.** Each place has a band of the chart's width, and its bars stand in the middle of that band. A bar is no wider than a set width however much room it has (`ChartStyle.barMaxWidth`); where there is little room the bars get thinner.

> **Yatay.** `orientation = ChartOrientation.Horizontal` yerleri grafiğin yanından aşağı dizer, çubuklar soldan (sağdan sola okunan dilde sağdan) uzanır: bir sıralama ya da uzun adlı yerler için. Her ad kendi satırında, yatay yazılır; kutunun üçte birinden geniş ad kısaltılır. Değerler grafiğin altına, ikinci eksen üstüne yazılır. Oklardan aşağı ve yukarı yerler arasında, sağa ve sola değerler arasında gezer. Yakından bakılan yatay grafik (`zoom`) yerlerinde yukarı ve aşağı gider; gezgin şeridi grafiğin yanında, çizgilerin bittiği tarafta dikey durur.
**Horizontal.** `orientation = ChartOrientation.Horizontal` sets the places down the side of the chart, and the bars go from the left (from the right in a language read from the right): for a ranking, or for places with long names. Each name is written across, on its own line; a name wider than a third of the box is cut short. The values are written under the chart, a second axis over it. The arrows down and up go from place to place, right and left from value to value. A horizontal chart that is looked at closer (`zoom`) goes up and down its places; its navigator stands upright beside the chart, at the side lines end at.

> **Gösterilen yer.** İmlecin ya da parmağın altındaki yerin bandı gölgelenir ve tooltip o yerin değerlerini gösterir. Tooltip serileri ayırıyorsa (`shared = false`) imlecin üstündeki çubuğun çevresine bir halka çizilir.
**The place pointed at.** The band of the place under the pointer or the finger is shaded, and the tooltip shows the values of that place. Where the tooltip tells the series apart (`shared = false`) a ring is drawn around the bar under the pointer.

> **Çizgiyle birlikte.** Çubukların üstünde bir çizgi isteyen grafik bir `PantrixChart`'tır: her çubuk dizisi için bir `BarSeries`, çizgi için bir `LineSeries` alır. Örneği "Chart" sayfasındadır.
**With a line.** A chart that wants a line over its bars is a `PantrixChart`: it takes a `BarSeries` for each run of bars and a `LineSeries` for the line. Its example is on the "Chart" page.

> **Değer etiketleri.** `labels` değerleri çubukların ucuna, yığılı çubuklarda içine yazar; `position` başka bir yer söyler, `total` yığının toplamını ucunun ötesine yazar. Yeri olmayan etiket atlanır.
**Value labels.** `labels` writes the values at the ends of the bars, and inside stacked bars; `position` names another place, and `total` writes a stack's total past its end. A label with no room is left out.

> **İşaretler.** `marks` bir hedef çizgisini ya da bir aralığın bandını çizer; "Chart" sayfasında anlatıldığı gibidir.
**Marks.** `marks` draws a target line or the band of a range, as told on the "Chart" page.

> **Otomasyon.** Grafik, olduğu `PantrixChart` gibi etiketlenir: `Chart_<tagKey>`.
**Automation.** The chart is tagged as the `PantrixChart` it is: `Chart_<tagKey>`.
