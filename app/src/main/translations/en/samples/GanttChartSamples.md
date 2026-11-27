# samples/GanttChartSamples.kt

> Bir sürümün planı
The plan of a release

> Bir sürümün planı: dört görev ve iki kilometre taşı. Biten görevler tam renkte, sürenlerin bitmiş kısmı tam renkte ve kalanı soluk. Dikey çizgi bugünü gösterir (`today`): solunda kalan geçmiştir.
The plan of a release: four tasks and two milestones. The tasks that are finished are in full colour; of those under way the part that is done is in full colour and the rest faint. The upright line shows today (`today`): what is to its left is past.

> Bir satıra dokun ya da imleci üstüne getir: çubuk halkalanır ve tooltip görevin başını, sonunu ve ilerlemesini yazar. Günler UTC'nin günleri olduğu için grafik de UTC'ye göre okunuyor (`ChartTime`'ın `offset`'i).
Touch a row or move the pointer over it: the bar is ringed and the tooltip writes the task's start, its end and how far it is. The days are days of UTC, so the chart is read by UTC too (the `offset` of `ChartTime`).

> "Bahar sürümünün planı: araştırmadan yayına"
"The plan of the spring release: from research to release"

> "Görev adları"
"Task names"

> "Bahar sürümünün planı, ekiplerin renkleriyle"
"The plan of the spring release, in the teams' colours"

> "Yayın gününün adımları, saat saat"
"The steps of the release day, hour by hour"

> "${it.name}: ${strings.decimal(it.value)} gün"
"${it.name}: ${strings.decimal(it.value)} days"

> "Bahar sürümünün planı"
"The plan of the spring release"

> "Bir göreve bas"
"Press a task"

> "Bahar sürümünün planı, ekiplere göre"
"The plan of the spring release, by team"

> "İki haftalık sprintte kim ne yapıyor"
"Who does what in a two-week sprint"

> "bahar-surumu"
"spring-release"

> "2026-${day}T00:00:00Z"
"2026-${day}T00:00:00Z"

> "2026-05-04T$time:00Z"
"2026-05-04T$time:00Z"

> "Araştırma"
"Research"

> "Tasarım"
"Design"

> "Geliştirme"
"Development"

> "Test"
"Testing"

> "Sürüm adayı"
"Release candidate"

> "Yayın"
"Release"

> "Kod dondurma"
"Code freeze"

> "Son denetimler, onaylar ve sürüm notları"
"Final checks, approvals and release notes"

> "Kademeli yayın"
"Staged rollout"

> "İzleme"
"Monitoring"

> "Tamamlandı"
"Done"

> "Ürün"
"Product"

> "Yazılım"
"Software"

> "Giriş ekranı"
"Sign-in screen"

> "Ada"
"Ada"

> "Profil"
"Profile"

> "Acil düzeltme"
"Hotfix"

> "API"
"API"

> "Lin"
"Lin"

> "Eşitleme"
"Sync"

> "Gözden geçirme"
"Review"

> "Can"
"Can"

> "Demo"
"Demo"

> // Grafik planın ilk yarısını göstererek açılır.
// The chart opens on the first half of the plan.

> Kendi renklerin ve adsız satırlar
Your own colours and rows with no names

