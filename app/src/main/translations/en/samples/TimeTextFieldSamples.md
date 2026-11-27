# samples/TimeTextFieldSamples.kt

> Toplantı başlangıcı, çeyrek saatlerle
A meeting's start, on the quarter hour

> Bir toplantının başlangıcı, çeyrek saatlerle: seçicinin dakikaları on beşer dakika arayla gelir. Yazarken aradaki bir dakika da alınır. Saat tamamlanınca altta yazılır.
A meeting's start, on the quarter hour: the picker's minutes come fifteen apart. A minute between them can be typed too. Once the time is whole it is written below.

> "Toplantı başlangıcı"
"Meeting start"

> "Başlangıç: ${strings.time(it.hour, it.minute, is24Hour = true)}"
"Start: ${strings.time(it.hour, it.minute, is24Hour = true)}"

> "Henüz bir saat yok"
"No time yet"

> "Arama saati"
"Call time"

> "Hafta içi 09:00 ile 18:00 arası"
"Weekdays from 09:00 to 18:00"

> "Alarm"
"Alarm"

> "Alarm: ${strings.time(it.hour, it.minute, is24Hour = false)}"
"Alarm: ${strings.time(it.hour, it.minute, is24Hour = false)}"

> "Alarm kapalı"
"Alarm off"

> "Popover"
"Popover"

> "Sheet"
"Sheet"

> "Dialog"
"Dialog"

> "Teslim alma saati"
"Pickup time"

> "Randevu saati"
"Appointment time"

> "Bu saat dolu, başka bir saat seçin"
"This time is taken, choose another"

> "Yarım saatlik bir randevu"
"A half-hour appointment"

> "Açılış saati"
"Opening time"

> "Kalkış saati"
"Departure time"

> "Seçiciden seçin"
"Choose from the picker"

> "Vardiyanın başlangıcını yazın"
"Enter the shift's start"

> "Vardiya başlangıcı"
"Shift start"

> "Kaydet"
"Save"

> "Kaydedildi"
"Saved"

> "Hatırlatma"
"Reminder"

> "Saat: ${state.time}"
"Time: ${state.time}"

> "Alan boş"
"The field is empty"

> "Yarım: ${state.text}"
"Half typed: ${state.text}"

> "Şimdiyi yaz"
"Write now"

> Çalışma saatleri içinde
Within working hours

> Çalışma saatleri içinde bir arama: 09:00'dan önce ya da 18:00'den sonra yazılan bir saat alınmaz ve alan iki ucu söyler. Seçicide aralık dışındaki saatler soluktur ve basılmaz.
A call within working hours: a time typed before 09:00 or after 18:00 is not taken, and the field says the two ends. In the picker the hours outside are faint and cannot be pressed.

> 12 saatlik saat
A clock of twelve hours

> 12 saatlik bir saat: saatler 01–12 yazılır, günün yarısı kutuda rakamların yanında durur. Ona basmak ÖÖ ile ÖS arasında çevirir; seçicide de üçüncü bir sütun olarak gelir.
A clock of twelve hours: the hours are typed 01 to 12, and the half of the day stands in the box beside the digits. A press on it turns it between AM and PM; the picker has it as a third column too.

> Seçici bir sheet'te ya da dialog'da
The picker in a sheet or a dialog

> Seçici bir sheet'te açılır: telefonda parmağa yakın, ekranın genişliğinde. `presentation = Dialog` onu ekranın ortasında bir dialog'da açar. Sheet her basışta açık kalır; dışarı basmak ya da geri hareketi onu kapatır.
The picker opens in a sheet: near the thumb on a phone, as wide as the screen. `presentation = Dialog` opens it in a dialog in the middle of the screen. The sheet stays open at each press; a press outside or the back gesture closes it.

> Uygulamanın hatası ve devre dışı
The app's error and disabled

> Uygulamanın kendi hatası alanınkinden önce gelir: dolu bir saat `error` ve `supportingText` ile söylenir. Altındaki alan devre dışıdır: odak almaz, seçicisi açılmaz.
The app's own error comes before the field's: a time already taken is said with `error` and `supportingText`. The field under it is disabled: it takes no focus and opens no picker.

> Salt okunur: yalnız seçiciden
Read-only: from the picker alone

> Salt okunur bir alan yazılmaz: saat yalnız seçiciden seçilir. Kutuya basmak, Enter ya da Boşluk seçiciyi açar. Saatin bir listeden seçilmesi gereken yerler için.
A read-only field is not typed into: the time is chosen from the picker alone. A press on the box, Enter or Space opens the picker. For a place where a time must be chosen from a list.

> Forma bağlı
Bound to a form

> Bir formun alanına bağlı: saat boşken "Kaydet" hatayı gösterir ve odağı alana gönderir. Hata alandan çıkınca da görünür; seçiciye geçmek alandan çıkmak sayılmaz. Saat olmayan rakamlar değeri null bırakır, kural onu yakalar.
Bound to a form's field: with no time, "Save" shows the error and sends the focus to the field. The error shows on leaving the field too; going into the picker is no leaving it. Digits that make no time leave the value null, and the rule catches it.

> Bir durumla
On a state

> Bir durumla: `state.time` alanın saati, `state.text` yazılan rakamlar. İkisi birlikte boş alanı yarım yazılmış alandan ayırır. Düğme durumun saatini değiştirir; alan onu kendisi yazar, 12 saatte günün yarısıyla birlikte.
On a state: `state.time` is the field's time, `state.text` the digits typed. Together they tell an empty field from a half-typed one. The button changes the state's time, and the field writes it in itself, by a clock of twelve hours with the half of the day.

