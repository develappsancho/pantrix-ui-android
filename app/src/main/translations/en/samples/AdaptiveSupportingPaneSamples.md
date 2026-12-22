# samples/AdaptiveSupportingPaneSamples.kt

> Belge ve yorumlar
A document and its comments

> Bir rapor ve yorumları. Geniş bir yerde yorumlar raporun yanında durur; üstündeki "Yorumları gizle" onları kaldırır, rapor bütün yeri alır.
A report and its comments. In a wide room the comments stand beside the report; "Hide comments" above it puts them away, and the report takes the whole room.

> Karttaki pencere seçicisinden "Dar"ı seç ve "Yorumlar"a bas: yorumlar alttan açılan bir sheet'te gelir. Tutamacından aşağı sürükle, scrim'e bas ya da kapatma düğmesine bas: kapanır. "Orta"da sheet sondan gelir.
Choose "Narrow" in the card's window picker and press "Comments": the comments come in a sheet that opens from the bottom. Drag it down by its handle, press the scrim or press the close button: it closes. In "Medium" the sheet comes from the end.

> Yorum alanına bir şey yaz ve pencereyi değiştir: yazdığın kalır. Destek paneli her yerde aynı kompozisyondur. Yanda dururken başlığını ve gizle düğmesini panel kendisi çizer (`supportingPlace == Beside`); sheet'te başlık ve kapatma düğmesi iskelenindir.
Write something in the comment field and change the window: what you wrote stays. The supporting pane is one composition wherever it is. Beside the report the pane draws its own title and hide button (`supportingPlace == Beside`); in the sheet the title and the close button are the scaffold's.

> "Çeyrek raporu"
"Quarterly report"

> "Yorumlar"
"Comments"

> "Satışlar"
"Sales"

> "Filtreler"
"Filters"

> "Harita"
"Map"

> "Sonuçlar"
"Results"

> "Göster"
"Show"

> "Gizle"
"Hide"

> "Notlar"
"Notes"

> "Ana içerik"
"Main content"

> "Destek paneli"
"Supporting pane"

> "Video"
"Video"

> "Denetimler"
"Controls"

> "Konuşmalar"
"Conversations"

> "Bu haftanın çökmesi"
"This week's crash"

> "Ödeme istekleri"
"Payment requests"

> "2.3.0 sürümü"
"Release 2.3.0"

> "Yorumları gizle"
"Hide comments"

> "Yorum yaz"
"Write a comment"

> "Filtreleri gizle"
"Hide filters"

> "Seçilen kanalların aylara göre satışı"
"Sales of the chosen channels by month"

> "Kanallar"
"Channels"

> "Üst üste göster"
"Show stacked"

> "supportingPlace: ${scope.supportingPlace.name}"
"supportingPlace: ${scope.supportingPlace.name}"

> "isShown: ${yesNo(state.isShown)}"
"isShown: ${yesNo(state.isShown)}"

> "isShownBeside: ${yesNo(state.isShownBeside)}"
"isShownBeside: ${yesNo(state.isShownBeside)}"

> "isOpenOver: ${yesNo(state.isOpenOver)}"
"isOpenOver: ${yesNo(state.isOpenOver)}"

> "$title gizle"
"Hide $title"

> "$name: $words dp · ${PantrixTheme.window.widthClass.name}"
"$name: $words dp · ${PantrixTheme.window.widthClass.name}"

> "evet"
"yes"

> "hayır"
"no"

> "Üçüncü çeyrekte satışlar bir önceki çeyreğe göre yüzde on iki arttı. Artışın çoğu internetten geldi."
"Sales rose twelve per cent in the third quarter over the one before. Most of the rise came from the internet."

> "Mağazalardaki satış yerinde saydı; iki yeni mağazanın açılışı ekime kaldı."
"Sales in the stores stood still; two new stores open in October instead."

> "Bayi kanalında yeni sözleşmeler yürürlüğe girdi. Etkisi dördüncü çeyrekte görülecek."
"New contracts came into force in the partner channel. Their effect shows in the fourth quarter."

> "Gelecek çeyrek için hedef, internet satışlarını korurken mağazalarda yüzde beş büyümek."
"The aim for next quarter is to grow five per cent in the stores while keeping internet sales."

> "Ayşe Yılmaz"
"Ayşe Yılmaz"

> "AY"
"AY"

> "İnternet satışlarının kaynağını ayrıca gösterebilir miyiz?"
"Can we show where the internet sales came from on their own?"

> "Mert Kaya"
"Mert Kaya"

> "MK"
"MK"

> "Mağaza açılışlarının tarihi kesinleşti mi?"
"Are the dates of the store openings settled?"

