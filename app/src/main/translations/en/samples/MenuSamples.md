# samples/MenuSamples.kt

> Satır eylemleri
Row actions

> En yalın hâli: bir dosyanın "daha fazla" düğmesi menüyü açar. Menünün açık olup olmadığı ekranın durumudur (`visible`). Menü kendini kapatmaz: kapanmak istediğinde `onDismissRequest`'i çağırır, `visible`'ı false yapan bu koddur. Silen satır bir `PantrixDivider`'ın altındadır ve `destructive` ile temanın `danger` rengindedir.
At its plainest: a file's "more" button opens the menu. Whether the menu is open is the screen's state (`visible`). The menu does not close itself: when it wants to close it calls `onDismissRequest`, and it is this code that sets `visible` to false. The row that deletes is under a `PantrixDivider` and, with `destructive`, in the theme's `danger` colour.

> Bir satırı seç: menüden önce kapanması istenir, sonra satırın `onClick`'i çağrılır; kartın "Son olay" satırı en son olanı söyler. Dışına basmak, geri hareketi ve Escape yalnızca kapatır. Klavyeyle açılınca odak ilk satırdadır; kapanınca düğmeye döner.
Pick a row: the menu is first asked to close, then the row's `onClick` is called; the card's "Last event" line says what happened last. A press outside, the back gesture and Escape only close it. When the menu is opened by the keyboard, the focus is on its first row; once it has closed, the focus is back on the button.

> `tagKey` verilen menünün satırları otomasyon için onun içinde adlandırılır: buradaki "Sil" satırının test etiketi `Menu_row_actions.MenuItem_delete`'tir ve başka bir menünün "Sil" satırıyla karışmaz.
The rows of a menu given a `tagKey` are named inside it for automation: the test tag of the "Delete" row here is `Menu_row_actions.MenuItem_delete`, and it cannot be mixed up with another menu's "Delete" row.

> "Rapor.pdf"
"Report.pdf"

> "Dosya eylemleri kapatıldı"
"File actions closed"

> "Rapor.pdf için eylemler"
"Actions for Report.pdf"

> "Yeniden adlandır"
"Rename"

> "Yeniden adlandır seçildi"
"Rename chosen"

> "Çoğalt"
"Duplicate"

> "Çoğalt seçildi"
"Duplicate chosen"

> "Sil"
"Delete"

> "Sil seçildi"
"Delete chosen"

> "Dosya menüsü kapatıldı"
"File menu closed"

> "Dosya"
"File"

> "Ara"
"Search"

> "Ara seçildi"
"Search chosen"

> "Ctrl+F"
"Ctrl+F"

> "Yenile"
"Refresh"

> "Yenile seçildi"
"Refresh chosen"

> "F5"
"F5"

> "Klasöre taşı"
"Move to folder"

> "Klasöre taşı seçildi"
"Move to folder chosen"

> "Del"
"Del"

> "newest"
"newest"

> "En yeni önce"
"Newest first"

> "oldest"
"oldest"

> "En eski önce"
"Oldest first"

> "name"
"name"

> "Ada göre"
"By name"

> "Sırala: ${orders.first { it.first == order }.second}"
"Sort: ${orders.first { it.first == order }.second}"

> "Dil: ${LANGUAGES[chosen].first}"
"Language: ${LANGUAGES[chosen].first}"

> "JSON"
"JSON"

> "Biçim: $format"
"Format: $format"

> "Belgenin biçimi"
"The document's format"

> "3 biçim"
"3 formats"

> "CSV"
"CSV"

> "YAML"
"YAML"

> "Menü kapatıldı"
"Menu closed"

> "Aç"
"Open"

> "side = ${side.name}"
"side = ${side.name}"

> "Yön satırı seçildi"
"Side row chosen"

> "alignment = ${alignment.name}"
"alignment = ${alignment.name}"

> "Hiza satırı seçildi"
"Alignment row chosen"

> "Kenardaki menü kapatıldı"
"Menu at the edge closed"

> "Klasör eylemleri"
"Folder actions"

> "Klasörü paylaş"
"Share folder"

> "Klasörü paylaş seçildi"
"Share folder chosen"

> "Sık kullanılanlara ekle"
"Add to favourites"

> "Sık kullanılanlara ekle seçildi"
"Add to favourites chosen"

> "Sürüm menüsü kapatıldı"
"Version menu closed"

> "Sürüm seç"
"Choose a version"

