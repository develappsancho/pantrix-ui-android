package com.pantrixui.android.detekt.rules

import org.jetbrains.kotlin.com.intellij.psi.PsiElement
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtAnnotated
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtEscapeStringTemplateEntry
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtImportDirective
import org.jetbrains.kotlin.psi.KtLiteralStringTemplateEntry
import org.jetbrains.kotlin.psi.KtModifierListOwner
import org.jetbrains.kotlin.psi.KtPackageDirective
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtValueArgument
import org.jetbrains.kotlin.psi.psiUtil.getStrictParentOfType

/** The name a call is made by, as written: `PantrixButton` for `PantrixButton(…)`. */
internal val KtCallExpression.calleeName: String?
    get() = calleeExpression?.text

/** The argument the call gives by [name], or null. */
internal fun KtCallExpression.argumentNamed(name: String): KtValueArgument? =
    valueArguments.firstOrNull { it.getArgumentName()?.asName?.asString() == name }

/** The arguments the call gives by position, before the first one given by name. */
internal val KtCallExpression.positionalArguments: List<KtValueArgument>
    get() = valueArguments.takeWhile { !it.isNamed() }

/** What a call is made on, `label` in `label.asTagKey()`, or null for a call made on nothing. */
internal val KtCallExpression.receiver: KtExpression?
    get() = (parent as? KtDotQualifiedExpression)?.takeIf { it.selectorExpression == this }?.receiverExpression

/** What a string literal says, where no template is in it; null for any other expression. */
internal val KtExpression.literalText: String?
    get() {
        val template = this as? KtStringTemplateExpression ?: return null
        val plain = template.entries.all { it is KtLiteralStringTemplateEntry || it is KtEscapeStringTemplateEntry }
        if (!plain) return null
        return template.entries.joinToString("") { (it as? KtEscapeStringTemplateEntry)?.unescapedValue ?: it.text }
    }

/** Whether the declaration is seen outside its file and its module: neither private, internal nor protected. */
internal val KtModifierListOwner.isPublic: Boolean
    get() = listOf(KtTokens.PRIVATE_KEYWORD, KtTokens.INTERNAL_KEYWORD, KtTokens.PROTECTED_KEYWORD).none(::hasModifier)

/** How many annotations of this short name the declaration carries. */
internal fun KtAnnotated.annotations(shortName: String): Int =
    annotationEntries.count { it.shortName?.asString() == shortName }

/** Whether the declaration carries an annotation of this short name. */
internal fun KtAnnotated.carries(shortName: String): Boolean = annotations(shortName) > 0

/** Whether the element is in an import or the package line, which name things without using them. */
internal val PsiElement.isInImportOrPackage: Boolean
    get() = getStrictParentOfType<KtImportDirective>() != null || getStrictParentOfType<KtPackageDirective>() != null

/** Whether the file the element is in matches [pattern]; never where there is no pattern. */
internal fun KtElement.isInFileMatching(pattern: Regex?): Boolean =
    pattern?.containsMatchIn(containingKtFile.virtualFilePath) == true

/** The text of a qualified name as written, spaces and line breaks left out, up to its call or type arguments. */
internal fun KtElement.qualifiedText(stopAt: Char): String = text.filterNot(Char::isWhitespace).substringBefore(stopAt)

/** Whether [path] is [pkg] or a name inside it. */
internal fun isIn(
    path: String,
    pkg: String
): Boolean = path == pkg || path.startsWith("$pkg.")
