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
 * Faceted geometric origami wireframe 'C' monogram — styled in Velvet Olive & Warm Ivory
 * gradient lines over Matte Obsidian. Matches the exact hexagonal intersecting wireframe C.
 */
@Composable
fun CinarCrestLogo(
    sizeDp: Dp = 44.dp,
    modifier: Modifier = Modifier,
    showGlowRing: Boolean = true,
    ringWidth: Dp = 1.2.dp
) {
    val ivoryColor = CinarPureWhite          // #ECEAE3 Warm Ivory
    val oliveBright = Color(0xFFA3B48F)      // Luminous Velvet Olive
    val oliveDeep = Color(0xFF6B7B5C)        // Deep Obsidian Olive
    val stoneColor = CinarWarmStone          // #B8B3A6 Brushed Stone

    Box(
        modifier = modifier
            .size(sizeDp)
            .drawBehind {
                if (showGlowRing) {
                    val r = size.maxDimension * 0.80f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(oliveBright.copy(alpha = 0.22f), oliveDeep.copy(alpha = 0.08f), Color.Transparent),
                            center = center,
                            radius = r
                        )
                    )
                }
            }
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF131712), Color(0xFF080A08), Color(0xFF050605))
                )
            )
            .border(
                width = if (showGlowRing) ringWidth else 0.85.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ivoryColor.copy(alpha = if (showGlowRing) 0.30f else 0.18f),
                        oliveBright.copy(alpha = if (showGlowRing) 0.38f else 0.22f),
                        stoneColor.copy(alpha = 0.14f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val pad = d * 0.14f
            val w = d - pad * 2f
            val h = d - pad * 2f
            fun pt(nx: Float, ny: Float) = Offset(pad + w * nx, pad + h * ny)

            // Exact symmetric faceted hexagonal wireframe 'C' vertices
            val leftApex = pt(0.12f, 0.50f)
            val topMid = pt(0.36f, 0.14f)
            val botMid = pt(0.36f, 0.86f)
            val topRight = pt(0.76f, 0.14f)
            val botRight = pt(0.76f, 0.86f)
            val topRightIn = pt(0.76f, 0.34f)
            val botRightIn = pt(0.76f, 0.66f)
            val topTip = pt(0.88f, 0.34f)
            val botTip = pt(0.88f, 0.66f)

            // Subtle faceted Matte Olive glass fill inside the outer triangles for quiet depth
            val leftTopFacet = Path().apply {
                moveTo(leftApex.x, leftApex.y)
                lineTo(topMid.x, topMid.y)
                lineTo(topMid.x, (leftApex.y + topMid.y) * 0.60f)
                close()
            }
            val topCapFacet = Path().apply {
                moveTo(topRight.x, topRight.y)
                lineTo(topTip.x, topTip.y)
                lineTo(topRightIn.x, topRightIn.y)
                close()
            }
            val botCapFacet = Path().apply {
                moveTo(botRight.x, botRight.y)
                lineTo(botTip.x, botTip.y)
                lineTo(botRightIn.x, botRightIn.y)
                close()
            }
            drawPath(leftTopFacet, color = oliveBright.copy(alpha = 0.12f))
            drawPath(topCapFacet, color = oliveBright.copy(alpha = 0.22f))
            drawPath(botCapFacet, color = oliveDeep.copy(alpha = 0.26f))

            val wireBrush = Brush.linearGradient(
                colors = listOf(ivoryColor, oliveBright, stoneColor, oliveDeep.copy(alpha = 0.92f)),
                start = Offset(pad, pad),
                end = Offset(pad + w, pad + h)
            )
            val primaryStroke = (d * 0.036f).coerceIn(1.1f, 4.2f)
            val innerStroke = (d * 0.028f).coerceIn(0.9f, 3.2f)

            // Subtle outer glow pass for larger monogram renders (splash/headers)
            if (d >= 56f) {
                val glowStroke = primaryStroke * 2.4f
                val glowBrush = Brush.linearGradient(
                    colors = listOf(oliveBright.copy(alpha = 0.18f), ivoryColor.copy(alpha = 0.14f), oliveDeep.copy(alpha = 0.14f)),
                    start = Offset(pad, pad),
                    end = Offset(pad + w, pad + h)
                )
                listOf(
                    leftApex to topMid, topMid to topRight, topRight to topTip, topTip to topRightIn,
                    leftApex to botMid, botMid to botRight, botRight to botTip, botTip to botRightIn
                ).forEach { (a, b) ->
                    drawLine(glowBrush, a, b, strokeWidth = glowStroke, cap = StrokeCap.Round)
                }
            }

            // Inner intersecting facet diagonals (crisp olive-stone hairline)
            val innerBrush = Brush.linearGradient(
                colors = listOf(oliveBright.copy(alpha = 0.92f), ivoryColor.copy(alpha = 0.85f), oliveDeep.copy(alpha = 0.95f)),
                start = Offset(pad, pad),
                end = Offset(pad + w, pad + h)
            )
            listOf(
                topMid to botMid,
                leftApex to topRight,
                topMid to topRightIn,
                topRight to topRightIn,
                leftApex to botRight,
                botMid to botRightIn,
                botRight to botRightIn
            ).forEach { (a, b) ->
                drawLine(innerBrush, a, b, strokeWidth = innerStroke, cap = StrokeCap.Round)
            }

            // Primary outer hexagonal 'C' wireframe contour
            val outerPath = Path().apply {
                moveTo(topTip.x, topTip.y)
                lineTo(topRight.x, topRight.y)
                lineTo(topMid.x, topMid.y)
                lineTo(leftApex.x, leftApex.y)
                lineTo(botMid.x, botMid.y)
                lineTo(botRight.x, botRight.y)
                lineTo(botTip.x, botTip.y)
            }
            drawPath(
                path = outerPath,
                brush = wireBrush,
                style = Stroke(width = primaryStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Horizontal mouth inner lips
            drawLine(wireBrush, topTip, topRightIn, strokeWidth = primaryStroke, cap = StrokeCap.Round)
            drawLine(wireBrush, botTip, botRightIn, strokeWidth = primaryStroke, cap = StrokeCap.Round)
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
