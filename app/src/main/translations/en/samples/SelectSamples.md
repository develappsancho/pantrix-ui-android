# samples/SelectSamples.kt

> Tek seçim
One choice

> En yalın hâli: seçenekler, `selected` ve `onSelect`. Kutu seçileni, hiçbir şey seçili değilken `placeholder`'ı gösterir; `label` kutunun üstünde, `supportingText` altındadır.
At its plainest: the options, `selected` and `onSelect`. The box shows what is chosen, and `placeholder` while nothing is; `label` is above the box and `supportingText` below it.

> Kutuya bas: liste altında, kutuyla aynı genişlikte açılır ve kutu odaklı bir alan gibi çizilir. Bir seçeneğe basmak seçer ve kapatır; dışına basmak, geri hareketi ve Escape yalnızca kapatır. Kartın "Son olay" satırı `onSelect`'in en son ne istediğini yazar; öteki örneklerin çoğunda da aynı satır vardır.
Press the box: the list opens under it, as wide as the box, and the box is drawn as a field with the focus. A press on an option chooses it and closes the list; a press outside it, the back gesture and Escape only close it. The card's "Last event" line shows what `onSelect` last asked for; most of the other examples have the same line.

> "Ülke seçildi: ${COUNTRIES.first { it.value == code }.label}"
"Country selected: ${COUNTRIES.first { it.value == code }.label}"

> "Ülke"
"Country"

> "Bir ülke seçin"
"Choose a country"

> "Faturanız bu ülkenin vergisiyle kesilir."
"Your invoice is issued with this country's tax."

> "Dil seçildi: $name"
"Language selected: $name"

> "Dil seçiniz (Aranabilir)"
"Select a language (searchable)"

> "Bir dil seçin"
"Choose a language"

> "Dil ara…"
"Search languages…"

> "checkout_started"
"checkout_started"

> "ÖZEL OLAYLAR"
"CUSTOM EVENTS"

> "payment_failed"
"payment_failed"

> "Ana sayfa"
"Home"

> "EKRANLAR"
"SCREENS"

> "Sepet"
"Cart"

> "Adımın olayı"
"The step's event"

> "Olay ara…"
"Search events…"

> "Son 30 günde en az bir kez gönderilen olaylar"
"Events sent at least once in the last 30 days"

> "Yönetici"
"Admin"

> "Üyeleri ve faturayı yönetir"
"Manages the members and the billing"

> "Üye"
"Member"

> "Projeleri açar ve düzenler"
"Opens and edits projects"

> "İzleyici"
"Viewer"

> "Yalnızca okur"
"Only reads"

> "Yükleniyor"
"Loading"

> "Rol"
"Role"

> "Tam yetki"
"Full access"

> "Sınırlı"
"Limited"

> "“$query” ile eşleşen rol yok"
"No role matches “$query”"

> "Davetin rolünü seç"
"Pick the invitation's role"

> "Seçildi: ${PARTLY_DISABLED.first { it.value == value }.label}"
"Selected: ${PARTLY_DISABLED.first { it.value == value }.label}"

> "Seçenek"
"Option"

> "Bir seçenek seçin"
"Choose an option"

> "Klasör seçildi: ${FOLDERS.first { it.value == value }.label}"
"Folder selected: ${FOLDERS.first { it.value == value }.label}"

> "Klasör"
"Folder"

> "Çalışma alanı paneli kapatıldı"
"Workspace panel closed"

> "Çalışma alanı ara…"
"Search workspaces…"

> "Çalışma alanı ara"
"Search workspaces"

> "Çalışma alanları"
"Workspaces"

> "Eşleşen çalışma alanı yok"
"No workspaces match"

> "Çalışma alanı: ${workspace.name}"
"Workspace: ${workspace.name}"

> "Çalışma alanı oluştur'a basıldı"
"Create workspace was pressed"

> "Devam etmek için bir plan seçin"
"Choose a plan to continue"

> "Plan"
"Plan"

> "Bir plan seçin"
"Choose a plan"

> "Sonradan değiştirebilirsiniz."
"You can change it later."

> "Gönder"
"Send"

> "Form gönderildi: ${PLANS.first { it.value == plan.value }.label}"
"Form sent: ${PLANS.first { it.value == plan.value }.label}"

