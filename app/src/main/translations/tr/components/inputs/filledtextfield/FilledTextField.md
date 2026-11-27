# components/inputs/filledtextfield/FilledTextField.kt

> A text input whose label is inside a filled box and moves up when the field has the focus or a text, of one line or several, with supporting and error text, icons, a clear button, a character count and form binding.
Etiketi dolgulu bir kutunun içinde duran ve alan odağı ya da bir yazıyı alınca yukarı kayan bir yazı alanı; tek satırlık ya da çok satırlık, yardım ve hata metni, ikonlar, temizle düğmesi, karakter sayacı ve form bağlantısıyla.

> filled input, floating label, edit text, text box, form field
dolgulu alan, kayan etiket, yazı alanı, metin kutusu, form alanı

> A text field whose label is inside its box: the label rests where the text will be, and moves up to its own line above the text when the field takes the focus or holds a text.
Etiketi kutusunun içinde duran metin alanı: etiket yazının geleceği yerde durur, alan odağı aldığında ya da bir metin tuttuğunda yazının üstündeki kendi satırına çıkar.

> The box is filled and has no outline at rest. With the focus it is outlined in the primary role's colour, and in error in the danger role's, on the surface's colour both times: the outline is what shows the focus and the error, and a message under the box says what to put right. A box that cannot be typed into has no fill at all.
Kutu dinlenirken dolguludur ve çerçevesi yoktur. Odakta primary rolünün rengiyle, hatada danger rolünün rengiyle çerçevelenir, ikisinde de yüzey renginin üstünde: odağı ve hatayı gösteren çerçevedir, neyin düzeltileceğini de kutunun altındaki bir mesaj söyler. Yazılamayan bir kutunun hiç dolgusu yoktur.

> It holds one line, or several in a box that scrolls its text and shows how far with a bar at its end.
Tek satır ya da birkaç satır tutar. Birkaç satırlı kutu metnini kaydırır ve ne kadar kaydığını sonundaki bir çubukla gösterir.

> It is the text field `PantrixTextField` is underneath, with another decoration around the text, and takes what that one takes: the two can stand in for each other. It is built on a `TextFieldState`, and has an overload that takes a `value` and an `onValueChange`, and one for a form's field.
Altındaki metin alanı `PantrixTextField`'ınkidir, metnin çevresindeki çizim başkadır. Onun aldıklarını alır: ikisi birbirinin yerine geçebilir. Bir `TextFieldState` üstüne kuruludur. Bir `value` ile bir `onValueChange` alan bir overload'u, bir de formun alanı için bir overload'u vardır.

> the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
Metin ve seçim. `rememberTextFieldState()` ile kurulur ve yazılan ondan okunur: metnin kullanıldığı yerde `state.text`, değiştikçe izlemek için `snapshotFlow { state.text.toString() }`.

> the modifier of the whole field: its box and what is under it. `fillMaxWidth()` makes the box as wide as its parent. A height is the whole field's as well: the box fills what the supporting text leaves of it, with one line in its middle and several from its top, and a text too long for the box scrolls in it.
Alanın bütününün modifier'ı: kutusunun ve kutunun altındakilerin. `fillMaxWidth()` kutuyu üst öğesi kadar geniş yapar. Verilen yükseklik de alanın bütününündür: kutu, yardım metninin bıraktığı yüksekliği doldurur. Tek satır kutunun ortasında durur, birkaç satır üstünden başlar ve kutuya sığmayan metin içinde kayar.

> whether the field can be typed into. One that cannot takes no focus, is drawn without its fill in the disabled colours, and says so.
Alana yazılıp yazılamayacağı. Yazılamayan alan odak almaz, dolgusuz ve devre dışı renklerle çizilir, devre dışı olduğunu da söyler.

> whether the text can only be read: it can still be focused, selected and copied.
Metnin salt okunur olup olmadığı: alan yine odaklanır, metni seçilir ve kopyalanır.

> what the field is for, written inside the box: the field's name for a screen reader. Without one the text stands in the middle of the box, and the `placeholder` shows whenever the field is empty.
Alanın ne için olduğu. Kutunun içinde yazar ve ekran okuyucu için alanın adıdır. Etiket yoksa metin kutunun ortasında durur ve `placeholder` alan boş olduğu sürece görünür.

> shown where the text goes while the field is empty and its label is out of the way: while it has the focus, or always where it has no label.
Alan boşken ve etiketi yerinden çıkmışken yazının geleceği yerde gösterilir: alan odaktayken, etiketi yoksa her zaman.

