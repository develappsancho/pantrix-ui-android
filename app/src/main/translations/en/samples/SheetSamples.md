# samples/SheetSamples.kt

> "Yandan aç…"
"Open at the side…"

> Sıralama
Sorting

> En yalın hâli: bir başlık ve içerik. Bir seçim işin tamamıdır: seçilince sheet kapanır, ayrıca bir "Tamam" düğmesi aranmaz.
At its plainest: a title and content. A choice is the whole task: the sheet closes as soon as it is made, and there is no need for a separate "OK" button.

> Sheet kendini kapatmaz: aşağı sürüklemek, scrim'e basmak, geri hareketi ve Escape `onDismissRequest`'i çağırır; hepsinde kapatan `open = false` satırıdır. Kartın "Son olay" satırı en son ne olduğunu söyler.
The sheet never closes itself: a drag down, a press on the scrim, the back gesture and Escape call `onDismissRequest`; in every case it is the `open = false` line that closes it. The card's "Last event" line says what happened last.

> "Sırala: ${SORTS.first { it.value == sort }.label}"
"Sort by: ${SORTS.first { it.value == sort }.label}"

> "Sıralama sheet'i kapatıldı"
"Sort sheet closed"

> "Sırala"
"Sort by"

> "Sıralama: ${SORTS.first { option -> option.value == it }.label}"
"Sort order: ${SORTS.first { option -> option.value == it }.label}"

> "Not ekle…"
"Add note…"

> "Not sheet'i kapatıldı"
"Note sheet closed"

> "Not ekle"
"Add note"

> "Not"
"Note"

> "Kaydet"
"Save"

> "Not: ${note.text}"
"Note: ${note.text}"

> "Ara"
"Search"

> "Süzgeçler…"
"Filters…"

> "Süzgeç sheet'i kapatıldı"
"Filter sheet closed"

> "Süzgeçler"
"Filters"

> "Süzgeç: $filter"
"Filter: $filter"

> "Ülke seç…"
"Choose a country…"

> "Ülke sheet'i kapatıldı"
"Country sheet closed"

> "Ülke"
"Country"

> "Ülke: $country"
"Country: $country"

> "Dosyalarda ara…"
"Search files…"

> "Arama sheet'i kapatıldı"
"Search sheet closed"

> "Dosyalarda ara"
"Search files"

> "Açılan dosya: $file"
"Opened file: $file"

> "Bildirim izni"
"Notification permission"

> "Bu çağrılmaz: sheet kapatılamaz"
"This is never called: the sheet cannot be dismissed"

> "Bildirimlere izin ver"
"Allow notifications"

> "Paylaşılan dosyalar değişince haber verelim mi?"
"Shall we let you know when shared files change?"

> "İzin ver"
"Allow"

> "Bildirimlere izin verildi"
"Notifications allowed"

> "Şimdi değil"
"Not now"

> "Bildirim izni ertelendi"
"Notification permission postponed"

> "Rapor.pdf ayrıntıları"
"Report.pdf details"

> "Ayrıntı sheet'i kapatıldı"
"Details sheet closed"

> "Rapor.pdf"
"Report.pdf"

> "Ada Yılmaz"
"Ada Yılmaz"

> "Tasarımcı"
"Designer"

> "Profili düzenle…"
"Edit profile…"

> "Profil sheet'i kapatıldı"
"Profile sheet closed"

> "Profili düzenle"
"Edit profile"

> "Ad"
"Name"

> "Unvan"
"Title"

> "Profil: ${name.text}, ${title.text}"
"Profile: ${name.text}, ${title.text}"

> "Menü"
"Menu"

> "Açık bölüm: $where"
"Open section: $where"

> "Belgeler"
"Docs"

> "Pro'nun getirdikleri"
"What you get with Pro"

> "Pro sheet'i kapatıldı"
"Pro sheet closed"

> "Pro'ya geç"
"Upgrade to Pro"

> "Sınırsız proje, paylaşılan klasörler ve öncelikli destek."
"Unlimited projects, shared folders and priority support."

> "Yükselt"
"Upgrade"

> "Plan yükseltildi"
"Plan upgraded"

