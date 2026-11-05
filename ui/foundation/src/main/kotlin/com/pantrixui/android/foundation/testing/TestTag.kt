package com.pantrixui.android.foundation.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.runtime.remember
import androidx.compose.runtime.toString
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.TaggedNode

/**
 * Whether components put their automation tags in the semantics tree, where tests and UI automation find them, and
 * what they build a tag from.
 */
public enum class TestTagPolicy {
    /** The key — `tagKey`, or the field id in form-bound overloads — then the call-site key. */
    Stable,

    /**
     * Pantrix puts no tag in the semantics tree. A component still knows its tag, and its analytics events carry it:
     * a release build that keeps its tags out of the tree still tells its events apart. A `Modifier.testTag` the app
     * sets itself is unaffected, which is how a release build keeps the few tags an external tool depends on.
     */
    Off
}

/**
 * Whether the components here put their automation tags in the semantics tree: `PantrixTheme(testTagPolicy = …)`. Its
 * readers follow it: a tag's node takes its tag out of the tree, or puts it back, when the policy around it changes.
 */
public val LocalTestTagPolicy: ProvidableCompositionLocal<TestTagPolicy> =
    compositionLocalOf { TestTagPolicy.Stable }

/** The enclosing [TestScope] chain, e.g. `Checkout.PaymentForm`. */
public val LocalTestScope: ProvidableCompositionLocal<String?> = compositionLocalOf { null }

/**
 * Names a screen or section so tags inside it are qualified: `TestScope("LoginScreen") { ... }`.
 *
 * Nesting concatenates, which is what makes a tag readable in a test failure without the reader
 * having to know where in the tree the component sat.
 *
 * @param name the screen's or the section's name, put before the tags inside it: `LoginScreen.Button_save`.
 * @param content the screen or the section, whose components' tags [name] qualifies.
 */
@Composable
public fun TestScope(
    name: String,
    content: @Composable () -> Unit
) {
    val parent = LocalTestScope.current
    CompositionLocalProvider(
        LocalTestScope provides if (parent == null) name else "$parent.$name",
        content = content
    )
}

/**
 * Produces a component's automation tag: `Scope.Component_key`.
 *
 * The key is [tagKey] — form-bound overloads pass their field's id — and without one, the call-site
 * key: `Scope.Component#1k3z9`. **Visible text is never a source**: a tag derived from translated
 * text changes when the app runs in another language, which silently breaks every automation suite
 * the moment a second locale ships.
 *
 * There is deliberately no parameter for a finished tag. A caller that must match an id
 * an external suite already uses sets it with Compose's own `Modifier.testTag` in the component's
 * `modifier`, which replaces this tag in the semantics tree.
 *
 * The tag is built whatever the [TestTagPolicy]: the component's analytics events carry it either way, and
 * [pantrixTestTag] puts it in the semantics tree only while the policy is [TestTagPolicy.Stable].
 *
 * @param component component name, e.g. `Button`
 * @param tagKey a locale-independent developer key, e.g. `save`: written in small letters and digits, of which the
 *   tag carries the first [MAX_TAG_KEY_LENGTH]. The key of a control built on this one is made with [derivedTagKey].
 */
@Composable
public fun rememberPantrixTestTag(
    component: String,
    tagKey: String? = null
): String {
    val scope = LocalTestScope.current
    // Deterministic for a given call site, and — unlike text — identical in every language.
    val callSiteKey = currentCompositeKeyHashCode
    return remember(scope, component, tagKey, callSiteKey) {
        if (tagKey != null) {
            pantrixTestTagOf(component, tagKey, scope)
        } else {
            scoped(scope, "$component#${callSiteKey.toString(RADIX)}")
        }
    }
}

/**
 * The automation tag a component given [tagKey] carries inside [scope]: what a test, or a flow of UI automation,
 * finds it by. A `Button` given `save` is `Button_save`, and inside `TestScope("Checkout")` it is
 * `Checkout.Button_save`. [rememberPantrixTestTag] builds a keyed tag with this, so a tag built here is the one the
 * component carries.
 *
 * @param component the component's name, e.g. `Button`.
 * @param tagKey the key the component was given, as its caller wrote it: the tag writes it in small letters and
 *   digits, as the component does.
 * @param scope the chain of [TestScope]s the component stands in, e.g. `Checkout.PaymentForm`; null outside one.
 */
public fun pantrixTestTagOf(
    component: String,
    tagKey: String,
    scope: String? = null
): String = scoped(scope, "${component}_${tagKey.toTagSlug()}")

/** [tag] inside [scope]: after the scope's chain and a dot, or as it is outside a scope. */
private fun scoped(
    scope: String?,
    tag: String
): String = if (scope == null) tag else "$scope.$tag"

/**
 * Sets [tag] as the test tag while the [TestTagPolicy] where it stands is [TestTagPolicy.Stable], and nothing while it
 * is [TestTagPolicy.Off] or for null: no node at all is added to the semantics tree then.
 *
 * While the theme's diagnostics are on, a tag that two nodes of the window carry for a second and a half is reported
 * as [PantrixCheck.DuplicateTestTag]: a test that looks for it would find them both. A page transition, which shows
 * the page that goes and the one that comes with the same tags, is over before then.
 */
public fun Modifier.pantrixTestTag(tag: String?): Modifier = if (tag == null) this else this then TagElement(tag)

/** The element of a Pantrix tag's node, which sets the tag and lets the diagnostics count it. */
private data class TagElement(private val tag: String) : ModifierNodeElement<TaggedNode>() {
    override fun create(): TaggedNode = TaggedNode(tag)

    override fun update(node: TaggedNode) {
        node.retag(tag)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "testTag"
        properties["tag"] = tag
    }
}

/**
 * The key of a control that another control is built on: the select of a page size, the menu of a breadcrumb. It is
 * the outer control's own [tagKey] and, after it, [part], the name of the inner one: `orders` and `page_size` are
 * `orders_page_size`, and the select is tagged `Select_orders_page_size`.
 *
 * A tag carries no more than the first [MAX_TAG_KEY_LENGTH] characters of a key. Joined by hand, a long key would
 * lose the part's name to that cut, and two parts of one control would come to the same key. Here the outer key is
 * what gives way: it is cut as short as leaves [part] whole.
 *
 * @param tagKey the outer control's key, as its caller wrote it.
 * @param part what the inner control is in the outer one, in the letters a key is written in: `page_size`.
 */
public fun derivedTagKey(
    tagKey: String,
    part: String
): String {
    val name = part.toTagSlug()
    val own = tagKey.toTagSlug().take((MAX_TAG_KEY_LENGTH - name.length - 1).coerceAtLeast(0)).trim('_')
    return if (own.isEmpty()) name else "${own}_$name"
}

/**
 * Normalises a developer key.
 *
 * Only ASCII handling is needed, because the input is a key the developer wrote — not a
 * translated string. The transliteration table this replaced was the clearest symptom that
 * v2 was deriving tags from user-visible text.
 *
 * A key longer than [MAX_TAG_KEY_LENGTH] is cut there, and what the cut leaves does not end in a separator.
 */
internal fun String.toTagSlug(): String = lowercase()
    .replace(NON_ALPHANUMERIC, "_")
    .trim('_')
    .take(MAX_TAG_KEY_LENGTH)
    .trimEnd('_')

/** How many characters of a key a tag carries: a key is a name a person reads in a failing test, and not a sentence. */
public const val MAX_TAG_KEY_LENGTH: Int = 32

private val NON_ALPHANUMERIC = Regex("[^a-z0-9]+")
private const val RADIX = 36
