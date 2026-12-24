package com.pantrixui.android.plugins.parity

import com.pantrixui.android.plugins.utils.libs
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.provider.Provider
import java.io.File

/**
 * The commit of Pantrix UI's Compose Multiplatform library that the parity checks read: the one the version catalogue
 * pins (`pantrix-cmpCommit`).
 */
internal val Project.cmpCommit: String
    get() = libs.versions.pantrix.cmpCommit.get()

/**
 * The text of the file at [path] in Pantrix UI's Compose Multiplatform library, at [cmpCommit].
 *
 * The library is read where it is checked out, `pantrix.cmp.dir` in gradle.properties, relative to the root of this
 * build, and only by `git show`, so that neither its working tree nor a branch moved in it changes what is read: only
 * a new pin does. Where it is not checked out ([cmpCheckout]) the provider has no value.
 */
internal fun Project.cmpFile(path: String): Provider<String> {
    val commit = cmpCommit
    val checkout = cmpCheckout ?: return providers.provider { null }
    return providers.exec { commandLine("git", "-C", checkout.path, "show", "$commit:$path") }.standardOutput.asText
}

/**
 * Where Pantrix UI's Compose Multiplatform library is checked out: `pantrix.cmp.dir` in gradle.properties, relative to
 * the root of this build. Null where there is no git checkout of it there: the library builds without the other one,
 * and what compares the two is skipped. A build that has to compare them, a release's, says
 * `-Ppantrix.cmp.required=true`, and fails without the checkout as it is configured.
 */
internal val Project.cmpCheckout: File?
    get() {
        val dir = providers.gradleProperty(CMP_DIR_PROPERTY).orNull
        val checkout = dir?.let { rootProject.layout.projectDirectory.dir(it).asFile }
        if (checkout != null && checkout.resolve(".git").exists()) return checkout
        if (providers.gradleProperty(CMP_REQUIRED_PROPERTY).orNull.toBoolean()) {
            throw GradleException(
                "No git checkout of Pantrix UI's Compose Multiplatform library at $checkout ($CMP_DIR_PROPERTY)"
            )
        }
        return null
    }

/** Skips this task where the Compose Multiplatform library is not checked out ([cmpCheckout]). */
internal fun Task.onlyWithTheCmpLibrary() {
    val isThere = project.cmpCheckout != null
    onlyIf("Pantrix UI's Compose Multiplatform library is checked out ($CMP_DIR_PROPERTY)") { isThere }
}

/** Where gradle.properties says the Compose Multiplatform library is checked out. */
private const val CMP_DIR_PROPERTY = "pantrix.cmp.dir"

/** Whether a build fails without that checkout. */
private const val CMP_REQUIRED_PROPERTY = "pantrix.cmp.required"