> Günün bir saati için metin alanı: saat rakamlarla yazılır ya da kutunun sonundaki düğmenin açtığı saat seçiciden seçilir. Etiket kutunun üstünde durur; alan bir `PantrixTextField` gibi çizilir.
A text field for a time of day: the time is typed in digits, or chosen from a time picker that the button at the box's end opens. The label stands above the box; the field is drawn as a `PantrixTextField`.

> **Yalnız rakam.** Alan en çok dört rakam alır; saat tamamlanınca iki nokta kendiliğinden gelir: `1430` `14:30` olur. Saatin başı olamayan bir ilk rakam tek haneli bir saattir: `930` `09:30` olur. Rakam klavyesi açılır.
**Digits alone.** The field takes four digits at most; once the hour is whole the colon comes by itself: `1430` becomes `14:30`. A first digit that cannot start an hour is an hour of one digit: `930` becomes `09:30`. The keyboard of digits opens.

> **Yapıştırılan saat.** Yazılmış bir saat yazıldığı gibi okunur: `14:30`, `14.30`, `1430`, ya da günün yarısıyla `2:30 PM`, `ÖS 2:30`. Dakikadan sonra yazılan saniye bırakılır.
**A pasted time.** A time written out is read as it is written: `14:30`, `14.30`, `1430`, or with a half of the day, `2:30 PM`, `ÖS 2:30`. A second written after the minute is let go.

> **12 saat.** `is24Hour = false` ile saatler 01–12 yazılır ve günün yarısı kutuda rakamların yanında bir düğme olarak durur: basmak ya da odaktayken Boşluk onu çevirir, takılı bir klavyede A ve P de. Varsayılan 24 saattir, seçicideki gibi.
**Twelve hours.** With `is24Hour = false` the hours are typed 01 to 12, and the half of the day stands in the box beside the digits as a button: a press, or Space while it has the focus, turns it, and on a keyboard plugged in A and P do too. The default is 24 hours, as the picker's.

> **Değer.** `onValueChange` alanın saati her değiştiğinde çağrılır: alanın aldığı tam bir saat, ya da alan boş, yarım ya da saat olmayan rakamlar tuttuğunda null. Yarım yazılan saat `value` null iken ekranda kalır; dışarıdan gelen başka bir saat alana yazılır, saniyesi saat ile dakika yeniden yazılana dek korunur.
**Value.** `onValueChange` is called each time the field's time changes: a whole time the field takes, or null while the field is empty, half typed, or holds digits that make no time. A half-typed time stays on the screen while `value` is null; another time from outside is written into the field, its second kept until the hour and minute are typed over.

> **Kendi hatası.** Alan yanlış yazılanı kutunun altına kendisi yazar: alandan çıkınca tamamlanmamış bir saat, saatte olmayan bir saat (25:00), `minTime` ile `maxTime` dışında bir saat. `minTime` `maxTime`'dan sonraysa saatler gece yarısını geçer, bir gece vardiyası gibi. Uygulamanın `error`'u önce gelir; mesajı `supportingText`'tir.
**Its own error.** The field writes what is wrong under the box itself: an unfinished time on leaving the field, a time the clock has not (25:00), a time outside `minTime` and `maxTime`. Where `minTime` is after `maxTime` the times run past midnight, as a night shift's. The app's `error` comes first; its message is `supportingText`.

> **Seçici.** Düğmeyle, takılı bir klavyede Alt+↓ ile, salt okunur alanda kutuya basınca, Enter ya da Boşluk ile açılır; `presentation` neyde açılacağını seçer: varsayılan dar bir pencerede sheet, daha genişte popover; ya da her pencerede popover, sheet ya da dialog. Seçicide her basış saati hemen alana yazar ve seçici açık kalır, böylece önce saat, sonra dakika seçilir; bir değerde Enter, geri, Escape ve dışarı basmak kapatır. Klavyeyle açılınca odak seçili saate, yoksa şimdiki saate geçer. `minuteStep` yalnız seçicinin dakikalarını belirler; aradaki bir dakika yazılabilir.
**Picker.** It opens with the button, with Alt+↓ on a keyboard plugged in, by pressing the box of a read-only field, and with Enter or Space; `presentation` chooses what it opens in: by default a sheet in a narrow window and a popover in a wider one; or in every window a popover, a sheet or a dialog. Every press in the picker writes the time into the field at once and the picker stays open, so the hour is chosen first and then the minutes; Enter on a value, the back gesture, Escape and pressing outside close it. Opened with the keyboard the focus goes to the chosen hour, or else to the current one. `minuteStep` sets only the picker's minutes; a minute in between can be typed.

> **Üç biçim.** `value` ve `onValueChange` alan biçim; `state` alan biçim (`rememberTimeTextFieldState()`): `time` alanın saatidir, `text` yarım yazılmış alanı boş alandan ayırır; `field` alan biçim bir formun alanına bağlanır.
**Three forms.** The form that takes `value` and `onValueChange`; the form that takes a `state` (`rememberTimeTextFieldState()`): `time` is the field's time, `text` tells a half-typed field from an empty one; the form that takes a `field` is bound to a form's field.

> **Saat türü.** Saatler `PantrixTime`'dır: `java.time`'ın `LocalTime`'ıyla bir satırda gidip gelir, bir günle `PantrixDate.at` ile bir an olur.
**Time type.** Times are `PantrixTime`s: they go to and from `java.time`'s `LocalTime` in one line, and with a day they become a moment by `PantrixDate.at`.
