package com.pantrixui.android.plugins.parity

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

/**
 * The parity check of a library module (docs/JETPACK_COMPOSE_LIBRARY.md, 6): `checkParity` compares the module's ABI
 * dump with the Compose Multiplatform library's module of the same name, at the commit the version catalogue pins
 * ([cmpCommit]), and `check` runs it. The library is read as [cmpFile] reads it.
 */
class ParityPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val commit = cmpCommit
        val module = name
        val modulePath = path
        val dumpPath = "ui/$module/api/android/$module.api"
        val expected = cmpFile(dumpPath)

        val checkParity = tasks.register<CheckParityTask>("checkParity") {
            group = "verification"
            description = "Compares the module's ABI with Pantrix UI's Compose Multiplatform library's at $commit"
            dependsOn(ABI_CHECK)
            actualDump.set(layout.projectDirectory.file("api/$module.api"))
            expectedDump.set(expected)
            expectedSource.set("$commit:$dumpPath")
            knownDifferences.from(layout.projectDirectory.file(KnownDifferences.FILE))
            completePackages.from(layout.projectDirectory.file(CompletePackages.FILE))
            this.modulePath.set(modulePath)
            report.set(layout.buildDirectory.file("reports/parity/parity.txt"))
        }
        tasks.named("check") { dependsOn(checkParity) }
    }

    private companion object {
        const val ABI_CHECK = "checkKotlinAbi"
    }
}
