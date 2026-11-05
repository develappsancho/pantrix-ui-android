package com.pantrixui.android.plugins.size

import java.util.Locale

/**
 * The size budget's arithmetic and its words, apart from Gradle so that they can be tested.
 *
 * A budget is bytes, because an archive's length is. Kilobytes are for the people reading the messages: a budget
 * rounded to them would let a module grow by most of a kilobyte past it unnoticed.
 */
internal object BundleSize {
    /** The file beside a module's build file that holds its budget. Committed, like the ABI dump. */
    const val FILE_NAME: String = "size-budget.txt"

    /** Ten percent, so ordinary growth passes and a jump does not. */
    const val HEADROOM: Double = 1.1

    /** The budget a module of [size] bytes is given: its size, and [headroom] above it. */
    fun budgetFor(
        size: Long,
        headroom: Double
    ): Long = (size * headroom).toLong()

    /** The budget in a file's text: its first line that is neither blank nor a comment, or null. */
    fun readBudget(text: String): Long? = text.lineSequence()
        .map(String::trim)
        .firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
        ?.toLongOrNull()

    /** A budget file: what it holds, what wrote it, and the number. */
    fun budgetFile(
        module: String,
        allowed: Long,
        headroom: Double
    ): String = buildString {
        appendLine("# The most this module's release AAR may weigh, in bytes.")
        appendLine("# Written by ./gradlew $module:updateBundleSize: the current size and ${percent(headroom)} percent more.")
        appendLine("# Growing past it is a decision, so it arrives as a diff the owner approves.")
        appendLine(allowed)
    }

    fun missing(
        module: String,
        file: String
    ): String = "$module has no size budget. Run ./gradlew $module:updateBundleSize and commit $file."

    fun unreadable(
        module: String,
        file: String
    ): String = "$file holds no budget: its first line that is not a comment is to be a number of bytes. Run " +
        "./gradlew $module:updateBundleSize to write one."

    fun outgrown(
        module: String,
        actual: Long,
        allowed: Long,
        file: String
    ): String = "$module grew to ${kb(actual)}, past its ${kb(allowed)} budget by ${amount(actual - allowed)}. If " +
        "that is meant, run ./gradlew $module:updateBundleSize and commit the new $file."

    fun within(
        module: String,
        actual: Long,
        allowed: Long
    ): String = "$module: ${kb(actual)} of ${kb(allowed)}"

    fun recorded(
        module: String,
        allowed: Long
    ): String = "$module: budget set to ${kb(allowed)}"

    /** Kilobytes to one place, which is about a hundred bytes: how far over is said in bytes below a kilobyte. */
    fun kb(bytes: Long): String = String.format(Locale.ROOT, "%.1f KB", bytes / BYTES_PER_KB)

    /** An overrun: in bytes while it is under a kilobyte, where the sizes either side would round alike. */
    fun amount(bytes: Long): String = if (bytes < BYTES_PER_KB) "$bytes bytes" else kb(bytes)

    private fun percent(headroom: Double): Long = Math.round((headroom - 1) * HUNDRED)

    private const val BYTES_PER_KB = 1024.0
    private const val HUNDRED = 100
}