> "Sıfırla"
"Reset"

> "Form sıfırlandı"
"Form reset"

> "Planı yalnızca yönetici değiştirebilir."
"Only an administrator can change the plan."

> "Yıl seçildi: $it"
"Year selected: $it"

> "Doğum yılı"
"Year of birth"

> "Para birimi: ${CURRENCIES.first { it.value == code }.label}"
"Currency: ${CURRENCIES.first { it.value == code }.label}"

> "Para birimi"
"Currency"

> "Kaynak para birimi: ${CURRENCIES.first { it.value == code }.label}"
"Source currency: ${CURRENCIES.first { it.value == code }.label}"

> "Kaynak"
"Source"

> "Hedef para birimi: ${CURRENCIES.first { it.value == code }.label}"
"Target currency: ${CURRENCIES.first { it.value == code }.label}"

> "Hedef"
"Target"

> "Seçenekleri kadar geniş kutuda: ${CURRENCIES.first { it.value == code }.label}"
"In the box as wide as its options: ${CURRENCIES.first { it.value == code }.label}"

> "En yeni"
"Newest"

> "En ucuz"
"Cheapest"

> "En yakın"
"Nearest"

> "Sıralama"
"Sort order"

> "Plan seçildi: ${PLANS.first { it.value == value }.label}"
"Plan selected: ${PLANS.first { it.value == value }.label}"

> "Adresi düzenle"
"Edit address"

> "Adres penceresi kapatıldı"
"Address dialog closed"

> "Teslimat adresi"
"Delivery address"

> "Siparişin gönderileceği ülkeyi seçin."
"Choose the country the order will be sent to."

> "Tamam"
"OK"

> "Teslimat ülkesi: ${COUNTRIES.first { it.value == code }.label}"
"Delivery country: ${COUNTRIES.first { it.value == code }.label}"

> "Ülke ara…"
"Search countries…"

> "İstanbul"
"Istanbul"

> "Ankara"
"Ankara"

> "İzmir"
"Izmir"

> "Bursa"
"Bursa"

> "Antalya"
"Antalya"

> "Şehir"
"City"

> "Bölümde plan seçildi: ${PLANS.first { it.value == value }.label}"
"Plan selected in the part: ${PLANS.first { it.value == value }.label}"

> "${workspace.projects} proje"
"${workspace.projects} projects"

> "Çalışma alanı oluştur"
"Create workspace"

> "Rorty LIVE"
"Rorty LIVE"

> "RL"
"RL"

> "ücretsiz"
"free"

> "Rorty Staging"
"Rorty Staging"

> "RS"
"RS"

> "Pantrix Labs"
"Pantrix Labs"

> "PL"
"PL"

> "Türkiye"
"Türkiye"

> "Almanya"
"Germany"

> "Birleşik Krallık"
"United Kingdom"

> "Japonya"
"Japan"

> "Amerika Birleşik Devletleri"
"United States of America"

> "Kotlin"
"Kotlin"

> "Java"
"Java"

> "Swift"
"Swift"

> "Dart"
"Dart"

> "TypeScript"
"TypeScript"

> "JavaScript"
"JavaScript"

> "Python"
"Python"

> "Go"
"Go"

> "Rust"
"Rust"

> "C#"
"C#"

> "Ruby"
"Ruby"

> "Aktif Seçenek 1"
"Active option 1"

> "Devre Dışı Seçenek"
"Disabled option"

> "Aktif Seçenek 2"
"Active option 2"

> "Devre Dışı Seçenek 2"
"Disabled option 2"

> "Belgeler"
"Documents"

> "Sık kullanılanlar"
"Favourites"

> "Gelen kutusu"
"Inbox"

> "Ücretsiz"
"Free"

> "Pro"
"Pro"

> "Takım"
"Team"

> "Türk lirası"
"Turkish lira"

> "Euro"
"Euro"

> "Amerikan doları"
"US dollar"

> "İngiliz sterlini"
"Pound sterling"

> // Arama panel açılırken boşalır, kapanırken değil: panel solarken içindeki liste yerinden oynamaz.
// The search is emptied as the panel opens, not as it closes: the list inside does not move while the panel fades.

> // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
// The card's window is as tall as the example: the example is kept tall so that a sheet opened in a narrow window has room.

> Aranabilir
Searchable

