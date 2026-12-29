package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.EnvironmentScene
import com.example.data.SukoonEnvironments
import com.example.data.SukoonPreferences
import com.example.data.SukoonStrings
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PureHighlight
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarmBeige

@Composable
fun EnvironmentsScreen(
    prefs: SukoonPreferences,
    strings: SukoonStrings,
    onSelectEnvironment: (String) -> Unit,
    onToggleEffects: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = prefs.language == AppLanguage.ARABIC
    val haptics = LocalHapticFeedback.current
    val glass = LocalLiquidGlass.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.environmentsTitle,
                        fontFamily = AmiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 31.sp,
                        color = SoftIvory,
                    )
                    Text(
                        text = strings.environmentsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBeige.copy(alpha = 0.82f),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        cornerRadius = 24.dp,
                        elevation = 14.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SoftGold,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = strings.ambientEffectsToggle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SoftIvory,
                                )
                            }
                            Switch(
                                checked = prefs.ambientEffectsEnabled,
                                onCheckedChange = onToggleEffects,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MidnightBlack,
                                    checkedTrackColor = ChampagneGold,
                                    uncheckedThumbColor = SoftIvory,
                                    uncheckedTrackColor = glass.rimMid.copy(alpha = 0.25f),
                                    uncheckedBorderColor = PureHighlight.copy(alpha = 0.22f),
                                ),
                                modifier = Modifier.testTag("toggle_ambient_effects"),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            items(SukoonEnvironments.all, key = { it.id }) { scene ->
                val selected = scene.id == prefs.selectedEnvironmentId
                EnvironmentCard(
                    scene = scene,
                    isArabic = isArabic,
                    activeBadge = strings.activeBadge,
                    selected = selected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectEnvironment(scene.id)
                    },
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}

@Composable
private fun EnvironmentCard(
    scene: EnvironmentScene,
    isArabic: Boolean,
    activeBadge: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val glass = LocalLiquidGlass.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(scene.imageRes)
    } else {
        null
    }
    val shape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f)
            .shadow(
                elevation = if (selected) 20.dp else 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.5f),
                spotColor = if (selected) ChampagneGold.copy(alpha = 0.38f) else Color.Black.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(MidnightBlack)
            .clickable(role = Role.Button, onClick = onClick)
            .drawWithContent {
                drawContent()
                val r = 26.dp.toPx()
                val stroke = if (selected) 2.dp.toPx() else 1.dp.toPx()
                // Crisp directional Liquid Glass edge highlight over full-bleed photo
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to if (selected) SoftGold else PureHighlight.copy(alpha = 0.48f),
                            0.45f to if (selected) ChampagneGold.copy(alpha = 0.5f) else PureHighlight.copy(alpha = 0.14f),
                            1.0f to if (selected) glass.accentSecondary.copy(alpha = 0.72f) else PureHighlight.copy(alpha = 0.24f),
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = stroke),
                )
            }
            .testTag("env_card_${scene.id}"),
    ) {
        AsyncImage(
            model = scene.imageRes,
            contentDescription = if (isArabic) scene.titleAr else scene.titleEn,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(SoftGold, ChampagneGold)))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = activeBadge,
                        tint = MidnightBlack,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = activeBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MidnightBlack,
                    )
                }
            }
        }

        // Floating Liquid Glass caption bar inside bottom of photo card
        LiquidGlassSurface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(18.dp),
            cornerRadius = 18.dp,
            strong = selected,
            accentGlow = selected,
            elevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp, vertical = 9.dp),
            ) {
                Text(
                    text = if (isArabic) scene.titleAr else scene.titleEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) SoftGold else SoftIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isArabic) scene.subtitleAr else scene.subtitleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmBeige.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
