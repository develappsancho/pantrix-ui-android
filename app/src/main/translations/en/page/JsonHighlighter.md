# page/JsonHighlighter.kt

> Yorumlu JSON'un renklendirilecek parçaları, satır satır: iki noktadan önceki ad bir özellik, tırnak içi bir metin, `true`, `false` ve `null` dilin sözcükleri, sayılar sayı, satır ve blok yorumları yorumdur. `PantrixCodeEditor` dil bilmez: neyin ne olduğunu ona çağıranın okuyucusu söyler, bu uygulamada söyleyen de budur.
The runs of JSON with comments that are to be coloured, a line at a time: a name before a colon is a property, what is in quotes a string, `true`, `false` and `null` words of the language, numbers numbers, and line and block comments comments. `PantrixCodeEditor` knows no language: the reader its caller gives tells it what is what, and in this app this is the one that does.