> help under the box, in a smaller type. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni, daha küçük bir yazıyla. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> whether the text is wrong: the box is outlined in the danger role's colour, the supporting text and the caret turn to it, and a screen reader is told.
Metnin yanlış olup olmadığı: kutu danger rolünün rengiyle çerçevelenir, yardım metni ve imleç de o renge döner ve ekran okuyucuya bildirilir.

> what stands before the label and the text, in the secondary text colour. A slot does not size what is put in it: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize)` is the style's size.
Etiketin ve metnin önünde durur, ikincil yazı rengindedir. Yuva içine konanı boyutlandırmaz: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize)` stilin boyutundadır.

> what stands after the text, and after the clear button.
Metnin ve temizleme düğmesinin arkasında durur.

> shows a button that empties the field, while the field can be typed into and is not empty. It leaves the caret in the field, and is no stop for Tab.
Alana yazılabildiği ve alan boş olmadığı sürece, alanı boşaltan bir düğme gösterir. Düğme imleci alanda bırakır ve Tab durağı değildir.

> the most characters the user can enter, counted as `String.length` counts them. An edit that would pass the limit is turned down whole. Text set in code is not cut, and the user can still make it shorter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı: karakterler `String.length`'in saydığı gibi sayılır. Sınırı aşacak bir değişiklik bütünüyle geri çevrilir. Kodla verilen metin kesilmez ve kullanıcı onu yine kısaltabilir. Pozitif olmalıdır.

> shows `count/maxLength` under the box while `maxLength` is set.
`maxLength` verilmişken kutunun altında `count/maxLength` gösterir.

> one line, or `TextFieldLineLimits.MultiLine`: the box is as tall as its least lines, grows to its most, and scrolls from there. Tab moves the focus on from either.
Tek satır ya da `TextFieldLineLimits.MultiLine`: kutu en az satır sayısı kadar boyludur, en çok satır sayısına kadar uzar ve oradan sonra metnini kaydırır. İkisinde de Tab odağı ilerletir.

> the keyboard's type, its capitals, its corrections and its action key.
Klavyenin türü, büyük harfleri, düzeltmeleri ve eylem tuşu.

> called for the keyboard's action key, for the action `keyboardOptions` names. A field of one line that names none is given `ImeAction.Done` for it, since the default action never reaches a handler. Null keeps what Android does.
Klavyenin eylem tuşuna basılınca, `keyboardOptions`'ın adlandırdığı eylem için çağrılır. Hiçbir eylem adlandırmayan tek satırlık bir alana onun için `ImeAction.Done` verilir, çünkü varsayılan eylem hiçbir işleyiciye ulaşmaz. Null verilirse Android'in yaptığı kalır.

> what is done to the text as the user types it. With `maxLength`, it comes first and the limit applies to what it lets through.
Kullanıcı yazarken metne yapılan işlem. `maxLength` ile birlikte önce bu çalışır ve sınır onun geçirdiğine uygulanır.

> how the text is shown, without changing it.
Metnin, değiştirilmeden nasıl gösterileceği.

> what the field holds, for Android's autofill to fill it in: `ContentType.EmailAddress` and the like.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye: `ContentType.EmailAddress` ve benzerleri.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
Bu çağrının kendi renkleri, temanın rollerinin yerine: verilenler kullanılır, gerisi temanın renklerinde kalır. Devre dışı bir alanın, ne verilirse verilsin dolgusu yoktur ve alan temanın devre dışı yazı rengiyle çizilir.

> what a screen reader says for the field: its name where it has no `label`. A `placeholder` that says the same is then left to the eye.
Ekran okuyucunun alan için söylediği: `label` verilmeyen alanın adıdır. Aynı şeyi söyleyen bir `placeholder` o zaman yalnızca göze kalır, ekran okuyucuya okunmaz.

> the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri: odağı, üstündeki fare ve basışları. Null verilirse alan kendi kaynağını tutar.

> the field's automation key: the field is `FilledTextField_<tagKey>`, and its clear button `FilledTextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
Alanın otomasyon anahtarı: alan `FilledTextField_<tagKey>`, temizleme düğmesi `FilledTextFieldClear_<tagKey>` diye etiketlenir. Alan odağı aldığını ve temizlendiğini bildirir, metnini asla.

