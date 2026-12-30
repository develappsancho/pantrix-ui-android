# components/date/datefilledtextfield/DateFilledTextField.kt

> A filled text field for a day, typed in digits in the locale's order or chosen from a calendar its button opens, with its own errors for a day it does not take.
Bir gün için dolgulu yazı alanı: dilin sırasında rakamlarla yazılır ya da düğmesinin açtığı takvimden seçilir; almadığı bir gün için kendi hataları vardır.

> date input, filled date field, birthday, masked date, floating label
tarih alanı, dolgulu tarih alanı, doğum tarihi, maskeli tarih, kayan etiket

> A filled text field for a day: the day is typed in digits, or chosen from a calendar that a button at the box's end opens. It is `PantrixDateTextField` in a filled box.
Bir gün için dolu bir metin alanı: gün rakamlarla yazılır ya da kutunun sonundaki bir düğmenin açtığı takvimden seçilir. Dolu bir kutudaki `PantrixDateTextField`'tır.

> It is drawn as `PantrixFilledTextField` is, the label inside the box where it rests in the text's place while the field is empty and without the focus, and the pattern shows once the label has moved up. It takes digits alone: the `format`'s mark comes in by itself as each part of the day is whole, so `18102026` shows as `18.10.2026` in Turkish and `10182026` as `10/18/2026` in American English. The keyboard shown is one of digits. While the box is empty it shows the pattern, `GG.AA.YYYY` in Turkish and `MM/DD/YYYY` in American English, which a screen reader is told as the order of the parts. A day pasted written out is read as it is written, in the `format`'s order and else with the year first as ISO 8601 has it: `2026-10-18` pasted in Turkish shows as `18.10.2026`, and a year of two digits is the one of the hundred years around `today` that ends in them.
`PantrixFilledTextField` gibi çizilir: etiket kutunun içindedir, alan boş ve odaksızken yazının yerinde durur, etiket yukarı çıkınca düzen görünür. Yalnız rakam alır: günün her parçası tamamlanınca `format`'ın ayracı kendiliğinden gelir; Türkçede `18102026` `18.10.2026`, Amerikan İngilizcesinde `10182026` `10/18/2026` görünür. Rakam klavyesi açılır. Kutu boşken düzeni gösterir, Türkçede `GG.AA.YYYY`, Amerikan İngilizcesinde `MM/DD/YYYY`; ekran okuyucuya bu parçaların sırası olarak söylenir. Yazılmış olarak yapıştırılan bir gün yazıldığı gibi okunur, önce `format`'ın sırasıyla, olmazsa ISO 8601'deki gibi yılı başta: Türkçede yapıştırılan `2026-10-18` `18.10.2026` görünür; iki haneli bir yıl, `today`'in çevresindeki yüz yılın o iki haneyle biten yılıdır.

> `onValueChange` is told the day the field holds each time it changes: a whole day the calendar takes, as it is typed or chosen, and null while the field is empty, half typed, or holds digits that make no day or a day it does not take. The field keeps what is typed itself, so a half-typed day stays on the screen while `value` is null. A `value` that is a day other than the field's is written in, and a null `value` empties a field that holds a day.
`onValueChange` alanın tuttuğu gün her değiştiğinde ona söylenir: yazılan ya da seçilen, takvimin aldığı tam bir gün; alan boşken, yarım yazılmışken ya da gün olmayan rakamlar veya almadığı bir gün tutarken null. Alan yazılanı kendisi tutar, bu yüzden `value` null iken yarım yazılmış bir gün ekranda kalır. Alanınkinden başka bir gün olan `value` alana yazılır, null bir `value` bir gün tutan alanı boşaltır.

> The field writes its own error under the box where what is typed is wrong: digits that make no whole day, once the user has left the field; a day the calendar has not, the 31st of February; a day before `minDate` or after `maxDate`; and a day `isDateEnabled` turns down. An `error` of the caller's comes first, its `supportingText` the message.
Alan yanlış yazılanı kutunun altına kendisi yazar: kullanıcı alandan çıkınca tam bir gün yapmayan rakamlar; takvimde olmayan bir gün, 31 Şubat; `minDate`'ten önce ya da `maxDate`'ten sonra bir gün; ve `isDateEnabled`'ın geri çevirdiği bir gün. Çağıranın `error`'u önce gelir, mesajı `supportingText`'idir.

> The calendar opens by its button, by Alt and ↓, and in a `readOnly` field by a press on the box, by Enter or by Space too: a read-only field takes a day from the calendar alone. It opens in what `presentation` says. A day pressed in it is the field's at once and closes it; Escape and a press outside close it and change nothing. Opened by the keyboard, the focus goes to its chosen day, or to today, and comes back to the field as it closes.
Takvim düğmesiyle, Alt ve ↓ ile, `readOnly` bir alanda da kutuya basınca, Enter ya da Boşluk ile açılır: salt okunur bir alan günü yalnız takvimden alır. `presentation`'ın söylediğinde açılır. İçinde basılan bir gün hemen alanındır ve takvimi kapatır; Escape ve dışarı basmak onu kapatır ve hiçbir şeyi değiştirmez. Klavyeyle açılınca odak seçili güne, ya da bugüne gider; kapanınca alana döner.

