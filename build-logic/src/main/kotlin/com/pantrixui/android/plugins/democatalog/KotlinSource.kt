package com.pantrixui.android.plugins.democatalog

/**
 * A Kotlin file read as far as the sample app's catalogue needs: where its code is and where its comments and its
 * strings are, and from that its top-level declarations, each with the documentation and the annotations above it.
 *
 * It is no parser. It trusts the formatting ktlint holds every file of the repository to: a top-level declaration
 * starts in the first column, and what goes on with one is indented, starts with a closing bracket or is inside a raw
 * string, whose lines and closing quotes stand in the first column too.
 */
internal class KotlinSource(
    val path: String,
    val text: String
) {
    /** [text] with every comment and the inside of every string turned to spaces, line breaks kept. */
    val code: String

    /**
     * [text] with its comments turned to spaces and its strings left as they are: what a signature is shown from. A
     * note between two parameters is for whoever reads the source, and what a class says above a property is shown
     * beside the property, not in the middle of its constructor.
     */
    val uncommented: String

    /** Where the file's documentation comments are, in the order they are written. */
    private val docs: List<IntRange>

    /**
     * Where the file's strings are, each with its quotes, in the order they are written: the outermost ones only,
     * since a string inside another's template is a part of that one. A raw string, between three quotes, is not
     * among them.
     */
    val strings: List<IntRange>

    /** Where the file's line comments are, each from its `//` to the end of its line. */
    val lineComments: List<IntRange>

    /** Where the file's raw strings are, each with its quotes: no declaration starts inside one. */
    private val rawStrings: List<IntRange>

    init {
        val masked = Masker(text).also { it.run() }
        code = masked.code.toString()
        uncommented = masked.uncommented.toString()
        docs = masked.docs
        val byStart = masked.strings.sortedBy { it.first }
        strings = byStart.filter { one -> byStart.none { it !== one && it.first <= one.first && one.last <= it.last } }
        lineComments = masked.lineComments
        rawStrings = masked.raws
    }

    /** The package the file declares, or an empty name for the root package. */
    val packageName: String by lazy {
        Regex("""^package\s+([\w.]+)""", RegexOption.MULTILINE).find(code)?.groupValues?.get(1).orEmpty()
    }

    /** The file's top-level declarations, in the order they are written. */
    val declarations: List<Declaration> by lazy { readDeclarations() }

    /**
     * Every name the code mentions: in the code itself, and in the values its strings put in (`"$count"`,
     * `"${items.size}"`). What a string or a comment says in words is not among them: a word of a sentence that
     * happens to be spelt as a name is no call of it.
     */
    val names: Set<String> by lazy {
        val inCode = NAME.findAll(code).map { it.value }
        val inValues = strings.asSequence().flatMap { range ->
            VALUE.findAll(text.substring(range)).flatMap { value -> NAME.findAll(value.value).map { it.value } }
        }
        (inCode + inValues).toSet()
    }

    /**
     * The names that stand on their own somewhere in the code, or in a value a string puts in, in the order the code
     * comes to them: not after a dot, where a name is a member of what stands before it, and not before a `=`, where
     * it names an argument or something new. `title` is none of them in `style.title` and in `title = "…"`, whatever
     * the file imports by that name; in `title(style)` it is one.
     */
    val standing: Set<String> by lazy {
        val inCode = STANDING.findAll(code).map { it.value }
        val inValues = strings.asSequence().flatMap { range ->
            VALUE.findAll(text.substring(range)).flatMap { value -> STANDING.findAll(value.value).map { it.value } }
        }
        (inCode + inValues).toCollection(LinkedHashSet())
    }

    /**
     * What the file imports: the name its code calls each by, the last part of the full name or what stands after
     * `as`, and with it the package it is of.
     */
    val imports: Map<String, String> by lazy {
        IMPORT.findAll(code).associate { found ->
            val (full, alias) = found.destructured
            alias.ifEmpty { full.substringAfterLast('.') } to full.substringBeforeLast('.', "")
        }
    }

    /** The line [index] is on, counted from one: what an error says beside the file. */
    fun lineOf(index: Int): Int = text.take(index).count { it == '\n' } + 1

    /** The index of the bracket that closes the one at [open], or -1 where the file ends before it. */
    fun closing(open: Int): Int {
        var depth = 0
        for (index in open until code.length) {
            when (code[index]) {
                '(', '[', '{' -> {
                    depth++
                }

                ')', ']', '}' -> {
                    depth--
                    if (depth == 0) return index
                }
            }
        }
        return -1
    }

    /** The documentation comment that ends right above [start], with nothing but room between, or null. */
    fun docAbove(start: Int): String? {
        val doc = docs.lastOrNull { it.last < start } ?: return null
        return if (code.substring(doc.last + 1, start).isBlank()) text.substring(doc.first, doc.last + 1) else null
    }

    private fun readDeclarations(): List<Declaration> {
        val starts = topLevelStarts()
        val found = mutableListOf<Declaration>()
        // Annotations that stand on lines of their own belong to the declaration under them.
        var carriedStart = -1
        val carried = mutableListOf<SourceAnnotation>()
        starts.forEachIndexed { index, start ->
            val limit = starts.getOrElse(index + 1) { code.length }
            val end = start + code.substring(start, limit).trimEnd().length
            val (annotations, head) = annotationsAt(start, end)
            if (carriedStart < 0) carriedStart = start
            carried += annotations
            if (head >= end) return@forEachIndexed
            declarationAt(carriedStart, head, end, carried.toList())?.let { found += it }
            carriedStart = -1
            carried.clear()
        }
        return found
    }

    /** Where a top-level declaration, or an annotation of one, starts: the first column, outside every bracket. */
    private fun topLevelStarts(): List<Int> {
        val starts = mutableListOf<Int>()
        var depth = 0
        var lineStart = true
        code.forEachIndexed { index, char ->
            if (lineStart && depth == 0 && !char.isWhitespace() && char !in CLOSING && !inARawString(index)) {
                starts += index
            }
            when (char) {
                '(', '[', '{' -> depth++
                ')', ']', '}' -> depth--
            }
            lineStart = char == '\n'
        }
        return starts
    }

    /** Whether [index] is in a raw string, its quotes included: a line there that starts in the first column. */
    private fun inARawString(index: Int): Boolean = rawStrings.any { index in it }

    /** The annotations written from [start] on, and where what they annotate begins. */
    private fun annotationsAt(
        start: Int,
        end: Int
    ): Pair<List<SourceAnnotation>, Int> {
        val annotations = mutableListOf<SourceAnnotation>()
        var at = start
        while (at < end && code[at] == '@') {
            val name = Regex("""@([\w.:]+)""").matchAt(code, at)?.groupValues?.get(1) ?: break
            at += name.length + 1
            var arguments: String? = null
            if (at < end && code[at] == '(') {
                val close = closing(at)
                if (close < 0) break
                arguments = text.substring(at + 1, close)
                at = close + 1
            }
            annotations += SourceAnnotation(name.substringAfterLast(':').substringAfterLast('.'), arguments)
            while (at < end && code[at].isWhitespace()) at++
        }
        return annotations to at
    }

    private fun declarationAt(
        start: Int,
        head: Int,
        end: Int,
        annotations: List<SourceAnnotation>
    ): Declaration? {
        val modifiers = mutableSetOf<String>()
        var at = head
        var kind: String? = null
        while (kind == null) {
            val word = Regex("""[a-z]+""").matchAt(code, at)?.value ?: return null
            val after = at + word.length
            val next = Regex("""\s+([a-z]+)""").matchAt(code, after)?.groupValues?.get(1)
            when {
                // `fun interface` is an interface, and `fun` its modifier.
                word == "fun" && next == "interface" -> modifiers += word

                word in KINDS -> kind = word

                word in MODIFIERS -> modifiers += word

                else -> return null
            }
            at = after
            while (at < end && code[at].isWhitespace()) at++
        }
        val name = nameAt(kind, at, end) ?: return null
        // What stands before a function's or a property's name, up to its last dot, is what it is declared on. Its
        // own type parameters come first and are no part of that; the brackets of a `List<T>` it is declared on are.
        val afterTypeParameters = if (code[at] == '<') closingAngle(at) + 1 else at
        val before = code.substring(afterTypeParameters, name.second - name.first.length).trim()
        return Declaration(
            source = this,
            start = start,
            head = head,
            end = end,
            kind = kind,
            modifiers = modifiers,
            annotations = annotations,
            name = name.first,
            receiver = before.removeSuffix(".").takeIf { kind in MEMBERS && before.endsWith(".") },
            afterName = name.second
        )
    }

    /**
     * The name declared from [at] on, and where it ends. A function's and a property's is the last one before its
     * brackets or its type, past its type parameters and its receiver; a class's is the first.
     */
    private fun nameAt(
        kind: String,
        at: Int,
        end: Int
    ): Pair<String, Int>? {
        var from = at
        if (code[from] == '<') from = closingAngle(from) + 1
        if (kind !in MEMBERS) {
            val name = Regex("""\s*(\w+)""").matchAt(code, from) ?: return null
            return name.groupValues[1] to name.range.last + 1
        }
        val stops = if (kind == "fun") "(" else ":=({\n"
        var stop = from
        var angles = 0
        while (stop < end && (angles > 0 || code[stop] !in stops)) {
            if (code[stop] == '<') angles++
            if (code[stop] == '>' && code[stop - 1] != '-') angles--
            stop++
        }
        // What a property is given by, `by lazy`, is no part of its name.
        val written = code.substring(from, stop).substringBefore(" by ")
        val name = Regex("""(\w+)\s*$""").find(written) ?: return null
        return name.groupValues[1] to from + name.range.first + name.groupValues[1].length
    }

    /** The index of the `>` that closes the `<` at [open]: an arrow's is not one. */
    fun closingAngle(open: Int): Int {
        var depth = 0
        for (index in open until code.length) {
            when {
                code[index] == '<' -> {
                    depth++
                }

                code[index] == '>' && code[index - 1] != '-' -> {
                    depth--
                    if (depth == 0) return index
                }
            }
        }
        return open
    }

    companion object {
        private const val CLOSING = ")]}"
        val KINDS = setOf("fun", "val", "var", "class", "object", "interface", "typealias")

        /** Who a declaration is hidden from callers by. */
        val HIDDEN = setOf("private", "internal", "protected")

        /** The kinds whose name may stand after a receiver, and that a type has for members. */
        val MEMBERS = setOf("fun", "val", "var")

        /** The kinds that have members. */
        val TYPES = setOf("class", "object", "interface")

        /** A name, as code writes one. */
        val NAME = Regex("""[A-Za-z_]\w*""")

        /** A name no dot stands before and no single `=` after: one that is called by itself. */
        val STANDING = Regex("""(?<![\w.])[A-Za-z_]\w*\b(?!\s*=[^=])""")

        /** An import, with the name it is given after `as` where it has one. */
        val IMPORT = Regex("""^import[ \t]+([\w.]+)(?:[ \t]+as[ \t]+(\w+))?""", RegexOption.MULTILINE)

        /** A value a string puts in: `$name`, and `${…}` with at most one pair of braces inside it. */
        val VALUE = Regex("""\$\{(?:[^{}]|\{[^{}]*})*}|\$[A-Za-z_]\w*""")

        /**
         * A companion object at the first column of a type's body, up to the brace that opens it; what stands before
         * `companion`, a `private` or nothing, comes first.
         */
        val COMPANION = Regex("""^((?:\w+[ \t]+)*)companion[ \t]+object\b[^{\n]*\{""", RegexOption.MULTILINE)
        val MODIFIERS: Set<String> = (
            "public internal private protected open abstract final sealed data enum value inline annotation " +
                "suspend tailrec operator infix external override const lateinit"
        ).split(' ').toSet()
    }
}

