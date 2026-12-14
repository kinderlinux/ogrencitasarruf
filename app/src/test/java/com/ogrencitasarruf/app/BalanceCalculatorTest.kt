package com.ogrencitasarruf.app

import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.domain.usecase.BalanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {

    private val categories = mapOf(
        "cat_inc" to CategoryEntity("cat_inc", "Harçlık", "income", "wallet", "forest"),
        "cat_food" to CategoryEntity("cat_food", "Yemek", "expense", "restaurant", "sage"),
        "cat_bus" to CategoryEntity("cat_bus", "Ulaşım", "expense", "directions_bus", "slate")
    )

    @Test
    fun `computeBalanceMinor and PeriodSummary calculate exact kurus totals`() {
        val txs = listOf(
            TransactionEntity("1", "income", 1500_00L, "cat_inc", 1000L, null, "manual", null, 1000L, 1000L),
            TransactionEntity("2", "expense", 350_50L, "cat_food", 2000L, null, "manual", null, 2000L, 2000L),
            TransactionEntity("3", "expense", 149_50L, "cat_bus", 3000L, null, "manual", null, 3000L, 3000L)
        )

        assertEquals(1000_00L, BalanceCalculator.computeBalanceMinor(txs))

        val summary = BalanceCalculator.computePeriodSummary(txs, categories)
        assertEquals(1500_00L, summary.totalIncomeMinor)
        assertEquals(500_00L, summary.totalExpenseMinor)
        assertEquals(1000_00L, summary.netMinor)
        assertEquals("Yemek", summary.topExpenseCategoryName)
        assertEquals(350_50L, summary.topExpenseAmountMinor)

        val breakdown = BalanceCalculator.computeExpenseBreakdown(txs, categories)
        assertEquals(2, breakdown.size)
        assertEquals(70, breakdown[0].percentage)
        assertEquals(29, breakdown[1].percentage)
    }
}
