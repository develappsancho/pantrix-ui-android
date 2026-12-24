# foundation/icons/PantrixIcons.kt

> The icons a component library cannot do without, as `ImageVector`s: a select's chevron, a dialog's close, an alert's status marks. Without them those components are broken, not unstyled, and an alert whose tone only its colour tells says nothing to anyone who cannot see the colour (WCAG 1.4.1). A few more are for an app's own screens: `Inbox`, `Star`, `Folder`, `Person`, `Search` and `Copy`. `Eye` and `EyeOff` are a secure text field's: the button that shows what was typed, and hides it again. `Pause` and `Play` are a carousel's: the button that stops what turns by itself, and lets it turn again. `Download` is a chart's: the button that takes it out of the app as a file. `Upload` and `File` are a drop zone's: the zone that takes a file into the app, and a file it took. `Calendar` and `Clock` are a date's and a time's: the fields and the buttons that open a calendar and a time picker. `Image` and `ExternalLink` are a value's: a picture, and a link that opens outside the app. The rest are an app's own: `ChevronUp` for the previous of a search's matches as `ChevronDown` is the next, `Code` for what is written in a language, `Settings`, `Sun` and `Moon` for a light and a dark appearance, `Clipboard` for a paste, `History` for what was opened before, `Delete` and `Share`.
Bir bileşen kütüphanesinin onlarsız yapamayacağı ikonlar, `ImageVector` olarak: bir select'in oku, bir dialog'un kapatma ikonu, bir alert'in durum işaretleri. Onlar olmadan bu bileşenler stilsiz değil bozuktur, tonunu yalnızca rengi söyleyen bir alert de rengi göremeyene hiçbir şey söylemez (WCAG 1.4.1). Birkaçı da bir uygulamanın kendi ekranları içindir: `Inbox`, `Star`, `Folder`, `Person`, `Search` ve `Copy`. `Eye` ve `EyeOff` güvenli metin alanınındır: yazılanı gösteren ve yeniden gizleyen düğme. `Pause` ve `Play` carousel'indir: kendiliğinden ilerleyeni durduran ve yeniden ilerleten düğme. `Download` grafiğindir: onu uygulamadan dosya olarak çıkaran düğme. `Upload` ve `File` bırakma bölgesinindir: uygulamaya dosya alan bölge ve aldığı bir dosya. `Calendar` ve `Clock` bir tarihin ve bir saatindir: bir takvimi ve bir saat seçiciyi açan alanlar ve düğmeler. `Image` ve `ExternalLink` bir değerindir: bir resim, ve uygulamanın dışında açılan bir bağlantı. Gerisi uygulamanın kendisi içindir: `ChevronDown` bir aramanın sonraki eşleşmesiyse önceki için `ChevronUp`, bir dilde yazılan için `Code`, `Settings`, açık ve koyu görünüm için `Sun` ve `Moon`, yapıştırma için `Clipboard`, önceden açılanlar için `History`, `Delete` ve `Share`.

> Nine are drawn filled as well, for the destination an app is at in a navigation bar or a rail, whose others are outlined: `Home`, `Bell`, `Grid`, `Inbox`, `Star`, `Folder`, `Person`, `Calendar` and `Settings`, each with `Filled` after its name. `all` lists the whole set.
Dokuzu dolu da çizilir: bir navigation bar'da ya da rayda uygulamanın bulunduğu hedef için; ötekiler çizgiyle durur. `Home`, `Bell`, `Grid`, `Inbox`, `Star`, `Folder`, `Person`, `Calendar` ve `Settings`, her birinin adının ardında `Filled` ile. `all` bütün seti listeler.

> Drawn on a 24-unit grid with a 2-unit stroke, round at its ends and corners, the geometry most icon sets use, so an app's own icons sit beside these without looking a different weight. Every path is black: `PantrixIcon` tints the whole icon in the colour it resolves, the content colour of where it sits unless it is given one.
24 birimlik ızgarada, 2 birimlik, uçları ve köşeleri yuvarlak bir çizgiyle çizilir. Çoğu ikon setinin kullandığı geometri budur: bir uygulamanın kendi ikonları bunların yanında farklı bir ağırlıkta görünmeden durur. Her yol siyahtır: `PantrixIcon` ikonun tamamını bulduğu renge boyar. Bu renk, ikona renk verilmedikçe durduğu yerin içerik rengidir.

