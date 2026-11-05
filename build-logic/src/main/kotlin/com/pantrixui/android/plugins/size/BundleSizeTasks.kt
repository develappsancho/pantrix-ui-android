package com.pantrixui.android.plugins.size

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

/**
 * A size budget for each library module: `checkBundleSize` fails when the module's release AAR outgrows the budget in
 * its `size-budget.txt`, and `updateBundleSize` writes the new one. Growth is then a line in a diff the owner
 * approves, as it is in Pantrix UI's Compose Multiplatform library.
 *
 * What is weighed is the AAR an app gets: the classes, the resources and the fonts. It is not part of `check`, as it
 * is not in the Compose Multiplatform library either, while components are still being added and each one would
 * raise a budget: it is run by hand.
 */
internal object BundleSizeTasks {
    fun register(project: Project): Unit = with(project) {
        val budgetFile = layout.projectDirectory.file(BundleSize.FILE_NAME)
        val budgetPath = budgetFile.asFile.relativeTo(rootProject.projectDir).path
        val module = path
        val update = tasks.register<UpdateBundleSizeTask>("updateBundleSize") {
            group = "verification"
            description = "Records the module's release AAR size, with headroom, as its budget in ${BundleSize.FILE_NAME}"
            headroom.set(BundleSize.HEADROOM)
            modulePath.set(module)
            budget.set(budgetFile)
        }
        val check = tasks.register<CheckBundleSizeTask>("checkBundleSize") {
            group = "verification"
            description = "Fails when the module's release AAR outgrows the budget in ${BundleSize.FILE_NAME}"
            budget.from(budgetFile)
            modulePath.set(module)
            this.budgetPath.set(budgetPath)
            // In one run with the update, `updateBundleSize checkBundleSize`, the check reads the budget just written.
            mustRunAfter(update)
        }
        extensions.configure<LibraryAndroidComponentsExtension> {
            onVariants(selector().withBuildType(RELEASE)) { variant ->
                val aar = variant.artifacts.get(SingleArtifact.AAR)
                update.configure { this.aar.set(aar) }
                check.configure { this.aar.set(aar) }
            }
        }
    }

    private const val RELEASE = "release"
}

/** Fails when the module's release AAR weighs more than its budget. */
abstract class CheckBundleSizeTask : DefaultTask() {
    /** The AAR that is weighed. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val aar: RegularFileProperty

    /** The budget's file, or nothing where the module has none yet. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val budget: ConfigurableFileCollection

    /** The module's path, for the messages. */
    @get:Input
    abstract val modulePath: Property<String>

    /** The budget's file from the root of the build, for the messages. */
    @get:Input
    abstract val budgetPath: Property<String>

    @TaskAction
    fun check() {
        val module = modulePath.get()
        val file = budget.singleOrNull()?.takeIf { it.exists() }
            ?: throw GradleException(BundleSize.missing(module, budgetPath.get()))
        val allowed = BundleSize.readBudget(file.readText())
            ?: throw GradleException(BundleSize.unreadable(module, budgetPath.get()))
        val actual = aar.get().asFile.length()
        if (actual > allowed) throw GradleException(BundleSize.outgrown(module, actual, allowed, budgetPath.get()))
        logger.lifecycle(BundleSize.within(module, actual, allowed))
    }
}

/** Writes the module's budget: its release AAR's size, with headroom. */
abstract class UpdateBundleSizeTask : DefaultTask() {
    /** The AAR that is weighed. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val aar: RegularFileProperty

    /** How much above the size the budget is set: 1.1 for ten percent. */
    @get:Input
    abstract val headroom: Property<Double>

    /** The module's path, for the file and the message. */
    @get:Internal
    abstract val modulePath: Property<String>

    /** The budget's file, written. */
    @get:OutputFile
    abstract val budget: RegularFileProperty

    @TaskAction
    fun update() {
        val allowed = BundleSize.budgetFor(aar.get().asFile.length(), headroom.get())
        budget.get().asFile.writeText(BundleSize.budgetFile(modulePath.get(), allowed, headroom.get()))
        logger.lifecycle(BundleSize.recorded(modulePath.get(), allowed))
    }
}
