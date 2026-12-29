# samples/AutoResizeTextFieldSamples.kt

> En yalın hâli
At its plainest

> En az yazılan: bir `TextFieldState` ve bir etiket. Alana genişlik verilmedi: kutu stilindeki en az genişliktedir ve yazıyla birlikte genişlemez. Adres o kutuya sığmayacak kadar uzun, bu yüzden küçülmüş olarak çizilir.
The least it takes: a `TextFieldState` and a label. The field is given no width: the box has its style's least width, and does not grow wider with its text. The address is too long for that box, so it is drawn in a smaller size.

> Yazmaya devam et: yazı en küçük boyutuna, temanın `footnote` boyutuna kadar küçülür; orada küçülmeyi bırakır ve her alandaki gibi kayar. Sil: yazı yeniden büyür, ama stilinin boyutunu, burada `body`'yi, geçmez.
Keep typing: the text shrinks down to its smallest size, the theme's `footnote` size; there it stops shrinking and scrolls, as the text of any field does. Delete: the text grows back, but not past its style's size, here `body`.

> "Atatürk Bulvarı No: 125, Daire 14, Çankaya"
"Atatürk Bulvarı No: 125, Daire 14, Çankaya"

> "Adres"
"Address"

> "Tutar"
"Amount"

> "Yazdıkça küçülür, sildikçe büyür"
"Shrinks as you type, grows back as you delete"

> "TL"
"TL"

> "Gönder"
"Send"

> "Bir tutar yazın"
"Enter an amount"

> "$entered TL gönderilecek"
"$entered TL will be sent"

> "Atatürk Bulvarı No: 125, Daire 14, Kızılay Mahallesi, Çankaya, Ankara"
"Atatürk Bulvarı No: 125, Daire 14, Kızılay Mahallesi, Çankaya, Ankara"

> "Verilmedi: footnote boyutu"
"Not given: footnote size"

> "En küçük 14 sp"
"Smallest 14 sp"

> "En küçük 0,8 em"
"Smallest 0.8 em"

> "Kart numarası"
"Card number"

> "Numara tamam"
"Number complete"

> "$missing rakam daha"
"Digits to go: $missing"

> "TR ile başlayan 26 karakterli bir IBAN yazın"
"Enter a 26-character IBAN that starts with TR"

> "TR000000000000000000000000"
"TR000000000000000000000000"

> "Uzun olsa da bütünü görünür"
"Long as it is, all of it stays in view"

> "IBAN'ı kaydet"
"Save IBAN"

> "IBAN kaydedildi"
"IBAN saved"

> "Kuryeye not"
"Note for the courier"

> "Zili çalmayın, kapıya bırakın"
"Don't ring the bell, leave it at the door"

> "Dört satıra kadar büyür, sonra yazı küçülür"
"Grows to four lines, then the text shrinks"

> "Notu kaydet"
"Save note"

> "Bir not yazın"
"Write a note"

> "Not kaydedildi: ${written.length} karakter"
"Note saved. Characters: ${written.length}"

> "Kart mesajı"
"Card message"

> "Alanın yüksekliği sabit: yazı sığmak için küçülür"
"The field's height is fixed: the text shrinks to fit"

> "Çekilecek tutar"
"Amount to withdraw"

> "Günlük limiti aşıyor: en çok 50.000 TL"
"Over the daily limit: 50.000 TL at most"

> "Günlük limit 50.000 TL"
"Daily limit 50.000 TL"

> "125000000000000,00"
"125000000000000,00"

> "Bakiye"
"Balance"

> "Salt okunur: headline stilinde, sığmak için küçüldü"
"Read-only: in the headline style, shrunk to fit"

> "Kayıtlı kart"
"Saved card"

> "Devre dışı: bu ödemede değiştirilemez"
"Disabled: cannot be changed for this payment"

> "2026 Bahar Kampanyası"
"2026 Spring Campaign"

> "Kampanya adı"
"Campaign name"

> "PX-2026-0914"
"PX-2026-0914"

> "Takip numarası"
"Tracking number"

> "İyi ki doğdun! Yeni yaşın sana sağlık, mutluluk ve bolca neşe getirsin. "
"Happy birthday! May the year ahead bring you health, happiness and plenty of joy. "

> "Birlikte geçireceğimiz daha nice güzel yıllara."
"Here's to many more good years together."

> // Sağdan sola: sonra eklenen her nokta, önce eklenenlerin solunda kalır ve yerlerini kaydırmaz.
// From right to left: each dot added later lies to the left of those added before it, and does not shift them.

> Büyük yazılan bir tutar
An amount set large

