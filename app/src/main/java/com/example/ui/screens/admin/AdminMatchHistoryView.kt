package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.MatchStatus
import com.example.model.Tournament
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

private enum class MatchHistoryTab(val label: String) {
    UPCOMING("Upcoming"),
    ONGOING("Ongoing / Live"),
    COMPLETED("Completed"),
    REOPENED("Reopened")
}

@Composable
fun AdminMatchHistoryScreen(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var selectedMatchId by remember { mutableStateOf<String?>(null) }
    val selectedMatch = remember(state.tournaments, selectedMatchId) {
        selectedMatchId?.let { id -> state.tournaments.find { it.id == id } }
    }

    if (selectedMatch != null) {
        MatchHistoryDetailScreen(
            match = selectedMatch,
            state = state,
            vm = vm,
            onBack = { selectedMatchId = null }
        )
    } else {
        MatchHistoryListScreen(
            state = state,
            onSelectMatch = { selectedMatchId = it.id }
        )
    }
}

@Composable
private fun MatchHistoryListScreen(
    state: KhelGalliDataState,
    onSelectMatch: (Tournament) -> Unit
) {
    var activeTab by remember { mutableStateOf(MatchHistoryTab.UPCOMING) }
    var selectedCategory by remember { mutableStateOf("All Categories") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var searchDraft by remember { mutableStateOf("") }
    var appliedQuery by remember { mutableStateOf("") }

    val categories = remember(state.gameModes, state.tournaments) {
        val set = linkedSetOf("All Categories")
        state.gameModes.forEach { if (it.title.isNotBlank()) set.add(it.title) }
        state.tournaments.forEach {
            if (it.mode.isNotBlank()) set.add(it.mode)
            if (it.section.isNotBlank()) set.add(it.section)
        }
        set.toList()
    }

    val filtered = remember(state.tournaments, activeTab, selectedCategory, appliedQuery) {
        val q = appliedQuery.trim().lowercase()
        state.tournaments.filter { m ->
            val tabOk = when (activeTab) {
                MatchHistoryTab.UPCOMING -> m.status == MatchStatus.UPCOMING
                MatchHistoryTab.ONGOING -> m.status == MatchStatus.ONGOING
                MatchHistoryTab.COMPLETED -> m.status == MatchStatus.COMPLETED
                MatchHistoryTab.REOPENED -> m.isReopened
            }
            val catOk = selectedCategory == "All Categories" ||
                m.mode.equals(selectedCategory, ignoreCase = true) ||
                m.section.equals(selectedCategory, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                m.matchNumber.toString().contains(q) ||
                m.title.lowercase().contains(q) ||
                m.mode.lowercase().contains(q) ||
                m.players.any { p ->
                    p.username.lowercase().contains(q) ||
                        p.ign.lowercase().contains(q)
                } ||
                m.results.any { r ->
                    r.username.lowercase().contains(q) ||
                        r.ign.lowercase().contains(q)
                }
            tabOk && catOk && queryOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tab pills: Upcoming | Ongoing / Live | Completed | Reopened
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchHistoryTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) KgRedPrimary else Color.White,
                        border = BorderStroke(1.dp, if (selected) KgRedPrimary else AdminCardBorderStrong),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { activeTab = tab }
                            .testTag("history_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            fontFamily = OutfitFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) Color.White else AdminTextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // Category dropdown
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(BorderStroke(1.2.dp, KgRedPrimary.copy(alpha = 0.7f)), RoundedCornerShape(12.dp))
                        .clickable { categoryExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("history_category_dropdown"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedCategory,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextPrimary
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Choose category",
                        tint = KgRedPrimary
                    )
                }
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, fontWeight = if (cat == selectedCategory) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                selectedCategory = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Search input + Search button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchDraft,
                    onValueChange = {
                        searchDraft = it
                        appliedQuery = it
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = AdminTextMuted, modifier = Modifier.size(18.dp))
                    },
                    placeholder = {
                        Text("Match ID, title, username or FF UID", fontSize = 12.5.sp, color = AdminTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminDarkFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("history_search_input")
                )
                Button(
                    onClick = { appliedQuery = searchDraft },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("history_search_btn")
                ) {
                    Text("Search", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                AdminWhiteCard {
                    Text(
                        text = "No matches found under ${activeTab.label}.",
                        color = AdminTextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { m ->
                val paid = remember(m.results) { m.results.sumOf { it.winnings.coerceAtLeast(0) } }
                val matchType = m.matchTypeLabel.ifBlank {
                    when {
                        m.mode.contains("SQUAD", true) -> "Squad"
                        m.mode.contains("DUO", true) -> "Duo"
                        else -> "Solo"
                    }
                }
                val (badgeLabel, badgeColor) = when {
                    activeTab == MatchHistoryTab.REOPENED && m.isReopened -> "REOPENED" to Color(0xFFEA580C)
                    m.status == MatchStatus.COMPLETED -> "COMPLETED" to AdminGreenAccent
                    m.status == MatchStatus.ONGOING -> "ONGOING" to AdminAmber
                    else -> "UPCOMING" to AdminBlue
                }

                AdminWhiteCard(
                    topAccentColor = badgeColor,
                    modifier = Modifier
                        .clickable { onSelectMatch(m) }
                        .testTag("history_match_card_${m.matchNumber}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = m.title.ifBlank { "Match #${m.matchNumber}" },
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = AdminTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        AdminPillBadge(
                            text = badgeLabel,
                            bgColor = badgeColor.copy(alpha = 0.14f),
                            textColor = badgeColor
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "#${m.matchNumber} · $matchType · ${m.timeLabel}",
                        fontSize = 12.sp,
                        color = AdminTextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HistoryCoinLabel("Entry", m.entryFee)
                        HistoryCoinLabel("Pool", m.prizePool)
                        HistoryCoinLabel("Paid", paid)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryCoinLabel(label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 12.sp, color = AdminTextMuted, fontWeight = FontWeight.SemiBold)
        AdminCoinDot(15.dp)
        Text("$value", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary)
    }
}

@Composable
private fun MatchHistoryDetailScreen(
    match: Tournament,
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    var showReopenConfirm by remember { mutableStateOf(false) }
    var showRemoveConfirm by remember { mutableStateOf(false) }

    val distributed = remember(match.results) { match.results.sumOf { it.winnings.coerceAtLeast(0) } }
    val totalKills = remember(match.results) { match.results.sumOf { it.kills.coerceAtLeast(0) } }
    val (badgeLabel, badgeColor) = when {
        match.status == MatchStatus.COMPLETED -> "COMPLETED" to AdminGreenAccent
        match.status == MatchStatus.ONGOING -> "ONGOING" to AdminAmber
        match.isReopened -> "REOPENED" to Color(0xFFEA580C)
        else -> "UPCOMING" to AdminBlue
    }

    // Build merged player list from registrations & results
    data class RegRow(
        val slot: Int,
        val ign: String,
        val username: String,
        val uid: String,
        val kills: Int,
        val winnings: Int
    )

    val mergedRows = remember(match.players, match.results, state.allUsers) {
        val resByUser = match.results.associateBy { it.username.lowercase() }
        val seen = mutableSetOf<String>()
        val list = mutableListOf<RegRow>()
        match.players.sortedBy { it.slot }.forEach { p ->
            val key = p.username.lowercase()
            seen.add(key)
            val r = resByUser[key]
            val user = state.allUsers.find { it.id == p.userId || it.username.equals(p.username, true) }
            list.add(
                RegRow(
                    slot = p.slot,
                    ign = p.ign.ifBlank { r?.ign ?: p.username },
                    username = p.username,
                    uid = user?.ign ?: p.userId.take(8),
                    kills = r?.kills ?: 0,
                    winnings = r?.winnings ?: 0
                )
            )
        }
        match.results.forEachIndexed { idx, r ->
            val key = r.username.lowercase()
            if (key !in seen) {
                val user = state.allUsers.find { it.username.equals(r.username, true) }
                list.add(
                    RegRow(
                        slot = if (r.rank > 0) r.rank else match.players.size + idx + 1,
                        ign = r.ign.ifBlank { r.username },
                        username = r.username,
                        uid = user?.ign ?: "",
                        kills = r.kills,
                        winnings = r.winnings
                    )
                )
            }
        }
        list.toList()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Detail top bar row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("history_detail_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to match history",
                        tint = AdminTextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.title.ifBlank { "Match #${match.matchNumber}" },
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = AdminTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "#${match.matchNumber} · ${match.timeLabel}",
                        fontSize = 11.5.sp,
                        color = AdminTextMuted
                    )
                }
                IconButton(onClick = { vm.refresh() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = AdminTextPrimary)
                }
                AdminPillBadge(
                    text = badgeLabel,
                    bgColor = badgeColor.copy(alpha = 0.14f),
                    textColor = badgeColor
                )
            }
        }

        // 2x2 Stats grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HistoryStatCard(
                        icon = Icons.Rounded.Groups,
                        label = "Players",
                        valueText = "${match.playersCount}/${match.maxPlayers}",
                        showCoin = false,
                        modifier = Modifier.weight(1f)
                    )
                    HistoryStatCard(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "Prize pool",
                        valueText = "${match.prizePool}",
                        showCoin = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HistoryStatCard(
                        icon = Icons.Rounded.CurrencyRupee,
                        label = "Distributed",
                        valueText = "$distributed",
                        showCoin = true,
                        modifier = Modifier.weight(1f)
                    )
                    HistoryStatCard(
                        icon = Icons.Rounded.GpsFixed,
                        label = "Total kills",
                        valueText = "$totalKills",
                        showCoin = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ROOM DETAILS card
        item {
            AdminWhiteCard(topAccentColor = AdminBlue) {
                Text(
                    text = "ROOM DETAILS",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                RoomCopyRow(
                    label = "Room ID",
                    value = match.roomId.ifBlank { "Not set" },
                    canCopy = match.roomId.isNotBlank(),
                    onCopy = {
                        clipboard.setText(AnnotatedString(match.roomId))
                        vm.showToast("Copied Room ID: ${match.roomId}")
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                RoomCopyRow(
                    label = "Password",
                    value = match.roomPassword.ifBlank { "Not set" },
                    canCopy = match.roomPassword.isNotBlank(),
                    onCopy = {
                        clipboard.setText(AnnotatedString(match.roomPassword))
                        vm.showToast("Copied Password: ${match.roomPassword}")
                    }
                )
            }
        }

        // Reopen Match + Remove All Rewards buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showReopenConfirm = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEA580C),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("history_reopen_match_btn")
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reopen Match", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
                Button(
                    onClick = { showRemoveConfirm = true },
                    enabled = match.results.isNotEmpty() || distributed > 0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KgRedPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFCBD5E1),
                        disabledContentColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("history_remove_rewards_btn")
                ) {
                    Icon(Icons.Rounded.Undo, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Remove All Rewards", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            }
        }

        // REGISTRATIONS & REWARDS card
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Text(
                    text = "REGISTRATIONS & REWARDS",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (mergedRows.isEmpty()) {
                    Text(
                        text = "No players registered or rewarded yet.",
                        fontSize = 12.5.sp,
                        color = AdminTextMuted
                    )
                } else {
                    mergedRows.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${row.slot}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AdminTextMuted,
                                modifier = Modifier.width(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.ign,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AdminTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${row.username}${if (row.uid.isNotBlank()) " · UID ${row.uid}" else ""}",
                                    fontSize = 11.5.sp,
                                    color = AdminTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${row.kills} kills",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AdminTextPrimary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    AdminCoinDot(14.dp)
                                    Text(
                                        text = "${row.winnings}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (row.winnings > 0) Color(0xFFB45309) else AdminTextMuted
                                    )
                                }
                            }
                        }
                        if (idx < mergedRows.lastIndex) {
                            HorizontalDivider(color = AdminCardBorder, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }

    if (showReopenConfirm) {
        AlertDialog(
            onDismissRequest = { showReopenConfirm = false },
            containerColor = AdminCardBg,
            title = {
                Text("Reopen Match?", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary)
            },
            text = {
                Text(
                    text = if (distributed > 0) {
                        "This match will move back to Upcoming (and Reopened tab), and ₹$distributed distributed prize money will be deducted back from the players' wallets."
                    } else {
                        "This match will be reopened and moved back to Upcoming so you can update or republish it."
                    },
                    fontSize = 13.sp,
                    color = AdminTextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReopenConfirm = false
                        vm.reopenMatch(match.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
                ) {
                    Text("Confirm Reopen", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReopenConfirm = false }) {
                    Text("Cancel", color = AdminTextMuted)
                }
            }
        )
    }

    if (showRemoveConfirm) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirm = false },
            containerColor = AdminCardBg,
            title = {
                Text("Remove All Rewards?", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary)
            },
            text = {
                Text(
                    text = "All distributed prizes (₹$distributed) and kills from Match #${match.matchNumber} will be deducted from player wallets and the leaderboard.",
                    fontSize = 13.sp,
                    color = AdminTextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRemoveConfirm = false
                        vm.removeAllMatchRewards(match.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) {
                    Text("Remove Rewards", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveConfirm = false }) {
                    Text("Cancel", color = AdminTextMuted)
                }
            }
        )
    }
}

@Composable
private fun HistoryStatCard(
    icon: ImageVector,
    label: String,
    valueText: String,
    showCoin: Boolean,
    modifier: Modifier = Modifier
) {
    AdminWhiteCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = AdminTextMuted, modifier = Modifier.size(15.dp))
            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = AdminTextMuted)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (showCoin) AdminCoinDot(19.dp)
            Text(
                text = valueText,
                fontFamily = OutfitFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminTextPrimary
            )
        }
    }
}

@Composable
private fun RoomCopyRow(
    label: String,
    value: String,
    canCopy: Boolean,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = AdminTextMuted, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary)
            if (canCopy) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = KgRedPrimary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onCopy)
                )
            }
        }
    }
}
