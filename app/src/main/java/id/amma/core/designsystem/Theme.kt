package id.amma.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.R

val NunitoFont = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_regular, FontWeight.Medium),
    Font(R.font.nunito_bold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito, FontWeight.ExtraBold),
    Font(R.font.nunito, FontWeight.Black),
)
val AmiriFont = FontFamily(Font(R.font.amiri))

val AmmaPrimary = Color(0xFF5B3CC4)
val AmmaPrimaryDark = Color(0xFF4527A0)
val AmmaPrimaryContainer = Color(0xFFECE6FF)
val AmmaOnPrimaryContainer = Color(0xFF2D1674)

val AmmaSuccess = Color(0xFF0F766E)
val AmmaSuccessContainer = Color(0xFFD6F5EC)

val AmmaWarm = Color(0xFFB45309)
val AmmaWarmAccent = Color(0xFFD97706)
val AmmaWarmContainer = Color(0xFFFFF3DC)

val AmmaError = Color(0xFFDC2626)
val AmmaErrorContainer = Color(0xFFFEE2E2)

val AmmaInk = Color(0xFF1E3246)
val AmmaInkSecondary = Color(0xFF52667A)
val AmmaInkMuted = Color(0xFF6B7F93)
val AmmaSurface = Color(0xFFFFFFFF)
val AmmaSurfaceSubtle = Color(0xFFF6F9FD)
val AmmaBackground = Color(0xFFF1F6FC)
val AmmaOutline = Color(0xFFD7E2EE)

val CardShape = RoundedCornerShape(20.dp)
val ButtonShape = RoundedCornerShape(16.dp)
val TileShape = RoundedCornerShape(14.dp)
val PillShape = RoundedCornerShape(50)

val WorldSkyColors = listOf(
    Color(0xFFC8E9F8),
    Color(0xFFFFE5CC),
    Color(0xFFE2E0FB),
    Color(0xFFFFECD1),
    Color(0xFFD3F1DF),
    Color(0xFFD5ECF5),
    Color(0xFFFCE5E2),
    Color(0xFFD2DCF2),
    Color(0xFFCFEEDF),
)

val SurahHeroTints = listOf(
    Color(0xFFC2ECE2), Color(0xFFFFE4BA), Color(0xFFE1D8FF), Color(0xFFFFCBB6),
    Color(0xFFC2EEE3), Color(0xFFE0E2F8), Color(0xFFC5E9FF), Color(0xFFFFE4C2),
    Color(0xFFFCE2BE), Color(0xFFDDDDFF), Color(0xFFCFEFFF), Color(0xFFFFF3C6),
    Color(0xFFE2D2F7), Color(0xFFFFD8E3), Color(0xFFF6E4D2), Color(0xFFC4E9F0),
    Color(0xFFDDF1E8), Color(0xFFC7CEF0), Color(0xFFFDE8C4), Color(0xFFE4D6FB),
    Color(0xFFCBECEB), Color(0xFFFFEDB5), Color(0xFFCFD6F5), Color(0xFFFFF4B8),
    Color(0xFFD9ECD5), Color(0xFFFFD9B0), Color(0xFFFFE4BA), Color(0xFFC8EECE),
    Color(0xFFD0D9F6), Color(0xFFCCCBF1), Color(0xFFCBEAFF), Color(0xFFFCEAC2),
    Color(0xFFDED9FD), Color(0xFFFFDCC0), Color(0xFFFFE2E6), Color(0xFFE1EED5),
    Color(0xFFC4EAFE),
)

private val AmmaColorScheme = lightColorScheme(
    primary = AmmaPrimary,
    onPrimary = Color.White,
    primaryContainer = AmmaPrimaryContainer,
    onPrimaryContainer = AmmaOnPrimaryContainer,
    secondary = AmmaSuccess,
    onSecondary = Color.White,
    secondaryContainer = AmmaSuccessContainer,
    onSecondaryContainer = AmmaSuccess,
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
    onErrorContainer = AmmaError,
)

private val AmmaTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 31.sp,
        color = AmmaInk,
    ),
    headlineSmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 21.sp,
        lineHeight = 28.sp,
        color = AmmaInk,
    ),
    titleLarge = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 27.sp,
        color = AmmaInk,
    ),
    titleMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        color = AmmaInk,
    ),
    titleSmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = AmmaInk,
    ),
    bodyLarge = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = AmmaInk,
    ),
    bodyMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = AmmaInkSecondary,
    ),
    labelLarge = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

@Composable
fun AmmaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AmmaColorScheme,
        typography = AmmaTypography,
        content = content,
    )
}
