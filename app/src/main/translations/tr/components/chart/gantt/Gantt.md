# components/chart/gantt/Gantt.kt

> The tasks of a plan, a row each, every one a bar from the moment it starts to the moment it ends along one axis of time, with how much of it is done, milestones, a line at today, a tooltip for the task pointed at and every task reachable by keys and by a screen reader.
Bir planın görevleri, her biri bir satırda, her biri tek bir zaman ekseni boyunca başladığı andan bittiği ana bir çubuk: ne kadarının bittiği, kilometre taşları, bugünde bir çizgi, gösterilen görev için bir tooltip; her göreve tuşlarla ve ekran okuyucuyla ulaşılır.

> timeline, schedule, project plan, roadmap, tasks
gantt, zaman çizelgesi, takvim planı, proje planı, yol haritası, görevler

> A Gantt chart: the tasks of a plan, a row each, every one a bar from the moment it starts to the moment it ends along one axis of time. It shows what runs when, what overlaps, and how far each task is.
Bir Gantt grafiği: bir planın görevleri, her biri bir satırda, her biri tek bir zaman ekseni boyunca başladığı andan bittiği ana uzanan bir çubuk. Neyin ne zaman yürüdüğünü, nelerin üst üste geldiğini ve her görevin nereye vardığını gösterir.

> The chart is given its `tasks`, in the order of their rows. Time runs from the start of the first task to the end of the last, along the chart, and its axis is marked at round moments, days, weeks, months, as many as have room, with a line up the rows at each. The tasks' names stand in a column where lines start, no wider than two fifths of the chart; a name too long for it is cut short, and the tooltip and a screen reader have it whole.
Grafik `tasks`'ini satırlarının sırasıyla alır. Zaman, ilk görevin başından son görevin sonuna, grafik boyunca uzanır; ekseni yuvarlak anlara işaretlenir, günlere, haftalara, aylara, yeri olduğu kadarına, ve her işarette satırların içinden bir çizgi geçer. Görevlerin adları satırların başladığı yanda, grafiğin beşte ikisinden geniş olmayan bir kolonda durur; kolona uzun gelen ad kısaltılır, tooltip ve ekran okuyucu onu tam taşır.

> A task that says how much of it is done has that much of its bar in full colour and the rest fainter. A task that ends when it starts is a milestone, a diamond at its moment. Where `today` is given and lies in the chart's time, a line is drawn over the bars at it, what is to its left is past, and the word for today is written over it, on a line of its own over the rows.
Ne kadarının bittiğini söyleyen görevin çubuğunun o kadarı tam renkte, gerisi soluktur. Başladığı anda biten görev bir kilometre taşıdır: anında duran bir baklava. `today` verildiğinde ve grafiğin zamanının içinde olduğunda, o anda çubukların üstünden bir çizgi geçer, solunda kalan geçmiştir, ve üstüne, satırların üstündeki kendi satırına bugünün adı yazılır.

> **Groups, rows and what follows what.** Tasks that name a `group` stand together under a row of the group's own, whose bar runs from the earliest of them to the latest, with a point down at each end; their names stand a gap in from the group's. Tasks that name a `row` share it, side by side along its time, and the row is called by that name: a person's tasks in a lane of their own; those whose times overlap stand one under another. A task that names others in `after` follows them: an arrow leads from where each ends to where it starts, turning at a right angle, and round below or above where it starts too soon. With `weekends` the Saturdays and Sundays are shaded faint under all, where a day is wide enough to show.
**Gruplar, satırlar ve neyin neyin ardından geldiği.** Bir `group` adı veren görevler grubun kendi satırının altında birlikte durur; o satırın çubuğu en erkeninden en geçine uzanır, her ucunda aşağı doğru bir sivrilikle; görevlerin adları grubunkinden bir boşluk içeride durur. Bir `row` adı veren görevler o satırı paylaşır, zamanında yan yana, ve satır o adla anılır: bir kişinin görevleri kendi şeridinde; zamanları çakışanlar alt alta durur. `after`'da başka görevlerin adını veren görev onların ardından gelir: her birinin bittiği yerden onun başladığı yere, dik açıyla dönen bir ok çizilir; çok erken başlıyorsa ok altından ya da üstünden dolanır. `weekends` ile cumartesiler ve pazarlar her şeyin altında soluk boyanır, bir gün görünecek kadar genişse.

