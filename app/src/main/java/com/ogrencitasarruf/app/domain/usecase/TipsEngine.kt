package com.ogrencitasarruf.app.domain.usecase

import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.util.DateUtils
import com.ogrencitasarruf.app.util.MoneyFormatter
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class SavingTip(
    val ruleId: String,
    val title: String,
    val message: String
)

object TipsEngine {

    /**
     * Evaluates deterministic offline rules R1–R5 in a supportive, non-judgmental tone.
     */
    fun generateTips(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        goals: List<GoalEntity>,
        totalBalanceMinor: Long,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<SavingTip> {
        val tips = mutableListOf<SavingTip>()
        val categoryMap = categories.associateBy { it.id }

        // R1: This week's expenses >= 20% higher than last week's expenses
        val thisWeekStart = DateUtils.startOfWeekMillis(today, zoneId)
        val todayEnd = DateUtils.endOfDayMillis(today, zoneId)
        val lastWeekStart = DateUtils.startOfWeekMillis(today.minusWeeks(1), zoneId)
        val lastWeekEnd = thisWeekStart - 1L

        val thisWeekExpense = transactions
            .filter { it.type == "expense" && it.occurredAt in thisWeekStart..todayEnd }
            .sumOf { it.amountMinor }
        val lastWeekExpense = transactions
            .filter { it.type == "expense" && it.occurredAt in lastWeekStart..lastWeekEnd }
            .sumOf { it.amountMinor }

        if (lastWeekExpense > 0L && thisWeekExpense > 0L) {
            val increasePct = (((thisWeekExpense - lastWeekExpense) * 100L) / lastWeekExpense).toInt()
            if (increasePct >= 20) {
                tips.add(
                    SavingTip(
                        ruleId = "R1",
                        title = "Haftalık Harcama Artışı",
                        message = "Bu haftaki giderlerin geçen haftaya göre %$increasePct daha yüksek. Küçük kalemleri gözden geçirmek bütçeni dengelemene yardımcı olabilir."
                    )
                )
            }
        }

        // R2: Top expense category this month >= 40% of monthly expenses
        val monthStart = DateUtils.startOfMonthMillis(today, zoneId)
        val monthEnd = DateUtils.endOfMonthMillis(today, zoneId)
        val monthExpenses = transactions.filter { it.type == "expense" && it.occurredAt in monthStart..monthEnd }
        val totalMonthExpense = monthExpenses.sumOf { it.amountMinor }

        if (totalMonthExpense > 0L) {
            val byCategory = monthExpenses.groupBy { it.categoryId }
                .mapValues { (_, list) -> list.sumOf { it.amountMinor } }
            val topEntry = byCategory.maxByOrNull { it.value }
            if (topEntry != null) {
                val sharePct = ((topEntry.value * 100L) / totalMonthExpense).toInt()
                if (sharePct >= 40) {
                    val catName = categoryMap[topEntry.key]?.name ?: "Bu kategori"
                    tips.add(
                        SavingTip(
                            ruleId = "R2",
                            title = "Kategori Yoğunluğu",
                            message = "Bu ay '$catName' kategorisi toplam giderlerinin %$sharePct kadarını oluşturuyor. Bu alanda küçük bir sınır belirlemek bütçeni rahatlatabilir."
                        )
                    )
                }
            }
        }

        // R3: Active goal required monthly saving
        val activeGoal = goals.firstOrNull { it.isActive && it.completedAt == null && it.savedAmountMinor < it.targetAmountMinor }
        if (activeGoal != null) {
            val remaining = activeGoal.targetAmountMinor - activeGoal.savedAmountMinor
            val monthsLeft = if (activeGoal.targetDate != null) {
                val targetLocal = DateUtils.toLocalDate(activeGoal.targetDate, zoneId)
                ChronoUnit.MONTHS.between(today.withDayOfMonth(1), targetLocal.withDayOfMonth(1)).toInt().coerceAtLeast(1)
            } else {
                3
            }
            val perMonth = (remaining + monthsLeft - 1) / monthsLeft
            tips.add(
                SavingTip(
                    ruleId = "R3",
                    title = "Hedef Planı",
                    message = "'${activeGoal.name}' hedefin için kalan ${MoneyFormatter.formatMinor(remaining, showDecimals = false)} tutara $monthsLeft ayda ulaşmak üzere ayda yaklaşık ${MoneyFormatter.formatMinor(perMonth, showDecimals = false)} ayırman yeterli olur."
                )
            )
        }

        // R4: Small recurring expenses (<= 150 TL) over last 30 days
        val thirtyDaysAgo = DateUtils.toEpochMillis(today.minusDays(29), zoneId)
        val smallExpenses = transactions.filter {
            it.type == "expense" &&
                it.occurredAt in thirtyDaysAgo..todayEnd &&
                it.amountMinor in 1L..15000L
        }
        if (smallExpenses.size >= 3) {
            val smallSum = smallExpenses.sumOf { it.amountMinor }
            val dailyAvg = smallSum / 30L
            if (dailyAvg > 0L) {
                tips.add(
                    SavingTip(
                        ruleId = "R4",
                        title = "Tekrarlayan Küçük Harcamalar",
                        message = "Son 30 günde ortalama günlük ${MoneyFormatter.formatMinor(dailyAvg, showDecimals = false)} küçük harcama yapıldı; bu tempo ayda yaklaşık ${MoneyFormatter.formatMinor(smallSum, showDecimals = false)} eder."
                    )
                )
            }
        }

        // R5: End-of-month balance projection based on current daily expense pace
        val dayOfMonth = today.dayOfMonth.coerceAtLeast(1)
        val daysInMonth = YearMonth.from(today).lengthOfMonth()
        val remainingDays = (daysInMonth - dayOfMonth).coerceAtLeast(0)
        if (totalMonthExpense > 0L && remainingDays > 0) {
            val dailyExpensePace = totalMonthExpense / dayOfMonth
            val projectedAdditionalExpense = dailyExpensePace * remainingDays
            val projectedBalance = totalBalanceMinor - projectedAdditionalExpense
            tips.add(
                SavingTip(
                    ruleId = "R5",
                    title = "Ay Sonu Bakiye Tahmini",
                    message = "Mevcut harcama hızınla ay sonunda tahmini bakiyen ${MoneyFormatter.formatMinor(projectedBalance, showDecimals = false)} civarında görünüyor."
                )
            )
        }

        if (tips.isEmpty()) {
            tips.add(
                SavingTip(
                    ruleId = "R0",
                    title = "Düzenli Takip",
                    message = "Harcamalarını ve gelirlerini düzenli kaydettikçe sana özel tasarruf önerileri burada görünecek."
                )
            )
        }

        return tips
    }
}
