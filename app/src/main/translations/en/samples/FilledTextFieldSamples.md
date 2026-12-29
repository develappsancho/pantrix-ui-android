# samples/FilledTextFieldSamples.kt

> "Şirket"
"Company"

> "Faturada yazacak ad"
"The name on the invoice"

> // `show` snackbar kapanınca döner: `submit` onu beklemez, düğme de o ana kadar yüklenmez.
// `show` returns once the snackbar has closed: `submit` does not wait for it, nor does the button load until then.

> En yalın hâli
At its plainest

> En az yazılan: bir `TextFieldState` ve bir etiket. Etiket kutunun içindedir: alan boşken ve odakta değilken yazının yerinde durur. Alana bas: etiket yazının üstündeki kendi satırına çıkar ve yazıya yer açar. Alan boş bırakılıp çıkılırsa yerine döner.
The least it takes: a `TextFieldState` and a label. The label is inside the box: it rests in the text's place while the field is empty and without the focus. Press the field: the label moves up to its own line above the text and makes room for the text. If the focus leaves the field while it is empty, the label goes back to its place.

> Yazılan metin durumdan okunur: alttaki satır `city.text`'i yazıldıkça gösterir.
The typed text is read from the state: the line below shows `city.text` as it is typed.

> "Şehir"
"City"

> "Henüz bir şehir yazılmadı"
"No city typed yet"

> "Yazılan: ${city.text}"
"Typed: ${city.text}"

> "Web sitesi"
"Website"

> "https://ornek.com"
"https://example.com"

> "Kadıköy"
"Kadıköy"

> "İlçe"
"District"

> "Mahalle ara"
"Search neighbourhoods"

> "ayşe yılmaz"
"ayşe yılmaz"

> "Kullanıcı adı"
"Username"

> "Kullanıcı adında boşluk olamaz"
"A username cannot contain spaces"

> "Profilinizin adresinde görünür"
"Appears in your profile's address"

> "Şube ara"
"Search branches"

> "Aranan şube: ${query.text}"
"Branch searched for: ${query.text}"

> "Son kullanma tarihi"
"Expiry date"

> "AA/YY"
"MM/YY"

> "Tutulan metin: \"${expiry.text}\""
"Text held: \"${expiry.text}\""

> "Alıcının adını yazın"
"Enter the recipient's name"

> "Alıcı adı soyadı"
"Recipient's full name"

> "IBAN'ı yazın"
"Enter the IBAN"

> "IBAN"
"IBAN"

> "TR00 0000 0000 0000 0000 0000 00"
"TR00 0000 0000 0000 0000 0000 00"

> "Tutar"
"Amount"

> "Yalnızca rakam"
"Digits only"

> "TL"
"TL"

> "Açıklama"
"Note"

> "Kira, aidat, borç…"
"Rent, dues, debt…"

> "Gönder"
"Send"

> "Para gönderildi"
"Money sent"

> "Para gönderildi: ${note.text}"
"Money sent: ${note.text}"

> "Şikâyetiniz"
"Your complaint"

> "Alanın yüksekliği sabit: metin kutunun içinde kayar"
"The field's height is fixed: the text scrolls inside the box"

> "Vadesiz TL - 1042"
"TL current account - 1042"

> "Gönderen hesap"
"Sending account"

> "Bu işlemde değiştirilemez"
"Cannot be changed in this transaction"

> "TR33 0006 1005 1978 6457 8413 26"
"TR33 0006 1005 1978 6457 8413 26"

> "IBAN'ınız"
"Your IBAN"

> "Salt okunur: seçilip kopyalanabilir"
"Read-only: it can be selected and copied"

> "Referans kodu"
"Referral code"

> "PX-0000"
"PX-0000"

> "Varsa, sizi davet eden kişinin kodu"
"The code of the person who invited you, if any"

> "Kampanya kodu"
"Promo code"

> "Tam yuvarlak kutu"
"Fully round box"

> "Küçük köşeler, kalın çerçeve"
"Small corners, thick outline"

