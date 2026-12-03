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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameCatalog
import com.example.localization.LocalAppStrings
import com.example.model.GameState
import com.example.model.HeroInstance
import com.example.model.HeroRarity
import com.example.ui.art.HeroPortraitArt
import com.example.ui.theme.*

@Composable
fun HeroUpgradeModal(
    hero: HeroInstance,
    state: GameState,
    onDismiss: () -> Unit,
    onLevelUp: (Int) -> Unit,
    onPromoteStar: () -> Unit,
    onUpgradeGear: () -> Unit
) {
    val str = LocalAppStrings.current
    val accent = Color(hero.accentColorHex)
    val rarityColor = when (hero.rarity) {
        HeroRarity.MYTHIC -> FurnaceOrange
        HeroRarity.EPIC -> EpicViolet
        HeroRarity.RARE -> RareBlue
    }

    val currentPower = GameCatalog.heroPower(hero, state)
    val nextLevelPower = GameCatalog.heroPower(hero.copy(level = hero.level + 1), state)
    val nextGearPower = GameCatalog.heroPower(hero.copy(gearLevel = hero.gearLevel + 1), state)
    val nextStarPower = GameCatalog.heroPower(hero.copy(stars = hero.stars + 1), state)
    val xpCost = GameCatalog.heroLevelXpCost(hero)
    val shardCost = 5 + hero.stars * 5
    val ironCost = 45 * hero.gearLevel

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateAbyss.copy(alpha = 0.86f))
                .padding(horizontal = 12.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .fillMaxHeight(0.92f)
                    .testTag("hero_upgrade_modal"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.8.dp, Brush.linearGradient(listOf(WarmGold, accent, IceCyan)))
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
                        Text(
                            text = str.heroUpgradeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SlateCard)
                                .testTag("hero_upgrade_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = str.close, tint = FrostWhite)
                        }
                    }

                    // Hero identity: portrait, name, level, stars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SlateCard.copy(alpha = 0.8f))
                            .border(1.dp, rarityColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeroPortraitArt(
                            heroId = hero.id,
                            heroClass = hero.heroClass,
                            rarity = hero.rarity,
                            accentColor = accent,
                            modifier = Modifier.size(88.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (str.isRtl) hero.nameAr else hero.nameEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = FrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${str.levelShort}.${hero.level}  •  ${str.rarityLabel(hero.rarity)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = rarityColor
                            )
                            Text(
                                text = "★".repeat(hero.stars) + "☆".repeat(5 - hero.stars),
                                color = WarmGold,
                                fontSize = 13.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = EmeraldSafe)
                            Text(
                                text = "$currentPower",
                                style = MaterialTheme.typography.headlineSmall,
                                color = EmeraldSafe,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = str.power, fontSize = 10.sp, color = MistText)
                        }
                    }

                    // XP Level-up Section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${str.heroXp}: ${state.resources.heroXp}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IceGlow
                                )
                                Text(
                                    text = "${str.levelShort}.${hero.level} → ${hero.level + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${str.heroUpgradePowerGain}: $currentPower → $nextLevelPower",
                                    fontSize = 12.sp,
                                    color = EmeraldSafe
                                )
                                Text(text = "+$nextLevelPower - $currentPower", fontSize = 12.sp, color = EmeraldSafe)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onLevelUp(1) },
                                    enabled = state.resources.heroXp >= xpCost && hero.level < 120,
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("hero_upgrade_x1_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = IceCyan, contentColor = SlateAbyss)
                                ) {
                                    Text("${str.heroUpgradeLevelBtn}\n($xpCost ✦)", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
                                }
                                Button(
                                    onClick = { onLevelUp(5) },
                                    enabled = state.resources.heroXp >= xpCost && hero.level < 120,
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("hero_upgrade_x5_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
                                ) {
                                    Text(str.heroUpgradeFiveBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // Gear & Stars Materials Section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.dp, MythicPurple.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = str.heroUpgradeGearSection,
                                style = MaterialTheme.typography.titleSmall,
                                color = MythicPurple
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onUpgradeGear,
                                    enabled = hero.gearLevel < 10 && state.resources.iron >= ironCost,
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "${str.upgradeGear} ${hero.gearLevel}\n($ironCost ⚙ • +$nextGearPower)",
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 13.sp
                                    )
                                }
                                OutlinedButton(
                                    onClick = onPromoteStar,
                                    enabled = hero.stars < 5 && hero.shards >= shardCost,
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "${str.promoteStar}\n(${hero.shards}/$shardCost ★ • +$nextStarPower)",
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 13.sp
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
