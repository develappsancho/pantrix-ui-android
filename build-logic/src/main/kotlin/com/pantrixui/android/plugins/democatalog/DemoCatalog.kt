package com.pantrixui.android.plugins.democatalog

import org.gradle.api.GradleException

/** A component's page of the sample app, as its sources describe it, in both of the app's languages. */
internal class PageSpec(
    val component: String,
    val summary: Bilingual,
    val features: List<Bilingual>,
    val examples: List<ExampleSpec>,
    val api: List<ApiSpec>
)

/**
 * One example of a page: a composable of the sample app, what its documentation says of it, and its own code.
 *
 * @property function the composable as it is written, in Turkish, by its full name.
 * @property english its twin, the same composable with its words in English ([SampleTwin]), by its full name.
 * @property code what each of the two is made of.
 * @property events whether its code reports what happens in it to its card, which then draws the line that says so.
 * @property appNames what its code calls that is the sample app's own and not the library's, in the order the code
 *   comes to them: a reader who copies the code has none of them, and the app says so beside it, with what each is.
 * @property windowed whether it reads the window, as its annotation says: its card then lets the reader choose one.
 * @property folds whether it reads the fold too, as its annotation says: its card then offers windows that fold.
 */
internal class ExampleSpec(
    val name: String,
    val function: String,
    val english: String,
    val title: Bilingual,
    val description: Bilingual,
    val code: Bilingual,
    val events: Boolean,
    val windowed: Boolean,
    val appNames: List<AppNameSpec> = emptyList(),
    val folds: Boolean = false
)

/**
 * Something of the sample app itself that an example's code calls: its name, and what the app says of it where it is
 * declared, the first paragraph of the documentation above it. Nothing where it has none.
 */
internal class AppNameSpec(
    val name: String,
    val description: Bilingual = Bilingual.None
)

/**
 * One declaration of the library a page documents: what it is, as written, and what its documentation says.
 *
 * @property returns what the documentation of a function says it gives back, in its `@return`. Nothing for a
 *   function that says nothing of it, and for what is no function.
 */
internal class ApiSpec(
    val name: String,
    val kind: String,
    val description: Bilingual,
    val signature: String,
    val parameters: List<ApiParameterSpec>,
    val returns: Bilingual = Bilingual.None
)

/**
 * A parameter of a function, a property of a class, or an entry of an enum, which has no type. A function of a type
 * is listed as one too, by all it declares.
 *
 * @property default what it is where the caller gives nothing, as written, with the value of a constant the caller
 *   cannot see in the constant's place.
 * @property defaultNote what the library says of a function its default calls that the caller cannot see: a default
 *   such as `tone.icon()` names something a reader cannot look up.
 * @property returns what the documentation of a function of a type says it gives back, in its `@return`. Nothing for
 *   one that says nothing of it, and for what is no function.
 */
internal class ApiParameterSpec(
    val name: String,
    val type: String,
    val default: String?,
    val description: Bilingual,
    val defaultNote: Bilingual = Bilingual.None,
    val returns: Bilingual = Bilingual.None
)

/**
 * Reads the sample app's catalogue out of its sources.
 *
 * A page is an object annotated `@DemoPage`: the documentation above it is the page's summary, and its list items
 * the component's features. An example is a composable annotated `@DemoExample`: the documentation above it is what
 * the app says of the example, and its body the code the app shows. What a page documents of the library is looked
 * up by name in [library], the library's own sources, so that the app shows the signatures and the documentation as
 * they are written and not a copy of them.
 *
 * Everything is read in both of the app's languages. The library's documentation is English and [turkish] has its
 * Turkish; the app's own pages and examples are Turkish and [english] has their English, the words in an example's
 * code among them ([SampleTwin]).
 */
