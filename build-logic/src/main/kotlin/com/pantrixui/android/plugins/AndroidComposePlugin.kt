package com.pantrixui.android.plugins

import com.android.build.api.dsl.LibraryExtension
import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.debugImplementation
import com.pantrixui.android.plugins.utils.implementation
import com.pantrixui.android.plugins.utils.libs
import com.pantrixui.android.plugins.utils.testImplementation
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Compose for a module of the library, on top of `pantrix.android.library`: Compose's compiler, on Google's Compose
 * alone, at the versions of its bill of materials, and the tests' Compose on Robolectric's JVM.
 *
 * - **Tests:** Google's `runComposeUiTest` on Robolectric, with coroutines' test clock. The activity a test draws in
 *   comes from `ui-test-manifest` in the debug variant, the one the tests run on. Robolectric draws with Android's own
 *   renderer (`robolectric.graphicsMode`), as a screenshot needs, and a module's `robolectric.properties` gives the
 *   API level its tests run at. That renderer reads a path's steps (`android.graphics.PathIterator`, which a chart's
 *   SVG and PDF are written from) into a buffer whose address it takes from `java.nio`, which the JVM opens to it.
 */
class AndroidComposePlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.composeCompiler)

        extensions.configure<LibraryExtension> {
            buildFeatures {
                compose = true
            }
            testOptions {
                unitTests.all { test ->
                    test.systemProperty(GRAPHICS_MODE, NATIVE)
                    test.jvmArgs(OPEN_NIO)
                }
            }
        }

        dependencies {
            val bom = platform(libs.androidx.compose.bom)
            implementation(bom)
            testImplementation(bom)
            debugImplementation(bom)
            testImplementation(libs.kotlinx.coroutines.test)
            testImplementation(libs.robolectric)
            testImplementation(libs.androidx.compose.ui.test.junit4)
            debugImplementation(libs.androidx.compose.ui.test.manifest)
        }
    }

    private companion object {
        const val GRAPHICS_MODE = "robolectric.graphicsMode"
        const val NATIVE = "NATIVE"
        const val OPEN_NIO = "--add-opens=java.base/java.nio=ALL-UNNAMED"
    }
}
