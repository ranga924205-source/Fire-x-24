package com.example.model

data class NoteReviewItem(
    val id: String,
    val username: String,
    val matchTitle: String,
    val note: String,
    val status: String = "Pending", // Pending, Resolved, Reopened, Approved, Rejected
    val timestamp: String = "Just now",
    val matchId: String = "",
    val matchNumber: Int = 0,
    val staffName: String = "",
    val staffPhone: String = ""
)

data class RefundItem(
    val id: String,
    val userId: String,
    val username: String,
    val matchTitle: String,
    val amount: Double,
    val reason: String,
    val status: String = "Pending", // Pending, Refunded, Rejected
    val timestamp: String = "Today",
    val matchId: String = "",
    val matchNumber: Int = 0
)

data class PaymentMethodConfig(
    val id: String,
    val name: String,
    val category: String, // Bank, UPI, Redeem, Gateway
    val details: String,
    val minAmount: Int = 50,
    val isEnabled: Boolean = true
)

data class PaymentRequestItem(
    val id: String,
    val channel: String, // FamPay, FreeCharge
    val username: String,
    val utrOrRef: String,
    val amount: Double,
    val status: String = "Pending", // Pending, Approved, Rejected
    val timestamp: String = "Today"
)

data class RedeemCodeItem(
    val id: String,
    val code: String,
    val value: Int,
    val maxUses: Int,
    val usedCount: Int = 0,
    val isActive: Boolean = true
)

data class EarnTaskItem(
    val id: String,
    val title: String,
    val reward: Int,
    val description: String,
    val isActive: Boolean = true
)

data class StaffCommissionRate(
    val category: String,
    val perKill: Double = 0.0,
    val perMatch: Double = 0.0
)

fun defaultStaffCommissionRates(): List<StaffCommissionRate> = listOf(
    StaffCommissionRate("CLASH SQUAD", 0.0, 3.0),
    StaffCommissionRate("CS 2VS2", 0.0, 3.0),
    StaffCommissionRate("DEFAULT", 0.0, 3.0),
    StaffCommissionRate("LONE WOLF 1V1", 0.0, 3.0)
)

data class StaffWalletTx(
    val id: String,
    val staffId: String,
    val title: String,
    val amount: Double,
    val isCredit: Boolean,
    val note: String = "",
    val timestamp: String = "Just now"
)

data class StaffMember(
    val id: String,
    val name: String,
    val role: String, // Moderator, Finance, Room Manager, Staff
    val email: String,
    val commissionRate: Int = 5,
    val totalEarned: Int = 0,
    val isActive: Boolean = true,
    val permissions: Set<String> = emptySet(),
    val allowedCategories: Set<String> = emptySet(),
    val walletBalance: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val dueAmount: Double = 0.0,
    val categoryRates: List<StaffCommissionRate> = defaultStaffCommissionRates()
)

data class AdminPermissionOption(
    val key: String,
    val label: String,
    val sectionId: String
)

val ADMIN_SECTION_PERMISSIONS: List<AdminPermissionOption> = listOf(
    AdminPermissionOption("create_edit_matches", "Create/Edit Matches", "Matches"),
    AdminPermissionOption("post_results", "Post Results", "Results"),
    AdminPermissionOption("distribute_prize", "Distribute Prize", "Results"),
    AdminPermissionOption("manage_room_idp", "Manage Room ID/Pass", "Matches"),
    AdminPermissionOption("match_history", "Match History", "Match History"),
    AdminPermissionOption("process_withdrawals", "Process Withdrawals", "Withdrawals"),
    AdminPermissionOption("manage_users", "Manage Users (block, wallet)", "Users"),
    AdminPermissionOption("note_reviews", "Note Reviews", "Note Reviews"),
    AdminPermissionOption("refunds", "Refunds", "Refunds"),
    AdminPermissionOption("send_notifications", "Send Notifications", "Send Notification"),
    AdminPermissionOption("notice_board", "Notice Board", "Notice Board"),
    AdminPermissionOption("earn_tasks", "Earn Tasks & Claims", "Earn Tasks"),
    AdminPermissionOption("finance_report", "View Finance Report", "Finance Report"),
    AdminPermissionOption("view_transactions", "View All Transactions", "Transactions"),
    AdminPermissionOption("view_leaderboard", "View Leaderboard", "Leaderboard"),
    AdminPermissionOption("sliders", "Sliders / Promotions", "Sliders"),
    AdminPermissionOption("game_categories", "Game Categories", "Categories"),
    AdminPermissionOption("home_modes", "Home Modes", "Home Modes"),
    AdminPermissionOption("deposit_settings", "Deposit Settings", "Deposit Settings"),
    AdminPermissionOption("app_links", "App Links", "App Links"),
    AdminPermissionOption("referral_config", "Referral Config", "Referral Config"),
    AdminPermissionOption("support_tickets", "Support Tickets", "Support"),
    AdminPermissionOption("disputes_1v1", "Play 1v1 Disputes", "Play 1v1 Disputes"),
    AdminPermissionOption("withdraw_methods", "Withdraw Methods Config", "Withdraw Methods"),
    AdminPermissionOption("payment_gateways", "Payment Gateways", "Payment Gateways"),
    AdminPermissionOption("player_badges", "Player Badges", "Player Badges"),
    AdminPermissionOption("room_alert_broadcast", "Room Alert Broadcast", "Room Alert Broadcast")
)

data class StaffActivityLog(
    val id: String,
    val staffName: String,
    val action: String,
    val timestamp: String
)

data class StaffWithdrawalItem(
    val id: String,
    val staffName: String,
    val amount: Int,
    val upiId: String,
    val status: String = "Pending",
    val timestamp: String = "Today"
)

data class DisputeItem(
    val id: String,
    val matchTitle: String,
    val playerA: String,
    val playerB: String,
    val issue: String,
    val status: String = "Open", // Open, Resolved
    val winner: String = "",
    val timestamp: String = "Today"
)

data class PlayerBadgeItem(
    val id: String,
    val username: String,
    val badgeTitle: String,
    val colorHex: Long
)

data class AdminSettingsExtra(
    val minDeposit: Int = 10,
    val maxDeposit: Int = 50000,
    val depositBonusPercent: Int = 5,
    val famPayUpiId: String = "firex24@fam",
    val famPayEnabled: Boolean = true,
    val famPayAutoVerify: Boolean = false,
    val referralPercent: Int = 5,
    val referralMinDeposit: Int = 50,
    val pushRoomAlertsEnabled: Boolean = true,
    val pushResultAlertsEnabled: Boolean = true,
    val pushOfferAlertsEnabled: Boolean = true
)

data class HomeFeaturedMode(
    val id: String,
    val titleTop: String,
    val titleBottom: String,
    val badgeText: String = "FairPlay : ON",
    val category: String, // "All", "Clash Squad", "Battle Royale", "Lone Wolf"
    val artworkKey: String, // "lw", "br", "cs"
    val customImageUrl: String = "",
    val isEnabled: Boolean = true
)
