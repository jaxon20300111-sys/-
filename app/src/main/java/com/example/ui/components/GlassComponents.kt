package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(26.dp),
    strong: Boolean = false,
    goldHighlight: Boolean = false,
    shimmer: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    LiquidGlassSurface(
        modifier = modifier,
        shape = shape,
        cornerRadius = 26.dp,
        strong = strong,
        accentGlow = goldHighlight,
        shimmer = shimmer,
        elevation = if (goldHighlight) 18.dp else 12.dp,
        onClick = onClick,
        content = content,
    )
}

@Composable
fun GlassIconCircle(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = SoftIvory,
    luminous: Boolean = false,
    iconSize: Dp = 20.dp,
) {
    LiquidGlassOrb(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        size = 48.dp,
        iconSize = iconSize,
        tint = tint,
        luminous = luminous,
    )
}

/**
 * Floating iOS 27-inspired Liquid Glass circular timer lens vessel.
 * Features curved optical meniscus refraction, directional rim lighting,
 * 60-tick precision dial marks, emerald-champagne sweeping progress arc,
 * and glowing orbital endpoint drop bead.
 */
@Composable
fun SerenityTimerRing(
    hours: String,
    minutes: String,
    seconds: String,
    progress: Float,
    isRunning: Boolean,
    isCountdown: Boolean,
    statusLabel: String,
    etaLabel: String = "",
    modifier: Modifier = Modifier,
    ringSize: Dp = 284.dp,
) {
    val glass = LocalLiquidGlass.current
    val reducedMotion = LocalReducedMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 360, easing = LinearEasing),
        label = "ring_progress",
    )

    val pulseTransition = rememberInfiniteTransition(label = "ring_pulse")
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = if (reducedMotion) 0.14f else 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "halo_alpha",
    )

    Box(
        modifier = modifier
            .size(ringSize)
            .shadow(
                elevation = 28.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = if (isRunning) glass.accent.copy(alpha = 0.36f) else Color.Black.copy(alpha = 0.6f),
            )
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        glass.baseFillTop.copy(alpha = 0.58f),
                        glass.baseFillBottom.copy(alpha = 0.72f),
                    ),
                    start = Offset.Zero,
                    end = Offset(700f, 900f),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f
            val strokePx = 4.5.dp.toPx()
            val inset = 24.dp.toPx()
            val ringRadius = outerRadius - inset
            val arcSize = Size(ringRadius * 2f, ringRadius * 2f)
            val topLeft = Offset(center.x - ringRadius, center.y - ringRadius)

            // Upper curved optical glass meniscus reflection
            drawCircle(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to PureHighlight.copy(alpha = 0.20f),
                        0.28f to PureHighlight.copy(alpha = 0.05f),
                        0.58f to Color.Transparent,
                        1.0f to glass.accentSecondary.copy(alpha = 0.08f),
                    ),
                ),
                radius = outerRadius,
                center = center,
            )

            // Outer directional Liquid Glass vessel rim highlight
            val vesselStroke = 1.2.dp.toPx()
            drawCircle(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to glass.rimTopLeft,
                        0.36f to glass.rimMid,
                        0.72f to Color.Transparent,
                        1.0f to if (isRunning) glass.accentSecondary.copy(alpha = 0.55f) else glass.rimBottomRight,
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                ),
                radius = outerRadius - vesselStroke / 2f,
                center = center,
                style = Stroke(width = vesselStroke),
            )

            // Inner specular upper arc crescent
            drawArc(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, PureHighlight.copy(alpha = 0.34f), Color.Transparent),
                ),
                startAngle = -142f,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = Offset(6.dp.toPx(), 6.dp.toPx()),
                size = Size(size.width - 12.dp.toPx(), size.height - 12.dp.toPx()),
                style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
            )

            // Precision horology 60-tick dial ring
            val outerTickRadius = ringRadius + 13.dp.toPx()
            for (i in 0 until 60) {
                val isMajor = i % 5 == 0
                val tickLen = if (isMajor) 6.dp.toPx() else 2.8.dp.toPx()
                val angleRad = ((i * 6f) - 90f) * PI.toFloat() / 180f
                val cosA = cos(angleRad)
                val sinA = sin(angleRad)
                val lit = (i / 60f) <= animatedProgress && animatedProgress > 0.005f
                drawLine(
                    color = when {
                        lit -> SoftGold.copy(alpha = if (isMajor) 0.92f else 0.58f)
                        isMajor -> SoftIvory.copy(alpha = 0.30f)
                        else -> SoftIvory.copy(alpha = 0.11f)
                    },
                    start = Offset(
                        center.x + cosA * (outerTickRadius - tickLen),
                        center.y + sinA * (outerTickRadius - tickLen),
                    ),
                    end = Offset(
                        center.x + cosA * outerTickRadius,
                        center.y + sinA * outerTickRadius,
                    ),
                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 0.9.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Inner frosted bevel ring
            drawCircle(
                color = SoftIvory.copy(alpha = 0.09f),
                radius = ringRadius - 12.dp.toPx(),
                center = center,
                style = Stroke(width = 0.9.dp.toPx()),
            )

            // Luminous breathing halo when running
            if (isRunning) {
                drawCircle(
                    color = ChampagneGold.copy(alpha = haloAlpha * 0.65f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 18.dp.toPx()),
                )
            }

            // Track ring
            drawArc(
                color = SoftIvory.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Active progress sweep (emerald → champagne gold → ivory bead)
            val sweep = animatedProgress * 360f
            if (sweep > 0.6f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(glass.accentSecondary, ChampagneGold, SoftGold, glass.accentSecondary),
                        center = center,
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx + 1.2.dp.toPx(), cap = StrokeCap.Round),
                )

                val endAngleRad = (sweep - 90f) * PI.toFloat() / 180f
                val beadCenter = Offset(
                    center.x + cos(endAngleRad) * ringRadius,
                    center.y + sin(endAngleRad) * ringRadius,
                )
                drawCircle(
                    color = ChampagneGold.copy(alpha = 0.42f),
                    radius = 9.dp.toPx(),
                    center = beadCenter,
                )
                drawCircle(
                    color = PureHighlight,
                    radius = 4.dp.toPx(),
                    center = beadCenter,
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (statusLabel.isNotBlank()) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isRunning) SoftGold else WarmBeige.copy(alpha = 0.80f),
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Keep digital clock digits Left-to-Right in both Arabic RTL & English LTR
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (hours != "00") {
                        AnimatedDigitPair(hours, compact = true)
                        TimerColon(compact = true)
                    }
                    AnimatedDigitPair(minutes, compact = hours != "00")
                    TimerColon(compact = hours != "00")
                    AnimatedDigitPair(seconds, compact = hours != "00")
                }
            }

            if (etaLabel.isNotBlank() && isCountdown) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureHighlight.copy(alpha = 0.10f))
                        .border(0.8.dp, glass.rimTopLeft.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = etaLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftIvory.copy(alpha = 0.88f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedDigitPair(value: String, compact: Boolean) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            (fadeIn(tween(190)) + slideInVertically { it / 4 }) togetherWith
                (fadeOut(tween(160)) + slideOutVertically { -it / 4 })
        },
        label = "timer_digit",
    ) { target ->
        Text(
            text = target,
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.ExtraLight,
            fontSize = if (compact) 42.sp else 58.sp,
            letterSpacing = (-1.5).sp,
            color = SoftIvory,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFeatureSettings = "tnum",
            ),
        )
    }
}

@Composable
private fun TimerColon(compact: Boolean) {
    Text(
        text = ":",
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.ExtraLight,
        fontSize = if (compact) 34.sp else 46.sp,
        color = ChampagneGold.copy(alpha = 0.85f),
        modifier = Modifier.padding(horizontal = 2.dp),
    )
}

@Composable
fun EqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = ChampagneGold,
) {
    val reducedMotion = LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "b1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(680), RepeatMode.Reverse),
        label = "b2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(460), RepeatMode.Reverse),
        label = "b3",
    )

    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        val heights = if (isPlaying && !reducedMotion) listOf(bar1, bar2, bar3) else listOf(0.38f, 0.72f, 0.44f)
        heights.forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((16f * fraction).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}
