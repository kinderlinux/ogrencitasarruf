package com.ogrencitasarruf.app.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object DateUtils {
    private val trLocale = Locale("tr", "TR")
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", trLocale)
    private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMM", trLocale)

    fun todayMillis(zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun toLocalDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
    }

    fun toEpochMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun startOfWeekMillis(date: LocalDate = LocalDate.now(), zoneId: ZoneId = ZoneId.systemDefault()): Long {
        val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return monday.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun endOfDayMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L
    }

    fun startOfMonthMillis(date: LocalDate = LocalDate.now(), zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.withDayOfMonth(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun endOfMonthMillis(date: LocalDate = LocalDate.now(), zoneId: ZoneId = ZoneId.systemDefault()): Long {
        val ym = YearMonth.from(date)
        return endOfDayMillis(ym.atEndOfMonth(), zoneId)
    }

    fun startOfYearMillis(date: LocalDate = LocalDate.now(), zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.withDayOfYear(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun endOfYearMillis(date: LocalDate = LocalDate.now(), zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return endOfDayMillis(date.withDayOfYear(date.lengthOfYear()), zoneId)
    }

    fun formatDateLabel(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val date = toLocalDate(epochMillis, zoneId)
        val today = LocalDate.now(zoneId)
        return when (date) {
            today -> "Bugün"
            today.minusDays(1) -> "Dün"
            else -> date.format(shortDateFormatter)
        }
    }

    fun formatShortDayMonth(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return toLocalDate(epochMillis, zoneId).format(dayMonthFormatter)
    }

    fun dayOfWeekName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            1 -> "Pazartesi"
            2 -> "Salı"
            3 -> "Çarşamba"
            4 -> "Perşembe"
            5 -> "Cuma"
            6 -> "Cumartesi"
            7 -> "Pazar"
            else -> "Pazartesi"
        }
    }
}
