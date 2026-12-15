package com.ogrencitasarruf.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.data.datastore.AccentColor
import com.ogrencitasarruf.app.data.datastore.CardDensity
import com.ogrencitasarruf.app.data.datastore.ChartPaletteOption
import com.ogrencitasarruf.app.data.datastore.FontSizeOption
import com.ogrencitasarruf.app.data.datastore.ThemeMode
import com.ogrencitasarruf.app.data.remote.UpdateCheckState
import com.ogrencitasarruf.app.ui.components.CategoryVisuals
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.components.DefterMiniCalendar
import com.ogrencitasarruf.app.util.DateUtils
import com.ogrencitasarruf.app.util.MoneyFormatter
import ogrencitasarruf.kinderlinux.com.github.BuildConfig

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenCategories: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenChangelog: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAllowanceDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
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
                    Text("Görünüm", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.preferences.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Vurgu Rengi", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccentColor.entries.forEach { color ->
                            val swatch = CategoryVisuals.colorFor(color.key)
                            val selected = state.preferences.accentColor == color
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
                                    Icon(Icons.Outlined.Check, contentDescription = color.label, tint = Color.White)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Yazı Boyutu", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FontSizeOption.entries.forEach { option ->
                            FilterChip(
                                selected = state.preferences.fontSizeOption == option,
                                onClick = { viewModel.setFontSizeOption(option) },
                                label = { Text(option.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Kart Yoğunluğu", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardDensity.entries.forEach { density ->
                            FilterChip(
                                selected = state.preferences.cardDensity == density,
                                onClick = { viewModel.setCardDensity(density) },
                                label = { Text(density.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Grafik Renk Paleti", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChartPaletteOption.entries.forEach { palette ->
                            FilterChip(
                                selected = state.preferences.chartPaletteOption == palette,
                                onClick = { viewModel.setChartPaletteOption(palette) },
                                label = { Text(palette.label) }
                            )
                        }
                    }
                }
            }

            item {
                DefterCard {
                    Text("Ana Sayfa Kartları", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    PreferenceToggleRow(
                        label = "Hedef Özeti",
                        checked = state.preferences.showDashboardGoal,
                        onCheckedChange = { viewModel.setDashboardCardVisibility(goal = it) }
                    )
                    PreferenceToggleRow(
                        label = "Grafik Özeti",
                        checked = state.preferences.showDashboardChart,
                        onCheckedChange = { viewModel.setDashboardCardVisibility(chart = it) }
                    )
                    PreferenceToggleRow(
                        label = "Öneri Kartı",
                        checked = state.preferences.showDashboardTip,
                        onCheckedChange = { viewModel.setDashboardCardVisibility(tip = it) }
                    )
                    PreferenceToggleRow(
                        label = "Son İşlemler",
                        checked = state.preferences.showDashboardRecent,
                        onCheckedChange = { viewModel.setDashboardCardVisibility(recent = it) }
                    )
                }
            }

            item {
                DefterCard(onClick = { showAllowanceDialog = true }) {
                    Text("Düzenli Harçlık", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    val rule = state.allowanceRule
                    val subtitle = if (rule != null && rule.isActive) {
                        val periodText = if (rule.period == "weekly") {
                            "Haftalık (${DateUtils.dayOfWeekName(rule.dayOfWeek ?: 1)})"
                        } else {
                            "Aylık (Her ayın ${rule.dayOfMonth ?: 1}. günü)"
                        }
                        "${MoneyFormatter.formatMinor(rule.amountMinor, showDecimals = false)} • $periodText"
                    } else {
                        "Kapalı — Dokunarak düzenli harçlık tanımlayabilirsin."
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                DefterCard(onClick = onOpenCategories) {
                    Text("Kategori Yönetimi", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Özel gelir/gider kategorisi ekle veya varsayılanları yönet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                DefterCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Uygulama Kilidi (PIN)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (state.preferences.appLockEnabled) "Etkin" else "Kapalı",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.preferences.appLockEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showPinDialog = true
                                } else {
                                    viewModel.setPinLock(false, null, false)
                                }
                            }
                        )
                    }
                    if (state.preferences.appLockEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Biyometrik Kilit Açma", style = MaterialTheme.typography.bodyLarge)
                            Switch(
                                checked = state.preferences.biometricEnabled,
                                onCheckedChange = { bio ->
                                    viewModel.setPinLock(true, null, bio)
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = { showPinDialog = true }) {
                            Text("PIN Değiştir")
                        }
                    }
                }
            }

            // Güncelleme Denetimi
            item {
                DefterCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Sürüm Güncelleme", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Mevcut sürüm: v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (state.updateCheckState !is UpdateCheckState.Checking) {
                            OutlinedButton(onClick = viewModel::checkForUpdates) {
                                Text("Denetle")
                            }
                        }
                    }

                    when (val updateState = state.updateCheckState) {
                        is UpdateCheckState.Checking -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "GitHub releases kontrol ediliyor...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        is UpdateCheckState.UpToDate -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "En güncel sürümü kullanıyorsunuz (v${updateState.currentVersion}).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is UpdateCheckState.UpdateAvailable -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Yeni Sürüm Mevcut: v${updateState.latestVersion}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = updateState.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { uriHandler.openUri(updateState.releaseUrl) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("GitHub Sürümünü Aç")
                                }
                            }
                        }
                        is UpdateCheckState.Error -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = updateState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        UpdateCheckState.Idle -> {}
                    }
                }
            }

            // Sürüm Notları / Neler Yeni?
            item {
                DefterCard(onClick = onOpenChangelog) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Sürüm Notları", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Neler yeni ve tüm sürüm geçmişi",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                DefterCard(onClick = onOpenAbout) {
                    Text("Hakkında", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Uygulama sürümü ve geliştirici bilgileri",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showAllowanceDialog) {
        val current = state.allowanceRule
        var enabled by remember { mutableStateOf(current?.isActive == true) }
        var amountText by remember {
            mutableStateOf(
                current?.let { (it.amountMinor / 100).toString() } ?: ""
            )
        }
        var period by remember { mutableStateOf(current?.period ?: "weekly") }
        var dayOfWeek by remember { mutableStateOf(current?.dayOfWeek ?: 1) }
        var dayOfMonth by remember { mutableStateOf(current?.dayOfMonth ?: 1) }
        var showAllowanceDatePicker by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAllowanceDialog = false },
            title = { Text("Düzenli Harçlık Ayarı") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Etkin", style = MaterialTheme.typography.titleMedium)
                        Switch(checked = enabled, onCheckedChange = { enabled = it })
                    }
                    if (enabled) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = {
                                amountText = it
                                error = null
                            },
                            label = { Text("Tutar (₺)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = period == "weekly",
                                onClick = { period = "weekly" },
                                label = { Text("Haftalık") }
                            )
                            FilterChip(
                                selected = period == "monthly",
                                onClick = { period = "monthly" },
                                label = { Text("Aylık") }
                            )
                        }
                        if (period == "weekly") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..7).forEach { d ->
                                    FilterChip(
                                        selected = dayOfWeek == d,
                                        onClick = { dayOfWeek = d },
                                        label = { Text(DateUtils.dayOfWeekName(d).take(3)) }
                                    )
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { showAllowanceDatePicker = !showAllowanceDatePicker },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null)
                                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                Text("Her ayın $dayOfMonth. günü (Takvimden seç)")
                            }
                            if (showAllowanceDatePicker) {
                                Spacer(modifier = Modifier.height(8.dp))
                                DefterMiniCalendar(
                                    selectedDate = java.time.LocalDate.now().withDayOfMonth(dayOfMonth.coerceIn(1, java.time.LocalDate.now().lengthOfMonth())),
                                    onDateSelected = { pickedDate ->
                                        dayOfMonth = pickedDate.dayOfMonth
                                        showAllowanceDatePicker = false
                                    }
                                )
                            }
                        }
                    }
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = if (enabled) {
                        MoneyFormatter.parseToMinor(amountText, requirePositive = true)
                    } else {
                        0L
                    }
                    if (enabled && minor == null) {
                        error = "Geçerli bir tutar gir."
                        return@TextButton
                    }
                    viewModel.saveAllowance(enabled, minor ?: 0L, period, dayOfWeek, dayOfMonth)
                    showAllowanceDialog = false
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAllowanceDialog = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("PIN Belirle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                pin = it
                                error = null
                            }
                        },
                        label = { Text("4-6 Haneli PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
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
                    if (pin.length < 4) {
                        error = "En az 4 haneli PIN gir."
                        return@TextButton
                    }
                    viewModel.setPinLock(true, pin, state.preferences.biometricEnabled)
                    showPinDialog = false
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}

@Composable
private fun PreferenceToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
