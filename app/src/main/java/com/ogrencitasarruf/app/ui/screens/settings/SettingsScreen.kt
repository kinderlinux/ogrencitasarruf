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
import com.ogrencitasarruf.app.data.remote.UpdateChecker
import com.ogrencitasarruf.app.ui.components.CategoryVisuals
import com.ogrencitasarruf.app.ui.components.DefterCard
import com.ogrencitasarruf.app.ui.components.DefterMiniCalendar
import com.ogrencitasarruf.app.ui.components.PatternLockView
import com.ogrencitasarruf.app.ui.components.securityQuestionsList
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
    var showLockDialog by remember { mutableStateOf(false) }
    var showDisableConfirmDialog by remember { mutableStateOf(false) }
    var disableVerificationInput by remember { mutableStateOf("") }
    var disableError by remember { mutableStateOf<String?>(null) }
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

            // Kişiselleştirme Bölümü (2.0.0)
            item {
                DefterCard {
                    Text("Kişiselleştirme", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))

                    var defterNameInput by remember(state.preferences.defterName) { mutableStateOf(state.preferences.defterName) }
                    OutlinedTextField(
                        value = defterNameInput,
                        onValueChange = { if (it.length <= 24) defterNameInput = it },
                        label = { Text("Defter Adı") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { viewModel.setDefterName(defterNameInput.ifBlank { "Defterim" }) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Defter Adını Kaydet")
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Para Birimi", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("₺", "TL", "€", "$").forEach { sym ->
                            FilterChip(
                                selected = state.preferences.currencySymbol == sym,
                                onClick = { viewModel.setCurrencySymbol(sym) },
                                label = { Text(sym) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    PreferenceToggleRow(
                        label = "Tutarları Gizle (••••)",
                        checked = state.preferences.hideAmounts,
                        onCheckedChange = viewModel::setHideAmounts
                    )
                    PreferenceToggleRow(
                        label = "Binlik Ayırıcı Kullan (1.250)",
                        checked = state.preferences.groupThousands,
                        onCheckedChange = viewModel::setGroupThousands
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Haftanın İlk Günü", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MONDAY" to "Pazartesi", "SUNDAY" to "Pazar").forEach { (key, label) ->
                            FilterChip(
                                selected = state.preferences.weekStartDay == key,
                                onClick = { viewModel.setWeekStartDay(key) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Kart Köşe Stili", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SHARP" to "Keskin", "STANDARD" to "Standart", "SOFT" to "Yumuşak").forEach { (key, label) ->
                            FilterChip(
                                selected = state.preferences.cornerStyle == key,
                                onClick = { viewModel.setCornerStyle(key) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    val isDarkTheme = state.preferences.themeMode == ThemeMode.DARK || (state.preferences.themeMode == ThemeMode.SYSTEM && androidx.compose.foundation.isSystemInDarkTheme())
                    PreferenceToggleRow(
                        label = "Tam Siyah Tema (AMOLED)",
                        checked = state.preferences.amoledBlack && isDarkTheme,
                        onCheckedChange = { viewModel.setAmoledBlack(it) }
                    )
                    if (!isDarkTheme) {
                        Text(
                            text = "AMOLED siyah tema sadece Koyu (Dark) mod aktifken kullanılabilir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Özel Vurgu Rengi", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    var showCustomColorPicker by remember { mutableStateOf(false) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.preferences.accentColor == AccentColor.CUSTOM,
                            onClick = { showCustomColorPicker = !showCustomColorPicker },
                            label = { Text("Özel Renk Seç (24 Palet)") }
                        )
                    }
                    if (showCustomColorPicker) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryVisuals.paletteColors.forEach { namedColor ->
                                val argbHex = String.format("#%08X", namedColor.lightColor.hashCode())
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(namedColor.lightColor)
                                        .clickable {
                                            viewModel.setAccentColor(AccentColor.CUSTOM)
                                            viewModel.setCustomAccentArgb(argbHex)
                                            showCustomColorPicker = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {}
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Ana Ekran Kart Sıralaması", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    val currentOrder = remember(state.preferences.dashboardOrder) {
                        state.preferences.dashboardOrder.split(",").map { it.trim().lowercase() }.ifEmpty { listOf("recent", "goal", "tip", "chart") }.toMutableList()
                    }
                    val labelsMap = mapOf("recent" to "Son İşlemler", "goal" to "Hedef", "tip" to "Öneri", "chart" to "Grafik")
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        currentOrder.forEachIndexed { index, itemKey ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(labelsMap[itemKey] ?: itemKey, style = MaterialTheme.typography.bodyMedium)
                                Row {
                                    OutlinedButton(
                                        onClick = {
                                            if (index > 0) {
                                                val tmp = currentOrder[index]
                                                currentOrder[index] = currentOrder[index - 1]
                                                currentOrder[index - 1] = tmp
                                                viewModel.setDashboardOrder(currentOrder.joinToString(","))
                                            }
                                        },
                                        enabled = index > 0,
                                        modifier = Modifier.height(32.dp)
                                    ) { Text("▲") }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    OutlinedButton(
                                        onClick = {
                                            if (index < currentOrder.size - 1) {
                                                val tmp = currentOrder[index]
                                                currentOrder[index] = currentOrder[index + 1]
                                                currentOrder[index + 1] = tmp
                                                viewModel.setDashboardOrder(currentOrder.joinToString(","))
                                            }
                                        },
                                        enabled = index < currentOrder.size - 1,
                                        modifier = Modifier.height(32.dp)
                                    ) { Text("▼") }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Varsayılan İşlem Türü", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("EXPENSE" to "Gider", "INCOME" to "Gelir").forEach { (key, label) ->
                            FilterChip(
                                selected = state.preferences.defaultTransactionType == key,
                                onClick = { viewModel.setDefaultTransactionType(key) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Varsayılan Kategori", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    val activeCats = state.categories.filter { it.type.uppercase() == state.preferences.defaultTransactionType.uppercase() }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = state.preferences.defaultCategoryId == null,
                            onClick = { viewModel.setDefaultCategoryId(null) },
                            label = { Text("Yok") }
                        )
                        activeCats.forEach { cat ->
                            FilterChip(
                                selected = state.preferences.defaultCategoryId == cat.id,
                                onClick = { viewModel.setDefaultCategoryId(cat.id) },
                                label = { Text(cat.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("İlk Açılış Ekranı", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DASHBOARD" to "Ana Sayfa", "TRANSACTIONS" to "İşlemler").forEach { (key, label) ->
                            FilterChip(
                                selected = state.preferences.startDestination == key,
                                onClick = { viewModel.setStartDestination(key) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Varsayılan Grafik Dönemi", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("WEEKLY" to "Haftalık", "MONTHLY" to "Aylık", "YEARLY" to "Yıllık").forEach { (key, label) ->
                            FilterChip(
                                selected = state.preferences.defaultChartPeriod == key,
                                onClick = { viewModel.setDefaultChartPeriod(key) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    PreferenceToggleRow(
                        label = "Mini Takvimde Hafta Numaralarını Göster",
                        checked = state.preferences.showWeekNumbers,
                        onCheckedChange = viewModel::setShowWeekNumbers
                    )
                    PreferenceToggleRow(
                        label = "Sıkıştırılmış Üst Bar",
                        checked = state.preferences.compactTopBar,
                        onCheckedChange = viewModel::setCompactTopBar
                    )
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

            // Uygulama Kilidi (PIN / Desen / Şifre)
            item {
                DefterCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Uygulama Kilidi", style = MaterialTheme.typography.titleMedium)
                            val typeLabel = when (state.preferences.lockType) {
                                "PATTERN" -> "Desen"
                                "PASSWORD" -> "Yazılı Şifre"
                                else -> "PIN"
                            }
                            val statusText = if (state.preferences.appLockEnabled) "Etkin ($typeLabel)" else "Kapalı"
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (state.preferences.appLockEnabled && state.preferences.securityQuestion.isNullOrBlank()) {
                                Text(
                                    text = "Uyarı: Güvenlik sorusu eklenmemiş!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Switch(
                            checked = state.preferences.appLockEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showLockDialog = true
                                } else {
                                    showDisableConfirmDialog = true
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showLockDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.preferences.appLockEnabled) "Kilidi Düzenle / Yöntem Değiştir" else "Kilit Kurulumu")
                    }
                }
            }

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

    if (showLockDialog) {
        var selectedType by remember { mutableStateOf(state.preferences.lockType.ifBlank { "PIN" }) }
        var secretInput by remember { mutableStateOf("") }
        var selectedQuestion by remember { mutableStateOf(state.preferences.securityQuestion ?: securityQuestionsList.first()) }
        var customQuestionInput by remember { mutableStateOf("") }
        var isCustomQuestion by remember { mutableStateOf(false) }
        var answerInput by remember { mutableStateOf("") }
        var biometricChecked by remember { mutableStateOf(state.preferences.biometricEnabled) }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showLockDialog = false },
            title = { Text("Uygulama Kilidi Kurulumu") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Kilit Yöntemi:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PIN", "PATTERN", "PASSWORD").forEach { t ->
                            val label = when (t) {
                                "PATTERN" -> "Desen"
                                "PASSWORD" -> "Şifre"
                                else -> "PIN"
                            }
                            FilterChip(
                                selected = selectedType == t,
                                onClick = {
                                    selectedType = t
                                    secretInput = ""
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Kilit Şifresi / Deseni:", style = MaterialTheme.typography.labelLarge)
                    when (selectedType) {
                        "PATTERN" -> {
                            Text("3x3 alanda en az 4 noktayı birleştir:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            PatternLockView(onPatternComplete = { secretInput = it })
                            if (secretInput.isNotBlank()) {
                                Text("Desen başarıyla çizildi.", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        "PASSWORD" -> {
                            OutlinedTextField(
                                value = secretInput,
                                onValueChange = { secretInput = it },
                                label = { Text("Yazılı Şifre (en az 4 karakter)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            OutlinedTextField(
                                value = secretInput,
                                onValueChange = { value ->
                                    if (value.length <= 6 && value.all { it.isDigit() }) {
                                        secretInput = value
                                    }
                                },
                                label = { Text("PIN Kodu (4-6 hane)") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Güvenlik Sorusu (Kurtarma için zorunlu):", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isCustomQuestion,
                            onClick = { isCustomQuestion = false },
                            label = { Text("Hazır Soru") }
                        )
                        FilterChip(
                            selected = isCustomQuestion,
                            onClick = { isCustomQuestion = true },
                            label = { Text("Özel Soru Yaz") }
                        )
                    }

                    if (!isCustomQuestion) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            securityQuestionsList.forEach { q ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedQuestion = q }
                                        .padding(vertical = 4.dp)
                                ) {
                                    androidx.compose.material3.RadioButton(
                                        selected = selectedQuestion == q,
                                        onClick = { selectedQuestion = q }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(q, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = customQuestionInput,
                            onValueChange = { customQuestionInput = it },
                            label = { Text("Özel Güvenlik Sorunuz") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = answerInput,
                        onValueChange = { answerInput = it },
                        label = { Text("Cevap (en az 2 karakter)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Biyometrik Kilit Açma", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = biometricChecked,
                            onCheckedChange = { biometricChecked = it }
                        )
                    }

                    dialogError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (secretInput.length < 4) {
                        dialogError = "Kilit şifresi/deseni en az 4 karakter/nokta olmalı."
                        return@TextButton
                    }
                    val finalQuestion = if (isCustomQuestion) customQuestionInput.trim() else selectedQuestion
                    if (finalQuestion.length < 3) {
                        dialogError = "Güvenlik sorusu seçin veya yazın."
                        return@TextButton
                    }
                    if (answerInput.trim().length < 2) {
                        dialogError = "Güvenlik cevabı en az 2 karakter olmalı."
                        return@TextButton
                    }
                    viewModel.setAppLockConfig(
                        enabled = true,
                        lockType = selectedType,
                        secret = secretInput,
                        securityQuestion = finalQuestion,
                        securityAnswer = answerInput.trim(),
                        biometricEnabled = biometricChecked
                    )
                    showLockDialog = false
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLockDialog = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    if (showDisableConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                showDisableConfirmDialog = false
                disableVerificationInput = ""
                disableError = null
            },
            title = { Text("Kilidi Kaldır") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Kilidi kapatmak için mevcut şifrenizi / PIN'inizi doğrulayın:")
                    OutlinedTextField(
                        value = disableVerificationInput,
                        onValueChange = {
                            disableVerificationInput = it
                            disableError = null
                        },
                        label = { Text("Mevcut Şifre / PIN / Desen") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    disableError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (viewModel.verifySecret(disableVerificationInput, state.preferences.lockSecretHash)) {
                        viewModel.setAppLockConfig(enabled = false)
                        showDisableConfirmDialog = false
                        disableVerificationInput = ""
                        disableError = null
                    } else {
                        disableError = "Şifre hatalı."
                    }
                }) {
                    Text("Kilidi Kapat", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDisableConfirmDialog = false
                    disableVerificationInput = ""
                    disableError = null
                }) {
                    Text("Vazgeç")
                }
            }
        )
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
