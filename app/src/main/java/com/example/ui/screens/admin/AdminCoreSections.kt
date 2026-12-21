package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.*
import com.example.ui.KhelGalliViewModel

@Composable
fun AdminUsersView(state: KhelGalliDataState, vm: KhelGalliViewModel, onlyAdmins: Boolean = false) {
    var query by remember { mutableStateOf("") }
    var editingUser by remember { mutableStateOf<User?>(null) }

    val users = remember(state.allUsers, query, onlyAdmins) {
        state.allUsers.filter { u ->
            (!onlyAdmins || u.isAdmin) &&
                (query.isBlank() || u.username.contains(query, true) || u.email.contains(query, true) || u.ign.contains(query, true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = if (onlyAdmins) "Admin Users" else "Users",
                subtitle = if (onlyAdmins) "${users.size} administrators" else "${users.size} registered players"
            )
        }
        item { AdminSearchInput(query, { query = it }, "Search username, email or IGN...") }

        items(users, key = { it.id }) { u ->
            AdminWhiteCard(topAccentColor = if (u.isBanned) AdminRedAccent else if (u.isAdmin) AdminBlue else AdminMint) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (u.isAdmin) AdminCoralSoft else Color(0xFFEFF6FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(u.username.take(1).uppercase(), fontWeight = FontWeight.ExtraBold, color = if (u.isAdmin) AdminCoral else AdminBlue)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(u.username, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                            if (u.isAdmin) AdminPillBadge("ADMIN", AdminBlue.copy(alpha = 0.22f), AdminBlue)
                            if (u.isBanned) AdminPillBadge("BANNED", AdminRedAccent.copy(alpha = 0.22f), AdminRedAccent)
                        }
                        Text("${u.email} • IGN: ${u.ign}", fontSize = 11.sp, color = AdminTextMuted)
                        Text(
                            "Dep ₹${u.wallet.deposit.toInt()} • Win ₹${u.wallet.winnings.toInt()} • Bonus ₹${u.wallet.bonus.toInt()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AdminTextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { editingUser = u },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AdminBlue.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Text("Edit Wallet", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AdminBlue)
                    }
                    OutlinedButton(
                        onClick = { vm.toggleUserAdmin(u.id) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AdminCardBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Text(if (u.isAdmin) "Remove Admin" else "Make Admin", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                    }
                    if (!u.isAdmin || !onlyAdmins) {
                        Button(
                            onClick = { vm.toggleUserBan(u.id) },
                            enabled = u.id != state.currentUser.id,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (u.isBanned) AdminGreenAccent else AdminRedAccent,
                                disabledContainerColor = AdminCardBgDeep
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 38.dp)
                        ) {
                            Text(if (u.isBanned) "Unban" else "Ban", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    editingUser?.let { target ->
        var dep by remember { mutableStateOf("") }
        var win by remember { mutableStateOf("") }
        var bon by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { editingUser = null },
            containerColor = AdminCardBg,
            title = { Text("Adjust Wallet • ${target.username}", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Use + or - values (e.g. 100 or -50).", fontSize = 11.5.sp, color = AdminTextMuted)
                    OutlinedTextField(dep, { dep = it }, label = { Text("Deposit Delta (₹)") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(win, { win = it }, label = { Text("Winnings Delta (₹)") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(bon, { bon = it }, label = { Text("Bonus Delta (₹)") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.adjustUserWallet(
                            target.id,
                            dep.toDoubleOrNull() ?: 0.0,
                            win.toDoubleOrNull() ?: 0.0,
                            bon.toDoubleOrNull() ?: 0.0
                        )
                        editingUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCoral)
                ) { Text("Apply", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("Cancel", color = AdminTextMuted) } }
        )
    }
}

@Composable
fun AdminGamesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader("Categories", "Manage Free Fire game modes", actionLabel = "+ Add Category", onAction = { showAdd = true })
        }
        items(state.gameModes, key = { it.id }) { mode ->
            AdminWhiteCard(topAccentColor = if (mode.isEnabled) AdminMint else AdminCardBorder) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                        Text("${mode.category} • Art: ${mode.artworkKey.uppercase()}", fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Switch(
                        checked = mode.isEnabled,
                        onCheckedChange = { vm.toggleGameMode(mode.id) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AdminMint)
                    )
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Battle Royale") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = AdminCardBg,
            title = { Text("Add Category / Mode", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Mode Title (e.g. BR TRIO)") }, colors = adminDarkFieldColors(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Battle Royale", "Clash Squad", "Lone Wolf").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.take(6), fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AdminCoral,
                                    selectedLabelColor = Color.White,
                                    containerColor = AdminFieldBg,
                                    labelColor = AdminTextMuted
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val key = when (category) { "Clash Squad" -> "cs"; "Lone Wolf" -> "lw"; else -> "br" }
                    vm.addGameMode(title, category, key)
                    showAdd = false
                }, colors = ButtonDefaults.buttonColors(containerColor = AdminCoral)) { Text("Add", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel", color = AdminTextMuted) } }
        )
    }
}

@Composable
fun AdminMatchesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var showCreate by remember { mutableStateOf(false) }
    var roomEditMatch by remember { mutableStateOf<Tournament?>(null) }

    if (showCreate) {
        AdminCreateMatchView(state = state, vm = vm, onDone = { showCreate = false })
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader("Matches", "${state.tournaments.size} tournaments", actionLabel = "+ New Match", onAction = { showCreate = true })
        }
        items(state.tournaments, key = { it.id }) { m ->
            AdminWhiteCard(topAccentColor = when (m.status) { MatchStatus.ONGOING -> AdminMint; MatchStatus.UPCOMING -> AdminBlue; MatchStatus.COMPLETED -> AdminCoral }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("#${m.matchNumber} ${m.title}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                        Text("${m.mode} • ${m.map} • Entry ₹${m.entryFee} • ${m.displayedPlayersCount}/${m.maxPlayers}", fontSize = 11.sp, color = AdminTextMuted)
                        if (m.roomId.isNotEmpty()) {
                            Text("Room: ${m.roomId} | Pass: ${m.roomPassword}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AdminSkyStrip)
                        }
                    }
                    IconButton(onClick = { vm.deleteMatch(m.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AdminRedAccent, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    MatchStatus.entries.forEach { st ->
                        val active = m.status == st
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) AdminCoral else AdminFieldBg)
                                .border(1.dp, if (active) AdminCoral else AdminCardBorder, RoundedCornerShape(8.dp))
                                .clickable { vm.updateMatchStatus(m.id, st) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(st.label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else AdminTextMuted)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { roomEditMatch = m }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text("Room ID", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AdminSkyStrip)
                    }
                }
            }
        }
    }

    roomEditMatch?.let { m ->
        var rid by remember { mutableStateOf(m.roomId) }
        var rpass by remember { mutableStateOf(m.roomPassword) }
        AlertDialog(
            onDismissRequest = { roomEditMatch = null },
            containerColor = AdminCardBg,
            title = { Text("Room Credentials • #${m.matchNumber}", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(rid, { rid = it }, label = { Text("Room ID") }, colors = adminDarkFieldColors(), singleLine = true)
                    OutlinedTextField(rpass, { rpass = it }, label = { Text("Password") }, colors = adminDarkFieldColors(), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { vm.updateRoomCreds(m.id, rid, rpass); roomEditMatch = null }, colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)) { Text("Save", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { roomEditMatch = null }) { Text("Cancel", color = AdminTextMuted) } }
        )
    }
}

@Composable
fun AdminResultUpdateView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var selectedMatchId by remember { mutableStateOf(state.tournaments.firstOrNull()?.id ?: "") }
    val match = state.tournaments.find { it.id == selectedMatchId } ?: state.tournaments.firstOrNull()
    var rankText by remember { mutableStateOf("1") }
    var username by remember { mutableStateOf("") }
    var ign by remember { mutableStateOf("") }
    var killsText by remember { mutableStateOf("5") }
    var prizeText by remember { mutableStateOf("100") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Results", "Publish winners, kills & auto-credit prizes") }
        item {
            AdminWhiteCard {
                Text("Select Match", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AdminTextMuted)
                Spacer(modifier = Modifier.height(6.dp))
                state.tournaments.forEach { m ->
                    val active = m.id == match?.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) AdminCoralSoft else AdminFieldBg)
                            .border(1.dp, if (active) AdminCoral else AdminCardBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedMatchId = m.id }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#${m.matchNumber} ${m.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                        AdminPillBadge(
                            m.status.label,
                            if (m.status == MatchStatus.COMPLETED) AdminMint.copy(alpha = 0.2f) else AdminBlue.copy(alpha = 0.2f),
                            if (m.status == MatchStatus.COMPLETED) AdminMint else AdminBlue
                        )
                    }
                }
            }
        }
        if (match != null) {
            item {
                AdminWhiteCard {
                    Text("Add Winner Row • #${match.matchNumber}", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(rankText, { rankText = it.filter(Char::isDigit) }, label = { Text("Rank") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(0.6f))
                        OutlinedTextField(username, { username = it }, label = { Text("Username") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1.4f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(ign, { ign = it }, label = { Text("IGN") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1.2f))
                        OutlinedTextField(killsText, { killsText = it.filter(Char::isDigit) }, label = { Text("Kills") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(prizeText, { prizeText = it.filter(Char::isDigit) }, label = { Text("₹ Win") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(0.9f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            vm.addOrUpdateMatchResult(
                                match.id,
                                rankText.toIntOrNull() ?: 1,
                                username,
                                ign,
                                killsText.toIntOrNull() ?: 0,
                                prizeText.toIntOrNull() ?: 0
                            )
                            username = ""; ign = ""
                        },
                        enabled = username.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminCoral),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    ) { Text("Save Result & Credit Prize", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
            items(match.results, key = { "${match.id}_${it.rank}_${it.username}" }) { r ->
                AdminWhiteCard(contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("#${r.rank}  ${r.username} (${r.kills} kills)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdminCoinDot(13.dp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${r.winnings}", fontWeight = FontWeight.ExtraBold, color = AdminMint)
                        }
                    }
                }
            }
        }
    }
}
