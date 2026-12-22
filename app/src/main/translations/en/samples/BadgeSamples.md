# samples/BadgeSamples.kt

> Nokta ve sayı
Dot and count

> `count` verilmeyen rozet bir noktadır; verilen, sayısıyla birlikte genişleyen bir hap. Tek haneli sayı tam bir dairedir, hap hiçbir zaman boyundan dar olmaz.
Without a `count` the badge is a dot; with one it is a pill that grows wider with its number. A number of one digit is a full circle, and the pill is never narrower than it is tall.

> "3.200.000.000 istek"
"3,200,000,000 requests"

> "Gelen kutusu, $unread okunmamış"
"Inbox, $unread unread"

> "Gelen kutusu"
"Inbox"

> "Okundu"
"Mark as read"

> "Ayşe Yılmaz, 2 yeni mesaj"
"Ayşe Yılmaz, 2 new messages"

> "AY"
"AY"

> "İbrahim Öztürk, çevrimiçi"
"İbrahim Öztürk, online"

> "İÖ"
"İÖ"

> "ilker kaya, çevrimdışı"
"ilker kaya, offline"

> "ik"
"ik"

> "Ekip, 99'dan fazla yeni mesaj"
"Team, more than 99 new messages"

> "3 yeni bildirim"
"3 new notifications"

> "4 yeni teklif"
"4 new offers"

> "Kampanyalar"
"Campaigns"

> "yeni"
"new"

> "Canlı"
"Live"

> "Kayıtlar akıyor"
"The logs are streaming"

> Taşan sayı
A count that overflows

> `maxCount`'u aşan sayı yazılmaz, yerine sınır ve bir artı yazılır: varsayılan sınır 99'dur. Hap orada büyümeyi bırakır ve üstünde durduğu ikonu örtmez. Son rozetin sınırı 9'dur.
A number above `maxCount` is not written; the limit and a plus are written in its place: the default limit is 99. The pill stops growing there, and does not cover the icon it sits on. The last badge's limit is 9.

> Kısa yazılan sayı
A count written short

> `compact = true` sayıyı binlerle kısaltır, bir kartın rakamı gibi ve temanın dilinde: İngilizcede "884.4K", Türkçede "884,4 B". Binin altındaki sayı tam yazılır, `maxCount` onu kesmez. Bir günlüğün kayıtları ya da bir sayfanın görüntülenmeleri bir Int'in tuttuğunu aşabilir: sayı bir Long olarak da verilir, son rozetteki gibi.
`compact = true` writes the count short, by the thousand, as a card writes its figure and in the theme's language: "884.4K" in English, "884,4 B" in Turkish. A count below a thousand is written whole, and `maxCount` does not cut it. A log's entries or a page's views can pass what an Int holds: the count can be given as a Long too, as on the last badge.

> Ekran okuyucu yine `contentDescription`'ı duyar; sayının tamamını orada söylemek doğrudur.
A screen reader still hears `contentDescription`; that is the right place to say the whole count.

> Tonlar
Tones

> `tone` rozeti temanın bir rolünün rengiyle doldurur ve sayıyı o rengin üstünde okunan renkle yazar. Varsayılan ton `Danger`'dır: bir rozet çoğunlukla bakılması gereken bir şeyi söyler. Üst satırda her tonda bir sayı, altta her tonda bir nokta var.
`tone` fills the badge with the colour of one of the theme's roles, and writes the number in the colour that reads on it. The default tone is `Danger`: a badge mostly tells of something that needs looking at. The top row has a number in every tone, and the one under it a dot in every tone.

> Bir ikonun köşesinde
On the corner of an icon

> `PantrixBadgedBox` rozeti içeriğinin köşesine oturtur: varsayılan köşe, satırın bittiği yandaki üst köşedir.
`PantrixBadgedBox` sets the badge on a corner of its content: by default the top corner on the side where lines end.

> Rozet okuyucudan gizlidir; sayıyı ikonun kendi açıklaması söyler ("Gelen kutusu, 5 okunmamış"). Sayı sıfıra inince rozet hiç konmaz: bunu rozet değil, çağıran yapar. Düğmelerle sayıyı artır: 99'u geçince "99+" olur ve hap ikonun dışına doğru uzar.
The badge is hidden from screen readers; the icon's own description says the number ("Inbox, 5 unread"). When the number gets down to zero no badge is put there at all: it is the caller that does this, not the badge. Raise the number with the buttons: past 99 it reads "99+", and the pill grows away from the icon.

> Avatarların üstünde
On avatars

> Yuvarlak bir içerikte rozet kutunun köşesinde değil çemberin üstünde durur: `overlap = BadgeOverlap.Circular`. `alignment` hangi köşe olduğunu söyler; durum noktası altta, satırın bittiği yandadır.
On round content the badge stands on the circle, not on the corner of the box: `overlap = BadgeOverlap.Circular`. `alignment` says which corner; the status dot is at the bottom, on the side where lines end.

