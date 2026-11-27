# foundation/token/style/PantrixStyle.kt

> A component's style: the geometry and appearance its preset decides and a brand, a theme or a part of the tree can change.
Bir bileşenin stili: hazır ayarının belirlediği, bir markanın, bir temanın ya da ağacın bir bölümünün değiştirebileceği geometri ve görünüş.

> Every field has an unspecified value (`Dp.Unspecified`, `Float.NaN`, `ShapeSpec.Unspecified`, `null`), so one type is both a complete preset and a partial override, as `TextStyle` is: `ButtonStyle(shape = ShapeRole.Medium)` changes the shape and leaves the other fields to the style underneath.
Her alanın bir "verilmedi" değeri vardır (`Dp.Unspecified`, `Float.NaN`, `ShapeSpec.Unspecified`, `null`); böylece tek bir tür, `TextStyle` gibi, hem eksiksiz bir hazır ayar hem kısmi bir ezmedir: `ButtonStyle(shape = ShapeRole.Medium)` şekli değiştirir, öteki alanları alttaki stile bırakır.

> This style with every field `other` specifies taken from `other`; `null` returns this.
Bu stil, `other`'ın verdiği her alan `other`'dan alınarak; `null` bunu döndürür.

> the interface density's scale, `PantrixDensity.scale`.
arayüz yoğunluğunun ölçeği, `PantrixDensity.scale`.

> This style with its **air** multiplied by the interface density, and nothing else.
Bu stil, **havası** arayüz yoğunluğuyla çarpılmış olarak; başka hiçbir şeyi değil.

> Heights, paddings, gaps and margins scale; strokes, borders, dividers, elevations, icon sizes and dots do not. A compact screen is a screen with less air in it — not one whose hairlines are 0.85 of a hairline, whose icons are blurry, and whose shadows are shallower. That distinction cannot be made generically, which is why every style makes it for itself.
Yükseklikler, iç boşluklar, aralıklar ve kenarlar ölçeklenir; çizgiler, kenarlıklar, ayırıcılar, yükseltiler, ikon boyları ve noktalar ölçeklenmez. Sıkı bir ekran içinde daha az hava olan bir ekrandır; ince çizgileri bir ince çizginin 0,85'i olan, ikonları bulanık ve gölgeleri sığ bir ekran değil. Bu ayrım genel olarak yapılamaz; bu yüzden her stil onu kendisi yapar.

> A scale of `1f` must return a style equal to this one: `PantrixDensity.Comfortable` is the default, and a screenshot baseline recorded at it must not move when this arrives.
`1f` ölçeği bununla eşit bir stil döndürmelidir: `PantrixDensity.Comfortable` varsayılandır ve onda kaydedilmiş bir ekran görüntüsü tabanı bu geldiğinde kımıldamamalıdır.

> Use `scaledForDensity`, which leaves an unspecified dimension unspecified — a partial override has to stay partial through a scaling or it stops being an override and becomes a value.
`scaledForDensity` kullan: verilmemiş bir ölçüyü verilmemiş bırakır. Kısmi bir ezme ölçeklendikten sonra da kısmi kalmalıdır; yoksa ezme olmaktan çıkar, bir değer olur.

> Names a component's style and holds its preset.
Bir bileşenin stilini adlandırır ve hazır ayarını tutar.

> A style declares its key as its companion object, so the style type names itself: `PantrixTheme.style(ButtonStyle)` reads it and `ButtonStyle.override(…)` overrides it. The key lives with its component; nothing in core lists the components.
Bir stil anahtarını eşlik eden nesnesi olarak bildirir; böylece stil türü kendini adlandırır: `PantrixTheme.style(ButtonStyle)` onu okur, `ButtonStyle.override(…)` onu ezer. Anahtar bileşeniyle birlikte durur; çekirdekte bileşenleri sayan bir şey yoktur.

> The style's name, and the first segment of the paths a brand overrides it with: `"button"` in `"button.shape"`.
Stilin adı, ve bir markanın onu ezdiği yolların ilk parçası: `"button.shape"`'teki `"button"`.

> The style a component has when nothing changes it. Complete: every field is specified.
Hiçbir şey değiştirmediğinde bir bileşenin stili. Eksiksizdir: her alanı verilmiştir.

> The fields `overrides` sets for this style, or null when it sets none.
`overrides`'ın bu stil için verdiği alanlar, ya da hiç vermiyorsa null.

> the fields that change, over the style underneath.
değişen alanlar, alttaki stilin üstünde.

> An override of this style, for `pantrixStyles`: `style` names only the fields it changes.
Bu stilin `pantrixStyles` için bir ezmesi: `style` yalnızca değiştirdiği alanları söyler.

> The style in force: its preset, the brand's `componentOverrides`, the theme's and the subtree's `styles`, and then the `density`. What `PantrixTheme.style` returns, for code that has no composition.
Geçerli stil: hazır ayarı, markanın `componentOverrides`'ı, temanın ve alt ağacın `styles`'ı, en son da `density`. Kompozisyonu olmayan kod için `PantrixTheme.style`'ın verdiği.

> Density last and not first, so an application that sets a height gets a scaled height rather than an unscaled one — the setting belongs to the person using the screen, and it applies to whatever the screen decided.
Yoğunluk ilk değil en son gelir: bir yükseklik veren uygulama ölçeklenmemiş değil ölçeklenmiş bir yükseklik alır. Ayar ekranı kullanan kişinindir ve ekranın ne karar verdiyse ona uygulanır.

> A dimension scaled by the interface density.
Arayüz yoğunluğuyla ölçeklenmiş bir ölçü.

> `Dp.Unspecified` is NaN, and NaN times anything is NaN — so this would work without the check. It is here because "unspecified stays unspecified" is the rule that keeps a partial style partial, and a rule that only holds by accident is a rule waiting to stop holding.
`Dp.Unspecified` NaN'dır ve NaN çarpı herhangi bir şey NaN'dır; yani bu, denetim olmadan da çalışırdı. Denetim burada, çünkü "verilmemiş verilmemiş kalır" kısmi bir stili kısmi tutan kuraldır ve yalnızca rastlantıyla tutan bir kural, tutmamayı bekleyen bir kuraldır.
