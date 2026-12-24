package com.pantrixui.android.plugins.release

/**
 * What a change of the library's version does to the text of the repository's files, and what a release says of itself.
 * Each function takes a file's text and gives the new one; [ChangeVersionTask] and [ReleaseNotesTask] read and write.
 */
internal object ReleaseText {
    /** Whether [version] is one being built rather than one released. */
    fun isSnapshot(version: String): Boolean = version.endsWith("-SNAPSHOT")

    /** The version `version.properties` holds, or null where it names none. */
    fun versionIn(properties: String): String? = VERSION_LINE.find(properties)?.groupValues?.get(1)

    /** `version.properties` with [to] as its version. */
    fun properties(
        text: String,
        to: String
    ): String = VERSION_LINE.replace(text) { "version=$to" }

    /**
     * A document whose blocks of code take the library, with [to] in the place of [from] wherever it names an artifact
     * of the library, `com.pantrixui.android:components:1.0.0`. Another library's version that happens to be the same
     * is left as it is.
     */
    fun coordinates(
        text: String,
        from: String,
        to: String
    ): String = Regex("""(com\.pantrixui\.android:[a-z0-9-]+:)${Regex.escape(from)}(?![\w.-])""")
        .replace(text) { it.groupValues[1] + to }

    /**
     * A changelog whose part headed [unreleased] is the release [version] of the day [date].
     *
     * @throws IllegalArgumentException where it has no such part, or one of [version] already.
     */
    fun released(
        changelog: String,
        unreleased: String,
        version: String,
        date: String
    ): String {
        require(partOf(changelog, version) == null) { "it has a part headed $version already" }
        val head = "## [$unreleased]"
        require(changelog.lineSequence().count { it == head } == 1) { "it has no part headed `$head`" }
        return changelog.replaceFirst("$head\n", "## [$version] - $date\n")
    }

    /** A changelog with an empty part headed [unreleased] over its releases, or as it is where it has one. */
    fun reopened(
        changelog: String,
        unreleased: String
    ): String {
        val head = "## [$unreleased]"
        if (changelog.lineSequence().any { it == head }) return changelog
        val first = changelog.indexOf("\n## [")
        require(first >= 0) { "it has no release" }
        return changelog.substring(0, first + 1) + "$head\n\n" + changelog.substring(first + 1)
    }

    /** What [changelog] says under the head of [version], without the head, or null where it has no such part. */
    fun partOf(
        changelog: String,
        version: String
    ): String? {
        val lines = changelog.lines()
        val start = lines.indexOfFirst { it.startsWith("## [$version]") }
        if (start < 0) return null
        return lines.drop(start + 1).takeWhile { !it.startsWith("## [") }.joinToString("\n").trim()
    }

    /**
     * [part] of a changelog as it is read outside the repository: a link to a file of it, `./CONTRIBUTING.md`, leads
     * to the file at [at], the address of the repository's files as they were at the release.
     */
    fun ledTo(
        part: String,
        at: String
    ): String = part.replace("](./", "]($at/")

    private val VERSION_LINE = Regex("""^version=(\S+)$""", RegexOption.MULTILINE)
}