> `searchable = true` listeye bir arama alanı koyar: yazdıkça seçenekler, etiketinde yazılanı taşıyanlara daralır ve liste kalan satırlar kadar kısalır. `searchPlaceholder` alanın boşken gösterdiği yazıdır.
`searchable = true` puts a search field in the list: as you type, the options narrow to those whose label holds what is typed, and the list gets as short as the rows that are left. `searchPlaceholder` is what the field shows while it is empty.

> Alan, liste açılınca odağı kendiliğinden almaz: ekran klavyesi alana dokunulunca açılır. Odak arama alanında kalır: oklar eşleşen satırlar arasında bir işareti gezdirir, klavyenin onay tuşu işaretli satırı seçer. Bir şey yazılır yazılmaz işaret ilk eşleşendedir. Klavye açılınca liste kutunun altında kalır ve kısalır.
The field does not take the focus by itself when the list opens: the on-screen keyboard opens when the field is touched. The focus stays in the search field: the arrows move a mark among the rows that match, and the keyboard's action key chooses the marked row. As soon as something is typed the mark is on the first match. When the keyboard comes up the list stays under the box and gets shorter.

> Gruplar ve not
Groups and a note

> Bir adımın olayı: özel olaylar ve ekranlar, her biri kendi grubunda (`SelectOption.group`). Bir grubun seçenekleri art arda verilir ve grubun adının altında durur; başlığın sonunda listede o gruptan kaç seçenek olduğu yazar, arama daralttıkça o da azalır. Başlık bir başlık olarak okunur, klavye onu atlar ve aramada bakılmaz.
A step's event: custom events and screens, each in its own group (`SelectOption.group`). A group's options are given one after another and stand under the group's name; at the end of the head the list writes how many of that group's options it holds, which drops as a search narrows it. The head is read as a heading, the keyboard passes over it, and a search does not look in it.

> `footer` listenin altına, aramadan bağımsız, sessiz renkte bir not koyar: burada listenin neyi tuttuğu. Grup başlıkları stilin yazısıyla, kalın yazılır (`SelectStyle.groupRole`, `groupWeight`).
`footer` puts a quiet note under the list, whatever is searched: here what the list holds. The group heads are set in the style's type, in bold (`SelectStyle.groupRole`, `groupWeight`).

> İşaret, not ve durumlar
Marks, notes and states

> Bir davetin rolü. Her seçeneğin önünde kendi işareti (`SelectOption.leading`), burada rolün renginde bir nokta, adının altında da ne yapabileceği (`supportingText`) durur. Kutu seçilenin işaretini gösterir; `trailing` onun ardına sessiz bir not koyar.
An invitation's role. Each option has a mark of its own before it (`SelectOption.leading`), here a dot in the role's colour, and under its name what it may do (`supportingText`). The box shows the chosen one's mark; `trailing` puts a quiet note after it.

> Kutu dar, liste ondan geniştir (`SelectStyle.minListWidth`): rollerin altındaki satırlar sığar. İşaret adın satırında durur.
The box is narrow and the list wider than it (`SelectStyle.minListWidth`): the lines under the roles fit. The mark stands on the name's line.

> Aramada hiçbir şey kalmazsa `empty` aranan sözcükle kendi sözlerini yazar. "Yükleniyor" açıkken (`loading`) listenin sonunda yer tutucu satırlar durur. Dar pencerede liste bir sayfa olarak açılır (`OverlayPresentation.Adaptive`) ve başlığı alanın etiketi değil `sheetTitle` olur.
Where a search leaves nothing, `empty` writes words of its own with what was searched. While "Loading" is on (`loading`), rows of placeholders stand at the list's end. In a narrow window the list opens as a sheet (`OverlayPresentation.Adaptive`), titled by `sheetTitle` and not by the field's label.

> Kısmi devre dışı
Partly disabled

> `SelectOption(enabled = false)` tek bir seçeneği kapatır. Seçenek listede kalır ve okunur, ama devre dışı renkle yazılır, basılmaz ve klavye onu atlar: seçilemeyen şey de orada olduğu bilinsin diye listeden çıkarılmaz.
`SelectOption(enabled = false)` disables a single option. The option stays in the list and is read, but it is written in the disabled colour, a press on it does nothing and the keyboard skips it: it is not taken out of the list, so that what cannot be chosen is known to be there too.

