package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.data.GameCatalog
import com.example.localization.LocalAppStrings
import com.example.ui.art.FurnaceVectorIllustration
import com.example.ui.art.ResIconType
import com.example.ui.art.ResourceVectorIcon
import com.example.ui.theme.*
import kotlinx.coroutines.CoroutineScope

@Composable
fun OptionalSignInModal(
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit,
    authScope: CoroutineScope? = null
) {
    val str = LocalAppStrings.current
    val context = LocalContext.current
    val localScope = rememberCoroutineScope()
    val effectiveScope = authScope ?: localScope
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .heightIn(max = 660.dp),
            shape = RoundedCornerShape(24.dp),
            color = SlateAbyss,
            border = androidx.compose.foundation.BorderStroke(1.8.dp, WarmGold.copy(alpha = 0.85f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateSurface)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = WarmGold)
                        Text(
                            text = str.signInBonusTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmGold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_sign_in_modal")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = str.close, tint = MistText)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(WarmGold.copy(alpha = 0.25f), SlateCard)
                                )
                            )
                            .border(2.dp, WarmGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        FurnaceVectorIllustration(
                            level = 6,
                            overdrive = true,
                            modifier = Modifier.size(72.dp)
                        )
                    }

                    Text(
                        text = str.signInBonusSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = FrostWhite,
                        textAlign = TextAlign.Center
                    )

                    // Visual Sign-In Reward Pack Grid
                    SignInRewardsGrid()

                    // Cloud & Social Perks Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, NileTurquoise.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CloudDone, contentDescription = null, tint = EmeraldSafe, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (str.isRtl) "حفظ ومزامنة مدينتك وأبطالك سحابياً" else "Cloud backup & sync for your citadel and heroes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FrostWhite
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Forum, contentDescription = null, tint = NileTurquoise, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (str.isRtl) "فتح دردشة العالم والتحالفات الملكية على خريطة النيل" else "Unlock World Chat & Royal Alliances on the Nile map",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FrostWhite
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (str.isRtl) "المنافسة في لوائح الأوائل الرسمية" else "Compete on live Pharaoh Chiefs Leaderboards",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FrostWhite
                                )
                            }
                        }
                    }

                    errorMsg?.let { msg ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CrimsonAlert.copy(alpha = 0.18f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonAlert)
                        ) {
                            Text(
                                text = msg,
                                color = CrimsonAlert,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMsg = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                    onDismiss()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMsg = msg
                                },
                                scope = effectiveScope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("google_sign_in_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmGold,
                            contentColor = SlateAbyss
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = SlateAbyss,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (str.isRtl) "جاري الاتصال..." else "Connecting...",
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${str.signInWithGoogle} (+500 💎)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 46.dp)
                            .testTag("continue_as_guest_button")
                    ) {
                        Text(
                            text = str.continueAsGuestBtn,
                            color = MistText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SignInRewardsGrid(modifier: Modifier = Modifier) {
    val str = LocalAppStrings.current
    val pack = GameCatalog.signInRewardPack

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF211709)),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, WarmGold.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RewardChipBox(
                    iconType = ResIconType.GEMS,
                    amountText = "+${pack.gems}",
                    label = str.gems,
                    accent = IceCyan,
                    modifier = Modifier.weight(1f)
                )
                RewardEmojiChipBox(
                    emoji = "🔑",
                    amountText = "+${pack.goldKeys}",
                    label = str.goldKey,
                    accent = WarmGold,
                    modifier = Modifier.weight(1f)
                )
                RewardChipBox(
                    iconType = ResIconType.SPEEDUP,
                    amountText = "+${pack.speedupsMin}m",
                    label = str.speedups,
                    accent = EmeraldSafe,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RewardEmojiChipBox(
                    emoji = "⭐",
                    amountText = "+${pack.heroXp}",
                    label = str.heroXp,
                    accent = MythicPurple,
                    modifier = Modifier.weight(1f)
                )
                RewardChipBox(
                    iconType = ResIconType.COAL,
                    amountText = "+${pack.coal}",
                    label = str.coal,
                    accent = FurnaceOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RewardChipBox(
    iconType: ResIconType,
    amountText: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SlateCard.copy(alpha = 0.92f))
            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        ResourceVectorIcon(type = iconType, size = 22.dp)
        Text(amountText, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
        Text(label, fontSize = 10.sp, color = MistText, maxLines = 1)
    }
}

@Composable
private fun RewardEmojiChipBox(
    emoji: String,
    amountText: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SlateCard.copy(alpha = 0.92f))
            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(emoji, fontSize = 18.sp)
        Text(amountText, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WarmGold)
        Text(label, fontSize = 10.sp, color = MistText, maxLines = 1)
    }
}

@Composable
fun InlineSignInRewardPrompt(
    onOpenSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    titleOverride: String? = null
) {
    val str = LocalAppStrings.current
    val pack = GameCatalog.signInRewardPack
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F160A)),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, WarmGold.copy(alpha = 0.82f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = WarmGold)
                Text(
                    text = titleOverride ?: str.signInBonusTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = str.signInToUnlockCloud,
                style = MaterialTheme.typography.bodySmall,
                color = FrostWhite
            )
            Text(
                text = "+${pack.gems} 💎  •  +${pack.goldKeys} 🔑  •  +${pack.speedupsMin}m ⚡  •  +${pack.heroXp} XP  •  +${pack.coal} 🔥",
                style = MaterialTheme.typography.labelMedium,
                color = NileTurquoise,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onOpenSignIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("inline_open_sign_in_button"),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
            ) {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(str.signInWithGoogle, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SignInRewardsClaimedDialog(
    onCollect: () -> Unit
) {
    val str = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onCollect,
        containerColor = SlateCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = WarmGold)
                Text(str.signInBonusClaimedTitle, color = WarmGold, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (str.isRtl) "تم ربط حسابك السحابي بنجاح وإضافة مكافآتك الملكية:" else "Your Google account is linked and these Royal Rewards have been added:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FrostWhite
                )
                SignInRewardsGrid()
            }
        },
        confirmButton = {
            Button(
                onClick = onCollect,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("collect_sign_in_rewards_button"),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
            ) {
                Text(str.collect, fontWeight = FontWeight.Bold)
            }
        }
    )
}
