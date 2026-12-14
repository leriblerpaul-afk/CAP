package cap.finance

import android.provider.Settings
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Charte CAP : bleu nuit, lagon, turquoise, sable, blanc cassé. */
object Ink {
    val Night = Color(0xFF0B2336)
    val NightDeep = Color(0xFF071826)
    val Lagoon = Color(0xFF219E90)
    val Turquoise = Color(0xFF52D6BA)
    val Sand = Color(0xFFE9C686)
    val Paper = Color(0xFFF5F7FA)
    val Coral = Color(0xFFFF7A66)
    val CoralDark = Color(0xFFC2412D)
}

@Immutable
data class Extra(
    val positive: Color,
    val negative: Color,
    val warning: Color,
    val muted: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val track: Color,
    val motion: Boolean,
)

val LocalExtra = staticCompositionLocalOf {
    Extra(Ink.Lagoon, Ink.CoralDark, Ink.Sand, Color.Gray, Ink.Night, Ink.Lagoon, Color.LightGray, true)
}

private val Light: ColorScheme = lightColorScheme(
    primary = Ink.Lagoon,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3F5EC),
    onPrimaryContainer = Color(0xFF00382F),
    secondary = Color(0xFF9A7428),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBEFD5),
    onSecondaryContainer = Color(0xFF3B2A06),
    tertiary = Ink.Night,
    background = Ink.Paper,
    onBackground = Ink.Night,
    surface = Ink.Paper,
    onSurface = Ink.Night,
    surfaceVariant = Color(0xFFE6ECF1),
    onSurfaceVariant = Color(0xFF52657A),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEEF2F6),
    surfaceContainerHighest = Color(0xFFE6ECF1),
    outline = Color(0xFFB5C2CF),
    outlineVariant = Color(0xFFDCE3EA),
    error = Ink.CoralDark,
)

private val Dark: ColorScheme = darkColorScheme(
    primary = Ink.Turquoise,
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF125B53),
    onPrimaryContainer = Color(0xFFC9F7EC),
    secondary = Ink.Sand,
    onSecondary = Color(0xFF3B2A06),
    secondaryContainer = Color(0xFF4A3B1B),
    onSecondaryContainer = Color(0xFFFBEFD5),
    tertiary = Ink.Paper,
    background = Ink.NightDeep,
    onBackground = Ink.Paper,
    surface = Ink.NightDeep,
    onSurface = Ink.Paper,
    surfaceVariant = Color(0xFF173246),
    onSurfaceVariant = Color(0xFF9DB2C4),
    surfaceContainerLowest = Color(0xFF0B2336),
    surfaceContainerLow = Color(0xFF0E2A40),
    surfaceContainer = Color(0xFF0F2C42),
    surfaceContainerHigh = Color(0xFF15354D),
    surfaceContainerHighest = Color(0xFF1B3D57),
    outline = Color(0xFF3C5A72),
    outlineVariant = Color(0xFF1F3F57),
    error = Ink.Coral,
)

private val Type = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 38.sp, letterSpacing = (-1).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 23.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 13.sp),
)

private val Corners = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun CapTheme(dark: Boolean, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val motion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val extra = if (dark) Extra(
        positive = Color(0xFF5FE3C4), negative = Ink.Coral, warning = Ink.Sand, muted = Color(0xFF8AA2B6),
        heroStart = Color(0xFF0F3550), heroEnd = Color(0xFF167A70), track = Color(0xFF1D3D55), motion = motion,
    ) else Extra(
        positive = Color(0xFF128270), negative = Ink.CoralDark, warning = Color(0xFFB7811F), muted = Color(0xFF6A7D90),
        heroStart = Ink.Night, heroEnd = Ink.Lagoon, track = Color(0xFFE3EAF0), motion = motion,
    )
    CompositionLocalProvider(LocalExtra provides extra) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, typography = Type, shapes = Corners, content = content)
    }
}
