package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.StudioTile
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.OutfitFontFamily

/**
 * Ultra-minimal signature CINAR circular monogram:
 * matte obsidian disc, whisper-thin champagne ivory hairline ring,
 * sculpted geometric 'C' arc, and a subtle sage-olive aperture ring-dot.
 */
@Composable
fun CinarCrestLogo(
    sizeDp: Dp = 44.dp,
    modifier: Modifier = Modifier,
    showGlowRing: Boolean = true,
    ringWidth: Dp = 1.2.dp
) {
    val ivoryColor = CinarPureWhite        // #ECEAE3 Warm ivory
    val stoneColor = CinarWarmStone        // #B3AEA2 Warm stone
    val oliveColor = Color(0xFF8E9C82)     // Quiet sage-olive aperture dot

    Box(
        modifier = modifier
            .size(sizeDp)
            .drawBehind {
                if (showGlowRing) {
                    val r = size.maxDimension * 0.80f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(oliveColor.copy(alpha = 0.22f), Color.Transparent),
                            center = center,
                            radius = r
                        )
                    )
                }
            }
            .clip(CircleShape)
            .background(Color(0xFF0C0F08))
            .then(
                if (showGlowRing) {
                    Modifier.border(
                        width = ringWidth,
                        color = ivoryColor.copy(alpha = 0.88f),
                        shape = CircleShape
                    )
                } else {
                    Modifier.border(
                        width = 0.9.dp,
                        color = ivoryColor.copy(alpha = 0.62f),
                        shape = CircleShape
                    )
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val cx = center.x
            val cy = center.y

            // Sculptural balanced 'C' arc (clean butt caps, timeless editorial weight)
            val cRadius = minDim * 0.235f
            val cStroke = (minDim * 0.135f).coerceAtLeast(2.2f)
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(ivoryColor, ivoryColor.copy(alpha = 0.94f), stoneColor.copy(alpha = 0.92f))
                ),
                startAngle = 42f,
                sweepAngle = 276f,
                useCenter = false,
                topLeft = Offset(cx - cRadius - minDim * 0.02f, cy - cRadius),
                size = Size(cRadius * 2f, cRadius * 2f),
                style = Stroke(width = cStroke, cap = StrokeCap.Butt)
            )

            // Signature sage-olive hollow aperture dot nestled inside the opening of the 'C'
            val dotCenter = Offset(cx + minDim * 0.21f, cy)
            val dotRadius = (minDim * 0.068f).coerceAtLeast(1.8f)
            drawCircle(
                color = oliveColor,
                radius = dotRadius,
                center = dotCenter,
                style = Stroke(width = (minDim * 0.036f).coerceAtLeast(1.1f))
            )
        }
    }
}

/**
 * Crisp minimalist vector emblem for each of the 12 curated streaming, movie & anime studios.
 * Renders instantaneously offline with strong contrast on OLED noir cards.
 */
