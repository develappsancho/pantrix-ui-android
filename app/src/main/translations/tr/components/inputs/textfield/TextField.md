# components/inputs/textfield/TextField.kt

> A text input on a TextFieldState, of one line or several, with a label, a placeholder, supporting and error text, icons, a clear button, a character count and form binding.
Bir TextFieldState üzerinde, tek satırlık ya da çok satırlık bir yazı alanı: etiket, yer tutucu, yardım ve hata metni, ikonlar, temizle düğmesi, karakter sayacı ve form bağlantısıyla.

> input, edit text, text box, form field, entry, outlined input
yazı alanı, metin alanı, giriş alanı, form alanı, girdi, çerçeveli alan

> A text field: one line of text or several that the user types, under a label, with help or an error's message below it, icons at either end, a button that clears it and a count of its characters.
Metin alanı: kullanıcının yazdığı tek ya da birkaç satırlık metin. Üstünde bir etiket, altında yardım metni ya da bir hatanın mesajı, iki ucunda ikonlar, onu temizleyen bir düğme ve karakterlerinin sayacıyla birlikte gelir.

> It is built on a `TextFieldState` and not on a value and a callback. The state holds the text, the selection and what the keyboard is still composing together, so the keyboard is never handed a text that has moved on: that is what loses characters and makes the caret jump with some input methods. Code that keeps its text as a `String` has an overload that takes a `value` and an `onValueChange`, and a form's field has one of its own.
Bir değer ve bir geri çağrı üstüne değil, bir `TextFieldState` üstüne kuruludur. Durum metni, seçimi ve klavyenin o an yazmakta olduğunu birlikte tutar, bu yüzden klavyeye hiçbir zaman eskimiş bir metin verilmez: bazı klavyelerde harf kaybettiren ve imleci sıçratan budur. Metnini `String` olarak tutan kod için `value` ve `onValueChange` alan bir overload, bir formun alanı için de ayrı bir overload vardır.

> The label sits above the box and stays there. A label that never moves never covers the placeholder and stays readable while the user types. The whole field is one target: a press on the label puts the caret in the box.
Etiket kutunun üstünde durur ve orada kalır. Hiç yerinden oynamayan bir etiket yer tutucuyu hiç örtmez ve kullanıcı yazarken de okunur. Alanın bütünü tek bir hedeftir: etikete basmak imleci kutuya koyar.

> The border is what shows the focus, in the primary role's colour and thicker, however the focus came: a press shows it as much as Tab does. No ring is drawn around the box as well, which would read as a second border. Under a modal the field keeps the focus, to have it again when the modal closes, and is drawn at rest and without its caret: the modal is where the user is until then.
Odağı gösteren kenarlıktır: odak nasıl gelmiş olursa olsun primary rolünün renginde ve daha kalın çizilir. Basışla gelen odak da Tab ile gelen kadar gösterilir. Kutunun çevresine ayrıca bir halka çizilmez: ikinci bir kenarlık gibi görünürdü. Bir modalın altında alan odağı korur, modal kapanınca yeniden onda olsun diye. Bu sırada dinlenirken olduğu gibi ve imleçsiz çizilir: o zamana kadar kullanıcı modaldadır.

> Each paragraph takes its reading direction from its own first letter, so an e-mail address typed into an Arabic form reads `ada@` and not `@ada`. The text is aligned with the layout, so it stays on the label's side whatever script it is in.
Her paragraf okuma yönünü kendi ilk harfinden alır, bu yüzden Arapça bir forma yazılan e-posta adresi `ada@` diye okunur, `@ada` diye değil. Metin düzenin yönüne hizalanır, bu yüzden hangi alfabeyle yazılırsa yazılsın etiketin tarafında kalır.

> the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
Metin ve seçim. `rememberTextFieldState()` ile kurulur ve yazılan ondan okunur: metnin kullanıldığı yerde `state.text`, değiştikçe izlemek için `snapshotFlow { state.text.toString() }`.

> the modifier of the whole field: its label, its box and what is under it. `fillMaxWidth()` makes the box as wide as its parent. A height is the whole field's as well: the box fills what the label and the supporting text leave of it, with one line in its middle and several from its top, and a text too long for the box scrolls in it.
Alanın bütününün modifier'ı: etiketinin, kutusunun ve kutunun altındakilerin. `fillMaxWidth()` kutuyu üst öğesi kadar geniş yapar. Verilen yükseklik de alanın bütününündür: kutu, etiketin ve yardım metninin bıraktığı yüksekliği doldurur. Tek satır kutunun ortasında durur, birkaç satır üstünden başlar ve kutuya sığmayan metin içinde kayar.

