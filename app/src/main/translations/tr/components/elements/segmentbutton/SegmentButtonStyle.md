# components/elements/segmentbutton/SegmentButtonStyle.kt

> `PantrixSegmentButton`'s geometry: the track, the pill that slides inside it, and the room each segment gives its label.
`PantrixSegmentButton`'ın geometrisi: iz, içinde kayan hap ve her segmentin etiketine ayırdığı yer.

> The pill has no shape of its own: it is the track's shape with each corner smaller by `trackPadding`, so the two curve around the same centres on every brand's shape scale. A pill as round as the track would look rounder than the room it is in.
Hapın kendi şekli yoktur: izin şeklidir, her köşesi `trackPadding` kadar küçültülmüş. Böylece ikisinin köşeleri, her markanın şekil ölçeğinde aynı merkezlerin çevresinde döner. İz kadar yuvarlak bir hap, içinde durduğu yerden daha yuvarlak görünürdü.

> The control is Android's segmented button: 40dp tall, a pill throughout, its icon the icon size scale's `lg`, as the pill is as tall as a small button.
Kontrol Android'in segmented button'ıdır: 40dp yüksekliğinde, bütünüyle bir hap; ikonu ikon boyutu ölçeğinin `lg`'si, çünkü hap küçük bir düğme kadar yüksektir.

> The height, the two paddings and the gap follow the density, since they are the room around the labels. The icon's size and the shape do not.
Yükseklik, iki iç boşluk ve aralık yoğunlukla ölçeklenir, çünkü bunlar etiketlerin çevresindeki yerdir. İkonun boyutu ve şekil ölçeklenmez.

> The track's shape: a step of the brand's shape scale, or a fixed shape.
İzin şekli: markanın şekil ölçeğinin bir adımı ya da sabit bir şekil.

> The track's height. A label set larger than it has room for, at a large font scale, makes the track taller.
İzin yüksekliği. Büyük bir yazı ölçeğinde bu yüksekliğe sığmayan etiket izi yükseltir.

> The room between the track's edge and the pill.
İzin kenarıyla hap arasındaki boşluk.

> The room on each side of a segment's label.
Bir segmentin etiketinin iki yanındaki boşluk.

> Between a segment's icon and its label.
Bir segmentin ikonuyla etiketi arasındaki aralık.

> The width and height of a segment's icon.
Bir segmentin ikonunun genişliği ve yüksekliği.

> The width of the edge drawn inside the track, in `SegmentButtonColors.border`: none unless given. `trackPadding` is measured from the track's outer edge, the edge's width in it.
İzin içine `SegmentButtonColors.border` renginde çizilen kenarın genişliği: verilmedikçe yok. `trackPadding` izin dış kenarından ölçülür, kenarın genişliği de onun içindedir.

> The room between two segments: none unless given.
İki parça arasındaki boşluk: verilmedikçe yok.

> The shadow under the pill, drawn as a page draws one: none unless given.
Hapın altındaki, bir sayfanın çizdiği gibi çizilen gölge: verilmedikçe yok.

> The role of the type scale the labels are set in: the label's role unless given. A call's own `labelStyle` goes over it.
Etiketlerin dizildiği yazı ölçeğinin rolü: verilmedikçe label rolü. Bir çağrının kendi `labelStyle`'ı onun üstüne geçer.

> The labels' weight: their role's own unless given, as a design whose controls are bold gives it.
Etiketlerin kalınlığı: verilmedikçe rollerinin kendisi; kontrolleri kalın olan bir tasarımın verdiği gibi.

> What `PantrixSegmentButton` is painted with, for a control that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role.
Temanın renklerini almayan bir kontrol için `PantrixSegmentButton`'ın boyandığı renkler: verilen renk kullanılır, verilmeyen temanın rolünde kalır.

> They are the colours of segments that can be chosen. A disabled control's track and a segment that cannot be chosen are drawn in the theme's disabled roles whatever is given here; the pill keeps its colour, so that the choice can still be read.
Bunlar seçilebilen segmentlerin renkleridir. Devre dışı bir kontrolün izi ve seçilemeyen bir segment, burada ne verilirse verilsin, temanın devre dışı rolleriyle çizilir. Hap rengini korur ki seçim yine okunsun.

> A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
Burada verilen dolgu temanın kendi renklerinden biriyse, üstüne çizilenlerin rengi de ayrıca verilmediği sürece, temanın o dolguyla eşleştirdiği rengi getirir. Hiçbir rolde olmayan bir dolgu getirmez: üstünde okunan rengi çağıran verir.

> The track the segments stand on. The neutral role's `container`.
Segmentlerin üstünde durduğu iz. Neutral rolünün `container`'ı.

> The pill under the chosen segment. The theme's `surface`.
Seçili segmentin altındaki hap. Temanın `surface` rengi.

> The label and the icon of the chosen segment: the colour that reads on `pill`. The theme's `primary`.
Seçili segmentin etiketi ve ikonu: `pill`'in üstünde okunan renk. Temanın `primary` rengi.

> The label and the icon of the other segments: the colour that reads on `track`. The theme's `textSecondary`.
Öteki segmentlerin etiketi ve ikonu: `track`'in üstünde okunan renk. Temanın `textSecondary` rengi.

> The edge inside the track, where its style gives the edge a width. The theme's `border`.
Stilinin kenara bir genişlik verdiği yerde izin içindeki kenar. Temanın `border`'ı.
