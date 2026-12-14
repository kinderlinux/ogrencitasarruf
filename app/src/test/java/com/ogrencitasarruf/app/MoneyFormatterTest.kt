package com.ogrencitasarruf.app

import com.ogrencitasarruf.app.util.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun `parseToMinor handles integer and decimal inputs`() {
        assertEquals(75_00L, MoneyFormatter.parseToMinor("75"))
        assertEquals(75_50L, MoneyFormatter.parseToMinor("75,50"))
        assertEquals(75_50L, MoneyFormatter.parseToMinor("75.5"))
        assertEquals(1250_25L, MoneyFormatter.parseToMinor("1.250,25"))
    }

    @Test
    fun `parseToMinor rejects zero and negative when requirePositive`() {
        assertNull(MoneyFormatter.parseToMinor("0", requirePositive = true))
        assertNull(MoneyFormatter.parseToMinor("-50", requirePositive = true))
        assertNull(MoneyFormatter.parseToMinor("abc", requirePositive = true))
    }
}
