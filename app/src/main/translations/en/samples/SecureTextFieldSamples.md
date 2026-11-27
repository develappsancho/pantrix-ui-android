# samples/SecureTextFieldSamples.kt

> En yalın hâli
At its plainest

> En az yazılan: bir `TextFieldState` ve bir etiket. Yazılan nokta nokta çizilir; kesilemez ve kopyalanamaz. Metin durumdadır: alttaki satır `password.text`'in yalnızca uzunluğunu okur.
The least there is to write: a `TextFieldState` and a label. What is typed is drawn as dots; it cannot be cut or copied. The text is in the state: the line below reads only the length of `password.text`.

> Kutunun sonundaki göz düğmesi metni gösterir ve yeniden gizler; ona basmak imleci alandan çıkarmaz. Takılı bir klavyede Tab alandan sonra düğmeye uğrar; ekran klavyesinin "İleri" tuşu ise düğmeyi atlar. Metnin gösterildiği kaydedilmez: alan yeniden kurulduğunda yine gizlidir.
The eye button at the box's end shows the text and hides it again; a press on it does not take the caret out of the field. On a keyboard plugged in, Tab stops at the button after the field, while the on-screen keyboard's "Next" key skips the button. That the text was shown is not saved: when the field is composed anew it is hidden again.

> "Wi-Fi şifresi"
"Wi-Fi password"

> "${password.text.length} karakter yazıldı"
"Characters typed: ${password.text.length}"

> "Son yazılan görünür"
"The last character typed shows"

> "Hiçbir şey görünmez"
"Nothing shows"

> "yildiz"
"stars"

> "Nokta yerine yıldız"
"Stars instead of dots"

> "Hesap şifresi"
"Account password"

> "Harf ve rakam içersin"
"Include letters and digits"

> "Hesap şifresi (tekrar)"
"Account password (again)"

> "İki şifre aynı değil"
"The two passwords do not match"

> "Aynı şifreyi bir kez daha yazın"
"Type the same password once more"

> "Ana şifre"
"Master password"

> "Bir cümle de olabilir"
"It can be a sentence too"

> "En az 12 karakter"
"At least 12 characters"

> "Yeterince uzun"
"Long enough"

> "Henüz kısa"
"Still too short"

> "Geçerli bir e-posta adresi yazın"
"Enter a valid email address"

> "E-posta"
"Email"

> "ad@ornek.com"
"name@example.com"

> "Şifre en az 8 karakter olmalı"
"The password must be at least 8 characters long"

> "Şifre"
"Password"

> "En az 8 karakter"
"At least 8 characters"

> "Giriş yap"
"Sign in"

> "Giriş yapıldı"
"Signed in"

> "Kullanıcı adı"
"Username"

> "Yeni şifre"
"New password"

> "ViewModel: kullanıcı adı \"${uiState.username}\", şifre ${uiState.password.length} karakter"
"ViewModel: username \"${uiState.username}\", password length ${uiState.password.length}"

> "Hesap oluştur"
"Create account"

> "${uiState.username} için hesap oluşturuldu"
"Account created for ${uiState.username}"

> "PIN"
"PIN"

> "PIN tamam"
"PIN complete"

> "${6 - pin.length} rakam daha"
"Digits left: ${6 - pin.length}"

> "degismez"
"unchanging"

> "Devre dışı"
"Disabled"

> "Metnini gösteren düğmesi yoktur"
"It has no button to show its text"

> "PX-4821-9930"
"PX-4821-9930"

> "Kurtarma kodu"
"Recovery code"

> "Salt okunur: gösterilebilir, değiştirilemez"
"Read-only: it can be shown but not changed"

> "Cüzdan şifresi"
"Wallet password"

> "Kasa şifresi"
"Vault password"

> Gizleme biçimi ve karakteri
Obfuscation mode and character

> `textObfuscationMode` metnin gizliyken nasıl çizildiğini söyler. Varsayılan `System` Android'in ayarına uyar: "Şifreleri göster" açıksa son yazılan karakter bir an görünür. `RevealLastTyped` son yazılan karakteri ayar ne derse desin bir an gösterir, `Hidden` hiç göstermez. İlk iki alana bir şeyler yaz ve farkı gör.
`textObfuscationMode` says how the text is drawn while it is hidden. The default, `System`, follows Android's setting: where "Show passwords" is on, the last character typed shows for a moment. `RevealLastTyped` shows the last character typed for a moment whatever the setting says, and `Hidden` never shows it. Type something into the first two fields and see the difference.

> `textObfuscationCharacter` gizli bir karakterin yerine çizilendir: üçüncü alanda nokta yerine yıldız.
`textObfuscationCharacter` is what is drawn in place of a hidden character: in the third field, stars instead of dots.

> Yardım metni ve hata
Supporting text and error

