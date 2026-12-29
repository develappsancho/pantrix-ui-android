# samples/AdaptiveTwoPaneSamples.kt

> Liste ve açılan, yan yana
A list and what is opened, side by side

> Bir gelen kutusu ve açılan ileti, yan yana: liste 300 dp, ileti geri kalanı. Bir iletiye bas: yanındaki panel onu gösterir.
An inbox and the message opened, side by side: the list 300 dp, the message the rest. Press a message: the pane beside it shows it.

> Karttaki pencere seçicisinden "Kitap"ı seç: kat yeri ortadadır ve paneller tam orada ayrılır. Liste artık 300 dp değil, kat yerine kadardır; paneller kalınlığı olmayan kat yerinde buluşur. Örneğin üstündeki kesik çizgi kat yerinin yeridir. Öteki pencerelerde liste 300 dp'dir ve aralarında düzenin sütun arası durur. "Dar"da iletiye yer kalmaz: bir sonraki örnek orada tek panel gösterir.
Pick "Book" in the card's window selector: the fold is in the middle and the panes part exactly there. The list is no longer 300 dp but reaches the fold; the panes meet at the fold, which has no thickness. The dashed line over the example is where the fold is. In the other windows the list is 300 dp and the layout's gutter stands between them. In "Narrow" there is no room left for the message: the next example shows one pane there.

> "paneCount(): $panes"
"paneCount(): $panes"

> "Yan yana"
"Side by side"

> "Alt alta"
"One above the other"

> "Soldan sağa"
"Left to right"

> "Sağdan sola"
"Right to left"

> "Birinci"
"First"

> "İkinci"
"Second"

> "Metin"
"Text"

> "Ağaç"
"Tree"

> "Bu çubuğu kesen bir kat yeri yok"
"No fold crosses this bar"

> "Kat yeri çubuğun $place dp'sinde, ${fold.orientation.name}"
"The fold is at $place dp of the bar, ${fold.orientation.name}"

> "Sol sayfa"
"Left page"

> "Sağ sayfa"
"Right page"

> "${window.widthClass.name} genişlik · paneCount(): ${window.paneCount()} · "
"${window.widthClass.name} width · paneCount(): ${window.paneCount()} · "

> "isBook: ${if (window.posture.isBook) "evet" else "hayır"}"
"isBook: ${if (window.posture.isBook) "yes" else "no"}"

> "Gelen kutusu"
"Inbox"

> "Okumak için bir ileti seç"
"Pick a message to read"

> "10 sn geri"
"Back 10 s"

> "Duraklat"
"Pause"

> "Oynat"
"Play"

> "10 sn ileri"
"Forward 10 s"

> "$words dp"
"$words dp"

> "Elif Kaya"
"Elif Kaya"

> "Yarınki toplantı"
"Tomorrow's meeting"

> "Toplantıyı saat 10'a aldım. Sunumu bir gün önce paylaşır mısın?"
"I moved the meeting to 10 o'clock. Could you share the slides a day before?"

> "Can Demir"
"Can Demir"

> "Sürüm notları"
"Release notes"

> "1.4 sürümünün notlarını ekledim. Eksik gördüğün bir şey olursa yaz."
"I added the notes for release 1.4. Write if you see anything missing."

> "Ayşe Yılmaz"
"Ayşe Yılmaz"

> "Tasarım incelemesi"
"Design review"

> "Yeni ayarlar ekranının taslakları hazır; perşembe bakalım mı?"
"The drafts of the new settings screen are ready; shall we look on Thursday?"

> "Mert Şahin"
"Mert Şahin"

> "Fatura"
"Invoice"

> "Ekim faturası ektedir. Ödeme ayın 30'una kadar yapılabilir."
"The October invoice is attached. It can be paid until the 30th."

> "Zeynep Arslan"
"Zeynep Arslan"

> "Test sonuçları"
"Test results"

> "Gece çalışan testlerin hepsi geçti; tablet ekranında bir uyarı var."
"All the nightly tests passed; there is a warning on the tablet screen."

