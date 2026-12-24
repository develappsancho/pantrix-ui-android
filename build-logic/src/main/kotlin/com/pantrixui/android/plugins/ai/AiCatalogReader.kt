package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.democatalog.AnnotationArguments
import com.pantrixui.android.plugins.democatalog.Bilingual
import com.pantrixui.android.plugins.democatalog.ComponentWords
import com.pantrixui.android.plugins.democatalog.Declaration
import com.pantrixui.android.plugins.democatalog.DemoCatalogReader
import com.pantrixui.android.plugins.democatalog.Documentation
import com.pantrixui.android.plugins.democatalog.ExampleSpec
import com.pantrixui.android.plugins.democatalog.KotlinSource
import com.pantrixui.android.plugins.democatalog.LibraryIndex
import com.pantrixui.android.plugins.democatalog.PageSpec
import com.pantrixui.android.plugins.democatalog.Parameter
import com.pantrixui.android.plugins.democatalog.SampleTwin
import com.pantrixui.android.plugins.democatalog.Translations
import org.gradle.api.GradleException

/**
 * One module of the library as the reader is given it.
 *
 * @property name its name, the last part of its artifact.
 * @property description what it is for, as its build says.
 * @property sources its sources.
 */
internal class ModuleSources(
    val name: String,
    val description: String,
    val sources: List<KotlinSource>
)

/**
 * Reads [AiCatalog] out of the library's sources and the sample app's.
 *
 * The sample app's pages are read as its catalogue reads them ([DemoCatalogReader]), in their English: a page's
 * summary and features, and each example's code from the composable the app draws, in the English twin of its file
 * ([SampleTwin]). The app shows beside an example's code, by its name alone, what the code calls of the examples'
 * files that is no part of the example's own file or that file keeps for others: here its code comes under the
 * example's, since an assistant that copies an example has nowhere to look it up. The imports the code needs come
 * with it.
 *
 * The library is read whole: every public declaration of every module, with what its documentation says of it and of
 * each of its parameters, entries and members.
 *
 * The build stops where a reader would be told something false or nothing at all: a component no page documents, an
 * argument of an annotation's example that no form of what it is given to has, a text of the sample app without its
 * English, and two declarations the catalogue would name alike.
 *
 * Read in [AiLanguage.Turkish], the sample app's pages are as it writes them, its examples' code among them, and the
 * library's documentation is in its Turkish where [turkish] has it, and in English where it does not. A component's
 * description and keywords are in Turkish, which [turkish] has for every component, or the build stops: a search in
 * Turkish finds a component by them ([ComponentWords]).
 *
 * @param version the version the library is published under.
 * @param modules the library's modules, in the order the catalogue lists them.
 * @param samples the sample app's sources.
 * @param english the English of the sample app's own words.
 * @param catalogued the modules whose code the sample app's pages document.
 * @param language the language the catalogue is read in.
 * @param turkish the Turkish of the library's documentation, for a catalogue read in Turkish.
 */