> whether the field can be typed into. One that cannot takes no focus, is drawn in the disabled colours and says so.
Alana yazılıp yazılamayacağı. Yazılamayan alan odak almaz, devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> whether the text can only be read: it can still be focused, selected and copied.
Metnin salt okunur olup olmadığı: alan yine odaklanır, metni seçilir ve kopyalanır.

> what the field is for, written above the box: the field's name for a screen reader.
Alanın ne için olduğu. Kutunun üstünde yazar ve ekran okuyucu için alanın adıdır.

> shown in the box while it is empty. It is no label: it goes as soon as the user types.
Kutu boşken içinde gösterilir. Etiket değildir: kullanıcı yazmaya başlar başlamaz kaybolur.

> help under the box, in a smaller type. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni, daha küçük bir yazıyla. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> whether the text is wrong: the border, the label, the supporting text and the caret turn to the danger role, and a screen reader is told.
Metnin yanlış olup olmadığı: kenarlık, etiket, yardım metni ve imleç danger rolüne döner ve ekran okuyucuya bildirilir.

> what stands before the text, in the secondary text colour. A slot does not size what is put in it: `PantrixIcon(size = PantrixTheme.style(TextFieldStyle).iconSize.toDp())` is the style's size.
Metnin önünde durur ve ikincil yazı rengindedir. Yuva içine konanı boyutlandırmaz: `PantrixIcon(size = PantrixTheme.style(TextFieldStyle).iconSize.toDp())` stilin boyutundadır.

> what stands after the text, and after the clear button.
Metnin ve temizleme düğmesinin arkasında durur.

> shows a button that empties the field, while the field can be typed into and is not empty. It leaves the caret in the field. It is no stop for Tab, since a stop after every field doubles the presses through a form, and a screen reader still reaches it as a button.
Alana yazılabildiği ve alan boş olmadığı sürece, alanı boşaltan bir düğme gösterir. Düğme imleci alanda bırakır. Tab durağı değildir, çünkü her alandan sonra bir durak, bir formu geçmek için gereken basışı ikiye katlar. Ekran okuyucu ona yine de bir düğme olarak ulaşır.

> the most characters the user can enter, counted as `String.length` counts them, so that an emoji can count as two. An edit that would pass the limit is turned down whole: typing stops at the limit, and a paste that does not fit is not put in. Text set in code is not cut, and the user can still make it shorter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı: karakterler `String.length`'in saydığı gibi sayılır, bu yüzden bir emoji iki sayılabilir. Sınırı aşacak bir değişiklik bütünüyle geri çevrilir: yazı sınırda durur, sığmayan bir yapıştırma hiç alınmaz. Kodla verilen metin kesilmez ve kullanıcı onu yine kısaltabilir. Pozitif olmalıdır.

> shows `count/maxLength` under the box while `maxLength` is set.
`maxLength` verilmişken kutunun altında `count/maxLength` gösterir.

> one line, or `TextFieldLineLimits.MultiLine`, in which the box grows with its text and Enter starts a new line. Past its most lines the text scrolls, and a thin bar at the box's end shows how far. Its icons and its clear button stand at its first line. Tab moves the focus on from either: a field of several lines does not type a tab, which would leave a keyboard no way forward out of it.
Tek satır ya da `TextFieldLineLimits.MultiLine`: ikincisinde kutu metniyle birlikte uzar ve Enter yeni satır açar. En çok satırını geçince metin kayar ve kutunun sonundaki ince bir çubuk ne kadar kaydığını gösterir. İkonları ve temizleme düğmesi ilk satırının hizasında durur. İkisinde de Tab odağı ilerletir: birkaç satırlı bir alan sekme yazmaz, yoksa klavyeyle alandan ileri çıkılamazdı.

> the keyboard's type, its capitals, its corrections and its action key. A field of numbers takes `numberKeyboardOptions(imeAction)`. A field of several lines that names an action loses the key for a new line, since Android's keyboard shows the action in its place: such a field leaves the action unset, or is a `PantrixTextArea`.
Klavyenin türü, büyük harfleri, düzeltmeleri ve eylem tuşu. Bir sayı alanı `numberKeyboardOptions(imeAction)` alır. Bir eylem veren birkaç satırlı alan yeni satır tuşunu kaybeder, çünkü Android'in klavyesi onun yerine eylemi gösterir: böyle bir alan eylemi vermez ya da bir `PantrixTextArea`'dır.

