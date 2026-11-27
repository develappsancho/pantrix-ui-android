package com.pantrixui.android.plugins.maestro

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import java.io.File

/**
 * The demo's Maestro flows on a device, in a task that `check` does not run: a flow needs a device, and Maestro is a
 * program of its own, installed apart from the build.
 *
 * `maestroTest` installs the debug build on the device or emulator, that one alone, and runs the flows there: `maestro
 * test` on the flows in `app/maestro`, told the app's id as `APP_ID`, writing a JUnit report with what a failing flow
 * left, its screenshot among it, to the app's `build/maestro/report`. Properties choose:
 * - `-Pmaestro.flows=<path>,…`: the flows to run, files or folders of `app/maestro`, such as `flows/form`; all of
 *   them by default.
 * - `-Pmaestro.include=<tag>,…` and `-Pmaestro.exclude=<tag>,…`: the tags a flow must carry, and those that keep it
 *   from running. The flows of a foldable, tagged `fold`, run only when they are asked for, by `-Pmaestro.include` or
 *   `-Pmaestro.flows`: a phone does not have their room.
 * - `-Pmaestro.device=<serial>`: the device where more than one is there.
 * - `-Pmaestro.executable`: the program, where it is neither in `~/.maestro/bin`, where Maestro's installer puts it,
 *   nor on the path.
 */
class MaestroPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.withPlugin(ANDROID_APPLICATION) { registerAndroidTask() }
    }

    private fun Project.registerAndroidTask() {
        val components = extensions.getByType<ApplicationAndroidComponentsExtension>()
        val task = tasks.register("maestroTest", MaestroTestTask::class.java) {
            group = GROUP
            description = "Installs the demo's debug build on an Android device and runs its Maestro flows there"
            adb.set(components.sdkComponents.adb)
            configureMaestro(this@registerAndroidTask)
        }
        // The debug build's APK, with the task that packages it, its id and the scheme of its links: the debug build
        // has its own of both, so that it is installed beside the release build.
        components.onVariants(components.selector().withName(DEBUG)) { variant ->
            task.configure {
                apks.set(variant.artifacts.get(SingleArtifact.APK))
                apkLoader.set(variant.artifacts.getBuiltArtifactsLoader())
                appId.set(variant.applicationId)
                linkScheme.set(variant.manifestPlaceholders.getting(LINK_SCHEME_PLACEHOLDER))
            }
        }
    }

    private fun MaestroTask.configureMaestro(project: Project) {
        val providers = project.providers
        val named = providers.gradleProperty(ONLY).map(::listed).orElse(emptyList())
        val included = providers.gradleProperty(INCLUDE).map(::listed).orElse(emptyList())
        val excluded = providers.gradleProperty(EXCLUDE).map(::listed).orElse(emptyList())
        flows.set(project.rootProject.layout.projectDirectory.dir(FLOWS))
        only.set(named)
        includeTags.set(included)
        // A foldable's flows are left out unless they are asked for.
        excludeTags.set(
            project.provider {
                val asked = FOLD in included.get() || named.get().isNotEmpty() || FOLD in excluded.get()
                if (asked) excluded.get() else excluded.get() + FOLD
            }
        )
        device.set(providers.gradleProperty(DEVICE))
        executable.set(providers.gradleProperty(EXECUTABLE).orElse(project.provider { installedMaestro() }))
        reports.set(project.layout.buildDirectory.dir(REPORTS))
    }

    /** The values of a property that lists them with commas, `a,b`, without spaces or empty ones. */
    private fun listed(value: String): List<String> = value.split(',').map(String::trim).filter(String::isNotEmpty)

    /** Where Maestro's installer puts the program, or its bare name, for the path to find. */
    private fun installedMaestro(): String =
        File(System.getProperty(USER_HOME), INSTALLED).takeIf { it.canExecute() }?.path ?: MAESTRO

    private companion object {
        const val GROUP = "verification"
        const val ANDROID_APPLICATION = "com.android.application"
        const val DEBUG = "debug"
        const val LINK_SCHEME_PLACEHOLDER = "demoLinkScheme"
        const val FLOWS = "app/maestro"
        const val ONLY = "maestro.flows"
        const val INCLUDE = "maestro.include"
        const val EXCLUDE = "maestro.exclude"
        const val FOLD = "fold"
        const val REPORTS = "maestro/report"
        const val DEVICE = "maestro.device"
        const val EXECUTABLE = "maestro.executable"
        const val USER_HOME = "user.home"
        const val INSTALLED = ".maestro/bin/maestro"
        const val MAESTRO = "maestro"
    }
}
