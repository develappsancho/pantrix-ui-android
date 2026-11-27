package com.pantrixui.android.demo.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.demo.page.DocText
import com.pantrixui.android.foundation.theme.PantrixTheme

/** Bir sayfanın içindeki bölüm başlığı ve altında, verildiyse, bölümün ne olduğunu söyleyen bir iki cümle. */
@Composable
internal fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
        PantrixText(text = title, style = PantrixTheme.typography.title, role = TextRole.Heading(level = 2))
        if (summary != null) {
            DocText(
                text = summary,
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}