> Her görev kendi rengini taşıyabilir (`GanttTask`'ın `color` alanı): burada tasarım işleri bir renkte, yazılım işleri öbüründe, kilometre taşları üçüncüsünde. Anahtarı çevir: adların kolonu kalkar (`names = false`) ve çubuklar bütün genişliği alır; adlar tooltip'te ve ekran okuyucuda kalır.
Each task can carry a colour of its own (the `color` field of `GanttTask`): here the design work is in one colour, the software work in another and the milestones in a third. Turn the switch: the names' column goes away (`names = false`) and the bars take the whole width; the names stay in the tooltip and for a screen reader.

> Bir günün saatleri
The hours of a day

> Bir günün saatleri: bir yayın gününün adımları. Anlar aynı günün içinde olduğu için eksen saatlere işaretlenir ve tooltip başı ve sonu saatiyle yazar. Dar bir ekranda ikinci görevin adı kolonuna sığmaz ve üç noktayla kısalır; tooltip adı tam yazar.
The hours of a day: the steps of a release day. Since the moments are within one day the axis is marked at hours, and the tooltip writes the start and the end with their time of day. On a narrow screen the second task's name has no room in its column and is cut short with three dots; the tooltip writes it whole.

> Bir göreve basmak
Pressing a task

> Bir basış görevi alır: anahtarı `series`'inde, adı `name`'inde, kaç gün sürdüğü `value`'sunda, grafiğin yazdığı metin `text`'indedir. Bir satıra bas: alttaki satır basılanı yazar.
A press is handed the task: its key is in its `series`, its name in its `name`, how many days it takes in its `value`, and what the chart writes in its `text`. Press a row: the line below writes what was pressed.

> Gruplar ve bağımlılıklar
Groups and dependencies

> Görevler ekiplerinin gruplarında (`group`): her grubun kendi satırı ve görevlerini baştan sona özetleyen çubuğu var. Oklar hangi görevin hangisinin ardından geldiğini gösterir (`after`): Geliştirme, Tasarım bitince başlar. Test, Geliştirme bitmeden başladığı için onun oku alttan dolanıyor.
The tasks in their teams' groups (`group`): each group has a row of its own and a bar that sums its tasks up from start to end. The arrows show which task follows which (`after`): Development starts once Design ends. Testing starts before Development ends, so its arrow goes round below.

> Kişilerin satırları ve hafta sonları
People's rows and weekends

> Kişilerin satırları (`row`): her kişinin görevleri kendi satırında, yan yana. Ada'nın acil düzeltmesi profille aynı günlere düştüğü için satırında onun altında durur. Hafta sonları soluk (`weekends`). Parmağını bir satırda gezdir: üstünde durduğun görev gösterilir.
People's rows (`row`): each person's tasks in a row of their own, side by side. Ada's hotfix falls on the same days as the profile, so it stands under it in her row. The weekends are faint (`weekends`). Move your finger along a row: the task you rest on is shown.

> Dışa aktarma
Export

> `export = ChartExport(...)` grafiğin üstüne bir dışa aktarma düğmesi koyar: bas ve türü seç (PNG, SVG ya da PDF). Grafik dosyayı üretir ve `onExport`'a verir; altta adı ve boyu, PNG ise resmi görünür, "Dosyayı kaydet" onu Android'in yeni belge penceresiyle kaydettirir.
`export = ChartExport(...)` puts an export button over the chart: press it and choose the kind (PNG, SVG or PDF). The chart makes the file and hands it to `onExport`; below, its name and size show, and a PNG's picture, and "Save the file" has it saved through Android's window for a new document.

> Dosyada satırlar, çubuklar, zamanın işaretleri ve bugünün çizgisi ile adı durur.
The file has the rows, the bars, the marks of time and the line of today with its name.

> Zamanda yakınlaşma
Looking closer at the time

> `zoom = ChartZoom()` zamana yakından bakmayı sağlar: iki parmak, Ctrl basılıyken tekerlek, grafikteyken artı ve eksi, ve grafiğin üstündeki düğmeler zamanın bir kısmını grafiğin genişliğinde gösterir. Sürükleme ve düğmeler zamanda ilerletir; oklarla gidilen görev görünüre gelir.
`zoom = ChartZoom()` lets the reader look closer at the time: two fingers, a wheel with Ctrl held, plus and minus on the chart, and the buttons over it show a part of the time as wide as the chart. A drag and the buttons move along it; the task the arrows go to comes into view.

> Görünen kısmın dışı zamanın iki ucunda kesilir, adlar yerinde kalır. Kısım durumdadır (`state.window`): bu grafik planın ilk yarısını göstererek açılır, sıfır tuşu ya da son düğme hepsini yeniden gösterir.
What lies past the part in view is cut off at the time's two ends, and the names stay. The part is kept in the state (`state.window`): this chart opens on the first half of the plan, and nought or the last button shows all of it again.

> Bir planın görevlerini gösteren grafik: her görev bir satırda, başladığı andan bittiği ana uzanan bir çubuk. Neyin ne zaman yürüdüğünü, nelerin üst üste geldiğini ve her görevin ne kadarının bittiğini gösterir.
A chart that shows the tasks of a plan: each task in a row, a bar from the moment it starts to the moment it ends. It shows what runs when, what overlaps, and how much of each task is done.

> **Görevler.** Grafik görevlerini (`GanttTask`) satırlarının sırasıyla alır; her görevin bir anahtarı, bir adı, başladığı ve bittiği an vardır. Anlar `kotlin.time.Instant`'tır: tarih kütüphanesi gerekmez.
**Tasks.** The chart takes its tasks (`GanttTask`) in the order of their rows; each task has a key, a name, and the moments it starts and ends. Moments are `kotlin.time.Instant`: no date library is needed.

> **Zaman.** Zaman, ilk görevin başından son görevin sonuna, grafik boyunca uzanır. Ekseni yuvarlak anlara işaretlenir (gün, hafta, ay), yeri olduğu kadarına, ve her işarette satırların içinden bir çizgi geçer. Anlar cihazın saatiyle okunur ve temanın diliyle yazılır; `time` (`ChartTime`) başka söylemedikçe.
**Time.** Time runs along the chart, from the start of the first task to the end of the last. Its axis is marked at round moments (day, week, month), as many as have room, and at each mark a line goes up through the rows. Moments are read by the device's clock and written in the theme's language, unless `time` (`ChartTime`) says otherwise.

> **İlerleme.** `progress` veren görevin çubuğunun o kadarı tam renkte, gerisi soluk çizilir.
**Progress.** A task that gives `progress` has that much of its bar in full colour and the rest faint.

> **Kilometre taşı.** Başladığı anda biten görev bir andır ve bir baklava olarak çizilir.
**Milestone.** A task that ends when it starts is a moment, and is drawn as a diamond.

> **Bugün.** `today` verilirse ve grafiğin zamanının içindeyse, o anda çubukların üstünden bir çizgi geçer ve satırların üstündeki kendi satırına "Bugün" yazılır. Grafiğin kendi saati yoktur: okunduğu anı çağıran verir.
**Today.** Where `today` is given and lies in the chart's time, a line runs over the bars at it and "Today" is written on a line of its own over the rows. The chart has no clock of its own: the moment it is read at is the caller's to give.

> **Gruplar.** `group` veren görevler grubun kendi satırının altında toplanır: grubun çubuğu ilk görevinin başından son görevinin sonuna uzanır, uçları aşağı sivrilir; görevlerin adları grubunkinden biraz içeride durur. Grubun adı görevlerin tooltip'inde başlık olur ve ekran okuyucu da onu söyler.
**Groups.** Tasks that give a `group` gather under a row of the group's own: the group's bar runs from the start of its first task to the end of its last, with its ends pointing down; the tasks' names stand a little in from the group's. The group's name is the heading of its tasks' tooltip, and a screen reader says it too.

> **Satırlar.** Aynı `row`'u veren görevler bir satırı paylaşır, zamanda yan yana, ve satır o adla anılır: bir kişinin işleri kendi satırında. Zamanları çakışan görevler satırın içinde alt alta durur ve satır her biri için bir satır boyu uzar. Parmak ya da imleç satırın içinde üstünde durduğu göreve gider; görevler satırı aralarındaki yarı yoldan paylaşır.
**Rows.** Tasks that give the same `row` share a row, side by side in time, and the row is called by that name: a person's work in a row of their own. Tasks whose times overlap stand one under another in the row, and the row grows by a row's height for each. Within the row a finger or the pointer goes to the task it is over; the tasks share the row halfway between them.

> **Döngü.** Birbirinin ardından gelen görevler bir halka kuramaz: kendisinin ardından gelen bir görevin ardından gelen görev reddedilir.
**Rings.** Tasks that follow one another cannot close a ring: a task that follows a task that follows it is refused.

> **Bağımlılıklar.** `after`, görevin ardından geldiği görevlerin anahtarlarıdır: her birinin bittiği yerden bu görevin başladığı yere dik açıyla dönen bir ok çizilir; görev erken başlıyorsa ok alttan ya da üstten dolanır. Grafikte olmayan bir anahtar ya da görevin kendisi reddedilir.
**Dependencies.** `after` holds the keys of the tasks a task follows: from where each ends to where this one starts an arrow is drawn, turning at right angles; where the task starts too soon the arrow goes round below or above. A key the chart does not have, or the task's own, is refused.

> **Hafta sonları.** `weekends = true` cumartesileri ve pazarları grafiğin saatine göre soluk boyar; bir gün iki pikselden darsa boyamaz.
**Weekends.** `weekends = true` shades the Saturdays and Sundays faint by the chart's clock; where a day is narrower than two pixels it shades none.

> **Adlar.** Görev adları satırların başında bir kolonda durur, grafiğin beşte ikisinden geniş olmayan; sığmayan ad üç noktayla kısaltılır. `names = false` kolonu kaldırır.
**Names.** The tasks' names stand in a column at the start of the rows, no wider than two fifths of the chart; a name that does not fit is cut short with three dots. `names = false` takes the column away.

> **Gösterilen görev.** Parmağın ya da imlecin satırında durduğu görevin çubuğu halkalanır ve tooltip adını, başladığı ve bittiği anı, bittiyse ne kadarının bittiğini yazar. Klavyede yukarı ve aşağı oklar görevden göreve geçer.
**The task pointed at.** The bar of the task whose row a finger or the pointer is in is ringed, and the tooltip writes its name, the moments it starts and ends and, where it is said, how much of it is done. With the keyboard the arrows up and down go from task to task.

> **Boyut.** Yükseklik verilmezse grafik satırlarının gerektirdiği kadar yüksektir: grup başlıkları da içinde, satır başına otuz iki dp; "Bugün" yazılıyorsa üstüne bir satır daha.
**Size.** Given no height, the chart is as tall as its rows need, group headers among them: thirty-two dp a row, and one more over them where "Today" is written.

> **Ekran okuyucu.** Önce grafiğin açıklaması, bugün çizgisi varsa "Bugün" ve günü, sonra görevlerin sırasıyla her görev: grubu ve satırı varsa onlar, adı, başı, sonu ve ilerlemesi.
**Screen reader.** First the chart's description, then where the today line is drawn "Today" and its day, then each task in the tasks' order: its group and row where it has them, its name, its start, its end and its progress.

> **Dışa aktarma.** `export` grafiğin üstüne bir düğme koyar: grafik ekrandaki hâliyle, gösterilen yer ve tooltip olmadan, PNG, SVG ya da PDF dosyası olarak üretilir ve uygulamaya verilir.
**Export.** `export` puts a button over the chart: the chart is made, as it is on the screen and without the part that is pointed at or its tooltip, into a PNG, an SVG or a PDF file and handed to the app.

> **Yakınlaşma.** `zoom` ile zamanın bir kısmı grafiğin genişliğinde gösterilir: iki parmak, Ctrl basılıyken tekerlek, artı ve eksi tuşları ve düğmeler yakınlaşır; sürükleme ve düğmeler zamanda ilerletir.
**Zoom.** With `zoom` a part of the time is shown as wide as the chart: two fingers, a wheel with Ctrl held, the plus and minus keys and the buttons look closer; a drag and the buttons move along the time.

> **Otomasyon.** Grafik `Gantt_<tagKey>`, bir görev `Gantt_<tagKey>.Task_<numara>` olarak etiketlenir. Bir göreve basış, görevin anahtarıyla bir `select` olayı olarak bildirilir.
**Automation.** The chart is tagged `Gantt_<tagKey>` and a task `Gantt_<tagKey>.Task_<number>`. A press on a task is reported as a `select` event with the task's key.
