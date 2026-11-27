# samples/TextAreaSamples.kt

> Büyüyen bir yorum
A comment that grows

> Bir yorum alanı: boşken üç satırdır, yazıldıkça satır satır uzar ve sekiz satıra varınca metin kutunun içinde kayar. Kutunun sonundaki ince çubuk metnin ne kadar kaydığını gösterir. Cümle büyük harfle başlar: klavye öyle açılır.
A comment field: three lines while it is empty, it grows a line at a time as it is typed in, and at eight lines the text scrolls inside the box. The thin bar at the box's end shows how far the text is scrolled. A sentence starts with a capital: the keyboard opens that way.

> `maxLength = 500` sayacı kutunun altına yazar. Alttaki satır `comment.text`'i yazıldıkça okur.
`maxLength = 500` writes the count under the box. The line below reads `comment.text` as it is typed.

> "Yorum"
"Comment"

> "Ürün hakkında ne düşündünüz?"
"What did you think of the product?"

> "Yorumunuz herkese açık olur"
"Your comment is public"

> "Satır sayısı: ${comment.text.lines().size}"
"Lines: ${comment.text.lines().size}"

> "Teslimat talimatı"
"Delivery instructions"

> "Ek not"
"Extra note"

> "En çok 320dp'ye kadar uzar"
"It grows to 320dp at the most"

> "Gönderi"
"Post"

> "En çok 140 karakter"
"140 characters at the most"

> "İade nedeni"
"Reason for the return"

> "Kısaca yazın"
"In a few words"

> "Mesaj gönderildi"
"Message sent"

> "Mesaj"
"Message"

> "Ctrl+Enter ile gönderin"
"Send with Ctrl+Enter"

> "Gönder"
"Send"

> "Kendinizi birkaç cümleyle anlatın"
"Tell us about yourself in a few sentences"

> "Hakkımda"
"About me"

> "Profilinizde görünür"
"Shown on your profile"

> "Kaydet"
"Save"

> "Profil kaydedildi"
"Profile saved"

> "Siparişiniz kargoya verildi; not eklenemez."
"Your order has shipped; no note can be added."

> "Kargo notu"
"Shipping note"

> "İade koşulları"
"Return policy"

> "Not"
"Note"

> "Açıklama"
"Description"

> "ملاحظة"
"ملاحظة"

> "Geri bildirim"
"Feedback"

> "Klavyeyi kapatmak için buraya dokunun"
"Tap here to put the keyboard away"

> "Apartmanın arka kapısını kullanın; ön kapının zili çalışmıyor. Asansör cuma günleri bakımda olur, merdivenden "
"Use the back door of the building; the bell on the front door does not work. The lift is serviced on Fridays, "

> "üçüncü kata çıkın. Evde yoksam paketi kapıcıya bırakabilirsiniz, adı Hasan Bey. Teşekkürler!"
"take the stairs to the third floor. If I am out, leave the parcel with the porter, Mr Hasan. Thank you!"

> "Yeni sürüm yayında! Karanlık tema, daha hızlı arama ve çevrimdışı mod geldi. Görüşlerinizi bekliyoruz; "
"The new version is out! A dark theme, faster search and an offline mode are here. Tell us what you think; "

> "yorumlarınız yol gösterir."
"your comments guide us."

> "Ürünü teslim aldığınız günden itibaren 14 gün içinde iade edebilirsiniz. Ürün kullanılmamış, etiketleri "
"You can return the product within 14 days of the day you received it. It must be unused, with its labels "

> "sökülmemiş ve orijinal ambalajında olmalıdır. İade kargo ücreti tarafımızca karşılanır. Ücretiniz, ürün "
"still on and in its original packaging. We pay for the return shipping. Your money goes back to the card you "

> "depomuza ulaştıktan sonra 3 iş günü içinde ödeme yaptığınız karta geri yatırılır."
"paid with within 3 working days of the product reaching our warehouse."

> "يرجى ترك الطرد عند البواب إذا لم أكن في المنزل. شكراً لكم!"
"يرجى ترك الطرد عند البواب إذا لم أكن في المنزل. شكراً لكم!"

> // Varsayılan: metin sınırı geçebilir.
// The default: the text may pass the limit.

