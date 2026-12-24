# samples/TypographySamples.kt

> Başlıklar
Headings

> Ölçeğin üç başlık stili. `display` sayfanın başlığıdır, çoğunlukla ekranda bir tane olur. `headline` bir bölümün başlığıdır. `title` bir kartın, bir panelin ya da bir dialog'un başlığıdır.
The scale's three heading styles. `display` is the page's title, typically one per screen. `headline` is a section's heading. `title` is the title of a card, a panel or a dialog.

> Her örneğin üstündeki satır stilin adını ve ölçülerini temadan okur. Üçü, ölçek kurulurken verilen başlık ailesiyle yazılır (`headingFontFamily`).
The line above each specimen reads the style's name and its metrics from the theme. All three are set in the heading family given when the scale is built (`headingFontFamily`).

> "display"
"display"

> "Tasarım sistemi"
"Design system"

> "headline"
"headline"

> "Son siparişler"
"Recent orders"

> "title"
"title"

> "Ödeme yöntemi"
"Payment method"

> "callout"
"callout"

> "Henüz bir siparişin yok. İlk siparişini verdiğinde burada görünecek."
"You have no orders yet. When you place your first order, it will appear here."

> "body"
"body"

> "Pijamalı hasta yağız şoföre çabucak güvendi. "
"The quick brown fox jumps over the lazy dog. "

> "Bu paragraf, satır yüksekliğinin birden çok satırda nasıl durduğunu gösterir."
"This paragraph shows how the line height holds over more than one line."

> "label"
"label"

> "Sepete ekle"
"Add to cart"

> "footnote"
"footnote"

> "Şifren en az 8 karakter olmalı."
"Your password must be at least 8 characters long."

> "caption"
"caption"

> "2 dakika önce güncellendi · 3 / 5"
"Updated 2 minutes ago · 3 / 5"

> "code"
"code"

> "order_id = 8F2A-19C4"
"order_id = 8F2A-19C4"

> "Sipariş "
"Order "

> "8F2A-19C4"
"8F2A-19C4"

> " kargoya verildi."
" has shipped."

> "Stil verilmedi: Sepete ekle"
"Style not given: Add to cart"

> "Stil label: Sepete ekle"
"Style label: Add to cart"

> "label · ${PantrixTheme.typography.label.metrics()}"
"label · ${PantrixTheme.typography.label.metrics()}"

> "Bu bölümde stili verilmeyen yazı body ile yazılır."
"In this part, text given no style is set in the body."

> "İçindeki bir bölüm yalnız kalınlığını değiştirir."
"A part inside it changes only the weight."

> "Stili açıkça verilen yazı kendi stilindedir."
"Text given a style is set in its own style."

> "Bu bölümün temel yazısı: ${LocalPantrixTextStyle.current.metrics()}"
"This section's base text: ${LocalPantrixTextStyle.current.metrics()}"

> "ExtraLight"
"ExtraLight"

> "Light"
"Light"

> "Normal"
"Normal"

> "Medium"
"Medium"

> "SemiBold"
"SemiBold"

> "Bold"
"Bold"

> "ExtraBold"
"ExtraBold"

> "$name · Pijamalı hasta yağız şoföre güvendi"
"$name · The quick brown fox jumps over the lazy dog"

> "Pijamalı hasta yağız şoföre çabucak güvendi."
"The quick brown fox jumps over the lazy dog."

> "${style.title.here} · seçili"
"${style.title.here} · selected"

> "Poppins'in iki dosyası: normal ve kalın"
"Poppins's two files: regular and bold"

> "Kış koleksiyonu · مجموعة الشتاء"
"Winter collection · مجموعة الشتاء"

> "Sipariş kargoya verildi."
"The order has been shipped."

> "${fontWeight.label()} · harf aralığı ${letterSpacing.formatted()}"
"${fontWeight.label()} · letter spacing ${letterSpacing.formatted()}"

> "$sign$number em"
"$sign$number em"

> "Thin"
"Thin"

> "Black"
"Black"

> Metin stilleri
Text styles

