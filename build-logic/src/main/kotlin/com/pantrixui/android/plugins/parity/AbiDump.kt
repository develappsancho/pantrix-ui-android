package com.pantrixui.android.plugins.parity

/**
 * An ABI dump as Kotlin's ABI validation writes it, read as declarations: each class by its name in the JVM's form
 * (`com/pantrixui/android/foundation/theme/PantrixTheme`), with the line that declares it and the lines of its members.
 *
 * The dump is one block a class: a line that ends in `{`, the members a tab in, and `}`. Two blocks of one class, as
 * [Parity.toAndroidNames] makes of a file's common and Android classes, are read as one.
 */
internal class AbiDump(
    val classes: Map<String, AbiClass>
) {
    /** Every declaration of the dump: a class's own line and each of its members, by [Declaration.key]. */
    val declarations: Map<String, Declaration>
        get() = classes.values.flatMap { it.declarations }.associateBy { it.key }

    companion object {
        /** The dump [text] holds; blank lines and anything outside a class's block are left out. */
        fun parse(text: String): AbiDump {
            val classes = linkedMapOf<String, AbiClass>()
            var header: String? = null
            val members = mutableListOf<String>()
            text.lineSequence().forEach { line ->
                when {
                    header == null && line.trimEnd().endsWith("{") -> {
                        header = line.trim()
                    }

                    header != null && line.trim() == "}" -> {
                        val open = checkNotNull(header)
                        val name = nameOf(open)
                        val before = classes[name]?.members.orEmpty()
                        classes[name] = AbiClass(name, open, before + members)
                        header = null
                        members.clear()
                    }

                    header != null && line.isNotBlank() -> {
                        members += line.trim()
                    }
                }
            }
            return AbiDump(classes)
        }

        /** The class [header] declares: its first word that is a JVM name, that is, holds a `/`. */
        fun nameOf(header: String): String =
            header.split(' ').firstOrNull { '/' in it } ?: error("No class name in the dump's line: $header")
    }
}

/** A class of an [AbiDump]: its [name], the line that declares it, and its members' lines. */
internal class AbiClass(
    val name: String,
    val header: String,
    val members: List<String>
) {
    /** The class's own line and each member, each a [Declaration]. */
    val declarations: List<Declaration>
        get() = listOf(Declaration(name, null, header)) + members.map { Declaration(name, it, it) }
}

/**
 * One line of a dump: a class's own line, where [member] is null, or one of its members.
 *
 * @property owner the class's name.
 * @property member the member's line, or null for the class's own.
 * @property line what the dump writes.
 */
internal data class Declaration(
    val owner: String,
    val member: String?,
    val line: String
) {
    /** How it is told apart from the others: the class's name, and the member's line after `::`. */
    val key: String
        get() = if (member == null) "$owner ::class $line" else "$owner :: $member"

    /** The package it belongs to, in a Kotlin package's form: `com.pantrixui.android.foundation.theme`. */
    val packageName: String
        get() = owner.substringBeforeLast('/').replace('/', '.')
}
