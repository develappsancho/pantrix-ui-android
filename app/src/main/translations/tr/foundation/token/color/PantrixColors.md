# foundation/token/color/PantrixColors.kt

> The colours of a Pantrix theme: six roles, the backdrop and the surfaces, the text, lines and marks drawn on them, and the colours a chart tells its series apart by. Each role is a `PantrixColor`, and `roles()` lists them.
Bir Pantrix temasının renkleri: altı rol, arka zemin ve yüzeyler, onların üstüne çizilen yazı, çizgiler ve işaretler, ve bir grafiğin serilerini birbirinden ayırdığı renkler. Her rol bir `PantrixColor`'dır ve `roles()` onları listeler.

> The brand's role: the main action, and what is selected.
Markanın rolü: ana iş ve seçili olan.

> The role for what went well: a completed step, a saved change.
İyi gidenin rolü: tamamlanan bir adım, kaydedilen bir değişiklik.

> The role for neutral information: a hint, a notice.
Nötr bilginin rolü: bir ipucu, bir duyuru.

> The role for what needs attention before it becomes a problem.
Soruna dönüşmeden önce dikkat isteyenin rolü.

> The role for what went wrong or cannot be undone: an error, a destructive button.
Ters gidenin ya da geri alınamayanın rolü: bir hata, geri alınamayan işin düğmesi.

> The role with no hue of its own, for what should not draw the eye.
Kendi rengi olmayan, göze batmaması gerekenin rolü.

> The app's own backdrop, behind everything: what a scaffold fills.
Uygulamanın kendi arka zemini, her şeyin arkasında: bir scaffold'un doldurduğu zemin.

> A raised or grouped area: a card, a sheet, a dialog, a menu, a sidebar, a text field's box.
Öne çıkan ya da gruplanan bir alan: bir kart, bir sheet, bir dialog, bir menü, bir sidebar, bir metin alanının kutusu.

> What is drawn on the theme's own grounds, `background` and `surface` alike, that is not text: an icon nothing else gives a colour, the press drawn over a checkbox. A text there is `textPrimary`. The two grounds have one such colour between them, as they have one primary text colour.
Temanın kendi zeminlerinde, `background`'da da `surface`'ta da, yazı olmayan her şeyin çizildiği renk: başka hiçbir şeyin renk vermediği bir ikon, bir checkbox'ın üstüne çizilen basış. Orada yazı `textPrimary`'dir. İki zeminin böyle tek bir ortak rengi vardır, tek bir asıl metin rengi olduğu gibi.

> The fill of a control that cannot be used: a disabled button, a disabled switch's track.
Kullanılamayan bir kontrolün dolgusu: devre dışı bir düğme, devre dışı bir switch'in izi.

> What is drawn on `disabledContainer`, and the marks and edges of anything disabled: a disabled button's label, a disabled radio's ring, a disabled field's edge.
`disabledContainer`'ın üstüne çizilenler, ayrıca devre dışı olan her şeyin işaretleri ve kenarları: devre dışı bir düğmenin etiketi, devre dışı bir radio button'ın halkası, devre dışı bir alanın kenarı.

> The main text: what a text is drawn in on the theme's own grounds, `background` and `surface`, unless it is given a colour. On a fill a text takes the colour that reads on the fill.
Asıl metin: bir yazı, kendisine renk verilmedikçe temanın kendi zeminlerinde, `background` ve `surface` üstünde, bu renkle yazılır. Bir dolgunun üstündeki yazı o dolguda okunan rengi alır.

> Text of less weight: supporting text, a divider's label.
Daha az ağırlıklı metin: yardım metni, bir ayırıcı çizginin etiketi.

> The text of what cannot be used, where it stands on no fill: the label of a disabled checkbox, a disabled link, a disabled tab. The default themes give it `disabledContent`'s colour.
Kullanılamayanın metni, bir dolgunun üstünde durmadığı yerde: devre dışı bir checkbox'ın etiketi, devre dışı bir bağlantı, devre dışı bir sekme. Varsayılan temalar ona `disabledContent`'in rengini verir.

> Text on a fill of the theme's opposite tone: white in the default light theme, all but black in the dark.
Temanın tersi tonda bir dolgunun üstündeki yazı: varsayılan açık temada beyaz, koyuda siyaha yakın.

> The edge of a box that holds what says what it is: a text field, a chip. A soft line by design, stronger than `divider` and far quieter than text. It is below the 3:1 that WCAG 1.4.11 asks of an edge that alone marks a control: a product that has to meet it for its fields gives a stronger colour here.
Ne olduğunu içindekinin söylediği bir kutunun kenarı: bir metin alanı, bir chip. Bilerek yumuşak bir çizgidir: `divider`'dan güçlü, yazıdan çok daha sessiz. WCAG 1.4.11'in bir kontrolü tek başına belli eden kenardan istediği 3:1'in altındadır: alanları için bunu karşılaması gereken bir ürün burada daha güçlü bir renk verir.

