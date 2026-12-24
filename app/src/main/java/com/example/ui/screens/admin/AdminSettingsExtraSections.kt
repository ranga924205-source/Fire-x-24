package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminEarnTasksView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var title by remember { mutableStateOf("") }
    var reward by remember { mutableStateOf("10") }
    var desc by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Earn Tasks", "Reward players for daily actions & follows") }
        item {
            AdminWhiteCard(topAccentColor = AdminPink) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Task Title") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(reward, { reward = it.filter(Char::isDigit) }, label = { Text("₹ Bonus") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(desc, { desc = it }, label = { Text("Short description") }, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { vm.addEarnTask(title, reward.toIntOrNull() ?: 0, desc); title = ""; desc = "" }, enabled = title.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = AdminPink), modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                    Text("Add Earn Task", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(state.earnTasks, key = { it.id }) { task ->
            AdminWhiteCard(topAccentColor = if (task.isActive) AdminPink else AdminCardBorder) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${task.title} • ₹${task.reward}", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                        Text(task.description, fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Switch(checked = task.isActive, onCheckedChange = { vm.toggleEarnTask(task.id) }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AdminPink))
                    IconButton(onClick = { vm.deleteEarnTask(task.id) }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AdminRedAccent, modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }
}

@Composable
fun AdminDepositSettingsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    AdminAppSettingsView(state = state, vm = vm)
}

