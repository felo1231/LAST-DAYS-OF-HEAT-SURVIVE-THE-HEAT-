package com.example.ui.art

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.WorldNodeType
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.sin

/**
 * 3D Isometric Pharaonic Citadel artwork for both the player's home fortress
 * and other players' / neighboring kingdoms' castles on the Nile World Map.
 */
@Composable
fun IsometricCitadelWorldArt(
    furnaceLevel: Int,
    accentColor: Color,
    isHomeCitadel: Boolean,
    animPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pulse = 0.72f + 0.28f * sin(animPhase * 2f)

        // Alliance / Kingdom Territory Aura Ring under the fortress
        drawOval(
            brush = Brush.radialGradient(
                listOf(
                    accentColor.copy(alpha = if (isHomeCitadel) 0.34f else 0.24f),
                    Color.Transparent
                )
            ),
            topLeft = Offset(w * 0.04f, h * 0.56f),
            size = Size(w * 0.92f, h * 0.40f)
        )
        drawOval(
            color = accentColor.copy(alpha = 0.70f * pulse),
            topLeft = Offset(w * 0.08f, h * 0.60f),
            size = Size(w * 0.84f, h * 0.32f),
            style = Stroke(width = w * 0.025f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
        )

        // Isometric Fortress Base Platform (Sandstone & Lapis Trim)
        val baseTop = Path().apply {
            moveTo(w * 0.50f, h * 0.48f)
            lineTo(w * 0.84f, h * 0.66f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.16f, h * 0.66f)
            close()
        }
        val leftWall = Path().apply {
            moveTo(w * 0.16f, h * 0.66f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.50f, h * 0.92f)
            lineTo(w * 0.16f, h * 0.74f)
            close()
        }
        val rightWall = Path().apply {
            moveTo(w * 0.84f, h * 0.66f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.50f, h * 0.92f)
            lineTo(w * 0.84f, h * 0.74f)
            close()
        }
        drawPath(baseTop, brush = Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))))
        drawPath(leftWall, color = Color(0xFF92400E))
        drawPath(rightWall, color = Color(0xFF451A03))
        drawPath(baseTop, color = accentColor.copy(alpha = 0.85f), style = Stroke(width = w * 0.022f))

        // Four Corner Watch Towers
        val towerPositions = listOf(
            Offset(w * 0.22f, h * 0.62f),
            Offset(w * 0.78f, h * 0.62f),
            Offset(w * 0.50f, h * 0.46f),
            Offset(w * 0.50f, h * 0.77f)
        )
        towerPositions.forEachIndexed { idx, pos ->
            val tw = w * 0.11f
            val th = h * (if (idx == 2) 0.18f else 0.16f)
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(PapyrusCream, Color(0xFFB45309))),
                topLeft = Offset(pos.x - tw / 2f, pos.y - th),
                size = Size(tw, th),
                cornerRadius = CornerRadius(w * 0.02f)
            )
            // Battlement Cap
            drawRect(
                color = accentColor,
                topLeft = Offset(pos.x - tw * 0.58f, pos.y - th - h * 0.025f),
                size = Size(tw * 1.16f, h * 0.03f)
            )
        }

        // Gatehouse Archway + Flickering Braziers
        drawRoundRect(
            color = SlateAbyss,
            topLeft = Offset(w * 0.45f, h * 0.77f),
            size = Size(w * 0.10f, h * 0.11f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
        drawCircle(FurnaceAmber.copy(alpha = pulse), radius = w * 0.028f, center = Offset(w * 0.40f, h * 0.81f))
        drawCircle(FurnaceAmber.copy(alpha = pulse), radius = w * 0.028f, center = Offset(w * 0.60f, h * 0.81f))

        // Central Keep & Rising Pharaonic Solar Obelisk Spire
        val spireH = h * (0.38f + (furnaceLevel.coerceIn(1, 10) * 0.01f))
        val obeliskLeft = Path().apply {
            moveTo(w * 0.50f, h * 0.64f - spireH)
            lineTo(w * 0.42f, h * 0.66f)
            lineTo(w * 0.50f, h * 0.70f)
            close()
        }
        val obeliskRight = Path().apply {
            moveTo(w * 0.50f, h * 0.64f - spireH)
            lineTo(w * 0.58f, h * 0.66f)
            lineTo(w * 0.50f, h * 0.70f)
            close()
        }
        drawPath(obeliskLeft, brush = Brush.verticalGradient(listOf(PapyrusCream, WarmGold, Color(0xFFB45309))))
        drawPath(obeliskRight, brush = Brush.verticalGradient(listOf(WarmGold, Color(0xFF78350F))))

        // Glowing Solar Beacon Crown at the Obelisk Apex
        val apexY = h * 0.64f - spireH
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    FrostWhite,
                    if (isHomeCitadel) FurnaceAmber else accentColor,
                    Color.Transparent
                )
            ),
            radius = w * (0.14f * pulse),
            center = Offset(w * 0.50f, apexY)
        )
        drawCircle(
            color = if (isHomeCitadel) WarmGold else accentColor,
            radius = w * 0.048f,
            center = Offset(w * 0.50f, apexY)
        )

        // Fluttering Alliance Banner Flag in the Desert Breeze
        val poleTop = Offset(w * 0.78f, h * 0.30f)
        val poleBase = Offset(w * 0.78f, h * 0.47f)
        drawLine(PapyrusCream, poleBase, poleTop, strokeWidth = w * 0.024f, cap = StrokeCap.Round)
        val wave = sin(animPhase * 2.5f) * w * 0.03f
        val flag = Path().apply {
            moveTo(poleTop.x, poleTop.y)
            quadraticTo(w * 0.87f, poleTop.y + h * 0.02f + wave * 0.3f, w * 0.94f, poleTop.y + h * 0.04f + wave)
            lineTo(w * 0.90f, poleTop.y + h * 0.11f + wave * 0.6f)
            lineTo(poleTop.x, poleTop.y + h * 0.10f)
            close()
        }
        drawPath(flag, color = accentColor)
        drawPath(flag, color = FrostWhite.copy(alpha = 0.65f), style = Stroke(width = 1.2f))
    }
}

