package com.example.model

enum class Page {
    LOGIN,
    SIGNUP,
    HOME,
    TOURNAMENTS,
    GAME_MODES,
    MATCH_DETAILS,
    JOIN_MATCH,
    WALLET,
    ADD_MONEY,
    WITHDRAW,
    REFERRAL,
    LEADERBOARD,
    PROFILE,
    PROFILE_DETAILS,
    GAME_STATS,
    ADMIN
}

enum class MatchStatus(val label: String) {
    ONGOING("Ongoing"),
    UPCOMING("Upcoming"),
    COMPLETED("Resulted"),
    CANCELLED("Cancelled")
}

enum class PrizeType {
    PER_KILL,
    SURVIVAL
}

enum class TransactionType(val label: String) {
    DEPOSIT("Deposit"),
    WITHDRAW("Withdraw"),
    WIN("Match Win"),
    ENTRY("Match Entry"),
    REFUND("Refund")
}

enum class TransactionStatus(val label: String) {
    COMPLETED("Completed"),
    PENDING("Pending"),
    FAILED("Failed")
}

enum class NotificationType {
    GENERAL,
    TOURNAMENT,
    ROOM_CREDS,
    OFFER,
    ALERT,
    FAIRPLAY,
    WALLET
}

data class GameMode(
    val id: String,
    val gameId: String = "freefire",
    val title: String,
    val subtitle: String,
    val category: String,
    val artworkKey: String, // "br", "cs", "lw"
    val order: Int,
    val isEnabled: Boolean = true,
    val customImageUrl: String = "",
    val homeModeId: String = "home_mode_1"
)

data class PlayerSlot(
    val userId: String,
    val username: String,
    val ign: String,
    val slot: Int
)

data class MatchResultRow(
    val rank: Int,
    val username: String,
    val ign: String,
    val kills: Int,
    val winnings: Int
)

data class Tournament(
    val id: String,
    val matchNumber: Int,
    val gameId: String = "freefire",
    val title: String,
    val entryFee: Int,
    val prizeLabel: String,
    val maxPlayers: Int,
    val modeId: String,
    val mode: String,
    val section: String,
    val map: String,
    val timeLabel: String,
    val status: MatchStatus,
    val prizeType: PrizeType,
    val perKillAmount: Int = 0,
    val prizePool: Int = 0,
    val prizeDistribution: Map<Int, Int> = emptyMap(),
    val roomId: String = "",
    val roomPassword: String = "",
    val description: String = "",
    val artworkKey: String = "br",
    val fakeJoinedCount: Int = 0,
    val matchTypeLabel: String = "",
    val bannerImageUrl: String = "",
    val resultImageUrl: String = "",
    val resultScreenshots: List<String> = emptyList(),
    val resultNote: String = "",
    val customRules: List<String> = emptyList(),
    val players: List<PlayerSlot> = emptyList(),
    val results: List<MatchResultRow> = emptyList(),
    val isReopened: Boolean = false,
    val refundedUserIds: List<String> = emptyList(),
    val autoRenewed: Boolean = false
) {
    val playersCount: Int get() = players.size
    val displayedPlayersCount: Int get() = (players.size + fakeJoinedCount).coerceAtMost(maxPlayers)
    val spotsLeft: Int get() = (maxPlayers - playersCount).coerceAtLeast(0)
    val displayedSpotsLeft: Int get() = (maxPlayers - displayedPlayersCount).coerceAtLeast(0)
    val isFull: Boolean get() = playersCount >= maxPlayers
    val isDisplayedFull: Boolean get() = displayedPlayersCount >= maxPlayers
}

data class Wallet(
    val deposit: Double = 0.0,
    val winnings: Double = 0.0,
    val bonus: Double = 0.0
) {
    val total: Double get() = deposit + winnings + bonus
}

data class UserStats(
    val matchesPlayed: Int = 0,
    val totalWins: Int = 0,
    val totalKills: Int = 0,
    val totalWinnings: Int = 0
)

data class User(
    val id: String,
    val username: String,
    val email: String,
    val phone: String,
    val ign: String,
    val referralCode: String,
    val wallet: Wallet,
    val isKycVerified: Boolean = true,
    val isBanned: Boolean = false,
    val isAdmin: Boolean = false,
    val stats: UserStats = UserStats(),
    val notificationsEnabled: Boolean = true,
    val firstName: String = "",
    val lastName: String = ""
)

data class WalletTransaction(
    val id: String,
    val userId: String,
    val type: TransactionType,
    val amount: Double,
    val status: TransactionStatus,
    val title: String,
    val subtitle: String,
    val timestampLabel: String
)