> That edge under a pointer: a notch stronger than `border`.
O kenarın imlecin altındaki hâli: `border`'dan bir basamak güçlü.

> The mark of a control that is nothing but its mark: a checkbox's box, a radio button's ring, a switch that is off. At 3:1 against what it stands on (WCAG 1.4.11), so that the control is seen before it is chosen.
Yalnızca işaretinden ibaret bir kontrolün işareti: bir checkbox'ın kutusu, bir radio button'ın halkası, kapalı bir switch. Durduğu zemine karşı 3:1'dir (WCAG 1.4.11): kontrol seçilmeden önce de görünür.

> A line between items or sections, lighter than `border`: it separates, and marks no control's edge.
Öğelerin ya da bölümlerin arasındaki çizgi, `border`'dan açık: ayırır, bir kontrolün kenarını belli etmez.

> The ring around what has keyboard focus.
Klavye odağındakinin çevresindeki halka.

> The dimming laid over the app behind a modal: a dialog, a sheet, a drawer.
Bir modalın arkasında uygulamanın üstüne serilen yarı saydam renk: bir dialog'un, bir sheet'in, bir çekmecenin arkasında.

> The colours a chart draws its series in, in the order it hands them out: the first series takes the first, and `chartColor` starts again at the first for a chart of more series than there are colours. They say nothing of what a series is, as a role does: a series that went wrong is drawn in `danger`, by its own colour. The default sets have ten, each at 3:1 against the set's grounds (WCAG 1.4.11), the same hues in the light set and in the dark, in an order that keeps those next to each other apart for every kind of colour vision. Colour alone does not carry ten series, to any eye: a chart of many marks them by more than their colour.
Bir grafiğin serilerini çizdiği renkler, onları dağıttığı sırayla: ilk seri ilkini alır, serisi renginden çok olan bir grafikte de `chartColor` baştan başlar. Bir rolün yaptığı gibi serinin ne olduğunu söylemezler: ters giden bir seri, kendi rengi olarak `danger` ile çizilir. Varsayılan setlerde on renk vardır: her biri setin zeminlerine karşı 3:1'dedir (WCAG 1.4.11), açık sette ve koyu sette aynı renk aileleridir, sıraları da yan yana gelenleri her tür renk görüşü için ayrı tutar. On seriyi yalnızca renk taşımaz, hiçbir göz için: çok serili bir grafik onları renklerinden fazlasıyla işaretler.

> The colour of a chart's series at `index`, counted from nought: the colours of `chart` in their order, and from the first again past the last.
Bir grafiğin `index` sırasındaki serisinin rengi, sıfırdan sayılarak: `chart`'ın renkleri sırasıyla, sonuncudan sonra yine ilkinden.

> One colour role: the colour at full strength, a softer container of the same hue, and what is drawn on each.
Tek bir renk rolü: tam gücüyle renk, aynı rengin daha yumuşak bir container'ı ve her birinin üstüne çizilenler.

> The role at full strength: a solid button's fill.
Rolün tam gücü: dolu bir düğmenin dolgusu.

> Text and icons on `color`.
`color` üstündeki yazı ve ikonlar.

> The role softened: a soft button's fill, a tinted area.
Rolün yumuşağı: yumuşak bir düğmenin dolgusu, renklendirilmiş bir alan.

> Text and icons on `container`.
`container` üstündeki yazı ve ikonlar.

> Every role in this set, in the order they are declared.
Bu setteki her rol, tanımlandıkları sırayla.

> The one colour that whatever is drawn on `container` takes: a role's `onColor` on its colour and its `onContainer` on its container. `Color.Unspecified` where the set has no one colour for it: on its own grounds, the background and the surface, and on a colour it does not have.
`container` üstüne çizilen her şeyin aldığı tek renk: bir rolün renginin üstünde o rolün `onColor`'ı, container'ının üstünde `onContainer`'ı. Setin bunun için tek bir rengi olmadığı yerde `Color.Unspecified`: kendi zeminlerinde, yani arka zeminde ve yüzeyde, ve sette olmayan bir renkte.

