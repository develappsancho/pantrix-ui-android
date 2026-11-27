# samples/AdaptiveFoldOverlaysSamples.kt

> Açıldığı yarıda dialog
A dialog in the half it was opened from

> İki köşede birer düğme aynı dialog'u açar. "Kitap"ta soldaki düğme dialog'u sol yarıda, sağdaki sağ yarıda açar; "Masa"da üstteki üst yarıda, alttaki alt yarıda. Düz bir pencerede dialog her zaman ortadadır.
A button in each of two corners opens the same dialog. In "Book" the left button opens it in the left half and the right one in the right half; in "Table" the upper one in the upper half and the lower one in the lower half. In a flat window the dialog is always in the middle.

> "Kitap"ta ve "Masa"da örnek pencere kadar uzundur: kat yeri onu keser ve dialog pencerenin bir yarısında açılır.
In "Book" and "Table" the example is as tall as the window: the fold crosses it, and the dialog opens in a half of the window.

> "Buradan aç"
"Open from here"

> "Dosya silinsin mi?"
"Delete this file?"

> "Dosya her cihazdan kaldırılır. Bu geri alınamaz."
"The file is removed from every device. This cannot be undone."

> "Vazgeç"
"Cancel"

> "Sil"
"Delete"

> "Kargo"
"Delivery"

> "Kargo durumu"
"Delivery status"

> "Salı günü dokuz ile on iki arasında gelir; kurye on dakika önce arar."
"It arrives on Tuesday between nine and twelve; the courier calls ten minutes ahead."

> "İşlemler"
"Actions"

> "Kopyala"
"Copy"

> "Paylaş"
"Share"

> "Yeniden adlandır"
"Rename"

> "Alttan sheet"
"Bottom sheet"

> "Tam ekran sheet"
"Full-screen sheet"

> "Yan sheet"
"Side sheet"

> "Sırala"
"Sort by"

> "En yeni"
"Newest"

> "En eski"
"Oldest"

> "Ada göre"
"By name"

> "Boyuta göre"
"By size"

> "Komut paleti"
"Command palette"

> "Kaydet"
"Save"

> "Değişiklikler kaydedildi"
"Changes saved"

> "Bir komut ara"
"Search for a command"

> "Bir köşedeki düğmeye bas."
"Press the button in a corner."

> "Buradan"
"From here"

> "keepClearOfFolds()"
"keepClearOfFolds()"

> "Sipariş 1042"
"Order 1042"

> "Üç ürün, salı günü teslim edilecek. Kargo ücreti alınmadı; fatura e-postayla geldi."
"Three items, delivered on Tuesday. No delivery charge; the invoice came by email."

> "Henüz basılan bir yer yok."
"Nothing has been pressed yet."

> "Bu pencerede kat yeri yok: katman pencerenin ortasında açılır."
"This window has no fold: the overlay opens in the middle of the window."

> "Kat yerinin solundan basıldı: katman sol yarıda açılır."
"Pressed left of the fold: the overlay opens in the left half."

> "Kat yerinin sağından basıldı: katman sağ yarıda açılır."
"Pressed right of the fold: the overlay opens in the right half."

> "Kat yerinin üstünden basıldı: katman üst yarıda açılır."
"Pressed above the fold: the overlay opens in the upper half."

> "Kat yerinin altından basıldı: katman alt yarıda açılır."
"Pressed below the fold: the overlay opens in the lower half."

> "Yeni dosya"
"New file"

> "Dosya aç"
"Open file"

> "Yazdır"
"Print"

> "Çoğalt"
"Duplicate"

> "Taşı"
"Move"

> "Arşivle"
"Archive"

> // Hangi sheet'in açıldığı kapanırken de hatırlanır: kapanan yan sheet yan kenardan çıkar, alttan değil.
// Which sheet was opened is kept while it closes: a side sheet that closes leaves by the side, not the bottom.

> Kat yerinin yanında popover ve menü
A popover and a menu beside the fold

