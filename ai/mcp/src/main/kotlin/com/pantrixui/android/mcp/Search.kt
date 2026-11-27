package com.pantrixui.android.mcp

/**
 * A search by the words of a query, in English or in Turkish: each thing is scored by where the words stand in it, and
 * the best come first.
 *
 * A word counts once, by the best place it is found in: as a word of a text it weighs what the text weighs, and as
 * the start of one of its words, or one of its words as its own start, half of that. A thing that holds more of the
 * query's words scores more: its score is cut by the share of them it lacks, so that `a comment box with several
 * lines` finds the text area, which holds them all, before the line chart, which only holds `lines`. A part of a text
 * that holds the query's words in the query's order adds as much again for each of them: the whole query, or a
 * keyword of several words, `bottom sheet`, that the query names.
 *
 * Words are compared folded: in small letters, the Turkish ones written as the plain Latin ones, `seçici` as
 * `secici` and `İptal` as `iptal`, so that a query typed without them finds what is written with them.
 */
internal object Search {
    /** What parts the words of a text: anything but a letter, a digit, or the marks a keyword may hold, `cmd+k`. */
    private val PARTS = Regex("""[^\p{L}\p{N}+#]+""")

    /** Where a name written in camel case parts its words: `Pantrix|Snackbar|State`, `UI|State`. */
    private val HUMPS = Regex("""(?<=[\p{Ll}\p{N}])(?=\p{Lu})|(?<=\p{Lu})(?=\p{Lu}\p{Ll})""")

    /** What parts a text into the phrases a search reads whole: a list of keywords is written `toast | undo`. */
    const val PHRASES = " | "

    /**
     * The words of [text], folded: a name written in camel case both whole and by its words, so that `snackbar state`
     * finds `PantrixSnackbarState`.
     */
    fun wordsOf(text: String): List<String> = text.split(PARTS).filter { it.isNotEmpty() }.flatMap { word ->
        val humps = word.split(HUMPS)
        val whole = fold(word)
        if (humps.size > 1) listOf(whole) + humps.map(::fold) else listOf(whole)
    }

    /**
     * [text] in small letters, with the letters of Turkish written as the plain Latin ones they are typed as on a
     * keyboard without them. A capital `İ` comes out as `i`, and not as the `i` with a dot over it that small letters
     * of no language make of it.
     */
    fun fold(text: String): String = buildString(text.length) {
        text.lowercase().forEach { letter ->
            when (letter) {
                COMBINING_DOT -> Unit
                'ç' -> append('c')
                'ğ' -> append('g')
                'ı' -> append('i')
                'ö' -> append('o')
                'ş' -> append('s')
                'ü' -> append('u')
                'â' -> append('a')
                'î' -> append('i')
                'û' -> append('u')
                else -> append(letter)
            }
        }
    }

    /**
     * [items] that hold a word of [query], the best first, where [texts] gives each item's texts with what a word
     * found in each weighs; of two that score alike, the one [items] has first.
     */
    fun <T> rank(
        items: List<T>,
        query: String,
        texts: (T) -> List<Pair<String, Int>>
    ): List<T> {
        val words = wordsOf(query).filterNot { it in STOP }.distinct()
        if (words.isEmpty()) return emptyList()
        return items
            .map { item -> item to scoreOf(texts(item), words) }
            .filter { (_, score) -> score > 0 }
            .sortedByDescending { (_, score) -> score }
            .map { (item, _) -> item }
    }

    private fun scoreOf(
        texts: List<Pair<String, Int>>,
        words: List<String>
    ): Int {
        val read = texts.filter { (text, _) -> text.isNotBlank() }.map { (text, weight) -> Read(text, weight) }
        val found = words.map { word -> read.maxOfOrNull { it.weightOf(word) } ?: 0 }
        val matched = found.count { it > 0 }
        if (matched == 0) return 0
        val together = read.sumOf { it.togetherOf(words) }
        return (found.sum() + together) * matched / words.size
    }

