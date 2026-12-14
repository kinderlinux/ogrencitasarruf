package com.ogrencitasarruf.app.ui.screens.dashboard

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.components.EmptyStateCard
import com.ogrencitasarruf.app.ui.screens.transactions.AddEditTransactionSheet
import com.ogrencitasarruf.app.ui.screens.transactions.TransactionRowCard
import com.ogrencitasarruf.app.ui.theme.LocalDefterColors
import com.ogrencitasarruf.app.util.MoneyFormatter

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenSettings: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenAnalysis: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val defterColors = LocalDefterColors.current
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Hızlı İşlem Ekle")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val greeting = if (state.displayName.isNullOrBlank()) {
                            "Defterim"
                        } else {
                            "Merhaba, ${state.displayName}"
                        }
                        Text(text = greeting, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "Bu ay ne kadar harcayabilirim?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Ayarlar")
                    }
                }
            }

            if (state.dueAllowances.isNotEmpty()) {
                item {
                    DefterCard {
                        Text(
                            text = "Eksik Harçlık Dönemleri (${state.dueAllowances.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val totalDue = state.dueAllowances.sumOf { it.amountMinor }
                        Text(
                            text = "${state.dueAllowances.joinToString(", ") { it.label }} için toplam ${MoneyFormatter.formatMinor(totalDue, showDecimals = false)} eklensin mi?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.confirmDueAllowances(state.dueAllowances) },
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text("Ekle")
                            }
                            OutlinedButton(
                                onClick = viewModel::dismissDueAllowances,
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text("Atla")
                            }
                        }
                    }
                }
            }

            // 1. Kalan / Harcanabilir Bakiye + 2. Bu Ay Gelir-Gider Özeti
            item {
                DefterCard {
                    Text(
                        text = "Kalan Bakiye",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = MoneyFormatter.formatMinor(state.totalBalanceMinor),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Bu Ay Gelir",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = MoneyFormatter.formatMinor(state.monthIncomeMinor, showDecimals = false),
                                style = MaterialTheme.typography.titleMedium,
                                color = defterColors.income
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Bu Ay Gider",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = MoneyFormatter.formatMinor(state.monthExpenseMinor, showDecimals = false),
                                style = MaterialTheme.typography.titleMedium,
                                color = defterColors.expense
                            )
                        }
                    }
                }
            }

            // 3. Aktif Hedef İlerlemesi
            item {
                val goal = state.activeGoal
                if (goal == null) {
                    DefterCard(onClick = onOpenGoals) {
                        Text("Aktif Birikim Hedefi Yok", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Birikim hedefi belirleyerek ilerlemeni buradan takip edebilirsin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val progress = (goal.savedAmountMinor.toFloat() / goal.targetAmountMinor.coerceAtLeast(1L).toFloat())
                        .coerceIn(0f, 1f)
                    val pct = ((goal.savedAmountMinor * 100L) / goal.targetAmountMinor.coerceAtLeast(1L)).toInt().coerceIn(0, 100)
                    DefterCard(onClick = onOpenGoals) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(goal.name, style = MaterialTheme.typography.titleMedium)
                            Text("%$pct", style = MaterialTheme.typography.labelLarge, color = defterColors.amber)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = defterColors.amber
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${MoneyFormatter.formatMinor(goal.savedAmountMinor, showDecimals = false)} / ${MoneyFormatter.formatMinor(goal.targetAmountMinor, showDecimals = false)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Tasarruf Öneri Kartı
            state.topTip?.let { tip ->
                item {
                    DefterCard(onClick = onOpenAnalysis) {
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

            // Son İşlemler
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Son İşlemler", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onOpenTransactions) {
                        Text("Tümünü Gör")
                    }
                }
            }

            if (state.recentTransactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Henüz işlem yok",
                        subtitle = "İlk kaydı eklemek için + düğmesine dokun."
                    )
                }
            } else {
                items(state.recentTransactions, key = { it.id }) { tx ->
                    TransactionRowCard(
                        transaction = tx,
                        category = state.categoryMap[tx.categoryId],
                        onClick = onOpenTransactions
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddEditTransactionSheet(
            categories = state.categories,
            recentCategoryIds = state.recentCategoryIds,
            editingTransaction = null,
            onDismiss = { showAddSheet = false },
            onSave = { _, type, amountMinor, categoryId, occurredAt, note ->
                viewModel.saveQuickTransaction(type, amountMinor, categoryId, occurredAt, note)
                showAddSheet = false
            }
        )
    }
}
