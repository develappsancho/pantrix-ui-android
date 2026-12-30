# samples/ButtonSamples.kt

> // `show` snackbar kapanınca döner: `submit`'in içinde beklenirse düğme o ana kadar yüklenir.
// `show` returns once the snackbar has closed: awaited inside `submit`, the button would load until then.

> Varyantlar
Variants

> `variant` düğmenin rengini ve ne kadar öne çıktığını seçer. Bir ekranda tek bir `Solid` olur: göz önce ona gider. `Outline`, `Soft` ve `Subtle` ikincil işlerdir; `Text` bir yüzeyi olmayan üçüncül iştir, "Vazgeç" gibi. `Destructive` geri alınamayan işi söyler ve bir dialog'un tek düğmesi olmaz.
`variant` picks the button's colour and how prominent it is. A screen has one `Solid`: the eye goes to it first. `Outline`, `Soft` and `Subtle` are secondary actions; `Text` is a tertiary action with no surface, like "Cancel". `Destructive` says the action cannot be undone, and is never the only button of a dialog.

> "Yeni klasör"
"New folder"

> "Devam et"
"Continue"

> "Yenile"
"Refresh"

> "Kaydedildi"
"Saved"

> "Kaydet"
"Save"

> "Yükleniyor"
"Loading"

> "Devre dışı"
"Disabled"

> "Geri"
"Back"

> "Kod gelmedi mi?"
"No code yet?"

> "Yeniden gönder"
"Resend"

> "Siparişi tamamla"
"Complete order"

> "Alışverişe dön"
"Back to shopping"

> "Onayla"
"Approve"

> "Kampanyaya katıl"
"Join the campaign"

> "Köşeli"
"Square"

> "Az yuvarlak"
"Slightly rounded"

> "Tam yuvarlak"
"Fully rounded"

> "Basınca küçülür"
"Shrinks when pressed"

> "Kalın etiket"
"Bold label"

> "Adım ekle"
"Add step"

> "Beğen, $likes beğeni"
"Like, $likes likes"

> "Beğen"
"Like"

> "Davet edilecek kişinin adını yazın"
"Enter the name of the person to invite"

> "Ad"
"Name"

> "Davet et"
"Invite"

> "Davet gönderildi"
"Invitation sent"

> Boyutlar
Sizes

> `size` beş yükseklikten birini seçer: 24, 32, 40, 48 ve 56 dp. Varsayılan `Medium`'dur. İki uç belirli yerler içindir: `ExtraSmall` sık bir tablo satırında ya da bir alanın yanında, `ExtraLarge` bir telefon ekranının etrafında kurulduğu tek işte.
`size` picks one of five heights: 24, 32, 40, 48 and 56 dp. The default is `Medium`. The two ends are for particular places: `ExtraSmall` in a dense table row or beside a field, `ExtraLarge` for the single action a phone screen is built around.

> Yükseklik düğmenin en az yüksekliğidir. Sistemin yazı boyutu büyütülünce etiket düğmeden uzun olursa düğme onunla birlikte uzar ve etiket kesilmez.
The height is the button's minimum height. When the system's text size is made larger and the label becomes taller than the button, the button grows with it and the label is not cut.

> İkonlu düğmeler
Buttons with icons

> `leadingIcon` etiketin önünde, `trailingIcon` arkasında durur. İkonun rengi verilmez: düğmenin içerik rengini kendiliğinden alır. Süs olduğu için `contentDescription`'ı null'dır; ekran okuyucu yalnızca etiketi okur.
`leadingIcon` stands before the label and `trailingIcon` after it. The icon is given no colour: it takes the button's content colour by itself. Since it is decoration, its `contentDescription` is null; a screen reader reads the label alone.

> Yükleniyor ve devre dışı
Loading and disabled

> `loading` öndeki ikonun yerine bir spinner koyar ve iş bitene kadar basışları durdurur: aynı iş iki kez başlamaz. "Kaydet"e bas: iki saniye yükleniyor görünür, sonra uygulamanın snackbar'ı haber verir.
`loading` shows a spinner in place of the leading icon and stops presses until the action is done: the same action does not start twice. Press "Save": it shows as loading for two seconds, then the app's snackbar lets you know.

> `enabled = false` düğmeyi soluk çizer ve düğme basış almaz. İkisi aynı şey değildir: yüklenen düğme bir işin sürdüğünü, devre dışı olan işin şu an yapılamayacağını söyler.
`enabled = false` draws the button faded, and the button takes no press. The two are not the same thing: a loading button says an action is under way, a disabled one that the action cannot be done right now.

