# foundation/adaptive/OverlayWindow.kt

> The window an overlay opened here is shown over, as an overlay that keeps off a fold places itself by: where that window is, its folds, and where the overlay was opened from.
Burada açılan bir katmanın üstünde gösterildiği pencere, kat yerinden uzak duran bir katmanın kendini yerleştirdiği bilgiyle: o pencerenin nerede olduğu, kat yerleri, ve katmanın nereden açıldığı.

> It is the window the app is in, or the `PantrixWindowFrame` the content is drawn in. An overlay opened inside a frame takes the frame for its window, as a dialog opened in a preview of a foldable opens in that preview: its scrim covers the frame, a sheet comes in from the frame's edges and a fold is the frame's. The room a scaffold tells one of its panes as its window is not such a window: a dialog opened in a pane is shown over the window the pane is in.
Bu, uygulamanın içinde olduğu penceredir ya da içeriğin çizildiği `PantrixWindowFrame`. Bir çerçevenin içinde açılan katman çerçeveyi kendi penceresi sayar, katlanabilir bir önizlemede açılan dialog o önizlemede açıldığı gibi: scrim'i çerçeveyi örter, sheet çerçevenin kenarlarından gelir, kat yeri çerçevenin kat yeridir. Bir iskelenin bir paneline pencere diye söylediği yer böyle bir pencere değildir: bir panelde açılan dialog panelin içinde olduğu pencerenin üstünde gösterilir.

> Pantrix's own overlays place themselves by it. An overlay of the app's own, a `Dialog` or a `Popup` it shows itself, does as well:
Pantrix'in kendi katmanları kendilerini buna göre yerleştirir. Uygulamanın kendi katmanı, kendisinin gösterdiği bir `Dialog` ya da `Popup`, de öyle yapar:

> Its places are in the coordinates of the window the app is in, and in pixels: where a `Dialog` that fills that window places what it holds. An overlay that is a window of its own beside the app's, as a popup is, moves them by where the app's window is on the screen.
Yerleri uygulamanın içinde olduğu pencerenin koordinatlarında ve pikseldir: o pencereyi dolduran bir `Dialog`'un tuttuklarını yerleştirdiği yer. Uygulamanınkinin yanında kendine ait bir pencere olan bir katman, bir popup gibi, onları uygulamanın penceresinin ekrandaki yerine göre kaydırır.

> The window the overlay is shown over, as what the overlay shows is to be told of it: the frame's, and otherwise the one the outermost `PantrixTheme` stands for. Not the room of a pane the overlay was opened in.
Katmanın üstünde gösterildiği pencere, katmanın gösterdiklerine söylenmesi gerektiği gibi: çerçevenin penceresi, yoksa en dıştaki `PantrixTheme`'in temsil ettiği pencere. Katmanın açıldığı bir panelin yeri değil.

> Where the frame is seen, as it is drawn: its bounds in the window the app is in, in pixels, cut to what of it is in view. A frame partly scrolled out of its page is the part still seen, and an overlay over it covers no more: not what the page's bar stands over. Null over the window the app is in, which an overlay covers whole, and until the frame has been placed.
Çerçevenin görüldüğü yer, çizildiği gibi: uygulamanın içinde olduğu penceredeki sınırları, piksel olarak, görünen kısmına kesilmiş. Sayfası kısmen kaymış bir çerçeve hâlâ görünen kısmıdır ve üstündeki katman daha fazlasını örtmez: sayfanın barının durduğu yeri örtmez. Uygulamanın penceresinin üstünde null'dır, bir katman onu bütünüyle örter; çerçeve yerleşene kadar da null'dır.

> It is where the frame is now: an overlay that follows the frame as it moves asks again.
Çerçevenin şu anki yeridir: çerçeve kaydıkça onu izleyen bir katman yeniden sorar.

> How large the frame is drawn: the share of its own size it is drawn at, less than 1 in a layer that draws it smaller. An overlay over it is drawn as much smaller, as what the frame holds is. It is 1 over the window the app is in.
Çerçevenin ne kadar büyük çizildiği: kendi boyutunun hangi payında çizildiği, onu küçük çizen bir katmanda 1'den az. Üstündeki katman da o kadar küçük çizilir, çerçevenin tuttukları gibi. Uygulamanın penceresinin üstünde 1'dir.

> The window's folds, where they are in the window the app is in: their bounds in pixels, drawn as much smaller as a frame drawn smaller is. A frame that has not been placed has none yet.
Pencerenin kat yerleri, uygulamanın içinde olduğu pencerede durdukları yerde: sınırları piksel olarak, küçük çizilen bir çerçeveninkiler o kadar küçük. Henüz yerleşmemiş bir çerçevenin kat yeri yoktur.

> Where an overlay opened now is opened from, in the window the app is in and in pixels: where the last press in the window landed, and where a key was pressed after it, the middle of the control that has the focus. Null where neither is known, as for an overlay that opens before anything has been pressed.
Şimdi açılan bir katmanın nereden açıldığı, uygulamanın içinde olduğu pencerede ve piksel olarak: penceredeki son basışın düştüğü yer, ondan sonra bir tuşa basıldıysa odağı tutan denetimin ortası. İkisi de bilinmiyorsa null'dır, hiçbir şeye basılmadan açılan bir katmanda olduğu gibi.

> It is asked once, as the overlay opens: a press inside the overlay is where the next one is opened from. It is heard at the roots of the window's layers: the outermost `PantrixTheme`'s, and the node of an overlay that carries `pantrixTransientsRoot`.
Katman açılırken bir kez sorulur: katmanın içindeki bir basış bir sonrakinin açıldığı yerdir. Pencerenin katmanlarının köklerinde duyulur: en dıştaki `PantrixTheme`'inkinde, ve `pantrixTransientsRoot` taşıyan bir katmanın düğümünde.

> The window an overlay opened here is shown over: the `PantrixWindowFrame` the content is drawn in, or the window the app is in.
Burada açılan bir katmanın üstünde gösterildiği pencere: içeriğin çizildiği `PantrixWindowFrame`, ya da uygulamanın içinde olduğu pencere.
