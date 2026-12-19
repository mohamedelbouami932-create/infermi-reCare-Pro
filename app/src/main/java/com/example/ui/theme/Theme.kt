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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val NurseCareLightColorScheme = lightColorScheme(
    primary = ClassicBluePrimary,
    onPrimary = OnClassicBluePrimary,
    primaryContainer = ClassicBlueContainer,
    onPrimaryContainer = OnClassicBlueContainer,
    secondary = NeutralSlateSecondary,
    onSecondary = OnNeutralSlateSecondary,
    secondaryContainer = NeutralSlateContainer,
    onSecondaryContainer = OnNeutralSlateContainer,
    tertiary = MutedAccentTertiary,
    onTertiary = OnMutedAccentTertiary,
    tertiaryContainer = MutedAccentContainer,
    onTertiaryContainer = OnMutedAccentContainer,
    error = StatusUrgent,
    onError = Color.White,
    errorContainer = StatusUrgentContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FAFB),
    surfaceContainer = Color(0xFFF2F4F7),
    surfaceContainerHigh = Color(0xFFECEFF3),
    surfaceContainerHighest = Color(0xFFE4E8EE)
)

private val NurseCareDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = StatusUrgentDark,
    onError = Color(0xFF450A0A),
    errorContainer = StatusUrgentContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = Color(0xFF0E1013),
    surfaceContainerLow = Color(0xFF171A1E),
    surfaceContainer = Color(0xFF1E2228),
    surfaceContainerHigh = Color(0xFF262A31),
    surfaceContainerHighest = Color(0xFF2F343D)
)

val NurseCareShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Immutable
data class ClinicalStatusColors(
    val stable: Color,
    val stableContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val urgent: Color,
    val urgentContainer: Color
)

private val LightClinicalStatusColors = ClinicalStatusColors(
    stable = StatusStable,
    stableContainer = StatusStableContainer,
    warning = StatusWarning,
    warningContainer = StatusWarningContainer,
    urgent = StatusUrgent,
    urgentContainer = StatusUrgentContainer
)

private val DarkClinicalStatusColors = ClinicalStatusColors(
    stable = StatusStableDark,
    stableContainer = StatusStableContainerDark,
    warning = StatusWarningDark,
    warningContainer = StatusWarningContainerDark,
    urgent = StatusUrgentDark,
    urgentContainer = StatusUrgentContainerDark
)

val LocalClinicalStatusColors = staticCompositionLocalOf { LightClinicalStatusColors }

@Composable
fun NurseCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NurseCareDarkColorScheme
        else -> NurseCareLightColorScheme
    }

    val statusColors = if (darkTheme) DarkClinicalStatusColors else LightClinicalStatusColors

    CompositionLocalProvider(LocalClinicalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NurseCareTypography,
            shapes = NurseCareShapes,
            content = content
        )
    }
}
