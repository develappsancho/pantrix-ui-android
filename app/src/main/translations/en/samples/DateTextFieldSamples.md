# samples/DateTextFieldSamples.kt

> Doğum günü, yazarak
A birthday, typed

> Bir doğum günü, yazarak: bugünden sonrası alınmaz. Takvim de açılır, ama uzak bir yıla yazmak daha çabuktur. Gün tamamlanınca altta yazılır; yarım bırakıp alandan çıkınca alan düzeni söyleyen hatasını gösterir.
A birthday, typed: a day after today is not taken. The calendar opens too, but typing a far year is quicker. Once the day is whole it is written below; left half typed, the field shows its error that says the pattern.

> "Doğum günü"
"Birthday"

> "Doğum günü: ${strings.date(it.day, it.month, it.year)}"
"Birthday: ${strings.date(it.day, it.month, it.year)}"

> "Henüz bir gün yok"
"No day yet"

> "Teslim günü"
"Delivery day"

> "Yalnız hafta içi teslim edilir"
"Delivered on weekdays only"

> "Popover"
"Popover"

> "Sheet"
"Sheet"

> "Dialog"
"Dialog"

> "Randevu günü"
"Appointment day"

> "Toplantı günü"
"Meeting day"

> "Bu gün dolu, başka bir gün seçin"
"This day is taken, choose another"

> "Ofisin açık olduğu bir gün"
"A day the office is open"

> "Sözleşme başlangıcı"
"Contract start"

> "Giriş günü"
"Check-in day"

> "Takvimden seçin"
"Choose from the calendar"

> "İşe başlama gününü yazın"
"Enter the start day"

> "İşe başlama günü"
"Start day"

> "Kaydet"
"Save"

> "Kaydedildi"
"Saved"

> "Rapor günü"
"Report day"

> "Gün: ${state.date}"
"Day: ${state.date}"

> "Alan boş"
"The field is empty"

> "Yarım: ${state.text}"
"Half typed: ${state.text}"

> "Bugünü yaz"
"Write today"

> "YYYY/AA/GG"
"YYYY/MM/DD"

> "AA/GG/YYYY"
"MM/DD/YYYY"

> "GG-AA-YYYY"
"DD-MM-YYYY"

> "Gönderim günü"
"Shipping day"

> // Kartın penceresi örnek kadar uzundur: dar bir pencerede açılan sheet'e yer kalsın diye örnek uzun tutulur.
// The card's window is as tall as the example: the example is kept tall so that a sheet opened in a narrow window has room.

> Hafta içi bir teslim günü
A delivery day on a weekday

> Önümüzdeki bir ay içinde, hafta içi bir teslim günü. Takvimde hafta sonları soluktur. Yazılan bir cumartesi alınmaz ve alan "Bu gün seçilemez" der; bir ay sonrası sınırı söyler.
A delivery day on a weekday within the next month. In the calendar the weekends are faint. A Saturday typed is not taken and the field says "This day cannot be chosen"; a day past the month says the bounds.

> Takvim bir sheet'te ya da dialog'da
The calendar in a sheet or a dialog

> Takvim bir sheet'te açılır: telefonda parmağa yakın, ekranın genişliğinde. `presentation = Dialog` onu pencerenin ortasında bir dialog'da açar. Bir gün seçilince sheet kapanır ve gün alana yazılır.
The calendar opens in a sheet: near the thumb on a phone, as wide as the screen. `presentation = Dialog` opens it in a dialog in the middle of the window. A day chosen closes the sheet and is written into the field.

> Uygulamanın hatası ve devre dışı
The app's error and disabled

> Uygulamanın kendi hatası alanınkinden önce gelir: dolu bir gün `error` ve `supportingText` ile söylenir. Altındaki alan devre dışıdır: odak almaz, takvimi açılmaz.
The app's own error comes before the field's: a day already taken is said with `error` and `supportingText`. The field under it is disabled: it takes no focus and opens no calendar.

> Salt okunur: yalnız takvimden
Read-only: from the calendar alone

> Salt okunur bir alan yazılmaz: gün yalnız takvimden seçilir. Kutuya basmak, Enter ya da Boşluk takvimi açar. Bir gün seçimi zorunlu olan, yazılanın yanlış anlaşılmaması gereken yerler için.
A read-only field is not typed into: the day is chosen from the calendar alone. A press on the box, Enter or Space opens the calendar. For a place where a day must be chosen, and what is typed must not be misread.