> Metnin beş stili, büyükten küçüğe, her biri kullanılacağı yerde göreceği türden bir metinle. `callout` öne çıkan gövdedir: bir giriş paragrafı, boş bir ekranın açıklaması. `body` gövde metnidir: bir paragraf, bir açıklama, bir alana yazılan. `label` bir kontrolün etiketidir: düğme, sekme, form alanının adı. `footnote` yardım metnidir: bir formun yardım metni, bir hatanın açıklaması. `caption` üst veridir: bir zaman, bir sayaç, bir tablo hücresinin ayrıntısı.
The five styles for text, largest to smallest, each with the kind of text it meets where it is used. `callout` is emphasised body: a lead paragraph, the description of an empty screen. `body` is body text: a paragraph, a description, what is typed in a field. `label` is a control's label: a button, a tab, the name of a form field. `footnote` is supporting text: a form's help text, the explanation of an error. `caption` is metadata: a time, a counter, a detail in a table cell.

> Gövde örneğinde Türkçe harflerin hepsi var ve paragraf birden çok satır sürer: satır yüksekliği orada görünür.
The body specimen has every letter of the alphabet, and its paragraph runs over several lines: that is where the line height shows.

> Kod ve eş aralıklı aile
Code and the monospace family

> `code` kimlik taşıyan metnin stilidir: bir sipariş numarası, bir olay adı, bir kod parçası. Eş aralıklı bir aileyle yazılır.
`code` is the style of identity-bearing text: an order number, an event name, a fragment of code. It is set in a monospace family.

> Aile `buildPantrixTypography`'nin `monoFamily` parametresidir. Bir cümlenin içindeki tek bir kimlik için stilin tamamı değil yalnızca ailesi alınır: ikinci satırdaki numara `code`'un ailesiyle, cümlenin kendi boyutunda yazıldı.
The family is the `monoFamily` parameter of `buildPantrixTypography`. For a single identifier inside a sentence, only the style's family is taken and not the whole style: the number in the second line is set in the family of `code`, at the sentence's own size.

> Stili verilmeyen yazı
Text given no style

> İlk yazıya stil verilmedi, ikincisine `label` verildi: ikisi aynı çizilir. `PantrixText` kendisine `style` verilmediğinde temanın `label` stiliyle yazılır; `PantrixLink` ve `PantrixAutoText` de öyle.
The first text is given no style and the second is given `label`: the two are drawn the same. A `PantrixText` that is given no `style` is set in the theme's `label` style; so are `PantrixLink` and `PantrixAutoText`.

> `label` bir kontrolün etiketinin stilidir. Bir paragraf, bir başlık ya da bir dipnot stilini açıkça ister: `style = PantrixTheme.typography.body`.
`label` is the style of a control's label. A paragraph, a heading or a footnote asks for its style explicitly: `style = PantrixTheme.typography.body`.

> Bir bölümün temel yazısı
The base text of a part

> Bir bölüm içindeki stili verilmeyen yazının stilini kendisi verir: `ProvidePantrixTextStyle`. Burada bir paragraf bölümü `body` ile yazıyor. İçindeki bir bölüm yalnız kalınlığı verir: verdiği alan çevresindekinin üstüne gelir, vermediği boyut ve satır yüksekliği olduğu gibi kalır. Stili açıkça verilen yazı yine kendi stilindedir.
A part gives the style of the text in it that is given none itself: `ProvidePantrixTextStyle`. Here a part of paragraphs is set in `body`. A part inside it gives only the weight: what it gives goes over the one around it, and the size and the line height it does not give stay as they are. Text given a style is still in its own style.

> Bir bölümün temel yazısını `LocalPantrixTextStyle` söyler: son satır onu okur.
A section's base text is told by `LocalPantrixTextStyle`: the last line reads it.

> Ağırlıklar
Weights

> Bir stil yerinde değiştirilebilir: `copy(fontWeight = …)` stilin boyutunu ve satır yüksekliğini korur, ağırlığını değiştirir. Burada `body` stili yedi ağırlıkta.
A style can be changed in place: `copy(fontWeight = …)` keeps the style's size and line height and changes its weight. Here is the `body` style in seven weights.

> Yazı tipi burada temadan alınmadı, `rememberPantrixTypography()` ile kütüphanenin kendisinden alındı: o tek bir değişken fonttur ve ağırlık ekseni 200'den 800'e uzanır; buradaki yedi ağırlığın her biri o eksende bir noktadır. API 26'dan eski bir Android'de eksen okunmaz: ince ağırlıklar fontun kendi ağırlığında, SemiBold ve daha kalını Android'in kalınlaştırmasıyla çizilir.
The typeface here is not taken from the theme but from the library itself, with `rememberPantrixTypography()`: it is one variable font whose weight axis runs from 200 to 800, and each of the seven weights here is one point on that axis. On an Android older than API 26 the axis is not read: the thin weights are drawn at the font's own weight, and SemiBold and heavier with Android's own thickening.

