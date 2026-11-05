package com.pantrixui.android.plugins.quality

import com.pantrixui.android.plugins.utils.alias
import com.pantrixui.android.plugins.utils.detektPlugins
import com.pantrixui.android.plugins.utils.libs
import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import java.io.File

/**
 * detekt for a library module: Pantrix UI's rule set is the point, and detekt's default rules ride along as hygiene.
 * Both are set up in config/detekt/detekt.yml.
 */
class DetektSetupPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = target.setUpDetekt(LIBRARY_CONFIG)

    private companion object {
        const val LIBRARY_CONFIG = "config/detekt/detekt.yml"
    }
}

/**
 * detekt for the demo, which is checked as an app built on the library would be: only Pantrix UI's rules an app keeps,
 * and none of detekt's own. They are set up in config/detekt/demo.yml.
 */
class DemoDetektSetupPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = target.setUpDetekt(DEMO_CONFIG)

    private companion object {
        const val DEMO_CONFIG = "config/detekt/demo.yml"
    }
}

/** Applies detekt with the configuration in [configFile], relative to the root of the build, and the project's rules. */
private fun Project.setUpDetekt(configFile: String) {
    pluginManager.alias(libs.plugins.detekt)

    extensions.configure<DetektExtension> {
        // Pantrix UI's rule set turns its rules on where the configuration says so; detekt's own defaults lie under it.
        buildUponDefaultConfig = true
        config.setFrom(rootProject.layout.projectDirectory.file(configFile))
        basePath = rootProject.projectDir.absolutePath
        parallel = true
    }

    // The project's rule set comes from tooling/detekt-rules. That module cannot detekt itself: adding its own output to
    // its own detekt classpath is a cycle. A project dependency, not the Project itself: Gradle 9 deprecates a Project
    // object as a dependency.
    if (path != RULES_MODULE_PATH) {
        dependencies.detektPlugins(dependencyFactory.createProjectDependency(RULES_MODULE_PATH))
    }

    tasks.withType<Detekt>().configureEach {
        // Generated sources are not ours to style.
        exclude { element -> element.file.absolutePath.contains("${File.separator}build${File.separator}") }
        reports {
            html.required.set(true)
            sarif.required.set(true)
            xml.required.set(false)
            txt.required.set(false)
        }
    }
}

private const val RULES_MODULE_PATH = ":tooling:detekt-rules"
