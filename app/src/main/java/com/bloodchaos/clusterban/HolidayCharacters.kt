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

        // Ёлка в центре из слоёв (овалы/треугольники через линии и круги)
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


,
            size = Size(22.dp.toPx(), 5.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        drawCircle(color = FurWhite, radius = 3.5.dp.toPx(), center = Offset(santaX, santaHeadY - 19.dp.toPx()))

        // Снегурочка справа
        val snegX = w * 0.78f
        val snegBaseY = groundY + snegBounce

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(SnegurochkaBlue, Color(0xFF1E6FA8))),
            topLeft = Offset(snegX - 15.dp.toPx(), snegBaseY - 42.dp.toPx()),
            size = Size(30.dp.toPx(), 42.dp.toPx()),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
        drawRect(
            color = FurWhite,
            topLeft = Offset(snegX - 16.dp.toPx(), snegBaseY - 4.dp.toPx()),
            size = Size(32.dp.toPx(), 5.dp.toPx())
        )

        rotate(degrees = 22f - armAngle, pivot = Offset(snegX - 9.dp.toPx(), snegBaseY - 36.dp.toPx())) {
            drawLine(
                color = SnegurochkaBlue,
                start = Offset(snegX - 9.dp.toPx(), snegBaseY - 36.dp.toPx()),
                end = Offset(snegX - 23.dp.toPx(), snegBaseY - 48.dp.toPx()),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = FurWhite,
                radius = 3.8.dp.toPx(),
                center = Offset(snegX - 24.dp.toPx(), snegBaseY - 49.dp.toPx())
            )
        }

        val snegHeadY = snegBaseY - 50.dp.toPx()
        drawLine(
            color = GoldTrim,
            start = Offset(snegX + 7.dp.toPx(), snegHeadY + 2.dp.toPx()),
            end = Offset(snegX + 11.dp.toPx(), snegHeadY + 22.dp.toPx()),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = SkinPeach, radius = 8.dp.toPx(), center = Offset(snegX, snegHeadY))
        drawCircle(color = Color(0xFF1A202C), radius = 1.3.dp.toPx(), center = Offset(snegX - 2.8.dp.toPx(), snegHeadY - 1.dp.toPx()))
        drawCircle(color = Color(0xFF1A202C), radius = 1.3.dp.toPx(), center = Offset(snegX + 2.8.dp.toPx(), snegHeadY - 1.dp.toPx()))
        drawCircle(color = SnegurochkaIce, radius = 8.5.dp.toPx(), center = Offset(snegX, snegHeadY - 8.dp.toPx()))
        drawCircle(color = GoldTrim, radius = 2.5.dp.toPx(), center = Offset(snegX, snegHeadY - 12.dp.toPx()))

        // Золотой салют при нажатии
        if (celebrationBurst > 0.01f) {
            val burstRadius = (1f - celebrationBurst) * 48.dp.toPx() + 8.dp.toPx()
            val alpha = celebrationBurst.coerceIn(0f, 1f)
            for (i in 0 until 12) {
                val angle = i * (2.0 * PI / 12.0)
                val bx = treeX + (burstRadius * cos(angle)).toFloat()
                val by = treeTopY + 12.dp.toPx() + (burstRadius * sin(angle)).toFloat()
                drawCircle(
                    color = GoldTrim.copy(alpha = alpha),
                    radius = 2.6.dp.toPx(),
                    center = Offset(bx, by)
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGiftBox(
    topLeft: Offset,
    boxSize: Size,
    boxColor: Color,
    ribbonColor: Color
) {
    drawRoundRect(
        color = boxColor,
        topLeft = topLeft,
        size = boxSize,
        cornerRadius = CornerRadius(3.dp.toPx())
    )
    drawRect(
        color = ribbonColor,
        topLeft = Offset(topLeft.x + boxSize.width * 0.42f, topLeft.y),
        size = Size(boxSize.width * 0.16f, boxSize.height)
    )
    drawRect(
        color = ribbonColor,
        topLeft = Offset(topLeft.x, topLeft.y + boxSize.height * 0.42f),
        size = Size(boxSize.width, boxSize.height * 0.16f)
    )
}


Offset(treeX - 24.dp.toPx(), treeTopY + 66.dp.toPx()),
            Offset(treeX - 6.dp.toPx(), treeTopY + 69.dp.toPx()),
            Offset(treeX + 14.dp.toPx(), treeTopY + 67.dp.toPx()),
            Offset(treeX + 26.dp.toPx(), treeTopY + 64.dp.toPx())
        )
        bulbs.forEachIndexed { idx, pos ->
            val glow = 0.55f + 0.45f * sin((lightsPhase * 2f * PI + idx).toFloat())
            val col = bulbColors[idx % bulbColors.size]
            drawCircle(color = col.copy(alpha = glow * 0.35f), radius = 6.dp.toPx(), center = pos)
            drawCircle(color = col.copy(alpha = glow), radius = 2.8.dp.toPx(), center = pos)
        }

        // Звезда на макушке
        val starCenter = Offset(treeX, treeTopY + 8.dp.toPx())
        drawCircle(color = GoldTrim.copy(alpha = 0.3f), radius = 11.dp.toPx(), center = starCenter)
        drawCircle(color = GoldTrim, radius = 6.dp.toPx(), center = starCenter)

        // Подарки под ёлкой
        val giftLift = celebrationBurst * 14.dp.toPx()
        drawGiftBox(
            topLeft = Offset(treeX - 36.dp.toPx(), groundY - 18.dp.toPx() - giftLift),
            boxSize = Size(18.dp.toPx(), 16.dp.toPx()),
            boxColor = SantaRed,
            ribbonColor = GoldTrim
        )
        drawGiftBox(
            topLeft = Offset(treeX + 18.dp.toPx(), groundY - 20.dp.toPx() - giftLift * 1.2f),
            boxSize = Size(20.dp.toPx(), 18.dp.toPx()),
            boxColor = Color(0xFF1A6B52),
            ribbonColor = GoldTrim
        )
        drawGiftBox(
            topLeft = Offset(treeX - 6.dp.toPx(), groundY - 14.dp.toPx() - giftLift * 0.8f),
            boxSize = Size(15.dp.toPx(), 13.dp.toPx()),
            boxColor = Color(0xFF2B6CB0),
            ribbonColor = GoldTrim
        )

        // Дед Мороз слева
        val santaX = w * 0.22f
        val santaBaseY = groundY + santaBounce

        drawOval(
            color = SantaDarkRed,
            topLeft = Offset(santaX - 36.dp.toPx(), santaBaseY - 46.dp.toPx()),
            size = Size(26.dp.toPx(), 36.dp.toPx())
        )
        drawRoundRect(
            color = SantaRed,
            topLeft = Offset(santaX - 17.dp.toPx(), santaBaseY - 46.dp.toPx()),
            size = Size(34.dp.toPx(), 46.dp.toPx()),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
        drawRect(
            color = FurWhite,
            topLeft = Offset(santaX - 18.dp.toPx(), santaBaseY - 5.dp.toPx()),
            size = Size(36.dp.toPx(), 6.dp.toPx())
        )
        drawRect(
            color = GoldTrim,
            topLeft = Offset(santaX - 15.dp.toPx(), santaBaseY - 26.dp.toPx()),
            size = Size(30.dp.toPx(), 4.dp.toPx())
        )

        rotate(degrees = -25f + armAngle, pivot = Offset(santaX + 10.dp.toPx(), santaBaseY - 40.dp.toPx())) {
            drawLine(
                color = SantaRed,
                start = Offset(santaX + 10.dp.toPx(), santaBaseY - 40.dp.toPx()),
                end = Offset(santaX + 26.dp.toPx(), santaBaseY - 52.dp.toPx()),
                strokeWidth = 7.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = FurWhite,
                radius = 4.2.dp.toPx(),
                center = Offset(santaX + 27.dp.toPx(), santaBaseY - 53.dp.toPx())
            )
        }

        val santaHeadY = santaBaseY - 54.dp.toPx()
        drawCircle(color = SkinPeach, radius = 9.dp.toPx(), center = Offset(santaX, santaHeadY))
        drawCircle(color = FurWhite, radius = 8.5.dp.toPx(), center = Offset(santaX, santaHeadY + 7.dp.toPx()))
        drawCircle(color = Color(0xFF1A202C), radius = 1.4.dp.toPx(), center = Offset(santaX - 3.dp.toPx(), santaHeadY - 1.dp.toPx()))
        drawCircle(color = Color(0xFF1A202C), radius = 1.4.dp.toPx(), center = Offset(santaX + 3.dp.toPx(), santaHeadY - 1.dp.toPx()))
        drawCircle(color = SantaRed, radius = 9.5.dp.toPx(), center = Offset(santaX, santaHeadY - 8.dp.toPx()))
        drawRoundRect(
            color = FurWhite,
            topLeft = Offset(santaX - 11.dp.toPx(), santaHeadY - 8.dp.toPx())
