# samples/RadioSamples.kt

> Bir grup ve seçenekleri
A group and its options

> `PantrixRadioGroup` seçenekleri `label`'ın altında alt alta dizer, en altına `supportingText`'i yazar. Her seçenek bir `RadioOption`'dır; burada her birinin altında ne anlama geldiği yazar. "Mağazadan teslim" seçilemez (`enabled = false`): basılmaz ve ok tuşları onu atlar.
`PantrixRadioGroup` lays the options out one under another below `label`, and writes `supportingText` at the very bottom. Each option is a `RadioOption`; here what each one means is written under it. "Store pickup" cannot be selected (`enabled = false`): a press on it does nothing and the arrow keys skip it.

> Takılı bir klavyeyle dene: Tab gruba bir kez girer ve seçili seçenekte durur. Aşağı ve yukarı ok seçimi ve odağı birlikte taşır, sondan başa döner.
Try it with a keyboard plugged in: Tab enters the group once and stops on the selected option. The down and up arrows move the selection and the focus together, and wrap around from the last option to the first.

> "Teslimat"
"Delivery"

> "Sipariş kargoya verilene kadar değiştirebilirsiniz"
"You can change it until the order ships"

> "Her gün"
"Every day"

> "Haftada bir"
"Once a week"

> "Ayda bir"
"Once a month"

> "Hiç"
"Never"

> "Özet e-postası"
"Digest email"

> "Devam etmek için bir beden seçin"
"Choose a size to continue"

> "Beden"
"Size"

> "Kalıbı dardır; arada kaldıysanız bir büyüğünü seçin"
"Runs small; if you are between sizes, choose the larger one"

> "Sepete ekle"
"Add to cart"

> "Sepete eklendi"
"Added to cart"

> "Bireysel"
"Personal"

> "Fatura adınıza kesilir"
"The invoice is issued in your name"

> "Kurumsal"
"Company"

> "Vergi numarası istenir"
"A tax number is required"

> "Fatura türü"
"Invoice type"

> "Devam etmek için bir tür seçin"
"Choose a type to continue"

> "Sonradan değiştirebilirsiniz"
"You can change it later"

> "Kart"
"Card"

> "Havale"
"Bank transfer"

> "Ödeme"
"Payment"

> "Devre dışı: kayıtlı kartınızla ödenecek"
"Disabled: your saved card will be charged"

> "Salt okunur"
"Read-only"

> "Basılmaz; yalnızca neyin seçildiğini gösterir"
"Cannot be pressed; it only shows what was chosen"

> "Aylık"
"Monthly"

> "Her ay yenilenir; istediğiniz zaman bırakabilirsiniz"
"Renews every month; you can cancel at any time"

> "yearly"
"yearly"

> "Yıllık"
"Yearly"

> "Yılda bir kez ödenir"
"Paid once a year"

> "Sade"
"Plain"

> "Hediye paketi"
"Gift wrap"

> "Paket"
"Wrapping"

> "Seçili halkanın rengi dışarıdan verildi; ötekiler temanın renginde"
"The selected ring's colour was passed in; the others are in the theme's colour"

> "Cam kenarı"
"Window"

> "Koridor"
"Aisle"

> "Koltuk"
"Seat"

> "sonnet"
"sonnet"

> "Standart"
"Standard"

> "Üç ila beş iş günü"
"Three to five working days"

> "Hızlı"
"Express"

> "Ertesi iş günü"
"Next working day"

> "Mağazadan teslim"
"Store pickup"

> "Şehrinizde henüz yok"
"Not available in your city yet"

> "XS"
"XS"

> "S"
"S"

> "M"
"M"

> "L"
"L"

> "XL"
"XL"

> "XXL"
"XXL"

> "claude-sonnet-4-6"
"claude-sonnet-4-6"

> "haiku"
"haiku"

> "claude-haiku-4-5"
"claude-haiku-4-5"

> "Pantrix"
"Pantrix"

> "Sunucunun kendi modeli"
"The server's own model"

> "Dış sağlayıcı"
"Outside provider"

> "Bu sunucunun saklayamadığı bir anahtar ister"
"Needs a key this server can't store"

> Yan yana
Side by side

