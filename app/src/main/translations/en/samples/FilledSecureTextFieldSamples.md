# samples/FilledSecureTextFieldSamples.kt

> En yalın hâli
At its plainest

> En az yazılan: bir `TextFieldState` ve bir etiket. Etiket kutunun içindedir: alan boşken yazının yerinde durur, alana basınca yazının üstündeki satırına çıkar. Yazılan nokta nokta çizilir; kesilemez ve kopyalanamaz.
The least there is to write: a `TextFieldState` and a label. The label is inside the box: it rests in the text's place while the field is empty, and moves up to its own line above the text when the field is pressed. What is typed is drawn as dots, and cannot be cut or copied.

> Bir şey yazıp kutunun sonundaki göz düğmesine bas: metin görünür, bir daha basınca yeniden gizlenir. Basmak imleci alandan çıkarmaz; bir klavyede Tab alandan sonra düğmeye uğrar. Metnin gösterildiği kaydedilmez.
Type something and press the eye button at the end of the box: the text shows, and another press hides it again. The press does not take the caret out of the field; on a keyboard, Tab stops at the button after the field. That the text was shown is not saved.

> "Kasa şifresi"
"Vault password"

> "gizli sifre"
"secret password"

> "Uygulama kilidi"
"App lock"

> "Şifrede boşluk olamaz"
"A password cannot contain a space"

> "Boşluk içermeyen bir şifre"
"A password without spaces"

> "Yönetici şifresi"
"Admin password"

> "Mevcut şifrenizi yazın"
"Enter your current password"

> "Mevcut şifre"
"Current password"

> "Yeni şifre en az 8 karakter olmalı"
"The new password must be at least 8 characters"

> "Yeni şifre"
"New password"

> "En az 8 karakter"
"At least 8 characters"

> "Şifreyi değiştir"
"Change password"

> "Şifre değiştirildi"
"Password changed"

> "Güvenlik kodu"
"Security code"

> "Kartın arkasındaki üç rakam"
"The three digits on the back of the card"

> "Kartı doğrula"
"Verify card"

> "Kod alındı: ${entered.length} rakam"
"Code received: ${entered.length} digits"

> "Kod 3 rakam olmalı, ${entered.length} rakam yazıldı"
"The code must be 3 digits, you entered ${entered.length}"

> "Yeni hesap şifresi"
"New account password"

> "En az 10 karakter, içinde bir rakam"
"At least 10 characters, including a digit"

> "${10 - password.length} karakter daha"
"Characters to go: ${10 - password.length}"

> "Bir rakam ekleyin"
"Add a digit"

> "Şifre yeterli"
"The password is good enough"

> "Kart şifresi"
"Card PIN"

> "Dört rakam"
"Four digits"

> "degismez"
"unchanging"

> "Uygulama şifresi"
"App password"

> "Kuruluşunuz belirler"
"Set by your organisation"

> "PX-7730-1184"
"PX-7730-1184"

> "Yedek kod"
"Backup code"

> "Göz düğmesiyle gösterilir, değiştirilemez"
"Shown with the eye button, cannot be changed"

> "Üyelik şifresi"
"Membership password"

> "Arşiv şifresi"
"Archive password"

> Yardım metni ve hata
Supporting text and error

> `supportingText` kutunun altında durur. `error = true` kutuyu `danger` rengiyle çerçeveler; yardım metni ve imleç de o renge döner ve mesaj ekran okuyucuya hata olarak bildirilir. Etiket kendi renginde kalır.
`supportingText` stands under the box. `error = true` outlines the box in the `danger` colour; the supporting text and the caret turn to that colour too, and a screen reader announces the message as the error. The label keeps its own colour.

> Alan hatada başlar: metninde bir boşluk var. Göz düğmesine basıp metni gör ve boşluğu sil: hata kalkar. Hatayı alan değil çağıran hesaplar; burada `password.text`'i okuyarak.
The field starts in error: there is a space in its text. Press the eye button to see the text, and delete the space: the error goes. It is the caller, not the field, that works out the error; here by reading `password.text`.

> İkon, temizleme düğmesi ve sayaç
Icon, clear button and count

