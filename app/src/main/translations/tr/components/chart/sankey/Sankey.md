# components/chart/sankey/Sankey.kt

> What flows from where to where: nodes in columns and between them bands as wide as what flows, set out from the links alone, with a tooltip for the node pointed at and every node reachable by keys and by a screen reader.
Neyin nereden nereye aktığı: sütunlarda düğümler ve aralarında akan şey kadar geniş bantlar, yalnızca bağlantılardan dizilmiş: gösterilen düğüm için bir tooltip; her düğüme tuşlarla ve ekran okuyucuyla ulaşılır.

> flow diagram, alluvial, flows, transfers, budget flow
sankey, akış diyagramı, akışlar, aktarımlar, bütçe akışı

> A sankey chart: what flows from where to where, and how much. Nodes stand in columns, and between them lie the flows as bands, each as wide as what flows: where the visitors of a site come from and what they go on to, what a budget is made of and what it is spent on, where the energy of a plant ends up.
Bir sankey grafiği: neyin nereden nereye, ne kadar aktığı. Düğümler kolonlarda durur; aralarında, akan miktar kadar geniş bantlar olarak akışlar uzanır: bir sitenin ziyaretçilerinin nereden gelip neye devam ettiği, bir bütçenin neyden oluşup neye harcandığı, bir santralin enerjisinin nereye vardığı.

> The chart is given its `nodes` and the `links` between them, each link by the keys of its two nodes. The columns come from the links: a node nothing flows into stands in the first, every other a column past the last of the nodes that flow into it, and a node nothing flows out of in the last, as `align` has it by default. In a column the nodes are put in the order that keeps their flows from crossing where that can be helped, or the order they are given in where `order` says so. A flow that goes past a column has room of its own among the nodes there, and passes beside them, and each node stands as level with what it is tied to as its column lets it be. A node is as tall as the greater of what flows into it and what flows out of it; one that no link names has no place in the chart.
Grafik `nodes`'unu ve aralarındaki `links`'i alır; her bağlantı iki düğümünü anahtarlarıyla söyler. Kolonlar bağlantılardan çıkar: içine hiçbir şey akmayan düğüm ilk kolonda, ötekiler kendisine akan düğümlerin sonuncusundan bir kolon ileride, dışına hiçbir şey akmayan düğüm son kolonda durur; `align` varsayılan olarak böyle yerleştirir. Bir kolonda düğümler, akışlarının kesişmesini olabildiğince önleyen sıraya dizilir, `order` söylüyorsa verildikleri sırada kalır. Bir kolonu geçip ileriye giden akışın oradaki düğümlerin arasında kendi yeri vardır, onların yanından geçer; her düğüm de bağlı olduklarıyla, kolonu elverdiğince aynı hizada durur. Bir düğüm, içine akanla dışına akanın büyüğü kadar yüksektir; hiçbir bağlantının söylemediği düğümün grafikte yeri yoktur.

> Two links between the same two nodes are one flow, of what they come to together. The links have to lead one way: a link from a node to itself, links that lead back to where they started, and a link that names a node the chart does not have are refused.
Aynı iki düğüm arasındaki iki bağlantı tek bir akıştır: ikisinin toplamı. Bağlantılar tek yöne gitmelidir: bir düğümden kendisine giden bağlantı, başladıkları yere geri dönen bağlantılar ve grafikte olmayan bir düğümü söyleyen bağlantı reddedilir.

> **Pointing at a node.** A pointer over a node points at it; a finger does by a tap, and a tap on the node it points at lets go of it. With the keyboard the chart is one stop for Tab: an arrow goes to the nearest node the way it points, Home and End to the first node and the last, and Escape lets go. The node is ringed, its flows are drawn stronger and the others fainter, the tooltip is shown for it, and it is told to `state`, as a selection whose `x` is the node's key. A press, Enter or Space on it calls `onSelect`.
**Bir düğümü göstermek.** Bir düğümün üstündeki imleç onu gösterir; parmak bir dokunuşla gösterir, gösterdiği düğüme bir dokunuş daha onu bırakır. Klavyede grafik Tab için tek duraktır: bir ok gösterdiği yöndeki en yakın düğüme gider, Home ve End ilk düğüme ve sonuncusuna, Escape bırakır. Düğüm halkalanır, akışları daha belirgin, ötekiler daha soluk çizilir, tooltip onun için gösterilir ve `state`'e, `x`'i düğümün anahtarı olan bir seçim olarak bildirilir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **Pointing at a flow.** A pointer over a flow, off the nodes, points at the flow, and a finger does by a tap: the flow is drawn stronger and the others fainter, and the tooltip names its two nodes, the way it flows, with how much flows. It is told to `state` as a selection whose `series` is the key of the node it leaves and whose `x` is the key of the node it reaches, and a press on it calls `onSelect`. The keys go from node to node, and leave the flows to the nodes' tooltips.
**Bir akışı göstermek.** Düğümlerin dışında bir akışın üstündeki imleç akışı gösterir, parmak bir dokunuşla gösterir: akış daha belirgin, ötekiler daha soluk çizilir ve tooltip iki düğümünü akış yönünde, akan miktarla yazar. `state`'e, `series`'i çıktığı düğümün, `x`'i vardığı düğümün anahtarı olan bir seçim olarak söylenir; üstüne bir basış `onSelect`'i çağırır. Tuşlar düğümden düğüme gider, akışları düğümlerin tooltip'lerine bırakır.

