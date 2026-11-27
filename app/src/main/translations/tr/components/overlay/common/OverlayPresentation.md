# components/overlay/common/OverlayPresentation.kt

> How an overlay that belongs to a control is shown: beside the control, or as a sheet from the bottom of the window.
Bir denetime ait bir katmanın nasıl gösterildiği: denetimin yanında ya da pencerenin altından bir sheet olarak.

> A popover beside what was pressed suits a window with room around the control, and a pointer. On a phone the same overlay is small under a finger and hides the screen's middle; a sheet from the bottom edge is within the thumb's reach and as wide as the window.
Basılanın yanındaki bir popover, denetimin çevresinde yer olan bir pencereye ve bir işaretçiye uyar. Telefonda aynı katman parmağın altında küçüktür ve ekranın ortasını örter; alt kenardan bir sheet başparmağın erişebileceği yerde ve pencere kadar geniştir.

> A sheet in a narrow window, the `Compact` width class, and a popover in every wider one. The window is the one the overlay is shown over, not the room of a pane it was opened in, and it is asked as the overlay opens: one that is open stays as it is when the window changes, and the next one is shown by the window as it is then.
Dar bir pencerede, `Compact` genişlik sınıfında, bir sheet; her daha geniş pencerede bir popover. Pencere, katmanın üstünde gösterildiği penceredir, açıldığı bir panelin yeri değil; ve katman açılırken sorulur: açık olan, pencere değişince olduğu gibi kalır, sonraki o zamanki pencereye göre gösterilir.

> A popover beside the control, in every window.
Denetimin yanında bir popover, her pencerede.

> A sheet from the bottom edge of the window, in every window.
Pencerenin alt kenarından bir sheet, her pencerede.
