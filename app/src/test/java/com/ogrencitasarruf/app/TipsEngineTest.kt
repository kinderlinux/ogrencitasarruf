package com.ogrencitasarruf.app

import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.domain.usecase.TipsEngine
import com.ogrencitasarruf.app.util.DateUtils
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class TipsEngineTest {

    @Test
    fun `generates R1 R2 R3 R4 R5 rules deterministically`() {
        val zone = ZoneOffset.UTC
        val today = LocalDate.of(2026, 12, 16) // Wednesday
        val thisWeekDay = DateUtils.toEpochMillis(LocalDate.of(2026, 12, 15), zone)
        val lastWeekDay = DateUtils.toEpochMillis(LocalDate.of(2026, 12, 8), zone)

        val categories = listOf(
            CategoryEntity("cat_food", "Yemek", "expense", "restaurant", "sage")
        )
        val txs = listOf(
            TransactionEntity("1", "expense", 100_00L, "cat_food", lastWeekDay, null, "manual", null, lastWeekDay, lastWeekDay),
            TransactionEntity("2", "expense", 100_00L, "cat_food", thisWeekDay, null, "manual", null, thisWeekDay, thisWeekDay),
            TransactionEntity("3", "expense", 80_00L, "cat_food", thisWeekDay, null, "manual", null, thisWeekDay, thisWeekDay),
            TransactionEntity("4", "expense", 50_00L, "cat_food", thisWeekDay, null, "manual", null, thisWeekDay, thisWeekDay)
        )
        val goals = listOf(
            GoalEntity("g1", "Kitap", 1000_00L, 200_00L, null, true, thisWeekDay, null)
        )

        val tips = TipsEngine.generateTips(
            transactions = txs,
            categories = categories,
            goals = goals,
            totalBalanceMinor = 2000_00L,
            today = today,
            zoneId = zone
        )
        val ids = tips.map { it.ruleId }.toSet()
        assertTrue(ids.contains("R1"))
        assertTrue(ids.contains("R2"))
        assertTrue(ids.contains("R3"))
        assertTrue(ids.contains("R4"))
        assertTrue(ids.contains("R5"))
    }
}
