package com.pantrixui.android.annotations

/**
 * Marks a composable as a Pantrix component and describes it for tooling.
 *
 * Every component carries one, on its primary overload, with two or more [PantrixExample]s, and a new component gets
 * them in the same change. detekt's `UnmarkedComponent` checks that every component carries them, and the demo
 * catalogue and the documents for coding assistants are written from them: a component's name, group, description and
 * keywords are what a reader is told of it first, and its examples what they copy. They are written with the component
 * because the description is cheapest to capture from the person who wrote it, while the reasons are still in their
 * head: one written later says what the code does rather than what the component is for.
 *
 * Binary retention, so a tool can read them from a published library's classes as well as from sources in the same
 * build.
 *
 * @property name the component's name without the `Pantrix` prefix, e.g. `Button`
 * @property category the package group under `com.pantrixui.android.components` it lives in, e.g. `elements`
 * @property description one sentence on what it is for, not how it is drawn
 * @property keywords the words someone looking for the component would use that its name does not say, so that a
 *   search finds it by them: what other design systems and platforms call it, and what it is used for, e.g. `toast`
 *   and `undo` for a snackbar. Three to eight, in English and in lower case; a keyword of more than one word has a
 *   space between them.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
@MustBeDocumented
public annotation class PantrixComponent(
    public val name: String,
    public val category: String,
    public val description: String,
    public val keywords: Array<String>
)

/**
 * A usage example for a [PantrixComponent]. Repeatable: a component carries two or more.
 *
 * [code] is a snippet a reader could paste into a composable, not a complete file. User-facing text in it comes from
 * the app's resources, `stringResource(R.string.…)`, rather than string literals, because examples are what gets
 * copied. The compiler never reads [code]: it is kept in step with the component's signature by hand.
 *
 * @property title what the example shows, in a few words
 * @property code the snippet
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
@Repeatable
@MustBeDocumented
public annotation class PantrixExample(
    public val title: String,
    public val code: String
)

/**
 * Marks a public composable as a part of a component, in place of [PantrixComponent]: a variant of it, or a piece that
 * is only used inside it, such as a menu's item or a divider drawn across.
 *
 * A part has no examples of its own: its component's examples show it. detekt's `UnmarkedComponent` accepts it where
 * it would ask for a [PantrixComponent].
 *
 * @property of the name of the component it belongs to, without the `Pantrix` prefix, e.g. `Menu`
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
@MustBeDocumented
public annotation class PantrixComponentPart(
    public val of: String
)
