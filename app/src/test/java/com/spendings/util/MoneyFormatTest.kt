package com.spendings.util

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatTest {
    @Test
    fun groupsThousandsWithSpaces() {
        assertEquals("0 FCFA", formatFcfa(0))
        assertEquals("1 000 FCFA", formatFcfa(1_000))
        assertEquals("90 000 FCFA", formatFcfa(90_000))
        assertEquals("150 000 FCFA", formatFcfa(150_000))
        assertEquals("500 000 FCFA", formatFcfa(500_000))
        assertEquals("1 000 000 FCFA", formatFcfa(1_000_000))
    }

    @Test
    fun keepsTheSignOutsideTheGroups() {
        assertEquals("-1 500 FCFA", formatFcfa(-1_500))
    }

    @Test
    fun dropsLeadingZerosFromTypedDigits() {
        assertEquals("90", normalizeDigits("00090"))
        assertEquals("", normalizeDigits("000"))
        assertEquals("123456789", normalizeDigits("1234567890123"))
    }
}
