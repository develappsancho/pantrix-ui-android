# components/elements/radiobutton/RadioButton.kt

> One option of a choice of one, with a label, supporting text and an error state; PantrixRadioGroup lays several out and moves the selection with the arrow keys.
Tek seçimli bir seçimin bir seçeneği, etiketi, yardım metni ve hata hâliyle; PantrixRadioGroup birkaçını dizer ve seçimi ok tuşlarıyla taşır.

> option, single choice, choice, exclusive option
radyo düğmesi, seçenek, tek seçim, seçim

> A choice of one among a few options, one under another or side by side, controlled or bound to a form's field; the arrow keys move the selection.
Birkaç seçenek arasından tek bir seçim, alt alta ya da yan yana; denetimli ya da bir formun alanına bağlı; ok tuşları seçimi taşır.

> single choice, option group, choice, exclusive selection, options list
radyo grubu, tek seçim, seçenek grubu, seçenek listesi, seçim

> A radio button: a ring that is selected or not, and the label it is the ring of. One of several, of which one is chosen.
Bir radyo düğmesi: seçili ya da seçili olmayan bir halka ve o halkanın etiketi. Biri seçilen birkaç seçenekten biridir.

> It is almost always used through `PantrixRadioGroup`, which lays the options out, moves the selection with the arrow keys and binds it to a form's field. On its own it is for options in a layout a group cannot make, such as a card for each: wrap them in `Modifier.selectableGroup()`, so that a screen reader hears them as one choice.
Neredeyse her zaman `PantrixRadioGroup` ile kullanılır: grup seçenekleri dizer, seçimi ok tuşlarıyla taşır ve bir formun alanına bağlar. Tek başına, bir grubun kuramayacağı bir düzendeki seçenekler içindir, her seçeneğin bir kart olduğu bir düzen gibi. Böyle seçenekler `Modifier.selectableGroup()` içine alınır ki ekran okuyucu onları tek bir seçim olarak duysun.

> The ring, the label and the supporting text are one target. A press anywhere on them asks for the option, since on a phone the words are most of what a finger can hit, and a screen reader hears one radio button, named by its label, that says whether it is selected. The ring stands on the label's first line, however many lines the label and the supporting text run to. The row takes the theme's touch target, small as the ring is.
Halka, etiket ve yardım metni tek bir hedeftir. Bunların herhangi bir yerine basmak seçeneği ister, çünkü telefonda parmağın basabildiği yerin çoğu yazıdır. Ekran okuyucu da adı etiketi olan ve seçili olup olmadığını söyleyen tek bir radyo düğmesi duyar. Etiket ve yardım metni kaç satır sürerse sürsün halka, etiketin ilk satırında durur. Halka ne kadar küçük olursa olsun satır, temanın dokunma hedefi kadar yer tutar.

> Without `onClick` the radio button is read-only: it takes no press, no focus and no touch target, and still says its name and whether it is selected. `error` turns the ring and the supporting text to the danger role and is announced. Selecting grows the dot and turns the ring to the primary role's colour together, and unselecting takes both back: at once under reduced motion.
`onClick` olmadan radyo düğmesi salt okunurdur: basış ve odak almaz, dokunma hedefi ayırmaz, adını ve seçili olup olmadığını yine söyler. `error` halkayı ve yardım metnini danger rolüne çevirir ve duyurulur. Seçilince nokta büyür ve halka onunla birlikte primary rolünün rengine döner, seçim kalkınca ikisi de geri döner. Azaltılmış harekette ikisi de bir anda olur.

> whether this is the option chosen.
Bu seçeneğin seçili olup olmadığı.

> called when the user presses the radio button, selected already or not. The radio button changes nothing by itself: it is selected when `selected` says so. Null makes it read-only.
Kullanıcı radyo düğmesine basınca çağrılır, düğme zaten seçili olsa da olmasa da. Radyo düğmesi kendiliğinden bir şey değiştirmez: `selected` ne diyorsa odur. Null verilirse salt okunur olur.

> the row's modifier.
Satırın modifier'ı.

> whether the radio button can be selected. One that cannot is drawn in the disabled colours and says so.
Radyo düğmesinin seçilip seçilemeyeceği. Seçilemeyen düğme devre dışı renklerle çizilir ve devre dışı olduğunu söyler.

> the text beside the ring: part of the target, and the radio button's name for a screen reader.
Halkanın yanındaki metin: hedefin parçasıdır ve ekran okuyucu için radyo düğmesinin adıdır.

