# samples/ShortcutsSamples.kt

> Bir ekranın kısayolu
A screen's shortcut

> Bir kısayol: kutu `onShortcut` ile kaydetme kısayolunu dinler ve `shortcutRoot` ile, içinde bir alan odakta değilken odağı kendisi tutar. Kutuya bir kez bas, sonra kısayola bas: sayı artar. Alana yazarken de duyulur, alandan önce. Telefona ya da tablete bir klavye takılıysa çalışır; emülatörde bilgisayarın klavyesi de olur.
A shortcut: the box listens for the save shortcut with `onShortcut`, and with `shortcutRoot` holds the focus itself while no field in it does. Press the box once, then press the shortcut: the count goes up. It is heard while typing in the field too, before the field. It works with a keyboard plugged into the phone or the tablet; on the emulator the computer's keyboard does too.

> "Kaydetmek için ${SAVE.written()}"
"To save, ${SAVE.written()}"

> "Not"
"Note"

> "Kaydedildi: $saved kez"
"Saved: $saved times"

> "Aramak için ${FIND.written()}"
"To search, ${FIND.written()}"

> "Metin"
"Text"

> "Arandı: $found kez"
"Searched: $found times"

> Kısayolun yazılışı
How a shortcut is written

> Bir kısayolun yazılışı. `written()` onu tek bir yazı olarak, `keys()` tuş tuş verir: bir menünün satırına, bir ipucuna ya da tuşları ayrı ayrı çizen `PantrixKeycaps`'e. Basılı tutulanlar hep aynı sırayla gelir, kısayol hangi sırayla kurulmuş olursa olsun: Ctrl, Alt, Shift, en sonda tuş.
How a shortcut is written. `written()` gives it as one text, and `keys()` key by key: for a menu's row, a hint, or a `PantrixKeycaps` that draws the keys apart. The keys held always come in the same order, whatever order the shortcut was built in: Ctrl, Alt, Shift, and the key last.

> Alanın kendi tuşu
The field's own key

> Alanın kendi karşıladığı bir tuş. Alan Ctrl+F'yi kendisi dinler (`onPreviewKeyEvent`) ve olayı kısayola sorar (`isPressedBy`): alana yazarken bu tuşa basılınca alan "f" yazmaz, yalnızca sayı artar. Bir ekranın bütün kısayolları için `onShortcut` yeter; bu, tuşu yalnızca odaktayken karşılayan bir alan içindir.
A key the field answers itself. The field listens for Ctrl+F itself (`onPreviewKeyEvent`) and asks the shortcut about the event (`isPressedBy`): pressing it while typing in the field types no "f", and only the count goes up. `onShortcut` is enough for all the shortcuts of a screen; this is for a field that answers a key only while it has the focus.

> Klavye kısayolları: bir tuş ve onunla basılı tutulanlar. Bir tablete ya da telefona takılan bir klavyeden çalışan komutlar içindir: `Ctrl+S`, `Ctrl+Shift+F`.
Keyboard shortcuts: a key and what is held with it. They are for commands that run from a keyboard plugged into a tablet or a phone: `Ctrl+S`, `Ctrl+Shift+F`.

> **Kısayol.** `PantrixShortcut(Key.S, ctrl = true)` tuşu ve basılı tutulanları söyler; `written()` onu yazıldığı gibi verir (`Ctrl+Alt+Shift+K`), `keys()` tuş tuş. Meta tuşu Android'in kendi kısayollarınındır: bir kısayol onu tutmaz, Meta ile basılan tuş bir kısayolu çalıştırmaz.
**Shortcut.** `PantrixShortcut(Key.S, ctrl = true)` says the key and what is held; `written()` gives it as it is written (`Ctrl+Alt+Shift+K`), `keys()` key by key. The Meta key belongs to Android's own shortcuts: a shortcut does not hold it, and a key pressed with Meta runs no shortcut.

> **Dinlemek.** `Modifier.onShortcut(shortcut) { … }` odak o öğede ya da içindeyken kısayolu dinler, içindeki kontrolden önce: odaktaki bir alan, çalıştırdığı kısayolun harfini yazmaz.
**Listening.** `Modifier.onShortcut(shortcut) { … }` listens for the shortcut while the focus is on the element or inside it, before the control inside: a field with the focus does not type the letter of the shortcut it ran.

> **Odağın kökü.** `Modifier.shortcutRoot()` içinde hiçbir şey odakta değilken odağı kendisi tutar: bir ekranın kısayolları, bir alana basılmadan da duyulur.
**The focus's root.** `Modifier.shortcutRoot()` holds the focus itself while nothing in it does: a screen's shortcuts are heard without a field being pressed.

> **Kendi tuşunu karşılayan alan.** `isPressedBy(event)` bir tuş olayının kısayolu basıp basmadığını söyler: bir alan bir tuşu `onPreviewKeyEvent` ile kendisi karşılar.
**A field that answers its own key.** `isPressedBy(event)` says whether a key event presses the shortcut: a field answers a key itself with `onPreviewKeyEvent`.
