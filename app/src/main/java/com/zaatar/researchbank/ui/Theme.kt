package com.zaatar.researchbank.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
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
import com.zaatar.researchbank.R

val Forest = Color(0xFF082B23)
val ForestDeep = Color(0xFF041B16)
val ForestLight = Color(0xFF174B3B)
val Emerald = Color(0xFF1D6B52)
val Gold = Color(0xFFD9B96A)
val GoldSoft = Color(0xFFF2DDA9)
val GoldDeep = Color(0xFF9A7438)
val Ivory = Color(0xFFF9F4EA)
val Parchment = Color(0xFFF1E8D7)
val SurfaceWarm = Color(0xFFFFFCF5)
val Ink = Color(0xFF15261F)
val MutedInk = Color(0xFF687A70)
val Hairline = Color(0xFFE3D8C4)
val Positive = Color(0xFF1F7A5C)
val Negative = Color(0xFF9B4C42)
val ErrorRed = Color(0xFFB3483F)

val ZaatarFont = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

private val ZaatarColors = lightColorScheme(
    primary = Emerald,
    onPrimary = Ivory,
    secondary = GoldDeep,
    onSecondary = Ivory,
    background = Ivory,
    onBackground = Ink,
    surface = SurfaceWarm,
    onSurface = Ink,
    surfaceVariant = Parchment,
    onSurfaceVariant = MutedInk,
    outline = Hairline,
    error = ErrorRed
)

private val ZaatarType = Typography(
    displayLarge = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 56.sp,
        letterSpacing = (-0.4).sp
    ),
    displayMedium = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 46.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 25.sp,
        lineHeight = 35.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    labelMedium = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = ZaatarFont,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.6.sp
    )
)

val ZaatarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun ZaatarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ZaatarColors,
        typography = ZaatarType,
        shapes = ZaatarShapes,
        content = content
    )
}
