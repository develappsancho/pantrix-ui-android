# components/elements/button/ButtonStyle.kt

> How prominent a button is.
Bir düğmenin ne kadar öne çıktığı.

> Four of them are a ladder rather than a menu, each one quieter than the one above it: `Solid` is filled in the role's colour, `Soft` in the role's pale container, `Outline` has no fill and an edge, and `Text` has neither. Reading them in that order, which is not the order they are declared in, is how to pick one: go down until the button stops competing with what is around it.
Dördü bir menü değil, bir merdivendir; her biri üstündekinden daha sakindir: `Solid` rolün renginde doludur, `Soft` rolün soluk container renginde, `Outline`'ın dolgusu yoktur ve bir kenarı vardır, `Text`'in ikisi de yoktur. Seçerken, bildirildikleri sıra olmayan bu sırayla okunur: düğme çevresindekilerle yarışmayı bırakana kadar aşağı inilir.

> `Subtle` stands on `Soft`'s rung: the same pale fill, with a faint edge in its content colour that keeps the button's shape where the fill alone barely parts from the background.
`Subtle`, `Soft` ile aynı basamakta durur: aynı soluk dolgu ve içerik renginde silik bir kenar. Bu kenar, dolgunun tek başına arka plandan zor ayrıldığı yerde düğmenin şeklini korur.

> `Destructive` is not a rung. It says what the button *does*, which is why it is the only variant that changes the colour role, and why it sits at the bottom out of the ladder's reach.
`Destructive` bir basamak değildir. Düğmenin ne *yaptığını* söyler. Renk rolünü değiştiren tek varyant olması da, en altta, merdivenin erişemediği yerde durması da bundandır.

> The one primary action on a screen. The default.
Bir ekrandaki tek ana iş. Varsayılan.

> Secondary on a busy surface, where a filled shape would compete.
Kalabalık bir yüzeyde ikincil iş: dolu bir şeklin çevresiyle yarışacağı yerde.

> Secondary, still clearly a button: a pale fill in the role's container colour.
İkincil, ama yine açıkça bir düğme: rolün container renginde soluk bir dolgu.

> `Soft` with a faint edge, so the shape still shows where the pale fill alone would fade into what is around it.
Silik bir kenarı olan `Soft`: soluk dolgunun tek başına çevresine karışacağı yerde şekil yine görünür.

> Tertiary: toolbar actions, "cancel". No surface at all.
Üçüncül: araç çubuğu işleri, "Vazgeç". Hiç yüzeyi yoktur.

> Destructive and irreversible. Never the only action in a dialog.
Yıkıcı ve geri alınamaz. Hiçbir zaman bir dialog'daki tek iş değildir.

> Five heights, stepping by 8dp from 24 to 56.
Beş yükseklik: 24'ten 56'ya, 8dp'lik adımlarla.

> `Medium` is the default and the one to reach for. The two ends are for the places a default would be wrong rather than for a general sense of scale: `ExtraSmall` inside a dense table row or beside a field, `ExtraLarge` as the single action a phone screen is built around.
`Medium` varsayılandır ve ilk başvurulacak olandır. İki uç genel bir ölçek duygusu vermek için değil, varsayılanın yanlış olacağı yerler içindir: `ExtraSmall` sık bir tablo satırının içinde ya da bir alanın yanında, `ExtraLarge` bir telefon ekranının çevresinde kurulduğu tek iş olarak.

> 24dp tall: inside a dense table row, or beside a field.
24dp yüksekliğinde: sık bir tablo satırının içinde ya da bir alanın yanında.

> 32dp tall.
32dp yüksekliğinde.

> 40dp tall: the default, and the one to reach for.
40dp yüksekliğinde: varsayılan ve uzanılması gereken.

> 48dp tall.
48dp yüksekliğinde.

> 56dp tall: the single action a phone screen is built around.
56dp yüksekliğinde: bir telefon ekranının çevresinde kurulduğu tek eylem.

> What a button is painted with. `ButtonVariant.colors` gives a variant's in `primary`, and `PantrixColor.buttonColors` the same prominences in any role.
Bir düğmenin boyandığı renkler. `ButtonVariant.colors` bir varyantın `primary` rolündeki renklerini, `PantrixColor.buttonColors` ise aynı öne çıkma derecelerini herhangi bir rolde verir.