> "Sürüm $number.0"
"Version $number.0"

> "Sürüm $number.0 seçildi"
"Version $number.0 chosen"

> "Kısa menüsü kapatıldı"
"Short menu closed"

> "Kısa"
"Short"

> "Aç seçildi"
"Open chosen"

> "Uzun menüsü kapatıldı"
"Long menu closed"

> "Uzun"
"Long"

> "Rapor.pdf dosyasını paylaşılan klasördeki herkesle birlikte düzenlemeye aç"
"Open Report.pdf for editing together with everyone in the shared folder"

> "Uzun satır seçildi"
"Long row chosen"

> "Kopyala"
"Copy"

> "Kopyala seçildi"
"Copy chosen"

> "Hesap"
"Account"

> "Profil"
"Profile"

> "Gelen kutusu"
"Inbox"

> "Sık kullanılanlar"
"Favourites"

> "Pro menüsü kapatıldı"
"Pro menu closed"

> "Pro"
"Pro"

> "Planı yükselt"
"Upgrade plan"

> "Planı yükselt seçildi"
"Upgrade plan chosen"

> "Ctrl+U"
"Ctrl+U"

> "Faturalar"
"Invoices"

> "Faturalar seçildi"
"Invoices chosen"

> "Aboneliği bitir"
"End subscription"

> "Aboneliği bitir seçildi"
"End subscription chosen"

> "Bölümün menüsü kapatıldı"
"The part's menu closed"

> "Bu bölümden aç"
"Open from this part"

> "Bölümü yenile"
"Refresh this part"

> "Bölümü yenile seçildi"
"Refresh this part chosen"

> "Bölümü kaldır"
"Remove this part"

> "Bölümü kaldır seçildi"
"Remove this part chosen"

> "Dosya ayrıntıları…"
"File details…"

> "Dosya ayrıntıları kapatıldı"
"File details closed"

> "2,4 MB. Dün değiştirildi."
"2,4 MB. Modified yesterday."

> "Kapat"
"Close"

> "Paylaş menüsü kapatıldı"
"Share menu closed"

> "Paylaş"
"Share"

> "Bağlantıyı kopyala"
"Copy link"

> "Bağlantıyı kopyala seçildi"
"Copy link chosen"

> "E-postayla gönder"
"Send by email"

> "E-postayla gönder seçildi"
"Send by email chosen"

> "Sunum.pdf"
"Slides.pdf"

> "Sunum.pdf için eylemler"
"Actions for Slides.pdf"

> "Paylaş seçildi"
"Share chosen"

> "Ctrl+Shift+S"
"Ctrl+Shift+S"

> "Ctrl+C"
"Ctrl+C"

> "Türkçe"
"Türkçe"

> "pantrixui.com/tr"
"pantrixui.com/tr"

> "English"
"English"

> "pantrixui.com/en"
"pantrixui.com/en"

> "العربية"
"العربية"

> "pantrixui.com/ar"
"pantrixui.com/ar"

> "Üst"
"Top"

> "Alt"
"Bottom"

> "Baş"
"Start"

> "Son"
"End"

> "Orta"
"Centre"

> "Üye"
"Member"

> "Üye: $role"
"Member: $role"

> "‹ Geri"
"‹ Back"

> "Yönetici"
"Admin"

> "İzleyici"
"Viewer"

> "Rolü değiştir ›"
"Change role ›"

> "Üyelikten çıkar"
"Remove from the workspace"

> // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
// The card's window is as tall as the example: the example is kept tall so that a sheet opened in a narrow window has room.

> Simge ve kısayol
Icon and shortcut

> `icon` etiketin önünde bir simge çizer: etiketin renginde ve stilin simge boyutunda. Simge etiketin söylediğinin resmidir; ekran okuyucu yalnızca etiketi okur. `shortcut` aynı işi yapan tuşları satırın sonunda gösterir: takılı bir klavyede basılacak tuşlar. Kısayol yalnızca gösterilir ve okunur: tuşları bağlamak uygulamanın işidir.
`icon` draws an icon before the label: in the label's colour and at the style's icon size. The icon is a picture of what the label says; a screen reader reads the label alone. `shortcut` shows the keys that do the same thing at the end of the row: the keys to press on a keyboard plugged in. A shortcut is only shown and read out: binding the keys is the app's job.

