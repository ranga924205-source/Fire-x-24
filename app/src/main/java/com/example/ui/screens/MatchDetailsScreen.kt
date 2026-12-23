package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KhelGalliDataState
import com.example.model.MatchStatus
import com.example.model.Tournament
import com.example.ui.theme.*

@Composable
fun MatchDetailsScreen(
    state: KhelGalliDataState,
    matchId: String?,
    onBack: () -> Unit,
    onJoin: (Tournament) -> Unit,
    onOpenIdPass: (Tournament) -> Unit,
    onOpenResults: (Tournament) -> Unit,
    onOpenPrizePool: (Tournament) -> Unit,
    onCopyToast: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val match = state.tournaments.find { it.id == matchId }
    if (match == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7FB))
        ) {
            MatchDetailsTopBar(onBack = onBack)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Match not found", color = KgTextMutedLight, fontWeight = FontWeight.SemiBold)
            }
        }
        return
    }

    val isJoined = match.id in state.joinedMatchIds
    val clipboard = LocalClipboardManager.current
    var activeTab by remember { mutableStateOf("RULES") }

    val sectionRules = remember(state.ruleSections, match.section, match.customRules) {
        if (match.customRules.isNotEmpty()) match.customRules
        else state.ruleSections.find {
            it.title.equals(match.section, ignoreCase = true)
        }?.rules ?: state.ruleSections.firstOrNull()?.rules.orEmpty()
    }

    val teamType = match.matchTypeLabel.ifBlank {
        when {
            match.mode.contains("SQUAD", ignoreCase = true) || match.mode.contains("4V4", ignoreCase = true) -> "Squad"
            match.mode.contains("DUO", ignoreCase = true) || match.mode.contains("2V2", ignoreCase = true) -> "Duo"
            else -> "Solo"
        }
    }

    val displayedPrize = if (match.prizePool > 0) match.prizePool else match.perKillAmount * match.maxPlayers
    val progress = if (match.maxPlayers > 0) {
        (match.displayedPlayersCount.toFloat() / match.maxPlayers.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FB))
    ) {
        // 1. Minimal Crisp White Header ("←  Match Details")
        MatchDetailsTopBar(onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 2. Card 1: Match Title + Time + Status Pill + Prize / Per Kill / Entry
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = Color.Black.copy(alpha = 0.08f),
                            spotColor = Color.Black.copy(alpha = 0.08f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(KgWhite)
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular App Logo Photo
                        Image(
                            painter = painterResource(R.drawable.firex24_splash),
                            contentDescription = "FIREx24 Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.5.dp, KgRedPrimary, CircleShape)
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = match.title.ifBlank { "#${match.matchNumber}" },
                                fontFamily = OutfitFontFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = match.timeLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val (statusBg, statusFg, statusLabel) = when (match.status) {
                                MatchStatus.UPCOMING -> Triple(Color(0xFFFDE8E8), Color(0xFF0F172A), "UPCOMING")
                                MatchStatus.ONGOING -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), "LIVE")
                                MatchStatus.COMPLETED -> Triple(Color(0xFFE2E8F0), Color(0xFF334155), "RESULTED")
                                MatchStatus.CANCELLED -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), "CANCELLED")
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(statusBg)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = statusLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = statusFg,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Prize | Per Kill | Entry 3-column stats (no prize pool popup on coin tap)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        DetailCoinStat(
                            label = "Prize",
                            value = displayedPrize.toString(),
                            onClick = null,
                            modifier = Modifier.weight(1f)
                        )
                        DetailCoinStat(
                            label = "Per Kill",
                            value = match.perKillAmount.toString(),
                            onClick = null,
                            modifier = Modifier.weight(1f)
                        )
                        DetailCoinStat(
                            label = "Entry",
                            value = if (match.entryFee == 0) "FREE" else match.entryFee.toString(),
                            showCoin = match.entryFee > 0,
                            onClick = null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Card 2: Game / Mode / Map / Slots + Lime Green Progress Bar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = Color.Black.copy(alpha = 0.08f),
                            spotColor = Color.Black.copy(alpha = 0.08f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(KgWhite)
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MatchDetailInfoRow(Icons.Rounded.SportsEsports, "Game", match.section.uppercase())
                    MatchDetailInfoRow(Icons.Rounded.Group, "Mode", teamType)
                    MatchDetailInfoRow(Icons.Rounded.Map, "Map", match.map)
                    MatchDetailInfoRow(Icons.Rounded.Groups, "Slots", "${match.displayedPlayersCount}/${match.maxPlayers}")

                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFE5E7EB))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF84CC16))
                            )
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Text(
                            text = if (match.isDisplayedFull) "Match full" else "Only ${match.displayedSpotsLeft} spots left",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }

            // 4. Card 3: Custom Room ID & Password (Locked until joined, Real copy when joined)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = Color.Black.copy(alpha = 0.05f),
                            spotColor = Color.Black.copy(alpha = 0.05f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(KgWhite)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp))
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isJoined) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isJoined) Color(0xFF16A34A) else Color(0xFF4B5563),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Custom Room ID & Password",
                            fontFamily = OutfitFontFamily,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isJoined) {
                            "You have joined this match. Copy your Room ID and Password below to enter the custom room."
                        } else {
                            "After you join this match, your custom room id and password will appear in this section. Only joined players can view them."
                        },
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    RoomCredentialField(
                        label = "Room ID",
                        value = if (isJoined) match.roomId.ifBlank { "Waiting for host..." } else "••••••••",
                        unlocked = isJoined && match.roomId.isNotBlank(),
                        onCopy = {
                            clipboard.setText(AnnotatedString(match.roomId))
                            onCopyToast("Room ID copied!")
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    RoomCredentialField(
                        label = "Room Password",
                        value = if (isJoined) match.roomPassword.ifBlank { "Waiting for host..." } else "••••••••",
                        unlocked = isJoined && match.roomPassword.isNotBlank(),
                        onCopy = {
                            clipboard.setText(AnnotatedString(match.roomPassword))
                            onCopyToast("Room Password copied!")
                        }
                    )
                }
            }

            // 5. RULES | PLAYERS Tabs with Crisp Red Underline Indicator
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(KgWhite)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        MatchTabButton(
                            label = "RULES",
                            selected = activeTab == "RULES",
                            testTag = "details_tab_rules",
                            onClick = { activeTab = "RULES" },
                            modifier = Modifier.weight(1f)
                        )
                        MatchTabButton(
                            label = "PLAYERS",
                            selected = activeTab == "PLAYERS",
                            testTag = "details_tab_players",
                            onClick = { activeTab = "PLAYERS" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = Color(0xFFE5E7EB))
                }
            }

            // 6. Selected Tab Content (RULES or PLAYERS)
            if (activeTab == "RULES") {
                item(key = "rules_card") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 4.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = Color.Black.copy(alpha = 0.05f),
                                spotColor = Color.Black.copy(alpha = 0.05f)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(KgWhite)
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Rules",
                            fontFamily = OutfitFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        if (sectionRules.isEmpty()) {
                            Text(
                                text = "No rules added for this match yet.",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B)
                            )
                        } else {
                            sectionRules.forEachIndexed { idx, rawRule ->
                                val cleanRule = rawRule.trim().replace(Regex("^\\d+[.)]\\s*"), "")
                                Text(
                                    text = "${idx + 1}. $cleanRule",
                                    fontSize = 14.5.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF1E293B)
                                )
                            }
                        }
                    }
                }
            } else {
                if (match.players.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(KgWhite)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No players joined yet", color = KgTextMutedLight, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(match.players, key = { "${it.userId}_${it.slot}" }) { slot ->
                        val isYou = slot.userId == state.currentUser.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isYou) KgRedTintBg else KgWhite)
                                .border(
                                    width = 1.dp,
                                    color = if (isYou) KgRedPrimary else Color(0xFFE5E7EB),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isYou) KgRedPrimary else Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${slot.slot}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isYou) KgWhite else KgRedPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(slot.ign, color = KgTextDark, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                                Text(slot.username, color = KgTextMutedLight, fontSize = 11.5.sp)
                            }
                            if (isYou) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(KgRedPrimary)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("YOU", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = KgWhite)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        // Clean Bottom Action Bar: Results for Completed, JOINED for Joined, JOIN only for Upcoming & not Full
        if (match.status == MatchStatus.COMPLETED || isJoined || (match.status == MatchStatus.UPCOMING && !match.isFull)) {
            Surface(
                color = KgWhite,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    when {
                        match.status == MatchStatus.COMPLETED -> {
                            Button(
                                onClick = { onOpenResults(match) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("VIEW RESULTS", fontWeight = FontWeight.ExtraBold, color = KgWhite)
                            }
                        }
                        isJoined -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF16A34A))
                                    .testTag("view_room_creds_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = KgWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "JOINED",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp,
                                    color = KgWhite
                                )
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFFD61F26), Color(0xFF9E141A)))
                                    )
                                    .clickable { onJoin(match) }
                                    .testTag("details_join_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (match.entryFee == 0) "JOIN FREE MATCH" else "JOIN MATCH • ₹${match.entryFee}",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp,
                                    color = KgWhite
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
private fun MatchDetailsTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(KgWhite)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Navigate back",
                tint = Color(0xFF0F172A),
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Match Details",
            fontFamily = OutfitFontFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
        )
    }
}