> The fill; transparent for an outline or a text button.
Dolgu. Çerçeveli düğmede ve metin düğmesinde saydamdır.

> The label's and the icon's colour.
Etiketin ve ikonun rengi.

> The edge's colour, or `Color.Unspecified` for a button without an edge.
Kenarın rengi. Kenarı olmayan düğme için `Color.Unspecified`.

> The same prominences, drawn from any role instead of from `primary`.
Aynı öne çıkma dereceleri: `primary` yerine herhangi bir rolden alınır.

> `ButtonVariant.Destructive.colors()` stays the way to say "this deletes something", and it keeps its own meaning: a variant is what the button *is*. This is only what it is *painted with*, for a button that carries a status — "Mark as paid" in `success`, "Retry" in `warning` — so `ButtonVariant.Destructive` here paints exactly like `ButtonVariant.Solid` rather than quietly ignoring the role it was handed.
"Bu bir şeyi siler" demenin yolu `ButtonVariant.Destructive.colors()` olarak kalır ve o kendi anlamını korur: varyant düğmenin ne *olduğudur*. Bu ise yalnızca neyle *boyandığıdır* ve bir durum taşıyan düğme içindir: `success` rolünde "Ödendi olarak işaretle", `warning` rolünde "Yeniden dene". Bu yüzden `ButtonVariant.Destructive` burada kendisine verilen rolü sessizce yok saymaz, tıpkı `ButtonVariant.Solid` gibi boyar.

> `ButtonVariant.Subtle` is `ButtonVariant.Soft` with an edge here too, and the edge is all that tells the two apart. It is drawn in the role's own colour at full strength, where the default draws `primary.onContainer` at 30%.
`ButtonVariant.Subtle` burada da kenarı olan `ButtonVariant.Soft`'tur ve ikisini ayıran yalnızca bu kenardır. Kenar rolün kendi rengiyle, tam güçte çizilir. Varsayılan ise `primary.onContainer` rengini %30 güçte çizer.

> the prominence the colours are for: `ButtonVariant.Solid` unless told.
renklerin hangi öne çıkış için olduğu: başka bir şey söylenmedikçe `ButtonVariant.Solid`.

> The variant's colours, from the theme's `primary` role, and `danger` for `ButtonVariant.Destructive`. The default `colors` of `PantrixButton`; `ButtonColors` of your own override it for one button.
Varyantın renkleri: temanın `primary` rolünden, `ButtonVariant.Destructive` için `danger` rolünden gelir. `PantrixButton`'ın varsayılan `colors`'ıdır. Çağıranın kendi `ButtonColors`'ı tek bir düğmede onu ezer.

> `ButtonVariant.Outline` and `ButtonVariant.Text` have no fill of their own. On a fill that says what is written on it, a top bar of the brand's colour, they are written as it is, their edge too, where the theme's `primary` would hardly be told from the fill. On the theme's own grounds they keep `primary`.
`ButtonVariant.Outline` ve `ButtonVariant.Text`'in kendi dolgusu yoktur. Üstüne ne yazıldığını söyleyen bir dolguda, markanın renginde bir üst bar'da, temanın `primary`'si dolgudan zor ayırt edileceği için onlar da, kenarları da, oraya yazıldığı gibi yazılır. Temanın kendi zeminlerinde `primary`'yi korurlar.

> `PantrixButton`'s geometry: its shape, its press feedback, and a height, padding, icon size and label's type for each `ButtonSize`. `PantrixIconButton` has a style of its own, `IconButtonStyle`; an icon button in a row of text buttons, in a group, a toolbar or a page's actions, takes this one's sizes, so that it is as tall as they are.
`PantrixButton`'ın geometrisi: şekli, basış geri bildirimi ve her `ButtonSize` için bir yükseklik, iç boşluk, ikon boyutu ve etiket yazısı. `PantrixIconButton`'ın kendi stili vardır, `IconButtonStyle`; metin düğmelerinin bir satırında, bir grupta, bir araç çubuğunda ya da bir sayfanın eylemlerinde duran bir ikon düğmesi bu stilin boyutlarını alır, onlar kadar uzun olsun diye.

> The button's shape: `ShapeRole.Full`, a pill.
Düğmenin şekli: `ShapeRole.Full`, bir hap.

