package com.ogrencitasarruf.app.ui.screens.simulation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.SimulationScenarioEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.domain.usecase.SavingsSimulator
import com.ogrencitasarruf.app.domain.usecase.SimulationResult
import com.ogrencitasarruf.app.util.MoneyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SimulationUiState(
    val startInput: String = "500",
    val monthlyInput: String = "250",
    val monthsInput: String = "12",
    val scenarios: List<SimulationScenarioEntity> = emptyList(),
    val selectedScenarioId: String = "sim_cautious",
    val result: SimulationResult? = null,
    val errorMessage: String? = null
)

class SimulationViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _inputs = MutableStateFlow(SimulationUiState())

    val uiState: StateFlow<SimulationUiState> = combine(
        _inputs,
        repository.observeScenarios()
    ) { inputs, scenarios ->
        val selected = scenarios.firstOrNull { it.id == inputs.selectedScenarioId }
            ?: scenarios.firstOrNull()
        val rateBp = selected?.annualRateBp ?: 0
        val startMinor = MoneyFormatter.parseToMinor(inputs.startInput, requirePositive = false) ?: 0L
        val monthlyMinor = MoneyFormatter.parseToMinor(inputs.monthlyInput, requirePositive = false) ?: 0L
        val months = inputs.monthsInput.toIntOrNull()?.coerceIn(1, 120) ?: 12

        val result = if (inputs.errorMessage == null) {
            SavingsSimulator.simulate(
                startMinor = startMinor,
                monthlyMinor = monthlyMinor,
                months = months,
                annualRateBp = rateBp
            )
        } else {
            null
        }

        inputs.copy(
            scenarios = scenarios,
            selectedScenarioId = selected?.id ?: inputs.selectedScenarioId,
            result = result
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SimulationUiState()
    )

    fun updateStartAmount(value: String) {
        _inputs.update { it.copy(startInput = value, errorMessage = validate(value, it.monthlyInput, it.monthsInput)) }
    }

    fun updateMonthlyAmount(value: String) {
        _inputs.update { it.copy(monthlyInput = value, errorMessage = validate(it.startInput, value, it.monthsInput)) }
    }

    fun updateMonths(value: String) {
        if (value.all { it.isDigit() } && value.length <= 3) {
            _inputs.update { it.copy(monthsInput = value, errorMessage = validate(it.startInput, it.monthlyInput, value)) }
        }
    }

    fun selectScenario(id: String) {
        _inputs.update { it.copy(selectedScenarioId = id) }
    }

    fun saveRun() {
        val current = uiState.value
        val res = current.result ?: return
        viewModelScope.launch {
            repository.recordSimulationRun(
                scenarioId = current.selectedScenarioId,
                startMinor = res.startMinor,
                monthlyMinor = res.monthlyMinor,
                months = res.months,
                resultMinor = res.finalBalanceMinor
            )
        }
    }

    private fun validate(start: String, monthly: String, months: String): String? {
        if (start.isNotBlank() && MoneyFormatter.parseToMinor(start, requirePositive = false) == null) {
            return "Başlangıç tutarı geçersiz."
        }
        if (monthly.isNotBlank() && MoneyFormatter.parseToMinor(monthly, requirePositive = false) == null) {
            return "Aylık ekleme tutarı geçersiz."
        }
        val m = months.toIntOrNull()
        if (m == null || m < 1 || m > 120) {
            return "Süre 1 ile 120 ay arasında olmalıdır."
        }
        return null
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SimulationViewModel(repository) as T
        }
    }
}
