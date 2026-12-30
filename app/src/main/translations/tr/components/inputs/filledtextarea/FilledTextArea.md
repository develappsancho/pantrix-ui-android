# components/inputs/filledtextarea/FilledTextArea.kt

> A filled text input of several lines on a TextFieldState, with a floating label inside the box, that grows with its text and then scrolls, with a soft or hard character limit with its count, a submit on Ctrl and Enter, supporting and error text, icons, a clear button and form binding.
Bir TextFieldState üzerinde, etiketi kutunun içinde kayan, yazısıyla büyüyüp sonra kayan dolgulu ve çok satırlık bir yazı alanı: sayacıyla yumuşak ya da katı bir karakter sınırı, Ctrl ile Enter'da gönderme, yardım ve hata metni, ikonlar, temizle düğmesi ve form bağlantısıyla.

> filled textarea, multiline filled input, floating label textarea, comment box, long text
dolgulu çok satırlı alan, kayan etiket, yorum kutusu, mesaj kutusu, uzun yazı

> A filled text area: a field for text of several lines, a comment, a message or a note, on a filled box that grows with what is typed and then scrolls, with its label inside the box, and help or an error's message below it and a count of its characters.
Dolgulu metin kutusu: birkaç satırlık metin için bir alan; bir yorum, bir mesaj ya da bir not. Dolgulu kutusu yazıldıkça uzar, sonra kayar. Etiketi kutunun içindedir; altında yardım metni ya da bir hatanın mesajı ve karakterlerinin sayacıyla birlikte gelir.

> The label rests in the place of the first line while the field is empty and without the focus, and rises above the text as the field takes the focus or holds text, as a filled text field's does.
Etiket, alan boşken ve odakta değilken ilk satırın yerinde durur; alan odak alınca ya da metin tutunca, dolgulu metin alanınınki gibi metnin üstüne çıkar.

> The box is `minLines` lines tall while it is empty and grows a line at a time with its text, up to `maxLines`. Past them the text scrolls in the box, and a thin bar at the box's end shows how far.
Kutu boşken `minLines` satır yüksekliğindedir ve metniyle birlikte satır satır uzar, `maxLines`'a kadar. Onu geçince metin kutunun içinde kayar ve kutunun sonundaki ince bir çubuk ne kadar kaydığını gösterir.

> Enter starts a new line on every keyboard: a software keyboard always shows its key for one, and never an action in its place. A text that is sent takes `onSubmit`, which Ctrl and Enter call from a hardware keyboard; a screen gives it a button as well, since a software keyboard has no such keys. Tab moves the focus on, and does not type a tab, which would leave a keyboard no way forward out of the field.
Enter her klavyede yeni satır açar: ekran klavyesi her zaman yeni satır tuşunu gösterir, onun yerine hiçbir zaman bir eylem göstermez. Gönderilen bir metin `onSubmit` alır: donanım klavyesinde Ctrl ile Enter onu çağırır. Ekran klavyesinde bu tuşlar olmadığı için ekran ayrıca bir düğme de verir. Tab odağı ilerletir ve sekme yazmaz: yoksa klavyeyle alandan ileri çıkılamazdı.

> A `maxLength` is soft unless told otherwise: the text may pass it, and the count then says how far past it the text is, in words, with the border in the error's colour. A paste that does not fit is kept whole, for the user to cut where they choose. `TextLimit.Block` turns an edit past the limit down instead, as a text field's limit does.
Aksi söylenmedikçe `maxLength` yumuşaktır: metin onu geçebilir; sayaç o zaman metnin sınırı ne kadar geçtiğini sözle söyler ve kenarlık hata rengine döner. Sığmayan bir yapıştırma bütünüyle alınır, kullanıcı dilediği yerden kesebilsin diye. `TextLimit.Block` ise sınırı aşan değişikliği, metin alanının sınırı gibi geri çevirir.

