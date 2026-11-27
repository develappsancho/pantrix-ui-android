# components/data/tag/Tag.kt

> A short label on a piece of data, a status, a category or a version, in a role's colour: read, never pressed.
Bir veri parçasının üstünde kısa bir etiket, bir durum, bir kategori ya da bir sürüm, bir rolün renginde: okunur, hiç basılmaz.

> label, status, pill, lozenge, category, version
etiket, durum, hap, kategori, sürüm, durum etiketi

> A short label on a piece of data: a status, a category, a version.
Bir verinin üstündeki kısa bir etiket: bir durum, bir kategori, bir sürüm.

> A tag is read. Something that is removed or chosen is a chip, and a count or a dot on another element is a badge. Pressed by nothing, a tag takes no focus, has no touch target and is lower than a chip: it stands inside a row without taking it over. Given `onClick`, a tag that says how something stands also opens what changes it, a menu of the choices, with a chevron as its `trailingIcon`: it is a button then, a stop for the keys, and its press is reported as a `Tag` event. It keeps its own size in the layout, so that a tight row keeps its height, and a press around it is its press too, as far as Android's touch target.
Bir etiket okunur. Kaldırılan ya da seçilen bir şey bir chip, başka bir öğenin üstündeki bir sayı ya da nokta bir rozettir. Hiçbir şeyle basılmayan bir etiket odak almaz, dokunma hedefi yoktur ve bir chip'ten alçaktır: bir satırın içinde, onu ele geçirmeden durur. `onClick` verilince bir şeyin nasıl durduğunu söyleyen bir etiket onu değiştireni de açar, seçeneklerin bir menüsünü, `trailingIcon`'u olarak bir okla: o zaman bir düğmedir, tuşlar için bir duraktır, basışı da bir `Tag` olayı olarak bildirilir. Yerleşimde kendi boyunu korur, sıkışık bir satır da böylece kendi yüksekliğini korur; çevresine bir basış da, Android'in dokunma hedefi kadar, onun basışıdır.

> The words carry the meaning, not the colour: "Overdue" in the danger tone says the same to someone who cannot see that it is red. A tag whose words are a colour's name has nothing to say.
Anlamı renk değil sözler taşır: tehlike tonundaki "Gecikmiş", onun kırmızı olduğunu göremeyen birine de aynı şeyi söyler. Sözü bir rengin adı olan etiketin söyleyecek bir şeyi yoktur.

> The words are one line, set in `textStyle`, the theme's footnote type unless given, and are cut where the room ends. A larger type makes the tag taller. An `icon` or a `dot` stands before them, at the start of the line, which is the right in a right-to-left layout. A screen reader hears the tag as one thing, its words, or `contentDescription` in their place.
Sözler tek satırdır, `textStyle` ile, verilmezse temanın footnote stiliyle yazılır ve yer bittiği yerde kesilir. Yazı büyüyünce etiket de uzar. Sözlerin önünde, satırın başında bir `icon` ya da bir `dot` durur; sağdan sola bir düzende orası sağdır. Ekran okuyucu etiketi tek bir şey olarak duyar: sözlerini, ya da onların yerine `contentDescription`'ı.

> what the tag says: a word or two.
etiketin söylediği: bir iki söz.

> the tag's modifier.
etiketin modifier'ı.

> the colour role the tag is drawn in.
etiketin çizildiği renk rolü.

> how much of the role the tag wears.
etiketin rolün ne kadarını giydiği.

> drawn before the words, in their colour. It says nothing to a screen reader.
sözlerin önüne, onların renginde çizilir. Ekran okuyucuya bir şey söylemez.

> whether a small disc in the role's full colour stands before the words, where there is no `icon`: a status a row is in.
`icon` olmadığında sözlerin önünde rolün dolu renginde küçük bir daire durup durmadığı: bir satırın içinde bulunduğu durum.

> what a screen reader says for the tag in place of its words, or null for the words.
ekran okuyucunun etiket için sözlerinin yerine söylediği, ya da sözler için null.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: çevreleyen her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this tag's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
bu etiketin tonununkilerin yerine kendi renkleri: verdikleri, geri kalanlar için tonunkiler.

> the type the words are set in: the theme's `footnote` unless given. Their colour is the tag's.
sözlerin yazı stili: verilmezse temanın `footnote` stili. Renklerini etiket verir.

> drawn after the words, in their colour: the chevron of a tag that opens a menu. It says nothing to a screen reader.
sözlerden sonra, onların renginde çizilir: bir menü açan etiketin oku. Ekran okuyucuya bir şey söylemez.

> called when the tag is pressed, which makes it a button; null for a tag that is only read.
etikete basılınca çağrılır, bu da onu bir düğme yapar; yalnızca okunan bir etiket için null.

> the tag's automation key: it is `Tag_<tagKey>`, and is tagged only when given one.
etiketin otomasyon anahtarı: etiket `Tag_<tagKey>` olur, ve yalnızca bir anahtar verildiğinde test etiketi alır.

> What a tag means: one of the theme's colour roles, so a brand changes every tag at once.
Bir etiketin ne anlattığı: temanın renk rollerinden biri, böylece bir marka bütün etiketleri bir kerede değiştirir.

> The tone chooses the role, and `TagVariant` how much of it the tag wears. A tone says nothing by itself: a screen reader hears the tag's words and not its colour, so what the colour means has to be in the words.
Ton rolü seçer, `TagVariant` de etiketin ondan ne kadar giydiğini. Bir ton kendi başına bir şey söylemez: ekran okuyucu etiketin rengini değil sözlerini duyar, bu yüzden rengin anlattığı sözlerde de olmalıdır.

> The brand's colour: the tag that matters most in a row of them.
Markanın rengi: bir sıradaki etiketlerden en önemlisi.

> Something worth knowing that is neither good nor bad: a type, a channel.
Ne iyi ne kötü, bilinmeye değer bir şey: bir tür, bir kanal.

> Something that worked or is well: paid, in stock, passing.
İşe yarayan ya da yolunda olan bir şey: ödendi, stokta, geçiyor.

> Something to look at before it becomes a problem: expiring, low stock.
Sorun olmadan önce bakılacak bir şey: süresi doluyor, az stok.

> Something that failed or cannot be undone: overdue, rejected.
Başarısız olan ya da geri alınamayan bir şey: gecikmiş, reddedildi.

> A category with no judgement in it: a topic, a version. The default.
İçinde bir yargı olmayan bir kategori: bir konu, bir sürüm. Varsayılan.

> How much of the page a tag takes: its weight, not its meaning.
Bir etiketin sayfadan ne kadar yer kapladığı: anlamı değil, ağırlığı.

> The role's pale fill, written in the colour the theme pairs with it. The default: read without shouting.
Rolün soluk dolgusu, temanın onunla eşlediği renkte yazılır. Varsayılan: bağırmadan okunur.

> The role's full colour, written in its pair: for the one state a row is about.
Rolün dolu rengi, eşinde yazılır: bir satırın asıl durumu için.

> No fill, and an edge and the words in the role's full colour: for a page that has colour in it already. On a fill that is not the theme's ground, the edge and the words are what is written there.
Dolgu yok; kenar ve sözler rolün dolu renginde: içinde zaten renk olan bir sayfa için. Temanın zemini olmayan bir dolgunun üstünde kenar ve sözler orada yazılan renktedir.