> `supportingText` kutunun altında durur. `error = true` kenarlığı, etiketi, yardım metnini ve imleci `danger` rolüne çevirir ve mesaj TalkBack'e hata olarak bildirilir. İki alana farklı şeyler yaz: ikincisi hataya geçer ve neyin yanlış olduğunu söyler.
`supportingText` stands under the box. `error = true` turns the border, the label, the supporting text and the caret to the `danger` role, and the message is announced to TalkBack as the error. Type different things into the two fields: the second one goes into error and says what is wrong.

> İki alanın metni de kendi durumundadır; karşılaştırma ikisini oradan okur. İlk alanda yalnızca eylem tuşu verildi: ekran klavyesinin "İleri" tuşu göz düğmesinde durmaz, ikinci alana geçer. Klavyenin geri kalanı verilmediği için bir şifreninkidir: şifre klavyesi, düzeltme yok.
Each field's text is in its own state; the comparison reads both from there. The first field was given only an action key: the on-screen keyboard's "Next" key does not stop at the eye button, and goes on to the second field. The rest of the keyboard was not given, so it is a password's: the password keyboard and no corrections.

> Temizleme düğmesi, sayaç ve ikon
Clear button, count and icon

> Kutunun sonunda üç şey yan yana durabilir, hep aynı sırada: temizleme düğmesi, metni gösteren düğme ve `trailingIcon`. Buradaki ikon şifrenin yeterince uzun olup olmadığını söyler; süs olmadığı için bir `contentDescription`'ı vardır.
Three things can stand side by side at the box's end, always in the same order: the clear button, the button that shows the text, and `trailingIcon`. The icon here says whether the password is long enough; it is not decoration, so it has a `contentDescription`.

> `showClearButton` alan boş değilken görünür ve imleci alanda bırakır. `maxLength = 32` daha uzun bir şifreyi almaz; sayaç kutunun altında, yardım metninin karşısında yazar. `placeholder` yalnızca alan boşken görünür.
The clear button of `showClearButton` shows while the field is not empty, and leaves the caret in the field. `maxLength = 32` does not take a longer password; the count is written under the box, opposite the supporting text. `placeholder` shows only while the field is empty.

> Forma bağlı bir giriş
A sign-in bound to a form

> `field` alan `PantrixSecureTextField` değerini, hatasını ve adını formdaki alanından alır: şifre kısa bırakılıp çıkılırsa kuralın mesajı yardım metninin yerine geçer. Odak göz düğmesine geçince alandan çıkılmış sayılmaz, hata o zaman görünmez. Forma bağlı bir alanın metni formdaki alanın değeridir: ayrıca alınması gerekmez.
The `PantrixSecureTextField` that takes a `field` gets its value, its error and its name from its field in the form: if the field is left with the password too short, the rule's message takes the place of the supporting text. When the focus moves to the eye button the field does not count as left, so the error does not show then. The text of a field bound to a form is the value of the form's field: it does not have to be taken separately.

> `form` verilen alanda klavyenin eylem tuşu formu "Giriş yap" düğmesi üzerinden gönderir; e-posta alanında "İleri" tuşu odağı şifreye taşır. E-posta bir `PantrixTextField`'dır: iki bileşen aynı etiketi ve aynı kutuyu çizer.
In a field given `form`, the keyboard's action key submits the form through the "Sign in" button; in the email field the "Next" key moves the focus to the password. The email field is a `PantrixTextField`: the two components draw the same label and the same box.

> Metnini bir ViewModel'e taşıyan form
A form that carries its text to a ViewModel

> Kullanıcı adının durumunu `rememberTextFieldState` ile, şifreninkini `remember { TextFieldState(…) }` ile, ViewModel'in o an tuttuğu değerden kurar: şifre kaydedilen duruma girmez. Durumdaki metni `snapshotFlow` ile izler ve her değişikliği ViewModel'e bildirir. Metin alanın durumundan böyle alınır: düz metin alanında da, güvenli alanda da aynı yolla.
It builds the username's state with `rememberTextFieldState` and the password's with `remember { TextFieldState(…) }`, from the value the ViewModel holds at that moment: the password does not go into the saved state. It follows the text in the state with `snapshotFlow` and reports each change to the ViewModel. This is how the text is taken from a field's state: the same way in a plain text field and in a secure one.

> ViewModel'deki ilk değer bir kez okunur. Sonrası tek yönlüdür: metin alandan ViewModel'e akar, ViewModel'de yapılan bir değişiklik alana dönmez. Ekran döndüğünde ViewModel yerinde kalır ve alanlar onun değeriyle başlar.
The first value in the ViewModel is read once. From then on it is one way: the text flows from the field to the ViewModel, and a change made in the ViewModel does not come back to the field. When the screen turns the ViewModel is still there, and the fields start from its value.