> "Kartımdan aynı ödeme iki kez çekildi.\n"
"The same payment was taken from my card twice.\n"

> "İlki ayın üçünde, ikincisi dördünde.\n"
"The first was on the third of the month, the second on the fourth.\n"

> "İkisi de aynı tutarda ve aynı işyerinden.\n"
"Both are for the same amount and from the same merchant.\n"

> "Dekontların ikisi de elimde.\n"
"I have both receipts.\n"

> "Birinin iade edilmesini istiyorum."
"I would like one of them refunded."

> // Açıklama, kullanılacağı anda durumdan okunur.
// The note is read from the state at the moment it is used.

> Etiket ve yer tutucu
Label and placeholder

> İlk alan boş: etiket yazının yerinde durur ve yer tutucu görünmez. Alana bas: etiket yukarı çıkar, yer tutucu onun bıraktığı yerde belirir. Yer tutucu bir etiket değildir; ne yazılacağına bir örnek verir.
The first field is empty: the label rests in the text's place and the placeholder is not shown. Press the field: the label moves up, and the placeholder appears where the label was. A placeholder is not a label; it gives an example of what to type.

> İkinci alanda bir metin var, etiketi bu yüzden hep yukarıdadır. Üçüncünün etiketi yok: metin kutunun ortasında durur, yer tutucu alan boş olduğu sürece görünür ve alanın adını ekran okuyucuya `contentDescription` söyler.
The second field holds a text, so its label is always up. The third has no label: the text stands in the middle of the box, the placeholder shows whenever the field is empty, and `contentDescription` tells a screen reader the field's name.

> Yardım metni ve hata
Supporting text and error

> `supportingText` kutunun altında durur. `error = true` kutuyu `danger` rengiyle çerçeveler; yardım metni ve imleç de o renge döner ve mesaj ekran okuyucuya hata olarak bildirilir. Etiket kendi renginde kalır: hatayı çerçeve ve mesaj söyler. Dolgu, odakta olduğu gibi, yüzey rengine döner.
`supportingText` stands under the box. `error = true` outlines the box in the `danger` colour; the supporting text and the caret turn to that colour too, and a screen reader announces the message as the error. The label keeps its own colour: the outline and the message are what show the error. The fill turns to the surface's colour, as it does with the focus.

> Alan hatada başlar. Boşluğu sil: çerçeve hatanın renginden çıkar ve hata mesajının yerini yardım metni alır.
The field starts in error. Delete the space: the outline loses the error's colour and the supporting text takes the place of the error message.

> İkon, temizleme düğmesi ve eylem tuşu
Icon, clear button and action key

> `leadingIcon` etiketin ve metnin önünde durur. Yuva içine konanı boyutlandırmaz; ikon, dolgulu alanın stilindeki boyutu alır: `PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp()`. `showClearButton` alan boş değilken onu boşaltan düğmeyi gösterir: düğme imleci alanda bırakır ve Tab durağı değildir.
`leadingIcon` stands before the label and the text. A slot does not size what is put in it; the icon takes the size in the filled field's style: `PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp()`. While the field is not empty, `showClearButton` shows the button that empties it: the button leaves the caret in the field, and is no stop for Tab.

> `keyboardOptions` klavyenin eylem tuşunu "Ara" yapar; `onKeyboardAction` o tuşa basılınca çağrılır. Bir şey yazıp klavyenin "Ara" tuşuna ya da Enter'a bas: uygulamanın snackbar'ı arananı söyler.
`keyboardOptions` makes the keyboard's action key "Search"; `onKeyboardAction` is called when that key is pressed. Type something and press the keyboard's "Search" key or Enter: the app's snackbar says what was searched for.

> Giriş ve çıkış dönüşümleri
Input and output transformations

> `inputTransformation` rakam olmayan bir şey içeren değişikliği bütünüyle geri çevirir; `maxLength = 4` onun geçirdiğine uygulanır. `outputTransformation` ay ile yılın arasına bir eğik çizgi çizer: çizgi metne girmez.
`inputTransformation` turns an edit down whole if it holds anything that is not a digit; `maxLength = 4` applies to what it lets through. `outputTransformation` draws a slash between the month and the year: the slash is not part of the text.

