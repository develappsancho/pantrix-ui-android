# foundation/token/typography/PantrixTypography.kt

> Nine type roles: eight from the largest to the smallest, `display > headline > title > callout > body > label > footnote > caption`, and `code` beside them, a label's size in a monospace family.
Dokuz yazı stili: büyükten küçüğe sekizi, `display > headline > title > callout > body > label > footnote > caption`, ve yanlarında `code`: label boyutunda, eş aralıklı bir ailede.

> Page title. Typically one per screen.
Sayfa başlığı. Çoğunlukla ekranda bir tane olur.

> Section heading.
Bölüm başlığı.

> Card, panel or dialog title.
Kart, panel ya da dialog başlığı.

> Emphasised body: a lead paragraph, an empty state's description.
Öne çıkan gövde: bir giriş paragrafı, boş bir ekranın açıklaması.

> Body text: a paragraph, a description, what a field is typed in.
Gövde metni: bir paragraf, bir açıklama, bir alana yazılan.

> Control label: button, nav item, form field label, tab. The base text: what the theme starts `LocalPantrixTextStyle` at, and so what a `PantrixText` is set in when it is given no style.
Kontrol etiketi: düğme, gezinme öğesi, form alanının etiketi, sekme. Temel yazı: tema `LocalPantrixTextStyle`'ı bununla başlatır, bu yüzden stil verilmeyen bir `PantrixText` bununla yazılır.

> Supporting text: form help, error explanation, secondary guidance.
Yardım metni: form yardımı, hata açıklaması, ikincil yönlendirme.

> Metadata: timestamp, counter, table cell detail.
Üst veri: zaman damgası, sayaç, tablo hücresinin ayrıntısı.

> Identity-bearing text: IDs, event names, code fragments; what a code block and a JSON view are written in.
Kimlik taşıyan metin: ID'ler, olay adları, kod parçaları; bir kod bloğunun ve bir JSON görünümünün yazıldığı stil.

> Pantrix's type scale in its own face, Plus Jakarta Sans, from the library's resources.
Pantrix'in yazı ölçeği, kendi yazı tipi Plus Jakarta Sans ile, kütüphanenin kaynaklarından.

> Pantrix's type scale in `typeface`, an app's own: the scale's sizes and weights, in the fonts the typeface names, and its `code` in `codeTypeface` where one is given.
Pantrix'in yazı ölçeği, bir uygulamanın kendi `typeface`'iyle: ölçeğin boyutları ve ağırlıkları, yazı tipinin adını verdiği fontlarda; `codeTypeface` verilirse `code`'u onda.

> Android reads a font where it is asked for, so the scale is given in `typeface` from the first frame, and in a new one from the frame it is changed in.
Android bir fontu istendiği yerde okur; bu yüzden ölçek ilk kareden `typeface` ile, yenisiyle de değiştirildiği kareden itibaren verilir.

> what every role but `code` is set in.
`code` dışındaki her rolün yazıldığı yazı tipi.

> what `code` is set in: identifiers, values, a code block's lines. Without one, the system's monospace family.
`code`'un yazıldığı yazı tipi: kimlikler, değerler, bir kod bloğunun satırları. Verilmezse sistemin eş aralıklı ailesi.

> Pantrix's type scale, set in `fontFamily`, with `headingFontFamily` for display, headline and title and `monoFamily` for code. Pass a brand's families to keep the scale and change the face.
Pantrix'in yazı ölçeği, `fontFamily` ile yazılmış hâliyle. Display, headline ve title için `headingFontFamily`, code için `monoFamily` kullanılır. Ölçeği koruyup yazı tipini değiştirmek için bir markanın aileleri verilir.
