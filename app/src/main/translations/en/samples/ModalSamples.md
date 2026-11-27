# samples/ModalSamples.kt

> Üstte bir arama
A search at the top

> Kendi aramanız, pencerenin üstünde: alan yerinde kalır, sonuçlar altında büyüyüp küçülür. Geri hareketi, Escape ya da perdeye basmak kapatır; bir sonuca basmak da.
A search of your own, at the top of the window: the field stays where it is, and the results grow and shrink under it. The back gesture, Escape or a press on the scrim closes it; so does a press on a result.

> "Aramayı aç"
"Open the search"

> "Ara"
"Search"

> "Bir sayfa ara"
"Search for a page"

> "Sayfa ara"
"Search pages"

> "Pazartesi: tasarımı gözden geçir"
"Monday: go over the design"

> "Notu düzenle"
"Edit the note"

> "Not"
"Note"

> "Bitti"
"Done"

> "Henüz seçilmedi"
"Not chosen yet"

> "Şartları göster"
"Show the terms"

> "Kullanım şartları"
"Terms of use"

> "Devam etmek için kullanım şartlarını kabul edin."
"Accept the terms of use to go on."

> "Kabul et"
"Accept"

> "Kabul edildi"
"Accepted"

> "Reddet"
"Decline"

> "Reddedildi"
"Declined"

> "Kurulum"
"Installation"

> "Temalar"
"Themes"

> "Bileşenler"
"Components"

> "Rehberler"
"Guides"

> "Değişiklik günlüğü"
"Changelog"

> // Etiketi olmayan alanın ekran okuyucudaki adı.
// The name a screen reader gives a field that has no label.

> // Her sonucun anahtarı sözleri değil, listedeki yeridir.
// Each result's key is its place in the list, never its words.

> Kendi sayfası
A page of its own

> Telefonda bir sayfa: boşluksuz bir `margin`, temanın zemini olan perde ve kendini dolduran içerik. Durum ve gezinme çubuklarının arkası da zeminin renginde kalır.
A page on a phone: a `margin` of none, a scrim in the theme's background and content that fills itself. Behind the status and navigation bars stays the background's colour too.

> Bir karar isteyen
One that asks for a decision

> Bir karar verilmeden kapanmayan bir modal: perdeye basmak da geri hareketi de bir şey yapmaz (`dismissOnScrimClick` ve `dismissOnBack` kapalı); içerikteki iki düğmeden biri seçilir.
A modal that does not close before a decision is made: a press on the scrim and the back gesture do nothing (`dismissOnScrimClick` and `dismissOnBack` are off); one of the two buttons in it is chosen.

> Uygulamanın kendi modal katmanı: bütün pencerenin üstünde bir perde ve onun üstünde uygulamanın çizdiği içerik. Dialog'un ve komut paletinin üstünde durduğu katmandır; ikisinin de çizmediği bir katman için: kendi süzgeçleri olan bir arama, büyük gösterilen bir resim, telefonda bütün ekranı kaplayan bir düzenleyici.
A modal layer of the app's own: a scrim over the whole window, and over it content the app draws. It is the layer the dialog and the command palette stand on, for a layer neither of them draws: a search with filters of its own, a picture shown large, an editor that fills a phone's screen.

> **Kendini kapatmaz.** Geri hareketi, Escape ve perdeye basmak `onDismissRequest`'i çağırır; `visible`'ı çağıran kapatır. İçerik temanın hareketiyle girer ve çıkar; kapandıktan sonra modalın hiçbir şeyi çizilmez.
**It never closes itself.** The back gesture, Escape and a press on the scrim call `onDismissRequest`; the caller turns `visible` off. The content enters and leaves with the theme's motion; once it has closed, nothing of the modal is drawn.

> **Odak içinde kalır.** Klavyeyle açılınca odak içeriğin ilk denetimine geçer, Tab içeride döner ve altındaki uygulamaya gitmez; dokunarak açılınca odak olduğu yerde kalır, yazılım klavyesi istenmeden açılmaz. Kapanınca odak eski yerine döner.
**The focus stays inside.** Opened from the keyboard, the focus moves to the content's first control, and Tab goes round inside it and never reaches the app under it; opened by touch, the focus stays where it was, and no software keyboard opens unasked. Once it closes, the focus is back where it was.

> **Yeri.** `position` içeriği pencerenin ortasına ya da üstüne koyar: `Top`, alanı yerinde kalan bir arama için. `margin` içerikle pencerenin güvenli alanı arasında kalan boşluktur; perdenin parçasıdır.
**Its place.** `position` puts the content in the middle of the window or at its top: `Top`, for a search whose field stays where it is. `margin` is the room left between the content and the window's safe area; it is part of the scrim.

> **Kendi sayfası.** Boşluksuz bir `margin`, kendini dolduran içerik ve temanın zemini olan bir `scrimColor` modalı telefonda bir sayfa yapar.
**A page of its own.** A `margin` of none, content that fills itself and a `scrimColor` that is the theme's background make the modal a page on a phone.

> **Ekran okuyucu.** `paneTitle` modal açılırken okunur; perde içerikten sonra tek bir "Kapat" eylemidir.
**Screen reader.** `paneTitle` is read as the modal opens; the scrim is one "Close" action, after the content.

> **Katlanma.** Bir katlanma pencereyi ikiye bölünce içerik açıldığı yarıda kalır; bir pencere çiziminin içinde açılan modal o çizimi pencere sayar.
**A fold.** Where a fold divides the window in two, the content keeps to the half it was opened from; a modal opened inside a picture of a window takes that picture for its window.
