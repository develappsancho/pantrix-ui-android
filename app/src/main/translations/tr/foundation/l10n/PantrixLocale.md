# foundation/l10n/PantrixLocale.kt

> A language, the direction its script runs in, and the day its calendars start a week on. `forLanguageTag` works the direction out from the tag.
Bir dil, yazısının yönü ve takvimlerinin haftayı başlattığı gün. `forLanguageTag` yönü etiketten çıkarır.

> The language as a BCP 47 tag, e.g. `tr`, `en-GB`, `ar`.
BCP 47 etiketi olarak dil, örneğin `tr`, `en-GB`, `ar`.

> The direction the language's script runs in: right to left for Arabic.
Dilin yazısının yönü: Arapça için sağdan sola.

> The day a week starts on in the language's calendars, as ISO 8601 numbers the days: 1 is Monday and 7 is Sunday. Unless given, Monday in Turkish, Saturday in Arabic, and Sunday in English and in every other language. A date picker that is given no first day of its own starts its weeks on this one.
Dilin takvimlerinde haftanın başladığı gün, ISO 8601'in numaralarıyla: 1 Pazartesi, 7 Pazar. Verilmezse Türkçede Pazartesi, Arapçada Cumartesi, İngilizcede ve öteki bütün dillerde Pazar. Kendi ilk günü verilmeyen bir tarih seçici haftalarını bu günden başlatır.

> The day `languageTag`'s calendars start a week on: Monday in Turkish, Saturday in Arabic, Sunday otherwise.
`languageTag`'in takvimlerinin haftayı başlattığı gün: Türkçede Pazartesi, Arapçada Cumartesi, ötekilerde Pazar.

> The primary subtag, lower-cased: `en-GB` -> `en`.
Birincil alt etiket, küçük harfle: `en-GB` -> `en`.

> the text to fold.
küçültülecek metin.

> `text` as a search in this language compares it, a letter for a letter: each letter in its small form, and the dotted and the dotless I as this language has them, `İzmir` as `izmir` and, in Turkish and Azerbaijani, `ISPARTA` as `ısparta`. The folded text is as long as `text`, so that a place found in it is the same place in `text`.
`text`, bu dildeki bir aramanın karşılaştırdığı gibi, harf harf: her harf küçük biçiminde, noktalı ve noktasız I bu dilde nasılsa öyle; `İzmir` `izmir` olur, Türkçede ve Azericede `ISPARTA` da `ısparta`. Küçültülen metin `text` kadar uzundur: onda bulunan bir yer `text`'te de aynı yerdedir.

> the text to look in.
içine bakılacak metin.

> what to look for; an empty one is in every text.
aranan; boş olanı her metinde vardır.

> Whether `text` holds `part`, their letters compared as `fold` gives them: in Turkish `İzmir` holds `izm`, and `Isparta` does not hold `is`.
`text`'in `part`'ı tutup tutmadığı, harfleri `fold`'un verdiği biçimde karşılaştırılarak: Türkçede `İzmir` `izm`'i tutar, `Isparta` `is`'i tutmaz.

> English, written from left to right, its weeks starting on Sunday.
İngilizce: soldan sağa yazılır, haftaları pazar günü başlar.

> Turkish, written from left to right, its weeks starting on Monday.
Türkçe: soldan sağa yazılır, haftaları pazartesi günü başlar.

> Arabic, written from right to left, its weeks starting on Saturday.
Arapça: sağdan sola yazılır, haftaları cumartesi günü başlar.

> the language as a BCP 47 tag, `tr`, `en-GB` or `ar`: its primary subtag decides the direction and the day a week starts on.
dil, bir BCP 47 etiketi olarak: `tr`, `en-GB` ya da `ar`. Birincil alt etiketi yönü ve haftanın başladığı günü belirler.

> Builds a locale from a tag, inferring direction.
Bir etiketten bir dil kurar; yazı yönünü etiketten çıkarır.

> The language in effect, which `PantrixTheme` provides: what `PantrixTheme.locale` reads. Outside a theme, English.
Geçerli dil; `PantrixTheme` sağlar ve `PantrixTheme.locale` bunu okur. Bir temanın dışında İngilizce.
