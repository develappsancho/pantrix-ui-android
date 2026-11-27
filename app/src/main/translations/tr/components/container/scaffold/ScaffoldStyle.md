# components/container/scaffold/ScaffoldStyle.kt

> `PantrixScaffold`'s one decision of its own: how wide it has to be before its adaptive navigation moves from the bottom edge to the start edge.
`PantrixScaffold`'un kendi verdiği tek karar: uyarlanabilir gezinmesinin alt kenardan başlangıç kenarına geçmesi için ne kadar geniş olması gerektiği.

> The scaffold measures its own width, not the window's, so a scaffold in one pane of a wider window decides by the space it has. The width does not follow the density. On a foldable held like a laptop on a table the navigation stays along the bottom edge at any width: that is the window's posture, not a style. A scaffold's colours are not part of its style: its container is `background` by default, and its insets come from the window.
Scaffold pencerenin değil, kendi genişliğini ölçer: daha geniş bir pencerenin bir bölmesindeki scaffold kendi alanına göre karar verir. Bu genişlik yoğunlukla ölçeklenmez. Masadaki bir dizüstü gibi tutulan katlanır bir cihazda gezinme her genişlikte alt kenarda kalır: bu bir stil değil, pencerenin duruşudur. Bir scaffold'un renkleri stilinin parçası değildir: zemini varsayılan olarak `background`'dur, pencere payları da pencereden gelir.

> The narrowest a scaffold is when its adaptive navigation sits along the start edge; a narrower scaffold puts it along the bottom edge. 600dp, the width at which Material 3 moves navigation from a bar to a rail.
Uyarlanabilir gezinmesi başlangıç kenarında duran bir scaffold'un olabileceği en dar genişlik; daha dar bir scaffold gezinmeyi alt kenara koyar. 600dp'dir: Material 3'ün gezinmeyi bar'dan raya taşıdığı genişlik.
