package com.ogrencitasarruf.app.ui.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriesViewModel(private val repository: DefterRepository) : ViewModel() {

    val categories: StateFlow<List<CategoryEntity>> = repository.observeAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun addCategory(name: String, type: String, iconKey: String, colorKey: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCustomCategory(name, type, iconKey, colorKey)
        }
    }

    fun toggleCategoryActive(category: CategoryEntity) {
        viewModelScope.launch {
            repository.setCategoryActive(category.id, !category.isActive)
        }
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CategoriesViewModel(repository) as T
        }
    }
}
