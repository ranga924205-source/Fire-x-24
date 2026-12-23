package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.NotificationType
import com.example.model.SupportTicket
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminHomeBannersView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    AdminSlidersView(state = state, vm = vm)
}

@Composable
fun AdminOrdersView(state: KhelGalliDataState, vm: KhelGalliViewModel, isWithdrawals: Boolean) {
    var filter by remember { mutableStateOf<TransactionStatus?>(null) }
    var historyUserId by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current

    val targetType = if (isWithdrawals) TransactionType.WITHDRAW else TransactionType.DEPOSIT
    val list = remember(state.transactions, filter, targetType) {
        state.transactions.filter { it.type == targetType && (filter == null || it.status == filter) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = if (isWithdrawals) "Withdrawals" else "Money Orders",
                subtitle = if (isWithdrawals) "Approve or reject (auto-refunds wallet) & inspect player history" else "Approve pending deposits or mark failed"
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(null to "All", TransactionStatus.PENDING to "Pending", TransactionStatus.COMPLETED to "Approved", TransactionStatus.FAILED to "Rejected").forEach { (st, lbl) ->
                    val active = filter == st
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) AdminCoral else AdminCardBg)
                            .border(1.dp, if (active) AdminCoral else AdminCardBorder, RoundedCornerShape(50))
                            .clickable { filter = st }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else AdminTextMuted)
                    }
                }
            }
        }
        items(list, key = { it.id }) { tx ->
            val stColor = when (tx.status) {
                TransactionStatus.COMPLETED -> AdminGreenAccent
                TransactionStatus.PENDING -> AdminAmber
                TransactionStatus.FAILED -> AdminRedAccent
            }
            val player = state.allUsers.find { it.id == tx.userId }
            val displayName = player?.username ?: tx.title.ifBlank { "Player" }
            val accountHolder = listOfNotNull(
                player?.firstName?.takeIf { it.isNotBlank() },
                player?.lastName?.takeIf { it.isNotBlank() }
            ).joinToString(" ").ifBlank { player?.username ?: displayName }

            // Extract clean UPI / account string from subtitle
            val upiValue = tx.subtitle
                .substringAfter("UPI:", tx.subtitle)
                .substringAfter("•", tx.subtitle)
                .trim()
                .ifBlank { tx.subtitle }

            val statusLabel = when (tx.status) {
                TransactionStatus.COMPLETED -> "approved"
                TransactionStatus.PENDING -> "pending"
                TransactionStatus.FAILED -> "rejected"
            }

            AdminWhiteCard(topAccentColor = stColor) {
                if (isWithdrawals) {
                    // Row 1: Username — [Coin] Amount   [View History]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$displayName —",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            color = AdminTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdminCoinDot(18.dp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${tx.amount.toInt()}",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = AdminTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        OutlinedButton(
                            onClick = { historyUserId = tx.userId },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, KgRedPrimary.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = AdminCoralSoft),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.heightIn(min = 32.dp)
                        ) {
                            Text(
                                text = "View History",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = KgRedPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 2: UPI / Account + Copy Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = upiValue,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AdminTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AdminFieldBg)
                                .border(1.dp, AdminCardBorderStrong, RoundedCornerShape(8.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(upiValue))
                                    vm.showToast("Copied: $upiValue")
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy UPI or account",
                                tint = AdminTextPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Copy",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminTextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    // Row 3: Account holder & Meta info
                    Text(
                        text = "Account holder: $accountHolder",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = AdminTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "UPI / Bank • $statusLabel • ${tx.timestampLabel}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = stColor
                    )

                    if (tx.status == TransactionStatus.PENDING) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.updateTransactionStatus(tx.id, TransactionStatus.COMPLETED) },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Text("Approve", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            }
                            Button(
                                onClick = { vm.updateTransactionStatus(tx.id, TransactionStatus.FAILED) },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Text("Reject + Refund", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                            Text("${tx.subtitle} • ${tx.timestampLabel}", fontSize = 11.sp, color = AdminTextMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AdminCoinDot(13.dp)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${tx.amount.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = AdminTextPrimary)
                            }
                            AdminPillBadge(tx.status.label.uppercase(), stColor.copy(alpha = 0.2f), stColor)
                        }
                    }
                    if (tx.status == TransactionStatus.PENDING) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.updateTransactionStatus(tx.id, TransactionStatus.COMPLETED) },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                            ) {
                                Text("Approve", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { vm.updateTransactionStatus(tx.id, TransactionStatus.FAILED) },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                            ) {
                                Text("Mark Failed", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Player Full Transaction History Dialog
    historyUserId?.let { targetUid ->
        val player = state.allUsers.find { it.id == targetUid }
        val playerTxs = remember(state.transactions, targetUid) {
            state.transactions.filter { it.userId == targetUid }
        }
        AlertDialog(
            onDismissRequest = { historyUserId = null },
            containerColor = AdminCardBg,
            title = {
                Column {
                    Text(
                        text = "${player?.username ?: "Player"} • Transactions",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = AdminTextPrimary
                    )
                    if (player != null) {
                        Text(
                            text = "Wallet: Dep ₹${player.wallet.deposit.toInt()} • Win ₹${player.wallet.winnings.toInt()} • Bonus ₹${player.wallet.bonus.toInt()}",
                            fontSize = 11.sp,
                            color = AdminTextMuted
                        )
                    }
                }
            },
            text = {
                if (playerTxs.isEmpty()) {
                    Text("No transactions recorded for this player.", fontSize = 13.sp, color = AdminTextMuted)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(playerTxs, key = { "hist_${it.id}" }) { h ->
                            val isDebit = h.type == TransactionType.WITHDRAW || h.type == TransactionType.ENTRY
                            val hColor = when (h.status) {
                                TransactionStatus.COMPLETED -> if (isDebit) AdminRedAccent else AdminGreenAccent
                                TransactionStatus.PENDING -> AdminAmber
                                TransactionStatus.FAILED -> Color(0xFF64748B)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(h.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                                    Text(h.subtitle, fontSize = 10.5.sp, color = AdminTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${h.type.name} • ${h.status.label} • ${h.timestampLabel}", fontSize = 10.sp, color = AdminTextMuted)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${if (isDebit) "-" else "+"}₹${h.amount.toInt()}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = hColor
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { historyUserId = null },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) {
                    Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun AdminLeaderboardManageView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var username by remember { mutableStateOf("") }
    var ign by remember { mutableStateOf("") }
    var winnings by remember { mutableStateOf("") }
    var kills by remember { mutableStateOf("") }
    var wins by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Leaderboard", "Add or update ranked players live") }
        item {
            AdminWhiteCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(username, { username = it }, label = { Text("Username") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(ign, { ign = it }, label = { Text("IGN") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(winnings, { winnings = it.filter(Char::isDigit) }, label = { Text("Winnings") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(kills, { kills = it.filter(Char::isDigit) }, label = { Text("Kills") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(wins, { wins = it.filter(Char::isDigit) }, label = { Text("Wins") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        vm.addOrUpdateLeaderboard(username, ign, winnings.toIntOrNull() ?: 0, kills.toIntOrNull() ?: 0, wins.toIntOrNull() ?: 0)
                        username = ""; ign = ""; winnings = ""; kills = ""; wins = ""
                    },
                    enabled = username.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCoral),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                ) { Text("Save Player Rank", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        items(state.leaderboard, key = { it.id }) { e ->
            AdminWhiteCard(contentPadding = PaddingValues(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${e.username} (${e.ign})", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = AdminTextPrimary)
                        Text("${e.totalWins} wins • ${e.totalKills} kills", fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AdminCoinDot(13.dp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("${e.totalWinnings}", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary)
                        IconButton(onClick = { vm.deleteLeaderboardEntry(e.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AdminRedAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNotificationsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Send Notification", "Broadcast alerts to all players") }
        item {
            AdminWhiteCard {
                OutlinedTextField(title, { title = it }, label = { Text("Notification Title") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(message, { message = it }, label = { Text("Message Body") }, colors = adminDarkFieldColors(), minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { vm.sendNotification(title, message, NotificationType.TOURNAMENT); title = ""; message = "" },
                    enabled = title.isNotBlank() && message.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCoral),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                ) { Text("Send Broadcast", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        items(state.notifications, key = { it.id }) { n ->
            AdminWhiteCard {
                Text(n.title, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                Text(n.message, fontSize = 11.5.sp, color = AdminTextMuted)
                Text(n.timestampLabel, fontSize = 10.sp, color = AdminSkyStrip)
            }
        }
    }
}

@Composable
fun AdminSupportView(
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    headingOverride: String = "Support"
) {
    var wa by remember(state.appConfig) { mutableStateOf(state.appConfig.supportWhatsapp) }
    var tg by remember(state.appConfig) { mutableStateOf(state.appConfig.supportTelegram) }
    var email by remember(state.appConfig) { mutableStateOf(state.appConfig.supportEmail) }
    var replyingTicket by remember { mutableStateOf<SupportTicket?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = headingOverride,
                subtitle = if (headingOverride == "Support") "Support contacts & open player tickets" else "Review & reply to player support chat logs"
            )
        }
        if (headingOverride == "Support") {
            item {
                AdminWhiteCard {
                    OutlinedTextField(wa, { wa = it }, label = { Text("WhatsApp Support") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(tg, { tg = it }, label = { Text("Telegram Handle") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(email, { email = it }, label = { Text("Support Email") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { vm.updateAppConfig(state.appConfig.copy(supportWhatsapp = wa, supportTelegram = tg, supportEmail = email)) },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminMint),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    ) { Text("Save Support Contacts", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
        items(state.supportTickets, key = { it.id }) { t ->
            AdminWhiteCard(topAccentColor = if (t.isResolved) AdminMint else AdminAmber) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${t.username} • ${t.subject}", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                    AdminPillBadge(
                        if (t.isResolved) "RESOLVED" else "OPEN",
                        if (t.isResolved) AdminMint.copy(alpha = 0.2f) else AdminAmber.copy(alpha = 0.2f),
                        if (t.isResolved) AdminMint else AdminAmber
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(t.message, fontSize = 11.5.sp, color = AdminTextMuted)
                if (t.reply.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Reply: ${t.reply}", fontSize = 11.sp, color = AdminSkyStrip, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(onClick = { replyingTicket = t }, contentPadding = PaddingValues(0.dp)) {
                    Text("Reply / Resolve", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = AdminCoral)
                }
            }
        }
    }

    replyingTicket?.let { tk ->
        var replyText by remember { mutableStateOf(tk.reply) }
        AlertDialog(
            onDismissRequest = { replyingTicket = null },
            containerColor = AdminCardBg,
            title = { Text("Reply to ${tk.username}", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = { OutlinedTextField(replyText, { replyText = it }, label = { Text("Admin Reply") }, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                Button(onClick = { vm.replySupportTicket(tk.id, replyText, true); replyingTicket = null }, colors = ButtonDefaults.buttonColors(containerColor = AdminCoral)) {
                    Text("Send & Resolve", color = Color.White)
                }
            },
            dismissButton = { TextButton(onClick = { replyingTicket = null }) { Text("Cancel", color = AdminTextMuted) } }
        )
    }
}
