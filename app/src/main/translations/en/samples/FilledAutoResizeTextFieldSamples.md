# samples/FilledAutoResizeTextFieldSamples.kt

> En yalın hâli
At its plainest

> En az yazılan: bir `TextFieldState` ve bir etiket. Alana genişlik verilmedi: kutu stilindeki en az genişliktedir ve yazıyla birlikte genişlemez. Hesap adı o kutuya sığmayacak kadar uzun, bu yüzden küçülmüş olarak çizilir; alanda bir metin olduğu için etiket de yazının üstündeki satırındadır.
The least there is to write: a `TextFieldState` and a label. The field was given no width: the box is at its style's least width and does not grow wider with its text. The account name is too long for that box, so it is drawn smaller; and since the field holds a text, the label is on its own line above the text.

> Metni sil: yazı yeniden büyür. Alan boşalıp odaktan çıkınca etiket yazının yerine iner.
Delete the text: what is left grows back. Once the field is empty and loses the focus, the label comes down to the text's place.

> "Yılmaz Mimarlık ve Mühendislik Limited Şirketi"
"Yılmaz Mimarlık ve Mühendislik Limited Şirketi"

> "Hesap adı"
"Account name"

> "Stil verilmedi"
"No style given"

> "title stilinde"
"In the title style"

> "display stilinde, boş"
"In the display style, empty"

> "Yılmaz Mimarlık, Mühendislik ve Danışmanlık Limited Şirketi"
"Yılmaz Mimarlık, Mühendislik ve Danışmanlık Limited Şirketi"

> "Verilmedi: footnote boyutu"
"Not given: footnote size"

> "En küçük 16 sp"
"Smallest 16 sp"

> "Ödenecek tutar"
"Amount to pay"

> "Yazdıkça küçülür, sildikçe büyür"
"Shrinks as you type, grows back as you delete"

> "TL"
"TL"

> "ViewModel: tutar \"${uiState.amount}\", ${uiState.amount.length} hane"
"ViewModel: amount \"${uiState.amount}\", digits: ${uiState.amount.length}"

> "Öde"
"Pay"

> "${uiState.amount} TL ödendi"
"${uiState.amount} TL paid"

> "Müşteri numarası"
"Customer number"

> "Numara tamam"
"Number complete"

> "$missing rakam daha"
"Digits to go: $missing"

> "Bir referans kodu yazın"
"Enter a reference code"

> "Referans kodu"
"Reference code"

> "Dekontun üstündeki kod"
"The code on the receipt"

> "Referansı kaydet"
"Save reference"

> "Referans kaydedildi"
"Reference saved"

> "Teslimat adresi"
"Delivery address"

> "Mahalle, sokak, kapı numarası"
"Neighbourhood, street, house number"

> "${address.length} karakter"
"Characters: ${address.length}"

> "34 abc 1903"
"34 abc 1903"

> "Araç plakası"
"Licence plate"

> "Plakayı büyük harfle yazın"
"Type the plate in capitals"

> "Ruhsatta yazdığı gibi"
"As written on the registration document"

> "TR330006100519786457841326"
"TR330006100519786457841326"

> "Kayıtlı IBAN"
"Saved IBAN"

> "Devre dışı: başlık stilinde, sığmak için küçüldü"
"Disabled: in the title style, shrunk to fit"

> "PX-2026-0914-TR-000187"
"PX-2026-0914-TR-000187"

> "Sözleşme numarası"
"Contract number"

> "Salt okunur: seçilip kopyalanabilir"
"Read-only: it can be selected and copied"

> "Yaz 2026 Koleksiyonu"
"Summer 2026 Collection"

> "Liste adı"
"List name"

> "KP-48213"
"KP-48213"

> "Kupon"
"Coupon"

> Yazı stili ve kutunun boyu
The text style and the box's height

> `textStyle` yazının en büyük hâlinin stilidir; verilmezse yazı `body` boyutundadır. Büyük bir stil kutuyu yalnızca etiketinin ve o stilin bir satırının sığacağı kadar uzatır: ilk iki alanı karşılaştır.
`textStyle` is the style of the text at its largest; without it the text is in the `body` size. A large style makes the box taller only by what its label and one line of that style need: compare the first two fields.

