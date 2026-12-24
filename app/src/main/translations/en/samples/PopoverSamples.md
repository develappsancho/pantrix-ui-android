# samples/PopoverSamples.kt

> Bilgi
Information

> En yalın hâli: bir satırın yanındaki bilgi düğmesi popover'ı açar; içinde satır hakkında daha fazlası ve bir bağlantı var. Popover'ın açık olup olmadığı ekranın durumudur (`visible`). Popover kendini kapatmaz: kapanmak istediğinde `onDismissRequest`'i çağırır, `visible`'ı false yapan bu koddur. İçindeki bir kontrole basmak kapanmasını istemez: bağlantı popover'ı kendi `onClick`'inde kapatır.
At its plainest: an info button beside a row opens the popover; it holds more about the row, and a link. Whether the popover is open is the screen's state (`visible`). The popover does not close itself: when it wants to close it calls `onDismissRequest`, and it is this code that sets `visible` to false. A press on a control inside it does not ask it to close: the link closes the popover in its own `onClick`.

> Dışına basmak, geri hareketi ve Escape kapatır. Klavyeyle açılınca odak bağlantıdadır; kapanınca düğmeye döner. Kartın "Son olay" satırı en son ne olduğunu söyler.
A press outside it, the back gesture and Escape close it. Opened by the keyboard, the focus is on the link; once it has closed, the focus is back on the button. The card's "Last event" line says what happened last.

> "Teslimat: Salı"
"Delivery: Tuesday"

> "Teslimat popover'ı kapatıldı"
"Delivery popover closed"

> "Teslimat ayrıntıları"
"Delivery details"

> "Teslimat"
"Delivery"

> "Salı günü 09.00 ile 12.00 arasında gelir. Kurye on dakika önce arar."
"It arrives on Tuesday between 09.00 and 12.00. The courier calls ten minutes before."

> "Kargoyu izle"
"Track the parcel"

> "Kargo izleme açıldı"
"Parcel tracking opened"

> "Popover kapatıldı"
"Popover closed"

> "Aç"
"Open"

> "side = ${side.name}, alignment = ${alignment.name}"
"side = ${side.name}, alignment = ${alignment.name}"

> "Kenardaki popover kapatıldı"
"Popover at the edge closed"

> "Paylaşım ayrıntıları"
"Sharing details"

> "Paylaşım"
"Sharing"

> "Bu klasörü üç kişi görebiliyor: Ada, Deniz ve Umut."
"Three people can see this folder: Ada, Deniz and Umut."

> "IBAN yardımı kapatıldı"
"IBAN help closed"

> "IBAN"
"IBAN"

> "TR00 0000 0000 0000 0000 0000 00"
"TR00 0000 0000 0000 0000 0000 00"

> "IBAN nedir?"
"What is an IBAN?"

> "TR ile başlayan 26 haneli hesap numarası. Banka uygulamanda hesap ayrıntılarında yazar."
"The 26-character account number that starts with TR. Your banking app shows it in the account details."

> "Silme onayı kapatıldı"
"Delete confirmation closed"

> "Dosyayı sil…"
"Delete file…"

> "Dosya silinsin mi?"
"Delete this file?"

> "Rapor.pdf her cihazdan kaldırılır."
"Report.pdf will be removed from every device."

> "Vazgeç"
"Cancel"

> "Silmekten vazgeçildi"
"Deletion cancelled"

> "Sil"
"Delete"

> "Dosya silindi"
"File deleted"

> "Çerez tercihi"
"Cookie preferences"

> "Çerezler"
"Cookies"

> "Ölçüm çerezlerine izin veriyor musun?"
"Do you allow analytics cookies?"

> "Yalnız gerekli"
"Necessary only"

> "Yalnız gerekli çerezler"
"Necessary cookies only"

> "İzin ver"
"Allow"

> "Çerezlere izin verildi"
"Cookies allowed"

> "Sürüm notları kapatıldı"
"Release notes closed"

> "Sürüm notları"
"Release notes"

> "$number. değişiklik: küçük bir düzeltme."
"Change $number: a small fix."

> "Kısayollar"
"Shortcuts"

> "Takılı bir klavyede Ctrl+F arar, F5 yeniler. Del seçili dosyayı siler; geri almak için Ctrl+Z."
"On a keyboard plugged in, Ctrl+F searches and F5 refreshes. Del deletes the selected file; Ctrl+Z undoes it."

