package com.ogrencitasarruf.app.ui.screens.simulation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.domain.usecase.MonthlySnapshot
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.theme.LocalDefterColors
import com.ogrencitasarruf.app.util.MoneyFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SimulationScreen(
    viewModel: SimulationViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val defterColors = LocalDefterColors.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Birikim Simülatörü") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DefterCard {
                    Text(
                        text = "Sanal simülasyon — yatırım tavsiyesi değildir.",
                        style = MaterialTheme.typography.titleMedium,
                        color = defterColors.amber
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bu araç gerçek para kullanmaz. Girilen değerlere göre örnek birikim senaryosu hesaplar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                DefterCard {
                    OutlinedTextField(
                        value = state.startInput,
                        onValueChange = viewModel::updateStartAmount,
                        label = { Text("Başlangıç Tutarı (₺)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.monthlyInput,
                        onValueChange = viewModel::updateMonthlyAmount,
                        label = { Text("Aylık Düzenli Ekleme (₺)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.monthsInput,
                        onValueChange = viewModel::updateMonths,
                        label = { Text("Süre (Ay, 1-120)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Senaryo Seçimi", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.scenarios.forEach { scenario ->
                            FilterChip(
                                selected = state.selectedScenarioId == scenario.id,
                                onClick = { viewModel.selectScenario(scenario.id) },
                                label = { Text(scenario.name) }
                            )
                        }
                    }
                    state.scenarios.firstOrNull { it.id == state.selectedScenarioId }?.let { sel ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = sel.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    state.errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            state.result?.let { result ->
                item {
                    DefterCard {
                        Text("Tahmini Sonuç (${result.months} Ay)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = MoneyFormatter.formatMinor(result.finalBalanceMinor, showDecimals = false),
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Toplam Ana Para", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(MoneyFormatter.formatMinor(result.totalContributedMinor, showDecimals = false), style = MaterialTheme.typography.titleMedium)
                            }
                            Column {
                                Text("Senaryo Farkı", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    MoneyFormatter.formatMinor(result.totalGainMinor, showDecimals = false, withSign = true),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = defterColors.income
                                )
                            }
                        }
                    }
                }

                if (result.snapshots.size >= 2) {
                    item {
                        SimulationGrowthChart(snapshots = result.snapshots)
                    }
                }

                item {
                    Text("Dönemsel Büyüme Tablosu", style = MaterialTheme.typography.titleLarge)
                }

                val step = when {
                    result.snapshots.size > 36 -> 6
                    result.snapshots.size > 18 -> 3
                    else -> 1
                }
                val displayed = result.snapshots.filter { it.month == 1 || it.month % step == 0 || it.month == result.months }

                items(displayed, key = { it.month }) { snap ->
                    DefterCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${snap.month}. Ay", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = MoneyFormatter.formatMinor(snap.balanceMinor, showDecimals = false),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ana para: ${MoneyFormatter.formatMinor(snap.contributedMinor, showDecimals = false)} • Fark: +${MoneyFormatter.formatMinor(snap.gainMinor, showDecimals = false)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimulationGrowthChart(snapshots: List<MonthlySnapshot>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val baseColor = LocalDefterColors.current.amber
    val maxVal = snapshots.maxOf { it.balanceMinor }.coerceAtLeast(1L)

    DefterCard {
        Text("Büyüme Grafiği", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val totalPath = Path()
            val contributedPath = Path()
            val count = snapshots.size.coerceAtLeast(2)

            snapshots.forEachIndexed { idx, snap ->
                val x = (idx.toFloat() / (count - 1).toFloat()) * size.width
                val yTotal = size.height - (snap.balanceMinor.toFloat() / maxVal.toFloat()) * (size.height - 12f)
                val yBase = size.height - (snap.contributedMinor.toFloat() / maxVal.toFloat()) * (size.height - 12f)
                if (idx == 0) {
                    totalPath.moveTo(x, yTotal)
                    contributedPath.moveTo(x, yBase)
                } else {
                    totalPath.lineTo(x, yTotal)
                    contributedPath.lineTo(x, yBase)
                }
            }

            drawPath(
                path = contributedPath,
                color = baseColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
            drawPath(
                path = totalPath,
                color = lineColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            val last = snapshots.last()
            drawCircle(
                color = lineColor,
                radius = 7f,
                center = Offset(
                    size.width,
                    size.height - (last.balanceMinor.toFloat() / maxVal.toFloat()) * (size.height - 12f)
                )
            )
        }
    }
}