/**
 * Living animated Nile creatures: Frost Nile Crocodile, Glacial Anubis Jackal, and Cryo Sphinx Boss.
 */
@Composable
fun WorldLivingCreatureArt(
    type: WorldNodeType,
    animPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val breathe = sin(animPhase * 2.2f)
        val eyePulse = 0.7f + 0.3f * sin(animPhase * 3f)

        // Ground shadow + icy ripple
        drawOval(
            color = SlateAbyss.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.14f, h * 0.72f),
            size = Size(w * 0.72f, h * 0.18f)
        )

        when (type) {
            WorldNodeType.POLAR_BEAR -> {
                // تمساح النيل المتجمد (Armored Frost Nile Crocodile)
                val body = Path().apply {
                    moveTo(w * 0.12f, h * 0.62f)
                    quadraticTo(w * 0.42f, h * 0.36f, w * 0.78f, h * 0.46f)
                    lineTo(w * 0.92f, h * 0.54f)
                    lineTo(w * 0.74f, h * 0.62f)
                    quadraticTo(w * 0.45f, h * 0.72f, w * 0.12f, h * 0.66f)
                    close()
                }
                drawPath(body, brush = Brush.horizontalGradient(listOf(Color(0xFF0F766E), NileTurquoise, IceCyan)))
                drawPath(body, color = FrostWhite.copy(alpha = 0.7f), style = Stroke(width = w * 0.03f))
                // Frost dorsal spines
                for (i in 0..3) {
                    val sx = w * (0.28f + i * 0.11f)
                    val sy = h * (0.46f - i * 0.015f)
                    val spike = Path().apply {
                        moveTo(sx - w * 0.04f, sy + h * 0.05f)
                        lineTo(sx, sy - h * 0.06f)
                        lineTo(sx + w * 0.04f, sy + h * 0.05f)
                        close()
                    }
                    drawPath(spike, color = IceGlow)
                }
                // Snapping lower jaw animation
                val jawDrop = (breathe * 0.5f + 0.5f) * h * 0.05f
                drawLine(
                    color = PapyrusCream,
                    start = Offset(w * 0.72f, h * 0.58f),
                    end = Offset(w * 0.90f, h * 0.60f + jawDrop),
                    strokeWidth = w * 0.06f,
                    cap = StrokeCap.Round
                )
                drawCircle(CrimsonAlert.copy(alpha = eyePulse), radius = w * 0.045f, center = Offset(w * 0.74f, h * 0.47f))
            }

            WorldNodeType.FROST_BEAST -> {
                // ذئب أنوبيس الجليدي (Glacial Anubis Jackal)
                drawCircle(
                    brush = Brush.radialGradient(listOf(CrimsonAlert.copy(alpha = 0.30f), Color.Transparent)),
                    radius = w * 0.45f,
                    center = Offset(w * 0.50f, h * 0.52f)
                )
                val head = Path().apply {
                    moveTo(w * 0.30f, h * 0.78f)
                    lineTo(w * 0.32f, h * 0.38f)
                    lineTo(w * 0.24f, h * 0.12f) // Left Jackal Ear
                    lineTo(w * 0.42f, h * 0.30f)
                    lineTo(w * 0.58f, h * 0.30f)
                    lineTo(w * 0.76f, h * 0.12f) // Right Jackal Ear
                    lineTo(w * 0.68f, h * 0.38f)
                    lineTo(w * 0.70f, h * 0.78f)
                    close()
                }
                drawPath(head, brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))))
                drawPath(head, color = IceCyan, style = Stroke(width = w * 0.032f))
                // Golden Pharaoh Collar
                drawArc(
                    color = WarmGold,
                    startAngle = 10f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(w * 0.30f, h * 0.58f),
                    size = Size(w * 0.40f, h * 0.20f),
                    style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
                )
                // Glowing Crimson Jackal Eyes
                drawCircle(CrimsonAlert.copy(alpha = eyePulse), radius = w * 0.048f, center = Offset(w * 0.41f, h * 0.45f))
                drawCircle(CrimsonAlert.copy(alpha = eyePulse), radius = w * 0.048f, center = Offset(w * 0.59f, h * 0.45f))
            }

            WorldNodeType.YETI_BOSS -> {
                // أبو الهول الجليدي (Cryo Sphinx Boss)
                val haloRadius = w * (0.42f + breathe * 0.04f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(MythicPurple.copy(alpha = 0.42f), Color.Transparent)),
                    radius = haloRadius,
                    center = Offset(w * 0.50f, h * 0.48f)
                )
                // Nemes Royal Crown & Sphinx Shoulders
                val nemes = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.80f, h * 0.34f)
                    lineTo(w * 0.84f, h * 0.78f)
                    lineTo(w * 0.16f, h * 0.78f)
                    lineTo(w * 0.20f, h * 0.34f)
                    close()
                }
                drawPath(nemes, brush = Brush.verticalGradient(listOf(IceGlow, Color(0xFF6D28D9), SlateAbyss)))
                drawPath(nemes, color = WarmGold, style = Stroke(width = w * 0.04f))
                // Sphinx Faceplate + Glowing Eyes + Uraeus Crown Gem
                drawCircle(Color(0xFF1E293B), radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.48f))
                drawCircle(WarmGold, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.24f))
                drawCircle(IceCyan.copy(alpha = eyePulse), radius = w * 0.045f, center = Offset(w * 0.42f, h * 0.46f))
                drawCircle(IceCyan.copy(alpha = eyePulse), radius = w * 0.045f, center = Offset(w * 0.58f, h * 0.46f))
            }

            else -> {
                drawCircle(IceCyan, radius = w * 0.3f)
            }
        }
    }
}

