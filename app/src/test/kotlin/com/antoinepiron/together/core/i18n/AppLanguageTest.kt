package com.antoinepiron.together.core.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

    @Test
    fun fromLanguageTag_matchesExactAndRegionalTags() {
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("fr"))
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("fr-FR"))
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("FR-CA"))
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("fr_FR"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("en-US"))
    }

    @Test
    fun fromLanguageTag_handlesMultiTagLists() {
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("de-DE,fr-FR"))
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromLanguageTag("fr-FR,en-US"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("es-ES,en-GB,fr-FR"))
    }

    @Test
    fun fromLanguageTag_avoidsPrefixCollisions() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("fry"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("frr"))
    }

    @Test
    fun fromLanguageTag_fallsBackToEnglishForUnsupportedOrEmptyTags() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("es"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag(""))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("   "))
    }
}
