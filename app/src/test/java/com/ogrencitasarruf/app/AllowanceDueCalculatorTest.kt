package com.ogrencitasarruf.app

import com.ogrencitasarruf.app.data.local.entity.RecurringRuleEntity
import com.ogrencitasarruf.app.domain.usecase.AllowanceDueCalculator
import com.ogrencitasarruf.app.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class AllowanceDueCalculatorTest {

    @Test
    fun `weekly missed periods are detected without silent insertion`() {
        val zone = ZoneOffset.UTC
        val created = LocalDate.of(2026, 12, 1) // Tuesday
        val today = LocalDate.of(2026, 12, 15) // Tuesday (2 Mondays: Dec 7, Dec 14)

        val rule = RecurringRuleEntity(
            id = "r1",
            type = "income",
            title = "Haftalık harçlık",
            amountMinor = 500_00L,
            categoryId = "cat_inc_allowance",
            period = "weekly",
            dayOfWeek = 1, // Monday
            dayOfMonth = null,
            isActive = true,
            lastGeneratedAt = null,
            createdAt = DateUtils.toEpochMillis(created, zone)
        )

        val due = AllowanceDueCalculator.findDuePeriods(rule, today, zone)
        assertEquals(2, due.size)
        assertEquals(500_00L, due[0].amountMinor)
    }

    @Test
    fun `monthly rule clamps day 31 in february`() {
        val zone = ZoneOffset.UTC
        val lastGen = LocalDate.of(2026, 1, 31)
        val today = LocalDate.of(2026, 3, 2)

        val rule = RecurringRuleEntity(
            id = "r2",
            type = "income",
            title = "Aylık harçlık",
            amountMinor = 2000_00L,
            categoryId = "cat_inc_allowance",
            period = "monthly",
            dayOfWeek = null,
            dayOfMonth = 31,
            isActive = true,
            lastGeneratedAt = DateUtils.toEpochMillis(lastGen, zone),
            createdAt = DateUtils.toEpochMillis(lastGen, zone)
        )

        val due = AllowanceDueCalculator.findDuePeriods(rule, today, zone)
        assertEquals(1, due.size)
        assertEquals(LocalDate.of(2026, 2, 28), DateUtils.toLocalDate(due[0].dateMillis, zone))
    }

    @Test
    fun `inactive rule returns empty list`() {
        val zone = ZoneOffset.UTC
        val rule = RecurringRuleEntity(
            id = "r3",
            type = "income",
            title = "Harçlık",
            amountMinor = 500_00L,
            categoryId = "cat_inc_allowance",
            period = "weekly",
            dayOfWeek = 1,
            isActive = false,
            lastGeneratedAt = null,
            createdAt = DateUtils.toEpochMillis(LocalDate.of(2026, 12, 1), zone)
        )
        val due = AllowanceDueCalculator.findDuePeriods(rule, LocalDate.of(2026, 12, 14), zone)
        assertTrue(due.isEmpty())
    }
}
