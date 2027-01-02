package com.antoinepiron.together.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class TogetherExtendedColors(
    val navBarContainer: Color,
    val activeNavPill: Color,
    val hairlineBorder: Color,
    val member1: Color,
    val onMember1: Color,
    val member1Soft: Color,
    val member2: Color,
    val onMember2: Color,
    val member2Soft: Color,
    val household: Color,
    val onHousehold: Color,
    val householdSoft: Color,
)

private val LightExtendedColors = TogetherExtendedColors(
    navBarContainer = NavBarLight,
    activeNavPill = ActivePillLight,
    hairlineBorder = CreamBorder,
    member1 = Member1Light,
    onMember1 = Color.White,
    member1Soft = Member1SoftLight,
    member2 = Member2Light,
    onMember2 = Color.White,
    member2Soft = Member2SoftLight,
    household = HouseholdLight,
    onHousehold = Color.White,
    householdSoft = HouseholdSoftLight,
)

private val DarkExtendedColors = TogetherExtendedColors(
    navBarContainer = NavBarDark,
    activeNavPill = ActivePillDark,
    hairlineBorder = EspressoBorder,
    member1 = Member1Dark,
    onMember1 = OnMember1Dark,
    member1Soft = Member1SoftDark,
    member2 = Member2Dark,
    onMember2 = OnMember2Dark,
    member2Soft = Member2SoftDark,
    household = HouseholdDark,
    onHousehold = OnHouseholdDark,
    householdSoft = HouseholdSoftDark,
)

val LocalTogetherColors = staticCompositionLocalOf { LightExtendedColors }

private val TogetherLightColorScheme = lightColorScheme(
    primary = TerracottaLight,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = TerracottaOnContainerLight,
    secondary = SageLight,
    onSecondary = Color.White,
    secondaryContainer = SageContainerLight,
    onSecondaryContainer = SageOnContainerLight,
    tertiary = OchreLight,
    onTertiary = OchreOnTertiaryLight,
    tertiaryContainer = OchreContainerLight,
    onTertiaryContainer = OchreOnContainerLight,
    background = CreamBackground,
    onBackground = CreamInk,
    surface = CreamSurface,
    onSurface = CreamInk,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = CreamInkMuted,
    surfaceContainerLowest = CreamSurfaceContainerLowest,
    surfaceContainerLow = CreamSurfaceContainerLow,
    surfaceContainer = CreamSurfaceContainer,
    surfaceContainerHigh = CreamSurfaceContainerHigh,
    surfaceContainerHighest = CreamSurfaceContainerHighest,
    outline = CreamOutline,
    outlineVariant = CreamBorder,
)

private val TogetherDarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = TerracottaOnPrimaryDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = TerracottaOnContainerDark,
    secondary = SageDark,
    onSecondary = SageOnSecondaryDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = SageOnContainerDark,
    tertiary = OchreDark,
    onTertiary = OchreOnTertiaryDark,
    tertiaryContainer = OchreContainerDark,
    onTertiaryContainer = OchreOnContainerDark,
    background = EspressoBackground,
    onBackground = EspressoInk,
    surface = EspressoSurface,
    onSurface = EspressoInk,
    surfaceVariant = EspressoSurfaceVariant,
    onSurfaceVariant = EspressoInkMuted,
    surfaceContainerLowest = EspressoSurfaceContainerLowest,
    surfaceContainerLow = EspressoSurfaceContainerLow,
    surfaceContainer = EspressoSurfaceContainer,
    surfaceContainerHigh = EspressoSurfaceContainerHigh,
    surfaceContainerHighest = EspressoSurfaceContainerHighest,
    outline = EspressoOutline,
    outlineVariant = EspressoBorder,
)

@Composable
fun TogetherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TogetherDarkColorScheme else TogetherLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalTogetherColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TogetherTypography,
            shapes = TogetherShapes,
            content = content,
        )
    }
}

object TogetherThemeTokens {
    val colors: TogetherExtendedColors
        @Composable get() = LocalTogetherColors.current
}
