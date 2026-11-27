# samples/PlatformSamples.kt

> Bu cihaz
This device

> Bu cihazın kuralları (`rememberPantrixPlatform()`): en küçük dokunma hedefi, odak halkasının kalınlığı ve yalnızca klavyede görünüp görünmediği, halkanın öğesinin ne kadar dışına taştığı. Yüksek karşıtlıklı metni aç: halka 3dp olur. Temanın söylediği kurallar (`PantrixTheme.platform`) başka olabilir: bir bölümün teması kendi kurallarını verebilir.
This device's conventions (`rememberPantrixPlatform()`): the least touch target, the focus ring's width and whether it shows for the keyboard alone, and how far the ring reaches past its element. Turn high contrast text on: the ring becomes 3dp. The conventions the theme tells (`PantrixTheme.platform`) can differ: a part's theme can give its own.

> "En küçük dokunma hedefi: ${device.minTouchTarget.value.toInt()}dp"
"Least touch target: ${device.minTouchTarget.value.toInt()}dp"

> "Odak halkası: ${device.focusRingWidth.written()}, yalnız klavyede: ${yesNo(device.showFocusRingOnlyForKeyboard)}"
"Focus ring: ${device.focusRingWidth.written()}, for the keyboard alone: ${yesNo(device.showFocusRingOnlyForKeyboard)}"

> "Halkanın taştığı yer: ${device.focusRingReach.written()}"
"Where the ring reaches: ${device.focusRingReach.written()}"

> "Temanın dokunma hedefi: ${PantrixTheme.platform.minTouchTarget.value.toInt()}dp"
"The theme's touch target: ${PantrixTheme.platform.minTouchTarget.value.toInt()}dp"

> "Animasyonları kaldır: ${yesNo(systemReduceMotion())}"
"Remove animations: ${yesNo(systemReduceMotion())}"

> "Yüksek karşıtlıklı metin: ${yesNo(systemIsInHighContrast())}"
"High contrast text: ${yesNo(systemIsInHighContrast())}"

> "Renk düzeltme: ${yesNo(systemDifferentiatesWithoutColor())}"
"Colour correction: ${yesNo(systemDifferentiatesWithoutColor())}"

> "Sistemin dili: ${systemPantrixLocale().languageTag}"
"The system's language: ${systemPantrixLocale().languageTag}"

> "UTC'den fark: ${if (hours >= 0) "+" else ""}${if (hours % 1.0 == 0.0) hours.toInt() else hours} saat"
"Offset from UTC: ${if (hours >= 0) "+" else ""}${if (hours % 1.0 == 0.0) hours.toInt() else hours} hours"

> "Dokunma hedefi: ${PantrixTheme.platform.minTouchTarget.value.toInt()}dp · "
"Touch target: ${PantrixTheme.platform.minTouchTarget.value.toInt()}dp · "

> "odak halkası: ${PantrixTheme.platform.focusRingWidth.written()}"
"focus ring: ${PantrixTheme.platform.focusRingWidth.written()}"

> "Ad"
"Name"

> "Bildirimler"
"Notifications"

> "Kaydet"
"Save"

> "${size.width.value.roundToInt()} × ${size.height.value.roundToInt()} dp"
"${size.width.value.roundToInt()} × ${size.height.value.roundToInt()} dp"

> "${tenths / 10}dp"
"${tenths / 10}dp"

> "${tenths / 10}.${tenths % 10}dp"
"${tenths / 10}.${tenths % 10}dp"

> "evet"
"yes"

> "hayır"
"no"

> "Olağan"
"Usual"

> "Yüksek karşıtlık"
"High contrast"

> "Büyük hedefler"
"Large targets"

> // Sağdan okunan bir dilde panelin sonu sol kenarıdır; panel sola doğru büyür.
// In a language read from the right the panel's end is its left edge; the panel grows to the left.

> Sistem ayarları
System settings

> Android'in ayarları, okundukları anda: animasyonları kaldırmak (Erişilebilirlik'te "Animasyonları kaldır"), yüksek karşıtlıklı metin, renk düzeltme, sistemin dili ve saatinin UTC'den farkı. Ayar değişince satırlar da değişir.
Android's settings, as they are when read: removing animations ("Remove animations" in Accessibility), high contrast text, colour correction, the system's language and its clock's offset from UTC. When a setting changes the lines change too.