> Bir havale tutarı, temanın en büyük stilinde: `textStyle = PantrixTheme.typography.display`. Birkaç rakam kutuyu doldurur; sonrakilerle rakamlar kutuya sığacak kadar küçülür, kutunun eni de boyu da aynı kalır. Kutu, bu stilin bir satırını alacak kadar uzundur.
The amount of a money transfer, in the theme's largest style: `textStyle = PantrixTheme.typography.display`. A few digits fill the box; with the ones that follow, the digits get as small as it takes to fit, and the box keeps both its width and its height. The box is tall enough to hold a line of this style.

> Klavyesi ondalık klavyedir, tutar olmayanı bir giriş dönüşümü geri çevirir, binlik noktaları da bir çıkış dönüşümü yalnızca gösterirken koyar. Sığdırılan, çizilen yazıdır: noktalar da hesaba girer.
Its keyboard is the decimal one, an input transformation turns down what is not an amount, and an output transformation puts in the dots between the thousands only for display. What is fitted is the text as it is drawn: the dots count too.

> Metin kullanılacağı anda durumdan okunur: düğmeye basılınca `amount.text`. Okunan, yazılan metindir; gösterimde eklenen noktalar onun parçası değildir.
The text is read from the state at the moment it is used: `amount.text` when the button is pressed. What is read is the text that was typed; the dots added for display are no part of it.

> En küçük boyut
The smallest size

> Üç alan da `title` stilinde aynı adresi tutar. Adres hiçbirinin kutusuna sığmaz, bu yüzden her biri kendi en küçük boyutuna inmiştir. İlkinde `minFontSize` verilmedi: yazı temanın `footnote` boyutuna kadar küçülür. İkincide en küçük boyut 14 sp'dir. Üçüncüde em olarak verildi: `0.8.em`, stilin kendi boyutunun onda sekizi.
All three fields hold the same address in the `title` style. The address fits none of their boxes, so each is down to its own smallest size. The first is given no `minFontSize`: the text shrinks down to the theme's `footnote` size. In the second the smallest size is 14 sp. In the third it is given in em: `0.8.em`, eight tenths of the style's own size.

> En küçük boyutunda da sığmayan yazı küçülmeyi bırakır ve her alandaki gibi kayar. Stilin kendi boyutunda ya da üstünde bir `minFontSize` yazıyı hiç küçültmez.
A text that still does not fit at its smallest size stops shrinking and scrolls, as the text of any field does. With a `minFontSize` at the style's own size or above it, the text never shrinks.

> Metnini String olarak tutan alan
A field whose text is held as a String

> On altı rakamlı bir kart numarası. Çağıran numarayı bir `String` olarak tutar: alan onu gösterir ve her değişikliği sorar, rakam olmayan bir değişiklik alınmadığı için de gösterilmez. Yardım metni o `String`'ten üretilir. Bu biçim satırlarını `singleLine`, `minLines` ve `maxLines` ile alır.
A card number of sixteen digits. The caller holds the number as a `String`: the field shows it and asks for every change, and since a change that is not all digits is not taken, it is not shown either. The supporting text is made from that `String`. This overload takes its lines as `singleLine`, `minLines` and `maxLines`.

> Yazı `title` stilindedir ve sığmadığı kutuda küçülür. En küçük boyutu etiket boyutudur (`minFontSize = PantrixTheme.typography.label.fontSize`): numara ondan küçük yazılmaz. Yer tutucu da yazının stilindedir.
The text is in the `title` style, and shrinks in a box it does not fit. Its smallest size is the label size (`minFontSize = PantrixTheme.typography.label.fontSize`): the number is never set smaller than that. The placeholder is in the text's style too.

> Forma bağlı bir IBAN
An IBAN bound to a form

> `field` alan biçim değerini, hatasını ve adını formdaki alanından alır: IBAN eksik bırakılıp çıkılırsa kuralın mesajı yardım metninin yerine geçer. `form` verilen alanda klavyenin eylem tuşu formu "IBAN'ı kaydet" düğmesi üzerinden gönderir. Forma bağlı bir alanın metni formdaki alanın değeridir: ayrıca alınması gerekmez.
The overload that takes a `field` gets its value, its error and its name from its field in the form: if the focus leaves while the IBAN is incomplete, the rule's message takes the place of the supporting text. In a field that is given `form`, the keyboard's action key submits the form through the "Save IBAN" button. The text of a field bound to a form is the value of the form's field: it does not have to be read separately.

> Yirmi altı karakter `callout` stilinde dar bir kutuya sığmaz: yazı küçülür ve IBAN'ın bütünü görünür kalır.
Twenty-six characters in the `callout` style do not fit a narrow box: the text shrinks, and the whole IBAN stays in view.

> Birkaç satırlık bir not
A note of several lines