> "Deniz Aydın"
"Deniz Aydın"

> "Öğle yemeği"
"Lunch"

> "Cuma günü ekipçe dışarıda yiyelim mi? Yer önerisi olan yazsın."
"Shall we eat out as a team on Friday? Anyone with a place in mind, write."

> "Burak Çelik"
"Burak Çelik"

> "Erişilebilirlik"
"Accessibility"

> "Ekran okuyucuyla bütün akışı denedim; iki düğmenin adı eksik."
"I tried the whole flow with a screen reader; two buttons have no name."

> "Selin Koç"
"Selin Koç"

> "Yeni katılan"
"New joiner"

> "Pazartesi ekibe yeni bir geliştirici katılıyor; ilk haftayı planlayalım."
"A new developer joins the team on Monday; let's plan their first week."

> "Emre Öztürk"
"Emre Öztürk"

> "Sunucu bakımı"
"Server maintenance"

> "Cumartesi gece 02:00 ile 04:00 arasında sunucular bakımda olacak."
"The servers will be under maintenance on Saturday night from 02:00 to 04:00."

> "Ece Polat"
"Ece Polat"

> "Kullanıcı görüşmeleri"
"User interviews"

> "Bu hafta beş kullanıcıyla konuştum; notlar paylaşılan klasörde."
"I talked to five users this week; the notes are in the shared folder."

> "Yarı yarıya"
"Half and half"

> "%30"
"30%"

> "200 dp"
"200 dp"

> "Kes"
"Cut"

> "Kopyala"
"Copy"

> "Yapıştır"
"Paste"

> "Sil"
"Delete"

> // Tek panelde açık bir ileti listenin yerini alır; liste kapanınca da kaydırma yeri durur.
// In one pane an open message takes the list's place; the list's scroll position stays while it is gone.

> // Tek ekranlı bir katlanabilirin kat yeri bir çizgidir: başı ve sonu aynı yerdedir.
// The fold of a foldable with one screen is a line: its start and its end are at the same place.

> // Ölçüler soldan sağa yazılır: sağdan sola bir paragrafta genişlik ile yükseklik yer değiştirmiş okunurdu.
// The sizes are written left to right: in a right-to-left paragraph the width and the height would read swapped.

> // Kat yeri yok: hepsi ortada.
// No fold: all of them in the middle.

> // Kat yeri var: yarısı kat yerinin önünde ona dayalı, yarısı arkasında. Kat yeri ekranda olduğu yerde
// A fold: half of them before the fold, against it, half after it. The fold stays where it is on the screen,

> // durduğu için düğmeler ekrandaki yerlerine, soldan sağa konur; sırayı yazı yönü verir.
// so the buttons are put where they go on the screen, from left to right; the reading direction gives the order.

> Bir panel ya da iki: paneCount
One pane or two: paneCount

> Kaç panel gösterileceğini pencere söyler: `PantrixTheme.window.paneCount()`. İki panele yer varsa liste ve ileti yan yana durur. Yoksa biri görünür: önce liste, bir iletiye basınca ileti, "Gelen kutusu" düğmesiyle yine liste.
The window says how many panes to show: `PantrixTheme.window.paneCount()`. Where there is room for two, the list and the message stand side by side. Where there is not, one shows: the list first, the message once one is pressed, and the list again with the "Inbox" button.

> Panel sayısı değişince liste başka bir yerden çağrılır ve yeniden kurulur. Kaydırma yeri yine kaybolmaz: onu liste değil örnek hatırlar, `rememberScrollState()`, ve listeye verir. Listeyi kaydır, bir iletiyi aç, sonra karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç: açılan ileti de listenin yeri de kalır.
When the pane count changes, the list is called from another place and composed again. Its scroll position is not lost: the example remembers it, not the list, `rememberScrollState()`, and hands it to the list. Scroll the list, open a message, then switch between "Narrow" and "Wide" in the card's window selector: the opened message and the list's place both stay.

