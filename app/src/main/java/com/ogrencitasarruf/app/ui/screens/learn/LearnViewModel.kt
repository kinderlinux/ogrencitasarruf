package com.ogrencitasarruf.app.ui.screens.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.EducationCardEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LearnViewModel(private val repository: DefterRepository) : ViewModel() {

    val cards: StateFlow<List<EducationCardEntity>> = repository.observeEducationCards()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun markRead(id: String) {
        viewModelScope.launch {
            repository.markEducationRead(id, true)
        }
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LearnViewModel(repository) as T
        }
    }
}
