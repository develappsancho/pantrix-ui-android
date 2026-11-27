package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.democatalog.KotlinSource
import java.io.File

/**
 * Reads the skills for coding assistants against the library, and against what makes a folder a skill: what an
 * assistant is taught has to be the library as it is, and no compiler reads a skill. The README's first example,
 * which the index shows, is read with them.
 *
 * - **A skill.** `SKILL.md` opens with its name, the name of its folder, and a description of at most 1,024
 *   characters, and is shorter than 500 lines. Each of its references is linked from it, every link leads to a file of
 *   the skill, and a reference longer than 100 lines lists its sections at its top (`Contents: A · B`), so that a
 *   reader that reads its top sees all of it.
 * - **Names.** A `Pantrix…` name in code or between backticks is one the library declares. A name that follows a type
 *   of the library, `ButtonVariant.Solid` or `PantrixTheme.colors.primary`, is a member of that type: an entry, a
 *   property, a function, a part of its companion or an extension of it. A full name, `com.pantrixui.android…`, is a
 *   package of the library or a declaration in one.
 * - **Kotlin.** A block of Kotlin imports what it uses of the library, and only what the library has, and gives every
 *   argument by a name a parameter of what it is given to has ([SnippetCheck]). An import of the Compose Multiplatform
 *   library's packages, `com.pantrixui.components…`, is none of this library's: an app on Android alone imports
 *   `com.pantrixui.android…`.
 * - **Coordinates.** `com.pantrixui.android:<artifact>:<version>` names what is published, in the version the library
 *   is.
 *
 * @param catalog the library.
 * @param artifacts what is published, `com.pantrixui.android:components`: the only artifacts a skill may name.
 */
