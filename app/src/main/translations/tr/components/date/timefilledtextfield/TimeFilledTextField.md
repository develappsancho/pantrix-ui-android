# components/date/timefilledtextfield/TimeFilledTextField.kt

> A filled text field for a time of day, typed in digits or chosen from a time picker its button opens, with its own errors for a time it does not take.
Günün bir saati için dolgulu yazı alanı: rakamlarla yazılır ya da düğmesinin açtığı saat seçiciden seçilir; almadığı bir saat için kendi hataları vardır.

> time input, filled time field, masked time, floating label
saat alanı, dolgulu saat alanı, maskeli saat, kayan etiket

> A filled text field for a time of day: the time is typed in digits, or chosen from a time picker that a button at the box's end opens. It is `PantrixTimeTextField` in a filled box.
Günün bir saati için dolu bir metin alanı: saat rakamlarla yazılır ya da kutunun sonundaki bir düğmenin açtığı bir saat seçiciden seçilir. Dolu bir kutudaki `PantrixTimeTextField`'dır.

> It is drawn as `PantrixFilledTextField` is, the label inside the box where it rests in the text's place while the field is empty and without the focus, and the pattern shows once the label has moved up. It takes digits alone, four at most: the colon comes in by itself once the hour is whole, so `1430` shows as `14:30`, and a first digit that cannot start an hour is an hour of one digit, so `930` shows as `09:30`. The keyboard shown is one of digits. While the box is empty it shows the pattern, `SS:DD` in Turkish and `HH:MM` in English, which a screen reader is told as the order of the parts. A time pasted written out is read as it is written: `14:30`, `14.30`, `1430`, or `2:30 PM` with a half of the day; a second written after the minute is let go.
`PantrixFilledTextField` gibi çizilir: etiket kutunun içindedir, alan boş ve odaksızken yazının yerinde durur, etiket yukarı çıkınca düzen görünür. Yalnız rakam alır, en çok dört: saat tamamlanınca iki nokta kendiliğinden gelir, `1430` `14:30` görünür; saatin başı olamayan bir ilk rakam tek haneli bir saattir, `930` `09:30` görünür. Rakam klavyesi açılır. Kutu boşken düzeni gösterir, Türkçede `SS:DD`, İngilizcede `HH:MM`; ekran okuyucuya bu parçaların sırası olarak söylenir. Yazılmış olarak yapıştırılan bir saat yazıldığı gibi okunur: `14:30`, `14.30`, `1430` ya da günün yarısıyla `2:30 PM`; dakikadan sonra yazılan saniye bırakılır.

> By a clock of twelve hours, `is24Hour` false, the hours are typed 01 to 12 and the half of the day stands in the box beside them, as a button: a press on it, or Space while it holds the focus, turns it, and A and P typed in the field set it.
12 saatlik bir saatte, `is24Hour` false iken, saatler 01–12 yazılır ve günün yarısı kutuda onların yanında bir düğme olarak durur: ona basmak ya da odaktayken Boşluk onu çevirir, alana yazılan A ve P de onu belirler.

> `onValueChange` is told the time the field holds each time it changes: a whole time the field takes, as it is typed or chosen, and null while the field is empty, half typed, or holds digits that make no time or a time it does not take. The field keeps what is typed itself, so a half-typed time stays on the screen while `value` is null. A `value` that is a time other than the field's is written in, and a null `value` empties a field that holds a time. A `value`'s second is kept while its hour and minute are not typed over; a time typed has none.
`onValueChange`'e alanın tuttuğu saat her değiştiğinde söylenir: yazıldıkça ya da seçildikçe alanın aldığı tam bir saat; alan boşken, yarım yazılmışken ya da saat olmayan ya da alanın almadığı bir saati tutan rakamlar varken null. Alan yazılanı kendisi tutar, böylece `value` null iken yarım yazılmış bir saat ekranda kalır. Alanınkinden başka bir saat olan `value` alana yazılır, null bir `value` saat tutan bir alanı boşaltır. Bir `value`'nin saniyesi, saati ve dakikası yeniden yazılmadıkça korunur; yazılan bir saatin saniyesi yoktur.

> The field writes its own error under the box where what is typed is wrong: digits that make no whole time, once the user has left the field; a time the clock has not, 25 o'clock; and a time before `minTime` or after `maxTime`. An `error` of the caller's comes first, its `supportingText` the message.
Alan, yazılan yanlış olduğunda kendi hatasını kutunun altına yazar: kullanıcı alandan çıkınca tam bir saat etmeyen rakamlar; saatte olmayan bir saat, 25:00; ve `minTime`'dan önce ya da `maxTime`'dan sonra bir saat. Çağıranın `error`'u önce gelir; mesajı `supportingText`'tir.

