package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.KhelGalliDataState
import com.example.model.TransactionStatus
import com.example.model.TransactionType

private data class DashboardTileSpec(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val badgeCount: Int = 0
)

@Composable
fun AdminDashboardView(
    state: KhelGalliDataState,
    onRefresh: () -> Unit,
    onNavigateSection: (String) -> Unit
) {
    val pendingWithdraw = state.transactions.count {
        it.type == TransactionType.WITHDRAW && it.status == TransactionStatus.PENDING
    }
    val pendingNotes = state.noteReviews.count { it.status == "Pending" }
    val pendingRefunds = state.refunds.count { it.status == "Pending" }
    val pendingFamPay = state.paymentRequests.count { it.channel == "FamPay" && it.status == "Pending" }
    val pendingFreeCharge = state.paymentRequests.count { it.channel == "FreeCharge" && it.status == "Pending" }
    val openDisputes = state.disputes.count { it.status == "Open" }
    val openTickets = state.supportTickets.count { !it.isResolved }
    val pendingStaffWithdraw = state.staffWithdrawals.count { it.status == "Pending" }

    val mainManagementTiles = listOf(
        DashboardTileSpec("Note Reviews", "Note Reviews", Icons.Rounded.Checklist, Color(0xFFEAB308), pendingNotes),
        DashboardTileSpec("Refunds", "Refunds", Icons.Rounded.Replay, Color(0xFFF59E0B), pendingRefunds),
        DashboardTileSpec("Users", "Users", Icons.Rounded.Groups, Color(0xFF3B82F6)),
        DashboardTileSpec("Matches", "Matches", Icons.Rounded.EmojiEvents, Color(0xFFEF4444)),
        DashboardTileSpec("Match History", "Match History", Icons.Rounded.PlaylistAddCheck, Color(0xFF6366F1)),
        DashboardTileSpec("Withdrawals", "Withdrawals", Icons.Rounded.AccountBalanceWallet, Color(0xFF22C55E), pendingWithdraw),
        DashboardTileSpec("Bank / UPI / Redeem", "Bank / UPI /\nRedeem", Icons.Rounded.Payments, Color(0xFF10B981)),
        DashboardTileSpec("FamPay P2P", "FamPay P2P", Icons.Rounded.AutoAwesome, Color(0xFF14B8A6)),
        DashboardTileSpec("FamPay Requests", "FamPay\nRequests", Icons.Rounded.MailOutline, Color(0xFF22C55E), pendingFamPay),
        DashboardTileSpec("FreeCharge Requests", "FreeCharge\nRequests", Icons.Rounded.MailOutline, Color(0xFF0EA5E9), pendingFreeCharge),
        DashboardTileSpec("Redeem Codes", "Redeem Codes", Icons.Rounded.CardGiftcard, Color(0xFFF59E0B)),
        DashboardTileSpec("Transactions", "Transactions", Icons.Rounded.Sync, Color(0xFFD946EF)),
        DashboardTileSpec("Categories", "Categories", Icons.Rounded.LocalOffer, Color(0xFF06B6D4)),
        DashboardTileSpec("Leaderboard", "Leaderboard", Icons.Rounded.BarChart, Color(0xFFF59E0B)),
        DashboardTileSpec("Results", "Results", Icons.Rounded.WorkspacePremium, Color(0xFFF97316))
    )

    val settingsOfferTiles = listOf(
        DashboardTileSpec("Withdraw Methods", "Withdraw\nMethods", Icons.Rounded.Payments, Color(0xFF10B981)),
        DashboardTileSpec("Sliders", "Sliders", Icons.Rounded.Image, Color(0xFF3B82F6)),
        DashboardTileSpec("Earn Tasks", "Earn Tasks", Icons.Rounded.CardGiftcard, Color(0xFFEC4899)),
        DashboardTileSpec("Deposit Settings", "Deposit\nSettings", Icons.Rounded.Settings, Color(0xFF94A3B8)),
        DashboardTileSpec("Referral Config", "Referral\nConfig", Icons.Rounded.CardGiftcard, Color(0xFF22C55E)),
        DashboardTileSpec("Support", "Support", Icons.Rounded.HeadsetMic, Color(0xFFA855F7), openTickets),
        DashboardTileSpec("Finance Report", "Finance\nReport", Icons.Rounded.PieChart, Color(0xFF3B82F6)),
        DashboardTileSpec("Send Notification", "Send\nNotification", Icons.Rounded.NotificationsNone, Color(0xFFEF4444)),
        DashboardTileSpec("Change Password", "Change\nPassword", Icons.Rounded.Lock, Color(0xFF6B7280)),
        DashboardTileSpec("Manage Staff", "Manage Staff", Icons.Rounded.ManageAccounts, Color(0xFF14B8A6)),
        DashboardTileSpec("Battle Max AI Chats", "Battle Max AI\nChats", Icons.Rounded.HeadsetMic, Color(0xFFA855F7), openTickets),
        DashboardTileSpec("Play 1v1 Disputes", "Play 1v1\nDisputes", Icons.Rounded.Gavel, Color(0xFFEF4444), openDisputes),
        DashboardTileSpec("AI Admin Assistant", "AI Admin\nAssistant", Icons.Rounded.AutoAwesome, Color(0xFFA855F7)),
        DashboardTileSpec("Staff Activity", "Staff Activity", Icons.Rounded.ManageAccounts, Color(0xFF818CF8)),
        DashboardTileSpec("Staff Withdrawals", "Staff\nWithdrawals", Icons.Rounded.Payments, Color(0xFF10B981), pendingStaffWithdraw),
        DashboardTileSpec("Staff Commissions", "Staff\nCommissions", Icons.Rounded.CurrencyRupee, Color(0xFFF59E0B)),
        DashboardTileSpec("Payment Gateways", "Payment\nGateways", Icons.Rounded.AccountBalanceWallet, Color(0xFF22C55E)),
        DashboardTileSpec("Player Badges", "Player Badges", Icons.Rounded.WorkspacePremium, Color(0xFFF59E0B)),
        DashboardTileSpec("Android Notifications", "Android\nNotifications", Icons.Rounded.NotificationsActive, Color(0xFF65A30D)),
        DashboardTileSpec("Room Alert Broadcast", "Room Alert\nBroadcast", Icons.Rounded.RocketLaunch, Color(0xFFF97316))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 2x2 KPI Accent Cards matching Screenshot 1
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiAccentCard(
                        value = state.allUsers.size.toString(),
                        label = "Users",
                        accentColor = Color(0xFF2563EB),
                        icon = Icons.Rounded.Groups,
                        onClick = { onNavigateSection("Users") },
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiAccentCard(
                        value = state.tournaments.size.toString(),
                        label = "Matches",
                        accentColor = Color(0xFF16A34A),
                        icon = Icons.Rounded.EmojiEvents,
                        onClick = { onNavigateSection("Matches") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiAccentCard(
                        value = pendingWithdraw.toString(),
                        label = "Pending Withdraw",
                        accentColor = Color(0xFFDC2626),
                        icon = Icons.Rounded.AccountBalanceWallet,
                        onClick = { onNavigateSection("Withdrawals") },
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiAccentCard(
                        value = state.transactions.size.toString(),
                        label = "Transactions",
                        accentColor = Color(0xFFEAB308),
                        icon = Icons.Rounded.Sync,
                        onClick = { onNavigateSection("Transactions") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Main Management Section Header + 3-column Grid
        item {
            Spacer(modifier = Modifier.height(2.dp))
            AdminSectionDividerTitle("Main Management")
        }

        val mainRows = mainManagementTiles.chunked(3)
        items(mainRows.size) { rowIdx ->
            val row = mainRows[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { tile ->
                    AdminGridTile(
                        label = tile.label,
                        icon = tile.icon,
                        iconTint = tile.tint,
                        badgeCount = tile.badgeCount,
                        onClick = { onNavigateSection(tile.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Settings & Offers Section Header + 3-column Grid
        item {
            Spacer(modifier = Modifier.height(6.dp))
            AdminSectionDividerTitle("Settings & Offers")
        }

        val settingsRows = settingsOfferTiles.chunked(3)
        items(settingsRows.size) { rowIdx ->
            val row = settingsRows[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { tile ->
                    AdminGridTile(
                        label = tile.label,
                        icon = tile.icon,
                        iconTint = tile.tint,
                        badgeCount = tile.badgeCount,
                        onClick = { onNavigateSection(tile.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