> "Dar" ve "Orta" bir panel, "Kısa", "Geniş" ve "Kitap" iki panel yazar. "Kitap"ın 841 dp'si zaten `Expanded`'dır; daha dar bir katlanabilir de kitap gibi tutulunca iki panel alır. "Masa"da kat yeri yataydır ve yan yana iki paneli ayırmaz: 701 dp'lik pencere `Medium`'dur ve tek panel gösterir.
"Narrow" and "Medium" say one pane, "Short", "Wide" and "Book" two. The 841 dp of "Book" is `Expanded` anyway; a narrower foldable held like a book takes two panes as well. In "Table" the fold lies across and does not part panes side by side: the 701 dp window is `Medium` and shows one pane.

> Masada: üstte video, altta kontroller
On a table: the video above, the controls below

> Masaya konan bir katlanabilir için: üstte bakılan, altta kontroller. `TwoPaneOrientation.Stacked` birinci paneli üste koyar; burada üstteki yerin %60'ını alır.
For a foldable put on a table: what is looked at above, the controls below. `TwoPaneOrientation.Stacked` puts the first pane above; here the upper one takes 60% of the room.

> Karttaki pencere seçicisinden "Masa"yı seç: pencere 701 × 841 dp'dir ve kat yeri ortasında yatay durur. Düzen masa duruşunda pencerenin bütün yüksekliğini alır, `byPosture(flat = 360.dp, tabletop = window.size.height)`, ve paneller tam kat yerinde ayrılır: video üst yarıda, kontroller alt yarıda. Öteki pencerelerde düzen 360 dp yüksekliğindedir ve payla bölünür. "Kitap"ta kat yeri dikeydir, alt alta iki paneli ayırmaz: pay geçer.
Pick "Table" in the card's window selector: the window is 701 × 841 dp and the fold lies across its middle. In the tabletop posture the layout takes the window's whole height, `byPosture(flat = 360.dp, tabletop = window.size.height)`, and the panes part exactly at the fold: the video in the upper half, the controls in the lower. In the other windows the layout is 360 dp tall and is split by the share. In "Book" the fold is upright and does not part panes one above the other: the share holds.

> Pay, sabit boyut, yön ve okuma yönü
Share, size of its own, orientation and reading direction

> Panellerin ölçüsü ve yönü. Seçicilerle birincinin payını, panellerin yönünü ve okuma yönünü değiştir: her panel kendi boyutunu yazar.
The panes' size and orientation. With the selectors, change the first pane's share, the way the panes stand and the reading direction: each pane writes its own size.

> **Pay.** `PaneSize.Fraction(0.3f)` birinciye, aradaki boşluk düşüldükten sonra kalan yerin %30'unu verir.
**Share.** `PaneSize.Fraction(0.3f)` gives the first pane 30% of the room left once the gap is taken out.

> **Sabit.** `PaneSize.Fixed(200.dp)` birinciye 200 dp verir; yer bundan darsa birinci bütün yeri alır.
**Fixed.** `PaneSize.Fixed(200.dp)` gives the first pane 200 dp; where the room is narrower, the first takes all of it.

> **Alt alta.** `TwoPaneOrientation.Stacked`'da pay ve sabit boyut yüksekliğe uygulanır.
**One above the other.** With `TwoPaneOrientation.Stacked` the share and the fixed size are of the height.

> **Sağdan sola.** Yan yana iki panelde birinci sağa geçer; alt alta ikisi yerinde kalır. Uygulama okuma yönünü dilinden alır; burada `LocalLayoutDirection` ile yalnızca bu iki panele verildi.
**Right to left.** Side by side, the first pane goes to the right; one above the other, both stay where they are. An app takes its reading direction from its language; here it was given to these two panes alone with `LocalLayoutDirection`.

> Sürüklenen ayırıcı: üstte metin, altta ağaç
A handle to drag: the text above, the tree below

