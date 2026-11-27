package com.pantrixui.android.plugins.ai

/**
 * A language the documents for coding assistants are written in.
 *
 * @property folder where its documents stand among the documents, ending in a slash: the Turkish in a folder of their
 *   own, the English in none.
 */
internal enum class AiLanguage(
    val folder: String
) {
    /** The library's own language, and the documents' first. */
    English(""),

    /** The sample app's own language: its pages as it writes them, and the library's documentation where translated. */
    Turkish("tr/")
}

/**
 * Pantrix UI Android as a coding assistant is told of it: the library's modules, the sample app's pages with their
 * examples, the components, and every public declaration with what its documentation says. It is in one language
 * ([AiLanguage]): in English, as the library's documentation is written and the sample app's own texts are read in
 * their English ([AiCatalogReader]), or in Turkish, as the sample app writes its pages.
 *
 * @property version the version the library is published under.
 * @property modules the library's modules, each an artifact an app depends on.
 * @property categories the groups the sample app shows its pages in, in its order.
 * @property pages the sample app's pages, in its order.
 * @property components every component, in the order of its page and then of its name.
 * @property declarations every public declaration of the library, by module and then as its sources have them.
 * @property icons the icons the library draws with, as `PantrixIcons` declares them.
 */
internal class AiCatalog(
    val version: String,
    val modules: List<AiModule>,
    val categories: List<AiCategory>,
    val pages: List<AiPage>,
    val components: List<AiComponent>,
    val declarations: List<AiDeclaration>,
    val icons: List<AiIcon>
)

/**
 * A module of the library.
 *
 * @property name its name, the last part of its artifact: `components`.
 * @property artifact what an app depends on: `com.pantrixui.android:components`.
 * @property description what it is for, as its build says.
 * @property packages the packages its public declarations are in, in order.
 */
internal class AiModule(
    val name: String,
    val artifact: String,
    val description: String,
    val packages: List<String>
)

/**
 * A group of pages, as the sample app's menu shows them.
 *
 * @property key how a page names it: the group's name in lower case, `elements`.
 * @property title its name.
 * @property summary the line the catalogue writes under its title.
 */
internal class AiCategory(
    val key: String,
    val title: String,
    val summary: String
)

/**
 * A page of the sample app: a component's, or a page of the theme, the window or a service.
 *
 * @property key its key, the end of the page's link, `date-picker`, and the name of its Markdown file.
 * @property title its name.
 * @property category the key of its group.
 * @property summary what it is for, a paragraph or more.
 * @property features what it can do, one item each, in its order.
 * @property api the ids of the declarations it documents, in its order.
 * @property examples its examples, in its order.
 */
internal class AiPage(
    val key: String,
    val title: String,
    val category: String,
    val summary: String,
    val features: List<String>,
    val api: List<String>,
    val examples: List<AiExample>
) {
    /** The names of the components it is the page of, `Button`: the reader fills them in once it has read them. */
    var components: List<String> = emptyList()
}

/**
 * An example of a page: code the sample app draws, so code that compiles.
 *
 * @property name the composable of the sample app it is.
 * @property title what it shows, in a few words.
 * @property description what the page says of it.
 * @property imports what its code imports, each by its full name, as an import line names it.
 * @property code its code: the body of the composable, and under it every declaration of the sample app's examples it
 *   calls, so that it holds all a reader needs but the imports.
 * @property appNames what its code calls of the sample app itself, with what each is: an app has none of them.
 * @property windowed whether it reads the window: its look depends on the window's size.
 * @property folds whether it reads the window's folds too.
 */
internal class AiExample(
    val name: String,
    val title: String,
    val description: String,
    val imports: List<String>,
    val code: String,
    val appNames: List<AiAppName>,
    val windowed: Boolean,
    val folds: Boolean
)

/**
 * Something of the sample app itself that an example calls.
 *
 * @property name what the code calls it by.
 * @property description what the app says of it.
 */
internal class AiAppName(
    val name: String,
    val description: String
)

/**
 * A component, as the annotation on its primary overload describes it.
 *
 * @property name its name without `Pantrix`, `Button`.
 * @property function the composable it is, `PantrixButton`.
 * @property category the group of packages it is in under `com.pantrixui.android.components`, `elements`.
 * @property description one sentence on what it is for.
 * @property keywords the words someone looking for it would use that its name does not say, in lower case.
 * @property module the module it is in.
 * @property packageName the package it is in.
 * @property declaration the id of its primary overload.
 * @property overloads the ids of all its overloads, the primary one first.
 * @property parts the ids of the composables that are parts of it.
 * @property page the key of its page.
 * @property tags the names its automation tags start with, as its documentation says them: `Sheet` and `SheetClose`,
 *   for `Sheet_<tagKey>` and `SheetClose_<tagKey>`. The first is the component's own.
 * @property snippets the short examples its annotations carry.
 */
