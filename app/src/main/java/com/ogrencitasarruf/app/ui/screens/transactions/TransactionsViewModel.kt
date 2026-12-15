package com.ogrencitasarruf.app.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TxTypeFilter(val label: String) {
    ALL("Tümü"),
    EXPENSE("Gider"),
    INCOME("Gelir")
}

enum class TxPeriodFilter(val label: String) {
    ALL("Tüm Zamanlar"),
    THIS_WEEK("Bu Hafta"),
    THIS_MONTH("Bu Ay")
}

data class TransactionsUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val categoryMap: Map<String, CategoryEntity> = emptyMap(),
    val recentCategoryIds: List<String> = emptyList(),
    val typeFilter: TxTypeFilter = TxTypeFilter.ALL,
    val periodFilter: TxPeriodFilter = TxPeriodFilter.ALL,
    val categoryFilterId: String? = null
)

class TransactionsViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _typeFilter = MutableStateFlow(TxTypeFilter.ALL)
    private val _periodFilter = MutableStateFlow(TxPeriodFilter.ALL)
    private val _categoryFilterId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TransactionsUiState> = combine(
        repository.observeAllTransactions(),
        repository.observeActiveCategories(),
        _typeFilter,
        _periodFilter,
        _categoryFilterId
    ) { allTx, activeCats, typeFilter, periodFilter, catFilterId ->
        val weekStart = DateUtils.startOfWeekMillis()
        val monthStart = DateUtils.startOfMonthMillis()
        val filtered = allTx.filter { tx ->
            val matchType = when (typeFilter) {
                TxTypeFilter.ALL -> true
                TxTypeFilter.EXPENSE -> tx.type == "expense"
                TxTypeFilter.INCOME -> tx.type == "income"
            }
            val matchPeriod = when (periodFilter) {
                TxPeriodFilter.ALL -> true
                TxPeriodFilter.THIS_WEEK -> tx.occurredAt >= weekStart
                TxPeriodFilter.THIS_MONTH -> tx.occurredAt >= monthStart
            }
            val matchCat = catFilterId == null || tx.categoryId == catFilterId
            matchType && matchPeriod && matchCat
        }

        val recentCatIds = allTx.map { it.categoryId }.distinct().take(6)

        TransactionsUiState(
            transactions = filtered,
            categories = activeCats,
            categoryMap = activeCats.associateBy { it.id },
            recentCategoryIds = recentCatIds,
            typeFilter = typeFilter,
            periodFilter = periodFilter,
            categoryFilterId = catFilterId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun setTypeFilter(filter: TxTypeFilter) {
        _typeFilter.value = filter
    }

    fun setPeriodFilter(filter: TxPeriodFilter) {
        _periodFilter.value = filter
    }

    fun setCategoryFilter(categoryId: String?) {
        _categoryFilterId.value = categoryId
    }

    fun saveTransaction(
        id: String?,
        type: String,
        amountMinor: Long,
        categoryId: String,
        occurredAt: Long,
        note: String?
    ) {
        viewModelScope.launch {
            repository.saveTransaction(
                id = id,
                type = type,
                amountMinor = amountMinor,
                categoryId = categoryId,
                occurredAt = occurredAt,
                note = note
            )
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun addCustomCategory(
        name: String,
        type: String,
        iconKey: String,
        colorKey: String,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val newId = repository.addCustomCategory(name, type, iconKey, colorKey)
            onCreated(newId)
        }
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TransactionsViewModel(repository) as T
        }
    }
}