> called for the keyboard's action key: the key a software keyboard shows for the action `keyboardOptions` names, and Enter on a hardware keyboard in a field of one line. A field of one line that names no action is given `ImeAction.Done` for it, since the default one never reaches a handler; a field of several lines calls it only for an action it names. Null keeps what Android does: `Next` moves the focus on, and `Done` closes the keyboard.
Klavyenin eylem tuşuna basılınca çağrılır: ekran klavyesinde `keyboardOptions`'ın adlandırdığı eylem için gösterilen tuş, donanım klavyesinde ise tek satırlı bir alandaki Enter. Hiçbir eylem adlandırmayan tek satırlık bir alana onun için `ImeAction.Done` verilir, çünkü varsayılan eylem hiçbir işleyiciye ulaşmaz; birkaç satırlık bir alan onu yalnızca adlandırdığı bir eylem için çağırır. Null verilirse Android'in yaptığı kalır: `Next` odağı ilerletir, `Done` klavyeyi kapatır.

> what is done to the text as the user types it. With `maxLength`, it comes first and the limit applies to what it lets through.
Kullanıcı yazarken metne yapılan işlem. `maxLength` ile birlikte önce bu çalışır ve sınır onun geçirdiğine uygulanır.

> how the text is shown, without changing it: a phone number's spaces.
Metnin, değiştirilmeden nasıl gösterileceği: bir telefon numarasının boşlukları gibi.

> what the field holds, for Android's autofill to fill it in: `ContentType.EmailAddress` and the like.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye: `ContentType.EmailAddress` ve benzerleri.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
Bu çağrının kendi renkleri, temanın rollerinin yerine: verilenler kullanılır, gerisi temanın renklerinde kalır. Devre dışı bir alan, ne verilirse verilsin temanın devre dışı renkleriyle çizilir.

> what a screen reader says for the field: its name where it has no `label`, as a search field has none. A `placeholder` that says the same is then left to the eye, so that the field is not named twice while it is empty.
Ekran okuyucunun alan için söylediği: bir arama alanı gibi `label` verilmeyen alanın adıdır. Aynı şeyi söyleyen bir `placeholder` o zaman yalnızca göze kalır: alan boşken adı iki kez söylenmesin diye.

> the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri: odağı, üstündeki fare ve basışları. Null verilirse alan kendi kaynağını tutar.

> whether the field may stay empty: the theme's word for it, `Optional`, stands at the end of the `label`, and a screen reader hears it after the label's words.
Alanın boş kalabilip kalamayacağı: temanın bunun için kelimesi, `Optional`, `label`'ın sonunda durur ve ekran okuyucu onu etiketin kelimelerinden sonra duyar.

> words that stand before the text in the box, in the placeholder's colour, as a site's address before a name: `pantrix.app/w/`. They are not part of the text, the user does not type them, and a screen reader hears them with it. A field of one line takes them; the text and its placeholder stand between them.
kutuda metnin önünde, yer tutucunun renginde duran sözler; bir addan önceki bir sitenin adresi gibi: `pantrix.app/w/`. Metnin parçası değildirler, kullanıcı onları yazmaz ve ekran okuyucu onları metinle birlikte duyar. Bunları tek satırlık bir alan alır; metin ve yer tutucusu ikisinin arasında durur.

> words that stand after the text in the box, in the placeholder's colour, as a unit after a number: `events`. They are not part of the text, as `prefix` is not.
kutuda metnin arkasında, yer tutucunun renginde duran sözler; bir sayıdan sonraki birim gibi: `events`. `prefix` gibi, metnin parçası değildirler.

> whether the field has to be filled: the theme's word for it, `Required`, stands at the end of the `label` in the place of the word for one that may stay empty, and a screen reader hears it after the label's words. It says so and checks nothing: a form's rule holds the field to it.
alanın doldurulması gerekip gerekmediği: temanın bunun için sözü, `Required`, boş kalabilen bir alanın sözünün yerinde `label`'ın sonunda durur ve ekran okuyucu onu etiketin sözlerinden sonra duyar. Yalnızca söyler, hiçbir şeyi denetlemez: alanı ona bir formun kuralı bağlar.

> the field's automation key: the field is `TextField_<tagKey>`, and its clear button `TextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
Alanın otomasyon anahtarı: alan `TextField_<tagKey>`, temizleme düğmesi `TextFieldClear_<tagKey>` diye etiketlenir. Alan odağı aldığını ve temizlendiğini bildirir, metnini asla.

> A text field whose text is a `String` its caller holds: `value` is what it shows, and `onValueChange` is asked for every change the user makes.
Metni, çağıranın tuttuğu bir `String` olan metin alanı: alan `value`'yu gösterir ve kullanıcının her değişikliğini `onValueChange`'e sorar.

