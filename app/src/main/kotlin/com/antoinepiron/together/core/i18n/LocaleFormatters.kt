package com.antoinepiron.together.core.i18n

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale
import kotlin.math.abs

/**
 * Locale-aware formatting helpers for monetary amounts (stored as integer cents)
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
        return formatter.format(cents / 100.0)
    }

    fun formatSignedCents(
        cents: Long,
        currencyCode: String = "EUR",
        locale: Locale = Locale.getDefault(),
    ): String {
        val prefix = if (cents >= 0L) "+" else "−"
        return prefix + formatCents(abs(cents), currencyCode = currencyCode, locale = locale)
    }

    fun formatTodayHeader(
        date: LocalDate = LocalDate.now(),
        locale: Locale = Locale.getDefault(),
    ): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE d MMMM", locale)
        return date.format(formatter).replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(locale) else ch.toString()
        }
    }
}
