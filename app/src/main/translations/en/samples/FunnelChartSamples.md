# samples/FunnelChartSamples.kt

> Ziyaretten ödemeye
From a visit to a payment

> En yalın hâli: sırasıyla verilen aşamalar. Her aşamanın anahtarı, adı ve değeri vardır.
At its plainest: the stages, given in their order. Each stage has a key, a name and a value.

> Bir aşamaya dokun ya da imleci satırına getir: aşama halkalanır ve tooltip değerini, ilk aşamaya göre payıyla birlikte yazar.
Touch a stage or move the pointer over its row: the stage is ringed and the tooltip writes its value, with its share of the first stage.

> "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar"
"The stages a visit goes through until it comes to a payment"

> "Yatay"
"Horizontal"

> "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar, dönüşüm oranlarıyla"
"The stages of a visit up to a payment, with conversion rates"

> "Yazılar"
"Words"

> "Bir kampanyanın gösterimden satışa aşamaları"
"The stages of a campaign, from being shown to a sale"

> "Bir aşamaya bas"
"Press a stage"

> "Başvuru"
"Leads"

> "Arama"
"Calls"

> "Teklif"
"Offers"

> "Satış"
"Sales"

> "Başvurudan satışa: aramalar başvurulardan çok"
"From a lead to a sale: more calls than leads"

> "Bir ziyaretin ödemeye varana kadar geçtiği aşamalar, tek renkte"
"The stages a visit goes through until it comes to a payment, in one colour"

> "ziyaretten-odemeye"
"visit-to-payment"

> "Ziyaret"
"Visits"

> "Üyelik"
"Sign-ups"

> "Deneme"
"Trials"

> "Ödeme"
"Paid"

> "Huni"
"Funnel"

> "Çubuk"
"Bars"

> "İlkine göre"
"Of the first"

> "Öncekine göre"
"Of the previous"

> "İkisi"
"Both"

> "Gösterim"
"Shown"

> "Tıklama"
"Clicks"

> "Sepet"
"Carts"

> "Sipariş"
"Orders"

> "Yeniden alan"
"Bought again"

> Biçim ve yön
Shape and direction

> Aşamaların biçimi ve yönü. "Çubuk" her aşamayı değeri kadar geniş bir çubuk olarak çizer (`shape = FunnelShape.Bars`); anahtarı çevir: aşamalar yan yana durur (`horizontal = true`), her biri değeri kadar yüksek. Klavyede oklar o zaman sağa ve sola gider.
The stages' shape and direction. "Bars" draws each stage as a bar as wide as its value (`shape = FunnelShape.Bars`); turn the switch: the stages stand side by side (`horizontal = true`), each as tall as its value. The arrows on the keyboard then go right and left.

> Dönüşüm oranları
Conversion rates

> Dönüşüm oranları (`rate`). "İlkine göre" her aşamanın ilk aşamadaki payını, "Öncekine göre" bir önceki aşamaya ulaşanların ne kadarının bu aşamaya geçtiğini, "İkisi" ikisini birden yazar. Aşamanın üstünde paylar yalın durur, ikisi bir noktayla ayrılır; tooltip ve ekran okuyucu her payın neye göre olduğunu söyler.
Conversion rates (`rate`). "Of the first" writes each stage's share of the first stage, "Of the previous" how many of those who reached the stage before went on to this one, "Both" the two together. On the stage the shares stand bare, two of them apart by a dot; the tooltip and a screen reader say what each share is of.

> Kısa yazılan değerler
Values written short

> Büyük sayılar kısa yazılır (`ChartDataLabels`'ın `format`'ı): aşamaların içinde yer kalır. Anahtarı çevir: yazılar kalkar (`labels = null`) ve değerler yalnızca tooltip'te ve ekran okuyucuda durur.
Large numbers are written short (the `format` of `ChartDataLabels`): they leave room in the stages. Turn the switch: the words go away (`labels = null`) and the values stay in the tooltip and for the screen reader alone.

> Bir aşamaya basmak
Pressing a stage

> Bir basış, aşamayı alır: anahtarı `series`'inde, adı `name`'inde, değeri `value`'sunda, grafiğin yazdığı metin `text`'indedir. Bir aşamaya bas: alttaki satır basılanı yazar.
A press is handed the stage: its key is in its `series`, its name in its `name`, its value in its `value`, and what the chart writes in its `text`. Press a stage: the line below writes what was pressed.

> Genişleyen bir aşama
A stage that widens

