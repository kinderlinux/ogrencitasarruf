package com.ogrencitasarruf.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.datastore.AccentColor
import com.ogrencitasarruf.app.data.datastore.CardDensity
import com.ogrencitasarruf.app.data.datastore.ChartPaletteOption
import com.ogrencitasarruf.app.data.datastore.FontSizeOption
import com.ogrencitasarruf.app.data.datastore.ThemeMode
import com.ogrencitasarruf.app.data.datastore.UserPreferences
import com.ogrencitasarruf.app.data.local.entity.RecurringRuleEntity
import com.ogrencitasarruf.app.data.remote.UpdateCheckState
import com.ogrencitasarruf.app.data.remote.UpdateChecker
import com.ogrencitasarruf.app.data.repository.DefterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val allowanceRule: RecurringRuleEntity? = null,
    val updateCheckState: UpdateCheckState = UpdateCheckState.Idle
)

class SettingsViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _updateCheckState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.userPreferences,
        repository.observeActiveAllowanceRule(),
        _updateCheckState
    ) { prefs, rule, updateState ->
        SettingsUiState(
            preferences = prefs,
            allowanceRule = rule,
            updateCheckState = updateState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateCheckState.value = UpdateCheckState.Checking
            val result = UpdateChecker.checkForUpdates()
            _updateCheckState.value = result
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setAccentColor(color: AccentColor) {
        viewModelScope.launch { repository.setAccentColor(color) }
    }

    fun setFontSizeOption(option: FontSizeOption) {
        viewModelScope.launch { repository.setFontSizeOption(option) }
    }

    fun setCardDensity(density: CardDensity) {
        viewModelScope.launch { repository.setCardDensity(density) }
    }

    fun setChartPaletteOption(palette: ChartPaletteOption) {
        viewModelScope.launch { repository.setChartPaletteOption(palette) }
    }

    fun setDashboardCardVisibility(
        recent: Boolean? = null,
        goal: Boolean? = null,
        tip: Boolean? = null,
        chart: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.setDashboardCardVisibility(recent = recent, goal = goal, tip = tip, chart = chart)
        }
    }

    fun saveAllowance(
        enabled: Boolean,
        amountMinor: Long,
        period: String,
        dayOfWeek: Int?,
        dayOfMonth: Int?
    ) {
        viewModelScope.launch {
            repository.saveAllowanceRule(enabled, amountMinor, period, dayOfWeek, dayOfMonth)
        }
    }

    fun setAppLockConfig(
        enabled: Boolean,
        lockType: String = "PIN",
        secret: String? = null,
        securityQuestion: String? = null,
        securityAnswer: String? = null,
        biometricEnabled: Boolean = false
    ) {
        viewModelScope.launch {
            if (!enabled) {
                repository.clearAppLock()
            } else {
                repository.setAppLock(
                    enabled = true,
                    lockType = lockType,
                    secret = secret,
                    securityQuestion = securityQuestion,
                    securityAnswer = securityAnswer,
                    biometricEnabled = biometricEnabled
                )
            }
        }
    }

    fun verifySecret(input: String, storedHash: String?): Boolean {
        return repository.verifySecret(input, storedHash)
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository) as T
        }
    }
}