> Üçüncü alan boş ve `display` stilinde. Etiket, yazının stili ne olursa olsun, yazının yerinde `body` boyutunda durur. Alana bas: etiket yukarı çıkar ve yer tutucu yazının stilinde belirir.
The third field is empty and in the `display` style. Whatever the text's style, the label rests in the text's place in the `body` size. Press the field: the label moves up, and the placeholder appears in the text's style.

> En küçük boyut
The smallest size

> İki alan da `title` stilinde aynı adı tutar ve ad ikisinin kutusuna da sığmaz. İlkinde `minFontSize` verilmedi: yazı temanın `footnote` boyutuna kadar küçülür. İkincide 16 sp'den küçük yazılmaz. `minFontSize` em olarak da verilebilir: o zaman stilin kendi boyutunun bir payıdır.
Both fields hold the same name in the `title` style, and the name fits neither box. The first was given no `minFontSize`: the text shrinks as far as the theme's `footnote` size. In the second it is never set smaller than 16 sp. `minFontSize` can also be given in em: it is then a share of the style's own size.

> En küçük boyutunda da sığmayan yazı küçülmeyi bırakır ve her alandaki gibi kayar.
A text that still does not fit at its smallest size stops shrinking and scrolls, as the text of any field does.

> Metnini bir ViewModel'e taşıyan tutar
An amount that carries its text to a ViewModel

> Bir ödeme tutarı, `headline` stilinde. Alan durumunu `rememberTextFieldState` ile, ViewModel'in o an tuttuğu değerden kurar; durumdaki metni `snapshotFlow` ile izler ve her değişikliği ViewModel'e bildirir. Metin alanın durumundan böyle alınır.
A payment amount, in the `headline` style. The field's state is created with `rememberTextFieldState`, from the value the ViewModel holds at that moment; the text in the state is followed with `snapshotFlow`, and every change is reported to the ViewModel. This is how the text is taken from the field's state.

> ViewModel'deki ilk değer bir kez okunur. Sonrası tek yönlüdür: metin alandan ViewModel'e akar. Ekran yeniden kurulduğunda ViewModel yerinde kalır ve alan onun değeriyle başlar.
The first value in the ViewModel is read once. From then on it goes one way: the text flows from the field to the ViewModel. When the screen is composed anew the ViewModel is still there, and the field starts with its value.

> Alttaki satır ViewModel'in tuttuğunu gösterir, düğme de ondan okur: bir tutar gelmeden basılamaz.
The line below shows what the ViewModel holds, and the button reads from it too: it cannot be pressed until an amount has arrived.

> Metnini String olarak tutan alan
A field whose text is held as a String

> On iki rakamlı bir müşteri numarası. Çağıran numarayı bir `String` olarak tutar: alan onu gösterir ve her değişikliği sorar, rakam olmayan bir değişiklik alınmadığı için de gösterilmez. Yardım metni o `String`'ten üretilir.
A customer number of twelve digits. The caller holds the number as a `String`: the field shows it and asks for every change, and since a change that is not all digits is not taken, it is not shown either. The supporting text is made from that `String`.

> Sorulan metin bir sonraki kareye kadar `value` olarak geri dönmelidir, yoksa alan eski metni gösterir ve imleç sıçrar: metni, geri çağrının hemen yazdığı bir durumda tut; metin bir akışta yaşıyorsa `state` alan biçimi seç.
The text that is asked for has to come back as `value` by the next frame, or the field shows the old text and the caret jumps: keep the text in state that the callback writes at once, and choose the overload that takes a `state` when the text lives in a flow.

> Forma bağlı bir referans kodu
A reference code bound to a form

> `field` alan biçim değerini, hatasını ve adını formdaki alanından alır: kod boş bırakılıp çıkılırsa kuralın mesajı yardım metninin yerine geçer. `form` verilen alanda klavyenin eylem tuşu formu "Referansı kaydet" düğmesi üzerinden gönderir.
The overload that takes a `field` gets its value, its error and its name from its field in the form: leave the code empty and move on, and the rule's message takes the place of the supporting text. In a field that is given `form`, the keyboard's action key submits the form through the "Save reference" button.

> Forma bağlı bir alanın metni formdaki alanın değeridir: ayrıca alınması gerekmez.
The text of a field bound to a form is the value of the form's field: it does not have to be taken separately.

> Birkaç satırlık bir adres
An address of several lines

