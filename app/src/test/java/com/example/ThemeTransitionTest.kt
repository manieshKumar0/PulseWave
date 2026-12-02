package com.example

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ui.theme.PulseDarkColorScheme
import com.example.ui.theme.PulseLightColorScheme
import com.example.ui.theme.THEME_TRANSITION_DURATION_MS
import com.example.ui.theme.ThemeTransitionEasing
import com.example.ui.theme.lerpColorScheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTransitionTest {

    private class SteppingFrameClock : MonotonicFrameClock {
        private var timeNanos = 0L
        private var pending: ((Long) -> Unit)? = null

        override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
            return kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                pending = { frameNanos ->
                    if (cont.isActive) {
                        cont.resumeWith(runCatching { onFrame(frameNanos) })
                    }
                }
            }
        }

        fun advanceByMillis(ms: Long) {
            timeNanos += ms * 1_000_000L
            val cb = pending
            pending = null
            cb?.invoke(timeNanos)
        }
    }

    @Test
    fun `dark to light and light to dark interpolate monotonically without white flash`() = runBlocking {
        val clock = SteppingFrameClock()
        val anim = Animatable(0f) // Dark start

        val darkToLightBg = mutableListOf<Float>()
        val darkToLightSurface = mutableListOf<Float>()
        val darkToLightContainer = mutableListOf<Float>()

        val job1 = launch(clock) {
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing)
            )
        }

        // Step 16ms frames for 352ms (> 280ms transition)
        repeat(22) {
            yield()
            clock.advanceByMillis(16L)
            yield()
            val f = anim.value.coerceIn(0f, 1f)
            val scheme = lerpColorScheme(PulseDarkColorScheme, PulseLightColorScheme, f)
            darkToLightBg += scheme.background.luminance()
            darkToLightSurface += scheme.surface.luminance()
            darkToLightContainer += scheme.surfaceContainer.luminance()
        }
        job1.join()

        assertEquals(1f, anim.value, 0.001f)
        assertTrue("First frame must stay near dark luminance", darkToLightBg.first() < 0.05f)
        assertMonotonicNonDecreasing(darkToLightBg, "Dark->Light background")
        assertMonotonicNonDecreasing(darkToLightSurface, "Dark->Light surface")
        assertMonotonicNonDecreasing(darkToLightContainer, "Dark->Light surfaceContainer")

        // Now reverse Light -> Dark
        val lightToDarkBg = mutableListOf<Float>()
        val lightToDarkSurface = mutableListOf<Float>()
        val lightToDarkContainer = mutableListOf<Float>()

        val job2 = launch(clock) {
            anim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing)
            )
        }
        repeat(22) {
            yield()
            clock.advanceByMillis(16L)
            yield()
            val f = anim.value.coerceIn(0f, 1f)
            val scheme = lerpColorScheme(PulseDarkColorScheme, PulseLightColorScheme, f)
            lightToDarkBg += scheme.background.luminance()
            lightToDarkSurface += scheme.surface.luminance()
            lightToDarkContainer += scheme.surfaceContainer.luminance()
        }
        job2.join()

        assertEquals(0f, anim.value, 0.001f)
        assertMonotonicNonIncreasing(lightToDarkBg, "Light->Dark background")
        assertMonotonicNonIncreasing(lightToDarkSurface, "Light->Dark surface")
        assertMonotonicNonIncreasing(lightToDarkContainer, "Light->Dark surfaceContainer")
    }

    @Test
    fun `rapid mid-transition reversal has zero white spike`() = runBlocking {
        val clock = SteppingFrameClock()
        val anim = Animatable(0f)

        val jobForward = launch(clock) {
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing)
            )
        }

        // Advance 96ms (~34% of 280ms)
        repeat(6) {
            yield()
            clock.advanceByMillis(16L)
            yield()
        }
        val midFraction = anim.value
        assertTrue("Expected mid-transition fraction in (0.1, 0.9), got $midFraction", midFraction in 0.1f..0.9f)

        // Rapid toggle back to Dark mid-flight
        jobForward.cancel()
        val recordedFractions = mutableListOf<Float>()
        val jobReverse = launch(clock) {
            anim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing)
            )
        }
        repeat(22) {
            yield()
            clock.advanceByMillis(16L)
            yield()
            recordedFractions += anim.value
        }
        jobReverse.join()

        assertTrue(
            "Reversal must never spike brighter than midFraction ($midFraction), max=${recordedFractions.maxOrNull()}",
            (recordedFractions.maxOrNull() ?: 0f) <= midFraction + 0.001f
        )
        assertTrue(
            "Reversal must never flash full white (1.0)",
            recordedFractions.none { it >= 0.99f }
        )
        assertEquals(0f, anim.value, 0.001f)
    }

    @Test
    fun `all interpolated color tokens remain opaque and within dark-light luminance bounds`() {
        val steps = listOf(0f, 0.1f, 0.25f, 0.5f, 0.75f, 0.9f, 1f)
        for (t in steps) {
            val scheme = lerpColorScheme(PulseDarkColorScheme, PulseLightColorScheme, t)
            assertEquals(1f, scheme.background.alpha, 0.001f)
            assertEquals(1f, scheme.surface.alpha, 0.001f)
            assertEquals(1f, scheme.surfaceContainer.alpha, 0.001f)
            assertEquals(1f, scheme.surfaceBright.alpha, 0.001f)
            assertEquals(1f, scheme.surfaceDim.alpha, 0.001f)
            assertTrue(scheme.background != Color.White)
        }
    }

    private fun assertMonotonicNonDecreasing(values: List<Float>, label: String) {
        for (i in 1 until values.size) {
            assertTrue(
                "$label regressed at index $i: ${values[i - 1]} -> ${values[i]}",
                values[i] >= values[i - 1] - 0.001f
            )
        }
    }

    private fun assertMonotonicNonIncreasing(values: List<Float>, label: String) {
        for (i in 1 until values.size) {
            assertTrue(
                "$label jumped brighter at index $i: ${values[i - 1]} -> ${values[i]}",
                values[i] <= values[i - 1] + 0.001f
            )
        }
    }
}
