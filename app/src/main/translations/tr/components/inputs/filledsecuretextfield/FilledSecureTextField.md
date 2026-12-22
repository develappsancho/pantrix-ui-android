# components/inputs/filledsecuretextfield/FilledSecureTextField.kt

> A text input for a password or a PIN whose label is inside a filled box: one line drawn as dots that cannot be cut or copied, with a button that shows it and hides it again, supporting and error text, icons, a character count and form binding.
Etiketi dolgulu bir kutunun içinde duran bir parola ya da PIN alanı: kesilemeyen, kopyalanamayan noktalarla çizilen tek bir satır; onu gösterip yeniden gizleyen bir düğme, yardım ve hata metni, ikonlar, karakter sayacı ve form bağlantısıyla.

> password, pin, filled password field, floating label, show password
parola, şifre, pin, dolgulu parola alanı, kayan etiket, şifreyi göster

> A secure text field whose label is inside its box: a password, a PIN or a card's security code in the filled box of `PantrixFilledTextField`.
Etiketi kutusunun içinde duran güvenli metin alanı: bir şifre, bir PIN ya da bir kartın güvenlik kodu, `PantrixFilledTextField`'ın dolgulu kutusunda.

> What is typed is drawn as dots, and cannot be cut, copied or dragged out of the field. Android is told that the field holds a password, and while the text is hidden it is given the dots for the text: a screen reader reads no password out, and a password manager still fills the field and saves it. The field holds one line.
Yazılan nokta nokta çizilir. Kesilemez, kopyalanamaz ve alandan sürüklenip çıkarılamaz. Android'e alanın bir şifre tuttuğu söylenir ve metin gizliyken ona metnin yerine noktalar verilir: ekran okuyucu şifreyi okumaz, şifre yöneticisi ise alanı yine doldurur ve kaydeder. Alan tek satırdır.

> A button at the box's end shows the text and hides it again. With a keyboard it is a Tab stop of its own, after the field, and the keyboard's `Next` goes past it to the next field. A press on it with a pointer leaves the caret where it is. That the text was shown is not saved: it is hidden again when the field is made anew, as it is after the screen turns.
Kutunun sonundaki bir düğme metni gösterir ve yeniden gizler. Klavyeyle kullanılırken bu düğme, alandan sonra gelen ayrı bir Tab durağıdır. Klavyenin `Next` tuşu ise onu atlayıp sonraki alana geçer. Düğmeye fareyle basmak imleci yerinden oynatmaz. Metnin gösterildiği kaydedilmez: alan yeniden kurulduğunda, ekran dönünce olduğu gibi, metin yine gizlidir.

> The label rests where the text will be, and moves up to its own line above the text when the field takes the focus or holds a text. The box is filled and has no outline at rest, and is outlined with the focus and in error. It is that filled box around the secure text field that `PantrixSecureTextField` is underneath, and takes the filled text field's `style` and `colors`: the two filled fields are restyled together, and the two secure fields can stand in for each other. It is built on a `TextFieldState`, and has an overload for a form's field: the text is read from the state, where it is used or as it changes.
Etiket yazının geleceği yerde durur, alan odağı aldığında ya da bir metin tuttuğunda yazının üstündeki kendi satırına çıkar. Kutu dinlenirken dolguludur ve çerçevesi yoktur, odakta ve hatada çerçevelenir. Bu bileşen o dolgulu kutudur: çevrelediği güvenli metin alanı, `PantrixSecureTextField`'ın altındaki alandır. Dolgulu metin alanının `style` ile `colors`'ını alır: iki dolgulu alan birlikte biçimlenir, iki güvenli alan da birbirinin yerine geçebilir. Bir `TextFieldState` üstüne kuruludur ve bir formun alanı için bir overload'u vardır. Metin durumdan okunur: kullanılacağı yerde ya da değiştikçe.

