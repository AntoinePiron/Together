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
        /**
         * Parses a single BCP-47/POSIX locale tag or a comma-separated tag list
         * (e.g. `"de-DE,fr-FR"` or `"fr_FR"`) by matching each primary language
         * subtag exactly. Falls back to [ENGLISH] if none match.
         */
        fun fromLanguageTag(tag: String): AppLanguage {
            val tags = tag.split(',')
            for (rawTag in tags) {
                val primarySubtag = rawTag
                    .trim()
                    .substringBefore('-')
                    .substringBefore('_')
                if (primarySubtag.isEmpty()) continue
                val match = entries.firstOrNull { it.languageTag.equals(primarySubtag, ignoreCase = true) }
                if (match != null) return match
            }
            return ENGLISH
        }
    }
}
