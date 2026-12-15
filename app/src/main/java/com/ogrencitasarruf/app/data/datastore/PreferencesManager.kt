package com.ogrencitasarruf.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "defter_settings")

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Sistem"),
    LIGHT("light", "Açık"),
    DARK("dark", "Koyu");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class AccentColor(val key: String, val label: String) {
    SAGE("sage", "Adaçayı"),
    FOREST("forest", "Orman"),
    AMBER("amber", "Kehribar"),
    SLATE("slate", "Arduvaz"),
    TERRACOTTA("terracotta", "Toprak");

    companion object {
        fun fromKey(key: String?): AccentColor = entries.firstOrNull { it.key == key } ?: SAGE
    }
}

enum class FontSizeOption(val key: String, val label: String, val scale: Float) {
    SMALL("small", "Küçük", 0.90f),
    NORMAL("normal", "Normal", 1.0f),
    LARGE("large", "Büyük", 1.15f);

    companion object {
        fun fromKey(key: String?): FontSizeOption = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class CardDensity(val key: String, val label: String, val paddingDp: Int, val spacingDp: Int) {
    COMPACT("compact", "Sıkı", 12, 8),
    NORMAL("normal", "Normal", 16, 12),
    SPACIOUS("spacious", "Ferah", 20, 16);

    companion object {
        fun fromKey(key: String?): CardDensity = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class ChartPaletteOption(val key: String, val label: String) {
    CLASSIC("classic", "Defter Klasik"),
    EARTH("earth", "Toprak & Arduvaz");

    companion object {
        fun fromKey(key: String?): ChartPaletteOption = entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColor: AccentColor = AccentColor.SAGE,
    val fontSizeOption: FontSizeOption = FontSizeOption.NORMAL,
    val cardDensity: CardDensity = CardDensity.NORMAL,
    val chartPaletteOption: ChartPaletteOption = ChartPaletteOption.CLASSIC,
    val showDashboardRecent: Boolean = true,
    val showDashboardGoal: Boolean = true,
    val showDashboardTip: Boolean = true,
    val showDashboardChart: Boolean = true,
    val appLockEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val pinHash: String? = null,
    val seedLoaded: Boolean = false,
    val lastSeenVersionCode: Int = 0
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val CARD_DENSITY = stringPreferencesKey("card_density")
        val CHART_PALETTE = stringPreferencesKey("chart_palette")
        val SHOW_DASHBOARD_RECENT = booleanPreferencesKey("show_dashboard_recent")
        val SHOW_DASHBOARD_GOAL = booleanPreferencesKey("show_dashboard_goal")
        val SHOW_DASHBOARD_TIP = booleanPreferencesKey("show_dashboard_tip")
        val SHOW_DASHBOARD_CHART = booleanPreferencesKey("show_dashboard_chart")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val SEED_LOADED = booleanPreferencesKey("seed_loaded")
        val LAST_SEEN_VERSION_CODE = intPreferencesKey("last_seen_version_code")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            accentColor = AccentColor.fromKey(prefs[Keys.ACCENT_COLOR]),
            fontSizeOption = FontSizeOption.fromKey(prefs[Keys.FONT_SIZE]),
            cardDensity = CardDensity.fromKey(prefs[Keys.CARD_DENSITY]),
            chartPaletteOption = ChartPaletteOption.fromKey(prefs[Keys.CHART_PALETTE]),
            showDashboardRecent = prefs[Keys.SHOW_DASHBOARD_RECENT] ?: true,
            showDashboardGoal = prefs[Keys.SHOW_DASHBOARD_GOAL] ?: true,
            showDashboardTip = prefs[Keys.SHOW_DASHBOARD_TIP] ?: true,
            showDashboardChart = prefs[Keys.SHOW_DASHBOARD_CHART] ?: true,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            seedLoaded = prefs[Keys.SEED_LOADED] ?: false,
            lastSeenVersionCode = prefs[Keys.LAST_SEEN_VERSION_CODE] ?: 0
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAccentColor(color: AccentColor) {
        context.dataStore.edit { it[Keys.ACCENT_COLOR] = color.key }
    }

    suspend fun setFontSizeOption(option: FontSizeOption) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = option.key }
    }

    suspend fun setCardDensity(density: CardDensity) {
        context.dataStore.edit { it[Keys.CARD_DENSITY] = density.key }
    }

    suspend fun setChartPaletteOption(palette: ChartPaletteOption) {
        context.dataStore.edit { it[Keys.CHART_PALETTE] = palette.key }
    }

    suspend fun setDashboardCardVisibility(
        recent: Boolean? = null,
        goal: Boolean? = null,
        tip: Boolean? = null,
        chart: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            recent?.let { prefs[Keys.SHOW_DASHBOARD_RECENT] = it }
            goal?.let { prefs[Keys.SHOW_DASHBOARD_GOAL] = it }
            tip?.let { prefs[Keys.SHOW_DASHBOARD_TIP] = it }
            chart?.let { prefs[Keys.SHOW_DASHBOARD_CHART] = it }
        }
    }

    suspend fun setAppLock(enabled: Boolean, pin: String?, biometricEnabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
            prefs[Keys.BIOMETRIC_ENABLED] = if (enabled) biometricEnabled else false
            if (!enabled) {
                prefs.remove(Keys.PIN_HASH)
            } else if (!pin.isNullOrBlank()) {
                prefs[Keys.PIN_HASH] = hashPin(pin)
            }
        }
    }

    suspend fun clearAppLock() {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = false
            prefs[Keys.BIOMETRIC_ENABLED] = false
            prefs.remove(Keys.PIN_HASH)
        }
    }

    suspend fun markSeedLoaded() {
        context.dataStore.edit { it[Keys.SEED_LOADED] = true }
    }

    suspend fun setLastSeenVersionCode(code: Int) {
        context.dataStore.edit { it[Keys.LAST_SEEN_VERSION_CODE] = code }
    }

    fun verifyPin(inputPin: String, storedHash: String?): Boolean {
        if (storedHash.isNullOrBlank()) return false
        return hashPin(inputPin) == storedHash
    }

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
