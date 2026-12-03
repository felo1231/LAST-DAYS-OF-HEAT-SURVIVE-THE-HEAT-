package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.LocalAppStrings
import com.example.model.MailCategory
import com.example.model.MailMessage
import com.example.ui.theme.*

@Composable
fun MailboxModal(
    mails: List<MailMessage>,
    onMarkRead: (String) -> Unit,
    onClaimReward: (String) -> Unit,
    onClaimAll: () -> Unit,
    onClearRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    var activeTab by remember { mutableStateOf(MailCategory.BATTLE) }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var replayMail by remember { mutableStateOf<MailMessage?>(null) }

    val filtered = remember(mails, activeTab) {
        mails.filter { it.category == activeTab }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateAbyss.copy(alpha = 0.86f))
                .padding(horizontal = 12.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxHeight(0.88f)
                    .testTag("mailbox_modal"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.8.dp, Brush.linearGradient(listOf(WarmGold, NileTurquoise, IceCyan)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = WarmGold)
                            Text(
                                text = str.mailTitle,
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
                                .testTag("mailbox_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = str.close, tint = FrostWhite)
                        }
                    }

                    // 3 Tabs: Battle Reports | System | Messages
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val tabs = listOf(
                            MailCategory.BATTLE to str.mailTabBattles,
                            MailCategory.SYSTEM to str.mailTabSystem,
                            MailCategory.MESSAGES to str.mailTabMessages
                        )
                        tabs.forEach { (cat, label) ->
                            val selected = activeTab == cat
                            val unreadCount = mails.count { it.category == cat && !it.read }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) WarmGold else SlateCard)
                                    .border(1.dp, if (selected) WarmGold else SlateBorder, RoundedCornerShape(12.dp))
                                    .clickable { activeTab = cat }
                                    .testTag("mail_tab_${cat.name.lowercase()}")
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    color = if (selected) SlateAbyss else FrostWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (unreadCount > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (selected) CrimsonAlert else FurnaceOrange)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = unreadCount.toString(),
                                            fontSize = 9.sp,
                                            color = FrostWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Mail List
                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.MarkEmailRead, contentDescription = null, tint = MistText, modifier = Modifier.size(44.dp))
                                Text(text = str.mailEmpty, color = MistText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.id }) { mail ->
                                val isExpanded = expandedId == mail.id
                                val hasReward = (mail.rewardGems + mail.rewardCoal + mail.rewardWood +
                                    mail.rewardMeat + mail.rewardIron + mail.rewardXp + mail.rewardSilverKeys) > 0
                                val borderColor = when {
                                    mail.isVictory == true -> EmeraldSafe.copy(alpha = 0.72f)
                                    mail.isVictory == false -> CrimsonAlert.copy(alpha = 0.72f)
                                    !mail.read -> WarmGold.copy(alpha = 0.85f)
                                    else -> SlateBorder
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedId = if (isExpanded) null else mail.id
                                            if (!mail.read) onMarkRead(mail.id)
                                        },
                                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                                    border = BorderStroke(1.2.dp, borderColor)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(11.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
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
                                                if (!mail.read) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(CrimsonAlert)
                                                    )
                                                }
                                                val icon = when (mail.category) {
                                                    MailCategory.BATTLE -> if (mail.isVictory == false) Icons.Default.Warning else Icons.Default.MilitaryTech
                                                    MailCategory.SYSTEM -> Icons.Default.CardGiftcard
                                                    MailCategory.MESSAGES -> Icons.Default.Forum
                                                }
                                                val iconTint = when {
                                                    mail.isVictory == true -> EmeraldSafe
                                                    mail.isVictory == false -> CrimsonAlert
                                                    mail.category == MailCategory.SYSTEM -> WarmGold
                                                    else -> NileTurquoise
                                                }
                                                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                                                Text(
                                                    text = if (str.isRtl) mail.titleAr else mail.titleEn,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = FrostWhite,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                contentDescription = null,
                                                tint = MistText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Text(
                                            text = if (str.isRtl) mail.bodyAr else mail.bodyEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IceGlow,
                                            maxLines = if (isExpanded) 8 else 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        val details = if (str.isRtl) mail.detailLinesAr else mail.detailLinesEn
                                        if (isExpanded && details.isNotEmpty()) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SlateSurface)
                                                    .padding(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                details.forEach { line ->
                                                    Text(line, style = MaterialTheme.typography.labelSmall, color = PapyrusCream)
                                                }
                                            }
                                        }

                                        if (mail.category == MailCategory.BATTLE && mail.replayAllyPower > 0 && isExpanded) {
                                            Button(
                                                onClick = { replayMail = mail },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 42.dp)
                                                    .testTag("mail_watch_replay_btn"),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (mail.isVictory == true) EmeraldSafe else CrimsonAlert,
                                                    contentColor = SlateAbyss
                                                )
                                            ) {
                                                Text("▶ ${str.watchReplay}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }

                                        if (hasReward) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                val rewardStr = buildString {
                                                    if (mail.rewardGems > 0) append("+${mail.rewardGems}💎 ")
                                                    if (mail.rewardCoal > 0) append("+${mail.rewardCoal}🔥 ")
                                                    if (mail.rewardWood > 0) append("+${mail.rewardWood}🪵 ")
                                                    if (mail.rewardSilverKeys > 0) append("+${mail.rewardSilverKeys}🔑")
                                                }.trim()
                                                Text(rewardStr, style = MaterialTheme.typography.labelMedium, color = WarmGold)
                                                Button(
                                                    onClick = { onClaimReward(mail.id) },
                                                    enabled = !mail.claimed,
                                                    modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (mail.claimed) SlateElevated else WarmGold,
                                                        contentColor = SlateAbyss
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = if (mail.claimed) str.claimed else str.claim,
                                                        fontSize = 11.sp,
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

                    // Bottom Bulk Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearRead,
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp).testTag("mail_clear_read_btn")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MistText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.mailClearRead, color = MistText, fontSize = 12.sp)
                        }
                        Button(
                            onClick = onClaimAll,
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp).testTag("mail_claim_all_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = SlateAbyss)
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str.mailClaimAll, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    replayMail?.let { mail ->
        BattleReplayModal(
            mail = mail,
            onDismiss = { replayMail = null }
        )
    }
}
