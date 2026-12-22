# samples/DividerSamples.kt

> Satırların arasında
Between rows

> En yalın hâli: parametresiz bir `PantrixDivider`. Yataydır, bulunduğu yerin genişliğini kaplar, 1dp kalınlığındadır ve temanın `divider` rengindedir. Süstür: ekran okuyucu yalnızca satırları okur.
At its plainest: a `PantrixDivider` with no parameters. It is horizontal, as wide as its container, 1dp thick and in the theme's `divider` colour. It is decorative: a screen reader reads only the rows.

> "Profil"
"Profile"

> "Güvenlik"
"Security"

> "Bildirimler"
"Notifications"

> "E-postayla giriş yap"
"Sign in with email"

> "ya da"
"or"

> "Telefonla giriş yap"
"Sign in with phone"

> "Başta"
"Start"

> "Ortada"
"Centre"

> "Sonda"
"End"

> "Etiketli"
"Labelled"

> "Ya da"
"Or"

> "Gelen kutusu"
"Inbox"

> "Yıldızlılar"
"Starred"

> "Arşiv"
"Archive"

> "12 gönderi"
"12 posts"

> "340 takipçi"
"340 followers"

> "28 takip"
"28 following"

> "Kalın"
"Bold"

> "Eğik"
"Italic"

> "Bağlantı"
"Link"

> "Teslimat adresi"
"Delivery address"

> "Atatürk Cad. No: 12, İzmir"
"Atatürk Cad. No: 12, İzmir"

> "Fatura adresi"
"Billing address"

> "Teslimat adresiyle aynı"
"Same as delivery address"

> "Geri alınamayan işler"
"Actions that cannot be undone"

> "Aylık plan"
"Monthly plan"

> "Yıllık plan"
"Yearly plan"

> "Ömür boyu"
"Lifetime"

> "Sipariş özeti"
"Order summary"

> "Toplam: 240 TL"
"Total: 240 TL"

> Etiketli
Labelled

> `label` çizginin üstüne bir yazı koyar: çizgi yazının iki yanında sürer. Bir giriş ekranında iki yolun arasındaki "ya da" böyle yazılır.
`label` puts a text on the line: the line runs on both sides of the text. On a sign-in screen, the "or" between two ways in is written like this.

> Etiket temanın `label` stilinde ve ikincil yazı rengindedir. Etiketli çizgi süs değildir: ekran okuyucu etiketi okur.
The label is in the theme's `label` style and its secondary text colour. A labelled line is not decorative: a screen reader reads the label.

> Etiketin yeri
Where the label sits

> `align` etiketin çizginin neresinde duracağını söyler; varsayılanı `Center`'dır. `Start` ve `End` etiketi bir yana yaslar ama kenara yapıştırmaz: o yanda kısa bir çizgi kalır.
`align` says where along the line the label sits; its default is `Center`. `Start` and `End` move the label to one side, but not right up to the edge: a short stretch of line stays on that side.

> Kalınlık
Thickness

> `thickness` çizginin kalınlığıdır: sırayla 1dp (varsayılan, `DefaultThickness`), iki katı ve dört katı. Etiketli çizgide yazının iki yanındaki çizgiler de o kalınlıktadır.
`thickness` is how thick the line is: 1dp (the default, `DefaultThickness`), twice that and four times that, in that order. On a labelled line the lines on both sides of the text are that thick too.

> Kesikli
Dashed

> `dash` çizgiyi kesiklere böler: `DividerDash` bir kesiğin ve arkasındaki boşluğun uzunluğudur, boşluk verilmezse kesik kadar. Bir formun eylemlerini ya da bir listenin satırlarını ayıran kesikli çizgi böyle çizilir. Kesikler çizginin başından başlar; etiketli çizgide yazının iki yanı, dikey çizgide üstten aşağısı kesiklidir.
`dash` breaks the line into dashes: `DividerDash` is how long a dash and the gap after it are, the gap as long as the dash unless told. The dashed rule that sets a form's actions or a list's rows apart is drawn so. The dashes start at the line's start; on a labelled line both sides of the words are dashed, and a vertical line from its top down.

> Girinti
Indent