> Satır içi
Inline

> `inline` düğmeyi bir satırdaki kelimeler yapar: etiketi ve ikonu kadar alçaktır, yanlarında boşluk yoktur, böylece kelimeleri yanındaki metnin durduğu yerde durur. Düzende dokunma hedefi ayırmaz, sonraki satırı itmez: Compose, bir parmağın istediğinden küçük bir hedefe çevresindeki dokunuşu da verir. Varyantı bir metin düğmesininkidir, `size` etiketinin yazısını seçer; `loading` onda da çalışır.
`inline` makes the button words in a line: as low as its label and its icon, with no room at its sides, so that its words stand where the text beside it does. It reserves no touch target in the layout and pushes nothing after it away: Compose gives a target smaller than a finger needs the touches around it too. Its variant is a text button's, `size` chooses its label's type, and `loading` works on it as well.

> Tam genişlik
Full width

> `fullWidth` düğmeyi bulunduğu yerin genişliğine yayar: bir formun altındaki gönder düğmesi, bir sheet'in iki düğmesi. Burada sütun en fazla 360dp'dir, düğmeler onu doldurur.
`fullWidth` stretches the button to the width of the space it is in: the submit button under a form, the two buttons of a sheet. Here the column is 360dp at most, and the buttons fill it.

> Başka bir rolde ve kendi renginde
In another role and in a colour of its own

> Bir varyantın renkleri temanın `primary` rolünden gelir, `Destructive`'inkiler `danger` rolünden. `PantrixColor.buttonColors(variant)` aynı varyantı başka bir rolde verir: üst satır `success` rolünde dört varyant.
A variant's colours come from the theme's `primary` role, and `Destructive`'s from the `danger` role. `PantrixColor.buttonColors(variant)` gives the same variant in another role: the top row is four variants in the `success` role.

> Alt satırdaki düğmenin rengi temanın hiçbir rolünde yok: `ButtonColors` dolguyu, içeriğin rengini ve istenirse kenarı doğrudan alır.
The colour of the button in the bottom row is in none of the theme's roles: `ButtonColors` takes the fill, the content's colour and, if wanted, the edge directly.

> Şekil ve stil
Shape and style

> `shape` tek bir düğmenin köşelerini değiştirir: temanın şekillerinden biri ya da herhangi bir `Shape`. `style` ise düğmenin geometrisini ve etiketinin yazısını değiştirir: burada `pressedScale` ile basılıyken küçülen bir düğme ve `ButtonSizeStyle(labelWeight = FontWeight.Bold)` ile etiketi kalın yazılan bir düğme. Yalnızca verilen alanlar değişir, gerisi temanın ve bileşenin kendi stilinden gelir.
`shape` changes the corners of one button: one of the theme's shapes, or any `Shape`. `style` changes the button's geometry and its label's type: here, with `pressedScale`, a button that shrinks while it is pressed, and with `ButtonSizeStyle(labelWeight = FontWeight.Bold)`, a button whose label is set in bold. Only the fields that are given change; the rest comes from the theme's style and the component's own.

> `ButtonStyle(borderDash = …)` kenarı olan bir düğmenin kenarını kesik çizer: bir listenin altında yeni bir şey ekleyen, tam genişlikte "Adım ekle" gibi.
`ButtonStyle(borderDash = …)` draws the edge of a button that has one in dashes: as a full-width "Add step" that adds something under a list.

> Kendi içeriği
Content of its own

> Etiket yerine içerik alan `PantrixButton`: içerik bir satırdır (`RowScope`) ve düğmenin içerik rengiyle çizilir. Burada etiketin yanında basıldıkça artan bir sayaç var.
The `PantrixButton` that takes content instead of a label: the content is a row (`RowScope`) and is drawn in the button's content colour. Here a counter beside the label goes up with every press.

> Bu biçimde `contentDescription` zorunludur: düğmenin içinde ne olursa olsun ekran okuyucu tek bir cümle okur, "Beğen, 12 beğeni".
In this form `contentDescription` is required: whatever is in the button, a screen reader reads one sentence, "Like, 12 likes".

> Bir formu gönderen düğme
A button that submits a form

> `form` verilen düğme formun gönder düğmesidir. Basılınca önce form doğrulanır: alan boşken `onClick` çağrılmaz, alan hatasını gösterir ve odağı alır. Geçerliyse `form.submit` çalışır ve o sürerken düğme kendiliğinden yükleniyor görünür: `loading` ayrıca verilmez.
A button given a `form` is the form's submit button. A press validates the form first: while the field is empty `onClick` is not called, and the field shows its error and takes the focus. If the form is valid, `form.submit` runs, and while it does the button shows as loading by itself: `loading` is not given separately.

