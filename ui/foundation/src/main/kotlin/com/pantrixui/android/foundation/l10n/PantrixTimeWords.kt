package com.pantrixui.android.foundation.l10n

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.date.PantrixTimeUnit

/**
 * The phrases that count time: "Last 15 minutes", "~ 2 hours ago", "in 3 days".
 *
 * A function for each phrase rather than a template: languages put the number, the unit and the direction in orders of
 * their own, a noun's form follows the number by each language's rules of plurals, and Arabic says two of something by
 * a dual that takes no number. Each function writes its number in the language's own digits.
 *
 * [English], [Turkish] and [Arabic] come with their packs. A pack given other digits, as
 * `PantrixStrings.Arabic.copy { digits = PantrixStrings.English.digits }`, counts time in those. An app with words of
 * its own, or a fourth language, writes one and gives it with its strings:
 * `PantrixStrings.English.copy { timeWords = MyTimeWords }`; its numbers stay in the digits it writes them in. An
 * amount is a count of units and never less than nought; the phrase says which way it goes.
 */
@Immutable
public interface PantrixTimeWords {
    /** "now" inside a phrase: the end of "~ 15 minutes ago to now". */
    public val now: String

    /**
     * The unit alone, in the form that goes with [count]: "minutes" beside a 15, in a choice of units.
     *
     * @param unit the unit of time named.
     */
    public fun unit(
        unit: PantrixTimeUnit,
        count: Int
    ): String

    /**
     * The unit and "ago" beside a number: "minutes ago".
     *
     * @param unit the unit of time named.
     * @param count the number the unit stands beside, which picks its form: "minute" beside a 1, "minutes" beside a 15.
     */
    public fun unitAgo(
        unit: PantrixTimeUnit,
        count: Int
    ): String

    /**
     * The unit and "from now" beside a number: "minutes from now".
     *
     * @param unit the unit of time named.
     * @param count the number the unit stands beside, which picks its form: "minute" beside a 1, "minutes" beside a 15.
     */
    public fun unitFromNow(
        unit: PantrixTimeUnit,
        count: Int
    ): String

    /**
     * A range that ends now: "Last 15 minutes".
     *
     * @param amount how many of [unit] the range runs back from now: the 15 of "Last 15 minutes".
     * @param unit the unit the range is counted in.
     */
    public fun last(
        amount: Int,
        unit: PantrixTimeUnit
    ): String

    /**
     * A range that starts now: "Next 15 minutes".
     *
     * @param amount how many of [unit] the range runs on from now: the 15 of "Next 15 minutes".
     * @param unit the unit the range is counted in.
     */
    public fun next(
        amount: Int,
        unit: PantrixTimeUnit
    ): String

