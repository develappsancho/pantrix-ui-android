# components/data/codeeditor/CodeSearch.kt

> What is looked for in a code editor's text: `text`, as it is written or as a regular expression, within a line.
Bir kod editörünün metninde aranan: `text`; yazıldığı gibi ya da bir düzenli ifade olarak, bir satırın içinde.

> A match never runs over the end of a line, and a match of no characters is passed over.
Bir eşleşme hiçbir zaman bir satırın sonunu aşmaz; hiç karakteri olmayan bir eşleşme de atlanır.

> What is looked for. Nothing is found for an empty one.
Aranan. Boşsa hiçbir şey bulunmaz.

> Whether a capital matches only a capital, and a small letter only a small one.
Büyük harfin yalnızca büyük harfle, küçük harfin de yalnızca küçük harfle eşleşip eşleşmediği.

> Whether a match stands only where no letter, digit or underscore is beside it.
Bir eşleşmenin yalnızca yanında harf, rakam ya da alt çizgi olmayan yerde bulunup bulunmadığı.

> Whether `text` is a regular expression, read as Java's regular expressions read it.
`text`'in, Java'nın düzenli ifadelerinin okuduğu gibi okunan bir düzenli ifade olup olmadığı.

> Whether `text` can be looked for: it is not a regular expression, or it is one that can be read.
`text`'in aranıp aranamayacağı: ya bir düzenli ifade değildir ya da okunabilen bir düzenli ifadedir.

> Selects the first match of `search` after the selection, or the last one before it where the search goes `backwards`, going on from the other end of the text where there is none, and returns it. Nothing is selected, and nothing returned, where the text has no match or `search` cannot be looked for.
`search`'ün seçimden sonraki ilk eşleşmesini, arama `backwards` gidiyorsa seçimden önceki son eşleşmesini seçer; orada yoksa metnin öbür ucundan sürdürür ve seçtiğini döndürür. Metinde eşleşme yoksa ya da `search` aranamıyorsa hiçbir şey seçilmez ve hiçbir şey döndürülmez.

> The matches of `search` in the text, in their order, as many as `limit` at most.
`search`'ün metindeki eşleşmeleri; sırasıyla ve en çok `limit` kadar.

> Puts `replacement` in place of the selection where it is a match of `search`, and selects the next match; selects the next match alone where the selection is none. Returns the match selected, or nothing where there is none.
Seçim `search`'ün bir eşleşmesiyse yerine `replacement`'ı koyar ve sonraki eşleşmeyi seçer; seçim bir eşleşme değilse yalnızca sonraki eşleşmeyi seçer. Seçilen eşleşmeyi döndürür; eşleşme yoksa hiçbir şey döndürmez.

> In a regular expression's `replacement`, `$1` stands for what its first group matched, `$0` for the whole match, and `$$` for a dollar sign.
Düzenli ifadeyle yapılan bir aramada `replacement` içinde `$1` ilk grubun eşleştiği metnin, `$0` eşleşmenin tamamının, `$$` de bir dolar işaretinin yerini tutar.

> Puts `replacement` in place of every match of `search`, as one step of the history, and returns how many were replaced. In a regular expression's `replacement`, `$1` stands for what its first group matched, as in `replaceNext`.
`search`'ün her eşleşmesinin yerine, geçmişin tek bir adımı olarak `replacement`'ı koyar ve kaç tanesinin değiştirildiğini döndürür. Düzenli ifadeyle yapılan bir aramada `replacement` içinde `$1`, `replaceNext`'te olduğu gibi, ilk grubun eşleştiği metnin yerini tutar.
