package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppTab
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory

/**
 * Core iOS 27-inspired Liquid Glass optical surface.
 * Combines:
 * 1) Ambient depth shadow
 * 2) Scene-tinted dual-stop translucent fill gradient
 * 3) Curved upper meniscus refraction sheen
 * 4) Subtle animated specular reflection glide (respects reduced motion)
 * 5) Precision directional hairline gradient border (bright top-left, whispered middle, warm bounce bottom-right)
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    cornerRadius: Dp = 28.dp,
    strong: Boolean = false,
    accentGlow: Boolean = false,
    shimmer: Boolean = false,
    elevation: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val glass = LocalLiquidGlass.current
    val reducedMotion = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.972f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f),
        label = "lg_scale",
    )

    val sheenTransition = rememberInfiniteTransition(label = "lg_sheen")
    val sheenOffset by sheenTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "lg_sheen_pos",
    )

    val fillTop = if (strong) glass.strongFillTop else glass.baseFillTop
    val fillBottom = if (strong) glass.strongFillBottom else glass.baseFillBottom
    val activeGlowAlpha = if (accentGlow) 0.16f else 0f
    val pressHighlight = if (pressed && onClick != null) 0.14f else 0f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.48f),
                spotColor = if (accentGlow) glass.accent.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.56f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(fillTop, fillBottom),
                    start = Offset.Zero,
                    end = Offset(600f, 900f),
                ),
            )
            .drawWithContent {
                val r = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)

                // Soft internal ambient refraction glow when active or pressed
                if (activeGlowAlpha > 0f || pressHighlight > 0f) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glass.accent.copy(alpha = activeGlowAlpha + pressHighlight * 0.6f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.maxDimension * 0.72f,
                        ),
                        cornerRadius = CornerRadius(r, r),
                    )
                }

                // Upper meniscus curved light highlight simulating thick curved glass
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to PureHighlight.copy(alpha = 0.15f + pressHighlight * 0.5f),
                            0.18f to PureHighlight.copy(alpha = 0.04f),
                            0.55f to Color.Transparent,
                            1.0f to glass.accentSecondary.copy(alpha = 0.06f),
                        ),
                    ),
                    cornerRadius = CornerRadius(r, r),
                )

                // Optional slow specular reflection sweep
                if (shimmer && !reducedMotion) {
                    val sx = size.width * sheenOffset
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.44f to Color.Transparent,
                                0.50f to PureHighlight.copy(alpha = 0.09f),
                                0.56f to Color.Transparent,
                                1.0f to Color.Transparent,
                            ),
                            start = Offset(sx - size.width * 0.45f, 0f),
                            end = Offset(sx + size.width * 0.45f, size.height),
                        ),
                        cornerRadius = CornerRadius(r, r),
                    )
                }

                drawContent()

                // Precision directional rim border catching light on top-left & bouncing bottom-right
                val rimStroke = 1.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to if (accentGlow) ChampagneGold.copy(alpha = 0.78f) else glass.rimTopLeft,
                            0.35f to glass.rimMid,
                            0.72f to glass.rimMid.copy(alpha = 0.07f),
                            1.0f to if (accentGlow) glass.accentSecondary.copy(alpha = 0.52f) else glass.rimBottomRight,
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                    topLeft = Offset(rimStroke / 2f, rimStroke / 2f),
                    size = Size(size.width - rimStroke, size.height - rimStroke),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = rimStroke),
                )

                // Inner hair-thin specular top ridge
                drawLine(
                    brush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.25f to PureHighlight.copy(alpha = 0.28f + pressHighlight),
                            0.75f to PureHighlight.copy(alpha = 0.14f),
                            1.0f to Color.Transparent,
                        ),
                    ),
                    start = Offset(r * 0.85f, rimStroke * 1.4f),
                    end = Offset(size.width - r * 0.85f, rimStroke * 1.4f),
                    strokeWidth = 0.8.dp.toPx(),
                )
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        content()
    }
}

/**
 * Circular Liquid Glass tactile orb button (minimum 48.dp touch target enforced).
 */