> "Tarih"
"Date"

> "Son yedi gün"
"The last seven days"

> "Durum"
"Status"

> "Açık olanlar"
"Open ones"

> "Ekip"
"Team"

> "Ödeme"
"Payments"

> "Pro popover'ı kapatıldı"
"Pro popover closed"

> "Pro nedir?"
"What is Pro?"

> "Pro"
"Pro"

> "Sınırsız proje, paylaşılan klasörler ve öncelikli destek."
"Unlimited projects, shared folders and priority support."

> "Bölümün popover'ı kapatıldı"
"The part's popover closed"

> "Bu bölümden aç"
"Open from this part"

> "Bu bölüm"
"This part"

> "Bölümün temasında açıldı."
"Opened in the part's theme."

> "Salı günü dokuz ile on iki arasında gelir; kurye on dakika önce arar."
"It arrives on Tuesday between nine and twelve; the courier calls ten minutes ahead."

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

> "Projeler"
"Projects"

> "Pantrix Shop"
"Pantrix Shop"

> "Pantrix Console"
"Pantrix Console"

> // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
// The card's window is as tall as the example: the example is kept tall so that a sheet opened in a narrow window has room.

> Yön ve hiza
Side and alignment

> `side` popover'ın çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl hizalanacağını söyler. Söylenmezse popover altta açılır ve çapaya ortalanır: `PopoverSide.Bottom` ve `PopoverAlignment.Center`.
`side` says which side of the anchor the popover opens on, `alignment` how it lines up along that side. Left unsaid, the popover opens below the anchor and is centred on it: `PopoverSide.Bottom` and `PopoverAlignment.Center`.

> Baş ve Son yazı yönüne göre değişir: soldan sağa bir düzende Baş soldur. Popover çapanın yanındayken (Baş ya da Son) hiza dikeydir: Baş üst kenarları, Son alt kenarları buluşturur.
Start and End follow the reading direction: in a left-to-right layout Start is the left. While the popover is beside the anchor (Start or End) the alignment is vertical: Start makes the top edges meet, End the bottom edges.

> İstenen yanda yer yoksa popover karşı yana geçer: Üst'ü seç ve düğme pencerenin üst kenarına yakınken aç. İki yanda da yer yoksa popover istenen yanda kalır ve pencerenin içine, çapanın üstüne kayar.
Where the side that is asked for has no room, the popover takes the opposite side: pick Top and open it while the button is near the top edge of the window. With no room on either side the popover stays on the side that was asked for and slides into the window, over the anchor.

> Kenarda
At the edge

> Pencerenin bitiş kenarına yakın bir çapa. Popover çapasına ortalanır; çapa kenara yakınken ortalanan popover pencereden taşardı. Taşmaz: kenardan stilin `margin`'i kadar içeride kalacak şekilde kayar.
An anchor near the end edge of the window. A popover is centred on its anchor; with the anchor near the edge, a centred popover would run out of the window. It does not: it slides so that it stays the style's `margin` in from the edge.

> Popover yerini gerçek pencereye göre seçer, bir kartın pencere seçicisinin örneğine verdiği pencereye göre değil; bu kartta o seçici bu yüzden yoktur. Dik tutulan bir telefonda popover kenardan içeri kayar; bir tablette kartın yanında popover'a yer kalır, orada popover kaymaz, düğmeye ortalanır.
A popover picks its place by the real window, not by the window a card's window selector gives its example; that is why this card has no such selector. On a phone held upright the popover slides in from the edge; on a tablet there is room for the popover beside the card, and there the popover does not slide, and is centred on the button.

> Alanın yanında
Beside a field

> Bir alanın ne beklediğini söyleyen popover. Çapa alanın tamamıdır: popover alanın altında, `alignment = PopoverAlignment.End` ile sonuna hizalı açılır. Açan, alanın sonundaki bilgi düğmesidir.
A popover that says what a field expects. The anchor is the whole field: the popover opens under the field, lined up with its end by `alignment = PopoverAlignment.End`. What opens it is the info button at the end of the field.

> Popover açıkken altındaki sayfa odak göstermez: alana yazarken açarsan, popover açıkken alan durgun çizilir. Kapanınca odak yine çapadadır.
While the popover is open the page under it shows no focus: open it while you are typing in the field, and the field is drawn at rest for as long as the popover is open. Once it has closed, the focus is on the anchor again.

