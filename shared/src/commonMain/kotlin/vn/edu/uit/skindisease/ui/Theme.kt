package vn.edu.uit.skindisease.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val DeepTeal = Color(0xFF0D625D)
val Ink = Color(0xFF18313A)
val SoftMint = Color(0xFFE5F3EF)
val WarmPaper = Color(0xFFF7F9F7)
val WarningAmber = Color(0xFF8B5A12)

/** Shared layout rhythm. Screens should use these values instead of ad-hoc spacing. */
object SkinSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Screen = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp
}

object SkinIconSize {
    val Small = 18.dp
    val Default = 24.dp
    val Large = 28.dp
    val Hero = 32.dp
}

private val SkinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val SkinTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.15).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.35.sp,
    ),
)

private val LightColors = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = SoftMint,
    onPrimaryContainer = Ink,
    secondary = Color(0xFF426B70),
    secondaryContainer = Color(0xFFD8EEE8),
    onSecondaryContainer = DeepTeal,
    tertiary = WarningAmber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEBC2),
    onTertiaryContainer = Color(0xFF3D2B00),
    background = WarmPaper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF0F5F2),
    surfaceContainerHighest = Color(0xFFE8F0EC),
    surfaceVariant = Color(0xFFE9EFED),
    onSurfaceVariant = Color(0xFF52636A),
    outline = Color(0xFF6F8582),
    outlineVariant = Color(0xFFD1DEDA),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DD3C8),
    onPrimary = Color(0xFF073C39),
    primaryContainer = Color(0xFF174D49),
    onPrimaryContainer = Color(0xFFD4F5EE),
    secondary = Color(0xFFA8C9CC),
    secondaryContainer = Color(0xFF255450),
    onSecondaryContainer = Color(0xFFD4F5EE),
    tertiary = Color(0xFFF1BE6B),
    onTertiary = Color(0xFF472F00),
    tertiaryContainer = Color(0xFF624500),
    onTertiaryContainer = Color(0xFFFFDFA1),
    background = Color(0xFF101B1E),
    onBackground = Color(0xFFE2EEEC),
    surface = Color(0xFF1A292D),
    onSurface = Color(0xFFE2EEEC),
    surfaceContainerLowest = Color(0xFF132126),
    surfaceContainerLow = Color(0xFF1A292D),
    surfaceContainer = Color(0xFF1A292D),
    surfaceContainerHigh = Color(0xFF26373B),
    surfaceContainerHighest = Color(0xFF304246),
    surfaceVariant = Color(0xFF304246),
    onSurfaceVariant = Color(0xFFB8C9C7),
    outline = Color(0xFF91ADA8),
    outlineVariant = Color(0xFF415D5A),
    error = Color(0xFFFFB4AB),
)

@Composable
fun SkinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        shapes = SkinShapes,
        typography = SkinTypography,
        content = content,
    )
}