> `enabled = false` satırı soluk çizer: "Klasöre taşı" basılmaz ve klavyede atlanır. `destructive` etiketi de simgeyi de silme renginde çizer.
`enabled = false` draws the row faded: "Move to folder" takes no press, and the keyboard skips it. `destructive` draws both the label and the icon in the destructive colour.

> `presentation = OverlayPresentation.Popover`: kısayollar yalnızca panelde yazılır, bir telefonda da görünsünler diye menü paneldir.
`presentation = OverlayPresentation.Popover`: the shortcuts are written only in the panel, so the menu is a panel, for them to show on a phone too.

> Seçili satır
Chosen row

> Her satırı tek bir şey seçen bir menü: listenin sırası. Geçerli olan `selected`'dır: sonunda etiketin renginde bir işaret durur, TalkBack'e seçili olduğu söylenir. Başka bir sıra seç: işaret onun satırına geçer, düğme de yeni sırayı yazar.
A menu whose rows each choose one thing: the list's order. The one in effect is `selected`: a check stands at its end, in the label's colour, and TalkBack is told it is selected. Choose another order: the check moves to its row, and the button writes the new order.

> İkinci satır
Second line

> `supportingText` etiketin altına ikinci, daha küçük bir satır koyar: seçimin neye götürdüğü. Burada her dilin altında sitenin o dildeki adresi, kod yazısıyla (`supportingTextStyle`); rengi satırınkidir. Satır onu taşıyacak kadar uzar; ekran okuyucu ikinci satırı etiketten sonra duyar. İkinci satır en çok iki satırdır, ötesi kesilir.
`supportingText` puts a second, smaller line under the label: what the choice leads to. Here, under each language, the site's address in it, set in the code type (`supportingTextStyle`); its colour is the row's. The row grows to hold it; a screen reader hears the second line after the label. The second line runs to two lines at the most, and the rest is cut.

> Başlık ve satırın sonunda bir sayı
A title, and a number at the row's end

> `title` menünün en üstünde, satırlardan önce, ne seçildiğini söyleyen soluk bir satırdır; dar bir pencerede menü bir sheet olduğunda sheet'in başlığıdır, ekran okuyucu da menüyü bu adla duyurur. `trailingText` satırın sonunda kısa bir metindir: burada her biçimde kaç belgenin olduğu, kod yazısıyla (`trailingTextStyle`). Kısayoldan farklı olarak sheet'te de yazılır.
`title` is a quiet line at the top of the menu, before its rows, that says what is chosen; in a narrow window, where the menu is a sheet, it is the sheet's title, and a screen reader announces the menu by it. `trailingText` is a short text at the row's end: here how many documents there are of each format, in the code's type (`trailingTextStyle`). Unlike a shortcut, it is written in the sheet too.

> `titleTrailing` başlığın satırının sonuna uygulamanın kendi parçasını koyar, başlığın yazısında ve renginde: burada kaç biçim olduğu. Sheet'te de başlığın sonundadır ve ekran okuyucu onu başlıktan sonra okur.
`titleTrailing` puts a piece of the app's own at the end of the title's line, in the title's type and colour: here, how many formats there are. In the sheet it stands at the end of the title too, and a screen reader reads it after the title.

> Yön ve hiza
Side and alignment

> `side` panelin çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl hizalanacağını söyler. Söylenmezse menü altta, çapanın başından sarkar: `PopoverSide.Bottom` ve `PopoverAlignment.Start`. İki enum Popover'ındır; menü onları paylaşır.
`side` says which side of the anchor the panel opens on, and `alignment` how it lines up along that side. Unless told otherwise the menu is below its anchor and hangs from the anchor's start edge: `PopoverSide.Bottom` and `PopoverAlignment.Start`. The two enums are the popover's; the menu shares them.

> Baş ve Son yazı yönüne göre değişir: soldan sağa bir düzende Baş soldur. Panel çapanın yanındayken (Baş ya da Son) hiza dikeydir: Baş üst kenarları, Son alt kenarları buluşturur.
Start and End follow the reading direction: in a left-to-right layout Start is the left. While the panel is beside the anchor (Start or End) the alignment is vertical: Start makes the top edges meet, and End the bottom edges.

> İstenen yanda yer yoksa menü karşı yana geçer: Üst'ü seç ve düğme pencerenin üst kenarına yakınken aç. İki yanda da yer yoksa menü istenen yanda kalır ve pencerenin içine, çapanın üstüne kayar.
Where the side asked for has no room the menu takes the opposite side: pick Top and open the menu while the button is near the top edge of the window. With room on neither side the menu keeps the side asked for and slides inside the window, over its anchor.