> It looks and measures as the field on a `TextFieldState` does, and underneath it is Foundation's text field of a value and a callback, with what that brings. The text the callback is given has to come back as `value` by the next frame, or the field shows the old text again and the caret jumps: keep the text in state that the callback writes at once, and take the `TextFieldState` overload when the text lives in a flow or is changed away from the screen. What comes back may differ from what was asked for, which is how this overload filters: a change the callback does not take is not shown.
`TextFieldState` üstüne kurulu alan gibi görünür ve ölçülür. Altında ise Foundation'ın bir değer ve bir geri çağrı alan metin alanı vardır, getirdikleriyle birlikte. Geri çağrıya verilen metin bir sonraki kareye kadar `value` olarak geri dönmelidir, yoksa alan eski metni yeniden gösterir ve imleç sıçrar: metin, geri çağrının hemen yazdığı bir durumda tutulur. Metin bir akışta yaşıyorsa ya da ekranın dışında değiştiriliyorsa `TextFieldState` alan overload seçilir. Geri dönen metin sorulandan farklı olabilir. Bu overload böyle süzer: geri çağrının almadığı değişiklik gösterilmez.

> It speaks the vocabulary of the text field underneath: `singleLine`, `minLines` and `maxLines` for its lines, and `keyboardActions` for the keyboard's action key. It draws the text as it is: how the text is shown is the `TextFieldState` overload's `outputTransformation`, and a password is `PantrixSecureTextField`'s. It takes no input transformation: `onValueChange` is where a change is turned down or put right.
Altındaki metin alanının sözcüklerini kullanır: satırları için `singleLine`, `minLines` ve `maxLines`, klavyenin eylem tuşu için de `keyboardActions`. Metni olduğu gibi çizer: metnin nasıl gösterileceği `TextFieldState` alan aşırı yüklemenin `outputTransformation`'ıdır, şifre de `PantrixSecureTextField`'ındır. Giriş dönüşümü almaz: bir değişiklik `onValueChange` içinde geri çevrilir ya da düzeltilir.

> the text the field shows.
Alanın gösterdiği metin.

> asked for each change the user makes, with the whole new text, and by the clear button with an empty one.
Kullanıcının her değişikliğinde yeni metnin bütünüyle sorulur. Temizleme düğmesi de boş bir metinle sorar.

> the modifier of the whole field: its label, its box and what is under it.
Alanın bütününün modifier'ı: etiketinin, kutusunun ve kutunun altındakilerin.

> shown in the box while it is empty.
Kutu boşken içinde gösterilir.

> help under the box. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> what stands before the text. A slot does not size what is put in it.
Metnin önünde durur. Yuva içine konanı boyutlandırmaz.

> shows a button that asks for an empty text, while the field can be typed into and is not empty. It leaves the caret in the field, and is no stop for Tab.
Alana yazılabildiği ve alan boş olmadığı sürece, boş bir metin isteyen bir düğme gösterir. Düğme imleci alanda bırakır ve Tab durağı değildir.

> the most characters the user can enter, counted as `String.length` counts them. An edit that would pass the limit is turned down whole, before `onValueChange` is asked. A `value` over the limit is shown as it is, and the user can still make it shorter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı: karakterler `String.length`'in saydığı gibi sayılır. Sınırı aşacak bir değişiklik, `onValueChange`'e sorulmadan önce bütünüyle geri çevrilir. Sınırı aşan bir `value` olduğu gibi gösterilir ve kullanıcı onu yine kısaltabilir. Pozitif olmalıdır.

> whether the field holds one line, which scrolls sideways. It does unless told otherwise, as the `TextFieldState` overload does, where Foundation's own text field starts with several. A line break in `value` is then shown as a space, as that overload shows it, and `value` keeps it.
Alanın tek satır tutup tutmadığı: tek satır yana doğru kayar. Aksi söylenmedikçe tek satır tutar: `TextFieldState` alan overload da böyledir, Foundation'ın kendi metin alanı ise birkaç satırla başlar. `value` içindeki bir satır sonu o zaman, o overload'un gösterdiği gibi, boşluk olarak gösterilir, `value` ise onu korur.

> the least lines the box is tall, in a field of several.
Birkaç satırlı bir alanda kutunun en az kaç satır boyunda olduğu.

> the most lines the box grows to before its text scrolls, in a field of several.
Birkaç satırlı bir alanda kutunun, metni kaymadan önce en çok kaç satıra kadar uzadığı.

