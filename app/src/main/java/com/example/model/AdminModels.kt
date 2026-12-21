package com.example.model

data class NoteReviewItem(
    val id: String,
    val username: String,
    val matchTitle: String,
    val note: String,
    val status: String = "Pending", // Pending, Approved, Rejected
    val timestamp: String = "Just now"
)

data class RefundItem(
    val id: String,
    val userId: String,
    val username: String,
    val matchTitle: String,
    val amount: Double,
    val reason: String,
    val status: String = "Pending", // Pending, Refunded, Rejected
    val timestamp: String = "Today"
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

data class StaffMember(
    val id: String,
    val name: String,
    val role: String, // Moderator, Finance, Room Manager
    val email: String,
    val commissionRate: Int = 5,
    val totalEarned: Int = 0,
    val isActive: Boolean = true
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
    val famPayUpiId: String = "khelgalli@fam",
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
