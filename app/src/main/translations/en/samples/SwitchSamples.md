# samples/SwitchSamples.kt

> Etiket ve yardım metni
Label and supporting text

> En yalın hâli: `checked` durumu okur, `onCheckedChange` istenen değeri bildirir. İz, etiket ve yardım metni tek bir hedeftir: yazıya basmak da anahtarı çevirir.
At its plainest: the state is read from `checked`, and `onCheckedChange` reports the value asked for. The track, the label and the supporting text are one target: a press on the words turns the switch too.

> Başparmağı sürükle: izin ortasını geçip bırakılırsa anahtar döner. Ortayı geçmeden bırakılırsa yerine kayar ve hiçbir şey bildirilmez.
Drag the thumb: let go of it past the middle of the track and the switch turns. Let go short of the middle and it settles back, and nothing is reported.

> "Bildirimler"
"Notifications"

> "Sipariş güncellemeleri ve hatırlatmalar"
"Order updates and reminders"

> "Wi-Fi"
"Wi-Fi"

> "Konum"
"Location"

> "Yakınınızdaki mağazalar gösterilir"
"Stores near you are shown"

> "Konum kapalıyken mağaza aranamaz"
"Stores cannot be searched while location is off"

> "Kuruluşunuz bunu şart koşuyor"
"Your organisation requires this"

> "İki adımlı giriş"
"Two-step sign-in"

> "Her girişte kısa mesajla bir kod gelir"
"A code is sent by text message at every sign-in"

> "Kaydet"
"Save"

> "Ayarlar kaydedildi"
"Settings saved"

> "Devre dışı"
"Disabled"

> "Salt okunur"
"Read-only"

> "Çevrilmez; yalnızca durumunu gösterir"
"Cannot be turned; it only shows its state"

> "Pil tasarrufu"
"Battery saver"

> "Açıkken izin ve başparmağın rengi dışarıdan verildi; kapalıyken temanınkiler"
"When on, the track's and the thumb's colours are given from outside; when off, they are the theme's"

> "Beyaz başparmak, gölgeli ve kenarsız"
"White thumb, with a shadow and no edge"

> "Büyük iz"
"Large track"

> "Arka plandaki yenilemeleri ve bazı görsel etkileri kısar"
"Cuts back refreshing in the background and some visual effects"

> Etiketsiz: uygulamanın kendi satırında
Without a label: in a row of the app's own

> Sözcükleri başta, anahtarı sonda olan bir satır uygulamanın kendi satırıdır: yazı ayrı bir `PantrixText`'tir, anahtar etiketsizdir. Anahtarın adını TalkBack'e `contentDescription` söyler.
A row with the words at its start and the switch at its end is a row of the app's own: the words are a `PantrixText` of their own, and the switch has no label. `contentDescription` tells TalkBack the switch's name.

> Bu düzende yazı hedefin parçası değildir: basılan yer anahtar ve çevresinde ayrılan dokunma hedefidir.
In this layout the words are no part of the target: what is pressed is the switch and the touch target kept around it.

> Hata
Error

> `error` yardım metnini temanın `danger` rolüne çevirir ve TalkBack'e girdinin geçersiz olduğu söylenir. Anahtarın kendisi renklerini korur: anahtar bir ayardır, yanlış olabilen bir cevap onay kutusunun işidir.
`error` turns the supporting text to the theme's `danger` role, and TalkBack is told the input is invalid. The switch itself keeps its colours: a switch is a setting, and an answer that can be wrong belongs to a checkbox.

> Burada hatayı örnek kendisi hesaplar: anahtar kapalıyken `error` true'dur. Anahtarı aç: metin eski rengine döner.
Here the example works the error out itself: `error` is true while the switch is off. Turn the switch on: the text goes back to the colour it had.

> Bir forma bağlı ayar
A setting bound to a form

> `field` alan `PantrixSwitchButton` bir formun alanına bağlıdır: değerini, hatasını ve adını alandan alır; `checked` ve `onCheckedChange` verilmez. Alanın kimliği otomasyon anahtarıdır: test etiketi `SwitchButton_two_step` olur.
The `PantrixSwitchButton` that takes a `field` is bound to a form's field: its value, its error and its name come from the field; `checked` and `onCheckedChange` are not given. The field's id is the automation key: the test tag is `SwitchButton_two_step`.

