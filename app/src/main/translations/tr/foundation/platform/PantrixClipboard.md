# foundation/platform/PantrixClipboard.kt

> The clipboard, for plain text.
Pano, düz metin için.

> Compose's own clipboard, `LocalClipboard`, takes what is put on it as Android's `ClipData`, and gives back what is on it the same way. This builds the `ClipData` of a plain text, puts it there, and says whether it got there, and it reads the text out of what the clipboard gives.
Compose'un kendi panosu, `LocalClipboard`, üstüne konanı Android'in `ClipData`'sı olarak alır ve üstündekini yine öyle geri verir. Bu, düz bir metnin `ClipData`'sını kurar, oraya koyar ve oraya varıp varmadığını söyler; panonun verdiğinden de metni okur.

> What the clipboard is like: whether it can be written to and read from, and whether the system shows a copy itself.
Panonun nasıl olduğu: yazılıp okunabildiği ve sistemin bir kopyayı kendisi gösterip göstermediği.

> what is copied.
kopyalanan.

> what the text is, in the app's language: `"Link"`, `"Code"`. The system may show it in its own preview of the copy.
metnin ne olduğu, uygulamanın dilinde: `"Link"`, `"Code"`. Sistem onu kopyanın kendi önizlemesinde gösterebilir.

> Puts `text` on the clipboard as plain text, in place of what was there.
`text`'i panoya düz metin olarak, orada olanın yerine koyar.

> whether the text was put on the clipboard. False where there is no clipboard to write to, and where the system refused the write.
metnin panoya konup konmadığı. Yazılacak bir pano olmayan yerde ve sistemin yazmayı reddettiği yerde false'tur.

> The plain text on the clipboard, for a button that pastes it: the text of the clip's first item, as Android pastes it.
Panodaki düz metin, onu yapıştıran bir düğme için: klibin ilk öğesinin metni, Android'in yapıştırdığı gibi.

> From version 12 on, Android tells its reader with a message of its own when an app reads what another app copied. The reader's own paste, Ctrl+V on a keyboard, is heard with its text by `onPaste`.
Android 12'den itibaren, bir uygulama başka bir uygulamanın kopyaladığını okuyunca Android bunu okuyucusuna kendi mesajıyla söyler. Okuyucunun kendi yapıştırması, bir klavyede Ctrl+V, metniyle birlikte `onPaste` ile duyulur.

> the text, or null where the clipboard holds no text, where there is no clipboard to read from, and where the system refused the read.
metin; panoda metin yoksa, okunacak bir pano yoksa ya da sistem okumayı reddettiyse null.

> The clipboard for plain text, on the device's own: what `LocalClipboard` gives, with the traits of `LocalClipboardTraits`.
Düz metin için pano, cihazın kendisinin üstünde: `LocalClipboard`'ın verdiği, `LocalClipboardTraits`'in huyuyla.

> What the clipboard is like, for whoever copies to it or reads from it: a copy button asks before it says anything, and a paste button before it is shown.
Panonun, ona kopyalayan ya da ondan okuyan için nasıl olduğu: bir kopyalama düğmesi bir şey söylemeden önce sorar, bir yapıştırma düğmesi de gösterilmeden önce.

> Whether there is a clipboard to write to. A test gives a clipboard that has none here.
Yazılacak bir pano olup olmadığı. Bir test burada panosu olmayan bir pano verir.

> Whether the system itself shows what was put on the clipboard. Android does from version 13 on, and asks an app not to say it a second time.
Panoya konanı sistemin kendisinin gösterip göstermediği. Android 13. sürümden itibaren gösterir ve uygulamadan bunu ikinci kez söylememesini ister.

> Whether there is a clipboard to read from. A test gives a clipboard that has none here.
Okunacak bir pano olup olmadığı. Bir test burada panosu olmayan bir pano verir.

> The device's clipboard as it is when asked: written to and read from, and, from Android 13 on, shown by the system in a preview of its own when something is put on it.
Cihazın panosu, sorulduğu andaki hâliyle: yazılır ve okunur, Android 13'ten itibaren de üstüne bir şey konunca sistem onu kendi önizlemesinde gösterir.

> The traits a `PantrixClipboard` goes by. The device's own unless others are given: a test gives others here, as it gives a clipboard of its own through `LocalClipboard`.
Bir `PantrixClipboard`'ın uyduğu huy. Başkası verilmedikçe cihazın kendisininki: bir test burada başkasını verir, `LocalClipboard` ile kendi panosunu verdiği gibi.
