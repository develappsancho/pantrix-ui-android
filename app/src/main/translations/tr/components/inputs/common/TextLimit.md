# components/inputs/common/TextLimit.kt

> What a text area does with an edit that takes its text past its `maxLength`: takes it and shows that the text is too long, or turns it down.
Bir metin kutusunun, metnini `maxLength`'inin ötesine taşıyan bir değişikliğe ne yaptığı: onu alır ve metnin çok uzun olduğunu gösterir ya da geri çevirir.

> The edit is taken, and the field shows that the text is too long: the count says in words how far past the limit it is, and the border and the count turn to the error's colour. A paste is kept whole, for the user to cut where they choose, rather than cut where the limit falls. A form the field is bound to is not submitted while its text is past the limit.
Değişiklik alınır ve alan metnin çok uzun olduğunu gösterir: sayaç metnin sınırı ne kadar geçtiğini sözle söyler, kenarlık ve sayaç hata rengine döner. Bir yapıştırma sınırın düştüğü yerden kesilmez, bütünüyle alınır; kullanıcı dilediği yerden kessin diye. Alanın bağlı olduğu form, metin sınırı geçtiği sürece gönderilmez.

> The edit is turned down whole, as a text field's limit turns it down: typing stops at the limit, and a paste that does not fit is not put in.
Değişiklik, metin alanının sınırının yaptığı gibi bütünüyle geri çevrilir: yazı sınırda durur, sığmayan bir yapıştırma hiç alınmaz.
