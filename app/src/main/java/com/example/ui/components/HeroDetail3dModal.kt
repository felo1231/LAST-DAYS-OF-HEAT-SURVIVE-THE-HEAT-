package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameCatalog
import com.example.localization.LocalAppStrings
import com.example.model.GameState
import com.example.model.HeroClass
import com.example.model.HeroInstance
import com.example.model.HeroRarity
import com.example.ui.art.HeroGearIllustration
import com.example.ui.art.HeroGearSlotType
import com.example.ui.art.HeroPortraitArt
import com.example.ui.art.gearTierColor
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HeroDetail3dModal(
    hero: HeroInstance,
    state: GameState,
    inFormation: Boolean,
    onDismiss: () -> Unit,
    onLevelUp: () -> Unit,
    onPromoteStar: () -> Unit,
    onUpgradeGear: () -> Unit,
    onToggleFormation: () -> Unit
) {
    val str = LocalAppStrings.current
    val density = LocalDensity.current.density
    val accent = Color(hero.accentColorHex)
    val rarityColor = when (hero.rarity) {
        HeroRarity.MYTHIC -> FurnaceOrange
        HeroRarity.EPIC -> EpicViolet
        HeroRarity.RARE -> RareBlue
    }
    val tierColor = gearTierColor(hero.gearLevel)

    var selectedSlot by remember(hero.id) { mutableStateOf(HeroGearSlotType.WEAPON) }
    var rotationYaw by remember(hero.id) { mutableFloatStateOf(-14f) }
    var rotationPitch by remember(hero.id) { mutableFloatStateOf(4f) }
    var autoSpin by remember(hero.id) { mutableStateOf(false) }

    LaunchedEffect(autoSpin, hero.id) {
        if (!autoSpin) return@LaunchedEffect
        var lastNanos = 0L
        while (autoSpin) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    rotationYaw += dt * 48f
                }
                lastNanos = frameNanos
            }
        }
    }

    val normYaw = ((rotationYaw % 360f) + 360f) % 360f
    val isBackFace = normYaw in 90f..270f
    val gearIronCost = 45 * hero.gearLevel
    val xpCost = 80 + hero.level * 45
    val shardCost = 5 + hero.stars * 5

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateAbyss.copy(alpha = 0.86f))
                .padding(horizontal = 10.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxHeight(0.95f)
                    .testTag("hero_detail_3d_modal"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.8.dp, Brush.linearGradient(listOf(WarmGold, accent, IceCyan)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header: Hero Identity, Stars, Level, Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (str.isRtl) hero.nameAr else hero.nameEn,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(rarityColor.copy(alpha = 0.22f))
                                        .border(1.dp, rarityColor.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = str.rarityLabel(hero.rarity),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = rarityColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "${str.classLabel(hero.heroClass)} • ${if (str.isRtl) hero.titleAr else hero.titleEn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "★".repeat(hero.stars) + "☆".repeat(5 - hero.stars),
                                    fontSize = 13.sp,
                                    color = WarmGold
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SlateElevated)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (hero.unlocked) "${str.levelShort}.${hero.level}" else "🔒",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IceGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SlateCard)
                                .testTag("hero_modal_close")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = str.close,
                                tint = FrostWhite
                            )
                        }
                    }

                    // Whiteout-Survival Style 3D Hero Stage + Flanking 4 Gear Slots
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        accent.copy(alpha = 0.20f),
                                        SlateCard,
                                        SlateAbyss
                                    )
                                )
                            )
                            .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 10.dp, vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Left Column: Helm + Armor
                                Column(
                                    modifier = Modifier.width(74.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    HeroGearSlotTile(
                                        slotType = HeroGearSlotType.HELM,
                                        label = str.gearHelm,
                                        heroClass = hero.heroClass,
                                        gearLevel = hero.gearLevel,
                                        accentColor = accent,
                                        selected = selectedSlot == HeroGearSlotType.HELM,
                                        onClick = { selectedSlot = HeroGearSlotType.HELM }
                                    )
                                    HeroGearSlotTile(
                                        slotType = HeroGearSlotType.ARMOR,
                                        label = str.gearArmor,
                                        heroClass = hero.heroClass,
                                        gearLevel = hero.gearLevel,
                                        accentColor = accent,
                                        selected = selectedSlot == HeroGearSlotType.ARMOR,
                                        onClick = { selectedSlot = HeroGearSlotType.ARMOR }
                                    )
                                }

                                // Center 3D Rotatable Hero Turntable
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(232.dp)
                                            .testTag("hero_3d_stage")
                                            .pointerInput(hero.id) {
                                                detectDragGestures { change, dragAmount ->
                                                    change.consume()
                                                    autoSpin = false
                                                    rotationYaw += dragAmount.x * 0.72f
                                                    rotationPitch = (rotationPitch - dragAmount.y * 0.18f)
                                                        .coerceIn(-16f, 16f)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // 3D Rotated Hero Showcase Card
                                        Box(
                                            modifier = Modifier
                                                .width(156.dp)
                                                .height(206.dp)
                                                .graphicsLayer {
                                                    rotationY = rotationYaw
                                                    rotationX = rotationPitch
                                                    cameraDistance = 14f * density
                                                }
                                                .clip(RoundedCornerShape(18.dp))
                                                .border(
                                                    width = 2.4.dp,
                                                    brush = Brush.linearGradient(
                                                        listOf(WarmGold, accent, tierColor)
                                                    ),
                                                    shape = RoundedCornerShape(18.dp)
                                                )
                                                .background(SlateCard)
                                        ) {
                                            if (!isBackFace) {
                                                HeroPortraitArt(
                                                    heroId = hero.id,
                                                    heroClass = hero.heroClass,
                                                    rarity = hero.rarity,
                                                    accentColor = accent,
                                                    maxDimPx = 512,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                // Dynamic 3D Specular Light Sweep based on angle
                                                val lightPhase = sin(normYaw * PI / 180.0).toFloat()
                                                Canvas(modifier = Modifier.fillMaxSize()) {
                                                    val sweepX = size.width * (0.5f + 0.45f * lightPhase)
                                                    drawRect(
                                                        brush = Brush.horizontalGradient(
                                                            colors = listOf(
                                                                Color.Transparent,
                                                                Color.White.copy(alpha = 0.22f),
                                                                Color.Transparent
                                                            ),
                                                            startX = sweepX - size.width * 0.35f,
                                                            endX = sweepX + size.width * 0.35f
                                                        )
                                                    )
                                                }
                                                // Bottom 3D Hero Nameplate
                                                Column(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomCenter)
                                                        .fillMaxWidth()
                                                        .background(SlateAbyss.copy(alpha = 0.80f))
                                                        .padding(vertical = 5.dp, horizontal = 6.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = if (str.isRtl) hero.nameAr else hero.nameEn,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = PapyrusCream,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "★".repeat(hero.stars),
                                                        fontSize = 10.sp,
                                                        color = WarmGold
                                                    )
                                                }
                                            } else {
                                                // Back Face: Rear Armor Crest & 4-Piece Equipped Gear Blueprint
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer { rotationY = 180f }
                                                        .background(
                                                            Brush.verticalGradient(
                                                                listOf(SlateElevated, SlateCard, SlateAbyss)
                                                            )
                                                        )
                                                        .padding(10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = str.gearRearLoadout,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = WarmGold,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceEvenly
                                                    ) {
                                                        HeroGearIllustration(
                                                            slotType = HeroGearSlotType.HELM,
                                                            heroClass = hero.heroClass,
                                                            gearLevel = hero.gearLevel,
                                                            accentColor = accent,
                                                            modifier = Modifier.size(44.dp)
                                                        )
                                                        HeroGearIllustration(
                                                            slotType = HeroGearSlotType.WEAPON,
                                                            heroClass = hero.heroClass,
                                                            gearLevel = hero.gearLevel,
                                                            accentColor = accent,
                                                            modifier = Modifier.size(44.dp)
                                                        )
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceEvenly
                                                    ) {
                                                        HeroGearIllustration(
                                                            slotType = HeroGearSlotType.ARMOR,
                                                            heroClass = hero.heroClass,
                                                            gearLevel = hero.gearLevel,
                                                            accentColor = accent,
                                                            modifier = Modifier.size(44.dp)
                                                        )
                                                        HeroGearIllustration(
                                                            slotType = HeroGearSlotType.BOOTS,
                                                            heroClass = hero.heroClass,
                                                            gearLevel = hero.gearLevel,
                                                            accentColor = accent,
                                                            modifier = Modifier.size(44.dp)
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(tierColor.copy(alpha = 0.22f))
                                                            .border(1.dp, tierColor, RoundedCornerShape(8.dp))
                                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                                    ) {
                                                        Text(
                                                            text = "${str.heroGearTitle} • ${str.levelShort}.${hero.gearLevel}",
                                                            fontSize = 10.sp,
                                                            color = FrostWhite,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // 3D Turntable Pedestal Ring at the base
                                        Canvas(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .height(34.dp)
                                        ) {
                                            val w = size.width
                                            val h = size.height
                                            drawOval(
                                                brush = Brush.radialGradient(
                                                    listOf(accent.copy(alpha = 0.35f), Color.Transparent)
                                                ),
                                                topLeft = Offset(w * 0.08f, h * 0.10f),
                                                size = Size(w * 0.84f, h * 0.80f)
                                            )
                                            drawOval(
                                                color = WarmGold.copy(alpha = 0.82f),
                                                topLeft = Offset(w * 0.12f, h * 0.26f),
                                                size = Size(w * 0.76f, h * 0.56f),
                                                style = Stroke(width = 2.4f)
                                            )
                                            // Rotating compass tick marker around the turntable rim
                                            val rad = normYaw * PI / 180.0
                                            val cx = w * 0.5f + cos(rad).toFloat() * (w * 0.38f)
                                            val cy = h * 0.54f + sin(rad).toFloat() * (h * 0.28f)
                                            drawCircle(IceCyan, radius = 4.5f, center = Offset(cx, cy))
                                        }
                                    }

                                    // Angle + Turntable Controls
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(SlateAbyss.copy(alpha = 0.85f))
                                                .border(1.dp, SlateBorder, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${normYaw.roundToInt()}°",
                                                fontSize = 11.sp,
                                                color = IceGlow,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        FilterChip(
                                            selected = autoSpin,
                                            onClick = { autoSpin = !autoSpin },
                                            modifier = Modifier.testTag("hero_3d_autospin_btn"),
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = str.autoSpin3dLabel,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            },
                                            label = { Text(str.autoSpin3dLabel, fontSize = 10.sp) }
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                autoSpin = false
                                                rotationYaw = 0f
                                                rotationPitch = 0f
                                            },
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 36.dp)
                                                .testTag("hero_3d_reset_btn"),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("0°", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(
                                        text = str.hero3dInspectHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistText,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Right Column: Weapon + Boots
                                Column(
                                    modifier = Modifier.width(74.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    HeroGearSlotTile(
                                        slotType = HeroGearSlotType.WEAPON,
                                        label = str.gearWeapon,
                                        heroClass = hero.heroClass,
                                        gearLevel = hero.gearLevel,
                                        accentColor = accent,
                                        selected = selectedSlot == HeroGearSlotType.WEAPON,
                                        onClick = { selectedSlot = HeroGearSlotType.WEAPON }
                                    )
                                    HeroGearSlotTile(
                                        slotType = HeroGearSlotType.BOOTS,
                                        label = str.gearBoots,
                                        heroClass = hero.heroClass,
                                        gearLevel = hero.gearLevel,
                                        accentColor = accent,
                                        selected = selectedSlot == HeroGearSlotType.BOOTS,
                                        onClick = { selectedSlot = HeroGearSlotType.BOOTS }
                                    )
                                }
                            }
                        }
                    }

                    // Selected Gear Slot Inspector & Direct Iron Upgrade
                    SelectedGearInspectorCard(
                        slotType = selectedSlot,
                        hero = hero,
                        state = state,
                        gearIronCost = gearIronCost,
                        accentColor = accent,
                        onUpgradeGear = onUpgradeGear
                    )

                    // Live Combat Stats & Skill Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                HeroStatBadge(
                                    label = if (str.isRtl) "الهجوم" else "ATK",
                                    value = "${GameCatalog.heroAttack(hero, state)}",
                                    color = FurnaceOrange
                                )
                                HeroStatBadge(
                                    label = if (str.isRtl) "الصحة" else "HP",
                                    value = "${GameCatalog.heroMaxHp(hero, state)}",
                                    color = EmeraldSafe
                                )
                                HeroStatBadge(
                                    label = if (str.isRtl) "الدفاع" else "DEF",
                                    value = "${GameCatalog.heroDefense(hero, state)}",
                                    color = IceCyan
                                )
                            }
                            HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                            Text(
                                text = "⚡ ${if (str.isRtl) hero.skillNameAr else hero.skillNameEn}: ${if (str.isRtl) hero.skillDescAr else hero.skillDescEn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = IceGlow
                            )
                        }
                    }

                    // Hero Quick Actions: Formation, Level Up, Star Promotion
                    if (hero.unlocked) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = inFormation,
                                onClick = onToggleFormation,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("hero_modal_formation_chip"),
                                label = {
                                    Text(
                                        text = if (inFormation) "✓ ${str.formation}" else str.selectHero,
                                        fontSize = 11.sp
                                    )
                                }
                            )
                            OutlinedButton(
                                onClick = onLevelUp,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("hero_modal_level_up"),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${str.levelUp}\n($xpCost XP)",
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 12.sp
                                )
                            }
                            OutlinedButton(
                                onClick = onPromoteStar,
                                enabled = hero.stars < 5,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("hero_modal_promote_star"),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${str.promoteStar}\n(${hero.shards}/$shardCost)",
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroGearSlotTile(
    slotType: HeroGearSlotType,
    label: String,
    heroClass: HeroClass,
    gearLevel: Int,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tierColor = gearTierColor(gearLevel)
    val str = LocalAppStrings.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("hero_gear_slot_${slotType.name.lowercase()}")
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (selected) tierColor.copy(alpha = 0.28f) else SlateElevated,
                            SlateAbyss
                        )
                    )
                )
                .border(
                    width = if (selected) 2.2.dp else 1.3.dp,
                    color = if (selected) WarmGold else tierColor.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            HeroGearIllustration(
                slotType = slotType,
                heroClass = heroClass,
                gearLevel = gearLevel,
                accentColor = accentColor,
                modifier = Modifier.size(48.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(SlateAbyss.copy(alpha = 0.90f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${str.levelShort}.$gearLevel",
                    fontSize = 9.sp,
                    color = WarmGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (selected) WarmGold else FrostWhite,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SelectedGearInspectorCard(
    slotType: HeroGearSlotType,
    hero: HeroInstance,
    state: GameState,
    gearIronCost: Int,
    accentColor: Color,
    onUpgradeGear: () -> Unit
) {
    val str = LocalAppStrings.current
    val tierColor = gearTierColor(hero.gearLevel)
    val slotTitle = when (slotType) {
        HeroGearSlotType.HELM -> str.gearHelm
        HeroGearSlotType.WEAPON -> str.gearWeapon
        HeroGearSlotType.ARMOR -> str.gearArmor
        HeroGearSlotType.BOOTS -> str.gearBoots
    }
    val weaponSubtitle = when (hero.heroClass) {
        HeroClass.INFANTRY -> if (str.isRtl) "سيف الخوبش الملكي" else "Royal Khopesh Blade"
        HeroClass.LANCER -> if (str.isRtl) "رمح حورس المجنح" else "Horus Winged Spear"
        HeroClass.MARKSMAN -> if (str.isRtl) "قوس النيل المركب" else "Nile Composite Bow"
    }
    val slotSubtitle = when (slotType) {
        HeroGearSlotType.HELM -> if (str.isRtl) "+${hero.gearLevel * 38} صحة • +${hero.gearLevel * 4} دفاع" else "+${hero.gearLevel * 38} HP • +${hero.gearLevel * 4} DEF"
        HeroGearSlotType.WEAPON -> "$weaponSubtitle • +${hero.gearLevel * 18} ${if (str.isRtl) "هجوم" else "ATK"}"
        HeroGearSlotType.ARMOR -> if (str.isRtl) "+${hero.gearLevel * 6} دفاع • +${hero.gearLevel * 37} صحة" else "+${hero.gearLevel * 6} DEF • +${hero.gearLevel * 37} HP"
        HeroGearSlotType.BOOTS -> if (str.isRtl) "+${hero.gearLevel * 9} فتك وسرعة المسيرة" else "+${hero.gearLevel * 9} Lethality & March Speed"
    }
    val tierName = when {
        hero.gearLevel >= 9 -> if (str.isRtl) "شمسي نادر" else "Solar Mythic"
        hero.gearLevel >= 6 -> if (str.isRtl) "أسطوري ذهبي" else "Mythic Gold"
        hero.gearLevel >= 3 -> if (str.isRtl) "ملحمي أرجواني" else "Epic Violet"
        else -> if (str.isRtl) "نادر أزرق" else "Rare Sapphire"
    }
    val canAffordIron = state.resources.iron >= gearIronCost

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.2.dp, tierColor.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateAbyss)
                    .border(1.5.dp, tierColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                HeroGearIllustration(
                    slotType = slotType,
                    heroClass = hero.heroClass,
                    gearLevel = hero.gearLevel,
                    accentColor = accentColor,
                    modifier = Modifier.size(50.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = slotTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = FrostWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(tierColor.copy(alpha = 0.22f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = tierName,
                            fontSize = 10.sp,
                            color = tierColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = slotSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldSafe
                )
            }

            if (hero.unlocked) {
                Button(
                    onClick = onUpgradeGear,
                    enabled = hero.gearLevel < 10 && canAffordIron,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("hero_modal_upgrade_gear_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmGold,
                        contentColor = SlateAbyss
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (hero.gearLevel >= 10) "MAX" else "${str.upgradeGear} ${hero.gearLevel + 1}\n($gearIronCost ⚙)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatBadge(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MistText)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
    }
}
