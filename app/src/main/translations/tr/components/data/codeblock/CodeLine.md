# components/data/codeblock/CodeLine.kt

> The lines of `code`, each with the runs of `tokens` that lie on it: what the `PantrixCodeBlock` that takes a text is given, and where a screen starts that marks some of the lines itself.
`code`'un satırları; her biri, `tokens`'ın üstüne düşen parçalarıyla: bir metin alan `PantrixCodeBlock`'a verilen budur, satırların bir kısmını kendisi işaretleyen ekran da buradan başlar.

> A line ends at a line feed, at a carriage return, or at the two together. The break that ends the text ends its last line and starts no other: a file that ends as files do has no empty line after it. A text of nothing is one empty line.
Bir satır satır beslemede, satır başında ya da ikisi birlikteyken biter. Metni bitiren satır sonu son satırı bitirir ve yenisini başlatmaz: dosyaların bittiği gibi biten bir dosyanın ardında boş bir satır yoktur. Boş bir metin tek bir boş satırdır.

> the text.
Metin.

> the runs of `code` that have a colour, placed by the letters of the whole text. A run that goes over a line's end, as a comment of several lines does, is cut into one for each line.
`code`'un rengi olan parçaları; yerleri metnin tamamının harfleriyle sayılır. Bir satırın sonunu aşan parça, birkaç satırlık bir yorum gibi, her satır için bir parçaya bölünür.

> the lines in the text's order, without what ends them.
Metnin sırasıyla satırlar; onları bitiren olmadan.

> One line of a `PantrixCodeBlock`: what it says, how it is coloured, and what is said about it.
Bir `PantrixCodeBlock`'un bir satırı: ne yazdığı, nasıl renklendirildiği ve hakkında ne söylendiği.

> What is said about a line is carried by the line and not kept beside the lines under its number: a number can name a line the block does not have.
Bir satır hakkında söyleneni satırın kendisi taşır; satırların yanında, numarasının altında tutulmaz: bir numara, blokta olmayan bir satırı gösterebilir.

> The line, without what ends it. A tab in it is laid out as wide as four spaces, wherever it stands in the line: write the room as spaces where columns are to line up after words of different lengths.
Satır; onu bitiren olmadan. İçindeki bir sekme, satırın neresinde olursa olsun dört boşluk genişliğinde dizilir: farklı uzunlukta sözcüklerden sonra sütunların hizalanması gereken yerde boşluğu boşluk karakterleriyle yaz.

> The runs of `text` that have a colour, each placed by the letters of this line.
`text`'in rengi olan parçaları; her birinin yeri bu satırın harfleriyle sayılır.

> What is said about the line, or nothing.
Satır hakkında söylenen, ya da hiçbir şey.

> One coloured run of a text of code: the letters from `start` up to `end`, and what they are.
Bir kod metninin renkli bir parçası: `start`'tan `end`'e kadarki harfler ve ne oldukları.

> Its place counts the letters of the text it is given with: of the whole text for `codeLines`, which then cuts a run that goes over several lines into one for each, and of the line itself for a `CodeLine`. Where two runs lie over the same letters the later one colours them. What reaches past the text's end is cut there, and a run that holds nothing colours nothing.
Yeri, birlikte verildiği metnin harfleriyle sayılır: `codeLines` için metnin tamamının harfleriyle, ki o birkaç satırı aşan bir parçayı her satır için bir parçaya böler; bir `CodeLine` için satırın kendi harfleriyle. İki parça aynı harflerin üstündeyse sonra gelen boyar. Metnin sonunu aşan kısım orada kesilir; içinde bir şey olmayan parça hiçbir şeyi boyamaz.

> The place of the run's first letter, counted from nought.
Parçanın ilk harfinin yeri; sıfırdan sayılır.

> The place after its last letter.
Son harfinden sonraki yer.

> What the run is.
Parçanın ne olduğu.

> What a run of code is, which is what it is coloured by.
Bir kod parçasının ne olduğu; rengini veren de budur.