> the text and the selection. Create it with `remember { TextFieldState() }`, or keep it in a view model: `rememberTextFieldState()` puts what is typed into the saved state, which Android holds after the app's process has gone and may write to its disk. A remembered state goes when the screen is made anew, as it is after the screen turns, and the field is empty again. Read what was typed from it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
Metin ve seçim. `remember { TextFieldState() }` ile kurulur ya da bir view model'de tutulur: `rememberTextFieldState()` yazılanı kaydedilen duruma koyar; Android onu uygulamanın süreci gittikten sonra da tutar ve diskine yazabilir. Hatırlanan bir durum, ekran yeniden kurulunca, örneğin ekran döndükten sonra gider ve alan yeniden boş olur. Yazılan ondan okunur: metnin kullanıldığı yerde `state.text`, değiştikçe izlemek için `snapshotFlow { state.text.toString() }`.

> the modifier of the whole field: its box and what is under it. `fillMaxWidth()` makes the box as wide as its parent.
Alanın bütününün modifier'ı: kutusunun ve kutunun altındakilerin. `fillMaxWidth()` kutuyu üst öğesi kadar geniş yapar.

> whether the field can be typed into. One that cannot takes no focus, is drawn without its fill in the disabled colours, has no button to show its text and says so.
Alana yazılıp yazılamayacağı. Yazılamayan alan odak almaz, dolgusuz ve devre dışı renklerle çizilir, metnini gösteren düğmesi yoktur ve devre dışı olduğunu söyler.

> whether the text can only be read: it can still be focused, and shown by the button.
Metnin salt okunur olup olmadığı: alan yine odaklanabilir ve metni düğmeyle gösterilebilir.

> what the field is for, written inside the box: the field's name for a screen reader. Without one the text stands in the middle of the box, and the `placeholder` shows whenever the field is empty.
Alanın ne için olduğu. Kutunun içinde yazar ve ekran okuyucu için alanın adıdır. Etiket yoksa metin kutunun ortasında durur ve `placeholder` alan boş olduğu sürece görünür.

> shown where the text goes while the field is empty and its label is out of the way: while it has the focus, or always where it has no label.
Alan boşken ve etiketi yerinden çıkmışken yazının geleceği yerde gösterilir: alan odaktayken, etiketi yoksa her zaman.

> help under the box, in a smaller type. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni, daha küçük bir yazıyla. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> whether the text is wrong: the box is outlined in the danger role's colour, the supporting text and the caret turn to it, and a screen reader is told.
Metnin yanlış olup olmadığı: kutu danger rolünün rengiyle çerçevelenir, yardım metni ve imleç de o renge döner ve ekran okuyucuya bildirilir.

> what stands before the label and the text, in the secondary text colour. A slot does not size what is put in it: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp())` is the style's size.
Etiketin ve metnin önünde durur, ikincil yazı rengindedir. Yuva içine konanı boyutlandırmaz: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp())` stilin boyutundadır.

> what stands after the text, after the clear button and the button that shows the text.
Metnin arkasında durur: temizleme düğmesinin ve metni gösteren düğmenin de arkasında.

> shows a button that empties the field, while the field can be typed into and is not empty. It leaves the caret in the field, and is no stop for Tab.
Alana yazılabildiği ve alan boş olmadığı sürece, alanı boşaltan bir düğme gösterir. Düğme imleci alanda bırakır ve Tab durağı değildir.

> shows the button that shows the text and hides it again, while the field is enabled. Without it the text stays as `textObfuscationMode` draws it: for a text that is never to be shown, and for a caller that shows it another way.
Alan etkinken, metni gösterip yeniden gizleyen düğmeyi gösterir. Düğme olmadan metin `textObfuscationMode`'un çizdiği gibi kalır: bu, hiç gösterilmeyecek bir metin ve metni başka bir yolla gösteren bir çağıran içindir.

> the most characters the user can enter, counted as `String.length` counts them. An edit that would pass the limit is turned down whole. Text set in code is not cut, and the user can still make it shorter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı: karakterler `String.length`'in saydığı gibi sayılır. Sınırı aşacak bir değişiklik bütünüyle geri çevrilir. Kodla verilen metin kesilmez ve kullanıcı onu yine kısaltabilir. Pozitif olmalıdır.

