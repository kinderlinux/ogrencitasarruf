package com.ogrencitasarruf.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.data.remote.UpdateCheckState
import com.ogrencitasarruf.app.data.remote.UpdateChecker
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.domain.usecase.BalanceCalculator
import com.ogrencitasarruf.app.domain.usecase.CategoryBreakdownItem
import com.ogrencitasarruf.app.domain.usecase.DueAllowancePeriod
import com.ogrencitasarruf.app.domain.usecase.SavingTip
import com.ogrencitasarruf.app.domain.usecase.TipsEngine
import com.ogrencitasarruf.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val displayName: String? = null,
    val totalBalanceMinor: Long = 0L,
    val monthIncomeMinor: Long = 0L,
    val monthExpenseMinor: Long = 0L,
    val monthExpenseBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val activeGoal: GoalEntity? = null,
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val categoryMap: Map<String, CategoryEntity> = emptyMap(),
    val recentCategoryIds: List<String> = emptyList(),
    val dueAllowances: List<DueAllowancePeriod> = emptyList(),
    val topTip: SavingTip? = null,
    val showRecent: Boolean = true,
    val showGoal: Boolean = true,
    val showTip: Boolean = true,
    val showChart: Boolean = true,
    val updateCheckState: UpdateCheckState = UpdateCheckState.Idle
)

class DashboardViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _dueAllowances = MutableStateFlow<List<DueAllowancePeriod>>(emptyList())
    private val _updateCheckState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeProfile(),
        repository.observeAllTransactions(),
        repository.observeActiveCategories(),
        repository.observeGoals(),
        repository.userPreferences,
        _dueAllowances,
        _updateCheckState
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val profile = args[0] as com.ogrencitasarruf.app.data.local.entity.ProfileEntity?
        @Suppress("UNCHECKED_CAST")
        val allTx = args[1] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val categories = args[2] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val goals = args[3] as List<GoalEntity>
        val prefs = args[4] as com.ogrencitasarruf.app.data.datastore.UserPreferences
        @Suppress("UNCHECKED_CAST")
        val dueAllowances = args[5] as List<DueAllowancePeriod>
        val updateState = args[6] as UpdateCheckState

        val categoryMap = categories.associateBy { it.id }
        val totalBalance = BalanceCalculator.computeBalanceMinor(allTx)
        val monthStart = DateUtils.startOfMonthMillis()
        val monthEnd = DateUtils.endOfMonthMillis()
        val monthTx = allTx.filter { it.occurredAt in monthStart..monthEnd }
        val monthSummary = BalanceCalculator.computePeriodSummary(monthTx, categoryMap)
        val monthBreakdown = BalanceCalculator.computeExpenseBreakdown(monthTx, categoryMap)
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
            monthExpenseBreakdown = monthBreakdown,
            activeGoal = activeGoal,
            recentTransactions = allTx.take(5),
            categories = categories,
            categoryMap = categoryMap,
            recentCategoryIds = allTx.map { it.categoryId }.distinct().take(6),
            dueAllowances = dueAllowances,
            topTip = tips.firstOrNull(),
            showRecent = prefs.showDashboardRecent,
            showGoal = prefs.showDashboardGoal,
            showTip = prefs.showDashboardTip,
            showChart = prefs.showDashboardChart,
            updateCheckState = updateState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    init {
        refreshDueAllowances()
        checkUpdateBackgroundIfNeeded()
    }

    private fun checkUpdateBackgroundIfNeeded() {
        viewModelScope.launch {
            val prefs = repository.userPreferences.first()
            val now = System.currentTimeMillis()
            val twentyFourHours = 24 * 60 * 60 * 1000L
            if (now - prefs.lastUpdateCheckEpoch > twentyFourHours) {
                repository.setLastUpdateCheckEpoch(now)
                val result = UpdateChecker.checkForUpdates()
                if (result is UpdateCheckState.UpdateAvailable) {
                    _updateCheckState.value = result
                }
            }
        }
    }

    fun checkUpdateManual() {
        viewModelScope.launch {
            _updateCheckState.value = UpdateCheckState.Checking
            repository.setLastUpdateCheckEpoch(System.currentTimeMillis())
            val result = UpdateChecker.checkForUpdates()
            _updateCheckState.value = result
        }
    }

    fun dismissUpdateDialog() {
        _updateCheckState.value = UpdateCheckState.Idle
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
            return DashboardViewModel(repository) as T
        }
    }
}