> `IllegalArgumentException` where `minDate` is after `maxDate`, or `firstDayOfWeek` is not one of 1 to 7.
`IllegalArgumentException`, `minDate` `maxDate`'ten sonraysa ya da `firstDayOfWeek` 1 ile 7 arasında değilse.

> the day the field shows, or null.
alanın gösterdiği gün, ya da null.

> told the field's day each time the user changes it: a day, or null for none.
kullanıcı her değiştirdiğinde alanın günü söylenir: bir gün, ya da yoksa null.

> the modifier of the whole field: its label, its box and what is under it.
bütün alanın modifier'ı: etiketi, kutusu ve altındakiler.

> whether the field can be used. One that cannot takes no focus and opens no calendar.
alanın kullanılıp kullanılamayacağı. Kullanılamayan alan odak almaz ve takvim açmaz.

> whether the day can only be chosen from the calendar, and not typed.
günün yalnız takvimden seçilip yazılamayacağı.

> what the field is for, inside the box: the field's name for a screen reader, and its calendar's.
alanın ne için olduğu, kutunun içinde: alanın ve takviminin ekran okuyucudaki adı.

> shown in the box while it is empty, in the place of the pattern the field shows by itself.
kutu boşken, alanın kendisinin gösterdiği düzenin yerinde gösterilir.

> help under the box. With `error` it is the message that says what to put right; without it, the field's own error takes its place while there is one.
kutunun altındaki yardım. `error` ile neyin düzeltileceğini söyleyen mesajdır; onsuz, alanın kendi hatası varken onun yerini alır.

> whether the caller finds the day wrong, as a day already taken: the field is drawn in error, and `supportingText` is the message.
çağıranın günü yanlış bulup bulmadığı, dolu bir gün gibi: alan hatalı çizilir ve mesaj `supportingText`'tir.

> what stands before the text. A slot does not size what is put in it.
metnin önünde duran. Bir yuva içine konanı boyutlandırmaz.

> shows a button that empties the field, while it can be typed into and is not empty.
alan yazılabilirken ve boş değilken onu boşaltan bir düğme gösterir.

> the first day the field takes, or null for no first. Not after `maxDate`.
alanın aldığı ilk gün, ya da ilki yoksa null. `maxDate`'ten sonra değil.

> the last day the field takes, or null for no last.
alanın aldığı son gün, ya da sonu yoksa null.

> whether the field takes a day between the two, or null for every day: a weekday, a day not yet booked.
alanın ikisi arasındaki bir günü alıp almadığı, ya da her gün için null: hafta içi bir gün, henüz dolmamış bir gün.

> the day the calendar's weeks start on, 1 for Monday to 7 for Sunday as ISO 8601 numbers them, or null for the language's.
takvimin haftalarının başladığı gün, ISO 8601'in numaraladığı gibi Pazartesi 1'den Pazar 7'ye, ya da dilinki için null.

> the day the calendar marks as today: by default the one the screen's clock shows (`rememberToday`), which turns at midnight.
takvimin bugün diye işaretlediği gün: varsayılan, ekranın saatinin gösterdiği gün (`rememberToday`), gece yarısı döner.

> the order the parts are typed in and the mark between them: the theme's language's and region's by default.
parçaların yazıldığı sıra ve aralarındaki ayraç: varsayılan temanın dilininki ve bölgesininki.

> what the calendar opens in: by default a sheet in a narrow window and a popover under the box in a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
takvimin neyde açıldığı: varsayılan dar bir pencerede bir sheet, daha geniş pencerede kutunun altında bir popover, açılırken seçilir; ya da her zaman bir popover, bir sheet ya da bir dialog.

> this call's own style of the field: over every enclosing one and under the density.
bu çağrının alanın kendi stili: çevreleyen her birinin üstünde ve yoğunluğun altında.

> this call's own colours of the field, in place of the theme's roles.
bu çağrının alanın kendi renkleri, temanın rollerinin yerine.

> this call's own style of the calendar.
bu çağrının takvimin kendi stili.

> this call's own colours of the calendar.
bu çağrının takvimin kendi renkleri.

> what a screen reader says for the field where it has no `label`.
`label`'ı olmayan alan için ekran okuyucunun söylediği.

> the field's interactions, hoisted: its focus, its hover and its presses.
alanın etkileşimleri, dışarı taşınmış: odağı, üstündeki işaretçi ve basışları.

> the field's automation key: the field is `DateFilledTextField_<tagKey>`, its button `DateFilledTextFieldCalendar_<tagKey>`, its clear button `DateFilledTextFieldClear_<tagKey>` and its calendar `DatePicker_<tagKey>`. The field reports that the calendar opened and that a day was chosen in it, and never the day.
alanın otomasyon anahtarı: alan `DateFilledTextField_<tagKey>`, düğmesi `DateFilledTextFieldCalendar_<tagKey>`, temizleme düğmesi `DateFilledTextFieldClear_<tagKey>` ve takvimi `DatePicker_<tagKey>`'tir. Alan takvimin açıldığını ve içinde bir gün seçildiğini bildirir, günü asla.

