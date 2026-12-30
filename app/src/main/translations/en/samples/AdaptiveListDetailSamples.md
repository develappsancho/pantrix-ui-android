# samples/AdaptiveListDetailSamples.kt

> Gelen kutusu
Inbox

> En sık kullanılan biçim: bir ileti listesi ve açılan ileti. Liste bir iletiyi `inbox.select(id)` ile açar; ayrıntıya açılan iletinin anahtarı verilir.
The most common shape: a list of messages and the message opened. The list opens a message with `inbox.select(id)`; the detail is given the key of the message opened.

> Karttaki pencere seçicisinden "Dar"ı seç ve bir iletiye bas: ileti listenin yerini alır. Başındaki geri düğmesi, Android'in geri tuşu ya da geri hareketi ve bağlı bir klavyede Escape listeye döndürür. Geri düğmesi yalnızca tek panelde durur: ayrıntı onu `isSinglePane`'e bakarak gösterir. `listTitle` ile `detailTitle` panelleri ekran okuyucuya tanıtır: TalkBack ileti açılınca konusunu, listeye dönülünce "Gelen kutusu"nu söyler.
Pick "Narrow" in the card's window selector and press a message: the message takes the list's place. The back button at its top, Android's back button or back gesture, and Escape on a keyboard plugged in bring the list back. The back button stands only in one pane: the detail shows it by `isSinglePane`. `listTitle` and `detailTitle` introduce the panes to a screen reader: TalkBack says the message's subject as it opens, and "Inbox" as the list comes back.

> "Kısa", "Geniş" ya da "Kitap"ı seç: liste ve ileti yan yana durur, açık bir ileti yokken sağda `emptyDetail` görünür. Bir iletiyi açıp "Dar" ile "Geniş" arasında geç: açılan ileti de listenin kaydırma yeri de kalır.
Pick "Short", "Wide" or "Book": the list and the message stand side by side, and while no message is open `emptyDetail` shows on the right. Open a message and switch between "Narrow" and "Wide": the message opened and the list's scroll are both kept.

> "Okumak için bir ileti seç"
"Pick a message to read"

> "Gelen kutusu"
"Inbox"

> "Bir kişi seç"
"Pick a contact"

> "Kişiler"
"Contacts"

> "Geçmiş"
"History"

> "${section.options.size} ayar"
"${section.options.size} settings"

> "Geçmişi kapat"
"Close the history"

> "${folder.files.size} dosya"
"${folder.files.size} files"

> "Listenin genişliği: ${listWidth.value.roundToInt()} dp"
"List width: ${listWidth.value.roundToInt()} dp"

> "Listenin genişliği: stilinki"
"List width: the style's"

> "Varsayılana dön"
"Back to the default"

> "paneCount: ${scope.paneCount} · isSinglePane: ${if (scope.isSinglePane) "evet" else "hayır"}"
"paneCount: ${scope.paneCount} · isSinglePane: ${if (scope.isSinglePane) "yes" else "no"}"

> "Liste"
"List"

> "Ayrıntı"
"Detail"

> "$name: $words dp · ${PantrixTheme.window.widthClass.name}"
"$name: $words dp · ${PantrixTheme.window.widthClass.name}"

> "Elif Kaya"
"Elif Kaya"

> "Yarınki toplantı"
"Tomorrow's meeting"

> "Toplantıyı saat 10'a aldım. Sunumu bir gün önce paylaşır mısın?"
"I moved the meeting to 10. Could you share the slides a day before?"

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

> "Gece çalışan testlerin hepsi geçti; tablette bir uyarı var."
"The nightly tests all passed; there is one warning on the tablet."

> "Deniz Aydın"
"Deniz Aydın"

> "Öğle yemeği"
"Lunch"

> "Cuma günü ekipçe dışarıda yiyelim mi? Yer önerisi olan yazsın."
"Shall the team eat out on Friday? Whoever has a place in mind, write."

> "Burak Çelik"
"Burak Çelik"

> "Erişilebilirlik"
"Accessibility"

> "Ekran okuyucuyla bütün akışı denedim; iki düğmenin adı eksik."
"I went through the whole flow with a screen reader; two buttons have no name."

> "Selin Koç"
"Selin Koç"

> "Yeni katılan"
"New joiner"

> "Pazartesi ekibe yeni biri katılıyor; ilk haftayı planlayalım."
"Someone joins the team on Monday; let's plan the first week."

> "Genel"
"General"