> "Elif Demir"
"Elif Demir"

> "ED"
"ED"

> "Bayi sözleşmelerinin özeti ekte."
"A summary of the partner contracts is attached."

> "İnternet"
"Internet"

> "Mağazalar"
"Stores"

> "Bayiler"
"Partners"

> "Tem"
"Jul"

> "Ağu"
"Aug"

> "Eyl"
"Sep"

> "Moda Sahili"
"Moda Sahili"

> "Park"
"Park"

> "Kadıköy Çarşısı"
"Kadıköy Çarşısı"

> "Pazar"
"Market"

> "Haydarpaşa"
"Haydarpaşa"

> "Gar"
"Station"

> "Yeldeğirmeni"
"Yeldeğirmeni"

> "Mahalle"
"Neighbourhood"

> "Fenerbahçe Parkı"
"Fenerbahçe Parkı"

> // Yanda panel kendi başlığını çizer; sheet'te başlık ve kapatma düğmesi iskelenindir.
// Beside, the pane draws its own title; in the sheet the title and the close button are the scaffold's.

> // Yanda sonuçlar zaten görünür: düğme yalnızca dar yerde durur.
// Beside, the results are in view already: the button stands only in a narrow room.

> // Masaya konmuş bir katlanabilirde kat yeri pencerenin ortasındadır: örnek pencere kadar uzun olur.
// On a foldable laid on a table the fold is in the middle of the window: the example is as tall as the window.

> // Ölçüler soldan sağa yazılır: sağdan sola bir paragrafta genişlik ile yükseklik yer değiştirmiş okunurdu.
// The measures are written from left to right: in a right-to-left paragraph the width and the height would read swapped.

> // Panel kendi penceresidir: sınıfı panelin genişliğine göredir.
// The pane is its own window: its class follows the pane's width.

> Grafik ve filtreler: genişliği sürüklenir
A chart and its filters: the width is dragged

> Bir grafik ve filtreleri. Filtrelerin değeri örnekte tutulur (`channels`, `stacked`): iki panel de onu okur, grafik filtre değişince kendini çizer.
A chart and its filters. The filters' values are kept in the example (`channels`, `stacked`): both panes read them, and the chart draws itself again as a filter changes.

> `resizable = true`: geniş bir yerde panellerin arasındaki tutamacı sürükle ya da odaklayıp ok tuşlarıyla ayarla; sol ok filtreleri genişletir. Genişlik `supportingWidth`'te kalır, "Dar"a geçip dönünce de yerindedir. `style = SupportingPaneScaffoldStyle(minSupportingWidth = 240.dp)`: tutamaç filtreleri 240dp'den dar yapmaz.
`resizable = true`: in a wide room drag the handle between the panes, or focus it and adjust it with the arrow keys; the left arrow widens the filters. The width stays in `supportingWidth`, and is where it was after going to "Narrow" and back. `style = SupportingPaneScaffoldStyle(minSupportingWidth = 240.dp)`: the handle makes the filters no narrower than 240dp.

> Harita ve sonuçlar: dar yerde haritanın yerinde
A map and its results: in the map's place in a narrow room

> Bir harita ve sonuçları, `presentation = SupportingPanePresentation.Pane` ile: dar bir yerde sonuçlar sheet'te değil, haritanın yerinde açılır. Başındaki geri düğmesi, Android'in geri tuşu ya da geri hareketi ve bağlı bir klavyede Escape haritaya döndürür; geri düğmesi yalnızca o zaman durur (`supportingPlace == InPlaceOfMain`).
A map and its results, with `presentation = SupportingPanePresentation.Pane`: in a narrow room the results open in the map's place, not in a sheet. The back button at their top, Android's back button or back gesture, and Escape on a keyboard plugged in bring the map back; the back button stands only then (`supportingPlace == InPlaceOfMain`).

> Bir sonuca bas: haritadaki işareti büyür. Seçim örnekte tutulur, iki panel de onu okur.
Press a result: its mark on the map grows. The choice is kept in the example, and both panes read it.

> Yanda gizlemek ve göstermek
Hiding and showing it beside

> Durumun iki yarısı: `isShownBeside` geniş bir yerde, `isOpenOver` dar bir yerde ne gösterildiğini tutar; `isShown` o anki yerinkini okur. İkisi ayrıdır: pencere daralınca sheet kendiliğinden açılmaz.
The state's two halves: `isShownBeside` keeps what a wide room shows, `isOpenOver` what a narrow room shows; `isShown` reads the one of the room as it is. They are apart: a narrower window does not open the sheet by itself.