> Scale while pressed. `1f` means none, the preset's: the state layer carries the feedback.
Basılıyken ölçek. `1f` ölçekleme yok demektir, hazır ayarınki: geri bildirimi durum katmanı taşır.

> `ButtonSize.ExtraSmall`'s geometry.
`ButtonSize.ExtraSmall`'ın geometrisi.

> `ButtonSize.Small`'s geometry.
`ButtonSize.Small`'ın geometrisi.

> `ButtonSize.Medium`'s geometry.
`ButtonSize.Medium`'un geometrisi.

> `ButtonSize.Large`'s geometry.
`ButtonSize.Large`'ın geometrisi.

> `ButtonSize.ExtraLarge`'s geometry.
`ButtonSize.ExtraLarge`'ın geometrisi.

> The shadow under a `ButtonVariant.Solid` button that can be pressed, drawn as a page draws one, in the button's own fill at the alpha of each layer's colour: unspecified, which draws none, unless given. A design whose main buttons glow in their colour gives it.
Basılabilen bir `ButtonVariant.Solid` butonun altındaki, bir sayfanın çizdiği gibi, butonun kendi dolgusunda her katmanın renginin saydamlığıyla çizilen gölge: verilmedikçe belirsiz, bu da hiç çizmez. Ana butonları kendi renklerinde parlayan bir tasarım verir.

> The shadow under a `ButtonVariant.Outline` button that can be pressed, in its layers' own colours: unspecified, which draws none, unless given.
Basılabilen bir `ButtonVariant.Outline` butonun altındaki, katmanlarının kendi renklerinde gölge: verilmedikçe belirsiz, bu da hiç çizmez.

> How the edge of a button that has one is broken into dashes: a solid edge unless given. A button that offers to add something, "+ Add step" under the steps it adds to, is drawn dashed where a design sets it apart so, as a chip's `ChipStyle.borderDash` is. Neither length follows the density.
Kenarı olan bir düğmenin kenarının kesiklere nasıl bölündüğü: verilmedikçe düz bir kenar. Bir şey eklemeyi öneren bir düğme, eklediği adımların altındaki "+ Add step" gibi, bir tasarım onu böyle ayırıyorsa kesik çizilir, bir çipin `ChipStyle.borderDash`'i gibi. İki uzunluk da yoğunluğu izlemez.

> One `ButtonSize`'s height, horizontal padding, icon size and label's type.
Bir `ButtonSize`'ın yüksekliği, yatay iç boşluğu, ikon boyutu ve etiketinin yazısı.

> The button's height.
Düğmenin yüksekliği.

> The space between the button's sides and its content.
Düğmenin yanları ile içeriği arasındaki boşluk.

> The size of a button's spinner while it loads, and of the icon of an icon button that stands among text buttons of this style, in a group, a toolbar or a page's actions: a step of the icon size scale, or a fixed size. An icon put in a button's own slot is as large as it is made, and an icon button that stands on its own takes `IconButtonStyle`.
Bir düğme yüklenirken dönen işaretinin ve bu stilin metin düğmeleri arasında, bir grupta, bir araç çubuğunda ya da bir sayfanın eylemlerinde duran bir ikon düğmesinin ikonunun boyutu: ikon boyutu ölçeğinin bir adımı ya da sabit bir boyut. Bir düğmenin kendi yuvasına konan ikon yapıldığı kadar büyüktür; tek başına duran bir ikon düğmesi de `IconButtonStyle`'ı alır.

> The step of the type scale the label takes its size and line from: `caption` at `ButtonSize.ExtraSmall`, `footnote`, `label`, `body`, and `callout` at `ButtonSize.ExtraLarge`, unless a brand or a theme gives another.
Etiketin boyutunu ve satır yüksekliğini aldığı yazı ölçeğinin basamağı: bir marka ya da tema başkasını vermedikçe `ButtonSize.ExtraSmall`'da `caption`, sonra `footnote`, `label`, `body` ve `ButtonSize.ExtraLarge`'da `callout`.

> The label's weight: the theme's `label` weight at every size unless given, as a brand whose buttons are written in bold gives it.
Etiketin kalınlığı: verilmedikçe her boyutta temanın `label` kalınlığı; düğmeleri kalın yazılan bir markanın verdiği gibi.
