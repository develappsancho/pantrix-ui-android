# foundation/keyboard/PantrixShortcut.kt

> A key and the modifiers held with it: what runs a command from a keyboard plugged into the device, `Ctrl+K`.
Bir tuş ve onunla birlikte basılı tutulan değiştiriciler: cihaza takılı bir klavyeden bir komutu çalıştıran şey, `Ctrl+K`.

> A shortcut is pressed when its key goes down with its modifiers held and no others: `Ctrl+K` is not pressed by `Ctrl+Shift+K`, nor by `Meta+K`, which Android keeps for the system's own shortcuts.
Bir kısayol, tuşu değiştiricileri basılıyken ve başka hiçbiri basılı değilken indiğinde basılmış olur: `Ctrl+K`'ya `Ctrl+Shift+K` basmaz, Android'in sistemin kendi kısayollarına ayırdığı `Meta+K` de basmaz.

> The letters, the digits, the arrows, the function keys, Enter, Escape, Tab, Space, Backspace, Delete, Home, End, the page keys and the common marks have names of their own. Another key is written by its number.
Harflerin, rakamların, okların, işlev tuşlarının, Enter'ın, Escape'in, Tab'ın, boşluğun, Backspace'in, Delete'in, Home'un, End'in, sayfa tuşlarının ve yaygın işaretlerin kendi adları vardır. Başka bir tuş numarasıyla yazılır.

> A mark that each keyboard has on another key is a shortcut by the `character` it types, whichever key and modifiers type it: `?` is Shift and `/` on an English keyboard, and Shift and `*` on a Turkish one.
Her klavyede başka bir tuşta duran bir işaret, hangi tuş ve değiştiriciler yazarsa yazsın, yazdığı `character`'le bir kısayoldur: `?` İngilizce klavyede Shift ve `/`, Türkçe klavyede Shift ve `*`'dır.

> the key that is pressed: `Key.Unknown` for a shortcut that is a `character`.
basılan tuş: bir `character` olan kısayol için `Key.Unknown`.

> whether Ctrl is held.
Ctrl'ün basılı tutulup tutulmadığı.

> whether Shift is held.
Shift'in basılı olup olmadığı.

> whether Alt is held.
Alt'ın basılı tutulup tutulmadığı.

> The character that is typed, or null for a shortcut that is a `key`.
Yazılan karakter, ya da bir `key` olan kısayol için null.

> The `character` typed, by whichever key of the reader's keyboard has it. It takes no modifiers: the ones it is typed with are the keyboard's own. A letter is told from its capital.
Okurun klavyesinde hangi tuştaysa oradan yazılan `character`. Değiştirici almaz: onu yazarken basılanlar klavyenindir. Küçük harf büyüğünden ayrılır.

> `IllegalArgumentException` where nothing is written for it, a space or a line's end. Those are keys, as `Key.Spacebar`.
onun için bir şey yazılmıyorsa, bir boşluk ya da bir satır sonu, `IllegalArgumentException`. Onlar tuştur, `Key.Spacebar` gibi.

> Whether `event` presses this shortcut: its key going down, with its modifiers held and no others, or its `character` being typed, with neither Ctrl nor Meta held.
`event`'in bu kısayolu basıp basmadığı: tuşunun inmesi, değiştiricileri basılıyken ve başka hiçbiri basılı değilken, ya da Ctrl de Meta da basılı değilken `character`'inin yazılması.

> The keys of this shortcut, one to a keycap, in the order they are held: Ctrl, Alt, Shift and the key.
Bu kısayolun tuşları, her biri bir tuş kapağına, basılı tutuldukları sırayla: Ctrl, Alt, Shift ve tuş.

> the words of the reader's language, `PantrixTheme.strings`, for the one key a keyboard writes no name on: the space bar. The other names are those on the keys, in every language.
okurun dilinin sözleri, `PantrixTheme.strings`: klavyenin üstüne ad yazmadığı tek tuş, boşluk tuşu için. Öteki adlar her dilde tuşların üstünde yazanlardır.

> This shortcut written out: `Ctrl+Alt+Shift+K`.
Bu kısayolun yazılışı: `Ctrl+Alt+Shift+K`.

> the words of the reader's language, for the space bar: see `keys`.
okurun dilinin sözleri, boşluk tuşu için: `keys`'e bakın.
