# components/inputs/filledautoresizetextfield/FilledAutoResizeTextField.kt

> A text input whose label is inside a filled box and whose text shrinks to fit the box and grows back as it is shortened, on one line or several, for an amount, a number or a note that is read whole, with supporting and error text, icons, a clear button, a character count and form binding.
Etiketi dolgulu bir kutunun içinde duran, yazısı kutuya sığmak için küçülüp kısaldıkça yeniden büyüyen bir yazı alanı; tek satırda ya da birkaçında, bütün okunan bir tutar, sayı ya da not için; yardım ve hata metni, ikonlar, temizle düğmesi, karakter sayacı ve form bağlantısıyla.

> autosize input, shrink to fit, amount input, floating label, filled input
otomatik boyutlu alan, sığdır, tutar alanı, kayan etiket, dolgulu alan

> A text field whose label is inside its box and whose text gets smaller to stay in view: an amount, a card's number, a short note, anything that is read whole, in the filled box of `PantrixFilledTextField`.
Etiketi kutusunun içinde duran ve yazısı görünür kalmak için küçülen metin alanı: bir tutar, bir kart numarası, kısa bir not, bütünü okunan her şey, `PantrixFilledTextField`'ın dolgulu kutusunda.

> The text is as large as its style says while it fits. A text too long for the box is set in a smaller size, as small as it takes to fit, and grows back as it is shortened. The box does not grow wider with its text: its width is its style's least or the one its caller gave it. At `minFontSize` the text stops shrinking and scrolls, as the text of any field does.
Yazı sığdığı sürece stilinin söylediği boyuttadır. Kutuya sığmayacak kadar uzun bir yazı, sığacak kadar küçük bir boyutta yazılır ve kısaldıkça yeniden büyür. Kutu yazısıyla birlikte genişlemez: eni stilindeki en az genişlik ya da çağıranın verdiği genişliktir. `minFontSize` boyutunda yazı küçülmeyi bırakır ve her alanın yazısı gibi kayar.

> The field holds one line unless told: a line that is fitted to the box's width, in a box that keeps its height. With `lineLimits` of several lines the text wraps, and the box grows with it from the least of its lines to the most, as a filled text field's does. From there the box keeps its height and the text is set smaller, its lines as much closer, so that all of it stays in the box.
Aksi söylenmedikçe alan tek satır tutar: boyu değişmeyen bir kutuda, kutunun enine sığdırılan bir satır. Birkaç satırlık bir `lineLimits` ile yazı satırlara bölünür ve kutu, dolgulu bir metin alanının kutusu gibi, en az satır sayısından en çoğuna kadar yazıyla birlikte uzar. Oradan sonra kutunun boyu değişmez, yazı küçülür ve satırları da aynı oranda sıklaşır: böylece yazının tamamı kutuda kalır.

> A height the field is given comes before its lines. The box fills what the supporting text leaves of it, and the text is fitted to that: it is set smaller where the height holds fewer lines than the field may take, and keeps its size for as many lines as a taller one holds. One line is set smaller in a box too low for it.
Alana verilen bir yükseklik satır sayısından önce gelir. Kutu, bu yükseklikten yardım metninin bıraktığını doldurur ve yazı buna sığdırılır: yükseklik alanın alabileceğinden az satır tutuyorsa yazı küçülür, daha çok satır tutuyorsa yazı o kadar satır boyunca boyutunu korur. Tek satır, kendisine alçak gelen bir kutuda küçülür.

> What is fitted is the text as it is shown: after an output transformation, and with what the keyboard is still composing. It is the text's size that changes, and nothing is drawn smaller than it is laid out: the caret, a selection and its handles are those of the size the text is in, and that size is what a test reads from the text's layout. The placeholder is set in the text's size, and in a smaller one where it is too long. A box whose size changes has its text fitted again a frame later. A text that is too long for its box when the field is first shown is drawn a frame later too, fitted, and is never seen in a size too large.
Sığdırılan, gösterildiği hâliyle yazıdır: çıkış dönüşümünden sonraki hâli, klavyenin o an yazmakta olduğuyla birlikte. Değişen yazının boyutudur ve hiçbir şey yerleştirildiğinden küçük çizilmez: imleç, seçim ve tutamaçları yazının o anki boyutundadır, bir testin yazının yerleşiminden okuduğu boyut da odur. Yer tutucu yazının boyutunda, uzunsa daha küçük bir boyutta yazılır. Boyutu değişen bir kutunun yazısı bir kare sonra yeniden sığdırılır. Alan ilk gösterildiğinde kutusuna sığmayacak kadar uzun olan bir yazı da bir kare sonra, sığdırılmış olarak çizilir ve hiçbir zaman fazla büyük bir boyutta görünmez.

