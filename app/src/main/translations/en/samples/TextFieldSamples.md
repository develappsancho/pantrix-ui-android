# samples/TextFieldSamples.kt

> En yalın hâli
At its plainest

> En az yazılan: bir `TextFieldState` ve bir etiket. Durum `rememberTextFieldState()` ile kurulur ve yazılan metin ondan okunur; alttaki satır `name.text`'i yazıldıkça gösterir.
The least there is to write: a `TextFieldState` and a label. The state is created with `rememberTextFieldState()`, and what is typed is read from it; the line below shows `name.text` as it is typed.

> Etiket kutunun üstünde durur ve yerinden oynamaz; etikete basmak da imleci kutuya koyar. Odağı kutunun kenarlığı gösterir. `tagKey` alanın test etiketini kurar: `TextField_<tagKey>`.
The label sits above the box and stays there; a press on the label puts the caret in the box too. The box's border is what shows the focus. `tagKey` sets the field's test tag: `TextField_<tagKey>`.

> "Ad"
"Name"

> "Henüz bir şey yazılmadı"
"Nothing typed yet"

> "Yazılan: ${name.text}"
"Typed: ${name.text}"

> "Sipariş ara"
"Search orders"

> "Aranan: ${query.text}"
"Searched for: ${query.text}"

> "Kullanıcı adı"
"Username"

> "Ağırlık"
"Weight"

> "kg"
"kg"

> "acme"
"acme"

> "Workspace adresi"
"Workspace address"

> "pantrix.app/w/"
"pantrix.app/w/"

> "Cihazda en çok"
"At most on the device"

> "olay"
"events"

> "Adres: pantrix.app/w/${handle.text}"
"Address: pantrix.app/w/${handle.text}"

> "$missing karakter daha"
"Characters missing: $missing"

> "En az 4 karakter"
"At least 4 characters"

> "Web sitesi"
"Website"

> "https://"
"https://"

> "Açıklama"
"Description"

> "Bağdat Cad. No: 12\nKat 3, Daire 8"
"Bağdat Cad. No: 12\nKat 3, Daire 8"

> "Adres (tek satır)"
"Address (one line)"

> "Metindeki satır sonu boşluk olarak görünür"
"The line break in the text shows as a space"

> "Mesaj"
"Message"

> "Takma ad"
"Nickname"

> "Takma ad: $nickname"
"Nickname: $nickname"

> "Kurye notu"
"Note for the courier"

> "Zil çalışmıyor, kapıyı çalın"
"The doorbell does not work, please knock"

> "Kuryeye iletilir"
"Passed on to the courier"

> "Teslimat talimatı"
"Delivery instructions"

> "Alanın yüksekliği sabit: metin kutunun içinde kayar"
"The field's height is fixed: the text scrolls inside the box"

> "Cep telefonu"
"Mobile phone"

> "5XX XXX XX XX"
"5XX XXX XX XX"

> "Başında sıfır olmadan, on rakam"
"Ten digits, without the leading zero"

> "Tutulan metin: \"${phone.text}\""
"Text held: \"${phone.text}\""

> "Adet"
"Quantity"

> "Adet: ${quantity.text}"
"Quantity: ${quantity.text}"

> "Adınızı yazın"
"Enter your name"

> "Ad soyad"
"Full name"

> "Kartınızda yazdığı gibi"
"As it appears on your card"

> "Geçerli bir e-posta adresi yazın"
"Enter a valid email address"

> "E-posta"
"Email"

> "ad@ornek.com"
"name@example.com"

> "Kaydet"
"Save"

> "Bilgiler kaydedildi"
"Details saved"

> "Pantrix A.Ş."
"Pantrix A.Ş."

> "Devre dışı"
"Disabled"

> "Kuruluşunuz belirler"
"Set by your organisation"

> "SIP-2026-0914"
"SIP-2026-0914"

> "Salt okunur"
"Read-only"

> "Değiştirilemez; seçilip kopyalanabilir"
"Cannot be changed; can be selected and copied"

> "PANTRIX10"
"PANTRIX10"

> "İndirim kodu"
"Discount code"

