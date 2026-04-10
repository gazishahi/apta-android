package com.gazi.apta.ui.prayer

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gazi.apta.ui.design.Haptics
import kotlin.math.abs

@Composable
fun QiblaStripCompass(
    deviceHeading: Float,
    qiblaDirection: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val labelTextSizePx = with(density) { 10.sp.toPx() }
    val triHalfWidthPx  = with(density) { 6.dp.toPx() }
    val triHeightPx     = with(density) { 10.dp.toPx() }
    val labelGapPx      = with(density) { 4.dp.toPx() }

    val tickDimArgb      = Color.White.copy(alpha = 0.28f).toArgb()
    val cardinalArgb     = Color.White.copy(alpha = 0.50f).toArgb()
    val labelArgb        = Color.White.copy(alpha = 0.45f).toArgb()
    val qiblaTickColor   = Color.White
    val indicatorColor   = Color.White

    val animatedHeading by animateFloatAsState(
        targetValue = deviceHeading,
        animationSpec = tween(durationMillis = 180, easing = LinearEasing),
        label = "heading"
    )

    // Tick haptic every ≥3° of rotation
    var lastTickHeading by remember { mutableFloatStateOf(deviceHeading) }
    LaunchedEffect(deviceHeading) {
        val change = abs(((deviceHeading - lastTickHeading + 540) % 360) - 180)
        if (change >= 3f) {
            Haptics.qiblaTick(context)
            lastTickHeading = deviceHeading
        }
    }

    // Strong haptic when aligned with Qibla
    var wasAligned by remember { mutableStateOf(false) }
    val diff = abs(((deviceHeading - qiblaDirection + 540) % 360) - 180)
    LaunchedEffect(diff < 2f) {
        if (diff < 2f && !wasAligned) {
            Haptics.qiblaFound(context)
            wasAligned = true
        } else if (diff >= 2f) {
            wasAligned = false
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val degreesPerPx = w / 100f  // 100° visible range

        val startDeg = (animatedHeading - 50).toInt()
        val endDeg   = (animatedHeading + 50).toInt()

        // ── Ticks ─────────────────────────────────────────────────────────────
        for (deg in startDeg..endDeg) {
            val normalizedDeg = ((deg % 360) + 360) % 360
            if (normalizedDeg % 5 != 0) continue  // only every 5°

            val offsetX    = centerX + (deg - animatedHeading) * degreesPerPx
            val isQibla    = abs(((normalizedDeg.toFloat() - qiblaDirection + 540f) % 360f) - 180f) < 2.6f
            val isCardinal = normalizedDeg % 90 == 0
            val isMedium   = normalizedDeg % 10 == 0

            val tickHeight = when {
                isQibla || isCardinal -> h * 0.52f
                isMedium              -> h * 0.27f
                else                  -> h * 0.16f
            }
            val strokeW   = if (isQibla || isCardinal) 2f else 1.5f
            val tickColor = when {
                isQibla    -> qiblaTickColor
                isCardinal -> Color.White.copy(alpha = 0.50f)
                else       -> Color.White.copy(alpha = 0.28f)
            }

            drawLine(
                color = tickColor,
                start = Offset(offsetX, h),
                end   = Offset(offsetX, h - tickHeight),
                strokeWidth = strokeW
            )

            // Cardinal label (using native canvas for text rendering)
            if (isCardinal) {
                val label = when (normalizedDeg) { 0 -> "N"; 90 -> "E"; 180 -> "S"; 270 -> "W"; else -> "" }
                if (label.isNotEmpty()) {
                    drawContext.canvas.nativeCanvas.drawText(
                        label,
                        offsetX,
                        h - tickHeight - labelGapPx,
                        android.graphics.Paint().apply {
                            isAntiAlias = true
                            textSize    = labelTextSizePx
                            textAlign   = android.graphics.Paint.Align.CENTER
                            color       = labelArgb
                        }
                    )
                }
            }

            // Qibla indicator: small downward ▼ pointing into the Qibla tick
            if (isQibla) {
                val triBase = h - tickHeight - triHeightPx * 0.2f
                val qiblaPath = Path().apply {
                    moveTo(offsetX - triHalfWidthPx * 0.75f, triBase - triHeightPx)
                    lineTo(offsetX + triHalfWidthPx * 0.75f, triBase - triHeightPx)
                    lineTo(offsetX, triBase)
                    close()
                }
                drawPath(qiblaPath, color = qiblaTickColor, style = Fill)
            }
        }

        // ── Center device-heading indicator: ▲ pointing up from top ─────────
        val indPath = Path().apply {
            moveTo(centerX, 0f)
            lineTo(centerX - triHalfWidthPx, triHeightPx)
            lineTo(centerX + triHalfWidthPx, triHeightPx)
            close()
        }
        drawPath(indPath, color = indicatorColor, style = Fill)
    }
}