> Moments are read by the screen's clock (`LocalPantrixClock`) and written in the theme's language, unless `time` says otherwise: see `ChartTime`. The chart takes no clock of its own: the moment it is read at is the caller's to give.
Anlar ekranın saatiyle (`LocalPantrixClock`) okunur ve temanın diliyle yazılır; `time` başka söylemedikçe: bkz. `ChartTime`. Grafiğin kendi saati yoktur: okunduğu anı vermek çağıranın işidir.

> **Pointing at a task.** A pointer over a task's row points at it, its name's part of the row too; a finger does by a tap, and a tap on the task it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows up and down go from task to task, Home and End to the first and the last, and Escape lets go. The task's bar is ringed, the tooltip shown for it, and it is told to `state`, as a selection whose `x` is the task's key. A press, Enter or Space on it calls `onSelect`.
**Bir görevi göstermek.** Bir görevin satırının üstündeki imleç onu gösterir, satırın ad kısmında da; parmak bir dokunuşla gösterir, gösterdiği göreve bir dokunuş daha onu bırakır. Klavyede grafik Tab için tek duraktır: yukarı ve aşağı oklar görevden göreve gider, Home ve End ilkine ve sonuncusuna, Escape bırakır. Görevin çubuğu halkalanır, tooltip onun için gösterilir ve `state`'e, `x`'i görevin anahtarı olan bir seçim olarak bildirilir. Üstünde bir basış, Enter ya da Space `onSelect`'i çağırır.

> **To a screen reader** the chart is its `description`, and where the line at `today` is drawn, the word for today and its day; then each task with its group and its row where it has them, its name, when it starts and ends, and how much of it is done, in the order of the tasks. What the keys go to is said as they go to it. Looked at closer, the chart says which part of it is in view, and what is out of view is not read.
**Ekran okuyucuya** grafik önce `description`'ıdır, `today`'deki çizgi çiziliyorsa bugünün adı ve günü; sonra görevlerin sırasıyla her görev: varsa grubu ve satırı, adı, ne zaman başlayıp bittiği ve ne kadarının bittiği. Tuşların gittiği yer, gidildikçe söylenir. Yakından bakılan grafik hangi kısmının göründüğünü söyler; görünmeyen okunmaz.

> **Its size.** The chart is as wide as it is given room, and as tall as its modifier says; given no height, it is as tall as its rows need: thirty-two dp a lane, a group's header among them, under them a line of writing for the marks of time, and over them one for the word for today where it is written.
**Boyutu.** Grafik kendisine verilen yer kadar geniştir ve modifier'ının söylediği kadar yüksektir; yükseklik verilmediyse satırlarının gerektirdiği kadar yüksektir: grup başlıkları da içinde şerit başına otuz iki dp, altlarında zaman işaretleri için bir satır yazı, bugünün adı yazılıyorsa üstlerinde onun için bir satır daha.

> the tasks, in the order of their rows. Their keys tell them apart, and two with one key are refused.
görevler, satırlarının sırasıyla. Anahtarları onları ayırır; aynı anahtarı taşıyan iki görev reddedilir.

> the chart's modifier. A height here is the chart's.
grafiğin modifier'ı. Buradaki bir yükseklik grafiğindir.

> how the chart's moments are written and by which clock. Left out, in the theme's language and by the screen's clock (`LocalPantrixClock`).
grafiğin anlarının nasıl yazıldığı ve hangi saate göre okunduğu. Verilmezse temanın diliyle ve ekranın saatiyle (`LocalPantrixClock`).

> the moment the chart is read at: a line is drawn at it where it lies between the start of the first task and the end of the last. `null` draws none.
grafiğin okunduğu an: ilk görevin başıyla son görevin sonu arasındaysa orada bir çizgi çizilir. `null` hiç çizmez.

> whether the Saturdays and Sundays of the chart's time, by its clock, are shaded. None are where a day is narrower than two pixels.
grafiğin zamanındaki cumartesilerin ve pazarların, grafiğin saatine göre, boyanıp boyanmayacağı. Bir gün iki pikselden darsa hiçbiri boyanmaz.

> whether the tasks' names are written beside their rows. Without them the bars have the whole width, and the names stay in the tooltip and for a screen reader.
görevlerin adlarının satırlarının yanına yazılıp yazılmadığı. Adlar olmadan çubuklar bütün genişliği alır; adlar tooltip'te ve ekran okuyucuda kalır.