> It is the box and the supporting text of `PantrixFilledTextField`, and takes that component's `style` and `colors`: a product that restyles its filled text fields restyles its filled text areas with them. It is built on a `TextFieldState`, and has an overload that takes a `value` and an `onValueChange`, and one for a form's field.
Kutusu ve yardım metni `PantrixFilledTextField`'ınkidir ve o bileşenin `style`'ını ve `colors`'ını alır: dolgulu metin alanlarının stilini değiştiren bir ürün, dolgulu metin kutularınınkini de onlarla değiştirir. Bir `TextFieldState` üstüne kuruludur; `value` ve `onValueChange` alan bir overload'u ve bir formun alanı için bir overload'u daha vardır.

> the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
Metin ve seçim. `rememberTextFieldState()` ile kurulur ve yazılan ondan okunur: metnin kullanıldığı yerde `state.text`, değiştikçe izlemek için `snapshotFlow { state.text.toString() }`.

> the modifier of the whole field: its box and what is under it. `fillMaxWidth()` makes the box as wide as its parent. A height is the whole field's as well, in place of its lines: the box fills what the supporting text leaves of it, and its text scrolls in it.
Alanın bütününün modifier'ı: kutusunun ve kutunun altındakilerin. `fillMaxWidth()` kutuyu üst öğesi kadar geniş yapar. Verilen yükseklik de alanın bütününündür ve satırlarının yerine geçer: kutu, yardım metninin bıraktığı yüksekliği doldurur ve metni içinde kayar.

> whether the field can be typed into. One that cannot takes no focus, is drawn in the disabled colours and says so.
Alana yazılıp yazılamayacağı. Yazılamayan alan odak almaz, devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> whether the text can only be read: it can still be focused, selected, copied and scrolled.
Metnin salt okunur olup olmadığı: alan yine odaklanır, metni seçilir, kopyalanır ve kaydırılır.

> what the field is for, inside the box: in the place of the first line while the field is empty and without the focus, and above the text otherwise. It is the field's name for a screen reader.
Alanın ne için olduğu, kutunun içinde: alan boşken ve odakta değilken ilk satırın yerinde, yoksa metnin üstünde. Ekran okuyucu için alanın adıdır.

> shown in the box while it is empty. It is no label: it goes as soon as the user types.
Kutu boşken içinde gösterilir. Etiket değildir: kullanıcı yazmaya başlar başlamaz kaybolur.

> help under the box, in a smaller type. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni, daha küçük bir yazıyla. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> whether the text is wrong: the outline, the supporting text and the caret turn to the danger role, and a screen reader is told. A text past a soft `maxLength` is drawn in error as well.
Metnin yanlış olup olmadığı: çerçeve, yardım metni ve imleç danger rolüne döner ve ekran okuyucuya bildirilir. Yumuşak bir `maxLength`'i geçen metin de hatalı çizilir.

> what stands before the text, at its first line, in the secondary text colour. A slot does not size what is put in it: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp())` is the style's size.
Metnin önünde, ilk satırının hizasında durur ve ikincil yazı rengindedir. Yuva içine konanı boyutlandırmaz: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp())` stilin boyutundadır.

> what stands after the text at its first line, and after the clear button.
Metnin arkasında, ilk satırının hizasında ve temizleme düğmesinden sonra durur.

> shows a button at the first line that empties the field, while the field can be typed into and is not empty. It leaves the caret in the field. It is no stop for Tab, and a screen reader still reaches it as a button.
Alana yazılabildiği ve alan boş olmadığı sürece, ilk satırın hizasında alanı boşaltan bir düğme gösterir. Düğme imleci alanda bırakır. Tab durağı değildir; ekran okuyucu ona yine de bir düğme olarak ulaşır.

> how many lines tall the box is at the least, while it is empty. At least one.
Kutunun boşken en az kaç satır yüksekliğinde olduğu. En az bir.

> how many lines tall the box grows to with its text before the text scrolls in it. No fewer than `minLines`: the two the same give a box that keeps its height.
Metin kutunun içinde kaymaya başlamadan önce kutunun metniyle kaç satıra kadar uzadığı. `minLines`'tan az olamaz: ikisi eşitse kutu yüksekliğini korur.

> the most characters the text should hold, counted as `String.length` counts them, so that an emoji can count as two. What an edit past it does is `overLimit`'s. It has to be positive.
Metnin tutması gereken en çok karakter sayısı: karakterler `String.length`'in saydığı gibi sayılır, bu yüzden bir emoji iki sayılabilir. Onu aşan bir değişikliğin ne olacağını `overLimit` söyler. Pozitif olmalıdır.