> Simgeli seçenekler
Options with icons

> `SelectOption(icon = …)` seçeneğin başına bir ikon koyar: ikon etiketin rengindedir ve ekran okuyucu onu atlar. Seçili satır dolgusuyla ve sonundaki onay işaretiyle belli olur. Kutu yalnızca seçilenin etiketini yazar.
`SelectOption(icon = …)` puts an icon at the start of the option: the icon is in the label's colour, and a screen reader passes over it. The selected row is marked by its fill and by the tick at its end. The box shows only the label of what is chosen.

> Çalışma alanı seçici
Workspace switcher

> Bu bir `PantrixSelect` değil. `PantrixSelect`'in seçenekleri tek satırlık bir etiket ve bir ikondur; avatar, alt metin ve alttaki eylem satırı gerektiğinde seçici `PantrixPopover` ile kurulur ve bunlar popover'ın içeriği olarak yazılır: `PantrixTextField`, `PantrixAvatar` ve `PantrixDivider` ile.
This is not a `PantrixSelect`. The options of `PantrixSelect` are a one-line label and an icon; when an avatar, a second line of text and an action row at the bottom are needed, the switcher is built with `PantrixPopover` and these are written as the popover's content: with `PantrixTextField`, `PantrixAvatar` and `PantrixDivider`.

> Tetikleyici bir avatar, ad ve plan satırıdır. Açılan panelde bir arama alanı, bir başlık, avatarlı ve alt metinli satırlar, seçili satırın sonunda onay işareti ve en altta yeni bir çalışma alanı açan satır vardır. Bir satıra basmak onu seçer ve paneli kapatır; arama, panel her açıldığında boş başlar.
The trigger is a row with an avatar, a name and a plan. The panel that opens has a search field, a heading, rows with an avatar and a second line of text, a tick at the end of the selected row and, at the bottom, a row that creates a new workspace. A press on a row selects it and closes the panel; the search starts empty each time the panel opens.

> Form alanı
Form field

> `field` alan `PantrixSelect` bir formun alanına bağlıdır: alanın değeri seçimdir, hatası yardım metninin yerini alır, kimliği otomasyon anahtarıdır (`Select_plan`). Yapılması zorunlu bir seçim, null ile başlayan bir alan ve `Rules.required` ile kurulur.
The `PantrixSelect` that takes a `field` is bound to a form's field: the field's value is the choice, its error takes the place of the supporting text, and its id is the automation key (`Select_plan`). A choice that has to be made is built with a field that starts at null and `Rules.required`.

> Bir şey seçmeden "Gönder"e bas: kuralın mesajı yardım metninin yerine geçer ve odak select'e gelir. Seçim alanı değiştirir ve "dokunuldu" sayar: bir plan seçilince mesaj kalkar. "Sıfırla" formu başa döndürür.
Press "Send" without picking anything: the rule's message takes the place of the supporting text and the focus comes to the select. A choice changes the field and marks it "touched": once a plan is chosen the message goes away. "Reset" takes the form back to the start.

> Hata ve devre dışı
Error and disabled

> `error = true` kutunun kenarını, etiketini ve alttaki metni temanın `danger` rolüne çevirir; alttaki metin TalkBack'e hata olarak söylenir. `enabled = false` kutuyu devre dışı renklerle çizer: kutu odak almaz ve liste açılmaz.
`error = true` turns the box's border, its label and the text below it to the theme's `danger` role; the text below is announced to TalkBack as the error. `enabled = false` draws the box in the disabled colours: the box takes no focus and the list does not open.

> İkisi de bir metin alanının o hâllerindeki gibi çizilir. Devre dışı select neyin seçili olduğunu yine gösterir.
Both are drawn as a text field is in those states. A disabled select still shows what is selected.

> Uzun liste
A long list

> Seçenekler listenin en çok yüksekliğini aşınca liste içinde kayar. Liste, seçili satır ortasına yakın görünecek biçimde açılır: burada altmış yılın otuz altıncısı seçilidir ve liste oraya kaymış olarak gelir.
When the options pass the list's tallest height, the list scrolls. The list opens with the selected row in view near its middle: here the thirty-sixth of sixty years is selected, and the list opens already scrolled to it.