> Forma bağlı
Bound to a form

> Bir formun alanına bağlı: gün boşken "Kaydet" hatayı gösterir ve odağı alana gönderir. Hata alandan çıkınca da görünür; takvime geçmek alandan çıkmak sayılmaz. Gün olmayan rakamlar değeri null bırakır, kural onu yakalar.
Bound to a form's field: with no day, "Save" shows the error and sends the focus to the field. The error shows on leaving the field too; going into the calendar is no leaving it. Digits that make no day leave the value null, and the rule catches it.

> Bir durumla, ISO 8601 biçiminde
On a state, as ISO 8601 writes a day

> Bir durumla: `state.date` alanın günü, `state.text` yazılan rakamlar. İkisi birlikte boş alanı yarım yazılmış alandan ayırır. ISO 8601 biçimi her dilde aynı okunur. Düğme durumun gününü değiştirir; alan onu kendisi yazar.
On a state: `state.date` is the field's day, `state.text` the digits typed. Together they tell an empty field from a half-typed one. ISO 8601 reads the same in every language. The button changes the state's day, and the field writes it in itself.

> Kendi biçimin
An own format

> Alanın biçimi temanın dilinden gelir; `format` başkasını söyler. Dillerin çoğunun biçimi `DateFieldFormat`'ta hazırdır (`DayMonthYearDots`, `MonthDayYearSlashes`, `Iso`, …); kendi biçimin parçaların sırası (`DateFieldOrder`) ve bir ayraçtır: ilki Japoncadaki gibi yıl başta, eğik çizgiyle. Biçimi değiştir: alanın günü aynı kalır, yalnızca yazılışı değişir.
The field's format comes from the theme's language; `format` says another. The formats of most languages are ready in `DateFieldFormat` (`DayMonthYearDots`, `MonthDayYearSlashes`, `Iso`, …); an own format is the order of the parts (`DateFieldOrder`) and a mark: the first here puts the year first, with slashes, as Japanese does. Change the format: the field's day stays the same, only the way it is written changes.

> Dar pencerede sheet
A sheet in a narrow window

> Varsayılan `presentation = DatePickerPresentation.Adaptive`: dar bir pencerede takvim alttan bir sheet'te açılır, parmağa yakın ve pencerenin genişliğinde; daha geniş pencerede kutunun altında bir popover'da. Karttaki pencere seçicisinden "Dar"ı seç ve takvimi aç. Takvim açılırken seçilir: açıkken pencere değişse de değişmez.
The default `presentation = DatePickerPresentation.Adaptive`: in a narrow window the calendar opens in a sheet from the bottom, near the finger and as wide as the window; in a wider window in a popover under the box. Pick "Narrow" in the card's window selector and open the calendar. It is chosen as the calendar opens: it does not change while it is open, even if the window does.

> Bir gün için metin alanı: gün rakamlarla yazılır ya da kutunun sonundaki düğmenin açtığı takvimden seçilir. Etiket kutunun üstünde durur; alan bir `PantrixTextField` gibi çizilir.
A text field for a day: the day is typed in digits, or chosen from a calendar that the button at the box's end opens. The label stands above the box; the field is drawn as a `PantrixTextField`.

> **Yalnız rakam.** Alan yalnız rakam alır; her parça tamamlanınca ayraç kendiliğinden gelir: Türkçede `18102026` `18.10.2026` olur, Amerikan İngilizcesinde `10182026` `10/18/2026`. Rakam klavyesi açılır. Ayraçtan sonra Backspace önündeki rakamı siler.
**Digits alone.** The field takes digits alone; as each part is whole its mark comes by itself: in Turkish `18102026` becomes `18.10.2026`, in American English `10182026` becomes `10/18/2026`. The keyboard of digits opens. Backspace after a mark deletes the digit before it.

> **Yapıştırılan gün.** Yazılmış bir gün yazıldığı gibi okunur: önce alanın sırasıyla, olmazsa yılı başta, ISO 8601 gibi. Türkçede `2026-10-18` de `18.10.2026` olur; iki haneli bir yıl bugünün çevresindeki yüz yıldandır (`18.10.26`, 2026). Böyle okunmayan bir metin rakamlarıyla girer.
**A pasted day.** A day written out is read as it is written: in the field's order first, and else with the year first, as in ISO 8601. In Turkish `2026-10-18` becomes `18.10.2026` too; a year of two digits is one of the hundred years around today (`18.10.26`, 2026). A text not read so comes in as its digits.