/**
 * Living animated resource sites on the Nile World Map.
 */
@Composable
fun WorldResourceMineArt(
    type: WorldNodeType,
    animPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val glow = 0.65f + 0.35f * sin(animPhase * 2.4f)

        when (type) {
            WorldNodeType.COAL_VEIN -> {
                // مقلع فحم الصحراء — Glowing Ember Pit & Timber Mine Frame
                drawOval(
                    color = FurnaceOrange.copy(alpha = 0.28f * glow),
                    topLeft = Offset(w * 0.10f, h * 0.50f),
                    size = Size(w * 0.80f, h * 0.36f)
                )
                val mound = Path().apply {
                    moveTo(w * 0.16f, h * 0.76f)
                    lineTo(w * 0.34f, h * 0.36f)
                    lineTo(w * 0.54f, h * 0.24f)
                    lineTo(w * 0.78f, h * 0.46f)
                    lineTo(w * 0.86f, h * 0.76f)
                    close()
                }
                drawPath(mound, brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))))
                drawPath(mound, color = RareBlue, style = Stroke(width = w * 0.03f))
                drawCircle(FurnaceAmber.copy(alpha = glow), radius = w * 0.07f, center = Offset(w * 0.48f, h * 0.54f))
                drawCircle(WarmGold.copy(alpha = glow), radius = w * 0.05f, center = Offset(w * 0.62f, h * 0.64f))
            }

            WorldNodeType.ANCIENT_TIMBER -> {
                // واحة أخشاب متجمدة — Shimmering Oasis Pool + Swaying Palm + Stacked Timber
                drawOval(
                    brush = Brush.radialGradient(listOf(NileTurquoise, Color(0xFF0F766E))),
                    topLeft = Offset(w * 0.18f, h * 0.62f),
                    size = Size(w * 0.68f, h * 0.26f)
                )
                val sway = sin(animPhase * 1.8f) * w * 0.04f
                val crown = Offset(w * 0.46f + sway, h * 0.34f)
                drawLine(Color(0xFF92400E), Offset(w * 0.42f, h * 0.70f), crown, strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                listOf(
                    Offset(-w * 0.26f, -h * 0.06f),
                    Offset(w * 0.26f, -h * 0.06f),
                    Offset(-w * 0.18f, -h * 0.20f),
                    Offset(w * 0.18f, -h * 0.20f)
                ).forEach { dir ->
                    drawLine(EmeraldSafe, crown, crown + dir, strokeWidth = w * 0.075f, cap = StrokeCap.Round)
                    drawLine(FrostWhite.copy(alpha = 0.75f), crown, crown + dir * 0.75f, strokeWidth = w * 0.03f, cap = StrokeCap.Round)
                }
                // Stacked logs
                drawRoundRect(Color(0xFFB45309), Offset(w * 0.58f, h * 0.64f), Size(w * 0.26f, h * 0.12f), CornerRadius(w * 0.04f))
            }

            WorldNodeType.IRON_DEPOSIT -> {
                // معدن حديد النوبة — Metallic Obsidian & Silver Ore Crystals
                drawCircle(
                    brush = Brush.radialGradient(listOf(EpicViolet.copy(alpha = 0.32f * glow), Color.Transparent)),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.54f)
                )
                val crystal1 = Path().apply {
                    moveTo(w * 0.28f, h * 0.78f)
                    lineTo(w * 0.42f, h * 0.22f)
                    lineTo(w * 0.58f, h * 0.34f)
                    lineTo(w * 0.60f, h * 0.78f)
                    close()
                }
                val crystal2 = Path().apply {
                    moveTo(w * 0.54f, h * 0.78f)
                    lineTo(w * 0.70f, h * 0.36f)
                    lineTo(w * 0.84f, h * 0.56f)
                    lineTo(w * 0.78f, h * 0.78f)
                    close()
                }
                drawPath(crystal1, brush = Brush.linearGradient(listOf(FrostWhite, Color(0xFF94A3B8), EpicViolet)))
                drawPath(crystal2, brush = Brush.linearGradient(listOf(IceGlow, Color(0xFF475569))))
                drawCircle(FrostWhite.copy(alpha = glow), radius = w * 0.045f, center = Offset(w * 0.46f, h * 0.34f))
            }

            else -> Unit
        }
    }
}

/**
 * Monumental Civilization Citadel ("قلعة الحضارة") at the center (1000, 1000) of the 2000x2000 Nile world.
 */