> Onay
Confirmation

> Küçük bir onay: geniş bir pencerede bir dialog yerine, işin başladığı düğmenin yanında. İçinde bir cümle ve iki düğme var; her düğme popover'ı kendi `onClick`'inde kapatır.
A small confirmation: in a wide window, beside the button the action starts from, in place of a dialog. It holds a sentence and two buttons; each button closes the popover in its own `onClick`.

> Güvenli seçenek önce gelir: klavyeyle açılınca odak ilk kontrolde, "Vazgeç"tedir. `alignment = PopoverAlignment.Start` popover'ı düğmenin başına hizalar.
The safe choice comes first: opened by the keyboard, the focus is on the first control, "Cancel". `alignment = PopoverAlignment.Start` lines the popover up with the start of the button.

> Seçmek zorunlu
A required choice

> `dismissible = false`: dışına basmak, geri hareketi ve Escape bir şey yapmaz, TalkBack'in kapatma eylemi de yoktur. Kapatması gereken şey içindedir: çıkış iki düğmedir. `dismissible` yalnızca böyle, içindeki bir şeyin kapattığı bir popover için false yapılır.
`dismissible = false`: a press outside it, the back gesture and Escape do nothing, and TalkBack has no dismiss action either. What has to close it is inside it: the two buttons are the way out. `dismissible` is set to false only for a popover like this, one that something inside it closes.

> `onDismissRequest` boş bırakıldı: bu popover'da hiç çağrılmaz.
`onDismissRequest` was left empty: in this popover it is never called.

> Uzun içerik
Long content

> Otuz satır stilin en çok yüksekliğine (`PopoverStyle.maxHeight`) sığmaz: popover o yükseklikte kalır, başlık yerinde durur ve içerik altında kayar.
Thirty lines do not fit in the style's tallest height (`PopoverStyle.maxHeight`): the popover stays at that height, the title stays where it is, and the content scrolls under it.

> İçinde odaklanacak bir kontrol yoktur. Bu yüzden klavyede odağı popover'ın kendisi alır ve kaydıran tuşlar içeriği kaydırır: ok tuşları, Page Up ve Page Down, boşluk, Home ve End.
It holds no control to take the focus. So with the keyboard the popover itself takes the focus, and the scrolling keys scroll the content: the arrow keys, Page Up and Page Down, the space bar, Home and End.

> Kendi stili
Its own style

> `style` yalnızca bu popover'ın geometrisini değiştirir: `PopoverStyle`'ın verilen alanları değişir, gerisi temanın stilinden gelir. Burada popover en çok 220dp genişliğindedir ve metin o genişlikte satır atlar; köşeleri temanın büyük köşesidir (`ShapeRole.Large`) ve çapasından 16dp uzakta durur.
`style` changes the geometry of this popover alone: the fields of `PopoverStyle` that are given change, and the rest comes from the theme's style. Here the popover is 220dp wide at the most and the text wraps at that width; its corners are the theme's large corner (`ShapeRole.Large`), and it sits 16dp from its anchor.

> Çapaya uzaklık (`gap`) temanın yoğunluğuyla ölçeklenir; en çok genişlik ve köşeler ölçeklenmez.
The distance to the anchor (`gap`) scales with the theme's density; the widest width and the corners do not.

> Yan yana popover'lar
Popovers side by side

> Yan yana birkaç popover açan bir süzgeç satırı: `passesPresses = true` ile dışarı basış popover'ı kapatır ve bastığı şeye de ulaşır. "Tarih" açıkken "Durum"a bas: tek basışta birinden ötekine geçer. Verilmezse ilk basış yalnızca kapatır, ikincisi açar.
A row of filters that opens several popovers side by side: with `passesPresses = true` a press outside closes the popover and reaches what it lands on too. Press "Status" while "Date" is open: one press goes from one to the other. Without it the first press only closes, and the second one opens.

> Kendi renkleri
Its own colours

> `colors` popover'a temanın değil, verilen renkleri verir: burada temanın hiçbir rolünde olmayan, uygulamanın kendi moru. `PopoverColors`'ın yalnızca verilen alanları değişir, gerisi temanın kalır.
`colors` gives the popover the colours that are given, not the theme's: here the app's own purple, which none of the theme's roles has. Only the fields of `PopoverColors` that are given change; the rest stay the theme's.