> **Biçim.** `format` parçaların sırasını ve aralarındaki ayracı verir; varsayılanı temanın dilinden ve bölgesinden gelir: Türkçe ve Almanca `GG.AA.YYYY`, İngiltere ve Arapça `DD/MM/YYYY`, ABD `MM/DD/YYYY`, bilinmeyen bir dil ISO 8601 (`YYYY-MM-DD`). Alan boşken düzeni gösterir; ekran okuyucu onu parçaların sırası olarak duyar ("Gün, Ay, Yıl").
**Format.** `format` gives the order of the parts and the mark between them; by default it comes from the theme's language and region: Turkish and German `GG.AA.YYYY`, Britain and Arabic `DD/MM/YYYY`, the US `MM/DD/YYYY`, a language not known ISO 8601 (`YYYY-MM-DD`). While empty the field shows the pattern; a screen reader hears it as the order of the parts ("Day, Month, Year").

> **Değer.** `onValueChange` alanın günü her değiştiğinde çağrılır: takvimin aldığı tam bir gün, ya da alan boş, yarım, gün olmayan rakamlar ya da almadığı bir gün tuttuğunda null. Yarım yazılan gün `value` null iken ekranda kalır; dışarıdan gelen başka bir gün alana yazılır.
**Value.** `onValueChange` is called each time the field's day changes: a whole day the calendar takes, or null where the field holds nothing, half a day, digits that make no day or a day it does not take. A half-typed day stays on the screen while `value` is null; another day from outside is written into the field.

> **Kendi hatası.** Alan yanlış yazılanı kutunun altına kendisi yazar: alandan çıkınca tamamlanmamış bir tarih, takvimde olmayan bir gün (31 Şubat), `minDate` ile `maxDate` dışında bir gün, `isDateEnabled`'ın almadığı bir gün. Uygulamanın `error`'u önce gelir; mesajı `supportingText`'tir.
**Its own error.** The field writes what is typed wrong under the box itself: a date not finished, once the field is left, a day the calendar has not (31 February), a day outside `minDate` and `maxDate`, a day `isDateEnabled` does not take. The app's `error` comes first; its message is `supportingText`.

> **Takvim.** Düğmeyle, bir klavyede Alt+↓ ile, salt okunur alanda kutuya basınca, Enter ya da Boşluk ile açılır. `presentation` neyde açılacağını söyler: varsayılan dar bir pencerede bir sheet, daha geniş pencerede kutunun altında bir popover; ya da her pencerede bir popover, bir sheet ya da bir dialog. Takvimde bir güne basmak günü alır ve takvimi kapatır; geri, Escape ve dışarı basmak bir şey değiştirmeden kapatır. Klavyeyle açılınca odak seçili güne, yoksa bugüne geçer; kapanınca alana döner.
**Calendar.** It opens with the button, with Alt+↓ on a keyboard, by pressing the box of a read-only field, and with Enter or Space. `presentation` says what it opens in: by default a sheet in a narrow window and a popover under the box in a wider one; or in every window a popover, a sheet or a dialog. Pressing a day in the calendar takes the day and closes the calendar; back, Escape and pressing outside close it with nothing changed. Opened with the keyboard the focus goes to the chosen day, or else to today; once it closes it is back on the field.

> **Üç biçim.** `value` ve `onValueChange` alan biçim; `state` alan biçim (`rememberDateTextFieldState()`): `date` alanın günüdür, yazmak günü alana koyar, `text` yarım yazılmış alanı boş alandan ayırır; `field` alan biçim bir formun alanına bağlanır.
**Three overloads.** The one with `value` and `onValueChange`; the one with `state` (`rememberDateTextFieldState()`): `date` is the field's day, setting it puts the day in the field, `text` tells a half-typed field from an empty one; the one with `field` binds to a form's field.

> **Tarih türü.** Günler `PantrixDate`'tir; `java.time`'ın `LocalDate`'iyle bir satırda gidip gelir: `PantrixDate(date.year, date.monthValue, date.dayOfMonth)`.
**Date type.** Days are `PantrixDate`s; they go to and from `java.time`'s `LocalDate` in one line: `PantrixDate(date.year, date.monthValue, date.dayOfMonth)`.
