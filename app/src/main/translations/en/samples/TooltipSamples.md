# samples/TooltipSamples.kt

> Araç çubuğu
Toolbar

> En yalın hâli: `PantrixTooltip` adını gösterdiği kontrolü sarar. Yalnızca ikon gösteren dört düğmenin adını tooltip gösterir, TalkBack'e `contentDescription` söyler: ikisi aynı sözcüklerdir.
At its plainest: `PantrixTooltip` wraps the control it names. Four buttons show only an icon: the tooltip shows each one's name and `contentDescription` says it to TalkBack. The two are the same words.

> Bir düğmeye parmakla uzun bas, fareyle üzerinde dur ya da klavyeyle odaklan: adı çıkar. Kısa dokunuş ve tıklama düğmeye basar; adı soran uzun basış basmaz. Kartın "Son olay" satırı en son hangi düğmeye basıldığını söyler.
Long-press a button with a finger, rest the mouse on it or focus it with the keyboard: its name comes up. A tap and a click press the button; the long press that asks for the name does not. The card's "Last event" line says which button was pressed last.

> "Yenile"
"Refresh"

> "Yenile düğmesine basıldı"
"Refresh button pressed"

> "Ara"
"Search"

> "Ara düğmesine basıldı"
"Search button pressed"

> "Yakınlaştır"
"Zoom in"

> "Yakınlaştır düğmesine basıldı"
"Zoom in button pressed"

> "Uzaklaştır"
"Zoom out"

> "Uzaklaştır düğmesine basıldı"
"Zoom out button pressed"

> "side = ${side.name}"
"side = ${side.name}"

> "Uzun bas"
"Press long"

> "2026 üçüncü çeyrek satış raporu, kuzey bölgesi, ikinci taslak ve notlar.pdf"
"2026 third quarter sales report, northern region, second draft and notes.pdf"

> "Sık kullanılanlara ekle"
"Add to favourites"

> "Sık kullanılanlara eklendi"
"Added to favourites"

> "İpucunu göster"
"Show hint"

> "Gizle"
"Hide"

> "Bu düğmenin tooltip'i açık"
"This button's tooltip is on"

> "Kaydet"
"Save"

> "Kaydet düğmesine basıldı"
"Save button pressed"

> "Takvim"
"Calendar"

> "Gelen kutusu"
"Inbox"

> "Pro özelliği"
"Pro feature"

> "Pro özelliği düğmesine basıldı"
"Pro feature button pressed"

> "Diğer popover'ı kapatıldı"
"More popover closed"

> "Diğer"
"More"

> "Yeniden adlandır, taşı ya da sil."
"Rename, move or delete."

> "Dosya ayrıntıları…"
"File details…"

> "Dosya ayrıntıları kapatıldı"
"File details closed"

> "Rapor.pdf"
"Report.pdf"

> "2,4 MB. Dün değiştirildi."
"2,4 MB. Modified yesterday."

> "Kapat"
"Close"

> "Sık kullanılanlara ekle düğmesine basıldı"
"Add to favourites button pressed"

> "Klasöre taşı"
"Move to folder"

> "Klasöre taşı düğmesine basıldı"
"Move to folder button pressed"

> "Dosyalar"
"Files"

> "Dosyalar düğmesine basıldı (ikon)"
"Files button pressed (icon)"

> "Dosyalar düğmesine basıldı (yazılı)"
"Files button pressed (text)"

> "3 sn sonra genişlet"
"Widen in 3 seconds"

> "3 sn sonra daralt"
"Narrow in 3 seconds"

> "Yer daraldı"
"Room narrowed"

> "Yer genişledi"
"Room widened"

> "Bilgi popover'ı kapatıldı"
"Info popover closed"

> "Bilgi"
"Info"

> "Dar yerdeyiz."
"It is narrow here."

> "Geniş yerdeyiz."
"It is wide here."

> "Üst"
"Top"

> "Alt"
"Bottom"

> "Baş"
"Start"

> "Son"
"End"

> // Tooltip düğmenin adını gösterir, yeni bir şey söylemez: TalkBack düğmeyi okur, etiketi değil.
// The tooltip shows the button's name and says nothing new: TalkBack reads the button, not the label.

> Yön
Side

> `side` etiketin kontrolün hangi yanında duracağını söyler; etiket o yanda kontrole ortalanır. Söylenmezse üstte durur: `PopoverSide.Top`. Baş ve Son yazı yönüne göre değişir: soldan sağa bir düzende Baş soldur. İstenen yanda yer yoksa etiket karşı yana geçer.
`side` says which side of the control the label sits on; the label is centred on the control on that side. By default it sits above the control: `PopoverSide.Top`. Start and End follow the reading direction: in a left-to-right layout Start is the left. Where the side asked for has no room, the label takes the opposite side.