> Kat yerinin hemen önündeki bir düğmenin popover'ı sağına açılmak ister; "Kitap"ta sağı kat yerinin öbür yanı olduğu için soluna açılır. Kat yerinin hemen üstündeki bir düğmenin menüsü altına açılmak ister; "Masa"da altı kat yerinin öbür yanı olduğu için üstüne açılır.
The popover of a button just before the fold asks to open on its right; in "Book" its right is the other side of the fold, so it opens on its left. The menu of a button just above the fold asks to open below it; in "Table" below it is the other side of the fold, so it opens above.

> Kat yerinde sheet'ler
Sheets at the fold

> Üç düğme üç sheet açar. "Masa"da alttan sheet de tam ekran sheet de kat yerinin altında kalır; yan sheet de. "Kitap"ta alttan sheet'ler düğmelerin yarısında, o yarının genişliğinde açılır; yan sheet tam sağ yarıdır.
Three buttons open three sheets. In "Table" the bottom sheet and the full-screen sheet both stay below the fold, and so does the side sheet. In "Book" the bottom sheets open in the buttons' half, as wide as that half; the side sheet is exactly the right half.

> Komut paleti ve snackbar
A command palette and a snackbar

> Komut paleti "Masa"da kat yerinin üstünde açılır, yüksekliği üst yarıyla sınırlıdır: liste uzunsa kayar. "Kaydet" bir snackbar gösterir; snackbar burada alt kenarın ortasındadır ve "Kitap"ta sol yarının ortasına geçer.
In "Table" the command palette opens above the fold, no taller than the upper half: a long list scrolls. "Save" shows a snackbar; here the snackbar is in the middle of the bottom edge, and in "Book" it moves to the middle of the left half.

> Kendi katmanın: rememberOverlayWindow
Your own overlay: rememberOverlayWindow

