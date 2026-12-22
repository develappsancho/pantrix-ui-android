# components/elements/segmentbutton/SegmentButton.kt

> A small set of choices side by side in one control, one of them chosen: a radio group drawn as one control, with a pill that slides to the choice.
Tek bir kontrolde yan yana duran, biri seçili küçük bir seçenek kümesi: tek bir kontrol olarak çizilmiş bir radyo grubu, seçime kayan bir hapla.

> segmented control, segmented button, toggle group, button toggle, single choice
bölümlü kontrol, bölümlü düğme, geçiş grubu, tek seçim, sekmeli seçim

> A segment button: a small set of choices side by side in one control, one of them chosen.
Bir segment düğmesi: tek bir kontrolde yan yana duran birkaç seçenek, biri seçili.

> It is a radio group drawn as one control. A screen reader hears a group of radio buttons, one of them selected, and a choice changes what is on the screen around it at once: a list's order, a chart's span, a map's layer. A pill slides to the chosen segment, and its label takes the primary colour. Choosing the segment that is chosen already does nothing.
Tek bir kontrol olarak çizilmiş bir radyo grubudur. Ekran okuyucu, biri seçili olan bir radyo düğmeleri grubu duyar. Bir seçim, çevresindeki ekranı hemen değiştirir: bir listenin sırasını, bir grafiğin aralığını, bir haritanın katmanını. Seçili segmente bir hap kayar ve segmentin etiketi primary rengini alır. Zaten seçili olan segmenti seçmek bir şey yapmaz.

> The control is one stop for Tab, on the chosen segment. The arrow keys choose the next or the previous segment, the other way round in a right-to-left layout, round from the last to the first, and skip a segment that cannot be chosen. A press takes the focus to the control where a press can.
Kontrol Tab için tek duraktır, seçili segmentte. Ok tuşları sonraki ya da önceki segmenti seçer, sağdan sola düzende yönler değişir. Sondan başa dönerler ve seçilemeyen bir segmenti atlarlar. Basışın odağı taşıyabildiği yerde bir basış odağı kontrole götürür.

> The track is as tall as the style says, with the theme's touch target reserved around it. A label set larger than the track, at a large font scale, makes it taller. Use it for two to five choices of a word or two: for more, or for longer ones, a radio group; for actions rather than a choice, buttons.
İz stilin dediği yüksekliktedir ve çevresinde temanın dokunma hedefi kadar yer ayrılır. Büyük bir yazı ölçeğinde izden büyük yazılan etiket izi yükseltir. Bir iki sözcüklük, iki ila beş seçenek için kullanılır: daha çok ya da daha uzun seçenek için radyo grubu, bir seçim değil de işler için düğmeler kullanılır.

> the choices, in order. An empty list draws nothing.
Seçenekler, sırasıyla. Boş bir liste hiçbir şey çizmez.

> the value of the chosen segment, compared with each option's by `==`. A value no option has, null among them, chooses none: no segment is selected and no pill is drawn.
Seçili segmentin değeri. Her seçeneğin değeriyle `==` ile karşılaştırılır. Hiçbir seçeneğin taşımadığı bir değer, null da böyledir, hiçbirini seçmez: hiçbir segment seçili olmaz ve hap çizilmez.

> called with the value of the segment the user chose, by a press or by a key, when it is not the chosen one already. The control chooses nothing by itself: a segment is chosen when `selected` says so.
Kullanıcının bir basışla ya da bir tuşla seçtiği segmentin değeriyle çağrılır, o segment zaten seçili değilse. Kontrol kendiliğinden bir şey seçmez: `selected` hangi değeri söylüyorsa o segment seçilidir.

> the control's modifier, outside the touch target it reserves.
Kontrolün modifier'ı. Kontrolün ayırdığı dokunma hedefinin dışına uygulanır.

> false disables every segment. The pill stays where it is, so that the choice can still be read.
False verilirse her segment devre dışı kalır. Hap yerinde kalır ki seçim yine okunsun.

> true spans the control across the width it is given, each segment taking an equal share, so that the segments stay where they are whatever their labels say in another language. False makes each segment as wide as its label; in a room too narrow for that, the short labels stay whole and the long ones share what is left.
True verilirse kontrol kendisine verilen genişliğe yayılır ve her segment eşit pay alır: böylece etiketler başka bir dilde ne derse desin segmentler yerinde kalır. False her segmenti etiketi kadar geniş yapar. Buna yetmeyecek kadar dar bir yerde kısa etiketler bütün kalır, uzun olanlar kalanı paylaşır.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
Bu çağrının kendi stili: çevresindeki her stili ezer, yoğunluk ona da uygulanır. Yalnızca verdiği alanlar değişir.

> this control's own colours: the ones it sets, with the theme's for the rest. A disabled control's track and a segment that cannot be chosen keep the theme's.
Bu kontrolün kendi renkleri: verdiği renkler kullanılır, gerisi temanınkilerdir. Devre dışı bir kontrolün izi ve seçilemeyen bir segment temanın renklerinde kalır.

