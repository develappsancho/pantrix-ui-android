package com.pantrixui.android.plugins.abi

import com.android.build.api.artifact.ScopedArtifact
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import com.android.build.api.variant.ScopedArtifacts
import com.pantrixui.android.plugins.utils.libs
import org.gradle.api.Project
import org.gradle.api.tasks.Copy
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

/**
 * A library module's public API, tracked as Pantrix UI's Compose Multiplatform library tracks its own: a dump in the
 * module's `api/`, which `checkKotlinAbi` (part of `check`) holds the code to, and `updateKotlinAbi` rewrites.
 *
 * Kotlin's own ABI validation (`kotlin { abiValidation() }`) finds a module's classes through Kotlin's compilations,
 * which AGP 9's built-in Kotlin does not make for an Android library: its dump stays empty, and its tasks fail on an
 * input with no value (Kotlin 2.4.21). These tasks take the classes from AGP itself and write the same dump with
 * Kotlin's ABI tools.
 */
internal object AbiTasks {
    fun register(project: Project): Unit = with(project) {
        val tools = configurations.create(TOOLS) {
            isCanBeConsumed = false
            isCanBeResolved = true
            description = "Kotlin's ABI tools, which write the module's ABI dump."
        }
        dependencies.add(TOOLS, libs.kotlin.abiTools)

        val dumpFile = "$name.api"
        val module = path
        val dump = tasks.register<DumpKotlinAbiTask>("dumpKotlinAbi") {
            description = "Writes the module's ABI dump from its release classes"
            toolsClasspath.from(tools)
            excludedClasses.add(COMPOSE_LAMBDAS)
            dump.set(layout.buildDirectory.file("pantrix/abi/$dumpFile"))
        }
        extensions.configure<LibraryAndroidComponentsExtension> {
            onVariants(selector().withBuildType(RELEASE)) { variant ->
                variant.artifacts.forScope(ScopedArtifacts.Scope.PROJECT)
                    .use(dump)
                    .toGet(ScopedArtifact.CLASSES, DumpKotlinAbiTask::jars, DumpKotlinAbiTask::directories)
            }
        }

        val check = tasks.register<CheckKotlinAbiTask>("checkKotlinAbi") {
            group = "verification"
            description = "Fails when the module's ABI is not the dump committed in api/"
            actual.set(dump.flatMap { it.dump })
            reference.from(layout.projectDirectory.file("api/$dumpFile"))
            modulePath.set(module)
        }
        val order = tasks.register<CheckParameterOrderTask>("checkParameterOrder") {
            group = "verification"
            description = "Fails when a function of the dump in api/ has no function that starts with its parameters, " +
                "or takes them with more right before its tagKey"
            reference.set(layout.projectDirectory.file("api/$dumpFile"))
            current.set(dump.flatMap { it.dump })
            sources.from(layout.projectDirectory.dir("src/main/kotlin").asFileTree.matching { include("**/*.kt") })
            acceptBreaking.set(
                providers.gradleProperty(CheckParameterOrderTask.ACCEPT_PROPERTY).map(String::toBoolean).orElse(false)
            )
        }
        tasks.register<Copy>("updateKotlinAbi") {
            group = "verification"
            description = "Writes the module's ABI dump into api/, once checkParameterOrder has passed"
            dependsOn(order)
            from(dump.flatMap { it.dump })
            into(layout.projectDirectory.dir("api"))
        }
        tasks.named("check") { dependsOn(check) }
    }

    private const val TOOLS = "pantrixAbiTools"
    private const val RELEASE = "release"

    /**
     * The class the Compose compiler makes for the lambdas of a file, `ComposableSingletons$ButtonKt`, is public on the
     * JVM and named after its lambdas: it would change the dump at every edit of one, and no app can call it. Pantrix
     * UI's Compose Multiplatform library leaves it out of its dumps the same way, which the parity check relies on.
     */
    private const val COMPOSE_LAMBDAS = "**.ComposableSingletons.*"
}
