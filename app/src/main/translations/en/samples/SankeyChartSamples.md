# samples/SankeyChartSamples.kt

> Paylar ve ayrılanların akışı
Shares, and the flow of those who left

> Her düğümün payı adından sonra yazılıyor (`labels`): `format` düğümün saydığını haftanın bin ziyaretçisine bölüyor. Sığmayan bir ad kısalır, pay durur. Ayrılanlara giden akış, çıktığı düğümün değil kendi renginde, gri (`SankeyLink`'in `color`'ı); ona dokun: tooltip'teki satırı da o renkte.
Each node's share is written after its name (`labels`): `format` divides what the node counts for by the week's thousand visitors. A name with no room is cut short, and the share stays. The flow to those who left is in a colour of its own, grey (`color` of `SankeyLink`), and not in that of the node it leaves; touch it: its row in the tooltip is in that colour too.

> **Değerler ve paylar.** `labels = ChartDataLabels()` her düğümün saydığı miktarı adından sonra yazar; `format`'ı onu bir paya da çevirebilir. İkisine birden yer yoksa ad kısalır, değer durur.
**Values and shares.** `labels = ChartDataLabels()` writes what each node counts for after its name; its `format` can turn that into a share as well. Where the two have no room together the name is cut short and the value stays.

> **Akışın rengi.** Bir akış çıktığı düğümün rengindedir; `SankeyLink`'in `color`'ı onu ötekilerden ayırır, bandını da tooltip'teki satırını da.
**A flow's colour.** A flow is in the colour of the node it leaves; `color` of `SankeyLink` sets it apart from the others, its band and its row in the tooltip alike.

> Ziyaretçiler nereden gelip nereye gidiyor
Where visitors come from and where they go

> Üç kolon: ziyaretçilerin geldiği kaynaklar, sitede yaptıkları ve vardıkları son. Kolonları grafik bağlantılardan kendi çıkarır; bir kolonun düğümlerini de akışları kesişmesin diye kendi sıralar.
Three columns: the sources visitors come from, what they do on the site, and how they end up. The chart works the columns out from the links itself, and puts the nodes of a column in an order that keeps their flows from crossing.

> Bir düğüme dokun: düğümün akışları belirginleşir ve tooltip her birini öbür ucundaki düğümle birlikte yazar. Bir akışa dokununca yalnızca o akış belirginleşir ve tooltip onu iki düğümüyle yazar.
Touch a node: the node's flows grow stronger and the tooltip writes each of them with the node at its other end. Touching a flow, that flow alone grows stronger and the tooltip writes it with its two nodes.

> "Ziyaretçilerin geldiği kaynaklar, sitede yaptıkları ve vardıkları son"
"The sources visitors come from, what they do on the site, and how they end up"

> "Düğüm adları"
"Node names"

> " TL"
" TL"

> "Bir ayın gelirleri ve harcandıkları yerler"
"A month's income and where it is spent"

> "${it.name}: ${it.text} ziyaretçi"
"${it.name}: ${it.text} visitors"

> "Bir düğüme bas"
"Press a node"

> "Verildiği sırayla"
"In the given order"

> "Ziyaretçilerin geldiği yerler ve vardıkları son"
"Where visitors come from and where they end up"

> "ziyaretciler"
"visitors"

> "Arama"
"Search"

> "Sosyal"
"Social"

> "Doğrudan"
"Direct"

> "Üye oldu"
"Signed up"

> "Gezindi"
"Browsed"

> "Ödedi"
"Paid"

> "Ücretsiz kaldı"
"Stayed free"

> "Ayrıldı"
"Left"

> "Reklam"
"Ads"

> "Hemen çıktı"
"Left at once"

> "Yasla"
"Justify"

> "Başa"
"Start"

> "Sona"
"End"

> "Ortala"
"Center"

> "Maaş"
"Salary"

> "Ek gelir"
"Extra income"

> "Kira"
"Rent"

> "Mutfak"
"Food"

> "Faturalar"
"Bills"

> "Birikim"
"Savings"

> Gelir ve harcama
Income and spending

> İki kolon: bir ayın gelirleri ve harcandıkları yerler. Tooltip'in değerleri kısa yazılıyor (`ChartTooltip`'in `format`'ı). Anahtarı çevir: düğümlerin adları kalkar (`names = false`) ve adlar yalnızca tooltip'te durur.
Two columns: a month's income and where it is spent. The tooltip's values are written short (the `format` of `ChartTooltip`). Turn the switch: the nodes' names go away (`names = false`) and the names stay in the tooltip alone.

> Bir düğüme basmak
Pressing a node

> Bir basış, düğümü alır: anahtarı `series`'inde, adı `name`'inde, saydığı miktar `value`'sundadır. Bir akışa basış akışı alır: çıktığı düğümün anahtarı `series`'inde, vardığı düğümünkü `x`'inde. Bir düğüme ya da iki kolon arasında bir akışa bas: alttaki satır basılanı yazar.
A press hands over the node: its key in `series`, its name in `name`, what it counts for in `value`. A press on a flow hands over the flow: the key of the node it leaves in `series`, that of the node it reaches in `x`. Press a node, or a flow between two columns: the line under the chart writes what was pressed.

> Kolonların hizası ve sıra
Column alignment and order

> Kolonların hizası (`align`). Reklamdan gelenler doğrudan ödemeye, aramadan gelenlerin bir kısmı hemen çıkışa akar: bu iki düğüm birden çok kolonda durabilir. "Yasla" dışına bir şey akmayanı son kolona, "Başa" olabildiğince öne, "Sona" içine bir şey akmayanı olabildiğince geriye, "Ortala" içine bir şey akmayanı aktığı ilk düğümün bir önüne koyar. Anahtarı çevir: düğümler kolonda verildikleri sırada durur (`order = SankeyOrder.Given`).
Column alignment (`align`). Those from ads flow straight to a payment, and some of those from search leave at once: these two nodes could stand in more than one column. "Justify" puts a node nothing flows out of in the last column, "Start" as early as it can be, "End" a node nothing flows into as late as it can be, and "Center" a column before the first node it flows into. Turn the switch: the nodes stand in a column in the order they were given (`order = SankeyOrder.Given`).