> `startIndent` çizginin başında boşluk bırakır: çizgi ikonun altından değil, yazının hizasından başlar. Burada ikon 24dp, yazıyla arası 16dp; girinti ikisinin toplamıdır, 40dp.
`startIndent` leaves a gap before the line: the line starts level with the text, not under the icon. Here the icon is 24dp and the gap to the text 16dp; the indent is the sum of the two, 40dp.

> Listenin sonundaki çizgi girintisizdir (`DefaultStartIndent`, 0dp): liste orada biter.
The line at the end of the list has no indent (`DefaultStartIndent`, 0dp): the list ends there.

> Etiketli bir çizgide `startIndent` kullanılmaz. Dikey çizgide boşluk çizginin üstünde kalır.
`startIndent` is not used on a labelled line. On a vertical line the gap is above the line.

> Dikey
Vertical

> `PantrixVerticalDivider` bulunduğu yerin yüksekliğini kaplar; bu yüzden yüksekliği belli bir yere konur. Üst satırda yüksekliği satır verir: `Modifier.height(IntrinsicSize.Min)` satırı içindeki yazının boyuna indirir, çizgi de o kadar olur. Alt satırda yükseklik çizginin kendisine verildi: `PantrixTheme.spacing.xl`, varsayılan yoğunlukta 24dp.
`PantrixVerticalDivider` is as tall as its container, so it is put where the height is known. In the top row the row gives the height: `Modifier.height(IntrinsicSize.Min)` brings the row down to the height of the text in it, and the line is as tall. In the bottom row the height was given to the line itself: `PantrixTheme.spacing.xl`, 24dp at the default density.

> Dikey çizgi etiket taşımaz ve ekran okuyucudan gizlidir.
A vertical line carries no label and is hidden from screen readers.

> Yönü parametreyle
Its orientation as a parameter

> `PantrixDivider` yönünü bir değer olarak alır: `DividerOrientation.Horizontal` bir `PantrixHorizontalDivider`, `DividerOrientation.Vertical` bir `PantrixVerticalDivider` çizer. Yön bir koşula bağlı olduğunda tek bir çağrı ikisini de karşılar.
`PantrixDivider` takes its orientation as a value: `DividerOrientation.Horizontal` draws a `PantrixHorizontalDivider`, `DividerOrientation.Vertical` a `PantrixVerticalDivider`. Where the orientation depends on a condition, one call covers both.

> Burada iki sütunun içindeki çizgiler yatay, sütunların arasındaki dikey. `label` ve `align` yalnızca yatay çizgide geçerlidir.
Here the lines inside the two columns are horizontal, and the one between the columns is vertical. `label` and `align` apply to a horizontal line only.

> Kendi renginde
In its own colour

> `color` çizgiyi verilen renkte çizer: üstteki temanın hiçbir rolünde olmayan, uygulamanın kendi morunda; alttaki temanın `danger` rolünde.
`color` draws the line in the colour it is given: the top one in the app's own purple, which is in none of the theme's roles; the bottom one in the theme's `danger` role.

> `color` yalnızca çizgiyi boyar. Alttaki çizginin etiketi yine temanın ikincil yazı rengindedir.
`color` paints the line alone. The label of the bottom line is still in the theme's secondary text colour.

> Bir dolgunun üstünde
On a fill

> Hiçbir çizgiye renk verilmedi. Temanın `divider` rengi temanın kendi zeminleri içindir; bir dolgunun üstünde çizgi, orada yazılan rengin bir payıdır (yüzde otuzu), etiket de o rengin kendisi.
No line here was given a colour. The theme's `divider` colour is for the theme's own grounds; on a fill the line is a share of the colour that is written there (thirty per cent of it), and the label is that colour itself.

> Üstteki yüzey temanın `primary` renginde: çizgi rolün `onColor`'ından türer. Alttaki dolu bir kart (`CardVariant.Filled`): çizgi kartın içerik renginden türer.
The surface at the top is in the theme's `primary` colour: the line comes from the role's `onColor`. The one below is a filled card (`CardVariant.Filled`): the line comes from the card's content colour.

> Sağdan sola
Right to left