> The label rests where the text will be, in the body's size whatever the text's own, and moves up to its own line above the text when the field takes the focus or holds a text. The box is filled and has no outline at rest, and is outlined with the focus and in error. It is that filled box around the text that `PantrixAutoResizeTextField` shrinks, and takes the filled text field's `style` and `colors`: the filled fields are restyled together, and the two fields that shrink their text can stand in for each other. It is built on a `TextFieldState`, and has an overload that takes a `value` and an `onValueChange`, and one for a form's field.
Etiket yazının geleceği yerde durur: yazının boyutu ne olursa olsun body boyutunda. Alan odağı aldığında ya da bir metin tuttuğunda yazının üstündeki kendi satırına çıkar. Kutu dinlenirken dolguludur ve çerçevesi yoktur, odakta ve hatada çerçevelenir. Bu alan, `PantrixAutoResizeTextField`'ın küçülttüğü yazının çevresindeki o dolgulu kutudur ve dolgulu metin alanının `style` ile `colors`'ını alır: dolgulu alanlar birlikte biçimlenir, yazısını küçülten iki alan da birbirinin yerine geçebilir. Bir `TextFieldState` üstüne kuruludur. Bir `value` ile bir `onValueChange` alan bir overload'u, bir de formun alanı için bir overload'u vardır.

> the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
Metin ve seçim. `rememberTextFieldState()` ile kurulur ve yazılan ondan okunur: metnin kullanıldığı yerde `state.text`, değiştikçe izlemek için `snapshotFlow { state.text.toString() }`.

> the modifier of the whole field: its box and what is under it. `fillMaxWidth()` makes the box as wide as its parent, and a height is one the text is fitted to as it is to the width.
Alanın bütününün modifier'ı: kutusunun ve kutunun altındakilerin. `fillMaxWidth()` kutuyu üst öğesi kadar geniş yapar. Bir yükseklik verilirse yazı, genişliğe sığdırıldığı gibi ona da sığdırılır.

> whether the field can be typed into. One that cannot takes no focus, is drawn without its fill in the disabled colours, and says so.
Alana yazılıp yazılamayacağı. Yazılamayan alan odak almaz, dolgusuz ve devre dışı renklerle çizilir, devre dışı olduğunu da söyler.

> whether the text can only be read: it can still be focused, selected and copied.
Metnin salt okunur olup olmadığı: alan yine odaklanır, metni seçilir ve kopyalanır.

> what the field is for, written inside the box: the field's name for a screen reader. Without one the text stands in the middle of the box, and the `placeholder` shows whenever the field is empty.
Alanın ne için olduğu. Kutunun içinde yazar ve ekran okuyucu için alanın adıdır. Etiket yoksa metin kutunun ortasında durur ve `placeholder` alan boş olduğu sürece görünür.

> shown where the text goes while the field is empty and its label is out of the way: while it has the focus, or always where it has no label. It is set in the text's style, without the weight a filled field adds to what is typed.
Alan boşken ve etiketi yerinden çıkmışken yazının geleceği yerde gösterilir: alan odaktayken, etiketi yoksa her zaman. Yazının stilinde yazılır, ama dolgulu bir alanın yazılana eklediği ağırlık olmadan.

> help under the box, in a smaller type. With `error` it is the message that says what to put right, which a screen reader announces as the error.
Kutunun altındaki yardım metni, daha küçük bir yazıyla. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır ve ekran okuyucu onu hata olarak duyurur.

> whether the text is wrong: the box is outlined in the danger role's colour, the supporting text and the caret turn to it, and a screen reader is told.
Metnin yanlış olup olmadığı: kutu danger rolünün rengiyle çerçevelenir, yardım metni ve imleç de o renge döner ve ekran okuyucuya bildirilir.

> what stands before the label and the text, in the secondary text colour. A slot does not size what is put in it: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp())` is the style's size.
Etiketin ve metnin önünde durur, ikincil yazı rengindedir. Yuva içine konanı boyutlandırmaz: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp())` stilin boyutundadır.