data class BannerItem(
    val id: String,
    val title: String,
    val highlight: String,
    val subtitle: String,
    val isPromoWhatsapp: Boolean = false,
    val badgeText: String = "",
    val isActive: Boolean = true,
    val imageUrl: String = "",
    val linkUrl: String = "",
    val order: Int = 0
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestampLabel: String,
    val isRead: Boolean = false,
    val targetMatchId: String = "",
    val targetUserIds: List<String> = emptyList(),
    val targetUserEmails: List<String> = emptyList(),
    val category: String = "",
    val severity: String = "info",
    val link: String = ""
) {
    val isBroadcast: Boolean
        get() = targetMatchId.isBlank() && targetUserIds.isEmpty() && targetUserEmails.isEmpty()

    val resolvedCategory: String
        get() = category.trim().lowercase().ifBlank {
            when (type) {
                NotificationType.GENERAL -> "general"
                NotificationType.ROOM_CREDS -> "room"
                NotificationType.WALLET -> "wallet"
                NotificationType.OFFER -> "offer"
                NotificationType.ALERT -> "alert"
                NotificationType.FAIRPLAY -> "fairplay"
                NotificationType.TOURNAMENT -> "tournament"
            }
        }

    val resolvedSeverity: String
        get() = severity.trim().lowercase().ifBlank {
            when (type) {
                NotificationType.ROOM_CREDS -> "success"
                NotificationType.ALERT, NotificationType.FAIRPLAY -> "warning"
                else -> "info"
            }
        }

    fun isVisibleTo(user: User, joinedMatchIds: Set<String>, extraUserId: String = ""): Boolean {
        if (isBroadcast) return true
        val emailLower = user.email.trim().lowercase()
        return (targetUserIds.isNotEmpty() && (user.id in targetUserIds || (extraUserId.isNotBlank() && extraUserId in targetUserIds))) ||
            (targetUserEmails.isNotEmpty() && emailLower.isNotBlank() && emailLower in targetUserEmails) ||
            (targetMatchId.isNotBlank() && targetMatchId in joinedMatchIds)
    }
}

data class RuleSection(
    val key: String,
    val title: String,
    val rules: List<String>
)

data class LeaderboardEntry(
    val id: String,
    val username: String,
    val ign: String,
    val totalWinnings: Int,
    val totalKills: Int,
    val totalWins: Int,
    val matchesPlayed: Int
)

data class NavDestination(
    val page: Page,
    val matchId: String? = null,
    val statusFilter: MatchStatus? = null,
    val modeFilterId: String? = null,
    val onlyJoined: Boolean = false
)

data class TopUpDeal(
    val id: String,
    val totalCoins: Int,
    val baseRupees: Int,
    val extraBonus: Int,
    val badge: String,
    val isActive: Boolean = true
)

data class AnnouncementItem(
    val id: String,
    val text: String,
    val isActive: Boolean = true,
    val updatedLabel: String = "Just now",
    val detailTitle: String = "",
    val detailBody: String = ""
)

data class GameHubItem(
    val id: String,
    val name: String,
    val description: String,
    val artworkKey: String,
    val isLive: Boolean = true
)

data class MatchBannerItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    val artworkKey: String = "br",
    val isActive: Boolean = true
)

data class ChallengeItem(
    val id: String,
    val title: String,
    val mode: String,
    val entryFee: Int,
    val reward: Int,
    val challenger: String,
    val status: String = "Open"
)

data class SupportTicket(
    val id: String,
    val username: String,
    val subject: String,
    val message: String,
    val reply: String = "",
    val isResolved: Boolean = false,
    val timestampLabel: String
)

data class AppConfig(
    val appName: String = "FIREx24",
    val latestVersion: String = "1.1",
    val updateMessage: String = "New Clash Squad rooms, faster withdrawals & smooth UI refresh!",
    val forceUpdate: Boolean = false,
    val maintenanceMode: Boolean = false,
    val minWithdrawal: Int = 50,
    val newUserBonus: Int = 0,
    val referralBonus: Int = 25,
    val marqueeText: String = "",
    val apkUrl: String = "",
    val supportWhatsapp: String = "+91 98765 43210",
    val supportTelegram: String = "@firex24_support",
    val supportEmail: String = "support@firex24.app",
    val supportPhone: String = "+91 98765 43210",
    val supportUrl: String = "https://t.me/firex24_support",
    val aiFallbackSupportUrl: String = "",
    val whatsappChatUrl: String = "",
    val whatsappGroupUrl: String = "",
    val whatsappChannelUrl: String = "",
    val instagramUrl: String = "https://instagram.com/firex24.official",
    val youtubeUrl: String = "https://youtube.com/@firex24",
    val tutorialVideoUrl: String = "",
    val freeTaskVideoUrl: String = "",
    val loginBgUrl: String = "",
    val homeBgUrl: String = "",
    val promoBannerImageUrl: String = "",
    val promoBannerLinkUrl: String = "https://whatsapp.com/channel/0029Vb7qA",
    val tournamentsBgUrl: String = "",
    val aboutUsText: String = "Welcome to FireX24 — your competitive esports tournament arena.\n\nCompete in Solo, Duo, and Squad Free Fire matches, track live contests, view verified match results, and climb the leaderboard.\n\nVersion: 1.1\nSupport: Available 24×7 via our Help & Support desk.",
    val privacyPolicyText: String = "FireX24 respects your privacy and keeps your account information secure.\n\n1. Account Data: Your name, username, phone number, and email are used only to manage your tournament profile and match participation.\n\n2. Security: Passwords are stored securely using salted encryption and are never shared with third parties.\n\n3. Fair Play: Gameplay recordings or Room IDs may be reviewed to maintain fair tournament competition.\n\n4. Support: If you have questions about your data, contact us anytime through 24×7 Support.",
    val termsText: String = "By creating a FireX24 account, you agree to play fairly using only official mobile game clients. Hacks, emulators, teaming, or multiple accounts in the same match will lead to permanent suspension and forfeiture of winnings. Match prizes are credited to your in-app wallet after result verification.",
    val websiteUrl: String = "https://firex24.app"
)