> Sürüklenen bir ayırıcı: metin üstte, ağaç altta, aralarında bir tutamak. Tutamağı sürükle ya da bağlı bir klavyede ona Tab'la gelip yukarı ve aşağı oklarına bas: üstteki panel uzar ya da kısalır, her panel kendi boyutunu yazar. Home ve End üstteki paneli en kısa ve en uzun hâline götürür; hiçbir panel 120 dp'den kısa olmaz.
A handle to drag: the text above, the tree below, and a handle between them. Drag the handle, or on a keyboard plugged in come to it with Tab and press the up and down arrows: the pane above grows taller or shorter, and each pane writes its own size. Home and End take the pane above to its shortest and its tallest; no pane is shorter than 120 dp.

> Tutamak `onFirstSizeChange` verilince gelir. Pay bir pay olarak bildirilir; uygulama onu tutar ve `firstSize`'a geri verir, paneller ancak o zaman yer değiştirir. Ekran okuyucu tutamağı "Bölme boyutu" adıyla ve üstteki panelin yerdeki payıyla okur, payı kendisi de değiştirebilir. Bir kat yeri yeri ikiye ayırıyorsa tutamak yoktur: panelleri kat yeri dizer.
The handle comes with `onFirstSizeChange`. A share is reported as a share; the app keeps it and gives it back as `firstSize`, and only then do the panes move. A screen reader reads the handle by the name "Pane size" with the share of the room the pane above has, and can change the share itself. Where a fold divides the room there is no handle: the fold places the panes.

> Çubuk burada `PaneHandleColors` ile kendi renklerindedir: dururken güçlü kenar çizgisinin, üstüne gelinince ve sürüklenirken birincil rengin. Verilmeyen renk, odaktaki gibi, temanınkidir.
Here the bar is in colours of its own, by `PaneHandleColors`: the strong border's at rest, the primary colour under the pointer and in a drag. A colour left out, as the focused one, is the theme's.

> Kendi düzenin: rememberFoldsInNode
Your own layout: rememberFoldsInNode

> Kat yerine göre dizilen kendi düzenini yazmak için: `rememberFoldsInNode()` kat yerlerini bir düğümün kendi koordinatlarında, pikselle verir. `modifier`'ını düğüme koy ve ölçerken `folds`'u oku: düğüm yer değiştirdikçe, pencere değiştikçe ve cihaz katlandıkça düzen yeniden ölçülür. Düğümü kesmeyen kat yeri listede yoktur.
To write a layout of your own that is laid out by the fold: `rememberFoldsInNode()` gives the folds in a node's own coordinates, in pixels. Put its `modifier` on the node and read `folds` as you measure: as the node moves, the window changes and the device is folded, the layout is measured again. A fold that does not cross the node is not in the list.

> Buradaki araç çubuğu düğmelerini ortaya dizer. Dikey bir kat yeri onu kesiyorsa düğmelerin yarısı kat yerinin önüne, yarısı arkasına geçer: hiçbir düğme kat yerine düşmez. Karttaki pencere seçicisinden "Kitap"ı seç: düğmeler kat yerinin iki yanına ayrılır ve alttaki satır kat yerinin çubuktaki yerini yazar.
The toolbar here lines its buttons up in the middle. Where an upright fold crosses it, half of the buttons go before the fold and half after it: no button falls on the fold. Pick "Book" in the card's window selector: the buttons part on both sides of the fold, and the line below says where the fold is in the bar.

> Önizlemede katlanan bir pencere
A window that folds, in a preview

> Bir önizlemede ya da bir testte katlanan bir pencere: `PantrixWindowFrame` bir kutuyu kendi başına pencere yapar. İçindekiler `PantrixTheme.window` ile ona verilen pencereyi okur, kat yerini de kutunun köşesinden ölçer. Burada 280 × 160 dp'lik, ortasında kitap gibi yarı açık bir kat yeri olan bir pencere kuruldu: içindeki iki panel tam kat yerinde ayrılır ve dar pencere kitap duruşunda iki panel yazar.
A window that folds, in a preview or a test: `PantrixWindowFrame` makes a box a window of its own. What it holds reads the window it is given with `PantrixTheme.window` and measures the fold from the box's corner. Here a window of 280 × 160 dp was made, with a fold held half open like a book in its middle: the two panes in it part exactly at the fold, and the narrow window says two panes in the book posture.