@Composable
fun CivilizationCitadelWorldArt(
    animPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pulse = 0.72f + 0.28f * sin(animPhase * 2f)

        // Grand Royal Sunfire Aura
        drawCircle(
            brush = Brush.radialGradient(
                listOf(WarmGold.copy(alpha = 0.45f * pulse), FurnaceOrange.copy(alpha = 0.20f), Color.Transparent)
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.50f, h * 0.56f)
        )
        drawOval(
            color = WarmGold.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.04f, h * 0.52f),
            size = Size(w * 0.92f, h * 0.42f),
            style = Stroke(width = w * 0.024f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), animPhase * 20f))
        )

        // Stepped Royal Octagonal Marble & Gold Plaza
        val plaza = Path().apply {
            moveTo(w * 0.50f, h * 0.40f)
            lineTo(w * 0.88f, h * 0.62f)
            lineTo(w * 0.50f, h * 0.86f)
            lineTo(w * 0.12f, h * 0.62f)
            close()
        }
        drawPath(plaza, brush = Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))))
        drawPath(plaza, color = WarmGold, style = Stroke(width = w * 0.028f))

        // Four Corner Golden Obelisks flanking the Sunfire Keep
        val obeliskBases = listOf(
            Offset(w * 0.20f, h * 0.58f),
            Offset(w * 0.80f, h * 0.58f),
            Offset(w * 0.50f, h * 0.36f),
            Offset(w * 0.50f, h * 0.78f)
        )
        obeliskBases.forEach { base ->
            val shaft = Path().apply {
                moveTo(base.x, base.y - h * 0.18f)
                lineTo(base.x + w * 0.035f, base.y)
                lineTo(base.x - w * 0.035f, base.y)
                close()
            }
            drawPath(shaft, brush = Brush.verticalGradient(listOf(PapyrusCream, WarmGold)))
            drawCircle(FurnaceAmber.copy(alpha = pulse), radius = w * 0.026f, center = Offset(base.x, base.y - h * 0.19f))
        }

        // Central Monumental Golden Sunfire Pyramid-Dome Keep
        val leftFace = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.24f, h * 0.62f)
            lineTo(w * 0.50f, h * 0.72f)
            close()
        }
        val rightFace = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.76f, h * 0.62f)
            lineTo(w * 0.50f, h * 0.72f)
            close()
        }
        drawPath(leftFace, brush = Brush.verticalGradient(listOf(FrostWhite, WarmGold, Color(0xFFB45309))))
        drawPath(rightFace, brush = Brush.verticalGradient(listOf(WarmGold, FurnaceOrange, Color(0xFF78350F))))
        drawPath(leftFace, color = PapyrusCream.copy(alpha = 0.75f), style = Stroke(width = w * 0.015f))

        // Blazing Solar Sun-Disc Crown floating above Apex
        drawCircle(
            brush = Brush.radialGradient(listOf(FrostWhite, WarmGold, FurnaceOrange.copy(alpha = 0.0f))),
            radius = w * 0.16f * pulse,
            center = Offset(w * 0.50f, h * 0.11f)
        )
        drawCircle(color = PapyrusCream, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.11f))
    }
}

/**
 * Pharaonic Solar Defense Cannon Turret ("المدفع الدفاعي") stationed around Civilization Citadel.
 */
@Composable
fun DefenseCannonWorldArt(
    aimAngleDeg: Float,
    animPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pulse = 0.65f + 0.35f * sin(animPhase * 3.2f)

        // Targeting Radar Ring
        drawCircle(
            color = FurnaceOrange.copy(alpha = 0.48f * pulse),
            radius = w * 0.44f,
            center = Offset(w * 0.50f, h * 0.54f),
            style = Stroke(width = w * 0.028f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
        )

        // Armored Basalt & Brass Bastion Base
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF475569), Color(0xFF0F172A))),
            radius = w * 0.32f,
            center = Offset(w * 0.50f, h * 0.56f)
        )
        drawCircle(
            color = WarmGold,
            radius = w * 0.32f,
            center = Offset(w * 0.50f, h * 0.56f),
            style = Stroke(width = w * 0.04f)
        )

        // Aimed Solar Cannon Barrel + Firing Energy Core
        rotate(degrees = aimAngleDeg, pivot = Offset(w * 0.50f, h * 0.54f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(PapyrusCream, WarmGold, Color(0xFF78350F))),
                topLeft = Offset(w * 0.42f, h * 0.12f),
                size = Size(w * 0.16f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.05f)
            )
            // Barrel Rings
            drawRect(
                color = SlateAbyss,
                topLeft = Offset(w * 0.40f, h * 0.24f),
                size = Size(w * 0.20f, h * 0.05f)
            )
            // Muzzle Solar Flame Pulse
            drawCircle(
                brush = Brush.radialGradient(listOf(FrostWhite, FurnaceOrange, Color.Transparent)),
                radius = w * 0.12f * pulse,
                center = Offset(w * 0.50f, h * 0.10f)
            )
        }

        // Turret Dome Core
        drawCircle(
            brush = Brush.radialGradient(listOf(WarmGold, FurnaceOrange)),
            radius = w * 0.15f,
            center = Offset(w * 0.50f, h * 0.54f)
        )
    }
}

/**
 * Heavy Frontier Alliance Fortress ("حصن") distinct from regular player castles.
 */
