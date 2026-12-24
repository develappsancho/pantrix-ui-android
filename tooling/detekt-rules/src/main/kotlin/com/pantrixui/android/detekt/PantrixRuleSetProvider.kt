package com.pantrixui.android.detekt

import com.pantrixui.android.detekt.rules.ColorOutsideTokens
import com.pantrixui.android.detekt.rules.DrawnPastTheFile
import com.pantrixui.android.detekt.rules.EmptyComposableDefault
import com.pantrixui.android.detekt.rules.FixedSideLayout
import com.pantrixui.android.detekt.rules.ImageWithoutDescription
import com.pantrixui.android.detekt.rules.KDocNotASentence
import com.pantrixui.android.detekt.rules.LiteralTextInLibrary
import com.pantrixui.android.detekt.rules.NoFoundationPrimitive
import com.pantrixui.android.detekt.rules.NoMaterialImport
import com.pantrixui.android.detekt.rules.RawTestTag
import com.pantrixui.android.detekt.rules.SettingInStrings
import com.pantrixui.android.detekt.rules.SizeOutsideStyle
import com.pantrixui.android.detekt.rules.TagFromVisibleText
import com.pantrixui.android.detekt.rules.TagKeyLast
import com.pantrixui.android.detekt.rules.UndocumentedParameter
import com.pantrixui.android.detekt.rules.UnmarkedComponent
import com.pantrixui.android.detekt.rules.UntaggedControl
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

/**
 * Pantrix UI's rule set for Android, `PantrixUIRule`: the library's own conventions, and the ones an app built on it is
 * asked to keep.
 *
 * Each rule is off unless a configuration turns it on. The set's own `config/config.yml` turns on those an app keeps,
 * `FixedSideLayout`, `ImageWithoutDescription` and `UntaggedControl`, where detekt builds upon its default
 * configuration; the library's configuration, `config/detekt/detekt.yml`, turns on the rest.
 */
class PantrixRuleSetProvider : RuleSetProvider {
    override val ruleSetId: String = "PantrixUIRule"

    override fun instance(config: Config): RuleSet = RuleSet(
        ruleSetId,
        listOf(
            NoMaterialImport(config),
            NoFoundationPrimitive(config),
            UnmarkedComponent(config),
            SettingInStrings(config),
            TagFromVisibleText(config),
            RawTestTag(config),
            EmptyComposableDefault(config),
            KDocNotASentence(config),
            UndocumentedParameter(config),
            TagKeyLast(config),
            LiteralTextInLibrary(config),
            FixedSideLayout(config),
            SizeOutsideStyle(config),
            ColorOutsideTokens(config),
            DrawnPastTheFile(config),
            ImageWithoutDescription(config),
            UntaggedControl(config)
        )
    )
}