internal class SkillCheck(
    private val catalog: AiCatalog,
    private val artifacts: Set<String>
) {
    /** The library's top-level declarations, by their names. */
    private val topLevel: Map<String, List<AiDeclaration>> = catalog.declarations.groupBy { it.name }

    /** The library's types, by their names: what a chain of names starts at. */
    private val types: Map<String, AiDeclaration> = catalog.declarations
        .filter { it.kind in TYPES && it.receiver == null }
        .groupBy { it.name }
        .mapValues { (_, named) -> named.first() }

    /** The library's extensions, by the type they are declared on as it is written, `PantrixColors.Companion`. */
    private val extensions: Map<String, List<AiDeclaration>> = catalog.declarations
        .filter { it.receiver != null }
        .groupBy { it.receiver.orEmpty().substringBefore('<').trim() }

    /** Every name the library declares: its declarations, their members, their entries and their parameters. */
    private val declared: Set<String> = buildSet {
        fun add(declaration: AiDeclaration) {
            add(declaration.name)
            declaration.members.forEach(::add)
            declaration.companion.forEach(::add)
            declaration.entries.forEach { add(it.name) }
            declaration.parameters.forEach { add(it.name) }
        }
        catalog.declarations.forEach(::add)
    }

    /** The library's packages. */
    private val packages: Set<String> = catalog.declarations.mapNotNull { it.packageName }.toSet()

    /** The forms of what code calls of the library, which its arguments are read against. */
    private val forms = LibraryForms(catalog.declarations)

    /**
     * What is wrong with the skill [name], whose [files] are its texts by their paths in its folder, `SKILL.md` and
     * `references/forms.md`, those the generator writes among them. Each problem starts with its file and its line.
     */
    fun problemsOf(
        name: String,
        files: Map<String, String>
    ): List<String> {
        val skill = files[AiSkill.FILE] ?: return listOf("$name: the skill has no ${AiSkill.FILE}")
        val problems = mutableListOf<String>()
        problems += frameOf(name, skill).map { "$name/${AiSkill.FILE}:$it" }
        val linked = linksOf(prose(skill)).map { (_, target) -> resolved(AiSkill.FILE, target) }.toSet()
        files.keys.filter { it.startsWith(REFERENCES) && it !in linked }.sorted().forEach { reference ->
            problems += "$name/$reference: no link of ${AiSkill.FILE} leads to it; a reference is read from there"
        }
        files.toSortedMap().forEach { (path, text) ->
            val texts = prose(text)
            linksOf(texts).forEach { (line, target) ->
                if (resolved(path, target) !in files) problems += "$name/$path:$line: `$target` is no file of the skill"
            }
            if (path != AiSkill.FILE) contentsOf(text)?.let { problems += "$name/$path:$it" }
            problems += namesIn(texts).map { (line, problem) -> "$name/$path:$line: $problem" }
            blocksOf(text).forEach { block ->
                val found = if (block.language == KOTLIN) problemsInKotlin(block.code) else coordinatesIn(block.code)
                problems += found.map { (line, problem) -> "$name/$path:${block.line + line - 1}: $problem" }
            }
        }
        return problems
    }

    /**
     * What is wrong with [code], a block of Kotlin an assistant is shown, each problem with its line in [code]: a
     * name or an import the library does not have, an import of the Compose Multiplatform library, a name of the
     * library the block does not import, an argument no form of what it is given to has, and a coordinate of what is
     * not published.
     */
    fun problemsInKotlin(code: String): List<Pair<Int, String>> {
        val source = KotlinSource("", code)
        val masked = source.code
        val problems = mutableListOf<Pair<Int, String>>()
        IMPORT.findAll(masked).forEach { import ->
            val name = import.groupValues[1]
            val line = source.lineOf(import.range.first)
            when {
                name.startsWith(LIBRARY) -> {
                    qualifiedProblem(name)?.let { problems += line to it }
                }

                name.startsWith(OTHER_LIBRARY) -> {
                    val problem = "`$name` is the Compose Multiplatform library's; this library's packages start with " +
                        "`$LIBRARY`"
                    problems += line to problem
                }
            }
        }
        val locals = localsOf(masked)
        PANTRIX.findAll(masked).forEach { found ->
            val name = found.value
            if (name !in declared && name !in locals) {
                problems += source.lineOf(found.range.first) to "`$name` is no name the library declares"
            }
        }
        problems += chainsIn(masked).map { (index, problem) -> source.lineOf(index) to problem }
        problems += SnippetCheck(forms::of).findingsIn(code).map { (index, problem) -> source.lineOf(index) to problem }
        problems += unimported(source, locals)
        problems += coordinatesIn(code)
        return problems.sortedBy { it.first }
    }

    // A skill's frame.

    /** What is wrong with [skill] as a skill named [name]: its front matter, its size. */
    private fun frameOf(
        name: String,
        skill: String
    ): List<String> {
        val lines = skill.lines()
        val end = lines.drop(1).indexOfFirst { it == FENCE_OF_FRONT }.let { if (it < 0) -1 else it + 1 }
        if (lines.firstOrNull() != FENCE_OF_FRONT || end < 0) {
            return listOf("1: a skill opens with its front matter between two `---` lines")
        }
        val fields = mutableMapOf<String, String>()
        val problems = mutableListOf<String>()
        lines.subList(1, end).forEachIndexed { index, line ->
            val field = FIELD.matchEntire(line)
            if (field == null || field.groupValues[1] !in FIELDS) {
                problems += "${index + 2}: the front matter holds `name`, `description` and ${FIELDS.size - 2} " +
                    "more fields of the Agent Skills format, a line each: `$line` is none of them"
            } else {
                fields[field.groupValues[1]] = field.groupValues[2].trim()
            }
        }
        val written = fields["name"]
        if (written != name || !NAME.matches(name) || name.length > NAME_MOST) {
            problems += "2: the skill's name is its folder's, `$name`, in at most $NAME_MOST small letters, digits " +
                "and hyphens; it says `${written.orEmpty()}`"
        }
        val description = fields["description"].orEmpty()
        if (description.isEmpty() || description.length > DESCRIPTION_MOST || '<' in description) {
            problems += "3: the description says what the skill does and when to use it, in at most " +
                "$DESCRIPTION_MOST characters and with no tag; it has ${description.length}"
        }
        val count = skill.trimEnd().lines().size
        if (count >= SKILL_LINES) {
            problems += "1: ${AiSkill.FILE} is $count lines long; it is to stay under $SKILL_LINES, with the rest in " +
                "its references"
        }
        return problems
    }

    /**
     * What is wrong with the contents of [text], a reference, or null: one longer than a hundred lines lists its
     * sections, as its headings name them and in their order, in a line `Contents: A · B` before the first.
     */
    private fun contentsOf(text: String): String? {
        val lines = text.trimEnd().lines()
        if (lines.size <= REFERENCE_LINES) return null
        val sections = lines.filter { it.startsWith("## ") }.map { it.removePrefix("## ").trim() }
        val first = lines.indexOfFirst { it.startsWith("## ") }.let { if (it < 0) lines.size else it }
        val at = lines.take(first).indexOfFirst { it.startsWith(CONTENTS) }
        if (at < 0) {
            return "1: a reference of ${lines.size} lines lists its sections before the first: " +
                "`$CONTENTS ${sections.joinToString(SEPARATOR)}`"
        }
        val listed = lines.drop(at).takeWhile { it.isNotBlank() }.joinToString(" ") { it.trim() }
            .removePrefix(CONTENTS)
            .split(SEPARATOR)
            .map { it.trim() }
        if (listed == sections) return null
        return "${at + 1}: the contents list ${listed.joinToString(SEPARATOR)}, and the sections are " +
            sections.joinToString(SEPARATOR)
    }

    // Markdown.

    /** A fenced block of a Markdown text: its language, its code, and the line its code starts on. */
    private class Block(
        val language: String,
        val code: String,
        val line: Int
    )

    private fun blocksOf(text: String): List<Block> {
        val lines = text.lines()
        val blocks = mutableListOf<Block>()
        var index = 0
        while (index < lines.size) {
            val fence = lines[index].trim()
            if (fence.startsWith(FENCE)) {
                val close = (index + 1 until lines.size).firstOrNull { lines[it].trim() == FENCE } ?: lines.size
                val code = lines.subList(index + 1, close).joinToString("\n")
                blocks += Block(fence.removePrefix(FENCE).trim(), code, index + 2)
                index = close + 1
            } else {
                index++
            }
        }
        return blocks
    }

    /**
     * [text] with its front matter and its fenced blocks turned to empty lines: the Markdown a reader reads as text,
     * with every line where it was.
     */
    private fun prose(text: String): String {
        val lines = text.lines().toMutableList()
        if (lines.firstOrNull() == FENCE_OF_FRONT) {
            val end = lines.drop(1).indexOfFirst { it == FENCE_OF_FRONT } + 1
            for (index in 0..end) lines[index] = ""
        }
        var inside = false
        lines.indices.forEach { index ->
            val fence = lines[index].trim().startsWith(FENCE)
            if (fence || inside) lines[index] = ""
            if (fence) inside = !inside
        }
        return lines.joinToString("\n")
    }

    /** The relative links of [prose], each with its line: a page of the web and a place in the same file are not. */
    private fun linksOf(prose: String): List<Pair<Int, String>> = LINK.findAll(prose)
        .map { it.range.first to it.groupValues[1] }
        .filterNot { (_, target) -> "://" in target || target.startsWith("#") || target.startsWith("mailto:") }
        .map { (index, target) -> lineAt(prose, index) to target }
        .toList()

    /** Where [target], a link of the file at [path], leads in the skill's folder. */
    private fun resolved(
        path: String,
        target: String
    ): String {
        val parent = path.substringBeforeLast('/', "")
        val file = target.substringBefore('#')
        return File(if (parent.isEmpty()) file else "$parent/$file").normalize().invariantSeparatorsPath
    }

    /** What the code between backticks of [prose] says that the library does not have, each with its line. */
    private fun namesIn(prose: String): List<Pair<Int, String>> = SPAN.findAll(prose).flatMap { span ->
        val code = span.groupValues[1]
        val line = lineAt(prose, span.range.first)
        val problems = mutableListOf<String>()
        PANTRIX.findAll(code).forEach { found ->
            if (found.value !in declared) problems += "`${found.value}` is no name the library declares"
        }
        problems += chainsIn(code).map { it.second }
        QUALIFIED.findAll(code).forEach { found -> qualifiedProblem(found.value)?.let { problems += it } }
        problems += coordinatesIn(code).map { it.second }
        problems.map { line to it }
    }.toList()

    private fun lineAt(
        text: String,
        index: Int
    ): Int = text.take(index).count { it == '\n' } + 1

    // Names.

    /**
     * The chains of names in [code] that start at a type of the library and go on with what it does not have, each
     * with where it is. A chain is followed as far as the types of its members are the library's: past a call, an
     * entry or a type that is no one's, nothing is known of what it gives.
     */
    private fun chainsIn(code: String): List<Pair<Int, String>> = CHAIN.findAll(code).mapNotNull { chain ->
        var type = types[chain.groupValues[1]] ?: return@mapNotNull null
        var walked = type.name
        for (segment in SEGMENT.findAll(chain.groupValues[2])) {
            val name = segment.groupValues[1]
            if (name == COMPANION) return@mapNotNull null
            val next = memberOf(type, name)
            if (next == null) {
                val known = name.first().isUpperCase() || type.kind == OBJECT || !hasSupertypes(type)
                return@mapNotNull if (known) chain.range.first to "`$walked` has no `$name`" else null
            }
            walked += ".$name"
            // A call can only end a chain, which stops at its bracket: nothing follows a member it does not know.
            type = types[next] ?: return@mapNotNull null
        }
        null
    }.toList()

    /**
     * What [name] is of [type]: the name of the library's type it gives, an empty name where it gives none of the
     * library's or nothing is known of what it gives, or null where [type] has no [name].
     */
    private fun memberOf(
        type: AiDeclaration,
        name: String
    ): String? {
        type.entries.firstOrNull { it.name == name }?.let { return "" }
        (type.members + type.companion).firstOrNull { it.name == name }?.let { return typeNameOf(it.type) }
        type.parameters.firstOrNull { it.name == name }?.let { return typeNameOf(it.type) }
        val extended = extensions[type.name].orEmpty() + extensions["${type.name}.$COMPANION"].orEmpty()
        extended.firstOrNull { it.name == name }?.let { return typeNameOf(it.type) }
        val made = when {
            DATA in type.modifiers -> DATA_MEMBERS
            type.kind == ENUM -> ENUM_MEMBERS
            else -> emptySet()
        }
        return if (name in made || name in ANY_MEMBERS || COMPONENT_N.matches(name)) "" else null
    }

    /** The library's type [type] names, without what it is given between angle brackets, or an empty name. */
    private fun typeNameOf(type: String?): String {
        val name = type.orEmpty().removeSuffix("?").substringBefore('<').trim()
        return if (name in types) name else ""
    }

    /** Whether [type] says it is something more, after a colon: then it has members its documents do not list. */
    private fun hasSupertypes(type: AiDeclaration): Boolean {
        var depth = 0
        type.signature.forEachIndexed { index, char ->
            when {
                char == '(' || char == '<' -> depth++

                // The arrow of a function's type closes no bracket.
                char == ')' || (char == '>' && type.signature.getOrNull(index - 1) != '-') -> depth--

                char == ':' && depth == 0 -> return true
            }
        }
        return false
    }

    /** What is wrong with [name], a full name the code writes, or null where it is a package or a declaration. */
    private fun qualifiedProblem(name: String): String? {
        if (name in packages) return null
        val packageName = name.substringBeforeLast('.')
        val simple = name.substringAfterLast('.')
        if (simple == "*") return if (packageName in packages) null else "`$packageName` is no package of the library"
        if (topLevel[simple].orEmpty().any { it.packageName == packageName }) return null
        val outer = topLevel[packageName.substringAfterLast('.')].orEmpty()
            .firstOrNull { it.packageName == packageName.substringBeforeLast('.') }
        if (outer != null && memberOf(outer, simple) != null) return null
        return "`$name` is no declaration of the library"
    }

    /**
     * The names [masked] code declares itself: its functions, values, types and parameters, which may stand where
     * one of the library's would.
     */
    private fun localsOf(masked: String): Set<String> = buildSet {
        DECLARED.findAll(masked).forEach { add(it.groupValues[1]) }
        PARAMETER.findAll(masked).forEach { add(it.groupValues[1]) }
        LAMBDA.findAll(masked).forEach { lambda -> lambda.groupValues[1].split(',').forEach { add(it.trim()) } }
        LOOP.findAll(masked).forEach { add(it.groupValues[1]) }
    }

    /** The library's names [source] uses and does not import, each at the line it is first used on. */
    private fun unimported(
        source: KotlinSource,
        locals: Set<String>
    ): List<Pair<Int, String>> {
        val masked = source.code
        val imported = source.imports.keys
        val everything = IMPORT.findAll(masked).map { it.groupValues[1] }
            .filter { it.endsWith(".*") }
            .map { it.removeSuffix(".*") }
            .toSet()
        return catalog.declarations
            .filter { it.name !in imported && it.name !in locals && it.packageName !in everything }
            .mapNotNull { declaration -> useOf(masked, declaration)?.let { it to declaration } }
            .distinctBy { (_, declaration) -> declaration.name }
            .map { (index, declaration) ->
                source.lineOf(index) to "`${declaration.name}` is the library's, and the code does not import it: " +
                    "`import ${declaration.packageName}.${declaration.name}`"
            }
    }

    /** Where [masked] code first uses [declaration] as only an import brings it in, or null where it does not. */
    private fun useOf(
        masked: String,
        declaration: AiDeclaration
    ): Int? {
        val name = Regex.escape(declaration.name)
        val receiver = declaration.receiver
        val use = when {
            receiver == null && declaration.kind == FUNCTION -> {
                Regex("""(?<![\w.$])$name\s*(?:<[^()]*?>)?\s*[({]|::$name\b""")
            }

            receiver == null -> {
                Regex("""(?<![\w.$])$name\b(?!\s*=(?!=))""")
            }

            declaration.name in OPERATORS -> {
                return null
            }

            declaration.kind == FUNCTION -> {
                Regex("""(?<![\w$])$name\s*(?:<[^()]*?>)?\s*[({]""")
            }

            receiver.endsWith(".$COMPANION") -> {
                Regex("""\b${Regex.escape(receiver.removeSuffix(".$COMPANION"))}\s*\.\s*$name\b""")
            }

            else -> {
                Regex("""\.\s*$name\b(?!\s*[(=])""")
            }
        }
        return use.find(masked)?.range?.first
    }

    // Coordinates.

    /** The coordinates of [text] that name what is not published, or another version than the library's. */
    private fun coordinatesIn(text: String): List<Pair<Int, String>> = COORDINATE.findAll(text).mapNotNull { found ->
        val artifact = "${AiJson.GROUP}:${found.groupValues[1]}"
        val version = found.groupValues[2]
        val problem = when {
            artifact !in artifacts -> {
                "`$artifact` is not published; what is: ${artifacts.sorted().joinToString()}"
            }

            version.isNotEmpty() && version != catalog.version -> {
                "`${found.value}` is not the version the library is published in, ${catalog.version}"
            }

            else -> {
                null
            }
        }
        problem?.let { lineAt(text, found.range.first) to it }
    }.toList()

    private companion object {
        const val KOTLIN = "kotlin"
        const val FENCE = "```"
        const val FENCE_OF_FRONT = "---"
        const val REFERENCES = "references/"
        const val CONTENTS = "Contents:"
        const val SEPARATOR = " · "
        const val LIBRARY = "com.pantrixui.android."

        /** What the packages of Pantrix UI's Compose Multiplatform library start with, which this library's do not. */
        const val OTHER_LIBRARY = "com.pantrixui."
        const val COMPANION = "Companion"
        const val FUNCTION = "function"
        const val OBJECT = "object"
        const val ENUM = "enum"
        const val DATA = "data"

        /** How long a skill's name and its description may be, and its `SKILL.md`, as the Agent Skills format says. */
        const val NAME_MOST = 64
        const val DESCRIPTION_MOST = 1024
        const val SKILL_LINES = 500

        /** How long a reference may be without its contents at its top. */
        const val REFERENCE_LINES = 100

        /** The fields of a skill's front matter, as the Agent Skills format has them. */
        val FIELDS = listOf("name", "description", "license", "compatibility", "metadata", "allowed-tools")

        val NAME = Regex("""[a-z0-9]+(-[a-z0-9]+)*""")
        val FIELD = Regex("""([a-z-]+):\s?(.*)""")

        val TYPES = setOf("class", "interface", "object", "enum", "annotation")

        /** What Kotlin gives every type, and a data class and an enum besides, which no document lists. */
        val ANY_MEMBERS = setOf("equals", "hashCode", "toString")
        val DATA_MEMBERS = setOf("copy")
        val ENUM_MEMBERS = setOf("entries", "values", "valueOf")
        val COMPONENT_N = Regex("""component\d+""")

        /** The names of operator functions, which code calls by a sign and not by their names. */
        val OPERATORS = setOf("get", "set", "invoke", "plus", "minus", "times", "div", "rem", "contains", "compareTo")

        val LINK = Regex("""\[[^\]]*]\(([^)\s]+)\)""")
        val SPAN = Regex("""`([^`]+)`""")
        val PANTRIX = Regex("""\bPantrix[A-Z]\w*""")
        val CHAIN = Regex("""(?<![\w.$])([A-Z]\w*)((?:\s*\.\s*[A-Za-z_]\w*)+)""")
        val SEGMENT = Regex("""\.\s*([A-Za-z_]\w*)""")
        val QUALIFIED = Regex("""\bcom\.pantrixui\.android(?>(?:\.[A-Za-z_]\w*)+)(?:\.\*)?(?![\w/.])""")
        val IMPORT = Regex("""^\s*import\s+([\w.]+(?:\.\*)?)""", RegexOption.MULTILINE)
        val COORDINATE = Regex("""\bcom\.pantrixui\.android:([a-z0-9-]+)(?::([\w.+-]+))?""")
        val DECLARED = Regex(
            """\b(?:val|var|fun|class|object|interface|typealias)\s+(?:<[^>]*>\s*)?(?:[\w.<>?]+\.)?([A-Za-z_]\w*)"""
        )
        val PARAMETER = Regex("""[(,]\s*(?:vararg\s+|val\s+|var\s+)?([a-z]\w*)\s*:(?!:)""")
        val LAMBDA = Regex("""\{\s*((?:[a-z]\w*\s*,\s*)*[a-z]\w*)\s*->""")
        val LOOP = Regex("""\bfor\s*\(\s*([a-z]\w*)""")
    }
}