internal class DemoCatalogReader(
    private val samples: List<KotlinSource>,
    library: List<KotlinSource>,
    private val turkish: Translations = Translations(emptyMap()),
    private val english: Translations = Translations(emptyMap(), under = Translations.DEMO)
) {
    /**
     * The files of the examples, each with its English twin: every file of a package that holds a page or an
     * example, since what an example calls of its package is written beside it.
     */
    val twins: List<SampleTwin> by lazy {
        val packages = samples
            .filter { source -> source.declarations.any { it.isOfTheCatalogue } }
            .map { it.packageName }
            .toSet()
        samples.filter { it.packageName in packages }.map { source ->
            SampleTwin(source, english) { name -> parameters[name].orEmpty() }
        }
    }

    /**
     * The packages of the app that hold no page and no example: what an example calls of one of them is the app's
     * own, and no reader of its code has it.
     */
    private val appPackages: Set<String> by lazy {
        samples.map { it.packageName }.toSet() - twins.map { it.source.packageName }.toSet()
    }

    /** The library's declarations, what a caller can see and what it cannot, by name. */
    private val index = LibraryIndex(library)

    /** The library's components: each one's primary overload, which carries `@PantrixComponent`. */
    private val components: List<Declaration> = library.flatMap { source ->
        source.declarations.filter { it.annotation(ComponentWords.ANNOTATION) != null }
    }

    /**
     * The parameters of what the library declares for its callers, by the name it is called by and in their order:
     * a function's, a class's constructor's, and those of a type's own functions. A twin asks them which of a call's
     * strings name something ([SampleTwin]).
     */
    private val parameters: Map<String, List<List<String>>> by lazy {
        val declared = index.api.values.flatten()
        (declared + declared.flatMap { it.members }).groupBy({ it.name }) { declaration ->
            declaration.parameters.map { it.name }
        }
    }

    fun read(): List<PageSpec> {
        // A component's words are asked for although no page shows them: the documents for coding assistants say
        // them in Turkish (AiCatalogReader), so a file the report writes keeps them, and one left out is counted.
        components.forEach { declaration ->
            ComponentWords.of(declaration)?.let { words ->
                turkish.find(declaration.source.path, words.description)
                turkish.find(declaration.source.path, words.keywordLine)
            }
        }
        val examples = samples.flatMap { source -> source.declarations.mapNotNull { exampleOf(it) } }
        val pages = samples.flatMap { source -> source.declarations.filter { it.annotation(PAGE) != null } }
        val repeated = pages.groupBy { componentOf(it, PAGE) }.filterValues { it.size > 1 }.keys
        if (repeated.isNotEmpty()) throw GradleException("More than one @$PAGE for: ${repeated.joinToString()}")
        val known = pages.map { componentOf(it, PAGE) }.toSet()
        examples.firstOrNull { it.first !in known }?.let { (component, example) ->
            throw GradleException("${example.function} is an example of $component, which has no @$PAGE")
        }
        examples.groupBy { (component, example) -> component to tagKeyOf(example.name) }
            .values
            .firstOrNull { it.size > 1 }
            ?.let { same ->
                val names = same.joinToString(" and ") { it.second.name }
                throw GradleException(
                    "$names would share a test tag on the page of ${same.first().first}: the app tags an example's " +
                        "card by its name, a tag keeps the first $TAG_KEY_LENGTH characters of it, and theirs are " +
                        "the same"
                )
            }
        return pages.map { page ->
            val component = componentOf(page, PAGE)
            val said = Documentation.of(page.doc)
            val path = page.source.path
            PageSpec(
                component = component,
                summary = inEnglish(path, said.paragraphs.joinToString(Documentation.BLOCK_GAP)),
                features = said.bullets.map { inEnglish(path, it) },
                examples = examples.filter { it.first == component }.map { it.second },
                api = AnnotationArguments.read(page.annotation(PAGE)?.arguments)
                    .strings("api", 1)
                    .flatMap { apiOf(it, page) }
            )
        }
    }

    private fun exampleOf(declaration: Declaration): Pair<String, ExampleSpec>? {
        val annotation = declaration.annotation(EXAMPLE) ?: return null
        val arguments = AnnotationArguments.read(annotation.arguments)
        val where = where(declaration)
        if (declaration.kind != "fun" || "private" in declaration.modifiers || declaration.parameters.isNotEmpty()) {
            throw GradleException("$where: an example is a function without parameters that is not private")
        }
        val title = arguments.string("title", 1) ?: throw GradleException("$where: an example has a title")
        val body = declaration.body ?: throw GradleException("$where: an example has a body")
        val uses = arguments.strings("uses", 2)
        uses.firstOrNull { name -> declaration.source.declarations.none { it.name == name } }?.let { name ->
            throw GradleException("$where: uses $name, which its file does not declare")
        }
        val packageName = declaration.source.packageName
        val code = codeOf(declaration, uses)
        val path = declaration.source.path
        val twin = twins.first { it.source === declaration.source }
        if (EVENTS !in code) {
            // The card draws its line for code that names the events, and this example's does not: what a helper
            // of its file reports for it would be told to nobody, and nothing would say so.
            val named = NAME_IN_CODE.findAll(body).map { it.value }.toSet()
            declaration.source.declarations
                .firstOrNull { it !== declaration && EVENTS in it.text && it.name in named }
                ?.let { helper ->
                    throw GradleException(
                        "$where: reports what happens in it through ${helper.name}, which its code does not show, " +
                            "so its card would draw no line for it: name ${helper.name} in uses"
                    )
                }
        }
        val example = ExampleSpec(
            name = declaration.name,
            function = if (packageName.isEmpty()) declaration.name else "$packageName.${declaration.name}",
            english = "${twin.packageName}.${declaration.name}",
            title = inEnglish(path, title),
            description = inEnglish(path, Documentation.of(declaration.doc).text),
            code = Bilingual(tr = code, en = codeOf(twin.read.declarations.first { it.isThe(declaration) }, uses)),
            // An example says nothing of this itself: what it calls says it.
            events = EVENTS in code,
            windowed = arguments.flag("windowed", 3),
            appNames = appNamesIn(declaration.source, code),
            folds = arguments.flag("folds", 4)
        )
        return componentOf(declaration, EXAMPLE) to example
    }

    /**
     * The code [example] is shown by: its body, under it what it [uses] in the order they are named, and under those
     * every other declaration its file keeps to itself that the code so far names. A reader who copies an example
     * has what it calls: a list it reads from, a helper it draws with. A helper with two forms is shown in both: the
     * example may call either.
     */
    private fun codeOf(
        example: Declaration,
        uses: List<String>
    ): String {
        val file = example.source.declarations
        val shown = uses.flatMap { name -> file.filter { it.name == name } }.distinct().toMutableList()
        val kept = file.filter { "private" in it.modifiers }
        var named = KotlinSource(example.source.path, example.text).names + shown.flatMap(::namesIn)
        while (true) {
            val more = kept.filter { it !in shown && it.name in named }
            if (more.isEmpty()) break
            shown += more
            named = named + more.flatMap(::namesIn)
        }
        return (listOf(example.body.orEmpty()) + shown.map { it.text }).joinToString(Documentation.BLOCK_GAP)
    }

    /**
     * What [code], the code an example of [file] is shown by, calls of the app itself: the names the file imports
     * from a package of the app that holds no example, where the code calls them by themselves. A member of one of
     * them, `style.title`, is not named for itself: what it is a member of is. Each comes with what the app says of
     * it where it is declared.
     *
     * A name no source of the app declares is one the build writes for it, as Android writes `R`, the app's
     * resources: every app has its own, and it is not named.
     */
    fun appNamesIn(
        file: KotlinSource,
        code: String
    ): List<AppNameSpec> = KotlinSource(file.path, code).standing
        .filter { file.imports[it] in appPackages }
        .mapNotNull { name ->
            val declarations = samples
                .filter { it.packageName == file.imports[name] }
                .flatMap { it.declarations }
                .filter { it.name == name }
            if (declarations.isEmpty()) return@mapNotNull null
            val declared = declarations.firstOrNull { it.doc != null }
            val said = declared?.let { Documentation.of(it.doc).paragraphs.firstOrNull() }.orEmpty()
            AppNameSpec(name, if (declared == null) Bilingual.None else inEnglish(declared.source.path, said))
        }

    private fun namesIn(declaration: Declaration): Set<String> =
        KotlinSource(declaration.source.path, declaration.text).names

    /** Whether it is [other] as another reading of the same file has it: the twin's example of the same name. */
    private fun Declaration.isThe(other: Declaration): Boolean = name == other.name && kind == other.kind

    /** [text], which the app's source at [path] says in Turkish, with its English. */
    private fun inEnglish(
        path: String,
        text: String
    ): Bilingual = if (text.isEmpty()) Bilingual.None else Bilingual(tr = text, en = english.of(path, text))

    /** [text], which the library's source at [path] says in English, with its Turkish. */
    private fun inTurkish(
        path: String,
        text: String
    ): Bilingual = if (text.isEmpty()) Bilingual.None else Bilingual(en = text, tr = turkish.of(path, text))

    private fun componentOf(
        declaration: Declaration,
        annotation: String
    ): String = AnnotationArguments.read(declaration.annotation(annotation)?.arguments).entry("component", 0)
        ?: throw GradleException("${where(declaration)}: @$annotation names its component first")

    private fun apiOf(
        name: String,
        page: Declaration
    ): List<ApiSpec> {
        // An extension is asked for with what it is declared on, `ButtonVariant.colors`: its own name alone is one
        // many of them share.
        val on = name.substringBeforeLast('.', missingDelimiterValue = "").ifEmpty { null }
        val declared = index.api[name.substringAfterLast('.')].orEmpty().filter { it.receiver == on }
        if (declared.isEmpty()) throw GradleException("${where(page)}: the library declares no public $name")
        return declared.map { declaration ->
            val said = Documentation.of(declaration.doc)
            val path = declaration.source.path
            val composable = if (declaration.annotation("Composable") != null) "@Composable\n" else ""
            ApiSpec(
                name = name,
                kind = if ("enum" in declaration.modifiers) "enum" else declaration.kind,
                description = withThrows(inTurkish(path, said.text), path, said),
                signature = composable + index.withValues(declaration.signature, declaration),
                // An enum is its values first: what each of them holds comes after them.
                parameters = declaration.enumEntries.map { (entry, doc) ->
                    val told = inTurkish(path, Documentation.of(doc).text)
                    ApiParameterSpec(entry, type = "", default = null, description = told)
                } + declaration.parameters.map { parameter ->
                    val told = said.named[parameter.name] ?: Documentation.of(parameter.doc).text
                    ApiParameterSpec(
                        name = parameter.name,
                        type = parameter.type,
                        default = parameter.default?.let { index.withValues(it, declaration) },
                        description = inTurkish(path, told),
                        defaultNote = noteOn(parameter.default.orEmpty(), declaration)
                    )
                } + declaration.members.map { memberOf(it, said, declaration) } +
                    declaration.companionMembers.map { memberOf(it, said, declaration, onTheType = true) },
                returns = returnsOf(declaration, said)
            )
        }
    }

    /**
     * What [said], the documentation of [declared], says [declared] gives back, with its Turkish. The tag is a
     * function's: what a class or a property writes under it is not shown, and no Turkish is asked for it.
     */
    private fun returnsOf(
        declared: Declaration,
        said: Documentation
    ): Bilingual = if (declared.kind == "fun") inTurkish(declared.source.path, said.returns) else Bilingual.None

    /**
     * A member of a type as the app lists it under the type's own properties: a property by its name and its type, a
     * function or a type inside it by all it declares, on one line. A state holder is what its functions do, `show`,
     * `submit`, and a sealed type is its cases: a list of a constructor's parameters alone would leave both out.
     *
     * What is said of a property may stand in a tag of the type's own comment, [of], where the property has none. A
     * function's own parameters are said under what it does, each as an item: a list has no row for them. What it
     * gives back is kept apart from those: the app says it under them, as one more item, in words of its own.
     *
     * A member of the type's companion is called on the type's name ([onTheType]), and is listed as it is called:
     * `Type.Default`, `Type.of(…)`.
     */
    private fun memberOf(
        member: Declaration,
        of: Documentation,
        type: Declaration,
        onTheType: Boolean = false
    ): ApiParameterSpec {
        val path = type.source.path
        val documented = Documentation.of(member.doc)
        val said = documented.text.ifEmpty { of.named[member.name].orEmpty().takeUnless { onTheType }.orEmpty() }
        val on = if (onTheType) "${type.name}." else ""
        return if (member.kind in KotlinSource.MEMBERS && member.kind != "fun") {
            // A property with a getter of its own declares it on the next line, and one that is delegated says what
            // to after its type: neither is a part of the type.
            val type = member.signature.lines().first().substringAfter(':', "").substringBefore(" by ").trim()
            ApiParameterSpec(on + member.name, type, default = null, description = inTurkish(path, said))
        } else {
            val written = index.withValues(member.signature.oneLine(), type)
            // What is called on the type's name is written as the call is: the name first, with no `fun` before it.
            val declared = if (onTheType) written.replaceFirst(FUN, on) else written
            val parameters = member.parameters.mapNotNull { parameter ->
                val told = documented.named[parameter.name].orEmpty()
                if (told.isEmpty()) null else parameter.name to inTurkish(path, told)
            }
            val description = withThrows(withItems(inTurkish(path, said), parameters), path, documented)
            ApiParameterSpec(
                name = declared,
                type = "",
                default = null,
                description = description,
                returns = returnsOf(member, documented)
            )
        }
    }

    /** [on], and under it a paragraph for each `@throws` of [said]: what is thrown, and when. */
    private fun withThrows(
        on: Bilingual,
        path: String,
        said: Documentation
    ): Bilingual {
        if (said.throws.isEmpty()) return on
        val thrown = said.throws.map { inTurkish(path, it) }

        fun under(
            text: String,
            paragraphs: List<String>
        ): String = (listOf(text) + paragraphs).filter(String::isNotEmpty).joinToString(Documentation.BLOCK_GAP)
        return Bilingual(
            tr = under(on.tr, thrown.map { "**Fırlatır:** ${it.tr}" }),
            en = under(on.en, thrown.map { "**Throws:** ${it.en}" })
        )
    }

    /** [said], and under it each of [items] as an item of a list: its name as code, then what is said of it. */
    private fun withItems(
        said: Bilingual,
        items: List<Pair<String, Bilingual>>
    ): Bilingual {
        if (items.isEmpty()) return said

        fun listed(
            text: String,
            of: (Bilingual) -> String
        ): String {
            val listed = items.map { (name, told) -> "${Documentation.BULLET}`$name`: ${of(told)}" }
            return (listOf(text).filter { it.isNotEmpty() } + listed).joinToString(Documentation.BLOCK_GAP)
        }
        return Bilingual(en = listed(said.en) { it.en }, tr = listed(said.tr) { it.tr })
    }

    /**
     * What the library says of the functions [default] calls that a caller cannot see, each under its own name: the
     * only account there is of a default such as `tone.icon()`. Nothing for a default that calls none
     * ([LibraryIndex.hiddenCalls]).
     */
    private fun noteOn(
        default: String,
        from: Declaration
    ): Bilingual {
        val notes = index.hiddenCalls(default, from)
            .map { (name, function) ->
                name to inTurkish(function.source.path, Documentation.of(function.doc).text)
            }
            .filterNot { (_, said) -> said.isEmpty }
        if (notes.isEmpty()) return Bilingual.None
        return Bilingual(
            en = notes.joinToString(Documentation.BLOCK_GAP) { (name, said) -> "`$name`: ${said.en}" },
            tr = notes.joinToString(Documentation.BLOCK_GAP) { (name, said) -> "`$name`: ${said.tr}" }
        )
    }

    /** Whether it is a page of the catalogue or an example of one. */
    private val Declaration.isOfTheCatalogue: Boolean
        get() = annotation(PAGE) != null || annotation(EXAMPLE) != null

    private fun where(declaration: Declaration): String = "${declaration.source.path}:${declaration.line}"

    /**
     * What is left of an example's name in the tags the app gives its card's parts, `view_<name>`, `copy_<name>`,
     * `log_<name>`: the library writes a tag's key in lower case and keeps its first 32 characters, and the longest
     * of those prefixes takes five of them.
     */
    private fun tagKeyOf(name: String): String =
        name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(TAG_KEY_LENGTH)

    private companion object {
        const val PAGE = "DemoPage"
        const val EXAMPLE = "DemoExample"
        const val EVENTS = "LocalExampleEvents"

        /** A name of any kind, as code writes one. */
        val NAME_IN_CODE = Regex("""[A-Za-z_]\w*""")

        /** The word a function is declared with, and what stands after it up to the function's name. */
        val FUN = Regex("""\bfun\s+""")

        /** A tag keeps 32 characters of its key, and the longest prefix the app puts before the name takes five. */
        const val TAG_KEY_LENGTH = 27
    }
}