> what is shown for the task that is pointed at: its group and its row as the heading, where it has them, and under it its name, when it starts and ends, and how much of it is done. A task has no place to share and no line through it: `shared`, `crosshair` and `format` are not read. `null` shows none.
gösterilen görev için gösterilen şey: varsa grubu ve satırı başlık olarak, altında adı, ne zaman başlayıp bittiği ve ne kadarının bittiği. Bir görevin paylaşılacak bir yeri ve içinden geçen bir çizgisi yoktur: `shared`, `crosshair` ve `format` okunmaz. `null` hiç göstermez.

> what lets the reader look closer at a part of the chart's time, as a chart with axes is looked at closer along its places (see `ChartZoom`): a wheel with Ctrl, two fingers, plus and minus on the chart, and its buttons bring a part of the time into view, as wide as the chart; a drag of the mouse and the buttons move along it, and the arrows bring the task they go to into view. What lies past the part in view is cut off at the time's two ends; the names stay. The part is kept in `state`, as its `window`. A Gantt chart has no navigator: its `navigator` is not read, nor is its `fitValues`. `null`, the chart shows all its time.
grafiğin zamanının bir kısmına, eksenli bir grafiğin yerlerine bakıldığı gibi yakından bakmayı sağlayan şey (bkz. `ChartZoom`): Ctrl ile tekerlek, iki parmak, grafikteyken artı ve eksi, ve düğmeleri zamanın bir kısmını grafiğin genişliğinde gösterir; fareyle sürükleme ve düğmeler zamanda ilerletir, oklar gittikleri görevi görünüre getirir. Görünen kısmın dışı zamanın iki ucunda kesilir; adlar kalır. Kısım `state`'te, `window` olarak tutulur. Gantt grafiğinin gezgin şeridi yoktur: `navigator` ve `fitValues` okunmaz. `null`, grafik bütün zamanını gösterir.

> what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such button.
grafiği uygulamanın dışına PNG, SVG ya da PDF olarak çıkarmayı sağlayan şey: grafiğin üstündeki bir düğme onun o anki hâlinin dosyasını üretip verir (bkz. `ChartExport`). `null`, grafikte böyle bir düğme yoktur.

> what the chart shows while it has no value to draw, in the place of the theme's words for it ("No data"), which a screen reader is then not told either. `null` writes the words.
grafiğin çizecek değeri yokken gösterdiği şey: temanın bunun için yazdığı sözün ("Veri yok") yerine; o zaman ekran okuyucuya da o söz söylenmez. `null` sözü yazar.

> what the reader points at: the chart's own where none is given.
okuyucunun gösterdiği yer: verilmezse grafiğin kendisininki.

> what the chart shows, in a few words, for a screen reader: the first thing it says of the chart. Left out, the chart is announced by the names of its tasks.
grafiğin ne gösterdiği, birkaç sözcükle, ekran okuyucu için: grafik hakkında söylediği ilk şey. Verilmezse grafik görevlerinin adlarıyla duyurulur.

> called with the task that is pressed: its key is its `series` and its `x`, its name its `name` and its `label`, its `value` how many days it takes, and its `text` when it starts and ends as the chart writes it.
basılan görevle çağrılır: anahtarı `series`'i ve `x`'idir, adı `name`'i ve `label`'ı, `value`'su kaç gün sürdüğü, `text`'i de grafiğin yazdığı biçimiyle ne zaman başlayıp bittiği.

> this chart's own geometry: the fields set here, with the theme's for the rest. A bar's corners are as round as `barRadius` says, and the lines at the marks of time as wide as `gridWidth`.
bu grafiğin kendi geometrisi: burada verilen alanlar, gerisi temanınkiyle. Bir çubuğun köşeleri `barRadius`'un söylediği kadar yuvarlaktır, zaman işaretlerindeki çizgiler de `gridWidth` kadar geniş.

> this chart's own colours, where they are not the theme's.
bu grafiğin kendi renkleri, temanınkiler olmadıkları yerde.

> the chart's automation key: the chart is `Gantt_<tagKey>`, its rows together `Gantt_<tagKey>.Plot`, a task `Gantt_<tagKey>.Task_<number>`, counted from one, and the tooltip `Gantt_<tagKey>.Tooltip`. A press on a task is reported as a `Gantt` `select` event with the task's key. Nothing of its moments is reported.
grafiğin otomasyon anahtarı: grafik `Gantt_<tagKey>`, satırları birlikte `Gantt_<tagKey>.Plot`, bir görev birden sayılarak `Gantt_<tagKey>.Task_<numara>`, tooltip de `Gantt_<tagKey>.Tooltip`'tir. Bir göreve basış, görevin anahtarıyla bir `Gantt` `select` olayı olarak bildirilir. Anlarından hiçbir şey bildirilmez.

