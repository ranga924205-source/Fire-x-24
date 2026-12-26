package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class FsUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val ign: String = "",
    val referralCode: String = "",
    val walletDeposit: Double = 0.0,
    val walletWinnings: Double = 0.0,
    val walletBonus: Double = 0.0,
    val role: String = "user",
    val banned: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val fcmToken: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsAppConfig(
    @DocumentId val id: String = "",
    val appName: String = "FireX24",
    val supportUrl: String = "",
    val aiFallbackSupportUrl: String = "",
    val whatsappChatUrl: String = "",
    val whatsappGroupUrl: String = "",
    val whatsappChannelUrl: String = "",
    val telegramUrl: String = "",
    val supportWhatsapp: String = "",
    val supportEmail: String = "",
    val supportPhone: String = "",
    val instagramUrl: String = "",
    val youtubeUrl: String = "",
    val websiteUrl: String = "",
    val apkUrl: String = "",
    val tutorialVideoUrl: String = "",
    val freeTaskVideoUrl: String = "",
    val promoBannerLinkUrl: String = "",
    val marqueeText: String = "",
    val latestVersion: String = "",
    val updateMessage: String = "",
    val forceUpdate: Boolean? = null,
    val maintenanceMode: Boolean? = null,
    val minWithdrawal: Int? = null,
    val newUserBonus: Int? = null,
    val referralBonus: Int? = null,
    val updatedAtMs: Long = 0L,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsAnnouncement(
    @DocumentId val id: String = "",
    val text: String = "",
    val detailTitle: String = "",
    val detailBody: String = "",
    val active: Boolean = true,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsBroadcastNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "TOURNAMENT",
    val sentBy: String = "",
    val targetMatchId: String = "",
    val targetUserIds: List<String> = emptyList(),
    val targetUserEmails: List<String> = emptyList(),
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsPlayerSlot(
    val userId: String = "",
    val username: String = "",
    val ign: String = "",
    val slot: Int = 0
)

@Keep
@IgnoreExtraProperties
data class FsMatchResultRow(
    val rank: Int = 0,
    val username: String = "",
    val ign: String = "",
    val kills: Int = 0,
    val winnings: Int = 0
)

@Keep
@IgnoreExtraProperties
data class FsTournament(
    @DocumentId val id: String = "",
    val matchNumber: Int = 0,
    val gameId: String = "freefire",
    val title: String = "",
    val entryFee: Int = 0,
    val prizeLabel: String = "",
    val maxPlayers: Int = 2,
    val modeId: String = "",
    val mode: String = "",
    val section: String = "",
    val map: String = "Bermuda",
    val timeLabel: String = "",
    val status: String = "UPCOMING",
    val prizeType: String = "SURVIVAL",
    val perKillAmount: Int = 0,
    val prizePool: Int = 0,
    val prizeDistribution: Map<String, Long> = emptyMap(),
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
    val players: List<FsPlayerSlot> = emptyList(),
    val results: List<FsMatchResultRow> = emptyList(),
    val isReopened: Boolean = false,
    val refundedUserIds: List<String> = emptyList(),
    val autoRenewed: Boolean = false,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsRefundItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val matchTitle: String = "",
    val matchId: String = "",
    val matchNumber: Int = 0,
    val amount: Double = 0.0,
    val reason: String = "",
    val status: String = "Refunded",
    val timestamp: String = "",
    val createdAt: Timestamp? = null
)
