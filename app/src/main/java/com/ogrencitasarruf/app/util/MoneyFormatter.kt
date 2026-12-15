package com.ogrencitasarruf.app.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object MoneyFormatter {
    private val trLocale = Locale("tr", "TR")

    fun formatMinor(
        amountMinor: Long,
        showDecimals: Boolean = true,
        withSign: Boolean = false,
        currencySymbol: String = "₺",
        hideAmounts: Boolean = false,
        groupThousands: Boolean = true
    ): String {
        if (hideAmounts) {
            return "•••• $currencySymbol"
        }
        val absMinor = abs(amountMinor)
        val major = absMinor / 100
        val minor = absMinor % 100
        val majorStr = if (groupThousands) {
            NumberFormat.getIntegerInstance(trLocale).format(major)
        } else {
            major.toString()
        }
        val numberPart = if (showDecimals || minor != 0L) {
            "$majorStr,${minor.toString().padStart(2, '0')}"
        } else {
            majorStr
        }
        val prefix = when {
            amountMinor < 0 -> "-"
            withSign && amountMinor > 0 -> "+"
            else -> ""
        }
        return "$prefix$numberPart $currencySymbol"
    }

    /**
     * Parses a Turkish or standard decimal input string into integer minor units (kuruş).
     * Returns null if invalid or <= 0 when requirePositive is true.
     */
    fun parseToMinor(input: String, requirePositive: Boolean = true): Long? {
        val cleaned = input.trim()
            .replace("₺", "")
            .replace("TL", "")
            .replace("€", "")
            .replace("$", "")
            .replace(" ", "")
        if (cleaned.isEmpty()) return null

        val normalized = when {
            cleaned.contains(',') && cleaned.contains('.') -> {
                cleaned.replace(".", "").replace(',', '.')
            }
            cleaned.contains(',') -> cleaned.replace(',', '.')
            else -> cleaned
        }

        val parts = normalized.split('.')
        if (parts.size > 2) return null

        val wholePartStr = parts[0]
        if (wholePartStr.isEmpty() || wholePartStr.any { !it.isDigit() }) return null
        val whole = wholePartStr.toLongOrNull() ?: return null

        val fracMinor = if (parts.size == 2) {
            val fracStr = parts[1]
            if (fracStr.any { !it.isDigit() }) return null
            when (fracStr.length) {
                0 -> 0L
                1 -> fracStr.toLong() * 10L
                2 -> fracStr.toLong()
                else -> fracStr.substring(0, 2).toLong()
            }
        } else {
            0L
        }

        val total = whole * 100L + fracMinor
        if (requirePositive && total <= 0L) return null
        return total
    }
}
