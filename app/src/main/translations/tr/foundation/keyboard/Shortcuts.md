# foundation/keyboard/Shortcuts.kt

> Runs `onTrigger` when `shortcut` is pressed while the focus is on this node or inside it, before the control that has the focus is given the key: a field that has the focus does not type the letter of a shortcut it ran.
Odak bu düğümdeyken ya da içindeyken `shortcut` basılınca `onTrigger`'ı çalıştırır; odaktaki kontrole tuş verilmeden önce: odaktaki bir alan, çalıştırdığı kısayolun harfini yazmaz.

> A key is given only to the control that has the focus and to the nodes around it. For a shortcut of the whole window, put this on the window's root with `shortcutRoot`, which holds the focus while nothing else does: without it a shortcut is not heard until something has been focused.
Bir tuş yalnızca odaktaki kontrole ve çevresindeki düğümlere verilir. Bütün pencerenin bir kısayolu için bunu pencerenin köküne, `shortcutRoot` ile birlikte koy; o, başka hiçbir şey odakta değilken odağı tutar: o olmadan bir kısayol, bir şey odaklanana dek duyulmaz.

> Of two shortcuts one key presses, the outer one runs. The key going up after a shortcut ran is kept from the focused control too, so that a button pressed by Enter does not take it for a press of its own. While the theme's diagnostics are on, a shortcut that a node around this one hears as well is reported as `PantrixCheck.ShadowedShortcut`: it never runs here.
Bir tuşun bastığı iki kısayoldan dıştaki çalışır. Bir kısayol çalıştıktan sonra tuşun kalkışı da odaktaki kontrolden saklanır; öyle ki Enter ile basılan bir düğme onu kendi basışı sanmaz. Temanın tanılaması açıkken, bunun çevresindeki bir düğümün de duyduğu bir kısayol `PantrixCheck.ShadowedShortcut` olarak bildirilir: burada hiç çalışmaz.

> A shortcut that is a character, `PantrixShortcut('?')`, is heard last and not first: the control that has the focus is given the key before it, so that a field types the character and the shortcut runs where nothing types. Of two that one character presses, the inner one runs.
Bir karakter olan kısayol, `PantrixShortcut('?')`, önce değil en son duyulur: tuş ondan önce odaktaki denetime verilir, böylece bir alan karakteri yazar ve kısayol kimsenin yazmadığı yerde çalışır. Bir karakterin bastığı iki kısayoldan içteki çalışır.

> the key and the modifiers that run it.
onu çalıştıran tuş ve değiştiriciler.

> whether it runs: one that is not lets its key through.
çalışıp çalışmadığı: çalışmayan, tuşunu geçirir.

> what it runs.
çalıştırdığı.

> Makes this node hold the focus while nothing inside it does, so that the shortcuts on it and around it are given the keys pressed then.
İçinde hiçbir şey odakta değilken bu düğümün odağı tutmasını sağlar; böylece üstündeki ve çevresindeki kısayollara o sırada basılan tuşlar verilir.

> A key is given to the control that has the focus and to the nodes around that control. While nothing has the focus, at first, before anything has been focused, and after the focus has been cleared, it is given to none of them, and a shortcut on a window's root is not heard. This node takes the focus at those times, and gives it to whatever asks for it. It draws nothing, says nothing to a screen reader and is no stop for Tab: Tab from it goes into what it holds.
Bir tuş, odaktaki kontrole ve o kontrolün çevresindeki düğümlere verilir. Hiçbir şey odakta değilken, başta, henüz hiçbir şey odaklanmadan ve odak kaldırıldıktan sonra, hiçbirine verilmez ve bir pencerenin kökündeki kısayol duyulmaz. Bu düğüm o zamanlarda odağı alır ve onu isteyen neyse ona bırakır. Hiçbir şey çizmez, ekran okuyucuya bir şey söylemez ve Tab için bir durak değildir: ondan Tab, tuttuklarının içine gider.

> Put it once on a window's root, with the window's shortcuts (`onShortcut`). A modal of Pantrix's is a window of its own over this one, and the focus under it stays where it was while it is open. Where two roots stand side by side in one window, as two screens do for a moment while one gives way to the other, the one that has the focus keeps it.
Bunu bir pencerenin köküne, pencerenin kısayollarıyla (`onShortcut`) birlikte bir kez koy. Pantrix'in bir modal'ı bunun üstünde kendi penceresidir; açıkken altındaki odak olduğu yerde kalır. Bir pencerede iki kök yan yana durduğunda, biri ötekine yerini bırakırken iki ekranın bir an durduğu gibi, odağı tutan onu bırakmaz.