> "Dışa aktar…"
"Export…"

> "Dışa aktar"
"Export"

> "Bu bölümden aç"
"Open from this part"

> "Bölümün sheet'i kapatıldı"
"The part's sheet closed"

> "Paylaş"
"Share"

> "Paylaşıldı: $target"
"Shared: $target"

> "Sipariş 1042"
"Order 1042"

> "Üç ürün, salı günü teslim edilecek."
"Three items, delivered on Tuesday."

> "Kargo ücreti alınmadı; fatura e-postayla geldi."
"No delivery charge; the invoice came by email."

> "Kapat"
"Close"

> "Kurulum"
"Installation"

> "Tema"
"Theme"

> "Formlar"
"Forms"

> "Test etmek"
"Testing"

> "Değiştirilme tarihi"
"Date modified"

> "Boyut"
"Size"

> "Yalnız paylaşılanlar"
"Shared only"

> "Son 7 gün"
"Last 7 days"

> "PDF dosyaları"
"PDF files"

> "Bütçe.xlsx"
"Budget.xlsx"

> "Sunum.pptx"
"Slides.pptx"

> "Notlar.txt"
"Notes.txt"

> "Sözleşme.pdf"
"Contract.pdf"

> "Logo.svg"
"Logo.svg"

> "Bağlantıyı kopyala"
"Copy link"

> "E-postayla gönder"
"Send by email"

> "Ekibe aç"
"Open to the team"

> "PDF belgesi"
"PDF document"

> "Word belgesi"
"Word document"

> "Düz metin"
"Plain text"

> "Tür"
"Type"

> "2,4 MB"
"2,4 MB"

> "Değiştirilme"
"Modified"

> "3 Ekim 2026"
"3 October 2026"

> "Sahibi"
"Owner"

> "Konum"
"Location"

> "Belgeler / Raporlar"
"Documents / Reports"

> "Almanya, Arjantin, Avustralya, Avusturya, Belçika, Brezilya, Bulgaristan, Çekya, Çin, Danimarka, Endonezya, "
"Argentina, Australia, Austria, Belgium, Brazil, Bulgaria, Canada, Chile, China, Colombia, Czechia, "

> "Estonya, Fas, Finlandiya, Fransa, Güney Afrika, Güney Kore, Hindistan, Hollanda, İngiltere, İrlanda, "
"Denmark, Egypt, Estonia, Finland, France, Germany, Greece, Hungary, Iceland, India, Indonesia, Ireland, "

> "İspanya, İsveç, İsviçre, İtalya, İzlanda, Japonya, Kanada, Kenya, Kolombiya, Letonya, Litvanya, "
"Italy, Japan, Kenya, Latvia, Lithuania, Malaysia, Mexico, Morocco, Netherlands, New Zealand, Norway, "

> "Macaristan, Malezya, Meksika, Mısır, Norveç, Peru, Polonya, Portekiz, Romanya, Şili, Singapur, Slovakya, "
"Peru, Poland, Portugal, Romania, Singapore, Slovakia, South Africa, South Korea, Spain, Sweden, "

> "Tayland, Tunus, Türkiye, Ukrayna, Vietnam, Yeni Zelanda, Yunanistan"
"Switzerland, Thailand, Tunisia, Türkiye, Ukraine, United Kingdom, Vietnam"

> // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
// The card's window is as tall as the example: the example is kept tall so that a sheet opened in a narrow window has room.

> Form
Form

> Bir alan ve bir düğme. İçerik sheet'in kenarlarına kadar uzandığı için formun yan boşluğu kendisindendir: `Modifier.padding(horizontal = …)`. "Kaydet" not boşken kapalıdır.
A field and a button. The content reaches the sheet's edges, so the form brings its own horizontal padding: `Modifier.padding(horizontal = …)`. "Save" is disabled while the note is empty.

> Dokunarak açılınca odak alana geçmez. Alana basınca sheet ekran klavyesinin üstünde kalır.
When the sheet is opened by touch, the focus does not move to the field. Once the field is pressed, the sheet stays above the on-screen keyboard.

> Klavye açıkken
With the keyboard open