internal class AiCatalogReader(
    private val version: String,
    private val modules: List<ModuleSources>,
    private val samples: List<KotlinSource>,
    private val english: Translations,
    private val catalogued: Set<String>,
    private val language: AiLanguage = AiLanguage.English,
    private val turkish: Translations? = null
) {
    /** A public declaration of the library, with the module it is in. */
    private data class Found(
        val module: String,
        val declaration: Declaration
    )

    private val found: List<Found> = modules.flatMap { module ->
        module.sources.flatMap { source ->
            source.declarations.filter { it.isPublic }.map { Found(module.name, it) }
        }
    }

    private val index = LibraryIndex(modules.flatMap { it.sources })

    /** The id of each top-level declaration, by the declaration. */
    private val ids: Map<Declaration, String> = idsOf(found)

    /** Every type of the library by its id, a type inside another among them. */
    private val types: Map<String, Declaration> = buildMap {
        fun add(
            id: String,
            declaration: Declaration
        ) {
            put(id, declaration)
            declaration.members.filter { it.kind in TYPES }.forEach { add("$id.${it.name}", it) }
        }
        found.map { it.declaration }
            .filter { it.kind in TYPES || it.kind == TYPEALIAS }
            .forEach { add(ids.getValue(it), it) }
    }

    fun read(): AiCatalog {
        val library = found.filter { it.module in catalogued }
            .map { it.declaration.source }
            .distinct()
        val demo = DemoCatalogReader(samples = samples, library = library, english = english)
        val specs = demo.read()
        // A twin is written before what is left to translate is counted: writing one asks for its words.
        val twins = demo.twins.onEach { it.text }
        // The sample app's words want their English only where the catalogue is read in it.
        if (language == AiLanguage.English) checkTranslations()
        val navigation = DemoNavigation(samples)
        val declarations = found.map(::topLevelOf)
        val byId = declarations.associateBy { it.id }
        val pages = pagesOf(specs, navigation, demo, twins)
        pages.forEach { page -> page.api.forEach { id -> byId.getValue(id).pages += page.key } }
        declarations.forEach { it.pages = it.pages.distinct() }
        val components = componentsOf(pages, navigation)
        pages.forEach { page -> page.components = components.filter { it.page == page.key }.map { it.name } }
        checkSnippets(components, declarations)
        return AiCatalog(
            version = version,
            modules = modules.map { module ->
                AiModule(
                    name = module.name,
                    artifact = "${AiJson.GROUP}:${module.name}",
                    description = module.description,
                    packages = found.filter { it.module == module.name }
                        .map { it.declaration.source.packageName }
                        .distinct()
                        .sorted()
                )
            },
            categories = navigation.categories,
            pages = pages,
            components = components,
            declarations = declarations,
            icons = iconsOf()
        )
    }

    /**
     * Stops the build on a text of the sample app with no English: the documents for coding assistants would show it
     * in Turkish. The sample app's own build lists the same ones, and its tests fail on them.
     */
    private fun checkTranslations() {
        val untranslated = english.untranslated.flatMap { (file, entries) ->
            entries.map { "$file: ${it.take(START)}" }
        }
        if (untranslated.isEmpty()) return
        throw GradleException(
            "These texts of the sample app have no English, and the documents for coding assistants would show " +
                "them in Turkish (${untranslated.size} in all). `./gradlew :app:generateDemoCatalog` writes the " +
                "files as they are to be under app/build/reports/demoCatalog/translations/en:\n" +
                untranslated.take(LISTED).joinToString("\n")
        )
    }

    // The languages.

    /** What it says in the catalogue's language. */
    private val Bilingual.said: String
        get() = if (language == AiLanguage.Turkish) tr else en

    /**
     * What [comment], which [declaration]'s file holds, says in the catalogue's language: in Turkish where the
     * library's documentation has a translation, and as written, in English, where it has none.
     */
    private fun documentationOf(
        comment: String?,
        declaration: Declaration
    ): Documentation {
        val said = Documentation.of(comment)
        val translations = turkish?.takeIf { language == AiLanguage.Turkish } ?: return said
        return said.translated { text -> translations.of(declaration.source.path, text) }
    }

    // The declarations.

    /**
     * The id of every declaration of [found]: its package and its name, an extension's type before its name. Where
     * several would have one id, a function's has the types of its parameters after it, and a type keeps the id. Two
     * that still share one stop the build: the catalogue could not tell them apart.
     */
    private fun idsOf(found: List<Found>): Map<Declaration, String> {
        val ids = LinkedHashMap<Declaration, String>()
        found.groupBy { baseIdOf(it.declaration) }.forEach { (base, group) ->
            group.forEach { (_, declaration) ->
                val overloaded = group.size > 1 && declaration.kind == "fun"
                val types = declaration.parameters.joinToString(", ") { it.type }
                ids[declaration] = if (overloaded) "$base($types)" else base
            }
        }
        ids.entries
            .groupBy({ it.value }) { it.key }
            .filterValues { it.size > 1 }
            .entries
            .firstOrNull()
            ?.let { (id, same) ->
                val places = same.joinToString(" and ") { where(it) }
                throw GradleException("$places would share the id $id in the documents for coding assistants")
            }
        return ids
    }

    private fun baseIdOf(declaration: Declaration): String {
        val receiver = declaration.receiver?.let { "${simpleTypeOf(it)}." }.orEmpty()
        val packageName = declaration.source.packageName
        return (if (packageName.isEmpty()) "" else "$packageName.") + receiver + declaration.name
    }

    private fun topLevelOf(found: Found): AiDeclaration {
        val declaration = found.declaration
        val id = ids.getValue(declaration)
        return declarationOf(
            declaration = declaration,
            top = declaration,
            id = id,
            typeId = id.takeIf { declaration.kind in TYPES },
            typeParameters = emptySet(),
            around = null,
            module = found.module
        )
    }

    /**
     * [declaration] as the catalogue has it.
     *
     * @param top the top-level declaration it is or is a member of: its file says what a name in it stands for, and
     *   what a default of it may call.
     * @param typeId the id of the type it is, or of the type it stands in where it is no type: a name in it may be a
     *   type declared beside it.
     * @param typeParameters the type parameters of what it stands in.
     * @param around the documentation of the type it is a member of, whose tags may say what it is.
     * @param module the module of a top-level declaration, and null for a member.
     */
    private fun declarationOf(
        declaration: Declaration,
        top: Declaration,
        id: String?,
        typeId: String?,
        typeParameters: Set<String>,
        around: Documentation?,
        module: String?
    ): AiDeclaration {
        val said = documentationOf(declaration.doc, top)
        val composable = declaration.annotation(COMPOSABLE) != null
        val kinds = kindsFor(top, typeId)
        val own = typeParameters + typeParametersOf(declaration)
        val property = declaration.kind == "val" || declaration.kind == "var"
        val modifiers = declaration.modifiers.filter { it in SHOWN_MODIFIERS }
        return AiDeclaration(
            id = id,
            name = declaration.name,
            kind = kindOf(declaration),
            modifiers = if (declaration.kind == "var") modifiers + "var" else modifiers,
            composable = composable,
            receiver = declaration.receiver,
            signature = (if (composable) "@$COMPOSABLE\n" else "") + index.withValues(signatureOf(declaration), top),
            type = if (property) propertyTypeOf(declaration) else null,
            value = if ("const" in declaration.modifiers) declaration.body?.trim() else null,
            description = said.text.ifEmpty { around?.named?.get(declaration.name).orEmpty() },
            returns = if (declaration.kind == "fun") said.returns else "",
            deprecated = declaration.annotation(DEPRECATED)?.let { deprecation ->
                AnnotationArguments.read(deprecation.arguments).string("message", 0)
            },
            parameters = parametersOf(declaration).map { parameterOf(it, declaration, top, said, kinds, own) },
            constructors = constructorsOf(declaration, top, kinds, own),
            entries = declaration.enumEntries.map { (name, doc) -> AiEntry(name, documentationOf(doc, top).text) },
            members = declaration.members.map { member ->
                val memberId = if (member.kind in TYPES && typeId != null) "$typeId.${member.name}" else null
                declarationOf(member, top, memberId, memberId ?: typeId, own, around = said, module = null)
            },
            companion = declaration.companionMembers.map { member ->
                declarationOf(member, top, id = null, typeId, own, around = null, module = null)
            },
            module = module,
            packageName = module?.let { top.source.packageName },
            source = module?.let { AiSource(top.source.path, top.line) },
            component = declaration.annotation(COMPONENT)?.let { component ->
                AnnotationArguments.read(component.arguments).string("name", 0)
            },
            partOf = declaration.annotation(PART)?.let { partOf(it.arguments) }
        )
    }

    /**
     * What [declaration] declares, as written: a property's getter of its own, which the reader's signature ends with
     * where it stands on a line of its own, tells a caller nothing.
     */
    private fun signatureOf(declaration: Declaration): String =
        declaration.signature.lines().filterNot { it.trim() == GETTER }.joinToString("\n")

    /**
     * The parameters a caller gives [declaration]: all of a function's and of a constructor's, and of an enum's
     * constructor, which only the enum calls, the public properties alone.
     */
    private fun parametersOf(declaration: Declaration): List<Parameter> = if ("enum" in declaration.modifiers) {
        declaration.parameters.filter { it.isPublicProperty }
    } else {
        declaration.parameters
    }

    private fun parameterOf(
        parameter: Parameter,
        declaration: Declaration,
        top: Declaration,
        said: Documentation,
        kinds: TypeKinds,
        typeParameters: Set<String>
    ): AiParameter {
        val told = said.named[parameter.name] ?: documentationOf(parameter.doc, top).text
        val overrides = Regex("""\boverride\s+va[lr]\s+${Regex.escape(parameter.name)}\b""")
            .containsMatchIn(codeOf(declaration))
        val inherited = if (told.isEmpty() && overrides) inheritedOf(parameter.name, declaration, top) else ""
        return parameterOf(parameter, declaration.signature, top, kinds, typeParameters, told.ifEmpty { inherited })
    }

    private fun parameterOf(
        parameter: Parameter,
        signature: String,
        top: Declaration,
        kinds: TypeKinds,
        typeParameters: Set<String>,
        description: String
    ): AiParameter {
        val kind = kinds.of(parameter.type, typeParameters)
        return AiParameter(
            name = parameter.name,
            type = parameter.type,
            kind = kind.kind,
            nullable = kind.nullable,
            // The reader's parameter says nothing of it: the signature does.
            vararg = Regex("""\bvararg\s+${Regex.escape(parameter.name)}\s*:""").containsMatchIn(signature),
            default = parameter.default?.let { index.withValues(it, top) },
            defaultNote = parameter.default?.let { noteOn(it, top) }.orEmpty(),
            ref = kind.ref,
            description = description
        )
    }

    /** What the library says of the functions [default] calls that a caller cannot see, each under its name. */
    private fun noteOn(
        default: String,
        from: Declaration
    ): String = index.hiddenCalls(default, from)
        .map { (name, function) -> name to documentationOf(function.doc, function).text }
        .filter { (_, said) -> said.isNotEmpty() }
        .joinToString(Documentation.BLOCK_GAP) { (name, said) -> "`$name`: $said" }

    /**
     * What the types [declaration] says it is say of a property named [name] it overrides: the documentation of
     * their own member of that name, or a tag of theirs. Empty where none says anything.
     */
    private fun inheritedOf(
        name: String,
        declaration: Declaration,
        top: Declaration
    ): String = supertypesOf(declaration).asSequence()
        .mapNotNull { resolveType(it, top.source, enclosing = null) }
        .mapNotNull { types[it] }
        .map { type ->
            val member = type.members.firstOrNull { it.name == name }
            documentationOf(member?.doc, type).text.ifEmpty { documentationOf(type.doc, type).named[name].orEmpty() }
        }
        .firstOrNull { it.isNotEmpty() }
        .orEmpty()

    /**
     * The names of the types a class says it is: what follows the colon after its name, its type parameters and its
     * constructor, one callers cannot call among them. A supertype's own brackets, `ChartMark()`, are its
     * constructor's call.
     */
    private fun supertypesOf(declaration: Declaration): List<String> {
        val code = codeOf(declaration)
        val named = Regex("""\b${Regex.escape(declaration.name)}\b""").find(code) ?: return emptyList()
        var at = named.range.last + 1
        while (at < code.length && code[at].isWhitespace()) at++
        if (code.getOrNull(at) == '<') at = closingOf(code, at, '<', '>') + 1
        val constructor = Regex("""\s*(?:\w+\s+)?constructor\s*""").matchAt(code, at)
        if (constructor != null) at = constructor.range.last + 1
        while (at < code.length && code[at].isWhitespace()) at++
        if (code.getOrNull(at) == '(') at = closingOf(code, at, '(', ')') + 1
        return code.substring(at.coerceIn(0, code.length))
            .substringAfter(':', "")
            .substringBefore('{')
            .split(',')
            .map { simpleTypeOf(it.substringBefore('(').substringBefore(" by ")) }
            .filter { it.isNotEmpty() }
    }

    /**
     * The constructors of [declaration] besides its primary one that a caller can call: `constructor(…)` at the first
     * column of its body, with no word before it that hides it.
     */
    private fun constructorsOf(
        declaration: Declaration,
        top: Declaration,
        kinds: TypeKinds,
        typeParameters: Set<String>
    ): List<AiConstructor> {
        if (declaration.kind != "class") return emptyList()
        val body = declaration.body ?: return emptyList()
        val source = KotlinSource(declaration.source.path, body)
        return CONSTRUCTOR.findAll(source.code).map { found ->
            val open = found.range.last
            val close = source.closing(open)
            val said = documentationOf(source.docAbove(found.range.first), declaration)
            val signature = source.uncommented.substring(found.range.first, close + 1)
                .lines()
                .filter { it.isNotBlank() }
                .joinToString("\n") { it.trimEnd() }
                .trim()
                .removePrefix("public ")
            AiConstructor(
                signature = index.withValues(signature, top),
                description = said.text,
                parameters = piecesOf(source.code, open + 1, close)
                    .mapNotNull { Parameter.read(source, it) }
                    .map { parameter ->
                        val told = said.named[parameter.name] ?: documentationOf(parameter.doc, declaration).text
                        parameterOf(parameter, signature, top, kinds, typeParameters, told)
                    }
            )
        }.toList()
    }

    /** The pieces of [code] from [from] to [to] that commas part outside every bracket. */
    private fun piecesOf(
        code: String,
        from: Int,
        to: Int
    ): List<IntRange> {
        val pieces = mutableListOf<IntRange>()
        var depth = 0
        var start = from
        for (index in from until to) {
            when (code[index]) {
                '(', '[', '{' -> depth++

                ')', ']', '}' -> depth--

                '<' -> if (code.getOrNull(index - 1)?.isLetterOrDigit() == true) depth++

                '>' -> if (code.getOrNull(index - 1) != '-' && code.getOrNull(index - 1) != ' ') depth--

                ',' -> if (depth == 0) {
                    pieces += start until index
                    start = index + 1
                }
            }
        }
        if (code.substring(start, to).isNotBlank()) pieces += start until to
        return pieces
    }

    /**
     * What [declaration] is written as, past its annotations, with its comments and the inside of its strings blank:
     * what a signature leaves out is in it, a constructor callers cannot call and what follows it.
     */
    private fun codeOf(declaration: Declaration): String =
        declaration.source.code.substring(declaration.head, declaration.end)

    private fun kindOf(declaration: Declaration): String = when {
        declaration.kind == "fun" -> "function"
        declaration.kind == "val" || declaration.kind == "var" -> "property"
        "enum" in declaration.modifiers -> "enum"
        "annotation" in declaration.modifiers -> "annotation"
        else -> declaration.kind
    }

    /** A property's type, as its first line writes it: a getter of its own and a delegate are no part of it. */
    private fun propertyTypeOf(declaration: Declaration): String? = declaration.signature
        .lines()
        .first()
        .substringAfter(':', "")
        .substringBefore(" by ")
        .substringBefore(" get(")
        .trim()
        .ifEmpty { null }

    /**
     * The names of the type parameters [declaration] declares: `T` of `fun <T> remember…` and of `class Box<T>`, and
     * `S` of `fun <S : Comparable<S>> …`.
     */
    private fun typeParametersOf(declaration: Declaration): Set<String> {
        val signature = declaration.signature
        val found = TYPE_PARAMETERS.find(signature) ?: return emptySet()
        val open = found.range.last
        val close = closingOf(signature, open, '<', '>')
        if (close < 0) return emptySet()
        return piecesOf(signature, open + 1, close)
            .map { signature.substring(it).substringBefore(':').trim().split(Regex("""\s+""")).last() }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    /** The index of the bracket [close] that closes the [open] at [at] of [text], an arrow's `>` aside, or -1. */
    private fun closingOf(
        text: String,
        at: Int,
        open: Char,
        close: Char
    ): Int {
        var depth = 0
        for (index in at until text.length) {
            when {
                text[index] == open -> {
                    depth++
                }

                text[index] == close && !(close == '>' && text.getOrNull(index - 1) == '-') -> {
                    depth--
                    if (depth == 0) return index
                }
            }
        }
        return -1
    }

    // Types.

    private fun kindsFor(
        top: Declaration,
        typeId: String?
    ): TypeKinds = TypeKinds(
        resolve = { name -> resolveType(name, top.source, typeId) },
        isEnum = { id -> types[id]?.modifiers?.contains("enum") == true }
    )

    /**
     * The id of the library's type [name] stands for in [file], or null where it stands for none of them: an imported
     * name is the import's; one that is not is a type beside the one it is written in, [enclosing], or one of the
     * file's own package.
     */
    private fun resolveType(
        name: String,
        file: KotlinSource,
        enclosing: String?
    ): String? {
        val first = name.substringBefore('.')
        val rest = name.substringAfter('.', "")

        fun known(id: String): String? = (if (rest.isEmpty()) id else "$id.$rest").takeIf { it in types }
        file.imports[first]?.let { imported -> return known("$imported.$first") }
        var around = enclosing
        while (!around.isNullOrEmpty() && around != file.packageName) {
            known("$around.$first")?.let { return it }
            around = around.substringBeforeLast('.', "")
        }
        return known(if (file.packageName.isEmpty()) first else "${file.packageName}.$first")
    }

    // The pages.

    private fun pagesOf(
        specs: List<PageSpec>,
        navigation: DemoNavigation,
        demo: DemoCatalogReader,
        twins: List<SampleTwin>
    ): List<AiPage> {
        val byComponent = specs.associateBy { it.component }
        return navigation.pages.mapNotNull { entry ->
            val spec = byComponent[entry.name] ?: return@mapNotNull null
            AiPage(
                key = entry.key,
                title = if (language == AiLanguage.Turkish) entry.turkishTitle else entry.title,
                category = entry.category,
                summary = spec.summary.said,
                features = spec.features.map { it.said },
                api = spec.api.map { it.name }.distinct().flatMap(::idsNamed).distinct(),
                examples = spec.examples.map { exampleOf(it, demo, twins) }
            )
        }
    }

    /**
     * The ids of what a page's `api` names [name]: a declaration of a module the pages document, and an extension by
     * its type and its name, `ButtonVariant.colors`.
     */
    private fun idsNamed(name: String): List<String> {
        val on = name.substringBeforeLast('.', missingDelimiterValue = "").ifEmpty { null }
        val simple = name.substringAfterLast('.')
        return found
            .filter { it.module in catalogued }
            .filter { it.declaration.name == simple && it.declaration.receiver == on }
            .map { ids.getValue(it.declaration) }
    }

    /**
     * [spec] with all its code needs: what the sample app shows of it, and under that each declaration of the
     * examples' files it calls that the app leaves out, until it calls none, with the imports of all of it.
     */
    private fun exampleOf(
        spec: ExampleSpec,
        demo: DemoCatalogReader,
        twins: List<SampleTwin>
    ): AiExample {
        val twin = twins.first { twin ->
            twin.read.declarations.any { it.name == spec.name && it.annotation(EXAMPLE) != null }
        }
        val candidates = twins.flatMap { other ->
            // The code is read as the catalogue's language has it: the English twin's, or the app's own.
            (if (language == AiLanguage.Turkish) other.source else other.read).declarations
                .filter { it.annotation(PAGE) == null && it.annotation(EXAMPLE) == null }
                .filter { other === twin || "private" !in it.modifiers }
                .map { other to it }
        }
        var code = spec.code.said
        val files = linkedSetOf(twin)
        while (true) {
            val named = KotlinSource(twin.source.path, code).names
            val more = candidates.filter { (_, declaration) -> declaration.name in named && declaration.text !in code }
            if (more.isEmpty()) break
            more.forEach { (file, declaration) ->
                code += Documentation.BLOCK_GAP + declaration.text
                files += file
            }
        }
        val names = KotlinSource(twin.source.path, code).names
        val imports = files
            .flatMap { file -> KotlinSource.IMPORT.findAll(file.source.code) }
            .map { it.groupValues[1] to it.groupValues[2] }
            .filter { (full, alias) ->
                val name = alias.ifEmpty { full.substringAfterLast('.') }
                (name in names || name in OPERATORS) && !full.startsWith(APP)
            }
            .map { (full, alias) -> if (alias.isEmpty()) full else "$full as $alias" }
            .distinct()
            .sortedWith(compareBy<String> { importGroupOf(it) }.thenBy { it })
        val appNames = files
            .flatMap { file -> demo.appNamesIn(file.source, code) }
            .distinctBy { it.name }
            .map { AiAppName(it.name, it.description.said) }
        return AiExample(
            name = spec.name,
            title = spec.title.said,
            description = spec.description.said,
            imports = imports,
            code = code,
            appNames = appNames,
            windowed = spec.windowed,
            folds = spec.folds
        )
    }

    /** Where ktlint puts an import: every other first, then `java`, `javax` and `kotlin`, and one with `as` last. */
    private fun importGroupOf(import: String): Int = when {
        " as " in import -> IMPORT_ORDER.size + 1
        else -> IMPORT_ORDER.indexOfFirst { import.startsWith(it) } + 1
    }

    // The components.

    private fun componentsOf(
        pages: List<AiPage>,
        navigation: DemoNavigation
    ): List<AiComponent> {
        val untranslated = mutableListOf<String>()
        val components = found.filter { it.declaration.annotation(COMPONENT) != null }.map { (module, declaration) ->
            val arguments = AnnotationArguments.read(declaration.annotation(COMPONENT)?.arguments)
            val name = arguments.string("name", 0)
                ?: throw GradleException("${where(declaration)}: @$COMPONENT names its component")
            val written = checkNotNull(ComponentWords.of(declaration))
            checkKeywords(declaration, name, written.keywords, AiLanguage.English)
            val words = wordsOf(declaration, name, written) { untranslated += it }
            val id = ids.getValue(declaration)
            val listing = pages.filter { id in it.api }
            val page = listing.firstOrNull { it.key == pageKeyOf(name) } ?: listing.firstOrNull()
                ?: throw GradleException(
                    "${where(declaration)}: no page of the sample app documents ${declaration.name}, so the " +
                        "documents for coding assistants would have no page for the component $name. Name it in the " +
                        "`api` of its page's @DemoPage"
                )
            val overloads = found
                .filter { (_, other) ->
                    other.kind == "fun" && other.name == declaration.name && other.receiver == null &&
                        other.source.packageName == declaration.source.packageName
                }
                .map { ids.getValue(it.declaration) }
            AiComponent(
                name = name,
                function = declaration.name,
                category = arguments.string("category", 1).orEmpty(),
                description = words.description,
                keywords = words.keywords,
                module = module,
                packageName = declaration.source.packageName,
                declaration = id,
                overloads = listOf(id) + (overloads - id),
                parts = found
                    .filter { (_, part) -> part.annotation(PART)?.let { partOf(it.arguments) } == name }
                    .map { ids.getValue(it.declaration) },
                page = page.key,
                tags = tagsOf(declaration),
                snippets = declaration.annotations.filter { it.name == SNIPPET }.map { annotation ->
                    val read = AnnotationArguments.read(annotation.arguments)
                    AiSnippet(
                        title = read.string("title", 0).orEmpty(),
                        code = read.string("code", 1).orEmpty().replace(DOLLAR) { "$" }.trimIndent().trim()
                    )
                }
            )
        }
        if (untranslated.isNotEmpty()) {
            throw GradleException(
                "These components have no Turkish of their description or of their keywords, which the documents " +
                    "for coding assistants say in Turkish and a search in Turkish finds them by " +
                    "(${untranslated.size} in all). `./gradlew :app:generateDemoCatalog` writes their files as they " +
                    "are to be under app/build/reports/demoCatalog/translations/tr:\n" +
                    untranslated.take(LISTED).joinToString("\n")
            )
        }
        val order = navigation.pages.map { it.key }
        return components.sortedWith(compareBy<AiComponent> { order.indexOf(it.page) }.thenBy { it.name })
    }

    private fun partOf(arguments: String?): String? = AnnotationArguments.read(arguments).string("of", 0)

    /**
     * What the annotation of the component [name] says, [written], in the catalogue's language: in Turkish, its
     * description and its keywords as [turkish] has them, and as written where it has neither, which is told to
     * [untranslated] by the file theirs belong in.
     */
    private fun wordsOf(
        declaration: Declaration,
        name: String,
        written: ComponentWords,
        untranslated: (String) -> Unit
    ): ComponentWords {
        val translations = turkish?.takeIf { language == AiLanguage.Turkish } ?: return written
        val path = declaration.source.path
        val description = translations.find(path, written.description)
        val keywords = translations.find(path, written.keywordLine)?.let(ComponentWords::keywordsOf)
        if (description == null || keywords == null) {
            untranslated("${translations.fileOf(path)}: $name")
            return written
        }
        checkKeywords(declaration, name, keywords, AiLanguage.Turkish)
        return ComponentWords(description, keywords)
    }

    /**
     * Stops the build on a component a search would not find by its keywords in [language]: one that gives none, one
     * with a keyword a search does not match as it is written, not in lower case or with room at its ends, and one
     * that gives a keyword twice.
     */
    private fun checkKeywords(
        declaration: Declaration,
        name: String,
        keywords: List<String>,
        language: AiLanguage
    ) {
        val pattern = if (language == AiLanguage.Turkish) TURKISH_KEYWORD else KEYWORD
        val unwritten = keywords.filterNot(pattern::matches)
        val wrong = when {
            keywords.isEmpty() -> "gives no keywords"
            unwritten.isNotEmpty() -> "has keywords that are not lower case words: ${unwritten.joinToString()}"
            keywords.size != keywords.distinct().size -> "gives a keyword twice"
            else -> return
        }
        val rule = if (language == AiLanguage.Turkish) {
            "In Turkish, in its source's file of translations,"
        } else {
            "In English, as the annotation's KDoc says,"
        }
        throw GradleException(
            "${where(declaration)}: the @$COMPONENT of $name $wrong. $rule its keywords are the words someone " +
                "looking for it would use that its name does not say, in lower case"
        )
    }

    /**
     * The names a component's automation tags start with, as its documentation says them: what its `tagKey` says,
     * `Sheet` and `SheetClose` of "the sheet is `Sheet_<tagKey>`, its close button `SheetClose_<tagKey>`", or where
     * that says none, what the component's own text says. The code builds them in ways no reader without a compiler
     * follows, from a name a caller passes on among them.
     */
    private fun tagsOf(declaration: Declaration): List<String> {
        val said = Documentation.of(declaration.doc)
        val ofTheKey = said.named[TAG_KEY]
            ?: declaration.parameters.firstOrNull { it.name == TAG_KEY }?.let { Documentation.of(it.doc).text }

        fun tagsIn(text: String?): List<String> =
            TAG.findAll(text.orEmpty()).map { it.groupValues[1] }.distinct().toList()
        return tagsIn(ofTheKey).ifEmpty { tagsIn(said.text) }
    }

    /**
     * Stops the build on an argument of a component's examples that no form of what it is given to has: the
     * compiler never reads them, and an example that calls a component as it no longer is would be copied as it is.
     * [declarations] are the library's, which the calls are read against ([LibraryForms]).
     */
    private fun checkSnippets(
        components: List<AiComponent>,
        declarations: List<AiDeclaration>
    ) {
        val check = SnippetCheck(LibraryForms(declarations)::of)
        val problems = components.flatMap { component ->
            component.snippets.flatMap { snippet ->
                check.problemsIn(snippet.code).map { "${component.function}, \"${snippet.title}\": $it" }
            }
        }
        if (problems.isEmpty()) return
        throw GradleException(
            "The examples of @$SNIPPET call the library as it is not:\n" + problems.joinToString("\n")
        )
    }

    // The icons.

    private fun iconsOf(): List<AiIcon> {
        val icons = found.map { it.declaration }.firstOrNull { it.name == ICONS && it.kind == "object" }
            ?: return emptyList()
        // An icon is named with a capital; the list of them all, `all`, is no icon.
        return icons.members.filter { it.kind == "val" && it.name.first().isUpperCase() }.map { icon ->
            AiIcon(
                name = icon.name,
                description = documentationOf(icon.doc, icon).text,
                mirrored = MIRRORED.containsMatchIn(icon.text)
            )
        }
    }

    private fun where(declaration: Declaration): String = "${declaration.source.path}:${declaration.line}"

    private companion object {
        const val COMPOSABLE = "Composable"
        const val DEPRECATED = "Deprecated"
        const val COMPONENT = "PantrixComponent"
        const val PART = "PantrixComponentPart"
        const val SNIPPET = "PantrixExample"
        const val PAGE = "DemoPage"
        const val EXAMPLE = "DemoExample"
        const val ICONS = "PantrixIcons"
        const val TYPEALIAS = "typealias"
        const val GETTER = "get()"

        /** The packages of the sample app itself: what an example calls of them is no import of an app's. */
        const val APP = "com.pantrixui.android.demo."

        /** How much of an untranslated text says which one it is, and how many of them the build lists. */
        const val START = 80
        const val LISTED = 20

        val TYPES = setOf("class", "object", "interface")

        /** The modifiers that say what a declaration is, beyond who may call it. */
        val SHOWN_MODIFIERS = setOf(
            "data",
            "sealed",
            "abstract",
            "open",
            "value",
            "inline",
            "suspend",
            "operator",
            "infix",
            "const",
            "lateinit",
            "fun"
        )

        /**
         * The functions code calls by an operator and never by their names: `getValue` and `setValue` of
         * `var count by remember { … }`. Their imports are kept for whatever code may use them.
         */
        val OPERATORS = setOf(
            "getValue",
            "setValue",
            "provideDelegate",
            "plus",
            "minus",
            "times",
            "div",
            "rem",
            "unaryMinus",
            "unaryPlus",
            "not",
            "inc",
            "dec",
            "contains",
            "get",
            "set",
            "invoke",
            "iterator",
            "compareTo",
            "rangeTo",
            "rangeUntil",
            "plusAssign",
            "minusAssign"
        )

        /** The groups of ktlint's import order after every other import. */
        val IMPORT_ORDER = listOf("java.", "javax.", "kotlin.")

        /** A constructor besides the primary one, at the first column of a class's body, with nothing that hides it. */
        val CONSTRUCTOR = Regex("""^(?:public\s+)?constructor\s*\(""", RegexOption.MULTILINE)

        /** Up to the bracket that opens the type parameters of a function or a class. */
        val TYPE_PARAMETERS = Regex("""\bfun\s*<|\b(?:class|interface)\s+\w+\s*<""")

        /** The parameter a component's automation tags are keyed by, and a tag as its documentation writes one. */
        const val TAG_KEY = "tagKey"
        val TAG = Regex("""`(\w+)_<tagKey>`""")

        /** How a raw string writes a dollar sign, which is all a template may be in an annotation's constant. */
        val DOLLAR = Regex("""\$\{'\$'}|\$\{"\$"}""")

        /** A keyword as a search matches it: lower case words, one space or one mark between two of them. */
        val KEYWORD = Regex("""[a-z0-9]+(?:[ +.-][a-z0-9]+)*""")

        /** A keyword in Turkish: the same, of any small letter, `ç`, `ğ` and `ı` among them. */
        val TURKISH_KEYWORD = Regex("""[\p{Ll}0-9]+(?:[ +.-][\p{Ll}0-9]+)*""")

        /** An icon that is mirrored in a language read from right to left. */
        val MIRRORED = Regex("""\bautoMirror\s*=\s*true\b""")

        /** A type as an id names it: without its type arguments and without the mark that it takes `null`. */
        fun simpleTypeOf(written: String): String = written.substringBefore('<').trim().removeSuffix("?").trim()
    }
}