> what stands after the text, and after the clear button: a currency's sign after an amount.
Metnin ve temizleme düğmesinin arkasında durur: bir tutarın arkasındaki para birimi işareti gibi.

> shows a button that empties the field, while the field can be typed into and is not empty. It leaves the caret in the field, and is no stop for Tab.
Alana yazılabildiği ve alan boş olmadığı sürece, alanı boşaltan bir düğme gösterir. Düğme imleci alanda bırakır ve Tab durağı değildir.

> the most characters the user can enter, counted as `String.length` counts them. An edit that would pass the limit is turned down whole. Text set in code is not cut, and the user can still make it shorter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı: karakterler `String.length`'in saydığı gibi sayılır. Sınırı aşacak bir değişiklik bütünüyle geri çevrilir. Kodla verilen metin kesilmez ve kullanıcı onu yine kısaltabilir. Pozitif olmalıdır.

> shows `count/maxLength` under the box while `maxLength` is set.
`maxLength` verilmişken kutunun altında `count/maxLength` gösterir.

> the style of the text at its largest: a role of the theme's typography, such as `PantrixTheme.typography.title` for an amount. What it leaves unset is the body's in the medium weight, which is what a filled field's text is set in without it. A box too short for the style grows to hold its label and a line of it.
Yazının en büyük hâlinin stili: temanın bir yazı rolü, bir tutar için `PantrixTheme.typography.title` gibi. Boş bıraktıkları, orta ağırlıktaki body stilinden gelir: bu stil verilmediğinde dolgulu bir alanın yazısı da öyle yazılır. Stile göre kısa kalan kutu, etiketini ve o stilin bir satırını alacak kadar uzar.

> the smallest the text gets: a size in sp, or one in em, which is a share of the style's own. It is the theme's footnote size unless told. A text that does not fit at this size scrolls, and at the style's own size or above it the text never shrinks.
Yazının inebileceği en küçük boyut: sp olarak bir boyut, ya da stilin kendi boyutunun bir payı olan em olarak bir boyut. Verilmezse temanın footnote boyutudur. Bu boyutta da sığmayan yazı kayar. Bu boyut stilin kendi boyutunda ya da onun üstündeyse yazı hiç küçülmez.

> one line, or `TextFieldLineLimits.MultiLine`, in which the text wraps and Enter starts a new line. The box is as tall as its lines are at the text's largest size: it grows from `minHeightInLines` to `maxHeightInLines`, and past the most of them the text is set smaller. With no most lines the box grows with its text for as long as it may, and the text is set smaller only where the field is given a height. Tab moves the focus on from either.
Tek satır ya da `TextFieldLineLimits.MultiLine`: ikincisinde yazı satırlara bölünür ve Enter yeni satır açar. Kutu, yazının en büyük boyutunda satırları ne kadar yer tutuyorsa o kadar boyludur: `minHeightInLines` satırdan `maxHeightInLines` satıra kadar uzar, en çok satır sayısı geçilince yazı küçülür. En çok satır sayısı verilmemişse kutu, uzayabildiği sürece yazısıyla birlikte uzar ve yazı yalnızca alana bir yükseklik verildiğinde küçülür. İkisinde de Tab odağı ilerletir.

> the keyboard's type, its capitals, its corrections and its action key.
Klavyenin türü, büyük harfleri, düzeltmeleri ve eylem tuşu.

> called for the keyboard's action key, for the action `keyboardOptions` names. A field of one line that names none is given `ImeAction.Done` for it, since the default action never reaches a handler. Null keeps what Android does.
Klavyenin eylem tuşuna basılınca, `keyboardOptions`'ın adlandırdığı eylem için çağrılır. Hiçbir eylem adlandırmayan tek satırlık bir alana onun için `ImeAction.Done` verilir, çünkü varsayılan eylem hiçbir işleyiciye ulaşmaz. Null verilirse Android'in yaptığı kalır.

> what is done to the text as the user types it. With `maxLength`, it comes first and the limit applies to what it lets through.
Kullanıcı yazarken metne yapılan işlem. `maxLength` ile birlikte önce bu çalışır ve sınır onun geçirdiğine uygulanır.

> how the text is shown, without changing it: an amount's separators. The text is fitted as it is shown.
Metnin, değiştirilmeden nasıl gösterileceği: bir tutarın ayırıcıları gibi. Yazı gösterildiği hâliyle sığdırılır.