> Kendi yazı tipin
Your own typeface

> Uygulamanın kendi yazı tipi: `buildPantrixTypography(fontFamily = …)` Pantrix'in ölçeğini korur ve yazı tipini değiştirir. Burada aile Poppins'tir, uygulamanın kendi font dosyalarından; `PantrixTheme(typography = …)` onu içindeki her bileşene verir.
The app's own typeface: `buildPantrixTypography(fontFamily = …)` keeps Pantrix's scale and changes the typeface. Here the family is Poppins, from the app's own font files; `PantrixTheme(typography = …)` gives it to every component inside it.

> Her örneğin üstündeki satır ölçülerin aynı kaldığını gösterir: boyut, satır yüksekliği, ağırlık ve harf aralığı ölçeğinkilerdir, değişen yalnızca harflerin kendisidir.
The line above each specimen shows that the metrics stay the same: the size, the line height, the weight and the letter spacing are the scale's, and only the letters themselves change.

> Başlıklar başka bir ailede
Headings in another family

> Başlıklar ve metin ayrı ailelerde olabilir. `headingFontFamily` yalnızca `display`, `headline` ve `title`'ın ailesidir; gerisi `fontFamily` ile yazılır. Burada başlık Poppins, altındaki paragraf Plus Jakarta Sans.
Headings and text can be in separate families. `headingFontFamily` is the family of `display`, `headline` and `title` alone; the rest is set in `fontFamily`. Here the heading is in Poppins and the paragraph under it in Plus Jakarta Sans.

> `headingFontFamily` verilmezse başlıklar da `fontFamily` ile yazılır.
Unless `headingFontFamily` is given, the headings are set in `fontFamily` too.

> Uygulamanın üç tipografisi
The app's three typographies

> Bu uygulamanın üç tipografisi var: kütüphanenin kendisi (`rememberPantrixTypography()`), uygulamanın kendi dosyalarından Plus Jakarta Sans ve Poppins. Üçü de aynı ölçektir. İlk ikisi yazı tipi olarak da aynıdır: kütüphanenin kendi yazı tipi de Plus Jakarta Sans'tır, değişen yalnızca font dosyalarıdır. Harfleri başka olan Poppins'tir. Burada her biri kendi temasının içinde, alt alta duruyor; "seçili" yazan, uygulamanın şu anki tipografisidir.
This app has three typographies: the library's own (`rememberPantrixTypography()`), and Plus Jakarta Sans and Poppins from the app's own files. All three are the same scale. The first two are the same typeface as well: the library's own typeface is Plus Jakarta Sans too, and only the font files differ. The one whose letters are different is Poppins. Here each stands in a theme of its own, one under another; the one that says "selected" is the app's typography right now.

> "Ayarlar"daki "Yazı tipi" seçimi ve üst bar'daki menü uygulamanın tamamını ötekine geçirir. Seçim bir state'tir: değiştiğinde tema yeniden kurulur ve her sayfa yeni yazı tipiyle çizilir.
The "Typeface" choice in "Settings" and the menu in the top bar switch the whole app to another one. The choice is a state: when it changes the theme is recomposed, and every page is drawn in the new typeface.

> Rolüyle bir stil
A style by its role

> Ölçeğin dokuz rolü, işleriyle: `TypeRole` bir yazının ne olduğunu söyler, `typography[role]` onun stilini verir. Bir bileşenin stili de yazısını böyle, bir rolle söyler: tema değişince stil değil, rolün stili değişir.
The scale's nine roles, by their jobs: `TypeRole` says what a text is, `typography[role]` gives its style. A component's style says its text the same way, by a role: when the theme changes, it is not the style but the role's style that changes.

> Dosyalarından bir yazı tipi
A typeface from its files

> Bir yazı tipi dosyalarından kurulur: her `PantrixFont` uygulamanın `R.font`'undaki bir dosya ve onun ağırlığıdır, bir `PantrixTypeface` onların listesidir. `rememberPantrixFontFamily` dosyalardan bir aile kurar.
A typeface is built from its files: each `PantrixFont` is a file in the app's `R.font` and its weight, and a `PantrixTypeface` is a list of them. `rememberPantrixFontFamily` builds a family from the files.

