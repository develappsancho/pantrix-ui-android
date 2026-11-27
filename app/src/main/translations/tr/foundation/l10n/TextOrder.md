# foundation/l10n/TextOrder.kt

> How two texts compare in this language: the order a reader of it looks a name up in.
Bu dilde iki yazının nasıl karşılaştırıldığı: o dilin okurunun bir adı aradığı sıra.

> Kotlin compares two texts by the numbers Unicode gives their letters. That is the alphabet of no language: every capital comes before every small letter, and `ç`, `ö` and `ş` come after `z`. This is `java.text.Collator` in its place, which on Android is ICU's under another name, with the rules of every language the system knows.
Kotlin iki yazıyı Unicode'un harflerine verdiği sayılarla karşılaştırır. Bu hiçbir dilin alfabesi değildir: her büyük harf her küçük harften önce gelir, `ç`, `ö` ve `ş` de `z`'den sonra. Bunun yerine `java.text.Collator` gelir; Android'de bu, başka bir ad altında ICU'nunkidir ve sistemin bildiği her dilin kurallarını taşır.

> Letters that differ only in case are held equal, so that `ada` and `Ada` stand together and a sort that keeps equal things as they were, as `sortedWith` does, leaves them in the order they came in. A letter with an accent is told from the one without. Digits are compared as letters are: `10` comes before `9`, and a text of numbers is ordered by its numbers and not by this.
Yalnızca büyüklüğü küçüklüğü farklı olan harfler eşit sayılır; böylece `ada` ile `Ada` yan yana durur ve eşitleri oldukları gibi bırakan bir sıralama, `sortedWith` gibi, onları geldikleri sırada bırakır. Aksanlı bir harf aksansızından ayırt edilir. Rakamlar harfler gibi karşılaştırılır: `10`, `9`'dan önce gelir; sayılardan oluşan bir yazı bununla değil, sayılarıyla sıralanır.

> The order is the system's, and systems do not agree on every letter of every language: a list ordered here and one ordered by a server may differ at a letter or two. A list that has to be in the very order a server has it in is ordered by the server.
Sıra sistemindir, ve sistemler her dilin her harfinde anlaşmaz: burada sıralanan bir liste ile bir sunucunun sıraladığı bir iki harfte ayrılabilir. Tam da bir sunucunun sırasında olması gereken listeyi sunucu sıralar.

> Keep what this returns: making one is not free, and a sort asks it thousands of times. In a composition, `rememberTextOrder` keeps it.
Dönen şeyi sakla: bir tane kurmak bedava değildir ve bir sıralama ona binlerce kez sorar. Bir bileşimde onu `rememberTextOrder` saklar.

> The `textOrder` of `locale`, kept for as long as the language is the same: the theme's own language unless told.
`locale`'in `textOrder`'ı, dil aynı kaldıkça saklanır: söylenmedikçe temanın kendi dili.
