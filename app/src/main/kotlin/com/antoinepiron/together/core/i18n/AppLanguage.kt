package com.antoinepiron.together.core.i18n

import androidx.annotation.StringRes
import com.antoinepiron.together.R

/**
 * Languages supported by the application.
 * Adding a new language only requires adding an entry here, its `strings.xml`,
 * and declaring it in `res/xml/locale_config.xml`.
 */
enum class AppLanguage(
    val languageTag: String,
    val shortCode: String,
    @param:StringRes val labelRes: Int,
) {
    ENGLISH(
        languageTag = "en",
        shortCode = "EN",
        labelRes = R.string.language_english,
    ),
    FRENCH(
        languageTag = "fr",
        shortCode = "FR",
        labelRes = R.string.language_french,
    ),
    ;

    companion object {
        fun fromLanguageTag(tag: String): AppLanguage =
            entries.firstOrNull { tag.startsWith(it.languageTag, ignoreCase = true) } ?: ENGLISH
    }
}
