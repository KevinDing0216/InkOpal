package eu.kanade.presentation.theme.colorscheme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * High-contrast, paper-like Material colors used by the app-wide e-ink mode.
 *
 * Transparent tonal overlays and saturated accents are intentionally avoided. Only grayscale
 * values are used so text and separators stay crisp on electrophoretic displays.
 */
internal val EinkColorScheme = MonochromeColorScheme.lightScheme.copy(
    primary = Color.Black,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E5E5),
    onPrimaryContainer = Color.Black,
    inversePrimary = Color(0xFFD8D8D8),
    secondary = Color.Black,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8D8D8),
    onSecondaryContainer = Color.Black,
    tertiary = Color.Black,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE7E7E7),
    onTertiaryContainer = Color.Black,
    error = Color.Black,
    onError = Color.White,
    errorContainer = Color(0xFFE5E5E5),
    onErrorContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF383838),
    surfaceTint = Color.White,
    inverseSurface = Color(0xFF1A1A1A),
    inverseOnSurface = Color.White,
    outline = Color(0xFF858585),
    outlineVariant = Color(0xFFCFCFCF),
    scrim = Color.Black,
    surfaceDim = Color.White,
    surfaceBright = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFF2F2F2),
)

internal val EinkShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(6.dp),
)

/**
 * Material components that follow the theme motion scheme animate instantly in e-ink mode.
 * Reader and navigation transitions are handled separately because they use raw Compose
 * animation APIs.
 */
internal object EinkMotionScheme : MotionScheme {
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
}