> Sayfadaki bir alanda yazarken açılan sheet. Düğmeye dokunmak odağı almaz: odak yazılan alanda kalır ve sheet kapanınca yine oradadır. Takılı bir klavyeyle düğmeye gidip Enter'a basılırsa odak düğmededir, sheet kapanınca da orada kalır.
A sheet opened while typing in a field on the page. A touch on the button takes no focus: the focus stays in the field being typed in, and is still there when the sheet closes. Where the button is reached with a keyboard plugged in and Enter is pressed, the focus is on the button, and stays there when the sheet closes.

> Sheet açıkken klavyeden yazılan sheet'e gider, alttaki alana değil; alan da o sürede durgun çizilir, imleci yoktur. Ekran klavyesi sheet açılınca kapanır; sheet kapanınca imleç ve klavye alana döner.
While the sheet is open, what is typed on the keyboard goes to the sheet, not to the field underneath; meanwhile the field is drawn at rest, without its caret. The on-screen keyboard closes when the sheet opens; when the sheet closes, the caret and the keyboard return to the field.

> Önce alana yaz, sonra düğmeye bas: alana yazılan yerinde durur.
Type in the field first, then press the button: what was typed in the field stays as it is.

> Yarım açık liste
Half-open list

> Yarım açık başlayan uzun bir liste: başı çoğu zaman yeter. `halfOpen` ile sheet pencerenin ortasına kadar açılır; yukarı sürükleyince, ya da odak içine girince, tam açılır. `fullScreen` tam açık hâlini pencerenin durum çubuğunun altında kalan yeri kadar yüksek yapar.
A long list that starts half open: the top of it is usually enough. With `halfOpen` the sheet opens up to the middle of the window; a drag up, or focus moving into it, opens it fully. `fullScreen` makes the fully open sheet as tall as the window under the status bar.

> Liste kendi kayar: bir `LazyColumn`'dadır ve `scrollContent = false` sheet'in kendi kaydırma alanını kapatır. Listeye `Modifier.fillMaxWidth()` verilir: yoksa satırlarının yanından sürüklemek onu kaydırmaz. `overscrollMovesSheet = false` ile başına gelen liste sheet'i aşağı çekmez; tutamak ve başlık yine sürükler.
The list scrolls itself: it is in a `LazyColumn`, and `scrollContent = false` turns off the sheet's own scroll area. The list is given `Modifier.fillMaxWidth()`: without it, a drag beside its rows would not scroll it. With `overscrollMovesSheet = false` a list that has reached its top does not pull the sheet down; the handle and the title still drag the sheet.

> Tam ekran
Full screen

> Kendi başına bir ekran gibi: `fullScreen` ile tam açık sheet, içeriği kısa da olsa pencerenin durum çubuğunun altında kalan yeri kadar yüksektir. `coverStatusBar` ile durum çubuğunun altına da girer ve pencerenin tamamı kadar yüksek olur: üst köşeleri orada düzleşir, tutamağı ve başlığı çubuğun altında kalır.
Like a screen of its own: with `fullScreen` the fully open sheet is as tall as the window under the status bar, however short its content. With `coverStatusBar` it reaches under the status bar too and is as tall as the whole window: its top corners square off there, and its handle and title stay below the bar.

> Alana yazdıkça dosyalar süzülür; liste kısalsa da sheet'in yüksekliği değişmez. Arama her açılışta boş başlar.
The files are filtered as you type in the field; the sheet's height does not change even when the list gets shorter. The search starts empty each time the sheet opens.

> Seçmek zorunlu
A required choice

> `dismissible = false`: tutamak çizilmez; sürüklemek, scrim, geri hareketi ve Escape bir şey yapmaz, `onDismissRequest` çağrılmaz. Çıkış içindeki düğmelerdir; bu yüzden her çıkış için bir düğme bulunur. Yalnızca sheet'i içeriğindeki bir kontrolün kapatması gereken yerde kullanılır.
`dismissible = false`: no handle is drawn; a drag, the scrim, the back gesture and Escape do nothing, and `onDismissRequest` is not called. The buttons inside are the way out, so there is a button for every way out. It is used only where a control in the sheet's content must close it.

