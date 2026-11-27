# foundation/diagnostics/PantrixFindings.kt

> Keeps what a theme's diagnostics find, for a test to read and for an inspector to show, and hands each finding on to `then` as well.
Bir temanın tanılamasının bulduğunu, bir testin okuması ve bir inspector'ın göstermesi için saklar; her bulguyu `then`'e de iletir.

> Where each finding goes on to once it is kept: `PantrixDiagnostics.Log` writes it to the log too.
Her bulgunun saklandıktan sonra gittiği yer: `PantrixDiagnostics.Log` onu günlüğe de yazar.

> What has been found since this was made or last cleared, in the order it was found: the list as it is when read, which equals any list of the same findings. A finding that comes back after it was put right is kept once; read in a composition, the list is followed as it grows.
Bu kurulduğundan ya da son temizlendiğinden beri bulunanlar, bulundukları sırayla: listenin okunduğu andaki hâli, aynı bulguları taşıyan her listeye eşittir. Düzeltildikten sonra geri gelen bir bulgu bir kez saklanır; bir kompozisyonda okunan liste büyüdükçe izlenir.

> Forgets what has been found.
Bulunanları unutur.

> Where the node `finding` was made on is now, in the coordinates of the window it is drawn in: what an inspector outlines. Null where that node is gone, and for a finding made on no node, as one about a theme's colours.
`finding`'in üstünde yapıldığı düğümün şimdi nerede olduğu, çizildiği pencerenin koordinatlarında: bir inspector'ın çerçevelediği yer. O düğüm gitmişse ve bir düğümün üstünde yapılmamış bir bulgu için, bir temanın renkleri üzerine olan gibi, null.