> Yüksekliği verilen alan
A field given a height

> Alana verilen yükseklik alanın bütününündür: `Modifier.height(200.dp)`. Kutu, etiketin ve sayacın bıraktığı yüksekliği doldurur; satırlar yerine o yükseklik geçer ve sığmayan metin kutunun içinde kayar.
A height given to the field is the whole field's: `Modifier.height(200.dp)`. The box fills what the label and the count leave of it; that height takes the place of the lines, and a text that does not fit scrolls inside the box.

> İkinci alana `heightIn(max = 320.dp)` verildi: kutu metniyle büyür ama 320dp'yi geçmez; geçecek metin kutunun içinde kayar.
The second field was given `heightIn(max = 320.dp)`: the box grows with its text but never past 320dp; text that would pass it scrolls inside the box.

> Yumuşak sınır ve sayaç
A soft limit and the count

> Sınır yumuşaktır: metin 140 karakteri geçebilir. Geçince sayaç ne kadar geçtiğini sözle yazar ("6 karakter fazla"), sayaç ve kenarlık hata rengine döner ve alan TalkBack'e "Çok uzun" hatasıyla söylenir. Uzun bir metni yapıştır: bütünüyle alınır, istediğin yerden kısaltabilirsin.
The limit is soft: the text may pass 140 characters. Past it the count says how far past in words ("6 over the limit"), the count and the border turn to the error's colour, and TalkBack is told the field's error, "Too long". Paste a long text: it is taken whole, and you can cut it where you choose.

> TalkBack açıkken yaz ve dur: sayaç, yazma durduktan sonra bir kez söylenir.
Type and stop with TalkBack on: the count is told once, after typing stops.

> Aşılamayan sınır, metni String olan alan
A limit that blocks, on a field whose text is a String

> `overLimit = TextLimit.Block` sınırı aşacak değişikliği bütünüyle geri çevirir: yazı sınırda durur, sığmayan bir yapıştırma hiç alınmaz.
`overLimit = TextLimit.Block` turns down an edit past the limit whole: typing stops at the limit, and a paste that does not fit is not put in at all.

> Bu alan metnini `String` olarak tutar: `value` ve `onValueChange`. Sınırı aşan değişiklik `onValueChange`'e hiç sorulmaz. Altındaki metin alanı ne kadar kaydığını söylemediği için bu biçimin kutusunda çubuk yoktur.
This field holds its text as a `String`: `value` and `onValueChange`. An edit past the limit is never asked of `onValueChange`. The text field underneath does not tell how far it is scrolled, so this overload's box has no bar.

> Ctrl+Enter ile göndermek
Sending with Ctrl+Enter

> `onSubmit` takılı bir klavyede Ctrl+Enter ile çağrılır; Enter tek başına yeni satır açar. Ekran klavyesinde bu tuşlar olmadığı için yanında bir "Gönder" düğmesi de var. Bir mesaj yaz ve Ctrl+Enter'a bas ya da düğmeye dokun: uygulamanın snackbar'ı mesajın gönderildiğini söyler ve alan boşalır.
`onSubmit` is called by Ctrl+Enter on a keyboard plugged in; Enter alone starts a new line. The on-screen keyboard has no such keys, so a "Send" button stands beside it as well. Type a message and press Ctrl+Enter, or touch the button: the app's snackbar says the message was sent, and the field is emptied.

> Gönderme olay olarak bildirilir (`submit`); yazılan metin hiç bildirilmez.
The send is reported as an event (`submit`); what was typed never is.

> Forma bağlı alan
Bound to a form's field

> `field` alan `PantrixTextArea` değerini, hatasını ve adını formdaki alanından alır: `tagKey` verilmez, alanın `id`'si otomasyon anahtarıdır (`TextArea_<id>`). `form` verilince Ctrl+Enter formu "Kaydet" düğmesi üzerinden gönderir.
The `PantrixTextArea` that takes a `field` takes its value, its error and its name from the form's field: no `tagKey` is given, the field's `id` is the automation key (`TextArea_<id>`). With `form` given, Ctrl+Enter submits the form through the "Save" button.