> "Geniş"te "Gizle"ye bas, sonra "Dar"a geç ve "Göster"e bas: sheet açılır. "Geniş"e dön: destek paneli yanda durur, `isShownBeside` yeniden "evet" olur. `rememberSupportingPaneState(initiallyShownBeside = false)` geniş bir yerde de kapalı başlatır.
In "Wide" press "Hide", then go to "Narrow" and press "Show": the sheet opens. Go back to "Wide": the supporting pane stands beside, and `isShownBeside` is "yes" again. `rememberSupportingPaneState(initiallyShownBeside = false)` starts it closed in a wide room too.

> Katlanan cihazda: kat yerinde ayrılır
On a foldable: split at the fold

> Katlanan bir cihazda iki panel kat yerinde ayrılır. Her panel kendi ölçüsünü ve pencere sınıfını yazar.
On a foldable the two panes are split at the fold. Each pane writes its own size and window class.

> "Kitap"ı seç: pencere 841dp, kat yeri dikey; ana içerik ve destek paneli kat yerinin iki yanında, kalınlığı olmayan kat yerinde buluşur. "Masa"yı seç: kat yeri yataydır, ana içerik üstte, destek paneli altta. 701dp'lik pencere düz bir telefonda tek panel olurdu; masaya konmuş bir katlanabilirde iki panel olur.
Choose "Book": the window is 841dp wide with an upright fold; the main content and the supporting pane are on each side of it and meet at the fold, which has no thickness. Choose "Table": the fold lies across, the main content above it and the supporting pane below. A window of 701dp would be one pane on a flat phone; on a foldable laid on a table it is two.

> İskele kat yerini kendi yerinde arar. "Masa"da kat yeri 841dp'lik pencerenin ortasındadır: örnek orada pencere kadar uzundur ki kat yeri onu kessin. Bir ekranda iskele zaten `Modifier.fillMaxSize()` ile bütün pencereyi alır.
The scaffold looks for the fold in its own room. In "Table" the fold is in the middle of the 841dp window: there the example is as tall as the window, so that the fold crosses it. On a screen the scaffold takes the whole window anyway, with `Modifier.fillMaxSize()`.

> Başta duran konuşmalar
Conversations at the start

> Başta duran bir destek paneli: bir sohbetin konuşmaları gibi, ana içeriğin gösterdiklerinin listesi onun başında, solda durur (`side = SupportingPaneSide.Start`). `besideFrom = WindowWidthClass.Medium` onu bir tabletin Medium penceresinde de yanda tutar; "Dar"da konuşmalar bir sheet'te açılır, geniş bir yerde baştan, yandan gelen sheet'te.
A supporting pane at the start: as a chat's conversations, the list of what the main content shows stands before it, at the left (`side = SupportingPaneSide.Start`). `besideFrom = WindowWidthClass.Medium` keeps it beside in a tablet's Medium window too; in "Narrow" the conversations open in a sheet, and in a wide room from the start, in a side sheet.

> Ekranın asıl içeriği ve onu destekleyen bir panel: belge ve yorumları, grafik ve filtreleri, harita ve sonuçları. Yer varsa yan yana durur; yoksa destek paneli ana içeriğin üstünde bir sheet'te ya da onun yerinde açılır.
A screen's main content and a pane that supports it: a document and its comments, a chart and its filters, a map and its results. Side by side where there is room; where there is not, the supporting pane opens in a sheet over the main content, or in its place.

> `PantrixSupportingPaneScaffold` kendi yerine bakar, pencereye değil. Stilin `besideFrom`'u, söylenmedikçe `Expanded`'dan itibaren, ana içerik stilin `minMainWidth`'inin altına inmeyecekse destek paneli stilin `side`'ında, söylenmedikçe sonda, 360dp genişliğinde durur; ana içerik kalanı alır. Daha dar bir yerde destek paneli kapalıdır, `show()` onu açar.
`PantrixSupportingPaneScaffold` looks at its own room, not at the window. From the style's `besideFrom` on, `Expanded` unless told, and where the main content does not fall below the style's `minMainWidth`, the supporting pane stands at the style's `side`, the end unless told, 360dp wide; the main content takes the rest. In a narrower room the supporting pane is closed, and `show()` opens it.

> Ne gösterildiğini `SupportingPaneState` tutar: `rememberSupportingPaneState()` ile hatırlanır, döndürmede ve işlem yeniden başlatılınca da kaybolmaz. `show()` ve `hide()` paneli o anki yerine göre açar ve kapatır.
What is shown is kept in a `SupportingPaneState`: remembered with `rememberSupportingPaneState()`, and not lost on a rotation or when the process starts again. `show()` and `hide()` open and close the pane for the room it is in.

