package com.ogrencitasarruf.app.ui.components

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.ogrencitasarruf.app.data.datastore.UserPreferences

val securityQuestionsList = listOf(
    "İlk evcil hayvanının adı?",
    "En sevdiğin öğretmenin adı?",
    "Doğduğun şehir?",
    "Çocukluk lakabın?",
    "En sevdiğin kitap?",
    "Annenin kızlık soyadı?"
)

@Composable
fun LockScreen(
    preferences: UserPreferences,
    onUnlock: (String) -> Boolean,
    onVerifyAnswer: (String) -> Boolean,
    onSetupNewLock: (lockType: String, secret: String, question: String, answer: String) -> Unit,
    onBiometricSuccess: () -> Unit,
    onResetLock: () -> Unit
) {
    val context = LocalContext.current
    var secretInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isErrorState by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    val lockType = preferences.lockType
    val securityQuestion = preferences.securityQuestion

    val canUseBiometric = remember(preferences.biometricEnabled) {
        if (!preferences.biometricEnabled) false
        else {
            val mgr = BiometricManager.from(context)
            mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
                BiometricManager.BIOMETRIC_SUCCESS
        }
    }

    fun triggerBiometric() {
        val activity = context as? FragmentActivity ?: return
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onBiometricSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Öğrenci Tasarruf Kilidi")
            .setSubtitle("Devam etmek için kimliğini doğrula")
            .setNegativeButtonText("Şifre Kullan")
            .build()
        prompt.authenticate(info)
    }

    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric) {
            triggerBiometric()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Uygulama Kilitli",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            val subtitle = when (lockType) {
                "PATTERN" -> "Defterine erişmek için deseni çiz."
                "PASSWORD" -> "Defterine erişmek için şifreni gir."
                else -> "Defterine erişmek için PIN kodunu gir."
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            when (lockType) {
                "PATTERN" -> {
                    PatternLockView(
                        onPatternComplete = { pattern ->
                            if (!onUnlock(pattern)) {
                                isErrorState = true
                                errorMessage = "Desen hatalı. Tekrar dene."
                            } else {
                                errorMessage = null
                                isErrorState = false
                            }
                        },
                        isError = isErrorState
                    )
                }
                "PASSWORD" -> {
                    OutlinedTextField(
                        value = secretInput,
                        onValueChange = {
                            secretInput = it
                            errorMessage = null
                            isErrorState = false
                        },
                        label = { Text("Yazılı Şifre") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = isErrorState,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (!onUnlock(secretInput)) {
                                isErrorState = true
                                errorMessage = "Şifre hatalı. Tekrar dene."
                            }
                        },
                        enabled = secretInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Kilidi Aç")
                    }
                }
                else -> { // PIN
                    OutlinedTextField(
                        value = secretInput,
                        onValueChange = { value ->
                            if (value.length <= 6 && value.all { it.isDigit() }) {
                                secretInput = value
                                errorMessage = null
                                isErrorState = false
                            }
                        },
                        label = { Text("PIN Kodu") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        isError = isErrorState,
                        supportingText = errorMessage?.let { msg -> { Text(msg, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (!onUnlock(secretInput)) {
                                isErrorState = true
                                errorMessage = "PIN hatalı. Tekrar dene."
                            }
                        },
                        enabled = secretInput.length >= 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Kilidi Aç")
                    }
                }
            }

            if (canUseBiometric) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { triggerBiometric() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Outlined.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text("Biyometrik ile Aç")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = { showRecoveryDialog = true }) {
                Text("Şifremi Unuttum")
            }
        }
    }

    if (showRecoveryDialog) {
        if (securityQuestion.isNullOrBlank()) {
            AlertDialog(
                onDismissRequest = { showRecoveryDialog = false },
                title = { Text("Şifre Kurtarma") },
                text = { Text("Güvenlik sorusu ayarlı değil. Kilidi Ayarlar’dan güncelleyin veya varsayılan PIN ile deneyin.") },
                confirmButton = {
                    TextButton(onClick = { showRecoveryDialog = false }) {
                        Text("Tamam")
                    }
                }
            )
        } else {
            var answerInput by remember { mutableStateOf("") }
            var recoveryError by remember { mutableStateOf<String?>(null) }
            var showNewSetup by remember { mutableStateOf(false) }

            if (!showNewSetup) {
                AlertDialog(
                    onDismissRequest = { showRecoveryDialog = false },
                    title = { Text("Güvenlik Sorusu ile Kurtarma") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Soru: $securityQuestion",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = answerInput,
                                onValueChange = {
                                    answerInput = it
                                    recoveryError = null
                                },
                                label = { Text("Cevabınız") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            recoveryError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (onVerifyAnswer(answerInput)) {
                                showNewSetup = true
                            } else {
                                recoveryError = "Güvenlik cevabı hatalı."
                            }
                        }) {
                            Text("Doğrula")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRecoveryDialog = false }) {
                            Text("Vazgeç")
                        }
                    }
                )
            } else {
                var newLockType by remember { mutableStateOf("PIN") }
                var newSecret by remember { mutableStateOf("") }
                var newQuestion by remember { mutableStateOf(securityQuestionsList.first()) }
                var newAnswer by remember { mutableStateOf("") }
                var setupError by remember { mutableStateOf<String?>(null) }

                AlertDialog(
                    onDismissRequest = { showRecoveryDialog = false },
                    title = { Text("Yeni Kilit Belirle") },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Güvenlik doğrulandı. Yeni kilit yöntemini seç ve ayarla:", style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("PIN", "PATTERN", "PASSWORD").forEach { t ->
                                    FilterChip(
                                        selected = newLockType == t,
                                        onClick = { newLockType = t },
                                        label = { Text(t) }
                                    )
                                }
                            }
                            when (newLockType) {
                                "PATTERN" -> {
                                    Text("Yeni deseni çiz (en az 4 nokta):", style = MaterialTheme.typography.labelMedium)
                                    PatternLockView(onPatternComplete = { newSecret = it })
                                    if (newSecret.isNotBlank()) {
                                        Text("Desen kaydedildi.", color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                "PASSWORD" -> {
                                    OutlinedTextField(
                                        value = newSecret,
                                        onValueChange = { newSecret = it },
                                        label = { Text("Yeni Yazılı Şifre (en az 4 karakter)") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                else -> {
                                    OutlinedTextField(
                                        value = newSecret,
                                        onValueChange = { value ->
                                            if (value.length <= 6 && value.all { it.isDigit() }) {
                                                newSecret = value
                                            }
                                        },
                                        label = { Text("Yeni PIN (4-6 hane)") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = newAnswer,
                                onValueChange = { newAnswer = it },
                                label = { Text("Güvenlik Soru Cevabı (en az 2 karakter)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            setupError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (newSecret.length < 4) {
                                setupError = "Kilit şifresi en az 4 karakter/nokta olmalı."
                                return@TextButton
                            }
                            if (newAnswer.trim().length < 2) {
                                setupError = "Güvenlik cevabı en az 2 karakter olmalı."
                                return@TextButton
                            }
                            onSetupNewLock(newLockType, newSecret, newQuestion, newAnswer)
                            showRecoveryDialog = false
                        }) {
                            Text("Yeni Kilidi Kaydet")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            onResetLock()
                            showRecoveryDialog = false
                        }) {
                            Text("Kilidi Kaldır", color = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            }
        }
    }
}