> `presentation = OverlayPresentation.Popover`: menü dar bir pencerede de bir paneldir, sheet değil; yönü ve hizası telefonda da görünür.
`presentation = OverlayPresentation.Popover`: the menu is a panel in a narrow window too, not a sheet; its side and alignment show on a phone as well.

> Kenarda
At the edge

> Pencerenin bitiş kenarına yakın bir "daha fazla" düğmesi. Menü çapasının başından sarkar; düğme kenara yakınken panel pencereden taşardı. Taşmaz: kenardan stilin `margin`'i kadar içeride kalacak şekilde kayar. Dar bir pencerede menü bir sheet olurdu; `presentation = OverlayPresentation.Popover` onu her pencerede panel tutar.
A "more" button near the end edge of the window. A menu hangs from the start edge of its anchor; with the button near the edge, the panel would run out of the window. It does not: it shifts to stay the style's `margin` in from the edge. In a narrow window the menu would be a sheet; `presentation = OverlayPresentation.Popover` keeps it a panel in every window.

> Menü yerini gerçek pencereye göre seçer, bir kartın pencere seçicisinin örneğine verdiği pencereye göre değil; bu kartta o seçici bu yüzden yoktur. Dik tutulan bir telefonda kartın yanında panele yer kalmaz ve panel kenardan içeri kayar; bir tablette yer kalır, orada panel kaymaz, düğmenin başından sarkar.
A menu picks its place by the real window, not by the window a card's window selector gives its example; that is why this card has no such selector. On a phone held upright there is no room for the panel beside the card, and the panel slides in from the edge; on a tablet there is room, and there the panel does not shift, and hangs from the start edge of the button.

> Uzun liste
A long list

> Otuz satır stilin en çok yüksekliğine (`MenuStyle.maxHeight`) sığmaz: panel o yükseklikte kalır, satırlar içinde kayar. Klavyede End son satıra, Home ilk satıra gider; odaklanan satır görünen yere gelir.
Thirty rows do not fit the style's tallest height (`MenuStyle.maxHeight`): the panel stays at that height and the rows scroll inside it. On the keyboard End goes to the last row and Home to the first; a row that takes the focus comes into view.

> `presentation = OverlayPresentation.Popover`: dar bir pencerede de panel. Bir sheet'te satırlar sheet'in içinde kayar, sheet en çok pencere kadar yüksektir.
`presentation = OverlayPresentation.Popover`: a panel in a narrow window too. In a sheet the rows scroll inside the sheet, which is as tall as the window at the most.

> Genişlik
Width

> Panel en uzun satırı kadar geniştir, stilin en dar ve en geniş genişliği arasında (`MenuStyle.minWidth` ve `maxWidth`). "Kısa" menüsünün etiketleri en dar genişlikten kısadır: panel o genişlikte kalır. "Uzun" menüsünün ilk etiketi en geniş panele sığmaz: tek satırda kesilir.
The panel is as wide as its longest row, between the style's narrowest and widest widths (`MenuStyle.minWidth` and `maxWidth`). The labels of the "Short" menu are shorter than the narrowest width: the panel stays at that width. The first label of the "Long" menu does not fit the widest panel: it is cut at one line.

> `presentation = OverlayPresentation.Popover`: bir sheet pencere kadar geniştir; panelin genişliği dar bir pencerede de görünsün diye iki menü de paneldir.
`presentation = OverlayPresentation.Popover`: a sheet is as wide as the window; both menus are panels so that the panel's width shows in a narrow window too.

> Kendi stili
Its own style

> `style` yalnızca bu menünün geometrisini değiştirir: `MenuStyle`'ın verilen alanları değişir, gerisi temanın stilinden gelir. Burada panelin köşeleri temanın büyük köşesidir (`ShapeRole.Large`), panel en az 240dp genişliğindedir, satırları 56dp yüksekliğinde ve simgeleri 28dp'dir.
`style` changes this menu's geometry alone: the fields of `MenuStyle` that are set change, and the rest comes from the theme's style. Here the panel's corners are the theme's large corner (`ShapeRole.Large`), the panel is at least 240dp wide, its rows are 56dp tall and their icons 28dp.