> Bir bölümün kuralları
A part's conventions

> Bir bölümün kendi kuralları: içteki temaya bir `PantrixPlatform` verildi. "Olağan" Android'in kurallarıdır, `PantrixPlatform.of()`: 48dp ve 2dp'lik halka. "Yüksek karşıtlık" halkayı 3dp yapar, `PantrixPlatform.of(highContrast = true)`. "Büyük hedefler" bir kiosk ya da eldivenle kullanılan bir uygulama içindir: `PantrixPlatform(minTouchTarget = 56.dp)`. Birini seç ve metin alanıyla düğmenin yüksekliğine bak.
A part's own conventions: the inner theme is given a `PantrixPlatform`. "Usual" is Android's conventions, `PantrixPlatform.of()`: 48dp and a ring of 2dp. "High contrast" makes the ring 3dp, `PantrixPlatform.of(highContrast = true)`. "Large targets" is for a kiosk or an app used with gloves: `PantrixPlatform(minTouchTarget = 56.dp)`. Pick one and look at the height of the text field and of the button.

> Yeniden boyutlandırma imleci
Resize pointer

> Bir paneli kenarından sürükleyerek genişletmek, alt kenarından sürükleyerek uzatmak. Tutamacın üstünde işaretçi, sürükleyince neyin değişeceğini söyleyen imleçtir: `pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal)` ve `ResizeVertical`. İmleç bir fareyle ya da bir dokunmatik yüzeyle görünür; üstünde gezinen bir kalem onu `stylusHoverIcon`'dan alır, parmağın altında imleç yoktur, tutamaç yine sürüklenir. Gerçek bir tutamaç klavyeye ve ekran okuyucuya da açık olmalıdır: `PantrixListDetailScaffold(resizable = true)`'nun tutamacı öyledir.
Making a panel wider by dragging its edge and taller by dragging its bottom edge. Over a handle the pointer is the one that says what a drag will change: `pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal)` and `ResizeVertical`. The pointer shows with a mouse or a touchpad; a stylus hovering over the screen takes it from `stylusHoverIcon`, under a finger there is no pointer, and the handle is still dragged. A real handle is open to a keyboard and a screen reader too: the handle of `PantrixListDetailScaffold(resizable = true)` is.

> Ekranın erişilebilirlik kuralları ve Android'in erişilebilirlik ayarları. Tema bunları kendisi okur ve bileşenlere söyler; uygulama da aynı yerden okuyabilir.
The screen's accessibility conventions and Android's accessibility settings. The theme reads them itself and tells the components; the app can read them from the same place.

> **Ekranın kuralları.** `PantrixPlatform` erişilebilirlik kararlarıdır: en küçük dokunma hedefi, 48dp, odak halkasının kalınlığı ve yalnızca klavyede mi görüneceği. `rememberPantrixPlatform()` bu cihazınkini verir ve yüksek karşıtlıklı metin açılınca halkayı kalınlaştırır; `PantrixPlatform.of(…)` ya da kurucusu başka kurallar kurar. `PantrixTheme(platform = …)` onları içindekilere verir.
**The screen's conventions.** `PantrixPlatform` is accessibility decisions: the least touch target, 48dp, the focus ring's width and whether it is shown for the keyboard alone. `rememberPantrixPlatform()` gives this device's, and makes the ring thicker when high contrast text is on; `PantrixPlatform.of(…)` or its constructor builds other conventions. `PantrixTheme(platform = …)` gives them to what is in it.

> **Sistem ayarları.** Animasyonları kaldırmak, yüksek karşıtlıklı metin, renk düzeltme, sistemin dili ve saatinin UTC'den farkı: her biri bir `system…` işlevidir.
**System settings.** Removing animations, high contrast text, colour correction, the system's language and its clock's offset from UTC: each is a `system…` function.

> **İmleç şekilleri.** `PantrixPointerIcons`, sürüklenince bir şeyi büyüten ya da küçülten bir denetimin üstündeki imleçtir: yana ve yukarı aşağı, Android'in kendi çift okları. Compose'un kendi dört imlecinde yoktur.
**Pointer shapes.** `PantrixPointerIcons` is the pointer over a control that makes something larger or smaller when it is dragged: across, and up and down, Android's own double arrows. Compose's own four pointers do not have it.
