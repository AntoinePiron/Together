package com.antoinepiron.together

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import com.antoinepiron.together.core.designsystem.TogetherTheme
import com.antoinepiron.together.core.i18n.AppLanguage
import com.antoinepiron.together.navigation.TogetherAppShell
import android.graphics.Color as AndroidColor

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkThemeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val effectiveDark = darkThemeOverride ?: systemDark

            DisposableEffect(effectiveDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (effectiveDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (effectiveDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            val activeTag = AppCompatDelegate.getApplicationLocales()
                .toLanguageTags()
                .ifEmpty { resources.configuration.locales[0].language }
            val currentLanguage = AppLanguage.fromLanguageTag(activeTag)

            TogetherTheme(darkTheme = effectiveDark) {
                TogetherAppShell(
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { darkThemeOverride = !effectiveDark },
                    currentLanguage = currentLanguage,
                    onSelectLanguage = { language ->
                        AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(language.languageTag),
                        )
                    },
                )
            }
        }
    }
}