> shows `count/maxLength` under the box while `maxLength` is set.
`maxLength` verilmişken kutunun altında `count/maxLength` gösterir.

> how the text is drawn while it is hidden. `TextObfuscationMode.System` does as Android does: the last character typed shows for a moment where the system's own setting says so. `Hidden` shows nothing, and `RevealLastTyped` the last character for a moment whatever the setting.
Metnin gizliyken nasıl çizildiği. `TextObfuscationMode.System` Android'in yaptığını yapar: sistemin kendi ayarı öyle diyorsa son yazılan karakter bir an görünür. `Hidden` hiçbir şey göstermez, `RevealLastTyped` ise ayar ne derse desin son yazılan karakteri bir an gösterir.

> what is drawn in place of a hidden character.
Gizli bir karakterin yerine çizilen karakter.

> the keyboard's type, its capitals, its corrections and its action key. What these leave unset is a password's, the password keyboard and no corrections, so that naming an action does not bring back a keyboard that learns what is typed. `KeyboardType.NumberPassword` is a PIN's.
Klavyenin türü, büyük harfleri, düzeltmeleri ve eylem tuşu. Bunların söylemedikleri bir şifreninkidir: şifre klavyesi, düzeltme yok. Böylece bir eylem adlandırmak, yazılanı öğrenen bir klavyeyi geri getirmez. `KeyboardType.NumberPassword` bir PIN'inkidir.

> called for the keyboard's action key, for the action `keyboardOptions` names. A field that names none is given `ImeAction.Done` for it, since the default action never reaches a handler. Null keeps what Android does.
Klavyenin eylem tuşuna basılınca, `keyboardOptions`'ın adlandırdığı eylem için çağrılır. Hiçbir eylem adlandırmayan bir alana onun için `ImeAction.Done` verilir, çünkü varsayılan eylem hiçbir işleyiciye ulaşmaz. Null verilirse Android'in yaptığı kalır.

> what is done to the text as the user types it. With `maxLength`, it comes first and the limit applies to what it lets through.
Kullanıcı yazarken metne yapılan işlem. `maxLength` ile birlikte önce bu çalışır ve sınır onun geçirdiğine uygulanır.

> what the field holds, for Android's autofill to fill it in. Left out, the field holds `ContentType.Password`, as Foundation's secure field says for itself: `ContentType.NewPassword` is one that is being chosen.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye. Verilmezse alan `ContentType.Password` tutar, Foundation'ın güvenli alanının kendisi için söylediği gibi. `ContentType.NewPassword` ise seçilmekte olan bir şifredir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
Bu çağrının kendi renkleri, temanın rollerinin yerine: verilenler kullanılır, gerisi temanın renklerinde kalır. Devre dışı bir alanın, ne verilirse verilsin dolgusu yoktur ve alan temanın devre dışı yazı rengiyle çizilir.

> what a screen reader says for the field: its name where it has no `label`. A `placeholder` that says the same is then left to the eye.
Ekran okuyucunun alan için söylediği: `label` verilmeyen alanın adıdır. Aynı şeyi söyleyen bir `placeholder` o zaman yalnızca göze kalır, ekran okuyucuya okunmaz.

> the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri: odağı, üstündeki fare ve basışları. Null verilirse alan kendi kaynağını tutar.

> the field's automation key: the field is `FilledSecureTextField_<tagKey>`, its clear button `FilledSecureTextFieldClear_<tagKey>` and the button that shows its text `FilledSecureTextFieldReveal_<tagKey>`. The field reports that it took the focus, that it was cleared and that its text was shown or hidden, and never its text.
Alanın otomasyon anahtarı: alan `FilledSecureTextField_<tagKey>`, temizleme düğmesi `FilledSecureTextFieldClear_<tagKey>`, metnini gösteren düğme `FilledSecureTextFieldReveal_<tagKey>` diye etiketlenir. Alan odağı aldığını, temizlendiğini ve metninin gösterildiğini ya da gizlendiğini bildirir, metnini asla.

