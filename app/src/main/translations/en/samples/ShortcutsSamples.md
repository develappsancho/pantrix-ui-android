# samples/ShortcutsSamples.kt

> Bir ekranın kısayolu
A screen's shortcut

> İki kısayol: kutu `onShortcut` ile kaydetme kısayolunu ve yazılan "?" karakterini dinler, `shortcutRoot` ile de içinde bir alan odakta değilken odağı kendisi tutar. Bir kısayola bas: sayı artar, yardım açılır ya da kapanır. Alana yazarken kaydetme yine duyulur, alandan önce; "?" ise alana yazılır. Telefona ya da tablete bir klavye takılıysa çalışır; emülatörde bilgisayarın klavyesi de olur.
Two shortcuts: the box listens for the save shortcut and for the character "?" with `onShortcut`, and with `shortcutRoot` holds the focus itself while no field in it does. Press a shortcut: the count goes up, the help opens or closes. While typing in the field, saving is still heard, before the field; "?" is typed there. It works with a keyboard plugged into the phone or the tablet; on the emulator the computer's keyboard does too.

> "Kaydet"
"Save"

> "Yardım"
"Help"

> "Not"
"Note"

> "Kaydedildi: $saved kez"
"Saved: $saved times"

> "Yardım açık"
"Help is open"

> "Yardım kapalı"
"Help is closed"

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

> **Bir karakter.** `PantrixShortcut('?')` bir tuşu değil, yazılan karakteri dinler: "?" İngilizce klavyede Shift ve /, Türkçe klavyede Shift ve *'dır. Odaktaki kontrolden sonra duyulur: bir alana yazılan "?" alanındır.
**A character.** `PantrixShortcut('?')` listens for the character that is typed and not for a key: "?" is Shift and / on an English keyboard, and Shift and * on a Turkish one. It is heard after the focused control: a "?" typed in a field is the field's.

> **Odağın kökü.** `Modifier.shortcutRoot()` içinde hiçbir şey odakta değilken odağı kendisi tutar: bir ekranın kısayolları, bir alana basılmadan da duyulur.
**The focus's root.** `Modifier.shortcutRoot()` holds the focus itself while nothing in it does: a screen's shortcuts are heard without a field being pressed.

> **Kendi tuşunu karşılayan alan.** `isPressedBy(event)` bir tuş olayının kısayolu basıp basmadığını söyler: bir alan bir tuşu `onPreviewKeyEvent` ile kendisi karşılar.
**A field that answers its own key.** `isPressedBy(event)` says whether a key event presses the shortcut: a field answers a key itself with `onPreviewKeyEvent`.
