package com.northfield.saponilab.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightBotanicalScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = SageOnPrimary,
    primaryContainer = SageContainer,
    onPrimaryContainer = SageOnContainer,
    secondary = TerracottaSecondary,
    onSecondary = TerracottaOnSecondary,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaOnContainer,
    tertiary = OliveTertiary,
    onTertiary = OliveOnTertiary,
    tertiaryContainer = OliveTertiaryContainer,
    onTertiaryContainer = OliveOnTertiaryContainer,
    background = LinenBackground,
    onBackground = InkCharcoal,
    surface = LinenBackground,
    onSurface = InkCharcoal,
    surfaceVariant = LinenSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = LinenSurfaceLow,
    surfaceContainer = LinenSurface,
    surfaceContainerHigh = LinenSurfaceHigh,
    outline = OutlineWarm,
    outlineVariant = OutlineHairline,
    error = AlertCrimson,
    onError = AlertOnCrimson,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = AlertOnCrimsonContainer,
)

private val DarkBotanicalScheme = darkColorScheme(
    primary = SagePrimaryDark,
    onPrimary = SageOnPrimaryDark,
    primaryContainer = SageContainerDark,
    onPrimaryContainer = SageOnContainerDark,
    secondary = TerracottaSecondaryDark,
    onSecondary = TerracottaOnSecondaryDark,
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = TerracottaOnContainerDark,
    tertiary = OliveTertiaryDark,
    onTertiary = OliveOnTertiaryDark,
    tertiaryContainer = OliveTertiaryContainerDark,
    onTertiaryContainer = OliveOnTertiaryContainerDark,
    background = WalnutBackground,
    onBackground = ParchmentInk,
    surface = WalnutBackground,
    onSurface = ParchmentInk,
    surfaceVariant = WalnutSurface,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerLow = WalnutSurfaceLow,
    surfaceContainer = WalnutSurface,
    surfaceContainerHigh = WalnutSurfaceHigh,
    outline = OutlineWarmDark,
    outlineVariant = OutlineHairlineDark,
    error = AlertDark,
    onError = AlertOnDark,
    errorContainer = AlertContainerDark,
    onErrorContainer = AlertOnContainerDark,
)

@Composable
fun SaponiLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkBotanicalScheme
        else -> LightBotanicalScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SaponiTypography,
        content = content,
    )
}