> Alttaki satır ViewModel'in tuttuğunu gösterir: kullanıcı adını, ve şifrenin kendisini değil uzunluğunu. Düğme de ondan okur: kullanıcı adı ve yeterince uzun bir şifre gelmeden basılamaz.
The line below shows what the ViewModel holds: the username, and the length of the password rather than the password itself. The button reads from it too: it cannot be pressed until there is a username and a long enough password.

> Metnini String olarak veren PIN
A PIN that gives its text as a String

> Güvenli alanın `value` ve `onValueChange` alan bir biçimi yoktur; metnini `String` olarak tutan bir çağıran için durumun üstüne kurulur. `PinInput` alanı `value` ile başlatır, durumdaki metni `snapshotFlow` ile izler ve her değişikliği `onValueChange` ile bildirir. Akış tek yönlüdür: `value` ilk değerdir, sonradan dışarıdan değişirse alana yansımaz. Yardım metni çağıranın tuttuğu `String`'ten üretilir ve kaç rakamın eksik olduğunu söyler.
The secure field has no overload that takes `value` and `onValueChange`; for a caller that keeps its text as a `String`, one is built on top of the state. `PinInput` starts the field with `value`, follows the text in the state with `snapshotFlow` and reports each change through `onValueChange`. The flow is one way: `value` is the first value, and if it is changed from outside later, the field does not show the change. The supporting text is made from the `String` the caller holds, and says how many digits are missing.