> **Yanda.** Geniş bir yerde destek paneli baştan açıktır; `hide()` onu kaldırır, ana içerik bütün yeri alır. Geri uygulamanındır: iskele dokunmaz.
**Beside.** In a wide room the supporting pane is open from the start; `hide()` puts it away and the main content takes the whole room. Back is the app's: the scaffold leaves it alone.

> **Dar yerde sheet.** `presentation` varsayılanı `Sheet`: destek paneli iskelenin kendi yerinde, ana içeriğin üstünde bir sheet'te açılır. Telefonda (`Compact`) alttan gelir ve tutamacından aşağı sürüklenince kapanır; daha geniş bir yerde sondan gelir. Başlığı `supportingTitle`, yanında bir kapatma düğmesi durur; scrim'e basmak, Android'in geri tuşu ve geri hareketi, bağlı bir klavyede Escape de kapatır. Klavyenin odağı sheet'e girer, kapanınca yerine döner.
**A sheet in a narrow room.** `presentation` is `Sheet` by default: the supporting pane opens in a sheet in the scaffold's own room, over the main content. On a phone (`Compact`) it comes from the bottom and closes when dragged down by its handle; in a wider room it comes from the end. Its title is `supportingTitle`, with a close button beside it; a press on the scrim, Android's back button and back gesture, and Escape on a keyboard plugged in close it too. A keyboard's focus goes into the sheet, and back where it was as it closes.

> **Dar yerde panelin yerinde.** `SupportingPanePresentation.Pane` destek panelini ana içeriğin yerine, sondan kaydırarak getirir; geri ana içeriğe döndürür, geri hareketi sürerken panel parmakla gider.
**In the pane's place in a narrow room.** `SupportingPanePresentation.Pane` brings the supporting pane into the main content's place, sliding in from the end; back brings the main content back, and while the back gesture goes on the pane follows the finger.

> **Yer değişince.** Pencere daralınca sheet kendiliğinden açılmaz, ana içeriği örtmez. Üstte açık olan destek paneli pencere genişleyince yanda kalır.
**As the room changes.** A narrower window does not open the sheet by itself, nor cover the main content. A supporting pane open over the main content stays beside it as the window grows wider.

> **Panellere söylenen.** Her panel `SupportingPaneScope` içinde kurulur: `supportingPlace` destek panelinin nerede olduğunu (`Beside`, `Sheet`, `InPlaceOfMain`), `isSupportingShown` görünüp görünmediğini söyler. Yanda panel kendi başlığını ve gizle düğmesini çizer; sheet'te başlık iskelenindir.
**What the panes are told.** Each pane is built in a `SupportingPaneScope`: `supportingPlace` says where the supporting pane is (`Beside`, `Sheet`, `InPlaceOfMain`), `isSupportingShown` whether it is in view. Beside, the pane draws its own title and hide button; in the sheet the title is the scaffold's.

> **Genişliği değişebilir.** `resizable = true` panellerin arasına bir tutamaç koyar: sürüklenir, ok tuşlarıyla ayarlanır, ekran okuyucu değerini değiştirebilir. Genişlik `SupportingPaneState.supportingWidth`'te kalır.
**Resizable.** `resizable = true` puts a handle between the panes: it is dragged, set with the arrow keys, and a screen reader can change its value. The width stays in `SupportingPaneState.supportingWidth`.

> **Katlanan cihaz.** Kitap gibi tutulunca iki panel her genişlikte kat yerinde buluşur; masaya konunca ana içerik kat yerinin üstünde, destek paneli altında durur.
**Foldables.** Held like a book, the two panes meet at the fold at any width; laid on a table, the main content is above the fold and the supporting pane below it.

> **Her panel bir pencere.** Panelin içindeki her şey panelin genişliğini pencere olarak okur.
**Each pane a window.** Everything in a pane reads the pane's width as its window.

> **Durum korunur.** Destek paneli gizliyken ve bir yerden ötekine geçerken kompozisyonda kalır: yazılan yorum, seçilen filtre kaybolmaz.
**State is kept.** The supporting pane stays in the composition while it is hidden and as it moves from one place to another: a comment being written and a chosen filter are not lost.

> **Başta.** `side = SupportingPaneSide.Start` destek panelini ana içeriğin başına koyar: bir sohbetin konuşmaları gibi. Yan sheet'i ve yerine kayması da o yandan gelir.
**At the start.** `side = SupportingPaneSide.Start` puts the supporting pane before the main content: as a chat's conversations. Its side sheet, and its slide into the main content's place, come from that side too.

> **Okuma yönü.** Sağdan sola bir dilde sondaki destek paneli soldadır, baştaki sağdadır.
**Reading direction.** In a language read from right to left, a supporting pane at the end is at the left, and one at the start at the right.