> Android fontu istendiği yerde okur: başlık ilk karesinden Poppins'le çizilir, beklenecek bir şey yoktur. Poppins'te olmayan Arapça harfler sistemin fontlarıyla çizilir: satırın ikinci yarısı.
Android reads a font where it is asked for: the heading is drawn in Poppins from its first frame, and there is nothing to wait for. The Arabic letters Poppins lacks are drawn in the system's fonts: the line's second half.

> Kodun kendi yazı tipi
The code's own typeface

> Kodun yazı tipi metninkinden ayrı verilir: `rememberPantrixTypography(typeface, codeTypeface)` ölçeği `typeface` ile, `code` stilini `codeTypeface` ile kurar. Verilmezse kod `FontFamily.Monospace` ile yazılır. Bir marka burada kendi eş aralıklı yazı tipini verir; bu demo yalnızca iki aile taşıdığı için kod Poppins'le yazıldı.
The code's typeface is given apart from the text's: `rememberPantrixTypography(typeface, codeTypeface)` builds the scale in `typeface` and the `code` style in `codeTypeface`. Without it, code is written in `FontFamily.Monospace`. A brand gives its own monospaced typeface here; this demo carries only two families, so the code is written in Poppins.

> Temanın yazı ölçeği: `PantrixTheme.typography`. Dokuz stil, büyükten küçüğe. Bir metin boyutunu punto ile değil işiyle ister: sayfanın başlığı `display`'dir, bir kartın başlığı `title`, bir düğmenin etiketi `label`. O işin hangi boyutta ve ağırlıkta yazıldığını tema söyler.
The theme's type scale: `PantrixTheme.typography`. Nine styles, largest to smallest. A text asks for its size by its job, not in points: a page's title is `display`, a card's title is `title`, a button's label is `label`. The theme says what size and weight that job is set in.

> Bu sayfadaki ölçüler elle yazılmadı. Her örneğin üstündeki satır stilin adını ve ölçülerini temadaki `TextStyle`'dan okur: `boyut / satır yüksekliği · ağırlık · harf aralığı`. Tip ölçeği ya da yazı tipi değişince burası da kendiliğinden değişir.
The metrics on this page are not written by hand. The line above each specimen reads the style's name and its metrics from the `TextStyle` in the theme: `size / line height · weight · letter spacing`. When the type scale or the typeface changes, this page changes with it by itself.

> **Dokuz stil.** Başlıklar için `display`, `headline` ve `title`; metin için `callout`, `body`, `label`, `footnote` ve `caption`; kimlik taşıyan metin için `code`.
**Nine styles.** `display`, `headline` and `title` for headings; `callout`, `body`, `label`, `footnote` and `caption` for text; `code` for identity-bearing text.

> **Stili verilmeyen yazı `label`'dır.** `PantrixText`, `PantrixLink` ve `PantrixAutoText` kendilerine `style` verilmediğinde temel yazıyla, `LocalPantrixTextStyle` ile yazılır. Tema onu `label`'la başlatır: bir kontrolün etiketinin stili. Bir kartın, dialog'un ve popover'ın içinde temel yazı `body`'dir. Bir bölüm kendi temel yazısını `ProvidePantrixTextStyle` ile verir. Compose Foundation'ın `BasicText`'i bu değeri okumaz: stili verilmeyen `BasicText` sistemin yazı tipiyle yazar.
**Text given no style is `label`.** `PantrixText`, `PantrixLink` and `PantrixAutoText` are set in the base text, `LocalPantrixTextStyle`, when they are given no `style`. The theme starts it at `label`: the style of a control's label. Inside a card, a dialog and a popover the base text is `body`. A part gives its own base text with `ProvidePantrixTextStyle`. Compose Foundation's `BasicText` does not read this value: a `BasicText` given no style is set in the system's typeface.

> **Rolüyle anılan stil.** `TypeRole` ölçeğin bir rolüdür; `PantrixTheme.typography[TypeRole.Body]` onun stilidir. Bir bileşenin stili yazı tipi tutmadan rolü söyler: metin alanları `TextFieldStyle.textRole` ile, `body` ile yazar.
**A style named by its role.** `TypeRole` is a role of the scale; `PantrixTheme.typography[TypeRole.Body]` is its style. A component's style names the role without holding a typeface: text fields are set in `TextFieldStyle.textRole`, in `body`.