> Birkaç satırlık bir teslimat adresi. Çağıran adresi bir `String` olarak tutar; alan bu biçimde satırlarını `singleLine`, `minLines` ve `maxLines` ile alır. Kutu iki satır boyundadır ve üç satıra kadar büyür; adres üç satırı geçince kutu aynı kalır, yazı satır aralığıyla birlikte sığacak kadar küçülür.
A delivery address of several lines. The caller holds the address as a `String`; in this overload the field takes its lines as `singleLine`, `minLines` and `maxLines`. The box is two lines tall and grows to three; once the address passes three lines the box stays as it is, and the text is set as small as it takes to fit, its line spacing with it.

> Yardım metni çağıranın tuttuğu `String`'ten üretilir. Sınırı 240 karakterdir; sayacı `showCharacterCount = false` ile gizlenmiştir.
The supporting text is made from the `String` the caller holds. Its limit is 240 characters; its count is hidden with `showCharacterCount = false`.

> Yardım metni ve hata
Supporting text and error

> `supportingText` kutunun altında durur. `error = true` kutuyu `danger` rengiyle çerçeveler; yardım metni ve imleç de o renge döner ve mesaj ekran okuyucuya hata olarak bildirilir. Etiket kendi renginde kalır.
`supportingText` stands under the box. `error = true` outlines the box in the `danger` colour; the supporting text and the caret turn to that colour too, and a screen reader announces the message as the error. The label keeps its own colour.

