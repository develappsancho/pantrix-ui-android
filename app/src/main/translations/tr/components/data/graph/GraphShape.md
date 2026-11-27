# components/data/graph/GraphShape.kt

> The keys of the nodes to open for a `PantrixGraph` to show its nodes down to `level` links from its roots: each node that stands fewer than `level` layers down, which shows the layer after it. Nought opens nothing and shows the roots alone; one opens the roots; a level past the deepest node opens them all. What "Open to 1, 2, 3, All" sets.
Bir `PantrixGraph`'ın düğümlerini köklerinden `level` bağ aşağıya kadar göstermesi için açılacak düğümlerin anahtarları: `level` katmandan daha az aşağıda duran ve kendisinden sonraki katmanı gösteren her düğüm. Sıfır hiçbirini açmaz ve yalnızca kökleri gösterir; bir kökleri açar; en derin düğümü aşan bir düzey hepsini açar. "Open to 1, 2, 3, All"ın belirlediği.

> the graph's nodes, as it is given them.
grafiğin düğümleri, ona verildiği gibi.

> its links, as it is given them.
bağları, ona verildiği gibi.

> how many layers after the roots are to be shown.
köklerden sonra kaç katmanın gösterileceği.