> "Kod geçerli: %10 indirim"
"Code valid: 10% off"

> "Davet kodu"
"Invitation code"

> "PX-0000"
"PX-0000"

> "Ürün ara"
"Search products"

> "Yorum"
"Comment"

> "Başlık"
"Title"

> "Konu"
"Subject"

> "Fare yalnızca kutunun üstündeyken sayılır"
"The pointer counts only while it is over the box"

> "Odakta: ${if (focused) "evet" else "hayır"} · Fare üstünde: ${if (hovered) "evet" else "hayır"}"
"Focused: ${if (focused) "yes" else "no"} · Pointer over it: ${if (hovered) "yes" else "no"}"

> "Apartmanın sokak kapısı kilitli olur: zile iki kez basın.\n"
"The building's street door is kept locked: ring the bell twice.\n"

> "Kimse açmazsa bekçi kulübesine bırakın.\n"
"If nobody answers, leave it at the guard's booth.\n"

> "Koli ağırsa asansörü kullanın, üçüncü kat.\n"
"If the parcel is heavy, take the lift: third floor.\n"

> "Kapıda köpek var: havlar ama ısırmaz.\n"
"There is a dog at the door: it barks but does not bite.\n"

> "Akşam altıdan sonra evde olurum.\n"
"I am at home after six in the evening.\n"

> "Ulaşamazsanız kapıcıyı arayın."
"If you cannot reach me, call the caretaker."

> "Pantrix Shop"
"Pantrix Shop"

> "Projenin adı"
"Project name"

> // Sondan başa: sonra eklenen her boşluk, önce eklenenlerin solunda kalır ve yerlerini kaydırmaz.
// From the end to the start: each space added later stands to the left of the ones added before it, and does not shift their places.

> Etiketsiz bir arama alanı
A search field without a label

> Etiketi olmayan bir arama alanı: adını TalkBack'e `contentDescription` söyler. Yer tutucu da aynı şeyi söylediği için TalkBack onu ayrıca okumaz: alan boşken adı iki kez söylenmez.
A search field that has no label: `contentDescription` tells TalkBack its name. The placeholder says the same, so TalkBack does not read it as well: the field is not named twice while it is empty.

> `leadingIcon` metnin önünde durur. Yuva içine konanı boyutlandırmaz; ikon, alanın stilindeki boyutu alır: `PantrixTheme.style(TextFieldStyle).iconSize`. `showClearButton` alan boş değilken onu boşaltan düğmeyi gösterir; düğme imleci alanda bırakır.
`leadingIcon` stands before the text. A slot does not size what is put in it; the icon takes the size in the field's style: `PantrixTheme.style(TextFieldStyle).iconSize`. While the field is not empty, `showClearButton` shows the button that empties it; the button leaves the caret in the field.

> `keyboardOptions` klavyenin eylem tuşunu "Ara" yapar, `onKeyboardAction` o tuşa basılınca çağrılır. Bir şey yazıp klavyenin arama tuşuna ya da takılı bir klavyede Enter'a bas: uygulamanın snackbar'ı arananı söyler.
`keyboardOptions` makes the keyboard's action key "Search", and `onKeyboardAction` is called when that key is pressed. Type something and press the keyboard's search key, or Enter on a keyboard plugged in: the app's snackbar says what was searched for.

> Önde ve arkada ikon
Leading and trailing icons

> `leadingIcon` metnin önünde, `trailingIcon` arkasında durur: sağdan sola bir düzende yer değiştirirler. İkisi de ikincil yazı rengini alır; yuvaya konan bir yazı da, ikinci alandaki "kg" gibi, o renkte çizilir.
`leadingIcon` stands before the text and `trailingIcon` after it: in a right-to-left layout they change places. Both take the secondary text colour; a text put in a slot, like the "kg" in the second field, is drawn in that colour too.

> Temizleme düğmesi `trailingIcon`'dan önce durur ve Tab durağı değildir: her alandan sonra bir durak, takılı bir klavyeyle bir formu geçmek için gereken basışı ikiye katlardı. TalkBack düğmeye yine de bir düğme olarak ulaşır.
The clear button stands before `trailingIcon` and is no stop for Tab: a stop after every field would double the presses it takes to get through a form with a keyboard plugged in. TalkBack still reaches the button as a button.

