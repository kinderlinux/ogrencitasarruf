package com.ogrencitasarruf.app.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GoalsViewModel(private val repository: DefterRepository) : ViewModel() {

    val goals: StateFlow<List<GoalEntity>> = repository.observeGoals()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun createGoal(name: String, targetAmountMinor: Long, targetDate: Long?) {
        viewModelScope.launch {
            repository.createGoal(name, targetAmountMinor, targetDate)
        }
    }

    fun contribute(goalId: String, amountMinor: Long, note: String?) {
        viewModelScope.launch {
            repository.addGoalContribution(goalId, amountMinor, note)
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
        }
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GoalsViewModel(repository) as T
        }
    }
}
