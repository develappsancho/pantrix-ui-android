# components/data/datatable/DataTableGroup.kt

> A group of rows of a `PantrixDataTable`, as its `rowGroup` names it for each of them: what the heading over the group's rows says.
Bir `PantrixDataTable`'ın satırlarının bir grubu, tablonun `rowGroup`'unun her satır için söylediği gibi: grubun satırlarının üstündeki başlığın ne dediği.

> What tells the group from the others, the same in every language: rows that follow one another with one key stand under one heading, and the heading's automation key is `Group_<key>`.
Grubu ötekilerden ayıran şey, her dilde aynı: bir anahtarla art arda gelen satırlar tek bir başlığın altında durur, başlığın otomasyon anahtarı da `Group_<key>`'dir.

> The group's name, as the heading writes it.
Başlığın yazdığı hâliyle grubun adı.

> How many there are in the group, written after its name in the theme's digits. Null writes none. It is the caller's to say: the rows a table is given may be one page of them.
Grupta kaç tane olduğu; adının ardına temanın rakamlarıyla yazılır. Null hiçbir şey yazmaz. Söylemek çağıranın işidir: bir tabloya verilen satırlar onların bir sayfası olabilir.