/** An annotation as it is written: its name without its package, and what stands between its brackets. */
internal class SourceAnnotation(
    val name: String,
    val arguments: String?
)

/** One top-level declaration of a [KotlinSource]. */
internal class Declaration(
    val source: KotlinSource,
    /** Where its first annotation starts, or its first modifier where it has none. */
    val start: Int,
    /** Where its modifiers start, past its annotations. */
    val head: Int,
    val end: Int,
    val kind: String,
    val modifiers: Set<String>,
    val annotations: List<SourceAnnotation>,
    val name: String,
    /** The type an extension is declared on, as it is written, or null for a declaration that is no extension. */
    val receiver: String?,
    private val afterName: Int
) {
    private val code: String get() = source.code

    /** The documentation comment above it, as it is written, or null. */
    val doc: String? get() = source.docAbove(start)

    val line: Int get() = source.lineOf(head)

    val isPublic: Boolean get() = "private" !in modifiers && "internal" !in modifiers && "protected" !in modifiers

    fun annotation(name: String): SourceAnnotation? = annotations.firstOrNull { it.name == name }

    /** The whole of it as it is written, annotations and all, without the documentation above it. */
    val text: String get() = source.text.substring(start, end)

    /**
     * Where a class says who may call its constructor, `internal constructor`, or -1 for a constructor anyone may
     * call and for a declaration that is no class.
     */
    private val hiddenConstructor: Int by lazy {
        val modifier = constructorModifier()
        if (modifier != null && modifier.groupValues[1] in KotlinSource.HIDDEN) modifier.range.first else -1
    }

    /** Where the brackets of its parameters are: a function's, or a class's primary constructor's. Null for none. */
    private val parameterBrackets: IntRange? by lazy {
        val modifier = constructorModifier()
        val at = modifier?.range?.last?.plus(1) ?: afterTypeParameters()
        if (at < end && code[at] == '(') at..source.closing(at) else null
    }

    /** Past its name and a class's type parameters, which stand between its name and its constructor. */
    private fun afterTypeParameters(): Int {
        var at = afterName
        while (at < end && code[at].isWhitespace()) at++
        if (at < end && code[at] == '<') at = source.closingAngle(at) + 1
        while (at < end && code[at].isWhitespace()) at++
        return at
    }

    private fun constructorModifier(): MatchResult? =
        Regex("""(?:(private|internal|protected|public)\s+)?constructor\s*""").matchAt(code, afterTypeParameters())

    /**
     * The parameters between its brackets, each as it is written. Of a constructor callers cannot call, only what it
     * declares for them: its public properties.
     */
    val parameters: List<Parameter> by lazy {
        val brackets = parameterBrackets ?: return@lazy emptyList()
        splitTopLevel(brackets.first + 1, brackets.last, ',')
            .mapNotNull { Parameter.read(source, it) }
            .filter { hiddenConstructor < 0 || it.isPublicProperty }
    }

    /** Where what it declares ends and its body begins: the `{` or the `=` after its parameters, or its end. */
    private val bodyMark: Int by lazy {
        var depth = 0
        var at = parameterBrackets?.last?.plus(1) ?: afterName
        while (at < end) {
            when (code[at]) {
                '(', '[' -> depth++
                ')', ']' -> depth--
                '{', '=' -> if (depth == 0) return@lazy at
            }
            at++
        }
        end
    }

    /**
     * What it declares, without what it does: its modifiers but for `public`, its name, its parameters and its type,
     * as they are written, without the comments among them. A caller does not write `public`. A constructor callers
     * cannot call is left out with its parameters: what it holds for them is listed as the class's properties.
     */
    val signature: String
        get() = source.uncommented
            .substring(head, if (hiddenConstructor < 0) bodyMark else hiddenConstructor)
            .lines()
            .filter { it.isNotBlank() }
            .joinToString("\n") { it.trimEnd() }
            .trim()
            .removePrefix("public ")

    /**
     * What a function does, as it is written between its braces or after its `=`, moved to the first column. Null
     * for one that has no body.
     */
    val body: String?
        get() {
            if (bodyMark >= end) return null
            if (code[bodyMark] == '{') {
                return source.text.substring(bodyMark + 1, source.closing(bodyMark)).atFirstColumn()
            }
            // What stands after an `=` goes on from the declaration's own line, which starts in the first column.
            return source.text.substring(bodyMark + 1, end).afterItsMark(lineIndent = 0)
        }

    /** The entries of an enum class, each with the documentation above it. */
    val enumEntries: List<Pair<String, String?>> by lazy {
        if ("enum" !in modifiers || bodyMark >= end || code[bodyMark] != '{') return@lazy emptyList()
        val close = source.closing(bodyMark)
        val entries = mutableListOf<Pair<String, String?>>()
        var at = bodyMark + 1
        while (at < close) {
            val entry = Regex("""\s*([A-Z]\w*)""").matchAt(code, at) ?: break
            val name = entry.groupValues[1]
            val nameStart = entry.range.last + 1 - name.length
            entries += name to source.docAbove(nameStart)
            at = entry.range.last + 1
            while (at < close && code[at].isWhitespace()) at++
            // An entry's own arguments and its own body.
            if (code[at] == '(') at = source.closing(at) + 1
            while (at < close && code[at].isWhitespace()) at++
            if (code[at] == '{') at = source.closing(at) + 1
            while (at < close && code[at].isWhitespace()) at++
            if (code[at] != ',') break
            at++
        }
        entries
    }

    /**
     * What a class, an object or an interface declares between its braces for its callers: its public functions and
     * properties, and the types inside it, which are the cases of a sealed one. What it overrides is left out:
     * `equals` and `toString` say nothing of the type that its own declarations do not. Its body is read as a file
     * of its own, moved to the first column.
     */
    val members: List<Declaration> by lazy {
        inside?.declarations.orEmpty().filter { member ->
            member.isPublic && "override" !in member.modifiers && member.name != "Companion"
        }
    }

    /**
     * What its companion object declares for its callers: what is called on the type's own name, `Type.of(…)`,
     * `Type.Default`. Nothing for a type with no companion, and for one whose companion callers cannot see.
     */
    val companionMembers: List<Declaration> by lazy {
        val body = inside ?: return@lazy emptyList()
        val companion = KotlinSource.COMPANION.find(body.code) ?: return@lazy emptyList()
        if (companion.groupValues[1].split(Regex("""\s+""")).any { it in KotlinSource.HIDDEN }) return@lazy emptyList()
        val open = companion.range.last
        val within = body.text.substring(open + 1, body.closing(open))
        KotlinSource(source.path, within.atFirstColumn()).declarations.filter { member ->
            member.isPublic && "override" !in member.modifiers
        }
    }

    /** What stands between its braces, read as a file of its own, moved to the first column. Null where it has none. */
    private val inside: KotlinSource? by lazy {
        if (kind !in KotlinSource.TYPES || bodyMark >= end || code[bodyMark] != '{') return@lazy null
        KotlinSource(source.path, source.text.substring(bodyMark + 1, source.closing(bodyMark)).atFirstColumn())
    }

    /** The pieces of the code from [from] to [to] that [separator] parts outside every bracket. */
    private fun splitTopLevel(
        from: Int,
        to: Int,
        separator: Char
    ): List<IntRange> {
        val pieces = mutableListOf<IntRange>()
        var depth = 0
        var start = from
        for (index in from until to) {
            when (code[index]) {
                '(', '[', '{' -> depth++

                ')', ']', '}' -> depth--

                '<' -> if (index > 0 && (code[index - 1].isLetterOrDigit() || code[index - 1] == '>')) depth++

                '>' -> if (code[index - 1] != '-' && code[index - 1] != ' ') depth--

                separator -> if (depth == 0) {
                    pieces += start until index
                    start = index + 1
                }
            }
        }
        if (code.substring(start, to).isNotBlank()) pieces += start until to
        return pieces
    }
}

