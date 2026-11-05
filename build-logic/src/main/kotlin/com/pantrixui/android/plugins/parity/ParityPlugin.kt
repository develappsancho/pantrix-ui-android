package com.pantrixui.android.plugins.parity

import com.pantrixui.android.plugins.utils.libs
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

/**
 * The parity check of a library module (docs/JETPACK_COMPOSE_LIBRARY.md, 6): `checkParity` compares the module's ABI
 * dump with the Compose Multiplatform library's module of the same name, at the commit the version catalogue pins
 * (`pantrix-cmpCommit`), and `check` runs it.
 *
 * The Compose Multiplatform library is read where it is checked out, `pantrix.cmp.dir` in gradle.properties, relative
 * to the root of this build, and only by `git show`, so that neither its working tree nor a branch moved in it changes
 * what is compared: only a new pin does.
 */
class ParityPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val commit = libs.versions.pantrix.cmpCommit.get()
        val cmpDir = providers.gradleProperty(CMP_DIR_PROPERTY)
            .map { rootProject.layout.projectDirectory.dir(it).asFile }
            .orElse(provider { throw GradleException("$CMP_DIR_PROPERTY in gradle.properties names no directory") })
        val module = name
        val modulePath = path
        val dumpPath = "ui/$module/api/android/$module.api"
        val expected = cmpDir.flatMap { dir ->
            if (!dir.resolve(".git").exists()) {
                throw GradleException("No git checkout of Pantrix UI's Compose Multiplatform library at $dir ($CMP_DIR_PROPERTY)")
            }
            providers.exec { commandLine("git", "-C", dir.path, "show", "$commit:$dumpPath") }.standardOutput.asText
        }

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
        const val CMP_DIR_PROPERTY = "pantrix.cmp.dir"
        const val ABI_CHECK = "checkKotlinAbi"
    }
}
