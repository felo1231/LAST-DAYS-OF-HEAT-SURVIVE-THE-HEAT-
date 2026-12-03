package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameCatalog
import com.example.localization.LocalAppStrings
import com.example.model.CitadelArchetype
import com.example.model.GameState
import com.example.model.WorldCitadel
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun WorldEventsModal(
    state: GameState,
    otherCitadels: List<WorldCitadel>,
    onLocateCoords: (Float, Float) -> Unit,
    onClaimMilestone: (claimKey: String, gems: Int, coal: Int, goldKeys: Int, speedupMin: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val cycleIdx = GameCatalog.currentBiweeklyCycleIndex(nowMs)
    val civPhase = GameCatalog.currentCivBattlePhase(nowMs)
    val civRemSec = GameCatalog.biweeklyPhaseRemainingSec(nowMs)
    val fortRemSec = GameCatalog.weeklyFortressRemainingSec(nowMs)
    val eventPoints = GameCatalog.computeWorldEventPoints(state)

    val fortresses = remember {
        GameCatalog.npcCitadels.filter { it.archetype == CitadelArchetype.FORTRESS }
    }
    val cannons = remember {
        GameCatalog.npcCitadels.filter { it.archetype == CitadelArchetype.CANNON }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateAbyss.copy(alpha = 0.86f))
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxHeight(0.92f)
                    .testTag("world_events_modal"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.8.dp, Brush.linearGradient(listOf(WarmGold, FurnaceOrange, IceCyan)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = WarmGold)
                            Column {
                                Text(
                                    text = str.worldEventsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${str.worldEventPointsLabel}: $eventPoints",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IceGlow
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SlateCard)
                                .testTag("world_events_close")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = str.close, tint = FrostWhite)
                        }
                    }

                    // 1. Bi-Weekly Civilization Citadel & 4 Cannons Event
                    val civStatusLabel = when (civPhase) {
                        1 -> if (str.isRtl) "🔥 المعركة مفتوحة الآن!" else "🔥 Battle Active Now!"
                        2 -> if (str.isRtl) "🛡 فترة الحماية والسيطرة" else "🛡 Occupation Shield"
                        else -> if (str.isRtl) "⏳ مرحلة التحضير والتعبئة" else "⏳ Preparation Phase"
                    }
                    val civStatusColor = when (civPhase) {
                        1 -> CrimsonAlert
                        2 -> NileTurquoise
                        else -> WarmGold
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.4.dp, WarmGold.copy(alpha = 0.85f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🏛 ${str.worldEventCivTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                EventPill(str.worldEventBiweeklyTag, FurnaceOrange)
                            }
                            Text(text = str.worldEventCivDesc, style = MaterialTheme.typography.bodySmall, color = MistText)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = civStatusLabel, style = MaterialTheme.typography.labelMedium, color = civStatusColor, fontWeight = FontWeight.Bold)
                                Text(text = "⏱ ${formatEventDuration(civRemSec)}", style = MaterialTheme.typography.labelSmall, color = IceGlow)
                            }

                            // 4 Defense Cannons chips
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                cannons.forEach { c ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SlateSurface)
                                            .border(1.dp, FurnaceOrange.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 4.dp, vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "💥 ${if (str.isRtl) c.nameAr.substringAfter(" ") else c.nameEn.substringBefore(" ")}",
                                            fontSize = 9.sp,
                                            color = PapyrusCream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onLocateCoords(0.50f, 0.50f)
                                    onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 44.dp).testTag("locate_civ_citadel_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${str.worldLocateBtn}: ${str.worldCivCitadel} (X:1000 Y:1000)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    // 2. Fortress Showdown Event (Weekly / Bi-Weekly)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.2.dp, NileTurquoise.copy(alpha = 0.8f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🛡 ${str.worldEventFortTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NileTurquoise,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(text = "⏱ ${formatEventDuration(fortRemSec)}", style = MaterialTheme.typography.labelSmall, color = IceGlow)
                            }
                            Text(text = str.worldEventFortDesc, style = MaterialTheme.typography.bodySmall, color = MistText)

                            fortresses.forEach { fort ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SlateSurface)
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color(fort.bannerColorHex), modifier = Modifier.size(18.dp))
                                        Column {
                                            Text(
                                                text = if (str.isRtl) fort.nameAr else fort.nameEn,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = FrostWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "X:${(fort.posX * 2000).toInt()} Y:${((1f - fort.posY) * 2000).toInt()} • ⚔ ${fort.power}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MistText
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onLocateCoords(fort.posX, fort.posY)
                                            onDismiss()
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text(str.worldLocateBtn, fontSize = 11.sp, color = NileTurquoise)
                                    }
                                }
                            }
                        }
                    }

                    // 3. Bi-Weekly Real Castles Clash Milestones
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.2.dp, EpicViolet.copy(alpha = 0.8f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🏰 ${str.worldEventCastleTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EpicViolet,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                EventPill(str.worldEventBiweeklyTag, EpicViolet)
                            }
                            Text(text = str.worldEventCastleDesc, style = MaterialTheme.typography.bodySmall, color = MistText)

                            val milestones = listOf(
                                Triple("evt_${cycleIdx}_m1", 300, Triple(200, 400, 0)),
                                Triple("evt_${cycleIdx}_m2", 900, Triple(400, 0, 2)),
                                Triple("evt_${cycleIdx}_m3", 2000, Triple(800, 600, 3))
                            )
                            milestones.forEach { (key, reqPts, rewards) ->
                                val (gems, coal, keys) = rewards
                                val claimed = state.quests.claimedChapterMissions.contains(key)
                                val unlocked = eventPoints >= reqPts
                                val speedup = if (reqPts >= 2000) 30 else 0

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SlateSurface)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "$reqPts ${str.worldEventPointsLabel}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (unlocked) WarmGold else FrostWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val rewardLine = buildString {
                                            append("+$gems 💎")
                                            if (coal > 0) append("  +$coal 🔥")
                                            if (keys > 0) append("  +$keys 🔑")
                                            if (speedup > 0) append("  +${speedup}m ⚡")
                                        }
                                        Text(text = rewardLine, style = MaterialTheme.typography.labelSmall, color = EmeraldSafe)
                                    }

                                    Button(
                                        onClick = { onClaimMilestone(key, gems, coal, keys, speedup) },
                                        enabled = unlocked && !claimed,
                                        modifier = Modifier.defaultMinSize(minHeight = 40.dp).testTag("claim_world_evt_$reqPts"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (claimed) SlateElevated else WarmGold,
                                            contentColor = SlateAbyss
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = when {
                                                claimed -> str.claimed
                                                unlocked -> str.claim
                                                else -> "$eventPoints/$reqPts"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (otherCitadels.isNotEmpty()) {
                                val target = otherCitadels.first()
                                OutlinedButton(
                                    onClick = {
                                        onLocateCoords(target.mapX.toFloat(), target.mapY.toFloat())
                                        onDismiss()
                                    },
                                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp)
                                ) {
                                    Text(
                                        text = "${str.worldLocateBtn}: ${target.chiefName} (${otherCitadels.size})",
                                        color = NileTurquoise,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.22f))
            .border(1.dp, color.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 10.sp, color = color, fontWeight = FontWeight.Bold)
    }
}

fun formatEventDuration(totalSec: Long): String {
    val s = totalSec.coerceAtLeast(0L)
    val days = s / 86400L
    val hours = (s % 86400L) / 3600L
    val mins = (s % 3600L) / 60L
    val secs = s % 60L
    return if (days > 0) {
        "${days}d ${hours.toString().padStart(2, '0')}:${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    } else {
        "${hours.toString().padStart(2, '0')}:${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    }
}