> **To a screen reader** the chart is its `description`, then each node with what it counts for and, after it, each of its flows: where it comes from or goes to, and how much. What the keys go to is said as they go to it.
**Ekran okuyucu için** grafik `description`'ıdır, sonra her düğüm, saydığı miktarla, ardından da her akışı: nereden geldiği ya da nereye gittiği ve ne kadar olduğu. Tuşların gittiği yer, gidildikçe söylenir.

> **Its size.** The chart is as wide as it is given room, and as tall as its modifier says or, given no height, as the chart's style says. In a language read from the right the first column stands at the right.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir; modifier'ının söylediği kadar, yükseklik verilmediyse grafiğin stilinin söylediği kadar yüksektir. Sağdan okunan bir dilde ilk kolon sağda durur.

> the nodes. Their keys tell them apart, and two with one key are refused.
düğümler. Anahtarları onları ayırır; aynı anahtarı taşıyan iki düğüm reddedilir.

> what flows between the nodes: each from one node to another, by their keys.
düğümler arasında akanlar: her biri bir düğümden ötekine, anahtarlarıyla.

> the chart's modifier. A height here is the chart's.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir.

> which column each node stands in, of those it could stand in.
her düğümün, durabileceği kolonlardan hangisinde durduğu.

> the order the nodes of a column stand in: the one that keeps the flows from crossing, or as given.
bir kolonun düğümlerinin dizildiği sıra: akışların kesişmesini önleyen sıra ya da verildikleri sıra.

> whether each node's name is written beside it, where it has room.
her düğümün adının, yeri olduğunda, yanına yazılıp yazılmadığı.

> what is shown for the node that is pointed at: its name and what it counts for, and under them each flow into it and out of it, with the node at its other end. Its `format` writes the values; `shared` and `crosshair` are not read. `null` shows none.
gösterilen düğüm için gösterilen: adı ve saydığı miktar, altlarında da içine ve dışına akan her akış, öbür ucundaki düğümle. Değerleri `format`'ı yazar; `shared` ve `crosshair` okunmaz. `null` hiç göstermez.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader points at: the chart's own where none is given.
okuyucunun gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its nodes.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik düğümlerinin adlarıyla duyurulur.

> called with the node that is pressed: its key is its `series` and its `x`, its name its `name` and its `label`, and its `value` what it counts for; and with the flow that is pressed: the key of the node it leaves is its `series` and of the node it reaches its `x`, its `name` the two nodes' names, and its `value` how much flows.
basılan düğümle çağrılır: anahtarı `series`'i ve `x`'idir, adı `name`'i ve `label`'ı, `value`'su da saydığı miktardır; ve basılan akışla: çıktığı düğümün anahtarı `series`'i, vardığı düğümünkü `x`'idir, `name`'i iki düğümün adı, `value`'su da akan miktardır.

> this chart's own geometry: the fields set here, with the theme's for the rest. A node is `nodeWidth` wide, two nodes of a column are a `nodeGap` apart, and a node's corners are as round as `barRadius` says.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi temanınkiyle. Bir düğüm `nodeWidth` kadar geniştir, bir kolonun iki düğümünün arası bir `nodeGap` kadardır, bir düğümün köşeleri de `barRadius`'un söylediği kadar yuvarlaktır.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `Sankey_<tagKey>`, its nodes and flows together `Sankey_<tagKey>.Plot`, a node `Sankey_<tagKey>.Node_<number>`, counted from one, column by column and in each from the top down, and the tooltip `Sankey_<tagKey>.Tooltip`. A press on a node is reported as a `Sankey` `select` event with the node's key, and a press on a flow with the keys of its two nodes, `from>to`. Nothing of the values is reported.
grafiğin otomasyon anahtarı: grafik `Sankey_<tagKey>`, düğümleri ve akışları birlikte `Sankey_<tagKey>.Plot`, bir düğüm birden sayılarak, kolon kolon ve her kolonda yukarıdan aşağı, `Sankey_<tagKey>.Node_<number>`, tooltip `Sankey_<tagKey>.Tooltip`'tir. Bir düğüme basış, düğümün anahtarıyla, bir akışa basış iki düğümünün anahtarlarıyla (`from>to`) bir `Sankey` `select` olayı olarak bildirilir. Değerlerden hiçbir şey bildirilmez.

> One node of a `PantrixSankeyChart`: something that what the chart follows flows out of, into, or through.
Bir `PantrixSankeyChart`'ın bir düğümü: grafiğin izlediği şeyin içinden çıktığı, içine girdiği ya da içinden geçtiği şey.