> Kat yerinin yeri pikselledir. `WindowFold`'un `bounds`'u kat yerinin kendisidir: katlanan bir telefonda kalınlığı olmayan bir çizgi, iki ekranlı bir cihazda ekranı örten menteşe. Dokunulanlar onun dışında kalır.
Where the fold is, is in pixels. The `bounds` of a `WindowFold` are the fold itself: on a phone that folds, a line with no thickness; on a device with two screens, the hinge that covers the screen. What is touched stays outside it.

> İki paneli bir arada yan yana ya da alt alta dizen `PantrixTwoPane`, ve bir düzenin kaç panel göstereceğini, katlanan bir cihazın kat yerinin nerede olduğunu söyleyen yardımcılar.
`PantrixTwoPane`, which lays two panes side by side or one above the other, and the helpers that say how many panes a layout shows and where the fold of a device that folds is.

> Geniş bir pencerede yan yana duran çoğu zaman iki şeydir: bir liste ve seçileni, bir belge ve özellikleri, bir video ve kontrolleri. `PantrixTwoPane` ikisini aynı yere dizer: birinciye verilen payı ya da genişliği verir, aralarına düzenin sütun arasını koyar. Katlanan bir cihazda kat yeri yeri ikiye ayırıyorsa paneller tam orada buluşur: biri kat yerinin bir yanında, öteki öbür yanında; hiçbir şey kat yerinin üstüne düşmez.
What stands side by side in a wide window is most often two things: a list and what is chosen in it, a document and its properties, a video and its controls. `PantrixTwoPane` lays the two out in one room: it gives the first the share or the width it is given, and puts the layout's gutter between them. On a device that folds, where the fold divides the room, the panes meet exactly there: one on one side of the fold, the other on the other side; nothing falls on the fold.

> **Yan yana ya da alt alta.** `TwoPaneOrientation.SideBySide` birinci paneli başa, ikinciyi sona koyar; `TwoPaneOrientation.Stacked` birinciyi üste, ikinciyi alta.
**Side by side or one above the other.** `TwoPaneOrientation.SideBySide` puts the first pane at the start and the second at the end; `TwoPaneOrientation.Stacked` the first above and the second below.

> **Pay ya da sabit boyut.** `PaneSize.Fraction(0.4f)` birinciye yerin %40'ını, `PaneSize.Fixed(320.dp)` 320 dp verir; ikinci geri kalanı alır. Aradaki boşluk `gap`'tir, varsayılanı `PantrixTheme.layout.gutter`.
**Share or size of its own.** `PaneSize.Fraction(0.4f)` gives the first pane 40% of the room, `PaneSize.Fixed(320.dp)` 320 dp; the second takes the rest. The gap between them is `gap`, `PantrixTheme.layout.gutter` by default.

> **Sürüklenen ayırıcı.** `onFirstSizeChange` verilince aradaki boşlukta bir tutamak durur: parmak, işaretçi ve klavye birinci paneli onunla büyütür ve küçültür. Boyut, `firstSize` hangi türle verildiyse o türle bildirilir; uygulama onu tutar ve geri verir. Tutamağın çubuğu `PaneHandleColors` ile kendi renklerini alır.
**A handle to drag.** With `onFirstSizeChange` a handle stands in the gap between the panes: a finger, a pointer and a keyboard make the first pane larger and smaller by it. The size is reported in the kind `firstSize` is given in; the app keeps it and gives it back. The handle's bar takes colours of its own with `PaneHandleColors`.

> **Kenarlara taşan şerit.** Parmağın tutamağı tuttuğu şerit boşluktan genişse bölmelerin kenarına taşar. Oradaki bir dokunuş alttaki bölmeye gider; tutamağı yalnızca ayırıcının yönünde giden bir sürükleme taşır, aynı yönde kayan bir bölmenin üstünde bile. Fare şeritteyken yalnızca tutamağındır.
**A strip over the edges.** Where the strip a finger catches the handle by is wider than the gap, it lies over the panes' edges. A touch there goes to the pane under it; only a drag along the split moves the handle, over a pane that scrolls the same way too. A mouse on the strip is the handle's alone.

