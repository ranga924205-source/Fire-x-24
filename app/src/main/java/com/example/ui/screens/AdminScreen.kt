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
import com.example.ui.components.RefreshSkeletonVariant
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

    val isOwnerAdmin = state.currentUser.isAdmin &&
        com.example.data.AuthAccountStore.isAdminEmail(state.currentUser.email)
    val staffRecord = if (!isOwnerAdmin) {
        state.staffMembers.find { it.isActive && it.email.equals(state.currentUser.email, ignoreCase = true) }
    } else null

    val allowedSectionIds: Set<String>? = if (isOwnerAdmin) {
        null
    } else {
        com.example.model.ADMIN_SECTION_PERMISSIONS
            .filter { it.label in (staffRecord?.permissions ?: emptySet()) }
            .map { it.sectionId }
            .toSet()
    }

    val scopedState = remember(state, staffRecord, isOwnerAdmin) {
        val allowedCats = staffRecord?.allowedCategories ?: emptySet()
        if (isOwnerAdmin || allowedCats.isEmpty()) {
            state
        } else {
            state.copy(
                tournaments = state.tournaments.filter { m ->
                    allowedCats.any { cat ->
                        m.section.equals(cat, ignoreCase = true) || m.mode.equals(cat, ignoreCase = true)
                    }
                }
            )
        }
    }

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
                            text = if (isOwnerAdmin) "Admin Console" else "Staff Console",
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
            val barTitle = when (activeSection) {
                "Matches" -> "Manage Matches"
                "Categories" -> "Manage Game Categories"
                "Sliders" -> "Manage Sliders & Promotions"
                "Results" -> "View & Manage Match"
                "Deposit Settings" -> "App Settings"
                else -> activeSection
            }
            AdminSubScreenTopBar(
                title = barTitle,
                onBack = { activeSection = "Dashboard" },
                actionLabel = "Dashboard"
            )
        }

        KhelGalliRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { vm.refresh() },
            skeletonVariant = RefreshSkeletonVariant.GENERIC_CARDS,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSection) {
                "Dashboard" -> AdminDashboardView(
                    state = scopedState,
                    onRefresh = { vm.refresh() },
                    allowedSectionIds = allowedSectionIds,
                    onNavigateSection = { target ->
                        if (allowedSectionIds == null || target in allowedSectionIds) {
                            activeSection = target
                        }
                    }
                )

                // === Main Management ===
                "Notice Board" -> AdminNoticeBoardView(state, vm)
                "App Links" -> AdminAppLinksView(state, vm)
                "Note Reviews" -> AdminNoteReviewsView(scopedState, vm)
                "Refunds" -> AdminRefundsView(scopedState, vm)
                "Users" -> AdminUsersView(state, vm, onlyAdmins = false)
                "Matches" -> AdminMatchesView(scopedState, vm, isOwnerAdmin = isOwnerAdmin)
                "Match History" -> AdminMatchHistoryView(scopedState, vm)
                "Withdrawals" -> AdminOrdersView(state, vm, isWithdrawals = true)
                "Transactions" -> AdminAllTransactionsView(state, vm)
                "Categories" -> AdminGamesView(state, vm)
                "Leaderboard" -> AdminLeaderboardManageView(state, vm)
                "Results" -> AdminResultUpdateView(scopedState, vm)

                // === Settings & Offers ===
                "Withdraw Methods" -> AdminPaymentMethodsView(state, vm, title = "Withdraw Methods", filterCategory = "Withdraw")
                "Sliders" -> AdminHomeBannersView(state, vm)
                "Home Modes" -> AdminHomeModesView(state, vm)
                "Earn Tasks" -> AdminEarnTasksView(state, vm)
                "Deposit Settings" -> AdminDepositSettingsView(state, vm)
                "Referral Config" -> AdminReferralConfigView(state, vm)
                "Support" -> AdminSupportView(state, vm)
                "Finance Report" -> AdminFinanceReportView(scopedState)
                "Send Notification" -> AdminNotificationsView(state, vm)
                "Change Password" -> if (isOwnerAdmin) AdminChangePasswordView(vm) else AdminDashboardView(scopedState, { vm.refresh() }, allowedSectionIds) { activeSection = it }
                "Manage Staff" -> if (isOwnerAdmin) AdminStaffView(state, vm) else AdminDashboardView(scopedState, { vm.refresh() }, allowedSectionIds) { activeSection = it }
                "Play 1v1 Disputes" -> AdminDisputesView(state, vm)
                "AI Admin Assistant" -> AdminOperationsDigestView(scopedState, onNavigate = { activeSection = it })
                "Staff Activity" -> if (isOwnerAdmin) AdminStaffActivityView(state, vm) else AdminDashboardView(scopedState, { vm.refresh() }, allowedSectionIds) { activeSection = it }
                "Staff Withdrawals" -> if (isOwnerAdmin) AdminStaffWithdrawalsView(state, vm) else AdminDashboardView(scopedState, { vm.refresh() }, allowedSectionIds) { activeSection = it }
                "Staff Commissions" -> if (isOwnerAdmin) AdminStaffCommissionsView(state, vm) else AdminDashboardView(scopedState, { vm.refresh() }, allowedSectionIds) { activeSection = it }
                "Payment Gateways" -> AdminPaymentMethodsView(state, vm, title = "Payment Gateways", filterCategory = "Gateway")
                "Player Badges" -> AdminPlayerBadgesView(state, vm)
                "Android Notifications" -> AdminAndroidNotificationsView(state, vm)
                "Room Alert Broadcast" -> AdminRoomAlertView(scopedState, vm)

                else -> AdminDashboardView(scopedState, { vm.refresh() }, allowedSectionIds) { activeSection = it }
            }
        }
    }
}
