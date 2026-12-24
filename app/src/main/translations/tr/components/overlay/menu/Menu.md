# components/overlay/menu/Menu.kt

> A list of actions for one element, in a panel beside it; the arrows walk its rows, a row that is chosen asks it to close, and so do a press outside, Escape and back.
Bir öğe için, yanındaki bir panelde eylemler listesi; oklar satırlarında dolaşır, seçilen bir satır onu kapatır, dışarıya basmak, Escape ve geri de kapatır.

> dropdown menu, context menu, overflow menu, more actions, popup menu, kebab menu
açılır menü, bağlam menüsü, taşma menüsü, diğer eylemler, sağ tık menüsü, üç nokta menüsü

> A list of actions for one element, in a panel beside it: what a "more" button opens, or the actions of a row.
Bir öğenin eylemlerini o öğenin yanındaki bir panelde listeler: bir "daha fazla" düğmesinin açtığı liste ya da bir satırın eylemleri.

> It is anchored, not modal: nothing is dimmed, the app stays in view around it, and the panel follows its anchor as the content moves. It sits on `side` of the anchor, lined up as `alignment` says, while the window has room for it there, and takes the opposite side otherwise, never closer than the style's margin to the edges of the window, its system bars or the keyboard. It is as wide as its longest row, between the style's narrowest and widest, and more rows than fit its tallest height scroll.
Bir çapaya bağlıdır, modal değildir: scrim yoktur, uygulama çevresinde görünmeye devam eder ve içerik kaydıkça panel çapasıyla birlikte yer değiştirir. Pencerede orada yer oldukça çapanın `side` ile verilen yanında durur ve `alignment`'ın söylediği gibi hizalanır, yer yoksa karşı yana geçer. Pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin kenar boşluğundan fazla yaklaşmaz. En uzun satırı kadar geniştir, stilin en az ve en çok genişliği arasında. En çok yüksekliğine sığmayan satırlar kayar.

> The menu never hides itself. A press outside it, Escape and back call `onDismissRequest`, and so does the choosing of a row, before the row's own `onClick`: a row says what it does and nothing about the menu. The caller sets `visible` to false. The first press outside only asks to close: what is under it is not pressed.
Menü kendini hiçbir zaman kapatmaz. Dışına basmak, Escape ve geri tuşu `onDismissRequest`'i çağırır. Bir satırın seçilmesi de çağırır, satırın kendi `onClick`'inden önce: satır ne yaptığını söyler, menü hakkında hiçbir şey söylemez. `visible`'ı false yapan çağırandır. Dışarıya ilk basış yalnızca kapanmasını ister: altındaki şeye basılmış olmaz.

> Opened by the keyboard it takes the focus on its first row. The arrows walk the rows and go round from the last to the first, Home and End go to the first and the last, and Tab walks them as well, the rows being the only stops in the panel. Enter and the space bar choose the row, and Escape closes the menu. Opened by a touch or a click no row shows the focus, and the first of those keys brings the keyboard into use: an arrow down or Home on the first row, an arrow up or End on the last. Once the menu has closed the focus is on the anchor, on the control that opened it. While it is shown the app under it shows no focus, as under a dialog.
Klavyeyle açılınca odağı ilk satırına alır. Ok tuşları satırlar arasında gezer ve sondan başa döner, Home ve End ilk ve son satıra gider. Tab da satırları gezer: paneldeki tek duraklar satırlardır. Enter ve boşluk satırı seçer, Escape menüyü kapatır. Dokunarak ya da tıklayarak açılınca hiçbir satır odak göstermez ve bu tuşlardan ilki klavyeyi devreye sokar: aşağı ok ya da Home ilk satırda, yukarı ok ya da End son satırda. Menü kapanınca odak çapadadır, yani menüyü açan kontrolde. Menü açıkken altındaki uygulama, bir dialog'un altındaki gibi, odak göstermez.

> Its corners, its widths, its shadow and its rows' height are its style's (`MenuStyle`).
Köşeleri, genişlikleri, gölgesi ve satırlarının yüksekliği stilinindir (`MenuStyle`).

