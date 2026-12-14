package com.ogrencitasarruf.app.domain.usecase

import com.ogrencitasarruf.app.data.local.entity.RecurringRuleEntity
import com.ogrencitasarruf.app.util.DateUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class DueAllowancePeriod(
    val dateMillis: Long,
    val label: String,
    val amountMinor: Long
)

object AllowanceDueCalculator {
    private const val MAX_LOOKBACK_PERIODS = 12

    fun findDuePeriods(
        rule: RecurringRuleEntity,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<DueAllowancePeriod> {
        if (!rule.isActive || rule.amountMinor <= 0L) return emptyList()

        val lastDate = rule.lastGeneratedAt?.let { DateUtils.toLocalDate(it, zoneId) }
        val createdDate = DateUtils.toLocalDate(rule.createdAt, zoneId)
        val anchorStart = lastDate?.plusDays(1) ?: createdDate

        val dueDates = when (rule.period) {
            "weekly" -> calculateWeeklyDueDates(
                targetDayOfWeek = DayOfWeek.of((rule.dayOfWeek ?: 1).coerceIn(1, 7)),
                startInclusive = anchorStart,
                endInclusive = today
            )
            "monthly" -> calculateMonthlyDueDates(
                targetDayOfMonth = (rule.dayOfMonth ?: 1).coerceIn(1, 31),
                startInclusive = anchorStart,
                endInclusive = today
            )
            else -> emptyList()
        }

        return dueDates.takeLast(MAX_LOOKBACK_PERIODS).map { date ->
            val millis = DateUtils.toEpochMillis(date, zoneId)
            DueAllowancePeriod(
                dateMillis = millis,
                label = DateUtils.formatDateLabel(millis, zoneId),
                amountMinor = rule.amountMinor
            )
        }
    }

    private fun calculateWeeklyDueDates(
        targetDayOfWeek: DayOfWeek,
        startInclusive: LocalDate,
        endInclusive: LocalDate
    ): List<LocalDate> {
        if (startInclusive.isAfter(endInclusive)) return emptyList()
        val results = mutableListOf<LocalDate>()
        var current = startInclusive.with(TemporalAdjusters.nextOrSame(targetDayOfWeek))
        while (!current.isAfter(endInclusive)) {
            results.add(current)
            current = current.plusWeeks(1)
        }
        return results
    }

    private fun calculateMonthlyDueDates(
        targetDayOfMonth: Int,
        startInclusive: LocalDate,
        endInclusive: LocalDate
    ): List<LocalDate> {
        if (startInclusive.isAfter(endInclusive)) return emptyList()
        val results = mutableListOf<LocalDate>()
        var ym = YearMonth.from(startInclusive)
        val endYm = YearMonth.from(endInclusive)

        while (!ym.isAfter(endYm)) {
            val clampedDay = targetDayOfMonth.coerceAtMost(ym.lengthOfMonth())
            val candidate = ym.atDay(clampedDay)
            if (!candidate.isBefore(startInclusive) && !candidate.isAfter(endInclusive)) {
                results.add(candidate)
            }
            ym = ym.plusMonths(1)
        }
        return results
    }
}