> A date field on a `state` its caller keeps, as `PantrixDateFilledTextField` of a value is in every other way: the state's `date` is the field's day, setting it writes the day in, and its `text` tells a field that is half typed from an empty one.
Çağıranın tuttuğu bir `state` üstünde bir tarih alanı, başka her yönden bir değerin `PantrixDateFilledTextField`'ı gibi: durumun `date`'i alanın günüdür, ona yazmak günü alana koyar, `text`'i yarım yazılmış alanı boş alandan ayırır.

> the digits typed and the day they make. Create it with `rememberDateTextFieldState()`.
yazılan rakamlar ve yaptıkları gün. `rememberDateTextFieldState()` ile kurulur.

> help under the box. With `error` it is the message; without it, the field's own error takes its place while there is one.
kutunun altındaki yardım. `error` ile mesajdır; onsuz, alanın kendi hatası varken onun yerini alır.

> whether the caller finds the day wrong: the field is drawn in error, and `supportingText` is the message.
çağıranın günü yanlış bulup bulmadığı: alan hatalı çizilir ve mesaj `supportingText`'tir.

> what stands before the text.
metnin önünde duran.

> whether the field takes a day between the two, or null for every day.
alanın ikisi arasındaki bir günü alıp almadığı, ya da her gün için null.

> the day the calendar's weeks start on, 1 for Monday to 7 for Sunday, or null for the language's.
takvimin haftalarının başladığı gün, Pazartesi 1'den Pazar 7'ye, ya da dilinki için null.

> the day the calendar marks as today: by default the one the screen's clock shows (`rememberToday`).
takvimin bugün diye işaretlediği gün: varsayılan, ekranın saatinin gösterdiği gün (`rememberToday`).

> the order the parts are typed in and the mark between them: the theme's locale's by default.
parçaların yazıldığı sıra ve aralarındaki ayraç: varsayılan temanın yerelininki.

> this call's own style of the field.
bu çağrının alanın kendi stili.

> this call's own colours of the field.
bu çağrının alanın kendi renkleri.

> the field's interactions, hoisted.
alanın etkileşimleri, dışarı taşınmış.

> the field's automation key, as `PantrixDateFilledTextField` of a value takes it.
alanın otomasyon anahtarı, bir değerin `PantrixDateFilledTextField`'ının aldığı gibi.

> A date field bound to a form's field: its day, its error and its name come from `field`.
Bir formun alanına bağlı bir tarih alanı: günü, hatası ve adı `field`'dan gelir.

> The field's value is the day the date field holds, null while it holds none, and a change made to the value in code, a reset among them, is written in. When the user leaves the field, the calendar not counting as leaving it, the field is marked touched and checked. While it is in error its message takes the place of `supportingText`, and of the date field's own error. Digits that make no day the field takes hold the form, whether a day is required or not: it is not submitted with half a date, and the message is the date field's own. Give the field a rule for null where a day is required, and its message is shown once the user has left. The field's id is the automation key, `DateFilledTextField_<id>`, and the form can send the focus here.
Alanın değeri tarih alanının tuttuğu gündür, hiçbir gün tutmazken null; değerde kodla yapılan bir değişiklik, bir sıfırlama da, alana yazılır. Kullanıcı alandan çıkınca, takvime geçmek çıkmak sayılmadan, alan dokunulmuş sayılır ve denetlenir. Hatalıyken mesajı `supportingText`'in ve tarih alanının kendi hatasının yerini alır. Alanın kabul ettiği bir gün yapmayan rakamlar, gün zorunlu olsun olmasın, formu tutar: form yarım bir tarihle gönderilmez; mesaj tarih alanının kendi mesajıdır. Bir günün zorunlu olduğu yerde alana null için bir kural verin; mesajı kullanıcı çıkınca gösterilir. Alanın id'si otomasyon anahtarıdır, `DateFilledTextField_<id>`, ve form odağı buraya gönderebilir.

> the form's field the date field shows and changes.
tarih alanının gösterdiği ve değiştirdiği, formun alanı.

> the modifier of the whole field.
bütün alanın modifier'ı.

> given, the keyboard's action key submits the form through the button registered with it.
verilirse klavyenin eylem tuşu formu ona kayıtlı düğme üzerinden gönderir.

> whether the field can be used. One that cannot leaves what is typed in it out of the form's check: the field's own rules alone hold the form then.
alanın kullanılıp kullanılamadığı. Kullanılamayan bir alan, içine yazılanı formun denetimine katmaz: formu o zaman yalnızca alanın kendi kuralları tutar.

> whether the day can only be chosen from the calendar.
günün yalnız takvimden seçilip seçilemeyeceği.

> what the field is for, inside the box.
alanın ne için olduğu, kutunun içinde.

> shown in the box while it is empty, in the place of the pattern.
kutu boşken, düzenin yerinde gösterilir.

> help under the box, while the field has no error to show there.
kutunun altındaki yardım, alanın orada gösterecek bir hatası yokken.
