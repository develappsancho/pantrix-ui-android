package com.pantrixui.android.plugins.ai

/** A parameter of a catalogue written by hand, with what a test does not ask about left at nothing. */
internal fun aiParameter(
    name: String,
    type: String,
    description: String
) = AiParameter(
    name = name,
    type = type,
    kind = "external",
    nullable = false,
    vararg = false,
    default = null,
    defaultNote = "",
    ref = null,
    description = description
)

/**
 * A declaration of a catalogue written by hand, with what a test does not ask about left at nothing: a top-level one
 * where it is given a [module] and a [packageName], a member where it is not.
 */
internal fun aiDeclaration(
    name: String,
    kind: String,
    description: String,
    id: String? = null,
    signature: String = "val $name",
    type: String? = null,
    composable: Boolean = false,
    parameters: List<AiParameter> = emptyList(),
    entries: List<AiEntry> = emptyList(),
    members: List<AiDeclaration> = emptyList(),
    companion: List<AiDeclaration> = emptyList(),
    returns: String = "",
    module: String? = null,
    packageName: String? = null,
    receiver: String? = null,
    modifiers: List<String> = emptyList()
) = AiDeclaration(
    id = id,
    name = name,
    kind = kind,
    modifiers = modifiers,
    composable = composable,
    receiver = receiver,
    signature = signature,
    type = type,
    value = null,
    description = description,
    returns = returns,
    deprecated = null,
    parameters = parameters,
    constructors = emptyList(),
    entries = entries,
    members = members,
    companion = companion,
    module = module,
    packageName = packageName,
    source = module?.let { AiSource("ui/$it/src/main/kotlin/Fixture.kt", 1) }
)