> Yan sheet
Side sheet

> `edge = SheetEdge.End`: sheet pencerenin son kenarından gelir, soldan sağa yazılan dilde sağdan, ve pencere boyunca uzanır. Basılan şeyin ayrıntıları içindir: liste yerinde kalır, ayrıntı yandan gelir.
`edge = SheetEdge.End`: the sheet comes in from the window's end edge, the right one in a left-to-right language, and is as tall as the window. It is for the details of what was pressed: the list stays where it is, and the details come in from the side.

> Kapatma düğmesi, scrim, geri hareketi, Escape ve kenara doğru sürüklemek kapatır. Yan sheet yarım açılmaz ve tam ekran olmaz: o parametreler yalnızca alt kenardaki sheet içindir.
The close button, the scrim, the back gesture, Escape and a drag towards the edge close it. A side sheet does not open half open and is never full screen: those parameters are for a sheet along the bottom edge only.

> Yan sheet'te form
A form in a side sheet

> Geniş pencerede bir formun yeri: sayfa arkada görünür kalır. Klavyeyle açılınca odak ilk alandadır; Tab sheet'in içinde döner. "Kaydet" ad boşken kapalıdır.
The place for a form in a wide window: the page stays in view behind it. When it is opened with the keyboard, focus is in the first field; Tab goes round inside the sheet. "Save" is disabled while the name is empty.

> Baş kenardan menü
Menu from the start edge

> `edge = SheetEdge.Start`: sheet pencerenin baş kenarından gelir, soldan sağa yazılan dilde soldan. Dar bir penceredeki uygulamanın menüsüdür: geniş pencerede yanda duran gezinme, telefonda bir düğmeyle açılır ve bir hedef seçilince kapanır.
`edge = SheetEdge.Start`: the sheet comes from the window's start edge, from the left in a language written left to right. It is an app's menu in a narrow window: the navigation that stands at the side in a wide window opens on a phone from a button, and closes when a destination is chosen.

> Yan sheet'in ters yönüdür: pencere boyunca uzanır, kapatma düğmesi vardır, baş kenara doğru sürüklemek kapatır.
It is the side sheet the other way round: it runs the length of the window, has a close button, and a drag towards the start edge closes it.

> Kendi renkleri
Its own colours

> `colors` ile verilen renkler değişir, verilmeyen temanın kalır: burada zemin, başlık ve tutamak uygulamanın kendi morunda, scrim temanın.
The colours given with `colors` change, and the ones left out stay the theme's: here the fill, the title and the handle are in the app's own purple, and the scrim is the theme's.

> Bu mor temanın hiçbir rolünde yok; bu yüzden üstünde okunan rengi de çağıran verir: başlığınki `colors` ile. İçerikteki yazı kendi rengi verilmedikçe başlığınkini alır. Zemin temanın bir rol rengi olsaydı başlık, tutamak ve kapatma ikonu o rolle eşlenen rengi kendiliğinden alırdı.
No role of the theme has this purple, so the colour that reads on it is the caller's to give too: the title's through `colors`. The text in the content takes the title's, unless it is given a colour of its own. Had the fill been one of the theme's role colours, the title, the handle and the close icon would have taken the colour paired with that role by themselves.

> Kendi stili
Its own style

> `style` yalnızca bu çağrının geometrisini değiştirir: uygulamaya bakan köşeler temanın en küçük yuvarlaklığında (`ShapeRole.ExtraSmall`), sheet en fazla 420dp genişliğinde, tutamak 56dp'ye 6dp. Pencere 420dp'den genişse sheet alt kenarın ortasında durur. Verilmeyen alanlar temanın stilinden gelir. İkinci düğme bir yan sheet açar: çarpısı orta köşeli, çerçeveli bir düğmenin içindedir (`closeButtonShape`), dolgusu `SheetColors(closeContainer = …)` ile verildi; başlık ve düğme kenarlardan 20dp içeridedir (`horizontalPadding`).
`style` changes the geometry of this call alone: the corners that face the app have the theme's smallest rounding (`ShapeRole.ExtraSmall`), the sheet is 420dp wide at most, and the handle is 56dp by 6dp. In a window wider than 420dp the sheet stays in the middle of the bottom edge. The fields that are not set come from the theme's style. The second button opens a side sheet: its cross stands in an outlined button with middle corners (`closeButtonShape`), whose fill was given with `SheetColors(closeContainer = …)`; the title and the button are 20dp in from the sides (`horizontalPadding`).

