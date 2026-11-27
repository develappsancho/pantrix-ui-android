# components/data/graph/GraphNode.kt

> A card of a `PantrixGraph`: what the graph lays out, links and lets the reader choose. What the card shows is the graph's `node` content, drawn for this node inside the frame the graph gives it.
Bir `PantrixGraph` kartı: grafiğin yerleştirdiği, bağladığı ve okuyucunun seçmesine izin verdiği. Kartın gösterdiği, grafiğin `node` içeriğidir; bu düğüm için, grafiğin verdiği çerçevenin içinde çizilir.

> What the node is told by: its links, the chosen key and the open ones name it. No two nodes of a graph have one key.
Düğümün neyle tanındığı: bağları, seçili anahtar ve açık olanlar onu bununla anar. Bir grafiğin iki düğümünün anahtarı aynı olmaz.

> What a screen reader says for the card, and what its findings and its events name. What the card draws is for the eye: a screen reader hears the card as one thing, so the label says what matters in it.
Ekran okuyucunun kart için söylediği; bulgularının ve olaylarının da andığı. Kartın çizdiği göz içindir: ekran okuyucu kartı tek bir şey olarak duyar, bu yüzden etiket kartta önemli olanı söyler.

> How large the card is. Given, the graph lays the card out without composing it, and composes it only while it is in view, which a graph of thousands of cards needs. `DpSize.Unspecified`, the default, has the graph measure the card's content as large as it asks to be, and again where it grows or shrinks: such a card is composed while it is shown, in view or not, which suits a graph of tens of cards and not of thousands.
Kartın ne kadar büyük olduğu. Verilirse grafik kartı kompoze etmeden yerleştirir ve yalnızca görünürken kompoze eder; binlerce kartlık bir grafik bunu ister. Varsayılan `DpSize.Unspecified`, grafiğe kartın içeriğini istediği kadar büyük, büyüdüğünde ya da küçüldüğünde yeniden ölçtürür: böyle bir kart, görünürde olsun olmasın gösterildiği sürece kompoze edilir; bu onlarca kartlık bir grafiğe uyar, binlercesine değil.

> The card's own automation key, where its `key` is not one a test should name: the card is `Graph_<tagKey>.Node_<tagKey of the node>`.
Kartın kendi otomasyon anahtarı, `key`'i bir testin anması gereken bir anahtar değilse: kart `Graph_<tagKey>.Node_<düğümün tagKey'i>` olur.

> A link of a `PantrixGraph`, from one node to another: what lays the nodes out, the one it comes `from` before the one it goes `to`, and what is drawn between them.
Bir `PantrixGraph` bağı, bir düğümden ötekine: düğümleri yerleştiren, geldiği `from`'u gittiği `to`'dan önce koyan ve aralarına çizilen.

> A link that closes a circle, back to a node the graph has already laid out before `from`, is drawn backwards and lays nothing out.
Bir döngüyü kapatan bağ, grafiğin `from`'dan önce yerleştirdiği bir düğüme geri giden, geriye çizilir ve hiçbir şeyi yerleştirmez.

> The key of the node the link comes from: the parent, in a tree.
Bağın geldiği düğümün anahtarı: bir ağaçta ebeveyn.

> The key of the node the link goes to: the child, in a tree.
Bağın gittiği düğümün anahtarı: bir ağaçta çocuk.

> What is written beside `to`'s card, over the link: a key, an index, the name of a relation. Null for none.
`to`'nun kartının yanına, bağın üstüne yazılan: bir anahtar, bir sıra, bir ilişkinin adı. Hiçbiri için null.

> Which way a `PantrixGraph` goes from a node to the nodes it links to.
Bir `PantrixGraph`'ın bir düğümden bağlandığı düğümlere hangi yöne gittiği.

> From the side lines start at to the side they end at: a node's children stand after it, left to right in a language written so, right to left in Arabic. For a wide view, a tablet's or an unfolded phone's.
Satırların başladığı yandan bittiği yana: bir düğümün çocukları ondan sonra durur; öyle yazılan bir dilde soldan sağa, Arapçada sağdan sola. Geniş bir görünüm için, bir tabletinki ya da açılmış bir katlanır telefonunki.

> From the top down: a node's children stand under it. For a narrow view, a phone's.
Yukarıdan aşağı: bir düğümün çocukları onun altında durur. Dar bir görünüm için, bir telefonunki.

> What a `PantrixGraph`'s ground shows behind its cards.
Bir `PantrixGraph`'ın zemininin kartlarının arkasında ne gösterdiği.

> A grid of fine dots in the theme's divider colour, which moves and grows with the cards. The default.
Temanın bölücü renginde, kartlarla birlikte kayan ve büyüyen ince noktalardan bir ızgara. Varsayılan.

> The ground's colour alone.
Yalnızca zeminin rengi.

> How a `PantrixGraph` draws a link between two cards.
Bir `PantrixGraph`'ın iki kart arasındaki bağı nasıl çizdiği.

> A soft curve that leaves one card and comes to the other along the way the graph goes.
Bir karttan çıkıp ötekine grafiğin yönünde gelen yumuşak bir eğri.

> Straight lines at right angles, their corners rounded: an organisation chart's.
Dik açılı, köşeleri yuvarlatılmış düz çizgiler: bir organizasyon şemasınınki gibi.

> A straight line from one card to the other.
Bir karttan ötekine düz bir çizgi.