> The picker opens by its button, by Alt and ↓, and in a `readOnly` field by a press on the box, by Enter or by Space too: a read-only field takes a time from the picker alone. It opens in what `presentation` says. A value pressed in it is the field's at once and leaves it open, so that the minute can be chosen after the hour; Enter on a value, Escape and a press outside close it. Opened by the keyboard, the focus goes to its chosen hour, or to the hour it is now, and comes back to the field as it closes.
Seçici düğmesiyle, Alt ve ↓ ile, `readOnly` bir alanda kutuya basınca, Enter ya da Boşluk ile de açılır: salt okunur bir alan saati yalnız seçiciden alır. `presentation`'ın söylediğinde açılır. Ona basılan bir değer hemen alanındır ve seçiciyi açık bırakır, böylece saatten sonra dakika seçilebilir; bir değerde Enter, Escape ve dışarı basmak onu kapatır. Klavyeyle açılınca odak seçili saatine, yoksa şimdiki saate gider ve kapanınca alana döner.

> `IllegalArgumentException` where `minuteStep` is not one of 1 to 60.
`IllegalArgumentException`, `minuteStep` 1 ile 60 arasında değilse.

> the time the field shows, or null.
alanın gösterdiği saat ya da null.

> told the field's time each time the user changes it: a time, or null for none.
kullanıcı alanın saatini her değiştirdiğinde söylenir: bir saat, ya da hiçbiri için null.

> the modifier of the whole field: its label, its box and what is under it.
bütün alanın modifier'ı: etiketi, kutusu ve altındakiler.

> whether the field can be used. One that cannot takes no focus and opens no picker.
alanın kullanılıp kullanılamayacağı. Kullanılamayan bir alan odak almaz ve seçici açmaz.

> whether the time can only be chosen from the picker, and not typed.
saatin yazılmayıp yalnız seçiciden seçilip seçilemeyeceği.

> what the field is for, inside the box: the field's name for a screen reader, and its picker's.
alanın ne için olduğu, kutunun içinde: ekran okuyucu için alanın ve seçicisinin adı.

> shown in the box while it is empty, in the place of the pattern the field shows by itself.
kutu boşken, alanın kendisinin gösterdiği düzenin yerinde gösterilir.

> help under the box. With `error` it is the message that says what to put right; without it, the field's own error takes its place while there is one.
kutunun altındaki yardım. `error` ile neyin düzeltileceğini söyleyen mesajdır; onsuz, alanın kendi hatası varken onun yerini alır.

> whether the caller finds the time wrong, as a time already booked: the field is drawn in error, and `supportingText` is the message.
çağıranın saati yanlış bulup bulmadığı, önceden alınmış bir saat gibi: alan hatalı çizilir ve mesaj `supportingText`'tir.

> what stands before the text. A slot does not size what is put in it.
metnin önünde duran. Bir yuva içine konanı boyutlandırmaz.

> shows a button that empties the field, while it can be typed into and is not empty.
alan yazılabilirken ve boş değilken onu boşaltan bir düğme gösterir.

> the first time the field takes, or null for no first. Where it is after `maxTime`, the times run past midnight, as a night's do.
alanın aldığı ilk saat ya da ilk olmaması için null. `maxTime`'dan sonraysa saatler bir gecenin saatleri gibi gece yarısını geçer.

> the last time the field takes, or null for no last.
alanın aldığı son saat ya da son olmaması için null.

> how many minutes apart the picker's minutes are, 1 to 60. A minute typed between them is taken.
seçicinin dakikalarının kaç dakika arayla geldiği, 1 ile 60 arası. Aralarında yazılan bir dakika alınır.

> whether the field and its picker count the hours of a day, 00 to 23, or by a clock of twelve hours.
alanın ve seçicisinin bir günün saatlerini, 00 ile 23 arasını mı, yoksa 12 saatlik bir saatle mi saydığı.

> what the picker opens in: by default a sheet in a narrow window and a popover under the box in a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
seçicinin neyde açıldığı: varsayılan dar bir pencerede bir sheet, daha geniş pencerede kutunun altında bir popover, açılırken seçilir; ya da her zaman bir popover, bir sheet ya da bir dialog.

> this call's own style of the field: over every enclosing one and under the density.
alanın bu çağrıya ait stili: kapsayan her stilin üstünde, yoğunluğun altında.

> this call's own colours of the field, in place of the theme's roles.
bu çağrının alanın kendi renkleri, temanın rollerinin yerine.

> this call's own style of the picker.
bu çağrının kendi seçici stili.

> this call's own colours of the picker.
bu çağrının kendi seçici renkleri.

> what a screen reader says for the field where it has no `label`.
`label`'ı olmayan alan için ekran okuyucunun söylediği.

> the field's interactions, hoisted: its focus, its hover and its presses.
alanın etkileşimleri, dışarı taşınmış: odağı, üstündeki işaretçi ve basışları.

> the field's automation key: the field is `TimeFilledTextField_<tagKey>`, its button `TimeFilledTextFieldClock_<tagKey>`, its half of the day `TimeFilledTextFieldPeriod_<tagKey>`, its clear button `TimeFilledTextFieldClear_<tagKey>` and its picker `TimePicker_<tagKey>`. The field reports that the picker opened and that a value was chosen in it, and never the time.
alanın otomasyon anahtarı: alan `TimeFilledTextField_<tagKey>`, düğmesi `TimeFilledTextFieldClock_<tagKey>`, günün yarısı `TimeFilledTextFieldPeriod_<tagKey>`, temizleme düğmesi `TimeFilledTextFieldClear_<tagKey>` ve seçicisi `TimePicker_<tagKey>`'dır. Alan seçicinin açıldığını ve onda bir değer seçildiğini bildirir, saati hiçbir zaman bildirmez.

