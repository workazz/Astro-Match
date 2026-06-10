package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CosmicAvatar(
    avatarId: Int,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 80.dp
) {
    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3B1F6E), Color(0xFF13082A)),
                    center = Offset.Unspecified,
                    radius = Float.POSITIVE_INFINITY
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Draw the cosmic entities inside
        Canvas(modifier = Modifier.size(sizeDp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (avatarId) {
                1 -> { // Saturnus
                    // Draw glowing background glow
                    drawCircle(
                        color = Color(0x3BFF00D2),
                        radius = w * 0.35f,
                        center = Offset(cx, cy)
                    )
                    // Saturn main body
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFF9E80), Color(0xFFFF5252)),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        ),
                        radius = w * 0.22f,
                        center = Offset(cx, cy)
                    )
                    // Draw Ring of Saturn (elliptical line)
                    val ringPath = Path().apply {
                        addOval(
                            oval = androidx.compose.ui.geometry.Rect(
                                left = cx - w * 0.4f,
                                top = cy - h * 0.08f,
                                right = cx + w * 0.4f,
                                bottom = cy + h * 0.08f
                            )
                        )
                    }
                    // Rotate the ring path to make it tilted
                    val matrix = Matrix()
                    matrix.rotateZ(25f)
                    ringPath.transform(matrix)
                    
                    // Direct simplified draw of tilted ellipse ring using drawContext transform
                    drawContext.canvas.save()
                    drawContext.canvas.rotate(15f, cx, cy)
                    drawOval(
                        color = Color(0xCC00D2FF),
                        topLeft = Offset(cx - w * 0.44f, cy - h * 0.09f),
                        size = Size(w * 0.88f, h * 0.18f),
                        style = Stroke(width = w * 0.05f)
                    )
                    drawContext.canvas.restore()
                }
                2 -> { // Bintang Kejora / Glowing Sun
                    drawCircle(
                        color = Color(0x40FFD700),
                        radius = w * 0.4f,
                        center = Offset(cx, cy)
                    )
                    // Draw 8-pointed star
                    val starPath = Path().apply {
                        moveTo(cx, cy - h * 0.4f)
                        lineTo(cx + w * 0.08f, cy - h * 0.08f)
                        lineTo(cx + w * 0.4f, cy)
                        lineTo(cx + w * 0.08f, cy + h * 0.08f)
                        lineTo(cx, cy + h * 0.4f)
                        lineTo(cx - w * 0.08f, cy + h * 0.08f)
                        lineTo(cx - w * 0.4f, cy)
                        lineTo(cx - w * 0.08f, cy - h * 0.08f)
                        close()
                    }
                    drawPath(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFF176), Color(0xFFFFB300)),
                            start = Offset(cx, cy - h * 0.4f),
                            end = Offset(cx, cy + h * 0.4f)
                        ),
                        path = starPath
                    )
                    // Secondary points
                    drawContext.canvas.save()
                    drawContext.canvas.rotate(45f, cx, cy)
                    drawPath(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFCC80)),
                            start = Offset(cx, cy - h * 0.25f),
                            end = Offset(cx, cy + h * 0.25f)
                        ),
                        path = Path().apply {
                            moveTo(cx, cy - h * 0.25f)
                            lineTo(cx + w * 0.06f, cy - h * 0.06f)
                            lineTo(cx + w * 0.25f, cy)
                            lineTo(cx + w * 0.06f, cy + h * 0.06f)
                            lineTo(cx, cy + h * 0.25f)
                            lineTo(cx - w * 0.06f, cy + h * 0.06f)
                            lineTo(cx - w * 0.25f, cy)
                            lineTo(cx - w * 0.06f, cy - h * 0.06f)
                            close()
                        }
                    )
                    drawContext.canvas.restore()
                }
                3 -> { // UFO / Nebula Spaceship
                    // Draw purple neon dusty background
                    drawCircle(
                        color = Color(0x3300FFD2),
                        radius = w * 0.38f,
                        center = Offset(cx, cy)
                    )
                    // UFO Cockpit dome
                    drawCircle(
                        color = Color(0xFF80DEEA),
                        radius = w * 0.15f,
                        center = Offset(cx, cy - h * 0.08f)
                    )
                    // UFO Metallic saucer body
                    drawOval(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFB0BEC5), Color(0xFF455A64)),
                            start = Offset(cx - w * 0.35f, cy),
                            end = Offset(cx + w * 0.35f, cy + h * 0.15f)
                        ),
                        topLeft = Offset(cx - w * 0.38f, cy - h * 0.05f),
                        size = Size(w * 0.76f, h * 0.2f)
                    )
                    // Saur glowing neon lights
                    drawCircle(color = Color(0xFF00E5FF), radius = w * 0.03f, center = Offset(cx - w * 0.22f, cy + h * 0.05f))
                    drawCircle(color = Color(0xFF00E5FF), radius = w * 0.03f, center = Offset(cx - w * 0.07f, cy + h * 0.05f))
                    drawCircle(color = Color(0xFF00E5FF), radius = w * 0.03f, center = Offset(cx + w * 0.07f, cy + h * 0.05f))
                    drawCircle(color = Color(0xFF00E5FF), radius = w * 0.03f, center = Offset(cx + w * 0.22f, cy + h * 0.05f))

                    // Tractor beam light coming down
                    val beamPath = Path().apply {
                        moveTo(cx - w * 0.12f, cy + h * 0.12f)
                        lineTo(cx + w * 0.12f, cy + h * 0.12f)
                        lineTo(cx + w * 0.25f, h)
                        lineTo(cx - w * 0.25f, h)
                        close()
                    }
                    drawPath(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x7700FFFF), Color(0x0000FFFF))
                        ),
                        path = beamPath
                    )
                }
                4 -> { // Galaxy Spiral
                    drawCircle(
                        color = Color(0x3B9C27B0),
                        radius = w * 0.42f,
                        center = Offset(cx, cy)
                    )
                    // Draw a core
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.1f,
                        center = Offset(cx, cy)
                    )
                    // Draw swirling spiral galaxy arms
                    drawContext.canvas.save()
                    for (i in 0..3) {
                        drawContext.canvas.rotate(90f, cx, cy)
                        drawOval(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFFE040FB), Color(0x009C27B0))
                            ),
                            topLeft = Offset(cx, cy - h * 0.08f),
                            size = Size(w * 0.38f, h * 0.16f)
                        )
                        // Add star dust dots
                        drawCircle(color = Color(0xFFE2F0FF), radius = w * 0.02f, center = Offset(cx + w * 0.25f, cy - h * 0.05f))
                        drawCircle(color = Color(0xFFD1C4E9), radius = w * 0.015f, center = Offset(cx + w * 0.15f, cy + h * 0.08f))
                    }
                    drawContext.canvas.restore()
                }
                5 -> { // Crescent Moon & Stars
                    // Draw background glow
                    drawCircle(
                        color = Color(0x30E0F7FA),
                        radius = w * 0.35f,
                        center = Offset(cx, cy)
                    )
                    // Outer circle moon
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFF176)),
                            start = Offset(cx - w * 0.25f, cy - h * 0.25f),
                            end = Offset(cx + w * 0.25f, cy + h * 0.25f)
                        ),
                        radius = w * 0.28f,
                        center = Offset(cx, cy)
                    )
                    // Inner subtracting circle (making it a crescent Moon)
                    drawCircle(
                        color = Color(0xFF13082A), // Matches background base color
                        radius = w * 0.26f,
                        center = Offset(cx + w * 0.12f, cy - h * 0.08f)
                    )
                    // Tiny starry night accents
                    drawCircle(color = Color(0xFFFFEB3B), radius = w * 0.025f, center = Offset(cx - w * 0.22f, cy - h * 0.15f))
                    drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(cx - w * 0.05f, cy + h * 0.22f))
                    drawCircle(color = Color(0xFF00E5FF), radius = w * 0.02f, center = Offset(cx + w * 0.22f, cy + h * 0.18f))
                }
                6 -> { // Red Cosmic Comet or Rocket
                    drawCircle(
                        color = Color(0x3FFF5252),
                        radius = w * 0.38f,
                        center = Offset(cx, cy)
                    )
                    // Draw tail (gradient triangle/cone)
                    val tailPath = Path().apply {
                        moveTo(cx - w * 0.15f, cy + h * 0.05f)
                        lineTo(cx + w * 0.15f, cy - h * 0.05f)
                        lineTo(cx + w * 0.4f, cy - h * 0.4f)
                        close()
                    }
                    drawPath(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFF5252), Color(0x00FFEB3B)),
                            start = Offset(cx, cy),
                            end = Offset(cx + w * 0.4f, cy - h * 0.4f)
                        ),
                        path = tailPath
                    )
                    // Draw core comet head
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFF5252), Color(0xFFFF7A00)),
                            radius = w * 0.22f,
                            center = Offset(cx - w * 0.1f, cy + h * 0.1f)
                        ),
                        radius = w * 0.22f,
                        center = Offset(cx - w * 0.1f, cy + h * 0.1f)
                    )
                }
                7 -> { // Galaxy Nebula Planet
                    // Dynamic gas giant stripes
                    drawCircle(
                        color = Color(0x3B00E5FF),
                        radius = w * 0.4f,
                        center = Offset(cx, cy)
                    )
                    // Draw gas rings planet
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFE040FB)),
                            start = Offset(0f, cy),
                            end = Offset(w, cy)
                        ),
                        radius = w * 0.26f,
                        center = Offset(cx, cy)
                    )
                    // Overlay gas stripes
                    drawRect(
                        color = Color(0x44FFFFFF),
                        topLeft = Offset(cx - w * 0.25f, cy - h * 0.08f),
                        size = Size(w * 0.5f, h * 0.04f)
                    )
                    drawRect(
                        color = Color(0x44000000),
                        topLeft = Offset(cx - w * 0.23f, cy + h * 0.06f),
                        size = Size(w * 0.46f, h * 0.03f)
                    )
                }
                else -> { // Default Me/Sun Core
                    drawCircle(
                        color = Color(0x4D8A2BE2),
                        radius = w * 0.44f,
                        center = Offset(cx, cy)
                    )
                    // Cosmic core
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF00FFFF), Color(0xFF8A2BE2), Color(0xFF1B072B)),
                            radius = w * 0.32f,
                            center = Offset(cx, cy)
                        ),
                        radius = w * 0.32f,
                        center = Offset(cx, cy)
                    )
                    // Draw orbiting satellite dots
                    drawCircle(color = Color.White, radius = w * 0.025f, center = Offset(cx + w * 0.25f, cy - h * 0.15f))
                    drawCircle(color = Color(0xFF00FFD2), radius = w * 0.02f, center = Offset(cx - w * 0.3f, cy + h * 0.05f))
                }
            }
        }
    }
}