> Önek ve sonek
Prefix and suffix

> `prefix` metnin önünde, `suffix` arkasında kutunun içinde duran sözlerdir: ilk alanda bir adresin baştaki parçası, ikincisinde bir sayının birimi. Yer tutucunun yazısında ve renginde çizilirler ve metnin parçası değildirler: kullanıcı onları yazmaz, silemez de; alanın metni yalnızca yazılandır, alttaki satır onu adresin ardına koyar. TalkBack sözleri metinle birlikte okur. Birkaç satırlık bir alan onları göstermez.
`prefix` and `suffix` are words that stand in the box before the text and after it: in the first field the start of an address, in the second a number's unit. They are drawn in the placeholder's type and colour and are not part of the text: the user neither types them nor deletes them; the field's text is only what was typed, and the line below puts it after the address. TalkBack reads the words with the text. A field of several lines does not show them.

> Yardım metni ve hata
Supporting text and error

> `supportingText` kutunun altında, küçük yazıyla durur. `error = true` olunca kenarlık, etiket, yardım metni ve imleç `danger` rolüne döner; yardım metni o zaman neyin düzeltileceğini söyleyen mesajdır ve TalkBack'e hata olarak bildirilir. Birkaç harf yaz: kullanıcı adı dört karakterden kısa kaldıkça alan hatadadır ve kaç karakterin eksik olduğunu söyler.
`supportingText` stands under the box, in a small type. With `error = true` the border, the label, the supporting text and the caret turn to the `danger` role; the supporting text is then the message that says what to put right, and TalkBack is told it as the error. Type a few letters: as long as the username is shorter than four characters the field is in error, and says how many characters are missing.

> Bu alan metnini `TextFieldState` yerine bir `String` olarak tutar: `value` gösterilir, her değişiklik `onValueChange` ile sorulur. Metni olduğu gibi çizer: metnin nasıl gösterileceği `TextFieldState` alan biçimin `outputTransformation`'ıdır, şifre alanı da `PantrixSecureTextField`'dır.
This field keeps its text as a `String`, not in a `TextFieldState`: `value` is shown, and `onValueChange` is asked for every change. It draws the text as it is: how the text is shown is the `outputTransformation` of the overload that takes a `TextFieldState`, and the password field is `PantrixSecureTextField`.

> İsteğe bağlı alan ve etiketin yazısı
An optional field and its label's type

> Boş kalabilecek bir alan: `optional` etiketin sonuna temanın dilinde "İsteğe bağlı" yazar ve TalkBack onu etiketten sonra okur. İkinci alanın etiketi stilinden yazılır: `labelRole` onu dipnot boyunda, `labelWeight` kalın, `labelGap` kutudan 8dp yukarıda çizer. Aynı `optional`, `PantrixTextArea` ve `PantrixSecureTextField`'da da vardır.
A field that may stay empty: `optional` writes "Optional" in the theme's language at the label's end, and TalkBack reads it after the label. The second field's label is set by its style: `labelRole` at the footnote's size, `labelWeight` in bold, and `labelGap` 8dp above the box. The same `optional` is on `PantrixTextArea` and `PantrixSecureTextField`.

> Metnini String olarak tutan alan
A field whose text is held as a String

> `value` ve `onValueChange` alan `PantrixTextField`: alan `value`'yu gösterir ve kullanıcının her değişikliğini `onValueChange` ile sorar. Geri çağrının almadığı değişiklik gösterilmez: süzme orada yapılır, bu biçim `inputTransformation` almaz. Sorulan metin bir sonraki kareye kadar `value` olarak geri dönmelidir, yoksa alan eski metni gösterir ve imleç sıçrar: metni, geri çağrının hemen yazdığı bir durumda tut; metin bir akışta yaşıyorsa `state` alan biçimi seç.
The `PantrixTextField` that takes a `value` and an `onValueChange`: the field shows `value`, and asks `onValueChange` for every change the user makes. A change the callback does not take is not shown: filtering is done there, and this overload takes no `inputTransformation`. The text asked for has to come back as `value` by the next frame, or the field shows the old text and the caret jumps: keep the text in state that the callback writes at once; where the text lives in a flow, pick the overload that takes a `state`.