> "Açılışta son sayfayı göster"
"Show the last page on start"

> "Güncellemeleri kendisi kursun"
"Install updates by itself"

> "Bildirimler"
"Notifications"

> "Yeni iletiler"
"New messages"

> "Takvim hatırlatmaları"
"Calendar reminders"

> "Sesli uyarı"
"Sound alert"

> "Gizlilik"
"Privacy"

> "Kullanım verisi gönder"
"Send usage data"

> "Konumu paylaş"
"Share location"

> "Görünüm"
"Appearance"

> "Koyu tema"
"Dark theme"

> "Daha az hareket"
"Less motion"

> "Büyük yazı"
"Large text"

> "EK"
"EK"

> "Ürün yöneticisi"
"Product manager"

> "elif@example.com"
"elif@example.com"

> "Dün: yol haritası toplantısı"
"Yesterday: road map meeting"

> "Pazartesi: sürüm planı gönderildi"
"Monday: release plan sent"

> "Geçen hafta: kullanıcı görüşmesi"
"Last week: user interview"

> "CD"
"CD"

> "Geliştirici"
"Developer"

> "can@example.com"
"can@example.com"

> "Bugün: kod incelemesi"
"Today: code review"

> "Dün: hata kaydı kapatıldı"
"Yesterday: bug report closed"

> "AY"
"AY"

> "Tasarımcı"
"Designer"

> "ayse@example.com"
"ayse@example.com"

> "Bugün: ayarlar ekranının taslağı"
"Today: draft of the settings screen"

> "Salı: renk paleti onaylandı"
"Tuesday: colour palette approved"

> "Geçen ay: tasarım sistemi"
"Last month: design system"

> "MŞ"
"MŞ"

> "Muhasebe"
"Accounting"

> "mert@example.com"
"mert@example.com"

> "Bu ay: ekim faturası"
"This month: the October invoice"

> "Geçen ay: bütçe raporu"
"Last month: budget report"

> "Belgeler"
"Documents"

> "Sözleşme.pdf"
"Contract.pdf"

> "Toplantı notları.txt"
"Meeting notes.txt"

> "Bütçe 2026.xlsx"
"Budget 2026.xlsx"

> "Fotoğraflar"
"Photos"

> "Tatil 01.jpg"
"Holiday 01.jpg"

> "Tatil 02.jpg"
"Holiday 02.jpg"

> "Ekip fotoğrafı.png"
"Team photo.png"

> "Logo.svg"
"Logo.svg"

> "Müzik"
"Music"

> "Çalma listesi.m3u"
"Playlist.m3u"

> "Podcast bölümü.mp3"
"Podcast episode.mp3"

> "İndirilenler"
"Downloads"

> "Kurulum.apk"
"Installer.apk"

> "Rapor taslağı.docx"
"Report draft.docx"

> "Alışveriş listesi"
"Shopping list"

> "Kitap önerileri"
"Book suggestions"

> "Tatil planı"
"Holiday plan"

> "Toplantı notları"
"Meeting notes"

> // Tek panelde ileti listenin yerindedir: geri düğmesi yalnızca o zaman durur.
// In one pane the message stands in the list's place: the back button stands only then.

> // İki panelde boş ayrıntı yerine ilk bölüm açılır. Tek panelde boş ayrıntı gösterilmez: liste kalır.
// In two panes the first section opens instead of an empty detail. In one pane the empty detail is never shown: the list stays.

> // Sheet'te başlık ve kapatma düğmesi sheet'indir.
// In a sheet the title and the close button are the sheet's.

> // Ölçüler soldan sağa yazılır: sağdan sola bir paragrafta genişlik ile yükseklik yer değiştirmiş okunurdu.
// The sizes are written from left to right: in a right-to-left paragraph the width and the height would read swapped.

> // Panel kendi penceresidir: sınıfı panelin genişliğine göredir, pencereninkine değil.
// A pane is a window of its own: its class follows the pane's width, not the window's.

> Ayarlar: iki panelde ilk bölüm açık
Settings: the first section open in two panes

> Ayarlar ekranı: solda bölümler, sağda seçilen bölümün ayarları. İki panelde boş bir ayrıntı yerine ilk bölüm açık durur; tek panelde ise önce bölümlerin listesi görünür.
A settings screen: the sections on the left, the settings of the one chosen on the right. In two panes the first section stands open instead of an empty detail; in one pane the list of sections shows first.

