package com.mohit.shivarpan.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Divine Premium Blue: पूरे ऐप के रंग, दूरी और गोलाई यहीं तय होते हैं। */
object Dv {
    val Navy = Color(0xFF050B1A)
    val NavyMid = Color(0xFF0A1530)
    val Surface = Color(0xFF0E1B3D)
    val Royal = Color(0xFF2F5BFF)
    val Cyan = Color(0xFF35D6FF)
    val Gold = Color(0xFFD4AF37)
    val TextHi = Color(0xFFF4F7FF)
    val TextLo = Color(0xFFA3B0CC)
    val Danger = Color(0xFFFF7A7A)
    val Ok = Color(0xFF4ADE9A)

    val Radius = 20.dp
    val RadiusSmall = 14.dp
    val Gutter = 16.dp
    val Gap = 12.dp
}

private val scheme = darkColorScheme(
    primary = Dv.Royal,
    onPrimary = Color.White,
    secondary = Dv.Cyan,
    onSecondary = Dv.Navy,
    tertiary = Dv.Gold,
    onTertiary = Dv.Navy,
    background = Dv.Navy,
    onBackground = Dv.TextHi,
    surface = Dv.Surface,
    onSurface = Dv.TextHi,
    surfaceVariant = Dv.NavyMid,
    onSurfaceVariant = Dv.TextLo,
    error = Dv.Danger,
    outline = Color(0x4D35D6FF)
)

// देवनागरी के लिए line-height थोड़ा ज़्यादा रखा है, ताकि मात्राएँ कटें नहीं।
private val typo = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun ShivarpanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typo, content = content)
}