> the keyboard's type, its capitals, its corrections and its action key.
Klavyenin türü, büyük harfleri, düzeltmeleri ve eylem tuşu.

> what the keyboard's action key does, for the action `keyboardOptions` names. Without one for that action Android does what it does: `Next` moves the focus on, and `Done` closes the keyboard.
Klavyenin eylem tuşunun, `keyboardOptions`'ın adlandırdığı eylem için ne yaptığı. O eylem için bir şey verilmemişse Android kendi yaptığını yapar: `Next` odağı ilerletir, `Done` klavyeyi kapatır.

> what the field holds, for Android's autofill to fill it in: `ContentType.Password` and the like.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye: `ContentType.Password` ve benzerleri.

> what a screen reader says for the field: its name where it has no `label`. A `placeholder` that says the same is then left to the eye.
Ekran okuyucunun alan için söylediği: `label` verilmeyen alanın adıdır. Aynı şeyi söyleyen bir `placeholder` o zaman yalnızca göze kalır, ekran okuyucuya okunmaz.

> A text field bound to a form's field: its text, its error and its name come from `field`.
Bir formun alanına bağlı metin alanı: metni, hatası ve adı `field`'dan gelir.

> The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked, which is when an error first shows. While the field is in error its message takes the place of `supportingText`, rather than standing beside it. The field's id is the automation key, `TextField_<id>`, and the form can send the focus here when it is submitted with this field in error.
Form alanının değeri ile ekrandaki metin iki yönde de birbirini izler: yazmak form alanını değiştirir, form alanında kodla yapılan bir değişiklik de, örneğin bir sıfırlama, ekrandaki metni değiştirir. Odak metin alanından çıkınca form alanı dokunulmuş sayılır ve denetlenir: bir hata ilk kez o zaman görünür. Alan hatadayken hatanın mesajı `supportingText`'in yanında durmaz, onun yerine geçer. Alanın kimliği otomasyon anahtarıdır: `TextField_<id>`. Form, bu alan hatadayken gönderilirse odağı buraya yollayabilir.

> It is an overload of its own and not a parameter of the state's form, so that a state and a field cannot both be given.
Kendi başına bir overload'dur, durum alan overload'un bir parametresi değildir: böylece bir durum ile bir form alanı birlikte verilemez.

> the field the text field shows and changes.
Metin alanının gösterdiği ve değiştirdiği form alanı.

> the modifier of the whole field.
Alanın bütününün modifier'ı.

> given, the keyboard's action key submits the form through the button registered with it: the form is checked, and then submitted or the focus sent to its first field in error. An action of `Next` or `Previous` moves the focus as it always does. A field of one line that names no action gets `ImeAction.Done`, since the default action never reaches a handler and Enter would submit nothing. A field of several lines is left alone: there Enter starts a new line. An `onKeyboardAction` of the caller's own takes the place of the submit.
Verilirse klavyenin eylem tuşu formu, forma kayıtlı düğme üzerinden gönderir: form denetlenir, sonra ya gönderilir ya da odak formun hatalı ilk alanına yollanır. `Next` ya da `Previous` eylemi odağı her zamanki gibi taşır. Eylem adlandırmayan tek satırlı bir alan `ImeAction.Done` alır, çünkü varsayılan eylem hiçbir işleyiciye ulaşmaz ve Enter hiçbir şey göndermezdi. Birkaç satırlı bir alan olduğu gibi bırakılır: orada Enter yeni satır açar. Çağıranın kendi `onKeyboardAction`'ı gönderimin yerine geçer.

> whether the field can be typed into.
Alana yazılıp yazılamayacağı.

> whether the text can only be read.
Metnin salt okunur olup olmadığı.

> help under the box, while the field has no error to show there.
Kutunun altındaki yardım metni: alanın orada gösterecek bir hatası olmadığı sürece.

> what stands before the text.
Metnin önünde durur.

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

> how the text is shown, without changing it.
Metnin, değiştirilmeden nasıl gösterileceği.

> what the field holds, for Android's autofill to fill it in.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye.

> what a screen reader says for the field where it has no `label`.
`label` verilmeyen alan için ekran okuyucunun söylediği.

> the field's interactions, hoisted. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri. Null verilirse alan kendi kaynağını tutar.

> words that stand before the text in the box: `pantrix.app/w/`. They are not part of the text.
kutuda metnin önünde duran sözler: `pantrix.app/w/`. Metnin parçası değildirler.

> words that stand after the text in the box: `events`. They are not part of the text.
kutuda metnin arkasında duran sözler: `events`. Metnin parçası değildirler.