> help under the label, in a smaller type: the message, while `error` is true.
Etiketin altında, daha küçük bir yazıyla duran yardım. `error` true iken mesajın kendisidir.

> whether the choice is wrong or missing: the ring and the supporting text turn to the danger role, and a screen reader is told the input is invalid.
Seçimin yanlış ya da eksik olup olmadığı: halka ve yardım metni danger rolüne döner, ekran okuyucuya girdinin geçersiz olduğu söylenir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this radio button's own colours: the ones it sets, with the theme's for the rest. A disabled ring and one in error keep the theme's.
Bu radyo düğmesinin kendi renkleri: verdiği renkler kullanılır, gerisi temanınkilerdir. Devre dışı bir halka ve hatalı bir halka temanın renklerinde kalır.

> what a screen reader says for the radio button: its name where it has no `label`, as in a card that is the option, or in place of the label.
Ekran okuyucunun radyo düğmesi için söylediği söz: `label` yoksa düğmenin adıdır, seçeneğin kendisi olan bir kartta olduğu gibi. `label` varsa onun yerine söylenir.

> the radio button's interactions, hoisted. It keeps a source of its own when this is null.
Radyo düğmesinin dışarı taşınan etkileşimleri. Null ise düğme kendi kaynağını tutar.

> where the ring stands: before the label, as a list of choices has it, or after it. After it, the ring is at the end of the width the row is given, `Modifier.fillMaxWidth()` lining it up with the others, or right after the label where the row is given none; the label wraps in what the ring leaves.
halkanın durduğu yer: bir seçenek listesindeki gibi etiketin önü ya da arkası. Arkasındaysa halka satıra verilen genişliğin sonunda durur, `Modifier.fillMaxWidth()` onu ötekilerle hizalar; satıra genişlik verilmemişse etiketin hemen ardındadır. Etiket halkanın bıraktığı yerde sarar.

> the type the label is set in: the theme's `label` unless given, as a name in the code's type for an option that is code. The ring stands on its first line at any size. A colour in it is the label's while the radio button is enabled; a disabled one writes it in the disabled colour.
Etiketin yazısı: verilmezse temanın `label`'ı; kod olan bir seçenek için kodun yazısıyla bir ad gibi. Halka, boyu ne olursa olsun onun ilk satırında durur. İçindeki bir renk, radyo düğmesi etkinken etiketin rengidir; devre dışı biri onu devre dışı renkte yazar.

> the type `supportingText` is set in: the theme's `footnote` unless given. A colour in it is the help's while the radio button is enabled and not in error, as a warning's colour for an option that needs something more; a disabled one writes it in the disabled colour, and one in error in the danger role's.
`supportingText`'in yazıldığı yazı: verilmezse temanın `footnote`'u. İçindeki bir renk, radyo düğmesi etkinken ve hatada değilken yardımın rengidir; daha fazlasını isteyen bir seçenek için uyarının rengi gibi. Devre dışı olan onu devre dışı renkte, hatada olan tehlike rolününkinde yazar.

> the radio button's automation key: the row is `RadioButton_<tagKey>`. A press is reported as a `RadioButton` event, and never by its label.
Radyo düğmesinin otomasyon anahtarı: satır `RadioButton_<tagKey>`'dir. Bir basış `RadioButton` olayı olarak bildirilir, etiketiyle hiçbir zaman bildirilmez.

> A group of radio buttons: a choice of one among `options`, under a label, with help or an error's message below.
Bir radyo düğmeleri grubu: `options` arasından birinin seçimi. Üstünde bir etiket, altında yardım metni ya da bir hatanın mesajı durur.

> The options stand one under another, or side by side with `Orientation.Horizontal`: as many on a line as the width takes, and the rest on the next. Each is a `PantrixRadioButton`, with the ring on the first line of its label.
Seçenekler alt alta durur, `Orientation.Horizontal` ile yan yana: genişliğe sığdığı kadarı bir satırda, kalanı sonraki satırda. Her biri, halkası etiketinin ilk satırında duran bir `PantrixRadioButton`'dır.