@Composable
fun FortressWorldArt(
    accentColor: Color,
    level: Int,
    animPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pulse = 0.72f + 0.28f * sin(animPhase * 2.1f)

        // Fortress Territory Zone
        drawOval(
            color = accentColor.copy(alpha = 0.20f),
            topLeft = Offset(w * 0.06f, h * 0.54f),
            size = Size(w * 0.88f, h * 0.38f)
        )
        drawOval(
            color = accentColor.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.08f, h * 0.56f),
            size = Size(w * 0.84f, h * 0.34f),
            style = Stroke(width = w * 0.025f)
        )

        // Wide Heavy Stone Bastion Walls
        val fortressBody = Path().apply {
            moveTo(w * 0.20f, h * 0.46f)
            lineTo(w * 0.80f, h * 0.46f)
            lineTo(w * 0.88f, h * 0.74f)
            lineTo(w * 0.50f, h * 0.86f)
            lineTo(w * 0.12f, h * 0.74f)
            close()
        }
        drawPath(fortressBody, brush = Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))))
        drawPath(fortressBody, color = accentColor, style = Stroke(width = w * 0.03f))

        // Twin Front Siege Bastions
        listOf(w * 0.22f, w * 0.68f).forEach { tx ->
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF334155))),
                topLeft = Offset(tx, h * 0.34f),
                size = Size(w * 0.12f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.03f)
            )
            drawCircle(WarmGold.copy(alpha = pulse), radius = w * 0.03f, center = Offset(tx + w * 0.06f, h * 0.32f))
        }

        // Central Citadel Keep & Crenellated Crown
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(PapyrusCream, Color(0xFF92400E))),
            topLeft = Offset(w * 0.38f, h * 0.22f),
            size = Size(w * 0.24f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.03f)
        )
        drawCircle(accentColor.copy(alpha = pulse), radius = w * (0.06f + level * 0.002f), center = Offset(w * 0.50f, h * 0.20f))

        // Large Alliance War Banner
        drawLine(PapyrusCream, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.06f), strokeWidth = w * 0.025f)
        val wave = sin(animPhase * 2.5f) * w * 0.035f
        val flag = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.74f, h * 0.10f + wave)
            lineTo(w * 0.68f, h * 0.19f + wave * 0.6f)
            lineTo(w * 0.50f, h * 0.16f)
            close()
        }
        drawPath(flag, color = accentColor)
    }
}

/**
 * Draws the 2000x2000 living Nile World terrain:
 * 1) Outer Glacial Tundra with snow plateaus & frost-capped mountain ridges
 * 2) Mid Frosted-Desert Frontier with sandstone dunes & fortress causeways
 * 3) Inner Sunfire Core with inlaid golden solar plaza & cannon energy conduits
 * 4) Grand Western Nile River & Delta with 3 torch-lit bridges, drifting ice floes & Felucca boats
 */
