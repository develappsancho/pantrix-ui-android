package com.pantrixui.android.plugins.parity

import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.RegularFile
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.process.CommandLineArgumentProvider

/**
 * The token check of the module that holds the tokens (docs/JETPACK_COMPOSE_LIBRARY.md, 6): the design system of
 * Pantrix UI's Compose Multiplatform library, its `tokens.json` at the pinned commit ([cmpCommit]), is written into
 * the build by `cmpDesignTokens`, and the module's unit tests are told where (`pantrix.cmp.tokens`). A test of the
 * module compares the library's values with it. Where that library is not checked out the tests are told of no file,
 * and the build says once that nothing is compared with it.
 */
class TokenParityPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        if (cmpCheckout == null) {
            logger.warn(
                "Pantrix UI's Compose Multiplatform library is not checked out beside this one (CONTRIBUTING.md, " +
                    "Setting up): the parity checks are skipped, and everything else runs as it does."
            )
            return
        }
        val tokens = tasks.register<CmpFileTask>("cmpDesignTokens") {
            group = "verification"
            description = "Writes the design system's tokens of Pantrix UI's Compose Multiplatform library at $cmpCommit"
            text.set(cmpFile(TOKENS_PATH))
            output.set(layout.buildDirectory.file("parity/tokens.json"))
        }
        tasks.withType<Test>().configureEach {
            jvmArgumentProviders.add(TokensArgument(tokens.flatMap { it.output }))
        }
    }

    private companion object {
        const val TOKENS_PATH = "tooling/design-system/project/tokens.json"
    }
}

/** Writes [text], a file of the Compose Multiplatform library, to [output]. */
@CacheableTask
abstract class CmpFileTask : DefaultTask() {
    /** The file's text, as the pinned commit has it. */
    @get:Input
    abstract val text: Property<String>

    /** Where it is written. */
    @get:OutputFile
    abstract val output: RegularFileProperty

    @TaskAction
    fun write() {
        output.get().asFile.writeText(text.get())
    }
}

/**
 * Names the tokens' file to a test's JVM. The file is an input of the test, so a new pin runs the tests again, and
 * the task that writes it runs before them.
 */
private class TokensArgument(
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    val file: Provider<RegularFile>
) : CommandLineArgumentProvider {
    override fun asArguments(): Iterable<String> = listOf("-D$PROPERTY=${file.get().asFile.absolutePath}")

    private companion object {
        const val PROPERTY = "pantrix.cmp.tokens"
    }
}
