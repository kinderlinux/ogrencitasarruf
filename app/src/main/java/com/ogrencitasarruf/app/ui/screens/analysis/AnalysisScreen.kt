package com.ogrencitasarruf.app.ui.screens.analysis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.components.DefterTabHeader
import com.ogrencitasarruf.app.ui.components.EmptyStateCard
import com.ogrencitasarruf.app.ui.components.ExpenseDonutContent
import com.ogrencitasarruf.app.ui.theme.LocalDefterColors
import com.ogrencitasarruf.app.ui.theme.LocalDefterSpacing
import com.ogrencitasarruf.app.util.DateUtils
import com.ogrencitasarruf.app.util.MoneyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(viewModel: AnalysisViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val defterColors = LocalDefterColors.current
    val spacing = LocalDefterSpacing.current
    var showDateRangePicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        DefterTabHeader(
            title = "Harcama Analizi",
            subtitle = "Dönem özeti, dağılım ve öneriler"
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.listSpacing)
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnalysisPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = state.period == period,
                            onClick = {
                                if (period == AnalysisPeriod.CUSTOM) {
                                    showDateRangePicker = true
                                } else {
                                    viewModel.setPeriod(period)
                                }
                            },
                            label = { Text(period.label) }
                        )
                    }
                }
                if (state.period == AnalysisPeriod.CUSTOM) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${DateUtils.formatShortDayMonth(DateUtils.toEpochMillis(state.customStartDate))} - ${DateUtils.formatShortDayMonth(DateUtils.toEpochMillis(state.customEndDate))}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!state.hasData) {
                item {
                    EmptyStateCard(
                        title = "Bu dönemde gösterilecek harcama yok",
                        subtitle = "Farklı bir dönem seçebilir veya yeni gelir/gider ekleyebilirsin."
                    )
                }
            } else {
                item {
                    DefterCard {
                        Text("Dönem Özeti", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Gelir", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    MoneyFormatter.formatMinor(state.summary.totalIncomeMinor, showDecimals = false),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = defterColors.income
                                )
                            }
                            Column {
                                Text("Gider", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    MoneyFormatter.formatMinor(state.summary.totalExpenseMinor, showDecimals = false),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = defterColors.expense
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Net", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    MoneyFormatter.formatMinor(state.summary.netMinor, showDecimals = false, withSign = true),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                        state.summary.topExpenseCategoryName?.let { topName ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "En çok harcanan: $topName (${MoneyFormatter.formatMinor(state.summary.topExpenseAmountMinor, showDecimals = false)})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (state.barPoints.isNotEmpty()) {
                    item {
                        IncomeExpenseBarCard(points = state.barPoints)
                    }
                }
            }

            // Haftalık / Aylık / Yıllık Harcama Pasta Grafikleri
            item {
                DefterCard {
                    Text("Harcama Dağılımı (Pasta Grafik)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PieChartPeriod.entries.forEach { piePeriod ->
                            FilterChip(
                                selected = state.pieChartPeriod == piePeriod,
                                onClick = { viewModel.setPieChartPeriod(piePeriod) },
                                label = { Text(piePeriod.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val pieData = when (state.pieChartPeriod) {
                        PieChartPeriod.WEEKLY -> state.weeklyBreakdown
                        PieChartPeriod.MONTHLY -> state.monthlyBreakdown
                        PieChartPeriod.YEARLY -> state.yearlyBreakdown
                    }
                    if (pieData.isEmpty()) {
                        Text(
                            text = "Bu dönemde gösterilecek harcama yok",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        ExpenseDonutContent(breakdown = pieData, donutSizeDp = 120)
                    }
                }
            }

            item {
                Text("Tasarruf Önerileri", style = MaterialTheme.typography.titleLarge)
            }
            items(state.tips, key = { it.ruleId }) { tip ->
                DefterCard {
                    Text(tip.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tip.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showDateRangePicker) {
        val rangeState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val s = rangeState.selectedStartDateMillis
                        val e = rangeState.selectedEndDateMillis
                        if (s != null && e != null) {
                            viewModel.setCustomRange(DateUtils.toLocalDate(s), DateUtils.toLocalDate(e))
                        }
                        showDateRangePicker = false
                    }
                ) {
                    Text("Uygula")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Vazgeç")
                }
            }
        ) {
            DateRangePicker(state = rangeState, modifier = Modifier.height(420.dp))
        }
    }
}

@Composable
private fun IncomeExpenseBarCard(points: List<DailyBarPoint>) {
    val defterColors = LocalDefterColors.current
    val maxVal = points.maxOf { maxOf(it.incomeMinor, it.expenseMinor) }.coerceAtLeast(1L)

    DefterCard {
        Text("Zaman Özeti (Gelir / Gider)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val groupWidth = size.width / points.size.coerceAtLeast(1)
            val barWidth = (groupWidth * 0.28f).coerceAtMost(28f)
            points.forEachIndexed { index, pt ->
                val centerX = groupWidth * index + groupWidth / 2f
                val incomeH = (pt.incomeMinor.toFloat() / maxVal.toFloat()) * (size.height - 16f)
                val expenseH = (pt.expenseMinor.toFloat() / maxVal.toFloat()) * (size.height - 16f)
                if (incomeH > 0f) {
                    drawRect(
                        color = defterColors.income,
                        topLeft = Offset(centerX - barWidth - 2f, size.height - incomeH),
                        size = Size(barWidth, incomeH)
                    )
                }
                if (expenseH > 0f) {
                    drawRect(
                        color = defterColors.expense,
                        topLeft = Offset(centerX + 2f, size.height - expenseH),
                        size = Size(barWidth, expenseH)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
