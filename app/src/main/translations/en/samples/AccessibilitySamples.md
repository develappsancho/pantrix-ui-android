# samples/AccessibilitySamples.kt

> Kendi kontrolünün odağı ve dokunma alanı
Your own control's focus and touch target

> Kendi kontrolünün odak halkası ve dokunma alanı. Yıldız 24dp'liktir; `minTouchTarget` onu temanın dokunma alanında basılır kılar. Halkayı `focusRing` çizer, temanın `focusRing` renginde ve temanın kalınlığında. Bağlı bir klavyede Tab ile yıldıza gel: halka görünür ve alttaki satır `rememberFocusRingVisible`'ın söylediğini yazar; parmakla basınca halka görünmez.
Your own control's focus ring and touch target. The star is 24dp; `minTouchTarget` makes it pressable in the theme's touch target. `focusRing` draws the ring, in the theme's `focusRing` colour and the theme's width. Come to the star with Tab on a keyboard plugged in: the ring shows, and the line beside it writes what `rememberFocusRingVisible` says; pressed with a finger, the ring does not show.

> "Yıldızlı"
"Starred"

> "Yıldızsız"
"Not starred"

> "Halka görünüyor: ${if (rememberFocusRingVisible(interaction)) "evet" else "hayır"}"
"Ring visible: ${if (rememberFocusRingVisible(interaction)) "yes" else "no"}"

> "Temanın ayarı mı: ${if (configuration is PantrixViewConfiguration) "evet" else "hayır"} · "
"The theme's configuration: ${if (configuration is PantrixViewConfiguration) "yes" else "no"} · "

> "en küçük dokunma alanı ${target.width.value.toInt()} × ${target.height.value.toInt()} dp"
"smallest touch target ${target.width.value.toInt()} × ${target.height.value.toInt()} dp"

> Compose'un dokunma payı
Compose's touch slop

> Compose bir dokunuşu, öğe küçükse çevresindeki payla da o öğeye verir; payı `LocalViewConfiguration` söyler. Tema bu değeri kendi dokunma alanına uydurur: `PantrixViewConfiguration` Compose'un ayarını sarar ve en küçük dokunma alanını temanınkiyle verir. Alttaki satır onu okur.
Where an element is small, Compose gives it a touch in the room around it too; `LocalViewConfiguration` says how much. The theme fits this value to its own touch target: `PantrixViewConfiguration` wraps Compose's configuration and gives the smallest touch target as the theme's. The line underneath reads it.

> Uygulamanın kendi kontrolü için erişilebilirlik yardımcıları: kütüphanenin bileşenlerinin kullandıkları.
Accessibility helpers for the app's own control: the ones the library's components use.

> **Odak halkası.** `Modifier.focusRing(interactionSource, shape, color, width)` öğenin çevresine halkayı çizer; `rememberFocusRingVisible(interactionSource)` halkanın o an görünüp görünmeyeceğini söyler: öğe odakta, üstünde bir modal yok ve tema halkayı yalnız klavyede gösteriyorsa odak klavyeden geldi.
**Focus ring.** `Modifier.focusRing(interactionSource, shape, color, width)` draws the ring around the element; `rememberFocusRingVisible(interactionSource)` says whether the ring is to be seen right now: the element is focused, no modal is over it, and where the theme shows the ring only for the keyboard, the focus came by the keyboard.

> **Dokunma alanı.** `Modifier.minTouchTarget(min)` çizilene dokunmadan düzende en az `min` kadar yer ayırır: 24dp'lik bir ikon 48dp'lik bir alanda basılır. Değeri temadan gelir, `PantrixTheme.platform.minTouchTarget`.
**Touch target.** `Modifier.minTouchTarget(min)` reserves at least `min` in the layout without changing what is drawn: a 24dp icon is pressed in a 48dp area. The value comes from the theme, `PantrixTheme.platform.minTouchTarget`.

> **Compose'un payı.** Tema Compose'un dokunma payını kendi dokunma alanına uydurur: `PantrixViewConfiguration` onu `LocalViewConfiguration`'a verir.
**Compose's slop.** The theme fits Compose's touch slop to its own touch target: `PantrixViewConfiguration` gives it to `LocalViewConfiguration`.
