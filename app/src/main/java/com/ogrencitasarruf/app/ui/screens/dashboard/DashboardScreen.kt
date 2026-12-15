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
    var sheetInitialType by remember { mutableStateOf(state.preferences.defaultTransactionType.lowercase()) }
    val uriHandler = LocalUriHandler.current

    val currency = state.preferences.currencySymbol
    val hide = state.preferences.hideAmounts
    val group = state.preferences.groupThousands

    val orderList = remember(state.preferences.dashboardOrder) {
        state.preferences.dashboardOrder.split(",").map { it.trim().lowercase() }.ifEmpty { listOf("recent", "goal", "tip", "chart") }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    sheetInitialType = state.preferences.defaultTransactionType.lowercase()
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
            val greeting = if (!state.displayName.isNullOrBlank()) {
                state.displayName!!
            } else {
                state.preferences.defterName.ifBlank { "Defterim" }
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
                                text = "${state.dueAllowances.joinToString(", ") { it.label }} için toplam ${MoneyFormatter.formatMinor(totalDue, showDecimals = false, currencySymbol = currency, hideAmounts = hide, groupThousands = group)} eklensin mi?",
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

                // Kalan Bakiye + Gelir/Gider Özet Kartı (Her zaman üstte sabit veya ana bileşen)
                item {
                    DefterCard {
                        Text(
                            text = "Kalan Bakiye",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = MoneyFormatter.formatMinor(state.totalBalanceMinor, currencySymbol = currency, hideAmounts = hide, groupThousands = group),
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
                                    text = MoneyFormatter.formatMinor(state.monthIncomeMinor, showDecimals = false, currencySymbol = currency, hideAmounts = hide, groupThousands = group),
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
                                    text = MoneyFormatter.formatMinor(state.monthExpenseMinor, showDecimals = false, currencySymbol = currency, hideAmounts = hide, groupThousands = group),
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

                // Render widgets according to dashboardOrder sequence
                orderList.distinct().forEach { key ->
                    when (key) {
                        "goal" -> {
                            if (state.preferences.showDashboardGoal) {
                                item(key = "widget_goal") {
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
                                                text = "${MoneyFormatter.formatMinor(goal.savedAmountMinor, showDecimals = false, currencySymbol = currency, hideAmounts = hide, groupThousands = group)} / ${MoneyFormatter.formatMinor(goal.targetAmountMinor, showDecimals = false, currencySymbol = currency, hideAmounts = hide, groupThousands = group)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "chart" -> {
                            if (state.preferences.showDashboardChart) {
                                item(key = "widget_chart") {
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
                        }
                        "tip" -> {
                            if (state.preferences.showDashboardTip) {
                                state.topTip?.let { tip ->
                                    item(key = "widget_tip") {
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
                        }
                        "recent" -> {
                            if (state.preferences.showDashboardRecent) {
                                item(key = "widget_recent_header") {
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
                                    item(key = "widget_recent_empty") {
                                        EmptyStateCard(
                                            title = "Henüz işlem yok",
                                            subtitle = "Harcama veya gelir ekle düğmeleriyle ilk kaydı oluşturabilirsin."
                                        )
                                    }
                                } else {
                                    items(state.recentTransactions, key = { "widget_tx_${it.id}" }) { tx ->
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
            defaultTransactionType = state.preferences.defaultTransactionType.lowercase(),
            defaultCategoryId = state.preferences.defaultCategoryId,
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