> `content` içindekilerin rengidir: rengi olmayan metin ve ikon onunla yazılır, aralarındaki çizgi onun bir payıdır, başlık da başka bir renk verilmedikçe odur. Dolgu temanın bir rolünün rengiyse, `PantrixTheme.colors.info.container` gibi, hepsi kendiliğinden o rolün eş rengini alır.
`content` is the colour of what is inside: a text and an icon with no colour of their own are written in it, a line between them is a share of it, and the title has it too unless it is given another. Where the fill is a role's colour of the theme's, such as `PantrixTheme.colors.info.container`, all of them take that role's pair by themselves.

> Başka temadaki bir bölümde
In a part in another theme

> Sayfanın tersi renkte bir bölüm ve içinden açılan bir popover. Bölüm ikinci bir temadır (`PantrixTheme(darkTheme = …)`): açık sayfada koyu, koyu sayfada açık. Popover o temanın içinde çağrıldığı için onun renklerindedir: katmanı pencerenin kökünde kurulsa da çağrıldığı yerin temasını taşır.
A part in the opposite colours to the page, and a popover opened from inside it. The part is a second theme (`PantrixTheme(darkTheme = …)`): dark on a light page, light on a dark one. Because the popover is called inside that theme it is in its colours: though its layer is composed at the root of the window, it carries the theme of the place it is called from.

> Dar pencerede sheet
A sheet in a narrow window

> `presentation = OverlayPresentation.Adaptive`: dar bir pencerede popover alttan bir sheet olur, başlığı sheet'in başlığı, içeriği altında; daha geniş pencerede düğmenin yanında bir popover. Karttaki pencere seçicisinden "Dar" ile "Geniş" arasında geç. Popover'ın varsayılanı her pencerede `Popover`'dır: bir bilgi kutusu çoğu zaman yanında kalmalıdır.
`presentation = OverlayPresentation.Adaptive`: in a narrow window the popover becomes a sheet from the bottom, its title the sheet's title and its content under it; in a wider window it is a popover beside the button. Switch between "Narrow" and "Wide" in the card's window selector. A popover's default is `Popover` in every window: an information box should mostly stay beside what it is about.

> Kendi boşluğu ve gölgesi
Its own room and shadow

> Popover'ın kendi iç boşluğu ve gölgesi (`PopoverStyle.padding`, `shadow`): burada kenarın içinde 12dp ve temanın gölge ölçeğinin büyük adımı, bir konsolun menüleri ve dialog'ları gibi. İçinde kendi listesi olan bir seçici daha az boşluk ister.
The popover's own padding and shadow (`PopoverStyle.padding`, `shadow`): here 12dp inside its edge and the large step of the theme's shadow scale, as a console's menus and dialogs have. A picker that holds a list of its own takes less room.

> Bir öğenin yanında açılan ve o öğe hakkında, öğenin kendisinin gösterebileceğinden fazlasını gösteren katman: bir durumun ne anlama geldiği, bir alanın ne beklediği, bir satır için birkaç kontrol. Scrim yoktur, sayfa çevresinde görünmeye devam eder; popover çapasının (`anchor`) yanında durur ve içerik kaydıkça onunla birlikte yer değiştirir.
A layer that opens beside an element and shows more about it than the element itself can: what a status means, what a field expects, a few controls for one row. There is no scrim, and the page stays in view around it; the popover sits beside its anchor (`anchor`) and moves with it as the content scrolls.

> Popover kendini kapatmaz. Dışına basmak, geri hareketi, Escape ve çapanın kaydırılıp görünmez olması `onDismissRequest`'i çağırır; kapatan, `visible`'ı false yapan çağırandır. Dışarıya ilk basış yalnızca kapatır: altındaki şeye basılmış olmaz, bu yüzden çapaya basmak popover'ı kapatır ve yeniden açmaz.
The popover does not close itself. Pressing outside, the back gesture, Escape and the anchor being scrolled out of view call `onDismissRequest`; what closes it is the caller, who makes `visible` false. The first press outside only closes it: what is underneath is not pressed, so a press on the anchor closes the popover and does not open it again.

