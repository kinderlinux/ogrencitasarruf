package com.ogrencitasarruf.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.data.remote.UpdateCheckState
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.components.DefterTabHeader
import com.ogrencitasarruf.app.ui.components.EmptyStateCard
import com.ogrencitasarruf.app.ui.components.ExpenseDonutContent
import com.ogrencitasarruf.app.ui.screens.transactions.AddEditTransactionSheet
import com.ogrencitasarruf.app.ui.screens.transactions.TransactionRowCard
import com.ogrencitasarruf.app.ui.theme.LocalDefterColors
import com.ogrencitasarruf.app.ui.theme.LocalDefterSpacing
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
    val spacing = LocalDefterSpacing.current
    var showAddSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf("expense") }
    val uriHandler = LocalUriHandler.current

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    sheetInitialType = "expense"
                    showAddSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Hızlı İşlem Ekle")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val greeting = if (state.displayName.isNullOrBlank()) {
                "Defterim"
            } else {
                "Merhaba, ${state.displayName}"
            }
            DefterTabHeader(
                title = greeting,
                subtitle = "Bu ay ne kadar harcayabilirim?",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            IconButton(onClick = viewModel::checkUpdateManual) {
                                Icon(
                                    imageVector = Icons.Outlined.SystemUpdate,
                                    contentDescription = "Güncellemeleri Denetle"
                                )
                            }
                            if (state.updateCheckState is UpdateCheckState.UpdateAvailable) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Outlined.Settings, contentDescription = "Ayarlar")
                        }
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.listSpacing)
            ) {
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

                // 1. Kalan / Harcanabilir Bakiye + 2. Bu Ay Gelir-Gider Özeti + Hızlı Ekleme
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
                        Spacer(modifier = Modifier.height(14.dp))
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
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    sheetInitialType = "expense"
                                    showAddSheet = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Outlined.ArrowUpward, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Harcama Ekle")
                            }
                            OutlinedButton(
                                onClick = {
                                    sheetInitialType = "income"
                                    showAddSheet = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Outlined.ArrowDownward, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gelir Ekle")
                            }
                        }
                    }
                }

                // 3. Aktif Hedef İlerlemesi
                if (state.showGoal) {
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
                }

                // Grafik Özeti Kartı
                if (state.showChart) {
                    item {
                        DefterCard(onClick = onOpenAnalysis) {
                            Text("Bu Ay Harcama Özeti", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(10.dp))
                            if (state.monthExpenseBreakdown.isEmpty()) {
                                Text(
                                    text = "Bu dönemde gösterilecek harcama yok",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                ExpenseDonutContent(
                                    breakdown = state.monthExpenseBreakdown,
                                    donutSizeDp = 96
                                )
                            }
                        }
                    }
                }

                // Tasarruf Öneri Kartı
                if (state.showTip) {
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
                }

                // Son İşlemler
                if (state.showRecent) {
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
                                subtitle = "Harcama veya gelir ekle düğmeleriyle ilk kaydı oluşturabilirsin."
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
        }
    }

    if (state.updateCheckState !is UpdateCheckState.Idle) {
        UpdateDialog(
            updateState = state.updateCheckState,
            onDismiss = viewModel::dismissUpdateDialog,
            onOpenBrowser = { url -> uriHandler.openUri(url) }
        )
    }

    if (showAddSheet) {
        AddEditTransactionSheet(
            categories = state.categories,
            recentCategoryIds = state.recentCategoryIds,
            editingTransaction = null,
            initialType = sheetInitialType,
            onDismiss = { showAddSheet = false },
            onSave = { _, type, amountMinor, categoryId, occurredAt, note ->
                viewModel.saveQuickTransaction(type, amountMinor, categoryId, occurredAt, note)
                showAddSheet = false
            },
            onAddCustomCategory = { name, type, iconKey, colorKey, onCreated ->
                viewModel.addCustomCategory(name, type, iconKey, colorKey, onCreated)
            }
        )
    }
}