> İki adımlı giriş kapalıyken "Kaydet"e bas: `Rules.mustBeTrue` kuralının mesajı yardım metninin yerine geçer ve odak anahtara gider. Anahtarı açıp yeniden dene: uygulamanın snackbar'ı ayarların kaydedildiğini söyler.
Press "Save" while two-step sign-in is off: the message of the `Rules.mustBeTrue` rule takes the place of the supporting text, and the focus goes to the switch. Turn the switch on and try again: the app's snackbar says the settings were saved.

> Devre dışı ve salt okunur
Disabled and read-only

> `enabled = false` anahtarı devre dışı renklerle çizer: basış ve sürükleme almaz, TalkBack'e devre dışı olduğu söylenir. Açık mı kapalı mı olduğunu başparmağın yeri yine gösterir.
`enabled = false` draws the switch in the disabled colours: it takes no press and no drag, and TalkBack is told it is disabled. The thumb's place still shows whether it is on or off.

> `onCheckedChange = null` ise anahtar salt okunurdur: basış, sürükleme ve odak almaz, renkleri değişmez, adını ve durumunu yine söyler.
With `onCheckedChange = null` the switch is read-only: it takes no press, no drag and no focus, its colours do not change, and it still says its name and its state.

> Kendi renkleri
Its own colours

> `colors` yalnızca verilen alanları değiştirir: burada açık izin ve açık başparmağın rengi verildi. Anahtarı kapat: iz, başparmak ve kenar temanın renklerindedir. Arada, başparmak kaydıkça iz ve başparmak bir renkten ötekine döner.
`colors` changes only the fields it is given: here the colours of the track and of the thumb while the switch is on. Turn the switch off: the track, the thumb and the edge are in the theme's colours. In between, the track and the thumb turn from one colour to the other as the thumb slides.

> Uygulamanın moru temanın hiçbir rolünde yok; böyle bir izin üstündeki başparmağın rengini de çağıran verir. Devre dışı bir anahtar, renk verilse de temanın renkleriyle çizilir.
The app's purple is in none of the theme's roles; the colour of the thumb on such a track is the caller's to give as well. A disabled switch is drawn in the theme's colours even when it is given colours.

> Stil
Style

> `style` tek bir anahtarın geometrisini değiştirir. Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir.
`style` changes the geometry of one switch. Only the fields that are given change; the rest comes from the theme's style.

> İlk anahtara üç alan verildi: başparmak hep beyazdır (`thumbAlwaysLight`), altında bir gölge vardır (`thumbShadow`) ve kapalı izin kenarı yoktur (`strokeWidth = 0.dp`). İkincisi daha büyük bir izdir: izin eni ve boyu ile başparmağın üç hâldeki boyu birlikte verildi. Etiketi de `labelStyle` ile temanın `callout`'uyla, kalın yazıldı; iz o yazının ilk satırında durur.
The first switch is given three fields: the thumb is always white (`thumbAlwaysLight`), with a shadow under it (`thumbShadow`), and the track has no edge when it is off (`strokeWidth = 0.dp`). The second is a larger track: the track's width and height and the thumb's size in its three states are given together. Its label is set by `labelStyle` in the theme's `callout`, in bold; the track stands on that type's first line.

> Anahtar sonda
The switch at the end

> Bir ayarlar ekranı: iz etiketin sonunda (`controlPosition = ControlPosition.End`). Satırlar sütunun genişliğini alır (`Modifier.fillMaxWidth()`), izler alt alta, sütunun sonunda durur; uzun bir etiket kalan yerde sarar.
A settings screen: the track at the end of the label (`controlPosition = ControlPosition.End`). The rows take the column's width (`Modifier.fillMaxWidth()`), the tracks stand one under another at the column's end, and a long label wraps in the room left.

> Açık ya da kapalı olan ve hemen uygulanan bir ayar: bir iz, üstünde kayan bir başparmak ve yanındaki etiket. Bildirimler, Wi-Fi, pil tasarrufu gibi. Yanlış olabilen bir cevap için onay kutusu kullanılır: anahtar bir ayardır.
A setting that is on or off and takes effect at once: a track, a thumb that slides on it, and the label beside it. Notifications, Wi-Fi, battery saver and the like. An answer that can be wrong is for a checkbox: a switch is a setting.

> Anahtar kendiliğinden bir şey değiştirmez: `checked` ne diyorsa odur. Basış, tuş ve sürükleme, istenen değeri `onCheckedChange` ile bildirir; durumu çağıran tutar.
The switch changes nothing by itself: it is what `checked` says. A press, a key and a drag report the value asked for through `onCheckedChange`; the caller holds the state.