    /**
     * A moment before now: "15 minutes ago", or "~ 2 hours ago" where [approximate].
     *
     * @param amount how many of [unit] the moment lies before now.
     * @param unit the unit the moment is counted in.
     */
    public fun ago(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String

    /**
     * A moment after now: "in 15 minutes", or "~ in 2 hours" where [approximate].
     *
     * @param amount how many of [unit] the moment lies after now.
     * @param unit the unit the moment is counted in.
     */
    public fun fromNow(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String

    /**
     * The switch that rounds a moment: "Round to the minute".
     *
     * @param unit the unit a moment is rounded to: "minute" in "Round to the minute".
     */
    public fun roundTo(unit: PantrixTimeUnit): String

    /** A [phrase] whose ends were rounded to [unit]: "Last 15 minutes, rounded to the minute". */
    public fun roundedTo(
        phrase: String,
        unit: PantrixTimeUnit
    ): String

    /**
     * Two ends of a range, each already in words: "~ 15 minutes ago to now".
     *
     * @param start the range's start, already in words: "~ 15 minutes ago".
     * @param end the range's end, already in words: "now".
     */
    public fun range(
        start: String,
        end: String
    ): String

    /** The words of the languages Pantrix has packs for. */
    public companion object {
        /** A noun takes an s unless the count is one: "1 minute", "0 minutes", "15 minutes". */
        public val English: PantrixTimeWords = EnglishTimeWords

        /** A noun after a number stays as it is: "15 dakika önce". */
        public val Turkish: PantrixTimeWords = TurkishTimeWords

        /**
         * One and two are said by the noun alone, "دقيقة" and "دقيقتين"; 3 to 10 take the plural, "٣ دقائق"; 11 to 99
         * the singular in the accusative, "١٥ يومًا"; and 100 and more the singular, "١٠٠ يوم". "About" is a word,
         * "حوالي", where the other languages write a tilde.
         */
        public val Arabic: PantrixTimeWords = ArabicTimeWords
    }
}

@Suppress("TooManyFunctions") // A function for each phrase the interface asks for, and the grammar's own.
private object EnglishTimeWords : PantrixTimeWords {
    override val now: String = "now"

    override fun unit(
        unit: PantrixTimeUnit,
        count: Int
    ): String = noun(unit, count)

    override fun unitAgo(
        unit: PantrixTimeUnit,
        count: Int
    ): String = "${noun(unit, count)} ago"

    override fun unitFromNow(
        unit: PantrixTimeUnit,
        count: Int
    ): String = "${noun(unit, count)} from now"

    override fun last(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = "Last ${counted(amount, unit)}"

    override fun next(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = "Next ${counted(amount, unit)}"

    override fun ago(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = "${tilde(approximate)}${counted(amount, unit)} ago"

    override fun fromNow(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = "${tilde(approximate)}in ${counted(amount, unit)}"

    override fun roundTo(unit: PantrixTimeUnit): String = "Round to the ${singular(unit)}"

    override fun roundedTo(
        phrase: String,
        unit: PantrixTimeUnit
    ): String = "$phrase, rounded to the ${singular(unit)}"

    override fun range(
        start: String,
        end: String
    ): String = "$start to $end"

    override fun toString(): String = "PantrixTimeWords.English"

    private fun counted(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = "$amount ${noun(unit, amount)}"

    private fun noun(
        unit: PantrixTimeUnit,
        count: Int
    ): String = if (count == 1) singular(unit) else singular(unit) + "s"

    private fun singular(unit: PantrixTimeUnit): String = when (unit) {
        PantrixTimeUnit.Seconds -> "second"
        PantrixTimeUnit.Minutes -> "minute"
        PantrixTimeUnit.Hours -> "hour"
        PantrixTimeUnit.Days -> "day"
        PantrixTimeUnit.Weeks -> "week"
        PantrixTimeUnit.Months -> "month"
        PantrixTimeUnit.Years -> "year"
    }
}

@Suppress("TooManyFunctions") // A function for each phrase the interface asks for, and the grammar's own.
private object TurkishTimeWords : PantrixTimeWords {
    override val now: String = "şimdi"

    override fun unit(
        unit: PantrixTimeUnit,
        count: Int
    ): String = noun(unit).bare

    override fun unitAgo(
        unit: PantrixTimeUnit,
        count: Int
    ): String = "${noun(unit).bare} önce"

    override fun unitFromNow(
        unit: PantrixTimeUnit,
        count: Int
    ): String = "${noun(unit).bare} sonra"

    override fun last(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = "Son $amount ${noun(unit).bare}"

    override fun next(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = "Önümüzdeki $amount ${noun(unit).bare}"

    override fun ago(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = "${tilde(approximate)}$amount ${noun(unit).bare} önce"

    override fun fromNow(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = "${tilde(approximate)}$amount ${noun(unit).bare} sonra"

    override fun roundTo(unit: PantrixTimeUnit): String = noun(unit).roundTo

    override fun roundedTo(
        phrase: String,
        unit: PantrixTimeUnit
    ): String = "$phrase, ${noun(unit).dative} yuvarlanmış"

    override fun range(
        start: String,
        end: String
    ): String = "$start – $end"

    override fun toString(): String = "PantrixTimeWords.Turkish"

    /**
     * A noun, and the forms the phrases ask of it, written out rather than made by rule: `saat` takes front vowels
     * against vowel harmony, `saate`.
     */
    private class Noun(
        val bare: String,
        val dative: String,
        val roundTo: String
    )

    private val SECOND = Noun("saniye", "saniyeye", "Saniyeye yuvarla")
    private val MINUTE = Noun("dakika", "dakikaya", "Dakikaya yuvarla")
    private val HOUR = Noun("saat", "saate", "Saate yuvarla")
    private val DAY = Noun("gün", "güne", "Güne yuvarla")
    private val WEEK = Noun("hafta", "haftaya", "Haftaya yuvarla")
    private val MONTH = Noun("ay", "aya", "Aya yuvarla")
    private val YEAR = Noun("yıl", "yıla", "Yıla yuvarla")

    private fun noun(unit: PantrixTimeUnit): Noun = when (unit) {
        PantrixTimeUnit.Seconds -> SECOND
        PantrixTimeUnit.Minutes -> MINUTE
        PantrixTimeUnit.Hours -> HOUR
        PantrixTimeUnit.Days -> DAY
        PantrixTimeUnit.Weeks -> WEEK
        PantrixTimeUnit.Months -> MONTH
        PantrixTimeUnit.Years -> YEAR
    }
}

@Suppress("TooManyFunctions") // A function for each phrase the interface asks for, and the grammar's own.
private object ArabicTimeWords : PantrixTimeWords {
    override val now: String = "الآن"

    override fun unit(
        unit: PantrixTimeUnit,
        count: Int
    ): String = noun(unit).alone(count)

    override fun unitAgo(
        unit: PantrixTimeUnit,
        count: Int
    ): String = "${noun(unit).alone(count)} قبل الآن"

    override fun unitFromNow(
        unit: PantrixTimeUnit,
        count: Int
    ): String = "${noun(unit).alone(count)} من الآن"

    override fun last(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = "آخر ${noun(unit).counted(amount)}"

    override fun next(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = noun(unit).next(amount)

    override fun ago(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = "قبل ${about(approximate)}${noun(unit).counted(amount)}"

    override fun fromNow(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = "بعد ${about(approximate)}${noun(unit).counted(amount)}"

    override fun roundTo(unit: PantrixTimeUnit): String = "التقريب إلى ${noun(unit).definite}"

    override fun roundedTo(
        phrase: String,
        unit: PantrixTimeUnit
    ): String = "$phrase، مقرّبًا إلى ${noun(unit).definite}"

    override fun range(
        start: String,
        end: String
    ): String = "من $start إلى $end"

    override fun toString(): String = "PantrixTimeWords.Arabic"

    private fun about(approximate: Boolean): String = if (approximate) "حوالي " else ""

    /**
     * A noun in each form a count asks for: [twoAfter] is the dual after a preposition or "آخر", [twoAlone] the dual
     * on its own; [many] is the accusative singular 11 to 99 take, [other] the singular 100 and more take.
     */
    private class Noun(
        val one: String,
        val twoAlone: String,
        val twoAfter: String,
        val few: String,
        val many: String,
        val other: String,
        val definite: String,
        val feminine: Boolean
    ) {
        /** After a preposition or "آخر": the noun alone for one and two, and the number first for the rest. */
        fun counted(amount: Int): String = when (arabicPlural(amount)) {
            ArabicPlural.One -> one
            ArabicPlural.Two -> twoAfter
            ArabicPlural.Few -> "${arabic(amount)} $few"
            ArabicPlural.Many -> "${arabic(amount)} $many"
            ArabicPlural.Zero, ArabicPlural.Other -> "${arabic(amount)} $other"
        }

        /** The form beside a number the reader typed, on its own. */
        fun alone(count: Int): String = when (arabicPlural(count)) {
            ArabicPlural.One -> one
            ArabicPlural.Two -> twoAlone
            ArabicPlural.Few -> few
            ArabicPlural.Many -> many
            ArabicPlural.Zero, ArabicPlural.Other -> other
        }

        /** "The coming …": definite, with an adjective that agrees with the noun, or with a plural of things. */
        fun next(amount: Int): String = when (arabicPlural(amount)) {
            ArabicPlural.One -> "$definite ${if (feminine) "القادمة" else "القادم"}"
            ArabicPlural.Two -> "ال$twoAfter ${if (feminine) "القادمتين" else "القادمين"}"
            ArabicPlural.Few -> "الـ${arabic(amount)} $few القادمة"
            ArabicPlural.Many -> "الـ${arabic(amount)} $many القادمة"
            ArabicPlural.Zero, ArabicPlural.Other -> "الـ${arabic(amount)} $other القادمة"
        }
    }

    private val SECOND = Noun("ثانية", "ثانيتان", "ثانيتين", "ثوانٍ", "ثانية", "ثانية", "الثانية", feminine = true)
    private val MINUTE = Noun("دقيقة", "دقيقتان", "دقيقتين", "دقائق", "دقيقة", "دقيقة", "الدقيقة", feminine = true)
    private val HOUR = Noun("ساعة", "ساعتان", "ساعتين", "ساعات", "ساعة", "ساعة", "الساعة", feminine = true)
    private val DAY = Noun("يوم", "يومان", "يومين", "أيام", "يومًا", "يوم", "اليوم", feminine = false)
    private val WEEK = Noun("أسبوع", "أسبوعان", "أسبوعين", "أسابيع", "أسبوعًا", "أسبوع", "الأسبوع", feminine = false)
    private val MONTH = Noun("شهر", "شهران", "شهرين", "أشهر", "شهرًا", "شهر", "الشهر", feminine = false)
    private val YEAR = Noun("سنة", "سنتان", "سنتين", "سنوات", "سنة", "سنة", "السنة", feminine = true)

    private fun noun(unit: PantrixTimeUnit): Noun = when (unit) {
        PantrixTimeUnit.Seconds -> SECOND
        PantrixTimeUnit.Minutes -> MINUTE
        PantrixTimeUnit.Hours -> HOUR
        PantrixTimeUnit.Days -> DAY
        PantrixTimeUnit.Weeks -> WEEK
        PantrixTimeUnit.Months -> MONTH
        PantrixTimeUnit.Years -> YEAR
    }
}

/** The plural categories of Arabic, by the rules CLDR gives for whole numbers. */
internal enum class ArabicPlural { Zero, One, Two, Few, Many, Other }

/** Which of Arabic's forms [count] takes: 0, 1, 2, 3 to 10, 11 to 99, and the rest, the hundreds counted as 0 to 99. */
@Suppress("MagicNumber") // CLDR's own bounds.
internal fun arabicPlural(count: Int): ArabicPlural {
    val hundreds = count % 100
    return when {
        count == 0 -> ArabicPlural.Zero
        count == 1 -> ArabicPlural.One
        count == 2 -> ArabicPlural.Two
        hundreds in 3..10 -> ArabicPlural.Few
        hundreds in 11..99 -> ArabicPlural.Many
        else -> ArabicPlural.Other
    }
}

/** [number] in Arabic's own digits. */
private fun arabic(number: Int): String = number.toString().inDigits(ARABIC_DIGITS)

private fun tilde(approximate: Boolean): String = if (approximate) "~ " else ""

/**
 * These words as a pack whose digits are [digits] says them. The library's own are given back as they are where they
 * count in those digits already, and an app's always are: how it writes a number is its own to say.
 */
internal fun PantrixTimeWords.writtenIn(digits: String): PantrixTimeWords = when (this) {
    PantrixTimeWords.Arabic -> if (digits == ARABIC_DIGITS) this else TimeWordsInDigits(this, digits)

    PantrixTimeWords.English, PantrixTimeWords.Turkish ->
        if (digits == WESTERN_DIGITS) this else TimeWordsInDigits(this, digits)

    else -> this
}

/** [words] with the numbers of their phrases in [digits]. Equal where both are, as two packs of the same words are. */
private data class TimeWordsInDigits(
    private val words: PantrixTimeWords,
    private val digits: String
) : PantrixTimeWords by words {
    override fun last(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = words.last(amount, unit).inDigits(digits)

    override fun next(
        amount: Int,
        unit: PantrixTimeUnit
    ): String = words.next(amount, unit).inDigits(digits)

    override fun ago(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = words.ago(amount, unit, approximate).inDigits(digits)

    override fun fromNow(
        amount: Int,
        unit: PantrixTimeUnit,
        approximate: Boolean
    ): String = words.fromNow(amount, unit, approximate).inDigits(digits)
}

/** This with every digit in it, whatever script it is in, as [digits] writes it. */
private fun String.inDigits(digits: String): String = buildString {
    for (sign in this@inDigits) append(sign.digitToIntOrNull()?.let(digits::get) ?: sign)
}

private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"
