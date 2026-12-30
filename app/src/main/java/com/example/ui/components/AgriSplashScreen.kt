package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun AgriSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    // Master Animation Progress (0.0 to 1.0 over 1800ms)
    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1800, easing = FastOutSlowInEasing)
        )
        delay(100)
        onFinished()
    }

    // Gentle infinite breathing transition for subtle ambient leaf sway
    val infiniteTransition = rememberInfiniteTransition(label = "splash_breathe")
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe_scale"
    )

    val progress = animProgress.value

    // Color Palette
    val darkBgGrad = listOf(Color(0xFF0B2B16), Color(0xFF123F1F), Color(0xFF081E0F))
    val vibrantEmerald = Color(0xFF00E676)
    val leafGreen = Color(0xFF2E7D32)
    val goldenAmber = Color(0xFFFFD54F)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onFinished() }
            .background(
                Brush.radialGradient(
                    colors = darkBgGrad,
                    center = Offset.Unspecified,
                    radius = 2000f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Soft Central Radial Emerald Backdrop Glow
        val glowAlpha = (progress * 0.5f).coerceAtMost(0.5f)
        Box(
            modifier = Modifier
                .size(260.dp)
                .graphicsLayer {
                    scaleX = breatheScale * (0.6f + progress * 0.4f)
                    scaleY = breatheScale * (0.6f + progress * 0.4f)
                    alpha = glowAlpha
                }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(vibrantEmerald.copy(alpha = 0.45f), Color.Transparent)
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                // ELEGANT ORGANIC DUAL-LEAF SPROUT CANVAS
                Canvas(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            val sway = sin(progress * Math.PI.toFloat() * 2f) * 3f
                            rotationZ = sway
                            scaleX = breatheScale
                            scaleY = breatheScale
                        }
                ) {
                    val cX = size.width / 2f
                    val cY = size.height / 2f

                    // 1. Sprout Origin Glowing Seed Pulse (0.0 to 0.3)
                    if (progress < 0.35f) {
                        val seedProg = (progress / 0.3f).coerceIn(0f, 1f)
                        val r = 6.dp.toPx() + seedProg * 10.dp.toPx()
                        drawCircle(
                            color = goldenAmber.copy(alpha = 1f - seedProg),
                            radius = r * 1.6f,
                            center = Offset(cX, cY + 30.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(goldenAmber, vibrantEmerald),
                                center = Offset(cX, cY + 30.dp.toPx()),
                                radius = r
                            ),
                            radius = r,
                            center = Offset(cX, cY + 30.dp.toPx())
                        )
                    }

                    // 2. Organic Unfurling Dual Leaves (0.15 to 1.0)
                    if (progress >= 0.15f) {
                        val leafProg = FastOutSlowInEasing.transform(((progress - 0.15f) / 0.55f).coerceIn(0f, 1f))
                        
                        val leafHeight = 110.dp.toPx() * leafProg
                        val leafWidth = 65.dp.toPx() * leafProg
                        val baseY = cY + 35.dp.toPx()
                        val topY = baseY - leafHeight

                        // Primary Curved Leaf Blade (Right)
                        val rightLeafPath = Path().apply {
                            moveTo(cX, baseY)
                            cubicTo(
                                cX + leafWidth * 1.1f, baseY - leafHeight * 0.35f,
                                cX + leafWidth * 0.9f, baseY - leafHeight * 0.85f,
                                cX + 10.dp.toPx(), topY
                            )
                            cubicTo(
                                cX - leafWidth * 0.2f, baseY - leafHeight * 0.6f,
                                cX, baseY - leafHeight * 0.2f,
                                cX, baseY
                            )
                            close()
                        }

                        // Secondary Unfurling Leaf Blade (Left)
                        val leftLeafPath = Path().apply {
                            moveTo(cX, baseY)
                            cubicTo(
                                cX - leafWidth * 1.0f, baseY - leafHeight * 0.25f,
                                cX - leafWidth * 0.85f, baseY - leafHeight * 0.70f,
                                cX - 15.dp.toPx(), topY + 15.dp.toPx()
                            )
                            cubicTo(
                                cX + leafWidth * 0.15f, baseY - leafHeight * 0.5f,
                                cX, baseY - leafHeight * 0.15f,
                                cX, baseY
                            )
                            close()
                        }

                        // Fill Left Leaf Body with Gradient
                        drawPath(
                            path = leftLeafPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(vibrantEmerald.copy(alpha = 0.85f), leafGreen.copy(alpha = 0.9f)),
                                startY = baseY,
                                endY = topY
                            )
                        )
                        drawPath(
                            path = leftLeafPath,
                            color = vibrantEmerald.copy(alpha = 0.9f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        // Fill Right Primary Leaf Body with Gradient
                        drawPath(
                            path = rightLeafPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(vibrantEmerald.copy(alpha = 0.95f), Color(0xFF1B5E20)),
                                startY = baseY,
                                endY = topY
                            )
                        )
                        drawPath(
                            path = rightLeafPath,
                            color = goldenAmber.copy(alpha = 0.8f),
                            style = Stroke(width = 1.8.dp.toPx())
                        )

                        // 3. Central Golden-Emerald Vein Lines (0.35 to 1.0)
                        if (progress >= 0.35f) {
                            val veinProg = ((progress - 0.35f) / 0.45f).coerceIn(0f, 1f)

                            val stemPath = Path().apply {
                                moveTo(cX, baseY)
                                cubicTo(
                                    cX + 12.dp.toPx() * veinProg, baseY - leafHeight * 0.5f,
                                    cX + 8.dp.toPx() * veinProg, baseY - leafHeight * 0.8f,
                                    cX + 10.dp.toPx(), topY
                                )
                            }

                            val pm = PathMeasure()
                            pm.setPath(stemPath, false)
                            val partialStem = Path()
                            pm.getSegment(0f, pm.length * veinProg, partialStem, true)

                            drawPath(
                                path = partialStem,
                                brush = Brush.verticalGradient(colors = listOf(goldenAmber, vibrantEmerald)),
                                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                }

                // Smooth Reveal of AgriAI App Icon Emblem at Center (0.55 to 1.0)
                if (progress >= 0.55f) {
                    val iconProg = FastOutSlowInEasing.transform(((progress - 0.55f) / 0.45f).coerceIn(0f, 1f))
                    
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                scaleX = iconProg
                                scaleY = iconProg
                                alpha = iconProg
                            }
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(leafGreen, Color(0xFF103A16))
                                )
                            )
                            .border(
                                2.dp,
                                Brush.linearGradient(
                                    colors = listOf(vibrantEmerald, goldenAmber)
                                ),
                                RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.agri_ai_app_icon_1784915029907),
                            contentDescription = "AgriAI Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BRAND TITLE & TAGLINE (0.65 to 1.0)
            if (progress >= 0.65f) {
                val textProg = FastOutSlowInEasing.transform(((progress - 0.65f) / 0.35f).coerceIn(0f, 1f))
                val textOffsetY = with(density) { 16.dp.toPx() } * (1f - textProg)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = textProg
                        translationY = textOffsetY
                    }
                ) {
                    // App Name
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                style = SpanStyle(
                                    color = Color.White,
                                    fontWeight = FontWeight.Black
                                )
                            ) {
                                append("Agri ")
                            }
                            withStyle(
                                style = SpanStyle(
                                    color = vibrantEmerald,
                                    fontWeight = FontWeight.Black
                                )
                            ) {
                                append("AI")
                            }
                        },
                        fontSize = 38.sp,
                        letterSpacing = (-1).sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Clean Subtitle Badge
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(
                                1.dp,
                                Brush.horizontalGradient(
                                    colors = listOf(vibrantEmerald.copy(alpha = 0.5f), goldenAmber.copy(alpha = 0.5f))
                                ),
                                CircleShape
                            )
                            .padding(horizontal = 18.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "🌱", fontSize = 12.sp)
                            Text(
                                text = "Growing Intelligence for Every Farmer",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.95f),
                                letterSpacing = 0.2.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

