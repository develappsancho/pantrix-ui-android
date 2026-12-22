# components/container/tab/TabsStyle.kt

> How `PantrixTabs` marks the selected tab.
`PantrixTabs`'in seçili sekmeyi nasıl işaretlediği.

> A line along the selected tab's bottom edge, over the hairline under the row. The default.
Seçili sekmenin alt kenarı boyunca bir çizgi: satırın altındaki ince çizginin üstüne çizilir. Varsayılandır.

> The same line along the tab's top edge, for a row that sits below what it switches.
Aynı çizgi, sekmenin üst kenarı boyunca: değiştirdiği içeriğin altında duran bir satır için.

> A pill in the primary role's container behind the selected tab, inset by the style's `indicatorPadding`. A row of pills draws no hairline: it is a control of its own, not a heading over the content.
Seçili sekmenin arkasında, `primary` rolünün soluk dolgusunda bir hap. Kenarlardan stilin `indicatorPadding`'i kadar içeride durur. Hap satırı ince çizgi çizmez: içeriğin üstünde bir başlık değil, kendi başına bir kontroldür.

> No indicator: the selected tab is marked by its colour alone.
İşaret çizilmez: seçili sekmeyi yalnızca rengi işaretler.

> How wide a `TabIndicator.Underline` or a `TabIndicator.Top` line is.
Bir `TabIndicator.Underline` ya da `TabIndicator.Top` çizgisinin genişliği.

> As wide as the tab, its padding with it. The default.
Sekme kadar geniş, iç boşluğuyla birlikte. Varsayılandır.

> As wide as what the tab holds, its icon, label and badge, without the padding around them.
Sekmenin tuttuğu kadar geniş: ikonu, etiketi ve rozeti, çevrelerindeki boşluk olmadan.

> `PantrixTabs`' geometry, and how it marks the selected tab.
`PantrixTabs`'in geometrisi ve seçili sekmeyi nasıl işaretlediği.

> Fixed tabs share the row's width. Scrollable tabs are as wide as their labels, at least `minTabWidth`, with `edgePadding` before the first and after the last. The air follows the density: `height`, `horizontalPadding`, `edgePadding`, `iconGap` and `indicatorPadding`. The indicator's thickness, the icon's size and the least a tab is wide do not. The tabs' colours are not part of the style: they come from the theme, and from `TabsColors` where a row has its own.
Sabit sekmeler satırın genişliğini paylaşır. Kayan sekmeler etiketleri kadar, en az da `minTabWidth` kadar geniştir. İlkinden önce ve sonuncudan sonra `edgePadding` kadar boşluk kalır. Hava yoğunlukla ölçeklenir: `height`, `horizontalPadding`, `edgePadding`, `iconGap` ve `indicatorPadding`. İşaretin kalınlığı, ikonun boyutu ve bir sekmenin en az genişliği ölçeklenmez. Sekmelerin renkleri stilin parçası değildir: temadan gelir, satırın kendi renkleri varsa `TabsColors`'tan.

> The preset follows Material 3's primary tabs, with the icon before the label.
Hazır ayar Material 3'ün birincil sekmelerini izler, ikon etiketin önünde.

> The least a tab is tall: 48dp. A tab is never shorter than Android's touch target, whatever this says.
Bir sekmenin en az yüksekliği: 48dp. Burada ne verilirse verilsin sekme hiçbir zaman Android'in dokunma hedefinden alçak olmaz.

> Inside a tab, before its icon or label and after its label.
Sekmenin içinde, ikonundan ya da etiketinden önceki ve etiketinden sonraki boşluk.

> How thick a `TabIndicator.Underline` or a `TabIndicator.Top` line is.
Bir `TabIndicator.Underline` ya da `TabIndicator.Top` çizgisinin kalınlığı.

> The least a scrollable tab is wide.
Kayan bir sekmenin en az genişliği.

> Before the first scrollable tab and after the last.
Kayan sekmelerin ilkinden önceki ve sonuncusundan sonraki boşluk.

> The size of a tab's icon.
Bir sekmenin ikonunun boyutu.

> Between a tab's icon and its label, and between its label and its badge.
Bir sekmenin ikonu ile etiketi ve etiketi ile rozeti arasındaki aralık.

> What marks the selected tab.
Seçili sekmeyi neyin işaretlediği.

> Between a `TabIndicator.Pill` and the edges of the tab it marks.
Bir `TabIndicator.Pill` ile işaretlediği sekmenin kenarları arasındaki boşluk.