> What tells the node from the others of its chart: what a link names it by, what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Düğümü grafiğinin ötekilerinden ayıran şey: bir bağlantının onu söylediği, bir seçimin söylediği ve bir olayın bildirdiği. Bir test etiketinin anahtarı gibi yazılır: küçük harfler ve rakamlarla.

> What the node is called: beside it, in the tooltip and to a screen reader.
Düğümün adı: yanında, tooltip'te ve ekran okuyucuda.

> The colour the node is drawn in, and the flows that leave it. Left out, it is the theme's chart colour for its place among the nodes.
Düğümün ve ondan çıkan akışların çizildiği renk. Verilmezse, düğümlerin arasındaki sırasına göre temanın grafik rengidir.

> The texture the node is drawn with besides its colour. Left out, none, and where the chart's patterns are on (`ChartStyle.patterns`), its turn by its place among the nodes: none for the first.
Düğümün renginin yanında çizildiği desen. Verilmezse hiçbiri; grafiğin desenleri açıksa (`ChartStyle.patterns`), düğümler arasındaki yerine göre sırasındaki desen: ilkinin hiçbiri.

> One link of a `PantrixSankeyChart`: how much flows from one node to another.
Bir `PantrixSankeyChart`'ın bir bağlantısı: bir düğümden ötekine ne kadar aktığı.

> The key of the node it leaves.
Çıktığı düğümün anahtarı.

> The key of the node it reaches: another node than the one it leaves.
Vardığı düğümün anahtarı: çıktığı düğümden başka bir düğüm.

> How much flows. One that is no number, has no end or is not over nought is no flow.
Ne kadar aktığı. Sayı olmayan, sonu olmayan ya da sıfırın üstünde olmayan bir değer akış değildir.

> Which column each node of a `PantrixSankeyChart` stands in. Every node stands a column past the nodes that flow into it; the four differ in where a node stands that could stand in more than one.
Bir `PantrixSankeyChart`'ın her düğümünün hangi kolonda durduğu. Her düğüm kendisine akan düğümlerden bir kolon ileride durur; dördü, birden çok kolonda durabilecek düğümün yerinde ayrılır.

> A column past the last of the nodes that flow into it, and a node nothing flows out of in the last column.
Kendisine akan düğümlerin sonuncusundan bir kolon ileride; dışına hiçbir şey akmayan düğüm son kolonda.

> A column past the last of the nodes that flow into it: a node nothing flows out of too.
Kendisine akan düğümlerin sonuncusundan bir kolon ileride: dışına hiçbir şey akmayan düğüm de.

> A column before the first of the nodes it flows into, and a node nothing flows into as late as it can be.
Aktığı düğümlerin ilkinden bir kolon önce; içine hiçbir şey akmayan düğüm olabildiğince geride.

> A column past the last of the nodes that flow into it, and a node nothing flows into a column before the first of those it flows into.
Kendisine akan düğümlerin sonuncusundan bir kolon ileride; içine hiçbir şey akmayan düğüm, aktığı düğümlerin ilkinden bir kolon önce.

> The order the nodes of a column of a `PantrixSankeyChart` stand in, from the top down.
Bir `PantrixSankeyChart`'ın bir kolonundaki düğümlerin yukarıdan aşağı dizildiği sıra.

> The order that keeps their flows from crossing where that can be helped.
Akışlarının kesişmesini olabildiğince önleyen sıra.

> The order the nodes are given in.
Düğümlerin verildiği sıra.

> what each node counts for, written after its name, as `format` says or short in the theme's language where it says nothing: a `format` that divides by the whole writes each node's share of it. Where the two have no room together the name is cut short and the value kept; without `names` the value stands alone. `null` writes no value beside the nodes, and the tooltip and a screen reader have it either way.
her düğümün saydığı miktar, adından sonra yazılır: `format`'ın dediği gibi, o bir şey demiyorsa temanın dilinde kısa. Bütüne bölen bir `format` her düğümün payını yazar. İkisine birden yer yoksa ad kısalır, değer durur; `names` olmadan değer tek başına yazılır. `null` düğümlerin yanına değer yazmaz; değer her durumda tooltip'te ve ekran okuyucudadır.

> The colour the flow is drawn in, fainter than a node is, and its row in a tooltip has: what sets a flow apart from the others of its node, as those who left from those who went on. Left out, it is the colour of the node the flow leaves. Of several links between the same two nodes, which are one flow, the first that has a colour gives it.
Akışın bir düğümden soluk çizildiği ve tooltip'teki satırının taşıdığı renk: bir akışı düğümünün ötekilerinden ayırır, ayrılanları devam edenlerden ayırdığı gibi. Verilmezse akış, çıktığı düğümün rengindedir. Aynı iki düğüm arasındaki birkaç bağlantı tek bir akıştır ve rengini, rengi olanların ilki verir.