fun DrawScope.drawLivingNileTerrain(
    roamPhase: Float,
    wavePhase: Float
) {
    val cw = size.width
    val ch = size.height
    val center = Offset(cw * 0.50f, ch * 0.50f)
    val minDim = minOf(cw, ch)

    // 1. Multi-Zone Biome Base Gradient (Frozen Sky -> Snowfield Basin -> Deep Glacier Rim)
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF7FB8E6), // Bright frost-kissed sky core
                0.22f to Color(0xFF4A7FB5), // Icy mid tundra
                0.48f to Color(0xFF2A548C), // Snowfield frontier
                0.76f to Color(0xFF16345F), // Outer glacier rim
                1.00f to Color(0xFF0B1F42)  // Deep polar border
            ),
            center = center,
            radius = minDim * 0.72f
        )
    )

    // Glowing moon with soft halo (upper corner, like the frozen highland sky)
    val moonCenter = Offset(cw * 0.84f, ch * 0.12f)
    val moonR = minDim * 0.035f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                FrostWhite.copy(alpha = 0.35f),
                IceGlow.copy(alpha = 0.14f),
                Color.Transparent
            )
        ),
        radius = moonR * 3.4f,
        center = moonCenter
    )
    drawCircle(brush = Brush.radialGradient(listOf(FrostWhite, IceGlow)), radius = moonR, center = moonCenter)
    drawCircle(color = Color(0xFFBFE3F7).copy(alpha = 0.55f), radius = moonR * 0.22f, center = Offset(moonCenter.x - moonR * 0.3f, moonCenter.y - moonR * 0.25f))

    // Distant jagged snow-capped mountain ranges along the map edges
    fun drawMountainRange(anchorX: Float, anchorY: Float, width: Float, peakH: Float, alpha: Float) {
        val peaks = 5
        var x = anchorX
        repeat(peaks) { i ->
            val w = width / peaks
            val h = peakH * (0.65f + (i % 3) * 0.18f)
            val mountain = Path().apply {
                moveTo(x, anchorY)
                lineTo(x + w * 0.5f, anchorY - h)
                lineTo(x + w, anchorY)
                close()
            }
            drawPath(mountain, brush = Brush.verticalGradient(listOf(Color(0xFF3D5E8F), Color(0xFF24406B)), startY = anchorY - h, endY = anchorY), alpha = alpha)
            // Snowcap
            val cap = Path().apply {
                moveTo(x + w * 0.5f, anchorY - h)
                lineTo(x + w * 0.32f, anchorY - h * 0.55f)
                lineTo(x + w * 0.42f, anchorY - h * 0.62f)
                lineTo(x + w * 0.52f, anchorY - h * 0.52f)
                lineTo(x + w * 0.62f, anchorY - h * 0.60f)
                lineTo(x + w * 0.68f, anchorY - h * 0.55f)
                close()
            }
            drawPath(cap, color = FrostWhite.copy(alpha = 0.92f * alpha))
            x += w * 0.86f
        }
    }
    drawMountainRange(cw * 0.02f, ch * 0.10f, cw * 0.60f, minDim * 0.10f, 0.85f)
    drawMountainRange(cw * 0.45f, ch * 0.08f, cw * 0.50f, minDim * 0.08f, 0.65f)
    drawMountainRange(cw * 0.05f, ch * 0.94f, cw * 0.55f, minDim * 0.09f, 0.55f)
    drawMountainRange(cw * 0.50f, ch * 0.96f, cw * 0.48f, minDim * 0.11f, 0.50f)

    // Frost-kissed moonlit snowfield washes (soft icy sheen across the plains)
    val desertDunes = listOf(
        Offset(cw * 0.66f, ch * 0.30f) to minDim * 0.16f,
        Offset(cw * 0.72f, ch * 0.70f) to minDim * 0.17f,
        Offset(cw * 0.34f, ch * 0.64f) to minDim * 0.14f,
        Offset(cw * 0.42f, ch * 0.24f) to minDim * 0.13f
    )
    desertDunes.forEach { (pt, r) ->
        drawCircle(
            brush = Brush.radialGradient(
                listOf(IceGlow.copy(alpha = 0.13f), Color.Transparent)
            ),
            radius = r,
            center = pt
        )
    }

    // Sculpted Outer Snowdrifts & Ice Plateaus
    val snowPlateaus = listOf(
        Offset(cw * 0.08f, ch * 0.12f) to minDim * 0.14f,
        Offset(cw * 0.90f, ch * 0.10f) to minDim * 0.16f,
        Offset(cw * 0.92f, ch * 0.89f) to minDim * 0.17f,
        Offset(cw * 0.08f, ch * 0.91f) to minDim * 0.15f,
        Offset(cw * 0.50f, ch * 0.05f) to minDim * 0.14f,
        Offset(cw * 0.50f, ch * 0.95f) to minDim * 0.14f,
        Offset(cw * 0.95f, ch * 0.50f) to minDim * 0.13f,
        Offset(cw * 0.05f, ch * 0.50f) to minDim * 0.12f
    )
    snowPlateaus.forEach { (pt, r) ->
        drawOval(
            brush = Brush.radialGradient(listOf(IceGlow.copy(alpha = 0.20f), IceCyan.copy(alpha = 0.06f), Color.Transparent)),
            topLeft = Offset(pt.x - r, pt.y - r * 0.65f),
            size = Size(r * 2f, r * 1.3f)
        )
    }

    // Crisp Isometric Tactical Tile Grid (24x24 Whiteout Survival style)
    val step = cw / 24f
    for (i in -14..38) {
        drawLine(
            color = IceGlow.copy(alpha = 0.045f),
            start = Offset(i * step, 0f),
            end = Offset(i * step + ch * 0.50f, ch),
            strokeWidth = 1f
        )
        drawLine(
            color = WarmGold.copy(alpha = 0.038f),
            start = Offset(i * step, 0f),
            end = Offset(i * step - ch * 0.50f, ch),
            strokeWidth = 1f
        )
    }

    // 2. Concentric Density Zone Borders & Imperial Sunfire Royal Plaza
    // Outer Rim -> Mid Fortress Belt
    drawCircle(
        color = IceCyan.copy(alpha = 0.28f),
        radius = minDim * 0.37f,
        center = center,
        style = Stroke(width = 3.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 14f)))
    )
    // Fortress Territory Rings at each of the 4 Frontier Fortresses
    listOf(
        Offset(cw * 0.39f, ch * 0.25f) to Color(0xFF4CC9F0),
        Offset(cw * 0.75f, ch * 0.33f) to Color(0xFFC084FC),
        Offset(cw * 0.69f, ch * 0.73f) to Color(0xFF2EC4B6),
        Offset(cw * 0.31f, ch * 0.64f) to Color(0xFFF5A642)
    ).forEach { (fPos, fColor) ->
        drawCircle(
            brush = Brush.radialGradient(listOf(fColor.copy(alpha = 0.14f), Color.Transparent)),
            radius = minDim * 0.085f,
            center = fPos
        )
        drawCircle(
            color = fColor.copy(alpha = 0.35f),
            radius = minDim * 0.072f,
            center = fPos,
            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
        )
        // Ancient Sandstone Causeway leading toward Sunfire Core
        drawLine(
            color = Color(0xFF3E3427).copy(alpha = 0.65f),
            start = fPos,
            end = center,
            strokeWidth = cw * 0.008f,
            cap = StrokeCap.Round
        )
    }

    // Mid Belt -> Sunfire Core Plaza
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                WarmGold.copy(alpha = 0.28f),
                FurnaceOrange.copy(alpha = 0.12f),
                Color.Transparent
            )
        ),
        radius = minDim * 0.18f,
        center = center
    )
    // Inner Sunfire Stone Inlay Diamond Plaza
    val corePlaza = Path().apply {
        moveTo(center.x, center.y - minDim * 0.145f)
        lineTo(center.x + minDim * 0.145f, center.y)
        lineTo(center.x, center.y + minDim * 0.145f)
        lineTo(center.x - minDim * 0.145f, center.y)
        close()
    }
    drawPath(corePlaza, color = Color(0xFF2B2118).copy(alpha = 0.78f))
    drawPath(corePlaza, color = WarmGold.copy(alpha = 0.48f), style = Stroke(width = 3f))

    drawCircle(
        color = WarmGold.copy(alpha = 0.75f),
        radius = minDim * 0.168f,
        center = center,
        style = Stroke(width = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), roamPhase * 18f))
    )

    // Paved Imperial Solar Avenues connecting the 4 Defense Cannons to Civilization Citadel
    val cannonOffsets = listOf(
        Offset(cw * 0.50f, ch * 0.42f),
        Offset(cw * 0.58f, ch * 0.50f),
        Offset(cw * 0.50f, ch * 0.58f),
        Offset(cw * 0.42f, ch * 0.50f)
    )
    cannonOffsets.forEach { cPos ->
        drawLine(
            color = Color(0xFF533D22),
            start = cPos,
            end = center,
            strokeWidth = cw * 0.019f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = WarmGold.copy(alpha = 0.85f),
            start = cPos,
            end = center,
            strokeWidth = 3.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), -wavePhase * 110f)
        )
    }

    // 3. Grand Western Nile River & Fertile Delta Tributary
    val mainNile = Path().apply {
        moveTo(cw * 0.21f, 0f)
        cubicTo(cw * 0.145f, ch * 0.28f, cw * 0.255f, ch * 0.52f, cw * 0.195f, ch * 0.76f)
        cubicTo(cw * 0.165f, ch * 0.89f, cw * 0.235f, ch * 0.95f, cw * 0.215f, ch)
    }
    val deltaBranch = Path().apply {
        moveTo(cw * 0.19f, ch * 0.21f)
        cubicTo(cw * 0.34f, ch * 0.17f, cw * 0.49f, ch * 0.11f, cw * 0.57f, 0f)
    }

    // Outer Fertile Oasis & Frosted Sandstone Shorelines
    drawPath(mainNile, color = Color(0xFF0F766E).copy(alpha = 0.25f), style = Stroke(width = cw * 0.078f, cap = StrokeCap.Round))
    drawPath(mainNile, color = Color(0xFFD97706).copy(alpha = 0.36f), style = Stroke(width = cw * 0.056f, cap = StrokeCap.Round))
    drawPath(deltaBranch, color = Color(0xFFD97706).copy(alpha = 0.28f), style = Stroke(width = cw * 0.038f, cap = StrokeCap.Round))

    // Rich Nile Turquoise Water Body
    drawPath(mainNile, color = Color(0xFF0C4A6E), style = Stroke(width = cw * 0.044f, cap = StrokeCap.Round))
    drawPath(mainNile, color = Color(0xFF0E7490), style = Stroke(width = cw * 0.033f, cap = StrokeCap.Round))
    drawPath(deltaBranch, color = Color(0xFF0891B2).copy(alpha = 0.92f), style = Stroke(width = cw * 0.023f, cap = StrokeCap.Round))

    // Animated Flowing Water Currents
    drawPath(
        path = mainNile,
        color = IceGlow.copy(alpha = 0.70f),
        style = Stroke(
            width = cw * 0.007f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 22f), -wavePhase * 165f)
        )
    )
    drawPath(
        path = deltaBranch,
        color = PapyrusCream.copy(alpha = 0.50f),
        style = Stroke(
            width = cw * 0.005f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 16f), wavePhase * 130f)
        )
    )

    // Drifting Glacial Ice Floes on the Northern Nile
    listOf(
        Offset(cw * 0.205f, ch * 0.09f),
        Offset(cw * 0.190f, ch * 0.27f),
        Offset(cw * 0.222f, ch * 0.52f)
    ).forEachIndexed { idx, icePos ->
        val driftY = (sin(roamPhase + idx) * 8f)
        drawOval(
            color = IceGlow.copy(alpha = 0.72f),
            topLeft = Offset(icePos.x - cw * 0.008f, icePos.y - cw * 0.004f + driftY),
            size = Size(cw * 0.016f, cw * 0.009f)
        )
    }

    // Three Pharaonic Torch-Lit Bridges across the Nile & Delta
    listOf(
        Offset(cw * 0.195f, ch * 0.35f),
        Offset(cw * 0.205f, ch * 0.68f),
        Offset(cw * 0.39f, ch * 0.15f)
    ).forEach { br ->
        drawRoundRect(
            color = Color(0xFF92400E),
            topLeft = Offset(br.x - cw * 0.032f, br.y - cw * 0.010f),
            size = Size(cw * 0.064f, cw * 0.020f),
            cornerRadius = CornerRadius(6f)
        )
        drawRoundRect(
            color = PapyrusCream.copy(alpha = 0.70f),
            topLeft = Offset(br.x - cw * 0.032f, br.y - cw * 0.010f),
            size = Size(cw * 0.064f, cw * 0.020f),
            cornerRadius = CornerRadius(6f),
            style = Stroke(width = 1.6f)
        )
        drawCircle(FurnaceAmber, radius = 3.5f, center = Offset(br.x - cw * 0.025f, br.y))
        drawCircle(FurnaceAmber, radius = 3.5f, center = Offset(br.x + cw * 0.025f, br.y))
    }

    // Three Pharaonic Felucca Sailboats gliding on the Nile
    listOf(0.14f, 0.48f, 0.78f).forEachIndexed { idx, offsetT ->
        val t = (wavePhase * 0.55f + offsetT) % 1f
        val by = t * ch
        val bx = cw * (0.195f + sin(t * PI * 2.1).toFloat() * 0.028f)
        drawWorldFeluccaBoat(Offset(bx, by), cw * 0.014f, lanternAlpha = 0.7f + 0.3f * sin(roamPhase + idx))
    }

    // 4. Frost-Capped Sinai & Red Sea Mountain Peaks along outer corners
    val mountainPeaks = listOf(
        Offset(cw * 0.88f, ch * 0.12f) to cw * 0.042f,
        Offset(cw * 0.93f, ch * 0.16f) to cw * 0.034f,
        Offset(cw * 0.07f, ch * 0.14f) to cw * 0.038f,
        Offset(cw * 0.91f, ch * 0.87f) to cw * 0.044f,
        Offset(cw * 0.08f, ch * 0.89f) to cw * 0.038f
    )
    mountainPeaks.forEach { (pt, sz) ->
        drawWorldFrozenMountain(pt, sz)
    }

    // 5. Monumental Giza Pyramids & Oasis Palm Clusters
    drawWorldFrozenPyramid(Offset(cw * 0.56f, ch * 0.10f), cw * 0.040f)
    drawWorldFrozenPyramid(Offset(cw * 0.47f, ch * 0.12f), cw * 0.030f)
    drawWorldFrozenPyramid(Offset(cw * 0.89f, ch * 0.43f), cw * 0.046f)
    drawWorldFrozenPyramid(Offset(cw * 0.93f, ch * 0.49f), cw * 0.032f)
    drawWorldFrozenPyramid(Offset(cw * 0.76f, ch * 0.87f), cw * 0.036f)

    // Shimmering Oasis Pools beside Palm Groves
    listOf(
        Offset(cw * 0.26f, ch * 0.47f),
        Offset(cw * 0.75f, ch * 0.62f),
        Offset(cw * 0.58f, ch * 0.27f)
    ).forEach { pool ->
        drawOval(
            brush = Brush.radialGradient(listOf(NileTurquoise.copy(alpha = 0.55f), Color(0xFF0E7490).copy(alpha = 0.18f), Color.Transparent)),
            topLeft = Offset(pool.x - cw * 0.028f, pool.y - cw * 0.015f),
            size = Size(cw * 0.056f, cw * 0.030f)
        )
    }

    val palmSpots = listOf(
        0.25f to 0.14f, 0.26f to 0.48f, 0.24f to 0.82f,
        0.58f to 0.28f, 0.72f to 0.14f, 0.89f to 0.20f,
        0.74f to 0.62f, 0.84f to 0.88f, 0.56f to 0.91f,
        0.36f to 0.19f, 0.63f to 0.82f
    )
    palmSpots.forEachIndexed { idx, (tx, ty) ->
        val sway = sin(roamPhase + idx * 0.7f) * 3.5f
        drawWorldPalmTree(Offset(cw * tx, ch * ty), cw * 0.018f, sway)
    }

    // Subtle Drifting Snow & Solar Embers
    for (i in 0..18) {
        val px = ((i * 0.17f + wavePhase * 0.35f) % 1f) * cw
        val py = ((i * 0.29f + wavePhase * 0.55f) % 1f) * ch
        drawCircle(
            color = if (i % 3 == 0) WarmGold.copy(alpha = 0.40f) else FrostWhite.copy(alpha = 0.38f),
            radius = if (i % 3 == 0) 2.8f else 2.2f,
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawWorldFrozenMountain(baseCenter: Offset, s: Float) {
    val peak = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - s * 1.25f)
        lineTo(baseCenter.x - s * 1.15f, baseCenter.y + s * 0.2f)
        lineTo(baseCenter.x + s * 1.15f, baseCenter.y + s * 0.2f)
        close()
    }
    drawPath(peak, brush = Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))))
    val snowCap = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - s * 1.25f)
        lineTo(baseCenter.x - s * 0.50f, baseCenter.y - s * 0.55f)
        lineTo(baseCenter.x, baseCenter.y - s * 0.42f)
        lineTo(baseCenter.x + s * 0.50f, baseCenter.y - s * 0.55f)
        close()
    }
    drawPath(snowCap, FrostWhite.copy(alpha = 0.85f))
}