> Each kind is drawn in a colour of the theme's, and two kinds that seldom meet in one language share one: a `Property` is drawn as a `Type` is and a `Tag` as a `Keyword` is, since the files of data and of settings, JSON, YAML, TOML, have properties and no types, and the markups, XML and HTML, have tags and no keywords. A screen that shows the two side by side gives them colours of their own. A reader of a language that knows more folds the rest in: an operator is `Punctuation`, an escape inside a string is a part of the `StringLiteral`.
Her tür temanın bir renginde çizilir; bir dilde pek bir araya gelmeyen iki tür bir rengi paylaşır: `Property`, `Type` gibi, `Tag` da `Keyword` gibi çizilir, çünkü veri ve ayar dosyalarında, JSON'da, YAML'da, TOML'da nitelikler vardır ama tipler yoktur; işaretleme dillerinde, XML'de ve HTML'de de etiketler vardır ama anahtar sözcükler yoktur. İkisini yan yana gösteren bir ekran onlara kendi renklerini verir. Bir dili okuyan daha fazlasını biliyorsa gerisini bunlara katar: bir işleç `Punctuation`, bir metnin içindeki kaçış ise `StringLiteral`'ın parçasıdır.

> What no other kind claims: names, the room between words. A token of it takes a colour off what is under it.
Başka hiçbir türün sahiplenmediği: adlar, sözcüklerin arasındaki boşluk. Bu türden bir parça, altındakinin rengini kaldırır.

> A comment. It is slanted as well as coloured.
Yorum. Renkli olduğu gibi eğik de yazılır.

> A word of the language: `fun`, `val`, `return`.
Dilin bir sözcüğü: `fun`, `val`, `return`.

> The name of a type.
Bir türün adı.

> A string or a character, with its quotes.
Tırnaklarıyla birlikte bir metin ya da bir karakter.

> A number.
Bir sayı.

> Brackets, commas, semicolons: what holds the code together and says nothing itself.
Parantezler, virgüller, noktalı virgüller: kodu bir arada tutan ve kendisi bir şey söylemeyen.

> A name that says something about what follows it: `@Composable`, `@Override`, a decorator, an attribute.
Ardından geleni niteleyen bir ad: `@Composable`, `@Override`, bir dekoratör, bir öznitelik.

> The name of a member or a setting: a key of a JSON object or of a YAML map, a setting's name in a file of settings, an attribute of an XML element, a property after a dot. It is drawn as a `Type` is, unless it is given a colour of its own.
Bir üyenin ya da bir ayarın adı: bir JSON nesnesinin ya da bir YAML eşlemesinin anahtarı, bir ayar dosyasında bir ayarın adı, bir XML öğesinin niteliği, bir noktadan sonraki özellik. Kendi rengi verilmedikçe `Type` gibi çizilir.

> The name of an element of a markup: `div` in `<div>`, with its brackets left to `Punctuation`. It is drawn as a `Keyword` is, unless it is given a colour of its own.
Bir işaretleme dilinde bir öğenin adı: `<div>`'deki `div`; köşeli parantezleri `Punctuation`'a kalır. Kendi rengi verilmedikçe `Keyword` gibi çizilir.

> What is said about a line of code: a band behind the line in the soft fill of the `tone`'s role, a bar down its left edge in the role's colour unless `showBar` is false, with a `gutter` a sign before its number, and with a `message` the message under the line.
Bir kod satırı hakkında söylenen: satırın arkasında `tone`'un rolünün yumuşak dolgusunda bir bant, `showBar` false değilse sol kenarında rolün renginde bir çubuk, `gutter` verilirse numarasının önünde bir işaret ve `message` verilirse satırın altında mesaj.

> What the mark means.
İşaretin ne demek olduğu.

> What is written under the line, in the app's own words and in its reading direction. A screen reader comes to it after the line. Nothing by default: the band alone.
Satırın altına yazılan; uygulamanın kendi sözleriyle ve okuma yönünde. Ekran okuyucu ona satırdan sonra gelir. Verilmezse yoktur: yalnızca bant kalır.

> What said so, at the message's end: a rule's name, a check's. It is written only with a message.
Bunu söyleyen; mesajın sonunda durur: bir kuralın ya da bir denetimin adı. Yalnızca mesajla birlikte yazılır.

> The tone the bar down the line's left edge is drawn in, where it is not the band's: the one line of several marked alike that the screen is at, as the difference a comparison shows. The `tone`'s by default.
Satırın sol kenarından inen çubuğun, bandınki değilse çizildiği ton: aynı biçimde işaretli birkaç satırdan ekranın üzerinde durduğu tek satır, bir karşılaştırmanın gösterdiği fark gibi. Varsayılan olarak `tone`'unki.

