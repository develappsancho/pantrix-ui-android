# samples/DateFilledTextFieldSamples.kt

> Doğum günü
A birthday

> Bir doğum günü, dolu kutuda: bugünden sonrası alınmaz. Etiket odaklanınca yukarı çıkar, düzen görünür.
A birthday, in a filled box: a day after today is not taken. The label moves up as the field takes the focus, and the pattern shows.

> "Doğum günü"
"Birthday"

> "Teslim günü"
"Delivery day"

> "Toplantı günü"
"Meeting day"

> "Bu gün dolu, başka bir gün seçin"
"This day is taken, choose another"

> "Ofisin açık olduğu bir gün"
"A day the office is open"

> "Sözleşme başlangıcı"
"Contract start"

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

> Takvim bir dialog'da
The calendar in a dialog

> Hafta içi bir teslim günü; takvim pencerenin ortasında bir dialog'da açılır.
A delivery day on a weekday; the calendar opens in a dialog in the middle of the window.

> Uygulamanın hatası ve devre dışı
The app's error and disabled

> Uygulamanın hatası ve devre dışı bir alan, dolu kutuda.
The app's error and a disabled field, in a filled box.

> Forma bağlı
Bound to a form

> Bir formun alanına bağlı, dolu kutuda: gün boşken "Kaydet" hatayı gösterir.
Bound to a form's field, in a filled box: with no day, "Save" shows the error.

> Bir durumla
On a state

> Bir durumla: `state.date` alanın günü, `state.text` yazılan rakamlar. İkisi birlikte boş alanı yarım yazılmış alandan ayırır. Düğme durumun gününü değiştirir; alan onu kendisi yazar.
On a state: `state.date` is the field's day, `state.text` the digits typed. Together they tell an empty field from a half-typed one. The button changes the state's day, and the field writes it in itself.

> Bir gün için dolu bir metin alanı: `PantrixDateTextField`'ın dolu kutudaki hâli. Etiket kutunun içindedir: alan boş ve odaksızken yazının yerinde durur, odaklanınca yukarı çıkar ve düzen (`GG.AA.YYYY`) görünür.
A filled text field for a day: `PantrixDateTextField` in a filled box. The label is inside the box: while the field is empty and without the focus it rests in the text's place, it moves up as the field takes the focus, and the pattern (`MM/DD/YYYY` in American English) shows.

> **Aynı alan.** Rakamlar, biçim, kendi hataları, takvim ve üç biçimi (`value`, `state`, `field`) `PantrixDateTextField`'ınkilerin aynısıdır; yalnız kutusu `PantrixFilledTextField` gibi çizilir.
**The same field.** The digits, the format, its own errors, the calendar and the three overloads (`value`, `state`, `field`) are `PantrixDateTextField`'s; only the box is drawn as `PantrixFilledTextField`'s.

> **Stil ve renkler.** `style` (`FilledTextFieldStyle`) ve `colors` (`FilledTextFieldColors`) kutunun, `pickerStyle` ve `pickerColors` takvimindir.
**Style and colours.** `style` (`FilledTextFieldStyle`) and `colors` (`FilledTextFieldColors`) are the box's, `pickerStyle` and `pickerColors` the calendar's.