> Klavyeyle açıldığında odak seçili satırdadır. Dokunarak açıldığında hiçbir satır odağı göstermez; ilk ok tuşu seçili satırdan devam eder.
Opened by the keyboard, the list has the focus on the selected row. Opened by a touch, no row shows the focus; the first arrow key moves on from the selected row.

> Genişlik
Width

> Genişlik verilmeyen select bir metin alanının en az genişliğindedir: ilk kutu böyledir. Bir satırda `Modifier.weight(1f)` ile satırdaki payı kadar geniş olur: ortadaki iki kutu satırı paylaşır.
A select given no width is as wide as a text field's least width: the first box is like this. In a row, with `Modifier.weight(1f)`, it is as wide as its share of the row: the two boxes in the middle share the row.

> Alttaki kutuya `Modifier.width(IntrinsicSize.Max)` verildi: select'e ne kadar geniş olacağı sorulur ve select seçeneklerinin gerektirdiğini söyler. Kutu en uzun seçeneği kadar geniştir, daha fazla değil; hangisi seçilirse seçilsin aynı kalır. Bir araç çubuğundaki ya da bir tablonun ayağındaki select böyle kurulur: `PantrixPageSize`'ın select'i de budur. Başka bir para birimi seç: kutu yerinde durur.
The box at the bottom is given `Modifier.width(IntrinsicSize.Max)`: the select is asked how wide it would be, and answers with what its options need. The box is as wide as its longest option and no wider, and stays so whichever is chosen. A select in a toolbar or in a table's foot is built this way: the select of `PantrixPageSize` is one too. Choose another currency: the box stands still.

> Liste her zaman kutusu kadardır. Kutuya sığmayan etiket tek satırda kesilir; seçenekleri kadar geniş olan kutuda hiçbir seçenek kesilmez, listedeki satırında da.
The list is always as wide as its box. A label that does not fit the box is cut off on one line; in the box that is as wide as its options no option is cut, nor in its row of the list.

> Etiketsiz
Without a label

> Bir araç çubuğundaki ya da bir listenin başındaki select'in etiketi olmaz. Adını TalkBack'e `contentDescription` söyler; açılan liste de o adla duyurulur.
A select in a toolbar or at the head of a list has no label. `contentDescription` tells TalkBack its name; the list that opens is announced by that name too.

> Etiket verilmediğinde kutunun üstünde yer ayrılmaz: select yalnızca kutusu kadar yer tutar.
When no label is given, no room is kept above the box: the select takes only as much room as its box.

> Kendi renkleri
Its own colours

> `colors` listenin, `fieldColors` kutunun renkleridir; ikisi de yalnızca verilen alanları değiştirir, verilmeyen temanın kalır. Burada seçili satırın dolgusu ve yazısı (`SelectColors`) ile kutunun odaklı kenarı (`TextFieldColors`) uygulamanın kendi rengindedir.
`colors` is the list's colours and `fieldColors` the box's; both change only the fields that are given, and what is not given stays the theme's. Here the selected row's fill and text (`SelectColors`) and the box's focused border (`TextFieldColors`) are in the app's own colour.

> Listeyi aç: kutunun kenarı uygulamanın morundadır, seçili satır da o morun yumuşak dolgusunda. Devre dışı bir select, renk verilse de temanın devre dışı renkleriyle çizilir.
Open the list: the box's border is in the app's purple, and the selected row in that purple's soft fill. A disabled select is drawn in the theme's disabled colours, even when colours are given.

> Stil
Style

> `style` listenin, `fieldStyle` kutunun geometrisidir. Burada listenin satırları 56dp'dir (`itemHeight`), liste en çok 180dp olur ve sığmayan seçenekler içinde kayar (`maxHeight`), kutuyla arasında 12dp boşluk vardır (`gap`). Kutunun köşeleri tam yuvarlaktır: `TextFieldStyle(shape = ShapeRole.Full)`.
`style` is the list's geometry and `fieldStyle` the box's. Here the list's rows are 56dp tall (`itemHeight`), the list is 180dp at its tallest and the options that do not fit scroll inside it (`maxHeight`), and there is a 12dp gap between it and the box (`gap`). The box's corners are fully round: `TextFieldStyle(shape = ShapeRole.Full)`.

> Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir. Liste, stil ne derse desin kutusu kadar geniştir ve bir satır 48dp'lik dokunma hedefinden kısa olmaz.
Only the fields that are given change; the rest comes from the theme's style. The list is as wide as its box whatever the style says, and a row is never shorter than the 48dp touch target.

> Dialog içinde
In a dialog

> Bir dialog'un içindeki select: liste dialog'un üstünde açılır. Geri hareketi ve Escape önce listeyi kapatır, dialog açık kalır; dialog ikincisinde kapanır.
A select inside a dialog: the list opens over the dialog. The back gesture and Escape close the list first, and the dialog stays open; the dialog closes on the second.

> "Adresi düzenle"ye bas, listeyi aç ve iki kez geri git: önce liste, sonra dialog kapanır. Buradaki select aranabilirdir.
Press "Edit address", open the list and go back twice: first the list closes, then the dialog. The select here is searchable.

> Dar pencerede sheet
A sheet in a narrow window

> `presentation = OverlayPresentation.Adaptive`: dar bir pencerede liste alttan bir sheet'tir, başlığı alanın etiketi, satırları sheet kadar geniş; daha geniş pencerede kutunun altında. "Dar"ı seç ve alana bas. Varsayılan her pencerede kutunun altıdır; `PantrixMultiSelect` de aynı parametreyi alır.
`presentation = OverlayPresentation.Adaptive`: in a narrow window the list is a sheet from the bottom, its title the field's label and its rows as wide as the sheet; in a wider one it is under the box. Pick "Narrow" and press the field. The default is under the box in every window; `PantrixMultiSelect` takes the same parameter.

> Başka temadaki bir bölümde
In a part in another theme

> Liste, çağrıldığı temanın renklerindedir. Buradaki bölüm sayfanın tersi renkte ikinci bir temadır (`PantrixTheme(darkTheme = …)`): sayfa açıksa koyu, koyuysa açık. Select o temanın içinde çağrıldığı için kutusu da açılan listesi de onun renklerindedir.
The list is in the colours of the theme it is called in. The part here is a second theme in the opposite colours to the page (`PantrixTheme(darkTheme = …)`): dark if the page is light, light if it is dark. The select is called inside that theme, so both its box and the list it opens are in that theme's colours.

> Tema bir zemin çizmez: bölümün zemini, temanın içindeki `PantrixSurface`'tir. Bu, sayfanın son örneğidir: altında yer kalmayınca liste kutunun üstünde açılır.
A theme draws no ground: the part's ground is the `PantrixSurface` inside the theme. This is the last example on the page: when there is no room left below it, the list opens above the box.

> Bir listeden tek bir seçim: bir ülke, bir para birimi, bir plan. Kutusu bir metin alanının kutusudur: etiketi üstünde, yardım ya da hata metni altında, sonunda bir ok. Kutuya basınca liste kutunun altında, kutuyla aynı genişlikte açılır.
One choice out of a list: a country, a currency, a plan. Its box is a text field's box: its label above, its supporting or error text below, a chevron at its end. A press on the box opens the list under the box, as wide as the box.

> Seçim bileşenin değil çağıranındır: `selected` verilir, `onSelect` yenisini ister. Bir seçeneğe basmak seçer ve listeyi kapatır; dışına basmak, geri hareketi, Escape ve kutunun kaydırılıp görünmez olması yalnızca kapatır.
The choice is the caller's and not the component's: `selected` is given, and `onSelect` asks for the new one. Pressing an option chooses it and closes the list; pressing outside, the back gesture, Escape and the box being scrolled out of view only close it.

> Okunacak kadar kısa ya da aranmaya değer bir liste içindir. Hepsi birden görünmesi gereken iki üç seçenek için radyo grubu ya da segment düğmesi, işler için menü, birden çok değer için `PantrixMultiSelect` kullanılır.
It is for a list short enough to read, or one worth searching. For two or three options that should all be in view at once, a radio group or a segment button is used; for actions, a menu; for more than one value, `PantrixMultiSelect`.

> **Bir alanın kutusu.** `label`, `placeholder`, `supportingText` ve `error` bir metin alanındaki gibidir. Liste açıkken kutu odaklı bir alan gibi çizilir.
**A field's box.** `label`, `placeholder`, `supportingText` and `error` are as they are in a text field. While the list is open the box is drawn as a field with the focus.

