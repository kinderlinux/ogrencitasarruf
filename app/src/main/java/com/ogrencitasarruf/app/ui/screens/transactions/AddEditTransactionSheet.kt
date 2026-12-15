package com.ogrencitasarruf.app.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.ui.components.CategoryVisuals
import com.ogrencitasarruf.app.ui.components.DefterMiniCalendar
import com.ogrencitasarruf.app.ui.screens.categories.CategoryEditDialog
import com.ogrencitasarruf.app.util.DateUtils
import com.ogrencitasarruf.app.util.MoneyFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    categories: List<CategoryEntity>,
    recentCategoryIds: List<String>,
    editingTransaction: TransactionEntity?,
    initialType: String = "expense",
    defaultTransactionType: String = "expense",
    defaultCategoryId: String? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        type: String,
        amountMinor: Long,
        categoryId: String,
        occurredAt: Long,
        note: String?
    ) -> Unit,
    onAddCustomCategory: ((name: String, type: String, iconKey: String, colorKey: String, onCreated: (String) -> Unit) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember(editingTransaction, initialType, defaultTransactionType) {
        mutableStateOf(editingTransaction?.type ?: if (initialType != "expense") initialType else defaultTransactionType)
    }
    var amountText by remember(editingTransaction) {
        mutableStateOf(
            editingTransaction?.let {
                val major = it.amountMinor / 100
                val minor = it.amountMinor % 100
                if (minor == 0L) major.toString() else "$major,${minor.toString().padStart(2, '0')}"
            } ?: ""
        )
    }
    var selectedCategoryId by remember(editingTransaction, defaultCategoryId) {
        mutableStateOf(editingTransaction?.categoryId ?: defaultCategoryId ?: "")
    }
    var occurredAt by remember(editingTransaction) {
        mutableLongStateOf(editingTransaction?.occurredAt ?: DateUtils.todayMillis())
    }
    var note by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.note ?: "")
    }
    var searchQuery by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showCalendar by remember { mutableStateOf(false) }

    val filteredCategories = remember(categories, type, searchQuery, recentCategoryIds) {
        val byType = categories.filter { it.type == type }
        val queried = if (searchQuery.isBlank()) {
            byType
        } else {
            byType.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
        }
        queried.sortedWith(
            compareBy<CategoryEntity> { cat ->
                val idx = recentCategoryIds.indexOf(cat.id)
                if (idx >= 0) idx else Int.MAX_VALUE
            }.thenBy { it.sortOrder }
        )
    }

    val effectiveSelectedCat = remember(filteredCategories, selectedCategoryId) {
        if (filteredCategories.any { it.id == selectedCategoryId }) {
            selectedCategoryId
        } else {
            filteredCategories.firstOrNull()?.id ?: ""
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (editingTransaction == null) "Yeni İşlem" else "İşlemi Düzenle",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = type == "expense",
                    onClick = {
                        type = "expense"
                        categoryError = null
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Gider")
                }
                SegmentedButton(
                    selected = type == "income",
                    onClick = {
                        type = "income"
                        categoryError = null
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Gelir")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    amountError = null
                },
                label = { Text("Tutar (₺) *") },
                placeholder = { Text("Örn. 75 veya 75,50") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = amountError != null,
                supportingText = amountError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                textStyle = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Kategori *", style = MaterialTheme.typography.titleMedium)
                TextButton(
                    onClick = { showCategoryDialog = true },
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Yeni Kategori Ekle", style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))

            if (categories.count { it.type == type } > 8) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Kategori ara...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                filteredCategories.forEach { cat ->
                    FilterChip(
                        selected = effectiveSelectedCat == cat.id,
                        onClick = {
                            selectedCategoryId = cat.id
                            categoryError = null
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = CategoryVisuals.iconFor(cat.iconKey),
                                contentDescription = null
                            )
                        },
                        label = { Text(cat.name) }
                    )
                }
            }

            categoryError?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Tarih *", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = { showCalendar = !showCalendar },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${DateUtils.formatDateLabel(occurredAt)} (${DateUtils.formatShortDayMonth(occurredAt)})",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (showCalendar) {
                Spacer(modifier = Modifier.height(8.dp))
                DefterMiniCalendar(
                    selectedDate = DateUtils.toLocalDate(occurredAt),
                    onDateSelected = { selectedLocalDate ->
                        occurredAt = DateUtils.toEpochMillis(selectedLocalDate)
                        showCalendar = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Not (opsiyonel)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Vazgeç")
                }
                Button(
                    onClick = {
                        val parsedMinor = MoneyFormatter.parseToMinor(amountText, requirePositive = true)
                        var isValid = true
                        if (parsedMinor == null) {
                            amountError = "Tutar zorunlu (0'dan büyük olmalı)."
                            isValid = false
                        }
                        if (effectiveSelectedCat.isBlank()) {
                            categoryError = "Kategori seçilmesi zorunlu."
                            isValid = false
                        }
                        if (!isValid) return@Button

                        onSave(
                            editingTransaction?.id,
                            type,
                            parsedMinor!!,
                            effectiveSelectedCat,
                            occurredAt,
                            note
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Kaydet")
                }
            }
        }
    }

    if (showCategoryDialog) {
        CategoryEditDialog(
            initialType = type,
            onDismiss = { showCategoryDialog = false },
            onSave = { name, catType, iconKey, colorKey ->
                if (onAddCustomCategory != null) {
                    onAddCustomCategory(name, catType, iconKey, colorKey) { newCatId ->
                        selectedCategoryId = newCatId
                        categoryError = null
                    }
                }
                showCategoryDialog = false
            }
        )
    }
}