> what the field holds, for Android's autofill to fill it in: `ContentType.CreditCardNumber` and the like.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye: `ContentType.CreditCardNumber` ve benzerleri.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
Bu çağrının kendi renkleri, temanın rollerinin yerine: verilenler kullanılır, gerisi temanın renklerinde kalır. Devre dışı bir alanın, ne verilirse verilsin dolgusu yoktur ve alan temanın devre dışı yazı rengiyle çizilir.

> what a screen reader says for the field: its name where it has no `label`. A `placeholder` that says the same is then left to the eye.
Ekran okuyucunun alan için söylediği: `label` verilmeyen alanın adıdır. Aynı şeyi söyleyen bir `placeholder` o zaman yalnızca göze kalır, ekran okuyucuya okunmaz.

> the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri: odağı, üstündeki fare ve basışları. Null verilirse alan kendi kaynağını tutar.

> the field's automation key: the field is `FilledAutoResizeTextField_<tagKey>`, and its clear button `FilledAutoResizeTextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
Alanın otomasyon anahtarı: alan `FilledAutoResizeTextField_<tagKey>`, temizleme düğmesi `FilledAutoResizeTextFieldClear_<tagKey>` diye etiketlenir. Alan odağı aldığını ve temizlendiğini bildirir, metnini asla.

> A filled text field whose text shrinks to fit, and whose text is a `String` its caller holds: `value` is what it shows, and `onValueChange` is asked for every change the user makes.
Yazısı sığmak için küçülen ve metnini çağıranın bir `String` olarak tuttuğu dolgulu metin alanı: alan `value`'yu gösterir ve kullanıcının her değişikliğini `onValueChange`'e sorar.

> It looks, measures and shrinks its text as the field on a `TextFieldState` does, and underneath it is Foundation's text field of a value and a callback. The text the callback is given has to come back as `value` by the next frame, or the field shows the old text again and the caret jumps: keep the text in state that the callback writes at once, and take the `TextFieldState` overload when the text lives in a flow. What comes back may differ from what was asked for, which is how this overload filters: a change the callback does not take is not shown.
`TextFieldState` üstüne kurulu alan gibi görünür, ölçülür ve yazısını küçültür. Altında ise Foundation'ın bir değer ve bir geri çağrı alan metin alanı vardır. Geri çağrıya verilen metin bir sonraki kareye kadar `value` olarak geri dönmelidir, yoksa alan eski metni yeniden gösterir ve imleç sıçrar: metin, geri çağrının hemen yazdığı bir durumda tutulur, bir akışta yaşıyorsa da `TextFieldState` alan overload seçilir. Geri dönen metin sorulandan farklı olabilir. Bu overload böyle süzer: geri çağrının almadığı değişiklik gösterilmez.

> It speaks the vocabulary of the text field underneath: `singleLine`, `minLines` and `maxLines` for its lines.
Altındaki metin alanının sözcüklerini kullanır: satırları için `singleLine`, `minLines` ve `maxLines`.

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

> shown where the text goes while the field is empty and its label is out of the way, in the text's size.
Alan boşken ve etiketi yerinden çıkmışken yazının geleceği yerde, yazının boyutunda gösterilir.

> help under the box. With `error` it is the message that says what to put right.
Kutunun altındaki yardım metni. `error` ile birlikte neyin düzeltileceğini söyleyen mesajdır.

> whether the text is wrong: the box is outlined in the danger role's colour, and a screen reader is told.
Metnin yanlış olup olmadığı: kutu danger rolünün rengiyle çerçevelenir ve ekran okuyucuya bildirilir.

> what stands before the label and the text. A slot does not size what is put in it.
Etiketin ve metnin önünde durur. Yuva içine konanı boyutlandırmaz.

> what stands after the text, and after the clear button.
Metnin ve temizleme düğmesinin arkasında durur.

> shows a button that asks for an empty text, while the field can be typed into and is not empty.
Alana yazılabildiği ve alan boş olmadığı sürece, boş bir metin isteyen bir düğme gösterir.

> the most characters the user can enter. An edit that would pass the limit is turned down whole, before `onValueChange` is asked. A `value` over the limit is shown as it is, and the user can still make it shorter. It has to be positive.
Kullanıcının girebileceği en çok karakter sayısı. Sınırı aşacak bir değişiklik, `onValueChange`'e sorulmadan önce bütünüyle geri çevrilir. Sınırı aşan bir `value` olduğu gibi gösterilir ve kullanıcı onu yine kısaltabilir. Pozitif olmalıdır.

