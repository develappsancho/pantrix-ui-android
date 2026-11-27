# foundation/platform/OnPaste.kt

> Runs `onPaste` with the text the reader pastes, by Ctrl+V on a keyboard, while the focus is on this node or inside it, unless a text field there pastes it into itself.
Okuyucunun bir klavyede Ctrl+V ile yapıştırdığı metinle `onPaste`'i çalıştırır: odak bu düğümdeyken ya da içindeyken, oradaki bir metin alanı metni kendisine yapıştırmadıkça.

> A screen that opens what is pasted, a document or a link, hears the paste this way: it reads the clipboard as the key goes down, as a field does. A shortcut of Ctrl+V (`com.pantrixui.android.foundation.keyboard.onShortcut`) would do as much, but this one hands over the text.
Yapıştırılanı, bir belgeyi ya da bir bağlantıyı açan bir ekran yapıştırmayı böyle duyar: tuş inerken panoyu, bir alanın okuduğu gibi okur. Ctrl+V'nin bir kısayolu (`com.pantrixui.android.foundation.keyboard.onShortcut`) da bu kadarını yapardı, ama bu metni de verir.

> Of two nodes around the focus that hear a paste, the inner one has it. For a paste anywhere in a window, put it on the window's root with `com.pantrixui.android.foundation.keyboard.shortcutRoot`, which holds the focus while nothing else does:
Odağın çevresinde yapıştırmayı duyan iki düğümden içteki onu alır. Bir penceredeki her yerde yapıştırma için pencerenin köküne, başka hiçbir şey odakta değilken odağı tutan `com.pantrixui.android.foundation.keyboard.shortcutRoot` ile birlikte konur:

> whether it hears a paste: one that does not leaves the key to whatever else hears it.
yapıştırmayı duyup duymadığı: duymayan tuşu onu duyan başka neyse ona bırakır.

> called with the pasted text. It is not called where the clipboard holds no text.
yapıştırılan metinle çağrılır. Panoda metin yoksa çağrılmaz.
