package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.MatchStatus
import com.example.model.StaffMember
import com.example.model.Tournament
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedDeep
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily
import java.util.Locale

private enum class StaffDetailTab(val label: String, val icon: ImageVector) {
    MATCHES("Matches", Icons.Rounded.EmojiEvents),
    FINANCE("Finance", Icons.AutoMirrored.Rounded.TrendingUp),
    TRANSACTIONS("Transactions", Icons.Rounded.History)
}

@Composable
fun AdminStaffActivityScreen(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var selectedStaffId by remember { mutableStateOf<String?>(null) }
    val selectedStaff = remember(state.staffMembers, selectedStaffId) {
        selectedStaffId?.let { id -> state.staffMembers.find { it.id == id } }
    }

    if (selectedStaff != null) {
        StaffActivityDetailScreen(
            staff = selectedStaff,
            state = state,
            vm = vm,
            onBack = { selectedStaffId = null }
        )
    } else {
        StaffActivityListScreen(
            staffMembers = state.staffMembers,
            onSelectStaff = { selectedStaffId = it.id }
        )
    }
}

@Composable
private fun StaffActivityListScreen(
    staffMembers: List<StaffMember>,
    onSelectStaff: (StaffMember) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Staff Activity",
                fontFamily = OutfitFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminTextPrimary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (staffMembers.isEmpty()) {
            item {
                AdminWhiteCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ManageAccounts,
                            contentDescription = null,
                            tint = AdminTextMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No staff members yet",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AdminTextMuted
                        )
                    }
                }
            }
        } else {
            items(staffMembers, key = { it.id }) { staff ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, AdminCardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectStaff(staff) }
                        .testTag("staff_activity_card_${staff.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = staff.name,
                                fontFamily = OutfitFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = staff.id,
                                fontSize = 11.5.sp,
                                color = AdminTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open staff activity",
                            tint = KgRedPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffActivityDetailScreen(
    staff: StaffMember,
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf(StaffDetailTab.MATCHES) }
    var walletDialogMode by remember { mutableStateOf<String?>(null) } // "add" or "due"
    var showRateDialog by remember { mutableStateOf(false) }

    val relevantMatches = remember(state.tournaments, staff.allowedCategories) {
        if (staff.allowedCategories.isEmpty()) {
            state.tournaments
        } else {
            state.tournaments.filter { m ->
                staff.allowedCategories.any { cat ->
                    m.section.equals(cat, ignoreCase = true) || m.mode.equals(cat, ignoreCase = true)
                }
            }
        }
    }
    val ongoingMatches = remember(relevantMatches) {
        relevantMatches.filter { it.status == MatchStatus.ONGOING }
    }
    val completedMatches = remember(relevantMatches) {
        relevantMatches.filter { it.status == MatchStatus.COMPLETED }
    }
    val staffTxs = remember(state.staffWalletTxs, staff.id) {
        state.staffWalletTxs.filter { it.staffId == staff.id }
    }
    val staffWithdrawals = remember(state.staffWithdrawals, staff.name) {
        state.staffWithdrawals.filter { it.staffName.equals(staff.name, ignoreCase = true) }
    }
    val staffLogs = remember(state.staffActivities, staff.name) {
        state.staffActivities.filter { it.staffName.equals(staff.name, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Back arrow + Staff Name Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("staff_activity_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = AdminTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = staff.name,
                        fontFamily = OutfitFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = staff.email.ifBlank { staff.role },
                        fontSize = 11.5.sp,
                        color = AdminTextMuted
                    )
                }
            }
        }

        // Crimson Gradient Staff Wallet Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFEF4444), KgRedPrimary, KgRedDeep)
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Staff Wallet",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            Text(
                                text = "₹ ${formatMoney2(staff.walletBalance)}",
                                fontFamily = OutfitFontFamily,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Earned:",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                                AdminCoinDot(13.dp)
                                Text(
                                    text = formatMoney2(staff.totalEarned.toDouble()),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Withdrawn:",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                                AdminCoinDot(13.dp)
                                Text(
                                    text = formatMoney2(staff.totalWithdrawn),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // + Add Money and - Due Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1A0708).copy(alpha = 0.78f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { walletDialogMode = "add" }
                                .testTag("staff_add_money_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "+ Add Money",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1A0708).copy(alpha = 0.78f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { walletDialogMode = "due" }
                                .testTag("staff_due_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "– Due",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFCA5A5)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3-Tab Switcher (Matches | Finance | Transactions)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StaffDetailTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) KgRedPrimary else Color.White,
                        border = BorderStroke(1.dp, if (selected) KgRedPrimary else AdminCardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeTab = tab }
                            .testTag("staff_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else AdminTextMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else AdminTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            StaffDetailTab.MATCHES -> {
                // Commission Rates Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, AdminCardBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Commission Rates",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AdminTextPrimary
                                )
                                Button(
                                    onClick = { showRateDialog = true },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = KgRedPrimary,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("staff_set_rate_button")
                                ) {
                                    Text(
                                        text = "+ Set Rate",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Table header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Category",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AdminTextMuted,
                                    modifier = Modifier.weight(1.4f)
                                )
                                Text(
                                    text = "Per Kill",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AdminTextMuted,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                                Text(
                                    text = "Per Match",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AdminTextMuted,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                            HorizontalDivider(color = AdminCardBorder, thickness = 1.dp)

                            staff.categoryRates.forEachIndexed { idx, rate ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rate.category,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AdminTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    Row(
                                        modifier = Modifier.weight(0.9f),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AdminCoinDot(13.dp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = formatMoney2(rate.perKill),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AdminTextPrimary
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.weight(0.9f),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AdminCoinDot(13.dp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = formatMoney2(rate.perMatch),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AdminTextPrimary
                                        )
                                    }
                                }
                                if (idx < staff.categoryRates.lastIndex) {
                                    HorizontalDivider(color = AdminCardBorder.copy(alpha = 0.55f), thickness = 0.6.dp)
                                }
                            }
                        }
                    }
                }

                // Ongoing Matches Section
                item {
                    Text(
                        text = "Ongoing (${ongoingMatches.size})",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                if (ongoingMatches.isEmpty()) {
                    item {
                        Text(
                            text = "None",
                            fontSize = 13.sp,
                            color = AdminTextMuted,
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    items(ongoingMatches, key = { "on_${it.id}" }) { match ->
                        StaffMatchRowCard(match = match, staff = staff, isCompleted = false)
                    }
                }

                // Completed Matches Section
                item {
                    Text(
                        text = "Completed (${completedMatches.size})",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                if (completedMatches.isEmpty()) {
                    item {
                        Text(
                            text = "No completed matches yet",
                            fontSize = 13.sp,
                            color = AdminTextMuted
                        )
                    }
                } else {
                    items(completedMatches, key = { "done_${it.id}" }) { match ->
                        StaffMatchRowCard(match = match, staff = staff, isCompleted = true)
                    }
                }
            }

            StaffDetailTab.FINANCE -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StaffFinanceStatCard(
                            label = "Total Earned",
                            value = formatMoney2(staff.totalEarned.toDouble()),
                            accent = AdminGreenAccent,
                            modifier = Modifier.weight(1f)
                        )
                        StaffFinanceStatCard(
                            label = "Withdrawn",
                            value = formatMoney2(staff.totalWithdrawn),
                            accent = AdminBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StaffFinanceStatCard(
                            label = "Due / Adjusted",
                            value = formatMoney2(staff.dueAmount),
                            accent = KgRedPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StaffFinanceStatCard(
                            label = "Wallet Balance",
                            value = formatMoney2(staff.walletBalance),
                            accent = AdminAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Text(
                        text = "Withdrawals (${staffWithdrawals.size})",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                if (staffWithdrawals.isEmpty()) {
                    item {
                        AdminWhiteCard {
                            Text(
                                text = "No withdrawal requests for ${staff.name}.",
                                fontSize = 12.5.sp,
                                color = AdminTextMuted
                            )
                        }
                    }
                } else {
                    items(staffWithdrawals, key = { it.id }) { sw ->
                        val stColor = when (sw.status) {
                            "Approved" -> AdminGreenAccent
                            "Rejected" -> AdminRedAccent
                            else -> AdminAmber
                        }
                        AdminWhiteCard(topAccentColor = stColor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(sw.upiId, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AdminTextPrimary)
                                    Text(sw.timestamp, fontSize = 11.sp, color = AdminTextMuted)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AdminCoinDot(13.dp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${sw.amount}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AdminTextPrimary)
                                    }
                                    AdminPillBadge(sw.status.uppercase(), stColor.copy(alpha = 0.16f), stColor)
                                }
                            }
                        }
                    }
                }
            }

            StaffDetailTab.TRANSACTIONS -> {
                if (staffTxs.isEmpty() && staffLogs.isEmpty()) {
                    item {
                        AdminWhiteCard {
                            Text(
                                text = "No transactions recorded yet for ${staff.name}.",
                                fontSize = 12.5.sp,
                                color = AdminTextMuted
                            )
                        }
                    }
                }
                items(staffTxs, key = { it.id }) { tx ->
                    val tint = if (tx.isCredit) AdminGreenAccent else KgRedPrimary
                    AdminWhiteCard(topAccentColor = tint) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = AdminTextPrimary)
                                if (tx.note.isNotBlank()) {
                                    Text(tx.note, fontSize = 11.5.sp, color = AdminTextMuted)
                                }
                                Text(tx.timestamp, fontSize = 10.5.sp, color = AdminTextMuted)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (tx.isCredit) "+" else "–",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = tint
                                )
                                AdminCoinDot(13.dp)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = formatMoney2(tx.amount),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = tint
                                )
                            }
                        }
                    }
                }
                if (staffLogs.isNotEmpty()) {
                    item {
                        Text(
                            text = "Activity Log (${staffLogs.size})",
                            fontFamily = OutfitFontFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminTextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(staffLogs, key = { it.id }) { log ->
                        AdminWhiteCard(topAccentColor = Color(0xFF818CF8)) {
                            Text(log.action, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = AdminTextPrimary)
                            Text(log.timestamp, fontSize = 11.sp, color = AdminTextMuted)
                        }
                    }
                }
            }
        }
    }

    // Add Money / Due Dialog
    walletDialogMode?.let { mode ->
        val isAdd = mode == "add"
        var amountInput by remember { mutableStateOf("") }
        var noteInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { walletDialogMode = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = if (isAdd) "Add Money • ${staff.name}" else "Deduct Due • ${staff.name}",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { ch -> amountInput = ch.filter { it.isDigit() || it == '.' } },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            vm.adjustStaffWallet(staff.id, amt, isAddMoney = isAdd, note = noteInput)
                            walletDialogMode = null
                        } else {
                            vm.showToast("Enter a valid amount")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isAdd) AdminGreenAccent else KgRedPrimary)
                ) {
                    Text(if (isAdd) "Add Money" else "Apply Due", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { walletDialogMode = null }) {
                    Text("Cancel", color = AdminTextMuted)
                }
            }
        )
    }

    // Set Commission Rate Dialog
    if (showRateDialog) {
        var catInput by remember { mutableStateOf("") }
        var perKillInput by remember { mutableStateOf("0") }
        var perMatchInput by remember { mutableStateOf("3") }
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Set Commission Rate",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = catInput,
                        onValueChange = { catInput = it },
                        label = { Text("Category (e.g. CLASH SQUAD)") },
                        singleLine = true,
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = perKillInput,
                        onValueChange = { ch -> perKillInput = ch.filter { it.isDigit() || it == '.' } },
                        label = { Text("Per Kill (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = perMatchInput,
                        onValueChange = { ch -> perMatchInput = ch.filter { it.isDigit() || it == '.' } },
                        label = { Text("Per Match (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (catInput.isBlank()) {
                            vm.showToast("Enter a category name")
                        } else {
                            vm.setStaffCommissionRate(
                                staffId = staff.id,
                                category = catInput,
                                perKill = perKillInput.toDoubleOrNull() ?: 0.0,
                                perMatch = perMatchInput.toDoubleOrNull() ?: 0.0
                            )
                            showRateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) {
                    Text("Save Rate", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRateDialog = false }) {
                    Text("Cancel", color = AdminTextMuted)
                }
            }
        )
    }
}

@Composable
private fun StaffMatchRowCard(
    match: Tournament,
    staff: StaffMember,
    isCompleted: Boolean
) {
    val matchedRate = staff.categoryRates.find {
        it.category.equals(match.section, ignoreCase = true) ||
            it.category.equals(match.mode, ignoreCase = true)
    } ?: staff.categoryRates.find { it.category.equals("DEFAULT", ignoreCase = true) }
    val earnedAmt = (matchedRate?.perMatch ?: 3.0)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, AdminCardBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = match.title.uppercase(Locale.ROOT),
                    fontFamily = OutfitFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = match.timeLabel,
                    fontSize = 11.sp,
                    color = AdminTextMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isCompleted) "COMPLETED" else "ONGOING",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCompleted) AdminTextMuted else AdminGreenAccent
                )
                if (isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "+",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminGreenAccent
                        )
                        AdminCoinDot(13.dp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = formatCleanNumber(earnedAmt),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminGreenAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffFinanceStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, AdminCardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = AdminTextMuted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                AdminCoinDot(14.dp)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = value,
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
            }
        }
    }
}

private fun formatMoney2(value: Double): String =
    String.format(Locale.US, "%.2f", value)

private fun formatCleanNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.2f", value)