internal class AiComponent(
    val name: String,
    val function: String,
    val category: String,
    val description: String,
    val keywords: List<String>,
    val module: String,
    val packageName: String,
    val declaration: String,
    val overloads: List<String>,
    val parts: List<String>,
    val page: String,
    val tags: List<String>,
    val snippets: List<AiSnippet>
)

/**
 * A short example a component's annotation carries: code a reader could paste into a composable, which the compiler
 * never reads.
 *
 * @property title what it shows.
 * @property code the code.
 */
internal class AiSnippet(
    val title: String,
    val code: String
)

/**
 * A declaration of the library: a top-level one, or a member of a type.
 *
 * @property id how the rest of the catalogue names it: its package and its name, and an extension's type before its
 *   name, with the types of a function's parameters after it where several declarations would share the id. A type
 *   nested in another has its name after its type's id, and a member that is no type has none.
 * @property kind `function`, `property`, `class`, `interface`, `object`, `enum`, `annotation` or `typealias`.
 * @property modifiers what is written before it and says more than who may call it, `data`, `sealed`, `suspend`, and
 *   `var` for a property a caller can set.
 * @property composable whether it is a composable function.
 * @property receiver the type an extension is declared on, as written.
 * @property signature what it declares, as written, with the values of the constants its defaults name.
 * @property type a property's type, as written.
 * @property value what a constant is.
 * @property description what its documentation says.
 * @property returns what a function's documentation says it gives back.
 * @property deprecated what its deprecation says, where it is deprecated.
 * @property parameters a function's or a primary constructor's parameters.
 * @property constructors a class's other constructors.
 * @property entries an enum's entries.
 * @property members what a type declares for its callers: properties, functions and the types inside it.
 * @property companion what is called on a type's own name, `Type.Default`.
 * @property module the module of a top-level declaration.
 * @property packageName the package of a top-level declaration.
 * @property source the file of a top-level declaration, from the root of the repository, and its line.
 * @property component the name of the component a composable is the primary overload of.
 * @property partOf the name of the component a composable is a part of.
 */
internal class AiDeclaration(
    val id: String?,
    val name: String,
    val kind: String,
    val modifiers: List<String>,
    val composable: Boolean,
    val receiver: String?,
    val signature: String,
    val type: String?,
    val value: String?,
    val description: String,
    val returns: String,
    val deprecated: String?,
    val parameters: List<AiParameter>,
    val constructors: List<AiConstructor>,
    val entries: List<AiEntry>,
    val members: List<AiDeclaration>,
    val companion: List<AiDeclaration>,
    val module: String? = null,
    val packageName: String? = null,
    val source: AiSource? = null,
    val component: String? = null,
    val partOf: String? = null
) {
    /** The keys of the pages that document it: the reader fills them in once it has read the pages. */
    var pages: List<String> = emptyList()
}

/**
 * A parameter of a function or a constructor.
 *
 * @property type its type, as written.
 * @property kind what its type asks of a caller, in a word ([TypeKinds]).
 * @property nullable whether its type takes `null`.
 * @property vararg whether it takes any number of arguments.
 * @property default what it is where the caller gives nothing, as written, with the values of the constants it names.
 *   Null for one a caller has to give.
 * @property defaultNote what the library says of a function its default calls that a caller cannot see.
 * @property ref the id of the library's type a caller builds a value of for it: its own type, or the type of what a
 *   list or a map of it holds.
 * @property description what the documentation says of it.
 */
internal class AiParameter(
    val name: String,
    val type: String,
    val kind: String,
    val nullable: Boolean,
    val vararg: Boolean,
    val default: String?,
    val defaultNote: String,
    val ref: String?,
    val description: String
)

/**
 * A constructor of a class besides its primary one.
 *
 * @property signature what it declares, as written.
 * @property description what its documentation says.
 * @property parameters its parameters.
 */
internal class AiConstructor(
    val signature: String,
    val description: String,
    val parameters: List<AiParameter>
)

/**
 * An entry of an enum.
 *
 * @property description what its documentation says.
 */
internal class AiEntry(
    val name: String,
    val description: String
)

/**
 * Where a declaration is written.
 *
 * @property path the file, from the root of the repository.
 * @property line the line its declaration starts on, counted from one.
 */
internal class AiSource(
    val path: String,
    val line: Int
)

/**
 * An icon of `PantrixIcons`.
 *
 * @property name its name, `PantrixIcons.<name>`.
 * @property description what it shows, and what it is for.
 * @property mirrored whether it is drawn mirrored in a language read from right to left.
 */
internal class AiIcon(
    val name: String,
    val description: String,
    val mirrored: Boolean
)
