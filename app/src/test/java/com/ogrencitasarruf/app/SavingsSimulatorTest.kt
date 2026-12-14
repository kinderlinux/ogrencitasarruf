package com.ogrencitasarruf.app

import com.ogrencitasarruf.app.domain.usecase.SavingsSimulator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavingsSimulatorTest {

    @Test
    fun `zero rate simulation equals pure principal sum`() {
        val result = SavingsSimulator.simulate(
            startMinor = 100_00L,
            monthlyMinor = 50_00L,
            months = 6,
            annualRateBp = 0
        )
        assertEquals(400_00L, result.finalBalanceMinor)
        assertEquals(400_00L, result.totalContributedMinor)
        assertEquals(0L, result.totalGainMinor)
        assertEquals(6, result.snapshots.size)
    }

    @Test
    fun `positive rate simulation is deterministic and exceeds principal`() {
        val first = SavingsSimulator.simulate(
            startMinor = 500_00L,
            monthlyMinor = 250_00L,
            months = 12,
            annualRateBp = 2400
        )
        val second = SavingsSimulator.simulate(
            startMinor = 500_00L,
            monthlyMinor = 250_00L,
            months = 12,
            annualRateBp = 2400
        )
        assertEquals(first, second)
        assertEquals(3500_00L, first.totalContributedMinor)
        assertTrue(first.finalBalanceMinor > first.totalContributedMinor)
        assertTrue(first.totalGainMinor > 0L)
    }

    @Test
    fun `negative or zero inputs are safely clamped`() {
        val result = SavingsSimulator.simulate(
            startMinor = -1000L,
            monthlyMinor = -500L,
            months = 0,
            annualRateBp = -100
        )
        assertEquals(0L, result.startMinor)
        assertEquals(0L, result.monthlyMinor)
        assertEquals(1, result.months)
        assertEquals(0L, result.finalBalanceMinor)
    }
}
