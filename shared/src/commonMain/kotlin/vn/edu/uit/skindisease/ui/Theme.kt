package vn.edu.uit.skindisease.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Bảng màu trung tính, kiểu ứng dụng y tế: một màu nhấn xanh đậm, nền giấy ấm, ít trang trí. */
val Ink = Color(0xFF1B2328)
private val Navy = Color(0xFF1D5B79)
private val Paper = Color(0xFFF6F6F3)

@Immutable
data class StatusColors(
    val warningContainer: Color,
    val onWarningContainer: Color,
    val warningAccent: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val dangerAccent: Color,
    val successAccent: Color,
)

private val LightStatus = StatusColors(
    warningContainer = Color(0xFFFFF4DD),
    onWarningContainer = Color(0xFF5C3D00),
    warningAccent = Color(0xFFB26B00),
    dangerContainer = Color(0xFFFCEBE9),
    onDangerContainer = Color(0xFF6E1B14),
    dangerAccent = Color(0xFFB42318),
    successAccent = Color(0xFF2E7D4F),
)

private val DarkStatus = StatusColors(
    warningContainer = Color(0xFF3D2E10),
    onWarningContainer = Color(0xFFFFDEA3),
    warningAccent = Color(0xFFF0B44C),
    dangerContainer = Color(0xFF431C18),
    onDangerContainer = Color(0xFFFFDAD5),
    dangerAccent = Color(0xFFFF8A7A),
    successAccent = Color(0xFF7FD3A1),
)

val LocalStatusColors = staticCompositionLocalOf { LightStatus }

/** Nhịp khoảng cách dùng chung. */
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
    val Default = 22.dp
    val Large = 26.dp
    val Hero = 32.dp
}

private val SkinShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

private val SkinTypography = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3EDF2),
    onPrimaryContainer = Color(0xFF0F3447),
    secondary = Color(0xFF55636B),
    secondaryContainer = Color(0xFFE6EAEC),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFFB26B00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF4DD),
    onTertiaryContainer = Color(0xFF5C3D00),
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBFBF9),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF0F1EE),
    surfaceContainerHighest = Color(0xFFE8E9E6),
    surfaceVariant = Color(0xFFECEDEA),
    onSurfaceVariant = Color(0xFF5A6368),
    outline = Color(0xFF8A9296),
    outlineVariant = Color(0xFFE0E2DE),
    error = Color(0xFFB42318),
    errorContainer = Color(0xFFFCEBE9),
    onErrorContainer = Color(0xFF6E1B14),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CCBE3),
    onPrimary = Color(0xFF07344A),
    primaryContainer = Color(0xFF1C4458),
    onPrimaryContainer = Color(0xFFD5E9F3),
    secondary = Color(0xFFB9C4CA),
    secondaryContainer = Color(0xFF353F45),
    onSecondaryContainer = Color(0xFFE1E6E9),
    tertiary = Color(0xFFF0B44C),
    tertiaryContainer = Color(0xFF3D2E10),
    onTertiaryContainer = Color(0xFFFFDEA3),
    background = Color(0xFF121517),
    onBackground = Color(0xFFE3E6E8),
    surface = Color(0xFF1A1E21),
    onSurface = Color(0xFFE3E6E8),
    surfaceContainerLowest = Color(0xFF15191B),
    surfaceContainerLow = Color(0xFF1A1E21),
    surfaceContainer = Color(0xFF1E2326),
    surfaceContainerHigh = Color(0xFF262B2E),
    surfaceContainerHighest = Color(0xFF303538),
    surfaceVariant = Color(0xFF303538),
    onSurfaceVariant = Color(0xFFB9C0C4),
    outline = Color(0xFF899196),
    outlineVariant = Color(0xFF363C40),
    error = Color(0xFFFF8A7A),
    errorContainer = Color(0xFF431C18),
    onErrorContainer = Color(0xFFFFDAD5),
)

@Composable
fun SkinTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalStatusColors provides if (dark) DarkStatus else LightStatus) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            shapes = SkinShapes,
            typography = SkinTypography,
            content = content,
        )
    }
}
