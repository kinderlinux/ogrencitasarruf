package com.ogrencitasarruf.app.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.datastore.AccentColor
import com.ogrencitasarruf.app.data.datastore.ThemeMode
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.util.MoneyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val step: Int = 0, // 0: Intro, 1: Profile & Allowance, 2: Theme & Security
    val displayName: String = "",
    val allowanceEnabled: Boolean = false,
    val allowanceAmountInput: String = "",
    val allowancePeriod: String = "weekly", // "weekly" | "monthly"
    val allowanceDayOfWeek: Int = 1, // Monday
    val allowanceDayOfMonth: Int = 1,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColor: AccentColor = AccentColor.SAGE,
    val pinEnabled: Boolean = false,
    val pinInput: String = "",
    val errorMessage: String? = null,
    val isSaving: Boolean = false
)

class OnboardingViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun nextStep() {
        val state = _uiState.value
        if (state.step == 1 && state.allowanceEnabled) {
            val parsed = MoneyFormatter.parseToMinor(state.allowanceAmountInput, requirePositive = true)
            if (parsed == null) {
                _uiState.update { it.copy(errorMessage = "Harçlık tutarı zorunlu (0'dan büyük olmalı).") }
                return
            }
        }
        _uiState.update { it.copy(step = (it.step + 1).coerceAtMost(2), errorMessage = null) }
    }

    fun prevStep() {
        _uiState.update { it.copy(step = (it.step - 1).coerceAtLeast(0), errorMessage = null) }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(displayName = name) }
    }

    fun setAllowanceEnabled(enabled: Boolean) {
        _uiState.update { it.copy(allowanceEnabled = enabled, errorMessage = null) }
    }

    fun updateAllowanceAmount(amount: String) {
        _uiState.update { it.copy(allowanceAmountInput = amount, errorMessage = null) }
    }

    fun setAllowancePeriod(period: String) {
        _uiState.update { it.copy(allowancePeriod = period) }
    }

    fun setAllowanceDayOfWeek(day: Int) {
        _uiState.update { it.copy(allowanceDayOfWeek = day) }
    }

    fun setAllowanceDayOfMonth(day: Int) {
        _uiState.update { it.copy(allowanceDayOfMonth = day.coerceIn(1, 31)) }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setAccentColor(color: AccentColor) {
        _uiState.update { it.copy(accentColor = color) }
        viewModelScope.launch { repository.setAccentColor(color) }
    }

    fun setPinEnabled(enabled: Boolean) {
        _uiState.update { it.copy(pinEnabled = enabled, errorMessage = null) }
    }

    fun updatePinInput(pin: String) {
        if (pin.length <= 6 && pin.all { it.isDigit() }) {
            _uiState.update { it.copy(pinInput = pin, errorMessage = null) }
        }
    }

    fun completeOnboarding(onDone: () -> Unit) {
        val state = _uiState.value
        val allowanceMinor = if (state.allowanceEnabled) {
            val parsed = MoneyFormatter.parseToMinor(state.allowanceAmountInput, requirePositive = true)
            if (parsed == null) {
                _uiState.update { it.copy(errorMessage = "Geçerli bir harçlık tutarı gir veya harçlık seçeneğini kapat.") }
                return
            }
            parsed
        } else {
            0L
        }

        if (state.pinEnabled && state.pinInput.length < 4) {
            _uiState.update { it.copy(errorMessage = "PIN en az 4 haneli olmalıdır.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            repository.ensureSeeded()
            repository.saveProfile(state.displayName, onboardingCompleted = true)
            repository.saveAllowanceRule(
                enabled = state.allowanceEnabled,
                amountMinor = allowanceMinor,
                period = state.allowancePeriod,
                dayOfWeek = state.allowanceDayOfWeek,
                dayOfMonth = state.allowanceDayOfMonth
            )
            if (state.pinEnabled) {
                repository.setAppLock(
                    enabled = true,
                    lockType = "PIN",
                    secret = state.pinInput,
                    securityQuestion = "İlk evcil hayvanının adı?",
                    securityAnswer = "varsayilan",
                    biometricEnabled = false
                )
            } else {
                repository.clearAppLock()
            }
            repository.setLastSeenVersionCode(ogrencitasarruf.kinderlinux.com.github.BuildConfig.VERSION_CODE)
            _uiState.update { it.copy(isSaving = false) }
            onDone()
        }
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnboardingViewModel(repository) as T
        }
    }
}
