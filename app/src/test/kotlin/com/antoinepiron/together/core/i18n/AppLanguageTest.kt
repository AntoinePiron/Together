package com.antoinepiron.together.core.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

    @Test
    fun fromLanguageTag_matchesExactAndRegionalTags() {
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("fr"))
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("fr-FR"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("en-US"))
    }

    @Test
    fun fromLanguageTag_fallsBackToEnglishForUnsupportedTags() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("es"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag(""))
    }
}
