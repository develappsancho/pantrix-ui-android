# components/elements/text/Text.kt

> Text in one of the theme's type roles, which a screen reader hears as prose, a heading, a label or not at all.
Temanın yazı rollerinden birindeki yazı; ekran okuyucu onu düz yazı, başlık ya da etiket olarak duyar, ya da hiç duymaz.

> label, paragraph, heading, typography, caption, body text
yazı, metin, etiket, paragraf, başlık, tipografi, açıklama yazısı

> What a piece of text *is*, which decides how a screen reader treats it.
Bir metnin ne *olduğu*: ekran okuyucunun ona nasıl davranacağını bu belirler.

> A visual style is not a substitute: text styled like a heading but not marked as one is invisible to the heading-navigation every screen reader user relies on to skim a page.
Görsel bir stil bunun yerini tutmaz: başlık gibi yazılmış ama başlık olarak işaretlenmemiş bir metin başlıktan başlığa gezinmede görünmez, oysa ekran okuyucu kullanan herkes bir sayfaya göz gezdirmek için bu gezinmeye güvenir.

> Ordinary prose.
Düz yazı.

> The heading's depth: 1 for the page's title, 2 for its sections, and so on down.
Başlığın derinliği: sayfanın başlığı için 1, bölümleri için 2, ve böyle aşağı doğru.

> A heading at `level` (1 = page title). Enables heading navigation.
`level` düzeyinde bir başlık (1 = sayfanın başlığı). Başlıktan başlığa gezinmeyi sağlar.

> Names a control or a value.
Bir kontrolü ya da bir değeri adlandırır.

> Purely visual — hidden from assistive technology.
Yalnızca görseldir: yardımcı teknolojilerden gizlenir.

> For text already announced by something else: the letter inside an avatar whose content description is the person's full name. Its words are left out of the semantics tree, so a parent heard as one does not read them with its own: a test finds it by its tag.
Başka bir şeyin zaten duyurduğu metin içindir: içerik açıklaması kişinin tam adı olan bir avatarın içindeki harf gibi. Sözleri semantik ağacına girmez, böylece tek bir öğe olarak duyulan bir üst öğe onları kendi sözleriyle birlikte okumaz: bir test onu etiketiyle bulur.

> Text in the theme's type. `style` is the base text unless given, `LocalPantrixTextStyle`: the label role, or what a part of the screen around it provides. `role` tells a screen reader what the text is: a heading, a label, decoration. `selectable` lets the user select and copy it.
Temanın yazı ölçeğinde bir metin. `style` verilmezse temel yazıdır, `LocalPantrixTextStyle`: label stili ya da ekranın çevresindeki bölümünün verdiği. `role` ekran okuyucuya metnin ne olduğunu söyler: bir başlık, bir etiket ya da süs. `selectable` ile kullanıcı metni seçer ve kopyalar.

> The colour is `color`, or else the style's, or else the theme's `textPrimary`: on the theme's own grounds, the page, a surface and a card, a text is drawn in the primary text colour. Only a fill says otherwise: on a solid button, a card filled with a role's colour or anything else that gives its content a colour, a text takes that colour, which is the one that reads there.
Renk `color`'dır. Verilmezse stilin rengi, o da yoksa temanın `textPrimary`'sidir: temanın kendi zeminlerinde, yani sayfada, bir yüzeyde ve bir kartta metin birincil yazı rengiyle yazılır. Bunu yalnızca bir dolgu değiştirir: dolu bir düğmenin, bir rolün rengiyle doldurulmuş bir kartın ya da içeriğine renk veren başka bir şeyin üstünde metin o rengi alır. Orada okunan renk odur.

> The text is set in the size its style says, and what does not fit is cut as `overflow` says. A text that is to get smaller to fit its room is `PantrixAutoText`.
Metin stilinin söylediği boyutta yazılır ve sığmayan kısmı `overflow`'un dediği gibi kesilir. Yerine sığmak için küçülmesi gereken metin `PantrixAutoText`'tir.

> the text.
metin.

> the text's modifier.
metnin modifier'ı.

> the base text: `LocalPantrixTextStyle` unless given, the label role or what a part of the screen around it provides.
temel metin: verilmezse `LocalPantrixTextStyle`, yani label rolü ya da ekranın çevresindeki bir parçanın sağladığı.

> the text's colour, or else the style's, or else the theme's `textPrimary`; on a fill, the colour written there.
metnin rengi, yoksa stilin rengi, o da yoksa temanın `textPrimary`'si; bir dolgunun üstünde, oraya yazılan renk.

> how the lines are aligned in the text's width.
satırların metnin genişliği içinde nasıl hizalandığı.

> the most lines the text takes; what goes past them is cut as `overflow` says.
metnin en çok kaç satır aldığı; onları aşan kısım `overflow`'un dediği gibi kesilir.

> the least lines the text is tall.
metnin en az kaç satır yüksekliğinde olduğu.

> how a text longer than `maxLines` is cut: with an ellipsis unless told.
`maxLines`'tan uzun bir metnin nasıl kesildiği: başka bir şey söylenmedikçe üç noktayla.

> whether the text wraps where its width ends.
metnin, genişliğinin bittiği yerde satırlara bölünüp bölünmediği.

> what the text is, for a screen reader: prose, a heading, a label or decoration.
metnin ekran okuyucu için ne olduğu: düz yazı, bir başlık, bir etiket ya da süs.

> whether the user can select the text and copy it.
kullanıcının metni seçip kopyalayıp kopyalayamayacağı.

> called with the text as it is laid out.
metin yerleştirilirken onunla çağrılır.

> the text's automation key: the text is `Text_<tagKey>`. Without one it has no tag.
metnin otomasyon anahtarı: metin `Text_<tagKey>`'dır. Anahtar yoksa etiketi olmaz.

> `PantrixText` for an `AnnotatedString`, with its spans and links, and `inlineContent` for the placeholders it names.
`AnnotatedString` alan `PantrixText`: metnin biçimli parçalarını ve bağlantılarını çizer, metnin adını verdiği yer tutucular için de `inlineContent` alır.

> the text, with its spans and links.
metin, aralıkları ve bağlantılarıyla.

> what stands in each placeholder `text` names, by its id.
`text`'in adını verdiği her yer tutucuda, kimliğine göre duran.