> Kesilen etiket
Truncated label

> Sütununa sığmadığı için tek satırda kesilen bir dosya adı: tooltip adın tamamını gösterir. Etiket stilin en çok genişliğinden (`TooltipStyle.maxWidth`) geniş olmaz; uzun ad onda satır atlar.
A file name cut short on one line because it does not fit its column: the tooltip shows the name in full. The tooltip's label is never wider than the style's maximum width (`TooltipStyle.maxWidth`); the long name wraps inside it.

> Çapa burada basılan bir kontrol değil, yalnızca okunan bir metindir: parmakla uzun basınca ya da fareyle üzerinde durunca etiket çıkar.
The anchor here is not a control that is pressed but a text that is only read: the label comes up when a finger long-presses it or the mouse rests on it.

> Ekranın gösterdiği ipucu
A hint the screen brings up

> Etiketin açık olup olmadığı bir durumdur ve ekran onu kendisi tutabilir: `rememberPantrixTooltipState()`. `hint.show()` etiketi kimse kontrole dokunmadan çıkarır: ilk açılışta bir ipucu, az önce değişen bir kontrolün adı. `hint.dismiss()` ya da başka bir yere basmak kaldırır.
Whether the label is up is a state, and the screen can hold it itself: `rememberPantrixTooltipState()`. `hint.show()` brings the label up without anyone touching the control: a hint on the first run, the name of a control that has just changed. `hint.dismiss()` puts it away, and so does a press anywhere else.

> Uzun basış, fare ve klavye de aynı durumu değiştirir: `hint.visible` etiketin açık olup olmadığını her zaman doğru söyler.
A long press, the mouse and the keyboard change that same state too: `hint.visible` always tells the truth about whether the label is up.

> Kapatılabilir
Can be turned off

> `enabled = false` iken hiçbir şey etiketi çıkarmaz; açıkken çıkmış olan da kalkar. Adı zaten görünen bir kontrol içindir. Anahtarı aç: düğmenin tooltip'i çalışmaya başlar.
While `enabled = false` nothing brings the label up, and a label that is already up is put away. It is for a control whose name is already in view. Turn the switch on: the button's tooltip starts working.

> Kendi stili
Its own style

> `style` yalnızca bu tooltip'in geometrisini değiştirir: `TooltipStyle`'ın verilen alanları değişir, gerisi temanın stilinden gelir. İlk düğmenin etiketi fare üzerine gelir gelmez çıkar: `pointerRestMillis = 0`. İkincisinin etiketi tam yuvarlak köşelidir (`ShapeRole.Full`), metnin çevresinde daha çok boşluk vardır ve düğmeden 12dp uzakta durur.
`style` changes the geometry of this tooltip alone: the fields of `TooltipStyle` that are set change, and the rest comes from the theme's style. The first button's label comes up the moment the mouse is over it: `pointerRestMillis = 0`. The second's label has fully rounded corners (`ShapeRole.Full`) and more room around its text, and sits 12dp from the button.

> `pointerRestMillis` yalnızca farenin bekleyişidir: klavye odağı etiketi hemen, parmağın uzun basışı Android'in uzun basış süresinde çıkarır. Stilin bekleyişi 400 milisaniyedir.
`pointerRestMillis` is the mouse's wait alone: keyboard focus brings the label up at once, and a finger's long press after Android's long-press time. The style's wait is 400 milliseconds.

> Kendi renkleri
Its own colours

> Renk verilmeyince etiket temanın ters tonundadır: açık temada koyu, koyu temada açık. `colors` etikete verilen renkleri verir: burada temanın hiçbir rolünde olmayan, uygulamanın kendi moru. `TooltipColors`'ın yalnızca verilen alanları değişir.
Given no colours, the label is in the tone opposite the theme's: dark in the light theme, light in the dark. `colors` gives the label colours of its own: here the app's own purple, which is in none of the theme's roles. Only the fields of `TooltipColors` that are set change.

> Rolü olmayan bir dolguda `content` de verilir: o dolgunun üstünde neyin okunduğunu tema bilmez. Dolgu temanın bir rolünün rengiyse, `PantrixTheme.colors.primary.color` gibi, metin kendiliğinden o rolün eş rengini alır.
On a fill that has no role, `content` is given too: the theme does not know what reads on that fill. Where the fill is the colour of one of the theme's roles, such as `PantrixTheme.colors.primary.color`, the text by itself takes the colour the theme pairs with that role.