/** One parameter of a function or a constructor, as it is written, with the documentation comment above it. */
internal class Parameter(
    val name: String,
    val type: String,
    val default: String?,
    val doc: String?,
    /** Whether a constructor declares it as a property its callers can read. */
    val isPublicProperty: Boolean
) {
    companion object {
        private val LEADING = Regex(
            """^(?:(?:@[\w.]+(?:\([^)]*\))?|vararg|noinline|crossinline|public|internal|private|protected|override|""" +
                """val|var)\s+)*"""
        )

        /** The parameter written at [range] of [source], or null where what is there is not one. */
        fun read(
            source: KotlinSource,
            range: IntRange
        ): Parameter? {
            val code = source.code.substring(range.first, range.last + 1)
            val text = source.uncommented.substring(range.first, range.last + 1)
            val lead = code.length - code.trimStart().length
            // How far in the parameter's own line starts, where it has one: what a default over several lines is
            // indented from. Parameters written on one line have none, and no default over several lines either.
            val lineIndent = code.take(lead).substringAfterLast('\n', missingDelimiterValue = "").length
            val modifiers = LEADING.find(code.trimStart())?.value.orEmpty()
            val skipped = lead + modifiers.length
            val colon = code.indexOf(':', skipped)
            if (colon < 0) return null
            val equals = defaultMark(code, colon)
            val type = text.substring(colon + 1, if (equals < 0) text.length else equals)
            val words = modifiers.split(Regex("""\s+"""))
            return Parameter(
                name = text.substring(skipped, colon).trim(),
                type = type.oneLine(),
                default = if (equals < 0) null else text.substring(equals + 1).afterItsMark(lineIndent),
                // A class may say what a property is above the property itself, and not in a tag of its own comment.
                doc = source.docAbove(range.first + lead),
                isPublicProperty = ("val" in words || "var" in words) && words.none { it in KotlinSource.HIDDEN }
            )
        }

        /** Where the `=` of a parameter's default is: outside every bracket, and no part of a comparison. */
        private fun defaultMark(
            code: String,
            from: Int
        ): Int {
            var depth = 0
            for (index in from until code.length) {
                when (code[index]) {
                    '(', '[', '{' -> {
                        depth++
                    }

                    ')', ']', '}' -> {
                        depth--
                    }

                    '<' -> {
                        if (code[index - 1].isLetterOrDigit()) depth++
                    }

                    '>' -> {
                        if (code[index - 1] != '-' && depth > 0 && code[index - 1] != ' ') depth--
                    }

                    '=' -> {
                        val compares = code[index - 1] in "=!<>" || code.getOrNull(index + 1) == '='
                        if (depth == 0 && !compares) return index
                    }
                }
            }
            return -1
        }
    }
}

