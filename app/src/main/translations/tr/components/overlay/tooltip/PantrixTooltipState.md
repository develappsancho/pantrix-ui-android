# components/overlay/tooltip/PantrixTooltipState.kt

> Remembers a `PantrixTooltipState`. Give it to `PantrixTooltip` to show and hide that tooltip from the screen around it.
Bir `PantrixTooltipState` hatırlar. O tooltip'i çevresindeki ekrandan gösterip gizlemek için `PantrixTooltip`'e verilir.

> whether the tooltip is up the first time it is composed.
Tooltip'in ilk kurulduğunda açık olup olmadığı.

> Whether a `PantrixTooltip` is up, and the handle that brings it up and puts it away.
Bir `PantrixTooltip`'in açık olup olmadığı ve onu çıkarıp kaldırmanın yolu.

> A tooltip brings itself up when a pointer rests on what it names, when that takes the keyboard's focus and when a press is held on it, and it goes as the pointer or the focus leaves, on a press and on Escape. Every one of those throws this one switch, so `visible` is the whole truth about the tooltip.
Tooltip kendiliğinden çıkar: işaretçi, tooltip'in adını gösterdiği şeyin üzerinde durunca, o şey klavye odağını alınca ve üzerinde basılı tutulunca. İşaretçi ya da odak ayrılınca, bir basışta ve Escape'te gider. Bunların her biri bu tek anahtarı çevirir, bu yüzden `visible` tooltip'in açık olup olmadığını her zaman doğru söyler.

> A screen that shows one of its own accord, a hint on the first run or a name beside a control it has just changed, holds the state itself and calls `show` and `dismiss`:
Bir tooltip'i, ilk açılışta bir ipucunu ya da az önce değiştirdiği bir kontrolün yanında adını, kendi kararıyla gösteren ekran durumu kendisi tutar ve `show` ile `dismiss`'i çağırır:

> Hold it with `rememberPantrixTooltipState`.
`rememberPantrixTooltipState` ile tutulur.

> Whether the tooltip is up. A tooltip that is turned off, or whose control is under a dialog or another modal layer, is put away, and this is false then.
Tooltip'in açık olup olmadığı. Devre dışı bırakılan ya da kontrolü bir dialog'un veya başka bir modal katmanın altında kalan tooltip kaldırılır; o zaman bu false olur.

> Brings the tooltip up. Showing one that is up changes nothing.
Tooltip'i çıkarır. Açık olanı göstermek hiçbir şeyi değiştirmez.

> Puts the tooltip away. Dismissing one that is away changes nothing.
Tooltip'i kaldırır. Kalkmış olanı kaldırmak hiçbir şeyi değiştirmez.

> Puts the tooltip away where it is up, and brings it up where it is not.
Tooltip açıksa onu kaldırır, değilse çıkarır.
