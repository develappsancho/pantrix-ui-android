# foundation/l10n/PantrixTimeWords.kt

> The phrases that count time: "Last 15 minutes", "~ 2 hours ago", "in 3 days".
Zamanı sayan sözler: "Son 15 dakika", "~ 2 saat önce", "3 gün sonra".

> A function for each phrase rather than a template: languages put the number, the unit and the direction in orders of their own, a noun's form follows the number by each language's rules of plurals, and Arabic says two of something by a dual that takes no number. Each function writes its number in the language's own digits.
Her söz için bir kalıp değil bir işlev: diller sayıyı, birimi ve yönü kendi sıralarına koyar, bir adın biçimi sayıya her dilin çoğul kurallarıyla uyar ve Arapça ikiyi sayı almayan bir ikil ile söyler. Her işlev sayısını dilin kendi rakamlarıyla yazar.

> `English`, `Turkish` and `Arabic` come with their packs. A pack given other digits, as `PantrixStrings.Arabic.copy { digits = PantrixStrings.English.digits }`, counts time in those. An app with words of its own, or a fourth language, writes one and gives it with its strings: `PantrixStrings.English.copy { timeWords = MyTimeWords }`; its numbers stay in the digits it writes them in. An amount is a count of units and never less than nought; the phrase says which way it goes.
`English`, `Turkish` ve `Arabic` paketleriyle gelir. Başka rakamlar verilen bir paket, örneğin `PantrixStrings.Arabic.copy { digits = PantrixStrings.English.digits }`, zamanı o rakamlarla sayar. Kendi sözleri olan ya da dördüncü bir dili olan bir uygulama birini yazar ve sözleriyle birlikte verir: `PantrixStrings.English.copy { timeWords = MyTimeWords }`; sayıları onun yazdığı rakamlarla kalır. Bir miktar birimlerin sayısıdır ve hiçbir zaman sıfırdan küçük değildir; ne yöne gittiğini söz söyler.

> "now" inside a phrase: the end of "~ 15 minutes ago to now".
Bir sözün içindeki "şimdi": "~ 15 dakika önceden şimdiye"nin sonu.

> the unit of time named.
adı söylenen zaman birimi.

> The unit alone, in the form that goes with `count`: "minutes" beside a 15, in a choice of units.
Birim tek başına, `count` ile giden biçimiyle: birimler arasında bir seçimde 15'in yanındaki "dakika".

> the number the unit stands beside, which picks its form: "minute" beside a 1, "minutes" beside a 15.
birimin yanında durduğu sayı; birimin biçimini o seçer: İngilizcede 1'in yanında "minute", 15'in yanında "minutes".

> The unit and "ago" beside a number: "minutes ago".
Bir sayının yanında birim ve "önce": "dakika önce".

> The unit and "from now" beside a number: "minutes from now".
Bir sayının yanında birim ve "sonra": "dakika sonra".

> how many of `unit` the range runs back from now: the 15 of "Last 15 minutes".
aralığın şimdiden geriye kaç `unit` gittiği: "Son 15 dakika"daki 15.

> the unit the range is counted in.
aralığın sayıldığı birim.

> A range that ends now: "Last 15 minutes".
Şimdi biten bir aralık: "Son 15 dakika".

> how many of `unit` the range runs on from now: the 15 of "Next 15 minutes".
aralığın şimdiden ileriye kaç `unit` gittiği: "Sonraki 15 dakika"daki 15.

> A range that starts now: "Next 15 minutes".
Şimdi başlayan bir aralık: "Sonraki 15 dakika".

> how many of `unit` the moment lies before now.
anın şimdiden kaç `unit` önce olduğu.

> the unit the moment is counted in.
anın sayıldığı birim.

> A moment before now: "15 minutes ago", or "~ 2 hours ago" where `approximate`.
Şimdiden önce bir an: "15 dakika önce", `approximate` olduğunda "~ 2 saat önce".

> how many of `unit` the moment lies after now.
anın şimdiden kaç `unit` sonra olduğu.

> A moment after now: "in 15 minutes", or "~ in 2 hours" where `approximate`.
Şimdiden sonra bir an: "15 dakika sonra", `approximate` olduğunda "~ 2 saat sonra".

> the unit a moment is rounded to: "minute" in "Round to the minute".
bir anın yuvarlandığı birim: "Dakikaya yuvarla"daki "dakika".

> The switch that rounds a moment: "Round to the minute".
Bir anı yuvarlayan anahtar: "Dakikaya yuvarla".

> A `phrase` whose ends were rounded to `unit`: "Last 15 minutes, rounded to the minute".
Uçları `unit`'e yuvarlanmış bir `phrase`: "Son 15 dakika, dakikaya yuvarlanmış".

> the range's start, already in words: "~ 15 minutes ago".
aralığın başı, sözle yazılmış hâliyle: "~ 15 dakika önce".

> the range's end, already in words: "now".
aralığın sonu, sözle yazılmış hâliyle: "şimdi".

> Two ends of a range, each already in words: "~ 15 minutes ago to now".
Bir aralığın iki ucu, ikisi de söze dökülmüş: "~ 15 dakika önceden şimdiye".

> A noun takes an s unless the count is one: "1 minute", "0 minutes", "15 minutes".
Bir ad, sayı bir olmadıkça s alır: "1 minute", "0 minutes", "15 minutes".

> A noun after a number stays as it is: "15 dakika önce".
Sayıdan sonraki ad olduğu gibi kalır: "15 dakika önce".

> One and two are said by the noun alone, "دقيقة" and "دقيقتين"; 3 to 10 take the plural, "٣ دقائق"; 11 to 99 the singular in the accusative, "١٥ يومًا"; and 100 and more the singular, "١٠٠ يوم". "About" is a word, "حوالي", where the other languages write a tilde.
Bir ve iki yalnızca adla söylenir, "دقيقة" ve "دقيقتين"; 3'ten 10'a çoğul alır, "٣ دقائق"; 11'den 99'a belirtme hâlinde tekil, "١٥ يومًا"; 100 ve fazlası tekil, "١٠٠ يوم". "Yaklaşık" bir sözcüktür, "حوالي": öteki dillerin tilde yazdığı yerde.