/** The text on one line: its line breaks and the room after them one space. */
internal fun String.oneLine(): String = trim().replace(Regex("""\s*\n\s*"""), " ")

/**
 * The text moved to the first column: without the blank lines at its ends, and without the indent all its lines
 * share. What stands on the line of an opening bracket has no indent, and does not count among them.
 */
internal fun String.atFirstColumn(): String {
    val lines = lines().dropWhile { it.isBlank() }.dropLastWhile { it.isBlank() }
    if (lines.isEmpty()) return ""
    val first = lines.first()
    val startsOnItsOwnLine = first.startsWith(" ") || lines.size == 1
    val counted = if (startsOnItsOwnLine) lines else lines.drop(1)
    val indent = counted.filter { it.isNotBlank() }.minOfOrNull { it.length - it.trimStart().length } ?: 0
    return lines
        .mapIndexed { index, line ->
            if (index == 0 && !startsOnItsOwnLine) line.trimStart() else line.drop(indent.coerceAtMost(line.length))
        }
        .joinToString("\n") { it.trimEnd() }
}

/**
 * What stands after a mark in the middle of a line, a default after its `=`, moved to the first column.
 *
 * Such a text has lost the indent of the line it starts on, and that is what the lines under it are indented from:
 * a call that goes on with `.shape` on the next line keeps the dot four columns in, and a lambda's closing brace
 * comes back to the first. [lineIndent] is that line's indent. A text that starts on the line under its mark has
 * all its lines, and is moved by the indent they share.
 */
