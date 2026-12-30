# samples/LanguageSamples.kt

> Üç paket
Three packs

> Üç paketin sözleri: her satır bir paketin "Kapat"ı, "Yükleniyor"u ve bir sayıyı yazışı. Arapça kendi rakamlarıyla yazar. Paket dilden bulunur: `PantrixStrings.forLocale(PantrixLocale.forLanguageTag("ar-EG"))` Arapçanınkidir.
The words of three packs: each line is a pack's "Close", its "Loading" and how it writes a number. Arabic writes in its own digits. The pack is found from the language: `PantrixStrings.forLocale(PantrixLocale.forLanguageTag("ar-EG"))` is Arabic's.

> "tr"
"tr"

> "en"
"en"

> "ar-EG"
"ar-EG"

> "de-DE"
"de-DE"

> "Ada"
"Ada"

> "Grace"
"Grace"

> "Alan"
"Alan"

> "IŞIK"
"IŞIK"

> "Işıklar Caddesi"
"Işıklar Caddesi"

> "İstiklal Caddesi"
"İstiklal Caddesi"

> "Iğdır"
"Iğdır"

> "ılık su"
"ılık su"

> "Ara"
"Search"

> "${locale.languageTag} · ${locale.fold(query)} · ${found.joinToString().ifEmpty { "—" }}"
"${locale.languageTag} · ${locale.fold(query)} · ${found.joinToString().ifEmpty { "—" }}"

> "Schließen"
"Schließen"

> "Wird geladen"
"Wird geladen"

> "Pro Seite"
"Pro Seite"

> "Gehe zu Seite"
"Gehe zu Seite"

> Pantrix'in bilmediği bir dil
A language Pantrix does not know

> Pantrix'in paketi olmayan bir dil: Almanca. İçteki temaya `PantrixLocale.forLanguageTag("de-DE")` ve İngilizce paketin Almancaya çevrilmiş bir kopyası verildi. Sayfa boyu seçicisi sözünü yeni paketten okur. Alttaki satır dili ve "Kapat"ı doğrudan yerellerden okur (`LocalPantrixLocale`, `LocalPantrixStrings`).
A language Pantrix has no pack for: German. The inner theme was given `PantrixLocale.forLanguageTag("de-DE")` and a copy of the English pack translated into German. The page size picker reads its word from the new pack. The line underneath reads the language and "Close" straight from the locals (`LocalPantrixLocale`, `LocalPantrixStrings`).

> Zamanın sözleri
The words of time

> Zamanın sözleri üç dilde: bir aralık ("son 15 dakika"), yaklaşık bir geçmiş ("~ 2 saat önce") ve bir gelecek ("3 gün sonra"). Türkçede sayıdan sonra ad tekil kalır, İngilizcede çoğul olur, Arapçada sayıya göre değişir.
The words of time in three languages: a range ("last 15 minutes"), an approximate past ("~ 2 hours ago") and a future ("in 3 days"). After a number the noun stays singular in Turkish, takes the plural in English, and changes with the number in Arabic.

> Bir tarih ve bir liste
A date and a list

> Bir tarih ve birkaç ad, her paketin kendi kalıbıyla: `fullDate` haftanın günü olmadan ayın adıyla yazar ("28 Ekim 2026", "October 28, 2026"), `list` adları dilin bağlacıyla bir cümlede birleştirir ("Ada, Grace ve Alan"). Adlardan biri kastedildiğinde `ListConjunction.Or` dilin "veya"sını koyar ("Ada, Grace veya Alan"); `listWithMore` söylemediği adları sonda sayar ("Ada ve 2 tane daha"). Arapça kendi virgülünü ve bağlacını kullanır.
A date and a few names, each in its pack's own pattern: `fullDate` writes the month by its name with no day of the week ("28 Ekim 2026", "October 28, 2026"), and `list` joins names in one sentence with the language's conjunction ("Ada, Grace, and Alan"). Where one of the names is meant, `ListConjunction.Or` puts the language's "or" ("Ada, Grace, or Alan"); `listWithMore` counts the names it does not say at the end ("Ada and 2 more"). Arabic uses its own comma and its own conjunction.

> Dilin harfleriyle arama
Searching by a language's letters

> Dilin harfleriyle aramak: `contains` iki metni temanın dilinin küçük harfleriyle karşılaştırır. Türkçede "İ"nin küçüğü "i", "I"nınki "ı"dır: "IŞIK" "ışık"ı bulur, İngilizcede bulmaz. `fold` bir metni o harflere çevirir; sonuç metinle aynı uzunluktadır, bir eşleşmenin yeri metinde de aynı yerdedir.
Searching by a language's letters: `contains` compares two texts in the small letters of the theme's language. In Turkish the small form of "İ" is "i", and of "I" "ı": "IŞIK" finds "ışık", and in English it does not. `fold` turns a text into those letters; the result is as long as the text, so that a match stands in the same place in the text.

> Bileşenlerin kendiliğinden söyledikleri: "Kapat", "Yükleniyor", "Sayfada", bir ekran okuyucuya söylenen her şey. Tema onları dilinden alır; uygulamanın kendi metinleri uygulamanındır.
What the components say by themselves: "Close", "Loading", "Per page", everything said to a screen reader. The theme takes them from its language; the app's own texts are the app's.

> **Dil.** `PantrixLocale` bir dil ve yazısının yönüdür; `forLanguageTag("ar-EG")` yönü etiketten çıkarır. `PantrixTheme(locale = …)` dili içindekilere verir, `PantrixTheme.locale` en yakın temanınkidir.
**Language.** `PantrixLocale` is a language and the direction of its script; `forLanguageTag("ar-EG")` works the direction out from the tag. `PantrixTheme(locale = …)` gives the language to what is in it, and `PantrixTheme.locale` is the nearest theme's.

> **Sözler.** `PantrixStrings` bileşenlerin sözleridir. Türkçe, İngilizce ve Arapça paketleri gelir (`PantrixStrings.forLocale(locale)`); başka bir dil bir paketin `copy`'siyle verilir: `PantrixTheme(strings = …)`.
**Words.** `PantrixStrings` is the components' words. Turkish, English and Arabic packs come with it (`PantrixStrings.forLocale(locale)`); another language is given by a pack's `copy`: `PantrixTheme(strings = …)`.

> **Zamanın sözleri.** `PantrixTimeWords` zamanı sayan sözlerdir: "Son 15 dakika", "~ 2 saat önce", "3 gün sonra"; bir paketin `timeWords`'ü.
**The words of time.** `PantrixTimeWords` is the words that count time: "Last 15 minutes", "~ 2 hours ago", "in 3 days"; a pack's `timeWords`.