> Alanı boş bırakıp "Davet et"e bas, sonra bir ad yazıp yeniden dene.
Leave the field empty and press "Invite", then type a name and try again.

> Bir işi başlatan düğme: kaydet, gönder, sil. Bir ekranın en çok basılan bileşenidir ve Android'in ölçüleriyle çizilir: köşeleri tam yuvarlaktır.
The button that starts an action: save, send, delete. It is the most pressed component of a screen, and it is drawn in Android's geometry: its corners are fully rounded.

> **Altı varyant.** `variant` düğmenin ne kadar öne çıktığını söyler: ekrandaki tek ana iş `Solid`, ikincil işler `Outline`, `Soft` ve `Subtle`, üçüncül işler `Text`, geri alınamayan iş `Destructive`.
**Six variants.** `variant` says how prominent the button is: the one primary action on a screen is `Solid`, secondary actions are `Outline`, `Soft` and `Subtle`, tertiary actions are `Text`, and an action that cannot be undone is `Destructive`.

> **Beş boyut.** `size` yüksekliği, iç boşluğu ve etiketin yazı stilini birlikte seçer: 24dp'den 56dp'ye, 8'er dp arayla. Yükseklik en az yüksekliktir: sistemin yazı boyutu büyütülünce düğme etiketiyle birlikte uzar. Bir tema her boyutun etiketini `ButtonSizeStyle`'ın `labelRole`'üyle temanın başka bir basamağına, `labelWeight`'iyle başka bir kalınlığa taşır.
**Five sizes.** `size` picks the height, the padding and the label's text style together: from 24dp to 56dp, in steps of 8dp. The height is a minimum height: when the system's text size is made larger, the button grows with its label. A theme moves each size's label to another step of the scale with `ButtonSizeStyle`'s `labelRole`, and to another weight with its `labelWeight`.

> **İkonlar.** `leadingIcon` etiketin önünde, `trailingIcon` arkasında durur ve etiketin rengini alır.
**Icons.** `leadingIcon` stands before the label and `trailingIcon` after it, and both take the label's colour.

> **Yükleniyor.** `loading` öndeki ikonun yerine bir spinner koyar ve iş bitene kadar basışları durdurur.
**Loading.** `loading` shows a spinner in place of the leading icon and stops presses until the action is done.

> **Satır içi.** `inline` düğmeyi bir satırdaki kelimeler kadar alçak, yanlarında boşluksuz çizer: bir kod alanının altındaki "Yeniden gönder" ya da bir kartın üstündeki "← Geri". Düzende dokunma hedefi ayırmaz; parmak onu çevresindeki boşluktan bulur.
**Inline.** `inline` draws the button as low as words in a line, with no room at its sides: a "Resend" under a code field or a "← Back" over a card. It reserves no touch target in the layout; a finger finds it from the room around.

> **Form.** `form` verilen düğmeye basılınca önce form doğrulanır: bir alan geçersizken `onClick` çağrılmaz, o alan odağı alır. Form gönderilirken düğme kendiliğinden yükleniyor görünür.
**Form.** A press on a button given a `form` validates the form first: while a field is invalid `onClick` is not called, and that field takes the focus. While the form is being submitted, the button shows as loading by itself.

> **Her rolde.** Varsayılan renk temanın `primary` rolüdür, `Destructive`'te `danger` rolü; `PantrixColor.buttonColors(variant)` aynı varyantı başka bir rolde, `ButtonColors` tamamen kendi renginde verir.
**In any role.** The default colour is the theme's `primary` role, and for `Destructive` the `danger` role; `PantrixColor.buttonColors(variant)` gives the same variant in another role, and `ButtonColors` gives it in a colour entirely its own.

> **Kendi içeriği.** Etiket yerine bir içerik alan ikinci bir `PantrixButton` vardır: bir sayaç, iki satır, bir rozet. Onda `contentDescription` zorunludur.
**Content of its own.** There is a second `PantrixButton` that takes content instead of a label: a counter, two lines, a badge. In that one `contentDescription` is required.

> **Erişilebilirlik.** `contentDescription` etiketin yerine okunur, ardından değil: yalnızca etiket düğmenin ne yaptığını söylemiyorsa verilir, "+" gibi.
**Accessibility.** `contentDescription` is read in place of the label, not after it: give one only where the label does not say what the button does, as a "+" does not.