> Menüye verilen stil satırlarını da çizer; `PantrixMenuItem` ayrıca stil almaz. Verilen genişlik ve yükseklik temanın yoğunluğuyla ölçeklenir; köşeler ve simgenin boyutu ölçeklenmez.
The style given to a menu draws its rows too; `PantrixMenuItem` takes no style of its own. The width and the height that are given scale with the theme's density; the corners and the icon's size do not.

> `presentation = OverlayPresentation.Popover`: bir sheet'in köşeleri ve genişliği sheet'indir, panelin stili orada yalnızca satırları çizer; stil dar bir pencerede de görünsün diye menü paneldir.
`presentation = OverlayPresentation.Popover`: a sheet's corners and width are the sheet's, and there the panel's style draws only the rows; the menu is a panel so that the style shows in a narrow window too.

> Kendi renkleri
Its own colours

> `colors` menüye temanın değil, verilen renkleri verir: burada temanın hiçbir rolünde olmayan, uygulamanın kendi moru. `MenuColors`'ın yalnızca verilen alanları değişir, gerisi temanın kalır. Silen satır da (`destructive`) bu dolguda okunan bir renk alır: temanın `danger`'ı yalnızca temanın kendi zeminlerinde okunur.
`colors` gives the menu the colours that are set in place of the theme's: here the app's own purple, which is in none of the theme's roles. Only the fields of `MenuColors` that are set change, and the rest stay the theme's. The row that deletes (`destructive`) is given a colour that reads on this fill as well: the theme's `danger` reads on the theme's own grounds alone.

> Temanın ikinci ve soluk yazı renkleri yalnızca temanın kendi zeminleri içindir. Bu dolguda kısayol satırın renginde, seçilemeyen satır o rengin bir payında çizilir. Grupların arasındaki çizgiye renk verilmez: dolgunun üstünde o da satırın renginin bir payıdır.
The theme's secondary and disabled text colours are for the theme's own grounds alone. On this fill the shortcut is drawn in the row's colour, and a row that cannot be chosen in a share of that colour. The line between the groups is given no colour: on the fill it too is a share of the row's colour.

> Rolü olmayan bir dolguda `content` de verilir: o dolgunun üstünde neyin okunduğunu tema bilmez. Dolgu temanın bir rolünün rengiyse, `PantrixTheme.colors.primary.container` gibi, satırlar kendiliğinden o rolün eş rengini alır.
On a fill that no role has, `content` is given too: the theme does not know what reads on that fill. Where the fill is the colour of one of the theme's roles, such as `PantrixTheme.colors.primary.container`, the rows take the colour the theme pairs with it by themselves.

> Başka temadaki bir bölümde
In a part in another theme

> Sayfanın tersi renkte bir bölüm ve içinden açılan bir menü. Bölüm ikinci bir temadır (`PantrixTheme(darkTheme = …)`): açık sayfada koyu, koyu sayfada açık. Menü o temanın içinde çağrıldığı için onun renklerindedir: paneli pencerenin kökündeki kendi katmanında kurulsa da çağrıldığı yerin temasını taşır.
A part in the opposite colours of the page, and a menu opened from inside it. The part is a second theme (`PantrixTheme(darkTheme = …)`): dark on a light page, light on a dark one. The menu is called inside that theme, so it is in that theme's colours: though its panel is composed in a layer of its own at the root of the window, it carries the theme of the place it was called from.

> Dialog içinde
In a dialog

> Bir dialog'un içinden açılan menü. Menü dialog'un üstünde, kendi katmanındadır: geri hareketi ve Escape önce menüyü kapatır, dialog'u bir sonraki kapatır. Menünün dışına, dialog'un içine basmak da yalnızca menüyü kapatır.
A menu opened from inside a dialog. The menu is above the dialog, in a layer of its own: the back gesture and Escape close the menu first, and the dialog the next time. A press outside the menu but inside the dialog also closes the menu alone.

> Dar pencerede sheet
A sheet in a narrow window

> Aynı menü pencerenin genişliğine göre: karttaki pencere seçicisinden "Dar"ı seç, menü alttan bir sheet olarak açılır; "Geniş"te düğmenin yanında bir paneldir. Sheet'te satırlar sheet kadar geniştir, aşağı sürüklemek ya da scrim'e basmak kapatır, "Sil" kırmızı kalır. Kısayollar sheet'te yazılmaz: bir parmağın basacağı tuşları yoktur.
The same menu by the window's width: pick "Narrow" in the card's window selector and the menu opens as a sheet from the bottom; in "Wide" it is a panel beside the button. In the sheet the rows are as wide as the sheet, a drag down or a press on the scrim closes it, and "Delete" stays red. The shortcuts are not written in the sheet: they are no keys for a finger to press.

