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
 *
 * A constructor that takes a value class, a `Color` or a `Dp`, is synthetic as well, with a marker for its last
 * parameter, and is read here without the marker: a class that is given its first colour still has its constructor.
 */
internal fun functionsOf(dump: String): List<DumpedFunction> {
    var owner: String? = null
    val functions = mutableListOf<DumpedFunction>()
    val marked = mutableListOf<DumpedFunction>()
    dump.lineSequence().forEach { line ->
        CLASS.find(line)?.takeIf { !line.startsWith("\t") }?.let { owner = it.groupValues[1] }
        val function = FUNCTION.find(line) ?: return@forEach
        val name = function.groupValues[1]
        val owner = checkNotNull(owner) { "a function outside a class: $line" }
        val parameters = descriptors(function.groupValues[2])
        if (name == CONSTRUCTOR && parameters.lastOrNull() == MARKER) {
            marked += DumpedFunction(owner, name, parameters.dropLast(1))
            return@forEach
        }
        if (" synthetic " in line || name.endsWith("\$default")) return@forEach
        val given = parameters.indexOf(COMPOSER).takeIf { it >= 0 }?.let { parameters.take(it) } ?: parameters
        // A function that takes a value class carries a hash of those parameters after its name: `PantrixLink-NpZTi58`.
        functions += DumpedFunction(owner, name.substringBefore('-'), given)
    }
    val constructors = (functions + marked).toSet()
    return functions + marked.filterNot { it.isDefaultsBridgeOf(constructors) }
}

/**
 * Whether this is the constructor the compiler adds beside one of [constructors] to fill in its defaults: it takes the
 * other's parameters, and after them one `Int` for every thirty-two of those, whose bits say which were left out.
 */
private fun DumpedFunction.isDefaultsBridgeOf(constructors: Set<DumpedFunction>): Boolean = (1..parameters.size)
    .takeWhile { count -> parameters[parameters.size - count] == "I" }
    .any { count ->
        val own = parameters.dropLast(count)
        count == (own.size + BITS - 1) / BITS && copy(parameters = own) in constructors
    }

/**
 * The functions of [before] that a call written against them no longer reaches in [after], by class and name: no
 * function there starts with their parameters, or takes them with more right before its `tagKey`, where [tags] says
 * it has one. A parameter added at the end, or before a `tagKey`, keeps a call that gives its arguments by position
 * working, but for the key itself, which a call names; one put in among the others, taken away, or changed in its
 * type breaks it, and so does a function taken away.
 */
internal fun brokenCalls(
    before: List<DumpedFunction>,
    after: List<DumpedFunction>,
    tags: TagPlaces = TagPlaces.NONE
): List<DumpedFunction> {
    val now = after.groupBy { it.owner to it.name }
    return before.filter { old ->
        now[old.owner to old.name].orEmpty().none { new ->
            new.parameters.take(old.parameters.size) == old.parameters ||
                tags.of(new).any { tag -> new.addsBefore(tag, old) }
        }
    }
}

/**
 * Whether this function takes [old]'s parameters with more put in right before the `tagKey` it takes at [tag]: what
 * comes before them and what comes from the key on are [old]'s.
 */
private fun DumpedFunction.addsBefore(
    tag: Int,
    old: DumpedFunction
): Boolean {
    val added = parameters.size - old.parameters.size
    if (added <= 0 || tag < added) return false
    val from = tag - added
    return parameters.take(from) == old.parameters.take(from) && parameters.drop(tag) == old.parameters.drop(from)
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

private const val CONSTRUCTOR = "<init>"

/** What tells the constructors the compiler adds from the ones a class is written with. */
private const val MARKER = "Lkotlin/jvm/internal/DefaultConstructorMarker;"

/** How many parameters one `Int` of a defaults' bridge has a bit for. */
private const val BITS = 32

/** The header of a class in a dump: `public final class com/pantrixui/android/foundation/X {`. */
private val CLASS = Regex("""\bclass (\S+)""")

/** A function of a dump, its name and its parameters: `public static final fun X (IZ)V`. */
private val FUNCTION = Regex("""\bfun (\S+) \((.*)\)\S+\s*$""")
