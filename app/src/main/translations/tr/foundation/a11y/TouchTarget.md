# foundation/a11y/TouchTarget.kt

> Reserves at least `min` in the layout without changing what the component draws.
Bileşenin çizdiğini değiştirmeden düzende en az `min` kadar yer ayırır.

> This half of the problem is the easy half. The other half is hit-testing, which Compose takes from `ViewConfiguration.minimumTouchTargetSize` — a fixed value this modifier cannot reach. A component that only applies this modifier lays out at 48dp and still only *responds* within its visual bounds, which is the kind of defect that never shows up in a screenshot.
Sorunun bu yarısı kolay yarısıdır. Öteki yarısı isabet denetimidir; Compose onu `ViewConfiguration.minimumTouchTargetSize`'dan alır: bu değiştiricinin ulaşamadığı sabit bir değer. Yalnızca bu değiştiriciyi uygulayan bir bileşen 48dp yer kaplar ama yine yalnızca görünen sınırlarının içinde *tepki verir*; bu, bir ekran görüntüsünde hiç görünmeyen türden bir kusurdur.

> `PantrixTheme` therefore also overrides `LocalViewConfiguration` with `PantrixViewConfiguration`, so both halves use the same number. The pair is the Foundation-only equivalent of Material 3's `LocalMinimumInteractiveComponentSize`.
Bu yüzden `PantrixTheme` `LocalViewConfiguration`'ı da `PantrixViewConfiguration` ile ezer; iki yarı aynı sayıyı kullanır. İkisi birlikte Material 3'ün `LocalMinimumInteractiveComponentSize`'ının yalnızca Foundation'la kurulmuş karşılığıdır.

> While the theme's diagnostics are on, a component that is given less room than `min` for half a second is reported as `PantrixCheck.SmallTouchTarget`: whatever stands around it laid it out, and lets it be pressed, in less.
Temanın tanılaması açıkken, yarım saniye boyunca `min`'den az yer verilen bir bileşen `PantrixCheck.SmallTouchTarget` olarak bildirilir: çevresinde duran onu daha az yere yerleştirmiştir ve ona daha az bir yerde basılır.

> Makes Compose's hit-test expansion agree with the theme's touch target.
Compose'un isabet payını temanın dokunma hedefine uydurur.

> Provided by `PantrixTheme`; delegates everything except the touch target so future Compose additions to `ViewConfiguration` keep working without a change here.
`PantrixTheme` verir; dokunma alanı dışındaki her şeyi devreder; böylece Compose'un `ViewConfiguration`'a ileride ekleyecekleri burada bir değişiklik olmadan çalışmaya devam eder.

> The configuration everything but the touch target comes from: the one already in effect.
Dokunma alanı dışındaki her şeyin geldiği ayar: zaten geçerli olan.

> The touch target, the same both ways.
Dokunma alanı, iki yönde de aynı.