> `orientation = Orientation.Horizontal` seçenekleri yan yana dizer: satıra sığdığı kadarı yan yana durur, kalanı alt satıra geçer. Halkalar, altlarında bir metin olsun olmasın, etiketlerinin ilk satırında hizalanır.
`orientation = Orientation.Horizontal` lays the options out side by side: as many on a line as the width takes, and the rest on the next line. The rings are aligned on the first line of their labels, whether or not something is written under a label.

> Sol ve sağ ok da seçimi taşır; sağdan sola düzende yönleri değişir. Aşağı ve yukarı ok iki dizilişte de sonraki ve önceki seçenektir.
The left and right arrows move the selection too; in a right-to-left layout they swap directions. The down and up arrows are the next and the previous option in both orientations.

> Bir forma bağlı beden seçimi
A choice of size bound to a form

> `field` alan `PantrixRadioGroup` bir formun alanına bağlıdır: seçimini, hatasını ve adını alandan alır. Yapılması zorunlu bir seçim böyle kurulur: alan null ile başlar ve `Rules.required` taşır. Alanın kimliği otomasyon anahtarıdır: grup `RadioGroup_size`'dır, seçenekleri onun içinde adlandırılır.
The `PantrixRadioGroup` that takes a `field` is bound to a form's field: it gets its selection, its error and its name from the field. This is how a choice that has to be made is built: the field starts at null and carries `Rules.required`. The field's id is the automation key: the group is `RadioGroup_size`, and its options are named inside it.

> Beden seçmeden "Sepete ekle"ye bas: kuralın mesajı yardım metninin yerine geçer, halkalar hata rengine döner ve odak gruba gider. Bedenler yan yana dizildi; tükenen "XL" seçilemez.
Press "Add to cart" without picking a size: the rule's message takes the place of the supporting text, the rings turn to the error colour and the focus goes to the group. The sizes are laid out side by side; "XL" is sold out and cannot be selected.

> Hata
Error

> `error` halkaları ve grubun altındaki metni temanın `danger` rolüne çevirir; TalkBack'e girdinin geçersiz olduğunu grup, bir kez söyler. Seçeneklerin altındaki metinler rengini korur: onlar seçeneğin ne olduğunu söyler, neyin yanlış olduğunu değil.
`error` turns the rings and the text under the group to the theme's `danger` role; the group tells TalkBack that the input is invalid, once. The texts under the options keep their colour: they say what an option is, not what is wrong.

> Burada hatayı örnek kendisi hesaplar: hiçbiri seçili değilken `error` true'dur. Birini seç: halkalar ve alttaki metin eski hâline döner.
Here the example works out the error itself: `error` is true while none is selected. Pick one: the rings and the text below go back to how they were.

> Devre dışı ve salt okunur
Disabled and read-only

> Grubun `enabled = false`'u her seçeneği kapatır; etiket ve yardım metni de devre dışı yazı rengiyle yazılır. Hangi seçeneğin seçili olduğu yine görünür.
The group's `enabled = false` disables every option; the label and the supporting text are written in the disabled text colour too. Which option is selected can still be seen.

> `onClick = null` verilen `PantrixRadioButton` salt okunurdur: basış ve odak almaz, renkleri değişmez, adını ve seçili olduğunu yine söyler.
A `PantrixRadioButton` given `onClick = null` is read-only: it takes no press and no focus, its colours do not change, and it still says its name and that it is selected.

> Tek başına: kartların içinde
On its own: inside cards

> `PantrixRadioButton` tek başına, grubun kuramayacağı bir düzen içindir: burada her seçenek bir kartın içindedir. Seçimi çağıran tutar: her düğme seçili olup olmadığını `selected` ile alır, basılınca `onClick` ile sorar.
On its own, `PantrixRadioButton` is for a layout a group cannot make: here each option is inside a card. The caller holds the selection: each button is told whether it is selected through `selected`, and asks through `onClick` when it is pressed.

> Düğmeler `Modifier.selectableGroup()` taşıyan bir sütunun içindedir: TalkBack onları tek bir seçim olarak duyar. Ok tuşlarıyla gezmek grubun işidir, burada yoktur: her düğme Tab için ayrı bir duraktır.
The buttons are in a column that carries `Modifier.selectableGroup()`: TalkBack hears them as one choice. Moving with the arrow keys is the group's work, and there is none of it here: each button is a separate stop for Tab.

> Kendi renkleri
Its own colours

