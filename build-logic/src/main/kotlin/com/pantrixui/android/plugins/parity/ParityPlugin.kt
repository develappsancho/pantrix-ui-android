package com.pantrixui.android.plugins.parity

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

/**
 * The parity check of a library module (docs/JETPACK_COMPOSE_LIBRARY.md, 6): `checkParity` compares the module's ABI
 * dump with the Compose Multiplatform library's module of the same name, and `checkImageParity` its screenshots with
 * that module's Android images, at the commit the version catalogue pins ([cmpCommit]). `check` runs both. The library
 * is read as [cmpFile] reads it, and where it is not checked out both are skipped.
 */
class ParityPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val commit = cmpCommit
        val module = name
        val modulePath = path
        val dumpPath = "ui/$module/api/android/$module.api"
        val expected = cmpFile(dumpPath)
        val checkout = cmpCheckout

        val checkParity = tasks.register<CheckParityTask>("checkParity") {
            group = "verification"
            description = "Compares the module's ABI with Pantrix UI's Compose Multiplatform library's at $commit"
            dependsOn(ABI_CHECK)
            onlyWithTheCmpLibrary()
            actualDump.set(layout.projectDirectory.file("api/$module.api"))
            expectedDump.set(expected)
            expectedSource.set("$commit:$dumpPath")
            knownDifferences.from(layout.projectDirectory.file(KnownDifferences.FILE))
            completePackages.from(layout.projectDirectory.file(CompletePackages.FILE))
            this.modulePath.set(modulePath)
            report.set(layout.buildDirectory.file("reports/parity/parity.txt"))
        }
        val checkImageParity = tasks.register<CheckImageParityTask>("checkImageParity") {
            group = "verification"
            description = "Compares the module's screenshots with Pantrix UI's Compose Multiplatform library's at $commit"
            onlyWithTheCmpLibrary()
            images.from(layout.projectDirectory.dir(SCREENSHOTS).asFileTree.matching { include("*.png") })
            checkout?.let { this.checkout.set(it.path) }
            this.commit.set(commit)
            imagesPath.set("ui/$module/$SCREENSHOTS/$CMP_ANDROID_IMAGES")
            knownDifferences.from(layout.projectDirectory.file(KnownImageDifferences.FILE))
            this.modulePath.set(modulePath)
            report.set(layout.buildDirectory.file("reports/parity/images.txt"))
        }
        tasks.named("check") { dependsOn(checkParity, checkImageParity) }
    }

    private companion object {
        const val ABI_CHECK = "checkKotlinAbi"
        const val SCREENSHOTS = "screenshots"

        /** Where the other library keeps the images its Android tests record, in a module's screenshots. */
        const val CMP_ANDROID_IMAGES = "androidHostTest"
    }
}
