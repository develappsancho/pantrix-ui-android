# components/elements/button/Button.kt

> The primary action trigger: six variants, five sizes, a loading state and form submission.
Asıl eylemi başlatan düğme: altı tür, beş boyut, bir yükleniyor hâli ve form gönderme.

> action, submit, call to action, cta, loading, destructive
düğme, buton, eylem, gönder, kaydet, harekete geçirici, yükleniyor, sil

> A button with a text label, the form most buttons take.
Metin etiketli düğme: düğmelerin çoğu bu biçimdedir.

> `variant` picks the colours and `size` the height, padding and label type. `style` overrides the theme's `ButtonStyle` for this button alone: its shape, pressed scale and per-size geometry. The height is the least the button is tall: where a reader's larger type makes the label taller than that, the button grows with it. A pointer over the button lays a light cover of its content colour on it, and a press a stronger one, so that a mouse shows what a click would press.
`variant` renkleri, `size` ise yüksekliği, iç boşluğu ve etiketin yazı stilini seçer. `style` temanın `ButtonStyle`'ını yalnızca bu düğme için ezer: şeklini, basılıyken ölçeğini ve her boyutun geometrisini. Yükseklik düğmenin en az yüksekliğidir: okuyanın büyüttüğü yazı etiketi bundan yüksek yaptığında düğme de etiketle birlikte uzar. Düğmenin üstündeki imleç onun üstüne içerik renginden hafif bir örtü serer, basış daha güçlüsünü: böylece fare bir tıklamanın neye basacağını gösterir.

> `loading` shows a spinner in place of `leadingIcon` and stops clicks, as a submitting `form` does. Given a `form`, a click validates it first: while a field is invalid, `onClick` is not called, and that field takes focus with an error haptic.
`loading`, `leadingIcon`'ın yerine bir spinner gösterir ve basışları durdurur. Gönderilmekte olan bir `form` da aynısını yapar. `form` verilmişse basış önce formu doğrular: bir alan geçersizken `onClick` çağrılmaz, o alan odağı alır ve hata için dokunsal geri bildirim verilir.

> `contentDescription` is read in place of `text`, and not after it: give one only where the label alone does not say what the button does, as a "+" does not.
`contentDescription`, `text`'in yerine okunur, ardından değil: yalnızca etiket tek başına düğmenin ne yaptığını söylemiyorsa verilir, bir "+" gibi.

> the button's label.
düğmenin etiketi.

> what a press does. Given a `form`, it is called once the form is valid.
bir basışın yaptığı. Bir `form` verilmişse form geçerli olunca çağrılır.

> the button's modifier.
düğmenin modifier'ı.

> the button's prominence, and the colours that come with it.
düğmenin öne çıkışı ve onunla gelen renkler.

> the button's height, its padding and the type its label is set in.
düğmenin yüksekliği, iç boşluğu ve etiketinin yazı tipi.

> whether the button can be pressed: one that cannot is drawn in the disabled colours and does nothing.
düğmeye basılıp basılamayacağı: basılamayan düğme devre dışı renklerle çizilir ve hiçbir şey yapmaz.

> whether the button shows a spinner and takes no press while what it began is under way.
düğmenin, başlattığı iş sürerken bir spinner gösterip göstermediği ve basış almadığı.

> true stretches the button across the width it is given, its content in the middle.
true, düğmeyi verilen genişlik boyunca uzatır; içeriği ortada durur.

> what stands before the label: an icon, which a spinner takes the place of while loading.
etiketin önünde duran: bir ikon; yüklenirken yerini bir spinner alır.

> what stands after the label: an arrow, or a count.
etiketin ardında duran: bir ok ya da bir sayı.

> this button's own geometry, merged over the theme's `ButtonStyle`.
bu düğmenin kendi geometrisi, temanın `ButtonStyle`'ının üstüne birleştirilir.

> the button's corners: by default the resolved style's. Given here, it wins over `style`'s.
düğmenin köşeleri: varsayılanı çözülmüş stilinki. Burada verilirse `style`'ınkini ezer.

> this call's own colours, in place of `variant`'s.
bu çağrının kendi renkleri, `variant`'ınkilerin yerine.

> what a screen reader hears in place of `text`; null for the label itself.
ekran okuyucunun `text` yerine duyduğu; etiketin kendisi için null.

> the form the button submits: a press validates it first, and the button takes no press while it is submitting.
düğmenin gönderdiği form: bir basış önce onu doğrular, form gönderilirken düğme basış almaz.

> the button's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
düğmenin etkileşimleri, dışarı taşınmış: odağı, üstündeki işaretçi ve basışları. Bu null olduğunda kendi kaynağını tutar.

> whether the button is words in a line, as a "Resend" under a code field or a "← Back" over a card is: as low as its label and its icons and with no room at its sides, so that its words stand where the text beside it does. It reserves no touch target in the layout: a finger reaches it from the room around, as the platform matches a touch to a target smaller than it needs. Its `variant` is a text button's, and its `size` gives its label's type.
Düğmenin bir satırdaki kelimeler olup olmadığı; bir kod alanının altındaki "Yeniden gönder" ya da bir kartın üstündeki "← Geri" gibi: etiketi ve ikonları kadar alçak, yanlarında boşluk olmadan; böylece kelimeleri yanındaki metnin durduğu yerde durur. Düzende dokunma hedefi ayırmaz: platform bir dokunuşu istediğinden küçük bir hedefle eşlediği için parmak ona çevresindeki boşluktan ulaşır. `variant`'ı bir metin düğmesininkidir, `size`'ı etiketinin yazısını verir.

> the button's automation key: the button is `Button_<tagKey>`, and without one a key of where it is called. Visible text is never the key.
düğmenin otomasyon anahtarı: düğme `Button_<tagKey>`'dır, anahtar yoksa çağrıldığı yerden bir anahtar alır. Görünen metin hiçbir zaman anahtar olmaz.

> Slot form, for content a string cannot express.
Yuvalı biçim: bir metnin anlatamayacağı içerik için.

> `contentDescription` is required here rather than optional, because without the text parameter there is nothing left for a screen reader to fall back on. It is all a screen reader hears of the button: what is in `content` is drawn, and not read after it. `style` is the text form's.
`contentDescription` burada isteğe bağlı değil, zorunludur: metin parametresi olmayınca ekran okuyucunun başvuracağı başka bir şey kalmaz. Ekran okuyucunun düğmeden duyduğu yalnızca odur: `content` içindeki çizilir, ama ardından okunmaz. `style`, metinli biçimin stilidir.

> whether the button takes no press while what it began is under way, and tells a screen reader it is loading. What `content` shows meanwhile is the caller's.
düğmenin, başlattığı iş sürerken basış almayıp almadığı; o sırada ekran okuyucuya yüklendiğini söyler. Bu arada `content`'in ne gösterdiği çağıranın işidir.
