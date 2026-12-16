package id.amma.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AmmaColorScheme = lightColorScheme(
    primary = AmmaPrimary,
    onPrimary = Color.White,
    primaryContainer = AmmaPrimaryContainer,
    onPrimaryContainer = AmmaOnPrimaryContainer,
    secondary = AmmaSuccess,
    onSecondary = Color.White,
    secondaryContainer = AmmaSuccessContainer,
    onSecondaryContainer = AmmaSuccessDark,
    background = AmmaBackground,
    onBackground = AmmaInk,
    surface = AmmaSurface,
    onSurface = AmmaInk,
    surfaceVariant = AmmaSurfaceSubtle,
    onSurfaceVariant = AmmaInkSecondary,
    outline = AmmaOutline,
    error = AmmaError,
    onError = Color.White,
    errorContainer = AmmaErrorContainer,
    onErrorContainer = AmmaErrorDark,
)

@Composable
fun AmmaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AmmaColorScheme,
        typography = AmmaTypography,
        content = content,
    )
}
