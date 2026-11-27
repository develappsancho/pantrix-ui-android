# components/overlay/commandpalette/CommandPaletteStyle.kt

> `PantrixCommandPalette`'s geometry: the panel, where it stands, and the rows of its list.
`PantrixCommandPalette`'in geometrisi: panel, durduğu yer ve listesinin satırları.

> Android has no command palette of its own. The panel is a dialog's, its corners and its shadow as Android's dialog has them, and the rows are Android's list rows, 48dp high. A row is never lower than Android's touch target.
Android'in kendi komut paleti yoktur. Panel bir dialog'unkidir, köşeleri ve gölgesi Android'in dialog'unda olduğu gibi; satırlar Android'in liste satırlarıdır, 48dp yüksekliğinde. Bir satır hiçbir zaman Android'in dokunma hedefinden alçak olmaz.

> The panel stands at the top of the window, `topSpace` below the margin, where a field that is typed in stays while the list under it grows and shrinks.
Panel pencerenin üst kısmında, kenar payının `topSpace` kadar altında durur; içine yazılan alan orada kalır, altındaki liste uzayıp kısalırken.

> The room, the rows' height and the gaps follow the density. The panel's size, its corners, its shadow and the icons do not.
Boşluklar, satırların yüksekliği ve aralar yoğunluğa uyar. Panelin boyutu, köşeleri, gölgesi ve ikonlar uymaz.

> The panel's corners: a step of the brand's shape scale, or a fixed shape.
Panelin köşeleri: markanın şekil ölçeğinden bir adım, ya da sabit bir şekil.

> The widest the panel grows in a wide window.
Panelin geniş bir pencerede büyüyebildiği en geniş hâl.

> The tallest the panel grows in a tall window. A narrower window, and the keyboard, make it less.
Panelin uzun bir pencerede büyüyebildiği en uzun hâl. Daha dar bir pencere ve klavye onu kısaltır.

> The panel's shadow.
Panelin gölgesi.

> The least room between the panel and the window's safe area.
Panel ile pencerenin güvenli alanı arasındaki en az boşluk.

> The room above the panel, past `margin`.
Panelin üstündeki boşluk, `margin`'in ötesinde.

> The least height of a command's row. A larger type makes it taller.
Bir komut satırının en az yüksekliği. Daha büyük bir yazı onu uzatır.

> The room between a row's sides and what it holds, and a heading's.
Bir satırın kenarlarıyla içindekiler arasındaki boşluk, bir başlığınki de.

> The width and height of a command's icon.
Bir komutun ikonunun genişliği ve yüksekliği.

> Between a command's icon, its label and its shortcut.
Bir komutun ikonu, etiketi ve kısayolu arasında.

> What a `PantrixCommandPalette` is painted with, in place of the theme's colours: a colour that is set is used, and one that is left out stays the theme's.
Bir `PantrixCommandPalette`'in temanın renkleri yerine boyandığı renkler: verilen bir renk kullanılır, bırakılan temanınki kalır.

> A `container` given here that is one of the theme's role colours brings the colour the theme pairs with it for what is written on the panel, unless `content` is given too, and a `highlightedContainer` brings its pair for the highlighted row, unless `highlightedContent` is given. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen ve temanın rol renklerinden biri olan bir `container`, panelde yazılanlar için temanın onunla eşlediği rengi getirir, `content` de verilmedikçe; bir `highlightedContainer` de vurgulanan satır için kendi eşini getirir, `highlightedContent` verilmedikçe. Hiçbir rolün sahip olmadığı bir dolgu getirmez: onun üstünde neyin okunacağını vermek çağıranın işidir.

> The panel's fill. The theme's `surface`.
Panelin dolgusu. Temanın `surface`'ı.

> A command's label and its icon, and what is typed. The theme's `textPrimary`, or the colour a role's fill given as `container` gives what stands on it.
Bir komutun etiketi ve ikonu, bir de yazılan. Temanın `textPrimary`'si, ya da `container` olarak verilen bir rol dolgusunun üstünde duranlara verdiği renk.

> The fill behind the command Enter runs. The primary role's `container`.
Enter'ın çalıştırdığı komutun arkasındaki dolgu. Birincil rolün `container`'ı.

> That command's label, icon and shortcut: the colour that reads on `highlightedContainer`. The primary role's `onContainer`.
O komutun etiketi, ikonu ve kısayolu: `highlightedContainer` üstünde okunan renk. Birincil rolün `onContainer`'ı.

> A group's heading, a shortcut and what stands in the list's place when nothing matches. The theme's `textSecondary` on the theme's own grounds, and `content` on another fill.
Bir grubun başlığı, bir kısayol ve hiçbir şey eşleşmediğinde listenin yerinde duran. Temanın kendi zeminlerinde `textSecondary`'si, başka bir dolguda `content`.

> The dimming laid over the app behind the palette, with its own alpha. The theme's `scrim`.
Paletin arkasında uygulamanın üstüne serilen karartma, kendi alfasıyla. Temanın `scrim`'i.