> `leadingIcon` etiketin ve metnin önünde durur. Yuva içine konanı boyutlandırmaz: buradaki ikona dolgulu alanın stilindeki boyutu örnek kendisi verir, `PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp()`. Kutunun sonundakiler hep aynı sıradadır: önce temizleme düğmesi, sonra metni gösteren düğme, verilmişse en sonda `trailingIcon`.
`leadingIcon` stands before the label and the text. A slot does not size what is put in it: the example itself gives this icon the size in the filled field's style, `PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp()`. What is at the box's end is always in the same order: first the clear button, then the button that shows the text, and last `trailingIcon`, where one is given.

> Temizleme düğmesi alan boş değilken görünür, imleci alanda bırakır ve Tab durağı değildir; göz düğmesi ise bir Tab durağıdır. `maxLength = 16` daha uzun bir şifreyi almaz ve sayacı kutunun altına yazar.
The clear button shows while the field is not empty, leaves the caret in the field and is no stop for Tab; the eye button is a Tab stop. `maxLength = 16` turns down a longer password, and writes the count under the box.

> Forma bağlı bir şifre değişikliği
A password change bound to a form

> İki alan da değerini, hatasını ve adını formdaki alanından alır. Mevcut şifrede klavyenin "İleri" tuşu odağı yeni şifreye taşır; yeni şifrede eylem tuşu formu "Şifreyi değiştir" düğmesi üzerinden gönderir. İki alanı boş bırakıp düğmeye bas: form gönderilmez, hatalı ilk alan odağı alır.
Both fields get their value, their error and their name from their field in the form. In the current password the keyboard's "Next" key moves the focus to the new password; in the new password the action key submits the form through the "Change password" button. Leave both fields empty and press the button: the form is not submitted, and the first field in error takes the focus.

> Yeni şifre Android'e seçilmekte olan bir şifre olarak bildirilir (`ContentType.NewPassword`): bir şifre yöneticisi buraya kayıtlı olanı doldurmayı değil, yenisini önermeyi teklif eder. Mevcut şifrede `contentType` verilmedi: alan `ContentType.Password` tutar.
Android is told that the new password is one that is being chosen (`ContentType.NewPassword`): a password manager offers to suggest a new one here, not to fill in the saved one. The current password was given no `contentType`: the field holds `ContentType.Password`.

> Kullanılacağı anda okunan güvenlik kodu
A security code read when it is used

> Kartın arkasındaki üç rakamlı güvenlik kodu: klavyesi rakam klavyesidir, rakam olmayanı bir giriş dönüşümü geri çevirir ve sayacı gösterilmez. Göz düğmesi durur: kullanıcı yazdığı kodu karttakiyle karşılaştırabilsin diye.
The three-digit security code on the back of a card: its keyboard is the number keyboard, an input transformation turns down what is not a digit, and its count is not shown. The eye button stays, so that the user can compare the code they typed with the one on the card.

> Metin kullanılacağı anda durumdan okunur: düğmeye basılınca `code.text`. Arada bir yere taşınmaz, alanın durumu tek kaynağıdır. Bildirim kodun kendisini değil, kaç rakam alındığını söyler.
The text is read from the state when it is used: `code.text`, when the button is pressed. It is carried nowhere in between; the field's state is its only source. The notification says how many digits were received, not the code itself.

> Yazıldıkça izlenen metin
A text followed as it is typed

> Metni yazıldıkça isteyen bir çağıran onu durumdan izler: `snapshotFlow { state.text.toString() }` her değişikliği verir, burada çağıranın tuttuğu bir `String`'e. Yardım metni o `String`'ten üretilir ve şifrede neyin eksik olduğunu söyler.
A caller that wants the text as it is typed follows it from the state: `snapshotFlow { state.text.toString() }` gives every change, here to a `String` the caller holds. The supporting text is made from that `String`, and says what the password still lacks.

> Akış tek yönlüdür: metin alandan çağırana akar. Bir ViewModel'e taşımak da aynı biçimde yazılır: her değişiklik `collect` içinde ViewModel'e bildirilir.
The flow goes one way: the text flows from the field to the caller. Carrying it to a ViewModel is written the same way: each change is reported to the ViewModel inside `collect`.