> `colors` grubun her seçeneğini boyar. Burada yalnızca seçili halkanın rengi verildi (`RadioColors(selected = …)`): seçili halka ve noktası uygulamanın kendi morundadır, ötekiler temanın renginde kalır.
`colors` paints every option of the group. Here only the selected ring's colour was given (`RadioColors(selected = …)`): the selected ring and its dot are in the app's own purple, and the others stay in the theme's colour.

> Bu renkler seçilebilen ve hatasız bir halkanındır. Devre dışı bir seçenek ve hatalı bir grup, renk verilse de temanın renkleriyle çizilir.
These are the colours of a ring that can be selected and is not in error. A disabled option and a group in error are drawn in the theme's colours, even when colours are given.

> Stil
Style

> `style` grubun her seçeneğinin halkasını değiştirir: `size` halkanın, `dotSize` içindeki noktanın boyudur, `strokeWidth` halkanın çizgi kalınlığı. Yalnızca verilen alanlar değişir; gerisi temanın stilinden gelir.
`style` changes the ring of every option of the group: `size` is the size of the ring, `dotSize` that of the dot in it, and `strokeWidth` how thick the ring's line is. Only the fields that are given change; the rest comes from the theme's style.

> Buradaki halka 28dp, noktası 14dp, çizgisi 3dp'dir. Halkanın rengi stilin parçası değildir: o durumdan ve `colors`'tan gelir.
The ring here is 28dp, its dot 14dp and its line 3dp. The ring's colour is not part of the style: it comes from the state and from `colors`.

> Halkalar sonda
The rings at the end

> Halkalar seçeneklerin sonunda (`controlPosition = ControlPosition.End`): alt alta seçenekler grubun genişliğini alır ve halkalar grubun sonunda bir sütunda durur.
The rings at the end of the options (`controlPosition = ControlPosition.End`): options one under another take the group's width, and their rings stand in a column at the group's end.

> Etiketin yazısı
The label's type

> `labelStyle` etiketin yazısıdır; verilmezse temanın `label`'ı. Burada seçenekler birer model adıdır ve kodun yazısıyla yazılır, seçili olanın adı `primary` renginde. Halka, yazı ne olursa olsun etiketin ilk satırında durur. Yazının rengi, düğme etkinken etiketin rengidir; devre dışı bir düğme etiketini devre dışı renkte yazar.
`labelStyle` is the label's type; without it, the theme's `label`. Here the options are models' names and are written in the code's type, the chosen one's name in `primary`. The ring stands on the label's first line whatever the type. The type's colour is the label's while the button is enabled; a disabled button writes its label in the disabled colour.

> Yardımın rengi
The help's colour

> Yardım metninin kendi rengi (`supportingTextStyle`): saklanamayan bir anahtar isteyen sağlayıcının notu uyarı renginde. Renk, düğme etkinken ve hatada değilken geçerlidir; devre dışı düğme onu devre dışı renkte yazar.
The supporting text's own colour (`supportingTextStyle`): the note of a provider that needs a key that cannot be stored, in the warning's colour. The colour holds while the button is enabled and not in error; a disabled button writes it in the disabled colour.

> Birkaç seçenekten biri: bir halka ve yanındaki etiket. Neredeyse her zaman `PantrixRadioGroup` ile kullanılır: grup seçenekleri dizer, ok tuşlarıyla seçimi taşır ve bir formun alanına bağlanır. `PantrixRadioButton` tek başına, grubun kuramayacağı bir düzen içindir: her seçeneğin bir kart olduğu bir liste gibi.
One of several options: a ring and the label beside it. It is almost always used through `PantrixRadioGroup`: the group lays the options out, moves the selection with the arrow keys and binds to a form's field. On its own, `PantrixRadioButton` is for a layout a group cannot make, such as a list where each option is a card.

> Grup kendiliğinden bir şey seçmez: `selected` hangi değeri söylüyorsa o seçilidir. Basış ve ok tuşları, istenen seçeneğin değerini `onSelect` ile bildirir; seçimi çağıran tutar.
The group selects nothing by itself: whichever value `selected` says is the one selected. A press and the arrow keys report, through `onSelect`, the value of the option that is wanted; the caller holds the selection.

> **Seçenekler.** Bir seçenek bir `RadioOption`'dır: değeri, etiketi, etiketin altında ne olduğunu söyleyen metni, seçilebilir olup olmadığı ve otomasyon anahtarı.
**Options.** An option is a `RadioOption`: its value, its label, the text under the label that says what it is, whether it can be selected, and its automation key.

