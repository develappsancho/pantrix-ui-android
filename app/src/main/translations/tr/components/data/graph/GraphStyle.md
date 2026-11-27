# components/data/graph/GraphStyle.kt

> `PantrixGraph`'s geometry: its cards' frames, the room between its layers and its cards, its links and its ground.
`PantrixGraph`'ın geometrisi: kartlarının çerçeveleri, katmanları ve kartları arasındaki boşluk, bağları ve zemini.

> A card's shape: `ShapeRole.Medium`.
Bir kartın biçimi: `ShapeRole.Medium`.

> How high a card stands off the ground, by its shadow: 1dp.
Bir kartın gölgesiyle zeminden ne kadar yüksekte durduğu: 1dp.

> How wide the edge around a card is.
Bir kartın çevresindeki kenarın ne kadar kalın olduğu.

> How wide the edge around the chosen card is, in the colour that marks it.
Seçili kartın çevresindeki, onu işaretleyen renkteki kenarın ne kadar kalın olduğu.

> The room between two layers, along the way the graph goes, which the links cross and their labels are written in.
İki katman arasındaki, grafiğin yönündeki boşluk; bağlar onu geçer, etiketleri ona yazılır.

> The room between two cards of one layer, and between two subtrees.
Bir katmanın iki kartı arasındaki ve iki alt ağaç arasındaki boşluk.

> The room around the cards, between them and the ground's edge, when the graph is fitted to its view or scrolled to an end.
Grafik görünümüne sığdırıldığında ya da bir ucuna kaydırıldığında kartların çevresindeki, onlarla zeminin kenarı arasındaki boşluk.

> How wide a link is drawn.
Bir bağın ne kadar kalın çizildiği.

> How a link is drawn: `GraphLinkShape.Curve`.
Bir bağın nasıl çizildiği: `GraphLinkShape.Curve`.

> How long the head at the end of a link is, which points at the node it goes to: none, as a tree's links need none. A graph whose links go both ways between two layers shows which way with one.
Bir bağın ucundaki, gittiği düğümü gösteren okun ne kadar uzun olduğu: hiç, bir ağacın bağlarının buna ihtiyacı olmadığı için. Bağları iki katman arasında iki yöne de giden bir grafik yönü bir okla gösterir.

> How far apart the dots of `GraphGround.Dots` stand, at the graph's own size: they grow and shrink with it, and are drawn twice as far apart where they would stand closer than half of it.
`GraphGround.Dots`'un noktalarının, grafiğin kendi boyutunda, ne kadar aralıklı durduğu: grafikle birlikte büyür ve küçülürler; bunun yarısından yakın duracakları yerde iki kat aralıklı çizilirler.

> How wide a dot of the ground is.
Zeminin bir noktasının ne kadar geniş olduğu.

> How far the graph's own zoom buttons stand from the corner of its view.
Grafiğin kendi yakınlaştırma düğmelerinin görünümünün köşesinden ne kadar uzakta durduğu.

> The type a link's label is written in: `TypeRole.Caption`.
Bir bağın etiketinin yazıldığı yazı: `TypeRole.Caption`.