> Menü açılırken seçilir: açıkken pencere değişse de sheet sheet, panel panel kalır; sonraki açılış yeni pencereye göredir. Varsayılan budur; `presentation = OverlayPresentation.Adaptive` yalnızca görünsün diye yazılı.
The menu is chosen as it opens: while it is open the sheet stays a sheet and the panel a panel, even if the window changes; the next opening goes by the new window. This is the default; `presentation = OverlayPresentation.Adaptive` is written only so that it shows.

> Menüde kalan bir satır
A row that keeps the menu open

> Menüyü kapatmayan bir satır (`PantrixMenuItem(closes = false)`): "Rolü değiştir" menünün yerinde rolleri açar, bir geri satırıyla. Rol seçilince menü kapanır.
A row that does not close the menu (`PantrixMenuItem(closes = false)`): "Change role" opens the roles in the menu's place, with a way back. Choosing a role closes the menu.

> Bir öğenin eylemlerini o öğenin yanında açılan bir panelde listeler: bir "daha fazla" düğmesinin açtığı liste, bir satırın eylemleri. Scrim yoktur, sayfa çevresinde görünmeye devam eder; panel çapasının (`anchor`) yanında durur ve içerik kaydıkça onunla birlikte yer değiştirir.
A list of actions for one element, in a panel that opens beside it: what a "more" button opens, or the actions of a row. There is no scrim, and the page stays in view around it; the panel sits beside its anchor (`anchor`) and follows it as the content moves.

> Menü kendini kapatmaz. Bir satırı seçmek, dışına basmak, geri hareketi, Escape ve çapanın kaydırılıp görünmez olması `onDismissRequest`'i çağırır; kapatan, `visible`'ı false yapan çağırandır. Seçilen satırın `onClick`'i menüden kapanması istendikten sonra çağrılır: satır yalnızca ne yaptığını söyler, menüyü kapatmayı düşünmez. Dışarıya ilk basış yalnızca kapatır: altındaki şeye basılmış olmaz.
The menu does not close itself. Choosing a row, pressing outside, the back gesture, Escape and the anchor being scrolled out of view call `onDismissRequest`; what closes it is the caller, who makes `visible` false. The chosen row's `onClick` is called after the menu was asked to close: the row only says what it does, and does not think of closing the menu. The first press outside only closes it: what is underneath is not pressed.

> **Satırlar.** `PantrixMenuItem` bir etiket, önünde bir simge (`icon`), sonunda bir kısayol (`shortcut`) ve altında ikinci, daha küçük bir satır (`supportingText`, yazısı `supportingTextStyle`) alır. Grupların arasına bir `PantrixDivider` konur.
**Rows.** `PantrixMenuItem` takes a label, an icon before it (`icon`), a shortcut at its end (`shortcut`) and a second, smaller line under it (`supportingText`, its type `supportingTextStyle`). A `PantrixDivider` goes between groups.

> **Silen ve seçilemeyen satır.** `destructive` etiketi ve simgeyi menünün silme renginde çizer: verilmezse temanın `danger` rengi. `enabled = false` satırı soluk çizer: basılmaz ve odak almaz.
**A row that deletes, and one that cannot be chosen.** `destructive` draws the label and the icon in the menu's destructive colour: the theme's `danger` colour unless another is given. `enabled = false` draws the row faded: it takes no press and no focus.

> **Yön ve hiza.** `side` panelin çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl hizalanacağını söyler: söylenmezse altta, çapanın başından sarkar. İstenen yanda yer yoksa karşı yana geçer.
**Side and alignment.** `side` says which side of the anchor the panel opens on, and `alignment` how it lines up along that side: unless told otherwise it is below the anchor, hanging from its start edge. Where the side asked for has no room it takes the opposite side.

> **Pencerenin içinde.** Panel pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin `margin`'inden fazla yaklaşmaz: kenardaki bir çapada içeri kayar.
**Inside the window.** The panel never comes closer than the style's `margin` to the edges of the window, its system bars or the keyboard: at an anchor near an edge it shifts inwards.