> **In a narrow window it is a sheet** (`presentation`): on a phone a panel beside a button is small under a finger, and a sheet from the bottom edge is within the thumb's reach. The rows are as wide as the sheet and as tall as Android's touch target, the sheet's title is the menu's `title`, and a drag down or a press on the scrim closes it as anything outside the panel does. A destructive row keeps its colour; a shortcut is not written in the sheet, which a finger uses and has no keys to press. The keyboard walks the rows as in the panel.
**Dar bir pencerede bir sheet'tir** (`presentation`): bir telefonda bir düğmenin yanındaki panel parmağın altında küçüktür, alt kenardan gelen bir sheet ise başparmağın erişimindedir. Satırlar sheet kadar geniş ve Android'in dokunma hedefi kadar yüksektir, sheet'in başlığı menünün `title`'ıdır, aşağı sürüklemek ya da scrim'e basmak onu, panelin dışındaki her şey gibi, kapatır. Yıkıcı bir satır rengini korur; parmağın kullandığı ve basılacak tuşu olmayan sheet'te kısayol yazılmaz. Klavye satırları paneldeki gibi gezer.

> whether the menu is shown. It enters and leaves with the theme's motion.
Menünün görünüp görünmediği. Temanın hareketiyle girer ve çıkar.

> called for a press outside, Escape, back, a row that is chosen and an anchor that is scrolled out of view. The menu stays until `visible` is false.
Dışına basılınca, Escape'e ya da geri tuşuna basılınca, bir satır seçilince ve çapası kaydırılıp görünmez olunca çağrılır. Menü, `visible` false olana kadar kalır.

> the control the menu belongs to, laid out where this is called and as that place asks: usually the button that opens it.
Menünün ait olduğu kontrol, çoğunlukla onu açan düğme. Menünün çağrıldığı yerde ve o yerin istediği gibi yerleşir.

> applied to the panel, inside its layer. Not to the anchor.
Panele, kendi katmanının içinde uygulanır. Çapaya uygulanmaz.

> the side of the anchor the panel prefers. `PopoverSide.Start` and `PopoverSide.End` follow the layout direction.
Panelin çapanın hangi yanını tercih ettiği. `PopoverSide.Start` ve `PopoverSide.End` yazı yönünü izler.

> how the panel lines up with the anchor along that side: from its start edge unless told otherwise, as a menu hangs from what opened it.
Panelin o yan boyunca çapayla nasıl hizalanacağı: başka türlü söylenmezse çapanın başlangıç kenarından, bir menünün kendisini açandan sarktığı gibi.

> this call's own style, which its rows are drawn with too: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili, satırları da onunla çizilir: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours, its rows' among them. Only the ones it sets change; the rest stay the theme's.
Bu çağrının kendi renkleri, satırlarınınkiler de içinde. Yalnızca verdikleri değişir, gerisi temanın kalır.

> how the menu is shown: a sheet in a narrow window and a panel beside its anchor in a wider one, by default; always the panel, or always the sheet. Chosen as the menu opens, it stays until it has closed.
menünün nasıl gösterildiği: varsayılan dar bir pencerede bir sheet, daha geniş pencerede çapanının yanında bir panel; her zaman panel ya da her zaman sheet. Menü açılırken seçilir, kapanana kadar kalır.

> what the menu's rows are for, `Copy the path of createdAt as`: a line over them in the panel, in the rows' quieter colour, which is not pressed and takes no focus, and the sheet's title in a narrow window. A screen reader hears it as the menu's name as it opens. Null for none, as the panel and the sheet have by default.
menünün satırlarının ne için olduğu, `createdAt'ın yolunu şöyle kopyala`: panelde satırların üstünde, satırların daha soluk renginde, basılmayan ve odak almayan bir satır; dar bir pencerede sheet'in başlığı. Ekran okuyucu onu menü açılırken menünün adı olarak duyar. Hiçbiri için null, panelin ve sheet'in varsayılanı gibi.

