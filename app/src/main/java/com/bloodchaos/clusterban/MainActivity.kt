package com.bloodchaos.clusterban

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Люкс новогодняя палитра
private val ObsidianNight = Color(0xFF06090F)
private val EmeraldAbyss = Color(0xFF0A1B17)
private val VelvetDark = Color(0xFF080C14)
private val ChampagneGold = Color(0xFFEDD08A)
private val AntiqueGold = Color(0xFFD4AF37)
private val EmeraldGlow = Color(0xFF18C988)
private val RubyCrimson = Color(0xFFE5485D)
private val GlassCardDark = Color(0xFF101824)
private val GlassCardActive = Color(0xFF142821)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BloodchaosLuxuryApp()
        }
    }
}

private data class SnowFlake(
    val xRatio: Float,
    val speed: Float,
    val radius: Float,
    val swayAmp: Float,
    val phase: Float,
    val isGold: Boolean,
    val isStar: Boolean
)

@Composable
fun BloodchaosLuxuryApp() {
    val context = LocalContext.current
    val isVpnRunning by FilterState.isVpnRunning

    // Состояние праздничной открытки при входе
    var showGreetingCard by remember { mutableStateOf(true) }

    // Эффект салюта при нажатии на сцену с Дедом Морозом и Снегурочкой
    var burstTrigger by remember { mutableIntStateOf(0) }
    val burstProgress by animateFloatAsState(
        targetValue = if (burstTrigger > 0) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "burst"
    )
    LaunchedEffect(burstTrigger) {
        if (burstTrigger > 0) {
            delay(720)
            burstTrigger = 0
        }
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val intent = Intent(context, BlitzVpnService::class.java).apply {
                action = BlitzVpnService.ACTION_START
            }
            context.startService(intent)
        }
    }

    val daysUntilNewYear = remember {
        val today = LocalDate.now()
        val nextNewYear = LocalDate.of(today.year + 1, 1, 1)
        ChronoUnit.DAYS.between(today, nextNewYear).coerceAtLeast(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianNight, EmeraldAbyss, VelvetDark)
                )
            )
    ) {
        // Живой люкс снегопад по всему экрану
        LuxuryWinterParticles()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            // Шапка: Название + Кнопка открытки + Отсчет до Нового года
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GoldStarBadge(size = 13)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LUXURY WINTER 2027",
                            color = ChampagneGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Bloodchaos cluster ban",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Кнопка повторного открытия поздравительной открытки
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showGreetingCard = true },
                    shape = RoundedCornerShape(14.dp),
                    color = RubyCrimson.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎁",
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ChampagneGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ДО НГ",
                            color = ChampagneGold.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$daysUntilNewYear дн.",
                            color = ChampagneGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Интерактивная новогодняя сцена: Дед Мороз с мешком, Снегурочка, Ёлка и подарки
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        burstTrigger++
                    },
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0A141D).copy(alpha = 0.86f),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SantaAndSnegurochkaScene(
                        modifier = Modifier.fillMaxSize(),
                        celebrationBurst = if (burstTrigger > 0) (1f - burstProgress) else 0f
                    )
                    Text(
                        text = "Нажми на ёлку ✨",
                        color = ChampagneGold.copy(alpha = 0.65f),
                        fontSize = 10.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Статус локального VPN-фильтра
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (isVpnRunning) EmeraldGlow.copy(alpha = 0.12f) else GlassCardDark.copy(alpha = 0.85f),
                border = BorderStroke(
                    1.dp,
                    if (isVpnRunning) EmeraldGlow.copy(alpha = 0.55f) else ChampagneGold.copy(alpha = 0.28f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (isVpnRunning) EmeraldGlow else ChampagneGold)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isVpnRunning)
                            "VPN-фильтр активен. Перезапусти игру для входа на нужный кластер."
                        else
                            "Выбери кластеры ниже и включи защиту.",
                        color = Color(0xFFE7ECF2),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Быстрые пресеты
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetChip(
                    label = "Только RU C2",
                    modifier = Modifier.weight(1f),
                    onClick = { FilterState.allowOnlyCluster("login2.tanksblitz.ru") }
                )
                PresetChip(
                    label = "Только RU C3",
                    modifier = Modifier.weight(1f),
                    onClick = { FilterState.allowOnlyCluster("login3.tanksblitz.ru") }
                )
                PresetChip(
                    label = "Бан всех",
                    modifier = Modifier.weight(1f),
                    onClick = { FilterState.blockAllClusters() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Список кластеров RU C0 - RU C4 (без проверки пинга)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(FilterState.clusters) { cluster ->
                    val isBlocked = FilterState.blockedMap[cluster.host] == true
                    ClusterCard(
                        cluster = cluster,
                        isBlocked = isBlocked,
                        onToggle = {
                            FilterState.blockedMap[cluster.host] = !isBlocked
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Главная кнопка запуска / остановки VPN
            Button(
                onClick = {
                    if (isVpnRunning) {
                        val stopIntent = Intent(context, BlitzVpnService::class.java).apply {
                            action = BlitzVpnService.ACTION_STOP
                        }
                        context.startService(stopIntent)
                    } else {
                        val prepareIntent = VpnService.prepare(context)
                        if (prepareIntent != null) {
                            vpnPermissionLauncher.launch(prepareIntent)
                        } else {
                            val startIntent = Intent(context, BlitzVpnService::class.java).apply {
                                action = BlitzVpnService.ACTION_START
                            }
                            context.startService(startIntent)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(16.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isVpnRunning)
                                    listOf(Color(0xFF962534), RubyCrimson)
                                else
                                    listOf(AntiqueGold, ChampagneGold)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isVpnRunning) "ОСТАНОВИТЬ VPN-ФИЛЬТР" else "ЗАПУСТИТЬ VPN-ФИЛЬТР",
                        color = if (isVpnRunning) Color.White else Color(0xFF151109),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp
                    )
                }
            }
        }

        // Люкс новогодняя открытка при входе в приложение
        AnimatedVisibility(
            visible = showGreetingCard,
            enter = fadeIn(tween(350)) + scaleIn(initialScale = 0.9f, animationSpec = tween(350)),
            exit = fadeOut(tween(250)) + scaleOut(targetScale = 0.92f, animationSpec = tween(250))
        ) {
            NewYearGreetingOverlay(
                daysLeft = daysUntilNewYear,
                onDismiss = {
                    showGreetingCard = false
                    burstTrigger++
                }
            )
        }
    }
}

@Composable
private fun NewYearGreetingOverlay(
    daysLeft: Long,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD904070D))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(28.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0D1622),
            border = BorderStroke(1.5.dp, ChampagneGold)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF16241F),
                                Color(0xFF0D1520),
                                Color(0xFF1B1216)
                            )
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "✦ С НАСТУПАЮЩИМ 2027 ГОДОМ ✦",
                    color = ChampagneGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.8.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Bloodchaos cluster ban",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Мини-открытка с Дедом Морозом и Снегурочкой прямо внутри поздравления
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF081018),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f))
                ) {
                    SantaAndSnegurochkaScene(modifier = Modifier.fillMaxSize())
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Пусть в новом году бои проходят без лагов, команды радуют победами, а любимый кластер всегда пускает с первой секунды!",
                    color = Color(0xFFE2E8F0),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ChampagneGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "До боя курантов осталось: $daysLeft дн.",
                        color = ChampagneGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(AntiqueGold, ChampagneGold)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ЗАБРАТЬ ПОДАРОК И ВОЙТИ ✨",
                            color = Color(0xFF151109),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = GlassCardDark.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.28f))
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = ChampagneGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ClusterCard(
    cluster: ClusterInfo,
    isBlocked: Boolean,
    onToggle: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isBlocked) RubyCrimson.copy(alpha = 0.45f) else ChampagneGold,
        label = "cardBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isBlocked) GlassCardDark.copy(alpha = 0.82f) else GlassCardActive.copy(alpha = 0.94f),
        label = "cardBg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggle() },
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isBlocked) 1.dp else 1.5.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (isBlocked) RubyCrimson.copy(alpha = 0.16f)
                            else ChampagneGold.copy(alpha = 0.20f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBlocked) "✕" else "🎁",
                        color = if (isBlocked) RubyCrimson else ChampagneGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cluster.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = cluster.region,
                            color = ChampagneGold.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${cluster.host}:20016",
                        color = Color(0xFF93A1B2),
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (isBlocked) "ЗАБЛОКИРОВАН" else "ДОСТУПЕН",
                color = if (isBlocked) RubyCrimson else EmeraldGlow,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp
            )
        }
    }
}

