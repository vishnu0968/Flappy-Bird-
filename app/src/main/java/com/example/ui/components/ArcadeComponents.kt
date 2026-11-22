package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MedalTier
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.BronzeColor
import com.example.ui.theme.DarkInk
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GoldColor
import com.example.ui.theme.PlatinumColor
import com.example.ui.theme.SilverColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcadeButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = Color.White,
    fontSize: TextUnit = 19.sp,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val activeContainer = if (enabled) containerColor else Color(0xFFB0BEC5)
    val activeShadow = if (enabled) shadowColor else Color(0xFF78909C)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(shape)
            .background(activeShadow)
            .padding(bottom = 5.dp)
            .clip(shape)
            .background(activeContainer)
            .border(2.dp, Color(0xFF1F2937), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = contentColor,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.35f),
                        offset = Offset(0f, 2f),
                        blurRadius = 3f
                    )
                )
            )
        }
    }
}

@Composable
fun OutlinedArcadeText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fillColor: Color = Color.White,
    outlineColor: Color = Color(0xFF1A237E)
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = outlineColor,
            style = TextStyle(
                drawStyle = Stroke(
                    width = 10f,
                    join = StrokeJoin.Round
                )
            )
        )
        Text(
            text = text,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            color = fillColor
        )
    }
}

@Composable
fun StatPill(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.35f),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 9.sp
                )
                Text(
                    text = value,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun MedalBadge(
    medalTier: MedalTier,
    size: Dp = 66.dp,
    modifier: Modifier = Modifier
) {
    val (light, dark) = when (medalTier) {
        MedalTier.BRONZE -> Color(0xFFE69D53) to BronzeColor
        MedalTier.SILVER -> Color(0xFFFFFFFF) to SilverColor
        MedalTier.GOLD -> Color(0xFFFFF59D) to GoldColor
        MedalTier.PLATINUM -> Color(0xFFE0F7FA) to PlatinumColor
        MedalTier.NONE -> Color(0xFFB0BEC5) to Color(0xFF78909C)
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height * 0.56f
        val r = this.size.minDimension * 0.36f

        if (medalTier != MedalTier.NONE) {
            // Ribbon
            val leftRibbon = Path().apply {
                moveTo(cx - r * 0.6f, cy - r * 0.6f)
                lineTo(cx - r * 0.9f, 4f)
                lineTo(cx - r * 0.2f, 4f)
                lineTo(cx, cy - r * 0.3f)
                close()
            }
            val rightRibbon = Path().apply {
                moveTo(cx + r * 0.6f, cy - r * 0.6f)
                lineTo(cx + r * 0.9f, 4f)
                lineTo(cx + r * 0.2f, 4f)
                lineTo(cx, cy - r * 0.3f)
                close()
            }
            drawPath(leftRibbon, color = Color(0xFFD32F2F))
            drawPath(rightRibbon, color = Color(0xFF1976D2))
        }

        // Coin/Medal Body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(light, dark),
                center = Offset(cx - r * 0.3f, cy - r * 0.3f),
                radius = r * 1.4f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = DarkInk.copy(alpha = 0.7f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = r * 0.75f,
            center = Offset(cx, cy),
            style = Stroke(width = 2f)
        )

        if (medalTier != MedalTier.NONE) {
            // Center Star
            val starPath = Path()
            val outerR = r * 0.45f
            val innerR = r * 0.2f
            for (i in 0 until 10) {
                val angle = -PI / 2.0 + i * PI / 5.0
                val rad = if (i % 2 == 0) outerR else innerR
                val px = cx + (cos(angle) * rad).toFloat()
                val py = cy + (sin(angle) * rad).toFloat()
                if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
            }
            starPath.close()
            drawPath(starPath, color = Color.White.copy(alpha = 0.9f))
        }
    }
}

@Composable
fun CoinIconBadge(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), ArcadeGold, Color(0xFFFF8F00)),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.2f
            ),
            radius = r,
            center = c
        )
        drawCircle(
            color = Color(0xFF8D6E63),
            radius = r,
            center = c,
            style = Stroke(width = 2f)
        )
    }
}
