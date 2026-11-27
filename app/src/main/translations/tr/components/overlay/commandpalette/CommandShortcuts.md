# components/overlay/commandpalette/CommandShortcuts.kt

> Runs each command of `commands` that has a shortcut by that shortcut, by `onRun`, while the focus is on this node or inside it: the one list of commands is what the palette shows and what the keyboard runs.
`commands`'ın kısayolu olan her komutunu, odak bu düğümdeyken ya da içindeyken, o kısayolla `onRun` aracılığıyla çalıştırır: paletin gösterdiği ile klavyenin çalıştırdığı aynı komut listesidir.

> A command that is not `enabled` lets its keys through. Of two commands with one shortcut, the first one runs. Put it on a window's root with `shortcutRoot`, which holds the focus while nothing else does, so that the shortcuts are heard then too:
`enabled` olmayan bir komut tuşlarını geçirir. Aynı kısayolu olan iki komuttan ilki çalışır. Bunu bir pencerenin köküne `shortcutRoot` ile birlikte koy; o, başka hiçbir şey odakta değilken odağı tutar, öyle ki kısayollar o zaman da duyulur:

> While a palette or another modal of Pantrix's is open, the keys are its own, and these shortcuts are not heard.
Bir palet ya da Pantrix'in başka bir modal'ı açıkken tuşlar onundur ve bu kısayollar duyulmaz.

> the commands, as the palette is given them.
komutlar, palete verildikleri gibi.

> called with the command whose shortcut was pressed.
kısayolu basılan komutla çağrılır.
