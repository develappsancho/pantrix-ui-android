# foundation/a11y/TouchReach.kt

> Tells the diagnostics how large a control is pressed in where its press reaches past what it is laid out in: a control that keeps its drawn size in a dense row and takes the presses around it, as a status bar's button does above and under its bar, rather than reserving the room with `minTouchTarget`.
Basışı yerleştiği alanın dışına taşan bir denetimin ne kadarlık bir alanda basıldığını tanılamaya söyler: sık bir satırda çizdiği boyda kalıp çevresindeki basışları alan bir denetim, durum barının düğmesinin barın üstünde ve altında yaptığı gibi; yeri `minTouchTarget` ile ayırmak yerine.

> The control is taken to reach as far as it needs to be `min` each way, and no farther than `beyond` on either side of each way: a row's neighbours share the room between them. While the diagnostics where it stands are on and that reach is less than `min` either way for half a second, it is reported as `PantrixCheck.SmallTouchTarget`. It changes neither the layout nor what is pressed: the control's own press handles its reach.
Denetimin, her yönde `min` olacak kadar taştığı, her yönün iki yanında da `beyond`'dan öteye geçmediği sayılır: bir satırdaki komşular aralarındaki yeri paylaşır. Durduğu yerde tanılama açıkken bu alan yarım saniye boyunca bir yönde `min`'den küçük kalırsa `PantrixCheck.SmallTouchTarget` olarak bildirilir. Ne yerleşimi ne basılanı değiştirir: taşan basışı denetimin kendi basışı karşılar.

> the touch target: `PantrixTheme.platform.minTouchTarget`.
dokunma hedefi: `PantrixTheme.platform.minTouchTarget`.

> how far the press may reach past the control on either side: its width to the start and to the end, its height above and under it.
basışın denetimin iki yanında en çok ne kadar taşabileceği: genişliği başa ve sona doğru, yüksekliği üstüne ve altına doğru.