@Composable
fun CinarStudioLogoMark(
    studio: StudioTile,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 40.dp
) {
    val accent = Color(studio.accentHex)
    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color(0xFF080908))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.65f), CinarPureWhite.copy(alpha = 0.14f))
                ),
                shape = RoundedCornerShape(13.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        when (studio.id) {
            "netflix" -> Canvas(modifier = Modifier.size(sizeDp * 0.56f)) {
                val w = size.width
                val h = size.height
                drawRect(color = Color(0xFFB20710), topLeft = Offset(w * 0.16f, h * 0.08f), size = Size(w * 0.18f, h * 0.84f))
                drawRect(color = Color(0xFFB20710), topLeft = Offset(w * 0.66f, h * 0.08f), size = Size(w * 0.18f, h * 0.84f))
                val ribbon = Path().apply {
                    moveTo(w * 0.16f, h * 0.08f)
                    lineTo(w * 0.34f, h * 0.08f)
                    lineTo(w * 0.84f, h * 0.92f)
                    lineTo(w * 0.66f, h * 0.92f)
                    close()
                }
                drawPath(ribbon, color = Color(0xFFE50914))
            }

            "hbo" -> Text(
                text = "HBO",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp,
                color = CinarPureWhite
            )

            "appletv" -> Text(
                text = "tv+",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = (-0.5).sp,
                color = CinarPureWhite
            )

            "disney" -> Canvas(modifier = Modifier.size(sizeDp * 0.64f)) {
                val w = size.width
                val h = size.height
                val arc = Path().apply {
                    moveTo(w * 0.12f, h * 0.66f)
                    quadraticBezierTo(w * 0.5f, h * 0.08f, w * 0.88f, h * 0.54f)
                }
                drawPath(
                    arc,
                    color = accent,
                    style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
                )
                // Plus mark
                val cx = w * 0.56f
                val cy = h * 0.68f
                val arm = w * 0.14f
                drawLine(CinarPureWhite, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawLine(CinarPureWhite, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            }

            "prime" -> Canvas(modifier = Modifier.size(sizeDp * 0.66f)) {
                val w = size.width
                val h = size.height
                val smile = Path().apply {
                    moveTo(w * 0.14f, h * 0.56f)
                    quadraticBezierTo(w * 0.5f, h * 0.88f, w * 0.86f, h * 0.50f)
                }
                drawPath(smile, color = accent, style = Stroke(width = w * 0.10f, cap = StrokeCap.Round))
                drawLine(accent, Offset(w * 0.72f, h * 0.45f), Offset(w * 0.88f, h * 0.48f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(accent, Offset(w * 0.88f, h * 0.48f), Offset(w * 0.80f, h * 0.64f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            }

            "fx" -> Text(
                text = "FX",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                letterSpacing = (-0.8).sp,
                color = CinarPureWhite
            )

            "a24" -> Text(
                text = "A24",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                letterSpacing = 0.2.sp,
                color = CinarPureWhite
            )

            "warner" -> Canvas(modifier = Modifier.size(sizeDp * 0.62f)) {
                val w = size.width
                val h = size.height
                val shield = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.86f, h * 0.22f)
                    lineTo(w * 0.80f, h * 0.68f)
                    quadraticBezierTo(w * 0.5f, h * 0.96f, w * 0.5f, h * 0.96f)
                    quadraticBezierTo(w * 0.20f, h * 0.68f, w * 0.20f, h * 0.68f)
                    lineTo(w * 0.14f, h * 0.22f)
                    close()
                }
                drawPath(shield, color = accent.copy(alpha = 0.16f))
                drawPath(shield, color = accent, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))
                val inner = Path().apply {
                    moveTo(w * 0.30f, h * 0.38f)
                    lineTo(w * 0.38f, h * 0.66f)
                    lineTo(w * 0.50f, h * 0.46f)
                    lineTo(w * 0.62f, h * 0.66f)
                    lineTo(w * 0.70f, h * 0.38f)
                }
                drawPath(inner, color = CinarPureWhite, style = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }

            "paramount" -> Canvas(modifier = Modifier.size(sizeDp * 0.64f)) {
                val w = size.width
                val h = size.height
                val peak = Path().apply {
                    moveTo(w * 0.14f, h * 0.78f)
                    lineTo(w * 0.50f, h * 0.28f)
                    lineTo(w * 0.86f, h * 0.78f)
                    close()
                }
                drawPath(peak, color = accent.copy(alpha = 0.35f))
                drawPath(peak, color = CinarPureWhite, style = Stroke(width = w * 0.07f, join = StrokeJoin.Round))
                drawCircle(color = CinarPureWhite, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.18f))
                drawCircle(color = accent, radius = w * 0.045f, center = Offset(w * 0.28f, h * 0.28f))
                drawCircle(color = accent, radius = w * 0.045f, center = Offset(w * 0.72f, h * 0.28f))
            }

            "crunchyroll" -> Canvas(modifier = Modifier.size(sizeDp * 0.60f)) {
                val w = size.width
                val h = size.height
                drawCircle(color = accent, radius = w * 0.44f, center = Offset(w * 0.5f, h * 0.5f))
                drawCircle(color = Color(0xFF07070A), radius = w * 0.30f, center = Offset(w * 0.56f, h * 0.54f))
                drawCircle(color = accent, radius = w * 0.11f, center = Offset(w * 0.62f, h * 0.50f))
            }

            "mappa" -> Canvas(modifier = Modifier.size(sizeDp * 0.60f)) {
                val w = size.width
                val h = size.height
                val mPath = Path().apply {
                    moveTo(w * 0.12f, h * 0.80f)
                    lineTo(w * 0.26f, h * 0.20f)
                    lineTo(w * 0.50f, h * 0.56f)
                    lineTo(w * 0.74f, h * 0.20f)
                    lineTo(w * 0.88f, h * 0.80f)
                }
                drawPath(mPath, color = CinarPureWhite, style = Stroke(width = w * 0.12f, cap = StrokeCap.Square, join = StrokeJoin.Miter))
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.10f, h * 0.86f),
                    size = Size(w * 0.80f, h * 0.08f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }

            "ghibli" -> Canvas(modifier = Modifier.size(sizeDp * 0.60f)) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = accent,
                    radius = w * 0.36f,
                    center = Offset(w * 0.5f, h * 0.56f),
                    style = Stroke(width = w * 0.09f)
                )
                // Minimal iconic silhouette ears
                drawOval(color = CinarPureWhite, topLeft = Offset(w * 0.26f, h * 0.10f), size = Size(w * 0.14f, h * 0.24f))
                drawOval(color = CinarPureWhite, topLeft = Offset(w * 0.60f, h * 0.10f), size = Size(w * 0.14f, h * 0.24f))
                drawCircle(color = CinarPureWhite, radius = w * 0.06f, center = Offset(w * 0.38f, h * 0.52f))
                drawCircle(color = CinarPureWhite, radius = w * 0.06f, center = Offset(w * 0.62f, h * 0.52f))
            }

            else -> Text(
                text = studio.name.take(2).uppercase(),
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = CinarPureWhite
            )
        }
    }
}