> The group is one stop for Tab, on the selected option, as the radio group pattern of WAI-ARIA has it: the first option that can be selected, while none is. The arrow keys choose the next and the previous option, left and right the other way round in a right-to-left layout, wrapping around and skipping an option that is disabled. They choose and do not only move: while an option has the focus, the focus goes with the selection, whoever makes it, so that the option a screen reader is on is the one chosen. A press on an option takes the focus to it, where a press can.
Grup, WAI-ARIA'nın radyo grubu kalıbındaki gibi, Tab için tek duraktır ve durak seçili seçenektedir: hiçbiri seçili değilken seçilebilen ilk seçenekte. Ok tuşları sonraki ve önceki seçeneği seçer, sağdan sola düzende sol ve sağ yer değiştirir. Sondan başa dönerler ve devre dışı bir seçeneği atlarlar. Yalnızca odağı taşımazlar, seçerler: bir seçenek odaktayken odak, seçimi kim yaparsa yapsın, seçimle birlikte gider. Böylece ekran okuyucunun üstünde durduğu seçenek, seçili olandır. Basışın odağı taşıyabildiği yerde, bir seçeneğe basmak odağı o seçeneğe götürür.

> For a screen reader each option is a radio button that says whether it is selected, in one group named by `label`. `error` is announced by the group, once, and turns every ring and the group's message to the danger role.
Ekran okuyucu için her seçenek, adı `label` olan tek bir grubun içinde, seçili olup olmadığını söyleyen bir radyo düğmesidir. `error` her halkayı ve grubun mesajını danger rolüne çevirir ve grup onu bir kez duyurur.

> the options, in order.
Seçenekler, sırasıyla.

> the value of the selected option. Null, or a value no option has, selects none.
Seçili seçeneğin değeri. Null ya da hiçbir seçeneğin taşımadığı bir değer hiçbirini seçmez.

> called with the value of the option the user chose, by a press or by the keys. The group selects nothing by itself: an option is selected when `selected` says so. A press on the option that is selected asks again, and an arrow key only ever asks for another option.
Kullanıcının bir basışla ya da tuşlarla seçtiği seçeneğin değeriyle çağrılır. Grup kendiliğinden bir şey seçmez: `selected` hangi değeri söylüyorsa o seçenek seçilidir. Seçili olan seçeneğe basmak onu yeniden ister, bir ok tuşu ise yalnızca başka bir seçeneği ister.

> the group's modifier.
Grubun modifier'ı.

> `Orientation.Vertical` for one option under another, `Orientation.Horizontal` for side by side.
Alt alta seçenekler için `Orientation.Vertical`, yan yana seçenekler için `Orientation.Horizontal`.

> false disables every option, and writes the label and the supporting text in the disabled text colour.
False verilirse her seçenek devre dışı kalır, etiket ve yardım metni de devre dışı yazı rengiyle yazılır.

> what the choice is, written over the options: the group's name for a screen reader.
Seçimin ne olduğunu söyler ve seçeneklerin üstüne yazılır: ekran okuyucu için grubun adıdır.

> help under the options, in a smaller type: the message, while `error` is true.
Seçeneklerin altında, daha küçük bir yazıyla duran yardım metni: `error` true iken mesajın kendisidir.

> whether the choice is wrong or missing: the rings and the supporting text turn to the danger role, and a screen reader is told the input is invalid.
Seçimin yanlış ya da eksik olup olmadığı: halkalar ve yardım metni danger rolüne döner, ekran okuyucuya girdinin geçersiz olduğu söylenir.

> this call's own style, the one every option is drawn with: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili, her seçeneğin çizildiği stil: çevresindeki bütün stilleri ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> the colours every option is drawn in, where they are not the theme's: the ones set here, with the theme's for the rest. A disabled option and a group in error keep the theme's.
Temanın renkleri kullanılmayacaksa her seçeneğin çizildiği renkler: burada verilenler kullanılır, gerisi temanınkilerdir. Devre dışı bir seçenek ve hatalı bir grup temanın renklerinde kalır.

> where each option's ring stands: before its label, or after it. After it, one under another, every option spans the group and the rings line up at its end; side by side, each ring follows its label.
her seçeneğin halkasının durduğu yer: etiketinin önü ya da arkası. Arkasındaysa, alt alta seçeneklerin her biri grubu boydan boya kaplar ve halkalar grubun sonunda hizalanır; yan yana seçeneklerde her halka etiketinin ardından gelir.

