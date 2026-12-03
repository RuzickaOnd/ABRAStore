package eu.demo.abrastore.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import eu.demo.abrastore.core.designsystem.theme.ConfettiPalette
import eu.demo.abrastore.core.designsystem.theme.EasterEggBackground
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Endless falling confetti drawn on a single [Canvas].
 * Only the draw phase reads the animation clock, so the effect never recomposes.
 * Purely decorative: it has no semantics.
 */
@Composable
fun Confetti(
    modifier: Modifier = Modifier,
    colors: List<Color> = ConfettiPalette,
    particleCount: Int = DEFAULT_PARTICLE_COUNT,
    seed: Int = 0,
) {
    val particles = remember(colors, particleCount, seed) {
        val random = Random(seed)
        List(particleCount) { ConfettiParticle.random(random, colors) }
    }
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame -> seconds = (frame - start) / NANOS_PER_SECOND }
        }
    }

    Canvas(modifier = modifier) {
        val unit = size.minDimension
        particles.forEach { p ->
            // Normalized vertical position loops so the screen stays full of confetti.
            val travel = 1f + 2 * OVERSCAN
            val y = ((p.startY + p.fallSpeed * seconds) % travel + travel) % travel - OVERSCAN
            val x = p.startX + p.swayAmplitude * sin(p.swayFrequency * seconds + p.phase)
            val center = Offset(x * size.width, y * size.height)
            val width = p.width * unit
            // Cosine "flip" makes the pieces look like they tumble in 3D.
            val height = p.height * unit * (MIN_FLIP + (1 - MIN_FLIP) * abs(cos(p.flipSpeed * seconds + p.phase)))
            rotate(degrees = p.rotation + p.rotationSpeed * seconds, pivot = center) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(center.x - width / 2, center.y - height / 2),
                    size = Size(width, height),
                )
            }
        }
    }
}

private class ConfettiParticle(
    val startX: Float,
    val startY: Float,
    val fallSpeed: Float,
    val swayAmplitude: Float,
    val swayFrequency: Float,
    val phase: Float,
    val rotation: Float,
    val rotationSpeed: Float,
    val flipSpeed: Float,
    val width: Float,
    val height: Float,
    val color: Color,
) {
    companion object {
        fun random(random: Random, colors: List<Color>) = ConfettiParticle(
            startX = random.nextFloat(),
            startY = random.nextFloat() * (1f + 2 * OVERSCAN) - OVERSCAN,
            fallSpeed = random.range(0.12f, 0.3f),
            swayAmplitude = random.range(0.005f, 0.03f),
            swayFrequency = random.range(1f, 3f),
            phase = random.range(0f, 2 * PI.toFloat()),
            rotation = random.range(0f, 360f),
            rotationSpeed = random.range(-180f, 180f),
            flipSpeed = random.range(2f, 6f),
            width = random.range(0.012f, 0.022f),
            height = random.range(0.022f, 0.045f),
            color = colors[random.nextInt(colors.size)],
        )

        private fun Random.range(from: Float, to: Float) = from + nextFloat() * (to - from)
    }
}

private const val DEFAULT_PARTICLE_COUNT = 140
private const val OVERSCAN = 0.1f
private const val MIN_FLIP = 0.15f
private const val NANOS_PER_SECOND = 1_000_000_000f

@Preview
@Composable
private fun ConfettiPreview() {
    Confetti(modifier = Modifier.fillMaxSize().background(EasterEggBackground))
}