> How thick the hairline under the row is: 1dp, and nought for none, as for tabs that stand in a bar whose own edge is under them.
Satırın altındaki ince çizginin kalınlığı: 1dp; hiç çizgi olmasın diye sıfır, kendi kenarı altlarında duran bir bar'daki sekmeler için.

> How wide a line under or over the selected tab is: the tab's width unless given, or what the tab holds alone, as a design whose tabs stand apart underlines the chosen label.
Seçili sekmenin altındaki ya da üstündeki çizginin genişliği: verilmezse sekmenin genişliği, ya da yalnızca sekmenin tuttuğu; sekmeleri ayrı duran bir tasarımın seçili etiketin altını çizmesi gibi.

> The role of the type scale a tab's label is set in: the theme's `label` unless given.
Bir sekmenin etiketinin yazıldığı yazı ölçeğinin rolü: verilmezse temanın `label`'ı.

> The weight of a label of a tab that is not selected: its role's own unless given.
Seçili olmayan bir sekmenin etiketinin kalınlığı: verilmezse rolünün kendi kalınlığı.

> The weight of the selected tab's label: `labelWeight` unless given, as a design that writes the chosen tab in bold and the others in semibold. A label a tab changes the weight of keeps its tab's width only in a row that shares the width: a row that scrolls lays the tabs out anew.
Seçili sekmenin etiketinin kalınlığı: verilmezse `labelWeight`; seçili sekmeyi kalın, ötekileri yarı kalın yazan bir tasarım gibi. Kalınlığı değişen bir etiket sekmesinin genişliğini yalnızca genişliği paylaşan bir satırda korur: kayan bir satır sekmeleri yeniden dizer.

> Between two tabs, outside both: none unless given. A design whose labels stand apart and whose first label starts at the row's edge gives the tabs no `horizontalPadding`, no `edgePadding` and this gap, with `TabIndicatorWidth.Content`. It follows the density.
İki sekmenin arasında, ikisinin de dışında: verilmezse hiç. Etiketleri ayrı duran ve ilk etiketi satırın kenarından başlayan bir tasarım sekmelere `horizontalPadding` ve `edgePadding` vermez, bu boşluğu `TabIndicatorWidth.Content` ile verir. Yoğunluğu izler.

> What `PantrixTabs` is painted with, for a row that does not take the theme's: a colour that is set is used, and one that is left out stays the theme's role.
Temanın renklerini almayan bir satır için `PantrixTabs`'in neyle boyandığı: verilen renk kullanılır, verilmeyen temanın rolünde kalır.

> They are the colours of tabs that can be selected. A disabled tab is drawn in the theme's disabled text colour whatever is given here.
Bunlar seçilebilen sekmelerin renkleridir. Devre dışı sekme, burada ne verilirse verilsin temanın devre dışı yazı rengiyle çizilir.

> The label and the icon of the selected tab. The theme's `primary`, and on a pill the primary role's `onContainer`, the colour paired with the pill's fill. A pill given an `indicator` that is one of the theme's own colours brings the colour the theme pairs with it; for one no role has, give this with it.
Seçili sekmenin etiketi ve ikonu. Temanın `primary` rengidir. Bir hapın üstünde ise `primary` rolünün `onContainer`'ıdır: hapın dolgusuyla eşleşen renk. Hapa `indicator` olarak temanın kendi renklerinden biri verilirse temanın onunla eşleştirdiği renk kendiliğinden gelir. Hiçbir rolde olmayan bir renk verilirse bu da onunla birlikte verilir.

> The label and the icon of the other tabs. The theme's `textSecondary`.
Öteki sekmelerin etiketi ve ikonu. Temanın `textSecondary` rengidir.

> What marks the selected tab: the line under or over it, or the pill behind it. The theme's `primary`, and for a pill the primary role's `container`.
Seçili sekmeyi işaretleyen şey: altındaki ya da üstündeki çizgi ya da arkasındaki hap. Temanın `primary` rengidir, hap için `primary` rolünün `container`'ıdır.

> The hairline under the row, which a row of pills does not draw. The theme's `divider` on the theme's own grounds. A row of tabs has no fill of its own: on a fill, where that line would not read, a share of what is written there.
Satırın altındaki ince çizgi. Hap satırı bu çizgiyi çizmez. Temanın kendi zeminlerinde temanın `divider` rengidir. Sekme satırının kendi dolgusu yoktur: bir dolgunun üstünde, o çizginin okunmayacağı yerde, orada yazılan rengin bir payıdır.
