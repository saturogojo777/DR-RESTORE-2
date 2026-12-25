package com.drrestore.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// DR-RESTORE design-system tokens (M3 dark default, mint + lavender accents).
val BackgroundDark = Color(0xFF101511)
val SurfaceContainerDark = Color(0xFF19221C)
val SurfaceHighDark = Color(0xFF232F27)
val SurfaceHighestDark = Color(0xFF2C3A31)
val PrimaryMint = Color(0xFFA7E8C9)
val OnPrimaryDark = Color(0xFF0B3828)
val PrimaryContainerDark = Color(0xFF214633)
val SecondaryLavender = Color(0xFFC7BFFF)
val SecondaryContainerDark = Color(0xFF302944)
val OnSecondaryContainer = Color(0xFFD5C9FF)
val OnSurfaceMain = Color(0xFFE5EDE7)
val OnSurfaceMuted = Color(0xFFA8B7AC)
val OutlineSoft = Color(0xFF45564B)
val WarningAmber = Color(0xFFFFD18B)
val WarningContainer = Color(0xFF3B301E)
val ErrorSoft = Color(0xFFFFB4AB)
val ErrorContainerDark = Color(0xFF3E2424)

private val DrColorScheme = darkColorScheme(
    primary = PrimaryMint,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnSurfaceMain,
    secondary = SecondaryLavender,
    onSecondary = Color(0xFF30264E),
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = WarningAmber,
    onTertiary = Color(0xFF3B301E),
    background = BackgroundDark,
    onBackground = OnSurfaceMain,
    surface = BackgroundDark,
    onSurface = OnSurfaceMain,
    surfaceVariant = SurfaceHighDark,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceHighDark,
    surfaceContainerHighest = SurfaceHighestDark,
    outline = OutlineSoft,
    outlineVariant = OutlineSoft,
    error = ErrorSoft,
    onError = Color(0xFF3E2424),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorSoft
)

private val DrTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

private val DrShapes = Shapes(
    extraSmall = RoundedCornerShapeCompat(6.dp),
    small = RoundedCornerShapeCompat(8.dp),
    medium = RoundedCornerShapeCompat(16.dp),
    large = RoundedCornerShapeCompat(22.dp),
    extraLarge = RoundedCornerShapeCompat(28.dp)
)

private fun RoundedCornerShapeCompat(dp: androidx.compose.ui.unit.Dp) =
    androidx.compose.foundation.shape.RoundedCornerShape(dp)

// Dark is the default even when the device is in light mode.
@Composable
fun DRRestoreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DrColorScheme,
        typography = DrTypography,
        shapes = DrShapes,
        content = content
    )
}
