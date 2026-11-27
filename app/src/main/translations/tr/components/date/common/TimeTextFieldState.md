# components/date/common/TimeTextFieldState.kt

> What a time field holds, for a caller that keeps it itself: the digits typed into it so far, and the time they make.
Kendisi tutan bir çağıran için bir saat alanının tuttuğu: şimdiye dek ona yazılan rakamlar ve onların ettiği saat.

> `time` is the time the field takes: null while the field is empty, while what is typed is no whole time, names no time of the clock, or is a time the field does not take. Setting it writes the time into the field; setting it to null empties the field. A state the field is not drawing at the time keeps the time, and the field writes it once it is drawn. A time's second is kept while its hour and minute are not typed over.
`time` alanın aldığı saattir: alan boşken, yazılan tam bir saat değilken, saatte olmayan bir saati adlandırırken ya da alanın almadığı bir saatken null. Onu yazmak saati alana koyar; null yapmak alanı boşaltır. Alanın o sırada çizmediği bir durum saati tutar ve alan çizilince onu yazar. Bir saatin saniyesi, saati ve dakikası yeniden yazılmadıkça korunur.

> Create it with `rememberTimeTextFieldState`, which keeps it across a configuration change and a process that is brought back.
`rememberTimeTextFieldState` ile oluşturun; onu bir yapılandırma değişikliği ve geri getirilen bir süreç boyunca tutar.

> the time the field starts with, or null for an empty one.
alanın başladığı saat ya da boş bir alan için null.

> The time the field takes, or null: see the class.
Alanın aldığı saat ya da null: sınıfa bakın.

> The digits typed so far, without the mark the field shows between the hour and the minute: `143` for `14:3`. It tells a field that is half typed from an empty one, where `time` is null for both.
Şimdiye dek yazılan rakamlar, alanın saatle dakika arasında gösterdiği işaret olmadan: `14:3` için `143`. `time` ikisi için de null iken yarım yazılmış bir alanı boş bir alandan ayırır.

> Empties the field: no digit is left, and no time.
Alanı boşaltır: hiçbir rakam kalmaz, saat de.

> The saver `rememberTimeTextFieldState` keeps a state with.
`rememberTimeTextFieldState`'in bir durumu tuttuğu saver.

> A `TimeTextFieldState` kept across recompositions, a configuration change and a process that is brought back.
Yeniden kurulumlar, bir yapılandırma değişikliği ve geri getirilen bir süreç boyunca tutulan bir `TimeTextFieldState`.