> Kapalı bir popover çapasından başka hiçbir şey kurmaz: ağaçta `visible = false` ile durur ve temanın hareketiyle girer ve çıkar. Açıkken kompozisyondan çıkarılan popover hareketsiz, birden gider.
A closed popover composes nothing but its anchor: it stays in the tree with `visible = false`, and enters and leaves with the theme's motion. A popover that is taken out of the composition while it is open goes at once, without motion.

> **Başlık.** `title` popover'ın başında durur ve içerik kayarken yerinde kalır. Bir satırdan uzun her popover'a verilir.
**Title.** `title` stands at the top of the popover and stays in place while the content scrolls. Every popover of more than a line is given one.

> **İçerik.** `content` başlığın altında bir sütundur: bir metin, bir bağlantı, birkaç düğme.
**Content.** `content` is a column under the title: a text, a link, a few buttons.

> **Yön ve hiza.** `side` popover'ın çapanın hangi yanında açılacağını, `alignment` o yan boyunca nasıl hizalanacağını söyler: söylenmezse altta açılır ve çapaya ortalanır. İstenen yanda yer yoksa karşı yana geçer.
**Side and alignment.** `side` says which side of the anchor the popover opens on, `alignment` how it lines up along that side: left unsaid, it opens below the anchor and is centred on it. Where the side that is asked for has no room, it takes the opposite side.

> **Pencerenin içinde.** Pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin `margin`'inden fazla yaklaşmaz ve o yerden büyük olmaz: içeriği satır atlar, sığmayan başlığın altında kayar.
**Inside the window.** It comes no closer than the style's `margin` to the edges of the window, the system bars and the keyboard, and is no larger than that room: its content wraps, and what does not fit scrolls under the title.

> **Kapatılamayan popover.** `dismissible = false` ile dışına basmak, geri hareketi ve Escape kapanmasını istemez: yalnızca içindeki bir şeyin kapattığı popover için.
**A popover that cannot be dismissed.** With `dismissible = false`, a press outside it, the back gesture and Escape do not ask it to close: only for a popover that something inside it closes.

> **Klavye.** Takılı bir klavyeyle açılınca odağı alır: ilk kontrolü, kontrolü yoksa popover'ın kendisi. O zaman ok tuşları, Page Up ve Page Down, boşluk, Home ve End içeriği kaydırır. Tab içinde kalır; kapanınca odak çapaya, onu açan kontrole döner.
**Keyboard.** Opened with a keyboard plugged in it takes the focus: its first control does, or the popover itself where it has none. Then the arrow keys, Page Up and Page Down, the space bar, Home and End scroll the content. Tab stays inside it; once it has closed, the focus goes back to the anchor, the control that opened it.

> **Dokunma.** Dokunarak açılınca odak olduğu yerde kalır; klavye devreye girince popover odağı alır. Açıkken altındaki sayfa odak göstermez.
**Touch.** Opened by a touch it leaves the focus where it was; once the keyboard comes into use the popover takes the focus. While it is open the page under it shows no focus.

> **Renkler ve stil.** `colors` (`PopoverColors`) dolguyu, başlığın, içindekilerin ve kenar çizgisinin rengini; `style` (`PopoverStyle`) köşeleri, genişlikleri, en çok yüksekliği, gölgeyi ve çapaya uzaklığı verir. Yalnızca verilen alanlar değişir, gerisi temanın kalır.
**Colours and style.** `colors` (`PopoverColors`) gives the fill and the colours of the title, of what is inside and of the edge; `style` (`PopoverStyle`) the corners, the widths, the greatest height, the shadow and the distance to the anchor. Only the fields that are given change; the rest stay the theme's.

> **Ölçüler.** Popover 112 ile 320dp arası genişlikte, en çok 320dp yükseklikte, temanın orta köşesiyle ve çapasından 8dp uzakta durur.
**Sizes.** The popover is between 112 and 320dp wide, at most 320dp tall, with the theme's medium corner, and stands 8dp from its anchor.

> **Ekran okuyucu.** Popover açılırken başlığı duyurulur; başlık içeriğin başlığıdır. Çevresinde basılacak bir scrim olmadığı için TalkBack onu kendi kapatma eylemiyle kapatır.
**Screen reader.** The popover's title is announced as it opens; the title is the heading of the content. Since there is no scrim around it to press, TalkBack closes it with its own dismiss action.