> The six that point back or forward set `ImageVector.autoMirror` and flip in right-to-left layouts: `ChevronForward`, `ChevronBack`, `FirstPage`, `LastPage`, `ArrowBack` and `ArrowForward`. The rest never do: a tick, a lens or a turn to the right reads the same in every language, and so does `Play`, which is drawn as a player's button is everywhere. `Code` does not either: code is written from the left in every language.
Geriyi ya da ileriyi gösteren altı ikon `ImageVector.autoMirror`'ı açar ve sağdan sola düzende aynalanır: `ChevronForward`, `ChevronBack`, `FirstPage`, `LastPage`, `ArrowBack` ve `ArrowForward`. Ötekiler hiç aynalanmaz: bir onay işareti, bir mercek ya da sağa doğru bir dönüş her dilde aynı okunur. `Play` de öyledir: bir oynatıcının düğmesi her yerde nasıl çiziliyorsa öyle çizilir. `Code` da aynalanmaz: kod her dilde soldan yazılır.

> Confirmation. Symmetrical in meaning, so it never mirrors.
Onay. Anlamı simetriktir, bu yüzden hiç aynalanmaz.

> Closing or dismissing: a dialog, a sheet, a chip.
Kapatmak ya da kaldırmak: bir dialog'u, bir sheet'i, bir chip'i.

> What opens below: a select's or an accordion's chevron. Never mirrors.
Aşağıya açılan: bir select'in ya da bir accordion'ın oku. Hiç aynalanmaz.

> Points along the reading direction, so it mirrors in RTL.
Okuma yönüne bakar, bu yüzden sağdan sola düzende aynalanır.

> Points against the reading direction, so it mirrors in RTL: a pagination's previous page.
Okuma yönünün tersine bakar, bu yüzden sağdan sola düzende aynalanır: bir sayfalamanın önceki sayfası.

> Back to where a row of pages starts: `ChevronBack` against a bar, a pagination's first page. Mirrors in RTL.
Bir sayfa satırının başladığı yere geri: bir çizgiye dayanmış `ChevronBack`, bir sayfalamanın ilk sayfası. Sağdan sola düzende aynalanır.

> On to where a row of pages ends: `ChevronForward` against a bar, a pagination's last page. Mirrors in RTL.
Bir sayfa satırının bittiği yere ileri: bir çizgiye dayanmış `ChevronForward`, bir sayfalamanın son sayfası. Sağdan sola düzende aynalanır.

> Back to the previous screen, as Android draws it; mirrors in RTL.
Önceki ekrana dönüş, Android'in çizdiği gibi. Sağdan sola düzende aynalanır.

> On to what comes next, as `ArrowBack` returns: the arrow between a range's two ends. Mirrors in RTL.
`ArrowBack` nasıl geri dönüyorsa bu da sıradakine ilerler: bir aralığın iki ucu arasındaki ok. Sağdan sola düzende aynalanır.

> A page of a calendar: a date picker's field. Never mirrors.
Bir takvim yaprağı: bir tarih seçicinin alanı. Hiç aynalanmaz.

> A clock's face, its hands at the hour and a little past it: a time picker's field. A clock turns the same way in every language, so it never mirrors.
Bir saatin kadranı, akrebi saatte, yelkovanı biraz ötesinde: bir saat seçicinin alanı. Saat her dilde aynı yöne döner, bu yüzden hiç aynalanmaz.

> Doing it again: a three-quarter turn, clockwise from the right and around to its head at the top right. A turn to the right reads the same in every language, so it never mirrors.
Yeniden yapmak: dörtte üçlük bir dönüş, sağdan başlayıp saat yönünde döner ve sağ üstteki ok ucuna varır. Sağa doğru bir dönüş her dilde aynı okunur, bu yüzden hiç aynalanmaz.

> Showing more: a lens with a minus in it, which widens a range. A lens is held the same way in every language, so it never mirrors.
Daha fazlasını göstermek: içinde eksi olan bir mercek, bir aralığı genişletir. Mercek her dilde aynı şekilde tutulur, bu yüzden hiç aynalanmaz.

> Showing less: `ZoomOut`'s lens with a plus, which narrows the range. Never mirrors.
Daha azını göstermek: `ZoomOut`'un merceği, içinde artıyla. Aralığı daraltır. Hiç aynalanmaz.

