package com.ogrencitasarruf.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ogrencitasarruf.app.ui.MainViewModel
import com.ogrencitasarruf.app.ui.components.LockScreen
import com.ogrencitasarruf.app.ui.navigation.DefterNavHost
import com.ogrencitasarruf.app.ui.screens.changelog.ChangelogScreen
import com.ogrencitasarruf.app.ui.theme.DefterTheme

class MainActivity : FragmentActivity() {

    private val mainViewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as OgrenciTasarrufApp).container.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as OgrenciTasarrufApp).container.repository

        setContent {
            val state by mainViewModel.rootState.collectAsStateWithLifecycle()

            DefterTheme(
                themeMode = state.preferences.themeMode,
                accentColor = state.preferences.accentColor,
                fontSizeOption = state.preferences.fontSizeOption,
                cardDensity = state.preferences.cardDensity,
                chartPaletteOption = state.preferences.chartPaletteOption,
                cornerStyle = state.preferences.cornerStyle,
                amoledBlack = state.preferences.amoledBlack,
                customAccentArgb = state.preferences.customAccentArgb,
                compactTopBar = state.preferences.compactTopBar
            ) {
                when {
                    !state.isReady -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    !state.isUnlocked -> {
                        LockScreen(
                            preferences = state.preferences,
                            onUnlock = mainViewModel::unlockWithSecret,
                            onVerifyAnswer = mainViewModel::verifySecurityAnswer,
                            onSetupNewLock = mainViewModel::setupNewLock,
                            onBiometricSuccess = mainViewModel::unlockWithBiometric,
                            onResetLock = mainViewModel::resetLock
                        )
                    }
                    state.showChangelog -> {
                        ChangelogScreen(
                            isManualView = false,
                            onProceed = mainViewModel::dismissChangelog
                        )
                    }
                    else -> {
                        DefterNavHost(
                            repository = repository,
                            onboardingCompleted = state.onboardingCompleted,
                            startDestinationPreference = state.preferences.startDestination
                        )
                    }
                }
            }
        }
    }
}
