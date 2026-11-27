# samples/TimeFilledTextFieldSamples.kt

> Toplantı başlangıcı, çeyrek saatlerle
A meeting's start, on the quarter hour

> Bir toplantının başlangıcı, çeyrek saatlerle: seçicinin dakikaları on beşer dakika arayla gelir.
A meeting's start, on the quarter hour: the picker's minutes come fifteen apart.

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

> Çalışma saatleri içinde bir arama: aralık dışında yazılan bir saat alınmaz ve alan iki ucu söyler.
A call within working hours: a time typed outside them is not taken, and the field says the two ends.

> 12 saatlik saat
A clock of twelve hours

> 12 saatlik bir saat: günün yarısı kutuda rakamların yanında durur ve basınca çevrilir.
A clock of twelve hours: the half of the day stands in the box beside the digits and turns at a press.

> Forma bağlı
Bound to a form

> Bir formun alanına bağlı: saat boşken "Kaydet" hatayı gösterir ve odağı alana gönderir.
Bound to a form's field: with no time, "Save" shows the error and sends the focus to the field.

> Bir durumla
On a state

> Bir durumla: `state.time` alanın saati, `state.text` yazılan rakamlar. İkisi birlikte boş alanı yarım yazılmış alandan ayırır. Düğme durumun saatini değiştirir; alan onu kendisi yazar, 12 saatte günün yarısıyla birlikte.
On a state: `state.time` is the field's time, `state.text` the digits typed. Together they tell an empty field from a half-typed one. The button changes the state's time, and the field writes it in itself, by a clock of twelve hours with the half of the day.

> Günün bir saati için dolu bir metin alanı: `PantrixTimeTextField`'ın dolu kutudaki hâli. Etiket kutunun içindedir: alan boş ve odaksızken yazının yerinde durur, odaklanınca yukarı çıkar ve düzen (`SS:DD`) görünür. Rakamlar, yapıştırma, 12 saat, kendi hataları ve seçici `PantrixTimeTextField`'daki gibidir.
A filled text field for a time of day: `PantrixTimeTextField` in a filled box. The label is inside the box: while the field is empty and without the focus it rests in the text's place, it moves up as the field takes the focus, and the pattern (`HH:MM` in English) shows. Its digits, pasting, twelve hours, own errors and picker are as `PantrixTimeTextField`'s.
