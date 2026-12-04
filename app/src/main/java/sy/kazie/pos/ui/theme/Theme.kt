package sy.kazie.pos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

val KazieGreen = Color(0xFF1B5E20)
val KazieGreenDark = Color(0xFF004D08)
val KazieGold = Color(0xFFFFB300)
val KazieGoldDark = Color(0xFFF9A825)
val KazieDeep = Color(0xFF0A2A10)
val KazieSurface = Color(0xFFFFFFFF)
val KazieSurfaceVariant = Color(0xFFF1F8E9)
val KazieError = Color(0xFFB3261E)

// ألوان مساعدة للحفاظ على التوافق مع الشاشات الحالية
val Indigo = KazieDeep
val Plum = KazieGreen
val Magenta = KazieGreen
val Cream = Color(0xFFF7FAF2)

private val Colors = dynamicLightColorScheme(
    primary = KazieGreen,
    onPrimary = Color.White,
    primaryContainer = KazieSurfaceVariant,
    onPrimaryContainer = KazieDeep,
    secondary = KazieGold,
    onSecondary = KazieDeep,
    secondaryContainer = Color(0xFFFFE8B3),
    onSecondaryContainer = KazieDeep,
    tertiary = Color(0xFF33691E),
    onTertiary = Color.White,
    background = Color(0xFFF7FAF2),
    onBackground = KazieDeep,
    surface = KazieSurface,
    onSurface = KazieDeep,
    surfaceVariant = KazieSurfaceVariant,
    onSurfaceVariant = KazieDeep,
    error = KazieError,
    onError = Color.White,
    outline = Color(0xFF81C784),
    inverseSurface = KazieDeep,
    inverseOnSurface = Color.White,
    inversePrimary = KazieGold,
)

private val Type = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        lineHeight = 28.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
    ),
)

@Composable
fun KazieTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = Colors,
            typography = Type,
            content = content,
        )
    }
}