@Composable
private fun GoldStarBadge(size: Int) {
    Canvas(modifier = Modifier.size(size.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension / 2f
        val innerR = outerR * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = -PI / 2.0 + i * (PI / 5.0)
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = ChampagneGold)
    }
}

@Composable
private fun LuxuryWinterParticles() {
    val flakes = remember {
        List(52) {
            SnowFlake(
                xRatio = Random.nextFloat(),
                speed = 0.14f + Random.nextFloat() * 0.34f,
                radius = 1.6f + Random.nextFloat() * 2.6f,
                swayAmp = 6f + Random.nextFloat() * 14f,
                phase = Random.nextFloat(),
                isGold = Random.nextFloat() > 0.42f,
                isStar = Random.nextFloat() > 0.76f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "winter_snow")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "winter_progress"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        flakes.forEach { f ->
            val yRatio = (f.phase + progress * (f.speed * 3f)) % 1f
            val sway = sin((yRatio + f.phase) * PI * 4.0).toFloat() * f.swayAmp.dp.toPx()
            val x = (size.width * f.xRatio + sway).coerceIn(0f, size.width)
            val y = size.height * yRatio
            val color = if (f.isGold) {
                ChampagneGold.copy(alpha = 0.46f)
            } else {
                Color.White.copy(alpha = 0.28f)
            }

            if (f.isStar) {
                val r = (f.radius * 1.5f).dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(x - r, y),
                    end = Offset(x + r, y),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawLine(
                    color = color,
                    start = Offset(x, y - r),
                    end = Offset(x, y + r),
                    strokeWidth = 1.2.dp.toPx()
                )
            } else {
                drawCircle(
                    color = color,
                    radius = f.radius.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}