> **Genişlik ve yükseklik.** Panel en uzun satırı kadar geniştir, stilin en dar ve en geniş genişliği arasında; daha uzun bir etiket tek satırda kesilir. En çok yüksekliğe sığmayan satırlar panelin içinde kayar.
**Width and height.** The panel is as wide as its longest row, between the style's narrowest and widest widths; a longer label is cut at one line. More rows than fit the tallest height scroll inside the panel.

> **Klavye.** Takılı bir klavyeyle açılınca odak ilk satırdadır. Ok tuşları satırlar arasında gezer ve sondan başa döner, Home ve End ilk ve son satıra gider, Tab da satırları gezer; Enter ve boşluk satırı seçer, Escape kapatır. Kapanınca odak menüyü açan kontrole döner. Menü açıkken altındaki sayfa odak göstermez.
**Keyboard.** When the menu is opened with a keyboard plugged in, the focus is on its first row. The arrow keys walk the rows and go round from the last to the first, Home and End go to the first row and the last, and Tab walks the rows as well; Enter and the space bar choose the row, and Escape closes the menu. Once it has closed, the focus is back on the control that opened it. While the menu is open the page under it shows no focus.

> **Dokunma.** Dokunarak açılınca hiçbir satır odak göstermez; ilk ok tuşu, Home ya da End klavyeyi devreye sokar.
**Touch.** When the menu is opened by a touch, no row shows the focus; the first arrow key, Home or End brings the keyboard into use.

> **Renkler ve stil.** `colors` (`MenuColors`) panelin ve satırların rengini, `style` (`MenuStyle`) köşeleri, genişlikleri, en çok yüksekliği ve satırın ölçülerini verir. Yalnızca verilen alanlar değişir, gerisi temanın kalır.
**Colours and style.** `colors` (`MenuColors`) gives the colour of the panel and of its rows, and `style` (`MenuStyle`) the corners, the widths, the tallest height and a row's dimensions. Only the fields that are set change, and the rest stay the theme's.

> **Ölçüler.** Panel Material 3'ün menüsüdür: 112 ile 280dp arası genişlikte, en çok 320dp yükseklikte; satırları 48dp, simgeleri 24dp'dir.
**Sizes.** The panel is Material 3's menu: between 112 and 280dp wide, at most 320dp tall; its rows are 48dp and its icons 24dp.

> **Ekran okuyucu.** Simge okunmaz, satırı etiketi söyler. Kısayol gösterilir ve okunur, ama bağlanmaz: tuşları bağlamak uygulamanın işidir.
**Screen reader.** The icon is not read: a screen reader is told the row's label alone. A shortcut is shown and read out, but never bound: binding the keys is the app's job.

> **Seçili satır.** Her biri tek bir şey seçen satırlar arasında, bir dil ya da bir sıra, geçerli olan `selected`'dır: sonunda etiketin renginde bir işaret durur ve TalkBack'e seçili olduğu söylenir.
**Chosen row.** Among rows that each choose one thing, a language or an order, the one in effect is `selected`: a check stands at its end, in the label's colour, and TalkBack is told it is selected.

> **Başlık.** `title` satırların üstünde soluk bir satırdır, dar pencerede sheet'in başlığı. `titleTrailing` o satırın sonuna başlığın yazısında ve renginde bir parça koyar: bir sayı.
**Title.** `title` is a quiet line over the rows, and the sheet's title in a narrow window. `titleTrailing` puts a piece at that line's end, in the title's type and colour: a count.

> **Dar pencerede sheet.** `presentation` varsayılanı `OverlayPresentation.Adaptive`: dar (`Compact`) bir pencerede menü alttan bir sheet'tir, daha geniş pencerede çapanın yanında bir panel. Sheet'te satırlar sheet kadar geniş ve dokunma hedefi kadar yüksektir, `title` sheet'in başlığıdır, aşağı sürüklemek kapatır; kısayollar yazılmaz. `Popover` ve `Sheet` her pencerede birini seçer. Menü açılırken seçilir, kapanana kadar değişmez.
**A sheet in a narrow window.** `presentation`'s default is `OverlayPresentation.Adaptive`: in a narrow (`Compact`) window the menu is a sheet from the bottom, in a wider one a panel beside the anchor. In the sheet the rows are as wide as the sheet and as tall as the touch target, `title` is the sheet's title, and a drag down closes it; the shortcuts are not written. `Popover` and `Sheet` choose one of the two in every window. It is chosen as the menu opens, and does not change until it closes.
