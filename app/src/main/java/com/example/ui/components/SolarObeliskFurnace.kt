package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.LocalAppStrings
import com.example.ui.art.FurnaceVectorIllustration
import com.example.ui.art.ResIconType
import com.example.ui.art.ResourceVectorIcon
import com.example.ui.theme.*
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Full interactive Solar Obelisk Furnace component visualizing:
 * - Animated 3D Solar Obelisk core with radial thermal aura & ember particles
 * - Heat levels (10-stage obelisk output, camp vs ambient temperature delta, thermal ring gauge)
 * - Fuel (coal) consumption rate, production vs burn balance, and remaining fuel runway
 */
@Composable
fun SolarObeliskFurnace(
    level: Int,
    overdrive: Boolean,
    campTempC: Int,
    ambientTempC: Int,
    coalStock: Double,
    coalBurnPerMin: Double,
    coalProdPerMin: Double = 0.0,
    isBlizzardActive: Boolean = false,
    fuelRate: Double = 1.0,
    boosterRemainingSec: Int = 0,
    onTapObelisk: (() -> Unit)? = null,
    onToggleOverdrive: (() -> Unit)? = null,
    onSetFuelRate: ((Double) -> Unit)? = null,
    onActivateBooster: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val str = LocalAppStrings.current
    val safeLevel = level.coerceIn(1, 10)
    val heatFraction by animateFloatAsState(
        targetValue = ((campTempC + 60f) / 86f).coerceIn(0.08f, 1f),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "obeliskHeatSweep"
    )
    val maxExpectedBurn = (8.0 + 10 * 3.5) * 2.25 * 1.55
    val burnFraction by animateFloatAsState(
        targetValue = (coalBurnPerMin / maxExpectedBurn).toFloat().coerceIn(0.08f, 1f),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "obeliskFuelSweep"
    )

    val thermalColor by animateColorAsState(
        targetValue = when {
            coalStock <= 0.5 -> IceCyan
            overdrive -> FurnaceOrange
            campTempC >= 10 -> WarmGold
            campTempC >= 0 -> FurnaceAmber
            else -> IceCyan
        },
        animationSpec = tween(350),
        label = "thermalColor"
    )

    val infinite = rememberInfiniteTransition(label = "obeliskTelemetry")
    val emberPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (overdrive) 1200 else 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emberPhase"
    )

    val netCoalPerMin = coalProdPerMin - coalBurnPerMin
    val netBurnOnly = (-netCoalPerMin).coerceAtLeast(0.0)
    val runwayMinutes = if (netBurnOnly > 0.1) (coalStock / netBurnOnly).roundToInt() else -1
    val isLowCoal = coalStock <= (coalBurnPerMin * 1.5).coerceAtLeast(15.0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("solar_obelisk_furnace_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateAbyss),
        border = androidx.compose.foundation.BorderStroke(
            width = if (overdrive) 2.dp else 1.4.dp,
            color = if (isLowCoal) CrimsonAlert.copy(alpha = 0.85f) else thermalColor.copy(alpha = 0.78f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SlateSurface.copy(alpha = 0.92f),
                            SlateAbyss,
                            if (overdrive) Color(0xFF2B1508).copy(alpha = 0.75f) else SlateAbyss
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Visual Core: Concentric Heat Output Arc + Fuel Burn Arc + Animated Solar Obelisk
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .then(
                            if (onTapObelisk != null) {
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onTapObelisk() }
                            } else {
                                Modifier
                            }
                        )
                        .testTag("solar_obelisk_core_dial"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeOuter = 7.dp.toPx()
                        val strokeInner = 5.dp.toPx()
                        val outerInset = strokeOuter / 2f + 2.dp.toPx()
                        val innerInset = outerInset + strokeOuter + 3.dp.toPx()

                        // Outer track & sweep: Heat Output Arc
                        drawArc(
                            color = SlateBorder.copy(alpha = 0.45f),
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            topLeft = Offset(outerInset, outerInset),
                            size = Size(size.width - outerInset * 2, size.height - outerInset * 2),
                            style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(IceCyan, WarmGold, FurnaceOrange, PapyrusCream)
                            ),
                            startAngle = 135f,
                            sweepAngle = 270f * heatFraction,
                            useCenter = false,
                            topLeft = Offset(outerInset, outerInset),
                            size = Size(size.width - outerInset * 2, size.height - outerInset * 2),
                            style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                        )

                        // Inner track & sweep: Coal Consumption Rate Arc
                        drawArc(
                            color = SlateCard.copy(alpha = 0.85f),
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            topLeft = Offset(innerInset, innerInset),
                            size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
                            style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = if (overdrive) CrimsonAlert else FurnaceAmber,
                            startAngle = 135f,
                            sweepAngle = 270f * burnFraction,
                            useCenter = false,
                            topLeft = Offset(innerInset, innerInset),
                            size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
                            style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                        )

                        // Rising glowing coal embers around the obelisk core
                        val emberCount = if (overdrive) 8 else 4
                        for (i in 0 until emberCount) {
                            val p = (emberPhase + i / emberCount.toFloat()) % 1f
                            val ex = size.width * (0.28f + 0.44f * ((i * 37) % 10) / 10f) +
                                sin((p * 6.28f + i).toDouble()).toFloat() * 4.dp.toPx()
                            val ey = size.height * (0.78f - p * 0.56f)
                            drawCircle(
                                color = (if (overdrive) FurnaceOrange else WarmGold).copy(alpha = (1f - p) * 0.85f),
                                radius = (1.6f + (1f - p) * 2.2f).dp.toPx(),
                                center = Offset(ex, ey)
                            )
                        }
                    }

                    FurnaceVectorIllustration(
                        level = safeLevel,
                        overdrive = overdrive,
                        modifier = Modifier.size(74.dp)
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SlateCard)
                            .border(1.dp, thermalColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${campTempC}°C",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = thermalColor
                        )
                    }
                }

                // Right Column: Heat Level Stages + Fuel Consumption Breakdown
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Thermostat,
                                contentDescription = str.heatLevelLabel,
                                tint = thermalColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = str.heatLevelLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = FrostWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${str.levelShort}.$safeLevel/10",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // 10-Segment Visual Heat Level Bars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("obelisk_heat_level_bars"),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (stage in 1..10) {
                            val active = stage <= safeLevel
                            val barColor = when {
                                !active -> SlateBorder.copy(alpha = 0.45f)
                                overdrive -> FurnaceOrange
                                stage >= 7 -> WarmGold
                                else -> NileTurquoise
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(barColor)
                            )
                        }
                    }

                    // Camp vs Outside Temp + Storm Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${str.campTemp}: ${campTempC}°C",
                            style = MaterialTheme.typography.labelSmall,
                            color = thermalColor,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (isBlizzardActive) {
                                Icon(
                                    imageVector = Icons.Default.AcUnit,
                                    contentDescription = null,
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = "${str.ambientTemp}: ${ambientTempC}°C",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isBlizzardActive) CrimsonAlert else MistText
                            )
                        }
                    }

                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))

                    // Fuel (Coal) Consumption Visual Bar & Telemetry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ResourceVectorIcon(type = ResIconType.COAL, size = 14.dp)
                            Text(
                                text = str.coalBurn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MistText,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "-${coalBurnPerMin.roundToInt()}/m" + if (overdrive) " (2.25x)" else if (isBlizzardActive) " (1.55x)" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (overdrive || isBlizzardActive) CrimsonAlert else FurnaceAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { burnFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .testTag("obelisk_fuel_burn_bar"),
                        color = if (overdrive) CrimsonAlert else FurnaceAmber,
                        trackColor = SlateCard
                    )
                }
            }

            // Fuel Reserve, Net Production vs Burn & Runway Footer Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateCard.copy(alpha = 0.85f))
                    .border(1.dp, SlateBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(str.fuelReserveLabel, fontSize = 10.sp, color = MistText)
                    Text(
                        text = "${coalStock.roundToInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isLowCoal) CrimsonAlert else FrostWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(str.netCoalLabel, fontSize = 10.sp, color = MistText)
                    val netInt = netCoalPerMin.roundToInt()
                    Text(
                        text = if (netInt >= 0) "+$netInt/m" else "$netInt/m",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (netInt >= 0) EmeraldSafe else CrimsonAlert,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(str.burnDurationLabel, fontSize = 10.sp, color = MistText)
                    Text(
                        text = if (runwayMinutes < 0) "∞" else "${runwayMinutes}m",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (runwayMinutes in 0..3) CrimsonAlert else NileTurquoise,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isLowCoal) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrimsonAlert.copy(alpha = 0.16f))
                        .border(1.dp, CrimsonAlert.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                    Text(
                        text = str.lowCoalAlert,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonAlert,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (onToggleOverdrive != null) {
                Button(
                    onClick = onToggleOverdrive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("solar_obelisk_overdrive_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (overdrive) FurnaceOrange else SlateElevated,
                        contentColor = if (overdrive) SlateAbyss else FrostWhite
                    )
                ) {
                    Icon(
                        imageVector = if (overdrive) Icons.Default.Whatshot else Icons.Default.LocalFireDepartment,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (overdrive) "${str.overdrive}: ON (2.25x 🔥)" else "${str.normalPower} → ${str.overdrive}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (onSetFuelRate != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "⛽ ${str.fuelRateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            0.5 to str.fuelEco,
                            1.0 to str.fuelNormal,
                            1.5 to str.fuelMax
                        ).forEach { (rate, label) ->
                            val selected = kotlin.math.abs(fuelRate - rate) < 0.01
                            FilterChip(
                                selected = selected,
                                onClick = { onSetFuelRate(rate) },
                                modifier = Modifier.weight(1f).testTag("furnace_fuel_rate_${rate}"),
                                label = {
                                    Text(
                                        label,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        color = if (selected) SlateAbyss else FrostWhite
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = SlateElevated,
                                    selectedContainerColor = WarmGold
                                )
                            )
                        }
                    }
                }
            }

            if (onActivateBooster != null) {
                if (boosterRemainingSec > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(FurnaceOrange.copy(alpha = 0.18f))
                            .border(1.dp, FurnaceOrange.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Whatshot, contentDescription = null, tint = FurnaceOrange, modifier = Modifier.size(18.dp))
                        Text(
                            text = "${str.emergencyBoosterActive}: +14°C • ${boosterRemainingSec}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = FurnaceAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onActivateBooster,
                        enabled = coalStock >= 80,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("furnace_emergency_booster_button"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = FurnaceAmber,
                            disabledContentColor = MistText
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, FurnaceAmber.copy(alpha = 0.8f))
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "🚨 ${str.emergencyBooster} (+14°C / 90s • 80 🔥)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact map-center Solar Obelisk Furnace hub used on CampMapScreen with circular Heat & Fuel Burn rings.
 */
@Composable
fun SolarObeliskFurnaceHub(
    level: Int,
    overdrive: Boolean,
    campTempC: Int,
    coalBurnPerMin: Double,
    coalStock: Double,
    highlighted: Boolean,
    onTapObelisk: () -> Unit,
    onToggleOverdrive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val str = LocalAppStrings.current
    val heatFraction by animateFloatAsState(
        targetValue = ((campTempC + 60f) / 86f).coerceIn(0.10f, 1f),
        animationSpec = tween(400),
        label = "hubHeatSweep"
    )
    val lowCoal = coalStock <= (coalBurnPerMin * 1.5).coerceAtLeast(15.0)
    val ringColor = when {
        lowCoal -> CrimsonAlert
        overdrive -> FurnaceOrange
        campTempC >= 0 -> WarmGold
        else -> IceCyan
    }

    Column(
        modifier = modifier.width(118.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(SlateSurface.copy(alpha = 0.78f))
                .border(
                    width = if (highlighted) 3.dp else 1.5.dp,
                    color = if (highlighted) WarmGold else ringColor.copy(alpha = 0.75f),
                    shape = CircleShape
                )
                .clickable { onTapObelisk() }
                .testTag("central_furnace_button"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                val strokeW = 4.dp.toPx()
                drawArc(
                    color = SlateBorder.copy(alpha = 0.45f),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(IceCyan, WarmGold, FurnaceOrange)),
                    startAngle = 140f,
                    sweepAngle = 260f * heatFraction,
                    useCenter = false,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }

            FurnaceVectorIllustration(
                level = level,
                overdrive = overdrive,
                modifier = Modifier.size(76.dp)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SlateAbyss.copy(alpha = 0.90f))
                    .border(1.dp, WarmGold, RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${str.levelShort}.$level • ${campTempC}°C",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = ringColor
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.horizontalGradient(
                        if (overdrive) listOf(FurnaceOrange, WarmGold)
                        else listOf(Color(0xFF15253A), Color(0xFF0E1B2B))
                    )
                )
                .border(1.dp, if (overdrive) WarmGold else IceCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .clickable { onToggleOverdrive() }
                .testTag("quick_overdrive_button")
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = (if (overdrive) "🔥 " else "") + "-${coalBurnPerMin.roundToInt()}/m",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (overdrive) SlateAbyss else IceGlow,
                maxLines = 1
            )
        }
    }
}
