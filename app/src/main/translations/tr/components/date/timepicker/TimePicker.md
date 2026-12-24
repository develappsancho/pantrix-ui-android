# components/date/timepicker/TimePicker.kt

> A time of day to choose from scrolling columns of hours and minutes, and of the half of the day by a clock of twelve hours, with the times that cannot be chosen drawn faint.
Saatlerin ve dakikaların, on iki saatlik saatte günün yarısının da kayan sütunlarından seçilen bir saat; seçilemeyen saatler soluk çizilir.

> clock, time selector, hour minute, time wheel, am pm
saat, saat seçici, saat dakika, saat çarkı, öö ös

> A time of day to choose from columns: the hours, the minutes, and by a clock of twelve hours the half of the day, each a column of five rows that scrolls through the rest, the chosen value filled in the middle of it.
Sütunlardan seçilen bir saat: saatler, dakikalar ve 12 saatlik bir saatte günün yarısı; her biri beş satır gösteren, kalanına kayan bir sütun, seçili değer ortasında dolgulu.

> `is24Hour` gives it its shape: by twenty-four hours, two columns, the hours 00 to 23 and the minutes, that choose `22:00`; by twelve, the hours 12 to 11, the minutes and a third column of the half of the day, that choose `10:00 PM`. It is twenty-four hours in every language unless the call asks for twelve.
Şeklini `is24Hour` verir: 24 saatte `22:00`'ı seçen iki sütun, 00'dan 23'e saatler ve dakikalar; 12 saatte `10:00 PM`'i seçen, 12'den 11'e saatler, dakikalar ve günün yarısının üçüncü sütunu. Çağrı 12 saat istemedikçe her dilde 24 saattir.

> The picker is the choice itself, and stands where it is put: in the page, or in a `PantrixPopover`, a `PantrixDialog` or a `PantrixSheet` that a button or a field opens. It paints no ground of its own and holds nothing of the choice: `selected` is the caller's, and a press on a value hands `onSelect` the whole time it makes, the other columns kept as they are. With nothing chosen, an hour comes with its first minute, and a minute with the first hour the picker takes. A time it shows that is to be taken only on a press of OK is the caller's draft.
Seçici seçimin kendisidir ve konduğu yerde durur: sayfada ya da bir düğmenin ya da alanın açtığı bir `PantrixPopover`, `PantrixDialog` veya `PantrixSheet` içinde. Kendi zeminini boyamaz ve seçimden bir şey tutmaz: `selected` çağıranındır, bir değere basmak onun yaptığı bütün saati `onSelect`'e verir, öteki sütunlar olduğu gibi kalır. Seçim yokken bir saat ilk dakikasıyla, bir dakika seçicinin aldığı ilk saatle gelir. Ancak Tamam'a basınca alınacak bir saat çağıranın taslağıdır.

> The values a picker cannot take are drawn faint and cannot be pressed: the minutes before `minTime` and after `maxTime`, and the hours none of whose minutes are between them. With nothing chosen, each column is shown from the first value it takes. The minutes are `minuteStep` apart.
Seçicinin alamadığı değerler soluk çizilir ve basılamaz: `minTime`'dan önceki ve `maxTime`'dan sonraki dakikalar, hiçbir dakikası arada kalmayan saatler. Seçim yokken her sütun, aldığı ilk değerden başlayarak gösterilir. Dakikalar `minuteStep` arayladır.

> Each column is one stop for Tab, on its chosen value, and its keys choose as they walk: the arrows the value below and above, Home and End the first and the last, Page Down and Page Up six hours or fifteen minutes on, and typed digits the value they write, `1` then `4` the fourteenth hour; the arrows across go to the column beside. A screen reader hears each column by its name and each value as a button, and is told politely the time a press or a key chose.
Her sütun seçili değerinde tek bir Tab durağıdır ve tuşları gezdikçe seçer: oklar alttaki ve üstteki değeri, Home ve End ilkini ve sonuncusunu, Page Down ve Page Up altı saat ya da on beş dakika ötesini, yazılan rakamlar yazdıkları değeri; `1` sonra `4` on dördüncü saattir; yandaki oklar yandaki sütuna geçer. Ekran okuyucu her sütunu adıyla, her değeri bir düğme olarak duyar; bir basışın ya da tuşun seçtiği saat kibarca söylenir.