> One task of a `PantrixGanttChart`: something that takes from a moment to another, and how much of it is done.
Bir `PantrixGanttChart`'ın bir görevi: bir andan bir ana süren bir şey, ve ne kadarının bittiği.

> What tells the task from the others of its chart, and stays the same while its moments change: what a selection names, and what an event reports. Written as a test tag's key is, in small letters and digits.
Görevi grafiğinin ötekilerinden ayıran ve anları değişirken aynı kalan şey: bir seçimin adını verdiği, bir olayın bildirdiği. Bir test etiketinin anahtarı gibi yazılır, küçük harfler ve rakamlarla.

> What the task is called: beside its row, in the tooltip and to a screen reader.
Görevin adı: satırının yanında, tooltip'te ve ekran okuyucuda.

> The moment the task starts.
Görevin başladığı an.

> The moment it ends: for a task that takes the whole of its last day, the midnight after it. A task that ends when it starts is a moment, a milestone, and is drawn as a diamond. One that ends before it starts is taken the other way about.
Bittiği an: son gününün tamamını alan bir görev için, o günden sonraki gece yarısı. Başladığı anda biten görev bir andır, bir kilometre taşıdır ve bir baklava olarak çizilir. Başlamadan önce biten görev tersinden alınır.

> How much of the task is done, from nought to one: that much of its bar, from where it starts, is drawn in full colour and the rest fainter. Left out, the whole bar is in full colour and nothing is said of how far the task is.
Görevin ne kadarının bittiği, sıfırdan bire: çubuğunun o kadarı, başladığı yerden, tam renkte ve gerisi soluk çizilir. Verilmezse çubuğun tamamı tam renktedir ve görevin nereye vardığı söylenmez.

> The colour the task is drawn in. Left out, it is the first of the chart's colours: the tasks of a chart are one series, and a colour of its own is what sets a task or a group of them apart.
Görevin çizildiği renk. Verilmezse grafiğin renklerinin ilkidir: bir grafiğin görevleri tek bir seridir, ve bir görevi ya da bir grubunu ötekilerden ayıran kendi rengidir.

> The texture the task is drawn with besides its colour. Left out, none, and where the chart's patterns are on (`ChartStyle.patterns`), the turn of its colour among the colours of the chart's tasks, in the order they first come: a group set apart by a colour is set apart by a texture too, and the first colour has none.
İşin renginin yanında çizildiği desen. Verilmezse hiçbiri; grafiğin desenleri açıksa (`ChartStyle.patterns`), renginin, grafiğin işlerinin renkleri arasında ilk görüldükleri sıradaki sırası: bir renkle ayrılan bir grup bir desenle de ayrılır, ilk rengin deseni yoktur.

> The keys of the tasks this one follows: each is drawn with an arrow from where it ends to where this one starts. A key the chart has no task for, or the task's own, is refused, and so are tasks that follow one another round: a task that follows one that follows it.
Bu görevin ardından geldiği görevlerin anahtarları: her birinden, bittiği yerden bu görevin başladığı yere bir ok çizilir. Grafiğin görevi olmayan bir anahtar ya da görevin kendi anahtarı reddedilir; birbirinin ardından halka olup dönen görevler de: kendi ardından gelen bir görevin ardından gelen görev.

> The name of the group the task lies in. The tasks that name the same group stand together under a row of the group's own, in the place of the first of them, with a bar from the start of the earliest of them to the end of the latest. Null, the task is in no group.
Görevin içinde durduğu grubun adı. Aynı grubun adını veren görevler, ilkinin yerinde, grubun kendi satırının altında birlikte durur; o satırda en erkeninin başından en geçinin sonuna bir çubuk vardır. Null ise görev hiçbir grupta değildir.

> The name of the row the task stands in. The tasks that name the same row share it, side by side along its time, and the row is called by it: a person's tasks in a row of their own. Those whose times overlap stand one under another in it, and the row is as tall as a row for each. Null, the task has a row of its own, called by the task's name.
Görevin durduğu satırın adı. Aynı satırın adını veren görevler onu paylaşır, zamanında yan yana, ve satır o adla anılır: bir kişinin görevleri kendi satırında. Zamanları çakışanlar onun içinde alt alta durur ve satır her biri için bir satır boyu uzar. Null ise görevin kendi satırı vardır ve görevin adıyla anılır.
