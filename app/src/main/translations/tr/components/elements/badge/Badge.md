# components/elements/badge/Badge.kt

> A count or a status dot for another element, hidden from screen readers unless it is described.
Başka bir öğe için bir sayı ya da durum noktası; açıklama verilmedikçe ekran okuyuculardan gizlenir.

> count, notification dot, status dot, indicator, unread, counter
rozet, sayı, bildirim noktası, durum noktası, gösterge, okunmamış, sayaç

> Puts a badge on a corner of its content, on the box around it or on the circle in it, without changing the content's size.
İçeriğinin bir köşesine, çevresindeki kutuya ya da içindeki daireye bir rozet koyar; içeriğin boyutunu değiştirmez.

> badge on icon, notification badge, icon with count, corner badge, overlay badge
ikon üstünde rozet, bildirim rozeti, sayılı ikon, köşe rozeti

> A count or a status dot, usually put on another element with `PantrixBadgedBox`.
Bir sayı ya da bir durum noktası. Çoğunlukla `PantrixBadgedBox` ile başka bir öğenin üstüne konur.

> Without a `count` the badge is a dot. With one it is a pill that grows with its number, and a circle around one digit. Above `maxCount` it reads that number and a plus, `99+` by default, and stops growing. Zero is drawn as `0`: taking a badge away when there is nothing to count is the caller's to do. A count below zero is drawn as `0` too: a number a server got wrong is no reason to bring an app down. A `compact` badge writes its count short instead, by the thousand, and a count past what an Int holds is given to the overload that takes a Long.
`count` verilmeyen rozet bir noktadır. Verilen, sayısıyla büyüyen bir hap ve tek haneli bir sayının çevresinde bir dairedir. `maxCount`'un üstünde o sayıyı ve bir artıyı yazar, varsayılan olarak `99+`, ve büyümeyi bırakır. Sıfır `0` olarak çizilir: sayacak bir şey kalmadığında rozeti kaldırmak çağıranın işidir. Sıfırın altındaki bir sayı da `0` çizilir: bir sunucunun yanlış verdiği bir sayı bir uygulamayı çökertmek için bir neden değildir. `compact` bir rozet sayısını bunun yerine binlerle kısaltarak yazar; bir Int'in tuttuğunu aşan bir sayı Long alan aşırı yüklemeye verilir.

> The number is set in the theme's caption type and grows with the font scale, and the pill with it. It is always at least as wide as it is tall.
Sayı temanın caption stiliyle yazılır ve yazı ölçeğiyle birlikte büyür, hap da onunla. Hap her zaman en az yüksekliği kadar geniştir.

> Without a `contentDescription` the badge is hidden from screen readers. A lone "3" read out after an icon says nothing, so what the badge sits on should say it, "Inbox, 3 unread", and a badge says something of its own only where it stands alone. A badge is not pressed, and has no touch target.
`contentDescription` verilmeyen rozet ekran okuyucudan gizlenir. Bir ikonun ardından tek başına okunan bir "3" bir şey söylemez. Bu yüzden sayıyı rozetin üstünde durduğu şey söylemelidir: "Gelen kutusu, 3 okunmamış". Rozet yalnızca tek başına durduğu yerde kendi adına bir şey söyler. Rozet basılmaz ve dokunma hedefi yoktur.

> the badge's modifier.
Rozetin modifier'ı.

> the number to show, or null for a dot.
Gösterilecek sayı; nokta için null.

> the largest number that is written out. It has to be positive.
Olduğu gibi yazılan en büyük sayı. Pozitif olmalıdır.

> the colour role the badge is filled from.
Rozetin dolgusunu veren renk rolü.

> this badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
Bu rozetin, tonunun renkleri yerine geçen kendi renkleri. Verdiği renkler kullanılır, gerisi tonundan gelir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> what a screen reader says for the badge, or null to hide the badge from it.
Ekran okuyucunun rozet için söylediği. Rozeti okuyucudan gizlemek için null.

> whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it is written whole, and `maxCount` does not cut it. A screen reader still hears `contentDescription`.
Sayının bir kartın rakamı gibi binlerle kısaltılarak yazılıp yazılmadığı: `884.4K` ve `1.2M`, temanın dilinde `PantrixStrings.compact`'ın yazdığı gibi, Türkçede `884,4 B`. Binin altında tam yazılır ve `maxCount` onu kesmez. Ekran okuyucu yine `contentDescription`'ı duyar.

> whether a ring grows out of a dot and fades, again and again: the mark of something live, as a stream that is being received. The ring takes no room. It is not drawn where the system asks for less motion, nor around a badge with a count.
bir noktadan bir halkanın büyüyüp tekrar tekrar solup solmadığı: canlı bir şeyin işareti, alınmakta olan bir akış gibi. Halka yer kaplamaz. Sistem daha az hareket istediğinde ve sayılı bir rozetin çevresinde çizilmez.

> the badge's automation key: it is `Badge_<tagKey>`, and is tagged only when given one.
Rozetin otomasyon anahtarı: rozet `Badge_<tagKey>` etiketini taşır ve yalnızca anahtar verildiğinde etiketlenir.

> A badge of a count that is a Long, as a log's entries or a page's views can pass what an Int holds: the same badge as `PantrixBadge` of an Int, which says what each part of it does. Given as the first argument, the count chooses this overload: `PantrixBadge(count = requests, compact = true)`.
Long olan bir sayının rozeti; bir günlüğün kayıtları ya da bir sayfanın görüntülenmeleri bir Int'in tuttuğunu aşabilir: her parçasının ne yaptığını söyleyen, bir Int'in `PantrixBadge`'iyle aynı rozet. İlk argüman olarak verilen sayı bu aşırı yüklemeyi seçer: `PantrixBadge(count = requests, compact = true)`.

