package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp as lerpFloat

val LocalThemeLightFraction = compositionLocalOf { 0f }

private const val THEME_TRANSITION_DURATION_MS = 550

enum class ThemeMode(val label: String) {
    DARK("Obsidian Dark"),
    LIGHT("Frosted Light"),
    SYSTEM("System Auto")
}

private val PulseDarkColorScheme = darkColorScheme(
    primary = DarkSandPrimary,
    onPrimary = ObsidianBg,
    primaryContainer = DarkSlateContainer,
    onPrimaryContainer = Color.White,
    secondary = DarkTaupeSecondary,
    onSecondary = ObsidianBg,
    secondaryContainer = ObsidianSurfaceVariant,
    onSecondaryContainer = Color.White,
    tertiary = CoralWave,
    onTertiary = Color.White,
    background = ObsidianBg,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianBorder,
    error = ErrorRed,
    onError = Color.White
)

private val PulseLightColorScheme = lightColorScheme(
    primary = MintLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0F7EE),
    onPrimaryContainer = Color(0xFF00382F),
    secondary = UltravioletLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF3B0764),
    tertiary = CoralLightTertiary,
    onTertiary = Color.White,
    background = FrostedBg,
    onBackground = FrostedTextPrimary,
    surface = FrostedSurface,
    onSurface = FrostedTextPrimary,
    surfaceVariant = FrostedSurfaceVariant,
    onSurfaceVariant = FrostedTextSecondary,
    outline = FrostedBorder,
    error = ErrorRed,
    onError = Color.White
)

val PulseWaveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PulseWaveTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useDynamicSystemColor: Boolean = false,
    albumAccentOverride: Color? = null,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val baseScheme = remember(isDark, useDynamicSystemColor, context) {
        when {
            useDynamicSystemColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            isDark -> PulseDarkColorScheme
            else -> PulseLightColorScheme
        }
    }

    val targetLightFraction = if (isDark) 0f else 1f
    var fromScheme by remember { mutableStateOf(baseScheme) }
    var toScheme by remember { mutableStateOf(baseScheme) }
    var fromLightFraction by remember { mutableFloatStateOf(targetLightFraction) }
    var toLightFraction by remember { mutableFloatStateOf(targetLightFraction) }
    val transitionProgress = remember { Animatable(1f) }

    LaunchedEffect(baseScheme, targetLightFraction) {
        if (baseScheme != toScheme || targetLightFraction != toLightFraction) {
            val currentFraction = transitionProgress.value.coerceIn(0f, 1f)
            fromScheme = if (currentFraction >= 0.999f) {
                toScheme
            } else {
                lerpColorScheme(fromScheme, toScheme, currentFraction)
            }
            fromLightFraction = if (currentFraction >= 0.999f) {
                toLightFraction
            } else {
                lerpFloat(fromLightFraction, toLightFraction, currentFraction)
            }
            toScheme = baseScheme
            toLightFraction = targetLightFraction
            transitionProgress.snapTo(0f)
            transitionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = THEME_TRANSITION_DURATION_MS,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val progress = transitionProgress.value.coerceIn(0f, 1f)
    val animatedScheme = if (progress >= 0.999f) {
        toScheme
    } else {
        lerpColorScheme(fromScheme, toScheme, progress)
    }
    val animatedLightFraction = if (progress >= 0.999f) {
        toLightFraction
    } else {
        lerpFloat(fromLightFraction, toLightFraction, progress)
    }

    val animatedAccent = albumAccentOverride?.let { target ->
        animateColorAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = FastOutSlowInEasing),
            label = "album_accent_anim"
        ).value
    }

    val colorScheme = if (animatedAccent != null) {
        animatedScheme.copy(
            primary = animatedAccent,
            tertiary = animatedScheme.tertiary
        )
    } else {
        animatedScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PulseWaveTypography,
        shapes = PulseWaveShapes
    ) {
        CompositionLocalProvider(
            LocalContentColor provides colorScheme.onBackground,
            LocalThemeLightFraction provides animatedLightFraction
        ) {
            content()
        }
    }
}

private fun lerpColorScheme(
    start: ColorScheme,
    stop: ColorScheme,
    fraction: Float
): ColorScheme {
    val t = fraction.coerceIn(0f, 1f)
    return start.copy(
        primary = lerpColor(start.primary, stop.primary, t),
        onPrimary = lerpColor(start.onPrimary, stop.onPrimary, t),
        primaryContainer = lerpColor(start.primaryContainer, stop.primaryContainer, t),
        onPrimaryContainer = lerpColor(start.onPrimaryContainer, stop.onPrimaryContainer, t),
        inversePrimary = lerpColor(start.inversePrimary, stop.inversePrimary, t),
        secondary = lerpColor(start.secondary, stop.secondary, t),
        onSecondary = lerpColor(start.onSecondary, stop.onSecondary, t),
        secondaryContainer = lerpColor(start.secondaryContainer, stop.secondaryContainer, t),
        onSecondaryContainer = lerpColor(start.onSecondaryContainer, stop.onSecondaryContainer, t),
        tertiary = lerpColor(start.tertiary, stop.tertiary, t),
        onTertiary = lerpColor(start.onTertiary, stop.onTertiary, t),
        tertiaryContainer = lerpColor(start.tertiaryContainer, stop.tertiaryContainer, t),
        onTertiaryContainer = lerpColor(start.onTertiaryContainer, stop.onTertiaryContainer, t),
        background = lerpColor(start.background, stop.background, t),
        onBackground = lerpColor(start.onBackground, stop.onBackground, t),
        surface = lerpColor(start.surface, stop.surface, t),
        onSurface = lerpColor(start.onSurface, stop.onSurface, t),
        surfaceVariant = lerpColor(start.surfaceVariant, stop.surfaceVariant, t),
        onSurfaceVariant = lerpColor(start.onSurfaceVariant, stop.onSurfaceVariant, t),
        surfaceTint = lerpColor(start.surfaceTint, stop.surfaceTint, t),
        inverseSurface = lerpColor(start.inverseSurface, stop.inverseSurface, t),
        inverseOnSurface = lerpColor(start.inverseOnSurface, stop.inverseOnSurface, t),
        error = lerpColor(start.error, stop.error, t),
        onError = lerpColor(start.onError, stop.onError, t),
        errorContainer = lerpColor(start.errorContainer, stop.errorContainer, t),
        onErrorContainer = lerpColor(start.onErrorContainer, stop.onErrorContainer, t),
        outline = lerpColor(start.outline, stop.outline, t),
        outlineVariant = lerpColor(start.outlineVariant, stop.outlineVariant, t),
        scrim = lerpColor(start.scrim, stop.scrim, t),
        surfaceBright = lerpColor(start.surfaceBright, stop.surfaceBright, t),
        surfaceDim = lerpColor(start.surfaceDim, stop.surfaceDim, t),
        surfaceContainer = lerpColor(start.surfaceContainer, stop.surfaceContainer, t),
        surfaceContainerHigh = lerpColor(start.surfaceContainerHigh, stop.surfaceContainerHigh, t),
        surfaceContainerHighest = lerpColor(start.surfaceContainerHighest, stop.surfaceContainerHighest, t),
        surfaceContainerLow = lerpColor(start.surfaceContainerLow, stop.surfaceContainerLow, t),
        surfaceContainerLowest = lerpColor(start.surfaceContainerLowest, stop.surfaceContainerLowest, t)
    )
}