> On its own grounds the set gives each kind of content a colour of its own: a text is `textPrimary`, an icon is `onSurface`. So a container filled with a ground gives what it holds no content colour, and each component draws there in its own default. A fill is where they all take the one colour that reads on it.
Set, kendi zeminlerinde her tür içeriğe ayrı bir renk verir: yazı `textPrimary`'dir, ikon `onSurface`. Bu yüzden bir zeminle doldurulmuş kapsayıcı içindekilere içerik rengi vermez ve her bileşen orada kendi varsayılanıyla çizilir. Bir dolguda ise hepsi, o dolguda okunan tek rengi alır.

> It goes by the colour alone, and a theme may use one colour twice: the dark theme fills a disabled control with the colour of its neutral container. So the disabled pair is looked at last. A fill that is a role's gets the role's content colour, which reads on it, and the disabled content colour is the answer only for a fill that is nothing but the disabled container. What is disabled asks for `disabledContent` itself.
Yalnızca renge bakar ve bir tema aynı rengi iki kez kullanabilir: koyu tema devre dışı bir kontrolü nötr rolün container'ının rengiyle doldurur. Bu yüzden devre dışı çifte en son bakılır. Bir rolün dolgusu, üstünde okunan rengi, yani o rolün içerik rengini alır. Devre dışı içerik rengi ise yalnızca devre dışı container'dan başka bir şey olmayan dolgunun cevabıdır. Devre dışı olan, `disabledContent`'i kendisi ister.

> `onSurface` used as a fill, as a tooltip is filled, takes `textInverse`, the ink the set keeps for it. It is looked at after the roles as well.
Dolgu olarak kullanılan `onSurface`, bir ipucunun doldurulduğu gibi, takımın ona ayırdığı mürekkebi, `textInverse`'i alır. O da rollerden sonra bakılır.

> The colour to draw on a fill a component was given, where it was given none for what is drawn on it: the one this set pairs with `given` where that is a role's colour, as `contentColorFor` finds it, `textPrimary` where it is one of the set's grounds, and `otherwise` where it is neither.
Bir bileşene bir dolgu verilip üstüne çizilecekler için renk verilmediğinde o dolgunun üstüne çizilecek renk. `given` bir rolün rengiyse bu setin onunla eşlediği renktir, `contentColorFor` onu bulur. Setin zeminlerinden biriyse `textPrimary`'dir. İkisi de değilse `otherwise`.

> A caller that fills a chip with a role's colour and says no more means the role's content with it, as a surface takes it: the component's usual content could not be read on that fill. On the set's background or its surface what a component draws is written as a text is there. A fill the set does not have says nothing of what reads on it, and its content is the caller's to give.
Bir chip'i bir rolün rengiyle doldurup başka bir şey söylemeyen çağıran, rolün içerik rengini de kasteder; bir yüzey de onu böyle alır. Bileşenin her zamanki içerik rengi o dolguda okunamazdı. Setin arka zemininde ya da yüzeyinde bir bileşenin çizdiği, orada bir yazı nasıl yazılıyorsa öyle yazılır. Sette olmayan bir dolgu, üstünde neyin okunduğunu söylemez: içerik rengini çağıran verir.

> the fill the caller gave, or `Color.Unspecified` where it gave none.
Çağıranın verdiği dolgu, vermediyse `Color.Unspecified`.

> the fill the component has without being given one. Given again, it changes nothing: what a component draws on its usual fill is not always that fill's pair, as a segment button's label on its pill is not.
Dolgu verilmediğinde bileşenin kendiliğinden aldığı dolgu. Yeniden verilirse hiçbir şeyi değiştirmez: bir bileşenin her zamanki dolgusunun üstüne çizdiği, her zaman o dolgunun eşi değildir. Bir segment düğmesinin hapının üstündeki etiket de değildir.

> what the component draws on its usual fill, and on a fill this set has no pair for.
Bileşenin her zamanki dolgusunun üstüne ve bu sette eşi olmayan bir dolgunun üstüne çizdiği renk.

> Pantrix's own colours: the dark set when `darkTheme`, the light one otherwise.
Pantrix'in kendi renkleri: `darkTheme` ise koyu set, değilse açık set.

> `preset`'s colours, dark while the system is, and following it when it switches.
`preset`'in renkleri: sistem koyuyken koyudur ve sistem değişince onu izler.

> `preset`'s colours, the dark set when `darkTheme`: for an app that lets its reader choose light or dark, and for a theme inside another, which is as dark as the theme around it and not as the system is.
`preset`'in renkleri, `darkTheme` ise koyu seti: okuruna açık ya da koyu temayı seçtiren bir uygulama için ve sistem kadar değil çevresindeki tema kadar koyu olan, bir başka temanın içindeki tema için.

> whose colours they are.
Renklerin kimin olduğu.

> whether the dark set is given.
Koyu setin verilip verilmediği.
