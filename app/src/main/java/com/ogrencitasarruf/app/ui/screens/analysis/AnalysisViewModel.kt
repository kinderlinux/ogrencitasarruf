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
    CUSTOM("Özel Aralık")
}

data class DailyBarPoint(
    val label: String,
    val incomeMinor: Long,
    val expenseMinor: Long
)

data class AnalysisUiState(
    val period: AnalysisPeriod = AnalysisPeriod.THIS_MONTH,
    val customStartDate: LocalDate = LocalDate.now().minusDays(14),
    val customEndDate: LocalDate = LocalDate.now(),
    val summary: PeriodSummary = PeriodSummary(0L, 0L, 0L, null, 0L),
    val breakdown: List<CategoryBreakdownItem> = emptyList(),
    val barPoints: List<DailyBarPoint> = emptyList(),
    val tips: List<SavingTip> = emptyList(),
    val hasData: Boolean = false
)

class AnalysisViewModel(private val repository: DefterRepository) : ViewModel() {

    private val _period = MutableStateFlow(AnalysisPeriod.THIS_MONTH)
    private val _customRange = MutableStateFlow(LocalDate.now().minusDays(14) to LocalDate.now())

    val uiState: StateFlow<AnalysisUiState> = combine(
        repository.observeAllTransactions(),
        repository.observeActiveCategories(),
        repository.observeGoals(),
        _period,
        _customRange
    ) { allTx, categories, goals, period, customRange ->
        val today = LocalDate.now()
        val (startMs, endMs) = when (period) {
            AnalysisPeriod.THIS_WEEK -> DateUtils.startOfWeekMillis(today) to DateUtils.endOfDayMillis(today)
            AnalysisPeriod.THIS_MONTH -> DateUtils.startOfMonthMillis(today) to DateUtils.endOfMonthMillis(today)
            AnalysisPeriod.CUSTOM -> DateUtils.toEpochMillis(customRange.first) to DateUtils.endOfDayMillis(customRange.second)
        }

        val categoryMap = categories.associateBy { it.id }
        val periodTx = allTx.filter { it.occurredAt in startMs..endMs }
        val summary = BalanceCalculator.computePeriodSummary(periodTx, categoryMap)
        val breakdown = BalanceCalculator.computeExpenseBreakdown(periodTx, categoryMap)
        val barPoints = buildBarPoints(periodTx)
        val totalBalance = BalanceCalculator.computeBalanceMinor(allTx)
        val tips = TipsEngine.generateTips(allTx, categories, goals, totalBalance, today)

        AnalysisUiState(
            period = period,
            customStartDate = customRange.first,
            customEndDate = customRange.second,
            summary = summary,
            breakdown = breakdown,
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