> what an edit past `maxLength` does: `TextLimit.Allow` takes it and shows that the text is too long, and `TextLimit.Block` turns it down whole.
`maxLength`'i aşan bir değişikliğin ne olacağı: `TextLimit.Allow` onu alır ve metnin çok uzun olduğunu gösterir, `TextLimit.Block` onu bütünüyle geri çevirir.

> shows the count under the box while `maxLength` is set: `120/500`, and past the limit how far past it, `12 over the limit`. A screen reader is told it once typing pauses, at the limit and past it.
`maxLength` verilmişken kutunun altında sayacı gösterir: `120/500`, sınırın ötesinde de ne kadar geçtiğini, `12 karakter fazla`. Ekran okuyucuya yazma durunca, sınırda ve sınırın ötesinde söylenir.

> called for Ctrl and Enter on a hardware keyboard, and for Meta and Enter where the keyboard has a Meta key: the text is sent. Null leaves the keys to the field. It is reported, and the text never is.
Donanım klavyesinde Ctrl ile Enter'a, Meta tuşu olan bir klavyede Meta ile Enter'a basılınca çağrılır: metin gönderilir. Null tuşları alana bırakır. Gönderme bildirilir, metin hiçbir zaman bildirilmez.

> the keyboard's type, its capitals and its corrections: a sentence starts with a capital unless told otherwise. The keyboard's action is always the new line, whatever is named here.
Klavyenin türü, büyük harfleri ve düzeltmeleri: aksi söylenmedikçe cümle büyük harfle başlar. Burada ne verilirse verilsin klavyenin eylemi her zaman yeni satırdır.

> what is done to the text as the user types it. With a `maxLength` that blocks, it comes first and the limit applies to what it lets through.
Kullanıcı yazarken metne ne yapıldığı. Aşılamayan bir `maxLength` ile önce bu çalışır ve sınır onun geçirdiğine uygulanır.

> how the text is shown, without changing it.
Metnin, değiştirilmeden nasıl gösterileceği.

> this call's own style, the filled text field's: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili, dolgulu metin alanınınki: kapsayan her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this call's own colours, the filled text field's, in place of the theme's roles: the ones it sets are used, and the rest stay the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
Bu çağrının kendi renkleri, dolgulu metin alanınınkiler, temanın rollerinin yerine: verdikleri kullanılır, gerisi temanınkiler olarak kalır. Devre dışı bir alan ne verilirse verilsin temanın devre dışı renkleriyle çizilir.

> what a screen reader says for the field: its name where it has no `label`. A `placeholder` that says the same is then left to the eye, so that the field is not named twice while it is empty.
Ekran okuyucunun alan için söylediği: `label`'ı olmayan alanın adı. Aynı şeyi söyleyen bir `placeholder` o zaman yalnızca göze bırakılır, alan boşken adı iki kez söylenmesin diye.

> the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri: odağı, üstündeki fare ve basışları. Bu null olduğunda alan kendi kaynağını tutar.

> the field's automation key: the field is `FilledTextArea_<tagKey>` and its clear button `FilledTextAreaClear_<tagKey>`. The field reports that it took the focus, that it was cleared and that it was submitted, and never its text.
Alanın otomasyon anahtarı: alan `FilledTextArea_<tagKey>`, temizleme düğmesi `FilledTextAreaClear_<tagKey>` olur. Alan odak aldığını, temizlendiğini ve gönderildiğini bildirir, metnini hiçbir zaman bildirmez.

> A filled text area whose text is a `String` its caller holds: `value` is what it shows, and `onValueChange` is asked for every change the user makes.
Metni, çağıranın tuttuğu bir `String` olan dolgulu metin kutusu: gösterdiği `value`'dur ve kullanıcının her değişikliği `onValueChange`'e sorulur.