> the largest number that is written out, unless the badge is `compact`. It has to be positive.
Rozet `compact` değilse tam yazılan en büyük sayı. Pozitif olmalıdır.

> this call's own style: over every enclosing one and under the density.
Bu çağrının kendi stili: çevresindeki her stilin üstünde, yoğunluğun altında.

> whether the count is written short, by the thousand, in the theme's language: `884.4K`.
Sayının temanın dilinde binlerle kısaltılarak yazılıp yazılmadığı: `884.4K`.

> Puts `badge` on `content`, with its middle on a corner of it, and takes no room for it.
`badge`'i `content`'in üstüne, ortası bir köşesine gelecek şekilde koyar ve rozet için yer ayırmaz.

> The box is as large as `content`. The badge hangs over its edge and pushes nothing aside, so a badge that comes and goes moves nothing around it. A parent that clips cuts what hangs over. The badge is as large as its number, whatever it sits on, and a baseline of `content` is the box's, so a badged label lines up with the text beside it. A badge wider than it is tall has its round end on the corner and grows away from the content, as the badge of a tab does: three digits cover no more of an icon than one.
Kutu `content` kadar büyüktür. Rozet kutunun kenarından dışarı taşar ve hiçbir şeyi itmez. Bu yüzden gelip giden bir rozet çevresindeki hiçbir şeyi oynatmaz. Kırpan bir üst öğe taşan kısmı keser. Rozet, neyin üstünde durursa dursun, sayısı kadar büyüktür. `content`'in satır çizgisi kutunun da satır çizgisidir, böylece rozetli bir etiket yanındaki yazıyla aynı hizada durur. Yüksekliğinden geniş bir rozetin yuvarlak ucu köşeye oturur ve rozet içerikten dışarı doğru büyür, bir sekmenin rozetinin yaptığı gibi: üç hane bir ikonun, tek hanenin örttüğünden fazlasını örtmez.

> `alignment` says which corner, or which edge: the top corner where lines end by default, which is the top left in a right-to-left layout. `overlap` says what the corners are corners of. Put the box around the icon itself: the corner of something larger, such as a button with its touch target, is far from what is drawn.
`alignment` hangi köşe ya da hangi kenar olduğunu söyler: varsayılanı satırların bittiği yandaki üst köşedir, sağdan sola düzende bu sol üst köşedir. `overlap` köşelerin neyin köşeleri olduğunu söyler. Kutu ikonun kendisinin çevresine konur: dokunma hedefiyle birlikte bir düğme gibi daha büyük bir şeyin köşesi, çizilenden uzaktadır.

> what is put on the content: usually a `PantrixBadge`. Nothing, where there is nothing to show.
İçeriğin üstüne konan şey: çoğunlukla bir `PantrixBadge`. Gösterilecek bir şey yoksa hiçbir şey.

> the box's modifier.
Kutunun modifier'ı.

> where on `content` the middle of the badge is.
Rozetin ortasının `content` üstünde nerede olduğu.

> whether that is on the box around `content`, or on the circle in it.
Bu yerin `content`'in çevresindeki kutunun mu, içindeki çemberin mi üstünde olduğu.

> what the badge belongs to.
Rozetin ait olduğu şey.

> How a badge is coloured: one of the theme's colour roles, so a brand changes every badge at once.
Rozetin nasıl renklendiği: temanın renk rollerinden biriyle. Böylece bir marka bütün rozetleri birden değiştirir.

> A badge is filled in every tone, from the role's `color` and `onColor`. It is a mark a few millimetres across with no room to be subtle: on the role's pale `container` a number reads as a stray digit and not as a badge, and a dot has nothing on it to hold a contrast with at all.
Rozet her tonda rolün `color` ve `onColor` renkleriyle dolu çizilir. Birkaç milimetre genişliğinde bir işarettir ve inceliğe yeri yoktur: rolün soluk `container` rengi üstünde bir sayı rozet gibi değil, ortada kalmış bir rakam gibi okunur, bir noktanın ise üstünde kontrast kuracak hiçbir şeyi yoktur.

> The brand's colour: a count that is good news, or one to notice without alarm.
Markanın rengi: iyi haber olan ya da telaşa gerek olmadan fark edilecek bir sayı.

> Something worth knowing: a count of items, a new entry.
Bilmeye değer bir şey: bir öğe sayısı, yeni bir kayıt.

> Something that worked or is well: a finished job, someone who is online.
Başarıyla biten ya da yolunda olan bir şey: bitmiş bir iş, çevrimiçi olan biri.

> Something to look at before it becomes a problem.
Soruna dönüşmeden önce bakılması gereken bir şey.

> Something that needs attention: unread messages, failures. The default, as Android's own badge is.
Dikkat isteyen bir şey: okunmamış mesajlar, hatalar. Varsayılan budur, Android'in kendi rozetinde olduğu gibi.

> A count with no urgency at all.
Hiç aciliyeti olmayan bir sayı.

> How a badge lies on what it is the badge of, in a `PantrixBadgedBox`.
Bir `PantrixBadgedBox` içinde rozetin, ait olduğu şeyin üstünde nasıl durduğu.

> On the box around it: its corner or its edge. For an icon, a label, a picture with corners. The default.
Ait olduğu şeyin çevresindeki kutunun üstünde: köşesinde ya da kenarında. Bir ikon, bir etiket, köşeli bir resim için. Varsayılan.

> On the circle inside that box. For a round avatar, whose own edge is well inside the corners of its box: a badge on the corner would hang beside it and not on it.
O kutunun içindeki çemberin üstünde. Yuvarlak bir avatar için: avatarın kendi kenarı kutusunun köşelerinin epey içindedir, köşedeki bir rozet avatarın üstünde değil yanında asılı kalırdı.