> `lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 4)` ile yazı satırlara bölünür: kutu iki satır boyundadır ve yazıyla birlikte dört satıra kadar büyür. Not dört satırı geçince kutu aynı kalır, yazı satır aralığıyla birlikte sığacak kadar küçülür. Enter yeni satır açar.
With `lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 4)` the text wraps: the box is two lines tall, and grows with the text to four lines. Once the note passes four lines the box stays as it is, and the text gets as small as it takes to fit, its line spacing with it. Enter starts a new line.

> Metin kullanılacağı anda durumdan okunur: düğmeye basılınca `note.text`.
The text is read from the state at the moment it is used: `note.text` when the button is pressed.

> Yüksekliği verilen alan
A field given a height

> Bir hediye kartına yazılan mesaj, yüksekliği verilen bir alanda: `Modifier.height(180.dp)`. Yükseklik alanın bütününündür: kutu, etiketle yardım metninin bıraktığını doldurur ve mesaj kısayken de aynı boydadır. Yazı `title` stilinde başlar; kutuya sığmayınca bütünü görünecek en büyük boyuta iner, silindikçe yeniden büyür.
A message written on a gift card, in a field that is given a height: `Modifier.height(180.dp)`. The height is the whole field's: the box fills what the label and the supporting text leave of it, and is just as tall while the message is short. The text starts in the `title` style; when it does not fit the box it goes down to the largest size in which all of it is in view, and it grows back as it is deleted.

> Satır sınırı verilmemiştir (`TextFieldLineLimits.MultiLine()`): yazının sığacağı yer alanın yüksekliğidir.
No line limit is given (`TextFieldLineLimits.MultiLine()`): the room the text is fitted to is the field's height.

> Yardım metni ve hata
Supporting text and error

> `supportingText` kutunun altında durur. `error = true` kenarlığı, etiketi, yardım metnini ve imleci `danger` rolüne çevirir ve mesaj ekran okuyucuya hata olarak bildirilir. Alan hatada başlar: 75.000, günlük limitin üstünde. Bir rakam sil: hata kalkar.
`supportingText` stands under the box. `error = true` turns the border, the label, the supporting text and the caret to the `danger` role, and the message is announced to a screen reader as an error. The field starts in error: 75.000 is over the daily limit. Delete a digit: the error goes.

> Hatayı alan değil çağıran hesaplar; burada `amount.text`'i okuyarak. Okunan, yazılan rakamlardır: binlik noktaları yalnızca çizilir.
It is the caller that works out the error, not the field; here by reading `amount.text`. What is read is the digits that were typed: the dots between the thousands are only drawn.

> Salt okunur ve devre dışı
Read-only and disabled

> `readOnly = true` alan değiştirilemez, ama odaklanır ve metni seçilip kopyalanır. Bakiye `headline` stilindedir ve binlik noktalarıyla gösterilir; sığmadığı kutuda, yazılabilen bir alandaki gibi küçülür.
A field with `readOnly = true` cannot be changed, but it can be focused, and its text selected and copied. The balance is in the `headline` style and is shown with the dots between its thousands; in a box it does not fit, it shrinks as it does in a field that can be typed into.

> `enabled = false` alan temanın devre dışı renkleriyle çizilir ve odak almaz. Yazısı yine kutusuna sığdırılır.
A field with `enabled = false` is drawn in the theme's disabled colours and takes no focus. Its text is still fitted to its box.

> Kendi renkleri ve stili
Its own colours and style

> Bu alanın kendi stil ve renk sınıfı yoktur: `PantrixTextField`'ın `TextFieldColors`'ını ve `TextFieldStyle`'ını alır. Metin alanlarını yeniden biçimleyen bir ürün bunu da biçimlemiş olur.
This field has no style or colour class of its own: it takes the `TextFieldColors` and the `TextFieldStyle` of `PantrixTextField`. A product that restyles its text fields restyles this one with them.

> İlk alanda yazı, odaktaki kenarlık ve imleç uygulamanın kendi morudur. İkincinin kutusu tam yuvarlaktır: `TextFieldStyle(shape = ShapeRole.Full)`. `textStyle` ile `style` ayrı şeylerdir: ilki yazının, ikincisi kutunun stilidir.
In the first field the text, the focused border and the caret are the app's own purple. The second field's box is fully round: `TextFieldStyle(shape = ShapeRole.Full)`. `textStyle` and `style` are two different things: the first is the text's style, the second the box's.

> Yazısı görünür kalmak için küçülen metin alanı: bir tutar, bir kart numarası, kısa bir not; bütünü okunan her şey. Yazı kutuya sığdığı sürece stilinin boyutundadır; sığmayınca sığacak kadar küçülür, silindikçe yeniden büyür. Kutu yazıyla birlikte genişlemez.
A text field whose text gets smaller to stay in view: an amount, a card number, a short note; anything that is read whole. The text is as large as its style says while it fits the box; when it does not, it gets as small as it takes to fit, and it grows back as it is deleted. The box does not grow wider with its text.