@Composable
private fun DetailCoinStat(
    label: String,
    value: String,
    showCoin: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showCoin) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B)))
                        )
                        .border(1.dp, Color(0xFFD97706), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = Color(0xFF92400E),
                        modifier = Modifier.size(11.dp)
                    )
                }
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (showCoin) Color(0xFFC81E1E) else Color(0xFF16A34A)
            )
        }
    }
}

@Composable
private fun MatchDetailInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF475569)
            )
        }
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
        )
    }
}

@Composable
private fun RoomCredentialField(
    label: String,
    value: String,
    unlocked: Boolean,
    onCopy: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (unlocked) Color(0xFFF0FDF4) else Color(0xFFF9FAFB))
                .border(
                    width = 1.2.dp,
                    color = if (unlocked) Color(0xFF86EFAC) else Color(0xFFE2E8F0),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                fontSize = if (unlocked) 15.sp else 17.sp,
                fontWeight = if (unlocked) FontWeight.ExtraBold else FontWeight.Bold,
                letterSpacing = if (unlocked) 0.8.sp else 2.5.sp,
                color = if (unlocked) Color(0xFF0F172A) else Color(0xFF94A3B8),
                modifier = Modifier.weight(1f)
            )
            if (unlocked) {
                IconButton(onClick = onCopy, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy $label",
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        // Floating Outlined Label
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = if (unlocked) Color(0xFF15803D) else Color(0xFF94A3B8),
            modifier = Modifier
                .padding(start = 12.dp)
                .background(KgWhite)
                .padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun MatchTabButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
            color = if (selected) Color(0xFFDF292D) else Color(0xFFDF292D).copy(alpha = 0.85f),
            modifier = Modifier.padding(vertical = 13.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(if (selected) Color(0xFFDF292D) else Color.Transparent)
        )
    }
}
