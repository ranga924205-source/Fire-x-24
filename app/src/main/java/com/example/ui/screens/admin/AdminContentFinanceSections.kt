package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.NotificationType
import com.example.model.SupportTicket
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.ui.KhelGalliViewModel

@Composable
fun AdminHomeBannersView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var title by remember { mutableStateOf("") }
    var highlight by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("LIVE") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Sliders", "Live hero carousel slides on Home screen") }
        item {
            AdminWhiteCard {
                OutlinedTextField(title, { title = it }, label = { Text("Top Title (e.g. PLAY & WIN)") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(highlight, { highlight = it }, label = { Text("Bold Highlight") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(subtitle, { subtitle = it }, label = { Text("Subtitle") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(badge, { badge = it }, label = { Text("Badge") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(0.6f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { vm.addHomeBanner(title, highlight, subtitle, badge); title = ""; highlight = ""; subtitle = "" },
                    enabled = highlight.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCoral),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                ) { Text("Add Slider Banner", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        items(state.banners, key = { it.id }) { b ->
            AdminWhiteCard(topAccentColor = if (b.isActive) AdminBlue else AdminCardBorder) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${b.title} ${b.highlight}", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                        Text(b.subtitle, fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Switch(
                        checked = b.isActive,
                        onCheckedChange = { vm.toggleHomeBanner(b.id) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AdminBlue)
                    )
                    IconButton(onClick = { vm.deleteHomeBanner(b.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AdminRedAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminOrdersView(state: KhelGalliDataState, vm: KhelGalliViewModel, isWithdrawals: Boolean) {
    var filter by remember { mutableStateOf<TransactionStatus?>(null) }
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
                subtitle = if (isWithdrawals) "Approve or reject (auto-refunds wallet)" else "Approve pending deposits or mark failed"
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(null to "All", TransactionStatus.COMPLETED to "Success", TransactionStatus.PENDING to "Pending", TransactionStatus.FAILED to "Failed").forEach { (st, lbl) ->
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
            AdminWhiteCard(topAccentColor = stColor) {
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
                            Text(if (isWithdrawals) "Reject & Refund" else "Mark Failed", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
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