> A filled text field whose text is a `String` its caller holds: `value` is what it shows, and `onValueChange` is asked for every change the user makes.
Metni, çağıranın tuttuğu bir `String` olan dolgulu metin alanı: alan `value`'yu gösterir ve kullanıcının her değişikliğini `onValueChange`'e sorar.

> It looks and measures as the field on a `TextFieldState` does, and underneath it is Foundation's text field of a value and a callback, with what that brings. The text the callback is given has to come back as `value` by the next frame, or the field shows the old text again and the caret jumps: keep the text in state that the callback writes at once, and take the `TextFieldState` overload when the text lives in a flow or is changed away from the screen. What comes back may differ from what was asked for, which is how this overload filters: a change the callback does not take is not shown.
`TextFieldState` üstüne kurulu alan gibi görünür ve ölçülür. Altında ise Foundation'ın bir değer ve bir geri çağrı alan metin alanı vardır, getirdikleriyle birlikte. Geri çağrıya verilen metin bir sonraki kareye kadar `value` olarak geri dönmelidir, yoksa alan eski metni yeniden gösterir ve imleç sıçrar: metin, geri çağrının hemen yazdığı bir durumda tutulur. Metin bir akışta yaşıyorsa ya da ekranın dışında değiştiriliyorsa `TextFieldState` alan overload seçilir. Geri dönen metin sorulandan farklı olabilir. Bu overload böyle süzer: geri çağrının almadığı değişiklik gösterilmez.

> It speaks the vocabulary of the text field underneath: `singleLine`, `minLines` and `maxLines` for its lines, `keyboardActions` for the keyboard's action key, and `visualTransformation` for how the text is shown, a password's dots among them. That text field does not tell how far its text is scrolled, so a box of several lines has no bar here.
Altındaki metin alanının sözcüklerini kullanır: satırları için `singleLine`, `minLines` ve `maxLines`, klavyenin eylem tuşu için `keyboardActions`, metnin nasıl gösterildiği için de `visualTransformation`. Bir şifrenin noktaları da bu gösterimlerden biridir. O metin alanı metninin ne kadar kaydığını söylemez, bu yüzden birkaç satırlı bir kutunun burada çubuğu yoktur.

> the text the field shows.
Alanın gösterdiği metin.

> asked for each change the user makes, with the whole new text, and by the clear button with an empty one.
Kullanıcının her değişikliğinde yeni metnin bütünüyle sorulur. Temizleme düğmesi de boş bir metinle sorar.

> the modifier of the whole field: its box and what is under it.
Alanın bütününün modifier'ı: kutusunun ve kutunun altındakilerin.

> whether the field can be typed into.
Alana yazılıp yazılamayacağı.

> what the field is for, written inside the box: the field's name for a screen reader.
Alanın ne için olduğu. Kutunun içinde yazar ve ekran okuyucu için alanın adıdır.

> shown where the text goes while the field is empty and its label is out of the way.
Alan boşken ve etiketi yerinden çıkmışken yazının geleceği yerde gösterilir.

> help under the box. With `error` it is the message that says what to put right.
Kutunun altındaki yardım metni. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır.

> whether the text is wrong: the box is outlined in the danger role's colour, and a screen reader is told.
Metnin yanlış olup olmadığı: kutu danger rolünün rengiyle çerçevelenir ve ekran okuyucuya bildirilir.

> what stands before the label and the text. A slot does not size what is put in it.
Etiketin ve metnin önünde durur. Yuva içine konanı boyutlandırmaz.

> shows a button that asks for an empty text, while the field can be typed into and is not empty.
Alana yazılabildiği ve alan boş olmadığı sürece, boş bir metin isteyen bir düğme gösterir.

> the most characters the user can enter. An edit that would pass the limit is turned down whole, before `onValueChange` is asked. A `value` over the limit is shown as it is, and the user can still make it shorter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı. Sınırı aşacak bir değişiklik, `onValueChange`'e sorulmadan önce bütünüyle geri çevrilir. Sınırı aşan bir `value` olduğu gibi gösterilir ve kullanıcı onu yine kısaltabilir. Pozitif olmalıdır.

> whether the field holds one line, which scrolls sideways. It does unless told otherwise. A line break in `value` is then shown as a space, and `value` keeps it.
Alanın tek satır tutup tutmadığı: tek satır yana doğru kayar. Aksi söylenmedikçe tek satır tutar. `value` içindeki bir satır sonu o zaman boşluk olarak gösterilir, `value` ise onu korur.