> Kendi ölçülerin
Your own sizes

> Düğümlerin kendi ölçüleri: daha geniş düğümler (`nodeWidth`) ve bir kolonun düğümleri arasında daha çok boşluk (`nodeGap`). Verilmeyen alan temanınki kalır.
The nodes' own sizes: wider nodes (`nodeWidth`) and more room between the nodes of a column (`nodeGap`). A field that is not given stays the theme's.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada düğümler, akışlar ve adlar durur; gösterilen akış ya da düğüm dosyada öne çıkmaz.
The file has the nodes, the flows and the names; a flow or a node that is pointed at does not stand out in it.

> Neyin nereden nereye, ne kadar aktığını gösteren grafik. Düğümler kolonlarda durur; aralarında, akan miktar kadar geniş bantlar uzanır: bir sitenin ziyaretçilerinin nereden gelip neye devam ettiği, bir bütçenin neyden oluşup neye harcandığı.
A chart that shows what flows from where to where, and how much. The nodes stand in columns; between them lie bands as wide as what flows: where the visitors of a site come from and what they go on to, what a budget is made of and what it is spent on.

> **Düğümler ve bağlantılar.** Grafik düğümlerini (`SankeyNode`) ve aralarındaki bağlantıları (`SankeyLink`) alır; bir bağlantı iki düğümünü anahtarlarıyla söyler. Aynı iki düğüm arasındaki bağlantılar tek bir akıştır.
**Nodes and links.** The chart takes its nodes (`SankeyNode`) and the links between them (`SankeyLink`); a link names its two nodes by their keys. Links between the same two nodes are one flow.

> **Kolonlar.** Kolonlar bağlantılardan çıkar: içine hiçbir şey akmayan düğüm ilk kolonda, ötekiler kendisine akanların sonuncusundan bir kolon ileride, dışına hiçbir şey akmayan düğüm son kolonda durur. `align` birden çok kolonda durabilecek düğümün yerini seçer: `Justify`, `Start`, `End`, `Center`. Bir kolonun düğümleri, akışları olabildiğince kesişmeyecek sıraya dizilir; `order = SankeyOrder.Given` verildikleri sırada bırakır.
**Columns.** The columns come from the links: a node nothing flows into stands in the first column, the others a column past the last of those that flow into them, and a node nothing flows out of in the last. `align` chooses where a node that could stand in more than one column stands: `Justify`, `Start`, `End`, `Center`. The nodes of a column are put in the order that keeps their flows from crossing as far as it can; `order = SankeyOrder.Given` leaves them in the order they were given.

> **Ölçü.** Bir düğüm, içine akanla dışına akanın büyüğü kadar yüksektir; bir bant, akan miktar kadar geniştir. Düğümün genişliği ve bir kolonun iki düğümü arası `ChartStyle`'ın `nodeWidth`'i ve `nodeGap`'idir.
**Size.** A node is as tall as the greater of what flows into it and what flows out of it; a band is as wide as what flows. A node's width and the room between two nodes of a column are `ChartStyle`'s `nodeWidth` and `nodeGap`.

> **Gösterilen düğüm.** Dokunulan düğüm ya da bir fareyle üstüne gelinen düğüm bir halkayla işaretlenir, akışları belirginleşir, ötekiler soluklaşır. Tooltip düğümü ve her akışını, öbür ucundaki düğümün adıyla yazar. Takılı bir klavyede oklar gösterdikleri yöndeki en yakın düğüme gider.
**The node pointed at.** The node that is touched, or the one a mouse comes over, is ringed, its flows stand out and the others fade. The tooltip writes the node and each of its flows, with the name of the node at its other end. On a keyboard plugged in the arrows go to the nearest node the way they point.

> **Gösterilen akış.** Bir akışa dokunulunca akış belirginleşir, ötekiler soluklaşır ve tooltip iki düğümünü akış yönünde yazar ("Arama → Üye oldu"). Klavye düğümlerde kalır.
**The flow pointed at.** When a flow is touched, the flow stands out, the others fade, and the tooltip writes its two nodes the way it flows ("Search → Signed up"). The keyboard stays on the nodes.

> **Reddedilenler.** Bir düğümden kendisine giden bağlantı, başladığı yere geri dönen bağlantılar ve grafikte olmayan bir düğümü söyleyen bağlantı reddedilir.
**What is refused.** A link from a node to itself, links that lead back to where they started, and a link that names a node the chart does not have are refused.

> **Ekran okuyucu.** Önce grafiğin açıklaması, sonra kolon kolon her düğüm: saydığı miktar ve her akışı, nereden geldiği ya da nereye gittiğiyle.
**Screen reader.** First the chart's description, then each node, column by column: what it counts for, and each of its flows with where it comes from or goes to.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** Grafik `Sankey_<tagKey>`, bir düğüm `Sankey_<tagKey>.Node_<numara>` olarak etiketlenir. Bir düğüme basış, düğümün anahtarıyla, bir akışa basış iki düğümünün anahtarıyla (`kaynak>hedef`) bir `select` olayı olarak bildirilir.
**Automation.** The chart is tagged `Sankey_<tagKey>`, a node `Sankey_<tagKey>.Node_<number>`. A press on a node is reported as a `select` event with the node's key, and a press on a flow with the keys of its two nodes (`source>target`).
