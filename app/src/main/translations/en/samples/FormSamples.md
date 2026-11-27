# samples/FormSamples.kt

> Bir kayıt formu
A sign-up form

> Bir kayıt formu, `Rules`'ın her kuralıyla: ad boş geçilmez (`notBlank`), e-posta bir desene uyar (`matches`), parola en az sekiz, en çok altmış dört karakterdir (`minLength`, `maxLength`), ikinci parola birinciye bakar (`satisfies`), doğum günü ve ülke seçilmeden geçilmez (`required`), koşullar kabul edilir (`mustBeTrue`).
A sign-up form with every rule of `Rules`: the name is not left blank (`notBlank`), the e-mail fits a pattern (`matches`), the password is at least eight and at most sixty-four characters (`minLength`, `maxLength`), the second password looks at the first (`satisfies`), the birthday and the country are not passed over (`required`), and the terms are accepted (`mustBeTrue`).

> Hiçbir şey yazmadan "Hesap aç"a bas: bütün hatalar birlikte görünür ve odak ilk hatalı alana gider. Bir alanı doldur: hatası yazarken kalkar. Form geçerliyse düğme gönderilirken yükleniyor görünür; son alanda Enter da aynı işi yapar.
Press "Open account" without typing anything: all the errors show at once and the focus goes to the first field in error. Fill a field in: its error goes as you type. Once the form is valid the button looks loading while it is submitted; Enter in the last field does the same.

> "Adınızı yazın"
"Type your name"

> "E-posta adresinizi yazın"
"Type your e-mail address"

> "Bu bir e-posta adresi değil"
"This is not an e-mail address"

> "Parola en az 8 karakter olmalı"
"The password must be at least 8 characters"

> "Parola en çok 64 karakter olabilir"
"The password can be at most 64 characters"

> "Parolayı yeniden yazın"
"Type the password again"

> "Parolalar aynı değil"
"The passwords are not the same"

> "Doğum gününüzü yazın"
"Type your birthday"

> "Bir ülke seçin"
"Choose a country"

> "Koşulları kabul edin"
"Accept the terms"

> "Ad"
"Name"

> "E-posta"
"E-mail"

> "Parola"
"Password"

> "En az 8 karakter"
"At least 8 characters"

> "Parola, yeniden"
"Password, again"

> "Doğum günü"
"Birthday"

> "Ülke"
"Country"

> "Seçin"
"Choose"

> "Kullanım koşullarını kabul ediyorum"
"I accept the terms of use"

> "Hesap aç"
"Open account"

> "Hesap açıldı: ${email.value}"
"Account opened: ${email.value}"

> "Kullanıcı adı en az 3 karakter olmalı"
"The user name must be at least 3 characters"

> "Yalnız küçük harf, rakam ve alt çizgi"
"Only small letters, digits and underscores"

> "Kullanıcı adı"
"User name"

> "Örneğin ayse_42"
"For example ayse_42"

> "Denetle"
"Check"

> "“${handle.value}” boşta"
"“${handle.value}” is free"

> "Bir şey yazın"
"Write something"

> "Yorum en çok 280 karakter olabilir"
"A comment can be at most 280 characters"

> "Gönderildi: ${comment.value}"
"Sent: ${comment.value}"

> "Bir yorum yaz"
"Write a comment"

> "Yorum"
"Comment"

> "Gönderiliyor"
"Sending"

> "Gönder"
"Send"

> "Sokağı yazın"
"Type the street"

> "Şehri yazın"
"Type the city"

> "Posta kodu beş rakamdır"
"A postcode is five digits"

> "Sokak"
"Street"

> "Şehir"
"City"

> "Posta kodu"
"Postcode"

> "Adres tam"
"The address is complete"

> "Eksik: ${missing.joinToString()}"
"Missing: ${missing.joinToString()}"

> "Dokunulan alan: ${form.fields.count { it.touched }} / ${form.fields.size}, "
"Fields touched: ${form.fields.count { it.touched }} / ${form.fields.size}, "

> "hata gösteren: ${form.fields.count { it.error != null }}"
"showing an error: ${form.fields.count { it.error != null }}"

> "Kayıtlı adresi getir"
"Bring the saved address"

> "Atatürk Bulvarı 12"
"Atatürk Bulvarı 12"

> "Ankara"
"Ankara"

> "Baştan başla"
"Start over"

> "Bir teslimat zamanı seçin"
"Choose a delivery time"

> "Not en çok 80 karakter olabilir"
"A note can be at most 80 characters"

> "Teslimat zamanı"
"Delivery time"

> "Kuryeye not"
"Note to the courier"

> "Siparişi ver"
"Place the order"

> "Sipariş verildi: ${chosen.label}"
"Order placed: ${chosen.label}"

