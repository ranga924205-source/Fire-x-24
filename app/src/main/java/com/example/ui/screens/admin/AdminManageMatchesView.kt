package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.KhelGalliDataState
import com.example.model.GameMode
import com.example.model.MatchStatus
import com.example.model.Tournament
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

private enum class AdminMatchStatusFilter(val label: String) {
    ALL("All"),
    UPCOMING("Upcoming"),
    LIVE("Live"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdminManageMatchesView(
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    isOwnerAdmin: Boolean = true,
    onCreateNewMatch: () -> Unit,
    onEditMatch: (Tournament) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) } // null = All Categories
    var categoryExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(AdminMatchStatusFilter.ALL) }

    var showQuickGenerate by remember { mutableStateOf(false) }
    var viewingMatchId by remember { mutableStateOf<String?>(null) }
    var cancellingMatch by remember { mutableStateOf<Tournament?>(null) }
    var deletingMatch by remember { mutableStateOf<Tournament?>(null) }
    var pendingBulkAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    val viewingMatch = remember(viewingMatchId, state.tournaments) {
        viewingMatchId?.let { id -> state.tournaments.find { it.id == id } }
    }

    val filteredMatches = remember(state.tournaments, selectedCategory, searchQuery, statusFilter) {
        state.tournaments.filter { m ->
            val matchesCat = selectedCategory == null || m.mode.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                m.title.contains(q, ignoreCase = true) ||
                m.matchNumber.toString().contains(q) ||
                m.id.contains(q, ignoreCase = true)
            val matchesStatus = when (statusFilter) {
                AdminMatchStatusFilter.ALL -> true
                AdminMatchStatusFilter.UPCOMING -> m.status == MatchStatus.UPCOMING
                AdminMatchStatusFilter.LIVE -> m.status == MatchStatus.ONGOING
                AdminMatchStatusFilter.COMPLETED -> m.status == MatchStatus.COMPLETED
                AdminMatchStatusFilter.CANCELLED -> m.status == MatchStatus.CANCELLED
            }
            matchesCat && matchesQuery && matchesStatus
        }
    }

    val hScroll = rememberScrollState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Heading + Bulk Action Buttons matching Screenshot 1 & 2 in Home Page Red/White theme
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Manage Matches",
                    fontFamily = OutfitFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )

                if (isOwnerAdmin) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BulkActionChip(
                            label = "Cancel All Active (refund)",
                            bgColor = Color(0xFFFACC15),
                            contentColor = Color(0xFF1F1300),
                            icon = Icons.Rounded.WarningAmber,
                            onClick = {
                                pendingBulkAction = "Cancel all active matches and auto-refund joined players?" to {
                                    vm.cancelAllActiveMatchesWithRefund()
                                }
                            }
                        )
                        BulkActionChip(
                            label = "Delete All Upcoming",
                            bgColor = KgRedPrimary,
                            contentColor = Color.White,
                            onClick = {
                                pendingBulkAction = "Delete all Upcoming matches?" to {
                                    vm.deleteMatchesByStatus(MatchStatus.UPCOMING)
                                }
                            }
                        )
                        BulkActionChip(
                            label = "Delete All Ongoing",
                            bgColor = KgRedPrimary,
                            contentColor = Color.White,
                            onClick = {
                                pendingBulkAction = "Delete all Ongoing/Live matches?" to {
                                    vm.deleteMatchesByStatus(MatchStatus.ONGOING)
                                }
                            }
                        )
                        BulkActionChip(
                            label = "Delete All Results",
                            bgColor = KgRedPrimary,
                            contentColor = Color.White,
                            onClick = {
                                pendingBulkAction = "Delete all Completed result matches?" to {
                                    vm.deleteMatchesByStatus(MatchStatus.COMPLETED)
                                }
                            }
                        )
                        BulkActionChip(
                            label = "Delete All Cancelled",
                            bgColor = KgRedPrimary,
                            contentColor = Color.White,
                            onClick = {
                                pendingBulkAction = "Delete all Cancelled matches?" to {
                                    vm.deleteMatchesByStatus(MatchStatus.CANCELLED)
                                }
                            }
                        )
                        BulkActionChip(
                            label = "Quick Generate",
                            bgColor = Color(0xFFFFE4E6),
                            contentColor = Color(0xFFBE123C),
                            icon = Icons.Rounded.Bolt,
                            borderColor = Color(0xFFFDA4AF),
                            onClick = { showQuickGenerate = true }
                        )
                        BulkActionChip(
                            label = "+ Create New Match",
                            bgColor = Color(0xFF16A34A),
                            contentColor = Color.White,
                            onClick = onCreateNewMatch,
                            modifier = Modifier.testTag("manage_matches_create_btn")
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFF7ED),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFED7AA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Staff mode",
                                tint = Color(0xFFEA580C),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Staff Mode: Only Room ID/Password & Cancel Match actions are enabled.",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF9A3412)
                            )
                        }
                    }
                }
            }
        }

        // Card 1: Filter & View Matches
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Text(
                    text = "Filter & View Matches",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Category",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextMuted
                )
                Spacer(modifier = Modifier.height(5.dp))
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory ?: "All Categories",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        shape = RoundedCornerShape(10.dp),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("manage_matches_category_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        containerColor = Color.White
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Categories", fontWeight = FontWeight.Bold, color = AdminTextPrimary) },
                            onClick = {
                                selectedCategory = null
                                categoryExpanded = false
                            }
                        )
                        state.gameModes.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.title, color = AdminTextPrimary) },
                                onClick = {
                                    selectedCategory = mode.title
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Search by Match # / Title",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextMuted
                )
                Spacer(modifier = Modifier.height(5.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Match number (412) or title…", fontSize = 13.sp, color = AdminTextMuted) },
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
                    modifier = Modifier.fillMaxWidth().testTag("manage_matches_search")
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Filter by Status",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AdminMatchStatusFilter.entries.forEach { opt ->
                        val selected = statusFilter == opt
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { statusFilter = opt }
                                .padding(end = 4.dp, top = 2.dp, bottom = 2.dp)
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { statusFilter = opt },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = KgRedPrimary,
                                    unselectedColor = Color(0xFF64748B)
                                ),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = opt.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) KgRedPrimary else AdminTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Card 2: Match List Data Table (horizontally scrollable like Screenshot 1 & 2)
        item {
            AdminWhiteCard(contentPadding = PaddingValues(vertical = 14.dp)) {
                Text(
                    text = "Match List (Total: ${filteredMatches.size})",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(hScroll)
                ) {
                    // Table Header Row
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9))
                            .border(width = 0.75.dp, color = AdminCardBorder)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ID", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(56.dp))
                        Text("Title", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(150.dp))
                        Text("Category", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(118.dp))
                        Text("Time", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(152.dp))
                        Text("Slots", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(64.dp))
                        Text("Status", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(106.dp))
                        val actionsWidth = if (isOwnerAdmin) 276.dp else 120.dp
                        Text("Actions", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, modifier = Modifier.width(actionsWidth))
                    }

                    if (filteredMatches.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .width(600.dp)
                                .padding(24.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "No matches found for the selected filter.",
                                color = AdminTextMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        filteredMatches.forEachIndexed { idx, match ->
                            val rowBg = if (idx % 2 == 0) Color.White else Color(0xFFF8FAFC)
                            val shortId = match.matchNumber.toString()
                            val (statusBg, statusFg, statusText) = when (match.status) {
                                MatchStatus.UPCOMING -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), "UPCOMING")
                                MatchStatus.ONGOING -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), "ONGOING")
                                MatchStatus.COMPLETED -> Triple(Color(0xFFE2E8F0), Color(0xFF1E293B), "COMPLETED")
                                MatchStatus.CANCELLED -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), "CANCELLED")
                            }

                            Row(
                                modifier = Modifier
                                    .background(rowBg)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = shortId,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KgRedPrimary,
                                    modifier = Modifier.width(56.dp)
                                )
                                Text(
                                    text = match.title.uppercase(),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(150.dp).padding(end = 8.dp)
                                )
                                Text(
                                    text = match.mode.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AdminTextMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(118.dp).padding(end = 8.dp)
                                )
                                Text(
                                    text = match.timeLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AdminTextPrimary,
                                    maxLines = 2,
                                    modifier = Modifier.width(152.dp).padding(end = 8.dp)
                                )
                                Text(
                                    text = "${match.displayedPlayersCount}/${match.maxPlayers}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminTextPrimary,
                                    modifier = Modifier.width(64.dp)
                                )
                                Box(modifier = Modifier.width(106.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(statusBg)
                                            .border(1.dp, statusFg.copy(alpha = 0.25f), RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = statusText,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = statusFg
                                        )
                                    }
                                }
                                val actionsWidth = if (isOwnerAdmin) 276.dp else 120.dp
                                Row(
                                    modifier = Modifier.width(actionsWidth),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableIconActionButton(
                                        icon = Icons.Rounded.Visibility,
                                        bgColor = Color(0xFF2563EB),
                                        contentDescription = "Room ID and password",
                                        onClick = { viewingMatchId = match.id }
                                    )
                                    if (isOwnerAdmin) {
                                        TableIconActionButton(
                                            icon = Icons.Rounded.Edit,
                                            bgColor = Color(0xFFF59E0B),
                                            contentDescription = "Edit match",
                                            onClick = { onEditMatch(match) }
                                        )
                                        TableIconActionButton(
                                            icon = Icons.Rounded.ContentCopy,
                                            bgColor = Color(0xFF0D9488),
                                            contentDescription = "Duplicate match",
                                            onClick = { vm.duplicateMatch(match.id) }
                                        )
                                        TableTextActionButton(
                                            text = "+1d",
                                            bgColor = Color(0xFF6366F1),
                                            contentColor = Color.White,
                                            onClick = { vm.shiftMatchByOneDay(match.id) }
                                        )
                                    }
                                    TableCancelActionButton(
                                        onClick = { cancellingMatch = match }
                                    )
                                    if (isOwnerAdmin) {
                                        TableIconActionButton(
                                            icon = Icons.Rounded.DeleteOutline,
                                            bgColor = Color(0xFFDC2626),
                                            contentDescription = "Delete match",
                                            onClick = { deletingMatch = match }
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = AdminCardBorder, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }

    // Confirm Bulk Action Dialog
    pendingBulkAction?.let { (message, action) ->
        AlertDialog(
            onDismissRequest = { pendingBulkAction = null },
            containerColor = Color.White,
            title = { Text("Confirm Action", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = { Text(message, color = AdminTextMuted, fontSize = 13.5.sp) },
            confirmButton = {
                Button(
                    onClick = { action(); pendingBulkAction = null },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) { Text("OK", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingBulkAction = null }) { Text("Cancel", color = AdminTextMuted) }
            }
        )
    }

    // Confirm Single Match Delete Dialog (Owner Admin only)
    deletingMatch?.let { m ->
        AlertDialog(
            onDismissRequest = { deletingMatch = null },
            containerColor = Color.White,
            title = {
                Text(
                    "Delete Match #${m.matchNumber}?",
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = m.title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextPrimary
                    )
                    Text(
                        text = "This will permanently delete this match from all devices. Press OK to confirm.",
                        fontSize = 12.5.sp,
                        color = AdminTextMuted
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteMatch(m.id)
                        deletingMatch = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    modifier = Modifier.testTag("confirm_delete_match_ok_btn")
                ) {
                    Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingMatch = null }) {
                    Text("Cancel", color = AdminTextMuted, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // Cancel Match with Auto-Refund Confirmation Dialog
    cancellingMatch?.let { m ->
        val realPlayers = m.players.size
        val refundTotal = realPlayers * m.entryFee
        AlertDialog(
            onDismissRequest = { cancellingMatch = null },
            containerColor = Color.White,
            title = {
                Text(
                    "Cancel Match #${m.matchNumber}?",
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = m.title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextPrimary
                    )
                    if (m.status == MatchStatus.CANCELLED) {
                        Text(
                            text = "This match is already cancelled.",
                            fontSize = 12.5.sp,
                            color = AdminTextMuted
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFEF2F2))
                                .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Auto-Refund Summary",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFB91C1C)
                                )
                                Text(
                                    text = "Joined players to refund: $realPlayers",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AdminTextPrimary
                                )
                                Text(
                                    text = "Total refund amount: ₹$refundTotal (credited to Deposit Wallet)",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AdminTextPrimary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.cancelMatchWithRefund(m.id)
                        cancellingMatch = null
                    },
                    enabled = m.status != MatchStatus.CANCELLED,
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) {
                    Text("Cancel & Refund", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancellingMatch = null }) {
                    Text("Keep Match", color = AdminTextMuted, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // Room ID & Password + Submit Result Dialog (Eye Button)
    viewingMatch?.let { m ->
        MatchRoomResultDialog(
            match = m,
            onDismiss = { viewingMatchId = null },
            onSaveRoom = { rid, rpass ->
                vm.saveMatchRoomOnly(m.id, rid, rpass)
            },
            onSaveResult = { status, imgUrl, note ->
                vm.saveMatchResultInfo(m.id, status, imgUrl, note)
                viewingMatchId = null
            }
        )
    }

    // Quick Generate Dialog
    if (showQuickGenerate) {
        var chosenMode by remember { mutableStateOf<GameMode>(state.gameModes.first()) }
        var modeMenu by remember { mutableStateOf(false) }
        var countText by remember { mutableStateOf("3") }
        var entryText by remember { mutableStateOf("20") }
        var poolText by remember { mutableStateOf("200") }
        var killText by remember { mutableStateOf("10") }
        var slotsText by remember { mutableStateOf("48") }
        var mapText by remember { mutableStateOf("Bermuda") }

        AlertDialog(
            onDismissRequest = { showQuickGenerate = false },
            containerColor = Color.White,
            title = { Text("Quick Generate Matches", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(expanded = modeMenu, onExpandedChange = { modeMenu = it }) {
                        OutlinedTextField(
                            value = chosenMode.title,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeMenu) },
                            colors = adminDarkFieldColors(),
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = modeMenu, onDismissRequest = { modeMenu = false }, containerColor = Color.White) {
                            state.gameModes.forEach { gm ->
                                DropdownMenuItem(
                                    text = { Text(gm.title, color = AdminTextPrimary) },
                                    onClick = { chosenMode = gm; modeMenu = false }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(countText, { countText = it.filter(Char::isDigit) }, label = { Text("Count") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(slotsText, { slotsText = it.filter(Char::isDigit) }, label = { Text("Slots") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(entryText, { entryText = it.filter(Char::isDigit) }, label = { Text("Entry ₹") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(poolText, { poolText = it.filter(Char::isDigit) }, label = { Text("Pool ₹") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(killText, { killText = it.filter(Char::isDigit) }, label = { Text("Kill ₹") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(mapText, { mapText = it }, label = { Text("Map") }, colors = adminDarkFieldColors(), singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.quickGenerateMatches(
                            mode = chosenMode,
                            count = countText.toIntOrNull() ?: 3,
                            entryFee = entryText.toIntOrNull() ?: 20,
                            prizePool = poolText.toIntOrNull() ?: 200,
                            perKill = killText.toIntOrNull() ?: 10,
                            maxPlayers = slotsText.toIntOrNull() ?: 48,
                            map = mapText
                        )
                        showQuickGenerate = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) { Text("Generate", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showQuickGenerate = false }) { Text("Cancel", color = AdminTextMuted) }
            }
        )
    }
}

@Composable
private fun BulkActionChip(
    label: String,
    bgColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .let { if (borderColor != null) it.border(1.dp, borderColor, RoundedCornerShape(8.dp)) else it }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

@Composable
private fun TableIconActionButton(
    icon: ImageVector,
    bgColor: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun TableTextActionButton(
    text: String,
    bgColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = contentColor)
    }
}

@Composable
private fun TableCancelActionButton(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFFACC15))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("×", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F1300), lineHeight = 10.sp)
        Text("Cancel", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1F1300), lineHeight = 10.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchRoomResultDialog(
    match: Tournament,
    onDismiss: () -> Unit,
    onSaveRoom: (String, String) -> Unit,
    onSaveResult: (MatchStatus, String, String) -> Unit
) {
    var roomId by remember(match.id) { mutableStateOf(match.roomId) }
    var roomPassword by remember(match.id) { mutableStateOf(match.roomPassword) }
    var selectedStatus by remember(match.id) { mutableStateOf(match.status) }
    var statusExpanded by remember { mutableStateOf(false) }
    var resultImageUrl by remember(match.id) { mutableStateOf(match.resultImageUrl) }
    var noteText by remember(match.id) { mutableStateOf(match.resultNote) }
    var roomSavedBanner by remember(match.id) { mutableStateOf(false) }

    val statusOptions = listOf(
        MatchStatus.UPCOMING to "Upcoming",
        MatchStatus.ONGOING to "Ongoing",
        MatchStatus.COMPLETED to "Completed",
        MatchStatus.CANCELLED to "Cancelled"
    )
    val selectedStatusLabel = statusOptions.firstOrNull { it.first == selectedStatus }?.second ?: "Upcoming"

    val resultPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            resultImageUrl = uri.toString()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .border(1.5.dp, AdminCardBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header: Match Title + × Close
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AdminHeaderBrush)
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = match.title.uppercase(),
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("room_result_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Section 1: Room ID & Password
                    Text(
                        text = "Room ID & Password",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = roomId,
                            onValueChange = { roomId = it; roomSavedBanner = false },
                            placeholder = { Text("Room ID", fontSize = 13.sp, color = AdminTextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = adminDarkFieldColors(),
                            modifier = Modifier.weight(1f).testTag("room_dialog_id_input")
                        )
                        OutlinedTextField(
                            value = roomPassword,
                            onValueChange = { roomPassword = it; roomSavedBanner = false },
                            placeholder = { Text("Password", fontSize = 13.sp, color = AdminTextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = adminDarkFieldColors(),
                            modifier = Modifier.weight(1f).testTag("room_dialog_pass_input")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onSaveRoom(roomId, roomPassword)
                                roomSavedBanner = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KgRedPrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier.heightIn(min = 44.dp).testTag("room_dialog_save_room_btn")
                        ) {
                            Text("Save Room", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                        }
                        if (roomSavedBanner) {
                            Text(
                                text = "Saved!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF16A34A)
                            )
                        }
                    }
                    Text(
                        text = "Only players who joined this match (${match.playersCount} joined) will receive the Room ID & Password notification.",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = AdminTextMuted
                    )

                    HorizontalDivider(
                        color = AdminCardBorder,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    // Section 2: Submit Result
                    Text(
                        text = "Submit Result",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )

                    Text(
                        text = "Match Status",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextMuted
                    )
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedStatusLabel,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            shape = RoundedCornerShape(10.dp),
                            colors = adminDarkFieldColors(),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("room_dialog_status_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false },
                            containerColor = Color.White
                        ) {
                            statusOptions.forEach { (st, label) ->
                                DropdownMenuItem(
                                    text = { Text(label, fontWeight = FontWeight.SemiBold, color = AdminTextPrimary) },
                                    onClick = {
                                        selectedStatus = st
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Result Image URL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = resultImageUrl,
                            onValueChange = { resultImageUrl = it },
                            placeholder = { Text("Image URL", fontSize = 13.sp, color = AdminTextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = adminDarkFieldColors(),
                            modifier = Modifier.weight(1f).testTag("room_dialog_result_url_input")
                        )
                        Button(
                            onClick = {
                                resultPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KgRedPrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier.height(52.dp).testTag("room_dialog_upload_btn")
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = "Upload result image", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (resultImageUrl.isNotBlank()) {
                        AsyncImage(
                            model = resultImageUrl,
                            contentDescription = "Result image preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                        )
                    }

                    Button(
                        onClick = { onSaveResult(selectedStatus, resultImageUrl, noteText) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KgRedPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 11.dp),
                        modifier = Modifier.heightIn(min = 46.dp).testTag("room_dialog_save_result_btn")
                    ) {
                        Text("Save Result", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                    }

                    Text(
                        text = "Note (optional)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextMuted
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        placeholder = { Text("Add match result note...", fontSize = 13.sp, color = AdminTextMuted) },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(10.dp),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("room_dialog_note_input")
                    )
                }
            }
        }
    }
}