> Bunun için `emptyDetail` bir şey çizmez, ilk bölümü açar: `LaunchedEffect(Unit) { settings.select(...) }`. Boş ayrıntı yalnızca iki panelde gösterildiği için bu tek panelde hiç çalışmaz.
For that `emptyDetail` draws nothing and opens the first section: `LaunchedEffect(Unit) { settings.select(...) }`. The empty detail is shown only in two panes, so in one pane this never runs.

> Ayarların değerleri ayrıntıda değil, örnekte tutulur: `values`. Her bölüm açıldığında yeniden kurulur; değerleri ayrıntının içinde hatırlansaydı başka bir bölüme geçip dönünce kaybolurdu. "Dar"da bir anahtarı değiştir, geri dön, bölümü yeniden aç: değer yerindedir.
The settings' values are kept by the example, not by the detail: `values`. Each section is composed anew as it opens; values remembered inside the detail would be lost on going to another section and back. In "Narrow" change a switch, go back, open the section again: the value is where it was.

> Kişiler ve yanlarında geçmişleri
Contacts, with their history beside them

> Bir kişinin yanında üçüncü bir panel: geçmişi. Ayrıntıdaki "Geçmiş" düğmesi `contacts.showExtra()` ile onu açar.
A third pane beside a contact: their history. The "History" button in the detail opens it with `contacts.showExtra()`.

> "Geniş"i seç: üç panele yer vardır ve geçmiş ayrıntının yanında, sonda durur; başlığı ve kapatma düğmesi kendi içindedir. "Kısa"yı seç: iki panele yer vardır, geçmiş iskelenin içinde, ayrıntının üstüne sondan açılan bir sheet'te görünür. Sheet'in başlığı `extraTitle`'dır ve kapatma düğmesi sheet'indir; panel kendi başlığını bu yüzden `isExtraInSheet`'e bakarak göstermez. Scrim'e basmak, geri tuşu ve Escape sheet'i kapatır. "Dar"da da sheet'te açılır.
Pick "Wide": there is room for three panes, and the history stands beside the detail, at the end, with its title and close button inside it. Pick "Short": there is room for two, and the history shows in a sheet that slides in from the end over the detail, inside the scaffold. The sheet's title is `extraTitle` and the close button is the sheet's, so the pane leaves its own title out by `isExtraInSheet`. A press on the scrim, the back button and Escape close the sheet. In "Narrow" it opens in the sheet too.

> Sheet açıkken geçmişi kaydır, sonra "Geniş"e geç: geçmiş ayrıntının yanına geçer ve kaydırma yeri kalır. Panel iki yerde de aynı kompozisyondur.
With the sheet open, scroll the history, then switch to "Wide": the history moves beside the detail and its scroll stays. The pane is one composition in both places.

> Bir kişiden ötekine geçince geçmiş o kişinin olur; listeye dönülünce, `back()`, geçmiş de kapanır.
Going from one contact to another makes the history the other's; going back to the list, `back()`, closes the history too.

> Dosyalar: listenin genişliği sürüklenir
Files: the list's width is dragged

> Listenin genişliği kullanıcının elinde: `resizable = true` panellerin arasına bir tutamaç koyar. Parmakla ya da fareyle sürükle; bağlı bir klavyede Tab ile tutamaca gel, ok tuşları 16 dp'lik adımlarla, Home ve End en dar ve en geniş hâline götürür. Ekran okuyucu tutamacı "Liste genişliği" diye okur ve değerini değiştirebilir.
The list's width is the reader's: `resizable = true` puts a handle between the panes. Drag it with a finger or a mouse; on a keyboard plugged in come to the handle with Tab, and the arrow keys move it in steps of 16 dp, Home and End to its narrowest and widest. A screen reader reads the handle as "List width" and can change its value.

> Genişlik `files.listWidth`'te durur; ayrıntıdaki satır onu yazar, "Varsayılana dön" `Dp.Unspecified` ile stilin genişliğine döndürür. Stil burada liste için 280 dp ve en az 200 dp ister: `ListDetailScaffoldStyle(listWidth = 280.dp, minListWidth = 200.dp)`. Liste, ayrıntıya en az 320 dp bırakacak kadar genişleyebilir.
The width is kept in `files.listWidth`; the line in the detail writes it, and "Back to the default" returns it to the style's with `Dp.Unspecified`. The style here asks for a list of 280 dp, and 200 dp at the least: `ListDetailScaffoldStyle(listWidth = 280.dp, minListWidth = 200.dp)`. The list can grow as wide as leaves the detail 320 dp.

