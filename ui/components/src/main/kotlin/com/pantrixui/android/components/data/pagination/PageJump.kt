package com.pantrixui.android.components.data.pagination

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.platform.numberKeyboardOptions
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Goes to a page of a long list by its number: the words "Go to page" and, beside them, a short field the number
 * is typed in.
 *
 * It stands beside a [PantrixPagination] in a table's foot, for a list of more pages than a reader steps through.
 * Enter, or the action of a keyboard on the screen, asks for the page that was typed, with [onPageChange], and
 * empties the field for the next number. The field keeps the focus, so that a second page is typed without another
 * press. A number that is no page's is taken as the nearest page: nought is the first page, and a number past the
 * last is the last. An empty field asks for nothing.
 *
 * The field takes digits alone: the Western ones and the ones the theme's language writes its numbers with. A sign
 * that is neither is dropped as it is typed, and out of a text that is pasted. It takes no more digits than the
 * last page's number has, so a number is never longer than the field: typing stops there, and a number pasted with
 * more digits is not put in, as a text field turns down a paste that does not fit. It brings up a keyboard of
 * numbers whose action is "go" (`numberKeyboardOptions`).
 *
 * The field is as wide as the last page's number needs, in the widest of the digits, and a digit more: a few
 * digits, and not a text field's width. It is no narrower than Android's touch target, or than it is tall. The
 * words stand before it, where the row starts: at the right in a language that is read from the right. They are
 * for the eye. A screen reader is given one control, the field, which is named by the words. The row is one line, as
 * tall as the field. In a place wider than itself it starts where the place does. In one too narrow for it the
 * words give way and the field does not.
 *
 * @param pageCount how many pages there are: the last page a number is taken as, and how many digits the field
 *   holds. A count under one is taken as one, as [PantrixPagination] takes it.
 * @param onPageChange told the page that was asked for, by its number, counted from one.
 * @param modifier applied to the row.
 * @param label the words before the field, and the field's name for a screen reader: the theme's "Go to page"
 *   unless given.
 * @param enabled whether a number can be typed: a row that cannot be used has its words in the disabled text colour
 *   and a field that is disabled, which takes no focus and says so.
 * @param tagKey a locale-independent key for automation: the row's tag is `PageJump_<tagKey>` and its words are
 *   `PageJump_<tagKey>.Text_label`. The field in it has the key `<tagKey>_page_jump`, and is tagged as a text field
 *   is: `TextField_<tagKey>_page_jump`. A key too long for a tag is cut, and `_page_jump` is kept whole. A page that
 *   is asked for is reported as `PageJump`, with the page and never with what was typed. That the field took the
 *   focus is reported as `PageJump` too, with the row's tag: the row is one component, and reports under one name.
 */
@PantrixComponent(
    name = "PageJump",
    category = "data",
    description = "Goes to a page of a long list by its number, typed into a short field beside the words that " +
        "name it: a pagination's companion in a table's foot.",
    keywords = ["go to page", "page number input", "jump to page", "page input"]
)
@PantrixExample(
    title = "In a table's foot, after the pagination",
    code = """
Row(
    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
    verticalAlignment = Alignment.CenterVertically
) {
    PantrixPagination(
        page = orders.page,
        pageCount = orders.pageCount,
        onPageChange = onPageChange,
        tagKey = "orders"
    )
    PantrixPageJump(
        pageCount = orders.pageCount,
        onPageChange = onPageChange,
        tagKey = "orders"
    )
}
"""
)
@PantrixExample(
    title = "Words of its own, while the list is loading",
    code = """
PantrixPageJump(
    pageCount = archive.pageCount,
    onPageChange = { page -> viewModel.openPage(page) },
    label = stringResource(R.string.go_to_issue),
    enabled = !loading,
    tagKey = "archive"
)
"""
)
@Composable
public fun PantrixPageJump(
    pageCount: Int,
    onPageChange: (page: Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String = PantrixTheme.strings.goToPage,
    enabled: Boolean = true,
    tagKey: String? = null
) {
    // What a list of nothing has is one empty page, as its pagination says.
    val pages = pageCount.coerceAtLeast(1)
    val digits = PantrixTheme.strings.digits
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    val typed = rememberTextFieldState()
    val longest = pages.toString().length
    val go by rememberUpdatedState(reported(onPageChange, tag))
    // Kept from one composition to the next: the field is told the same and is not set up again.
    val action = remember(typed, digits, pages) {
        KeyboardActionHandler {
            val page = pageTyped(typed.text, digits)
            if (page != null) {
                typed.clearText()
                go(page.coerceIn(1, pages))
            }
        }
    }
    WordsBesideAControl(words = label, enabled = enabled, tag = tag, tagKey = tagKey, modifier = modifier) {
        ReportedAs(COMPONENT, tag, itself = ASKED) {
            PantrixTextField(
                state = typed,
                modifier = Modifier.asWideAs(widthOfAPage(longest, digits)),
                enabled = enabled,
                maxLength = longest,
                // The limit is no rule the reader has to follow: it keeps the number in the field, and is not counted.
                showCharacterCount = false,
                keyboardOptions = remember { numberKeyboardOptions(ImeAction.Go) },
                onKeyboardAction = action,
                inputTransformation = remember(digits) { DigitsAlone(digits) },
                contentDescription = label,
                tagKey = tagKey?.let { key -> derivedTagKey(key, "page_jump") }
            )
        }
    }
}

/**
 * What asking for a page does: it is reported, by its number and not by what was typed, and given to the app. It
 * is made anew with the row, so it reports to who listens now and calls what the caller asks for now.
 */
@Composable
private fun reported(
    onPageChange: (Int) -> Unit,
    tag: String?
): (page: Int) -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return { page ->
        analytics.track(
            PantrixUiEvent(
                component = COMPONENT,
                action = ASKED,
                testTag = tag,
                screen = screen,
                props = mapOf("page" to page.toString())
            )
        )
        onPageChange(page)
    }
}

