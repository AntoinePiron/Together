package com.antoinepiron.together.core.i18n

import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

/**
 * Locale-aware formatting helpers for monetary amounts (stored as exact integer cents)
 * and display dates so the UI adapts cleanly to English and French locales.
 */
object LocaleFormatters {

    fun formatCents(
        cents: Long,
        currencyCode: String = "EUR",
        locale: Locale = Locale.getDefault(),
    ): String {
        val formatter = NumberFormat.getCurrencyInstance(locale).apply {
            currency = Currency.getInstance(currencyCode)
        }
        return formatter.format(BigDecimal.valueOf(cents, 2))
    }

    fun formatSignedCents(
        cents: Long,
        currencyCode: String = "EUR",
        locale: Locale = Locale.getDefault(),
    ): String {
        if (cents == 0L) {
            return formatCents(0L, currencyCode = currencyCode, locale = locale)
        }
        val formatter = NumberFormat.getCurrencyInstance(locale).apply {
            currency = Currency.getInstance(currencyCode)
        }
        val prefix = if (cents > 0L) "+" else "−"
        val magnitude = BigDecimal.valueOf(cents, 2).abs()
        return prefix + formatter.format(magnitude)
    }

    fun formatTodayHeader(
        date: LocalDate = LocalDate.now(),
        locale: Locale = Locale.getDefault(),
    ): String {
        val pattern = if (locale.language.equals("en", ignoreCase = true) && locale.country.equals("US", ignoreCase = true)) {
            "EEEE, MMMM d"
        } else {
            "EEEE d MMMM"
        }
        val formatter = DateTimeFormatter.ofPattern(pattern, locale)
        return date.format(formatter).replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(locale) else ch.toString()
        }
    }
}
