package com.ogrencitasarruf.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ogrencitasarruf.app.domain.usecase.CategoryBreakdownItem
import com.ogrencitasarruf.app.ui.theme.LocalDefterChartPalette
import com.ogrencitasarruf.app.ui.theme.LocalDefterColors
import com.ogrencitasarruf.app.ui.theme.LocalDefterCompactTopBar
import com.ogrencitasarruf.app.ui.theme.LocalDefterCornerStyle
import com.ogrencitasarruf.app.ui.theme.LocalDefterSpacing

@Composable
fun DefterTabHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: @Composable (RowScope.() -> Unit)? = null
) {
    val isCompact = LocalDefterCompactTopBar.current
    val minH = if (isCompact) 48.dp else 68.dp
    val vPad = if (isCompact) 4.dp else 10.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minH)
            .padding(horizontal = 16.dp, vertical = vPad),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = if (isCompact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank() && !isCompact) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = trailing
            )
        }
    }
}

@Composable
fun DefterCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = LocalDefterColors.current.border
    val cardPadding = LocalDefterSpacing.current.cardPadding
    val cornerRadius = LocalDefterCornerStyle.current
    val shape = RoundedCornerShape(cornerRadius)

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(modifier = Modifier.padding(cardPadding), content = content)
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(modifier = Modifier.padding(cardPadding), content = content)
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    DefterCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ExpenseDonutContent(
    breakdown: List<CategoryBreakdownItem>,
    donutSizeDp: Int = 120
) {
    val palette = LocalDefterChartPalette.current
    val topItems = remember(breakdown) {
        if (breakdown.size <= 5) breakdown
        else {
            val firstFive = breakdown.take(5)
            val restSum = breakdown.drop(5).sumOf { it.amountMinor }
            val restPct = breakdown.drop(5).sumOf { it.percentage }
            firstFive + CategoryBreakdownItem(
                categoryId = "other",
                categoryName = "Diğer",
                colorKey = "slate",
                amountMinor = restSum,
                percentage = restPct
            )
        }
    }
    val total = topItems.sumOf { it.amountMinor }.coerceAtLeast(1L)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(donutSizeDp.dp)) {
            var startAngle = -90f
            val stroke = Stroke(width = (donutSizeDp * 0.2f).dp.toPx(), cap = StrokeCap.Butt)
            topItems.forEachIndexed { idx, item ->
                val sweep = (item.amountMinor.toFloat() / total.toFloat()) * 360f
                drawArc(
                    color = palette[idx % palette.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = stroke
                )
                startAngle += sweep
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            topItems.forEachIndexed { idx, item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(palette[idx % palette.size])
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${item.categoryName} (%${item.percentage})",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