> A sign of a character or two before the line's number, written in what the theme pairs with the band: `+`, `−` and `~` for a line a comparison added, took out and changed. The lines leave room for the widest sign once any line has one, so that they start under one another, and without numbers the sign stands alone before the code. A screen reader does not read it, as it does not read the numbers: what the line is stands in the `message`, as words, or in the `description`. Nothing by default.
Satırın numarasından önce, temanın bantla eşleştirdiğiyle yazılan bir iki karakterlik bir işaret: bir karşılaştırmanın eklediği, çıkardığı ve değiştirdiği satır için `+`, `−` ve `~`. Herhangi bir satırın işareti olunca satırlar en geniş işarete yer bırakır, böylece alt alta başlarlar; numaralar olmadan işaret kodun önünde tek başına durur. Ekran okuyucu onu, numaraları okumadığı gibi okumaz: satırın ne olduğu sözlerle `message`'da ya da `description`'da durur. Varsayılan hiçbiri.

> Whether the line carries a bar at all: true by default. Without one the band alone marks it, and the bar of the one line a screen is at stands out among many lines marked alike. `bar` is not drawn either.
Satırın bir çubuğu olup olmadığı: varsayılan olarak true. Çubuksuz satırı yalnızca bandı işaretler; aynı biçimde işaretli birçok satırın arasında ekranın üzerinde durduğu tek satırın çubuğu böylece öne çıkar. O zaman `bar` da çizilmez.

> What a screen reader is told of the line or the stretch, where nothing on the screen says it in words: `Changed`, for a line with a `~` before it and no message. It is never drawn. A code editor says it as the caret comes to the mark and with a line read apart from the field; a code block with the line. Nothing by default.
Ekranda hiçbir şeyin sözle söylemediği yerde ekran okuyucuya satırın ya da parçanın ne olduğu: önünde bir `~` olan ve mesajı olmayan bir satır için `Değişti`. Hiç çizilmez. Bir kod düzenleyici onu imleç işarete gelince ve alandan ayrı okunan bir satırla, bir kod bloğu da satırla söyler. Varsayılan hiçbiri.

> What can be done about what the mark says, one or two of them: a fix, the next problem. A code editor draws them as buttons under the message it shows, and Ctrl+. takes the focus to the first; a code block draws none. None by default.
İşaretin söylediği için ne yapılabileceği, bir ya da iki tane: bir düzeltme, sonraki sorun. Bir kod düzenleyici onları gösterdiği mesajın altında düğmeler olarak çizer, Ctrl+. odağı ilkine götürür; bir kod bloğu hiçbirini çizmez. Varsayılan hiçbiri.

> What a mark on a line of code means: the role of the theme its band is drawn in, and its bar where the mark gives the bar no tone of its own and shows one.
Bir kod satırındaki işaretin ne demek olduğu: bandının, işaret çubuğa kendi tonunu vermiyorsa ve bir çubuk gösteriyorsa çubuğunun da çizildiği, temanın rolü.

> A tint says nothing to someone who cannot see it. What a mark means stands in its message, as words.
Bir boya, onu göremeyene bir şey söylemez. Bir işaretin ne demek olduğu, mesajında sözle yazar.

> The brand's colour: the line someone was sent to, the one a step of a guide is about.
Markanın rengi: birinin gönderildiği satır, bir kılavuzun bir adımının anlattığı satır.

> Something worth knowing that is neither good nor bad.
İyi ya da kötü olmayan, bilinmeye değer bir şey.

> Something that is well: a line that was added, a check that passed.
İyi giden bir şey: eklenen bir satır, geçen bir denetim.

> Something to look at before it becomes a problem.
Sorun olmadan önce bakılacak bir şey.

> Something that is wrong: a finding, a failure, a line that was taken out.
Yanlış giden bir şey: bir bulgu, bir hata, çıkarılan bir satır.

> Set apart without a judgement in it.
İçinde bir yargı olmadan ayrı tutulan.

> What can be done about what a `CodeMark` says: a button under its message, named by `label`, that runs `onClick`.
Bir `CodeMark`'ın söylediği için yapılabilecek olan: mesajının altında, `label` ile adlandırılan ve `onClick`'i çalıştıran bir düğme.

> What the action does, in a few words: `Add the comma`.
Eylemin ne yaptığı, birkaç sözcükle: `Virgülü ekle`.

> What the action does. The editor gives the focus back to its text after it.
Eylemin yaptığı. Düzenleyici ondan sonra odağı metnine geri verir.

> The role of the theme this tone is drawn in.
Bu tonun çizildiği temanın rolü.
