package com.ogrencitasarruf.app.ui.screens.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.domain.usecase.BalanceCalculator
import com.ogrencitasarruf.app.domain.usecase.CategoryBreakdownItem
import com.ogrencitasarruf.app.domain.usecase.PeriodSummary
import com.ogrencitasarruf.app.domain.usecase.SavingTip
import com.ogrencitasarruf.app.domain.usecase.TipsEngine
import com.ogrencitasarruf.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

enum class AnalysisPeriod(val label: String) {
    THIS_WEEK("Bu Hafta"),
    THIS_MONTH("Bu Ay"),
    THIS_YEAR("Bu Yıl"),
    CUSTOM("Özel Aralık")
}

enum class PieChartPeriod(val label: String) {
    WEEKLY("Haftalık"),
    MONTHLY("Aylık"),
    YEARLY("Yıllık")
}

data class DailyBarPoint(
    val label: String,
    val incomeMinor: Long,
    val expenseMinor: Long
)

data class AnalysisUiState(
    val period: AnalysisPeriod = AnalysisPeriod.THIS_MONTH,
    val pieChartPeriod: PieChartPeriod = PieChartPeriod.MONTHLY,
    val customStartDate: LocalDate = LocalDate.now().minusDays(14),
    val customEndDate: LocalDate = LocalDate.now(),
    val summary: PeriodSummary = PeriodSummary(0L, 0L, 0L, null, 0L),
    val breakdown: List<CategoryBreakdownItem> = emptyList(),
    val weeklyBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val monthlyBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val yearlyBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val barPoints: List<DailyBarPoint> = emptyList(),
    val tips: List<SavingTip> = emptyList(),
    val hasData: Boolean = false
)

class AnalysisViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _period = MutableStateFlow(AnalysisPeriod.THIS_MONTH)
    private val _piePeriod = MutableStateFlow(PieChartPeriod.MONTHLY)
    private val _customRange = MutableStateFlow(LocalDate.now().minusDays(14) to LocalDate.now())

    val uiState: StateFlow<AnalysisUiState> = combine(
        repository.observeAllTransactions(),
        repository.observeActiveCategories(),
        repository.observeGoals(),
        _period,
        _piePeriod,
        _customRange
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val allTx = args[0] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val categories = args[1] as List<com.ogrencitasarruf.app.data.local.entity.CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val goals = args[2] as List<com.ogrencitasarruf.app.data.local.entity.GoalEntity>
        val period = args[3] as AnalysisPeriod
        val piePeriod = args[4] as PieChartPeriod
        @Suppress("UNCHECKED_CAST")
        val customRange = args[5] as Pair<LocalDate, LocalDate>

        val today = LocalDate.now()
        val weekRange = DateUtils.startOfWeekMillis(today) to DateUtils.endOfDayMillis(today)
        val monthRange = DateUtils.startOfMonthMillis(today) to DateUtils.endOfMonthMillis(today)
        val yearRange = DateUtils.startOfYearMillis(today) to DateUtils.endOfYearMillis(today)

        val (startMs, endMs) = when (period) {
            AnalysisPeriod.THIS_WEEK -> weekRange
            AnalysisPeriod.THIS_MONTH -> monthRange
            AnalysisPeriod.THIS_YEAR -> yearRange
            AnalysisPeriod.CUSTOM -> DateUtils.toEpochMillis(customRange.first) to DateUtils.endOfDayMillis(customRange.second)
        }

        val categoryMap = categories.associateBy { it.id }
        val periodTx = allTx.filter { it.occurredAt in startMs..endMs }
        val summary = BalanceCalculator.computePeriodSummary(periodTx, categoryMap)
        val breakdown = BalanceCalculator.computeExpenseBreakdown(periodTx, categoryMap)

        val weeklyBreakdown = BalanceCalculator.computeExpenseBreakdown(
            allTx.filter { it.occurredAt in weekRange.first..weekRange.second },
            categoryMap
        )
        val monthlyBreakdown = BalanceCalculator.computeExpenseBreakdown(
            allTx.filter { it.occurredAt in monthRange.first..monthRange.second },
            categoryMap
        )
        val yearlyBreakdown = BalanceCalculator.computeExpenseBreakdown(
            allTx.filter { it.occurredAt in yearRange.first..yearRange.second },
            categoryMap
        )

        val barPoints = buildBarPoints(periodTx)
        val totalBalance = BalanceCalculator.computeBalanceMinor(allTx)
        val tips = TipsEngine.generateTips(allTx, categories, goals, totalBalance, today)

        AnalysisUiState(
            period = period,
            pieChartPeriod = piePeriod,
            customStartDate = customRange.first,
            customEndDate = customRange.second,
            summary = summary,
            breakdown = breakdown,
            weeklyBreakdown = weeklyBreakdown,
            monthlyBreakdown = monthlyBreakdown,
            yearlyBreakdown = yearlyBreakdown,
            barPoints = barPoints,
            tips = tips,
            hasData = periodTx.isNotEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalysisUiState()
    )

    fun setPeriod(period: AnalysisPeriod) {
        _period.value = period
        when (period) {
            AnalysisPeriod.THIS_WEEK -> _piePeriod.value = PieChartPeriod.WEEKLY
            AnalysisPeriod.THIS_MONTH -> _piePeriod.value = PieChartPeriod.MONTHLY
            AnalysisPeriod.THIS_YEAR -> _piePeriod.value = PieChartPeriod.YEARLY
            AnalysisPeriod.CUSTOM -> Unit
        }
    }

    fun setPieChartPeriod(piePeriod: PieChartPeriod) {
        _piePeriod.value = piePeriod
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        val ordered = if (start.isAfter(end)) end to start else start to end
        _customRange.value = ordered
        _period.value = AnalysisPeriod.CUSTOM
    }

    private fun buildBarPoints(transactions: List<TransactionEntity>): List<DailyBarPoint> {
        if (transactions.isEmpty()) return emptyList()
        return transactions
            .groupBy { DateUtils.toLocalDate(it.occurredAt) }
            .toSortedMap()
            .entries
            .toList()
            .takeLast(7)
            .map { (date, txs) ->
                DailyBarPoint(
                    label = DateUtils.formatShortDayMonth(DateUtils.toEpochMillis(date)),
                    incomeMinor = txs.filter { it.type == "income" }.sumOf { it.amountMinor },
                    expenseMinor = txs.filter { it.type == "expense" }.sumOf { it.amountMinor }
                )
            }
    }

    class Factory(private val repository: DefterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AnalysisViewModel(repository) as T
        }
    }
}
