package com.pantrixui.android.components

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** [TreeBehaviourTest] for the tree a page lays out whole. */
@RunWith(RobolectricTestRunner::class)
class TreeViewTest : TreeBehaviourTest() {
    override val kind: TreeKind = ColumnTree
}
