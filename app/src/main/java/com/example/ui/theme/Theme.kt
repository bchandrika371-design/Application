package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val VrikshaLightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = OnForestPrimary,
    primaryContainer = TenderLeafContainer,
    onPrimaryContainer = OnTenderLeafContainer,
    secondary = TerracottaSecondary,
    onSecondary = OnTerracottaSecondary,
    secondaryContainer = SunlitClayContainer,
    onSecondaryContainer = OnSunlitClayContainer,
    tertiary = MonsoonTealTertiary,
    onTertiary = OnMonsoonTealTertiary,
    tertiaryContainer = RainMistContainer,
    onTertiaryContainer = OnRainMistContainer,
    background = RicePaperBackground,
    onBackground = OnRicePaper,
    surface = RicePaperBackground,
    onSurface = OnRicePaper,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = OnSageSurfaceVariant,
    outline = BotanicalOutline,
    outlineVariant = SoftOutlineVariant,
    error = ErrorCrimson,
    errorContainer = ErrorSoftContainer
)

private val VrikshaDarkColorScheme = darkColorScheme(
    primary = VibrantLeafDark,
    onPrimary = OnVibrantLeafDark,
    primaryContainer = DeepLeafContainerDark,
    onPrimaryContainer = TenderLeafContainer,
    secondary = WarmClayDark,
    onSecondary = OnWarmClayDark,
    secondaryContainer = DeepClayContainerDark,
    onSecondaryContainer = SunlitClayContainer,
    tertiary = RainCyanDark,
    onTertiary = OnRainCyanDark,
    tertiaryContainer = DeepRainContainerDark,
    onTertiaryContainer = RainMistContainer,
    background = DarkCanopyBackground,
    onBackground = DarkOnCanopy,
    surface = DarkCardSurface,
    onSurface = DarkOnCanopy,
    surfaceVariant = DarkSageVariant,
    onSurfaceVariant = DarkOnSageVariant,
    outline = BotanicalOutline,
    outlineVariant = DarkSageVariant
)

val VrikshaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun VrikshaCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> VrikshaDarkColorScheme
        else -> VrikshaLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VrikshaTypography,
        shapes = VrikshaShapes,
        content = content
    )
}
