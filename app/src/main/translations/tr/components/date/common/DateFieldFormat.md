# components/date/common/DateFieldFormat.kt

> How a date field takes a day: the order of its parts, and the mark that stands between them. The day and the month are two digits each and the year four, whatever the order, so a whole day is eight digits.
Bir tarih alanının bir günü nasıl aldığı: parçalarının sırası ve aralarında duran ayraç. Sıra ne olursa olsun gün ve ay ikişer, yıl dört rakamdır; tam bir gün sekiz rakamdır.

> Only the digits are typed: the field puts the mark in itself as each part is filled, and a press on Backspace after it takes the digit before it away. The order is the field's setting and not a word, so it is no part of the strings pack: what the pack gives a field is the letters its pattern is written in, "DD", "MM" and "YYYY".
Yalnız rakamlar yazılır: alan her parça dolunca ayracı kendisi koyar, ayraçtan sonra Backspace önündeki rakamı siler. Sıra alanın ayarıdır, bir söz değildir, bu yüzden strings paketinin parçası değildir: paketin alana verdiği, düzeninin yazıldığı harflerdir, "GG", "AA" ve "YYYY".

> the order the parts are typed and shown in.
parçaların yazıldığı ve gösterildiği sıra.

> what stands between the parts on the screen: a mark, never a letter, a digit or a space.
ekranda parçaların arasında duran: bir işaret, asla bir harf, bir rakam ya da bir boşluk değil.

> `18.10.2026`: Turkish, German, Russian, Polish and the Nordic languages but Swedish.
`18.10.2026`: Türkçe, Almanca, Rusça, Lehçe ve İsveççe dışındaki İskandinav dilleri.

> `18/10/2026`: British English, French, Spanish, Italian, Portuguese, Greek and Arabic.
`18/10/2026`: İngiltere İngilizcesi, Fransızca, İspanyolca, İtalyanca, Portekizce, Yunanca ve Arapça.

> `10/18/2026`: American English.
`10/18/2026`: Amerikan İngilizcesi.

> `2026-10-18`: ISO 8601, and Swedish and Lithuanian.
`2026-10-18`: ISO 8601, ve İsveççe ile Litvanca.

> The format `locale`'s language writes a day in with digits, and for English its region: the United States and an English with no region name the month first, Canada writes ISO 8601, and the rest of the English speaking world the day first. A language Pantrix knows no order for is given ISO 8601, which reads the same everywhere.
`locale`'ın dilinin bir günü rakamlarla yazdığı biçim, İngilizcede de bölgesininki: ABD ve bölgesiz bir İngilizce ayı önce yazar, Kanada ISO 8601 yazar, İngilizce konuşan dünyanın geri kalanı günü önce. Pantrix'in sırasını bilmediği bir dile ISO 8601 verilir; o her yerde aynı okunur.

> The order a date field takes a day's parts in.
Bir tarih alanının bir günün parçalarını aldığı sıra.

> The day, the month, then the year: `18.10.2026`.
Gün, ay, sonra yıl: `18.10.2026`.

> The month, the day, then the year: `10/18/2026`.
Ay, gün, sonra yıl: `10/18/2026`.

> The year, the month, then the day: `2026-10-18`, as ISO 8601 writes a day.
Yıl, ay, sonra gün: `2026-10-18`, ISO 8601'in bir günü yazdığı gibi.