> what stands at the end of `title`'s line, in the title's type and colour, which it may set otherwise for itself: how many there are of what the rows choose from, `5 domains`. It is drawn only with a `title`, on the panel's line and on the sheet's alike, and a screen reader hears it after the title. Null for nothing there.
`title`'ın satırının sonunda, başlığın yazısında ve renginde duran şey; kendisi başka bir renk seçebilir: satırların arasından seçtiği şeyin kaç tane olduğu, `5 domains`. Yalnızca bir `title` ile çizilir, panelin satırında da sheet'inkinde de; ekran okuyucu onu başlıktan sonra duyar. Orada bir şey olmaması için null.

> a locale-independent key for automation: the panel's tag is `Menu_<tagKey>`, and its rows are named inside it, `Menu_<tagKey>.MenuItem_<row's key>`. A menu shown as a sheet has the same tags, on the sheet.
otomasyon için yerele bağlı olmayan bir anahtar: panelin etiketi `Menu_<tagKey>`'dir ve satırları onun içinde adlandırılır, `Menu_<tagKey>.MenuItem_<satırın anahtarı>`. Sheet olarak gösterilen bir menünün etiketleri aynıdır, sheet'in üstünde.

> the rows: `PantrixMenuItem`s, with a `PantrixDivider` between groups of them. Given no colour, that line is told by the rows' colour on a fill, as the panel's hairline is.
Satırlar: `PantrixMenuItem`'lar ve grupların arasında birer `PantrixDivider`. Renk verilmezse bu çizgi bir dolgunun üstünde satırların renginden çıkar, panelin çevresindeki ince çizgi gibi.

> One action in a `PantrixMenu`: a label, an optional icon before it and an optional shortcut after it. Among rows that each choose one thing, a language or an order, the one in effect is `selected`, with a check at its end.
Bir `PantrixMenu` içindeki tek bir eylem: bir etiket, istenirse önünde bir simge ve sonunda bir kısayol. Her biri tek bir şey seçen satırlar arasında, bir dil ya da bir sıralama, geçerli olan `selected`'dır ve sonunda bir işaret durur.

> Choosing it asks the menu to close, where it `closes` it, and then calls `onClick`. It is at least as tall as the style's row and as Android's touch target, and its label is cut at one line where the panel is at its widest.
Seçmek, satır menüyü kapatıyorsa (`closes`) menünün kapanmasını ister, sonra `onClick`'i çağırır. En az stilin satırı ve Android'in dokunma hedefi kadar yüksektir; panel en geniş hâlindeyken etiketi tek satırda kesilir.

> what the action does, in a word or two.
Eylemin ne yaptığı, bir iki sözcükle.

> called when the row is chosen, after the menu has been asked to close where the row `closes` it.
satır seçilince çağrılır; satır menüyü kapatıyorsa (`closes`) menünün kapanması istendikten sonra.

> applied to the row.
Satıra uygulanır.

> drawn before the label, at the style's icon size and in the label's colour. A picture of what the label says: a screen reader is told the label alone.
Etiketin önüne, stilin simge boyutunda ve etiketin renginde çizilir. Etiketin söylediğinin resmidir: ekran okuyucuya yalnızca etiket söylenir.

> the keys that do the same thing, such as "Ctrl+K", after the label. It is shown and read out, never bound: binding the keys is the app's.
Aynı işi yapan tuşlar, "Ctrl+K" gibi. Etiketten sonra durur. Gösterilir ve okunur, ama hiçbir zaman bağlanmaz: tuşları bağlamak uygulamanın işidir.

> whether the row can be chosen. One that cannot takes no press and no focus, and reports nothing.
Satırın seçilip seçilemeyeceği. Seçilemeyen satır basış da odak da almaz, hiçbir şey bildirmez.

> draws the label and the icon in the menu's destructive colour, for an action that deletes or cannot be undone.
Etiketi ve simgeyi menünün silme renginde çizer: silen ya da geri alınamayan bir eylem içindir.

> whether the row is the choice in effect among rows that each choose one thing: a check stands at its end, in the label's colour, and a screen reader is told it is selected.
satırın, her biri tek bir şey seçen satırlar arasında geçerli seçim olup olmadığı: sonunda etiketin renginde bir işaret durur ve ekran okuyucuya seçili olduğu söylenir.

> a second line under the label, smaller and in the shortcut's quieter colour: what the choice leads to, as a language's address under its name. The row grows to hold it, and a screen reader hears it after the label. It is cut at two lines.
Etiketin altında, daha küçük ve kısayolun daha sessiz renginde ikinci bir satır: bir dilin adının altındaki adresi gibi, seçimin neye götürdüğü. Satır onu taşıyacak kadar uzar ve ekran okuyucu onu etiketten sonra duyar. İki satırda kesilir.

> the type `supportingText` is set in: the theme's `footnote` unless given. Its colour stays the row's, quieter than the label and the disabled colour on a row that cannot be chosen.
`supportingText`'in yazı stili: verilmezse temanın `footnote` stili. Rengi satırınki kalır: etiketten sessiz, seçilemeyen bir satırda devre dışı rengi.

> a word or two at the row's end, in the shortcut's quieter colour: what the choice gives, as the path a way of copying writes beside its name. Unlike a shortcut it is written in a sheet too, and a screen reader hears it after the label. It is set in `trailingTextStyle`.
satırın sonunda, kısayolun daha soluk renginde bir iki sözcük: seçimin ne verdiği, bir kopyalama yolunun adının yanına yazdığı yol gibi. Kısayoldan farklı olarak bir sheet'te de yazılır, ekran okuyucu da onu etiketten sonra duyar. `trailingTextStyle` ile yazılır.

> the type `trailingText` is set in: the theme's `footnote` unless given, the code's for a path.
`trailingText`'in yazıldığı yazı: verilmezse temanın `footnote`'u, bir yol için kodunki.

> what leads the row in place of `icon`: a mark of the app's own, as a workspace's logo or its initials on a tile. It is given the label's colour as its content colour, and is a picture to a screen reader as the icon is, unless it says something of its own.
satırın başında `icon`'un yerine duran: uygulamanın kendi işareti, bir workspace'in logosu ya da bir karo üzerindeki baş harfleri gibi. İçerik rengi olarak etiketin rengini alır ve kendine ait bir şey söylemedikçe, ikon gibi, bir ekran okuyucu için bir resimdir.

> what stands after `trailingText` and before the shortcut and the check: a count on a badge, as the invitations waiting for the reader. It is given the shortcut's quieter colour as its content colour.
`trailingText`'ten sonra, kısayoldan ve işaretten önce duran: bir rozet üzerinde bir sayı, okuru bekleyen davetler gibi. İçerik rengi olarak kısayolun daha sessiz rengini alır.

> the type the label is set in: the style's (`MenuStyle.labelRole` and `labelWeight`) unless given, as a chosen workspace written heavier than the others. A colour in it writes the label of a row that can be chosen and is neither chosen nor destructive, as a quieter action under a list of choices; the row's own colour is kept otherwise, and for its icon and its check.
etiketin dizildiği yazı: verilmezse stilinki (`MenuStyle.labelRole` ve `labelWeight`); örneğin seçili bir workspace'in ötekilerden daha kalın yazılması. İçindeki renk, seçilebilen, ne seçili ne de yıkıcı olan bir satırın etiketini yazar; örneğin bir seçenek listesinin altındaki daha sessiz bir eylem. Aksi halde satırın kendi rengi korunur; simgesi ve onay işareti de onu alır.

> whether choosing the row asks the menu to close. A row that opens a part of the menu in its place, as the roles a member may be given under a "Change role" row with a way back, keeps it open: its `onClick` changes what the menu's content draws.
satırı seçmenin menünün kapanmasını isteyip istemediği. Menünün bir bölümünü onun yerinde açan bir satır, bir "Rolü değiştir" satırının altında bir üyeye verilebilecek roller gibi, geri dönüş yoluyla, menüyü açık tutar: `onClick`'i menünün içeriğinin çizdiğini değiştirir.

> a locale-independent key for automation: the row's tag is `MenuItem_<tagKey>`, inside the tag of a menu that has a key of its own.
Otomasyon için dilden bağımsız bir anahtar: satırın etiketi `MenuItem_<tagKey>` olur, kendi anahtarı olan bir menünün etiketinin içinde.
