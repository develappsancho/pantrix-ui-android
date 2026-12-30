package com.pantrixui.android.demo.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Kartlardan bir ızgara: sütun sayısı pencerenin sınıfına değil ızgaranın kendi genişliğine göre seçilir. Aynı
 * pencerede yan menü açıkken içerik daha dardır ve bir sütun eksilir.
 *
 * Bir satırdaki kartlar aynı boydadır; son satırda eksik kalan yerler boş bırakılır, kalan kartlar satıra yayılmaz.
 *
 * @param minCell bir kartın inebileceği en dar genişlik: sütun sayısı bundan çıkar.
 * @param maxColumns en fazla kaç sütun.
 * @param cell bir kartın kendisi; satırının boyunu doldurması için verilen modifier ile.
 */
@Composable
internal fun <T> DemoGrid(
    items: List<T>,
    modifier: Modifier = Modifier,
    minCell: Dp = MIN_CELL,
    maxColumns: Int = MAX_COLUMNS,
    cell: @Composable (item: T, modifier: Modifier) -> Unit
) {
    val gap = PantrixTheme.spacing.md
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = demoGridColumns(maxWidth, gap, minCell, maxColumns)
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            items.chunked(columns).forEach { row -> DemoGridRow(items = row, columns = columns, cell = cell) }
        }
    }
}

/** [width] genişliğinde, kartları arasında [gap] olan bir ızgaraya kaç sütun sığdığı. */
internal fun demoGridColumns(
    width: Dp,
    gap: Dp,
    minCell: Dp = MIN_CELL,
    maxColumns: Int = MAX_COLUMNS
): Int = ((width + gap) / (minCell + gap)).toInt().coerceIn(1, maxColumns)

/** Izgaranın bir satırı. Tembel bir liste ızgarayı böyle, satır satır kurar. */
@Composable
internal fun <T> DemoGridRow(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    cell: @Composable (item: T, modifier: Modifier) -> Unit
) {
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        items.forEach { item ->
            Box(modifier = Modifier.weight(1f).fillMaxHeight(), propagateMinConstraints = true) {
                cell(item, Modifier.fillMaxHeight())
            }
        }
        repeat(columns - items.size) { Spacer(modifier = Modifier.weight(1f)) }
    }
}

private val MIN_CELL = 260.dp
private const val MAX_COLUMNS = 3