> the group's automation key: the group is `RadioGroup_<tagKey>`, and its options are named inside it, `RadioGroup_<tagKey>.RadioButton_<key>`, so that two groups with the same options are told apart. A choice is reported once, as a `RadioGroup` event that carries the option's index, and never its value or its label.
Grubun otomasyon anahtarı: grup `RadioGroup_<tagKey>`'dir ve seçenekleri onun içinde adlandırılır, `RadioGroup_<tagKey>.RadioButton_<key>`. Böylece seçenekleri aynı olan iki grup birbirinden ayırt edilir. Bir seçim bir kez, bir `RadioGroup` olayı olarak bildirilir: olay seçeneğin sırasını taşır, değerini ya da etiketini hiçbir zaman taşımaz.

> A radio group bound to a form's field: its selection, its error and its name come from `field`.
Bir formun alanına bağlı radyo grubu: seçimi, hatası ve adı `field`'den gelir.

> A choice changes the field and marks it touched, so a rule's message shows after the first choice, or when the form is submitted, and not on a form nobody has touched. While the field is in error the message takes the place of `supportingText`, rather than standing beside it. The field's id is the group's automation key, `RadioGroup_<id>`, with its options inside it, and the form can send the focus here when it is submitted with this field in error: it goes to the group's one stop.
Bir seçim alanı değiştirir ve alanı dokunulmuş sayar. Böylece bir kuralın mesajı kimsenin dokunmadığı bir formda değil, ilk seçimden sonra ya da form gönderildiğinde görünür. Alan hatalıyken mesaj `supportingText`'in yanında durmaz, onun yerine geçer. Alanın kimliği grubun otomasyon anahtarıdır, `RadioGroup_<id>`, seçenekleri de onun içindedir. Form bu alan hatalıyken gönderilirse odağı buraya yollayabilir: odak grubun tek durağına gider.

> A choice that has to be made is a field of a nullable value that starts at null, with `Rules.required`. Its options are options of the value itself: a `RadioOption<String>` is an option of a `FormField<String?>`.
Yapılması zorunlu bir seçim, null olabilen ve null ile başlayan bir değerin alanıdır ve `Rules.required` taşır. Seçenekleri değerin kendisinin seçenekleridir: bir `RadioOption<String>`, bir `FormField<String?>`'in seçeneğidir.

> It is an overload of its own and not a parameter of the controlled form, so that a selection and a field cannot both be given.
Kontrollü biçimin bir parametresi değil, kendi başına bir overload'dır: böylece bir seçim ile bir alan birlikte verilemez.

> the field the group shows and changes.
Grubun gösterdiği ve değiştirdiği alan.

> false disables every option.
False verilirse her seçenek devre dışı kalır.

> help under the options, while the field has no error to show there.
Seçeneklerin altındaki yardım metni. Alanın orada gösterilecek bir hatası yokken görünür.

> One option of `PantrixRadioGroup`: the value it stands for, its label, and a key for automation.
`PantrixRadioGroup`'un bir seçeneği: karşılık geldiği değer, etiketi ve otomasyon için bir anahtar.

> What the group gives to its `onSelect` when the option is chosen, and compares with its `selected` by `==`.
Seçenek seçilince grubun `onSelect`'ine verdiği ve `selected`'ıyla `==` ile karşılaştırdığı değer.

> The visible text, and the option's name for a screen reader.
Görünen metin ve ekran okuyucu için seçeneğin adı.

> Written under the label in a smaller type, to say what the option is: a price, how long a delivery takes. It is part of the option's target and of what a screen reader says for it, and keeps its colour when the group is in error.
Etiketin altına daha küçük bir yazıyla yazılır ve seçeneğin ne olduğunu söyler: bir fiyat, bir teslimatın ne kadar süreceği. Seçeneğin hedefinin ve ekran okuyucunun seçenek için söylediğinin parçasıdır. Grup hatalıyken rengini korur.

> Whether the option can be selected. A press does nothing on one that cannot, and the arrow keys skip it.
Seçeneğin seçilip seçilemeyeceği. Seçilemeyen bir seçeneğe basmak bir şey yapmaz ve ok tuşları onu atlar.

> The option's automation key, the same in every language: the option is `RadioButton_<tagKey>`, or `RadioButton_<index>` without one, inside the tag of a group that has a key: `RadioGroup_plan.RadioButton_pro`.
Seçeneğin her dilde aynı olan otomasyon anahtarı: seçenek `RadioButton_<tagKey>`'dir, anahtar verilmezse `RadioButton_<index>`. Anahtarı olan bir grubun etiketinin içinde durur: `RadioGroup_plan.RadioButton_pro`.