> the type the labels are set in: the style's `labelRole` at its `labelWeight`, which is the theme's `label` unless a style gives one. A label set larger than the track makes it taller, as a large font scale does.
etiketlerin dizildiği yazı: stilin `labelWeight`'inde `labelRole`'ü; bir stil vermedikçe temanın `label`'ı. İzden büyük dizilen bir etiket, büyük bir yazı ölçeğinin yaptığı gibi onu uzatır.

> what a screen reader calls the group of segments, as a radio group is called by what it chooses: `Indentation`. Where words beside the control say it, the same words; null for a group heard by its segments alone.
ekran okuyucunun segmentlerin grubuna ne dediği, bir radyo grubunun seçtiği şeyle çağrıldığı gibi: `Girinti`. Kontrolün yanındaki sözler bunu söylüyorsa aynı sözler; yalnızca segmentleriyle duyulan bir grup için null.

> the control's automation key: the control is `SegmentButton_<tagKey>`, and its segments are named inside it, `SegmentButton_<tagKey>.Segment_<key>`, so that two controls with the same options are told apart. A choice is reported as a `SegmentButton` event, `select`, which carries the segment's key, or its place without one, and never its label.
Kontrolün otomasyon anahtarı: kontrol `SegmentButton_<tagKey>`'dir ve segmentleri onun içinde adlandırılır, `SegmentButton_<tagKey>.Segment_<key>`. Böylece seçenekleri aynı olan iki kontrol birbirinden ayırt edilir. Bir seçim `SegmentButton` olayı olarak bildirilir: `select`. Olay segmentin anahtarını, anahtarı yoksa sırasını taşır, etiketini hiçbir zaman taşımaz.

> One choice of `PantrixSegmentButton`: the value it stands for, its label, an icon or a slot before it, a slot after it, and a key for automation.
`PantrixSegmentButton`'ın bir seçeneği: karşılık geldiği değer, etiketi, etiketin önündeki bir ikon ya da yuva, arkasındaki bir yuva ve otomasyon için bir anahtar.

> Two options are equal when what they hold is: the slots by the lambdas themselves, which a list of options made anew each time it is drawn gives anew. Keep such a list in a `remember` where it is long or drawn often.
İki seçenek tuttukları eşitse eşittir: yuvalar lambdaların kendileriyle karşılaştırılır ve her çizilişte yeniden kurulan bir seçenek listesi onları yeniden verir. Uzun ya da sık çizilen böyle bir listeyi bir `remember` içinde tutun.

> What the control gives to its `onSelect` when the segment is chosen, and compares with its `selected` by `==`.
Segment seçilince kontrolün `onSelect`'ine verdiği ve `selected`'ıyla `==` ile karşılaştırdığı değer.

> The visible text, and the segment's name for a screen reader.
Görünen metin ve ekran okuyucu için segmentin adı.

> Drawn before the label, in the label's colour, or null for none. A screen reader passes over it.
Etiketin önüne, etiketin renginde çizilir. İkon olmayacaksa null verilir. Ekran okuyucu onu atlar.

> Whether the segment can be chosen. A press does nothing on one that cannot, and the arrow keys skip it.
Segmentin seçilip seçilemeyeceği. Seçilemeyen bir segmente basmak bir şey yapmaz ve ok tuşları onu atlar.

> What stands before the label in place of `icon`: no larger than the style's icon size, in the label's colour of the segment's state, chosen, not chosen or disabled, which it may set otherwise for itself, as a group's own dot does. Null leaves the icon as it is.
Etiketin önünde `icon`'un yerinde duran şey: stilin ikon boyutundan büyük olmadan, segmentin durumunun, seçili, seçili olmayan ya da devre dışı, etiket renginde; bir grubun kendi noktası gibi kendisi başka bir renk seçebilir. Null ikonu olduğu gibi bırakır.

> What follows the label at the icon's distance, as large as it is, in the label's colour and type: how many there are of what the segment shows, `214`. It takes its room before the label, which is cut where the segment is narrow. The segment is named by its label, and a screen reader hears the slot's words after it.
Etiketin ardından ikonun uzaklığında, kendi büyüklüğünde, etiketin renginde ve yazısında gelen şey: segmentin gösterdiği şeyin kaç tane olduğu, `214`. Yerini etiketten önce alır; segment dar kaldığında kesilen etikettir. Segment etiketiyle adlandırılır ve ekran okuyucu yuvanın sözcüklerini ondan sonra duyar.

> The segment's automation key, the same in every language: the segment is `Segment_<tagKey>`, or `Segment_<index>` without one, inside the tag of a control that has a key: `SegmentButton_sort.Segment_newest`.
Segmentin her dilde aynı olan otomasyon anahtarı: segment `Segment_<tagKey>`'dir, anahtar verilmezse `Segment_<index>`. Anahtarı olan bir kontrolün etiketinin içinde durur: `SegmentButton_sort.Segment_newest`.