> **Tek hedef.** İz, etiket ve yardım metni tek bir hedeftir: yazıya basmak da anahtarı çevirir. İz ne kadar küçük olursa olsun satır, 48dp'lik dokunma hedefi kadar yer tutar.
**One target.** The track, the label and the supporting text are one target: a press on the words turns the switch too. The row takes the 48dp touch target, small as the track is.

> **Sürüklenen başparmak.** Başparmak izin ortasını geçip bırakılırsa anahtar açılır, geçmeden bırakılırsa kapanır; başladığı yanda bırakılırsa yerine kayar ve hiçbir şey bildirilmez. Sürükleme okuma yönüyle gider: sağdan sola düzende açık uç soldadır.
**Dragging the thumb.** Let go past the middle of the track, the thumb turns the switch on, and short of the middle it turns it off; let go on the side it started from, it settles back and nothing is reported. The drag runs with the reading direction: in a right-to-left layout the on end is on the left.

> **Ölçüler.** İz 52dp'ye 32dp ve 2dp'lik kenarlıdır. Başparmak kapalıyken 16dp, açıkken 24dp, tutulurken 28dp'dir: kapalıdan açığa büyür, tutulurken daha da büyür.
**Sizes.** The track is 52dp by 32dp, with a 2dp edge. The thumb is 16dp while off, 24dp while on and 28dp while held: it grows from off to on, and more while it is held.

> **Ekran okuyucu.** Tek bir anahtar okunur: adı etiketidir, açık mı kapalı mı olduğu temanın diliyle söylenir. Etiketi olmayan anahtarın adını `contentDescription` verir.
**Screen reader.** One switch is read: its name is its label, and whether it is on or off is said in the theme's language. A switch with no label gets its name from `contentDescription`.

> **Hata.** `error` yalnızca yardım metnini temanın `danger` rolüne çevirir ve TalkBack'e söylenir. Anahtarın kendisi renklerini korur.
**Error.** `error` turns only the supporting text to the theme's `danger` role, and TalkBack is told. The switch itself keeps its colours.

> **Form.** `field` alan `PantrixSwitchButton` değerini, hatasını ve adını formun alanından alır. Kuralın mesajı ilk değişiklikten sonra ya da form gönderilmek istendiğinde görünür ve yardım metninin yerine geçer.
**Form.** The `PantrixSwitchButton` that takes a `field` gets its value, its error and its name from the form's field. The rule's message shows after the first change or on an attempt to submit the form, and takes the place of the supporting text.

> **Salt okunur ve devre dışı.** `onCheckedChange` null ise anahtar salt okunurdur: basış, sürükleme ve odak almaz, adını ve durumunu yine söyler. `enabled = false` anahtarı devre dışı renklerle çizer.
**Read-only and disabled.** With a null `onCheckedChange` the switch is read-only: it takes no press, no drag and no focus, and still says its name and its state. `enabled = false` draws the switch in the disabled colours.

> **Kendi renkleri.** `SwitchColors` açık ve kapalı izin, açık ve kapalı başparmağın ve kenarın rengini ayrı ayrı alır; verilmeyen temanın rolünde kalır. Devre dışı anahtar, renk verilse de temanın renkleriyle çizilir.
**Its own colours.** `SwitchColors` takes the colour of the track on and off, of the thumb on and off, and of the edge, each on its own; one that is left out stays the theme's role. A disabled switch is drawn in the theme's colours even when it is given colours.

> **Stil.** `SwitchStyle` izin enini ve boyunu, başparmağın kapalı, açık ve basılı hâldeki boyunu, kenarın kalınlığını ve başparmağın gölgesini verir. Etiketin yazısını `labelStyle` verir; iz o yazının ilk satırında durur.
**Style.** `SwitchStyle` gives the track's width and height, the thumb's size off, on and pressed, the edge's width and the thumb's shadow. `labelStyle` gives the label's type; the track stands on its first line.

> **Anahtar sonda.** `controlPosition = ControlPosition.End` izi etiketin sonuna koyar, bir ayarlar ekranındaki gibi: satıra bir genişlik verilince iz onun sonunda durur ve etiket kalan yerde sarar.
**The switch at the end.** `controlPosition = ControlPosition.End` puts the track at the end of the label, as a settings screen has it: given a width, the row has the track at its end, and the label wraps in the room left.

> **Hareket.** Başparmak kayar ve iz onunla birlikte `primary` rengine döner. Hareketin azaltıldığı temada ikisi de bir anda olur.
**Motion.** The thumb slides, and the track turns to the `primary` colour with it. In a theme with reduced motion both happen at once.