> Sınır yumuşaktır, ama form sınırı aşan metinle gönderilmez: alan "Çok uzun" hatasına düşer, sayaç ne kadar fazla olduğunu söyler ve odak alana gider. Alanı boş bırakıp ya da 160 karakteri geçip "Kaydet"e bas.
The limit is soft, but the form is not submitted with a text past it: the field is in error with "Too long", the count says how far past, and the focus goes to the field. Leave the field empty, or go past 160 characters, and press "Save".

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` alanı temanın devre dışı renkleriyle çizer: alan odak almaz, yazılamaz ve TalkBack'e devre dışı olduğu söylenir.
`enabled = false` draws the field in the theme's disabled colours: it takes no focus, cannot be typed into, and TalkBack is told it is disabled.

> `readOnly = true` yalnızca değiştirmeyi kapatır: alan odaklanır, metni seçilir, kopyalanır ve kaydırılır.
`readOnly = true` only stops changes: the field is focused, and its text selected, copied and scrolled.

> Kendi renkleri ve stili
Its own colours and style

> `colors` ve `style` metin alanınınkilerdir: `TextFieldColors` ve `TextFieldStyle`. Verilen renkler kullanılır, verilmeyenler temadaki rolünde kalır. İlk alanın kenarlığı, imleci ve kaydırma çubuğu uygulamanın kendi morudur; temizleme düğmesi ikon rengini alır.
`colors` and `style` are the text field's: `TextFieldColors` and `TextFieldStyle`. The colours that are given are used, and the rest stay the theme's roles. The first field's border, caret and scroll bar are the app's own purple; the clear button takes the icon's colour.

> İkinci alanın stili kutuyu `ShapeRole.Large` ile daha yuvarlak çizer ve iç boşluğunu büyütür.
The second field's style draws the box rounder with `ShapeRole.Large` and gives it more padding.

> Sağdan sola
Right to left

> Sağdan sola bir düzende ikon ve temizleme düğmesi yer değiştirir ve kaydırma çubuğu kutunun solunda durur: satırın sonu oradadır. Her paragraf yönünü kendi ilk harfinden alır.
In a right-to-left layout the icon and the clear button swap places, and the scroll bar stands at the box's left: that is where a line ends. Each paragraph takes its direction from its own first letter.

> Dışarı dokununca klavye kapanır
A tap outside puts the keyboard away

> Birkaç satırlık alanın ekran klavyesinde eylem tuşu yeni satırdır, klavyeyi kapatmaz; geri hareketi kapatır ama odak alanda kalır. `Modifier.clearFocusOnTap()` bu sütunun boş bir yerine dokunulunca odağı bırakır ve klavye kapanır. Alana ya da bir düğmeye dokunmak onlarındır: imleç yer değiştirir, düğme işini yapar. Kaydırmak dokunuş sayılmaz.
The on-screen keyboard's action key in a field of several lines is the new line, and does not put the keyboard away; the back gesture puts it away, but the focus stays in the field. `Modifier.clearFocusOnTap()` clears the focus when an empty part of this column is touched, and the keyboard goes. A touch on the field or on a button is theirs: the caret moves, the button does its work. A scroll is no touch.

> Uygulamanın kökü de aynısını yapar: bu katalogda sayfanın herhangi bir boş yerine dokunmak klavyeyi kapatır.
The app's root does the same: in this catalogue a tap on any empty part of the page puts the keyboard away.

> Birkaç satırlık metin: bir yorum, bir mesaj, bir not. Kutu boşken en az satırı kadardır, yazıldıkça satır satır uzar, en çok satırına varınca metin kutunun içinde kayar ve kutunun sonundaki ince çubuk ne kadar kaydığını gösterir. Etiketi, kutusu ve yardım metni `PantrixTextField`'ınkidir; onun stilini ve renklerini alır.
Text of several lines: a comment, a message, a note. While it is empty the box is its least lines tall; it grows a line at a time as it is typed in, at its most lines the text scrolls inside the box, and the thin bar at the box's end shows how far. Its label, box and supporting text are `PantrixTextField`'s, and it takes that field's style and colours.

> **Üç biçim.** `state` alan biçim metni bir `TextFieldState`'te tutar. `value` ve `onValueChange` alan biçim metni çağıranda tutar; altındaki metin alanı ne kadar kaydığını söylemediği için onun kutusunda çubuk yoktur. `field` alan biçim değerini, hatasını ve adını formdaki alanından alır.
**Three overloads.** The one that takes a `state` keeps the text in a `TextFieldState`. The one that takes a `value` and an `onValueChange` keeps the text in its caller; the text field underneath does not tell how far it is scrolled, so its box has no bar. The one that takes a `field` takes its value, its error and its name from the form's field.

> **Satırlar.** `minLines` (varsayılan 3) kutunun en az, `maxLines` (varsayılan 8) en çok kaç satır olduğunu söyler. Alana `Modifier.height` verilirse satırların yerine o yükseklik geçer ve metin kutunun içinde kayar.
**Lines.** `minLines` (3 by default) says how many lines the box is at the least, and `maxLines` (8 by default) at the most. A `Modifier.height` given to the field takes the place of the lines, and the text scrolls inside the box.

> **Enter yeni satırdır.** Ekran klavyesinin eylem tuşu her zaman yeni satırdır: başka bir eylem onun yerini alırdı. Göndermek `onSubmit`'tir: takılı bir klavyede Ctrl+Enter. Ekran klavyesinde bu tuşlar yoktur; ekran bir gönder düğmesi de verir. Tab odağı sonraki alana taşır, sekme yazmaz.
**Enter is a new line.** The on-screen keyboard's action key is always the new line: another action would take its place. Sending is `onSubmit`'s: Ctrl+Enter on a keyboard plugged in. The on-screen keyboard has no such keys; the screen gives a send button as well. Tab moves the focus on and types no tab.

> **Yumuşak sınır.** `maxLength` aşılabilir (`TextLimit.Allow`): sayaç sınırı geçince ne kadar geçtiğini sözle yazar ("12 karakter fazla"), sayaç ve kenarlık hata rengine döner. Sığmayan bir yapıştırma bütünüyle alınır, kullanıcı dilediği yerden kısaltır. Forma bağlı alanda sınırı aşan metinle form gönderilmez. `TextLimit.Block` metin alanındaki gibi sınırı aşan değişikliği bütünüyle geri çevirir.
**A soft limit.** `maxLength` can be passed (`TextLimit.Allow`): past it the count says how far past in words ("12 over the limit"), and the count and the border turn to the error's colour. A paste that does not fit is taken whole, and the user cuts it where they choose. A form is not submitted with a bound field's text past the limit. `TextLimit.Block` turns an edit past the limit down whole, as a text field's limit does.

> **Sayaç ve ekran okuyucu.** Sayaç sınıra kadar "120/500" yazar. TalkBack'e yazma durunca, sınırda ve sınırın ötesinde söylenir: her tuşta söylenseydi klavyenin kendi harf okumasının üstüne konuşurdu.
**The count and a screen reader.** Up to the limit the count writes "120/500". TalkBack is told it once typing stops, at the limit and past it: told at every key, it would talk over the keyboard's own echo of each letter.

> **İkonlar ve temizleme düğmesi.** `leadingIcon`, `trailingIcon` ve `showClearButton` ilk satırın hizasında durur, kutunun ortasında değil.
**Icons and the clear button.** `leadingIcon`, `trailingIcon` and `showClearButton` stand at the first line, not in the middle of the box.

> **Klavyeyi kapatmak.** Ekran klavyesinin eylem tuşu yeni satır olduğundan klavyeyi o kapatmaz. Ekranın kökündeki `Modifier.clearFocusOnTap()` alanın dışına dokununca odağı bırakır ve klavye kapanır; bu katalog da böyle yapar.
**Putting the keyboard away.** The on-screen keyboard's action key is the new line, so it does not put the keyboard away. `Modifier.clearFocusOnTap()` on the screen's root clears the focus on a touch outside the field, and the keyboard goes; this catalogue does so too.

> **Stil, renkler ve yön.** `style` (`TextFieldStyle`) ve `colors` (`TextFieldColors`) metin alanınınkilerdir; çubuk `scrollBar` rengini alır. Sağdan sola bir düzende çubuk kutunun solundadır.
**Style, colours and direction.** `style` (`TextFieldStyle`) and `colors` (`TextFieldColors`) are the text field's; the bar takes the `scrollBar` colour. In a right-to-left layout the bar is at the box's left.
