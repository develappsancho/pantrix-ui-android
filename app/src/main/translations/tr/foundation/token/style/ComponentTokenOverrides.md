# foundation/token/style/ComponentTokenOverrides.kt

> A brand's changes to component styles, by path: the first segment names the style and the rest the field, as in `"button.shape"` or `"icon.size"`. Each style reads its own in `PantrixStyleKey.brandOverride`, and a path no style reads changes nothing.
Bir markanın bileşen stillerindeki değişiklikleri, yollarıyla: ilk parça stili, gerisi alanı adlandırır, `"button.shape"` ya da `"icon.size"` gibi. Her stil kendininkileri `PantrixStyleKey.brandOverride`'da okur; hiçbir stilin okumadığı bir yol bir şey değiştirmez.

> The shapes the brand sets, as steps of its shape scale.
Markanın verdiği şekiller, şekil ölçeğinin adımları olarak.

> The sizes the brand sets: heights, paddings, icon sizes.
Markanın verdiği ölçüler: yükseklikler, iç boşluklar, ikon boyları.

> What the brand turns on or off: a bar's hairline (`"navigationBar.divider"`), a switch's thumb that stays light (`"switch.thumbAlwaysLight"`).
Markanın açtığı ya da kapattığı: bir bar'ın ince çizgisi (`"navigationBar.divider"`), bir anahtarın hep açık renkli kalan topu (`"switch.thumbAlwaysLight"`).

> The times the brand sets, in milliseconds: how long a pointer rests before a tooltip (`"tooltip.pointerRestMillis"`).
Markanın verdiği süreler, milisaniye olarak: bir işaretçinin tooltip'ten önce ne kadar beklediği (`"tooltip.pointerRestMillis"`).

> Whether any path belongs to `component`, a style's name such as `"button"`.
Bir yolun `component`'e, `"button"` gibi bir stil adına, ait olup olmadığı.

> The shape set at `path`, or `ShapeSpec.Unspecified`, which leaves the preset's.
`path`'te verilen şekil, ya da hazır ayarınkini bırakan `ShapeSpec.Unspecified`.

> The dimension set at `path`, or `Dp.Unspecified`, which leaves the preset's.
`path`'te verilen ölçü, ya da hazır ayarınkini bırakan `Dp.Unspecified`.

> the style's name and the field, as in `"button.size.small.iconSize"`.
stilin adı ve alan, `"button.size.small.iconSize"` gibi.

> The icon size set at `path`, a fixed size, or `IconSizeSpec.Unspecified`, which leaves the preset's.
`path`'te verilen ikon boyutu, sabit bir boyut olarak, ya da preset'inkini bırakan `IconSizeSpec.Unspecified`.

> Whether what `path` names is on, or null, which leaves the preset's.
`path`'in andığının açık olup olmadığı; ya da null, hazır ayarınkini bırakır.

> The time set at `path`, in milliseconds, or null, which leaves the preset's.
`path`'te verilen süre, milisaniye olarak; ya da null, hazır ayarınkini bırakır.

> No overrides: every style keeps its preset.
Ezme yok: her stil hazır ayarını korur.
