package com.pantrixui.android.testing

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionCollection
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasTestTag
import com.pantrixui.android.foundation.testing.pantrixTestTagOf

/**
 * Whether a node carries the automation tag of the Pantrix component [component] given [tagKey], inside [scope]:
 * `hasPantrixTag("Button", "save", scope = "Checkout")` is the node tagged `Checkout.Button_save`. A test names the
 * component and its key as the screen's code does, and the tag is built as the component builds it, so that a key
 * written `Save draft` is found as `Button_save_draft`.
 *
 * Without [tagKey], a node of the component matches whatever its key, and so does one of a component given none:
 * every button of the scope. Without [scope], the tag has none, and a component inside a `TestScope` is found by
 * naming its scope. A part of a control with a key stands inside the control's tag: the segment `newest` of a segment
 * button keyed `sort` is `hasPantrixTag("Segment", "newest", scope = "SegmentButton_sort")`.
 *
 * @param component the component's name, as its tag begins: `Button`, `TextField`, `Chart`.
 * @param tagKey the key the component was given, as the screen's code wrote it; null for any key.
 * @param scope the chain of `TestScope`s the component stands in, `Checkout.Payment`, or the tag of the control a part
 *   stands in; null outside one.
 */
public fun hasPantrixTag(
    component: String,
    tagKey: String? = null,
    scope: String? = null
): SemanticsMatcher {
    if (tagKey != null) return hasTestTag(pantrixTestTagOf(component, tagKey, scope))
    val start = if (scope == null) component else "$scope.$component"
    return SemanticsMatcher("${SemanticsProperties.TestTag.name} = '$start' of any key") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag)?.isOfAnyKey(start) == true
    }
}

/**
 * The one node of the screen that carries the automation tag of [component] given [tagKey], inside [scope]: see
 * [hasPantrixTag]. What is done with it fails where there is none, or more than one.
 *
 * @param useUnmergedTree whether to look in the tree of every node, rather than in the one a screen reader reads, in
 *   which a node that merges what it holds stands for all of it.
 */
public fun SemanticsNodeInteractionsProvider.onPantrixNode(
    component: String,
    tagKey: String? = null,
    scope: String? = null,
    useUnmergedTree: Boolean = false
): SemanticsNodeInteraction = onNode(hasPantrixTag(component, tagKey, scope), useUnmergedTree)

/**
 * Every node of the screen that carries the automation tag of [component] given [tagKey], inside [scope], in the
 * order of the tree: see [hasPantrixTag]. Without a key, every one of the component in that scope.
 *
 * @param useUnmergedTree whether to look in the tree of every node, rather than in the one a screen reader reads, in
 *   which a node that merges what it holds stands for all of it.
 */
public fun SemanticsNodeInteractionsProvider.onAllPantrixNodes(
    component: String,
    tagKey: String? = null,
    scope: String? = null,
    useUnmergedTree: Boolean = false
): SemanticsNodeInteractionCollection = onAllNodes(hasPantrixTag(component, tagKey, scope), useUnmergedTree)

/**
 * The Pantrix automation tags the screen carries, in the order of its tree: what a test, or a flow of UI automation
 * such as Maestro, finds its nodes by. A tag is written as Pantrix writes one, the chain of its scopes and then a name
 * and a key, `Checkout.Button_pay`. A component given no key takes its tag from where it is called, `Button#1k3z9`,
 * and that tag changes when the code moves: give the component a `tagKey`. A tag of another shape, as an app's own
 * `Modifier.testTag("login")`, is left out.
 *
 * @param useUnmergedTree whether to look in the tree of every node, as by default, rather than in the one a screen
 *   reader reads, in which a node that merges what it holds hides the tags inside it.
 */
public fun SemanticsNodeInteractionsProvider.pantrixTags(useUnmergedTree: Boolean = true): List<String> =
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree)
        .fetchSemanticsNodes()
        .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
        .filter { PANTRIX_TAG.containsMatchIn(it) }

/**
 * Whether this tag is the tag of a component that begins [start] and goes on with a key of any kind: one the component
 * was given, after `_`, or the one it took from where it is called, after `#`.
 */
private fun String.isOfAnyKey(start: String): Boolean =
    length > start.length && startsWith(start) && this[start.length] in KEY_MARKS &&
        '.' !in substring(start.length + 1)

/** What stands between a component's name and its key in a tag. */
private const val KEY_MARKS = "_#"

/** A name of the shape of a component's, at the start of a tag or after a scope, and the mark of its key after it. */
private val PANTRIX_TAG = Regex("""(?:^|\.)[A-Z][A-Za-z0-9]*[_#]""")
