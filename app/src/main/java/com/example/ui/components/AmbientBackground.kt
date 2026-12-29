package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.AmbientEffectType
import com.example.data.EnvironmentScene
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.SoftIvory
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AmbientBackground(
    scene: EnvironmentScene,
    effectsEnabled: Boolean,
    extraScrimAlpha: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val motionTransition = rememberInfiniteTransition(label = "bg_ken_burns")
    val slowZoom by motionTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (effectsEnabled) 1.05f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bg_zoom",
    )

    Box(modifier = modifier.fillMaxSize().background(MidnightBlack)) {
        Crossfade(
            targetState = scene,
            animationSpec = tween(durationMillis = 900),
            label = "scene_crossfade",
        ) { target ->
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(target.imageRes)
            } else {
                null
            }
            AsyncImage(
                model = target.imageRes,
                contentDescription = target.titleEn,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = if (effectsEnabled) slowZoom else 1f
                        scaleY = if (effectsEnabled) slowZoom else 1f
                    },
            )
        }

        // Light, scene-adaptive optical scrim letting rich nature photography breathe
        val scrimBase = (scene.scrimAlpha * 0.80f + extraScrimAlpha + glass.scrimExtra).coerceIn(0.18f, 0.78f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to glass.scrimTint.copy(alpha = (scrimBase + 0.16f).coerceAtMost(0.84f)),
                            0.32f to glass.scrimTint.copy(alpha = scrimBase * 0.42f),
                            0.62f to glass.scrimTint.copy(alpha = (scrimBase + 0.04f).coerceAtMost(0.76f)),
                            1.0f to glass.scrimTint.copy(alpha = (scrimBase + 0.28f).coerceAtMost(0.92f)),
                        ),
                    ),
                ),
        )

        if (effectsEnabled && scene.effect != AmbientEffectType.NONE) {
            SubtleEnvironmentalOverlay(effect = scene.effect)
        }
    }
}

private data class StarSeed(val x: Float, val y: Float, val radius: Float, val phase: Float)
private data class RainSeed(val x: Float, val offset: Float, val length: Float, val speed: Float)

@Composable
private fun SubtleEnvironmentalOverlay(effect: AmbientEffectType) {
    val transition = rememberInfiniteTransition(label = "ambient_motion")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (effect == AmbientEffectType.RAIN) 4200 else 12000,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_tick",
    )

    val stars = remember {
        val rng = Random(101)
        List(30) {
            StarSeed(
                x = rng.nextFloat(),
                y = rng.nextFloat() * 0.62f,
                radius = 1.1f + rng.nextFloat() * 1.9f,
                phase = rng.nextFloat() * 2f * PI.toFloat(),
            )
        }
    }

    val rainDrops = remember {
        val rng = Random(202)
        List(22) {
            RainSeed(
                x = rng.nextFloat(),
                offset = rng.nextFloat(),
                length = 28f + rng.nextFloat() * 52f,
                speed = 0.7f + rng.nextFloat() * 0.8f,
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val angle = progress * 2f * PI.toFloat()

        when (effect) {
            AmbientEffectType.STARS -> {
                stars.forEach { s ->
                    val alpha = (0.12f + 0.28f * (0.5f + 0.5f * sin(angle * 2f + s.phase)))
                    drawCircle(
                        color = SoftIvory.copy(alpha = alpha),
                        radius = s.radius,
                        center = Offset(s.x * w, s.y * h),
                    )
                }
            }
            AmbientEffectType.RAIN -> {
                rainDrops.forEach { d ->
                    val yNorm = ((d.offset + progress * d.speed) % 1.1f) - 0.05f
                    val start = Offset(d.x * w, yNorm * h)
                    val end = Offset(start.x - 4f, start.y + d.length)
                    drawLine(
                        color = SoftIvory.copy(alpha = 0.11f),
                        start = start,
                        end = end,
                        strokeWidth = 1.4f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            AmbientEffectType.MIST -> {
                val shift = sin(angle) * w * 0.12f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SoftIvory.copy(alpha = 0.06f), Color.Transparent),
                        center = Offset(w * 0.35f + shift, h * 0.50f),
                        radius = w * 0.74f,
                    ),
                    radius = w * 0.74f,
                    center = Offset(w * 0.35f + shift, h * 0.50f),
                )
            }
            AmbientEffectType.GLOW -> {
                val pulse = 0.05f + 0.035f * (0.5f + 0.5f * sin(angle))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ChampagneGold.copy(alpha = pulse), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.36f),
                        radius = w * 0.80f,
                    ),
                    radius = w * 0.80f,
                    center = Offset(w * 0.5f, h * 0.36f),
                )
            }
            AmbientEffectType.RIPPLES -> {
                val pulse = (0.5f + 0.5f * sin(angle))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            SoftIvory.copy(alpha = 0.045f * (1f - pulse)),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.5f, h * 0.68f),
                        radius = w * (0.28f + 0.25f * pulse),
                    ),
                    radius = w * (0.28f + 0.25f * pulse),
                    center = Offset(w * 0.5f, h * 0.68f),
                )
            }
            AmbientEffectType.NONE -> Unit
        }
    }
}
