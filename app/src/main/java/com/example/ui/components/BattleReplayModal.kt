package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.LocalAppStrings
import com.example.model.MailMessage
import com.example.model.WorldNodeType
import com.example.ui.art.EnemyMonsterPortrait
import com.example.ui.art.HeroPortraitArt
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

private const val REPLAY_TOTAL_MS = 6000

@Composable
fun BattleReplayModal(
    mail: MailMessage,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    var elapsedMs by remember(mail.id) { mutableLongStateOf(0L) }
    var clashSeeds by remember(mail.id) {
        mutableStateOf(List(24) { Random(it).nextInt(100) })
    }

    LaunchedEffect(mail.id) {
        val step = 60L
        while (elapsedMs < REPLAY_TOTAL_MS) {
            delay(step)
            elapsedMs += step
        }
    }

    val enemyPortraitUnit = when (mail.replayNodeType) {
        WorldNodeType.YETI_BOSS -> "e_boss"
        WorldNodeType.FROST_BEAST -> "e_front_2"
        WorldNodeType.POLAR_BEAR -> "e_back_1"
        else -> "e_front_2"
    }
    val enemyAccent = when (mail.replayNodeType) {
        WorldNodeType.YETI_BOSS -> MythicPurple
        WorldNodeType.POLAR_BEAR -> IceCyan
        else -> CrimsonAlert
    }

    val progress = (elapsedMs / REPLAY_TOTAL_MS.toFloat()).coerceIn(0f, 1f)
    val allyStrength = if (mail.replayEnemyPower > 0) {
        (mail.replayAllyPower.toFloat() / (mail.replayAllyPower + mail.replayEnemyPower)).coerceIn(0.2f, 0.8f)
    } else 0.5f
    val allyHealth = if (mail.isVictory == true) (1f - progress * (1f - allyStrength))
    else (1f - progress * 1f).coerceAtLeast(0.12f)
    val enemyHealth = if (mail.isVictory == true) (1f - progress).coerceAtLeast(0f)
    else (1f - progress * allyStrength).coerceAtLeast(0.12f)
    val replayDone = elapsedMs >= REPLAY_TOTAL_MS

    val animAllyHealth by animateFloatAsState(allyHealth, tween(120), label = "replayAllyHp")
    val animEnemyHealth by animateFloatAsState(enemyHealth, tween(120), label = "replayEnemyHp")
    val clash by rememberInfiniteTransition(label = "replayClash").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "replayClashPhase"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateAbyss.copy(alpha = 0.88f))
                .padding(horizontal = 12.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .fillMaxHeight(0.9f)
                    .testTag("battle_replay_modal"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(
                    1.8.dp,
                    Brush.linearGradient(listOf(WarmGold, if (mail.isVictory == true) EmeraldSafe else CrimsonAlert, IceCyan))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🎬", fontSize = 18.sp)
                            Text(
                                text = str.replayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SlateCard)
                                .testTag("battle_replay_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = str.close, tint = FrostWhite)
                        }
                    }

                    // Arena: allies left vs enemy right with clash sparks
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF12325A), Color(0xFF0A1B33), Color(0xFF123A2E))
                                )
                            )
                            .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                            .testTag("battle_replay_arena")
                    ) {
                        // Ally side
                        Row(
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (mail.replayHeroIds.take(3).ifEmpty { listOf("h_sergey", "h_molly") }).forEach { heroId ->
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, IceCyan.copy(alpha = 0.8f), CircleShape)
                                ) {
                                    HeroPortraitArt(
                                        heroId = heroId,
                                        heroClass = com.example.model.HeroClass.INFANTRY,
                                        rarity = com.example.model.HeroRarity.EPIC,
                                        accentColor = IceCyan,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        // Clash sparks in the middle
                        if (!replayDone) {
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(width = 70.dp, height = 130.dp)
                            ) {
                                repeat(5) { i ->
                                    val seed = clashSeeds[(i * 3 + (clash * 12).roundToInt()) % clashSeeds.size]
                                    val y = size.height * (0.15f + (seed / 100f) * 0.7f)
                                    val x = size.width * (0.3f + (seed % 40) / 100f)
                                    drawLine(
                                        color = if (seed % 2 == 0) FrostWhite else FurnaceAmber,
                                        start = Offset(x - 14f, y),
                                        end = Offset(x + 14f, y + (seed % 20) - 10f),
                                        strokeWidth = 3f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        // Enemy side
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 10.dp)
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(2.dp, CrimsonAlert.copy(alpha = 0.8f), CircleShape)
                        ) {
                            EnemyMonsterPortrait(
                                unitId = enemyPortraitUnit,
                                accentColor = enemyAccent,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Outcome banner
                        if (replayDone) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (mail.isVictory == true) EmeraldSafe.copy(alpha = 0.92f)
                                        else CrimsonAlert.copy(alpha = 0.92f)
                                    )
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                                    .testTag("battle_replay_outcome")
                            ) {
                                Text(
                                    text = if (mail.isVictory == true) str.replayOutcomeVictory else str.replayOutcomeDefeat,
                                    color = SlateAbyss,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Text(
                                text = if (progress < 0.55f) str.replayPhaseClash else str.replayPhaseResolve,
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                                fontSize = 11.sp,
                                color = IceGlow
                            )
                        }
                    }

                    // Health bars
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReplayHealthBar(label = if (str.isRtl) "حرس الشمس" else "Sun Guard", value = animAllyHealth, color = EmeraldSafe)
                        ReplayHealthBar(
                            label = if (str.isRtl) mail.replayEnemyNameAr.ifEmpty { "العدو" } else mail.replayEnemyNameEn.ifEmpty { "Enemy" },
                            value = animEnemyHealth,
                            color = CrimsonAlert
                        )
                    }

                    // Summary stats from the battle log
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (mail.replayAllyPower > 0 || mail.replayEnemyPower > 0) {
                                Text(
                                    text = "${str.power}: ${mail.replayAllyPower} vs ${mail.replayEnemyPower}",
                                    fontSize = 12.sp,
                                    color = WarmGold
                                )
                            }
                            if (mail.replayTroops > 0) {
                                val injuredLabel = if (str.isRtl) "الإصابات" else "Injured"
                                val injuredPart = if (mail.replayInjured > 0) " • $injuredLabel: ${mail.replayInjured}" else ""
                                Text(
                                    text = "${str.replayTroopsLine}: ${mail.replayTroops}$injuredPart",
                                    fontSize = 12.sp,
                                    color = MistText
                                )
                            }
                            val lootEn = mail.detailLinesEn.lastOrNull { it.startsWith("Rewards:") } ?: ""
                            val lootAr = mail.detailLinesAr.lastOrNull { it.startsWith("الغنائم") } ?: ""
                            val loot = if (str.isRtl) lootAr else lootEn
                            if (loot.isNotBlank()) {
                                Text(text = loot, fontSize = 12.sp, color = EmeraldSafe)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplayHealthBar(label: String, value: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, color = FrostWhite)
            Text("${(value * 100).roundToInt()}%", fontSize = 11.sp, color = color)
        }
        LinearProgressIndicator(
            progress = { value.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = SlateAbyss
        )
    }
}
