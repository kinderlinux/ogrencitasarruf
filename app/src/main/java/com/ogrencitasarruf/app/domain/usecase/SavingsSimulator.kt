package com.ogrencitasarruf.app.domain.usecase

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class MonthlySnapshot(
    val month: Int,
    val contributedMinor: Long,
    val balanceMinor: Long,
    val gainMinor: Long
)

data class SimulationResult(
    val startMinor: Long,
    val monthlyMinor: Long,
    val months: Int,
    val annualRateBp: Int,
    val finalBalanceMinor: Long,
    val totalContributedMinor: Long,
    val totalGainMinor: Long,
    val snapshots: List<MonthlySnapshot>
)

object SavingsSimulator {
    private val MC = MathContext(16, RoundingMode.HALF_UP)
    private val TWELVE = BigDecimal("12")
    private val TEN_THOUSAND = BigDecimal("10000")

    /**
     * Pure deterministic savings simulation using exact BigDecimal arithmetic and rounding to Long minor units (kuruş).
     * Negative inputs are safely clamped to 0; months clamped to 1..360.
     */
    fun simulate(
        startMinor: Long,
        monthlyMinor: Long,
        months: Int,
        annualRateBp: Int
    ): SimulationResult {
        val safeStart = startMinor.coerceAtLeast(0L)
        val safeMonthly = monthlyMinor.coerceAtLeast(0L)
        val safeMonths = months.coerceIn(1, 360)
        val safeRateBp = annualRateBp.coerceAtLeast(0)

        val monthlyRate = if (safeRateBp == 0) {
            BigDecimal.ZERO
        } else {
            BigDecimal(safeRateBp)
                .divide(TEN_THOUSAND, MC)
                .divide(TWELVE, MC)
        }

        var currentBalance = BigDecimal(safeStart)
        var totalContributed = safeStart
        val snapshots = ArrayList<MonthlySnapshot>(safeMonths)

        for (m in 1..safeMonths) {
            if (monthlyRate > BigDecimal.ZERO) {
                currentBalance = currentBalance.multiply(BigDecimal.ONE.add(monthlyRate, MC), MC)
            }
            currentBalance = currentBalance.add(BigDecimal(safeMonthly))
            totalContributed += safeMonthly

            val roundedBalance = currentBalance.setScale(0, RoundingMode.HALF_UP).toLong()
            val gain = (roundedBalance - totalContributed).coerceAtLeast(0L)
            snapshots.add(
                MonthlySnapshot(
                    month = m,
                    contributedMinor = totalContributed,
                    balanceMinor = roundedBalance,
                    gainMinor = gain
                )
            )
        }

        val finalMinor = snapshots.lastOrNull()?.balanceMinor ?: safeStart
        val totalGain = (finalMinor - totalContributed).coerceAtLeast(0L)

        return SimulationResult(
            startMinor = safeStart,
            monthlyMinor = safeMonthly,
            months = safeMonths,
            annualRateBp = safeRateBp,
            finalBalanceMinor = finalMinor,
            totalContributedMinor = totalContributed,
            totalGainMinor = totalGain,
            snapshots = snapshots
        )
    }
}