> Başka temadaki bir bölümde
In a part in another theme

> Sayfanın tersi renkte bir bölüm ve içinden açılan bir sheet. Bölüm ikinci bir temadır (`PantrixTheme(darkTheme = …)`); sheet de o temanın içinde çağrıldığı için onun renklerindedir: bölüm koyuysa o da koyudur.
A part in the opposite colours to the page, and a sheet opened from inside it. The part is a second theme (`PantrixTheme(darkTheme = …)`); the sheet is called inside that theme too, so it is in that theme's colours: if the part is dark, so is the sheet.

> Pencereye göre kenar
An edge by the window

> `edge = SheetEdge.Adaptive`: dar bir pencerede alttan tam ekran bir sheet, daha genişte yan sheet. Bir formun ya da basılanın ayrıntısının yeri: telefonda ekranı doldurur, tablette içeriğin yanında durur. "Dar" ile "Geniş" arasında geç; açıkken pencere değişirse sheet kenarını korur.
`edge = SheetEdge.Adaptive`: a full-screen sheet from the bottom in a narrow window, a side sheet in a wider one. The place for a form or the details of what was pressed: it fills a phone, and stands beside the content on a tablet. Switch between "Narrow" and "Wide"; a sheet that is open keeps its edge when the window changes.

> O ekrana ait kısa bir iş için uygulamanın üstüne açılan panel: nasıl sıralanacağını seçmek, bir iki alan doldurmak, bir listeden seçmek, basılan şeyin ayrıntılarına bakmak. Alt kenardan açılır ve sürüklenir, ya da son kenardan bir yan sheet olarak açılır. İkisi de modaldır: arkasındaki hiçbir şeye basılamaz, Tab içinden çıkmaz.
A panel over the app for a short task that belongs to the current screen: choosing how to sort, filling in a field or two, picking from a list, looking at the details of what was pressed. It opens from the bottom edge, where a drag moves it, or from the end edge as a side sheet. It is modal either way: nothing behind it takes a click, and Tab never leaves it.

> Sheet kendini kapatmaz. Scrim'e basmak, geri hareketi, Escape, kenarına doğru sürüklemek ve yan sheet'in kapatma düğmesi `onDismissRequest`'i çağırır; kapatan, `visible`'ı false yapan çağıran koddur.
The sheet never closes itself. A press on the scrim, the back gesture, Escape, a drag towards its edge and the side sheet's close button call `onDismissRequest`; what closes it is the calling code, which sets `visible` to false.

> **Alt kenarda.** Varsayılan kenar `SheetEdge.Bottom`'dır: sheet pencere kadar geniştir, stilin `maxWidth`'ine kadar, ve içeriği kadar yüksektir. Sürüklenir: aşağı sürüklemek kapatır.
**Along the bottom edge.** The default edge is `SheetEdge.Bottom`: the sheet is as wide as the window, up to the style's `maxWidth`, and as tall as what it holds. A drag moves it: a drag down closes it.

> **Yan sheet.** `edge = SheetEdge.End` ile sheet son kenarda durur, sağdan sola yazılan dilde solda: pencere boyunca uzanır, stilin `sideWidth`'i kadar geniştir ve bir kapatma düğmesi vardır. Kenara doğru sürüklemek kapatır. `SheetEdge.Start` aynı sheet'i baş kenardan açar: dar bir pencerede uygulamanın menüsü.
**Side sheet.** With `edge = SheetEdge.End` the sheet stands at the end edge, on the left in a language written right to left: it runs the length of the window, is as wide as the style's `sideWidth` and has a close button. A drag towards the edge closes it. `SheetEdge.Start` opens the same sheet from the start edge: an app's menu in a narrow window.

