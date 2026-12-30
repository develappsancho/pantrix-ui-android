# samples/HapticsSamples.kt

> Bileşenlerin dokunsalları
The components' haptics

> Bileşenlerin istediği dokunsallar. İçteki tema cihazın desenlerini çalan ama önce adını yazan bir `PantrixHaptics` alır: anahtarı ve onay kutusunu değiştir, alttaki satır bileşenin ne istediğini söyler ve cihaz titrer.
The haptics the components ask for. The inner theme takes a `PantrixHaptics` that plays the device's patterns but writes their name first: change the switch and the checkbox, and the line underneath says what the component asked for, and the device vibrates.

> "Bildirimler"
"Notifications"

> "Koşulları kabul ediyorum"
"I accept the terms"

> "Son dokunsal: ${last?.name ?: "yok"}"
"Last haptic: ${last?.name ?: "none"}"

> Uygulamanın kendi dokunsalı
The app's own haptic

> Uygulamanın kendi dokunsalı: bir iş bittiğinde ya da bir hata olduğunda uygulama da aynı yerden ister, `LocalPantrixHaptics.current.perform(…)`. Her düğme kendi anlamının desenini çalar.
The app's own haptic: when a job is done or an error happens the app asks from the same place, `LocalPantrixHaptics.current.perform(…)`. Each button plays the pattern of its own meaning.

> Dokunsal geri bildirim: bir bileşen titreşim deseni değil, ne söylediğini ister: bir seçim, açılan ya da kapanan bir anahtar, bir başarı, bir hata. Android o anlamın kendi desenini çalar.
Haptic feedback: a component asks not for a vibration pattern but for what it means: a selection, a switch turned on or off, a success, an error. Android plays its own pattern for that meaning.

> **Anlamlar.** `HapticType` söylenenin adıdır: `Selection`, `ToggleOn`, `ToggleOff`, `Success`, `Warning`, `Error`, `Impact`, `LongPress`, `KeyPress`: sonuncusu uygulamanın kendi çizdiği bir klavyenin tuşudur.
**Meanings.** `HapticType` is the name of what is said: `Selection`, `ToggleOn`, `ToggleOff`, `Success`, `Warning`, `Error`, `Impact`, `LongPress`, `KeyPress`: the last is a key of a keyboard the app draws itself.

> **Cihazın desenleri.** `rememberPlatformHaptics()` cihazın kendi titreşimidir: her anlam Android'in kendi desenini çalar. Bir test ya da önizleme hiçbir şey çalmayanı alır (`PantrixHaptics.NoOp`).
**The device's patterns.** `rememberPlatformHaptics()` is the device's own vibration: each meaning plays Android's own pattern. A test or a preview takes the one that plays nothing (`PantrixHaptics.NoOp`).

> **Temanın.** `PantrixTheme(haptics = …)` bileşenlerin dokunsallarını başka bir yere verir: bir ayardan kapatmak ya da bir testte saymak için. `PantrixTheme.haptics` en yakın temanınkidir.
**The theme's.** `PantrixTheme(haptics = …)` gives the components' haptics somewhere else: to turn them off from a setting, or to count them in a test. `PantrixTheme.haptics` is the nearest theme's.
