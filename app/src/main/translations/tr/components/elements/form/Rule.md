# components/elements/form/Rule.kt

> The rules that come up in nearly every form.
Hemen her formda karşılaşılan kurallar.

> what the field says while its text is blank.
alanın metni boşken söylediği.

> For non-null text. Rejects whitespace-only input, which `isEmpty` would let through.
Null olmayan metin içindir. Yalnızca boşluk karakterlerinden oluşan girdiyi reddeder, oysa `isEmpty` onu geçirirdi.

> what the field says while nothing is chosen.
hiçbir şey seçilmemişken alanın söylediği.

> For nullable values — a select with nothing chosen, an unset date.
Null olabilen değerler içindir: hiçbir şey seçilmemiş bir select, verilmemiş bir tarih.

> what the field says while it is not ticked.
işaretlenmemişken alanın söylediği.

> Consent checkboxes: "accept the terms" is not satisfied by merely having a value.
Rıza alınan onay kutuları içindir: "koşulları kabul et" için bir değerin olması yetmez.

> what the field says while its text is shorter than `length`.
metni `length`'ten kısayken alanın söylediği.

> At least `length` characters, not counting leading and trailing whitespace.
En az `length` karakter. Baştaki ve sondaki boşluklar sayılmaz.

> what the field says while its text is longer than `length`.
metni `length`'ten uzunken alanın söylediği.

> At most `length` characters, whitespace included.
En çok `length` karakter. Boşluklar da sayılır.

> what the field says while its text does not match `pattern`.
metni `pattern`'e uymazken alanın söylediği.

> The whole value matches `pattern`; matching part of it is not enough.
Değerin tamamı `pattern` ile eşleşir. Bir parçasının eşleşmesi yetmez.

> what the field says while `predicate` does not accept its value.
`predicate` değerini kabul etmezken alanın söylediği.

> whether a value is accepted.
bir değerin kabul edilip edilmediği.

> Escape hatch for rules that depend on something outside the field — a password confirmation, a date range, a server-side uniqueness check already performed.
Alanın dışındaki bir şeye bağlı kurallar için çıkış yolu: bir şifre tekrarı, bir tarih aralığı, sunucuda önceden yapılmış bir benzersizlik denetimi.

> A validation rule. Returns the error message, or null when the value is acceptable.
Bir doğrulama kuralı. Hata mesajını, değer kabul edilebilirse null döner.

> Rules carry their own message rather than an error code because the message has to be translated by whoever wrote the form — the library cannot know that a field called `code` wants "Enter the 6-digit code" rather than "Invalid input".
Kurallar bir hata kodu değil, kendi mesajlarını taşır: mesajı formu yazan çevirmek zorundadır. Kütüphane, `code` adlı bir alanın "Geçersiz giriş" değil "6 haneli kodu girin" istediğini bilemez.

> The error message for `value`, or null when `value` is acceptable.
`value` için hata mesajı, ya da `value` kabul edilebilirse null.
