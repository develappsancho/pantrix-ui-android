# samples/AdaptiveTabletopSamples.kt

> Video oynatıcı
A video player

> Bir video ve oynatıcısı. Düzken düğmeler videonun altında, kendi yüksekliklerinde durur.
A video and its player. Flat, the buttons stand under the video, as tall as they are.

> Karttaki pencere seçicisinden "Masa"yı seç: video kat yerinin üstüne, düğmeler altına geçer ve alt yarıyı alır; orada `arrangement == Tabletop` olduğu için düğmeler büyür ve videonun adı da yazılır. Oynat'a bas ve pencereyi değiştir: video kaldığı yerden sürer, iki parça da kompozisyondan çıkmaz.
Choose "Table" in the card's window picker: the video moves above the fold and the buttons below it, where they take the lower half; there `arrangement == Tabletop`, so the buttons grow and the video's name is written too. Press play and change the window: the video goes on from where it was, and neither part leaves the composition.

> Masa duruşunda kat yeri 841dp'lik pencerenin ortasındadır: örnek orada pencere kadar uzundur ki kat yeri onu kessin. Bir ekranda düzen zaten `Modifier.fillMaxSize()` ile bütün pencereyi alır.
In the tabletop posture the fold is in the middle of the 841dp window: there the example is as tall as the window, so that the fold crosses it. On a screen the layout takes the whole window anyway, with `Modifier.fillMaxSize()`.

> "Sesi aç"
"Unmute"

> "Sessize al"
"Mute"

> "Kamerayı aç"
"Turn camera on"

> "Kamerayı kapat"
"Turn camera off"

> "Bitir"
"End"

> "Denetimler"
"Controls"

> "İçerik"
"Content"

> "Boğaz'da bir gün"
"A day on the Bosphorus"

> "Geri sar"
"Rewind"

> "Duraklat"
"Pause"

> "Oynat"
"Play"

> "İleri sar"
"Fast forward"

> "Sen"
"You"

> "Sessizde"
"Muted"

> "$name: $words dp · ${PantrixTheme.window.widthClass.name}"
"$name: $words dp · ${PantrixTheme.window.widthClass.name}"

> "SN"
"Y"

> "Deniz Aksoy"
"Deniz Aksoy"

> "DA"
"DA"

> "Can Öztürk"
"Can Öztürk"

> "CÖ"
"CÖ"

> // Masada alt yarının tamamı denetimlerindir: düğmeler büyür, videonun adı da yazılır.
// On a table the whole lower half is the controls': the buttons grow, and the video's name is written too.

> // İki parça da bir `TabletopScope` içinde kurulur: `arrangement` düzenin şu anki hâlini söyler.
// Both parts are set up in a `TabletopScope`: `arrangement` says what the layout is now.

> // Dakikalar soldan sağa yazılır, sağdan sola bir dilde de.
// The minutes are written from left to right, in a right-to-left language too.

> // Ölçüler soldan sağa yazılır: sağdan sola bir paragrafta genişlik ile yükseklik yer değiştirmiş okunurdu.
// The measures are written from left to right: in a right-to-left paragraph the width and the height would read swapped.

> // Parça kendi penceresidir: sınıfı parçanın genişliğine göredir.
// The part is its own window: its class follows the part's width.

> Denetimler videonun üstünde
Controls over the video

> Aynı oynatıcı, `flatControls = TabletopControls.Overlay` ile: düzken video bütün yeri alır, düğmeler onun altına, üstüne biner. Masada yine kat yerinin altına geçerler. Düğmeler videonun üstündeyken (`arrangement == Flat`) okunabilsinler diye yarı saydam koyu bir zemin çizerler.
The same player with `flatControls = TabletopControls.Overlay`: flat, the video takes the whole room and the buttons sit over its bottom. On a table they still move below the fold. Over the video (`arrangement == Flat`) the buttons draw a dark, see-through ground so that they can be read.

> Görüntülü görüşme
A video call

> Görüntülü bir görüşme: kişiler üstte, düğmeler altta. Mikrofon ve kameranın durumu örnekte tutulur; kişilerin kutuları onu okur.
A video call: the people above, the buttons below. Whether the microphone and the camera are on is kept in the example; the people's tiles read it.