> **Kat yerinde buluşur.** Kitap gibi tutulan bir katlanabilirde dikey kat yeri yan yana iki paneli, masaya konunca yatay kat yeri alt alta iki paneli ayırır. O zaman pay da boşluk da geçmez: bölünme kat yerindedir, aradaki boşluk kat yerinin kendisidir, `WindowFold.bounds`: tek ekranlı bir katlanabilirde kalınlığı olmayan bir çizgi, iki ekranlı bir cihazda menteşenin genişliği.
**They meet at the fold.** On a foldable held like a book, the upright fold parts panes side by side; put on a table, the fold lying across parts panes one above the other. Then neither the share nor the gap holds: the split is at the fold, and the gap is the fold itself, `WindowFold.bounds`: a line with no thickness on a foldable with one screen, the width of the hinge on a device with two.

> **Okuma yönü.** Sağdan sola okunan bir dilde yan yana iki panelin birincisi sağdadır. Kat yeri ekranda olduğu yerde kalır; birinci panel onun baş tarafındadır.
**Reading direction.** In a language read from right to left, the first of two panes side by side is on the right. The fold stays where it is on the screen; the first pane is on its start side.

> **Kaç panel.** `PantrixTheme.window.paneCount()` pencerenin kaç panele yer verdiğini söyler: `Compact` ve `Medium` bir, `Expanded`'dan itibaren iki, `paneCount(maxPanes = 3)` ile sorulursa `Large`'dan itibaren üç; kitap gibi tutulan bir katlanabilirde her genişlikte en az iki. `PantrixTwoPane` hep ikisini çizer; birini ne zaman göstereceğine düzen karar verir.
**How many panes.** `PantrixTheme.window.paneCount()` says how many panes the window has room for: one in `Compact` and `Medium`, two from `Expanded` on, and three from `Large` on where it is asked as `paneCount(maxPanes = 3)`; on a foldable held like a book, at least two at any width. `PantrixTwoPane` always draws both; when to show one is the layout's decision.

> **Panelin penceresi.** Bir panelin içindekiler paneli kendi penceresi sayar: `PantrixTheme.window` orada panelin genişliğini ve sınıfını verir. Dar bir paneldeki liste bir telefondaymış gibi dizilir.
**A pane's window.** What a pane holds takes the pane for its window: `PantrixTheme.window` gives the pane's width and class there. A list in a narrow pane lays itself out as on a phone.

> **Kendi düzenin.** `rememberFoldsInNode()` kat yerlerini bir düğümün kendi koordinatlarında verir: kat yerine göre dizilen kendi düzenini yazan, onun `modifier`'ını düğüme koyar ve ölçerken `folds`'u okur.
**Your own layout.** `rememberFoldsInNode()` gives the folds in a node's own coordinates: whoever writes a layout of their own laid out by the fold puts its `modifier` on the node and reads `folds` as they measure.

> **Önizleme ve test.** `PantrixWindowFrame` bir kutuyu kendi başına bir pencere yapar: içindekilere verilen pencereyi söyler, kat yerini o kutunun köşesinden ölçer. Bu sayfadaki kartların "Kitap" ve "Masa" pencereleri böyle çizilir.
**Preview and test.** `PantrixWindowFrame` makes a box a window of its own: it tells what it holds the window it is given, and measures its fold from the box's corner. The "Book" and "Table" windows of this page's cards are drawn so.

> **Nereden okunur.** Kat yeri Jetpack WindowManager'dan okunur, cihaz katlandıkça, açıldıkça ve çevrildikçe. Katlanmayan cihazlarda pencere düzdür; paneller payla bölünür.
**Where it is read from.** The fold is read from Jetpack WindowManager, as the device folds, opens and turns. On devices that do not fold the window is flat; the panes are split by the share.
