package com.pantrixui.android.plugins.maestro

import com.android.build.api.variant.BuiltArtifactsLoader
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.ByteArrayOutputStream

/**
 * Installs the demo's debug build on an Android device or emulator, and runs the demo's Maestro flows there.
 *
 * The build goes on [device] alone, or on the one device connected where none is named. The Android plugin's own
 * `installDebug` installs on every device connected: with two, the app on the other is installed again, and closed, in
 * the middle of whatever runs there.
 */
abstract class MaestroTestTask : MaestroTask() {
    /** The debug build's id: its `applicationId`, with the debug build's suffix. */
    @get:Input
    abstract val appId: Property<String>

    /**
     * The scheme of the links the debug build opens its pages by, `pantrixui-android-debug`, given to the flows as
     * `LINK_SCHEME`: the release build, beside it on the same device, listens to `pantrixui-android`. None leaves the
     * flows' own.
     */
    @get:Input
    @get:Optional
    abstract val linkScheme: Property<String>

    /** The folder the debug build's APK is packaged into. */
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val apks: DirectoryProperty

    /** Reads which APK [apks] holds. */
    @get:Internal
    abstract val apkLoader: Property<BuiltArtifactsLoader>

    /** The SDK's `adb`. */
    @get:Internal
    abstract val adb: RegularFileProperty

    @TaskAction
    fun run() {
        install(device.orNull)
        val values = linkScheme.orNull?.let { mapOf(LINK_SCHEME to it) }.orEmpty()
        runFlows(device.orNull, appId.get(), PLATFORM, values = values)
    }

    /** Installs the APK on [device], or on the one device connected. */
    private fun install(device: String?) {
        val apk = apkLoader.get().load(apks.get())?.elements?.singleOrNull()?.outputFile
            ?: throw GradleException("No single APK was built in ${apks.get()}")
        val said = ByteArrayOutputStream()
        val run = exec.exec {
            commandLine(
                buildList {
                    add(adb.get().asFile.absolutePath)
                    if (device != null) addAll(listOf("-s", device))
                    addAll(listOf("install", "-r", apk))
                }
            )
            errorOutput = said
            isIgnoreExitValue = true
        }
        if (run.exitValue != 0) {
            val where = device?.let { " on $it" } ?: ""
            val hint = if (device == null) ". Name the device with -Pmaestro.device=<serial>" else ""
            throw GradleException("adb could not install $apk$where: ${said.toString(Charsets.UTF_8).trim()}$hint")
        }
    }

    private companion object {
        const val PLATFORM = "Android"
        const val LINK_SCHEME = "LINK_SCHEME"
    }
}
