package com.pantrixui.android.foundation.l10n

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** What a pack says with numbers in it: a template, filled in the pack's own word order. */
@Suppress("LargeClass") // Every field of the three built-in packs is held here, in the words of each.
class PantrixStringsTest {
    private companion object {
        /** How many things a pack says. A new one is added here, and to the two packs that are not English. */
        const val FIELDS = 228
    }

    @Test
    fun a_counter_is_a_sentence_in_each_language() {
        assertEquals("Characters entered: 12 of 40", PantrixStrings.English.characterCount(count = 12, max = 40))
        assertEquals("Girilen karakter sayısı: 12, en fazla 40", PantrixStrings.Turkish.characterCount(12, 40))
        assertEquals("الأحرف المُدخلة: ١٢ من ٤٠", PantrixStrings.Arabic.characterCount(12, 40))
    }

    /** A pack that left a number out, or its braces in, would say the wrong thing only in that language. */
    @Test
    fun every_pack_s_counter_takes_both_numbers() {
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val said = strings.characterCount(count = 7, max = 9).inWesternDigits()
            assertEquals(listOf("7", "9"), Regex("\\d+").findAll(said).map { it.value }.toList(), said)
            assertFalse('{' in said || '}' in said, said)
        }
    }

    /**
     * The button in a secure text field has one name while the text is hidden and another while it is shown. A pack
     * that gave both the same words would tell a screen reader's user nothing about which press does what.
     */
    @Test
    fun every_pack_names_showing_a_password_and_hiding_it_apart() {
        assertEquals("Show password" to "Hide password", PantrixStrings.English.run { showPassword to hidePassword })
        assertEquals("Şifreyi göster" to "Şifreyi gizle", PantrixStrings.Turkish.run { showPassword to hidePassword })
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            assertFalse(strings.showPassword.isBlank() || strings.hidePassword.isBlank(), "$strings")
            assertNotEquals(strings.showPassword, strings.hidePassword)
        }
    }

    @Test
    fun a_remove_button_names_what_it_removes_in_each_language() {
        assertEquals("Remove Kotlin", PantrixStrings.English.remove("Kotlin"))
        assertEquals("Kotlin öğesini kaldır", PantrixStrings.Turkish.remove("Kotlin"))
        assertEquals("إزالة Kotlin", PantrixStrings.Arabic.remove("Kotlin"))
    }

    /** A pack that left the name out would call every remove button of a row the same. */
    @Test
    fun every_pack_s_remove_button_takes_the_name_once_and_leaves_no_braces() {
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val said = strings.remove("Ada Lovelace")
            assertEquals(1, Regex("Ada Lovelace").findAll(said).count(), said)
            assertFalse('{' in said || '}' in said, said)
            assertNotEquals("Ada Lovelace", said.trim())
        }
    }

    /**
     * A list with nothing to choose from says so in the pack's language, and never shows an empty panel. One that is
     * searched says another thing while nothing matches: there are options, and none of them is what was typed.
     */
    @Test
    fun every_pack_tells_a_list_with_no_options_from_one_with_no_matches() {
        assertEquals("No options" to "No matches", PantrixStrings.English.run { noOptions to noMatches })
        assertEquals("Seçenek yok" to "Eşleşme yok", PantrixStrings.Turkish.run { noOptions to noMatches })
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            assertFalse(strings.noOptions.isBlank() || strings.noMatches.isBlank(), "$strings")
            assertNotEquals(strings.noOptions, strings.noMatches)
        }
        assertNotEquals(PantrixStrings.English.noOptions, PantrixStrings.Arabic.noOptions)
    }

    @Test
    fun every_pack_names_a_search_field() {
        assertEquals("Search", PantrixStrings.English.search)
        assertEquals("Ara", PantrixStrings.Turkish.search)
        assertFalse(PantrixStrings.Arabic.search.isBlank())
        assertNotEquals(PantrixStrings.English.search, PantrixStrings.Arabic.search)
    }

    @Test
    fun every_pack_names_the_button_that_goes_back() {
        assertEquals("Back", PantrixStrings.English.back)
        assertEquals("Geri", PantrixStrings.Turkish.back)
        assertFalse(PantrixStrings.Arabic.back.isBlank())
        assertNotEquals(PantrixStrings.English.back, PantrixStrings.Arabic.back)
    }

    /**
     * What is open and what is closed are said in the words a screen reader uses for them in that language, and a
     * pack that gave both the same would tell its user nothing.
     */
    @Test
    fun every_pack_tells_what_is_open_from_what_is_closed() {
        assertEquals("Expanded" to "Collapsed", PantrixStrings.English.run { expanded to collapsed })
        assertEquals("Genişletildi" to "Daraltıldı", PantrixStrings.Turkish.run { expanded to collapsed })
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            assertFalse(strings.expanded.isBlank() || strings.collapsed.isBlank(), "$strings")
            assertNotEquals(strings.expanded, strings.collapsed)
        }
        assertNotEquals(PantrixStrings.English.expanded, PantrixStrings.Arabic.expanded)
    }

    /** A trail of pages has a name, its last page a state and its folded pages a button, each in its own words. */
    @Test
    fun every_pack_names_a_trail_of_pages_its_current_page_and_what_shows_the_rest() {
        val english = PantrixStrings.English.run { listOf(breadcrumb, currentPage, showFullPath) }
        assertEquals(listOf("Breadcrumb", "Current page", "Show full path"), english)
        val turkish = PantrixStrings.Turkish.run { listOf(breadcrumb, currentPage, showFullPath) }
        assertEquals(listOf("Gezinti yolu", "Geçerli sayfa", "Tüm yolu göster"), turkish)
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val words = strings.run { listOf(breadcrumb, currentPage, showFullPath) }
            assertFalse(words.any { it.isBlank() }, "$strings")
            assertEquals(words.size, words.toSet().size, "two of them are one word in $strings")
        }
        val arabic = PantrixStrings.Arabic.run { listOf(breadcrumb, currentPage, showFullPath) }
        assertEquals(0, arabic.intersect(english.toSet()).size, "a word that was not translated: $arabic")
    }

    /**
     * A carousel's two buttons are named apart, and where it is takes both numbers once and leaves no braces: a
     * template with a placeholder misspelled would be read out with it.
     */
    @Test
    fun every_pack_names_a_carousel_s_buttons_and_says_where_it_is() {
        assertEquals("Slide 2 of 5", PantrixStrings.English.slidePosition(position = 2, count = 5))
        assertEquals("Slayt 2 / 5", PantrixStrings.Turkish.slidePosition(position = 2, count = 5))
        val english = PantrixStrings.English.run { listOf(previousSlide, nextSlide) }
        assertEquals(listOf("Previous slide", "Next slide"), english)
        val turkish = PantrixStrings.Turkish.run { listOf(previousSlide, nextSlide) }
        assertEquals(listOf("Önceki slayt", "Sonraki slayt"), turkish)
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val said = strings.slidePosition(position = 37, count = 412).inWesternDigits()
            assertEquals(1, Regex("37").findAll(said).count(), "the slide's number in $said")
            assertEquals(1, Regex("412").findAll(said).count(), "the number of slides in $said")
            assertTrue(said.indexOf("37") < said.indexOf("412"), "the slide's number comes first in $said")
            assertFalse('{' in said || '}' in said, "a placeholder is left in $said")
            assertNotEquals(strings.previousSlide, strings.nextSlide)
            assertFalse(strings.previousSlide.isBlank() || strings.nextSlide.isBlank(), "$strings")
        }
        val arabic = PantrixStrings.Arabic.run { listOf(previousSlide, nextSlide) }
        assertEquals(listOf("الشريحة السابقة", "الشريحة التالية"), arabic)
    }

    /** The button that stops a carousel from turning by itself, and lets it turn again, in every pack. */
    @Test
    fun every_pack_names_the_button_that_stops_a_carousel_and_lets_it_turn_again() {
        val named = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
            .map { strings -> listOf(strings.pauseSlides, strings.playSlides) }
        assertEquals(
            listOf(
                listOf("Pause slides", "Play slides"),
                listOf("Slaytları duraklat", "Slaytları oynat"),
                listOf("إيقاف الشرائح مؤقتًا", "تشغيل الشرائح")
            ),
            named
        )
    }

    /** How many things a folded part of a JSON view holds: the number once, and no braces left. */
    @Test
    fun every_pack_says_how_many_things_a_folded_part_holds() {
        assertEquals("Items: 3", PantrixStrings.English.itemCount(3))
        assertEquals("Öğe sayısı: 3", PantrixStrings.Turkish.itemCount(3))
        assertEquals("عدد العناصر: ٣", PantrixStrings.Arabic.itemCount(3))
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val said = strings.itemCount(412).inWesternDigits()
            assertEquals(listOf("412"), Regex("\\d+").findAll(said).map { it.value }.toList(), said)
            assertFalse('{' in said || '}' in said, "a placeholder is left in $said")
        }
    }

    /** Where a JSON view stopped reading: the line before the column, each once, and no braces left. */
    @Test
    fun every_pack_says_where_a_json_text_could_not_be_read() {
        assertEquals(
            "JSON could not be read: line 3, column 14",
            PantrixStrings.English.jsonUnreadable(line = 3, column = 14)
        )
        assertEquals("JSON okunamadı: satır 3, sütun 14", PantrixStrings.Turkish.jsonUnreadable(line = 3, column = 14))
        assertEquals(
            "تعذّرت قراءة JSON: السطر ٣، العمود ١٤",
            PantrixStrings.Arabic.jsonUnreadable(line = 3, column = 14)
        )
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val said = strings.jsonUnreadable(line = 37, column = 412).inWesternDigits()
            assertEquals(listOf("37", "412"), Regex("\\d+").findAll(said).map { it.value }.toList(), said)
            assertFalse('{' in said || '}' in said, "a placeholder is left in $said")
        }
    }

    /** How deep a part of a tree is, in words: the number once, and no braces left. */
    @Test
    fun every_pack_says_how_deep_a_part_of_a_tree_is() {
        assertEquals("Level 2", PantrixStrings.English.level(2))
        assertEquals("Düzey 2", PantrixStrings.Turkish.level(2))
        assertEquals("المستوى ٢", PantrixStrings.Arabic.level(2))
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val said = strings.level(412).inWesternDigits()
            assertEquals(listOf("412"), Regex("\\d+").findAll(said).map { it.value }.toList(), said)
            assertFalse('{' in said || '}' in said, "a placeholder is left in $said")
        }
    }

    /**
     * A pagination's row and its two buttons have names, told apart; a page's button takes its number once, and
     * where the row is takes both numbers once, the page's first, and leaves no braces.
     */
    @Test
    fun every_pack_names_a_pagination_its_buttons_a_page_and_where_the_row_is() {
        assertEquals("Page 4", PantrixStrings.English.page(4))
        assertEquals("Sayfa 4", PantrixStrings.Turkish.page(4))
        assertEquals("الصفحة ٤", PantrixStrings.Arabic.page(4))
        assertEquals("Page 3 of 10", PantrixStrings.English.pageOf(page = 3, count = 10))
        assertEquals("Sayfa 3 / 10", PantrixStrings.Turkish.pageOf(page = 3, count = 10))
        assertEquals("الصفحة ٣ من ١٠", PantrixStrings.Arabic.pageOf(page = 3, count = 10))
        val english = PantrixStrings.English.run { listOf(pagination, previousPage, nextPage) }
        assertEquals(listOf("Pagination", "Previous page", "Next page"), english)
        val turkish = PantrixStrings.Turkish.run { listOf(pagination, previousPage, nextPage) }
        assertEquals(listOf("Sayfalama", "Önceki sayfa", "Sonraki sayfa"), turkish)
        val arabic = PantrixStrings.Arabic.run { listOf(pagination, previousPage, nextPage) }
        assertEquals(listOf("ترقيم الصفحات", "الصفحة السابقة", "الصفحة التالية"), arabic)
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val one = strings.page(412).inWesternDigits()
            assertEquals(listOf("412"), Regex("\\d+").findAll(one).map { it.value }.toList(), one)
            val where = strings.pageOf(page = 37, count = 412).inWesternDigits()
            assertEquals(listOf("37", "412"), Regex("\\d+").findAll(where).map { it.value }.toList(), where)
            assertFalse(listOf(one, where).any { '{' in it || '}' in it }, "a placeholder is left in $one or $where")
            val names = strings.run {
                listOf(pagination, previousPage, nextPage, firstPage, lastPage, perPage, goToPage)
            }
            assertEquals(names.size, names.toSet().size, "two of $names are one")
            assertFalse(names.any { it.isBlank() }, "$names")
        }
    }

    /**
     * A table's header says how its column orders the rows, its boxes and chevrons are named by their rows, and its
     * foot writes which rows of how many are shown: each sentence takes its values once and leaves no braces.
     */
    @Test
    fun every_pack_names_a_table_s_order_its_boxes_and_its_rows() {
        val english = PantrixStrings.English
        assertEquals("Sort order 2", english.sortOrder(2))
        assertEquals("Select row", english.selectRow(null))
        assertEquals("Select Ada Lovelace", english.selectRow("Ada Lovelace"))
        assertEquals("Details", english.rowDetails(null))
        assertEquals("Details of Ada Lovelace", english.rowDetails("Ada Lovelace"))
        assertEquals("11–20 of 48", english.rowRange(first = 11, last = 20, count = 48))
        assertEquals("3 selected", english.selectedCount(3))
        assertEquals("Width of City", english.columnWidth("City"))
        val turkish = PantrixStrings.Turkish
        assertEquals("Sıralama önceliği 2", turkish.sortOrder(2))
        assertEquals("Satırı seç", turkish.selectRow(null))
        assertEquals("Ada Lovelace satırını seç", turkish.selectRow("Ada Lovelace"))
        assertEquals("Ayrıntılar", turkish.rowDetails(null))
        assertEquals("Ada Lovelace ayrıntıları", turkish.rowDetails("Ada Lovelace"))
        assertEquals("11–20 / 48", turkish.rowRange(first = 11, last = 20, count = 48))
        assertEquals("3 seçili", turkish.selectedCount(3))
        assertEquals("Şehir genişliği", turkish.columnWidth("Şehir"))
        val arabic = PantrixStrings.Arabic
        assertEquals("ترتيب الفرز ٢", arabic.sortOrder(2))
        assertEquals("تحديد Ada", arabic.selectRow("Ada"))
        assertEquals("تفاصيل Ada", arabic.rowDetails("Ada"))
        assertEquals("١١–٢٠ من ٤٨", arabic.rowRange(first = 11, last = 20, count = 48))
        assertEquals("تم تحديد ٣", arabic.selectedCount(3))
        assertEquals("عرض City", arabic.columnWidth("City"))
        listOf(english, turkish, arabic).forEach { strings ->
            val range = strings.rowRange(first = 37, last = 412, count = 5096).inWesternDigits()
            assertEquals(listOf("37", "412", "5096"), Regex("\\d+").findAll(range).map { it.value }.toList(), range)
            val filled = strings.run {
                listOf(sortOrder(7), selectRow("N"), rowDetails("N"), range, selectedCount(7), columnWidth("N"))
            }
            assertFalse(filled.any { '{' in it || '}' in it }, "a placeholder is left in one of $filled")
            // A name is written into its sentence as it is, whatever it holds.
            assertTrue("{count}" in strings.selectRow("{count}"), "a name that looks like a placeholder")
            val words = strings.run {
                listOf(sortedAscending, sortedDescending, notSorted, selectRow, selectAllRows, rowDetails, noRows)
            }
            assertEquals(words.size, words.toSet().size, "two of $words are one")
            assertFalse(words.any { it.isBlank() }, "$words")
        }
    }

    /**
     * A sankey says where a node's flows come from and go to: each pack has the two sentences, each takes the
     * other node's name once and as it is, and the one is not the other.
     */
    @Test
    fun every_pack_names_where_a_flow_comes_from_and_goes_to() {
        assertEquals("From Visits", PantrixStrings.English.flowFrom("Visits"))
        assertEquals("To Sign-ups", PantrixStrings.English.flowTo("Sign-ups"))
        assertEquals("Kaynak: Ziyaret", PantrixStrings.Turkish.flowFrom("Ziyaret"))
        assertEquals("Hedef: Üyelik", PantrixStrings.Turkish.flowTo("Üyelik"))
        assertEquals("من Visits", PantrixStrings.Arabic.flowFrom("Visits"))
        assertEquals("إلى Visits", PantrixStrings.Arabic.flowTo("Visits"))
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val filled = listOf(strings.flowFrom("N"), strings.flowTo("N"))
            assertFalse(filled.any { '{' in it || '}' in it }, "a placeholder is left in one of $filled")
            assertTrue(filled.all { "N" in it }, "the name is in each of $filled")
            assertEquals(2, filled.toSet().size, "the two are told apart: $filled")
            assertTrue("{label}" in strings.flowTo("{label}"), "a name that looks like a placeholder")
        }
    }

    /**
     * A date is written in the order and the digits of its language, with the month by its short name; a time of
     * day by a clock of twenty-four hours, each part in two digits.
     */
    @Test
    fun a_date_is_written_in_the_order_of_its_language() {
        val english = PantrixStrings.English
        val turkish = PantrixStrings.Turkish
        val arabic = PantrixStrings.Arabic
        assertEquals(listOf("Oct 13", "Oct 2026", "Oct 13, 2026"), english.run { threeOf(13, 10, 2026) })
        assertEquals(listOf("13 Eki", "Eki 2026", "13 Eki 2026"), turkish.run { threeOf(13, 10, 2026) })
        assertEquals(listOf("١٣ أكتوبر", "أكتوبر ٢٠٢٦", "١٣ أكتوبر ٢٠٢٦"), arabic.run { threeOf(13, 10, 2026) })
        assertEquals("Jan" to "Dec", english.month(1) to english.month(12))
        assertEquals("Oca" to "Ara", turkish.month(1) to turkish.month(12))
        assertEquals("Jan" to "Dec", english.month(0) to english.month(13))
        listOf(english, turkish, arabic).forEach { strings ->
            assertEquals(12, (1..12).map(strings::month).toSet().size, "twelve months, each with a name of its own")
            listOf(strings.dayMonth(1, 2), strings.monthYear(2, 3), strings.date(1, 2, 3)).forEach { written ->
                assertFalse('{' in written || '}' in written, "a placeholder is left in $written")
            }
        }
        assertEquals("09:05", english.clock(9, 5))
        assertEquals("09:05:07", english.clock(9, 5, 7))
        assertEquals("23:59:00", turkish.clock(23, 59, 0))
        assertEquals("00:00", english.clock(0, 0))
        assertEquals("٠٩:٠٥", arabic.clock(9, 5))
        // A pack of its own months, and one with too few.
        val own = PantrixStrings.English.copy {
            monthNames = List(12) { "M${it + 1}" }
            dateTemplate = "{year}/{month}/{day}"
        }
        assertEquals("2026/M10/13", own.date(13, 10, 2026))
        val refused = assertFailsWith<IllegalArgumentException> {
            PantrixStrings.English.copy { monthNames = listOf("Only") }
        }
        assertTrue("Only" in refused.message.orEmpty(), "the refusal names the months: ${refused.message}")
    }

    /**
     * A calendar's words: the months by their full names, the days of the week by theirs and by the short ones over
     * its columns, the day its weeks start on, a day said in full and its title.
     */
    @Test
    fun a_calendar_s_words_are_said_in_each_language() {
        val english = PantrixStrings.English
        val turkish = PantrixStrings.Turkish
        val arabic = PantrixStrings.Arabic
        assertEquals("Saturday, October 17, 2026", english.longDate(17, 10, 2026))
        assertEquals("17 Ekim 2026 Cumartesi", turkish.longDate(17, 10, 2026))
        assertEquals("السبت، ١٧ أكتوبر ٢٠٢٦", arabic.longDate(17, 10, 2026))
        assertEquals("Monday, January 5, 2026", english.longDate(5, 1, 2026))
        assertEquals("October 2026", english.longMonthYear(10, 2026))
        assertEquals("Ekim 2026", turkish.longMonthYear(10, 2026))
        assertEquals("أكتوبر ٢٠٢٦", arabic.longMonthYear(10, 2026))
        assertEquals("Monday" to "Sunday", english.weekday(1) to english.weekday(7))
        assertEquals("Pazartesi" to "Pazar", turkish.weekday(1) to turkish.weekday(7))
        assertEquals("Mo" to "Su", english.shortWeekday(1) to english.shortWeekday(7))
        assertEquals("Pt" to "Pz", turkish.shortWeekday(1) to turkish.shortWeekday(7))
        assertEquals("Monday" to "Sunday", english.weekday(8) to english.weekday(0), "the days go round")
        assertEquals("January" to "December", english.longMonth(1) to english.longMonth(12))
        assertEquals("Ocak" to "Aralık", turkish.longMonth(1) to turkish.longMonth(12))
        assertEquals("January" to "December", english.longMonth(0) to english.longMonth(13))
        listOf(english, turkish, arabic).forEach { strings ->
            assertEquals(12, (1..12).map(strings::longMonth).toSet().size, "twelve months, each with its own name")
            assertEquals(7, (1..7).map(strings::weekday).toSet().size, "seven days, each with its own name")
            assertEquals(7, (1..7).map(strings::shortWeekday).toSet().size, "seven columns, each with its own head")
            val buttons = strings.run { listOf(previousMonth, nextMonth, chooseYear) }
            val states = strings.run { listOf(rangeStart, inRange, rangeEnd, today) }
            assertEquals(7, (buttons + states).toSet().size, "each in words of its own: $buttons $states")
            assertFalse((buttons + states).any { it.isBlank() }, "$buttons $states")
            listOf(strings.longDate(1, 2, 3), strings.longMonthYear(2, 3)).forEach { written ->
                assertFalse('{' in written || '}' in written, "a placeholder is left in $written")
            }
        }
        assertFailsWith<IllegalArgumentException> { english.longDate(30, 2, 2026) }
    }

    /**
     * A time is written by the clock the caller asks for: twenty-four hours as [PantrixStrings.clock] writes them, or
     * twelve and the half of the day in the language's words and order, the hour in no more digits than it has.
     */
    @Test
    fun a_time_is_written_by_the_clock_the_caller_asks_for() {
        val english = PantrixStrings.English
        val turkish = PantrixStrings.Turkish
        val arabic = PantrixStrings.Arabic
        assertEquals("2:05 PM", english.time(14, 5, is24Hour = false))
        assertEquals("14:05", english.time(14, 5, is24Hour = true))
        assertEquals("ÖS 2:05", turkish.time(14, 5, is24Hour = false))
        assertEquals("14:05", turkish.time(14, 5, is24Hour = true))
        assertEquals("٢:٠٥ م", arabic.time(14, 5, is24Hour = false))
        assertEquals("١٤:٠٥", arabic.time(14, 5, is24Hour = true))
        val twelve = { hour: Int, minute: Int -> english.time(hour, minute, is24Hour = false) }
        assertEquals("12:00 AM" to "12:00 PM", twelve(0, 0) to twelve(12, 0))
        assertEquals("11:59 AM" to "1:00 PM", twelve(11, 59) to twelve(13, 0))
        assertEquals("9:05:07 AM", english.time(9, 5, 7, is24Hour = false))
        assertEquals("ÖÖ 12:30", turkish.time(0, 30, is24Hour = false))
        assertEquals("14:05:30", english.time(14, 5, 30, is24Hour = true))
        assertEquals("22:00" to "10:00 PM", english.time(22, 0, is24Hour = true) to twelve(22, 0))
        assertEquals("09:05", turkish.time(9, 5, is24Hour = true))
        listOf(english, turkish, arabic).forEach { strings ->
            val words = strings.run { listOf(hour, minute, period, am, pm) }
            assertEquals(5, words.toSet().size, "each in words of its own: $words")
            assertFalse(words.any { it.isBlank() }, "$words")
            assertTrue(strings.am in strings.time(1, 0, is24Hour = false), strings.time(1, 0, is24Hour = false))
            assertTrue(strings.pm in strings.time(23, 0, is24Hour = false), strings.time(23, 0, is24Hour = false))
        }
        val own = PantrixStrings.English.copy {
            twelveHourTemplate = "{time}{period}"
            am = "a"
            pm = "p"
        }
        assertEquals("7:15p", own.time(19, 15, is24Hour = false))
        val refused = assertFailsWith<IllegalArgumentException> {
            PantrixStrings.English.copy { twelveHourTemplate = "{time}" }
        }
        assertTrue("{period}" in refused.message.orEmpty(), "the refusal names what is missing: ${refused.message}")
        assertTrue("\"{time}\"" in refused.message.orEmpty(), "and the template: ${refused.message}")
        // An hour past the day's last is taken round, as a clock goes round: twenty-four is midnight again.
        assertEquals("12:00 AM" to "11:00 PM", twelve(24, 0) to twelve(-1, 0))
    }

    /**
     * Every month and every day of the week has its own name in every pack, written out in full: a name left out or
     * left empty would be read out as nothing.
     */
    @Test
    @Suppress("LongMethod") // Every month and every day, in full and short, of the three languages.
    fun every_month_and_day_is_named_in_full_in_each_language() {
        val english = PantrixStrings.English
        val turkish = PantrixStrings.Turkish
        val arabic = PantrixStrings.Arabic
        assertEquals(
            listOf(
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
            ),
            (1..12).map(english::longMonth)
        )
        assertEquals(
            listOf(
                "Monday",
                "Tuesday",
                "Wednesday",
                "Thursday",
                "Friday",
                "Saturday",
                "Sunday"
            ),
            (1..7).map(english::weekday)
        )
        assertEquals(listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"), (1..7).map(english::shortWeekday))
        assertEquals(
            listOf(
                "Ocak",
                "Şubat",
                "Mart",
                "Nisan",
                "Mayıs",
                "Haziran",
                "Temmuz",
                "Ağustos",
                "Eylül",
                "Ekim",
                "Kasım",
                "Aralık"
            ),
            (1..12).map(turkish::longMonth)
        )
        assertEquals(
            listOf(
                "Pazartesi",
                "Salı",
                "Çarşamba",
                "Perşembe",
                "Cuma",
                "Cumartesi",
                "Pazar"
            ),
            (1..7).map(turkish::weekday)
        )
        assertEquals(listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz"), (1..7).map(turkish::shortWeekday))
        assertEquals(
            listOf(
                "يناير",
                "فبراير",
                "مارس",
                "أبريل",
                "مايو",
                "يونيو",
                "يوليو",
                "أغسطس",
                "سبتمبر",
                "أكتوبر",
                "نوفمبر",
                "ديسمبر"
            ),
            (1..12).map(arabic::longMonth)
        )
        assertEquals(
            listOf(
                "يناير",
                "فبراير",
                "مارس",
                "أبريل",
                "مايو",
                "يونيو",
                "يوليو",
                "أغسطس",
                "سبتمبر",
                "أكتوبر",
                "نوفمبر",
                "ديسمبر"
            ),
            (1..12).map(arabic::month)
        )
        assertEquals(
            listOf(
                "الاثنين",
                "الثلاثاء",
                "الأربعاء",
                "الخميس",
                "الجمعة",
                "السبت",
                "الأحد"
            ),
            (1..7).map(arabic::weekday)
        )
        assertEquals(listOf("ن", "ث", "ر", "خ", "ج", "س", "ح"), (1..7).map(arabic::shortWeekday))
    }

    /** A pack of a week or a year of the wrong length is refused. */
    @Test
    fun a_pack_of_a_calendar_that_is_not_one_is_refused() {
        val wrongs = listOf(
            { PantrixStrings.English.copy { longMonthNames = listOf("Jan") } },
            { PantrixStrings.English.copy { weekdayNames = List(6) { "D$it" } } },
            { PantrixStrings.English.copy { shortWeekdayNames = List(8) { "D$it" } } }
        )
        wrongs.forEach { assertFailsWith<IllegalArgumentException> { it() } }
        val week = assertFailsWith<IllegalArgumentException> {
            PantrixStrings.English.copy { weekdayNames = listOf("Only") }
        }
        assertTrue("Only" in week.message.orEmpty(), "the refusal names the days: ${week.message}")
    }

    /** A day of a year, a month of a year and a day, as a pack writes them. */
    private fun PantrixStrings.threeOf(
        day: Int,
        month: Int,
        year: Int
    ): List<String> = listOf(dayMonth(day, month), monthYear(month, year), date(day, month, year))

    /**
     * The buttons that look closer at a chart and move along it are each called something in every pack, and no
     * two of them the same; and the part of a chart that is in view is said from its first place to its last.
     */
    @Test
    fun every_pack_names_what_looks_closer_at_a_chart() {
        fun five(strings: PantrixStrings): List<String> =
            listOf(strings.zoomIn, strings.zoomOut, strings.resetZoom, strings.scrollBack, strings.scrollForward)
        assertEquals(
            listOf("Zoom in", "Zoom out", "Reset zoom", "Scroll back", "Scroll forward"),
            five(PantrixStrings.English)
        )
        assertEquals("Mar to Jul", PantrixStrings.English.range("Mar", "Jul"))
        assertEquals("Mar – Tem", PantrixStrings.Turkish.range("Mar", "Tem"))
        assertEquals("Range in view", PantrixStrings.English.rangeInView)
        assertEquals("Export", PantrixStrings.English.exportChart)
        assertEquals("Dışa aktar", PantrixStrings.Turkish.exportChart)
        assertEquals("No data" to "Veri yok", PantrixStrings.English.noData to PantrixStrings.Turkish.noData)
        assertEquals(
            listOf("Total", "Toplam", "\u0627\u0644\u0645\u062c\u0645\u0648\u0639"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.total }
        )
        assertEquals(
            listOf("Other", "Di\u011fer", "\u0623\u062e\u0631\u0649"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.others }
        )
        assertEquals(
            listOf("Today", "Bug\u00fcn", "\u0627\u0644\u064a\u0648\u0645"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.today }
        )
        assertEquals(
            listOf("Commands" to "Search commands", "Komutlar" to "Komutlarda ara"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish).map { it.commands to it.searchCommands }
        )
        assertEquals(
            "41.3% of the first" to "52.1% of the previous",
            PantrixStrings.English.run { shareOfFirst("41.3%") to shareOfPrevious("52.1%") }
        )
        assertEquals(
            "ilk a\u015famaya g\u00f6re %41,3" to "\u00f6ncekine g\u00f6re %52,1",
            PantrixStrings.Turkish.run { shareOfFirst("%41,3") to shareOfPrevious("%52,1") }
        )
        assertEquals("+3 more" to "+3 daha", PantrixStrings.English.more(3) to PantrixStrings.Turkish.more(3))
        assertEquals("+\u0663 أخرى", PantrixStrings.Arabic.more(3))
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            assertTrue(five(strings).all { it.isNotBlank() }, "each has a name: ${five(strings)}")
            assertEquals(5, five(strings).toSet().size, "the five are told apart: ${five(strings)}")
            assertTrue(strings.rangeInView.isNotBlank() && strings.rangeInView !in five(strings))
            val said = strings.range("A", "Z")
            assertFalse('{' in said || '}' in said, "a placeholder is left in $said")
            assertTrue(said.indexOf("A") in 0 until said.indexOf("Z"), "the first comes before the last: $said")
            val more = strings.more(12).inWesternDigits()
            assertTrue("12" in more && '{' !in more && '}' !in more, "the number in its place: $more")
        }
    }

    /** A candle's four values are each called something in every pack, and no two of them the same. */
    @Test
    fun every_pack_names_the_four_values_of_a_candle() {
        fun four(strings: PantrixStrings): List<String> =
            listOf(strings.openingValue, strings.highestValue, strings.lowestValue, strings.closingValue)
        assertEquals(listOf("Open", "High", "Low", "Close"), four(PantrixStrings.English))
        assertEquals(listOf("Açılış", "En yüksek", "En düşük", "Kapanış"), four(PantrixStrings.Turkish))
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        packs.forEach { strings ->
            assertTrue(four(strings).all { it.isNotBlank() }, "each has a name: ${four(strings)}")
            assertEquals(4, four(strings).toSet().size, "the four are told apart: ${four(strings)}")
        }
        assertEquals(12, packs.flatMap(::four).toSet().size, "each pack has its own words")
    }

    /** The button that copies has one name before and another right after, in every pack. */
    @Test
    fun every_pack_names_the_button_that_copies_and_says_that_it_did() {
        val named = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
            .map { strings -> listOf(strings.copy, strings.copied) }
        assertEquals(
            listOf(listOf("Copy", "Copied"), listOf("Kopyala", "Kopyalandı"), listOf("نسخ", "تم النسخ")),
            named
        )
    }

    /**
     * A file's size is counted by the thousand, with a digit after the mark under ten of its kind: what rounds up to
     * a thousand of a kind is one of the next, and past the gigabytes it stays in them.
     */
    @Test
    fun a_file_s_size_is_written_by_the_thousand() {
        val english = PantrixStrings.English
        assertEquals(
            listOf("0 B", "999 B", "1 KB", "1.2 KB", "9.9 KB", "10 KB", "12 KB", "999 KB", "1 MB", "1 MB", "34 MB"),
            listOf(0L, 999, 1000, 1234, 9940, 9960, 12_345, 999_499, 999_500, 999_999, 34_000_000).map {
                english.fileSize(it)
            }
        )
        assertEquals("1.5 GB", english.fileSize(1_500_000_000))
        assertEquals("10 KB" to "512 B", english.fileSize(10_400) to english.fileSize(512))
        assertEquals("2,000 GB", english.fileSize(2_000_000_000_000))
        assertFailsWith<IllegalArgumentException> { english.fileSize(-1) }
        assertEquals(
            listOf("512 bayt", "1,2 KB", "34 MB"),
            listOf(512L, 1234, 34_000_000).map(PantrixStrings.Turkish::fileSize)
        )
        val kilobytes = "\u0643\u064A\u0644\u0648\u0628\u0627\u064A\u062A"
        assertEquals("\u0661\u066B\u0662 $kilobytes", PantrixStrings.Arabic.fileSize(1234))
    }

    /** A drop zone's words, and how many files it took and did not, in each language. */
    @Test
    fun every_pack_names_a_drop_zone_s_lines_and_counts_its_files() {
        assertEquals(
            "Files added: 2" to "Files not accepted: 1",
            PantrixStrings.English.run { filesAdded(2) to filesRejected(1) }
        )
        assertEquals(
            "Eklenen dosya: 2" to "Kabul edilmeyen dosya: 1",
            PantrixStrings.Turkish.run { filesAdded(2) to filesRejected(1) }
        )
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            val lines = with(strings) { listOf(chooseFiles, orDropHere, dropToAdd) }
            assertEquals(3, lines.toSet().size, "the three are told apart: $lines")
            assertTrue(lines.all { it.isNotBlank() }, "each says something: $lines")
            val counts = listOf(strings.filesAdded(3), strings.filesRejected(3))
            assertTrue(counts.none { "{" in it || it.isBlank() } && counts[0] != counts[1], "counted, apart: $counts")
            val sizes = listOf(5L, 5_000, 5_000_000, 5_000_000_000).map(strings::fileSize)
            assertEquals(4, sizes.toSet().size, "each kind its own: $sizes")
            assertTrue(sizes.none { "{" in it || it.isBlank() }, "each filled in: $sizes")
        }
    }

    /** What an inspector of the diagnostics says, and how many findings it counts, in each language. */
    @Test
    fun every_pack_names_the_diagnostics_and_counts_their_findings() {
        assertEquals(
            listOf("Diagnostics", "Findings: 3", "Not on screen"),
            PantrixStrings.English.run { listOf(diagnostics, findingCount(3), notOnScreen) }
        )
        assertEquals(
            listOf("Tanılama", "Bulgular: 3", "Ekranda değil"),
            PantrixStrings.Turkish.run { listOf(diagnostics, findingCount(3), notOnScreen) }
        )
        assertEquals("النتائج: ٣", PantrixStrings.Arabic.findingCount(3))
    }

    /** What the button that opens the actions a page's bar has no room for is called, in each language. */
    @Test
    fun every_pack_names_the_button_of_a_page_s_folded_actions() {
        assertEquals("More actions", PantrixStrings.English.moreActions)
        assertEquals("Diğer eylemler", PantrixStrings.Turkish.moreActions)
        assertEquals("إجراءات أخرى", PantrixStrings.Arabic.moreActions)
    }

    /** What a text area says of a text past its limit, and how far past it the text is, in each language. */
    @Test
    fun every_pack_says_how_far_past_its_limit_a_text_is() {
        assertEquals(
            listOf("12 over the limit", "Too long"),
            PantrixStrings.English.run { listOf(overLimit(12), tooLong) }
        )
        assertEquals(
            listOf("12 karakter fazla", "Çok uzun"),
            PantrixStrings.Turkish.run { listOf(overLimit(12), tooLong) }
        )
        assertEquals(
            listOf("تجاوز الحد بمقدار ١٢", "النص طويل جدًا"),
            PantrixStrings.Arabic.run { listOf(overLimit(12), tooLong) }
        )
    }

    /** What a code editor's find bar says, and which match of how many is selected, in each language. */
    @Test
    fun every_pack_names_a_find_bar_s_parts_and_counts_its_matches() {
        fun bar(strings: PantrixStrings): List<String> = strings.run {
            listOf(replace, replaceAll, matchCase, wholeWord, regularExpression, previousMatch, nextMatch)
        }
        assertEquals(
            listOf(
                "Replace",
                "Replace all",
                "Match case",
                "Whole word",
                "Regular expression",
                "Previous match",
                "Next match"
            ),
            bar(PantrixStrings.English)
        )
        assertEquals(
            listOf(
                "Değiştir",
                "Tümünü değiştir",
                "Büyük-küçük harfe duyarlı",
                "Tam sözcük",
                "Düzenli ifade",
                "Önceki eşleşme",
                "Sonraki eşleşme"
            ),
            bar(PantrixStrings.Turkish)
        )
        assertEquals(7, bar(PantrixStrings.Arabic).toSet().size, "seven names, none twice")
        assertEquals(
            listOf("3 of 41", "Matches: 41", "Invalid regular expression"),
            PantrixStrings.English.run { listOf(matchPosition(3, 41), matchCount(41), invalidRegularExpression) }
        )
        assertEquals(
            listOf("3 / 41", "Eşleşme sayısı: 41", "Geçersiz düzenli ifade"),
            PantrixStrings.Turkish.run { listOf(matchPosition(3, 41), matchCount(41), invalidRegularExpression) }
        )
        assertEquals(
            listOf("٣ من ٤١", "عدد المطابقات: ٤١"),
            PantrixStrings.Arabic.run { listOf(matchPosition(3, 41), matchCount(41)) }
        )
    }

    /** The keys of a code editor's row over a phone's keyboard: indent, undo and redo, and the four arrows. */
    @Test
    fun a_code_editors_keys_are_named_in_every_pack() {
        fun keys(strings: PantrixStrings) = strings.run {
            listOf(indent, undo, redo, caretLeft, caretRight, caretUp, caretDown)
        }
        assertEquals(
            listOf("Indent", "Undo", "Redo", "Move left", "Move right", "Move up", "Move down"),
            keys(PantrixStrings.English)
        )
        assertEquals(
            listOf("Girinti ekle", "Geri al", "Yinele", "Sola git", "Sağa git", "Yukarı git", "Aşağı git"),
            keys(PantrixStrings.Turkish)
        )
        assertEquals(7, keys(PantrixStrings.Arabic).toSet().size, "seven names, none twice")
        assertTrue(keys(PantrixStrings.Arabic).none { it in keys(PantrixStrings.English) }, "all written in Arabic")
    }

    /** A code editor's name, and what a screen reader says of one that a keyboard writes in. */
    @Test
    fun a_code_editor_is_named_with_its_keys_in_every_pack() {
        assertEquals(
            listOf("Code editor", "Settings. Tab indents. Press Escape, then Tab, to leave."),
            PantrixStrings.English.run { listOf(codeEditor, codeEditorKeys("Settings")) }
        )
        assertEquals(
            listOf("Kod düzenleyici", "Ayarlar. Tab girinti ekler. Çıkmak için Escape'e, sonra Tab'a basın."),
            PantrixStrings.Turkish.run { listOf(codeEditor, codeEditorKeys("Ayarlar")) }
        )
        assertTrue(PantrixStrings.Arabic.codeEditorKeys("X").startsWith("X. "), "the name first, in Arabic too")
    }

    /** What the handle between two panes is called, in every pack. */
    @Test
    fun a_pane_s_handle_is_named_in_every_pack() {
        assertEquals(
            listOf("Pane size", "Bölme boyutu", "حجم اللوحة"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.paneSize }
        )
    }

    /** What the button that fits a view's content to it is called, and where a graph's card stands, in every pack. */
    @Test
    fun a_fit_and_an_item_s_place_are_said_in_every_pack() {
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        assertEquals(listOf("Fit to view", "Görünüme sığdır", "ملاءمة للعرض"), packs.map { it.fitToView })
        assertEquals(listOf("2 of 4", "4 öğeden 2.", "٢ من ٤"), packs.map { it.itemPosition(2, 4) })
    }

    /** What a screen reader calls a status bar that has no name of its own, in every pack. */
    @Test
    fun a_status_bar_is_named_in_every_pack() {
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        assertEquals(listOf("Status", "Durum", "الحالة"), packs.map { it.statusBar })
    }

    /** What a comparison of two texts says of its lines and its changes, in every pack, with its numbers in place. */
    @Test
    fun a_comparison_is_said_in_every_pack() {
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        assertEquals(listOf("Removed, line 4", "Çıkan, satır 4", "محذوف، السطر ٤"), packs.map { it.diffRemoved(4) })
        assertEquals(listOf("Added, line 7", "Eklenen, satır 7", "مضاف، السطر ٧"), packs.map { it.diffAdded(7) })
        assertEquals(
            listOf("Unchanged lines: 42", "Değişmeyen satır: 42", "أسطر دون تغيير: ٤٢"),
            packs.map { it.diffUnchangedLines(42) }
        )
        assertEquals(
            listOf("Added: 12, removed: 4", "Eklenen: 12, çıkan: 4", "المضاف: ١٢، المحذوف: ٤"),
            packs.map { it.diffSummary(added = 12, removed = 4) }
        )
        assertEquals(listOf("No changes", "Değişiklik yok", "لا تغييرات"), packs.map { it.diffNoChanges })
        assertEquals(listOf("Change", "Değişiklik", "تغيير"), packs.map { it.diffChange })
    }

    /** A day with its month's full name and no weekday, in every pack, its numbers in the pack's digits. */
    @Test
    fun a_full_date_is_written_in_every_pack() {
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        assertEquals(
            listOf("October 28, 2026", "28 Ekim 2026", "٢٨ أكتوبر ٢٠٢٦"),
            packs.map { it.fullDate(day = 28, month = 10, year = 2026) }
        )
    }

    /** Names joined as each language joins them, from none to many. */
    @Test
    fun names_are_joined_as_each_pack_s_language_joins_them() {
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        assertEquals(listOf("", "", ""), packs.map { it.list(emptyList()) })
        assertEquals(listOf("a", "a", "a"), packs.map { it.list(listOf("a")) })
        assertEquals(
            listOf("createdAt and eta", "createdAt ve eta", "createdAt وeta"),
            packs.map {
                it.list(listOf("createdAt", "eta"))
            }
        )
        assertEquals(listOf("a, b, and c", "a, b ve c", "a، b، وc"), packs.map { it.list(listOf("a", "b", "c")) })
    }

    /** What a field that may stay empty writes after its label, in every pack. */
    @Test
    fun a_field_that_may_stay_empty_is_told_in_every_pack() {
        assertEquals(
            listOf("Optional", "İsteğe bağlı", "اختياري"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.optional }
        )
    }

    /** What the button that leaves something without doing it is called, in every pack. */
    @Test
    fun leaving_without_doing_is_told_in_every_pack() {
        assertEquals(
            listOf("Cancel", "Vazgeç", "إلغاء"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.cancel }
        )
    }

    /** What stands before a quantity below nought, in every pack: Arabic's is kept beside its digits by a mark. */
    @Test
    fun a_minus_is_told_in_every_pack() {
        assertEquals(
            listOf("-", "-", "\u061C-"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.minusSign }
        )
        assertEquals("−5", PantrixStrings.English.copy { minusSign = "−" }.decimal(-5))
    }

    /** The space bar, the one key with no name on it, is called what each language calls it. */
    @Test
    fun the_space_bar_is_called_what_each_language_calls_it() {
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        assertEquals(listOf("Space", "Boşluk", "مسافة"), packs.map { it.spaceKey })
    }

    /**
     * What joins what a chart says: a name to what it comes to, a value to the one a range goes on to, and a sentence
     * to the next. Arabic lists its names with its own comma.
     */
    @Test
    fun what_is_said_is_joined_as_each_language_joins_it() {
        listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).forEach { strings ->
            assertEquals("Mar: 237", strings.named("Mar", "237"))
            assertEquals("200 \u2013 300", strings.valueRange("200", "300"))
            assertEquals(". ", strings.sentenceSeparator)
        }
        assertEquals("،\u0020", PantrixStrings.Arabic.listSeparator)
        // French sets its colon apart from the name before it, and a range can be said in a word.
        val french = PantrixStrings.English.copy {
            namedTemplate = "{label}\u00A0: {value}"
            valueRangeTemplate = "{first} à {last}"
        }
        assertEquals("Mars\u00A0: 200 à 300", french.named("Mars", french.valueRange("200", "300")))
        listOf<PantrixStrings.Words.() -> Unit>(
            { namedTemplate = "{label}:" },
            { namedTemplate = "{value}" },
            { valueRangeTemplate = "{first} –" },
            { valueRangeTemplate = "– {last}" }
        ).forEach { change -> assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy(change) } }
    }

    /** What a screen reader hears of a tab whose changes are not saved, in every pack. */
    @Test
    fun an_unsaved_tab_is_told_in_every_pack() {
        assertEquals(
            listOf("Unsaved", "Kaydedilmedi", "غير محفوظ"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.unsaved }
        )
    }

    /** What a list says while the search the app asked for has not answered, in every pack. */
    @Test
    fun a_search_that_has_not_answered_is_told_in_every_pack() {
        assertEquals(
            listOf("Searching", "Aranıyor", "جارٍ البحث"),
            listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic).map { it.searching }
        )
    }

    /** Names of which one is meant, joined with each language's "or", and a list that counts the names it leaves. */
    @Test
    fun names_are_joined_with_or_and_a_list_counts_the_names_it_does_not_say() {
        val packs = listOf(PantrixStrings.English, PantrixStrings.Turkish, PantrixStrings.Arabic)
        val or = ListConjunction.Or
        assertEquals(listOf("a", "a", "a"), packs.map { it.list(listOf("a"), or) })
        assertEquals(
            listOf("a string or null", "a string veya null", "a string أو null"),
            packs.map { it.list(listOf("a string", "null"), or) }
        )
        assertEquals(listOf("a, b, or c", "a, b veya c", "a، b أو c"), packs.map { it.list(listOf("a", "b", "c"), or) })
        assertEquals(
            listOf("a, b, and 3 more", "a, b ve 3 tane daha", "a، b، و٣ أخرى"),
            packs.map { it.listWithMore(listOf("a", "b"), more = 3) }
        )
        assertEquals(
            listOf("a or 12 more", "a veya 12 tane daha", "a أو ١٢ أخرى"),
            packs.map {
                it.listWithMore(listOf("a"), more = 12, conjunction = or)
            }
        )
        assertEquals(listOf("a and b", "a ve b", "a وb"), packs.map { it.listWithMore(listOf("a", "b"), more = 0) })
    }

    /**
     * A pack that names no field is English, and one that names a few is English for the rest: an app's own pack
     * goes on compiling when a component brings a new field.
     */
    @Test
    fun a_field_a_pack_leaves_out_is_said_in_english() {
        assertEquals(PantrixStrings.English, PantrixStrings.English.copy {})
        val german = PantrixStrings.English.copy {
            loading = "Laden"
            close = "Schließen"
        }
        assertEquals("Laden" to "Schließen", german.loading to german.close)
        assertEquals("Items: 3", german.itemCount(3))
        assertEquals("Öğe sayısı: 3", PantrixStrings.Turkish.copy { loading = "Bekleyin" }.itemCount(3))
    }

    /** Two packs of the same words are one, however they were made, and a copy leaves what it was made of as it is. */
    @Test
    fun a_pack_is_its_words() {
        val once = PantrixStrings.English.copy { close = "Shut" }
        val again = PantrixStrings.Turkish.copy { close = "Shut" }
        assertEquals(once, PantrixStrings.English.copy { close = "Shut" })
        assertEquals(once.hashCode(), PantrixStrings.English.copy { close = "Shut" }.hashCode())
        assertNotEquals(once, again)
        assertNotEquals(once, PantrixStrings.English)
        assertEquals("Close", PantrixStrings.English.close)
    }

    /** The words of a pack are set in its copy alone: kept and set later, they would change a pack that is in use. */
    @Test
    fun a_pack_cannot_be_changed_once_it_is_made() {
        lateinit var kept: PantrixStrings.Words
        val pack = PantrixStrings.English.copy {
            kept = this
            close = "Shut"
        }
        assertFailsWith<IllegalStateException> { kept.close = "Open" }
        assertEquals("Shut", pack.close)
    }

    /**
     * The built-in packs leave nothing out: a field that reads the same in Turkish or in Arabic as in English was
     * forgotten there, and would be said in English without a word of warning.
     */
    @Test
    fun the_built_in_packs_have_words_of_their_own_for_every_field() {
        val english = fieldsOf(PantrixStrings.English)
        assertEquals(FIELDS, english.size, "the fields of a pack: ${english.keys}")
        // A file's size above its bytes Turkish writes in the units English does: 1,2 KB.
        val sizes = setOf("kilobytesTemplate", "megabytesTemplate", "gigabytesTemplate")
        listOf("Turkish" to PantrixStrings.Turkish, "Arabic" to PantrixStrings.Arabic).forEach { (name, pack) ->
            // Its digits and its minus are no words: Turkish writes its numbers with those English does. And a month
            // stands before its year in all three, by either of its names.
            val years = setOf("monthYearTemplate", "longMonthYearTemplate")
            // Arabic writes the half of the day after the time, as English does.
            val clocks = setOf("twelveHourTemplate")
            // A colon after a name, a dash between two values and a full stop between two sentences are all three's.
            val marks = setOf("namedTemplate", "valueRangeTemplate", "sentenceSeparator")
            // A date field's pattern writes a year as YYYY in Turkish, as English does, and a list's names stand
            // apart by the same comma.
            val patterns = setOf("yearLetters", "listSeparator", "digits", "minusSign")
            val alike = years + marks + if (pack == PantrixStrings.Turkish) sizes + patterns else clocks
            val same = fieldsOf(pack).filter { (field, words) -> english[field] == words }.keys - alike
            assertEquals(emptySet(), same, "the fields $name says in English")
        }
    }

    /**
     * A language writes its numbers in its own ten digits: English and Turkish in `0` to `9`, Arabic in its own.
     * A sign before a number is kept, a pack can be given other digits, and fewer or more than ten are refused.
     */
    @Test
    fun a_number_is_written_in_the_digits_of_its_language() {
        assertEquals("1204", PantrixStrings.English.number(1204))
        assertEquals("1204", PantrixStrings.Turkish.number(1204))
        assertEquals("١٢٠٤", PantrixStrings.Arabic.number(1204))
        assertEquals("٠ ٣٥٦٧٨٩", PantrixStrings.Arabic.run { "${number(0)} ${number(356789)}" })
        assertEquals("-١٢", PantrixStrings.Arabic.number(-12))
        assertEquals("-12", PantrixStrings.English.number(-12))
        val western = PantrixStrings.Arabic.copy { digits = PantrixStrings.English.digits }
        assertEquals("الصفحة 3 من 10", western.pageOf(page = 3, count = 10))
        val own = PantrixStrings.English.copy { digits = "abcdefghij" }
        assertEquals("Page dae", own.page(304))
        listOf("012345678", "0123456789a", "").forEach { given ->
            val refused = assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { digits = given } }
            assertTrue(given in refused.message.orEmpty(), "the refusal names the digits: ${refused.message}")
        }
    }

    /**
     * A date field's errors put the pattern and the days where their templates say, in each language; a template that
     * leaves out where one goes is refused.
     */
    @Test
    fun a_date_field_s_errors_say_the_pattern_and_the_days() {
        assertEquals("Enter the date as MM/DD/YYYY", PantrixStrings.English.dateFormat("MM/DD/YYYY"))
        assertEquals("Tarih GG.AA.YYYY biçiminde olmalı", PantrixStrings.Turkish.dateFormat("GG.AA.YYYY"))
        assertEquals("Choose a day from Oct 1 to Oct 31", PantrixStrings.English.dateBetween("Oct 1", "Oct 31"))
        assertEquals("1 Eki ile 31 Eki arasında bir gün seçin", PantrixStrings.Turkish.dateBetween("1 Eki", "31 Eki"))
        assertEquals("Choose Oct 1 or a later day", PantrixStrings.English.dateFrom("Oct 1"))
        assertEquals("31 Eki ya da öncesinde bir gün seçin", PantrixStrings.Turkish.dateUntil("31 Eki"))
        assertEquals("اختر يومًا من ١ إلى ٢", PantrixStrings.Arabic.dateBetween("١", "٢"))
        assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { dateFormatTemplate = "Wrong" } }
        assertFailsWith<IllegalArgumentException> {
            PantrixStrings.English.copy { dateBetweenTemplate = "From {start}" }
        }
        assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { dateFromTemplate = "Later" } }
        assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { dateUntilTemplate = "Earlier" } }
    }

    /** A time field's errors say the pattern, and the first and the last time, where each goes. */
    @Test
    fun a_time_field_s_errors_say_the_pattern_and_the_times() {
        assertEquals("Enter the time as HH:MM", PantrixStrings.English.timeFormat("HH:MM"))
        assertEquals("Saat SS:DD biçiminde olmalı", PantrixStrings.Turkish.timeFormat("SS:DD"))
        assertEquals("Choose a time from 09:00 to 18:00", PantrixStrings.English.timeBetween("09:00", "18:00"))
        assertEquals("09:00 ile 18:00 arasında bir saat seçin", PantrixStrings.Turkish.timeBetween("09:00", "18:00"))
        assertEquals("Choose 09:00 or a later time", PantrixStrings.English.timeFrom("09:00"))
        assertEquals("18:00 ya da öncesinde bir saat seçin", PantrixStrings.Turkish.timeUntil("18:00"))
        assertEquals("اختر وقتًا من ١ إلى ٢", PantrixStrings.Arabic.timeBetween("١", "٢"))
        assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { timeFormatTemplate = "Wrong" } }
        assertFailsWith<IllegalArgumentException> {
            PantrixStrings.English.copy { timeBetweenTemplate = "From {start}" }
        }
        assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { timeFromTemplate = "Later" } }
        assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { timeUntilTemplate = "Earlier" } }
    }

    /** What a pack says with its digits written as English writes them: a test looks for a number by those. */
    private fun String.inWesternDigits(): String = map { sign ->
        val place = PantrixStrings.Arabic.digits.indexOf(sign)
        if (place < 0) sign else '0' + place
    }.joinToString("")

    /** A pack's fields by their names, read from what it prints. */
    private fun fieldsOf(pack: PantrixStrings): Map<String, String> = pack.toString()
        .removePrefix("PantrixStrings(")
        .removeSuffix(")")
        .split(Regex(", (?=[a-zA-Z][a-zA-Z0-9]*=)"))
        .associate { it.substringBefore('=') to it.substringAfter('=') }

    @Test
    fun a_language_without_a_pack_falls_back_to_english() {
        assertEquals(PantrixStrings.English, PantrixStrings.forLocale(PantrixLocale.forLanguageTag("de")))
        assertEquals(PantrixStrings.Turkish, PantrixStrings.forLocale(PantrixLocale.Turkish))
    }
}
