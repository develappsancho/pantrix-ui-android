# foundation/overlay/Transient.kt

> Says that something has come up by itself over the window, as a tooltip does: a thing no one opened, which takes no focus, and which has to go as lightly as it came. While it is `shown`:
Bir şeyin pencerenin üstünde kendiliğinden çıktığını söyler, bir tooltip gibi: kimsenin açmadığı, odak almayan ve geldiği kadar hafifçe gitmesi gereken bir şey. `shown` iken:

> **Escape puts it away**, wherever in the window the focus is. The key was pressed for it and goes no further: to no control, and to no host that would hear it as back. What a pointer or the focus brought up is dismissed without moving either (WCAG 1.4.13).
**Escape onu kaldırır**, odak pencerenin neresinde olursa olsun. Tuş onun için basılmıştır ve öteye gitmez: ne bir kontrole ne onu geri diye duyacak bir sahibe. Bir işaretçinin ya da odağın çıkardığı şey ikisini de oynatmadan kapanır (WCAG 1.4.13).

> **The next one puts it away.** One such thing is shown in a window at a time: a second one, brought up by the keyboard's focus while a pointer rests somewhere else, takes the place of the first.
**Sonraki onu kaldırır.** Bir pencerede bir anda böyle bir şey gösterilir: işaretçi başka bir yerde dururken klavyenin odağının çıkardığı ikincisi birincinin yerini alır.

> Either way `onDismiss` is called, and the caller stops showing it.
İki durumda da `onDismiss` çağrılır ve çağıran onu göstermeyi bırakır.

> Escape is heard at a root of the window's content: the outermost `PantrixTheme`'s, and in an overlay that is a window of its own, the node that carries `pantrixTransientsRoot`. A key reaches a root from wherever the focus is under it, and while nothing under it has the focus the root hears the keys nothing in its window took.
Escape pencerenin içeriğinin bir kökünde duyulur: en dıştaki `PantrixTheme`'inkinde, ve kendi başına bir pencere olan bir katmanda `pantrixTransientsRoot` taşıyan öğede. Bir tuş, odak kökün altında neredeyse oradan köke ulaşır; kökün altında hiçbir şey odakta değilken kök, penceresinde hiçbir şeyin almadığı tuşları duyar.

> whether it is up.
çıkıp çıkmadığı.

> called for Escape, and when another transient comes up in the window.
Escape için, ve pencerede kendiliğinden çıkan başka bir şey belirince çağrılır.

> Makes this node a root at which Escape is heard for the window's transients: pressed anywhere under it, the key puts away what `PantrixTransient` says is shown, before any control under this node hears it, and goes no further. With nothing shown the key is not this node's, and goes on as if this were not here.
Bu öğeyi pencerenin kendiliğinden çıkanları için Escape'in duyulduğu bir kök yapar: altında herhangi bir yerde basılan tuş, bu öğenin altındaki herhangi bir kontrol duymadan `PantrixTransient`'in gösterildiğini söylediğini kaldırır ve öteye gitmez. Gösterilen bir şey yokken tuş bu öğenin değildir ve bu yokmuş gibi yoluna devam eder.

> The outermost `PantrixTheme` is such a root for the app's own content. An overlay that takes the keyboard for itself, a dialog or a popover, is a window of its own: it puts this on the node that holds what it shows, and a key pressed in it reaches nothing of the app under it. An overlay of the app's own puts `com.pantrixui.android.foundation.testing.pantrixAutomationRoot` on that node too: the theme's mark does not reach its window, and its test tags reach UI automation through that one.
En dıştaki `PantrixTheme` uygulamanın kendi içeriği için böyle bir köktür. Klavyeyi kendisine alan bir katman, bir dialog ya da bir popover, kendi başına bir penceredir: bunu gösterdiğini tutan öğeye koyar ve içinde basılan bir tuş altındaki uygulamanın hiçbir şeyine ulaşmaz. Uygulamanın kendi katmanı o öğeye `com.pantrixui.android.foundation.testing.pantrixAutomationRoot`'u da koyar: temanın işareti onun penceresine ulaşmaz, test etiketleri UI otomasyonuna bu işaretle ulaşır.

> A key reaches a control that has the focus, and what stands around it. Under a root where no control has it, as in a dialog that a touch opened, the root listens for the keys that nothing in its window took. A dialog's window asks its listeners before it takes Escape for itself: what is up goes, and the dialog stays. A popover's window, where back closes it, takes Escape before anything it shows is asked: it closes at once, and what was up in it goes with it.
Bir tuş odaktaki kontrole ve çevresindekilere ulaşır. Hiçbir kontrolün odakta olmadığı bir kökün altında, bir dokunuşun açtığı bir dialog'da olduğu gibi, kök penceresinde hiçbir şeyin almadığı tuşları dinler. Bir dialog'un penceresi Escape'i kendisine almadan önce dinleyicilerine sorar: çıkan gider, dialog kalır. Geri hareketinin kapattığı bir popover'ın penceresi Escape'i, gösterdiği hiçbir şeye sorulmadan önce alır: hemen kapanır ve içinde çıkan da onunla gider.

> A root is also where the overlays opened from under it hear where the user was: the last press under it, and the control under it that has the focus, where a key was pressed after that press. A dialog on a foldable opens in the half of the fold it was opened from (`OverlayWindow.openedFrom`). The root looks at each press and each key before what is under it does, and takes neither.
Kök aynı zamanda altından açılan katmanların kullanıcının nerede olduğunu duyduğu yerdir: altındaki son basış, ve o basıştan sonra bir tuşa basıldıysa altında odağı tutan denetim. Katlanabilir bir cihazda bir dialog kat yerinin açıldığı yarısında açılır (`OverlayWindow.openedFrom`). Kök her basışa ve her tuşa altındakilerden önce bakar, hiçbirini almaz.
