package com.pantrixui.android.plugins.parity

import com.pantrixui.android.plugins.utils.libs
import org.gradle.api.GradleException
import org.gradle.api.Project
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
 * a new pin does.
 */
internal fun Project.cmpFile(path: String): Provider<String> {
    val commit = cmpCommit
    val checkout = cmpCheckout
    return providers.exec { commandLine("git", "-C", checkout.path, "show", "$commit:$path") }.standardOutput.asText
}

/**
 * Where Pantrix UI's Compose Multiplatform library is checked out: `pantrix.cmp.dir` in gradle.properties, relative to
 * the root of this build. A build that names no directory, or one that is no git checkout, fails as it is configured.
 */
internal val Project.cmpCheckout: File
    get() {
        val dir = providers.gradleProperty(CMP_DIR_PROPERTY).orNull
            ?: throw GradleException("$CMP_DIR_PROPERTY in gradle.properties names no directory")
        val checkout = rootProject.layout.projectDirectory.dir(dir).asFile
        if (!checkout.resolve(".git").exists()) {
            throw GradleException(
                "No git checkout of Pantrix UI's Compose Multiplatform library at $checkout ($CMP_DIR_PROPERTY)"
            )
        }
        return checkout
    }

/** Where gradle.properties says the Compose Multiplatform library is checked out. */
private const val CMP_DIR_PROPERTY = "pantrix.cmp.dir"