> Popover açan düğmede
On a button that opens a popover

> Popover açan bir düğmenin tooltip'i: `PantrixTooltip` popover'ın `anchor`'ının içindedir. Popover açılınca düğme onun altında kalır ve etiket kalkar. Popover kapanınca da geri gelmez: o sırada kimse düğmenin adını sormuyordur.
The tooltip of a button that opens a popover: `PantrixTooltip` is inside the popover's `anchor`. When the popover opens the button is under it, and the label is put away. It does not come back when the popover closes either: nobody is asking for the button's name then.

> Dialog içinde
In a dialog

> Dialog'un içindeki düğmelerin tooltip'i: etiket, dialog'un içindeki kontrolün yanında durur. Dialog klavyeyi kendine alır ve içinde basılan tuş alttaki sayfaya ulaşmaz. Takılı bir klavyede Escape yine önce açık etiketi kaldırır; dialog'u bir sonraki Escape kapatır.
The tooltips of the buttons in a dialog: the label sits beside the control inside the dialog. The dialog takes the keyboard for itself, and a key pressed in it does not reach the page underneath. On a keyboard plugged in Escape still puts the open label away first; the next Escape closes the dialog.

> Dar yerde ikon, geniş yerde yazı
Icon where it is narrow, text where it is wide

> Yer darken yalnızca ikon, genişken yazılı düğme. Düğme kendi yerini `BoxWithPantrixWindow` ile öğrenir: dar yerde adını tooltip gösterir; geniş yerde ad düğmenin üzerinde yazar ve tooltip yoktur. Telefonu yatay çevir ya da bir tablette aç: yazılı düğme gelir.
An icon alone where it is narrow, a button with text where it is wide. The button learns its own room from `BoxWithPantrixWindow`: where it is narrow a tooltip shows its name; where it is wide the name is written on the button and there is no tooltip. Turn the phone on its side or open it on a tablet: the button with text comes.

> Bu kutu içeriğini ölçerken kurar ve yer bir sınırı geçince eski dalı ölçümün içinde atar. Etiketin katmanı pencerenin kökünde kurulduğu için o sırada açık olsa da bir şey bozulmaz; pencerenin boyutu değişince etiket ayrıca kaldırılır.
This box composes its content while it measures, and when its room crosses a breakpoint it throws the old branch away inside the measuring pass. The label's layer is composed at the window's root, so nothing breaks even if the label is up at that moment; the label is also put away whenever the window changes size.

> Pencere aynıyken daralan yer
Room that narrows while the window stays the same

> Pencere aynı kalırken daralan bir yer: sürüklenen bir bölme ya da kayarak açılan bir kenar çubuğu gibi. Düğmeye bas: kutu üç saniye sonra genişler ya da daralır. O üç saniye içinde ikonun etiketini ya da popover'ı aç: yer değişince onları taşıyan dal atılır, etiket ve popover onunla birlikte gider.
Room that narrows while the window stays the same: as with a pane that is dragged or a sidebar that slides open. Press the button: three seconds later the box widens or narrows. Within those three seconds bring up the icon's label or open the popover: when the room changes, the branch that holds them is thrown away, and the label and the popover go with it.

> Kutu içeriğini ölçerken kuran bir yerleşimdir (`BoxWithConstraints`): sınırı geçince içindeki dalı ölçümün içinde atar. Açık bir etiketin ve popover'ın katmanları pencerenin kökünde kurulduğu için dal atılınca bir sonraki karede kapanırlar.
The box is a layout that composes its content while it measures (`BoxWithConstraints`): when it crosses the breakpoint it throws away the branch inside it, in the middle of the measuring pass. The layers of an open label and an open popover are composed at the window's root, so once the branch is thrown away they close in the next frame.

> Adını gösterdiği kontrolün yanında duran kısa etiket: yalnızca ikon gösteren bir düğmenin adı, kesilen bir etiketin tamamı. Kontrolün zaten söylediği şeyi gösterir: TalkBack kontrolün kendisini okur, etiket ondan gizlidir. Bu yüzden kontrolün `contentDescription`'ı ya da metni aynı sözcükler olmalıdır; tooltip yeni bir şey söylenecek yer değildir.
The short label that sits beside the control it names: the name of an icon-only button, a truncated label in full. It shows what the control already says: TalkBack reads the control itself, and the label is hidden from it. So the control's `contentDescription` or its text has to be the same words; a tooltip is no place to say anything new.

> Kendiliğinden çıkar ve uygulamadan hiçbir şey almaz: odak almaz, tuş almaz, kontrol çalışmaya devam eder. Adı soran uzun basış dışında hiçbir basışı kontrolden almaz.
It comes up by itself and takes nothing from the app: no focus and no key, and the control goes on working. It takes no press from the control but the long press that asks for the name.

