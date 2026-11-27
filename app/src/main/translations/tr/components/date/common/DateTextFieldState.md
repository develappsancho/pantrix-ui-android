# components/date/common/DateTextFieldState.kt

> What a date field holds, for a caller that keeps it itself: the digits typed into it so far, and the day they make.
Bir tarih alanının tuttuğu, onu kendisi tutan bir çağıran için: alana o ana dek yazılan rakamlar ve onların yaptığı gün.

> `date` is the day the field takes: null while the field is empty, while what is typed is no whole day, names no day of the calendar, or is a day the field does not take. Setting it writes the day into the field, which shows it as its format writes it; setting it to null empties the field. A state the field is not drawing at the time keeps the day, and the field writes it once it is drawn.
`date` alanın aldığı gündür: alan boşken, yazılan tam bir gün değilken, takvimde olmayan bir günü ya da alanın almadığı bir günü yazarken null. Ona yazmak günü alana koyar, alan onu biçiminin yazdığı gibi gösterir; null yazmak alanı boşaltır. O an hiçbir alanın çizmediği bir durum günü tutar, alan çizilince onu yazar.

> Create it with `rememberDateTextFieldState`, which keeps it across a configuration change and a process that is brought back.
`rememberDateTextFieldState` ile kurulur; o, durumu bir yapılandırma değişikliğinde ve geri getirilen bir süreçte de korur.

> the day the field starts with, or null for an empty one.
alanın başladığı gün, ya da boş bir alan için null.

> The day the field takes, or null: see the class.
Alanın aldığı gün, ya da null: sınıfa bakın.

> The digits typed so far, without the marks the field shows between the parts: `1810` for `18.10.`. It tells a field that is half typed from an empty one, where `date` is null for both.
O ana dek yazılan rakamlar, alanın parçalar arasında gösterdiği ayraçlar olmadan: `18.10.` için `1810`. İkisinde de `date` null iken yarım yazılmış alanı boş alandan ayırır.

> Empties the field: no digit is left, and no day.
Alanı boşaltır: ne rakam kalır ne gün.

> The saver `rememberDateTextFieldState` keeps a state with.
`rememberDateTextFieldState`'in bir durumu koruduğu saver.

> A `DateTextFieldState` that lasts as the screen does, a configuration change and a process brought back included.
Ekran kadar yaşayan bir `DateTextFieldState`; bir yapılandırma değişikliği ve geri getirilen bir süreç de dahil.

> the day the field starts with, or null for an empty one. It is read once, when the state is made.
alanın başladığı gün, ya da boş bir alan için null. Bir kez, durum kurulurken okunur.
