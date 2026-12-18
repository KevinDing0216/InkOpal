package eu.kanade.presentation.reader

import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import eu.kanade.tachiyomi.util.system.readerBackgroundColor

/**
 * Solid, high-contrast colors for the reader chrome in e-ink mode.
 *
 * E-ink panels render transparency and gradients poorly, so the reader UI deliberately sticks to
 * opaque grayscale values that match the chosen page background.
 */
@Immutable
data class ReaderPalette(
    val background: Color,
    val content: Color,
    val secondaryContent: Color,
    val disabledContent: Color,
    val divider: Color,
    val container: Color,
)

@Composable
fun rememberReaderPalette(readerTheme: Int): ReaderPalette {
    val context = LocalContext.current
    val backgroundColor = remember(context, readerTheme) {
        context.readerBackgroundColor(readerTheme)
    }
    return remember(backgroundColor) {
        readerPaletteFor(Color(backgroundColor))
    }
}

fun readerPaletteFor(backgroundColor: Color): ReaderPalette {
    val isLight = backgroundColor.luminance() > 0.5f
    return if (isLight) {
        ReaderPalette(
            background = backgroundColor,
            content = Color.Black,
            secondaryContent = Color(0xFF4A4A4A),
            disabledContent = Color(0xFF9B9B9B),
            divider = Color(0xFFB5B5B5),
            container = Color(0xFFE8E8E8),
        )
    } else {
        ReaderPalette(
            background = backgroundColor,
            content = Color.White,
            secondaryContent = Color(0xFFC4C4C4),
            disabledContent = Color(0xFF6F6F6F),
            divider = Color(0xFF4D4D4D),
            container = Color(0xFF2B2B2B),
        )
    }
}

/**
 * Applies a monochrome Material color scheme to every reader overlay (menus, dialogs and
 * settings) while e-ink mode is enabled.
 */
@Composable
fun ReaderPaletteTheme(
    palette: ReaderPalette,
    content: @Composable () -> Unit,
) {
    val base = MaterialTheme.colorScheme
    val colorScheme = remember(base, palette) {
        base.copy(
            primary = palette.content,
            onPrimary = palette.background,
            primaryContainer = palette.container,
            onPrimaryContainer = palette.content,
            inversePrimary = palette.secondaryContent,
            secondary = palette.content,
            onSecondary = palette.background,
            secondaryContainer = palette.container,
            onSecondaryContainer = palette.content,
            tertiary = palette.content,
            onTertiary = palette.background,
            tertiaryContainer = palette.container,
            onTertiaryContainer = palette.content,
            background = palette.background,
            onBackground = palette.content,
            surface = palette.background,
            onSurface = palette.content,
            surfaceVariant = palette.background,
            onSurfaceVariant = palette.secondaryContent,
            surfaceTint = palette.background,
            inverseSurface = palette.content,
            inverseOnSurface = palette.background,
            error = palette.content,
            onError = palette.background,
            errorContainer = palette.container,
            onErrorContainer = palette.content,
            outline = palette.secondaryContent,
            outlineVariant = palette.divider,
            surfaceBright = palette.background,
            surfaceDim = palette.background,
            surfaceContainer = palette.background,
            surfaceContainerHigh = palette.background,
            surfaceContainerHighest = palette.background,
            surfaceContainerLow = palette.background,
            surfaceContainerLowest = palette.background,
        )
    }

    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(
            LocalRippleConfiguration provides null,
        ) {
            content()
        }
    }
}
