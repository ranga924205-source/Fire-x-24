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
    var viewingUser by remember { mutableStateOf<User?>(null) }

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
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AdminCoralSoft,
                        border = BorderStroke(1.dp, AdminCoral.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewingUser = u }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = "View user",
                                tint = AdminCoral,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "View",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminCoral
                            )
                        }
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
                    if (com.example.data.AuthAccountStore.isAdminEmail(u.email)) {
                        AdminPillBadge("OWNER ADMIN", AdminCoralSoft, AdminCoral)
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

    viewingUser?.let { target ->
        val displayName = listOf(target.firstName, target.lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { target.username }
        val rankLevel = (target.stats.totalWins / 3) + 1
        val rankName = when {
            rankLevel >= 6 -> "Heroic"
            rankLevel >= 4 -> "Diamond"
            rankLevel >= 3 -> "Gold"
            rankLevel >= 2 -> "Silver"
            else -> "Bronze"
        }
        val totalBalance = target.wallet.deposit + target.wallet.winnings + target.wallet.bonus
        val fmt: (Double) -> String = { String.format(java.util.Locale.US, "%.2f", it) }

        AlertDialog(
            onDismissRequest = { viewingUser = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayName,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary,
                        fontSize = 19.sp
                    )
                    IconButton(onClick = { viewingUser = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = AdminTextMuted
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserDetailRow("Email", target.email.ifBlank { "—" })
                    UserDetailRow("Phone", target.phone.ifBlank { "—" })
                    UserDetailRow("FF UID", "—")
                    UserDetailRow("FF Nickname", target.ign.ifBlank { "—" })
                    UserDetailRow("Rank", "$rankName • Lv $rankLevel")
                    UserDetailRow("Referral", "${target.referralCode.ifBlank { "—" }} (0)")
                    UserDetailCoinRow("Balance", fmt(totalBalance))
                    UserDetailCoinRow("Deposits", fmt(target.wallet.deposit))
                    UserDetailCoinRow("Winnings", fmt(target.wallet.winnings))
                    UserDetailRow("Matches", "${target.stats.matchesPlayed} played • ${target.stats.totalWins} won")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Status: ",
                            fontSize = 13.5.sp,
                            color = AdminTextMuted
                        )
                        Text(
                            text = if (target.isBanned) "Banned" else "Active",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (target.isBanned) AdminRedAccent else AdminGreenAccent
                        )
                    }
                }
            },
            confirmButton = {}
        )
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
private fun UserDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ",
            fontSize = 13.5.sp,
            color = AdminTextMuted
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = AdminTextPrimary
        )
    }
}

@Composable
private fun UserDetailCoinRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ",
            fontSize = 13.5.sp,
            color = AdminTextMuted
        )
        AdminCoinDot(14.dp)
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = AdminTextPrimary
        )
    }
}

@Composable
fun AdminGamesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    AdminGameCategoriesView(state = state, vm = vm)
}

@Composable
fun AdminMatchesView(
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    isOwnerAdmin: Boolean = true
) {
    var showCreate by remember { mutableStateOf(false) }
    var editingMatch by remember { mutableStateOf<Tournament?>(null) }

    if (isOwnerAdmin && (showCreate || editingMatch != null)) {
        AdminCreateMatchView(
            state = state,
            vm = vm,
            editingMatch = editingMatch,
            onDone = {
                showCreate = false
                editingMatch = null
            }
        )
        return
    }

    AdminManageMatchesView(
        state = state,
        vm = vm,
        isOwnerAdmin = isOwnerAdmin,
        onCreateNewMatch = {
            if (isOwnerAdmin) {
                editingMatch = null
                showCreate = true
            }
        },
        onEditMatch = { match ->
            if (isOwnerAdmin) {
                editingMatch = match
                showCreate = false
            }
        }
    )
}

@Composable
fun AdminResultUpdateView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    AdminMatchResultsView(state = state, vm = vm)
}
