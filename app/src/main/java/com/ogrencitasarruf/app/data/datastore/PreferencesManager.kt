package com.ogrencitasarruf.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.Locale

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
    TERRACOTTA("terracotta", "Toprak"),
    CUSTOM("custom", "Özel");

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
    val lastSeenVersionCode: Int = 0,
    val lockType: String = "PIN", // "PIN", "PATTERN", "PASSWORD"
    val lockSecretHash: String? = null,
    val securityQuestion: String? = null,
    val securityAnswerHash: String? = null,
    val lastUpdateCheckEpoch: Long = 0L,
    // 2.0.0 New Personalization Settings
    val defterName: String = "Defterim",
    val currencySymbol: String = "₺",
    val hideAmounts: Boolean = false,
    val groupThousands: Boolean = true,
    val weekStartDay: String = "MONDAY",
    val cornerStyle: String = "STANDARD",
    val amoledBlack: Boolean = false,
    val customAccentArgb: String? = null,
    val dashboardOrder: String = "recent,goal,tip,chart",
    val defaultTransactionType: String = "EXPENSE",
    val defaultCategoryId: String? = null,
    val startDestination: String = "DASHBOARD",
    val defaultChartPeriod: String = "MONTHLY",
    val showWeekNumbers: Boolean = false,
    val compactTopBar: Boolean = false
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
        val LOCK_TYPE = stringPreferencesKey("lock_type")
        val LOCK_SECRET_HASH = stringPreferencesKey("lock_secret_hash")
        val SECURITY_QUESTION = stringPreferencesKey("security_question")
        val SECURITY_ANSWER_HASH = stringPreferencesKey("security_answer_hash")
        val LAST_UPDATE_CHECK_EPOCH = longPreferencesKey("last_update_check_epoch")
        // 2.0.0 Keys
        val DEFTER_NAME = stringPreferencesKey("defter_name")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val HIDE_AMOUNTS = booleanPreferencesKey("hide_amounts")
        val GROUP_THOUSANDS = booleanPreferencesKey("group_thousands")
        val WEEK_START_DAY = stringPreferencesKey("week_start_day")
        val CORNER_STYLE = stringPreferencesKey("corner_style")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val CUSTOM_ACCENT_ARGB = stringPreferencesKey("custom_accent_argb")
        val DASHBOARD_ORDER = stringPreferencesKey("dashboard_order")
        val DEFAULT_TRANSACTION_TYPE = stringPreferencesKey("default_transaction_type")
        val DEFAULT_CATEGORY_ID = stringPreferencesKey("default_category_id")
        val START_DESTINATION = stringPreferencesKey("start_destination")
        val DEFAULT_CHART_PERIOD = stringPreferencesKey("default_chart_period")
        val SHOW_WEEK_NUMBERS = booleanPreferencesKey("show_week_numbers")
        val COMPACT_TOP_BAR = booleanPreferencesKey("compact_top_bar")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val rawPinHash = prefs[Keys.PIN_HASH]
        val rawSecretHash = prefs[Keys.LOCK_SECRET_HASH]
        val effectiveSecretHash = rawSecretHash ?: rawPinHash
        val effectiveLockType = prefs[Keys.LOCK_TYPE] ?: "PIN"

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
            pinHash = rawPinHash,
            seedLoaded = prefs[Keys.SEED_LOADED] ?: false,
            lastSeenVersionCode = prefs[Keys.LAST_SEEN_VERSION_CODE] ?: 0,
            lockType = effectiveLockType,
            lockSecretHash = effectiveSecretHash,
            securityQuestion = prefs[Keys.SECURITY_QUESTION],
            securityAnswerHash = prefs[Keys.SECURITY_ANSWER_HASH],
            lastUpdateCheckEpoch = prefs[Keys.LAST_UPDATE_CHECK_EPOCH] ?: 0L,
            defterName = prefs[Keys.DEFTER_NAME]?.take(24)?.trim()?.ifBlank { "Defterim" } ?: "Defterim",
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "₺",
            hideAmounts = prefs[Keys.HIDE_AMOUNTS] ?: false,
            groupThousands = prefs[Keys.GROUP_THOUSANDS] ?: true,
            weekStartDay = prefs[Keys.WEEK_START_DAY] ?: "MONDAY",
            cornerStyle = prefs[Keys.CORNER_STYLE] ?: "STANDARD",
            amoledBlack = prefs[Keys.AMOLED_BLACK] ?: false,
            customAccentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB],
            dashboardOrder = prefs[Keys.DASHBOARD_ORDER] ?: "recent,goal,tip,chart",
            defaultTransactionType = prefs[Keys.DEFAULT_TRANSACTION_TYPE] ?: "EXPENSE",
            defaultCategoryId = prefs[Keys.DEFAULT_CATEGORY_ID],
            startDestination = prefs[Keys.START_DESTINATION] ?: "DASHBOARD",
            defaultChartPeriod = prefs[Keys.DEFAULT_CHART_PERIOD] ?: "MONTHLY",
            showWeekNumbers = prefs[Keys.SHOW_WEEK_NUMBERS] ?: false,
            compactTopBar = prefs[Keys.COMPACT_TOP_BAR] ?: false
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

    suspend fun setDefterName(name: String) {
        context.dataStore.edit { it[Keys.DEFTER_NAME] = name.take(24).trim() }
    }
    suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit { it[Keys.CURRENCY_SYMBOL] = symbol }
    }
    suspend fun setHideAmounts(hide: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_AMOUNTS] = hide }
    }
    suspend fun setGroupThousands(group: Boolean) {
        context.dataStore.edit { it[Keys.GROUP_THOUSANDS] = group }
    }
    suspend fun setWeekStartDay(day: String) {
        context.dataStore.edit { it[Keys.WEEK_START_DAY] = day }
    }
    suspend fun setCornerStyle(style: String) {
        context.dataStore.edit { it[Keys.CORNER_STYLE] = style }
    }
    suspend fun setAmoledBlack(amoled: Boolean) {
        context.dataStore.edit { it[Keys.AMOLED_BLACK] = amoled }
    }
    suspend fun setCustomAccentArgb(argb: String?) {
        context.dataStore.edit {
            if (argb == null) it.remove(Keys.CUSTOM_ACCENT_ARGB)
            else it[Keys.CUSTOM_ACCENT_ARGB] = argb
        }
    }
    suspend fun setDashboardOrder(order: String) {
        context.dataStore.edit { it[Keys.DASHBOARD_ORDER] = order }
    }
    suspend fun setDefaultTransactionType(type: String) {
        context.dataStore.edit { it[Keys.DEFAULT_TRANSACTION_TYPE] = type }
    }
    suspend fun setDefaultCategoryId(id: String?) {
        context.dataStore.edit {
            if (id == null) it.remove(Keys.DEFAULT_CATEGORY_ID)
            else it[Keys.DEFAULT_CATEGORY_ID] = id
        }
    }
    suspend fun setStartDestination(dest: String) {
        context.dataStore.edit { it[Keys.START_DESTINATION] = dest }
    }
    suspend fun setDefaultChartPeriod(period: String) {
        context.dataStore.edit { it[Keys.DEFAULT_CHART_PERIOD] = period }
    }
    suspend fun setShowWeekNumbers(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_WEEK_NUMBERS] = show }
    }
    suspend fun setCompactTopBar(compact: Boolean) {
        context.dataStore.edit { it[Keys.COMPACT_TOP_BAR] = compact }
    }

    suspend fun setAppLock(
        enabled: Boolean,
        lockType: String = "PIN",
        secret: String? = null,
        securityQuestion: String? = null,
        securityAnswer: String? = null,
        biometricEnabled: Boolean = false
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
            prefs[Keys.BIOMETRIC_ENABLED] = if (enabled) biometricEnabled else false
            if (!enabled) {
                prefs.remove(Keys.PIN_HASH)
                prefs.remove(Keys.LOCK_SECRET_HASH)
                prefs.remove(Keys.LOCK_TYPE)
                prefs.remove(Keys.SECURITY_QUESTION)
                prefs.remove(Keys.SECURITY_ANSWER_HASH)
            } else {
                prefs[Keys.LOCK_TYPE] = lockType
                if (!secret.isNullOrBlank()) {
                    val hashed = hashSecret(secret)
                    prefs[Keys.LOCK_SECRET_HASH] = hashed
                    if (lockType == "PIN") {
                        prefs[Keys.PIN_HASH] = hashed
                    }
                }
                if (!securityQuestion.isNullOrBlank()) {
                    prefs[Keys.SECURITY_QUESTION] = securityQuestion.trim()
                }
                if (!securityAnswer.isNullOrBlank()) {
                    prefs[Keys.SECURITY_ANSWER_HASH] = hashAnswer(securityAnswer)
                }
            }
        }
    }

    suspend fun clearAppLock() {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = false
            prefs[Keys.BIOMETRIC_ENABLED] = false
            prefs.remove(Keys.PIN_HASH)
            prefs.remove(Keys.LOCK_SECRET_HASH)
            prefs.remove(Keys.LOCK_TYPE)
            prefs.remove(Keys.SECURITY_QUESTION)
            prefs.remove(Keys.SECURITY_ANSWER_HASH)
        }
    }

    suspend fun markSeedLoaded() {
        context.dataStore.edit { it[Keys.SEED_LOADED] = true }
    }

    suspend fun setLastSeenVersionCode(code: Int) {
        context.dataStore.edit { it[Keys.LAST_SEEN_VERSION_CODE] = code }
    }

    suspend fun setLastUpdateCheckEpoch(epoch: Long) {
        context.dataStore.edit { it[Keys.LAST_UPDATE_CHECK_EPOCH] = epoch }
    }

    fun cleanupOldApks() {
        try {
            val dirs = listOfNotNull(
                context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS),
                context.cacheDir
            )
            for (dir in dirs) {
                if (dir.exists() && dir.isDirectory) {
                    dir.listFiles()?.forEach { file ->
                        if (file.name.startsWith("OgrenciTasarruf-v") && file.name.endsWith(".apk", ignoreCase = true)) {
                            try { file.delete() } catch (_: Exception) {}
                        }
                    }
                }
            }
        } catch (_: Exception) {}
    }

    fun verifySecret(inputSecret: String, storedHash: String?): Boolean {
        if (storedHash.isNullOrBlank()) return false
        return hashSecret(inputSecret) == storedHash
    }

    fun verifyAnswer(inputAnswer: String, storedHash: String?): Boolean {
        if (storedHash.isNullOrBlank()) return false
        return hashAnswer(inputAnswer) == storedHash
    }

    fun verifyPin(inputPin: String, storedHash: String?): Boolean {
        return verifySecret(inputPin, storedHash)
    }

    private fun hashSecret(secret: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(secret.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashAnswer(answer: String): String {
        val trLocale = Locale.Builder().setLanguage("tr").setRegion("TR").build()
        val normalized = answer.trim().lowercase(trLocale)
        val bytes = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
