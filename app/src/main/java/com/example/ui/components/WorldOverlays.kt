package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.localization.LocalAppStrings
import com.example.model.MiniMarchBattle
import com.example.model.WorldNodeType
import com.example.ui.art.FramedHeroAvatar
import com.example.ui.art.WorldLivingCreatureArt
import com.example.ui.art.WorldResourceMineArt
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Compact Live Skirmish / Gathering View floating cleanly on the World Map whenever a march is dispatched.
 */
@Composable
fun MiniBattleOverlayCard(
    battle: MiniMarchBattle,
    onOpenMailbox: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val str = LocalAppStrings.current
    val inf = rememberInfiniteTransition(label = "miniBattle")
    val clashAnim by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750, easing = LinearEasing), RepeatMode.Restart),
        label = "clashAnim"
    )
    val lungePx = (sin(clashAnim * 2f * PI).toFloat() * 6f)

    val progress = ((battle.maxPhaseSec - battle.phaseSec.coerceAtLeast(0)).toFloat() / battle.maxPhaseSec.coerceAtLeast(1))
        .coerceIn(0f, 1f)
    val finished = battle.phaseSec <= 0

    val allyHpPct = if (battle.isGathering) 1f else if (battle.isVictory) {
        1f - progress * 0.18f
    } else {
        (1f - progress * 0.85f).coerceAtLeast(0.12f)
    }
    val enemyHpPct = if (battle.isGathering) {
        (1f - progress).coerceAtLeast(0f)
    } else if (battle.isVictory) {
        (1f - progress).coerceAtLeast(0f)
    } else {
        (1f - progress * 0.35f).coerceAtLeast(0.45f)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .testTag("mini_battle_overlay"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateAbyss.copy(alpha = 0.94f)),
        border = BorderStroke(
            width = 1.6.dp,
            color = when {
                finished && battle.isVictory -> EmeraldSafe
                finished && !battle.isVictory -> CrimsonAlert
                battle.isGathering -> NileTurquoise
                else -> WarmGold
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (battle.isGathering) "⛏ ${str.miniGatherTitle}" else "⚔ ${str.miniBattleTitle}",
                        fontSize = 11.sp,
                        color = WarmGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${if (str.isRtl) battle.targetNameAr else battle.targetNameEn}",
                        fontSize = 10.5.sp,
                        color = FrostWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(SlateCard)
                ) {
                    Icon(Icons.Default.Close, contentDescription = str.close, tint = MistText, modifier = Modifier.size(15.dp))
                }
            }

            // Live Animated Mini Arena Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF28191D))
                        )
                    )
                    .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                // Spark & Slash Canvas between squads
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midX = size.width * 0.50f
                    val midY = size.height * 0.50f
                    if (!finished) {
                        val sparkColor = if (battle.isGathering) NileTurquoise else FurnaceAmber
                        drawLine(
                            color = sparkColor.copy(alpha = 0.90f),
                            start = Offset(midX - 18f, midY - 12f + lungePx * 1.4f),
                            end = Offset(midX + 18f, midY + 12f - lungePx * 1.4f),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = FrostWhite.copy(alpha = 0.85f),
                            start = Offset(midX - 18f, midY + 12f),
                            end = Offset(midX + 18f, midY - 12f),
                            strokeWidth = 2.5f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            brush = Brush.radialGradient(listOf(FrostWhite, sparkColor, Color.Transparent)),
                            radius = 18f * (0.65f + 0.35f * clashAnim),
                            center = Offset(midX, midY)
                        )
                    }
                }

                // Left: Heroes & Guards + HP Bar
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).width(126.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-6).dp),
                        modifier = Modifier.offset(x = if (!finished) lungePx.dp else 0.dp)
                    ) {
                        battle.heroIds.take(3).forEach { hid ->
                            FramedHeroAvatar(heroId = hid, frameStyle = "ROYAL_GOLD", size = 28.dp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "🛡 ${battle.troopCount}",
                            fontSize = 9.5.sp,
                            color = IceGlow,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { allyHpPct },
                        color = EmeraldSafe,
                        trackColor = SlateAbyss,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                }

                // Right: Beast / Giant Boss / Mine Target + HP Bar
                Column(
                    modifier = Modifier.align(Alignment.CenterEnd).width(126.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.offset(x = if (!finished) (-lungePx).dp else 0.dp)
                    ) {
                        Text(
                            text = "${str.levelShort}.${battle.level}",
                            fontSize = 9.5.sp,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                        Box(modifier = Modifier.size(34.dp)) {
                            if (battle.isGathering) {
                                WorldResourceMineArt(type = battle.nodeType, animPhase = clashAnim * 6.28f, modifier = Modifier.fillMaxSize())
                            } else {
                                WorldLivingCreatureArt(type = battle.nodeType, animPhase = clashAnim * 6.28f, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { enemyHpPct },
                        color = if (battle.isGathering) NileTurquoise else CrimsonAlert,
                        trackColor = SlateAbyss,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                }
            }

            // Status Footer & Open Report Shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val statusText = when {
                    !finished && battle.isGathering -> "${str.miniGatherTitle}... ${battle.phaseSec}s"
                    !finished -> "${str.miniBattleClash} (${battle.phaseSec}s)"
                    battle.isVictory -> "🏆 ${str.miniBattleVictory} • ${if (str.isRtl) battle.lootSummaryAr else battle.lootSummaryEn}"
                    else -> "🛡 ${str.miniBattleDefeat} • ${if (str.isRtl) battle.lootSummaryAr else battle.lootSummaryEn}"
                }
                Text(
                    text = statusText,
                    fontSize = 10.sp,
                    color = if (finished && !battle.isVictory) CrimsonAlert else EmeraldSafe,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateCard)
                        .border(1.dp, WarmGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .clickable { onOpenMailbox() }
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = WarmGold, modifier = Modifier.size(12.dp))
                    Text(str.miniBattleViewReport, fontSize = 9.5.sp, color = WarmGold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Whiteout-Survival style World Radar Scanner allowing players to locate/spawn:
 * - Wild Beasts (Lv.1..40)
 * - Giant Bosses (Lv.1..15)
 * - Diverse Resource Mines (Coal / Timber / Iron Lv.1..8)
 */
@Composable
fun WorldRadarSearchDialog(
    onScanAndJump: (WorldNodeType, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    var categoryIdx by remember { mutableIntStateOf(0) } // 0=Beasts 1..40, 1=Giant Bosses 1..15, 2=Mines 1..8
    var beastType by remember { mutableStateOf(WorldNodeType.POLAR_BEAR) }
    var beastLevel by remember { mutableIntStateOf(10) }
    var bossLevel by remember { mutableIntStateOf(5) }
    var mineType by remember { mutableStateOf(WorldNodeType.COAL_VEIN) }
    var mineLevel by remember { mutableIntStateOf(4) }

    val selectedType = when (categoryIdx) {
        0 -> beastType
        1 -> WorldNodeType.YETI_BOSS
        else -> mineType
    }
    val selectedLevel = when (categoryIdx) {
        0 -> beastLevel
        1 -> bossLevel
        else -> mineLevel
    }
    val maxLevel = when (categoryIdx) {
        0 -> 40
        1 -> 15
        else -> 8
    }
    val estPower = GameCatalog.worldNodePowerReq(selectedType, selectedLevel)
    val estYield = GameCatalog.worldNodeResourceYield(selectedType, selectedLevel)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Search, contentDescription = null, tint = WarmGold)
                Text(str.worldSearchTitle, color = WarmGold, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Category Selector
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        0 to str.worldSearchBeasts40,
                        1 to str.worldSearchBosses15,
                        2 to str.worldSearchMines8
                    ).forEach { (idx, label) ->
                        val active = categoryIdx == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) WarmGold else SlateSurface)
                                .border(1.dp, if (active) WarmGold else SlateBorder, RoundedCornerShape(10.dp))
                                .clickable { categoryIdx = idx }
                                .padding(horizontal = 4.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 9.5.sp,
                                color = if (active) SlateAbyss else FrostWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Sub-type selector for Beasts (Crocodile vs Anubis) or Mines (Coal / Wood / Iron)
                if (categoryIdx == 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(WorldNodeType.POLAR_BEAR, WorldNodeType.FROST_BEAST).forEach { bt ->
                            val sel = beastType == bt
                            OutlinedButton(
                                onClick = { beastType = bt },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (sel) NileTurquoise.copy(alpha = 0.22f) else SlateSurface
                                )
                            ) {
                                Text(str.nodeName(bt), fontSize = 10.sp, color = if (sel) NileTurquoise else FrostWhite, maxLines = 1)
                            }
                        }
                    }
                } else if (categoryIdx == 2) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            WorldNodeType.COAL_VEIN,
                            WorldNodeType.ANCIENT_TIMBER,
                            WorldNodeType.IRON_DEPOSIT
                        ).forEach { mt ->
                            val sel = mineType == mt
                            OutlinedButton(
                                onClick = { mineType = mt },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (sel) WarmGold.copy(alpha = 0.22f) else SlateSurface
                                )
                            ) {
                                Text(str.nodeName(mt), fontSize = 9.5.sp, color = if (sel) WarmGold else FrostWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // Level Stepper & Slider (Lv.1..40 / Lv.1..15 / Lv.1..8)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            when (categoryIdx) {
                                0 -> beastLevel = (beastLevel - 1).coerceAtLeast(1)
                                1 -> bossLevel = (bossLevel - 1).coerceAtLeast(1)
                                else -> mineLevel = (mineLevel - 1).coerceAtLeast(1)
                            }
                        },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(SlateSurface)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null, tint = FrostWhite)
                    }
                    Text(
                        text = "${str.levelShort}. $selectedLevel / $maxLevel",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmGold,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            when (categoryIdx) {
                                0 -> beastLevel = (beastLevel + 1).coerceAtMost(40)
                                1 -> bossLevel = (bossLevel + 1).coerceAtMost(15)
                                else -> mineLevel = (mineLevel + 1).coerceAtMost(8)
                            }
                        },
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(SlateSurface)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = FrostWhite)
                    }
                }

                Slider(
                    value = selectedLevel.toFloat(),
                    onValueChange = { v ->
                        val lv = v.roundToInt().coerceIn(1, maxLevel)
                        when (categoryIdx) {
                            0 -> beastLevel = lv
                            1 -> bossLevel = lv
                            else -> mineLevel = lv
                        }
                    },
                    valueRange = 1f..maxLevel.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = WarmGold, activeTrackColor = NileTurquoise)
                )

                Text(
                    text = if (categoryIdx == 2) {
                        "⛏ +$estYield • ⚔ ${formatCompact(estPower)}"
                    } else {
                        "⚔ Req Power: ${formatCompact(estPower)} • 🎁 +$estYield"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = IceGlow
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onScanAndJump(selectedType, selectedLevel) },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("radar_scan_confirm_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
            ) {
                Text(str.worldSearchSpawnBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(str.close, color = MistText)
            }
        }
    )
}