    /** A text as a search reads it: its words, and its phrases, each by its own words. */
    private class Read(
        text: String,
        val weight: Int
    ) {
        val words = wordsOf(text)
        val phrases = text.split(PHRASES).map { phrase -> wordsOf(phrase).filterNot { it in STOP } }

        /** What [word] weighs here: as a word of the text, as the start of one, or with one of them as its own start. */
        fun weightOf(word: String): Int {
            val plural = word.removeSuffix("s").takeIf { word.length > PLURAL && it != word }
            return when {
                word in words || (plural != null && plural in words) -> weight
                words.any { it.startsWith(word) } -> weight / 2
                words.any { it.length >= STEM && word.startsWith(it) } -> weight / 2
                else -> 0
            }
        }

        /**
         * What the text adds for holding [words] in their order: the whole query in one of its phrases, one of its
         * phrases of several words, a keyword, among the query's words, and a phrase that is the query itself, so
         * that `dropdown` finds the select, whose keyword it is, before the menu, whose keyword is `dropdown menu`.
         */
        fun togetherOf(words: List<String>): Int {
            val query = spaced(words)
            val whole = words.size > 1 && phrases.any { spaced(it).contains(query) }
            val named = phrases.filter { it.size > 1 && query.contains(spaced(it)) }
            val same = phrases.any { it == words }
            return (if (whole) weight * 2 else 0) + named.sumOf { weight * it.size } + (if (same) weight else 0)
        }

        /** [words] with a space before, between and after them, so that one is found only as a whole word. */
        private fun spaced(words: List<String>): String = words.joinToString(" ", prefix = " ", postfix = " ")
    }

    /**
     * Of [names], the ones [wanted] is nearest to by its letters, at most [count]: a name with a letter left out or
     * one too many, `Buton` for `Button`, which no word of a search finds.
     */
    fun nearest(
        names: List<String>,
        wanted: String,
        count: Int
    ): List<String> {
        val flat = flat(wanted)
        val most = maxOf(2, flat.length / NEAR)
        return names
            .map { it to distance(flat(it), flat) }
            .filter { (_, distance) -> distance <= most }
            .sortedBy { (_, distance) -> distance }
            .map { (name, _) -> name }
            .distinct()
            .take(count)
    }

    /** How many letters are to be added, taken away or changed to make [a] into [b]. */
    private fun distance(
        a: String,
        b: String
    ): Int {
        var before = IntArray(b.length + 1) { it }
        a.forEachIndexed { i, x ->
            val row = IntArray(b.length + 1)
            row[0] = i + 1
            b.forEachIndexed { j, y ->
                row[j + 1] = minOf(row[j] + 1, before[j + 1] + 1, before[j] + if (x == y) 0 else 1)
            }
            before = row
        }
        return before[b.length]
    }

    /** [text] with only its letters and digits, folded: `date-picker`, `Date Picker` and `DatePicker` alike. */
    fun flat(text: String): String = fold(text).filter { it.isLetterOrDigit() }

    /** What small letters make of the dot over a capital `İ`: a mark of its own, which a word has no use for. */
    private const val COMBINING_DOT = '̇'

    /** How long a word is at least for an `s` at its end to be read as a plural's: `bus` is no plural of `bu`. */
    private const val PLURAL = 3

    /**
     * How long a word of a text is at least for a query's word that starts with it to be found by it: `tarihi`,
     * `takvimden` and `bildirimler` find `tarih`, `takvim` and `bildirim`, as Turkish puts endings on its words.
     */
    private const val STEM = 5

    /** For each how many letters of a name one may be wrong, and still the name is near. */
    private const val NEAR = 4

    /** The words a query is written with that say nothing of what it looks for, in English and in Turkish, folded. */
    private val STOP = (
        "a an the of to in on for and or with is it by at as that this from how i my me want need use " +
            "bir ve ile icin bu su o de da mi mu ne nasil gibi olan var yok en daha ya veya her ama ben bana " +
            "benim istiyorum lazim gerek nedir"
    )
        .split(' ')
        .toSet()
}
