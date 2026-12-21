package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.KhelGalliViewModel
import com.example.ui.components.KhelGalliRefreshBox
import com.example.ui.screens.admin.*
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminScreen(
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    isRefreshing: Boolean,
    onBack: () -> Unit
) {
    var activeSection by remember { mutableStateOf("Dashboard") }

    BackHandler {
        if (activeSection != "Dashboard") {
            activeSection = "Dashboard"
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush)
    ) {
        if (activeSection == "Dashboard") {
            // Premium Khel Galli Crimson Gradient Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AdminHeaderBrush)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Dashboard",
                            fontFamily = OutfitFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Admin Console",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable(onClick = onBack)
                        .padding(horizontal = 15.dp, vertical = 8.dp)
                        .testTag("admin_logout_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Logout",
                        tint = AdminCoral,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Logout",
                        color = AdminCoral,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        } else {
            AdminSubScreenTopBar(
                title = activeSection,
                onBack = { activeSection = "Dashboard" }
            )
        }

        KhelGalliRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { vm.refresh() },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSection) {
                "Dashboard" -> AdminDashboardView(
                    state = state,
                    onRefresh = { vm.refresh() },
                    onNavigateSection = { activeSection = it }
                )

                // === Main Management (15 Tiles) ===
                "Note Reviews" -> AdminNoteReviewsView(state, vm)
                "Refunds" -> AdminRefundsView(state, vm)
                "Users" -> AdminUsersView(state, vm, onlyAdmins = false)
                "Matches" -> AdminMatchesView(state, vm)
                "Match History" -> AdminMatchHistoryView(state, vm)
                "Withdrawals" -> AdminOrdersView(state, vm, isWithdrawals = true)
                "Bank / UPI / Redeem" -> AdminPaymentMethodsView(state, vm, title = "Bank / UPI / Redeem", filterCategory = null)
                "FamPay P2P" -> AdminFamPayP2PView(state, vm)
                "FamPay Requests" -> AdminPaymentRequestsView(state, vm, channel = "FamPay")
                "FreeCharge Requests" -> AdminPaymentRequestsView(state, vm, channel = "FreeCharge")
                "Redeem Codes" -> AdminRedeemCodesView(state, vm)
                "Transactions" -> AdminAllTransactionsView(state, vm)
                "Categories" -> AdminGamesView(state, vm)
                "Leaderboard" -> AdminLeaderboardManageView(state, vm)
                "Results" -> AdminResultUpdateView(state, vm)

                // === Settings & Offers (20 Tiles) ===
                "Withdraw Methods" -> AdminPaymentMethodsView(state, vm, title = "Withdraw Methods", filterCategory = "Withdraw")
                "Sliders" -> AdminHomeBannersView(state, vm)
                "Earn Tasks" -> AdminEarnTasksView(state, vm)
                "Deposit Settings" -> AdminDepositSettingsView(state, vm)
                "Referral Config" -> AdminReferralConfigView(state, vm)
                "Support" -> AdminSupportView(state, vm)
                "Finance Report" -> AdminFinanceReportView(state)
                "Send Notification" -> AdminNotificationsView(state, vm)
                "Change Password" -> AdminChangePasswordView(vm)
                "Manage Staff" -> AdminStaffView(state, vm)
                "Battle Max AI Chats" -> AdminSupportView(state, vm, headingOverride = "Battle Max AI Chats")
                "Play 1v1 Disputes" -> AdminDisputesView(state, vm)
                "AI Admin Assistant" -> AdminOperationsDigestView(state, onNavigate = { activeSection = it })
                "Staff Activity" -> AdminStaffActivityView(state)
                "Staff Withdrawals" -> AdminStaffWithdrawalsView(state, vm)
                "Staff Commissions" -> AdminStaffCommissionsView(state, vm)
                "Payment Gateways" -> AdminPaymentMethodsView(state, vm, title = "Payment Gateways", filterCategory = "Gateway")
                "Player Badges" -> AdminPlayerBadgesView(state, vm)
                "Android Notifications" -> AdminAndroidNotificationsView(state, vm)
                "Room Alert Broadcast" -> AdminRoomAlertView(state, vm)

                else -> AdminDashboardView(state, { vm.refresh() }) { activeSection = it }
            }
        }
    }
}