internal fun String.afterItsMark(lineIndent: Int): String {
    if (trimStart(' ', '\t').startsWith("\n")) return atFirstColumn()
    val lines = trim().lines()
    return lines
        .mapIndexed { index, line ->
            val own = line.length - line.trimStart().length
            if (index == 0) line else line.drop(lineIndent.coerceAtMost(own))
        }
        .joinToString("\n") { it.trimEnd() }
}

/** Finds where a file's comments and strings are, and turns them to spaces in a copy of it. */
private class Masker(private val text: String) {
    val code = StringBuilder(text)
    val uncommented = StringBuilder(text)
    val docs = mutableListOf<IntRange>()
    val strings = mutableListOf<IntRange>()
    val lineComments = mutableListOf<IntRange>()
    val raws = mutableListOf<IntRange>()

    fun run() {
        var at = 0
        while (at < text.length) at = step(at)
    }

    /** Passes what starts at [at], a comment, a string or one character of code, and says where it ends. */
    private fun step(at: Int): Int = when {
        text.startsWith("//", at) -> lineComment(at, text.indexOf('\n', at).let { if (it < 0) text.length else it })
        text.startsWith("/*", at) -> comment(at)
        text.startsWith(RAW, at) -> rawString(at)
        text[at] == '"' -> string(at)
        text[at] == '\'' -> character(at)
        else -> at + 1
    }