> Durum noktaları `BadgeStyle(dotSize = 12.dp)` ile büyütüldü: bir avatarın üstünde seçilecek kadar. Noktanın ne anlama geldiğini avatarın açıklaması söyler ("İbrahim Öztürk, çevrimiçi"); nokta okuyucudan gizlidir.
The status dots are made larger with `BadgeStyle(dotSize = 12.dp)`: large enough to be made out on an avatar. The avatar's description says what the dot means ("İbrahim Öztürk, online"); the dot is hidden from screen readers.

> Kendi rengi ve kendi açıklaması
A colour and a description of its own

> `colors` rozete bir tonun değil, verilen rengin dolgusunu verir: burada temanın hiçbir rolünde olmayan, uygulamanın kendi moru. Yalnızca verilen alanlar değişir; verilmeyeni yine ton belirler.
`colors` gives the badge a fill of the given colour, not of a tone: here the app's own purple, which is in none of the theme's roles. Only the fields that are set change; the tone still decides the rest.

> Bu rozetler tek başına durur, bir ikonun üstünde değil. Bu yüzden ne söylediklerini kendileri söyler: `contentDescription` verildi ve ekran okuyucu "4 yeni teklif" diye okur.
These badges stand alone, not on an icon. So they say what they mean themselves: each is given a `contentDescription`, and a screen reader reads "4 new offers".

> Bir yazının yanında
Beside a text

> Rozet bir yazının üstünde de durabilir. `PantrixBadgedBox` içeriğinin satır çizgisini korur: `alignByBaseline` ile "yeni" etiketi yanındaki başlıkla aynı satırda durur, nokta da etiketin köşesinde.
A badge can stand on a text too. `PantrixBadgedBox` keeps the baseline of its content: with `alignByBaseline` the "new" label stands on the same line as the title beside it, and the dot on the label's corner.

> Canlı nokta
A live dot

> Atan bir nokta (`pulse`): canlı bir şeyin işareti, akan bir kayıt gibi. Halka yer kaplamaz; sistem daha az hareket isterse çizilmez. Sayılı bir rozet atmaz.
A dot that pulses (`pulse`): the mark of something live, as a log that streams. The ring takes no room; it is not drawn where the system asks for less motion. A badge with a count does not pulse.

> Bir şeyin üstünde duran küçük bir işaret: bir sayı ya da yalnızca bir nokta. Okunmamış mesajları, bekleyen bildirimleri, bir kişinin çevrimiçi olup olmadığını söyler. Kendi başına bir şey anlatmaz; üstünde durduğu ikonla ya da avatarla birlikte okunur.
A small mark that stands on something else: a count, or just a dot. It tells of unread messages, of notifications that are waiting, of whether a person is online. By itself it says nothing; it is read together with the icon or the avatar it sits on.

> **Sayı ya da nokta.** `count` verilirse sayıyı yazan bir haptır, verilmezse bir nokta. Tek haneli sayı bir dairenin içindedir.
**A count or a dot.** With a `count` the badge is a pill that writes the number; without one, a dot. A number of one digit sits in a circle.

> **Taşan sayı.** `maxCount`'u aşan sayı "99+" diye yazılır ve hap orada büyümeyi bırakır.
**A count that overflows.** A number above `maxCount` is written "99+", and the pill stops growing there.

> **Kısa yazılan sayı.** `compact = true` sayıyı bir kartın rakamı gibi, temanın dilinde binlerle kısaltır: "884.4K". Bir Int'in tutamayacağı sayı Long olarak verilir.
**A count written short.** `compact = true` writes the count short, by the thousand, as a card writes its figure, in the theme's language: "884.4K". A count an Int cannot hold is given as a Long.

> **Sıfır da bir sayıdır.** Sıfır "0" olarak çizilir: sayacak bir şey kalmadığında rozeti kaldırmak çağıranın işidir. Sıfırın altındaki bir sayı da "0" olur.
**Zero is a count too.** Zero is drawn as "0": taking the badge away when there is nothing left to count is the caller's to do. A number below zero is drawn as "0" as well.

> **Altı ton.** `tone` rozeti temanın bir rolüyle doldurur; `colors` rol dışı bir renk verir.
**Six tones.** `tone` fills the badge from one of the theme's roles; `colors` gives a colour that no role has.

> **Bir şeyin köşesinde.** `PantrixBadgedBox` rozeti içeriğinin köşesine oturtur; yuvarlak bir içerikte kutunun değil çemberin üstüne (`BadgeOverlap.Circular`).
**On the corner of something.** `PantrixBadgedBox` sets the badge on a corner of its content; on round content it sets it on the circle, not on the box (`BadgeOverlap.Circular`).

> **Ekran okuyucu.** `contentDescription` verilmeyen rozet okuyucudan gizlidir: tek başına okunan bir "3" bir şey anlatmaz, sayıyı üstünde durduğu öğenin açıklaması söyler.
**Screen reader.** Without a `contentDescription` the badge is hidden from screen readers: a lone "3" read out says nothing, and the number is said by the description of the element the badge sits on.

> **Yazı ölçeği.** Sayı temanın `caption` stiliyle yazılır ve sistemin yazı boyutuyla birlikte büyür, hap da onunla.
**Font scale.** The number is set in the theme's `caption` style and grows with the system's text size, and the pill with it.