> Tutamaç yalnızca iki panelde durur: "Kısa" ya da "Geniş"i seç.
The handle stands only in two panes: pick "Short" or "Wide".

> Katlanan cihazda: kat yerinde buluşur
On a foldable: they meet at the fold

> Katlanan bir cihazda liste ve ayrıntı kat yerinde buluşur. Her panel kendi ölçüsünü ve kendi pencere sınıfını yazar; üstündeki satır ona söyleneni gösterir. Panel kendi penceresidir: "Kitap"ta pencere `Expanded`'dır ama 420 dp'lik iki panelin her biri `Compact` okur.
On a foldable the list and the detail meet at the fold. Each pane writes its own size and its own window class; the line above it shows what it is told. A pane is a window of its own: in "Book" the window is `Expanded`, but each of the two 420 dp panes reads `Compact`.

> "Kitap"ı seç: 841 dp'lik pencere zaten iki panellik genişliktedir, ama liste 360 dp değil, kat yerine kadardır. Kat yeri kalınlığı olmayan bir çizgidir ve paneller onda buluşur; hiçbir şey kat yerinin üstüne düşmez. Daha dar bir katlanabilir de kitap gibi tutulunca iki panel alır. Tutamaç yoktur: panelleri kat yeri yerleştirir.
Pick "Book": the 841 dp window is wide enough for two panes anyway, but the list is not 360 dp: it reaches the fold. The fold is a line with no thickness and the panes meet at it; nothing falls on the fold. A narrower foldable held like a book takes two panes too. There is no handle: the fold places the panes.

> "Masa"yı seç: kat yeri yataydır ve yan yana iki paneli ayırmaz. 701 dp'lik pencere `Medium`'dur: tek panel.
Pick "Table": the fold lies across and does not divide panes side by side. The 701 dp window is `Medium`: one pane.

> Bir liste ve listede açılan öğenin ayrıntısı: yer varsa yan yana, yoksa biri ötekinin yerinde. Gelen kutusu, ayarlar, kişiler, dosyalar: listesi ve ayrıntısı olan her ekranın düzeni.
A list and the detail of the item opened in it: side by side where there is room, one in the other's place where there is not. An inbox, settings, contacts, files: the layout of every screen with a list and its detail.

> `PantrixListDetailScaffold` kaç panel göstereceğini kendi yerine bakarak seçer, pencereye değil. Dar bir yerde önce liste görünür; bir öğe açılınca ayrıntı listenin yerini alır, sondan kayarak gelir. Android'in geri tuşu ve geri hareketi, bağlı bir klavyede de Escape listeye döndürür. Geniş bir yerde ikisi yan yana durur; çok geniş bir yerde ayrıntının yanında üçüncü bir panel açılabilir.
`PantrixListDetailScaffold` chooses how many panes to show by its own room, not by the window. In a narrow room the list shows first; an item opened, its detail takes the list's place, sliding in from the end. Android's back button and back gesture, and Escape on a keyboard plugged in, bring the list back. In a wide room the two stand side by side; in a very wide one a third pane can open beside the detail.

> Ne açık olduğunu `ListDetailState` tutar: `rememberListDetailState()` ile hatırlanır, döndürmede ve işlem yeniden başlatılınca da kaybolmaz. Liste bir öğeyi `select(key)` ile açar, ayrıntı `back()` ile kapanır.
What is open is kept by `ListDetailState`: remembered with `rememberListDetailState()`, it survives a rotation and the process being restarted. The list opens an item with `select(key)`, and the detail closes with `back()`.

> **Kaç panel.** `Compact` ve `Medium` bir yerde bir panel, `Expanded`'dan itibaren iki, `Large`'dan itibaren ekstra panel verilmişse üç. Stilin `besideFrom`'u ikisini başka bir sınıftan başlatır: `WindowWidthClass.Medium` bir tabletin dik ekranında da yan yana tutar, ikisi en dar hâllerine sığıyorsa; `Large` geniş bir yere kadar tek panelde bırakır. Kitap gibi tutulan bir katlanabilirde her genişlikte iki: liste ve ayrıntı kat yerinde buluşur.
**How many panes.** One in a `Compact` or `Medium` room, two from `Expanded` on, three from `Large` on where an extra pane is given. The style's `besideFrom` starts the two from another class: `WindowWidthClass.Medium` keeps them side by side on a tablet held upright too, where both fit at their narrowest; `Large` leaves one pane up to a wide room. Two at any width on a foldable held like a book: the list and the detail meet at the fold.

