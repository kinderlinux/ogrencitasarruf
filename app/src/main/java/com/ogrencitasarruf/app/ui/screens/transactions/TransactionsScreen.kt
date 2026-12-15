package com.ogrencitasarruf.app.ui.screens.transactions

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.ui.components.CategoryVisuals
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.components.DefterTabHeader
import com.ogrencitasarruf.app.ui.components.EmptyStateCard
import com.ogrencitasarruf.app.ui.theme.LocalDefterColors
import com.ogrencitasarruf.app.ui.theme.LocalDefterSpacing
import com.ogrencitasarruf.app.util.DateUtils
import com.ogrencitasarruf.app.util.MoneyFormatter

@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    onOpenCategories: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = LocalDefterSpacing.current
    var showAddSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf("expense") }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var deletingTx by remember { mutableStateOf<TransactionEntity?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTx = null
                    sheetInitialType = "expense"
                    showAddSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "İşlem Ekle")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            DefterTabHeader(
                title = "İşlemler",
                subtitle = "Gelir ve gider kayıtların",
                trailing = {
                    TextButton(onClick = onOpenCategories) {
                        Icon(Icons.Outlined.Category, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kategoriler")
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            editingTx = null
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
                            editingTx = null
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

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TxTypeFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = state.typeFilter == filter,
                            onClick = { viewModel.setTypeFilter(filter) },
                            label = { Text(filter.label) }
                        )
                    }
                    TxPeriodFilter.entries.forEach { period ->
                        FilterChip(
                            selected = state.periodFilter == period,
                            onClick = { viewModel.setPeriodFilter(period) },
                            label = { Text(period.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (state.transactions.isEmpty()) {
                    EmptyStateCard(
                        title = "Henüz işlem yok",
                        subtitle = "Harcama veya gelir ekle düğmesiyle ilk kaydını ekleyebilirsin."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(spacing.listSpacing)
                    ) {
                        items(state.transactions, key = { it.id }) { tx ->
                            val cat = state.categoryMap[tx.categoryId]
                            TransactionRowCard(
                                transaction = tx,
                                category = cat,
                                onClick = {
                                    editingTx = tx
                                    showAddSheet = true
                                },
                                onDeleteClick = { deletingTx = tx }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddEditTransactionSheet(
            categories = state.categories,
            recentCategoryIds = state.recentCategoryIds,
            editingTransaction = editingTx,
            initialType = sheetInitialType,
            onDismiss = { showAddSheet = false },
            onSave = { id, type, amountMinor, categoryId, occurredAt, note ->
                viewModel.saveTransaction(id, type, amountMinor, categoryId, occurredAt, note)
                showAddSheet = false
            },
            onAddCustomCategory = { name, type, iconKey, colorKey, onCreated ->
                viewModel.addCustomCategory(name, type, iconKey, colorKey, onCreated)
            }
        )
    }

    deletingTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { deletingTx = null },
            title = { Text("İşlemi Sil") },
            text = { Text("Bu kaydı defterden kalıcı olarak silmek istiyor musun?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTransaction(tx.id)
                    deletingTx = null
                }) {
                    Text("Sil", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTx = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}

@Composable
fun TransactionRowCard(
    transaction: TransactionEntity,
    category: CategoryEntity?,
    onClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null
) {
    val defterColors = LocalDefterColors.current
    val isIncome = transaction.type == "income"
    val amountColor = if (isIncome) defterColors.income else defterColors.expense
    val signedAmount = if (isIncome) transaction.amountMinor else -transaction.amountMinor

    DefterCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CategoryVisuals.iconFor(category?.iconKey ?: "category"),
                    contentDescription = null,
                    tint = CategoryVisuals.colorFor(category?.colorKey ?: "slate")
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category?.name ?: "Diğer",
                    style = MaterialTheme.typography.titleMedium
                )
                val meta = buildString {
                    append(DateUtils.formatDateLabel(transaction.occurredAt))
                    if (!transaction.note.isNullOrBlank()) {
                        append(" • ")
                        append(transaction.note)
                    }
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = MoneyFormatter.formatMinor(signedAmount, withSign = true),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = amountColor
            )
            if (onDeleteClick != null) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Sil",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