> Hiç gösterilmeyen bir PIN
A PIN that is never shown

> `showRevealButton = false` göz düğmesini kaldırır: metin `textObfuscationMode`'un çizdiği gibi kalır. `TextObfuscationMode.Hidden` ile son yazılan rakam hiç görünmez; varsayılan `System`, Android'in "Şifreleri göster" ayarı açıksa son yazılan karakteri bir an gösterirdi. `textObfuscationCharacter` noktanın yerine yıldız çizer.
`showRevealButton = false` takes away the eye button: the text stays as `textObfuscationMode` draws it. With `TextObfuscationMode.Hidden` the last digit typed never shows; the default, `System`, would show the last character typed for a moment where Android's "Show passwords" setting is on. `textObfuscationCharacter` draws an asterisk in place of the dot.

> Klavyesi bir PIN'inkidir: `KeyboardType.NumberPassword`. `maxLength = 4` beşinci rakamı almaz ve sayacı kutunun altına yazar.
Its keyboard is a PIN's: `KeyboardType.NumberPassword`. `maxLength = 4` takes no fifth digit, and writes the count under the box.

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` alanın dolgusunu kaldırır: alan temanın devre dışı yazı rengiyle çizilir, odak almaz ve metnini gösteren düğmesi yoktur.
`enabled = false` takes the field's fill away: the field is drawn in the theme's disabled text colour, takes no focus and has no button to show its text.

> `readOnly = true` alanın dolgusu yerindedir: alan odaklanır ve metni göz düğmesiyle gösterilebilir, ama değiştirilemez.
With `readOnly = true` the field keeps its fill: it can be focused, and its text shown with the eye button, but it cannot be changed.

> Kendi renkleri ve stili
Its own colours and style

> Dolgulu güvenli alan, dolgulu metin alanının `FilledTextFieldColors`'ını ve `FilledTextFieldStyle`'ını alır: iki dolgulu alan birlikte biçimlenir.
The filled secure field takes the filled text field's `FilledTextFieldColors` and `FilledTextFieldStyle`: the two filled fields are restyled together.

> İlk alanın dolgusu, etiketi, yazısı, ikonu, çerçevesi ve imleci uygulamanın kendi morundandır; göz düğmesi ikon rengiyle çizilir. Verilmeyenler, odaktaki dolgu gibi, temadaki rolünde kalır. İkincinin kutusu tam yuvarlaktır: `FilledTextFieldStyle(shape = ShapeRole.Full)`.
The first field's fill, label, text, icon, outline and caret are from the app's own purple; the eye button is drawn in the icon colour. What is not given, such as the fill with the focus, stays the theme's role. The second's box is fully round: `FilledTextFieldStyle(shape = ShapeRole.Full)`.

> Etiketi kutusunun içinde duran güvenli metin alanı: bir şifre, bir PIN ya da bir kartın güvenlik kodu, dolgulu metin alanının kutusunda. Yazılan nokta nokta çizilir; kesilemez, kopyalanamaz ve alandan sürüklenip çıkarılamaz. Kutunun sonundaki göz düğmesi metni gösterir ve yeniden gizler.
A secure text field whose label is inside its box: a password, a PIN or a card's security code, in the filled text field's box. What is typed is drawn as dots, and cannot be cut, copied or dragged out of the field. The eye button at the box's end shows the text and hides it again.

> Altındaki güvenli alan `PantrixSecureTextField`'ınkidir, kutusu `PantrixFilledTextField`'ınki. Dolgulu alanın `style` ve `colors`'ını alır: iki dolgulu alan birlikte biçimlenir, iki güvenli alan da birbirinin yerine geçebilir. Alan tek satırdır; `TextFieldState` üstüne kuruludur ve bir formun alanını alan bir biçimi daha vardır.
The secure field underneath is `PantrixSecureTextField`'s, and its box `PantrixFilledTextField`'s. It takes the filled field's `style` and `colors`: the two filled fields are restyled together, and the two secure fields can stand in for each other. The field holds one line; it is built on a `TextFieldState`, and has an overload that takes a form's field.

> **Kutunun içindeki etiket.** `label` alan boşken ve odakta değilken yazının yerinde durur; odakta ya da bir metin varken yazının üstündeki satırına çıkar. `placeholder` etiket yerinden çıkmışken, alan boş ve odaktayken görünür.
**The label inside the box.** `label` rests in the text's place while the field is empty and without the focus; with the focus, or while the field holds a text, it moves up to its own line above the text. `placeholder` shows while the label is out of its place: while the field is empty and has the focus.

> **Dolgu ve çerçeve.** Kutu dinlenirken dolgulu ve çerçevesizdir; odakta ve hatada çerçevelenir. Devre dışı alanın dolgusu yoktur.
**Fill and outline.** At rest the box is filled and has no outline; it is outlined with the focus and in error. A disabled field has no fill.

> **Gizli metin.** Android'e alanın bir şifre tuttuğu söylenir ve metin gizliyken ona metnin yerine noktalar verilir: ekran okuyucu şifreyi okumaz, şifre yöneticisi ise alanı yine doldurur ve kaydeder.
**Hidden text.** Android is told that the field holds a password, and while the text is hidden it is given dots in place of the text: a screen reader does not read the password out, while a password manager still fills the field and saves it.

> **Gösterme düğmesi.** Göz düğmesine basmak imleci yerinden oynatmaz. Bir klavyede alandan sonraki kendi Tab durağıdır; klavyenin "İleri" tuşu onu atlar. Metnin gösterildiği kaydedilmez. `showRevealButton = false` düğmeyi kaldırır.
**The reveal button.** A press on the eye button leaves the caret where it is. On a keyboard it is a Tab stop of its own, after the field; the keyboard's "Next" key goes past it. That the text was shown is not saved. `showRevealButton = false` takes the button away.

> **Gizleme biçimi.** `textObfuscationMode` gizli metnin nasıl çizildiğini, `textObfuscationCharacter` noktanın yerine hangi karakterin çizildiğini söyler.
**Obfuscation mode.** `textObfuscationMode` says how the hidden text is drawn, and `textObfuscationCharacter` which character is drawn in place of the dot.

> **Klavye ve otomatik doldurma.** `keyboardOptions`'ın söylemedikleri bir şifreninkidir: şifre klavyesi, düzeltme yok. `contentType` verilmezse alan `ContentType.Password` tutar.
**Keyboard and autofill.** What `keyboardOptions` leaves unset is a password's: the password keyboard and no corrections. Without a `contentType` the field holds `ContentType.Password`.

> **Metni almak.** Metin durumdan okunur: kullanılacağı anda `state.text`, yazıldıkça izlemek için `snapshotFlow`. `value` ve `onValueChange` alan bir biçimi yoktur.
**Reading the text.** The text is read from the state: `state.text` when it is used, `snapshotFlow` to follow it as it is typed. There is no overload that takes a `value` and an `onValueChange`.

> **Form.** `field` alan biçim değerini, hatasını ve adını formdaki alanından alır; `form` verilirse klavyenin eylem tuşu formu gönderir.
**Form.** The overload that takes a `field` gets its value, its error and its name from its field in the form; given `form`, the keyboard's action key submits the form.

> **Dolgulu alandan gelenler.** `supportingText`, `error`, `leadingIcon`, `showClearButton` ve `maxLength` dolgulu metin alanındaki gibidir. `trailingIcon` temizleme ve gösterme düğmelerinden sonra durur.
**What comes from the filled field.** `supportingText`, `error`, `leadingIcon`, `showClearButton` and `maxLength` are as they are in the filled text field. `trailingIcon` stands after the clear button and the reveal button.

> **Otomasyon.** `tagKey` ile alan `FilledSecureTextField_<tagKey>`, temizleme düğmesi `FilledSecureTextFieldClear_<tagKey>`, gösterme düğmesi `FilledSecureTextFieldReveal_<tagKey>` adını alır. Alan metnini asla bildirmez.
**Automation.** With `tagKey` the field is named `FilledSecureTextField_<tagKey>`, the clear button `FilledSecureTextFieldClear_<tagKey>` and the reveal button `FilledSecureTextFieldReveal_<tagKey>`. The field never reports its text.
