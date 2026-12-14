package com.ogrencitasarruf.app.domain.usecase

import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity

data class PeriodSummary(
    val totalIncomeMinor: Long,
    val totalExpenseMinor: Long,
    val netMinor: Long,
    val topExpenseCategoryName: String?,
    val topExpenseAmountMinor: Long
)

data class CategoryBreakdownItem(
    val categoryId: String,
    val categoryName: String,
    val colorKey: String,
    val amountMinor: Long,
    val percentage: Int
)

object BalanceCalculator {
    fun computeBalanceMinor(transactions: List<TransactionEntity>): Long {
        var balance = 0L
        for (tx in transactions) {
            if (tx.type == "income") {
                balance += tx.amountMinor
            } else if (tx.type == "expense") {
                balance -= tx.amountMinor
            }
        }
        return balance
    }

    fun computePeriodSummary(
        transactions: List<TransactionEntity>,
        categories: Map<String, CategoryEntity>
    ): PeriodSummary {
        var income = 0L
        var expense = 0L
        val expenseByCat = mutableMapOf<String, Long>()

        for (tx in transactions) {
            if (tx.type == "income") {
                income += tx.amountMinor
            } else if (tx.type == "expense") {
                expense += tx.amountMinor
                expenseByCat[tx.categoryId] = (expenseByCat[tx.categoryId] ?: 0L) + tx.amountMinor
            }
        }

        val topCat = expenseByCat.maxByOrNull { it.value }
        return PeriodSummary(
            totalIncomeMinor = income,
            totalExpenseMinor = expense,
            netMinor = income - expense,
            topExpenseCategoryName = topCat?.let { categories[it.key]?.name ?: "Diğer" },
            topExpenseAmountMinor = topCat?.value ?: 0L
        )
    }

    fun computeExpenseBreakdown(
        transactions: List<TransactionEntity>,
        categories: Map<String, CategoryEntity>
    ): List<CategoryBreakdownItem> {
        val expenses = transactions.filter { it.type == "expense" }
        val total = expenses.sumOf { it.amountMinor }
        if (total <= 0L) return emptyList()

        return expenses
            .groupBy { it.categoryId }
            .map { (catId, list) ->
                val sum = list.sumOf { it.amountMinor }
                val cat = categories[catId]
                CategoryBreakdownItem(
                    categoryId = catId,
                    categoryName = cat?.name ?: "Diğer",
                    colorKey = cat?.colorKey ?: "slate",
                    amountMinor = sum,
                    percentage = ((sum * 100L) / total).toInt().coerceIn(0, 100)
                )
            }
            .sortedByDescending { it.amountMinor }
    }
}
