package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.Tournament
import com.example.ui.theme.*

@Composable
fun JoinMatchScreen(
    state: KhelGalliDataState,
    matchId: String?,
    onBack: () -> Unit,
    onConfirmJoinSlots: (matchId: String, entries: List<Pair<Int, String>>) -> Unit
) {
    val match = state.tournaments.find { it.id == matchId }
    if (match == null) {
        BackHandler(onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAFC))
        ) {
            SlotTopBar(
                title = "Choose your match slot",
                subtitle = null,
                onBack = onBack
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Match not found", color = KgTextMutedLight, fontWeight = FontWeight.SemiBold)
            }
        }
        return
    }

    val teamSize = remember(match.matchTypeLabel, match.mode) { teamSizeFor(match) }
    val takenSlots = remember(match.players) { match.players.map { it.slot }.toSet() }
    val allSlots = remember(match.maxPlayers) { (1..match.maxPlayers.coerceAtLeast(1)).toList() }

    var step by remember(match.id) { mutableIntStateOf(0) } // 0 = slot grid, 1 = player IGNs
    var selectedSlots by remember(match.id) { mutableStateOf<List<Int>>(emptyList()) }
    var slotIgns by remember(match.id) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var limitNotice by remember(match.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(takenSlots) {
        val conflicts = selectedSlots.filter { it in takenSlots }
        if (conflicts.isNotEmpty()) {
            selectedSlots = selectedSlots.filterNot { it in takenSlots }
            limitNotice = "Slot ${conflicts.joinToString(", ") { "#$it" }} was just taken by another player."
            if (selectedSlots.isEmpty() && step == 1) {
                step = 0
            }
        }
    }

    BackHandler {
        if (step == 1) {
            step = 0
        } else {
            onBack()
        }
    }

    if (step == 0) {
        val subtitleText = when {
            teamSize == 1 -> "Select one slot (${takenSlots.size}/${match.maxPlayers} filled)"
            selectedSlots.isNotEmpty() -> "${selectedSlots.size}/$teamSize selected • ${takenSlots.size}/${match.maxPlayers} filled"
            else -> "Select up to $teamSize slots (${takenSlots.size}/${match.maxPlayers} filled)"
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAFC))
        ) {
            SlotTopBar(
                title = "Choose your match slot",
                subtitle = subtitleText,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                // Single crisp white rounded container with subtle blush border matching screenshot
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(KgWhite)
                        .border(1.2.dp, Color(0xFFF3C6C8), RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(if (teamSize > 1) 12.dp else 10.dp)
                ) {
                    if (limitNotice != null) {
                        Text(
                            text = limitNotice.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KgRedPrimary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    val onSlotTap: (Int) -> Unit = { slot ->
                        if (slot !in takenSlots) {
                            limitNotice = null
                            selectedSlots = when {
                                slot in selectedSlots -> selectedSlots - slot
                                teamSize == 1 -> listOf(slot)
                                selectedSlots.size < teamSize -> (selectedSlots + slot).sorted()
                                else -> {
                                    limitNotice = "You can select up to $teamSize slots per booking."
                                    selectedSlots
                                }
                            }
                        }
                    }

                    if (teamSize == 1) {
                        // SOLO: clean 4-column grid matching screenshot strictly up to maxPlayers
                        allSlots.chunked(4).forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSlots.forEach { slot ->
                                    MatchSlotTile(
                                        slot = slot,
                                        taken = slot in takenSlots,
                                        selected = slot in selectedSlots,
                                        onClick = { onSlotTap(slot) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(4 - rowSlots.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        // DUO (2 per team) or SQUAD (4 per team): TEAM 1, TEAM 2, ...
                        val teams = allSlots.chunked(teamSize)
                        teams.forEachIndexed { teamIndex, teamSlots ->
                            val filledInTeam = teamSlots.count { it in takenSlots }
                            val selectedInTeam = teamSlots.count { it in selectedSlots }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "TEAM ${teamIndex + 1}",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp,
                                        color = if (selectedInTeam > 0) KgRedPrimary else Color(0xFF334155)
                                    )
                                    Text(
                                        text = "$filledInTeam/${teamSlots.size} filled",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF64748B)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(if (teamSize == 2) 10.dp else 7.dp)
                                ) {
                                    teamSlots.forEach { slot ->
                                        MatchSlotTile(
                                            slot = slot,
                                            taken = slot in takenSlots,
                                            selected = slot in selectedSlots,
                                            onClick = { onSlotTap(slot) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(teamSize - teamSlots.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                if (teamIndex < teams.lastIndex) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Fixed Bottom Bar with NEXT button matching screenshot
            Surface(
                color = Color(0xFFFFF5F5),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    val canProceed = selectedSlots.isNotEmpty()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (canProceed) KgRedPrimary else Color(0xFFD8D0D0))
                            .clickable(enabled = canProceed) {
                                val sorted = selectedSlots.sorted()
                                val updated = mutableMapOf<Int, String>()
                                sorted.forEachIndexed { idx, slot ->
                                    updated[slot] = slotIgns[slot]
                                        ?: if (idx == 0) state.currentUser.ign else ""
                                }
                                slotIgns = updated
                                step = 1
                            }
                            .testTag("slot_next_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedSlots.size > 1) "NEXT (${selectedSlots.size})" else "NEXT",
                            fontFamily = OutfitFontFamily,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = if (canProceed) KgWhite else Color(0xFF7B7474)
                        )
                    }
                }
            }
        }
    } else {
        // Step 2: Enter player IGNs for each selected slot (user + friends)
        val sortedSlots = remember(selectedSlots) { selectedSlots.sorted() }
        val totalFee = match.entryFee * sortedSlots.size
        val hasEnoughBalance = state.currentUser.wallet.total >= totalFee
        val allNamesFilled = sortedSlots.all { (slotIgns[it] ?: "").trim().isNotEmpty() }
        val canConfirm = allNamesFilled && hasEnoughBalance

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7FA))
        ) {
            SlotTopBar(
                title = if (sortedSlots.size > 1) "Enter team names" else "Enter player name",
                subtitle = "${match.title.ifBlank { "#${match.matchNumber}" }} • Slot ${sortedSlots.joinToString(", ") { "#$it" }}",
                onBack = { step = 0 }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(sortedSlots, key = { _, slot -> "ign_slot_$slot" }) { idx, slot ->
                    val teamNumber = if (teamSize > 1) ((slot - 1) / teamSize) + 1 else null
                    val roleLabel = if (idx == 0) "You (Player 1)" else "Friend $idx"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(KgWhite)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = roleLabel,
                                fontFamily = OutfitFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = KgTextDark
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFFEE2E2))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (teamNumber != null) "TEAM $teamNumber • #$slot" else "SLOT #$slot",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KgRedPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = slotIgns[slot] ?: "",
                            onValueChange = { newVal ->
                                slotIgns = slotIgns.toMutableMap().apply { put(slot, newVal) }
                            },
                            placeholder = {
                                Text(
                                    text = if (idx == 0) "Your Free Fire In-Game Name" else "Friend's Free Fire In-Game Name",
                                    fontSize = 13.5.sp
                                )
                            },
                            label = { Text("In-Game Name (IGN)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(if (idx == 0) "join_ign_input" else "join_ign_input_$slot"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KgRedPrimary,
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedContainerColor = KgWhite,
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedTextColor = KgTextDark,
                                unfocusedTextColor = KgTextDark,
                                focusedLabelColor = KgRedPrimary,
                                unfocusedLabelColor = KgTextMutedLight,
                                cursorColor = KgRedPrimary
                            )
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(KgWhite)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "PAYMENT SUMMARY",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KgRedPrimary,
                            letterSpacing = 0.6.sp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Wallet Balance", color = KgTextMutedLight, fontSize = 13.5.sp)
                            Text("₹${state.currentUser.wallet.total.toInt()}", color = KgTextDark, fontWeight = FontWeight.ExtraBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "Entry Fee (${sortedSlots.size} slot${if (sortedSlots.size > 1) "s" else ""})",
                                color = KgTextMutedLight,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (totalFee == 0) "FREE" else "₹${match.entryFee} × ${sortedSlots.size} = ₹$totalFee",
                                color = if (totalFee == 0) Color(0xFF16A34A) else KgRedPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (!hasEnoughBalance) {
                            Text(
                                text = "Insufficient balance. Add ₹${(totalFee - state.currentUser.wallet.total).toInt()} more to join.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = KgRedPrimary
                            )
                        }
                    }
                }
            }

            Surface(color = KgWhite, shadowElevation = 10.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (canConfirm) KgRedPrimary else Color(0xFFD8D0D0))
                            .clickable(enabled = canConfirm) {
                                val entries = sortedSlots.map { it to (slotIgns[it] ?: "").trim() }
                                onConfirmJoinSlots(match.id, entries)
                            }
                            .testTag("confirm_join_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (totalFee == 0) "CONFIRM FREE ENTRY" else "PAY ₹$totalFee & JOIN",
                            fontFamily = OutfitFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = if (canConfirm) KgWhite else Color(0xFF7B7474)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotTopBar(
    title: String,
    subtitle: String?,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFAFAFC))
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MatchSlotTile(
    slot: Int,
    taken: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        taken -> Color(0xFFECEEF1)
        selected -> Color(0xFFFFF1F2)
        else -> KgWhite
    }
    val borderColor = when {
        taken -> Color(0xFFD1D5DB)
        selected -> KgRedPrimary
        else -> Color(0xFFDCE2EA)
    }
    val textColor = when {
        taken -> Color(0xFF94A3B8)
        selected -> KgRedPrimary
        else -> Color(0xFF0F172A)
    }
    val checkboxBg = when {
        taken -> Color(0xFF94A3B8)
        selected -> KgRedPrimary
        else -> Color.Transparent
    }
    val checkboxBorder = when {
        taken -> Color(0xFF94A3B8)
        selected -> KgRedPrimary
        else -> Color(0xFF94A3B8)
    }

    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(width = if (selected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(8.dp))
            .clickable(enabled = !taken, onClick = onClick)
            .padding(horizontal = 9.dp)
            .testTag("slot_tile_$slot"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = slot.toString(),
            fontSize = 13.5.sp,
            fontWeight = if (selected || !taken) FontWeight.Bold else FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(checkboxBg)
                .border(1.4.dp, checkboxBorder, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (taken || selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = if (taken) "Filled" else "Selected",
                    tint = KgWhite,
                    modifier = Modifier.size(13.5.dp)
                )
            }
        }
    }
}

private fun teamSizeFor(match: Tournament): Int {
    val label = match.matchTypeLabel
    val mode = match.mode
    return when {
        label.contains("SQUAD", ignoreCase = true) ||
            mode.contains("SQUAD", ignoreCase = true) ||
            mode.contains("4V4", ignoreCase = true) -> 4
        label.contains("DUO", ignoreCase = true) ||
            mode.contains("DUO", ignoreCase = true) ||
            mode.contains("2V2", ignoreCase = true) -> 2
        else -> 1
    }
}
