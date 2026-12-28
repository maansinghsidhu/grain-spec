package com.northfield.grainspec.ui.theme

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val GrainSpecLightColorScheme = lightColorScheme(
    primary = CherryPrimary,
    onPrimary = Color.White,
    primaryContainer = CherryPrimaryContainer,
    onPrimaryContainer = CherryOnPrimaryContainer,
    secondary = CambiumSecondary,
    onSecondary = Color.White,
    secondaryContainer = CambiumSecondaryContainer,
    onSecondaryContainer = CambiumOnSecondaryContainer,
    tertiary = BrassTertiary,
    onTertiary = Color.White,
    tertiaryContainer = BrassTertiaryContainer,
    onTertiaryContainer = BrassOnTertiaryContainer,
    background = BirchSurface,
    onBackground = WalnutInk,
    surface = BirchSurface,
    onSurface = WalnutInk,
    surfaceVariant = BirchSurfaceContainer,
    onSurfaceVariant = BarkMuted,
    surfaceContainerLow = BirchSurfaceContainerLow,
    surfaceContainer = BirchSurfaceContainer,
    surfaceContainerHigh = BirchSurfaceContainerHigh,
    outline = HairlineTan,
    error = GrainAlertError,
    onError = Color.White,
    errorContainer = GrainAlertErrorContainer,
    onErrorContainer = GrainAlertOnErrorContainer,
)

private val GrainSpecDarkColorScheme = darkColorScheme(
    primary = AmberShellacPrimary,
    onPrimary = AmberOnPrimary,
    primaryContainer = AmberPrimaryContainer,
    onPrimaryContainer = AmberOnPrimaryContainer,
    secondary = LichenSecondary,
    onSecondary = LichenOnSecondary,
    secondaryContainer = LichenSecondaryContainer,
    onSecondaryContainer = LichenOnSecondaryContainer,
    tertiary = PolishedBrassTertiary,
    onTertiary = PolishedBrassOnTertiary,
    tertiaryContainer = PolishedBrassContainer,
    onTertiaryContainer = PolishedBrassOnContainer,
    background = EbonySurface,
    onBackground = MapleInk,
    surface = EbonySurface,
    onSurface = MapleInk,
    surfaceVariant = EbonySurfaceContainer,
    onSurfaceVariant = AshMuted,
    surfaceContainerLow = EbonySurfaceContainerLow,
    surfaceContainer = EbonySurfaceContainer,
    surfaceContainerHigh = EbonySurfaceContainerHigh,
    outline = EbonyOutline,
    error = DarkAlertError,
    onError = DarkAlertOnError,
    errorContainer = DarkAlertErrorContainer,
    onErrorContainer = DarkAlertOnErrorContainer,
)

private val GrainSpecShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun GrainSpecTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> GrainSpecDarkColorScheme
        else -> GrainSpecLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GrainSpecTypography,
        shapes = GrainSpecShapes,
        content = content,
    )
}