> "Masa"da kişiler kat yerinin üstünde kalır, düğmeler altta yan yana büyür: telefon masada dururken eller oradadır.
In "Table" the people stay above the fold and the buttons grow side by side below it: with the phone on a table, the hands are there.

> Katlanan cihazda: parçalar ölçülerini yazar
On a foldable: the parts write their measures

> Her parça kendi ölçüsünü ve pencere sınıfını yazar. "Kitap"ta 841dp'lik pencere kat yerinde ikiye ayrılır: içerik solda, denetimler sağda. "Masa"da içerik kat yerinin üstünde, denetimler altında; ikisi de 701dp genişliğindedir. Düz bir pencerede denetimler kendi yüksekliğindedir.
Each part writes its own size and window class. In "Book" the 841dp window is split in two at the fold: the content on the left, the controls on the right. In "Table" the content is above the fold and the controls below it, both 701dp wide. In a flat window the controls are as tall as they are.

> Bakılan bir içerik ve ona dokunulan denetimler, katlanabilirin nasıl tutulduğuna göre: video ve oynatıcının düğmeleri, görüntülü görüşme ve düğmeleri, kameranın görüntüsü ve deklanşörü.
Content that is looked at and the controls that are touched, by how a foldable is held: a video and its player's buttons, a video call and its buttons, a camera's view and its shutter.

> `PantrixTabletopLayout` iki parça alır: `content` ve `controls`. Katlanabilir masaya yarı açık konunca (menteşe yatay) içerik kat yerinin üstündeki yarıyı, denetimler alttaki yarıyı doldurur: bakılan yukarıda, eller aşağıda. Kitap gibi tutulunca ikisi kat yerinin iki yanında durur. Katlanmayan bir ekranda denetimler içeriğin altında ya da üstündedir.
`PantrixTabletopLayout` takes two parts: `content` and `controls`. With a foldable laid half open on a table (the hinge lying across), the content fills the half above the fold and the controls the half below: what is looked at above, the hands below. Held like a book, the two stand at each side of the fold. On a screen that does not fold, the controls are under the content or over it.

> **Düzken.** `flatControls` varsayılanı `Below`: denetimler kendi yüksekliğinde altta, içerik kalan yeri alır. `Overlay`: içerik bütün yeri alır, denetimler onun altına, üstüne biner.
**Flat.** `flatControls` is `Below` by default: the controls at the bottom, as tall as they are, and the content takes the rest. `Overlay`: the content takes the whole room and the controls sit over its bottom.

> **Masada.** İçerik kat yerinin üstündeki yarıyı, denetimler alttaki yarıyı doldurur; kat yerinin üstüne bir şey düşmez. Denetimler alt yarının tamamını alır, kendilerini nasıl dizeceklerine kendileri karar verir.
**On a table.** The content fills the half above the fold and the controls the half below; nothing falls on the fold. The controls take the whole lower half and arrange themselves.

> **Kitap gibi.** İçerik kat yerinin başında, denetimler öbür yanında.
**Like a book.** The content at the start of the fold, the controls at its other side.

> **Panellere söylenen.** İki parça da `TabletopScope` içinde kurulur: `arrangement` `Flat`, `Tabletop` ya da `Book`'tur. Denetimler masada daha büyük çizilmeyi seçebilir.
**What the parts are told.** Both parts are built in a `TabletopScope`: `arrangement` is `Flat`, `Tabletop` or `Book`. The controls can choose to be drawn larger on a table.

> **Kendi yerine bakar.** Kat yeri düzenin kendi yerini kesmiyorsa düzen düz davranır.
**It looks at its own room.** Where the fold does not cross the layout's own room, the layout is flat.

> **Durum korunur.** Duruş değişince iki parça kompozisyonda yerinde kalır, bir anda ve hareketsiz: video kaldığı yerden sürer.
**State is kept.** As the posture changes the two parts stay where they are in the composition, at once and with no motion: the video goes on from where it was.

> **Her parça bir pencere.** Parçanın içindeki her şey parçanın yerini pencere olarak okur.
**Each part a window.** Everything in a part reads the part's room as its window.

> **Okuma yönü.** Sağdan sola bir dilde kitap gibi tutulunca içerik kat yerinin sağındadır.
**Reading direction.** In a right-to-left language, held like a book, the content is at the right of the fold.