> "[^@\\s]+@[^@\\s]+\\.[^@\\s]+"
"[^@\\s]+@[^@\\s]+\\.[^@\\s]+"

> "[a-z0-9_]+"
"[a-z0-9_]+"

> "admin"
"admin"

> "pantrix"
"pantrix"

> "destek"
"support"

> "“$value” alınmış"
"“$value” is taken"

> "sokak"
"street"

> "şehir"
"city"

> "posta kodu"
"postcode"

> "TR"
"TR"

> "Türkiye"
"Türkiye"

> "DE"
"DE"

> "Almanya"
"Germany"

> "NL"
"NL"

> "Hollanda"
"the Netherlands"

> "GB"
"GB"

> "Birleşik Krallık"
"United Kingdom"

> "Sabah"
"Morning"

> "Öğleden sonra"
"Afternoon"

> "Akşam"
"Evening"

> Kendi kuralın
Your own rule

> Uygulamanın kendi kuralı: `Rule`, değerin hatasını ya da null'u veren tek bir işlevdir. Burada kullanıcı adının üç kuralı var: en az üç karakter (`Rules.minLength`), yalnız küçük harf, rakam ve alt çizgi (`Rules.matches`), ve uygulamanın kendisi: ad alınmış olmamalı. Kurallar sırayla denenir; ilk geçmeyen hatayı verir.
The app's own rule: a `Rule` is a single function that gives a value's error, or null. Here the user name has three rules: at least three characters (`Rules.minLength`), only small letters, digits and underscores (`Rules.matches`), and the app's own: the name must not be taken. The rules are tried in turn; the first that fails gives the error.

> "Denetle" formu elle denetler: `validateAll()` bütün alanları dokunulmuş sayıp denetler, geçmeyen varsa `focusFirstError()` odağı ilk hatalı alana verir. "admin", "pantrix" ya da "destek" yaz ve dene.
"Check" checks the form by hand: `validateAll()` counts every field touched and checks it, and where one fails `focusFirstError()` gives the focus to the first field in error. Type "admin", "pantrix" or "support" and try.

> Enter ve kendi gönderme düğmen
Enter and your own send button

> Bir yorum satırı: gönderen, `form` alan bir `PantrixButton` değil, satırın sonundaki ikon düğmesidir. `RegisterSubmit` Enter'ı onun işine bağlar; `form` verilen metin alanında Enter formu o işle gönderir.
A comment row: what sends it is not a `PantrixButton` given a `form` but the icon button at the row's end. `RegisterSubmit` points Enter at its work; in a text field given a `form`, Enter submits the form with that work.

> `isSubmitting` gönderme sürerken doğrudur: ikon düğmesinin yerinde bir spinner durur. İş bitince `reset()` alanı başa döndürür: yeni bir yorum hatasız ve boş başlar. Boş bir yorumu göndermeyi dene: hata görünür, odak alanda kalır.
`isSubmitting` is true while the submission runs: a spinner stands in the icon button's place. When the work is done `reset()` takes the field back to its start: a new comment begins empty and with no error. Try to send an empty comment: the error shows, and the focus stays in the field.

> Formun durumu ve başa dönmek
The form's state, and starting over

> Formun durumunu okumak: `isValid` hiçbir hata göstermeden formun geçip geçmediğini, `fields` alanlarını söyler; her alanın `isValid()`'i, `touched`'ı ve `error`'u vardır. Alttaki satırlar yazdıkça değişir.
Reading the form's state: `isValid` says whether the form passes without showing any error, `fields` gives its fields; each field has its `isValid()`, its `touched` and its `error`. The lines underneath change as you type.

> "Kayıtlı adresi getir" alanlara `reset(değer)` ile yeni bir başlangıç değeri verir: sunucudan gelen bir kayıt gibi, dokunulmamış ve hatasız. "Baştan başla" `form.reset()` ile her alanı ilk değerine döndürür.
"Bring the saved address" gives the fields a new starting value with `reset(value)`: as a record that comes from a server, untouched and with no error. "Start over" takes every field back to its first value with `form.reset()`.

> Elle bağlanan bir bileşen
A component bound by hand

> Bir `field` almayan bileşen de forma katılır: alanın `value`'sunu gösterir, değişince `onValueChange`'i, odaktan çıkınca `onFocusLost`'u çağırır, `error`'u kendisi yazar. `focusRequester` ona bağlanınca `focusFirstError()` odağı oraya da verebilir. Burada teslimat zamanı bir `PantrixSegmentButton`'dur ve seçilmeden sipariş verilmez.
A component that takes no `field` joins a form too: it shows the field's `value`, calls `onValueChange` when it changes and `onFocusLost` when the focus leaves it, and writes the `error` itself. With the `focusRequester` bound to it, `focusFirstError()` can give the focus to it too. Here the delivery time is a `PantrixSegmentButton`, and no order is placed until one is chosen.