> **Ölçek ve yazı tipi ayrıdır.** `buildPantrixTypography(fontFamily = …)` ölçeği korur ve yazı tipini değiştirir: bir markanın ailesi verilir, boyutlar ve ağırlıklar aynı kalır.
**The scale and the typeface are separate.** `buildPantrixTypography(fontFamily = …)` keeps the scale and changes the typeface: a brand's family is passed, and the sizes and the weights stay the same.

> **Üç aile.** `fontFamily` metnin, `headingFontFamily` `display`, `headline` ve `title`'ın, `monoFamily` `code`'un ailesidir. Verilmeyen başlık ailesi metninkidir; verilmeyen eş aralıklı aile `FontFamily.Monospace`'tir.
**Three families.** `fontFamily` is the family of the text, `headingFontFamily` that of `display`, `headline` and `title`, and `monoFamily` that of `code`. A heading family that is not given is the text's; a monospace family that is not given is `FontFamily.Monospace`.

> **Pantrix'in kendi yazı tipi.** `rememberPantrixTypography()` ölçeği kütüphanenin kendi kaynaklarındaki Plus Jakarta Sans ile verir. Uygulamanın temasına tipografi verilmezse o kullanılır.
**Pantrix's own typeface.** `rememberPantrixTypography()` gives the scale in Plus Jakarta Sans, from the library's own resources. It is what is used when the app's theme is given no typography.

> **Ağırlıklar.** Kütüphanenin yazı tipi tek bir değişken fonttur: ağırlık ekseni 200'den 800'e uzanır. Android eksenleri API 26'dan başlayarak okur; daha eski bir Android'de font kendi ağırlığında çizilir, SemiBold ve daha kalını Android'in kendi kalınlaştırmasıyla.
**Weights.** The library's typeface is one variable font: its weight axis runs from 200 to 800. Android reads the axes from API 26 on; on an older Android the font is drawn at its own weight, and SemiBold and heavier with Android's own thickening.

> **Bir uygulamanın yazı tipi.** `PantrixTypeface` bir yazı tipini font dosyalarıyla söyler; her dosya, uygulamanın `R.font`'undaki kaynağı ve ağırlığıyla bir `PantrixFont`'tur. `rememberPantrixTypography(typeface)` ölçeği o yazı tipiyle verir; `codeTypeface` kodu kendi yazı tipiyle yazdırır. `rememberPantrixFontFamily` yalnızca aileyi verir.
**An app's typeface.** `PantrixTypeface` names a typeface by its font files; each file, with its resource in the app's `R.font` and its weight, is a `PantrixFont`. `rememberPantrixTypography(typeface)` gives the scale in that typeface; `codeTypeface` has code written in a typeface of its own. `rememberPantrixFontFamily` gives the family alone.

> **İlk kareden.** Android bir fontu istendiği yerde okur: yazı ilk karesinden kendi yazı tipiyle çizilir, yazı tipi değişince de yenisiyle. Yazı tipinde olmayan bir karakter, bir Arapça harf gibi, sistemin fontlarıyla çizilir.
**From the first frame.** Android reads a font where it is asked for: text is drawn in its own typeface from its first frame, and in the new one as the typeface changes. A character the typeface lacks, an Arabic letter say, is drawn in the system's fonts.

> **Bir bölümün yazı tipi.** `PantrixTheme(typography = …)` içindeki her bileşene o tipografiyi verir: uygulamanın tamamına ya da yalnızca bir bölümüne.
**A section's typeface.** `PantrixTheme(typography = …)` gives that typography to every component inside it: to the whole app, or to one section of it alone.

> **Stil görünüştür, rol değil.** Başlık stiliyle yazılan metin TalkBack için başlık olmaz: onu `PantrixText`'in `role` parametresi söyler, `TextRole.Heading(level)`.
**A style is a look, not a role.** Text set in a heading style is not a heading to TalkBack: that is what the `role` parameter of `PantrixText` says, `TextRole.Heading(level)`.

> **Sistemin yazı boyutu.** Ölçeğin boyutları, satır yükseklikleri ve harf aralıkları sp ile verilir: Android'in yazı boyutu ayarı büyütüldüğünde yazı da onunla büyür.
**The system's font size.** The scale's sizes, line heights and letter spacings are given in sp: when Android's font size setting is raised, the text grows with it.