> **Alt alta ya da yan yana.** `orientation` seçenekleri alt alta (`Orientation.Vertical`, varsayılan) ya da yan yana dizer (`Orientation.Horizontal`): satıra sığdığı kadarı yan yana durur, kalanı alt satıra geçer.
**One under another or side by side.** `orientation` lays the options out one under another (`Orientation.Vertical`, the default) or side by side (`Orientation.Horizontal`): as many on a line as the width takes, and the rest on the next line.

> **Klavye.** Takılı bir klavyede grup Tab için tek duraktır: odak seçili seçeneğe, hiçbiri seçili değilken seçilebilen ilk seçeneğe gelir. Ok tuşları sonraki ve önceki seçeneği seçer, sondan başa döner ve seçilemeyeni atlar; sağdan sola düzende sol ve sağ yer değiştirir.
**Keyboard.** On a keyboard plugged in the group is one stop for Tab: the focus comes to the selected option, or to the first option that can be selected while none is. The arrow keys select the next and the previous option, wrap around from the last to the first and skip one that cannot be selected; in a right-to-left layout left and right change places.

> **Tek hedef.** Halka, etiket ve altındaki metin tek bir hedeftir: yazıya basmak da seçer. Halka ne kadar küçük olursa olsun satır, 48dp'lik dokunma hedefi kadar yer tutar.
**One target.** The ring, the label and the text under it are one target: a press on the words selects too. However small the ring is, the row takes up the 48dp touch target.

> **Hata.** `error` halkaları ve grubun altındaki metni temanın `danger` rolüne çevirir; hatayı TalkBack'e grup, bir kez söyler.
**Error.** `error` turns the rings and the text under the group to the theme's `danger` role; the group tells TalkBack of the error, once.

> **Form.** `field` alan `PantrixRadioGroup` seçimini, hatasını ve adını formun alanından alır. Yapılması zorunlu bir seçim, null ile başlayan bir alan ve `Rules.required` ile kurulur.
**Form.** The `PantrixRadioGroup` that takes a `field` gets its selection, its error and its name from the form's field. A choice that has to be made is built with a field that starts at null and `Rules.required`.

> **Devre dışı ve salt okunur.** `RadioOption(enabled = false)` tek bir seçeneği, grubun `enabled = false`'u hepsini kapatır. `onClick`'i null olan `PantrixRadioButton` salt okunurdur: basış ve odak almaz, seçili olduğunu söyler.
**Disabled and read-only.** `RadioOption(enabled = false)` disables a single option, and the group's `enabled = false` all of them. A `PantrixRadioButton` whose `onClick` is null is read-only: it takes no press and no focus, and says whether it is selected.

> **Kendi renkleri ve stil.** `RadioColors` seçili ve seçili olmayan halkanın rengini, `RadioStyle` halkanın ve içindeki noktanın boyunu ve çizgi kalınlığını verir. Halka 20dp, noktası 10dp, çizgisi 2dp'dir.
**Its own colours and style.** `RadioColors` gives the colour of the selected ring and of the unselected one; `RadioStyle` gives the size of the ring, the size of the dot in it and the thickness of the line. The ring is 20dp, its dot 10dp and its line 2dp.

> **Halka sonda.** `controlPosition = ControlPosition.End` halkayı etiketin sonuna koyar; alt alta bir grupta seçenekler grubun genişliğini alır ve halkalar bir sütunda durur.
**The ring at the end.** `controlPosition = ControlPosition.End` puts the ring at the end of the label; in a group one under another, the options take the group's width and the rings stand in a column.

> **Ekran okuyucu.** Her seçenek, seçili olup olmadığını söyleyen bir radyo düğmesidir; grubun adı `label`'dır. Tek başına kullanılan düğmeler `Modifier.selectableGroup()` içine alınır ki tek bir seçim olarak duyulsun.
**Screen reader.** Each option is a radio button that says whether it is selected; the group's name is `label`. Buttons used on their own are wrapped in `Modifier.selectableGroup()`, so that they are heard as one choice.

> **Hareket.** Seçilen halkanın noktası büyür ve halka onunla birlikte `primary` rengine döner. Hareketin azaltıldığı temada ikisi de bir anda olur.
**Motion.** The dot of a ring that is selected grows, and the ring turns to the `primary` colour with it. In a theme with reduced motion both happen at once.
