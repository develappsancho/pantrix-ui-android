package com.pantrixui.android.plugins.parity

import java.awt.image.BufferedImage

/**
 * The parity of a module's screenshots (docs/JETPACK_COMPOSE_LIBRARY.md, 6): each image the module records is laid
 * beside the Android image of the same scene in Pantrix UI's Compose Multiplatform library, pixel by pixel. An image
 * that differs, that the other library has not, or that is there and was never drawn here is a finding, unless the
 * module's known image differences account for it.
 */
internal object ImageParity {
    /** How [actual] differs from [expected], or null where the two are the same pixels. */
    fun compare(
        actual: BufferedImage,
        expected: BufferedImage
    ): ImageDifference? {
        if (actual.width != expected.width || actual.height != expected.height) {
            return ImageDifference.Size(actual.width, actual.height, expected.width, expected.height)
        }
        var count = 0
        var left = actual.width
        var top = actual.height
        var right = -1
        var bottom = -1
        for (y in 0 until actual.height) {
            for (x in 0 until actual.width) {
                if (actual.getRGB(x, y) != expected.getRGB(x, y)) {
                    count++
                    left = minOf(left, x)
                    top = minOf(top, y)
                    right = maxOf(right, x)
                    bottom = maxOf(bottom, y)
                }
            }
        }
        return if (count == 0) null else ImageDifference.Pixels(count, left, top, right, bottom)
    }

    /**
     * What [images] come to: each image's name with how it differs, or null where it is the other library's to the
     * pixel. The known image differences say which of the differences were decided on, and which of them are stale.
     */
    fun report(
        images: Map<String, ImageDifference?>,
        known: KnownImageDifferences
    ): ImageParityReport {
        val differing = images.filterValues { it != null }.mapValues { it.value!! }
        val unknown = differing.filterKeys { name -> !known.covers(name) }
        val stale = known.entries.filter { entry -> differing.keys.none(entry::covers) }
        return ImageParityReport(
            same = images.count { it.value == null },
            known = differing.filterKeys(known::covers),
            unknown = unknown,
            stale = stale
        )
    }
}

/** How a module's image differs from the other library's of the same scene. */
internal sealed interface ImageDifference {
    /** The difference in a line of the report. */
    val text: String

    /** The two images are not of one size, [width] by [height] here and [otherWidth] by [otherHeight] there. */
    data class Size(
        val width: Int,
        val height: Int,
        val otherWidth: Int,
        val otherHeight: Int
    ) : ImageDifference {
        override val text: String get() = "${width}x$height here, ${otherWidth}x$otherHeight there"
    }

    /** [count] pixels differ, all of them between [left], [top], [right] and [bottom], those included. */
    data class Pixels(
        val count: Int,
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int
    ) : ImageDifference {
        override val text: String get() = "$count pixels differ, from ($left, $top) to ($right, $bottom)"
    }

    /** The other library has no image of this scene. */
    data object Missing : ImageDifference {
        override val text: String get() = "not in the other library"
    }

    /** The other library has an image of a scene that this one has not. */
    data object NotHere : ImageDifference {
        override val text: String get() = "in the other library, and not here"
    }
}

/**
 * What a module's images came to: how many are the other library's to the pixel, the differences decided on and the
 * ones that were not, and the known differences nothing differs for any longer.
 */
internal class ImageParityReport(
    val same: Int,
    val known: Map<String, ImageDifference>,
    val unknown: Map<String, ImageDifference>,
    val stale: List<KnownImageDifference>
) {
    /** Whether the check fails: a difference nothing accounts for, or a known one that no longer is. */
    val fails: Boolean get() = unknown.isNotEmpty() || stale.isNotEmpty()

    /** The report, as `checkImageParity` writes it. */
    fun text(module: String): String = buildString {
        appendLine("Parity of $module's images with Pantrix UI's Compose Multiplatform library's")
        appendLine()
        appendLine("The same to the pixel: $same")
        section("Different, and not known", unknown.map { (name, difference) -> "$name: ${difference.text}" })
        section("Known differences that are stale", stale.map { it.line })
        section("Different, as known", known.map { (name, difference) -> "$name: ${difference.text}" })
    }

    private fun StringBuilder.section(
        title: String,
        lines: List<String>
    ) {
        if (lines.isEmpty()) return
        appendLine()
        appendLine("$title (${lines.size}):")
        lines.sorted().forEach { appendLine("  $it") }
    }
}

/**
 * A module's known image differences: each line names an image, `PantrixLink.png`, and says why after ` # `. A `*`
 * stands for any run of characters, so that one decision about a scene is one line for its two images:
 * `PantrixLink*.png # …`. A line without a reason is refused. Blank lines and lines that start with `#` are comments.
 */
internal class KnownImageDifferences(
    val entries: List<KnownImageDifference>
) {
    /** Whether one of the entries accounts for the image [name]. */
    fun covers(name: String): Boolean = entries.any { it.covers(name) }

    companion object {
        const val FILE: String = "parity/known-image-differences.txt"

        /** The entries of [text]; an entry without a reason fails with its line. */
        fun parse(text: String): KnownImageDifferences = KnownImageDifferences(
            text.lines().map(String::trim).filter { it.isNotEmpty() && !it.startsWith("#") }.map { line ->
                val reason = line.substringAfter(" # ", "").trim()
                require(reason.isNotEmpty()) { "A known image difference says why after \" # \": $line" }
                KnownImageDifference(image = line.substringBefore(" # ").trim(), line = line)
            }
        )
    }
}

/**
 * A line of [KnownImageDifferences].
 *
 * @property image the image's name, which may hold `*`, any run of characters.
 * @property line the line as the file writes it, reason and all.
 */
internal data class KnownImageDifference(
    val image: String,
    val line: String
) {
    private val pattern = Regex(image.split('*').joinToString(".*") { Regex.escape(it) })

    /** Whether it accounts for the image [name]. */
    fun covers(name: String): Boolean = pattern.matches(name)
}