> **Kenardan kenara içerik.** İçerik sheet'in genişliğine yayılır: bir listenin satırları kenarlara uzanır, bir form kendi yan boşluğunu verir. Sheet'e sığmayan içerik başlığın altında kayar.
**Edge-to-edge content.** The content spans the sheet's width: the rows of a list reach its edges, and a form brings its own horizontal padding. Content that does not fit in the sheet scrolls under the title.

> **Yarım açık.** `halfOpen` ile içeriği pencerenin yarısından uzun olan sheet önce yarım açılır, üstü pencerenin ortasında. Yukarı sürüklemek ya da odağın içine girmesi tam açar; yarım açıkken aşağı sürüklemek kapatır.
**Half open.** With `halfOpen` a sheet whose content is taller than half the window first opens half open, its top at the middle of the window. A drag up, or focus moving into it, opens it fully; a drag down from half open closes it.

> **Tam ekran.** `fullScreen` ile tam açık sheet, içeriği kısa da olsa pencerenin durum çubuğunun altında kalan yeri kadar yüksektir. `coverStatusBar` onu durum çubuğunun altına da uzatır.
**Full screen.** With `fullScreen` the fully open sheet is as tall as the window under the status bar, however short its content. `coverStatusBar` takes it under the status bar too.

> **Kendi kayan liste.** Uzun bir liste `LazyColumn`'da, `scrollContent = false` ile durur. `overscrollMovesSheet = false` listenin yalnızca kaymasını sağlar: başına gelen liste sheet'i aşağı çekmez, tutamak ve başlık yine sürükler.
**A list that scrolls itself.** A long list belongs in a `LazyColumn`, with `scrollContent = false`. `overscrollMovesSheet = false` makes the list do nothing but scroll: once it is at its top it does not pull the sheet down, and the handle and the title still drag the sheet.

> **Kapatılamayan sheet.** `dismissible = false` ile sürüklemek, scrim, geri hareketi ve Escape bir şey yapmaz; yan sheet'in kapatma düğmesi, yarım açılmayan sheet'in tutamağı da yoktur. Çıkış içerikteki bir kontroldür.
**A sheet that cannot be dismissed.** With `dismissible = false` a drag, the scrim, the back gesture and Escape do nothing; a side sheet has no close button, and a sheet that does not open half open has no handle either. The way out is a control in the content.

> **Kapanırken ağaçta kalır.** Kapalı bir sheet hiçbir şey kurmaz: ağaçta `visible = false` ile durur ve temanın hareketiyle çıkar. Açıkken kompozisyondan çıkarılan sheet hareketsiz, bir anda gider.
**It stays in the tree as it closes.** A closed sheet composes nothing: it stays in the tree with `visible = false` and leaves with the theme's motion. A sheet taken out of the composition while it is open is gone at once, without the motion.

> **Klavye ve ekran okuyucu.** Takılı bir klavyeyle açılınca odak ilk kontrolde başlar; dokunarak açılınca yerinde kalır. `title` sheet açılınca duyurulur ve içindekilerin başlığıdır. Sürükleyemeyen TalkBack'e, yarım açık sheet'i tam açan ve geri getiren eylemler sunulur.
**Keyboard and screen reader.** When the sheet is opened with a keyboard plugged in, the focus starts on the first control; when it is opened by touch, the focus stays where it was. `title` is announced when the sheet opens and is the heading of what it holds. TalkBack cannot drag, so it is offered actions that open a half-open sheet fully and bring it back.

> **Renk ve stil.** `colors` zemini, başlığı, tutamağı, kapatma ikonunu ve scrim'i değiştirir; `style` uygulamaya bakan köşeleri, genişlikleri, scrim'e bırakılan payı, gölgeyi ve tutamağı. Köşeler temanın büyük köşesidir, sheet en çok 640dp, yan sheet 400dp genişliğindedir; tutamak 32dp'ye 4dp.
**Colour and style.** `colors` changes the fill, the title, the handle, the close icon and the scrim; `style` the corners that face the app, the widths, the margin kept for the scrim, the shadow and the handle. The corners are the theme's large corner, the sheet is at most 640dp wide and a side sheet 400dp; the handle is 32dp by 4dp.
