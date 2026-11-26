package com.pantrixui.android.components

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** [TreeColorsBehaviourTest] for the tree that scrolls: its rows and guides are drawn as its sibling's. */
@RunWith(RobolectricTestRunner::class)
class LazyTreeViewColorsTest : TreeColorsBehaviourTest() {
    override val kind: TreeKind = LazyTree()
}