@Composable
fun LiquidGlassOrb(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 21.dp,
    tint: Color = SoftIvory,
    luminous: Boolean = false,
) {
    val glass = LocalLiquidGlass.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.65f),
        label = "orb_scale",
    )

    Box(
        modifier = modifier
            .size(size.coerceAtLeast(48.dp))
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (luminous) 18.dp else 10.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.45f),
                spotColor = if (luminous) ChampagneGold.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.55f),
            )
            .clip(CircleShape)
            .background(
                if (luminous) {
                    Brush.linearGradient(
                        colors = listOf(SoftGold, ChampagneGold, Color(0xFFC5A262)),
                        start = Offset.Zero,
                        end = Offset(200f, 220f),
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            glass.baseFillTop.copy(alpha = 0.66f),
                            glass.baseFillBottom.copy(alpha = 0.78f),
                        ),
                        start = Offset.Zero,
                        end = Offset(180f, 180f),
                    )
                },
            )
            .drawWithContent {
                // Upper curved specular lens glint
                drawCircle(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to PureHighlight.copy(alpha = if (luminous) 0.42f else 0.24f),
                            0.42f to Color.Transparent,
                        ),
                    ),
                    radius = this.size.minDimension / 2f,
                )
                drawContent()
                val stroke = 1.dp.toPx()
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            if (luminous) PureHighlight.copy(alpha = 0.85f) else glass.rimTopLeft,
                            Color.Transparent,
                            if (luminous) ChampagneGold.copy(alpha = 0.6f) else glass.rimBottomRight,
                        ),
                    ),
                    radius = (this.size.minDimension - stroke) / 2f,
                    style = Stroke(stroke),
                )
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (luminous) MidnightBlack else tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Primary sculpted Liquid Glass champagne capsule button.
 */
@Composable
fun LiquidGlassPrimaryButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 58.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.68f),
        label = "primary_lg_scale",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(height)
            .shadow(
                elevation = 18.dp,
                shape = RoundedCornerShape(height / 2),
                ambientColor = ChampagneGold.copy(alpha = 0.25f),
                spotColor = ChampagneGold.copy(alpha = 0.48f),
            )
            .clip(RoundedCornerShape(height / 2))
            .background(
                Brush.linearGradient(
                    colors = listOf(SoftGold, ChampagneGold, Color(0xFFC29E5E)),
                    start = Offset(0f, 0f),
                    end = Offset(400f, 180f),
                ),
            )
            .drawWithContent {
                val r = this.size.height / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to PureHighlight.copy(alpha = if (pressed) 0.50f else 0.38f),
                            0.45f to Color.Transparent,
                        ),
                    ),
                    cornerRadius = CornerRadius(r, r),
                )
                drawContent()
                val stroke = 1.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            PureHighlight.copy(alpha = 0.85f),
                            PureHighlight.copy(alpha = 0.16f),
                            Color(0xFFA78241).copy(alpha = 0.65f),
                        ),
                    ),
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(this.size.width - stroke, this.size.height - stroke),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(stroke),
                )
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MidnightBlack,
                modifier = Modifier.size(23.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
                color = MidnightBlack,
            )
        }
    }
}

data class LiquidNavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * Floating iOS 27-inspired Liquid Glass bottom navigation capsule with
 * a smoothly sliding luminous glass indicator pill.
 */
@Composable
fun LiquidGlassNavBar(
    items: List<LiquidNavItem>,
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(68.dp),
        shape = RoundedCornerShape(34.dp),
        cornerRadius = 34.dp,
        strong = true,
        shimmer = true,
        elevation = 24.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            val itemWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
                label = "nav_indicator",
            )

            // Sliding luminous liquid glass pill beneath active destination
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                glass.accent.copy(alpha = 0.28f),
                                glass.accentSecondary.copy(alpha = 0.16f),
                            ),
                        ),
                    )
                    .drawWithContent {
                        drawContent()
                        val r = size.height / 2f
                        val s = 0.9.dp.toPx()
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    PureHighlight.copy(alpha = 0.45f),
                                    glass.accent.copy(alpha = 0.35f),
                                    glass.accentSecondary.copy(alpha = 0.25f),
                                ),
                            ),
                            topLeft = Offset(s / 2f, s / 2f),
                            size = Size(size.width - s, size.height - s),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(s),
                        )
                    },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val active = item.tab == selectedTab
                    val tint by animateColorAsState(
                        targetValue = if (active) SoftGold else SoftIvory.copy(alpha = 0.68f),
                        animationSpec = tween(220),
                        label = "nav_tint",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (active) 1.08f else 0.96f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_scale",
                    )
                    val interaction = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(28.dp))
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                            ) { onSelectTab(item.tab) }
                            .testTag("nav_${item.tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (active) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 10.5.sp,
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
