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
    primary = ClinicalTeal,
    onPrimary = OnClinicalTeal,
    primaryContainer = ClinicalTealContainer,
    onPrimaryContainer = OnClinicalTealContainer,
    secondary = SoftMint,
    onSecondary = OnSoftMint,
    secondaryContainer = SoftMintContainer,
    onSecondaryContainer = OnSoftMintContainer,
    tertiary = ClinicalBlueAccent,
    onTertiary = OnClinicalBlueAccent,
    tertiaryContainer = ClinicalBlueContainer,
    onTertiaryContainer = OnClinicalBlueContainer,
    error = StatusUrgent,
    onError = Color.White,
    errorContainer = StatusUrgentContainer,
    onErrorContainer = Color(0xFF410002),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFA),
    surfaceContainer = Color(0xFFEEF4F4),
    surfaceContainerHigh = Color(0xFFE7EFEF),
    surfaceContainerHighest = Color(0xFFDFEAEE)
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
    onError = Color(0xFF690005),
    errorContainer = StatusUrgentContainerDark,
    onErrorContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = Color(0xFF0A1010),
    surfaceContainerLow = Color(0xFF141D1D),
    surfaceContainer = Color(0xFF182222),
    surfaceContainerHigh = Color(0xFF212C2C),
    surfaceContainerHighest = Color(0xFF2B3737)
)

val NurseCareShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
