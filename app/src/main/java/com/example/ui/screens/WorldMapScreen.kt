package com.example.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.localization.LocalAppStrings
import com.example.model.*
import com.example.ui.art.CivilizationCitadelWorldArt
import com.example.ui.art.DefenseCannonWorldArt
import com.example.ui.art.FortressWorldArt
import com.example.ui.art.FramedHeroAvatar
import com.example.ui.art.IsometricCitadelWorldArt
import com.example.ui.art.WorldLivingCreatureArt
import com.example.ui.art.WorldResourceMineArt
import com.example.ui.art.drawLivingNileTerrain
import com.example.ui.components.MiniBattleOverlayCard
import com.example.ui.components.WorldEventsModal
import com.example.ui.components.WorldRadarSearchDialog
import com.example.ui.components.formatCompact
import com.example.ui.components.formatEventDuration
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class WorldMapFilter { ALL, CASTLES, FORTRESSES, BEASTS, MINES }

private const val CIV_CITADEL_X = 0.50f
private const val CIV_CITADEL_Y = 0.50f
private const val MIN_ZOOM = 0.40f
private const val MAX_ZOOM = 1.45f

@Composable
fun WorldMapScreen(
    state: GameState,
    currentUserId: String?,
    worldCitadels: List<WorldCitadel>,
    alliances: List<AllianceInfo>,
    selectedNodeId: String?,
    activeMiniBattle: MiniMarchBattle?,
    onSelectNode: (String?) -> Unit,
    onDispatchMarch: (String) -> Unit,
    onScanTarget: (WorldNodeType, Int) -> WorldNode,
    onDismissMiniBattle: () -> Unit,
    onOpenMailbox: () -> Unit,
    onOpenAllianceModal: () -> Unit,
    onDispatchCitadelExpedition: (String, NpcCitadelInfo?, WorldCitadel?) -> Unit,
    onOpenSignIn: () -> Unit,
    onClaimWorldEventReward: (String, Int, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val str = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxMarches = GameCatalog.maxMarchSlots(state)
    val selectedNode = state.worldNodes.firstOrNull { it.id == selectedNodeId }
    var selectedNpcCitadel by remember { mutableStateOf<NpcCitadelInfo?>(null) }
    var selectedCloudCitadel by remember { mutableStateOf<WorldCitadel?>(null) }
    var scoutReportText by remember { mutableStateOf<String?>(null) }
    var activeFilter by remember { mutableStateOf(WorldMapFilter.ALL) }
    var showEventsModal by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showRadarSearchDialog by remember { mutableStateOf(false) }
    val unreadMailCount = remember(state.mailInbox) {
        state.mailInbox.count { !it.read }
    }

    val (homeX, homeY) = remember(currentUserId) {
        currentUserId?.let { GameCatalog.citadelCoordsFor(it) } ?: (0.29f to 0.72f)
    }

    // Real player citadels only (from Firestore world_citadels)
    val otherCitadels = remember(worldCitadels, currentUserId) {
        worldCitadels.filter { currentUserId == null || it.userId != currentUserId }.take(40)
    }

    // Live bi-weekly event timer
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
    val eventPoints = GameCatalog.computeWorldEventPoints(state)
    val hasClaimableEventReward = remember(state.quests.claimedChapterMissions, eventPoints, cycleIdx) {
        listOf(300 to "evt_${cycleIdx}_m1", 900 to "evt_${cycleIdx}_m2", 2000 to "evt_${cycleIdx}_m3")
            .any { (req, key) -> eventPoints >= req && !state.quests.claimedChapterMissions.contains(key) }
    }

    val camX = remember { Animatable(homeX) }
    val camY = remember { Animatable(homeY) }
    val zoomAnim = remember { Animatable(0.78f) }

    // Keep camera centered on player's cloud home coords when signing in
    LaunchedEffect(homeX, homeY) {
        camX.animateTo(homeX, tween(320))
        camY.animateTo(homeY, tween(320))
    }

    val infinite = rememberInfiniteTransition(label = "worldAnim")
    val roamPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "roamPhase"
    )
    val dashOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "dashOffset"
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "wavePhase"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateAbyss)
    ) {
        // Header strip with Alliance Hub CTA & March Counter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Public, contentDescription = null, tint = NileTurquoise)
                Text(
                    text = str.worldMapTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Compact Mailbox Button with Unread Badge
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SlateCard)
                        .border(1.2.dp, if (unreadMailCount > 0) FurnaceOrange else NileTurquoise.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .clickable { onOpenMailbox() }
                        .testTag("world_mailbox_button")
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Email, contentDescription = str.mailTitle, tint = WarmGold, modifier = Modifier.size(15.dp))
                        if (unreadMailCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(CrimsonAlert)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(unreadMailCount.toString(), fontSize = 9.sp, color = FrostWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (state.allianceTag.isNotBlank()) WarmGold.copy(alpha = 0.16f) else SlateCard)
                        .border(1.2.dp, WarmGold.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                        .clickable { onOpenAllianceModal() }
                        .testTag("world_alliance_button")
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Groups, contentDescription = str.allianceTitle, tint = WarmGold, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (state.allianceTag.isNotBlank()) "[${state.allianceTag}]" else str.allianceTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SlateCard)
                        .border(1.dp, IceCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${state.marches.size}/$maxMarches",
                        style = MaterialTheme.typography.labelSmall,
                        color = IceGlow
                    )
                }
            }
        }

        // Rebuilt Expansive 2000x2000 Nile World Map Viewport (Pinch-to-Zoom + Pan + Radar + Coords Jumper)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
        ) {
            val viewportW = constraints.maxWidth.toFloat()
            val viewportH = constraints.maxHeight.toFloat()

            // Expansive 3200dp x 3200dp world canvas mapped to X:0..2000, Y:0..2000
            val worldBaseWDp = 3200.dp
            val worldBaseHDp = 3200.dp
            val baseWorldPx = with(density) { worldBaseWDp.toPx() }
            val currentZoom = zoomAnim.value.coerceIn(MIN_ZOOM, MAX_ZOOM)
            val scaledWDp = worldBaseWDp * currentZoom
            val scaledHDp = worldBaseHDp * currentZoom
            val worldW = (baseWorldPx * currentZoom).coerceAtLeast(viewportW)
            val worldH = (baseWorldPx * currentZoom).coerceAtLeast(viewportH)

            val minCamX = (viewportW * 0.5f / worldW).coerceAtMost(0.49f)
            val maxCamX = (1f - viewportW * 0.5f / worldW).coerceAtLeast(0.51f)
            val minCamY = (viewportH * 0.5f / worldH).coerceAtMost(0.49f)
            val maxCamY = (1f - viewportH * 0.5f / worldH).coerceAtLeast(0.51f)

            val translateX = (viewportW * 0.5f - worldW * camX.value)
                .coerceIn(viewportW - worldW, 0f)
            val translateY = (viewportH * 0.5f - worldH * camY.value)
                .coerceIn(viewportH - worldH, 0f)

            val gpsX = (camX.value * 2000f).roundToInt().coerceIn(1, 2000)
            val gpsY = ((1f - camY.value) * 2000f).roundToInt().coerceIn(1, 2000)
            val distFromCore = hypot(camX.value - CIV_CITADEL_X, camY.value - CIV_CITADEL_Y)
            val zoneLabel = when {
                distFromCore <= 0.17f -> str.worldZoneCore
                distFromCore <= 0.37f -> str.worldZoneMid
                else -> str.worldZoneOuter
            }
            val zoneColor = when {
                distFromCore <= 0.17f -> WarmGold
                distFromCore <= 0.37f -> NileTurquoise
                else -> IceGlow
            }
            val distFromHome = hypot(camX.value - homeX, camY.value - homeY)
            val homeDistanceMeters = (distFromHome * 2000f).roundToInt()

            // Smooth Pinch-to-Zoom + Drag-to-Pan surface
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(viewportW, viewportH, baseWorldPx) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scope.launch {
                                val nextZoom = (zoomAnim.value * zoom).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                zoomAnim.snapTo(nextZoom)
                                val dynWorldW = (baseWorldPx * nextZoom).coerceAtLeast(viewportW)
                                val dynWorldH = (baseWorldPx * nextZoom).coerceAtLeast(viewportH)
                                val dMinX = (viewportW * 0.5f / dynWorldW).coerceAtMost(0.49f)
                                val dMaxX = (1f - viewportW * 0.5f / dynWorldW).coerceAtLeast(0.51f)
                                val dMinY = (viewportH * 0.5f / dynWorldH).coerceAtMost(0.49f)
                                val dMaxY = (1f - viewportH * 0.5f / dynWorldH).coerceAtLeast(0.51f)
                                camX.snapTo((camX.value - pan.x / dynWorldW).coerceIn(dMinX, dMaxX))
                                camY.snapTo((camY.value - pan.y / dynWorldH).coerceIn(dMinY, dMaxY))
                            }
                        }
                    }
            ) {
                // Full Interactive World Layer — Crisp Multi-Biome 3-Zone Procedural Canvas
                Box(
                    modifier = Modifier
                        .requiredSize(scaledWDp, scaledHDp)
                        .offset { IntOffset(translateX.roundToInt(), translateY.roundToInt()) }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLivingNileTerrain(roamPhase = roamPhase, wavePhase = wavePhase)

                        val cw = size.width
                        val ch = size.height
                        val cityCenter = Offset(cw * homeX, ch * homeY)

                        state.marches.forEach { march ->
                            val targetNode = state.worldNodes.firstOrNull { it.id == march.nodeId }
                            val targetNpc = GameCatalog.npcCitadels.firstOrNull { it.id == march.nodeId }
                            val targetCloud = otherCitadels.firstOrNull { it.userId == march.nodeId }
                            val targetPt = when {
                                targetNode != null -> Offset(cw * targetNode.posX, ch * targetNode.posY)
                                targetNpc != null -> Offset(cw * targetNpc.posX, ch * targetNpc.posY)
                                targetCloud != null -> Offset(cw * targetCloud.mapX.toFloat(), ch * targetCloud.mapY.toFloat())
                                else -> null
                            }
                            if (targetPt != null) {
                                val lineColor = if (march.returning) EmeraldSafe else WarmGold
                                drawLine(
                                    color = lineColor.copy(alpha = 0.92f),
                                    start = cityCenter,
                                    end = targetPt,
                                    strokeWidth = 5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), -dashOffset)
                                )
                                val progress = if (march.totalSec > 0) 1f - (march.remainingSec.toFloat() / march.totalSec) else 0.5f
                                val squadPos = if (march.returning) {
                                    Offset(
                                        targetPt.x + (cityCenter.x - targetPt.x) * progress,
                                        targetPt.y + (cityCenter.y - targetPt.y) * progress
                                    )
                                } else {
                                    Offset(
                                        cityCenter.x + (targetPt.x - cityCenter.x) * progress,
                                        cityCenter.y + (targetPt.y - cityCenter.y) * progress
                                    )
                                }
                                drawCircle(color = lineColor.copy(alpha = 0.30f), radius = 22f, center = squadPos)
                                drawCircle(color = SlateAbyss, radius = 14f, center = squadPos)
                                drawCircle(color = lineColor, radius = 9f, center = squadPos)
                            }
                        }
                    }

                    // Player's Home Citadel
                    val playerPower = GameCatalog.computeTotalPower(state)
                    WorldCitadelLandmark(
                        tag = state.allianceTag.ifBlank { "KMT" },
                        title = if (str.isRtl) "قلعتك الملكية" else "Your Citadel",
                        furnaceLevel = state.furnace.level,
                        power = playerPower,
                        accent = WarmGold,
                        avatarHeroId = state.avatarHeroId,
                        frameStyle = state.frameStyle,
                        archetype = CitadelArchetype.CASTLE,
                        cannonAimDeg = 0f,
                        isHomeCitadel = true,
                        shieldActive = false,
                        animPhase = roamPhase,
                        normX = homeX,
                        normY = homeY,
                        mapWidthPx = worldW,
                        mapHeightPx = worldH,
                        testTag = "world_home_citadel",
                        onClick = {
                            scope.launch { camX.animateTo(homeX.coerceIn(minCamX, maxCamX), tween(350)) }
                            scope.launch { camY.animateTo(homeY.coerceIn(minCamY, maxCamY), tween(350)) }
                        }
                    )

                    // Shared Realm Landmarks: Civilization Citadel (Center), 4 Defense Cannons, 4 Fortresses
                    GameCatalog.npcCitadels.forEach { npc ->
                        val showNpc = when (activeFilter) {
                            WorldMapFilter.ALL -> true
                            WorldMapFilter.CASTLES -> npc.archetype == CitadelArchetype.CIVILIZATION
                            WorldMapFilter.FORTRESSES -> npc.archetype == CitadelArchetype.FORTRESS ||
                                npc.archetype == CitadelArchetype.CANNON ||
                                npc.archetype == CitadelArchetype.CIVILIZATION
                            WorldMapFilter.BEASTS, WorldMapFilter.MINES -> npc.archetype == CitadelArchetype.CIVILIZATION
                        }
                        if (!showNpc) return@forEach

                        val aimAngle = when (npc.id) {
                            "cannon_north" -> 0f
                            "cannon_east" -> 90f
                            "cannon_south" -> 180f
                            "cannon_west" -> 270f
                            else -> 0f
                        }
                        WorldCitadelLandmark(
                            tag = npc.allianceTag,
                            title = if (str.isRtl) npc.nameAr else npc.nameEn,
                            furnaceLevel = npc.furnaceLevel,
                            power = npc.power,
                            accent = Color(npc.bannerColorHex),
                            avatarHeroId = npc.avatarHeroId,
                            frameStyle = "ROYAL_GOLD",
                            archetype = npc.archetype,
                            cannonAimDeg = aimAngle,
                            isHomeCitadel = false,
                            shieldActive = npc.archetype == CitadelArchetype.CIVILIZATION && civPhase == 2,
                            animPhase = roamPhase,
                            normX = npc.posX,
                            normY = npc.posY,
                            mapWidthPx = worldW,
                            mapHeightPx = worldH,
                            testTag = "npc_citadel_${npc.id}",
                            onClick = {
                                scoutReportText = null
                                selectedNpcCitadel = npc
                            }
                        )
                    }

                    // REAL Cloud Player Citadels synced live via Firestore world_citadels
                    if (activeFilter == WorldMapFilter.ALL || activeFilter == WorldMapFilter.CASTLES) {
                        otherCitadels.forEach { citadel ->
                            val coordX = citadel.mapX.toFloat().coerceIn(0.08f, 0.92f)
                            val coordY = citadel.mapY.toFloat().coerceIn(0.10f, 0.90f)
                            WorldCitadelLandmark(
                                tag = citadel.allianceTag.ifBlank { "NILE" },
                                title = citadel.chiefName.ifBlank { "Pharaoh" },
                                furnaceLevel = citadel.furnaceLevel.toInt(),
                                power = citadel.totalPower.toInt(),
                                accent = NileTurquoise,
                                avatarHeroId = citadel.avatarHeroId,
                                frameStyle = citadel.frameStyle,
                                archetype = CitadelArchetype.CASTLE,
                                cannonAimDeg = 0f,
                                isHomeCitadel = false,
                                shieldActive = citadel.shieldActive,
                                animPhase = roamPhase,
                                normX = coordX,
                                normY = coordY,
                                mapWidthPx = worldW,
                                mapHeightPx = worldH,
                                testTag = "cloud_citadel_${citadel.userId}",
                                onClick = {
                                    scoutReportText = null
                                    selectedCloudCitadel = citadel
                                }
                            )
                        }
                    }

                    // Nile Beasts & Resource Mines rendered crisply directly on terrain
                    state.worldNodes.forEachIndexed { idx, node ->
                        val isBeast = node.type == WorldNodeType.POLAR_BEAR ||
                            node.type == WorldNodeType.FROST_BEAST ||
                            node.type == WorldNodeType.YETI_BOSS

                        val showNode = when (activeFilter) {
                            WorldMapFilter.ALL -> true
                            WorldMapFilter.CASTLES, WorldMapFilter.FORTRESSES -> false
                            WorldMapFilter.BEASTS -> isBeast
                            WorldMapFilter.MINES -> !isBeast
                        }
                        if (!showNode) return@forEachIndexed

                        val bobX = if (isBeast) (sin(roamPhase + idx * 1.4f) * 8f).roundToInt() else 0
                        val bobY = if (isBeast) (sin(roamPhase * 1.5f + idx) * 5f).roundToInt() else 0

                        val rarityColor = when (node.type) {
                            WorldNodeType.YETI_BOSS -> MythicPurple
                            WorldNodeType.FROST_BEAST -> CrimsonAlert
                            WorldNodeType.POLAR_BEAR -> FurnaceOrange
                            WorldNodeType.IRON_DEPOSIT -> EpicViolet
                            WorldNodeType.COAL_VEIN -> RareBlue
                            WorldNodeType.ANCIENT_TIMBER -> EmeraldSafe
                        }
                        val isSelected = selectedNodeId == node.id

                        Column(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (worldW * node.posX).roundToInt() - 52.dp.toPx().roundToInt() + bobX,
                                        (worldH * node.posY).roundToInt() - 48.dp.toPx().roundToInt() + bobY
                                    )
                                }
                                .width(104.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectNode(node.id) }
                                .testTag("world_node_${node.id}")
                                .padding(2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (node.type == WorldNodeType.YETI_BOSS) 78.dp else 64.dp)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(2.dp, FrostWhite, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isBeast) {
                                    WorldLivingCreatureArt(
                                        type = node.type,
                                        animPhase = roamPhase + idx,
                                        modifier = Modifier.fillMaxSize(0.92f)
                                    )
                                } else {
                                    WorldResourceMineArt(
                                        type = node.type,
                                        animPhase = roamPhase + idx,
                                        modifier = Modifier.fillMaxSize(0.92f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SlateAbyss.copy(alpha = 0.90f))
                                    .border(1.dp, rarityColor.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${str.levelShort}.${node.level}",
                                    fontSize = 8.5.sp,
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = str.nodeName(node.type),
                                    fontSize = 8.5.sp,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isBeast) {
                                Text(
                                    text = "⚔ ${formatCompact(node.powerReq)}",
                                    fontSize = 8.5.sp,
                                    color = IceGlow,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SlateAbyss.copy(alpha = 0.82f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    // Live countdown badges over marching squads
                    state.marches.forEach { march ->
                        val targetNode = state.worldNodes.firstOrNull { it.id == march.nodeId }
                        val targetNpc = GameCatalog.npcCitadels.firstOrNull { it.id == march.nodeId }
                        val targetCloud = otherCitadels.firstOrNull { it.userId == march.nodeId }
                        val tx = targetNode?.posX ?: targetNpc?.posX ?: targetCloud?.mapX?.toFloat()
                        val ty = targetNode?.posY ?: targetNpc?.posY ?: targetCloud?.mapY?.toFloat()
                        if (tx != null && ty != null) {
                            val progress = if (march.totalSec > 0) 1f - (march.remainingSec.toFloat() / march.totalSec) else 0.5f
                            val sx = if (march.returning) tx + (homeX - tx) * progress else homeX + (tx - homeX) * progress
                            val sy = if (march.returning) ty + (homeY - ty) * progress else homeY + (ty - homeY) * progress
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (worldW * sx).roundToInt() - 24.dp.toPx().roundToInt(),
                                            (worldH * sy).roundToInt() - 32.dp.toPx().roundToInt()
                                        )
                                    }
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SlateAbyss.copy(alpha = 0.92f))
                                    .border(1.dp, if (march.returning) EmeraldSafe else WarmGold, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "⚔ ${march.remainingSec}s",
                                    fontSize = 9.sp,
                                    color = if (march.returning) EmeraldSafe else WarmGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Top-Start: Clickable GPS 2000x2000 Jumper + Bi-Weekly Event Pill + Online Players Indicator
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SlateAbyss.copy(alpha = 0.90f))
                        .border(1.dp, zoneColor.copy(alpha = 0.80f), RoundedCornerShape(10.dp))
                        .clickable { showJumpDialog = true }
                        .testTag("world_gps_jumper")
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = str.worldJumpTitle, tint = zoneColor, modifier = Modifier.size(13.dp))
                    Text(
                        text = "X:$gpsX Y:$gpsY • $zoneLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = zoneColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Bi-Weekly Event Pill
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SlateAbyss.copy(alpha = 0.90f))
                        .border(
                            1.2.dp,
                            if (civPhase == 1) CrimsonAlert else FurnaceOrange,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { showEventsModal = true }
                        .testTag("world_events_button")
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "🏛 ${str.worldEventsBtn} • ${formatEventDuration(civRemSec)}",
                        fontSize = 10.sp,
                        color = if (civPhase == 1) CrimsonAlert else WarmGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (hasClaimableEventReward) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldSafe)
                        )
                    }
                }

                // Real players status / Sign-in CTA
                if (currentUserId == null) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SlateCard.copy(alpha = 0.92f))
                            .border(1.dp, NileTurquoise.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                            .clickable { onOpenSignIn() }
                            .testTag("world_signin_cta")
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = NileTurquoise, modifier = Modifier.size(14.dp))
                        Text(
                            text = str.worldSignInForPlayers,
                            fontSize = 9.5.sp,
                            color = NileTurquoise,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SlateAbyss.copy(alpha = 0.86f))
                            .border(1.dp, if (otherCitadels.isEmpty()) SlateBorder else NileTurquoise.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Castle,
                            contentDescription = null,
                            tint = if (otherCitadels.isEmpty()) MistText else NileTurquoise,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (otherCitadels.isEmpty()) str.worldRealPlayersEmpty else "${otherCitadels.size} ${str.worldRealPlayersCount}",
                            fontSize = 9.sp,
                            color = if (otherCitadels.isEmpty()) MistText else IceGlow
                        )
                    }
                }
            }

            // Top-End: Interactive Mini-Map Radar + Quick Zoom Pill
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                WorldMiniMapRadar(
                    homeX = homeX,
                    homeY = homeY,
                    camX = camX.value,
                    camY = camY.value,
                    viewportRatioW = (viewportW / worldW).coerceIn(0.12f, 1f),
                    viewportRatioH = (viewportH / worldH).coerceIn(0.12f, 1f),
                    otherCitadels = otherCitadels,
                    onJumpTo = { nx, ny ->
                        scope.launch { camX.animateTo(nx.coerceIn(minCamX, maxCamX), tween(320)) }
                        scope.launch { camY.animateTo(ny.coerceIn(minCamY, maxCamY), tween(320)) }
                    }
                )

                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SlateAbyss.copy(alpha = 0.88f))
                        .border(1.dp, WarmGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .clickable {
                            val nextZoom = when {
                                currentZoom > 0.90f -> 0.78f
                                currentZoom > 0.56f -> 0.44f
                                else -> 1.05f
                            }
                            scope.launch { zoomAnim.animateTo(nextZoom, tween(260)) }
                        }
                        .testTag("world_zoom_button")
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (currentZoom < 0.56f) Icons.Default.ZoomIn else Icons.Default.ZoomOut,
                        contentDescription = str.worldZoomToggle,
                        tint = WarmGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${((currentZoom * 10f).roundToInt() / 10f)}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bottom-Start Radar Search + Filter Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, end = 136.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (activeMiniBattle != null) {
                    MiniBattleOverlayCard(
                        battle = activeMiniBattle,
                        onOpenMailbox = onOpenMailbox,
                        onDismiss = onDismissMiniBattle
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { showRadarSearchDialog = true },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag("world_search_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = str.worldSearchBtn, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(str.worldSearchBtn, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val filterItems = listOf(
                            WorldMapFilter.ALL to str.worldFilterAll,
                            WorldMapFilter.CASTLES to "🏰 ${str.worldFilterCastles}",
                            WorldMapFilter.FORTRESSES to "🛡 ${str.worldFilterFortresses}",
                            WorldMapFilter.BEASTS to "🐊 ${str.worldFilterBeasts}",
                            WorldMapFilter.MINES to "⛏ ${str.worldFilterMines}"
                        )
                        items(filterItems, key = { it.first.name }) { (filter, label) ->
                            val selected = activeFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    activeFilter = filter
                                    val targetCoords: Pair<Float, Float>? = when (filter) {
                                        WorldMapFilter.ALL -> null
                                        WorldMapFilter.CASTLES -> {
                                            otherCitadels.firstOrNull()?.let { it.mapX.toFloat() to it.mapY.toFloat() }
                                                ?: (homeX to homeY)
                                        }
                                        WorldMapFilter.FORTRESSES -> CIV_CITADEL_X to CIV_CITADEL_Y
                                        WorldMapFilter.BEASTS -> {
                                            state.worldNodes.firstOrNull {
                                                it.type == WorldNodeType.POLAR_BEAR ||
                                                    it.type == WorldNodeType.FROST_BEAST ||
                                                    it.type == WorldNodeType.YETI_BOSS
                                            }?.let { it.posX to it.posY }
                                        }
                                        WorldMapFilter.MINES -> {
                                            state.worldNodes.firstOrNull {
                                                it.type == WorldNodeType.COAL_VEIN ||
                                                    it.type == WorldNodeType.ANCIENT_TIMBER ||
                                                    it.type == WorldNodeType.IRON_DEPOSIT
                                            }?.let { it.posX to it.posY }
                                        }
                                    }
                                    if (targetCoords != null) {
                                        scope.launch { camX.animateTo(targetCoords.first.coerceIn(minCamX, maxCamX), tween(420)) }
                                        scope.launch { camY.animateTo(targetCoords.second.coerceIn(minCamY, maxCamY), tween(420)) }
                                    }
                                },
                                label = { Text(label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = SlateAbyss.copy(alpha = 0.88f),
                                    selectedContainerColor = WarmGold,
                                    labelColor = FrostWhite,
                                    selectedLabelColor = SlateAbyss
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = SlateBorder
                                )
                            )
                        }
                    }
                }
            }

            // Bottom-End Quick Navigation: Civilization Citadel (1000,1000) & My Citadel with Distance
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                Button(
                    onClick = {
                        scope.launch { camX.animateTo(CIV_CITADEL_X.coerceIn(minCamX, maxCamX), tween(420)) }
                        scope.launch { camY.animateTo(CIV_CITADEL_Y.coerceIn(minCamY, maxCamY), tween(420)) }
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("world_civ_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FurnaceOrange,
                        contentColor = SlateAbyss
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("🏛 ${str.worldCivCitadel}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        scope.launch { camX.animateTo(homeX.coerceIn(minCamX, maxCamX), tween(380)) }
                        scope.launch { camY.animateTo(homeY.coerceIn(minCamY, maxCamY), tween(380)) }
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("world_home_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (distFromHome > 0.08f) WarmGold else SlateCard.copy(alpha = 0.92f),
                        contentColor = if (distFromHome > 0.08f) SlateAbyss else WarmGold
                    ),
                    border = BorderStroke(1.2.dp, WarmGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Home, contentDescription = str.worldBackHome, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    val homeText = if (distFromHome > 0.10f) "${str.worldBackHome} (${homeDistanceMeters}m)" else str.worldBackHome
                    Text(homeText, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Active Marches Strip with Live Timers
        Surface(color = SlateSurface, tonalElevation = 4.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (state.marches.isEmpty()) {
                    Text(
                        text = "${str.worldExploreHint} • ${str.noMarches}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.marches, key = { it.id }) { m ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SlateCard),
                                border = BorderStroke(1.2.dp, if (m.returning) EmeraldSafe else WarmGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        if (m.returning) Icons.AutoMirrored.Filled.KeyboardReturn else Icons.AutoMirrored.Filled.DirectionsRun,
                                        contentDescription = null,
                                        tint = if (m.returning) EmeraldSafe else WarmGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${str.nodeName(m.nodeType)} (${str.levelShort}.${m.nodeLevel})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = FrostWhite
                                        )
                                        Text(
                                            text = "${if (m.returning) str.returning else str.marching}: ${m.remainingSec}s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (m.returning) EmeraldSafe else WarmGold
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

    if (selectedNode != null) {
        WorldNodeDialog(
            node = selectedNode,
            state = state,
            onDismiss = { onSelectNode(null) },
            onDispatch = { onDispatchMarch(selectedNode.id) }
        )
    }

    if (showEventsModal) {
        WorldEventsModal(
            state = state,
            otherCitadels = otherCitadels,
            onLocateCoords = { tx, ty ->
                scope.launch { camX.animateTo(tx.coerceIn(0.08f, 0.92f), tween(420)) }
                scope.launch { camY.animateTo(ty.coerceIn(0.10f, 0.90f), tween(420)) }
            },
            onClaimMilestone = onClaimWorldEventReward,
            onDismiss = { showEventsModal = false }
        )
    }

    if (showRadarSearchDialog) {
        WorldRadarSearchDialog(
            onScanAndJump = { type, level ->
                val scanned = onScanTarget(type, level)
                showRadarSearchDialog = false
                onSelectNode(scanned.id)
                scope.launch { camX.animateTo(scanned.posX.coerceIn(0.08f, 0.92f), tween(420)) }
                scope.launch { camY.animateTo(scanned.posY.coerceIn(0.10f, 0.90f), tween(420)) }
            },
            onDismiss = { showRadarSearchDialog = false }
        )
    }

    if (showJumpDialog) {
        val curGpsX = (camX.value * 2000f).roundToInt().coerceIn(1, 2000)
        val curGpsY = ((1f - camY.value) * 2000f).roundToInt().coerceIn(1, 2000)
        WorldCoordinateJumpDialog(
            currentGpsX = curGpsX,
            currentGpsY = curGpsY,
            homeX = homeX,
            homeY = homeY,
            onJump = { tx, ty ->
                scope.launch { camX.animateTo(tx.coerceIn(0.06f, 0.94f), tween(380)) }
                scope.launch { camY.animateTo(ty.coerceIn(0.06f, 0.94f), tween(380)) }
                showJumpDialog = false
            },
            onDismiss = { showJumpDialog = false }
        )
    }

    val activeNpc = selectedNpcCitadel
    val activeCloud = selectedCloudCitadel
    if (activeNpc != null || activeCloud != null) {
        val playerPower = GameCatalog.computeTotalPower(state)
        val cTitle = activeNpc?.let { if (str.isRtl) it.nameAr else it.nameEn } ?: activeCloud!!.chiefName
        val cTag = activeNpc?.allianceTag ?: activeCloud!!.allianceTag
        val cFurnace = activeNpc?.furnaceLevel ?: activeCloud!!.furnaceLevel.toInt()
        val cPower = activeNpc?.power ?: activeCloud!!.totalPower.toInt()
        val cAvatar = activeCloud?.avatarHeroId ?: activeNpc?.avatarHeroId
        val cFrame = activeCloud?.frameStyle ?: "ROYAL_GOLD"
        val cx = ((activeNpc?.posX ?: activeCloud!!.mapX.toFloat()) * 2000f).roundToInt().coerceIn(1, 2000)
        val cy = ((1f - (activeNpc?.posY ?: activeCloud!!.mapY.toFloat())) * 2000f).roundToInt().coerceIn(1, 2000)

        AlertDialog(
            onDismissRequest = {
                selectedNpcCitadel = null
                selectedCloudCitadel = null
            },
            containerColor = SlateCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (cAvatar != null) {
                        FramedHeroAvatar(heroId = cAvatar, frameStyle = cFrame, size = 46.dp)
                    } else {
                        Icon(Icons.Default.Castle, contentDescription = null, tint = WarmGold, modifier = Modifier.size(34.dp))
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (cTag.isNotBlank()) {
                                Text("[$cTag]", fontSize = 11.sp, color = NileTurquoise, fontWeight = FontWeight.Bold)
                            }
                            Text("X:$cx Y:$cy", fontSize = 10.sp, color = MistText)
                        }
                        Text(cTitle, color = WarmGold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${str.furnace}: ${str.levelShort}.$cFurnace  •  ⚔ ${str.power}: $cPower", color = IceGlow)
                    Text("${str.power}: $playerPower vs $cPower", color = FrostWhite, style = MaterialTheme.typography.bodyMedium)
                    if (activeCloud?.shieldActive == true) {
                        Text("🛡 ${str.worldShieldActive}", color = NileTurquoise, style = MaterialTheme.typography.labelMedium)
                    }
                    if (activeNpc != null) {
                        Text(
                            text = "🎁 +${activeNpc.rewardCoal} ${str.coal} • +${activeNpc.rewardWood} ${str.wood} • +${activeNpc.rewardXp} XP",
                            color = WarmGold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    if (scoutReportText != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SlateSurface)
                                .border(1.dp, NileTurquoise.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .padding(8.dp)
                        ) {
                            Text(scoutReportText!!, color = EmeraldSafe, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val ratio = if (cPower > 0) (playerPower * 100 / cPower) else 100
                            scoutReportText = if (str.isRtl) {
                                "تقرير الكشافة: نسبة التفوق $ratio% — الحامية تعتمد على مسلّة مستوى $cFurnace."
                            } else {
                                "Scout Report: Power ratio $ratio% — Garrison anchored by Obelisk Lv.$cFurnace."
                            }
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("citadel_scout_button")
                    ) {
                        Text(str.citadelScout, color = NileTurquoise)
                    }
                    Button(
                        onClick = {
                            val targetId = activeNpc?.id ?: activeCloud!!.userId
                            onDispatchCitadelExpedition(targetId, activeNpc, activeCloud)
                            selectedNpcCitadel = null
                            selectedCloudCitadel = null
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("citadel_raid_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
                    ) {
                        Text(str.citadelRaid, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    selectedNpcCitadel = null
                    selectedCloudCitadel = null
                }) {
                    Text(str.close, color = MistText)
                }
            }
        )
    }
}

@Composable
private fun WorldCoordinateJumpDialog(
    currentGpsX: Int,
    currentGpsY: Int,
    homeX: Float,
    homeY: Float,
    onJump: (Float, Float) -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    var inputX by remember { mutableStateOf(currentGpsX.toString()) }
    var inputY by remember { mutableStateOf(currentGpsY.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        title = { Text(str.worldJumpTitle, color = WarmGold, style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inputX,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) inputX = it },
                        label = { Text("X (1-2000)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = inputY,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) inputY = it },
                        label = { Text("Y (1-2000)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = if (str.isRtl) "معالم سريعة:" else "Quick Landmarks:",
                    style = MaterialTheme.typography.labelMedium,
                    color = IceGlow
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onJump(homeX, homeY) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🏠 ${str.worldBackHome}", fontSize = 11.sp, color = WarmGold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onJump(CIV_CITADEL_X, CIV_CITADEL_Y) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🏛 ${str.worldCivCitadel}", fontSize = 11.sp, color = FurnaceOrange, maxLines = 1)
                        }
                    }
                    GameCatalog.npcCitadels
                        .filter { it.archetype == CitadelArchetype.FORTRESS }
                        .chunked(2)
                        .forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pair.forEach { fort ->
                                    OutlinedButton(
                                        onClick = { onJump(fort.posX, fort.posY) },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (str.isRtl) fort.nameAr else fort.nameEn,
                                            fontSize = 10.sp,
                                            color = NileTurquoise,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nx = ((inputX.toIntOrNull() ?: currentGpsX).coerceIn(1, 2000)) / 2000f
                    val ny = 1f - ((inputY.toIntOrNull() ?: currentGpsY).coerceIn(1, 2000)) / 2000f
                    onJump(nx, ny)
                },
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
            ) {
                Text(str.worldJumpCoordBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(str.close, color = MistText)
            }
        }
    )
}

@Composable
private fun WorldMiniMapRadar(
    homeX: Float,
    homeY: Float,
    camX: Float,
    camY: Float,
    viewportRatioW: Float,
    viewportRatioH: Float,
    otherCitadels: List<WorldCitadel>,
    onJumpTo: (Float, Float) -> Unit
) {
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SlateAbyss.copy(alpha = 0.90f))
            .border(1.4.dp, WarmGold.copy(alpha = 0.78f), RoundedCornerShape(12.dp))
            .testTag("world_minimap_radar")
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val nx = (offset.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                    val ny = (offset.y / size.height.toFloat()).coerceIn(0.05f, 0.95f)
                    onJumpTo(nx, ny)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Nile river channel
            drawRect(
                color = IceCyan.copy(alpha = 0.38f),
                topLeft = Offset(w * 0.185f, 0f),
                size = Size(w * 0.048f, h)
            )
            // Zone concentric rings
            drawCircle(
                color = NileTurquoise.copy(alpha = 0.38f),
                radius = w * 0.37f,
                center = Offset(w * 0.50f, h * 0.50f),
                style = Stroke(width = 1f)
            )
            drawCircle(
                color = WarmGold.copy(alpha = 0.50f),
                radius = w * 0.17f,
                center = Offset(w * 0.50f, h * 0.50f),
                style = Stroke(width = 1.2f)
            )
            // 4 Fortresses & 4 Cannons
            GameCatalog.npcCitadels.forEach { npc ->
                when (npc.archetype) {
                    CitadelArchetype.CIVILIZATION -> {
                        drawCircle(color = WarmGold, radius = 4.2f, center = Offset(w * npc.posX, h * npc.posY))
                    }
                    CitadelArchetype.CANNON -> {
                        drawCircle(color = FurnaceOrange, radius = 2.2f, center = Offset(w * npc.posX, h * npc.posY))
                    }
                    CitadelArchetype.FORTRESS -> {
                        drawCircle(color = Color(npc.bannerColorHex), radius = 3.2f, center = Offset(w * npc.posX, h * npc.posY))
                    }
                    CitadelArchetype.CASTLE -> Unit
                }
            }
            // Real player citadels
            otherCitadels.forEach { c ->
                drawCircle(
                    color = NileTurquoise,
                    radius = 2.6f,
                    center = Offset(w * c.mapX.toFloat(), h * c.mapY.toFloat())
                )
            }
            // Player Home Citadel
            drawCircle(
                color = EmeraldSafe,
                radius = 4f,
                center = Offset(w * homeX, h * homeY)
            )
            // Current Camera Viewport frame
            val boxW = w * viewportRatioW
            val boxH = h * viewportRatioH
            drawRect(
                color = FrostWhite.copy(alpha = 0.85f),
                topLeft = Offset((w * camX - boxW * 0.5f).coerceIn(0f, w - boxW), (h * camY - boxH * 0.5f).coerceIn(0f, h - boxH)),
                size = Size(boxW, boxH),
                style = Stroke(width = 1.4f)
            )
        }
    }
}

@Composable
private fun WorldCitadelLandmark(
    tag: String,
    title: String,
    furnaceLevel: Int,
    power: Int,
    accent: Color,
    avatarHeroId: String?,
    frameStyle: String,
    archetype: CitadelArchetype,
    cannonAimDeg: Float,
    isHomeCitadel: Boolean,
    shieldActive: Boolean,
    animPhase: Float,
    normX: Float,
    normY: Float,
    mapWidthPx: Float,
    mapHeightPx: Float,
    testTag: String,
    onClick: () -> Unit
) {
    val str = LocalAppStrings.current
    val boxW = when (archetype) {
        CitadelArchetype.CIVILIZATION -> 162.dp
        CitadelArchetype.CANNON -> 98.dp
        CitadelArchetype.FORTRESS -> 136.dp
        CitadelArchetype.CASTLE -> 124.dp
    }
    val artW = when (archetype) {
        CitadelArchetype.CIVILIZATION -> 148.dp
        CitadelArchetype.CANNON -> 74.dp
        CitadelArchetype.FORTRESS -> 118.dp
        CitadelArchetype.CASTLE -> 104.dp
    }
    val artH = when (archetype) {
        CitadelArchetype.CIVILIZATION -> 124.dp
        CitadelArchetype.CANNON -> 74.dp
        CitadelArchetype.FORTRESS -> 96.dp
        CitadelArchetype.CASTLE -> 84.dp
    }

    Column(
        modifier = Modifier
            .offset {
                IntOffset(
                    (mapWidthPx * normX).roundToInt() - (boxW / 2f).toPx().roundToInt(),
                    (mapHeightPx * normY).roundToInt() - (artH * 0.72f).toPx().roundToInt()
                )
            }
            .width(boxW)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier.size(width = artW, height = artH),
            contentAlignment = Alignment.Center
        ) {
            when (archetype) {
                CitadelArchetype.CIVILIZATION -> {
                    CivilizationCitadelWorldArt(animPhase = animPhase, modifier = Modifier.fillMaxSize())
                }
                CitadelArchetype.CANNON -> {
                    DefenseCannonWorldArt(aimAngleDeg = cannonAimDeg, animPhase = animPhase, modifier = Modifier.fillMaxSize())
                }
                CitadelArchetype.FORTRESS -> {
                    FortressWorldArt(accentColor = accent, level = furnaceLevel, animPhase = animPhase, modifier = Modifier.fillMaxSize())
                }
                CitadelArchetype.CASTLE -> {
                    IsometricCitadelWorldArt(
                        furnaceLevel = furnaceLevel,
                        accentColor = accent,
                        isHomeCitadel = isHomeCitadel,
                        animPhase = animPhase,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (shieldActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.92f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color.Transparent,
                                    NileTurquoise.copy(alpha = 0.24f)
                                )
                            )
                        )
                        .border(1.6.dp, IceCyan.copy(alpha = 0.75f), CircleShape)
                )
            }

            if (avatarHeroId != null && archetype != CitadelArchetype.CANNON) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 6.dp, top = 4.dp)
                ) {
                    FramedHeroAvatar(heroId = avatarHeroId, frameStyle = frameStyle, size = 28.dp)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 6.dp, top = 4.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(SlateAbyss.copy(alpha = 0.90f))
                    .border(1.dp, accent, RoundedCornerShape(7.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${str.levelShort}.$furnaceLevel",
                    fontSize = 8.5.sp,
                    color = WarmGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(SlateAbyss.copy(alpha = 0.92f))
                .border(
                    width = if (isHomeCitadel || archetype == CitadelArchetype.CIVILIZATION) 1.6.dp else 1.dp,
                    color = accent.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(9.dp)
                )
                .padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (tag.isNotBlank()) {
                    Text(
                        text = "[$tag]",
                        fontSize = 8.sp,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = title,
                    fontSize = 9.sp,
                    color = FrostWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "⚔ ${formatCompact(power)}",
                fontSize = 8.sp,
                color = IceGlow,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WorldNodeDialog(
    node: WorldNode,
    state: GameState,
    onDismiss: () -> Unit,
    onDispatch: () -> Unit
) {
    val str = LocalAppStrings.current
    val playerPower = GameCatalog.computeTotalPower(state)
    val rewardText = when (node.type) {
        WorldNodeType.POLAR_BEAR -> "+${140 * node.level} ${str.meat}, +${80 * node.level} XP, 🔑"
        WorldNodeType.FROST_BEAST -> "+${180 * node.level} ${str.meat}, +${120 * node.level} ${str.coal}, 🔑"
        WorldNodeType.YETI_BOSS -> "+${420 * node.level} ${str.meat}, +${260 * node.level} ${str.iron}, +${420 * node.level} XP, ${1 + node.level / 4}x 🔑"
        WorldNodeType.COAL_VEIN -> "+${220 * node.level} ${str.coal}"
        WorldNodeType.ANCIENT_TIMBER -> "+${240 * node.level} ${str.wood}"
        WorldNodeType.IRON_DEPOSIT -> "+${190 * node.level} ${str.iron}"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        title = {
            Text("${str.nodeName(node.type)} (${str.levelShort}.${node.level})", color = FrostWhite)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${str.power}: $playerPower / ${node.powerReq}", color = IceGlow, style = MaterialTheme.typography.bodyMedium)
                Text("🎁 $rewardText", color = WarmGold, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "⚔ ${str.infantry}: ${(state.troops.infantry / 2).coerceAtLeast(10)} • ${str.lancers}: ${(state.troops.lancers / 2).coerceAtLeast(5)} • ${str.marksmen}: ${(state.troops.marksmen / 2).coerceAtLeast(5)}",
                    color = MistText,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDispatch,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("dispatch_march_button"),
                colors = ButtonDefaults.buttonColors(containerColor = IceCyan, contentColor = SlateAbyss)
            ) {
                Text(str.dispatchMarch, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(str.close, color = MistText)
            }
        }
    )
}
