package com.euforia.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EuforiaBg = Color(0xFF07060C)
val EuforiaSurface = Color(0xFF0F0D17)
val EuforiaCard = Color(0xFF15121F)
val EuforiaCardHover = Color(0xFF1C1829)
val EuforiaBrand = Color(0xFFA56BFF)
val EuforiaBrandStrong = Color(0xFF7A2BF8)
val EuforiaAccent = Color(0xFFCA8BF6)
val EuforiaText = Color(0xFFF6F3ED)
val EuforiaMuted = Color(0xFFA8A4B8)
val EuforiaFaint = Color(0xFF77728A)
val EuforiaLine = Color(0x14FFFFFF)
val EuforiaLineStrong = Color(0x24FFFFFF)
val EuforiaDanger = Color(0xFFFF7A7A)
val EuforiaEmerald = Color(0xFF00D294)

private val EuforiaDarkColorScheme = darkColorScheme(
    primary = EuforiaBrand,
    onPrimary = Color.White,
    primaryContainer = EuforiaBrandStrong,
    onPrimaryContainer = Color.White,
    secondary = EuforiaAccent,
    onSecondary = EuforiaBg,
    background = EuforiaBg,
    onBackground = EuforiaText,
    surface = EuforiaSurface,
    onSurface = EuforiaText,
    surfaceVariant = EuforiaCard,
    onSurfaceVariant = EuforiaMuted,
    outline = EuforiaLineStrong,
    error = EuforiaDanger,
    onError = EuforiaBg
)

@Composable
fun EuforiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EuforiaDarkColorScheme,
        content = content
    )
}