> It looks, measures and behaves as the filled text area on a `TextFieldState` does, and underneath it is Foundation's text field of a value and a callback, with what that brings. The text the callback is given has to come back as `value` by the next frame, or the field shows the old text again and the caret jumps: keep the text in state that the callback writes at once, and take the `TextFieldState` overload when the text lives in a flow or is changed away from the screen. That text field does not tell how far its text is scrolled, so its box has no bar that shows it.
`TextFieldState` üstündeki dolgulu metin kutusu gibi görünür, ölçülür ve davranır; altında ise Foundation'ın bir değer ve bir geri çağrı alan metin alanı, getirdikleriyle birlikte vardır. Geri çağrıya verilen metin bir sonraki karede `value` olarak geri gelmelidir, yoksa alan eski metni yeniden gösterir ve imleç sıçrar: metni geri çağrının hemen yazdığı bir state'te tutun; metin bir akışta yaşıyorsa ya da ekranın dışında değişiyorsa `TextFieldState` overload'unu kullanın. Bu metin alanı metninin ne kadar kaydığını söylemez, bu yüzden kutusunda bunu gösteren bir çubuk yoktur.

> the text the field shows.
Alanın gösterdiği metin.

> asked for each change the user makes, with the whole new text, and by the clear button with an empty one.
Kullanıcının her değişikliği için yeni metnin bütünüyle, temizleme düğmesi için de boş bir metinle sorulur.

> the modifier of the whole field: its box and what is under it. A height is the whole field's, in place of its lines.
Alanın bütününün modifier'ı: kutusunun ve kutunun altındakilerin. Verilen yükseklik alanın bütününündür ve satırlarının yerine geçer.

> whether the text can only be read: it can still be focused, selected and copied.
Metnin salt okunur olup olmadığı: alan yine odaklanır, metni seçilir ve kopyalanır.

> shown in the box while it is empty, once the label has risen above it.
Kutu boşken, etiket metnin üstüne çıktığında içinde gösterilir.

> help under the box. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> what stands before the text, at its first line.
Metnin önünde, ilk satırının hizasında durur.

> shows a button at the first line that asks for an empty text, while the field can be typed into and is not empty. It leaves the caret in the field, and is no stop for Tab.
Alana yazılabildiği ve alan boş olmadığı sürece, ilk satırın hizasında boş bir metin isteyen bir düğme gösterir. Düğme imleci alanda bırakır ve Tab durağı değildir.

> how many lines tall the box is at the least. At least one.
Kutunun en az kaç satır yüksekliğinde olduğu. En az bir.

> how many lines tall the box grows to with its text before the text scrolls in it. No fewer than `minLines`.
Metin kutunun içinde kaymaya başlamadan önce kutunun metniyle kaç satıra kadar uzadığı. `minLines`'tan az olamaz.

> the most characters the text should hold, counted as `String.length` counts them. What an edit past it does is `overLimit`'s. It has to be positive.
Metnin tutması gereken en çok karakter sayısı, `String.length`'in saydığı gibi sayılır. Onu aşan bir değişikliğin ne olacağını `overLimit` söyler. Pozitif olmalıdır.

> what an edit past `maxLength` does: `TextLimit.Allow` asks for it and shows that the text is too long, and `TextLimit.Block` turns it down before `onValueChange` is asked.
`maxLength`'i aşan bir değişikliğin ne olacağı: `TextLimit.Allow` onu ister ve metnin çok uzun olduğunu gösterir, `TextLimit.Block` onu `onValueChange`'e sorulmadan geri çevirir.

> shows the count under the box while `maxLength` is set, and past the limit how far past it.
`maxLength` verilmişken kutunun altında sayacı, sınırın ötesinde de ne kadar geçtiğini gösterir.

> called for Ctrl and Enter on a hardware keyboard. Null leaves the keys to the field.
Donanım klavyesinde Ctrl ile Enter'a basılınca çağrılır. Null tuşları alana bırakır.

> the keyboard's type, its capitals and its corrections. The keyboard's action is always the new line, whatever is named here.
Klavyenin türü, büyük harfleri ve düzeltmeleri. Burada ne verilirse verilsin klavyenin eylemi her zaman yeni satırdır.

> this call's own style, the filled text field's: over every enclosing one and under the density.
Bu çağrının kendi stili, dolgulu metin alanınınki: kapsayan her stilin üstünde, yoğunluğun altında.

