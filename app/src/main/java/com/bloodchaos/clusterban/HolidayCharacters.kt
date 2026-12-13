package com.bloodchaos.clusterban

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SantaRed = Color(0xFFD92638)
private val SantaDarkRed = Color(0xFF9C1422)
private val SnegurochkaBlue = Color(0xFF38A3E8)
private val SnegurochkaIce = Color(0xFF9EE4FF)
private val GoldTrim = Color(0xFFFFD875)
private val FurWhite = Color(0xFFF7FAFC)
private val SkinPeach = Color(0xFFFFD8BE)
private val PineDark = Color(0xFF0E4735)
private val PineLight = Color(0xFF197556)

@Composable
fun SantaAndSnegurochkaScene(
modifier: Modifier = Modifier,
celebrationBurst: Float = 0f
) {
val infinite = rememberInfiniteTransition(label = "holiday_scene")

val wavePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2f * PI).toFloat(),
    animationSpec = infiniteRepeatable(
        animation = tween(2400, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
    ),
    label = "wave"
)

val lightsPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
        animation = tween(1600, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
    ),
    label = "lights"
)

Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.88f

    val santaBounce = sin(wavePhase) * 3.dp.toPx()
    val snegBounce = cos(wavePhase) * 2.5.dp.toPx()
    val armAngle = sin(wavePhase * 2f) * 18f

    // Сугробы на земле
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFEBF5FF), Color(0xFFAEC8E0))),
        topLeft = Offset(0f, groundY - 4.dp.toPx()),
        size = Size(w, h - groundY + 4.dp.toPx())
    )
    drawCircle(
        color = Color(0xFFEBF5FF),
        radius = w * 0.35f,
        center = Offset(w * 0.2f, groundY + w * 0.25f)
    )
    drawCircle(
        color = Color(0xFFDCECF9),
        radius = w * 0.38f,
        center = Offset(w * 0.8f, groundY + w * 0.27f)
    )

    // Ёлка в центре
    val treeX = w * 0.50f
    val treeTopY = h * 0.16f
    val treeBottomY = groundY

    drawRect(
        color = Color(0xFF4A2E1B),
        topLeft = Offset(treeX - 6.dp.toPx(), treeBottomY - 12.dp.toPx()),
        size = Size(12.dp.toPx(), 14.dp.toPx())
    )

    val layerSpecs = listOf(
        Triple(treeTopY + 14.dp.toPx(), 24.dp.toPx(), 28.dp.toPx()),
        Triple(treeTopY + 30.dp.toPx(), 34.dp.toPx(), 32.dp.toPx()),
        Triple(treeTopY + 46.dp.toPx(), 44.dp.toPx(), 36.dp.toPx())
    )
    layerSpecs.forEach { (cy, halfW, heightPx) ->
        drawOval(
            brush = Brush.verticalGradient(listOf(PineLight, PineDark)),
            topLeft = Offset(treeX - halfW, cy - heightPx * 0.4f),
            size = Size(halfW * 2f, heightPx)
        )
    }

    // Гирлянда
    val bulbColors = listOf(GoldTrim, SantaRed, SnegurochkaIce, Color(0xFF28E09B))
    val bulbs = listOf(
        Offset(treeX - 8.dp.toPx(), treeTopY + 30.dp.toPx()),
        Offset(treeX + 10.dp.toPx(), treeTopY + 34.dp.toPx()),
        Offset(treeX - 16.dp.toPx(), treeTopY + 48.dp.toPx()),
        Offset(treeX + 2.dp.toPx(), treeTopY + 51.dp.toPx()),
        Offset(treeX + 18.dp.toPx(), treeTopY + 46.dp.toPx()),
        Offset(treeX - 24.dp.toPx(), treeTopY + 66.dp.toPx()),
        Offset(treeX - 6.dp.toPx(), treeTopY + 69.dp.toPx()),
        Offset(treeX + 14.dp.toPx(), treeTopY + 67.dp.toPx()),
        Offset(treeX + 26.dp.toPx(), treeTopY + 64.dp.toPx())
    )
    bulbs.forEachIndexed { idx, pos ->
