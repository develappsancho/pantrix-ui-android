# foundation/token/contentcolor/PantrixContentColor.kt

> The colour that text and icons draw in where they are given none, for everything inside whatever provides it. A component that paints a fill provides the colour that reads on it: a solid button its role's `onColor`, a surface filled with a role's colour the one paired with it.
Yazının ve ikonların, kendilerine renk verilmediğinde çizildiği renk. Onu sağlayanın içindeki her şey için geçerlidir. Bir dolgu boyayan bileşen, o dolguda okunan rengi sağlar: dolu bir düğme rolünün `onColor`'ını, bir rolün rengiyle doldurulmuş bir yüzey o renkle eşlenen rengi.

> `Color.Unspecified`, the value the theme starts with, means that nothing around has provided one. It is also what the theme's own grounds provide, a scaffold on the background, a surface, a card: on them each component draws in its own default, `PantrixText` in `textPrimary`, `PantrixIcon` in `onSurface`, `PantrixSpinner` in the brand's colour.
Temanın başlangıç değeri olan `Color.Unspecified`, çevrede hiçbir şeyin renk sağlamadığı anlamına gelir. Temanın kendi zeminleri de bunu sağlar: arka zemindeki bir scaffold, bir yüzey, bir kart. Onların üstünde her bileşen kendi varsayılanıyla çizilir: `PantrixText` `textPrimary` ile, `PantrixIcon` `onSurface` ile, `PantrixSpinner` markanın rengiyle.

> Draws `content` in `color`. What a component wraps its slots in.
`content`'i `color` rengiyle çizer. Bir bileşen yuvalarını bununla sarar.