> A filled secure text field bound to a form's field: its text, its error and its name come from `field`.
Bir formun alanına bağlı dolgulu güvenli metin alanı: metni, hatası ve adı `field`'dan gelir.

> The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the field in code, such as a reset, replaces the text. When the focus leaves the field and its buttons, the field is marked touched and checked, which is when an error first shows. While the field is in error its message takes the place of `supportingText`. The field's id is the automation key, `FilledSecureTextField_<id>`, and the form can send the focus here when it is submitted with this field in error.
Form alanının değeri ile ekrandaki metin iki yönde de birbirini izler: yazmak form alanını değiştirir, form alanında kodla yapılan bir değişiklik de, örneğin bir sıfırlama, ekrandaki metni değiştirir. Odak metin alanından ve düğmelerinden çıkınca form alanı dokunulmuş sayılır ve denetlenir: bir hata ilk kez o zaman görünür. Alan hatadayken hatanın mesajı `supportingText`'in yerine geçer. Alanın kimliği otomasyon anahtarıdır: `FilledSecureTextField_<id>`. Form, bu alan hatadayken gönderilirse odağı buraya yollayabilir.

> the field the text field shows and changes.
Metin alanının gösterdiği ve değiştirdiği form alanı.

> the modifier of the whole field.
Alanın bütününün modifier'ı.

> given, the keyboard's action key submits the form through the button registered with it. An action of `Next` or `Previous` moves the focus as it always does. A field that names no action gets `ImeAction.Done`, since the default action never reaches a handler. An `onKeyboardAction` of the caller's own takes the place of the submit.
Verilirse klavyenin eylem tuşu formu, forma kayıtlı düğme üzerinden gönderir. `Next` ya da `Previous` eylemi odağı her zamanki gibi taşır. Eylem adlandırmayan bir alan `ImeAction.Done` alır, çünkü varsayılan eylem hiçbir işleyiciye ulaşmaz. Çağıranın kendi `onKeyboardAction`'ı gönderimin yerine geçer.

> whether the field can be typed into.
Alana yazılıp yazılamayacağı.

> whether the text can only be read.
Metnin salt okunur olup olmadığı.

> what the field is for, written inside the box: the field's name for a screen reader.
Alanın ne için olduğu. Kutunun içinde yazar ve ekran okuyucu için alanın adıdır.

> shown where the text goes while the field is empty and its label is out of the way.
Alan boşken ve etiketi yerinden çıkmışken yazının geleceği yerde gösterilir.

> help under the box, while the field has no error to show there.
Kutunun altındaki yardım metni: alanın orada gösterecek bir hatası olmadığı sürece.

> what stands before the label and the text.
Etiketin ve metnin önünde durur.

> shows a button that empties the field, while it can be typed into and is not empty.
Alana yazılabildiği ve alan boş olmadığı sürece, alanı boşaltan bir düğme gösterir.

> shows the button that shows the text and hides it again, while the field is enabled.
Alan etkinken, metni gösterip yeniden gizleyen düğmeyi gösterir.

> the most characters the user can enter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı. Pozitif olmalıdır.

> how the text is drawn while it is hidden.
Metnin gizliyken nasıl çizildiği.

> the keyboard's type, its capitals, its corrections and its action key. What these leave unset is a password's.
Klavyenin türü, büyük harfleri, düzeltmeleri ve eylem tuşu. Bunların söylemedikleri bir şifreninkidir.

> called for the keyboard's action key, in place of the form's submit.
Klavyenin eylem tuşuna basılınca, formun gönderimi yerine çağrılır.

> what is done to the text as the user types it.
Kullanıcı yazarken metne yapılan işlem.

> what the field holds, for Android's autofill to fill it in. Left out, it is `ContentType.Password`.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye. Verilmezse `ContentType.Password` olur.

> what a screen reader says for the field where it has no `label`.
`label` verilmeyen alan için ekran okuyucunun söylediği.

> the field's interactions, hoisted. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri. Null verilirse alan kendi kaynağını tutar.