private fun DrawScope.drawWorldFeluccaBoat(center: Offset, s: Float, lanternAlpha: Float) {
    val hull = Path().apply {
        moveTo(center.x - s * 1.1f, center.y)
        lineTo(center.x + s * 1.1f, center.y)
        lineTo(center.x + s * 0.7f, center.y + s * 0.55f)
        lineTo(center.x - s * 0.7f, center.y + s * 0.55f)
        close()
    }
    drawPath(hull, color = Color(0xFF78350F))
    val sail = Path().apply {
        moveTo(center.x - s * 0.1f, center.y - s * 1.45f)
        lineTo(center.x + s * 0.95f, center.y - s * 0.15f)
        lineTo(center.x - s * 0.25f, center.y - s * 0.10f)
        close()
    }
    drawPath(sail, brush = Brush.verticalGradient(listOf(PapyrusCream, WarmGold)))
    drawCircle(FurnaceAmber.copy(alpha = lanternAlpha), radius = s * 0.22f, center = Offset(center.x - s * 0.45f, center.y - s * 0.1f))
}

private fun DrawScope.drawWorldFrozenPyramid(baseCenter: Offset, s: Float) {
    val leftFace = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - s * 1.15f)
        lineTo(baseCenter.x - s * 1.1f, baseCenter.y)
        lineTo(baseCenter.x, baseCenter.y + s * 0.25f)
        close()
    }
    val rightFace = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - s * 1.15f)
        lineTo(baseCenter.x + s * 1.1f, baseCenter.y)
        lineTo(baseCenter.x, baseCenter.y + s * 0.25f)
        close()
    }
    drawPath(leftFace, Color(0xFFB45309).copy(alpha = 0.85f))
    drawPath(rightFace, Color(0xFF451A03).copy(alpha = 0.90f))
    val snowCap = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - s * 1.15f)
        lineTo(baseCenter.x - s * 0.38f, baseCenter.y - s * 0.72f)
        lineTo(baseCenter.x, baseCenter.y - s * 0.62f)
        lineTo(baseCenter.x + s * 0.38f, baseCenter.y - s * 0.72f)
        close()
    }
    drawPath(snowCap, FrostWhite.copy(alpha = 0.90f))
}

private fun DrawScope.drawWorldPalmTree(base: Offset, s: Float, swayX: Float = 0f) {
    val crown = Offset(base.x + s * 0.12f + swayX, base.y - s * 1.15f)
    drawLine(Color(0xFF78350F), base, crown, strokeWidth = s * 0.22f)
    val frondOffsets = listOf(
        Offset(-s * 0.75f + swayX * 0.4f, -s * 0.15f),
        Offset(s * 0.75f + swayX * 0.4f, -s * 0.15f),
        Offset(-s * 0.55f + swayX * 0.3f, -s * 0.55f),
        Offset(s * 0.55f + swayX * 0.3f, -s * 0.55f)
    )
    frondOffsets.forEach { d ->
        drawLine(Color(0xFF0F766E), crown, crown + d, strokeWidth = s * 0.20f, cap = StrokeCap.Round)
        drawLine(FrostWhite.copy(alpha = 0.82f), crown, crown + d * 0.85f, strokeWidth = s * 0.08f, cap = StrokeCap.Round)
    }
}