> Etiketi, kutusu ve yardım metni `PantrixTextField`'ınkilerdir ve onun `style` ile `colors`'ını alır. `TextFieldState` üstüne kuruludur; `value` ve `onValueChange` alan ve bir formun alanını alan birer biçimi daha vardır.
Its label, its box and its supporting text are those of `PantrixTextField`, and it takes that component's `style` and `colors`. It is built on a `TextFieldState`; it has an overload that takes a `value` and an `onValueChange`, and one that takes a form's field.

> **Değişmeyen kutu.** Kutunun eni stilindeki en az genişlik ya da çağıranın verdiğidir; uzayan yazı onu genişletmez, sığacak kadar küçülür.
**A box that does not change.** The box's width is its style's least width or the one its caller gave it; a text that grows longer does not widen it, but gets as small as it takes to fit.

> **En büyük boyut.** `textStyle` yazının en büyük hâlinin stilidir: temanın bir yazı rolü, bir tutar için `headline` gibi. Verilmezse `body`'dir. Stiline göre kısa kalan kutu, o stilin bir satırını alacak kadar uzar.
**The largest size.** `textStyle` is the style of the text at its largest: a role of the theme's typography, such as `headline` for an amount. It is `body` unless given. A box too short for the style grows to hold a line of it.

> **En küçük boyut.** `minFontSize` yazının inebileceği en küçük boyuttur: sp olarak, ya da stilin boyutunun bir payı olan em olarak. Verilmezse temanın `footnote` boyutudur. O boyutta da sığmayan yazı her alandaki gibi kayar.
**The smallest size.** `minFontSize` is the smallest the text gets: a size in sp, or one in em, which is a share of the style's size. It is the theme's `footnote` size unless given. A text that still does not fit at that size scrolls, as the text of any field does.

> **Birkaç satır.** `lineLimits = TextFieldLineLimits.MultiLine(...)` ile yazı satırlara bölünür ve kutu en az satır sayısından en çoğuna kadar onunla uzar. Oradan sonra kutunun boyu değişmez, yazı satır aralığıyla birlikte küçülür.
**Several lines.** With `lineLimits = TextFieldLineLimits.MultiLine(...)` the text wraps, and the box grows with it from the least of its lines to the most. From there the box keeps its height, and the text is set smaller, its line spacing with it.

> **Verilen yükseklik.** Alana verilen yükseklik satır sayısından önce gelir: kutu onu doldurur ve yazı o yüksekliğe sığdırılır.
**A given height.** A height the field is given comes before its lines: the box fills it, and the text is fitted to that height.

> **Sığdırılan, gösterilen yazıdır.** `outputTransformation`'ın yalnızca gösterirken eklediği binlik ayırıcılar ve klavyenin o an yazmakta olduğu da hesaba girer. Yer tutucu yazının stilindedir ve uzunsa o da küçülür.
**What is fitted is the text as it is shown.** The thousands separators that an `outputTransformation` adds only for display count too, and so does what the keyboard is still composing. The placeholder is in the text's style, and where it is long it shrinks too.

> **Küçülen, yazının boyutudur.** Hiçbir şey olduğundan küçük çizilmez: imleç, seçim ve tutamaçları yazının o anki boyutundadır.
**It is the text's size that gets smaller.** Nothing is drawn smaller than it is: the caret, a selection and its handles are those of the size the text is in.

> **Üç biçim.** `state` alan biçimde metin durumdan okunur. `value` ve `onValueChange` alan biçim metni çağıranda tutar ve satırlarını `singleLine`, `minLines`, `maxLines` ile alır. `field` alan biçim bir formun alanına bağlanır.
**Three overloads.** In the one that takes a `state` the text is read from the state. The one that takes a `value` and an `onValueChange` keeps the text with its caller, and takes its lines as `singleLine`, `minLines` and `maxLines`. The one that takes a `field` is bound to a form's field.

> **Metin alanından gelenler.** `label`, `placeholder`, `supportingText`, `error`, ikonlar, `showClearButton`, `maxLength`, klavye ve dönüşümler metin alanındaki gibidir.
**What comes from the text field.** `label`, `placeholder`, `supportingText`, `error`, the icons, `showClearButton`, `maxLength`, the keyboard and the transformations are as they are in the text field.

> **Otomasyon.** `tagKey` ile alan `AutoResizeTextField_<tagKey>`, temizleme düğmesi `AutoResizeTextFieldClear_<tagKey>` adını alır. Alan odağı aldığını ve temizlendiğini bildirir, metnini asla.
**Automation.** With `tagKey` the field is named `AutoResizeTextField_<tagKey>`, and its clear button `AutoResizeTextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