> "1228" yaz: kutuda "12/28" görünür, alttaki satırın okuduğu `expiry.text` ise dört rakamdır.
Type "1228": the box shows "12/28", while `expiry.text`, which the line below reads, is four digits.

> Bir para gönderme formu
A money transfer form

> Bir para gönderme formu, üç biçim bir arada. İlk iki alan forma bağlıdır: değerini, hatasını ve adını formdaki alanından alır; boş bırakılıp çıkılırsa kuralın mesajı kutunun altında görünür ve kutu hata rengiyle çerçevelenir. Tutar alanı metnini bir `String` olarak tutar ve rakam olmayanı `onValueChange` içinde geri çevirir: geri çevrilen değişiklik ekranda görünmez. Sınırı yedi rakamdır; sayacı `showCharacterCount = false` ile gizlenmiştir.
A money transfer form, with the three overloads together. The first two fields are bound to the form: each takes its value, its error and its name from its field in the form; if the focus leaves one while it is empty, the rule's message shows under the box and the box is outlined in the error colour. The amount field holds its text as a `String` and turns down whatever is not a digit in `onValueChange`: an edit that is turned down is not shown. Its limit is seven digits; its count is hidden with `showCharacterCount = false`.

> Açıklama üç satır yüksekliğindedir: sığmayan metin kutunun içinde kayar ve sonundaki çubuk ne kadar kaydığını gösterir. Metni `rememberTextFieldState` ile kurulan durumdadır ve gönderilirken oradan okunur: bildirim onu `note.text` ile alır.
The note is three lines tall: a text that does not fit scrolls inside the box, and the bar at its end shows how far. Its text is in the state created with `rememberTextFieldState`, and is read from there when the form is sent: the notification reads it with `note.text`.

> İlk üç alanda klavyenin "İleri" tuşu odağı sonraki alana taşır. Alanları boş bırakıp "Gönder"e bas: form gönderilmez, hatalı ilk alan odağı alır.
In the first three fields the keyboard's "Next" key moves the focus to the next field. Leave the fields empty and press "Send": the form is not sent, and the first field in error takes the focus.

> Yüksekliği verilen alan
A field given a height

