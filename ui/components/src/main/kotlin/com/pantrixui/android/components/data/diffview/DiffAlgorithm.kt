package com.pantrixui.android.components.data.diffview

/**
 * Which items of [before] and of [after] the shortest edit between them keeps: the longest run of items the two have
 * in common, in their order, each kept item of one standing for the kept item of the other at the same count. What
 * is not kept is taken out of [before] or put into [after].
 *
 * The edit is Myers' (1986), found by halves: where the shortest ways from the two ends meet, the two halves are
 * compared on their own, so that it needs room for no more than a few rows of the items' count however far apart the
 * two are. What the two start and end with alike is kept before anything is looked for. The items are compared as
 * numbers: [ids] gives equal items one number.
 */
internal class KeptItems(
    before: IntArray,
    after: IntArray
) {
    /** For each item of the first list, whether it is kept. */
    val before: BooleanArray = BooleanArray(before.size)

    /** For each item of the second list, whether it is kept. */
    val after: BooleanArray = BooleanArray(after.size)

    init {
        Bisection(before, after, this.before, this.after).compare(0, before.size, 0, after.size)
    }
}

/**
 * These texts as numbers, equal texts the same number, so that two lists of texts are compared a number at a time:
 * the first list's and the second's from one count.
 */
internal fun ids(
    first: List<String>,
    second: List<String>
): Pair<IntArray, IntArray> {
    val numbers = HashMap<String, Int>()
    val number = { text: String -> numbers.getOrPut(text) { numbers.size } }
    return IntArray(first.size) { number(first[it]) } to IntArray(second.size) { number(second[it]) }
}

/**
 * Myers' edit, by halves, over the items of [a] and [b] between the bounds each call is given; what it keeps it marks
 * in [keptA] and [keptB].
 */
private class Bisection(
    private val a: IntArray,
    private val b: IntArray,
    private val keptA: BooleanArray,
    private val keptB: BooleanArray
) {
    /** Compares `a[aStart until aEnd]` with `b[bStart until bEnd]`. */
    fun compare(
        aStart: Int,
        aEnd: Int,
        bStart: Int,
        bEnd: Int
    ) {
        var a0 = aStart
        var a1 = aEnd
        var b0 = bStart
        var b1 = bEnd
        while (a0 < a1 && b0 < b1 && a[a0] == b[b0]) {
            keptA[a0++] = true
            keptB[b0++] = true
        }
        while (a0 < a1 && b0 < b1 && a[a1 - 1] == b[b1 - 1]) {
            keptA[--a1] = true
            keptB[--b1] = true
        }
        // What is left of one side alone is all taken out, or all put in: nothing of it is kept.
        if (a0 == a1 || b0 == b1) return
        val split = Meeting(a, b, a0, a1, b0, b1).find() ?: return
        compare(a0, split.first, b0, split.second)
        compare(split.first, a1, split.second, b1)
    }
}

/**
 * Where the shortest ways through `a[a0 until a1]` and `b[b0 until b1]`, from their starts and from their ends, first
 * meet: a point of the shortest edit, by its place in `a` and in `b`, that cuts the two in two smaller halves.
 *
 * The ways are walked a step of the edit at a time, one more taken out or put in, along the diagonals `k = x - y`:
 * [forward] holds how far along `a` the furthest way from the start has come on each diagonal, [backward] the same
 * from the end.
 */
private class Meeting(
    private val a: IntArray,
    private val b: IntArray,
    private val a0: Int,
    private val a1: Int,
    private val b0: Int,
    private val b1: Int
) {
    private val n = a1 - a0
    private val m = b1 - b0
    private val most = (n + m + 1) / 2
    private val offset = most
    private val length = 2 * most + 2
    private val forward = IntArray(length) { -1 }.also { it[offset + 1] = 0 }
    private val backward = IntArray(length) { -1 }.also { it[offset + 1] = 0 }
    private val delta = n - m

    // Where the difference of the lengths is odd, the way from the start reaches the meeting first.
    private val front = delta % 2 != 0

    // The diagonals at either end that a way has left the ranges by, and need not be walked again.
    private var forwardStart = 0
    private var forwardEnd = 0
    private var backwardStart = 0
    private var backwardEnd = 0

    /** The meeting, or null where the two have nothing in common and all of one is taken out for all of the other. */
    fun find(): Pair<Int, Int>? {
        for (d in 0 until most) {
            val met = forwardStep(d) ?: backwardStep(d)
            if (met != null) return met
        }
        return null
    }

    /** The ways from the start one step further, and where one of them meets a way from the end. */
    private fun forwardStep(d: Int): Pair<Int, Int>? {
        var k = -d + forwardStart
        var met: Pair<Int, Int>? = null
        while (met == null && k <= d - forwardEnd) {
            val at = offset + k
            var x = furthest(forward, at, k, d)
            var y = x - k
            while (x < n && y < m && a[a0 + x] == b[b0 + y]) {
                x++
                y++
            }
            forward[at] = x
            when {
                x > n -> forwardEnd += 2
                y > m -> forwardStart += 2
                front -> met = metFromTheStart(x, y, offset + delta - k)
            }
            k += 2
        }
        return met
    }

    /** The ways from the end one step further, and where one of them meets a way from the start. */
    private fun backwardStep(d: Int): Pair<Int, Int>? {
        var k = -d + backwardStart
        var met: Pair<Int, Int>? = null
        while (met == null && k <= d - backwardEnd) {
            val at = offset + k
            var x = furthest(backward, at, k, d)
            var y = x - k
            while (x < n && y < m && a[a1 - x - 1] == b[b1 - y - 1]) {
                x++
                y++
            }
            backward[at] = x
            when {
                x > n -> backwardEnd += 2
                y > m -> backwardStart += 2
                !front -> met = metFromTheEnd(x, offset + delta - k)
            }
            k += 2
        }
        return met
    }

    /**
     * How far along `a` a way on the diagonal at [at] starts its step: from the diagonal above, one more put in, or
     * from the one below, one more taken out, whichever has come further.
     */
    private fun furthest(
        ways: IntArray,
        at: Int,
        k: Int,
        d: Int
    ): Int = if (k == -d || (k != d && ways[at - 1] < ways[at + 1])) ways[at + 1] else ways[at - 1] + 1

    /** The meeting of the way from the start at ([x], [y]) with the way from the end on the diagonal at [other]. */
    private fun metFromTheStart(
        x: Int,
        y: Int,
        other: Int
    ): Pair<Int, Int>? = if (other in 0 until length && backward[other] != -1 && x >= n - backward[other]) {
        a0 + x to b0 + y
    } else {
        null
    }

    /** The meeting of the way from the end that has come [x] along `a` with the way from the start at [other]. */
    private fun metFromTheEnd(
        x: Int,
        other: Int
    ): Pair<Int, Int>? {
        val fx = if (other in 0 until length) forward[other] else -1
        return if (fx != -1 && fx >= n - x) a0 + fx to b0 + (offset + fx - other) else null
    }
}
