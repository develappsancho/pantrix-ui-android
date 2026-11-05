package com.pantrixui.android.plugins.abi

/**
 * A function of an ABI dump, as a caller that gives its arguments by position sees it: its class, its name, and the
 * JVM descriptors of the parameters it is given. A composable's parameters stop before the `Composer` the compiler
 * adds, and the numbers that follow it.
 *
 * @property owner the class that declares it, `com/pantrixui/android/foundation/theme/PantrixThemeKt`.
 * @property name the function's name; a constructor's is `<init>`.
 * @property parameters the descriptors of its parameters, in their order.
 */
internal data class DumpedFunction(
    val owner: String,
    val name: String,
    val parameters: List<String>
) {
    /** The function as a message names it: `PantrixThemeKt.PantrixTheme(PantrixColors, Boolean, …)`. */
    val written: String
        get() {
            val shown = parameters.take(SHOWN).joinToString { it.readable() }
            val rest = if (parameters.size > SHOWN) ", … ${parameters.size} in all" else ""
            return "${owner.substringAfterLast('/')}.$name($shown$rest)"
        }
}

/**
 * The functions of an ABI dump. The compiler's synthetic ones and the bridges that fill in default arguments are left
 * out: they follow the functions they stand for.
 */
internal fun functionsOf(dump: String): List<DumpedFunction> {
    var owner: String? = null
    val functions = mutableListOf<DumpedFunction>()
    dump.lineSequence().forEach { line ->
        CLASS.find(line)?.takeIf { !line.startsWith("\t") }?.let { owner = it.groupValues[1] }
        val function = FUNCTION.find(line) ?: return@forEach
        val name = function.groupValues[1]
        if (" synthetic " in line || name.endsWith("\$default")) return@forEach
        val parameters = descriptors(function.groupValues[2])
        val given = parameters.indexOf(COMPOSER).takeIf { it >= 0 }?.let { parameters.take(it) } ?: parameters
        functions += DumpedFunction(checkNotNull(owner) { "a function outside a class: $line" }, name, given)
    }
    return functions
}

/**
 * The functions of [before] that no function of [after] starts with the parameters of, by class and name: a call to
 * one of them that gives its arguments by position no longer compiles, or calls something else.
 */
internal fun brokenCalls(
    before: List<DumpedFunction>,
    after: List<DumpedFunction>
): List<DumpedFunction> {
    val now = after.groupBy { it.owner to it.name }
    return before.filter { old ->
        now[old.owner to old.name].orEmpty().none { new -> new.parameters.take(old.parameters.size) == old.parameters }
    }
}

/** The descriptors of a list of JVM parameters, `ILjava/lang/String;[J` as `I`, `Ljava/lang/String;` and `[J`. */
private fun descriptors(list: String): List<String> {
    val found = mutableListOf<String>()
    var start = 0
    while (start < list.length) {
        var end = start
        while (list[end] == '[') end++
        end = if (list[end] == 'L') list.indexOf(';', end) + 1 else end + 1
        found += list.substring(start, end)
        start = end
    }
    return found
}

/** A descriptor as a person reads it: `Ljava/lang/String;` as `String`, `[J` as `Array<J>`. */
private fun String.readable(): String = when {
    startsWith("[") -> "Array<${drop(1).readable()}>"
    startsWith("L") -> drop(1).removeSuffix(";").substringAfterLast('/').substringAfterLast('$')
    else -> this
}

/** How many parameters a message shows of a function. */
private const val SHOWN = 4

private const val COMPOSER = "Landroidx/compose/runtime/Composer;"

/** The header of a class in a dump: `public final class com/pantrixui/android/foundation/X {`. */
private val CLASS = Regex("""\bclass (\S+)""")

/** A function of a dump, its name and its parameters: `public static final fun X (IZ)V`. */
private val FUNCTION = Regex("""\bfun (\S+) \((.*)\)\S+\s*$""")
