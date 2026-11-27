# components/container/common/PaneHandleColors.kt

> What the handle between two panes is painted with, for a call that does not take the theme's colours: a colour that is set is used, and one that is left out stays the theme's. The handle is the one of a `PantrixTwoPane` given `onFirstSizeChange`, and of a resizable `PantrixListDetailScaffold` or `PantrixSupportingPaneScaffold`.
İki panelin arasındaki tutamağın neyle boyandığı, temanın renklerini almayan bir çağrı için: verilen renk kullanılır, verilmeyen temanınki kalır. Tutamak, `onFirstSizeChange` verilen bir `PantrixTwoPane`'in ya da yeniden boyutlanan bir `PantrixListDetailScaffold`'ın veya `PantrixSupportingPaneScaffold`'ın tutamağıdır.

> The handle's bar while nothing holds it, as it is drawn, with its own alpha. The theme's `textSecondary` at 40%: faint, as a sheet's drag handle is.
Hiçbir şey tutmazken tutamağın çubuğu, çizildiği gibi, kendi alfasıyla. Temanın `textSecondary`'sinin %40'ı: bir sheet'in sürükleme tutamağı gibi soluk.

> The bar under the pointer and while it is dragged. The theme's `textSecondary`.
İşaretçinin altında ve sürüklenirken çubuk. Temanın `textSecondary`'si.

> The bar while a keyboard's focus is on the handle. The theme's `focusRing`.
Klavyenin odağı tutamaktayken çubuk. Temanın `focusRing`'i.
