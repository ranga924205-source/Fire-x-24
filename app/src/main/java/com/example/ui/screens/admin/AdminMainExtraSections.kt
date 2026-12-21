package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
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
import com.example.model.MatchStatus
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.ui.KhelGalliViewModel

@Composable
fun AdminNoteReviewsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var user by remember { mutableStateOf("") }
    var matchTitle by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Note Reviews", "Review player match notes & evidence claims") }
        item {
            AdminWhiteCard(topAccentColor = AdminAmber) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(user, { user = it }, label = { Text("Username") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(matchTitle, { matchTitle = it }, label = { Text("Match") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(note, { note = it }, label = { Text("Review Note") }, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { vm.addNoteReview(user, matchTitle, note); user = ""; matchTitle = ""; note = "" },
                    enabled = user.isNotBlank() && note.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCoral),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) { Text("Log Review Note", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        items(state.noteReviews, key = { it.id }) { item ->
            val stColor = when (item.status) { "Approved" -> AdminMint; "Rejected" -> AdminRedAccent; else -> AdminAmber }
            AdminWhiteCard(topAccentColor = stColor) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${item.username} • ${item.matchTitle}", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                    AdminPillBadge(item.status.uppercase(), stColor.copy(alpha = 0.2f), stColor)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(item.note, fontSize = 12.sp, color = AdminTextMuted)
                Text(item.timestamp, fontSize = 10.sp, color = AdminTextMuted.copy(alpha = 0.7f))
                if (item.status == "Pending") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.updateNoteReviewStatus(item.id, "Approved") }, colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("Approve", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { vm.updateNoteReviewStatus(item.id, "Rejected") }, colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("Reject", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRefundsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var user by remember { mutableStateOf("") }
    var matchTitle by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Refunds", "Issue & approve entry fee refunds") }
        item {
            AdminWhiteCard(topAccentColor = AdminAmber) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(user, { user = it }, label = { Text("Username") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1.2f))
                    OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("₹ Amt") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.8f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(matchTitle, { matchTitle = it }, label = { Text("Match Title") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(reason, { reason = it }, label = { Text("Reason") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        vm.addRefundRequest(user, matchTitle, amount.toDoubleOrNull() ?: 0.0, reason)
                        user = ""; matchTitle = ""; amount = ""; reason = ""
                    },
                    enabled = user.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCoral),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) { Text("Create Refund Request", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        items(state.refunds, key = { it.id }) { rf ->
            val stColor = when (rf.status) { "Refunded" -> AdminMint; "Rejected" -> AdminRedAccent; else -> AdminAmber }
            AdminWhiteCard(topAccentColor = stColor) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${rf.username} • ₹${rf.amount.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                        Text("${rf.matchTitle} — ${rf.reason}", fontSize = 11.5.sp, color = AdminTextMuted)
                    }
                    AdminPillBadge(rf.status.uppercase(), stColor.copy(alpha = 0.2f), stColor)
                }
                if (rf.status == "Pending") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.processRefund(rf.id, true) }, colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("Refund Wallet", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { vm.processRefund(rf.id, false) }, colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("Reject", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMatchHistoryView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    val completed = remember(state.tournaments) { state.tournaments.filter { it.status == MatchStatus.COMPLETED } }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Match History", "${completed.size} completed tournaments") }
        if (completed.isEmpty()) {
            item {
                AdminWhiteCard {
                    Text("No completed matches yet. Publish results from Results to move matches here.", color = AdminTextMuted, fontSize = 12.5.sp)
                }
            }
        } else {
            items(completed, key = { it.id }) { m ->
                AdminWhiteCard(topAccentColor = AdminMint) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${m.matchNumber} ${m.title}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                            Text("${m.mode} • ${m.map} • ${m.timeLabel}", fontSize = 11.sp, color = AdminTextMuted)
                            Text("Prize Pool ₹${m.prizePool} • ${m.results.size} winners recorded", fontSize = 11.5.sp, color = AdminMint, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = { vm.updateMatchStatus(m.id, MatchStatus.UPCOMING) }) {
                            Text("Reopen", color = AdminSkyStrip, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPaymentMethodsView(
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    title: String,
    filterCategory: String?
) {
    val itemsList = remember(state.paymentMethods, filterCategory) {
        when (filterCategory) {
            "Withdraw" -> state.paymentMethods.filter { it.category in listOf("UPI", "Bank", "Redeem") }
            "Gateway" -> state.paymentMethods.filter { it.category == "Gateway" }
            else -> state.paymentMethods
        }
    }
    var name by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var minAmt by remember { mutableStateOf("50") }
    var cat by remember { mutableStateOf(if (filterCategory == "Gateway") "Gateway" else "UPI") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader(title, "Enable, disable or add payout & gateway options") }
        item {
            AdminWhiteCard(topAccentColor = AdminGreenAccent) {
                OutlinedTextField(name, { name = it }, label = { Text("Method Name") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(details, { details = it }, label = { Text("UPI / Account / Hint") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(minAmt, { minAmt = it.filter(Char::isDigit) }, label = { Text("Min ₹") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("UPI", "Bank", "Redeem", "Gateway").forEach { option ->
                        val active = cat == option
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) AdminCoral else AdminFieldBg)
                                .border(1.dp, if (active) AdminCoral else AdminCardBorder, RoundedCornerShape(8.dp))
                                .clickable { cat = option }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) { Text(option, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else AdminTextMuted) }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { vm.addPaymentMethod(name, cat, details, minAmt.toIntOrNull() ?: 50); name = ""; details = "" },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) { Text("Add Method", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        items(itemsList, key = { it.id }) { pm ->
            AdminWhiteCard(topAccentColor = if (pm.isEnabled) AdminGreenAccent else AdminCardBorder) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(pm.name, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                            AdminPillBadge(pm.category.uppercase(), AdminTeal.copy(alpha = 0.2f), AdminTeal)
                        }
                        Text("${pm.details} • Min ₹${pm.minAmount}", fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Switch(
                        checked = pm.isEnabled,
                        onCheckedChange = { vm.togglePaymentMethod(pm.id) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AdminGreenAccent)
                    )
                    IconButton(onClick = { vm.deletePaymentMethod(pm.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AdminRedAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminFamPayP2PView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var upi by remember(state.adminExtra) { mutableStateOf(state.adminExtra.famPayUpiId) }
    var enabled by remember(state.adminExtra) { mutableStateOf(state.adminExtra.famPayEnabled) }
    var autoVerify by remember(state.adminExtra) { mutableStateOf(state.adminExtra.famPayAutoVerify) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("FamPay P2P", "Configure FamPay UPI receiver & verification") }
        item {
            AdminWhiteCard(topAccentColor = AdminTeal) {
                OutlinedTextField(upi, { upi = it }, label = { Text("FamPay UPI ID") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable FamPay P2P Deposits", color = AdminTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = enabled, onCheckedChange = { enabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AdminTeal))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Auto-Verify UTR Matching", color = AdminTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = autoVerify, onCheckedChange = { autoVerify = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AdminMint))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { vm.updateAdminExtra(state.adminExtra.copy(famPayUpiId = upi.trim(), famPayEnabled = enabled, famPayAutoVerify = autoVerify)) },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminTeal),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                ) { Text("Save FamPay Settings", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun AdminPaymentRequestsView(state: KhelGalliDataState, vm: KhelGalliViewModel, channel: String) {
    val reqs = remember(state.paymentRequests, channel) {
        state.paymentRequests.filter { it.channel.equals(channel, ignoreCase = true) }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("$channel Requests", "Verify UTR references & credit deposit wallets") }
        items(reqs, key = { it.id }) { req ->
            val stColor = when (req.status) { "Approved" -> AdminMint; "Rejected" -> AdminRedAccent; else -> AdminAmber }
            AdminWhiteCard(topAccentColor = stColor) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${req.username} • ₹${req.amount.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                        Text("UTR: ${req.utrOrRef} • ${req.timestamp}", fontSize = 11.5.sp, color = AdminTextMuted)
                    }
                    AdminPillBadge(req.status.uppercase(), stColor.copy(alpha = 0.2f), stColor)
                }
                if (req.status == "Pending") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.updatePaymentRequestStatus(req.id, true) }, colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("Verify & Credit", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { vm.updatePaymentRequestStatus(req.id, false) }, colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("Reject", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRedeemCodesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var code by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("25") }
    var maxUses by remember { mutableStateOf("50") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Redeem Codes", "Create promo & giveaway bonus codes") }
        item {
            AdminWhiteCard(topAccentColor = AdminAmber) {
                OutlinedTextField(code, { code = it.uppercase() }, label = { Text("Promo Code (e.g. BONUS50)") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value, { value = it.filter(Char::isDigit) }, label = { Text("Value ₹") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxUses, { maxUses = it.filter(Char::isDigit) }, label = { Text("Max Uses") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { vm.addRedeemCode(code, value.toIntOrNull() ?: 0, maxUses.toIntOrNull() ?: 10); code = "" },
                    enabled = code.isNotBlank() && (value.toIntOrNull() ?: 0) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminAmber),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                ) { Text("Generate Code", color = Color.White, fontWeight = FontWeight.ExtraBold) }
            }
        }
        items(state.redeemCodes, key = { it.id }) { rc ->
            AdminWhiteCard(topAccentColor = if (rc.isActive) AdminAmber else AdminCardBorder) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${rc.code} • ₹${rc.value}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                        Text("Used ${rc.usedCount} / ${rc.maxUses}", fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Switch(checked = rc.isActive, onCheckedChange = { vm.toggleRedeemCode(rc.id) }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AdminAmber))
                    IconButton(onClick = { vm.deleteRedeemCode(rc.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AdminRedAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAllTransactionsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var filter by remember { mutableStateOf<TransactionType?>(null) }
    val filtered = remember(state.transactions, filter) {
        if (filter == null) state.transactions else state.transactions.filter { it.type == filter }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { AdminSectionHeader("Transactions", "${filtered.size} ledger entries") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(null to "All", TransactionType.DEPOSIT to "Deposit", TransactionType.WITHDRAW to "Withdraw", TransactionType.WIN to "Wins", TransactionType.REFUND to "Refund").forEach { (type, lbl) ->
                    val active = filter == type
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) AdminCoral else AdminCardBg)
                            .border(1.dp, if (active) AdminCoral else AdminCardBorder, RoundedCornerShape(50))
                            .clickable { filter = type }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) { Text(lbl, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else AdminTextMuted) }
                }
            }
        }
        items(filtered, key = { it.id }) { tx ->
            val stColor = when (tx.status) { TransactionStatus.COMPLETED -> AdminMint; TransactionStatus.PENDING -> AdminAmber; TransactionStatus.FAILED -> AdminRedAccent }
            AdminWhiteCard(topAccentColor = stColor) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.title, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                        Text("${tx.type.label} • ${tx.subtitle} • ${tx.timestampLabel}", fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("₹${tx.amount.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp, color = AdminTextPrimary)
                        AdminPillBadge(tx.status.label.uppercase(), stColor.copy(alpha = 0.2f), stColor)
                    }
                }
                if (tx.status == TransactionStatus.PENDING) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.updateTransactionStatus(tx.id, TransactionStatus.COMPLETED) }, colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent), modifier = Modifier.weight(1f).heightIn(min = 38.dp)) {
                            Text("Approve", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { vm.updateTransactionStatus(tx.id, TransactionStatus.FAILED) }, colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent), modifier = Modifier.weight(1f).heightIn(min = 38.dp)) {
                            Text("Reject", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