> this call's own colours, the filled text field's, in place of the theme's roles. A disabled field is drawn in the theme's disabled colours whatever is given.
Bu çağrının kendi renkleri, dolgulu metin alanınınkiler, temanın rollerinin yerine. Devre dışı bir alan ne verilirse verilsin temanın devre dışı renkleriyle çizilir.

> what a screen reader says for the field where it has no `label`.
`label`'ı olmayan alan için ekran okuyucunun söylediği.

> the field's interactions, hoisted. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri. Bu null olduğunda alan kendi kaynağını tutar.

> A filled text area bound to a form's field: its text, its error and its name come from `field`.
Bir formun alanına bağlı dolgulu metin kutusu: metni, hatası ve adı `field`'dan gelir.

> The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked, which is when an error first shows. While the field is in error its message takes the place of `supportingText`. A text past a soft `maxLength` puts the field in error as well, so that the form is not submitted with it: the message is `PantrixStrings.tooLong`, and the count says how far past the limit the text is. The field's id is the automation key, `FilledTextArea_<id>`, and the form can send the focus here when it is submitted with this field in error.
Alanın değeri ile ekrandaki metin iki yönde de uyumlu kalır: yazmak alanı değiştirir, kodla alanda yapılan bir değişiklik de, bir sıfırlama gibi, metnin yerine geçer. Odak ayrılınca alan dokunulmuş sayılır ve denetlenir; hata ilk kez o zaman görünür. Alan hatalıyken mesajı `supportingText`'in yerine geçer. Yumuşak bir `maxLength`'i geçen metin de alanı hataya düşürür, form onunla gönderilmesin diye: mesaj `PantrixStrings.tooLong`'dur, sayaç da metnin sınırı ne kadar geçtiğini söyler. Alanın id'si otomasyon anahtarıdır, `FilledTextArea_<id>`; form bu alan hatalıyken gönderilirse odağı buraya gönderebilir.

> the field the text area shows and changes.
Metin kutusunun gösterdiği ve değiştirdiği alan.

> the modifier of the whole field.
Alanın bütününün modifier'ı.

> given, Ctrl and Enter submit the form through the button registered with it: the form is checked, and then submitted or the focus sent to its first field in error. Enter alone starts a new line. An `onSubmit` of the caller's own takes the place of the form's submit.
Verilince Ctrl ile Enter formu ona kayıtlı düğme üzerinden gönderir: form denetlenir, sonra gönderilir ya da odak ilk hatalı alanına gönderilir. Enter tek başına yeni satır açar. Çağıranın kendi `onSubmit`'i formun gönderilmesinin yerine geçer.

> whether the field can be typed into. One that cannot leaves its limit out of the form's check: the field's own rules alone hold the form then.
alana yazılıp yazılamadığı. Yazılamayan bir alan, sınırını formun denetimine katmaz: formu o zaman yalnızca alanın kendi kuralları tutar.

> whether the text can only be read.
Metnin salt okunur olup olmadığı.

> what the field is for, inside the box: the field's name for a screen reader.
Alanın ne için olduğu, kutunun içinde: ekran okuyucu için alanın adıdır.

> help under the box, while the field has no error to show there.
Alanın orada gösterecek bir hatası yokken kutunun altındaki yardım metni.

> shows a button that empties the field, while it can be typed into and is not empty.
Alana yazılabildiği ve alan boş olmadığı sürece alanı boşaltan bir düğme gösterir.

> the most characters the text should hold. It has to be positive.
Metnin tutması gereken en çok karakter sayısı. Pozitif olmalıdır.

> what an edit past `maxLength` does: `TextLimit.Allow` takes it and puts the field in error, and `TextLimit.Block` turns it down whole.
`maxLength`'i aşan bir değişikliğin ne olacağı: `TextLimit.Allow` onu alır ve alanı hataya düşürür, `TextLimit.Block` onu bütünüyle geri çevirir.

> called for Ctrl and Enter on a hardware keyboard, in place of the form's submit.
Donanım klavyesinde Ctrl ile Enter'a basılınca, formun gönderilmesinin yerine çağrılır.

> what is done to the text as the user types it.
Kullanıcı yazarken metne ne yapıldığı.
