# components/elements/iconbutton/IconButton.kt

> A button that is only an icon, in the button's variants and sizes; its content description names the action for a screen reader.
Yalnızca bir ikondan oluşan düğme, düğmenin türleri ve boyutlarıyla; içerik açıklaması, ekran okuyucuya eylemin adını söyler.

> icon action, toolbar button, close button, image button, glyph button
ikon düğmesi, simge düğmesi, kapat düğmesi, araç çubuğu düğmesi, ikonlu eylem

> A button that shows only an icon: square, as tall as a `size` button, round by default, with the theme's minimum touch target around it. `variant` picks its colours; `ButtonVariant.Text`, the default, has no container, disabled or not. `contentDescription` names the action for screen readers, "Close" rather than "X". A pointer over the button lays a light cover of its icon's colour on it, and a press a stronger one.
Yalnızca bir ikon gösteren düğme: karedir, `size` boyutundaki bir düğme kadar yüksektir, varsayılan olarak yuvarlaktır ve çevresinde temanın en küçük dokunma hedefi kadar yer ayrılır. Renklerini `variant` seçer. Varsayılan olan `ButtonVariant.Text`'in, devre dışı olsun olmasın, dolgusu yoktur. `contentDescription` ekran okuyucu için işi adlandırır: "X" değil, "Kapat". Düğmenin üstündeki imleç onun üstüne ikonunun renginden hafif bir örtü serer, basış daha güçlüsünü.

> Pass null only for a button that repeats what something a screen reader and the keyboard already reach does: an arrow at the end of a row that is pressed as a whole. Such a button is hidden from screen readers, and is no stop for the keyboard either, since focus would land on something that is never announced; a finger still presses it. A button that is the only way to its action always has a description.
Null yalnızca, ekran okuyucunun ve klavyenin zaten ulaştığı bir şeyin yaptığını yineleyen düğmeye verilir: tamamına basılan bir satırın sonundaki ok gibi. Böyle bir düğme ekran okuyucudan gizlenir ve klavye de üstünde durmaz, çünkü odak hiç duyurulmayan bir şeyin üstüne gelirdi; parmak ona yine basar. Bir işe giden tek yol olan düğmenin her zaman bir açıklaması olur.

> the icon the button shows.
düğmenin gösterdiği ikon.

> what a screen reader calls the action, or null for a button that repeats another's.
ekran okuyucunun işe verdiği ad, ya da bir başkasınınkini yineleyen bir düğme için null.

> what a press does.
bir basışın yaptığı.

> the button's modifier.
düğmenin modifier'ı.

> the button's colours: `ButtonVariant.Text`, with no container, unless told.
düğmenin renkleri: başka bir şey söylenmedikçe kabı olmayan `ButtonVariant.Text`.

> the button's size: as tall, and as wide, as a `size` button is tall.
düğmenin boyutu: `size` boyundaki bir düğme ne kadar uzunsa o kadar uzun ve o kadar geniş.

> whether the button can be pressed: one that cannot is drawn in the disabled colours and does nothing.
düğmeye basılıp basılamayacağı: basılamayan düğme devre dışı renklerle çizilir ve hiçbir şey yapmaz.

> the button's corners: fully round unless told.
düğmenin köşeleri: başka bir şey söylenmedikçe tam yuvarlak.

> this call's own colours, in place of `variant`'s.
bu çağrının kendi renkleri, `variant`'ınkilerin yerine.

> the button's interactions, hoisted: its focus, its hover and its presses. It keeps a source of its own when this is null.
düğmenin etkileşimleri, dışarı taşınmış: odağı, üstündeki işaretçi ve basışları. Bu null olduğunda kendi kaynağını tutar.

> this call's own `IconButtonStyle`, how large the button and its icon are at each size: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi `IconButtonStyle`'ı, düğmenin ve ikonunun her boyutta ne kadar büyük olduğu: kapsayan her stilin üstünde ve yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> the button's automation key: the button is `IconButton_<tagKey>`, and without one a key of where it is called. Visible text is never the key.
düğmenin otomasyon anahtarı: düğme `IconButton_<tagKey>`'dır, anahtar yoksa çağrıldığı yerden bir anahtar alır. Görünen metin hiçbir zaman anahtar olmaz.

> `PantrixIconButton` with any `content` in place of an `ImageVector`: an animated icon, or one with a badge.
Bir `ImageVector` yerine herhangi bir `content` alan `PantrixIconButton`: hareketli bir ikon ya da rozetli bir ikon.

> The content is a picture of what `contentDescription` says, and a screen reader hears the description alone: a badge's count belongs in it, "Inbox, 3 unread", and not in the badge.
İçerik, `contentDescription`'ın söylediği şeyin resmidir ve ekran okuyucu yalnızca açıklamayı duyar: bir rozetin sayısı rozete değil açıklamaya yazılır, "Gelen kutusu, 3 okunmamış".