@Composable
fun AdminReferralConfigView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var flatBonus by remember(state.appConfig) { mutableStateOf(state.appConfig.referralBonus.toString()) }
    var pct by remember(state.adminExtra) { mutableStateOf(state.adminExtra.referralPercent.toString()) }
    var minDep by remember(state.adminExtra) { mutableStateOf(state.adminExtra.referralMinDeposit.toString()) }
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Referral Config", "Manage invite rewards & commission rules") }
        item {
            AdminWhiteCard(topAccentColor = AdminMint) {
                OutlinedTextField(flatBonus, { flatBonus = it.filter(Char::isDigit) }, label = { Text("Instant Referral Bonus ₹") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(pct, { pct = it.filter(Char::isDigit) }, label = { Text("Commission %") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(minDep, { minDep = it.filter(Char::isDigit) }, label = { Text("Min Deposit ₹") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {
                    vm.updateAppConfig(state.appConfig.copy(referralBonus = flatBonus.toIntOrNull() ?: 25))
                    vm.updateAdminExtra(state.adminExtra.copy(referralPercent = pct.toIntOrNull() ?: 5, referralMinDeposit = minDep.toIntOrNull() ?: 50))
                }, colors = ButtonDefaults.buttonColors(containerColor = AdminMint), modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) {
                    Text("Save Referral Rules", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminFinanceReportView(state: KhelGalliDataState) {
    val totalDeposits = state.transactions.filter { it.type == TransactionType.DEPOSIT && it.status == TransactionStatus.COMPLETED }.sumOf { it.amount }.toInt()
    val totalWithdraws = state.transactions.filter { it.type == TransactionType.WITHDRAW && it.status == TransactionStatus.COMPLETED }.sumOf { it.amount }.toInt()
    val totalRefunds = state.transactions.filter { it.type == TransactionType.REFUND }.sumOf { it.amount }.toInt()
    val net = totalDeposits - totalWithdraws - totalRefunds
    val totalPool = state.tournaments.sumOf { it.prizePool }

    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Finance Report", "Live revenue, payouts & net platform balance") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminColorStatTile("Total Deposits", "$totalDeposits", "Completed", true, Icons.Rounded.ArrowDownward, AdminMint, modifier = Modifier.weight(1f))
                AdminColorStatTile("Total Payouts", "$totalWithdraws", "Approved", true, Icons.Rounded.ArrowUpward, AdminRedAccent, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminColorStatTile("Refunds Issued", "$totalRefunds", "Reversed", true, Icons.Rounded.Replay, AdminAmber, modifier = Modifier.weight(1f))
                AdminColorStatTile("Net Position", "$net", "Inflow - Outflow", true, Icons.Rounded.AccountBalance, if (net >= 0) AdminBlue else AdminRedAccent, modifier = Modifier.weight(1f))
            }
        }
        item {
            AdminWhiteCard(topAccentColor = AdminBlue) {
                Text("Match Pool Exposure", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Total committed prize pool across ${state.tournaments.size} matches: ₹$totalPool", fontSize = 12.5.sp, color = AdminTextMuted)
            }
        }
    }
}

@Composable
fun AdminChangePasswordView(vm: KhelGalliViewModel) {
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Change Password", "Update your administrator access password") }
        item {
            AdminWhiteCard(topAccentColor = AdminCoral) {
                OutlinedTextField(oldPass, { oldPass = it }, label = { Text("Current Password") }, visualTransformation = PasswordVisualTransformation(), colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(newPass, { newPass = it }, label = { Text("New Password") }, visualTransformation = PasswordVisualTransformation(), colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(confirmPass, { confirmPass = it }, label = { Text("Confirm New Password") }, visualTransformation = PasswordVisualTransformation(), colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (newPass != confirmPass) vm.showToast("Passwords do not match")
                        else { vm.changeAdminPassword(oldPass, newPass); oldPass = ""; newPass = ""; confirmPass = "" }
                    },
                    enabled = oldPass.isNotBlank() && newPass.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCoral),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                ) { Text("Update Password", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun AdminStaffView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    AdminStaffManagementView(state = state, vm = vm)
}

@Composable
fun AdminDisputesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Play 1v1 Disputes", "Review match evidence & declare winners") }
        items(state.disputes, key = { it.id }) { dp ->
            val stColor = if (dp.status == "Resolved") AdminMint else AdminRedAccent
            AdminWhiteCard(topAccentColor = stColor) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(dp.matchTitle, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                    AdminPillBadge(dp.status.uppercase(), stColor.copy(alpha = 0.2f), stColor)
                }
                Text("${dp.playerA}  vs  ${dp.playerB}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = AdminAmber)
                Text(dp.issue, fontSize = 11.5.sp, color = AdminTextMuted)
                if (dp.status == "Open") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.resolveDispute(dp.id, dp.playerA) }, colors = ButtonDefaults.buttonColors(containerColor = AdminBlue), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("${dp.playerA} Wins", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { vm.resolveDispute(dp.id, dp.playerB) }, colors = ButtonDefaults.buttonColors(containerColor = AdminCoral), modifier = Modifier.weight(1f).heightIn(min = 40.dp)) {
                            Text("${dp.playerB} Wins", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text("Winner: ${dp.winner}", fontSize = 11.5.sp, color = AdminMint, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminOperationsDigestView(state: KhelGalliDataState, onNavigate: (String) -> Unit) {
    val pendingW = state.transactions.count { it.type == TransactionType.WITHDRAW && it.status == TransactionStatus.PENDING }
    val pendingNotes = state.noteReviews.count { it.status == "Pending" }
    val pendingRefunds = state.refunds.count { it.status == "Pending" }
    val openDisputes = state.disputes.count { it.status == "Open" }
    val missingRoom = state.tournaments.count {
        it.roomId.isBlank() && (it.status == com.example.model.MatchStatus.UPCOMING || it.status == com.example.model.MatchStatus.ONGOING)
    }

    val tasks = listOf(
        Triple("Pending Withdrawals", "$pendingW payout requests awaiting review", "Withdrawals"),
        Triple("Pending Note Reviews", "$pendingNotes match notes need verification", "Note Reviews"),
        Triple("Refund Queue", "$pendingRefunds refund requests open", "Refunds"),
        Triple("1v1 Disputes", "$openDisputes unresolved match disputes", "Play 1v1 Disputes"),
        Triple("Missing Room IDs", "$missingRoom active matches need Room ID & Password", "Matches")
    )

    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("AI Admin Assistant", "Automated operations summary & quick actions") }
        items(tasks) { (title, desc, route) ->
            AdminWhiteCard(topAccentColor = AdminPurple) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                        Text(desc, fontSize = 11.5.sp, color = AdminTextMuted)
                    }
                    Button(onClick = { onNavigate(route) }, colors = ButtonDefaults.buttonColors(containerColor = AdminCoral), shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("Open", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStaffActivityView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    AdminStaffActivityScreen(state = state, vm = vm)
}

@Composable
fun AdminStaffWithdrawalsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    val clipboard = LocalClipboardManager.current
    var historyStaffName by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader("Staff Withdrawals", "Review payouts, copy UPI & view staff payout history")
        }
        items(state.staffWithdrawals, key = { it.id }) { sw ->
            val stColor = when (sw.status) {
                "Approved" -> AdminGreenAccent
                "Rejected" -> AdminRedAccent
                else -> AdminAmber
            }
            val statusLower = sw.status.lowercase()

            AdminWhiteCard(topAccentColor = stColor) {
                // Row 1: Staff Name — [GoldCoin] Amount   [View History]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${sw.staffName} —",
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
                            text = "${sw.amount}",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = AdminTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    OutlinedButton(
                        onClick = { historyStaffName = sw.staffName },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, KgRedPrimary.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = AdminCoralSoft),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .testTag("staff_withdraw_history_${sw.id}")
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
                        text = sw.upiId,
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
                                clipboard.setText(AnnotatedString(sw.upiId))
                                vm.showToast("Copied: ${sw.upiId}")
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy staff UPI",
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
                    text = "Account holder: ${sw.staffName}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = AdminTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Staff Payout • $statusLower • ${sw.timestamp}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = stColor
                )

                if (sw.status == "Pending") {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.processStaffWithdrawal(sw.id, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Approve", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Button(
                            onClick = { vm.processStaffWithdrawal(sw.id, false) },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text("Reject + Refund", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    historyStaffName?.let { targetName ->
        val staffMember = state.staffMembers.find { it.name.equals(targetName, ignoreCase = true) }
        val staffHistory = remember(state.staffWithdrawals, targetName) {
            state.staffWithdrawals.filter { it.staffName.equals(targetName, ignoreCase = true) }
        }
        val approvedSum = staffHistory.filter { it.status == "Approved" }.sumOf { it.amount }
        AlertDialog(
            onDismissRequest = { historyStaffName = null },
            containerColor = AdminCardBg,
            title = {
                Column {
                    Text(
                        text = "$targetName • Payout History",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = AdminTextPrimary
                    )
                    Text(
                        text = "Approved: ₹$approvedSum • Commission Earned: ₹${staffMember?.totalEarned ?: 0}",
                        fontSize = 11.sp,
                        color = AdminTextMuted
                    )
                }
            },
            text = {
                if (staffHistory.isEmpty()) {
                    Text("No payout history found for this staff member.", fontSize = 13.sp, color = AdminTextMuted)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(staffHistory, key = { "sw_hist_${it.id}" }) { h ->
                            val hColor = when (h.status) {
                                "Approved" -> AdminGreenAccent
                                "Rejected" -> AdminRedAccent
                                else -> AdminAmber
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
                                    Text(h.upiId, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                                    Text("${h.status} • ${h.timestamp}", fontSize = 10.5.sp, color = hColor, fontWeight = FontWeight.SemiBold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AdminCoinDot(14.dp)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${h.amount}",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = AdminTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { historyStaffName = null },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) {
                    Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun AdminStaffCommissionsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Staff Commissions", "Adjust commission % per team member") }
        items(state.staffMembers, key = { it.id }) { st ->
            var rateText by remember(st.commissionRate) { mutableStateOf(st.commissionRate.toString()) }
            AdminWhiteCard(topAccentColor = AdminAmber) {
                Text("${st.name} (${st.role})", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                Text("Total earned: ₹${st.totalEarned}", fontSize = 11.5.sp, color = AdminMint)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(rateText, { rateText = it.filter(Char::isDigit) }, label = { Text("Rate %") }, colors = adminDarkFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    Button(onClick = { vm.updateStaffCommission(st.id, rateText.toIntOrNull() ?: st.commissionRate) }, colors = ButtonDefaults.buttonColors(containerColor = AdminAmber), modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Update", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPlayerBadgesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var user by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Player Badges", "Award verified & MVP profile badges") }
        item {
            AdminWhiteCard(topAccentColor = AdminAmber) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(user, { user = it }, label = { Text("Username") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(badge, { badge = it }, label = { Text("Badge Title") }, colors = adminDarkFieldColors(), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { vm.addPlayerBadge(user, badge, 0xFFF59E0B); user = ""; badge = "" }, enabled = user.isNotBlank() && badge.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = AdminAmber), modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                    Text("Assign Badge", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        items(state.playerBadges, key = { it.id }) { pb ->
            AdminWhiteCard(topAccentColor = Color(pb.colorHex)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(pb.colorHex))
                        Column {
                            Text(pb.username, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                            Text(pb.badgeTitle, fontSize = 11.5.sp, color = Color(pb.colorHex), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    IconButton(onClick = { vm.deletePlayerBadge(pb.id) }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = AdminRedAccent, modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }
}

@Composable
fun AdminAndroidNotificationsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var roomAlerts by remember(state.adminExtra) { mutableStateOf(state.adminExtra.pushRoomAlertsEnabled) }
    var resultAlerts by remember(state.adminExtra) { mutableStateOf(state.adminExtra.pushResultAlertsEnabled) }
    var offerAlerts by remember(state.adminExtra) { mutableStateOf(state.adminExtra.pushOfferAlertsEnabled) }
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Android Notifications", "Toggle push notification channels") }
        item {
            AdminWhiteCard(topAccentColor = Color(0xFF65A30D)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Room ID & Password Alerts", color = AdminTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = roomAlerts, onCheckedChange = { roomAlerts = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF65A30D)))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Match Result Alerts", color = AdminTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = resultAlerts, onCheckedChange = { resultAlerts = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF65A30D)))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Promo & Bonus Offers", color = AdminTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = offerAlerts, onCheckedChange = { offerAlerts = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF65A30D)))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = { vm.updateAdminExtra(state.adminExtra.copy(pushRoomAlertsEnabled = roomAlerts, pushResultAlertsEnabled = resultAlerts, pushOfferAlertsEnabled = offerAlerts)) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF65A30D)), modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) {
                    Text("Save Alert Channels", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun AdminRoomAlertView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(AdminBackgroundBrush), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { AdminSectionHeader("Room Alert Broadcast", "One-tap send Room ID & Pass to joined players only") }
        items(state.tournaments, key = { it.id }) { m ->
            AdminWhiteCard(topAccentColor = AdminCoral) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("#${m.matchNumber} ${m.title}", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = AdminTextPrimary)
                        val meta = if (m.roomId.isNotBlank()) "Room: ${m.roomId} | Pass: ${m.roomPassword}" else "Starts: ${m.timeLabel}"
                        Text("$meta • ${m.playersCount} joined", fontSize = 11.sp, color = AdminTextMuted)
                    }
                    Button(onClick = { vm.broadcastRoomAlert(m) }, colors = ButtonDefaults.buttonColors(containerColor = AdminCoral), shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Send", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