> Times are `PantrixTime`s, with no library of dates: docs/guide/date-time/DATE_TIME_GUIDE.md turns them into an app's own, and a day and a time into a moment.
Saatler `PantrixTime`'dır, tarih kütüphanesi gerekmez: docs/guide/date-time/DATE_TIME_GUIDE.md onları uygulamanın kendi türüne, bir gün ile bir saati de bir ana çevirir.

> `IllegalArgumentException` where `minuteStep` is not one of 1 to 60.
`IllegalArgumentException`, `minuteStep` 1 ile 60 arasında değilse.

> the chosen time, or null while none is. Its seconds are kept in every time a press makes of it.
seçili saat; seçim yokken null. Saniyeleri, bir basışın ondan yaptığı her saatte korunur.

> handed the time a press or a key chose: one the picker takes.
bir basışın ya da tuşun seçtiği saati alır: seçicinin aldığı bir saat.

> the picker's modifier. The picker is as wide as its columns; given more room, it stands in the middle of it.
seçicinin modifier'ı. Seçici sütunları kadar geniştir; daha geniş bir yer verilince ortasında durur.

> the first time that can be chosen, or null for none so early: its hour and minute.
seçilebilen ilk saat; o kadar erken bir sınır yoksa null. Saati ve dakikası dikkate alınır.

> the last time that can be chosen, or null for none so late. Where it comes before `minTime`, the times that can be chosen run past midnight, from `minTime` to `maxTime` of the next day: a night's. By a clock of 24 hours the column of the hours then starts at `minTime`'s, so that the night's hours stand together: 22, 23, 00.
seçilebilen son saat; o kadar geç bir sınır yoksa null. `minTime`'dan önceyse seçilebilen saatler gece yarısını geçer, `minTime`'dan ertesi günün `maxTime`'ına kadar: bir gecenin saatleri. 24 saatte saat sütunu o zaman `minTime`'ın saatiyle başlar, gecenin saatleri bir arada durur: 22, 23, 00.

> how far apart the minutes in their column are, 1 to 60: 15 offers the hour's first, a quarter past, half past and a quarter to. A chosen minute between them is shown all the same.
sütunundaki dakikaların arası, 1 ile 60: 15 saat başını, çeyrek geçeyi, buçuğu ve çeyrek kalayı sunar. Aralarına düşen seçili bir dakika yine de gösterilir.

> whether the hours are counted by twenty-four, and so the picker's shape: two columns that choose `22:00`; or by twelve, with a third column of the half of the day, `10:00 PM`. Twenty-four by default, in every language. Either way the time chosen is a `PantrixTime` of twenty-four hours; a screen writes it by the same clock with `PantrixStrings.time(hour, minute, is24Hour = …)`.
saatlerin 24 ile sayılıp sayılmadığı, dolayısıyla seçicinin şekli: `22:00`'ı seçen iki sütun; ya da 12 ile, günün yarısının üçüncü sütunuyla `10:00 PM`. Varsayılan her dilde 24 saattir. Her iki durumda da seçilen saat 24 saatlik bir `PantrixTime`'dır; bir ekran onu aynı düzenle `PantrixStrings.time(hour, minute, is24Hour = …)` ile yazar.

> whether a time can be chosen at all. A picker that takes no choice is drawn faint.
bir saat seçilip seçilemeyeceği. Seçim almayan bir seçici soluk çizilir.

> this call's own style: over every enclosing one and under the density. Only the fields it sets change.
bu çağrının kendi stili: kapsayan her stilin üstünde, yoğunluğun altında. Yalnızca verdiği alanlar değişir.

> this picker's own colours: the ones it sets, with the theme's for the rest.
bu seçicinin kendi renkleri: verdikleri, kalanı için temanınkiler.

> the picker's automation key: it is `TimePicker_<tagKey>`, and its values are `TimePicker_<tagKey>.Hour_14`, `.Minute_30` and `.Period_pm`.
seçicinin otomasyon anahtarı: `TimePicker_<tagKey>` olur, değerleri `TimePicker_<tagKey>.Hour_14`, `.Minute_30` ve `.Period_pm`.
