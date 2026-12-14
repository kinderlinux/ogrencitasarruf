package com.ogrencitasarruf.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.domain.usecase.BalanceCalculator
import com.ogrencitasarruf.app.domain.usecase.DueAllowancePeriod
import com.ogrencitasarruf.app.domain.usecase.SavingTip
import com.ogrencitasarruf.app.domain.usecase.TipsEngine
import com.ogrencitasarruf.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val displayName: String? = null,
    val totalBalanceMinor: Long = 0L,
    val monthIncomeMinor: Long = 0L,
    val monthExpenseMinor: Long = 0L,
    val activeGoal: GoalEntity? = null,
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val categoryMap: Map<String, CategoryEntity> = emptyMap(),
    val recentCategoryIds: List<String> = emptyList(),
    val dueAllowances: List<DueAllowancePeriod> = emptyList(),
    val topTip: SavingTip? = null
)

class DashboardViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _dueAllowances = MutableStateFlow<List<DueAllowancePeriod>>(emptyList())

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeProfile(),
        repository.observeAllTransactions(),
        repository.observeActiveCategories(),
        repository.observeGoals(),
        _dueAllowances
    ) { profile, allTx, categories, goals, dueAllowances ->
        val categoryMap = categories.associateBy { it.id }
        val totalBalance = BalanceCalculator.computeBalanceMinor(allTx)
        val monthStart = DateUtils.startOfMonthMillis()
        val monthEnd = DateUtils.endOfMonthMillis()
        val monthTx = allTx.filter { it.occurredAt in monthStart..monthEnd }
        val monthSummary = BalanceCalculator.computePeriodSummary(monthTx, categoryMap)
        val activeGoal = goals.firstOrNull { it.completedAt == null } ?: goals.firstOrNull()
        val tips = TipsEngine.generateTips(
            transactions = allTx,
            categories = categories,
            goals = goals,
            totalBalanceMinor = totalBalance
        )

        DashboardUiState(
            displayName = profile?.displayName,
            totalBalanceMinor = totalBalance,
            monthIncomeMinor = monthSummary.totalIncomeMinor,
            monthExpenseMinor = monthSummary.totalExpenseMinor,
            activeGoal = activeGoal,
            recentTransactions = allTx.take(5),
            categories = categories,
            categoryMap = categoryMap,
            recentCategoryIds = allTx.map { it.categoryId }.distinct().take(6),
            dueAllowances = dueAllowances,
            topTip = tips.firstOrNull()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    init {
        refreshDueAllowances()
    }

    fun refreshDueAllowances() {
        viewModelScope.launch {
            _dueAllowances.value = repository.checkDueAllowances()
        }
    }

    fun confirmDueAllowances(selected: List<DueAllowancePeriod>) {
        viewModelScope.launch {
            repository.confirmDueAllowances(selected)
            _dueAllowances.value = emptyList()
        }
    }

    fun dismissDueAllowances() {
        viewModelScope.launch {
            repository.confirmDueAllowances(emptyList())
            _dueAllowances.value = emptyList()
        }
    }

    fun saveQuickTransaction(
        type: String,
        amountMinor: Long,
        categoryId: String,
        occurredAt: Long,
        note: String?
    ) {
        viewModelScope.launch {
            repository.saveTransaction(
                id = null,
                type = type,
                amountMinor = amountMinor,
                categoryId = categoryId,
                occurredAt = occurredAt,
                note = note
            )
        }
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}