> Bir zaman seçmeden "Siparişi ver"e bas: segmentin altında hata görünür ve odak segmente gider.
Press "Place the order" without choosing a time: the error shows under the segments and the focus goes to them.

> Bir formun alanları, kuralları ve gönderilişi. Bileşenlerin kendisi değil, onları bir arada tutan durumdur: hangi alanın hatalı olduğunu, gönderilirken neyin beklediğini ve Enter'ın ne yaptığını bileşenler tek tek değil, form bilir.
A form's fields, its rules and its submission. Not the components themselves but the state that holds them together: which field is in error, what waits while it is submitted and what Enter does are known not by each component but by the form.

> **Alanlar.** `rememberFormState()` bir formun durumunu kurar, `form.field(id, initial, kurallar…)` bir alanını. Alanın `id`'si formdaki adı ve ona bağlanan bileşenin otomasyon etiketidir: formdaki bileşen `tagKey` istemez.
**Fields.** `rememberFormState()` sets up a form's state, `form.field(id, initial, rules…)` one of its fields. A field's `id` is its name in the form and the automation tag of the component bound to it: a component in a form needs no `tagKey`.

> **Bağlanan bileşenler.** Metin alanları, onay kutusu, radyo grubu, anahtar, Select, MultiSelect, tarih ve saat alanları bir `field` alır: değeri gösterir, değişince `onValueChange`'i, odaktan çıkınca `onFocusLost`'u çağırır ve hatayı kutunun altına yazar. Bunlardan biri olmayan bir bileşen alana elle bağlanır.
**Bound components.** The text fields, the checkbox, the radio group, the switch, Select, MultiSelect, and the date and time fields take a `field`: they show its value, call `onValueChange` when it changes and `onFocusLost` when the focus leaves, and write the error under their box. A component that is none of them is bound to a field by hand.

> **Kurallar.** Bir `Rule` değerin hatasını ya da null'u verir. `Rules` en sık olanları taşır: `notBlank`, `required`, `mustBeTrue`, `minLength`, `maxLength`, `matches` ve başka bir şeye bakan kural için `satisfies`. Alanın kuralları sırayla denenir; ilk geçmeyen, hatayı verir.
**Rules.** A `Rule` gives a value's error, or null. `Rules` carries the most common ones: `notBlank`, `required`, `mustBeTrue`, `minLength`, `maxLength`, `matches`, and `satisfies` for a rule that looks at something else. A field's rules are tried in turn; the first that fails gives the error.

> **Hata ne zaman görünür.** Dokunulmamış alan hata göstermez: hata alan odaktan çıkınca ya da form gönderilince görünür. Dokunulmuş alan her değişiklikte yeniden denetlenir, düzeltilen hata hemen kalkar.
**When an error shows.** A field that is not touched shows no error: the error shows when the focus leaves the field, or when the form is submitted. A touched field is checked again at every change, and an error that is put right goes at once.

> **Gönderme.** `form.submit { … }` önce bütün alanları denetler; geçmeyen varsa ilk hatalı alana odak gider ve blok çalışmaz. Blok sürerken `isSubmitting` doğrudur: `form` verilen düğme o sürede yükleniyor görünür ve ikinci basışı almaz.
**Submitting.** `form.submit { … }` checks every field first; where one fails, the focus goes to the first field in error and the block does not run. While the block runs `isSubmitting` is true: a button given the `form` looks loading for that time and takes no second press.

> **Enter.** `form` verilen bir metin alanında klavyenin eylem tuşu formu gönderir: `form` verilen düğmenin işiyle, ya da `RegisterSubmit` ile verilen işle. Birden çok düğme varsa son kaydolan kazanır.
**Enter.** In a text field given a `form`, the keyboard's action key submits the form: with the work of the button given the `form`, or the work given with `RegisterSubmit`. Where there are several buttons the last to register wins.

> **Elle.** `validateAll()` bütün alanları denetler ve dokunulmuş sayar, `focusFirstError()` ilk hatalı alana odak verir, `isValid` hiçbir hata göstermeden formun geçip geçmediğini söyler, `reset()` formu başa döndürür. `field.reset(değer)` bir alana yeni bir başlangıç değeri verir: sunucudan gelen kayıtlı bir adres gibi.
**By hand.** `validateAll()` checks every field and counts it touched, `focusFirstError()` gives the focus to the first field in error, `isValid` says whether the form passes without showing any error, and `reset()` takes the form back to its start. `field.reset(value)` gives a field a new starting value: a saved address that comes from a server.