> Showing all of something at once, as large as it fits: four corners round a frame, as a view that fits what it holds closes in on it. Never mirrors.
Bir şeyin hepsini bir arada, sığdığı kadar büyük göstermek: bir çerçevenin çevresinde dört köşe, tuttuğunu kendine sığdıran bir görünümün ona yaklaşması gibi. Hiç aynalanmaz.

> Something folded away: the pages a breadcrumb trail or a pagination leaves out. Never mirrors.
Katlanıp gizlenen bir şey: bir breadcrumb izinin ya da bir sayfalamanın göstermediği sayfalar. Hiç aynalanmaz.

> Indeterminate or partly selected.
Belirsiz ya da kısmen seçili.

> The menu a drawer opens: three lines, the mark it is known by.
Bir çekmecenin açtığı menü: üç çizgi, onun tanındığı işaret.

> Add. `Minus`'s line with the upright it is missing.
Ekle. `Minus` çizgisi ve onda eksik olan dikey çizgi.

> Information: an "i" in a circle, its dot at the top, the mark `Error` turns upside down.
Bilgi: daire içinde bir "i", noktası üstte. `Error` bu işareti baş aşağı çevirir.

> Success: a tick in a circle.
Başarı: daire içinde bir onay işareti.

> Warning: an exclamation mark in a triangle, the one status icon with a different outline.
Uyarı: üçgen içinde bir ünlem işareti. Dış çizgisi farklı olan tek durum ikonudur.

> Error: an exclamation mark in a circle, its dot at the bottom.
Hata: daire içinde bir ünlem işareti, noktası altta.

> A tray with a notch in its rim: an inbox.
Kenarında çentik olan bir tepsi: gelen kutusu.

> A five-pointed star: something marked as a favourite.
Beş köşeli bir yıldız: favori olarak işaretlenmiş bir şey.

> A folder.
Bir klasör.

> A head and shoulders: a person, an account.
Bir baş ve omuzlar: bir kişi, bir hesap.

> A lens and its handle: a search. A lens is held the same way in every language, so it never mirrors.
Bir mercek ve sapı: arama. Mercek her dilde aynı şekilde tutulur, bu yüzden hiç aynalanmaz.

> An arrow down onto a line: taking something out of the app as a file. Never mirrors.
Bir çizginin üstüne inen bir ok: bir şeyi uygulamadan dosya olarak çıkarmak. Hiç aynalanmaz.

> An arrow up from a line: taking a file into the app. Never mirrors.
Bir çizgiden yukarı çıkan bir ok: uygulamaya bir dosya almak. Hiç aynalanmaz.

> A sheet with its upper corner folded: a file. The fold is at the upper right in every language, as a page's is in a file manager, so it never mirrors.
Üst köşesi kıvrık bir sayfa: bir dosya. Kıvrım, bir dosya yöneticisindeki sayfanınki gibi her dilde sağ üsttedir, bu yüzden hiç aynalanmaz.

> Two sheets, one behind the other: copying, of a code block or of a link. The sheet behind shows at the upper left in every language, so it never mirrors.
Arka arkaya iki sayfa: kopyalama, bir kod bloğunun ya da bir bağlantının. Arkadaki sayfa her dilde sol üstte görünür, bu yüzden hiç aynalanmaz.

> An eye: showing what is hidden, the text of a secure text field. It is the same eye in every language.
Bir göz: gizli olanı, bir güvenli metin alanının metnini göstermek. Her dilde aynı gözdür.

> `Eye` with a line through it: hiding the text again. The eye stops short of the line on either side, so that the line is read as one drawn across the eye and not as part of it.
Üstünden bir çizgi geçen `Eye`: metni yeniden gizlemek. Göz, çizginin iki yanında çizgiye varmadan biter. Böylece çizgi gözün bir parçası gibi değil, gözün üstüne çekilmiş bir çizgi gibi okunur.

> Two upright bars: stopping what moves by itself for a while.
İki dikey çubuk: kendiliğinden hareket edeni bir süreliğine durdurmak.

> A triangle that points to the right: letting what was stopped move again. A player's button points the same way in every language, so it never mirrors.
Sağı gösteren bir üçgen: durdurulanı yeniden hareket ettirmek. Bir oynatıcının düğmesi her dilde aynı yönü gösterir, bu yüzden hiç aynalanmaz.

