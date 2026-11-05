package com.pantrixui.android.plugins.quality

import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.libs
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Test coverage with Kover, of the tests that run on Robolectric's JVM.
 *
 * [CodeQualityPlugin] applies it to a module, for the module's own report. Applied to the root project as
 * `pantrix.coverage`, it makes the report that merges the modules the root names with `kover(projects.…)`.
 */
class KoverSetupPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.alias(libs.plugins.kover)

        extensions.configure<KoverProjectExtension> {
            reports {
                filters {
                    excludes {
                        // The Compose compiler's classes that hold a file's composable lambdas.
                        classes("*ComposableSingletons*")
                        // A preview draws a component for the IDE; no test runs it.
                        annotatedBy(PREVIEW_ANNOTATION)
                        // The files of a component's previews: samples of the library for the IDE, not what it does.
                        classes(PREVIEW_FILES, "$PREVIEW_FILES\$*")
                        // Android's generated classes.
                        classes("*.R", "*.R$*", "*.BuildConfig")
                    }
                }
            }
        }
    }

    private companion object {
        const val PREVIEW_ANNOTATION = "androidx.compose.ui.tooling.preview.Preview"
        const val PREVIEW_FILES = "*PreviewsKt"
    }
}
