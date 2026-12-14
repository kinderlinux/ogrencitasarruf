package com.ogrencitasarruf.app.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.data.datastore.AccentColor
import com.ogrencitasarruf.app.data.datastore.ThemeMode
import com.ogrencitasarruf.app.ui.components.CategoryVisuals
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.util.DateUtils

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { (state.step + 1) / 3f },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))

            when (state.step) {
                0 -> {
                    Text(
                        text = "Öğrenci Tasarruf Defteri",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Harçlığını, gelirlerini ve harcamalarını sade bir defter düzeninde takip et.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    DefterCard {
                        Text("1. Takip Et", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Gelir ve giderlerini saniyeler içinde kaydet, bu ay ne kadar harcayabileceğini net gör.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    DefterCard {
                        Text("2. Hedef Koy", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Kitap, kurs veya tatil için küçük birikim hedefleri oluştur ve ilerlemeni izle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    DefterCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.OfflineBolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                            Column {
                                Text("Tamamen Çevrimdışı", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Tüm verilerin yalnızca cihazında saklanır; internet gerekmez.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                1 -> {
                    Text(
                        text = "Seni Tanıyalım",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "İstersen adını ve düzenli harçlığını ekleyebilir, istersen bu adımı atlayabilirsin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = state.displayName,
                        onValueChange = viewModel::updateName,
                        label = { Text("İsim veya lakap (opsiyonel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    DefterCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Düzenli Harçlık", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Günü geldiğinde eklemek için sorulur.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.allowanceEnabled,
                                onCheckedChange = viewModel::setAllowanceEnabled
                            )
                        }

                        if (state.allowanceEnabled) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = state.allowanceAmountInput,
                                onValueChange = viewModel::updateAllowanceAmount,
                                label = { Text("Harçlık Tutarı (₺)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = state.allowancePeriod == "weekly",
                                    onClick = { viewModel.setAllowancePeriod("weekly") },
                                    label = { Text("Haftalık") }
                                )
                                FilterChip(
                                    selected = state.allowancePeriod == "monthly",
                                    onClick = { viewModel.setAllowancePeriod("monthly") },
                                    label = { Text("Aylık") }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (state.allowancePeriod == "weekly") {
                                Text("Hangi gün?", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    (1..7).forEach { day ->
                                        FilterChip(
                                            selected = state.allowanceDayOfWeek == day,
                                            onClick = { viewModel.setAllowanceDayOfWeek(day) },
                                            label = { Text(DateUtils.dayOfWeekName(day).take(3)) }
                                        )
                                    }
                                }
                            } else {
                                Text("Ayın hangi günü?", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                var showAllowanceDatePicker by remember { mutableStateOf(false) }
                                OutlinedButton(
                                    onClick = { showAllowanceDatePicker = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.CalendarToday, contentDescription = null)
                                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                    Text("Her ayın ${state.allowanceDayOfMonth}. günü (Takvimden seç)")
                                }
                                if (showAllowanceDatePicker) {
                                    val pickerState = rememberDatePickerState()
                                    DatePickerDialog(
                                        onDismissRequest = { showAllowanceDatePicker = false },
                                        confirmButton = {
                                            TextButton(onClick = {
                                                pickerState.selectedDateMillis?.let { millis ->
                                                    viewModel.setAllowanceDayOfMonth(DateUtils.toLocalDate(millis).dayOfMonth)
                                                }
                                                showAllowanceDatePicker = false
                                            }) {
                                                Text("Seç")
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(onClick = { showAllowanceDatePicker = false }) {
                                                Text("Vazgeç")
                                            }
                                        }
                                    ) {
                                        DatePicker(state = pickerState)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Text(
                        text = "Görünüm ve Güvenlik",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Defterinin temasını seç. Ayarlar'dan istediğin zaman değiştirebilirsin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    DefterCard {
                        Text("Tema Modu", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Vurgu Rengi", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AccentColor.entries.forEach { color ->
                                val swatch = CategoryVisuals.colorFor(color.key)
                                val selected = state.accentColor == color
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.setAccentColor(color) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = color.label,
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    DefterCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Uygulama Kilidi (PIN)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "İsteğe bağlı 4-6 haneli PIN belirle.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.pinEnabled,
                                onCheckedChange = viewModel::setPinEnabled
                            )
                        }
                        if (state.pinEnabled) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = state.pinInput,
                                onValueChange = viewModel::updatePinInput,
                                label = { Text("4-6 Haneli PIN") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            state.errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.step > 0) {
                OutlinedButton(
                    onClick = viewModel::prevStep,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Geri")
                }
            }
            if (state.step < 2) {
                Button(
                    onClick = viewModel::nextStep,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Devam Et")
                }
            } else {
                Button(
                    onClick = { viewModel.completeOnboarding(onCompleted) },
                    enabled = !state.isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Başla")
                }
            }
        }
    }
}