/**
 * How wide the field of a number of [longest] digits is, in pixels, asked as the field is measured: the padding at
 * each end of its box and, between them, that many of the widest digit and one more. The room of a digit more is
 * where the caret stands after the last one, and what keeps a number from filling its box to the edge.
 *
 * The digits are the Western ones and [digits], the language's own: both are typed, and one may be wider than the
 * other. The field is no narrower than Android's touch target, which the field keeps around itself, and no
 * narrower than its box is tall.
 */
@Composable
private fun widthOfAPage(
    longest: Int,
    digits: String
): Density.() -> Int {
    val signs = remember(digits) { (WESTERN_DIGITS + digits).toSet() }
    val measurer = rememberTextMeasurer(cacheSize = signs.size)
    val box = PantrixTheme.style(TextFieldStyle)
    val type = box.typed()
    val touch = PantrixTheme.platform.minTouchTarget
    return {
        val number = signs.maxOf { sign -> measurer.widthOf(sign.toString().repeat(longest + 1), type, this) }
        maxOf(number + box.horizontalPadding.roundToPx() * 2, touch.roundToPx(), box.height.roundToPx())
    }
}

/**
 * Lets digits alone into a field: the Western ones and [digits], the ten the language writes its numbers with. Every
 * other sign of an edit is taken out again, whether it was typed or came in a text that was pasted, and the digits
 * around it stay.
 */
private class DigitsAlone(private val digits: String) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        // From the end, so that the places before a sign that is taken out stay what they were.
        for (place in length - 1 downTo 0) {
            if (charAt(place).digitIn(digits) == null) replace(place, place + 1, "")
        }
    }
}

/**
 * The number [typed] is, written in Western digits, in [digits] or in both, or null where nothing is typed. A
 * number too large to count with is the largest there is: it is past every last page all the same.
 */
internal fun pageTyped(
    typed: CharSequence,
    digits: String
): Int? {
    val values = typed.mapNotNull { sign -> sign.digitIn(digits) }
    if (values.isEmpty()) return null
    val most = Int.MAX_VALUE.toLong()
    return values.fold(0L) { number, value -> minOf(number * TEN + value, most) }.toInt()
}

/** What this sign counts as a digit, a Western one or one of [digits], or null where it is neither. */
private fun Char.digitIn(digits: String): Int? {
    val own = digits.indexOf(this)
    return if (own >= 0) own else WESTERN_DIGITS.indexOf(this).takeIf { it >= 0 }
}

/** The name the row's tags and reports carry, and the action it reports a page that is asked for as. */
private const val COMPONENT = "PageJump"
private const val ASKED = "select"

/** The ten digits a number is written in wherever a language has none of its own, from nought to nine. */
private const val WESTERN_DIGITS = "0123456789"

/** A digit's place counts ten times the one after it. */
private const val TEN = 10