    private fun blank(
        from: Int,
        to: Int
    ): Int {
        for (index in from until to) if (text[index] != '\n') code[index] = ' '
        return to
    }

    private fun lineComment(
        from: Int,
        to: Int
    ): Int {
        lineComments += from until to
        return blankComment(from, to)
    }

    /** A comment is no code, and no part of the text a signature is shown from either. */
    private fun blankComment(
        from: Int,
        to: Int
    ): Int {
        for (index in from until to) if (text[index] != '\n') uncommented[index] = ' '
        return blank(from, to)
    }

    /** A block comment, which may hold others. One that opens with two stars is documentation. */
    private fun comment(at: Int): Int {
        var depth = 1
        var end = at + 2
        while (end < text.length && depth > 0) {
            when {
                text.startsWith("/*", end) -> {
                    depth++
                    end += 2
                }

                text.startsWith("*/", end) -> {
                    depth--
                    end += 2
                }

                else -> {
                    end++
                }
            }
        }
        if (text.startsWith("/**", at) && !text.startsWith("/**/", at)) docs += at until end
        return blankComment(at, end)
    }

    /** A string between quotes. Its quotes are kept, so that the code still shows a string stands there. */
    private fun string(at: Int): Int {
        var end = at + 1
        while (end < text.length && text[end] != '"' && text[end] != '\n') {
            end = when {
                text[end] == '\\' -> end + 2
                text.startsWith("\${", end) -> template(end + 2)
                else -> end + 1
            }
        }
        blank(at + 1, end.coerceAtMost(text.length))
        // One that its line ends before it closes is no string to speak of.
        if (end < text.length && text[end] == '"') strings += at..end
        return (end + 1).coerceAtMost(text.length)
    }

    /** The code inside a string's `${ }`, which may hold strings of its own. */
    private fun template(at: Int): Int {
        var depth = 1
        var end = at
        while (end < text.length && depth > 0) {
            when (text[end]) {
                '{' -> depth++
                '}' -> depth--
            }
            end = if (text[end] == '"' || text[end] == '\'') step(end) else end + 1
        }
        return end
    }

    private fun rawString(at: Int): Int {
        var close = text.indexOf(RAW, at + RAW.length)
        if (close < 0) close = text.length
        // A raw string that ends with a quote of its own closes with four.
        while (close + RAW.length < text.length && text[close + RAW.length] == '"') close++
        blank(at + RAW.length, close)
        val end = (close + RAW.length).coerceAtMost(text.length)
        raws += at until end
        return end
    }

    private fun character(at: Int): Int {
        // An escaped character's own quote, `'\''`, is not the one that closes it.
        val close = if (text.getOrNull(at + 1) == '\\') text.indexOf('\'', at + 3) else at + 2
        if (close < 0 || text.getOrNull(close) != '\'') return at + 1
        blank(at + 1, close)
        return close + 1
    }

    private companion object {
        const val RAW = "\"\"\""
    }
}
