# foundation/token/style/PantrixStyles.kt

> Style overrides for any number of components.
İstenen sayıda bileşen için stil ezmeleri.

> Give them to `PantrixTheme(styles = …)` for the whole app, or to `ProvidePantrixStyles` for part of it. A component's style is its preset with the brand's overrides on top, then the theme's, then each enclosing `ProvidePantrixStyles` from the outside in. A parameter such as `PantrixButton(shape = …)` still wins over all of them.
Uygulamanın tamamı için `PantrixTheme(styles = …)`'a, bir bölümü için `ProvidePantrixStyles`'a verilir. Bir bileşenin stili hazır ayarıdır; üstüne markanın ezmeleri, sonra temanınkiler, sonra dıştan içe her `ProvidePantrixStyles` gelir. `PantrixButton(shape = …)` gibi bir parametre yine hepsinden önce gelir.

> `key`'s override, or null when these overrides leave it alone.
`key`'in ezmesi, ya da bu ezmeler ona dokunmuyorsa null.

> These overrides with `other`'s on top: where both set a field, `other` wins.
Bu ezmeler, `other`'ınkiler üstlerinde: ikisi de bir alanı veriyorsa `other` kazanır.

> No overrides: every component keeps its preset and its brand's overrides.
Ezme yok: her bileşen hazır ayarını ve markasının ezmelerini korur.

> Style overrides, one per component. A component given twice gets the later override on top of the earlier one.
Bileşen başına bir stil ezmesi. İki kez verilen bir bileşen sonraki ezmeyi öncekinin üstüne alır.

> the overrides, each made by a style's `override`: `ButtonStyle.override(ButtonStyle(shape = ShapeRole.Medium))`.
ezmeler; her biri bir stilin `override`'ıyla yapılır: `ButtonStyle.override(ButtonStyle(shape = ShapeRole.Medium))`.

> Overrides styles for `content` alone: denser rows on one settings screen, pill buttons in one dialog. The overrides add to those already in effect, the theme's and any enclosing call's, and win where both set a field.
Stilleri yalnızca `content` için ezer: bir ayarlar ekranında daha sık satırlar, bir dialog'da hap biçimli düğmeler. Ezmeler zaten geçerli olanlara, temanınkilere ve dıştaki her çağrınınkilere eklenir; ikisi de bir alanı veriyorsa kazanır.

> the overrides for `content`, made by `pantrixStyles`.
`content` için ezmeler; `pantrixStyles` ile yapılır.

> This shape on the active brand's scale.
Bu şekil, etkin markanın ölçeğinde.