> `DividerAlign.Start` ve `startIndent` satırın başladığı yana göredir, sola göre değil. Bu örnek yazı yönünü kendi içinde sağdan sola çevirir: etiket sağda durur, ikinci çizginin girintisi sağdan bırakılır.
`DividerAlign.Start` and `startIndent` go by the side a line starts on, not by the left. This example turns the reading direction to right-to-left inside itself: the label sits on the right, and the second line's indent is on the right.

> İçeriği ayıran ince bir çizgi: bir listenin satırları arasında, bir kartın bölümleri arasında, bir araç çubuğunun grupları arasında. Yatay ya da dikey çizilir; yatay olanı üstünde bir etiket taşıyabilir, bir giriş ekranında iki yolun arasındaki "ya da" gibi.
A thin line that separates content: between the rows of a list, the sections of a card, the groups of a toolbar. It is drawn horizontal or vertical; a horizontal one can carry a label, like the "or" between two ways in on a sign-in screen.

> Üç composable'dır: `PantrixHorizontalDivider`, `PantrixVerticalDivider` ve yönünü `orientation` ile alan `PantrixDivider`.
It is three composables: `PantrixHorizontalDivider`, `PantrixVerticalDivider`, and `PantrixDivider`, which takes its orientation in `orientation`.

> **Yatay ve dikey.** Yatay çizgi bulunduğu yerin genişliğini, dikey çizgi yüksekliğini kaplar.
**Horizontal and vertical.** A horizontal line is as wide as its container, a vertical one as tall.

> **Etiket.** `label` yatay çizginin üstüne bir yazı koyar. `align` yazının yerini söyler: başta, ortada ya da sonda. Başa ya da sona yaslanan etiketin o yanında kısa bir çizgi kalır.
**Label.** `label` puts a text on a horizontal line. `align` says where the text sits: at the start, in the centre or at the end. At the start or the end, a short stretch of line stays on the label's side.

> **Kalınlık.** `thickness` çizginin kalınlığıdır; varsayılanı 1dp.
**Thickness.** `thickness` is how thick the line is; its default is 1dp.

> **Kesikli.** `dash` çizgiyi `DividerDash`'in kesiklerine ve boşluklarına böler, çizginin başından başlayarak.
**Dashed.** `dash` breaks the line into `DividerDash`'s dashes and gaps, from the line's start.

> **Girinti.** `startIndent` yatay çizginin başında, dikey çizginin üstünde boşluk bırakır. Etiketli bir çizgide kullanılmaz.
**Indent.** `startIndent` leaves a gap before a horizontal line and above a vertical one. It is not used on a labelled line.

> **Bulunduğu yerin rengi.** Renk verilmeyen çizgi temanın kendi zeminlerinde temanın `divider` rengindedir. Bir dolgunun üstünde, o rengin okunmayacağı yerde, orada yazılan rengin bir payıdır: bir rolün yüzeyinde, dolu bir kartta, kendi rengi olan bir menünün satırları arasında.
**The colour of where it stands.** A line that is given no colour is the theme's `divider` on the theme's own grounds. On a fill, where that colour would not read, it is a share of the colour that is written there: on a role's surface, in a filled card, between the rows of a menu that has a colour of its own.

> **Kendi rengi.** `color` çizgiyi verilen renkte çizer. Etiketin rengini değiştirmez: etiket temanın zeminlerinde `textSecondary`, bir dolguda orada yazılan renktedir.
**Its own colour.** `color` draws the line in the colour it is given. It does not change the label's colour: the label is `textSecondary` on the theme's grounds, and the colour that is written there on a fill.

> **Ekran okuyucu.** Etiketsiz çizgi süstür ve ekran okuyucudan gizlenir. Etiketli çizginin etiketi okunur.
**Screen reader.** A line without a label is decorative and hidden from screen readers. A labelled line's label is read.

> **Sağdan sola.** `DividerAlign.Start` ve yatay çizginin `startIndent`'i satırın başladığı yana göredir: sağdan sola bir arayüzde sağdadır.
**Right to left.** `DividerAlign.Start` and a horizontal line's `startIndent` go by the side a line starts on: in a right-to-left interface that is the right.
