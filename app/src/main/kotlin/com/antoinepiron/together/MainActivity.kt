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

            TogetherTheme(darkTheme = effectiveDark) {
                TogetherAppShell(
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { darkThemeOverride = !effectiveDark },
                    onToggleLanguage = {
                        val currentTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                        val systemTag = resources.configuration.locales[0].language
                        val isFrench = currentTag.startsWith("fr") || (currentTag.isEmpty() && systemTag == "fr")
                        val nextLocale = if (isFrench) "en" else "fr"
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(nextLocale))
                    },
                )
            }
        }
    }
}
