package com.pantrixui.android.foundation.diagnostics

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateSemantics
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.testTag
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.LocalTestTagPolicy
import com.pantrixui.android.foundation.testing.TestTagPolicy

/**
 * The node of a Pantrix automation tag. While the [TestTagPolicy] where it stands is [TestTagPolicy.Stable], it sets
 * the tag in the semantics as Compose's own `testTag` does, and while the diagnostics there are on, it is counted in
 * its window's [TagRegister]: from the moment it is attached to the moment it is detached, which is when a test's
 * finder sees it too, placed or not. While the policy is [TestTagPolicy.Off] it puts nothing in the semantics tree,
 * not even an empty node, and is counted nowhere.
 */
internal class TaggedNode(tag: String) :
    DelegatingNode(),
    ObserverModifierNode,
    CompositionLocalConsumerModifierNode,
    TraversableNode,
    SuspicionHolder {
    /** The tag it sets. */
    var tag: String = tag
        private set

    override var sink: PantrixDiagnostics = PantrixDiagnostics.Off
        private set

    override val reportAfterNanos: Long
        get() = DUPLICATE_TAG_NANOS

    override val traverseKey: Any
        get() = Key

    private var register: TagRegister? = null
    private var screen: String? = null

    /** What sets the tag in the semantics: there while tagging is on where it stands, and gone while it is off. */
    private var semantics: TagSemantics? = null

    /** Carries [tag] from now on, and is counted under it. */
    fun retag(tag: String) {
        if (tag == this.tag) return
        val counted = register
        counted?.leave(this.tag, this)
        this.tag = tag
        semantics?.retag(tag)
        counted?.join(tag, this)
    }

    override fun onAttach() {
        follow()
    }

    override fun onDetach() {
        uncount()
    }

    override fun onObservedReadsChanged() {
        uncount()
        follow()
    }

    /**
     * Follows the tagging and the diagnostics where it stands: sets the tag in the semantics while tagging is on, and
     * joins the register of its window while the diagnostics are on as well.
     */
    private fun follow() {
        var policy = TestTagPolicy.Stable
        var diagnostics = PantrixDiagnostics.Off
        var desk: DiagnosticsDesk? = null
        observeReads {
            policy = currentValueOf(LocalTestTagPolicy)
            diagnostics = currentValueOf(LocalPantrixDiagnostics)
            desk = currentValueOf(LocalDiagnosticsDesk)
            screen = currentValueOf(LocalTestScope)
        }
        val shown = policy == TestTagPolicy.Stable
        val carrier = semantics
        if (shown && carrier == null) semantics = delegate(TagSemantics(tag))
        if (!shown && carrier != null) {
            // Taken out of the semantics first, while still a part of the node, then let go of.
            carrier.retag(null)
            undelegate(carrier)
            semantics = null
        }
        sink = diagnostics
        register = desk?.takeIf { shown && diagnostics.isOn }?.tags
        register?.join(tag, this)
    }

    private fun uncount() {
        register?.leave(tag, this)
        register = null
    }

    override fun finding(): PantrixFinding? {
        val count = register?.count(tag) ?: 0
        if (count < 2) return null
        return PantrixFinding(
            check = PantrixCheck.DuplicateTestTag,
            component = componentOf(tag),
            testTag = tag,
            screen = screen,
            message = "$count nodes carry the automation tag $tag, and a test that looks for it finds them all. Give " +
                "each its own tagKey, or put each in a TestScope of its own.",
            values = mapOf(COUNT to count.toString())
        )
    }

    override fun boundsInWindow(): Rect? = boundsInWindowOrNull()

    /** What a node looks for to find the nearest tag around it, and so the component it is in. */
    companion object Key
}

/**
 * What sets a Pantrix tag in the semantics, as Compose's own `testTag` does. Compose looks at a part added to a node
 * that is already attached only when the node's modifier is next updated, so the part has its semantics looked at
 * again when it is attached, and when its tag changes.
 */
private class TagSemantics(private var tag: String?) :
    Modifier.Node(),
    SemanticsModifierNode {
    /** Sets [tag] from now on, or no tag for null. */
    fun retag(tag: String?) {
        this.tag = tag
        if (isAttached) invalidateSemantics()
    }

    override fun onAttach() {
        invalidateSemantics()
    }

    override fun SemanticsPropertyReceiver.applySemantics() {
        tag?.let { testTag = it }
    }
}

/**
 * The automation tags of one window's Pantrix nodes whose diagnostics are on, and the nodes that carry each. A tag that
 * two nodes carry is a suspicion each of them holds, until one of the two is gone.
 */
internal class TagRegister(private val desk: DiagnosticsDesk) {
    private val carriers = mutableMapOf<String, MutableList<TaggedNode>>()

    /** How many nodes carry [tag]. */
    fun count(tag: String): Int = carriers[tag]?.size ?: 0

    /** Counts [node] under [tag]. */
    fun join(
        tag: String,
        node: TaggedNode
    ) {
        val nodes = carriers.getOrPut(tag) { mutableListOf() }
        nodes += node
        if (nodes.size > 1) nodes.forEach { desk.raise(DuplicateKey(tag), it) }
    }

    /** Stops counting [node] under [tag]. */
    fun leave(
        tag: String,
        node: TaggedNode
    ) {
        val nodes = carriers[tag] ?: return
        nodes.remove(node)
        desk.drop(DuplicateKey(tag), node)
        if (nodes.size == 1) desk.drop(DuplicateKey(tag), nodes.single())
        if (nodes.isEmpty()) carriers.remove(tag)
    }
}

/** What two nodes that carry [tag] suspect. */
private data class DuplicateKey(val tag: String)

/**
 * The component a Pantrix tag was made for: `Button` in `Checkout.Button_pay` and in `Button#1k3z9`. Null for a tag
 * that does not end in a component's name, as one an app wrote itself.
 */
internal fun componentOf(tag: String): String? = tag.substringAfterLast('.')
    .substringBefore('_')
    .substringBefore('#')
    .takeIf { name -> name.firstOrNull()?.isUpperCase() == true && name.all { it.isLetterOrDigit() } }

private const val COUNT = "count"

/**
 * How long two nodes have to carry one tag before it is reported: a second and a half, longer than a page transition.
 * While one page gives way to the next, the page that goes and the one that comes are both there, with the same
 * tags of the frame they share, for as long as the transition lasts: Navigation 3's are 700 ms on Android.
 */
internal const val DUPLICATE_TAG_NANOS: Long = 1_500_000_000L
