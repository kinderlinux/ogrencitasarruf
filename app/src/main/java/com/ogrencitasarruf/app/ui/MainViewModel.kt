package com.ogrencitasarruf.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.datastore.UserPreferences
import com.ogrencitasarruf.app.data.local.entity.ProfileEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ogrencitasarruf.kinderlinux.com.github.BuildConfig

data class AppRootState(
    val isReady: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val isUnlocked: Boolean = true,
    val showChangelog: Boolean = false
)

class MainViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _seeded = MutableStateFlow(false)
    private val _unlocked = MutableStateFlow<Boolean?>(null)

    val rootState: StateFlow<AppRootState> = combine(
        _seeded,
        repository.observeProfile(),
        repository.userPreferences,
        _unlocked
    ) { seeded, profile: ProfileEntity?, prefs: UserPreferences, unlockedOverride: Boolean? ->
        val needsLock = prefs.appLockEnabled && !prefs.lockSecretHash.isNullOrBlank()
        val isUnlocked = unlockedOverride ?: !needsLock
        val onboardingCompleted = profile?.onboardingCompleted == true
        val showChangelog = onboardingCompleted && isUnlocked && (BuildConfig.VERSION_CODE > prefs.lastSeenVersionCode)

        AppRootState(
            isReady = seeded,
            onboardingCompleted = onboardingCompleted,
            preferences = prefs,
            isUnlocked = isUnlocked,
            showChangelog = showChangelog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppRootState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _seeded.value = true
        }
    }

    fun dismissChangelog() {
        viewModelScope.launch {
            repository.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
        }
    }

    fun unlockWithSecret(secret: String): Boolean {
        val currentHash = rootState.value.preferences.lockSecretHash
        val ok = repository.verifySecret(secret, currentHash)
        if (ok) {
            _unlocked.value = true
        }
        return ok
    }

    fun verifySecurityAnswer(answer: String): Boolean {
        val storedHash = rootState.value.preferences.securityAnswerHash
        return repository.verifyAnswer(answer, storedHash)
    }

    fun setupNewLock(lockType: String, secret: String, question: String, answer: String) {
        viewModelScope.launch {
            repository.setAppLock(
                enabled = true,
                lockType = lockType,
                secret = secret,
                securityQuestion = question,
                securityAnswer = answer,
                biometricEnabled = rootState.value.preferences.biometricEnabled
            )
            _unlocked.value = true
        }
    }

    fun unlockWithBiometric() {
        _unlocked.value = true
    }

    fun resetLock() {
        viewModelScope.launch {
            repository.clearAppLock()
            _unlocked.value = true
        }
    }

    // Legacy support functions for any existing callers
    fun unlockWithPin(pin: String): Boolean = unlockWithSecret(pin)
    fun resetPinAndUnlock() = resetLock()

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