> Alan hatada başlar: plakada küçük harfler var. Onları büyük harfle yeniden yaz: hata kalkar. Hatayı alan değil çağıran hesaplar; burada `plate.text`'i okuyarak.
The field starts in error: the plate has lowercase letters. Type them again in capitals: the error goes. It is the caller, not the field, that works out the error; here by reading `plate.text`.

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` alanın dolgusunu kaldırır: alan temanın devre dışı yazı rengiyle çizilir ve odak almaz. Yazısı yine kutusuna sığdırılır: IBAN `title` stilindedir ve sığmadığı kutuda küçülür.
`enabled = false` takes the field's fill away: the field is drawn in the theme's disabled text colour and takes no focus. Its text is still fitted to its box: the IBAN is in the `title` style, and is set smaller in a box it does not fit.

> `readOnly = true` alanın dolgusu yerindedir: alan odaklanır, metni seçilir ve kopyalanır, yalnızca değiştirilemez.
With `readOnly = true` the field keeps its fill: it can be focused, and its text selected and copied; it just cannot be changed.

> Kendi renkleri ve stili
Its own colours and style

> Bu alan, dolgulu metin alanının `FilledTextFieldColors`'ını ve `FilledTextFieldStyle`'ını alır: dolgulu alanlar birlikte biçimlenir.
This field takes the filled text field's `FilledTextFieldColors` and `FilledTextFieldStyle`: the filled fields are restyled together.

> İlk alanın dolgusu, etiketi, yazısı, çerçevesi ve imleci uygulamanın kendi morundandır; odaktaki dolgu verilmedi, temanın yüzey rengidir. İkincinin kutusu tam yuvarlaktır: `FilledTextFieldStyle(shape = ShapeRole.Full)`. `textStyle` yazının, `style` kutunun stilidir.
The first field's fill, label, text, outline and caret are from the app's own purple; the fill with the focus was not given, and is the theme's surface colour. The second's box is fully round: `FilledTextFieldStyle(shape = ShapeRole.Full)`. `textStyle` is the style of the text, `style` that of the box.

> Etiketi kutusunun içinde duran ve yazısı görünür kalmak için küçülen metin alanı: bir tutar, bir kart numarası, kısa bir not, dolgulu metin alanının kutusunda. Yazı kutuya sığdığı sürece stilinin boyutundadır; sığmayınca sığacak kadar küçülür, silindikçe yeniden büyür.
A text field whose label is inside its box and whose text gets smaller to stay in view: an amount, a card number, a short note, in the filled text field's box. The text is as large as its style says while it fits the box; when it does not, it is set as small as it takes to fit, and it grows back as it is deleted.

> Kutusu `PantrixFilledTextField`'ınkidir, küçülen yazısı `PantrixAutoResizeTextField`'ınki. Dolgulu alanın `style` ve `colors`'ını alır: dolgulu alanlar birlikte biçimlenir, yazısını küçülten iki alan da birbirinin yerine geçebilir. `TextFieldState` üstüne kuruludur; `value` ve `onValueChange` alan ve bir formun alanını alan birer biçimi daha vardır.
Its box is `PantrixFilledTextField`'s, and its shrinking text `PantrixAutoResizeTextField`'s. It takes the filled field's `style` and `colors`: the filled fields are restyled together, and the two fields that shrink their text can stand in for each other. It is built on a `TextFieldState`, and has an overload that takes a `value` and an `onValueChange`, and one that takes a form's field.

> **Kutunun içindeki etiket.** `label` dinlenirken yazının yerinde durur: yazının stili ne olursa olsun `body` boyutunda. Odakta ya da bir metin varken yazının üstündeki satırına çıkar.
**The label inside the box.** At rest `label` stands in the text's place: in the `body` size, whatever the text's style. With the focus, or while the field holds a text, it moves up to its own line above the text.

> **Değişmeyen kutu.** Kutunun eni stilindeki en az genişlik ya da çağıranın verdiğidir; uzayan yazı onu genişletmez, sığacak kadar küçülür ve kısalınca yeniden büyür.
**A box that does not change.** The box's width is its style's least or the one its caller gave it; a text that grows longer does not widen it: it is set as small as it takes to fit, and grows back when it is shortened.

> **En büyük boyut.** `textStyle` yazının en büyük hâlinin stilidir: temanın bir yazı rolü, bir tutar için `title` gibi. Büyük bir stil kutuyu yalnızca etiketinin ve o stilin bir satırının sığacağı kadar uzatır.
**The largest size.** `textStyle` is the style of the text at its largest: a role of the theme's typography, such as `title` for an amount. A large style makes the box taller only by what its label and one line of that style need.

> **En küçük boyut.** `minFontSize` yazının inebileceği en küçük boyuttur: sp olarak, ya da stilin boyutunun bir payı olan em olarak. Verilmezse temanın `footnote` boyutudur. O boyutta da sığmayan yazı her alandaki gibi kayar.
**The smallest size.** `minFontSize` is the smallest the text gets: a size in sp, or one in em, which is a share of the style's size. It is the theme's `footnote` size unless given. A text that still does not fit at that size scrolls, as the text of any field does.

> **Birkaç satır.** Birkaç satırlı alanda kutu en az satır sayısından en çoğuna kadar yazıyla uzar; oradan sonra kutunun boyu değişmez, yazı satır aralığıyla birlikte küçülür.
**Several lines.** In a field of several lines the box grows with its text from the least of its lines to the most; from there the box keeps its height, and the text is set smaller, its line spacing with it.

> **Verilen yükseklik.** Alana verilen yükseklik satır sayısından önce gelir: kutu, yardım metninin bıraktığını doldurur ve yazı o yüksekliğe sığdırılır.
**A given height.** A height the field is given comes before its lines: the box fills what the supporting text leaves of it, and the text is fitted to that height.

> **Yer tutucu.** `placeholder` etiket yerinden çıkmışken, alan boş ve odaktayken görünür. Yazının stilindedir ve uzunsa o da küçülür.
**Placeholder.** `placeholder` shows while the label is out of its place: while the field is empty and has the focus. It is in the text's style, and where it is long it shrinks too.

> **Dolgu, çerçeve ve hata.** Kutu dinlenirken dolgulu ve çerçevesizdir; odakta ve hatada çerçevelenir. `error` etiketin rengini değiştirmez. Devre dışı alanın dolgusu yoktur.
**Fill, outline and error.** At rest the box is filled and has no outline; it is outlined with the focus and in error. `error` does not change the label's colour. A disabled field has no fill.

> **Üç biçim.** `state` alan biçimde metin durumdan okunur. `value` ve `onValueChange` alan biçim metni çağıranda tutar ve satırlarını `singleLine`, `minLines`, `maxLines` ile alır. `field` alan biçim bir formun alanına bağlanır.
**Three overloads.** In the one that takes a `state` the text is read from the state. The one that takes a `value` and an `onValueChange` keeps the text with its caller, and takes its lines as `singleLine`, `minLines` and `maxLines`. The one that takes a `field` is bound to a form's field.

> **Otomasyon.** `tagKey` ile alan `FilledAutoResizeTextField_<tagKey>`, temizleme düğmesi `FilledAutoResizeTextFieldClear_<tagKey>` adını alır. Alan odağı aldığını ve temizlendiğini bildirir, metnini asla.
**Automation key.** With `tagKey` the field is named `FilledAutoResizeTextField_<tagKey>`, and its clear button `FilledAutoResizeTextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
