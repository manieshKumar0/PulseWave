package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val LocalThemeLightFraction = compositionLocalOf { 0f }

const val THEME_TRANSITION_DURATION_MS = 280
val ThemeTransitionEasing = CubicBezierEasing(0.20f, 0.74f, 0.30f, 1f)

enum class ThemeMode(val label: String) {
    DARK("Obsidian Dark"),
    LIGHT("Frosted Light"),
    SYSTEM("System Auto")
}

internal val PulseDarkColorScheme = darkColorScheme(
    primary = DarkSandPrimary,
    onPrimary = ObsidianBg,
    primaryContainer = DarkSlateContainer,
    onPrimaryContainer = Color.White,
    inversePrimary = MintLightPrimary,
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
    surfaceTint = DarkSandPrimary,
    inverseSurface = FrostedBg,
    inverseOnSurface = FrostedTextPrimary,
    surfaceBright = DarkSlateContainer,
    surfaceDim = ObsidianBg,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = Color(0xFF282E37),
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianSurface,
    surfaceContainerHighest = DarkSlateContainer,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF4F545B),
    scrim = Color.Black,
    error = ErrorRed,
    onError = Color.White
)

internal val PulseLightColorScheme = lightColorScheme(
    primary = MintLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0F7EE),
    onPrimaryContainer = Color(0xFF00382F),
    inversePrimary = DarkSandPrimary,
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
    surfaceTint = MintLightPrimary,
    inverseSurface = ObsidianBg,
    inverseOnSurface = ObsidianTextPrimary,
    surfaceBright = FrostedSurface,
    surfaceDim = FrostedBorder,
    surfaceContainerLowest = FrostedSurface,
    surfaceContainerLow = FrostedBg,
    surfaceContainer = Color(0xFFF0F4FA),
    surfaceContainerHigh = FrostedSurfaceVariant,
    surfaceContainerHighest = FrostedBorder,
    outline = FrostedBorder,
    outlineVariant = FrostedBorder,
    scrim = Color.Black,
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
    val darkScheme = remember(useDynamicSystemColor, context) {
        if (useDynamicSystemColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            dynamicDarkColorScheme(context)
        } else {
            PulseDarkColorScheme
        }
    }
    val lightScheme = remember(useDynamicSystemColor, context) {
        if (useDynamicSystemColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            dynamicLightColorScheme(context)
        } else {
            PulseLightColorScheme
        }
    }

    val targetLightFraction = if (isDark) 0f else 1f
    val animatedLightFraction = remember { Animatable(targetLightFraction) }

    LaunchedEffect(targetLightFraction) {
        if (animatedLightFraction.targetValue != targetLightFraction) {
            animatedLightFraction.animateTo(
                targetValue = targetLightFraction,
                animationSpec = tween(
                    durationMillis = THEME_TRANSITION_DURATION_MS,
                    easing = ThemeTransitionEasing
                )
            )
        }
    }

    val lightFraction = animatedLightFraction.value.coerceIn(0f, 1f)
    val animatedScheme = when {
        lightFraction <= 0.001f -> darkScheme
        lightFraction >= 0.999f -> lightScheme
        else -> lerpColorScheme(darkScheme, lightScheme, lightFraction)
    }

    val animatedAccent = albumAccentOverride?.let { target ->
        animateColorAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing),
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
            LocalThemeLightFraction provides lightFraction
        ) {
            content()
        }
    }
}

internal fun lerpColorScheme(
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
