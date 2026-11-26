package com.pantrixui.android.components

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** [TreeColorsBehaviourTest] for the tree a page lays out whole. */
@RunWith(RobolectricTestRunner::class)
class TreeViewColorsTest : TreeColorsBehaviourTest() {
    override val kind: TreeKind = ColumnTree
}