> Bu biçim satırlarını `singleLine`, `minLines` ve `maxLines` ile alır ve söylenmedikçe tek satırdır. Buradaki alana, başka bir yerden yapıştırılmış gibi, iki satırlık bir adres verildi: alan satır sonunu boşluk olarak gösterir ve ikinci satır kesilmez; tutulan metin olduğu gibi kalır.
This overload takes its lines through `singleLine`, `minLines` and `maxLines`, and is one line unless told otherwise. The field here is given an address of two lines, as if pasted from somewhere else: the field shows the line break as a space, and the second line is not cut off; the text that is held stays as it is.

> String biçiminde satırlar ve eylem tuşu
Lines and the action key in the String overload

> Metnini `String` olarak tutan biçim, satırlarını `lineLimits` ile değil `singleLine`, `minLines` ve `maxLines` ile alır. İlk alan iki satır boyundadır ve dört satıra kadar uzar; oradan sonra metni içinde kaydırır.
The overload that keeps its text as a `String` takes its lines through `singleLine`, `minLines` and `maxLines`, not through `lineLimits`. The first field is two lines tall and grows to four; past that, the text scrolls inside it.

> Klavyenin eylem tuşunu da `onKeyboardAction` değil `keyboardActions` karşılar: `keyboardOptions`'ın adlandırdığı eylem için ne yapılacağını söyler. İkinci alana bir şey yazıp klavyenin eylem tuşuna bas: uygulamanın snackbar'ı yazılanı söyler.
The keyboard's action key, too, is answered by `keyboardActions` and not by `onKeyboardAction`: it says what to do for the action `keyboardOptions` names. Type something in the second field and press the keyboard's action key: the app's snackbar says what was typed.

> Birkaç satır ve karakter sayacı
Several lines and a character count

> `lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3)` kutuyu üç satır boyunda başlatır; kutu metniyle birlikte uzar ve Enter yeni satır açar. Takılı bir klavyede Tab bir sekme yazmaz, odağı ilerletir: yoksa klavyeyle alandan ileri çıkılamazdı.
`lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3)` starts the box three lines tall; the box grows with its text, and Enter starts a new line. On a keyboard plugged in Tab does not type a tab, it moves the focus on: otherwise the keyboard would have no way forward out of the field.

> `maxLength = 120` sınırı aşacak değişikliği bütünüyle geri çevirir: yazı sınırda durur, sığmayan bir yapıştırma hiç alınmaz. Karakterler `String.length`'in saydığı gibi sayılır, bu yüzden bir emoji iki sayılabilir. Sayaç kutunun altında, yardım metninin karşısında yazar. Kodla verilen metin kesilmez: sınırı aşıyorsa kullanıcı onu yine kısaltabilir.
With `maxLength = 120` an edit that would pass the limit is turned down whole: typing stops at the limit, and a paste that does not fit is not put in at all. Characters are counted as `String.length` counts them, so an emoji can count as two. The count is written under the box, opposite the supporting text. Text set in code is not cut: where it is over the limit, the user can still make it shorter.

> Yüksekliği verilen alan
A field given a height

> Alana verilen yükseklik alanın bütününündür: `Modifier.height(160.dp)`. Etiket üstte, yardım metni ve sayaç altta kalır; kutu ikisinin bıraktığı yüksekliği doldurur ve sığmayan metin kutunun içinde kayar. Alanın hiçbir parçası verilen yüksekliğin dışına taşmaz.
A height given to the field is the whole field's: `Modifier.height(160.dp)`. The label stays at the top, and the supporting text and the count at the bottom; the box fills the height they leave, and text that does not fit scrolls inside the box. No part of the field runs outside the height it is given.

> Temizleme düğmesine bas: metin boşalınca da kutu aynı boydadır.
Press the clear button: with its text gone, the box is still the same height.

> Giriş ve çıkış dönüşümleri
Input and output transformations