> Bir aşama kendinden öncekinden büyük olabilir: aranan kişiler, başvuranlardan çok. Grafik sırayı da sayıyı da değiştirmez; o aşama daralmak yerine genişler ve payı yüzde yüzü geçer.
A stage can be larger than the one before it: more people called than leads that came in. The chart changes neither the order nor the number; that stage widens instead of narrowing, and its share goes over a hundred per cent.

> Son aşama yazısına dar geldiği için adı ve değeri yanında durur.
The last stage is too narrow for its words, so its name and its value stand beside it.

> Kendi renklerin
Your own colours

> Aşamaların kendi renkleri: temanın bir rolü, aşamadan aşamaya açılarak. Her `FunnelStage` rengini kendi taşır; verilmeyen aşama sırasının grafik rengini alır.
The stages' own colours: a role of the theme, lighter from stage to stage. Each `FunnelStage` carries its own colour; a stage given none takes the chart colour of its place.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada aşamalar, değerleri ve oranları durur.
The file has the stages, their values and their rates.

> Gittikçe daha azının geçtiği bir yolun aşamalarını gösteren grafik: aşamalar alt alta durur ve her biri, ona ulaşanların sayısı kadar geniştir. Ötekilerin nerede kaybedildiğini gösterir: ziyaret edenlerden üye olanlar, üye olanlardan deneyenler, deneyenlerden ödeyenler.
A chart that shows the stages of a way that fewer and fewer get through: the stages stand one under another, each as wide as the number that reached it. It shows where the others were lost: of those who visited, those who signed up; of those, the ones who tried; of those, the ones who paid.

> **Biçim.** En büyük aşama grafik kadar geniştir; her aşama, kendinden sonrakinin genişliğine doğru daralır ve aşamalar tek bir huni oluşturur. Sonuncu genişliğini korur. Kendinden öncekinden büyük olan aşama daralmaz, genişler: grafik kendisine verileni çizer. `shape = FunnelShape.Bars` her aşamayı değeri kadar geniş bir çubuk olarak çizer; `horizontal` aşamaları satırların başladığı yandan yan yana dizer, her biri değeri kadar yüksektir.
**Shape.** The largest stage is as wide as the chart; each stage narrows to the width of the one after it, and the stages make one funnel. The last keeps its width. A stage larger than the one before it does not narrow but widens: the chart draws what it is given. `shape = FunnelShape.Bars` draws each stage as a bar as wide as its value; `horizontal` lays the stages side by side from where lines start, each as tall as its value.

> **Yazılar.** Aşamanın adı ve değeri içine yazılır; değerin yanında payı durur: ilk aşamaya göre, bir öncekine göre ya da ikisi (`rate`). Yazısına dar gelen aşamanın adı ve değeri yanına, yatay hunide altına yazılır; ikisine de yer yoksa yalnızca adı kalır. `labels = null` hiçbir şey yazmaz.
**Words.** A stage's name and value are written in it; beside the value stands its share: of the first stage, of the one before, or both (`rate`). A stage too narrow for its words has its name and value beside it, under it in a horizontal funnel; where there is room for neither, only the name is left. `labels = null` writes nothing.

> **Gösterilen aşama.** Parmağın ya da imlecin satırında durduğu aşama bir halkayla işaretlenir ve tooltip onun adını, değerini ve payını yazar. Klavyede oklar aşamadan aşamaya geçer: yukarı ve aşağı, yatay hunide sağ ve sol.
**The stage pointed at.** The stage whose row a finger or the pointer is on is ringed, and the tooltip writes its name, its value and its share. On the keyboard the arrows go from stage to stage: up and down, right and left in a horizontal funnel.

> **Renkler.** Her aşama, sırasına göre temanın grafik renklerinden birini alır; `FunnelStage`'in `color` alanı bir aşamaya kendi rengini verir.
**Colours.** Each stage takes one of the theme's chart colours, by its place; the `color` field of `FunnelStage` gives a stage its own.

> **Ekran okuyucu.** Önce grafiğin açıklaması, sonra sırasıyla her aşama: adı, değeri ve payları. İlk aşamaya göre pay tek başına yazılıyorsa çıplak okunur, öbür durumlarda her pay neyin payı olduğuyla.
**Screen reader.** First the chart's description, then each stage in its order: its name, its value and its shares. A share of the first stage written alone is read bare; otherwise each share is read with what it is a share of.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Otomasyon.** Grafik `Funnel_<tagKey>`, bir aşama `Funnel_<tagKey>.Stage_<numara>` olarak etiketlenir. Bir aşamaya basış, aşamanın anahtarıyla bir `select` olayı olarak bildirilir.
**Automation.** The chart is tagged `Funnel_<tagKey>`, and a stage `Funnel_<tagKey>.Stage_<number>`. A press on a stage is reported as a `select` event with the stage's key.