> A time field on a `state` its caller keeps, as `PantrixTimeFilledTextField` of a value is in every other way: the state's `time` is the field's time, setting it writes the time in, and its `text` tells a field that is half typed from an empty one.
Çağıranın tuttuğu bir `state` üzerinde bir saat alanı; başka her bakımdan bir değerin `PantrixTimeFilledTextField`'ı gibidir: durumun `time`'ı alanın saatidir, onu yazmak saati alana koyar, `text`'i de yarım yazılmış bir alanı boş bir alandan ayırır.

> the digits typed and the time they make. Create it with `rememberTimeTextFieldState()`.
yazılan rakamlar ve onların ettiği saat. `rememberTimeTextFieldState()` ile oluşturun.

> help under the box. With `error` it is the message; without it, the field's own error takes its place while there is one.
kutunun altındaki yardım. `error` ile mesajdır; onsuz, alanın kendi hatası varken onun yerini alır.

> whether the caller finds the time wrong: the field is drawn in error, and `supportingText` is the message.
çağıranın saati yanlış bulup bulmadığı: alan hatalı çizilir ve mesaj `supportingText`'tir.

> what stands before the text.
metnin önünde duran.

> the first time the field takes, or null for no first; after `maxTime`, the times run past midnight.
alanın aldığı ilk saat ya da ilk olmaması için null; `maxTime`'dan sonraysa saatler gece yarısını geçer.

> how many minutes apart the picker's minutes are, 1 to 60.
seçicinin dakikalarının kaç dakika arayla geldiği, 1 ile 60 arası.

> whether the field and its picker count the hours of a day, or by a clock of twelve hours.
alanın ve seçicisinin bir günün saatlerini mi, yoksa 12 saatlik bir saatle mi saydığı.

> this call's own style of the field.
bu çağrının alanın kendi stili.

> this call's own colours of the field.
bu çağrının alanın kendi renkleri.

> the field's interactions, hoisted.
alanın etkileşimleri, dışarı taşınmış.

> the field's automation key, as `PantrixTimeFilledTextField` of a value takes it.
alanın otomasyon anahtarı; bir değerin `PantrixTimeFilledTextField`'ı onu nasıl alıyorsa öyle.

> A time field bound to a form's field: its time, its error and its name come from `field`.
Bir formun alanına bağlı bir saat alanı: saati, hatası ve adı `field`'dan gelir.

> The field's value is the time the time field holds, null while it holds none, and a change made to the value in code, a reset among them, is written in. When the user leaves the field, the picker not counting as leaving it, the field is marked touched and checked. While it is in error its message takes the place of `supportingText`, and of the time field's own error. Digits that make no time the field takes hold the form, whether a time is required or not: it is not submitted with half a time, and the message is the time field's own. Give the field a rule for null where a time is required, `Rules.required`, and its message is shown once the user has left. The field's id is the automation key, `TimeFilledTextField_<id>`, and the form can send the focus here.
Alanın değeri saat alanının tuttuğu saattir, hiçbirini tutmazken null; değere kodda yapılan bir değişiklik, aralarında bir sıfırlama da, alana yazılır. Kullanıcı alandan çıkınca, seçiciye geçmek çıkmak sayılmadan, alan dokunulmuş olarak işaretlenir ve denetlenir. Hatalıyken mesajı `supportingText`'in ve saat alanının kendi hatasının yerini alır. Alanın kabul ettiği bir saat etmeyen rakamlar, saat zorunlu olsun olmasın, formu tutar: form yarım bir saatle gönderilmez; mesaj saat alanının kendi mesajıdır. Bir saatin gerektiği yerde alana null için bir kural verin, `Rules.required`; mesajı kullanıcı çıkınca görünür. Alanın id'si otomasyon anahtarıdır, `TimeFilledTextField_<id>`, ve form odağı buraya gönderebilir.

> the form's field the time field shows and changes.
saat alanının gösterdiği ve değiştirdiği formun alanı.

> the modifier of the whole field.
bütün alanın modifier'ı.

> given, the keyboard's action key submits the form through the button registered with it.
verilirse klavyenin eylem tuşu formu ona kayıtlı düğme üzerinden gönderir.

> whether the field can be used. One that cannot leaves what is typed in it out of the form's check: the field's own rules alone hold the form then.
alanın kullanılıp kullanılamadığı. Kullanılamayan bir alan, içine yazılanı formun denetimine katmaz: formu o zaman yalnızca alanın kendi kuralları tutar.

> whether the time can only be chosen from the picker.
saatin yalnız seçiciden seçilip seçilemeyeceği.

> what the field is for, inside the box.
alanın ne için olduğu, kutunun içinde.

> shown in the box while it is empty, in the place of the pattern.
kutu boşken, düzenin yerinde gösterilir.

> help under the box, while the field has no error to show there.
kutunun altındaki yardım, alanın orada gösterecek bir hatası yokken.