> **Seçili satır.** Seçili seçenek, satırının dolgusu ve sonundaki onay işaretiyle belli olur: yalnızca bir renkle değil. Liste, seçili satır görünür hâlde açılır.
**The selected row.** The selected option is marked by its row's fill and the tick at its end: not by a colour alone. The list opens with the selected row in view.

> **Listenin yeri.** Liste kutunun altında açılır ve orada kalır: altındaki yere sığmıyorsa o yer kadar kısalır ve içinde kayar. Altında üç satırına yer yoksa kutunun üstünde açılır. Açıldıktan sonra, ekran klavyesi gelip yeri daraltsa da, bir satırına yer oldukça yerinde kalır.
**Where the list goes.** The list opens under the box and stays there: if it does not fit the room below, it is only as tall as that room and scrolls inside it. If there is not room for three of its rows below, it opens above the box. Once it is open it stays where it is as long as there is room for one of its rows, even when the on-screen keyboard comes up and leaves less room.

> **Arama.** `searchable` listeye, seçenekleri etiketine göre daraltan bir arama alanı koyar; liste kalan satırlar kadar kısalır.
**Search.** `searchable` puts a search field in the list that narrows the options by their labels; the list gets as short as the rows that are left.

> **Seçenekler.** Bir `SelectOption` bir değer, bir etiket ve istenirse bir ikon taşır. `enabled = false` olan seçenek listede kalır ve okunur, ama seçilemez.
**Options.** A `SelectOption` carries a value, a label and, if wanted, an icon. An option with `enabled = false` stays in the list and is read, but cannot be chosen.

> **Gruplar ve not.** `SelectOption.group` seçenekleri gruplarının adı altında, listede kaç tane kaldığıyla birlikte toplar; grubun başı bir başlık olarak okunur ve klavye onu atlar. `footer` listenin altına sessiz renkte bir not koyar.
**Groups and a note.** `SelectOption.group` gathers options under their group's name, with how many of them the list holds; a group's head is read as a heading and the keyboard passes over it. `footer` puts a note under the list in the quiet colour.

> **Klavye.** Takılı bir klavyede Enter ya da boşluk listeyi açar ve odak seçili satıra gelir. Oklar satırlar arasında gezer ve sondan başa döner, Home ve End ilk ve son satıra gider, Enter ve boşluk seçer. Liste kapanınca odak yine kutudadır.
**Keyboard.** On a keyboard plugged in, Enter or the space bar opens the list, and the focus comes to the selected row. The arrows move through the rows and go round from the last to the first, Home and End go to the first and the last row, and Enter and the space bar choose. Once the list has closed the focus is on the box again.

> **Form.** `field` alan `PantrixSelect` seçimini, hatasını ve adını formun alanından alır.
**Form.** The `PantrixSelect` that takes a `field` gets its choice, its error and its name from the form's field.

> **Renkler ve stil.** Listenin renkleri `colors` (`SelectColors`), kutunun renkleri `fieldColors` (`TextFieldColors`) ile; listenin stili `style` (`SelectStyle`), kutunun stili `fieldStyle` (`TextFieldStyle`) ile verilir.
**Colours and style.** The list's colours are given with `colors` (`SelectColors`) and the box's with `fieldColors` (`TextFieldColors`); the list's style with `style` (`SelectStyle`) and the box's with `fieldStyle` (`TextFieldStyle`).

> **Ekran okuyucu.** Kutu, kapalı ya da açık bir açılır listedir; etiketi ve yardım metni onunla birlikte okunur. Etiketi olmayan bir select'in adını `contentDescription` verir.
**Screen reader.** The box is a drop-down list, collapsed or expanded; its label and its supporting text are read with it. `contentDescription` gives the name of a select that has no label.

> **Otomasyon.** `tagKey` kutuyu `Select_<tagKey>`, listesini `SelectList_<tagKey>`, arama alanını `SelectSearch_<tagKey>` diye etiketler. Seçenekler kutunun içinde adlandırılır: `Select_country.SelectOption_tr`.
**Automation.** `tagKey` tags the box `Select_<tagKey>`, its list `SelectList_<tagKey>` and its search field `SelectSearch_<tagKey>`. The options are named inside the box: `Select_country.SelectOption_tr`.