> A picture in a frame, a sun over a hill: an image, or a value that is one, as a picture's address in a document. It is the same picture in every language, so it never mirrors.
Çerçeveli bir resim, bir tepenin üstünde bir güneş: bir resim, ya da resim olan bir değer, bir belgedeki bir resmin adresi gibi. Her dilde aynı resimdir, bu yüzden hiç aynalanmaz.

> An arrow out of the upper corner of a box: a link that opens outside the app, in a browser or another app. It points to the upper right in every language, as a link's mark does on a page, so it never mirrors.
Bir kutunun üst köşesinden çıkan bir ok: uygulamanın dışında, bir tarayıcıda ya da başka bir uygulamada açılan bir bağlantı. Her dilde sağ üste gösterir, bir sayfadaki bağlantının işareti gibi, bu yüzden hiç aynalanmaz.

> The previous of a list read from the top: a search's previous match, a list scrolled up. Never mirrors.
Yukarıdan okunan bir listenin öncekisi: bir aramanın önceki eşleşmesi, yukarı kaydırılan bir liste. Hiç aynalanmaz.

> What is written in a language: code, a format, a type. Code reads from the left everywhere: it never mirrors.
Bir dilde yazılan: kod, bir biçim, bir tip. Kod her yerde soldan okunur: hiç aynalanmaz.

> An app's settings: a wheel with eight teeth round a hole.
Bir uygulamanın ayarları: ortası delik, sekiz dişli bir çark.

> A light appearance: a sun with eight rays.
Açık görünüm: sekiz ışınlı bir güneş.

> A dark appearance: a crescent.
Koyu görünüm: bir hilal.

> A paste from the clipboard: a board, and the clip at its top.
Panodan yapıştırma: bir pano ve tepesindeki kıskaç.

> What was opened or done before: a clock's hands in a face whose edge turns back, against the clock, to an arrow's head at its upper left. It never mirrors: a clock turns one way in every language.
Önceden açılan ya da yapılan: kenarı saatin tersine, sol üstündeki bir okun ucuna dönen bir kadranda saatin kolları. Hiç aynalanmaz: saat her dilde bir yöne döner.

> Throwing away: a bin, its lid and its handle.
Atmak: bir çöp kutusu, kapağı ve tutamağı.

> Sending to another app or person: three points, the first joined to the other two. Never mirrors.
Başka bir uygulamaya ya da kişiye göndermek: ilki ötekilere bağlı üç nokta. Hiç aynalanmaz.

> A house: where an app starts.
Bir ev: uygulamanın başladığı yer.

> `Home` filled, its door left open: the destination an app is at.
`Home`, dolu, kapısı açık bırakılmış: uygulamanın bulunduğu hedef.

> A bell: what the app has to tell, its notifications.
Bir zil: uygulamanın söyleyecekleri, bildirimleri.

> `Bell` filled: the destination an app is at.
`Bell`, dolu: uygulamanın bulunduğu hedef.

> Four squares: everything there is, side by side.
Dört kare: olan her şey, yan yana.

> `Grid` filled: the destination an app is at.
`Grid`, dolu: uygulamanın bulunduğu hedef.

> `Inbox` with its tray filled: the destination an app is at.
`Inbox`, tepsisi dolu: uygulamanın bulunduğu hedef.

> `Star` filled: what is marked already, or the destination an app is at.
`Star`, dolu: işaretlenmiş olan, ya da uygulamanın bulunduğu hedef.

> `Folder` filled: the destination an app is at.
`Folder`, dolu: uygulamanın bulunduğu hedef.

> `Person` filled: the destination an app is at.
`Person`, dolu: uygulamanın bulunduğu hedef.

> `Calendar` with its days filled: the destination an app is at.
`Calendar`, günleri dolu: uygulamanın bulunduğu hedef.

> `Settings` filled, its hole left open: the destination an app is at.
`Settings`, dolu, deliği açık bırakılmış: uygulamanın bulunduğu hedef.

> Every icon of this set, in the order it is documented: for a gallery, a picker or a test. An app that asks for it has all of them in its bundle, whichever it draws.
Bu setin her ikonu, belgelendikleri sırayla: bir galeri, bir seçici ya da bir test için. Bunu isteyen bir uygulamanın paketinde, hangisini çizerse çizsin, hepsi olur.
