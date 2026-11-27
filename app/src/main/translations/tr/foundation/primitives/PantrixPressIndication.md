# foundation/primitives/PantrixPressIndication.kt

> The feedback that tells a person a control took their press, in place of a ripple: the control is covered in `pressColor` while it is pressed, and the cover fades away when it is let go.
Bir kontrolün basışı aldığını kişiye söyleyen geri bildirim, dalga efektinin yerine: kontrol basılı kaldıkça `pressColor` ile örtülür ve bırakılınca örtü kaybolur.

> A press shows at once. A release lets the press finish before the fade, so that even the quickest tap is seen; a cancelled press, a finger that slid off or a scroll that took the gesture over, fades at once.
Basış hemen görünür. Bırakış, örtü solmadan önce basışın bitmesini bekler; böylece en kısa dokunuş bile görülür. İptal edilen bir basış, yani kayıp giden bir parmak ya da hareketi bir kaydırmanın alması, hemen solar.

> The colour laid over the control while it is pressed: black unless given.
Kontrol basılıyken üstüne konan renk: verilmezse siyah.

> How strong that colour is at a full press, from 0 to 1: 0.1 unless given.
O rengin tam bir basıştaki gücü, 0 ile 1 arasında: verilmezse 0.1.

> The press indication of the current theme: it darkens a control on a light ground and lightens it on a dark one, so that a press is seen on either.
Geçerli temanın basış göstergesi: kontrolü açık bir zeminde koyulaştırır, koyu bir zeminde açar; böylece basış ikisinde de görülür.

> How strong the cover is at a full press, from 0 to 1: 0.1 unless given.
Örtünün tam bir basıştaki gücü, 0 ile 1 arasında: verilmezse 0.1.

> A press indication in a colour the caller chooses rather than the theme's. `pantrixPressIndication` follows the theme.
Temanın değil çağıranın seçtiği bir renkte basış göstergesi. `pantrixPressIndication` temayı izler.

> The colour laid over the control while it is pressed.
Kontrol basılıyken üstüne konan renk.