> **Dokunma.** Kontrole uzun basınca çıkar ve bir yere basılana kadar kalır. Adı soran uzun basış kontrole basmaz; kısa dokunuş yalnızca kontrole basar ve etiket çıkarmaz, kayan bir parmak sayfayı kaydırır.
**Touch.** A long press on the control brings the label up, and it stays until something is pressed. The long press that asks for the name does not press the control; a tap only presses the control and brings no label up, and a finger that slides scrolls the page.

> **Fare.** Bir fare ya da dokunmatik yüzey bağlıyken işaretçi kontrolün üzerinde stilin `pointerRestMillis` süresi kadar durunca çıkar, ayrılınca gider. İşaretçi etiketin üzerine geçip orada durabilir. Kontrole tıklamak etiketi kaldırır; işaretçi ayrılıp geri gelene kadar yeniden çıkmaz.
**Mouse.** With a mouse or a touchpad plugged in, the label comes up once the pointer has rested on the control for the style's `pointerRestMillis`, and goes as the pointer leaves. The pointer may cross onto the label and rest there. A click on the control puts the label away; it does not come up again until the pointer has left and come back.

> **Klavye.** Takılı bir klavyeyle odak kontrole gelince hemen çıkar, odak gidince gider. Escape kaldırır, odak kontrolde kalır.
**Keyboard.** With a keyboard plugged in, the label comes up at once when the focus comes to the control, and goes as the focus leaves. Escape puts it away, and the focus stays on the control.

> **Yön.** `side` etiketin kontrolün hangi yanında duracağını söyler: söylenmezse üstte. Etiket o yanda kontrole ortalanır; yer yoksa karşı yana geçer ve pencerenin kenarlarına, sistem çubuklarına ve klavyeye stilin `margin`'inden fazla yaklaşmaz.
**Side.** `side` says which side of the control the label sits on: the top by default. The label is centred on the control on that side; where there is no room it takes the opposite side, and it comes no closer to the window's edges, the system bars and the keyboard than the style's `margin`.

> **Durum.** Etiketin açık olup olmadığı tek bir durumdur (`state`): uzun basış, fare ve klavye onu değiştirir. Ekran da değiştirebilir: `rememberPantrixTooltipState()` ile tutar, `show()` ve `dismiss()` çağırır.
**State.** Whether the label is up is one state (`state`): a long press, the mouse and the keyboard change it. A screen can change it too: it holds the state with `rememberPantrixTooltipState()` and calls `show()` and `dismiss()`.

> **Kapatılabilir.** `enabled = false` etiketi kaldırır ve çıkmasını engeller: adı zaten görünen bir kontrol için.
**Can be turned off.** `enabled = false` puts the label away and keeps it from coming up: for a control whose name is already in view.

> **Kendiliğinden kalkar.** Kontrol bir dialog'un, sheet'in ya da açık bir popover'ın altında kalınca, görünür alandan kayıp çıkınca ve pencerenin boyutu değişince etiket kaldırılır.
**Puts itself away.** The label is put away while its control is under a dialog, a sheet or an open popover, when the control scrolls out of view, and when the window changes size.

> **Tek etiket.** Pencerede aynı anda tek etiket durur: yenisi çıkınca öncekisi gider. Escape, odak nerede olursa olsun açık olan etiketi kaldırır ve başka bir yere gitmez.
**One label.** A window has one label up at a time: when a new one comes up, the one before it goes. Escape puts away the label that is up, wherever the focus is, and goes no further.

> **Renkler ve stil.** Etiket temanın ters tonundadır: açık temada koyu, koyu temada açık. `colors` (`TooltipColors`) kendi rengini; `style` (`TooltipStyle`) köşeleri, boşlukları, en çok genişliği ve farenin bekleyişini verir.
**Colours and style.** The label is in the tone opposite the theme's: dark in the light theme, light in the dark. `colors` (`TooltipColors`) gives it a colour of its own; `style` (`TooltipStyle`) gives the corners, the spacing, the maximum width and the mouse's wait.

> **Hangi kontrole.** Çapa basılan bir kontroldür, bir düğme ya da bir ikon, ya da yalnızca okunan bir metin. Kendi uzun basışı olan bir kontrol, bir metin alanı ya da seçilebilen bir metin, o basışı tooltip'e kaptırır.
**On which control.** The anchor is a control that is pressed, a button or an icon, or a text that is only read. A control with a long press of its own, a text field or text that can be selected, loses that press to the tooltip.
