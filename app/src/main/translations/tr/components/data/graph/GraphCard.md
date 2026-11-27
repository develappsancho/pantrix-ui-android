# components/data/graph/GraphCard.kt

> What a card of a `PantrixGraph` knows of itself while its content is drawn: whether it is the chosen one, whether the keys are on it, and whether what its links lead to is shown, with the way to show it or hide it.
Bir `PantrixGraph` kartının, içeriği çizilirken kendisi hakkında bildikleri: seçili olup olmadığı, tuşların üstünde olup olmadığı ve bağlarının götürdüğünün gösterilip gösterilmediği; onu göstermenin ya da gizlemenin yoluyla.

> Whether the card is the graph's chosen one, which its edge marks: a card may mark its head as well.
Kartın, kenarının işaretlediği, grafiğin seçili kartı olup olmadığı: bir kart başını da işaretleyebilir.

> Whether the keys are on the card: the graph has the focus, and the arrows go on from this card.
Tuşların kartta olup olmadığı: odak grafikte, oklar da bu karttan devam eder.

> Whether what the card's links lead to is shown. A card the graph does not let close is always open.
Kartın bağlarının götürdüğünün gösterilip gösterilmediği. Grafiğin kapanmasına izin vermediği bir kart hep açıktır.

> Whether the card has links that lay nodes out after it, which closing it hides.
Kartın, kendisinden sonra düğüm yerleştiren bağları olup olmadığı; kartı kapatmak onları gizler.

> Closes the card where it is open, and opens it where it is closed: tells the graph's `onExpandedChange` the keys that are to be open. Nothing happens on a card without children, or in a graph that does not fold.
Açıksa kartı kapatır, kapalıysa açar: grafiğin `onExpandedChange`'ine açık olacak anahtarları söyler. Çocuğu olmayan bir kartta ya da kapanmayan bir grafikte bir şey olmaz.

> The button that closes a card of a `PantrixGraph` and opens it again, for the card's head: a chevron that points on along the way the graph goes while the card is closed, and turns to point down, at what it shows, while it is open. A card without children, or in a graph that does not fold, has none.
Bir `PantrixGraph` kartını kapatan ve yeniden açan düğme, kartın başı için: kart kapalıyken grafiğin yönünde ileriyi, açıkken dönüp aşağıyı, gösterdiğini gösteren bir ok. Çocuğu olmayan ya da kapanmayan bir grafikteki bir kartın düğmesi olmaz.

> A press on it opens or closes the card without choosing it. It is drawn for a finger and a pointer: the keys and a screen reader open and close the card itself, which is offered that, so the button is not a stop of Tab, is not read and has no tag of its own. What it does is reported as the graph's `expand` or `collapse`.
Ona basmak kartı seçmeden açar ya da kapatır. Parmak ve işaretçi için çizilir: tuşlar ve ekran okuyucu kartın kendisini açar ve kapatır, ona bu sunulur; bu yüzden düğme bir Tab durağı değildir, okunmaz ve kendi etiketi yoktur. Yaptığı, grafiğin `expand`'i ya da `collapse`'ı olarak bildirilir.

> the button's modifier: where it stands in the card's head.
düğmenin modifier'ı: kartın başında nerede durduğu.
