package com.ogrencitasarruf.app.ui.screens.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.components.DefterTabHeader
import com.ogrencitasarruf.app.ui.components.EmptyStateCard
import com.ogrencitasarruf.app.ui.theme.LocalDefterColors
import com.ogrencitasarruf.app.ui.theme.LocalDefterSpacing
import com.ogrencitasarruf.app.util.MoneyFormatter

@Composable
fun GoalsScreen(
    viewModel: GoalsViewModel,
    onOpenSimulation: () -> Unit
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val defterColors = LocalDefterColors.current
    val spacing = LocalDefterSpacing.current
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var contributionTarget by remember { mutableStateOf<Pair<GoalEntity, Boolean>?>(null) } // Goal, isAdd
    var deletingGoal by remember { mutableStateOf<GoalEntity?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddGoalDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Hedef Ekle")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            DefterTabHeader(
                title = "Birikim Hedefleri",
                subtitle = "Hedeflerini takip et ve simülasyon dene"
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.listSpacing)
            ) {
                item {
                    DefterCard(onClick = onOpenSimulation) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sanal Birikim Simülatörü", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Düzenli eklemelerle birikiminin zaman içinde nasıl büyüyebileceğini gör.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (goals.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Bir hedef belirle",
                        subtitle = "Sağ alttaki + düğmesiyle kitap, kurs veya başka bir hedef için birikim planı oluştur."
                    )
                }
            } else {
                items(goals, key = { it.id }) { goal ->
                    val remaining = (goal.targetAmountMinor - goal.savedAmountMinor).coerceAtLeast(0L)
                    val progress = (goal.savedAmountMinor.toFloat() / goal.targetAmountMinor.coerceAtLeast(1L).toFloat())
                        .coerceIn(0f, 1f)
                    val pct = ((goal.savedAmountMinor * 100L) / goal.targetAmountMinor.coerceAtLeast(1L)).toInt().coerceIn(0, 100)
                    val isCompleted = goal.savedAmountMinor >= goal.targetAmountMinor

                    DefterCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(goal.name, style = MaterialTheme.typography.titleMedium)
                                if (isCompleted) {
                                    Text(
                                        text = "Hedef tamamlandı",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = defterColors.income
                                    )
                                }
                            }
                            IconButton(onClick = { deletingGoal = goal }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Hedefi Sil",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isCompleted) defterColors.income else defterColors.amber
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${MoneyFormatter.formatMinor(goal.savedAmountMinor, showDecimals = false)} / ${MoneyFormatter.formatMinor(goal.targetAmountMinor, showDecimals = false)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "%$pct • Kalan ${MoneyFormatter.formatMinor(remaining, showDecimals = false)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { contributionTarget = goal to true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text("Para Ekle")
                            }
                            OutlinedButton(
                                onClick = { contributionTarget = goal to false },
                                enabled = goal.savedAmountMinor > 0L,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text("Para Çıkar")
                            }
                        }
                    }
                }
            }
        }
        }
    }

    if (showAddGoalDialog) {
        var name by remember { mutableStateOf("") }
        var targetInput by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = { Text("Yeni Birikim Hedefi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            error = null
                        },
                        label = { Text("Hedef Adı") },
                        placeholder = { Text("Örn. Kitap Seti") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = {
                            targetInput = it
                            error = null
                        },
                        label = { Text("Hedef Tutar (₺)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isBlank()) {
                        error = "Hedef adı gir."
                        return@TextButton
                    }
                    val amount = MoneyFormatter.parseToMinor(targetInput, requirePositive = true)
                    if (amount == null) {
                        error = "Geçerli bir tutar gir."
                        return@TextButton
                    }
                    viewModel.createGoal(name, amount, null)
                    showAddGoalDialog = false
                }) {
                    Text("Oluştur")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    contributionTarget?.let { (goal, isAdd) ->
        var amountInput by remember { mutableStateOf("") }
        var noteInput by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { contributionTarget = null },
            title = { Text(if (isAdd) "Hedefe Para Ekle" else "Hedeften Para Çıkar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(goal.name, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = {
                            amountInput = it
                            error = null
                        },
                        label = { Text("Tutar (₺)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Not (opsiyonel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = MoneyFormatter.parseToMinor(amountInput, requirePositive = true)
                    if (amount == null) {
                        error = "Geçerli bir tutar gir."
                        return@TextButton
                    }
                    val signed = if (isAdd) amount else -amount
                    viewModel.contribute(goal.id, signed, noteInput)
                    contributionTarget = null
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { contributionTarget = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    deletingGoal?.let { goal ->
        AlertDialog(
            onDismissRequest = { deletingGoal = null },
            title = { Text("Hedefi Sil") },
            text = { Text("'${goal.name}' hedefini silmek istiyor musun?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGoal(goal.id)
                    deletingGoal = null
                }) {
                    Text("Sil", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingGoal = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}