> the style of the text at its largest. What it leaves unset is the body's in the medium weight.
Yazının en büyük hâlinin stili. Boş bıraktıkları, orta ağırlıktaki body stilinden gelir.

> the smallest the text gets, in sp or in em: the theme's footnote size unless told. A text that does not fit at this size scrolls.
Yazının inebileceği en küçük boyut, sp ya da em olarak: verilmezse temanın footnote boyutudur. Bu boyutta da sığmayan yazı kayar.

> whether the field holds one line, which is fitted to the box's width. It does unless told. A line break in `value` is then shown as a space, and `value` keeps it.
Alanın tek satır tutup tutmadığı: tek satır kutunun enine sığdırılır. Aksi söylenmedikçe tek satır tutar. `value` içindeki bir satır sonu o zaman boşluk olarak gösterilir, `value` ise onu korur.

> the least lines the box is tall, in a field of several, counted at the text's largest size.
Birkaç satırlı bir alanda kutunun en az kaç satır boyunda olduğu: satırlar yazının en büyük boyutunda sayılır.

> the most lines the box grows to, in a field of several, before its text is set smaller.
Birkaç satırlı bir alanda kutunun, yazısı küçülmeden önce en çok kaç satıra kadar uzadığı.

> what the keyboard's action key does, for the action `keyboardOptions` names.
Klavyenin eylem tuşunun, `keyboardOptions`'ın adlandırdığı eylem için ne yaptığı.

> what the field holds, for Android's autofill to fill it in.
Alanın ne tuttuğunu söyler, Android'in otomatik doldurması alanı doldurabilsin diye.

> what a screen reader says for the field: its name where it has no `label`.
Ekran okuyucunun alan için söylediği: `label` verilmeyen alanın adıdır.

> the field's interactions, hoisted. It keeps a source of its own when this is null.
Alanın dışarı taşınan etkileşimleri. Null verilirse alan kendi kaynağını tutar.

> the field's automation key: the field is `FilledAutoResizeTextField_<tagKey>`, and its clear button `FilledAutoResizeTextFieldClear_<tagKey>`.
Alanın otomasyon anahtarı: alan `FilledAutoResizeTextField_<tagKey>`, temizleme düğmesi `FilledAutoResizeTextFieldClear_<tagKey>` diye etiketlenir.

> A filled text field whose text shrinks to fit, bound to a form's field: its text, its error and its name come from `field`.
Yazısı sığmak için küçülen, bir formun alanına bağlı dolgulu metin alanı: metni, hatası ve adı `field`'dan gelir.

> The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked, which is when an error first shows. While the field is in error its message takes the place of `supportingText`. The field's id is the automation key, `FilledAutoResizeTextField_<id>`, and the form can send the focus here when it is submitted with this field in error.
Form alanının değeri ile ekrandaki metin iki yönde de birbirini izler: yazmak form alanını değiştirir, form alanında kodla yapılan bir değişiklik de, örneğin bir sıfırlama, ekrandaki metnin yerine geçer. Odak ayrılınca alan dokunulmuş olarak işaretlenir ve denetlenir: bir hata ilk kez o zaman görünür. Alan hatadayken mesajı `supportingText`'in yerine geçer. Alanın kimliği otomasyon anahtarıdır: `FilledAutoResizeTextField_<id>`. Form bu alan hatadayken gönderilirse odağı buraya gönderebilir.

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

> the smallest the text gets, in sp or in em: the theme's footnote size unless told.
Yazının inebileceği en küçük boyut, sp ya da em olarak: verilmezse temanın footnote boyutudur.

> one line, or `TextFieldLineLimits.MultiLine`, whose text is set smaller past the most of its lines. Tab moves the focus on from either.
Tek satır ya da `TextFieldLineLimits.MultiLine`: ikincisinde yazı, en çok satır sayısı geçilince küçülür. İkisinde de Tab odağı ilerletir.

> called for the keyboard's action key, in place of the form's submit.
Klavyenin eylem tuşuna basılınca, formun gönderimi yerine çağrılır.

> what is done to the text as the user types it.
Kullanıcı yazarken metne yapılan işlem.

> how the text is shown, without changing it. The text is fitted as it is shown.
Metnin, değiştirilmeden nasıl gösterileceği. Yazı gösterildiği hâliyle sığdırılır.

> what a screen reader says for the field where it has no `label`.
`label` verilmeyen alan için ekran okuyucunun söylediği.
