package com.antoinepiron.together.core.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class LocaleFormattersTest {

    @Test
    fun formatCents_zeroInFrench_containsEuroAndZero() {
        val formatted = LocaleFormatters.formatCents(0L, currencyCode = "EUR", locale = Locale.FRANCE)
        assertTrue("Expected euro symbol in $formatted", formatted.contains("€"))
        assertTrue("Expected 0,00 in $formatted", formatted.contains("0,00"))
    }

    @Test
    fun formatCents_positiveInUs_containsEuroAndDecimals() {
        val formatted = LocaleFormatters.formatCents(12691L, currencyCode = "EUR", locale = Locale.US)
        assertTrue("Expected euro symbol in $formatted", formatted.contains("€"))
        assertTrue("Expected 126.91 in $formatted", formatted.contains("126.91"))
    }

    @Test
    fun formatSignedCents_usesExplicitSigns() {
        val positive = LocaleFormatters.formatSignedCents(253L, currencyCode = "EUR", locale = Locale.US)
        val negative = LocaleFormatters.formatSignedCents(-23L, currencyCode = "EUR", locale = Locale.US)
        assertEquals("+€2.53", positive)
        assertEquals("−€0.23", negative)
    }

    @Test
    fun formatTodayHeader_capitalizesFirstCharacter() {
        val date = LocalDate.of(2026, 12, 30)
        val frHeader = LocaleFormatters.formatTodayHeader(date, Locale.FRANCE)
        val enHeader = LocaleFormatters.formatTodayHeader(date, Locale.US)
        assertTrue(frHeader.first().isUpperCase())
        assertTrue(enHeader.first().isUpperCase())
        assertTrue(enHeader.contains("30"))
    }
}