> `inputTransformation` kullanıcının her değişikliğini alana girmeden görür: buradaki, rakam olmayan bir şey içeren değişikliği bütünüyle geri çevirir. `maxLength` ile birlikte önce dönüşüm çalışır, sınır onun geçirdiğine uygulanır.
`inputTransformation` sees every change the user makes before it enters the field: the one here turns a change down whole if it holds anything but digits. With `maxLength`, the transformation runs first and the limit applies to what it lets through.

> `outputTransformation` metni değiştirmeden nasıl gösterileceğini söyler: numaranın boşlukları yalnızca çizilir. "5321234567" yaz: kutuda "532 123 45 67" görünür, alttaki satırın okuduğu `phone.text` ise boşluksuzdur.
`outputTransformation` says how the text is shown, without changing it: the number's spaces are only drawn. Type "5321234567": the box shows "532 123 45 67", while `phone.text`, which the line below reads, has no spaces.

> Sayı alanı ve eylem tuşu
A field of numbers and the action key

> Sayı yazılan ve yazılınca bir şey yapan alan klavyesini `numberKeyboardOptions` ile ister: klavyenin türünü ve eylem tuşunu birlikte verir. Android'in sayı klavyesi eylemi kendi tuşunda gösterir; takılı bir klavye onu Enter ile gönderir.
A field a number is typed in, with something to do once it is typed, asks for its keyboard with `numberKeyboardOptions`: it gives the keyboard's type and its action key together. Android's keyboard of numbers shows the action on a key of its own; a keyboard plugged in sends it with Enter.

> Bir adet yaz ve klavyenin eylem tuşuna ya da Enter'a bas: uygulamanın snackbar'ı adedi söyler. Sayı klavyesinde bir işaret ve bir ayırıcı, takılı bir klavyede bütün harfler de vardır: onları alan geri çevirir (`inputTransformation`).
Type a quantity and press the keyboard's action key, or Enter: the app's snackbar says the quantity. The keyboard of numbers has a sign and a separator, and a keyboard plugged in every letter: the field turns those down (`inputTransformation`).

> Forma bağlı alanlar
Fields bound to a form

> `field` alan `PantrixTextField` değerini, hatasını ve adını formdaki alanından alır. `tagKey` verilmez: alanın `id`'si otomasyon anahtarıdır (`TextField_<id>`). Boş bir alanın dışına çıkılırsa kuralın mesajı yardım metninin yerine geçer; hata ilk kez o zaman görünür.
The `PantrixTextField` that takes a `field` gets its value, its error and its name from its field in the form. No `tagKey` is given: the field's `id` is the automation key (`TextField_<id>`). When the focus leaves an empty field, the rule's message takes the place of the supporting text; that is when the error first shows.