> Kendi `Dialog`'unu ya da `Popup`'ını gösteren bir uygulama, Pantrix'in katmanlarının yerleştiği bilgiyi `rememberOverlayWindow()` ile alır: katmanın penceresi (burada kartın çerçevesi), kat yerleri ve nereden açıldığı. İki köşedeki düğmeye bas: ortadaki yazı son basılanın kat yerinin hangi yanında olduğunu, kendi katmanının hangi yarıda açılacağını söyler. "Kitap"ta sol ve sağ, "Masa"da üst ve alt; düz bir pencerede kat yeri yoktur.
An app that shows a `Dialog` or a `Popup` of its own gets what Pantrix's overlays place themselves by from `rememberOverlayWindow()`: the overlay's window (here the card's frame), the folds and where it was opened from. Press the button in either corner: the text in the middle says which side of the fold the last press was on, and in which half an overlay of your own opens. Left and right in "Book", upper and lower in "Table"; a flat window has no fold.

> `openedFrom()` ile kat yerlerinin yerleri aynı koordinatlardadır, uygulamanın penceresinin pikselleri: ikisi doğrudan karşılaştırılır.
`openedFrom()` and the places of the folds are in the same coordinates, the pixels of the app's window: the two are compared directly.

> İki ekranlı cihazda keepClearOfFolds
keepClearOfFolds on a device of two screens

> İki ekranlı bir cihaz: iki ekranın arasında, görüntüyü örten bir menteşe. Sipariş kartı cihazın genişliğinin üçte ikisidir ve menteşenin üstünden geçer. `keepClearOfFolds()` açıkken kart sol ekranda kalır, menteşenin öbür yanı boştur; kapalıyken yazının bir kısmı menteşenin altında kalır.
A device of two screens, with a hinge between them that hides what is under it. The order card is two thirds of the device's width and runs over the hinge. With `keepClearOfFolds()` on, the card stays on the left screen and the other side of the hinge is empty; with it off, part of the text is under the hinge.

> Katmanlar katlanabilir bir cihazda: dialog, sheet, popover, menü, komut paleti ve snackbar kat yerinin bir yarısında kalır, hiçbiri kat yerinin üstüne düşmez.
Overlays on a foldable device: a dialog, a sheet, a popover, a menu, a command palette and a snackbar stay in a half of the fold, and none lies across it.

> Kurallar katmanların ortak kodundadır; bileşenlere yeni bir parametre gerekmez. Bir katlanabilir yarı açık tutulduğunda ya da iki ekranın arasında bir menteşe olduğunda geçerlidir; düz açık bir katlanabilir tek parça bir ekrandır.
The rules are in the overlays' shared code; the components need no new parameter. They hold while a foldable is held half open, or where a hinge stands between two screens; a foldable opened flat is a screen in one piece.

> **Dialog.** Açıldığı yarının ortasındadır: son basılan yerin yarısında, klavyeyle açıldıysa odaktaki denetimin yarısında. İkisi de bilinmiyorsa kitapta başlangıç yarısında, masada alt yarıda: eller orada.
**Dialog.** It is in the middle of the half it was opened from: the half of the last press, or of the focused control where it was opened with the keyboard. Where neither is known, the start half in a book, and the lower half on a table: that is where the hands are.

> **Sheet'ler.** Masada alttan sheet alt yarıyı alır, tam ekran sheet alt yarının tamamını. Kitapta alttan sheet açıldığı yarıda, o yarının genişliğindedir; yan sheet tam son yarıdır: kat yerinden pencerenin sonuna.
**Sheets.** On a table a bottom sheet takes the lower half, and a full-screen sheet all of it. In a book a bottom sheet is in the half it was opened from, as wide as that half; a side sheet is exactly the end half: from the fold to the window's end.

> **Bağlı katmanlar.** Popover, menü, tooltip ve select'in listesi bağlandığı denetimin yarısında kalır: sığmazsa önce öbür yana geçer, sonra kayar, en son küçülüp kaydırılır.
**Anchored overlays.** A popover, a menu, a tooltip and a select's list stay in the half of the control they are anchored to: where they do not fit, they first take the other side, then slide, and last get smaller and scroll.

> **Komut paleti.** Kitapta dialog gibi açıldığı yarıdadır; masada üst yarıdadır, yüksekliği o yarıyla sınırlı.
**Command palette.** In a book it is in the half it was opened from, as a dialog is; on a table it is in the upper half, no taller than it.

> **Snackbar.** Kitapta snackbar bir yarıda kalır: son köşedeki son yarıda, ötekiler başlangıç yarısında. Telefon genişliğindeki bir snackbar köşede de kat yerini aşardı.
**Snackbar.** In a book a snackbar keeps to a half: one in the end corner to the end half, the others to the start half. A snackbar as wide as a phone's window would reach past the fold in a corner too.

> **Çerçevede açılan katmanlar.** Bu sayfadaki "Kitap" ve "Masa" kartın içinde çizilen bir pencere çerçevesidir (`PantrixWindowFrame`): içinde açılan katman çerçeveyi kendi penceresi sayar. Scrim çerçeveyi örter, sheet çerçevenin kenarından gelir, kat yeri çerçevenin kat yeridir; küçültülmüş bir çerçevede katman da küçülür.
**Overlays opened in a frame.** "Book" and "Table" on this page are a window frame drawn inside the card (`PantrixWindowFrame`): an overlay opened inside it takes the frame for its window. The scrim covers the frame, a sheet comes in from the frame's edges and the fold is the frame's; in a frame drawn smaller the overlay is drawn smaller too.

> **Örten menteşe.** `Modifier.keepClearOfFolds()` iki ekranlı bir cihazda ekranı örten menteşenin şeridinden içeriği uzak tutar: bir düğümün kenarına yakın menteşenin öbür yanı boş kalır.
**A hinge that hides.** On a device of two screens `Modifier.keepClearOfFolds()` keeps content off the strip of the hinge that hides the screen: beside a hinge near a node's edge the other side is left empty.

> **Kendi katmanın.** `rememberOverlayWindow()` bir katmanın penceresini, kat yerlerini ve nereden açıldığını söyler: kendi `Dialog`'unu ya da `Popup`'ını gösteren bir uygulama da aynı kurala göre yerleşir.
**Your own overlay.** `rememberOverlayWindow()` tells an overlay its window, the folds and where it was opened from: an app that shows a `Dialog` or a `Popup` of its own places it by the same rules.
