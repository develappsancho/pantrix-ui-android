# foundation/testing/AutomationBridge.kt

> Shows the test tags under this node to UI automation: a Maestro flow or UI Automator finds a component by its tag, `Button_save`, in every language.
Altındaki test etiketlerini UI otomasyonuna açar: bir Maestro akışı ya da UI Automator bir bileşeni her dilde etiketiyle, `Button_save` diye bulur.

> A tag becomes the node's resource id only under a node that says so, and each window has its own nodes: the outermost `PantrixTheme` says so for the app's window, and Pantrix's own dialogs, sheets, menus and popovers for theirs. A window of the app's own, a `Popup` or a `Dialog` it opens itself, is out of reach of both: what it shows puts this on its root, and its tags reach the automation as the app's do.
Bir etiket, ancak bunu söyleyen bir öğenin altında öğenin kaynak kimliği (resource id) olur ve her pencerenin kendi öğeleri vardır: uygulamanın penceresi için bunu en dıştaki `PantrixTheme` söyler, Pantrix'in kendi dialog'ları, sheet'leri, menüleri ve popover'ları da kendi pencereleri için. Uygulamanın kendi açtığı bir pencere, bir `Popup` ya da bir `Dialog`, ikisinin de erişiminin dışındadır: gösterdiği şey bunu kendi köküne koyar ve etiketleri otomasyona uygulamanınkiler gibi ulaşır.

> It shows every test tag under it, a `Modifier.testTag` of the app's own too. Where the theme keeps Pantrix's tags out of the semantics tree (`TestTagPolicy.Off`) there are none of those to show.
Altındaki her test etiketini açar, uygulamanın kendi `Modifier.testTag`'ini de. Temanın Pantrix'in etiketlerini anlam ağacının dışında tuttuğu yerde (`TestTagPolicy.Off`) açılacak öyle bir etiket yoktur.