> `form` verilen alanda klavyenin eylem tuşu formu gönderir. İlk alanda "İleri" tuşu odağı sonraki alana taşır; ikincide eylem tuşu formu "Kaydet" düğmesi üzerinden gönderir ve hatalı bir alan varsa odak ona gider. İki alanı da boş bırakıp "Kaydet"e bas.
In a field given `form`, the keyboard's action key submits the form. In the first field the "Next" key moves the focus to the next field; in the second the action key submits the form through the "Save" button, and where a field is in error the focus goes to it. Leave both fields empty and press "Save".

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` alanı temanın devre dışı renkleriyle çizer: alan odak almaz, yazılamaz ve TalkBack'e devre dışı olduğu söylenir.
`enabled = false` draws the field in the theme's disabled colours: the field takes no focus, cannot be typed into, and TalkBack is told it is disabled.

> `readOnly = true` yalnızca değiştirmeyi kapatır: alan odaklanır, metni seçilir ve kopyalanır.
`readOnly = true` only stops the text being changed: the field can be focused, and its text selected and copied.

> Kendi renkleri
Its own colours

> `colors` ile verilen renkler kullanılır, verilmeyenler temadaki rolünde kalır. İlk alanın renkleri sabit yazılmaz, temanın `success` rolünden alınır: koyu temada da yerini bulur. Kutunun dolgusu rolün yumuşak tonudur; yazı ve ikon o tonun üstünde okunan renktedir; kenarlık ve imleç rolün kendi rengidir. Etiket, yardım metni ve hata rengi verilmemiştir: temadaki hâlleriyle kalır.
The colours given with `colors` are used, and those left out stay the theme's roles. The first field's colours are not written as fixed values but taken from the theme's `success` role: they are right in the dark theme too. The box's fill is the role's soft tone; the text and the icon are in the colour that reads on that tone; the border and the caret are the role's own colour. The label, the supporting text and the error colour are not given: they stay as the theme has them.

> İkinci alanda yalnızca iki renk verildi, uygulamanın kendi moru: odaktaki kenarlık ve imleç. Alana bas ve bir şey yazıp seç: seçimin tutamaçları ve zemini de imlecin rengini alır.
The second field is given only two colours, both the app's own purple: the border while the field has the focus, and the caret. Press the field, type something and select it: the selection's handles and its highlight take the caret's colour too.

> Kendi stili
Its own style

> `style` bu çağrının kendi stilidir: yalnızca verdiği alanlar değişir, gerisi temanın stilinden gelir.
`style` is this call's own style: only the fields it sets change, and the rest comes from the theme's style.

> İlk alan tam yuvarlak bir kutudur: `TextFieldStyle(shape = ShapeRole.Full)`. İkincisi aynı stili alır ama birkaç satırlıdır: tam yuvarlak bir kutunun eğrisi metnin ilk satırına gireceği için alan `ShapeRole.Large` ile çizilir. Üçüncüsünde `height` kutunun en az yüksekliğini büyütür; tek satır kutunun ortasında durur.
The first field is a fully round box: `TextFieldStyle(shape = ShapeRole.Full)`. The second takes the same style but holds several lines: the curve of a fully round box would run into the first line of its text, so the field is drawn with `ShapeRole.Large`. In the third, `height` raises the box's least height; the one line stands in the middle of the box.

> Etkileşimleri dışarıdan izlemek
Watching the interactions from outside

> `interactionSource` alanın etkileşimlerini dışarı taşır: odağını, üstündeki fareyi ve basışlarını. Verilmezse alan kendi kaynağını tutar. Alttaki satır aynı kaynaktan okur: alana bas; bir fare bağlıysa imleci kutunun üstüne getir.
`interactionSource` hoists the field's interactions: its focus, the mouse over it and its presses. Without one, the field keeps a source of its own. The line below reads from the same source: press the field; with a mouse plugged in, bring the pointer over the box.

> Fareyi kutu bildirir: etiketin ve yardım metninin üstündeki fare sayılmaz.
It is the box that reports the pointer: a pointer over the label or over the supporting text does not count.

> Sayaç ve etiketin yeri
Where the count and the label stand

> Sayaç etiketin sonunda (`TextFieldStyle.countPlacement = FieldCountPlacement.Label`), "İsteğe bağlı"nın durduğu yerde; etiket alanın başında bir sütunda (`labelPlacement = FieldLabelPlacement.Start`, `labelWidth`), alan onun yanında: geniş bir formun adları böyle hizalanır. Etiketi olmayan alan sayacını altında tutar. Doldurulması gereken alan (`required`) etiketinin sonuna temanın "Zorunlu" sözünü yazar.
The count at the label's end (`TextFieldStyle.countPlacement = FieldCountPlacement.Label`), where "Optional" stands; the label in a column at the field's start (`labelPlacement = FieldLabelPlacement.Start`, `labelWidth`), the field beside it: a wide form lines its names up so. A field with no label keeps its count under it. A field that has to be filled (`required`) writes the theme's "Required" at its label's end.

> Kullanıcının yazdığı metin: bir ad, bir e-posta adresi, birkaç satırlık bir not. Etiketi kutunun üstünde durur ve yerinden oynamaz: yer tutucuyu örtmez, yazarken de okunur. Kutunun altında yardım metni ya da hatanın mesajı, iki ucunda ikonlar, sonunda alanı boşaltan bir düğme ve altında bir karakter sayacı olabilir.
Text the user types: a name, an email address, a note of a few lines. Its label sits above the box and stays there: it does not cover the placeholder, and can be read while typing too. The box may have supporting text or an error's message under it, icons at its two ends, a button at its end that empties the field, and a character count below.

> Alan bir `TextFieldState` üstüne kuruludur: metni, seçimi ve klavyenin o an yazmakta olduğunu birlikte tutar. Bu yüzden klavyeye eskimiş bir metin verilmez: bazı klavyelerde harf kaybettiren ve imleci sıçratan budur. Metnini `String` olarak tutan kod için `value` ve `onValueChange` alan, bir formun alanı için `field` alan birer `PantrixTextField` daha vardır.
The field is built on a `TextFieldState`: it holds the text, the selection and what the keyboard is still composing together. So the keyboard is never handed a text that has moved on: that is what loses characters and makes the caret jump with some keyboards. For code that keeps its text as a `String` there is another `PantrixTextField` that takes a `value` and an `onValueChange`, and for a form's field one that takes a `field`.

> **Üç biçim.** `state` alan biçimde metin durumdan okunur: kullanılacağı yerde `state.text`, yazıldıkça izlemek için `snapshotFlow { state.text.toString() }`. `value` ve `onValueChange` alan biçim metni çağıranda tutar ve süzmeyi `onValueChange` yapar. `field` alan biçim değerini, hatasını ve adını formdaki alanından alır.
**Three overloads.** In the one that takes a `state`, the text is read from the state: `state.text` where it is used, and `snapshotFlow { state.text.toString() }` to follow it as it is typed. The one that takes a `value` and an `onValueChange` keeps the text with the caller, and `onValueChange` does the filtering. The one that takes a `field` gets its value, its error and its name from its field in the form.

> **Etiket ve yer tutucu.** `label` kutunun üstünde yazar ve alanın TalkBack'teki adıdır; etikete basmak da imleci kutuya koyar. `placeholder` alan boşken görünür. Etiketi olmayan alanın adını `contentDescription` söyler.
**Label and placeholder.** `label` is written above the box and is the field's name in TalkBack; a press on the label puts the caret in the box too. `placeholder` shows while the field is empty. A field with no label gets its name from `contentDescription`.

> **İsteğe bağlı alan.** `optional` etiketin sonuna temanın dilinde "İsteğe bağlı" yazar; TalkBack onu etiketten sonra okur. Etiketin yazısını stilin `labelRole`'ü ve `labelWeight`'i, etiketle kutu arasını `labelGap` verir.
**Optional field.** `optional` writes "Optional" in the theme's language at the label's end; TalkBack reads it after the label. The style's `labelRole` and `labelWeight` give the label's type, and `labelGap` the room between the label and the box.

> **Yardım metni ve hata.** `supportingText` kutunun altında yazar. `error` kenarlığı, etiketi, yardım metnini ve imleci `danger` rolüne çevirir; yardım metni o zaman neyin düzeltileceğini söyleyen mesajdır ve TalkBack'e hata olarak bildirilir.
**Supporting text and error.** `supportingText` is written under the box. `error` turns the border, the label, the supporting text and the caret to the `danger` role; the supporting text is then the message that says what to put right, and TalkBack announces it as the error.

> **İkonlar ve temizleme düğmesi.** `leadingIcon` metnin önünde, `trailingIcon` arkasında durur. `showClearButton` alan boş değilken onu boşaltan bir düğme gösterir: düğme imleci alanda bırakır ve Tab durağı değildir.
**Icons and the clear button.** `leadingIcon` stands before the text and `trailingIcon` after it. While the field is not empty, `showClearButton` shows a button that empties it: the button leaves the caret in the field and is no stop for Tab.

> **Önek ve sonek.** `prefix` metnin önünde, `suffix` arkasında kutunun içinde duran sözlerdir: bir adresin baştaki parçası, bir sayının birimi. Yer tutucunun renginde yazılırlar ve metnin parçası değildirler; TalkBack onları metinle birlikte okur. Yalnızca tek satırlık alan gösterir.
**Prefix and suffix.** `prefix` and `suffix` are words that stand in the box before the text and after it: the start of an address, a number's unit. They are written in the placeholder's colour and are not part of the text; TalkBack reads them with it. Only a field of one line shows them.

> **Uzunluk sınırı.** `maxLength` sınırı aşacak değişikliği bütünüyle geri çevirir ve kutunun altına sayacı yazar ("12/120"); `showCharacterCount = false` sayacı gizler.
**Length limit.** With `maxLength` an edit that would pass the limit is turned down whole, and the count is written under the box ("12/120"); `showCharacterCount = false` hides the count.

> **Birkaç satır.** `lineLimits = TextFieldLineLimits.MultiLine(...)` ile kutu metniyle birlikte uzar ve Enter yeni satır açar. Alana yükseklik verilirse kutu onu doldurur ve sığmayan metin kutunun içinde kayar.
**Several lines.** With `lineLimits = TextFieldLineLimits.MultiLine(...)` the box grows with its text and Enter starts a new line. Where the field is given a height, the box fills it and text that does not fit scrolls inside the box.

> **Klavye ve dönüşümler.** `keyboardOptions` klavyenin türünü ve eylem tuşunu seçer, `onKeyboardAction` o tuşa basılınca çağrılır. Sayı yazılan ve eylemi olan alan klavyesini `numberKeyboardOptions` ile ister: türü ve eylem tuşunu birlikte verir. `inputTransformation` yazılanı alana girmeden değiştirir ya da geri çevirir; `outputTransformation` metni değiştirmeden nasıl gösterileceğini söyler. `contentType` Android'e alanın ne tuttuğunu söyler: otomatik doldurma alanı doldurabilsin diye.
**Keyboard and transformations.** `keyboardOptions` picks the keyboard's type and its action key, and `onKeyboardAction` is called when that key is pressed. A field a number is typed in that has an action asks for its keyboard with `numberKeyboardOptions`: it gives the type and the action key together. `inputTransformation` changes what is typed, or turns it down, before it enters the field; `outputTransformation` says how the text is shown, without changing it. `contentType` tells Android what the field holds, so that autofill can fill it in.

> **Odak, devre dışı ve salt okunur.** Odağı kutunun kenarlığı gösterir: `primary` renginde ve daha kalın, ayrıca bir halka çizilmez. Bir dialog'un ya da sheet'in altında kalan alan odağını korur, ama dinlenirken ve imleçsiz çizilir. `enabled = false` alan odak almaz; `readOnly` alan odaklanır, metni seçilir ve kopyalanır.
**Focus, disabled and read-only.** The box's border is what shows the focus: in the `primary` colour and thicker, and no ring is drawn as well. A field under a dialog or a sheet keeps its focus, but is drawn at rest and without its caret. A field with `enabled = false` takes no focus; a `readOnly` one can be focused, and its text selected and copied.

> **Stil ve renkler.** `style` (`TextFieldStyle`) kutunun şeklini, ölçülerini ve kenarlığını, `colors` (`TextFieldColors`) renklerini değiştirir: yalnızca verilen alanlar. Devre dışı alan ne verilirse verilsin temanın devre dışı renklerindedir.
**Style and colours.** `style` (`TextFieldStyle`) changes the box's shape, its dimensions and its border, and `colors` (`TextFieldColors`) its colours: only the fields that are given. A disabled field is in the theme's disabled colours whatever is given.

> **Yazının boyu.** Yazılan yazı ve yer tutucu stilin `textRole`'üyle yazılır: `body` (16sp), Material 3'ün bir alanı yazdığı gibi. Select'in kutusu ve sayfaya atlama alanı da onunla yazar.
**Text size.** What is typed and the placeholder are set in the style's `textRole`: `body` (16sp), as Material 3 sets a field. A select's box and the page jump field are set in it as well.

> **Yazı yönü.** Her paragraf yönünü kendi ilk harfinden alır: Arapça bir formda yazılan e-posta adresi `ada@` diye okunur, `@ada` diye değil. Metin düzenin yanına hizalanır ve etiketinin tarafında kalır.
**Reading direction.** Each paragraph takes its direction from its own first letter: an email address typed into an Arabic form reads `ada@`, not `@ada`. The text is aligned with the layout, and stays on its label's side.