> **Tek panelde geri.** Ayrıntı açıkken geri tuşu, geri hareketi ve Escape `back()`'i çağırır. Geri hareketi sürerken ayrıntı parmakla birlikte kayar; yarıda bırakılırsa yerine döner. Klavyenin odağı gösterilen panelle gider: listeden açılan öğenin ayrıntısına, geri dönünce de o öğeye.
**Back in one pane.** While the detail is open, the back button, the back gesture and Escape call `back()`. While the back gesture goes on, the detail moves with the finger; let go halfway, it goes back to its place. A keyboard's focus goes with the pane shown: into the detail of the item opened from the list, and back to that item.

> **İki panelde geri uygulamanındır.** Liste yanda dururken scaffold geriye dokunmaz; ekranın kendi geri davranışı çalışır.
**In two panes back is the app's.** With the list beside it the scaffold leaves back alone; the screen's own back runs.

> **Boş ayrıntı.** İki panelde açık bir öğe yokken ayrıntının yerinde `emptyDetail` durur.
**Empty detail.** In two panes, while no item is open, `emptyDetail` stands in the detail's place.

> **Panellere söylenen.** Her panel `ListDetailScope` içinde kurulur: `isSinglePane` tek panelde geri düğmesini, `isExtraInSheet` ekstra panelin başlığını göstermeyi seçtirir; `paneCount` kaç panele yer olduğunu söyler.
**What the panes are told.** Each pane is composed in a `ListDetailScope`: `isSinglePane` chooses whether to show a back button in one pane, `isExtraInSheet` whether to show the extra pane's title; `paneCount` says how many panes there is room for.

> **Ekstra panel.** `extra` verilmişse `showExtra()` onu açar: üç panele yer varsa ayrıntının yanında, yoksa iskelenin kendi yerinde, ayrıntının üstüne sondan açılan bir sheet'te, başlığı `extraTitle`. Klavyenin odağı sheet'e girer ve o kapanana kadar içinde kalır. İki yerde de aynı kompozisyondur: yer değişince hatırladığı kalır.
**Extra pane.** Where `extra` is given, `showExtra()` opens it: beside the detail where there is room for three panes, elsewhere in a sheet that slides in from the end over the detail in the scaffold's own room, titled `extraTitle`. A keyboard's focus moves into the sheet and stays in it until it closes. It is one composition in both places: what it remembers stays as the room changes.

> **Her panel bir pencere.** Panelin içindeki her şey panelin genişliğini pencere olarak okur: `PantrixTheme.window`, sınıfları ve `PantrixTheme.layout` panele göre cevap verir. Duruş pencerenin kalır.
**Each pane a window.** Everything in a pane reads the pane's width as its window: `PantrixTheme.window`, its classes and `PantrixTheme.layout` answer for the pane. The posture stays the window's.

> **Panellerin adı.** `listTitle`, `detailTitle` ve `extraTitle` panelleri ekran okuyucuya adlarıyla tanıtır; TalkBack gelen panelin adını söyler.
**The panes' names.** `listTitle`, `detailTitle` and `extraTitle` introduce the panes to a screen reader by name; TalkBack says the name of the pane that comes into view.

> **Listenin genişliği.** `resizable = true` panellerin arasına bir tutamaç koyar: sürüklenir, ok tuşlarıyla ayarlanır, ekran okuyucu değerini değiştirebilir. Genişlik `ListDetailState.listWidth`'te kalır.
**The list's width.** `resizable = true` puts a handle between the panes: it is dragged, set with the arrow keys, and a screen reader can change its value. The width stays in `ListDetailState.listWidth`.

> **Durum korunur.** Yer değişip bir panelden ikiye geçilince liste ve ayrıntı kompozisyonda yerinde kalır: kaydırma yeri, yazılan metin kaybolmaz.
**State is kept.** As the room changes from one pane to two the list and the detail stay where they are in the composition: a scroll, a text typed, are not lost.

> **Hareketi azalt.** Sistem animasyonları kapattığında ayrıntı kaymadan açılır ve kapanır.
**Reduce motion.** Where the system has turned animations off, the detail opens and closes without sliding.

> **Okuma yönü.** Sağdan sola bir dilde liste sağdadır; ayrıntı soldan kayarak gelir.
**Reading direction.** In a right-to-left language the list is on the right, and the detail slides in from the left.
