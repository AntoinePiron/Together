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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import com.antoinepiron.together.core.designsystem.TogetherTheme
import com.antoinepiron.together.core.i18n.AppLanguage
import com.antoinepiron.together.navigation.TogetherAppShell
import java.util.Locale
import android.graphics.Color as AndroidColor

private val DefaultDarkScrim = AndroidColor.argb(0x80, 0x1b, 0x1b, 0x1b)

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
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
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, DefaultDarkScrim)
                    },
                    navigationBarStyle = if (effectiveDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, DefaultDarkScrim)
                    },
                )
                onDispose {}
            }

            val configuration = LocalConfiguration.current
            val appLocales = AppCompatDelegate.getApplicationLocales()
            val isSystemLanguage = appLocales.isEmpty
            val activeTag = appLocales.toLanguageTags()
                .ifEmpty {
                    (ConfigurationCompat.getLocales(configuration)[0] ?: Locale.getDefault()).toLanguageTag()
                }
            val currentLanguage = AppLanguage.fromLanguageTag(activeTag)

            TogetherTheme(darkTheme = effectiveDark) {
                TogetherAppShell(
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { darkThemeOverride = !effectiveDark },
                    currentLanguage = currentLanguage,
                    isSystemLanguage = isSystemLanguage,
                    onSelectLanguage = { language ->
                        val locales = if (language == null) {
                            LocaleListCompat.getEmptyLocaleList()
                        } else {
                            LocaleListCompat.forLanguageTags(language.languageTag)
                        }
                        AppCompatDelegate.setApplicationLocales(locales)
                    },
                )
            }
        }
    }
}