> the least lines the box is tall, in a field of several.
Birkaç satırlı bir alanda kutunun en az kaç satır boyunda olduğu.

> the most lines the box grows to before its text scrolls, in a field of several.
Birkaç satırlı bir alanda kutunun, metni kaymadan önce en çok kaç satıra kadar uzadığı.

> what the keyboard's action key does, for the action `keyboardOptions` names.
Klavyenin eylem tuşunun, `keyboardOptions`'ın adlandırdığı eylem için ne yaptığı.

> how the text is shown, without changing it: `PasswordVisualTransformation()` draws a dot for each character.
Metnin, değiştirilmeden nasıl gösterileceği: `PasswordVisualTransformation()` her karakter için bir nokta çizer.

> what the field holds, for Android's autofill to fill it in.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye.

> what a screen reader says for the field: its name where it has no `label`.
Ekran okuyucunun alan için söylediği: `label` verilmeyen alanın adıdır.

> the field's interactions, hoisted. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri. Null verilirse alan kendi kaynağını tutar.

> the field's automation key: the field is `FilledTextField_<tagKey>`, and its clear button `FilledTextFieldClear_<tagKey>`.
Alanın otomasyon anahtarı: alan `FilledTextField_<tagKey>`, temizleme düğmesi `FilledTextFieldClear_<tagKey>` diye etiketlenir.

> A filled text field bound to a form's field: its text, its error and its name come from `field`.
Bir formun alanına bağlı dolgulu metin alanı: metni, hatası ve adı `field`'dan gelir.

> The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked, which is when an error first shows. While the field is in error its message takes the place of `supportingText`. The field's id is the automation key, `FilledTextField_<id>`, and the form can send the focus here when it is submitted with this field in error.
Form alanının değeri ile ekrandaki metin iki yönde de birbirini izler: yazmak form alanını değiştirir, form alanında kodla yapılan bir değişiklik de, örneğin bir sıfırlama, ekrandaki metni değiştirir. Odak metin alanından çıkınca form alanı dokunulmuş sayılır ve denetlenir: bir hata ilk kez o zaman görünür. Alan hatadayken hatanın mesajı `supportingText`'in yerine geçer. Alanın kimliği otomasyon anahtarıdır: `FilledTextField_<id>`. Form, bu alan hatadayken gönderilirse odağı buraya yollayabilir.

> the field the text field shows and changes.
Metin alanının gösterdiği ve değiştirdiği form alanı.

> the modifier of the whole field.
Alanın bütününün modifier'ı.

> given, the keyboard's action key submits the form through the button registered with it. An action of `Next` or `Previous` moves the focus as it always does. A field of one line that names no action gets `ImeAction.Done`, since the default action never reaches a handler. A field of several lines is left alone: there Enter starts a new line. An `onKeyboardAction` of the caller's own takes the place of the submit.
Verilirse klavyenin eylem tuşu formu, forma kayıtlı düğme üzerinden gönderir. `Next` ya da `Previous` eylemi odağı her zamanki gibi taşır. Eylem adlandırmayan tek satırlı bir alan `ImeAction.Done` alır, çünkü varsayılan eylem hiçbir işleyiciye ulaşmaz. Birkaç satırlı bir alan olduğu gibi bırakılır: orada Enter yeni satır açar. Çağıranın kendi `onKeyboardAction`'ı gönderimin yerine geçer.

> whether the text can only be read.
Metnin salt okunur olup olmadığı.

> help under the box, while the field has no error to show there.
Kutunun altındaki yardım metni: alanın orada gösterecek bir hatası olmadığı sürece.

> what stands before the label and the text.
Etiketin ve metnin önünde durur.

> shows a button that empties the field, while it can be typed into and is not empty.
Alana yazılabildiği ve alan boş olmadığı sürece, alanı boşaltan bir düğme gösterir.

> the most characters the user can enter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı. Pozitif olmalıdır.

> one line, or `TextFieldLineLimits.MultiLine`. Tab moves the focus on from either.
Tek satır ya da `TextFieldLineLimits.MultiLine`. İkisinde de Tab odağı ilerletir.

> called for the keyboard's action key, in place of the form's submit.
Klavyenin eylem tuşuna basılınca, formun gönderimi yerine çağrılır.

> what is done to the text as the user types it.
Kullanıcı yazarken metne yapılan işlem.

> what a screen reader says for the field where it has no `label`.
`label` verilmeyen alan için ekran okuyucunun söylediği.
