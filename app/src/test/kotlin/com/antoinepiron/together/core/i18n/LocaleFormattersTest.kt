package com.antoinepiron.together.core.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class LocaleFormattersTest {

    private fun normalizeSpaces(value: String): String =
        value.replace('\u00A0', ' ').replace('\u202F', ' ')

    @Test
    fun formatCents_zeroInFrench_containsEuroAndZero() {
        val formatted = normalizeSpaces(LocaleFormatters.formatCents(0L, currencyCode = "EUR", locale = Locale.FRANCE))
        assertEquals("0,00 €", formatted)
    }

    @Test
    fun formatCents_positiveInUs_containsEuroAndDecimals() {
        val formatted = LocaleFormatters.formatCents(12691L, currencyCode = "EUR", locale = Locale.US)
        assertEquals("€126.91", formatted)
    }

    @Test
    fun formatCents_preservesExactPrecisionAboveDoubleLimit() {
        val formatted = LocaleFormatters.formatCents(9_007_199_254_740_993L, currencyCode = "EUR", locale = Locale.US)
        assertTrue("Expected exact .93 ending in $formatted", formatted.endsWith(".93"))
    }

    @Test
    fun formatCents_supportsNonEurCurrency() {
        val formatted = LocaleFormatters.formatCents(1999L, currencyCode = "USD", locale = Locale.US)
        assertEquals("$19.99", formatted)
    }

    @Test
    fun formatSignedCents_usesExplicitSignsAndOmitsSignForZero() {
        assertEquals("+€2.53", LocaleFormatters.formatSignedCents(253L, currencyCode = "EUR", locale = Locale.US))
        assertEquals("−€0.23", LocaleFormatters.formatSignedCents(-23L, currencyCode = "EUR", locale = Locale.US))
        assertEquals("€0.00", LocaleFormatters.formatSignedCents(0L, currencyCode = "EUR", locale = Locale.US))
        assertEquals(
            "+2,53 €",
            normalizeSpaces(LocaleFormatters.formatSignedCents(253L, currencyCode = "EUR", locale = Locale.FRANCE)),
        )
        assertEquals(
            "−0,23 €",
            normalizeSpaces(LocaleFormatters.formatSignedCents(-23L, currencyCode = "EUR", locale = Locale.FRANCE)),
        )
    }

    @Test
    fun formatSignedCents_longMinValueDoesNotOverflow() {
        val formatted = LocaleFormatters.formatSignedCents(Long.MIN_VALUE, currencyCode = "EUR", locale = Locale.US)
        assertTrue("Expected single unicode minus in $formatted", formatted.startsWith("−€"))
        assertFalse("Unexpected double minus in $formatted", formatted.contains("−-"))
        assertTrue("Expected exact .08 ending in $formatted", formatted.endsWith(".08"))
    }

    @Test
    fun formatTodayHeader_usesLocaleAppropriateOrder() {
        val date = LocalDate.of(2026, 12, 30)
        val frHeader = LocaleFormatters.formatTodayHeader(date, Locale.FRANCE)
        val enUsHeader = LocaleFormatters.formatTodayHeader(date, Locale.US)
        assertTrue(frHeader.first().isUpperCase())
        assertTrue("Expected French date in $frHeader", frHeader.contains("30 décembre"))
        assertEquals("Wednesday, December 30", enUsHeader)
    }
}
