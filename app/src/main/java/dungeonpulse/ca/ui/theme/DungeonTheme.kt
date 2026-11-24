package dungeonpulse.ca.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Gothic-tech color tokens matching `docs/DESIGN.md`. */
object DungeonColors {
    val ObsidianVault = Color(0xFF0D1117)
    val DampSlate = Color(0xFF17202A)
    val CarvedBasalt = Color(0xFF243140)
    val WeatheredAsh = Color(0xFF3B4B5E)
    val RuneCyan = Color(0xFF38E8D6)
    val DeepTeal = Color(0xFF165E63)
    val AgedBronze = Color(0xFFB98B4C)
    val TorchAmber = Color(0xFFF2A65A)
    val CrimsonThreat = Color(0xFFE04F5F)
    val ParchmentInk = Color(0xFFE6EEF2)
    val MutedStone = Color(0xFF91A4B5)
}

val DungeonColorScheme = darkColorScheme(
    primary = DungeonColors.RuneCyan,
    onPrimary = DungeonColors.ObsidianVault,
    primaryContainer = DungeonColors.DeepTeal,
    onPrimaryContainer = DungeonColors.ParchmentInk,
    secondary = DungeonColors.AgedBronze,
    onSecondary = DungeonColors.ObsidianVault,
    tertiary = DungeonColors.TorchAmber,
    onTertiary = DungeonColors.ObsidianVault,
    background = DungeonColors.ObsidianVault,
    onBackground = DungeonColors.ParchmentInk,
    surface = DungeonColors.DampSlate,
    onSurface = DungeonColors.ParchmentInk,
    surfaceVariant = DungeonColors.CarvedBasalt,
    onSurfaceVariant = DungeonColors.MutedStone,
    outline = DungeonColors.WeatheredAsh,
    error = DungeonColors.CrimsonThreat,
    onError = DungeonColors.ObsidianVault,
)

val DungeonTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        letterSpacing = 2.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        letterSpacing = 1.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.6.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 1.2.sp,
    ),
)

@Composable
fun DungeonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DungeonColorScheme,
        typography = DungeonTypography,
        content = content,
    )
}