> Bu bir PIN'dir: `showRevealButton = false` ile metnini gösteren düğmesi yoktur, `TextObfuscationMode.Hidden` ile son yazılan rakam da gösterilmez. Klavyesi rakam klavyesidir (`KeyboardType.NumberPassword`); rakam olmayanı bir giriş dönüşümü geri çevirir.
This is a PIN: with `showRevealButton = false` it has no button to show its text, and with `TextObfuscationMode.Hidden` the last digit typed is not shown either. Its keyboard is the number keyboard (`KeyboardType.NumberPassword`); an input transformation turns down whatever is not a digit.

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` alan odak almaz, temanın devre dışı renkleriyle çizilir ve metnini gösteren düğmesi yoktur.
A field with `enabled = false` takes no focus, is drawn in the theme's disabled colours and has no button to show its text.

> `readOnly = true` alan odaklanır ve metni düğmeyle gösterilebilir, ama değiştirilemez: bir kez verilen bir kurtarma kodu gibi.
A field with `readOnly = true` can be focused and its text can be shown with the button, but it cannot be changed: like a recovery code that is given once.

> Kendi renkleri ve stili
Its own colours and style

> Güvenli alanın kendi stil ve renk sınıfı yoktur: `PantrixTextField`'ın `TextFieldColors`'ını ve `TextFieldStyle`'ını alır. Temada metin alanlarını yeniden biçimleyen bir ürün şifre alanlarını da biçimlemiş olur.
The secure field has no style class or colour class of its own: it takes the `TextFieldColors` and the `TextFieldStyle` of `PantrixTextField`. A product that restyles its text fields in the theme restyles its password fields with them.

> İlk alanda odaktaki kenarlık, imleç ve ikon rengi uygulamanın kendi morudur: göz düğmesi de ikon rengiyle çizilir. Verilmeyen renkler temadaki rolünde kalır. İkincinin kutusu tam yuvarlaktır: `TextFieldStyle(shape = ShapeRole.Full)`.
In the first field the focused border, the caret and the icon colour are the app's own purple: the eye button is drawn in the icon colour too. The colours that are not given keep their role in the theme. The second field's box is fully round: `TextFieldStyle(shape = ShapeRole.Full)`.

> Omuz üstünden okunmaması gereken metin için alan: bir şifre, bir PIN, bir kartın güvenlik kodu. Yazılan nokta nokta çizilir; kesilemez, kopyalanamaz ve alandan sürüklenip çıkarılamaz. Kutunun sonundaki göz düğmesi metni gösterir ve yeniden gizler.
A field for text that is not to be read over a shoulder: a password, a PIN, a card's security code. What is typed is drawn as dots; it cannot be cut, copied or dragged out of the field. The eye button at the box's end shows the text and hides it again.

> Etiketi, kutusu ve yardım metni `PantrixTextField`'ınkilerdir ve onun `style` ile `colors`'ını alır: metin alanlarını yeniden biçimleyen bir ürün şifre alanlarını da biçimlemiş olur. Alan tek satırdır. `TextFieldState` üstüne kuruludur ve bir formun alanını alan bir biçimi daha vardır; `value` ve `onValueChange` alan bir biçimi yoktur.
Its label, its box and its supporting text are those of `PantrixTextField`, and it takes that component's `style` and `colors`: a product that restyles its text fields restyles its password fields with them. The field holds one line. It is built on a `TextFieldState`, and has another overload that takes a form's field; it has none that takes `value` and `onValueChange`.

> **Gizli metin.** Android'e alanın bir şifre tuttuğu söylenir ve metin gizliyken ona metnin yerine noktalar verilir: TalkBack şifreyi okumaz, şifre yöneticisi ise alanı yine doldurur ve kaydeder.
**Hidden text.** Android is told that the field holds a password, and while the text is hidden it is given dots in place of the text: TalkBack does not read the password out, while a password manager still fills the field and saves it.

> **Gösterme düğmesi.** Kutunun sonundaki göz metni gösterir ve yeniden gizler. Ona basmak imleci yerinden oynatmaz. Takılı bir klavyede alandan sonraki kendi Tab durağıdır; ekran klavyesinin "İleri" tuşu ise onu atlayıp sonraki alana geçer. `showRevealButton = false` düğmeyi kaldırır.
**The reveal button.** The eye at the box's end shows the text and hides it again. A press on it leaves the caret where it is. On a keyboard plugged in it is a Tab stop of its own, after the field, while the on-screen keyboard's "Next" key goes past it to the next field. `showRevealButton = false` removes the button.

> **Gösterilen metin kaydedilmez.** Alan yeniden kurulduğunda, ekran dönünce olduğu gibi, metin yine gizlidir.
**That the text was shown is not saved.** When the field is composed anew, as it is when the screen turns, the text is hidden again.

> **Gizleme biçimi.** `textObfuscationMode` gizli metnin nasıl çizildiğini söyler: Android'in ayarına uyarak, son yazılan karakter bir an görünerek, ya da hiçbir şey görünmeden. `textObfuscationCharacter` noktanın yerine çizilen karakterdir.
**Obfuscation mode.** `textObfuscationMode` says how the hidden text is drawn: following Android's setting, with the last character typed showing for a moment, or with nothing showing. `textObfuscationCharacter` is the character drawn in place of the dot.

> **Klavye.** `keyboardOptions`'ın söylemedikleri bir şifreninkidir: şifre klavyesi, düzeltme yok. Yalnızca bir eylem tuşu adlandırmak, yazılanı öğrenen klavyeyi geri getirmez. `KeyboardType.NumberPassword` bir PIN'inkidir.
**Keyboard.** What `keyboardOptions` leaves unset is a password's: the password keyboard and no corrections. Naming an action key and nothing else does not bring back a keyboard that learns what is typed. `KeyboardType.NumberPassword` is a PIN's.

> **Otomatik doldurma.** `contentType` verilmezse alan `ContentType.Password` tutar; `ContentType.NewPassword` seçilmekte olan bir şifredir.
**Autofill.** If no `contentType` is given the field holds `ContentType.Password`; `ContentType.NewPassword` is a password that is being chosen.

> **Metni almak.** Metin durumdan okunur: kullanılacağı anda `state.text`, yazıldıkça izlemek için `snapshotFlow`. Metni `String` olarak tutan bir çağırana her değişiklik o yolla verilir.
**Reading the text.** The text is read from the state: `state.text` at the moment it is used, `snapshotFlow` to follow it as it is typed. A caller that keeps the text as a `String` is handed each change that way.

> **Form.** `field` alan biçim değerini, hatasını ve adını formdaki alanından alır. Odak alandan ve düğmelerinden çıkınca alan denetlenir; `form` verilirse klavyenin eylem tuşu formu gönderir.
**Form.** The overload that takes a `field` gets its value, its error and its name from its field in the form. The field is checked when the focus leaves the field and its buttons; if `form` is given, the keyboard's action key submits the form.

> **Metin alanından gelenler.** `label`, `placeholder`, `supportingText`, `error`, `leadingIcon`, `showClearButton` ve `maxLength` metin alanındaki gibidir. `trailingIcon` temizleme ve gösterme düğmelerinden sonra durur.
**What comes from the text field.** `label`, `placeholder`, `supportingText`, `error`, `leadingIcon`, `showClearButton` and `maxLength` are as they are in the text field. `trailingIcon` stands after the clear button and the reveal button.

> **Otomasyon.** `tagKey` ile alan `SecureTextField_<tagKey>`, temizleme düğmesi `SecureTextFieldClear_<tagKey>`, gösterme düğmesi `SecureTextFieldReveal_<tagKey>` adını alır. Alan odağı aldığını, temizlendiğini ve metninin gösterilip gizlendiğini bildirir; metnini asla.
**Automation.** With `tagKey` the field is named `SecureTextField_<tagKey>`, the clear button `SecureTextFieldClear_<tagKey>` and the reveal button `SecureTextFieldReveal_<tagKey>`. The field reports that it took the focus, that it was cleared and that its text was shown or hidden; never its text.