> Alana verilen yükseklik alanın bütününündür: `Modifier.height(140.dp)`. Kutu, altındaki yardım metninin bıraktığı yüksekliği alır; etiket ve metin kutunun içinde kalır, sığmayan metin orada kayar ve sonundaki çubuk ne kadar kaydığını gösterir.
A height given to the field is the whole field's: `Modifier.height(140.dp)`. The box takes what the supporting text under it leaves of that height; the label and the text stay inside the box, a text that does not fit scrolls there, and the bar at its end shows how far.

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` alanın dolgusunu kaldırır: devre dışı alan, üstünde durduğu zeminde temanın devre dışı yazı rengiyle çizilir, odak almaz ve ekran okuyucuya devre dışı olduğu söylenir. `colors` ne verirse versin böyledir: devre dışı bir alan uygulamanın her yerinde aynı görünür.
`enabled = false` takes the field's fill away: a disabled field is drawn in the theme's disabled text colour on the ground it stands on, takes no focus, and a screen reader is told that it is disabled. This is so whatever `colors` gives: a disabled field looks the same everywhere in an app.

> `readOnly = true` alanın dolgusu ve renkleri yerindedir: alan odaklanır, metni seçilir ve kopyalanır, yalnızca değiştirilemez.
With `readOnly = true` the field keeps its fill and its colours: it can be focused and its text selected and copied; it just cannot be changed.

> Kendi renkleri
Its own colours

> `colors` ile verilen renkler kullanılır, verilmeyenler temadaki rolünde kalır. İlk alanın renkleri temanın `info` rolünden alınır. Dinlenirken dolgu rolün yumuşak tonudur; etiket, yazı ve ikon o tonun üstünde okunan renktedir. Odakta ve fare üstündeyken çerçeve rolün kendi rengidir. Odaktaki dolgu, yer tutucu, yardım metni ve hata rengi verilmemiştir: temadaki hâlleriyle kalır.
The colours given with `colors` are used, and the ones left out stay the theme's roles. The first field takes its colours from the theme's `info` role. At rest the fill is the role's soft tone; the label, the text and the icon are in the colour that reads on that tone. With the focus and under a pointer the outline is the role's own colour. The fill with the focus, the placeholder, the supporting text and the error colour are not given: they stay as the theme has them.

> İkinci alan aynısını uygulamanın kendi moruyla yapar: temanın hiçbir rolünde olmayan bir renk. Alana bas: çerçeve ve imleç mordur, dolgu odakta temanın yüzey rengine döner.
The second field does the same with the app's own purple: a colour that is in none of the theme's roles. Press the field: the outline and the caret are purple, and with the focus the fill turns to the theme's surface colour.

> Kendi stili
Its own style

> `style` bu çağrının kendi stilidir: yalnızca verdiği alanlar değişir, gerisi temanın stilinden gelir.
`style` is this call's own style: only the fields it sets change, and the rest comes from the theme's style.

> İlk alanın kutusu tam yuvarlaktır: `FilledTextFieldStyle(shape = ShapeRole.Full)`. İkincinin köşeleri küçüktür ve `borderWidth = 2.dp` ile çerçevesi kalındır. Çerçeve odakta, hatada ve fare üstündeyken görünür; dinlenirken kutunun çerçevesi yoktur. Üçüncüde vardır: `FilledTextFieldColors(outline = …)`. Onun etiketi alan boşken de yukarıda, küçük durur (`keepsLabelRaised = true`), yer tutucu altındadır; yazılan yarı kalın, yer tutucu incedir (`textWeight`, `placeholderWeight`).
The first field's box is fully round: `FilledTextFieldStyle(shape = ShapeRole.Full)`. The second has small corners and, with `borderWidth = 2.dp`, a thick outline. The outline shows with the focus, in error and under a pointer; at rest the box has none. The third has one: `FilledTextFieldColors(outline = …)`. Its label stays small at the top while the field is empty too (`keepsLabelRaised = true`), with the placeholder under it; what is typed is semi-bold and the placeholder light (`textWeight`, `placeholderWeight`).

> Etiketi kutusunun içinde duran metin alanı. Etiket, alan boşken ve odakta değilken yazının yerinde durur; alana odaklanılınca ya da bir şey yazılınca yazının üstündeki kendi satırına çıkar. Kutu dinlenirken dolguludur ve çerçevesi yoktur; odakta `primary`, hatada `danger` rengiyle çerçevelenir.
A text field whose label is inside its box. The label rests in the text's place while the field is empty and without the focus; it moves up to its own line above the text when the field takes the focus or something is typed. The box is filled and has no outline at rest; it is outlined in the `primary` colour with the focus, and in the `danger` colour in error.

> Altındaki metin alanı `PantrixTextField`'ınkidir, etrafındaki çizim başkadır: ikisi aynı şeyleri alır ve birbirinin yerine geçebilir. `TextFieldState` üstüne kuruludur; `value` ve `onValueChange` alan ve bir formun alanını alan birer biçimi daha vardır.
Underneath it is `PantrixTextField`'s text field, with another decoration around it: the two take the same things and can stand in for each other. It is built on a `TextFieldState`, and has an overload that takes a `value` and an `onValueChange`, and one that takes a form's field.

> **Kutunun içindeki etiket.** `label` dinlenirken yazının yerinde ve yazının boyutundadır; odakta ya da bir metin varken küçülür ve kendi satırına çıkar. Etiketi olmayan alanda metin kutunun ortasında durur.
**The label inside the box.** At rest `label` is in the text's place and in the text's size; with the focus, or while there is a text, it shrinks and moves up to its own line. In a field with no label the text stands in the middle of the box.

> **Yer tutucu.** `placeholder` etiket yerinden çıkmışken görünür: alan boş ve odaktayken. Etiketi olmayan alanda alan boş olduğu sürece görünür.
**Placeholder.** `placeholder` shows while the label is out of its place: while the field is empty and has the focus. In a field with no label it shows whenever the field is empty.

> **Dolgu ve çerçeve.** Kutu dinlenirken dolgulu ve çerçevesizdir. Odakta ve hatada dolgu yüzey rengine döner ve kutu çerçevelenir; fare üstündeyken de bir çerçeve alır. Devre dışı alanın dolgusu yoktur.
**Fill and outline.** At rest the box is filled and has no outline. With the focus and in error the fill turns to the surface's colour and the box is outlined; it takes an outline under a pointer too. A disabled field has no fill.

> **Yardım metni ve hata.** `supportingText` kutunun altında yazar. `error` çerçeveyi, yardım metnini ve imleci `danger` rolüne çevirir ve ekran okuyucuya bildirilir; etiket kendi renginde kalır.
**Supporting text and error.** `supportingText` is written under the box. `error` turns the outline, the supporting text and the caret to the `danger` role, and a screen reader is told; the label keeps its own colour.

> **Birkaç satır.** `lineLimits = TextFieldLineLimits.MultiLine(...)` ile kutu en az satır sayısı kadar boyludur, en çok satır sayısına kadar uzar ve oradan sonra metni içinde kaydırır: sonundaki çubuk ne kadar kaydığını gösterir.
**Several lines.** With `lineLimits = TextFieldLineLimits.MultiLine(...)` the box is as tall as its least lines, grows to its most, and from there scrolls its text inside it: the bar at its end shows how far.

> **İkonlar, temizleme düğmesi, sayaç.** `leadingIcon` etiketin ve metnin önünde, `trailingIcon` arkasında durur. `showClearButton` alanı boşaltan düğmeyi gösterir; `maxLength` uzunluğu sınırlar ve sayacı yazar.
**Icons, clear button, count.** `leadingIcon` stands before the label and the text, and `trailingIcon` after them. `showClearButton` shows the button that empties the field; `maxLength` limits the length and writes the count.

> **Klavye ve dönüşümler.** `keyboardOptions`, `onKeyboardAction`, `inputTransformation`, `outputTransformation` ve `contentType` metin alanınınkilerle aynıdır.
**Keyboard and transformations.** `keyboardOptions`, `onKeyboardAction`, `inputTransformation`, `outputTransformation` and `contentType` are the same as the text field's.

> **Üç biçim.** `state` alan biçimde metin durumdan okunur. `value` ve `onValueChange` alan biçim metni çağıranda tutar; onda kaydırma çubuğu yoktur. `field` alan biçim değerini, hatasını ve adını formdaki alanından alır.
**Three overloads.** In the one that takes `state` the text is read from the state. The one that takes `value` and `onValueChange` keeps the text with its caller; it has no scroll bar. The one that takes `field` takes its value, its error and its name from its field in the form.

> **Stil ve renkler.** `style` (`FilledTextFieldStyle`) kutunun şeklini ve ölçülerini, `colors` (`FilledTextFieldColors`) renklerini değiştirir: yalnızca verilen alanlar. Devre dışı alan ne verilirse verilsin dolgusuzdur ve temanın devre dışı yazı rengindedir.
**Style and colours.** `style` (`FilledTextFieldStyle`) changes the box's shape and dimensions, and `colors` (`FilledTextFieldColors`) its colours: only the fields that are set. A disabled field has no fill and is in the theme's disabled text colour whatever is given.

> **Yazının boyu.** Yazılan yazı, dinlenen etiket ve yer tutucu stilin `textRole`'üyle yazılır: `body` (16sp).
**Text size.** What is typed, the resting label and the placeholder are set in the style's `textRole`: `body` (16sp).

> **Otomasyon.** `tagKey` ile alan `FilledTextField_<tagKey>`, temizleme düğmesi `FilledTextFieldClear_<tagKey>` adını alır. Alan odağı aldığını ve temizlendiğini bildirir, metnini asla.
**Automation.** With `tagKey` the field is named `FilledTextField_<tagKey>`, and its clear button `FilledTextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
