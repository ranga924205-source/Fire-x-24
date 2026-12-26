package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import coil.compose.AsyncImage
import com.example.data.KhelGalliDataState
import com.example.model.MatchResultRow
import com.example.model.MatchStatus
import com.example.model.Tournament
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

private data class ParticipantResultDraft(
    val userId: String = "",
    val username: String,
    val ign: String,
    val phone: String,
    val slot: Int,
    val gameId: String,
    val killsText: String,
    val rankText: String,
    val winningText: String,
    val won: Boolean = false,
    val isRefunded: Boolean = false,
    val manualWinOverride: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMatchResultsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var selectedMatchId by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf<MatchStatus?>(null) } // null = All
    var statusExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val selectedMatch = remember(selectedMatchId, state.tournaments) {
        selectedMatchId?.let { id -> state.tournaments.find { it.id == id } }
    }

    if (selectedMatch != null) {
        BackHandler { selectedMatchId = null }
        MatchUploadResultDetailView(
            match = selectedMatch,
            state = state,
            vm = vm,
            onBackToList = { selectedMatchId = null },
            onResultSubmitted = {
                selectedStatus = MatchStatus.COMPLETED
                selectedCategory = null
                searchQuery = ""
                selectedMatchId = null
            }
        )
        return
    }

    val statusCounts = remember(state.tournaments) {
        mapOf(
            null to state.tournaments.size,
            MatchStatus.UPCOMING to state.tournaments.count { it.status == MatchStatus.UPCOMING },
            MatchStatus.ONGOING to state.tournaments.count { it.status == MatchStatus.ONGOING },
            MatchStatus.COMPLETED to state.tournaments.count { it.status == MatchStatus.COMPLETED },
            MatchStatus.CANCELLED to state.tournaments.count { it.status == MatchStatus.CANCELLED }
        )
    }

    val statusOptions = listOf(
        null to "All",
        MatchStatus.UPCOMING to "Upcoming",
        MatchStatus.ONGOING to "Ongoing",
        MatchStatus.COMPLETED to "Completed",
        MatchStatus.CANCELLED to "Cancelled"
    )
    val selectedStatusLabel = statusOptions.firstOrNull { it.first == selectedStatus }?.second ?: "All"

    val filteredMatches = remember(state.tournaments, selectedCategory, selectedStatus, searchQuery) {
        state.tournaments.filter { m ->
            val catOk = selectedCategory == null || m.mode.equals(selectedCategory, ignoreCase = true)
            val statusOk = selectedStatus == null || m.status == selectedStatus
            val q = searchQuery.trim()
            val queryOk = q.isEmpty() ||
                m.title.contains(q, ignoreCase = true) ||
                m.matchNumber.toString().contains(q)
            catOk && statusOk && queryOk
        }.let { list ->
            if (selectedStatus == MatchStatus.COMPLETED) {
                list.sortedWith(
                    compareByDescending<Tournament> { it.results.isNotEmpty() || it.resultNote.isNotBlank() }
                        .thenByDescending { it.matchNumber }
                )
            } else {
                list
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = KgRedPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = "View & Manage Match",
                        fontFamily = OutfitFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category + Status dropdowns side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedCategory ?: "All Categories",
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AdminTextPrimary),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            shape = RoundedCornerShape(10.dp),
                            colors = adminDarkFieldColors(),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false },
                            containerColor = Color.White
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Categories", fontWeight = FontWeight.Bold, color = AdminTextPrimary) },
                                onClick = { selectedCategory = null; categoryExpanded = false }
                            )
                            state.gameModes.sortedBy { it.order }.forEach { gm ->
                                DropdownMenuItem(
                                    text = { Text(gm.title, color = AdminTextPrimary) },
                                    onClick = { selectedCategory = gm.title; categoryExpanded = false }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedStatusLabel,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = AdminTextPrimary),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            shape = RoundedCornerShape(10.dp),
                            colors = adminDarkFieldColors(),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false },
                            containerColor = Color.White
                        ) {
                            statusOptions.forEach { (st, lbl) ->
                                DropdownMenuItem(
                                    text = { Text(lbl, fontWeight = FontWeight.SemiBold, color = AdminTextPrimary) },
                                    onClick = { selectedStatus = st; statusExpanded = false }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick status filter chips with live match counts
                val quickChips = listOf(
                    null to "All",
                    MatchStatus.UPCOMING to "Upcoming",
                    MatchStatus.ONGOING to "Ongoing",
                    MatchStatus.COMPLETED to "Completed"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickChips.forEach { (st, lbl) ->
                        val isSelected = selectedStatus == st
                        val count = statusCounts[st] ?: 0
                        val chipAccent = when (st) {
                            MatchStatus.COMPLETED -> Color(0xFF15803D)
                            MatchStatus.ONGOING -> Color(0xFFB45309)
                            MatchStatus.UPCOMING -> Color(0xFF1D4ED8)
                            else -> KgRedPrimary
                        }
                        val tagKey = st?.name?.lowercase() ?: "all"
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStatus = st },
                            label = {
                                Text(
                                    text = "$lbl ($count)",
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFFF8FAFC),
                                labelColor = AdminTextPrimary,
                                selectedContainerColor = chipAccent.copy(alpha = 0.14f),
                                selectedLabelColor = chipAccent
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = AdminCardBorderStrong,
                                selectedBorderColor = chipAccent
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("result_status_chip_$tagKey")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by # or title…", fontSize = 13.sp, color = AdminTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminDarkFieldColors(),
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = AdminTextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth().testTag("result_picker_search")
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (filteredMatches.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matches found for this filter.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = AdminTextMuted
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredMatches.forEach { m ->
                            val (statusBg, statusFg, statusText) = when (m.status) {
                                MatchStatus.UPCOMING -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), "UPCOMING")
                                MatchStatus.ONGOING -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), "ONGOING")
                                MatchStatus.COMPLETED -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), "COMPLETED")
                                MatchStatus.CANCELLED -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), "CANCELLED")
                            }
                            val typeLabel = m.matchTypeLabel.ifBlank {
                                when {
                                    m.mode.contains("SQUAD", true) -> "Squad"
                                    m.mode.contains("DUO", true) -> "Duo"
                                    else -> "Solo"
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.2.dp, AdminCardBorderStrong, RoundedCornerShape(12.dp))
                                    .clickable { selectedMatchId = m.id }
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                                    .testTag("result_match_item_${m.matchNumber}"),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "#${m.matchNumber}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = KgRedPrimary
                                        )
                                        Text(
                                            text = m.title.uppercase(),
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AdminTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(statusBg)
                                            .border(1.dp, statusFg.copy(alpha = 0.28f), RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = statusText,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = statusFg
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = typeLabel,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AdminTextMuted
                                    )
                                    Text("•", fontSize = 11.sp, color = AdminTextMuted)
                                    AdminCoinDot(13.dp)
                                    Text(
                                        text = "${m.entryFee}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AdminTextPrimary
                                    )
                                    Text("•", fontSize = 11.sp, color = AdminTextMuted)
                                    Text(
                                        text = m.timeLabel,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = AdminTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
internal fun MatchUploadResultDetailView(
    match: Tournament,
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    onBackToList: () -> Unit,
    onResultSubmitted: () -> Unit = onBackToList
) {
    var screenshots by remember(match.id) {
        val initial = when {
            match.resultScreenshots.isNotEmpty() -> match.resultScreenshots
            match.resultImageUrl.isNotBlank() -> listOf(match.resultImageUrl)
            else -> emptyList()
        }
        mutableStateOf(initial)
    }
    var noteText by remember(match.id) { mutableStateOf(match.resultNote) }
    var playerQuery by remember(match.id) { mutableStateOf("") }
    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var refundTargetDraft by remember { mutableStateOf<ParticipantResultDraft?>(null) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            screenshots = (screenshots + uris.map { it.toString() }).distinct()
        }
    }

    fun computeAutoWinning(kills: Int, rank: Int): Int {
        val killPrize = kills.coerceAtLeast(0) * match.perKillAmount.coerceAtLeast(0)
        val rankPrize = if (rank > 0) (match.prizeDistribution[rank] ?: 0) else 0
        return killPrize + rankPrize
    }

    // Build initial draft rows from real joined players + any existing saved result rows
    var drafts by remember(match.id) {
        val usersByName = state.allUsers.associateBy { it.username.lowercase() }
        val resultsByName = match.results.associateBy { it.username.lowercase() }
        val refundedKeys = match.refundedUserIds.map { it.lowercase() }.toSet()
        val list = mutableListOf<ParticipantResultDraft>()
        val seen = mutableSetOf<String>()

        match.players.forEach { p ->
            val key = p.username.lowercase()
            seen.add(key)
            val prev = resultsByName[key]
            val user = usersByName[key]
            val resolvedUid = user?.id ?: p.userId.ifBlank { p.username }
            val refunded = resolvedUid.lowercase() in refundedKeys || key in refundedKeys
            list.add(
                ParticipantResultDraft(
                    userId = resolvedUid,
                    username = p.username,
                    ign = p.ign,
                    phone = user?.phone ?: "",
                    slot = p.slot,
                    gameId = user?.ign ?: p.ign,
                    killsText = (prev?.kills ?: 0).toString(),
                    rankText = (prev?.rank ?: 0).toString(),
                    winningText = if (refunded) "0" else (prev?.winnings ?: 0).toString(),
                    won = !refunded && (prev?.rank == 1),
                    isRefunded = refunded,
                    manualWinOverride = prev != null || refunded
                )
            )
        }

        match.results.forEachIndexed { idx, r ->
            val key = r.username.lowercase()
            if (key !in seen) {
                val user = usersByName[key]
                val resolvedUid = user?.id ?: r.username
                val refunded = resolvedUid.lowercase() in refundedKeys || key in refundedKeys
                list.add(
                    ParticipantResultDraft(
                        userId = resolvedUid,
                        username = r.username,
                        ign = r.ign,
                        phone = user?.phone ?: "",
                        slot = match.players.size + idx + 1,
                        gameId = user?.ign ?: r.ign,
                        killsText = r.kills.toString(),
                        rankText = r.rank.toString(),
                        winningText = if (refunded) "0" else r.winnings.toString(),
                        won = !refunded && r.rank == 1,
                        isRefunded = refunded,
                        manualWinOverride = true
                    )
                )
            }
        }
        mutableStateOf<List<ParticipantResultDraft>>(list.toList())
    }

    val liveRefundedKeys = remember(match.refundedUserIds) {
        match.refundedUserIds.map { it.lowercase() }.toSet()
    }

    // Merge live player joins and live refund statuses without overwriting typed edits
    LaunchedEffect(match.players, match.refundedUserIds, state.allUsers) {
        val usersByName = state.allUsers.associateBy { it.username.lowercase() }
        val resultsByName = match.results.associateBy { it.username.lowercase() }
        val refundedKeys = match.refundedUserIds.map { it.lowercase() }.toSet()

        val updated = drafts.map { d ->
            val key = d.username.lowercase()
            val isNowRefunded = d.isRefunded || d.userId.lowercase() in refundedKeys || key in refundedKeys
            if (isNowRefunded && !d.isRefunded) {
                d.copy(
                    isRefunded = true,
                    won = false,
                    winningText = "0",
                    manualWinOverride = true
                )
            } else {
                d
            }
        }.toMutableList()

        val existingKeys = updated.map { it.username.lowercase() }.toMutableSet()
        match.players.forEach { p ->
            val key = p.username.lowercase()
            if (key !in existingKeys) {
                existingKeys.add(key)
                val prev = resultsByName[key]
                val user = usersByName[key]
                val resolvedUid = user?.id ?: p.userId.ifBlank { p.username }
                val refunded = resolvedUid.lowercase() in refundedKeys || key in refundedKeys
                updated.add(
                    ParticipantResultDraft(
                        userId = resolvedUid,
                        username = p.username,
                        ign = p.ign,
                        phone = user?.phone ?: "",
                        slot = p.slot,
                        gameId = user?.ign ?: p.ign,
                        killsText = (prev?.kills ?: 0).toString(),
                        rankText = (prev?.rank ?: 0).toString(),
                        winningText = if (refunded) "0" else (prev?.winnings ?: 0).toString(),
                        won = !refunded && (prev?.rank == 1),
                        isRefunded = refunded,
                        manualWinOverride = prev != null || refunded
                    )
                )
            }
        }
        if (updated != drafts) {
            drafts = updated
        }
    }

    val totalDistributed = remember(drafts) {
        drafts.sumOf { it.winningText.toIntOrNull() ?: 0 }
    }
    val remaining = match.prizePool - totalDistributed

    val visibleDrafts = remember(drafts, playerQuery) {
        val q = playerQuery.trim()
        if (q.isEmpty()) drafts
        else drafts.filter {
            it.username.contains(q, true) || it.ign.contains(q, true) || it.phone.contains(q)
        }
    }

    val matchType = match.matchTypeLabel.ifBlank {
        when {
            match.mode.contains("SQUAD", true) -> "Squad"
            match.mode.contains("DUO", true) -> "Duo"
            else -> "Solo"
        }
    }

    val tableScroll = rememberScrollState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // CARD 1: Upload Result (matching Screenshot 2)
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = KgRedPrimary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Upload Result",
                            fontFamily = OutfitFontFamily,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminTextPrimary
                        )
                        if (match.status == MatchStatus.COMPLETED) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFDCFCE7))
                                    .border(1.dp, Color(0xFF86EFAC), RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("result_detail_completed_badge")
                            ) {
                                Text(
                                    text = "COMPLETED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF15803D)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .border(1.dp, AdminCardBorderStrong, RoundedCornerShape(8.dp))
                            .clickable(onClick = onBackToList)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("result_back_to_matches"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to matches", tint = AdminTextPrimary, modifier = Modifier.size(14.dp))
                        Text("Back to matches", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Match info summary box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.2.dp, AdminCardBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Match # ", fontSize = 12.5.sp, color = AdminTextMuted, fontWeight = FontWeight.Medium)
                            Text("#${match.matchNumber}", fontSize = 13.sp, color = KgRedPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Type ", fontSize = 12.5.sp, color = AdminTextMuted, fontWeight = FontWeight.Medium)
                            Text(matchType, fontSize = 13.sp, color = AdminTextPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Entry", fontSize = 12.5.sp, color = AdminTextMuted, fontWeight = FontWeight.Medium)
                        AdminCoinDot(13.dp)
                        Text("${match.entryFee}", fontSize = 13.sp, color = AdminTextPrimary, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Time ", fontSize = 12.5.sp, color = AdminTextMuted, fontWeight = FontWeight.Medium)
                        Text(match.timeLabel, fontSize = 12.5.sp, color = AdminTextPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Add screenshot button
                Button(
                    onClick = {
                        multiPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.heightIn(min = 44.dp).testTag("result_add_screenshot_btn")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add screenshot", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Screenshot previews or dashed empty dropzone
                if (screenshots.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .drawBehind {
                                drawRoundRect(
                                    color = Color(0xFF94A3B8),
                                    cornerRadius = CornerRadius(12.dp.toPx()),
                                    style = Stroke(
                                        width = 1.4.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                    )
                                )
                            }
                            .clickable {
                                multiPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No screenshots yet. Add screenshots to save with this match result.",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = AdminTextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(screenshots, key = { it }) { uri ->
                            Box(
                                modifier = Modifier
                                    .size(width = 140.dp, height = 92.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.2.dp, AdminCardBorderStrong, RoundedCornerShape(10.dp))
                            ) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Result screenshot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .clickable { screenshots = screenshots.filterNot { it == uri } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove screenshot", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // CARD 2: Participants & Result (matching Screenshot 2)
        item {
            AdminWhiteCard(topAccentColor = Color(0xFF16A34A)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Participants & Result (${drafts.size})",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                    TextButton(
                        onClick = { showAddPlayerDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = KgRedPrimary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Player", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = KgRedPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Prize breakdown strip: 0/kill | Pool: 25 | Distributed: 25 | Remaining: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        AdminCoinDot(13.dp)
                        Text("${match.perKillAmount}/kill", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFB45309))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Pool:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AdminTextMuted)
                        AdminCoinDot(13.dp)
                        Text("${match.prizePool}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Distributed:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        AdminCoinDot(13.dp)
                        Text("$totalDistributed", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF15803D))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Remaining:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (remaining < 0) Color(0xFFDC2626) else Color(0xFFEA580C))
                        AdminCoinDot(13.dp)
                        Text("$remaining", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (remaining < 0) Color(0xFFDC2626) else Color(0xFFEA580C))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Player Search Bar
                OutlinedTextField(
                    value = playerQuery,
                    onValueChange = { playerQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdminTextMuted, modifier = Modifier.size(18.dp)) },
                    placeholder = { Text("Search player by game name…", fontSize = 12.5.sp, color = AdminTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("result_player_search")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Horizontally scrollable participants table
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(tableScroll)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9))
                            .border(0.8.dp, AdminCardBorder)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("User", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(86.dp))
                        Text("Name/Phone", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(122.dp))
                        Text("Slot", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(46.dp))
                        Text("Game ID", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(86.dp))
                        Text("Kills", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(66.dp))
                        Text("Rank", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(66.dp))
                        Text("Winning (Edit)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(96.dp))
                        Text("Won", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, textAlign = TextAlign.Center, modifier = Modifier.width(52.dp))
                        Text("Refund", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, textAlign = TextAlign.Center, modifier = Modifier.width(96.dp))
                    }

                    if (visibleDrafts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .width(716.dp)
                                .padding(horizontal = 12.dp, vertical = 20.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = if (drafts.isEmpty()) "No joined players yet. Tap 'Add Player' above to enter winners." else "No matching player found.",
                                fontSize = 12.sp,
                                color = AdminTextMuted
                            )
                        }
                    } else {
                        visibleDrafts.forEach { row ->
                            val rowIdx = drafts.indexOfFirst { it.username == row.username && it.slot == row.slot }
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = row.username,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(86.dp).padding(end = 6.dp)
                                )
                                Column(modifier = Modifier.width(122.dp).padding(end = 6.dp)) {
                                    Text(
                                        text = row.ign.ifBlank { row.username },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AdminTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (row.phone.isNotBlank()) {
                                        Text(
                                            text = row.phone,
                                            fontSize = 10.5.sp,
                                            color = AdminTextMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Box(modifier = Modifier.width(46.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(KgRedPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = row.slot.toString(),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = row.gameId.ifBlank { "—" },
                                    fontSize = 11.5.sp,
                                    color = AdminTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(86.dp).padding(end = 6.dp)
                                )
                                CompactNumberCell(
                                    value = row.killsText,
                                    onValueChange = { v ->
                                        val clean = v.filter(Char::isDigit)
                                        if (rowIdx >= 0) {
                                            val newKills = clean.toIntOrNull() ?: 0
                                            val curRank = row.rankText.toIntOrNull() ?: 0
                                            val autoWin = computeAutoWinning(newKills, curRank)
                                            drafts = drafts.toMutableList().also {
                                                it[rowIdx] = row.copy(
                                                    killsText = clean,
                                                    winningText = if (row.manualWinOverride) row.winningText else autoWin.toString()
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.width(66.dp).padding(end = 6.dp)
                                )
                                CompactNumberCell(
                                    value = row.rankText,
                                    onValueChange = { v ->
                                        val clean = v.filter(Char::isDigit)
                                        if (rowIdx >= 0) {
                                            val curKills = row.killsText.toIntOrNull() ?: 0
                                            val newRank = clean.toIntOrNull() ?: 0
                                            val autoWin = computeAutoWinning(curKills, newRank)
                                            drafts = drafts.toMutableList().also {
                                                it[rowIdx] = row.copy(
                                                    rankText = clean,
                                                    winningText = if (row.manualWinOverride) row.winningText else autoWin.toString()
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.width(66.dp).padding(end = 6.dp)
                                )
                                val isRowRefunded = row.isRefunded ||
                                    row.userId.lowercase() in liveRefundedKeys ||
                                    row.username.lowercase() in liveRefundedKeys
                                CompactNumberCell(
                                    value = row.winningText,
                                    onValueChange = { v ->
                                        val clean = v.filter(Char::isDigit)
                                        if (rowIdx >= 0) {
                                            drafts = drafts.toMutableList().also {
                                                it[rowIdx] = row.copy(
                                                    winningText = clean,
                                                    manualWinOverride = true
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.width(96.dp).padding(end = 6.dp)
                                )
                                Box(
                                    modifier = Modifier.width(52.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Checkbox(
                                        checked = row.won && !isRowRefunded,
                                        enabled = !isRowRefunded,
                                        onCheckedChange = { checked ->
                                            if (rowIdx >= 0) {
                                                val curKills = row.killsText.toIntOrNull() ?: 0
                                                val nextRank = if (checked) 1 else {
                                                    val cur = row.rankText.toIntOrNull() ?: 0
                                                    if (cur == 1) 0 else cur
                                                }
                                                val autoWin = computeAutoWinning(curKills, nextRank)
                                                drafts = drafts.toMutableList().also {
                                                    it[rowIdx] = row.copy(
                                                        won = checked,
                                                        rankText = nextRank.toString(),
                                                        winningText = if (row.manualWinOverride) row.winningText else autoWin.toString()
                                                    )
                                                }
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Color(0xFF16A34A),
                                            uncheckedColor = AdminCardBorderStrong,
                                            checkmarkColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("result_won_checkbox_${row.slot}")
                                    )
                                }
                                Box(
                                    modifier = Modifier.width(96.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isRowRefunded) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0xFFDCFCE7))
                                                .border(1.dp, Color(0xFF86EFAC), RoundedCornerShape(50))
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("result_refunded_badge_${row.slot}")
                                        ) {
                                            Text(
                                                text = "Refunded",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF15803D)
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { refundTargetDraft = row },
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.2.dp, KgRedPrimary),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = Color.White,
                                                contentColor = KgRedPrimary
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .heightIn(min = 38.dp)
                                                .testTag("result_refund_btn_${row.slot}")
                                        ) {
                                            Text(
                                                text = "Refund",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = AdminCardBorder, thickness = 0.7.dp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val isOverPrizePool = remaining < 0
                if (isOverPrizePool) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFF1F2),
                        border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("result_prize_limit_warning")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Prize limit exceeded",
                                tint = KgRedPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Total prize (₹$totalDistributed) exceeds Match Prize Pool (₹${match.prizePool}) by ₹${-remaining}. Reduce winnings to continue.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF9F1239)
                            )
                        }
                    }
                }

                // Green Submit Result & Distribute Prize Button
                Button(
                    onClick = {
                        if (isOverPrizePool) {
                            vm.showToast("Total prize cannot exceed Match Prize Pool (₹${match.prizePool})!")
                            return@Button
                        }
                        val resultRows = drafts.map {
                            MatchResultRow(
                                rank = it.rankText.toIntOrNull() ?: 0,
                                username = it.username,
                                ign = it.ign.ifBlank { it.username },
                                kills = it.killsText.toIntOrNull() ?: 0,
                                winnings = (it.winningText.toIntOrNull() ?: 0).coerceAtLeast(0)
                            )
                        }
                        vm.submitBatchMatchResults(
                            matchId = match.id,
                            rows = resultRows,
                            screenshots = screenshots,
                            note = noteText
                        )
                        onResultSubmitted()
                    },
                    enabled = !isOverPrizePool,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF16A34A),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFCBD5E1),
                        disabledContentColor = Color(0xFF64748B)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_result_distribute_btn")
                ) {
                    Text(
                        text = if (isOverPrizePool) "Exceeds Prize Pool (₹${match.prizePool})" else "Submit Result & Distribute Prize",
                        fontFamily = OutfitFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Note (optional)",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("Add match result note...", fontSize = 13.sp, color = AdminTextMuted) },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("result_note_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Saves screenshots, credits winning prizes to player wallets, completes the match, and automatically creates tomorrow's match at the same time (even if players were refunded).",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = AdminTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showAddPlayerDialog) {
        var newUser by remember { mutableStateOf("") }
        var newIgn by remember { mutableStateOf("") }
        var newKills by remember { mutableStateOf("0") }
        var newRank by remember { mutableStateOf("1") }

        AlertDialog(
            onDismissRequest = { showAddPlayerDialog = false },
            containerColor = Color.White,
            title = { Text("Add Player to Result", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(newUser, { newUser = it }, label = { Text("Username") }, singleLine = true, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(newIgn, { newIgn = it }, label = { Text("In-Game Name (IGN)") }, singleLine = true, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(newKills, { newKills = it.filter(Char::isDigit) }, label = { Text("Kills") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminDarkFieldColors(), modifier = Modifier.weight(1f))
                        OutlinedTextField(newRank, { newRank = it.filter(Char::isDigit) }, label = { Text("Rank") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminDarkFieldColors(), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val k = newKills.toIntOrNull() ?: 0
                        val r = newRank.toIntOrNull() ?: 0
                        val autoWin = computeAutoWinning(k, r)
                        val matchedUser = state.allUsers.find { it.username.equals(newUser.trim(), true) }
                        val phone = matchedUser?.phone ?: ""
                        drafts = drafts + ParticipantResultDraft(
                            userId = matchedUser?.id ?: newUser.trim(),
                            username = newUser.trim(),
                            ign = newIgn.trim().ifBlank { newUser.trim() },
                            phone = phone,
                            slot = drafts.size + 1,
                            gameId = newIgn.trim().ifBlank { "—" },
                            killsText = k.toString(),
                            rankText = r.toString(),
                            winningText = autoWin.toString(),
                            won = r == 1,
                            manualWinOverride = false
                        )
                        showAddPlayerDialog = false
                    },
                    enabled = newUser.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) { Text("Add", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddPlayerDialog = false }) { Text("Cancel", color = AdminTextMuted) }
            }
        )
    }

    // Confirm Player Entry Fee Refund Dialog (Deposit Wallet, NOT Winning Balance)
    refundTargetDraft?.let { target ->
        AlertDialog(
            onDismissRequest = { refundTargetDraft = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Refund Entry Fee?",
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${target.username} (${target.ign.ifBlank { target.username }})",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFF1F2),
                        border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Refund Amount: ₹${match.entryFee}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = KgRedPrimary
                            )
                            Text(
                                text = "Credits back to the player's Deposit Wallet (NOT Winning Balance) and records it under Admin Panel → Refunds.",
                                fontSize = 12.sp,
                                color = AdminTextMuted
                            )
                        }
                    }
                    Text(
                        text = "Press OK to confirm refund.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AdminTextPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.refundMatchPlayer(
                            matchId = match.id,
                            userId = target.userId,
                            username = target.username
                        )
                        val idx = drafts.indexOfFirst { it.username == target.username && it.slot == target.slot }
                        if (idx >= 0) {
                            drafts = drafts.toMutableList().also {
                                it[idx] = it[idx].copy(
                                    isRefunded = true,
                                    won = false,
                                    winningText = "0",
                                    manualWinOverride = true
                                )
                            }
                        }
                        refundTargetDraft = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary),
                    modifier = Modifier.testTag("confirm_player_refund_ok_btn")
                ) {
                    Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { refundTargetDraft = null }) {
                    Text("Cancel", color = AdminTextMuted, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun CompactNumberCell(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(KgRedPrimary),
            textStyle = TextStyle(
                color = AdminTextPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AdminFieldBg)
                .border(1.dp, AdminCardBorderStrong, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxSize()) {
                    inner()
                }
            }
        )
    }
}
