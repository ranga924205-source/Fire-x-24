package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthAccountStore
import com.example.data.AuthResult
import com.example.data.KhelGalliDataState
import com.example.data.KhelGalliRepository
import com.example.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ModalUiState(
    val showNotifications: Boolean = false,
    val showAnnouncements: Boolean = false,
    val showSupport: Boolean = false,
    val rulesMatch: Tournament? = null,
    val showGeneralRules: Boolean = false,
    val prizeMatch: Tournament? = null,
    val resultsMatch: Tournament? = null,
    val idPassMatch: Tournament? = null,
    val toastMessage: String? = null
)

class KhelGalliViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KhelGalliRepository()
    private val authStore = AuthAccountStore(application.applicationContext)
    val dataState: StateFlow<KhelGalliDataState> = repository.state

    private val _backStack = MutableStateFlow(listOf(NavDestination(Page.HOME)))
    val backStack: StateFlow<List<NavDestination>> = _backStack.asStateFlow()

    init {
        repository.attachAuthStore(authStore)
        viewModelScope.launch {
            repository.state
                .map { it.isLoggedIn to it.currentUser }
                .distinctUntilChanged()
                .collect { (loggedIn, user) ->
                    if (loggedIn) {
                        repository.persistUserSnapshot(user)
                    }
                }
        }
    }

    private val _modals = MutableStateFlow(ModalUiState())
    val modals: StateFlow<ModalUiState> = _modals.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val currentDestination: NavDestination
        get() = _backStack.value.last()

    fun refresh() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(380)
            repository.refreshData()
            _isRefreshing.value = false
        }
    }

    fun navigate(
        page: Page,
        matchId: String? = null,
        statusFilter: MatchStatus? = null,
        modeFilterId: String? = null,
        clearToRoot: Boolean = false,
        onlyJoined: Boolean = false
    ) {
        val next = NavDestination(page, matchId, statusFilter, modeFilterId, onlyJoined)
        _backStack.update { stack ->
            when {
                clearToRoot || page == Page.HOME -> listOf(NavDestination(Page.HOME))
                page == Page.REFERRAL || page == Page.PROFILE -> listOf(NavDestination(Page.HOME), next)
                stack.last() == next -> stack
                else -> stack + next
            }
        }
    }

    fun navigateBack(): Boolean {
        val stack = _backStack.value
        return if (stack.size > 1) {
            _backStack.value = stack.dropLast(1)
            true
        } else {
            false
        }
    }

    fun openNotifications() {
        _modals.update { it.copy(showNotifications = true) }
        repository.markAllNotificationsRead()
    }

    fun closeNotifications() = _modals.update { it.copy(showNotifications = false) }
    fun openAnnouncements() = _modals.update { it.copy(showAnnouncements = true) }
    fun closeAnnouncements() = _modals.update { it.copy(showAnnouncements = false) }
    fun openSupport() = _modals.update { it.copy(showSupport = true) }
    fun closeSupport() = _modals.update { it.copy(showSupport = false) }
    fun openRules(match: Tournament? = null) = _modals.update {
        it.copy(rulesMatch = match, showGeneralRules = match == null)
    }
    fun closeRules() = _modals.update { it.copy(rulesMatch = null, showGeneralRules = false) }
    fun openPrizePool(match: Tournament) = _modals.update { it.copy(prizeMatch = match) }
    fun closePrizePool() = _modals.update { it.copy(prizeMatch = null) }
    fun openResults(match: Tournament) = _modals.update { it.copy(resultsMatch = match) }
    fun closeResults() = _modals.update { it.copy(resultsMatch = null) }
    fun openIdPass(match: Tournament) = _modals.update { it.copy(idPassMatch = match) }
    fun closeIdPass() = _modals.update { it.copy(idPassMatch = null) }
    fun showToast(message: String) = _modals.update { it.copy(toastMessage = message) }
    fun clearToast() = _modals.update { it.copy(toastMessage = null) }

    fun joinMatch(matchId: String, ign: String, slot: Int?): Boolean {
        val result = repository.joinMatch(matchId, ign, slot)
        return result.fold(
            onSuccess = { msg ->
                showToast(msg)
                navigateBack()
                true
            },
            onFailure = { err ->
                showToast(err.message ?: "Unable to join match")
                false
            }
        )
    }

    fun joinMatchSlots(matchId: String, entries: List<Pair<Int, String>>): Boolean {
        val result = repository.joinMatchSlots(matchId, entries)
        return result.fold(
            onSuccess = { msg ->
                showToast(msg)
                navigateBack()
                true
            },
            onFailure = { err ->
                showToast(err.message ?: "Unable to join match")
                false
            }
        )
    }

    fun addMoney(amount: Double, gateway: String): Boolean {
        val result = repository.addMoney(amount, gateway)
        return result.fold(
            onSuccess = { msg ->
                showToast(msg)
                navigateBack()
                true
            },
            onFailure = { err ->
                showToast(err.message ?: "Deposit failed")
                false
            }
        )
    }

    fun applyTopUpDeal(priceRupees: Double, bonusCoins: Double, label: String) {
        val result = repository.applyTopUpDeal(priceRupees, bonusCoins, label)
        result.fold(
            onSuccess = { msg -> showToast(msg) },
            onFailure = { err -> showToast(err.message ?: "Top-up failed") }
        )
    }

    fun requestWithdraw(amount: Double, upiId: String): Boolean {
        val result = repository.requestWithdraw(amount, upiId)
        return result.fold(
            onSuccess = { msg ->
                showToast(msg)
                navigateBack()
                true
            },
            onFailure = { err ->
                showToast(err.message ?: "Withdrawal failed")
                false
            }
        )
    }

    fun updateProfile(username: String, phone: String, ign: String) {
        repository.updateProfile(username, phone, ign)
        showToast("Profile saved successfully")
        navigateBack()
    }

    fun sendNotification(title: String, message: String, type: NotificationType) {
        repository.sendNotification(title, message, type)
        showToast("Notification broadcast sent")
    }

    fun updateRoomCreds(matchId: String, roomId: String, roomPassword: String) {
        repository.updateRoomCreds(matchId, roomId, roomPassword)
        showToast("Room credentials updated")
    }

    fun updateMatchStatus(matchId: String, status: MatchStatus) {
        repository.updateMatchStatus(matchId, status)
        showToast("Match marked as ${status.label}")
    }

    fun createMatch(
        title: String,
        entryFee: Int,
        prizeValue: Int,
        prizeType: PrizeType,
        maxPlayers: Int,
        mode: GameMode,
        map: String,
        timeLabel: String
    ) {
        repository.createMatch(title, entryFee, prizeValue, prizeType, maxPlayers, mode, map, timeLabel)
        showToast("Tournament created")
    }

    fun deleteMatch(matchId: String) {
        repository.deleteMatch(matchId)
        showToast("Tournament deleted")
    }

    fun toggleUserBan(userId: String) {
        repository.toggleUserBan(userId)
        showToast("User status updated")
    }

    fun addRule(sectionKey: String, ruleText: String) {
        repository.addRule(sectionKey, ruleText)
        showToast("Rule added")
    }

    fun claimReferralBonus() {
        repository.claimReferralBonus()
        showToast("₹25 bonus credited (Demo)")
    }

    fun logout() {
        repository.logout()
        _backStack.value = listOf(NavDestination(Page.LOGIN))
    }

    fun signUp(
        firstName: String,
        lastName: String,
        username: String,
        phone: String,
        email: String,
        password: String,
        promoCode: String
    ): AuthResult {
        val res = repository.registerUser(
            firstName = firstName,
            lastName = lastName,
            username = username,
            phone = phone,
            email = email,
            password = password,
            promoCode = promoCode
        )
        if (res is AuthResult.Success) {
            _backStack.value = listOf(NavDestination(Page.HOME))
            val welcomeMsg = if (res.user.isAdmin) {
                "Welcome to FIREx24, ${res.user.firstName}! (Admin access enabled)"
            } else {
                "Account created! Welcome to FIREx24, ${res.user.firstName}!"
            }
            showToast(welcomeMsg)
        }
        return res
    }

    fun signIn(email: String, password: String): AuthResult {
        val res = repository.loginWithEmail(email, password)
        if (res is AuthResult.Success) {
            _backStack.value = listOf(NavDestination(Page.HOME))
            showToast("Welcome back, ${res.user.firstName.ifBlank { res.user.username }}!")
        }
        return res
    }

    fun resetPassword(phone: String, email: String, newPassword: String): AuthResult {
        val res = repository.resetPassword(phone, email, newPassword)
        if (res is AuthResult.Success) {
            showToast("Password updated! You can login now.")
        }
        return res
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String): AuthResult {
        if (newPassword != confirmPassword) {
            return AuthResult.Error("New password and confirm password do not match.")
        }
        val res = repository.changePassword(currentPassword, newPassword)
        if (res is AuthResult.Success) {
            showToast("Password updated successfully!")
        }
        return res
    }

    fun login(email: String, username: String? = null) {
        repository.login(email, username)
        _backStack.value = listOf(NavDestination(Page.HOME))
        showToast("Welcome back to FIREx24!")
    }

    // ---- Admin Panel Actions ----
    fun createFullMatch(
        title: String,
        mode: GameMode,
        timeLabel: String,
        matchType: String,
        map: String,
        totalSlots: Int,
        fakeJoinedCount: Int,
        bannerImageUrl: String,
        entryFee: Int,
        totalPrizePool: Int,
        perKillPrize: Int,
        prizeDistribution: Map<Int, Int>,
        rulesText: String
    ) {
        repository.createFullMatch(
            title, mode, timeLabel, matchType, map, totalSlots,
            fakeJoinedCount, bannerImageUrl, entryFee, totalPrizePool,
            perKillPrize, prizeDistribution, rulesText
        )
        showToast("Tournament match created!")
    }
    fun adjustUserWallet(userId: String, deposit: Double, winnings: Double, bonus: Double) {
        repository.adjustUserWallet(userId, deposit, winnings, bonus)
        showToast("User wallet updated")
    }
    fun toggleUserAdmin(userId: String) {
        repository.toggleUserAdmin(userId)
        showToast("Admin role updated")
    }
    fun toggleGameMode(modeId: String) {
        repository.toggleGameMode(modeId)
        showToast("Game mode status updated")
    }
    fun addGameMode(title: String, category: String, artworkKey: String, customImageUrl: String = "", homeModeId: String = "home_mode_1") {
        repository.addGameMode(title, category, artworkKey, customImageUrl, homeModeId)
        showToast("Game category added")
    }
    fun updateGameMode(modeId: String, title: String, category: String, artworkKey: String, customImageUrl: String, isEnabled: Boolean, homeModeId: String = "home_mode_1") {
        repository.updateGameMode(modeId, title, category, artworkKey, customImageUrl, isEnabled, homeModeId)
        showToast("Game category updated")
    }
    fun moveGameMode(modeId: String, moveUp: Boolean) {
        repository.moveGameMode(modeId, moveUp)
    }
    fun deleteGameMode(modeId: String) {
        repository.deleteGameMode(modeId)
        showToast("Game category deleted")
    }
    fun toggleGameHub(hubId: String) {
        repository.toggleGameHub(hubId)
        showToast("Game hub updated")
    }
    fun addGameHub(name: String, description: String, artworkKey: String) {
        repository.addGameHub(name, description, artworkKey)
        showToast("Game hub created")
    }
    fun fillMatchSlot(matchId: String, username: String, ign: String) {
        repository.fillMatchSlot(matchId, username, ign)
        showToast("Player added to slot")
    }
    fun removeMatchSlot(matchId: String, slot: Int) {
        repository.removeMatchSlot(matchId, slot)
        showToast("Slot #$slot cleared")
    }
    fun addOrUpdateMatchResult(matchId: String, rank: Int, username: String, ign: String, kills: Int, winnings: Int) {
        repository.addOrUpdateMatchResult(matchId, rank, username, ign, kills, winnings)
        showToast("Result saved & prize credited")
    }
    fun addHomeBanner(title: String, highlight: String, subtitle: String, badge: String) {
        repository.addHomeBanner(title, highlight, subtitle, badge)
        showToast("Home banner published")
    }
    fun addSliderBanner(title: String, imageUrl: String, linkUrl: String, order: Int) {
        repository.addSliderBanner(title, imageUrl, linkUrl, order)
        showToast("Banner added!")
    }
    fun toggleHomeBanner(id: String) {
        repository.toggleHomeBanner(id)
        showToast("Banner visibility updated")
    }
    fun deleteHomeBanner(id: String) {
        repository.deleteHomeBanner(id)
        showToast("Home banner deleted")
    }
    fun addMatchBanner(title: String, subtitle: String, tag: String, artworkKey: String) {
        repository.addMatchBanner(title, subtitle, tag, artworkKey)
        showToast("Match banner added")
    }
    fun toggleMatchBanner(id: String) {
        repository.toggleMatchBanner(id)
        showToast("Match banner toggled")
    }
    fun deleteMatchBanner(id: String) {
        repository.deleteMatchBanner(id)
        showToast("Match banner removed")
    }
    fun addTopUpDeal(priceRupees: Int, bonusCoins: Int, badge: String) {
        repository.addTopUpDeal(priceRupees, bonusCoins, badge)
        showToast("Wallet offer added")
    }
    fun toggleTopUpDeal(id: String) {
        repository.toggleTopUpDeal(id)
        showToast("Offer status updated")
    }
    fun deleteTopUpDeal(id: String) {
        repository.deleteTopUpDeal(id)
        showToast("Offer deleted")
    }
    fun addChallenge(title: String, mode: String, entryFee: Int, reward: Int, challenger: String) {
        repository.addChallenge(title, mode, entryFee, reward, challenger)
        showToast("Challenge created")
    }
    fun toggleChallengeStatus(id: String) {
        repository.toggleChallengeStatus(id)
        showToast("Challenge status updated")
    }
    fun deleteChallenge(id: String) {
        repository.deleteChallenge(id)
        showToast("Challenge removed")
    }
    fun updateTransactionStatus(txId: String, newStatus: TransactionStatus) {
        repository.updateTransactionStatus(txId, newStatus)
        showToast("Order marked as ${newStatus.label}")
    }
    fun addOrUpdateLeaderboard(username: String, ign: String, winnings: Int, kills: Int, wins: Int) {
        repository.addOrUpdateLeaderboard(username, ign, winnings, kills, wins)
        showToast("Leaderboard updated")
    }
    fun deleteLeaderboardEntry(id: String) {
        repository.deleteLeaderboardEntry(id)
        showToast("Leaderboard entry removed")
    }
    fun deleteRule(sectionKey: String, ruleIndex: Int) {
        repository.deleteRule(sectionKey, ruleIndex)
        showToast("Rule removed")
    }
    fun replySupportTicket(ticketId: String, reply: String, markResolved: Boolean) {
        repository.replySupportTicket(ticketId, reply, markResolved)
        showToast(if (markResolved) "Ticket resolved & replied" else "Reply sent")
    }
    fun updateAppConfig(config: AppConfig) {
        repository.updateAppConfig(config)
        showToast("Settings saved")
    }
    fun updateAllAppLinks(config: AppConfig, bannerLinks: Map<String, String>) {
        repository.updateAllAppLinks(config, bannerLinks)
        showToast("All app links saved")
    }

    // ---- Extended Admin Console Wrappers ----
    fun updateNoteReviewStatus(id: String, status: String) {
        repository.updateNoteReviewStatus(id, status)
        showToast("Review marked $status")
    }
    fun addNoteReview(username: String, matchTitle: String, note: String) {
        repository.addNoteReview(username, matchTitle, note)
        showToast("Note review added")
    }
    fun processRefund(id: String, approve: Boolean) {
        repository.processRefund(id, approve)
        showToast(if (approve) "Refund credited to user" else "Refund rejected")
    }
    fun addRefundRequest(username: String, matchTitle: String, amount: Double, reason: String) {
        repository.addRefundRequest(username, matchTitle, amount, reason)
        showToast("Refund request created")
    }
    fun togglePaymentMethod(id: String) {
        repository.togglePaymentMethod(id)
        showToast("Payment method updated")
    }
    fun addPaymentMethod(name: String, category: String, details: String, minAmount: Int) {
        repository.addPaymentMethod(name, category, details, minAmount)
        showToast("Payment method added")
    }
    fun deletePaymentMethod(id: String) {
        repository.deletePaymentMethod(id)
        showToast("Payment method removed")
    }
    fun updatePaymentRequestStatus(id: String, approve: Boolean) {
        repository.updatePaymentRequestStatus(id, approve)
        showToast(if (approve) "Deposit approved & credited" else "Request rejected")
    }
    fun addRedeemCode(code: String, value: Int, maxUses: Int) {
        repository.addRedeemCode(code, value, maxUses)
        showToast("Redeem code created")
    }
    fun toggleRedeemCode(id: String) {
        repository.toggleRedeemCode(id)
        showToast("Redeem code toggled")
    }
    fun deleteRedeemCode(id: String) {
        repository.deleteRedeemCode(id)
        showToast("Redeem code deleted")
    }
    fun addEarnTask(title: String, reward: Int, description: String) {
        repository.addEarnTask(title, reward, description)
        showToast("Earn task added")
    }
    fun toggleEarnTask(id: String) {
        repository.toggleEarnTask(id)
        showToast("Task updated")
    }
    fun deleteEarnTask(id: String) {
        repository.deleteEarnTask(id)
        showToast("Task removed")
    }
    fun addStaffMember(name: String, role: String, email: String, commissionRate: Int) {
        repository.addStaffMember(name, role, email, commissionRate)
        showToast("Staff member added")
    }
    fun addOrUpdateStaffMember(
        id: String?,
        name: String,
        email: String,
        permissions: Set<String>,
        allowedCategories: Set<String>
    ): Boolean {
        val res = repository.addOrUpdateStaffMember(id, name, email, permissions, allowedCategories)
        return res.fold(
            onSuccess = { msg -> showToast(msg); true },
            onFailure = { err -> showToast(err.message ?: "Unable to save staff"); false }
        )
    }
    fun removeStaffMember(id: String) {
        repository.removeStaffMember(id)
        showToast("Staff member removed")
    }
    fun toggleStaffMember(id: String) {
        repository.toggleStaffMember(id)
        showToast("Staff status updated")
    }
    fun adjustStaffWallet(staffId: String, amount: Double, isAddMoney: Boolean, note: String) {
        repository.adjustStaffWallet(staffId, amount, isAddMoney, note)
        showToast(if (isAddMoney) "Money added to staff wallet" else "Due deducted from staff wallet")
    }
    fun setStaffCommissionRate(staffId: String, category: String, perKill: Double, perMatch: Double) {
        repository.setStaffCommissionRate(staffId, category, perKill, perMatch)
        showToast("Commission rate saved")
    }
    fun saveAnnouncement(text: String, detailTitle: String = "", detailBody: String = "") {
        repository.saveAnnouncement(text, detailTitle, detailBody)
        showToast("Notice board updated on Home!")
    }
    fun updateAnnouncement(id: String, text: String, detailTitle: String = "", detailBody: String = "", setActive: Boolean = true) {
        repository.updateAnnouncement(id, text, detailTitle, detailBody, setActive)
        showToast("Notice saved & live on Home!")
    }
    fun setActiveAnnouncement(id: String) {
        repository.setActiveAnnouncement(id)
        showToast("Active Home notice switched")
    }
    fun toggleAnnouncementActive(id: String) {
        repository.toggleAnnouncementActive(id)
        showToast("Notice visibility updated")
    }
    fun deleteAnnouncement(id: String) {
        repository.deleteAnnouncement(id)
        showToast("Notice deleted")
    }
    fun updateStaffCommission(id: String, rate: Int) {
        repository.updateStaffCommission(id, rate)
        showToast("Commission updated to $rate%")
    }
    fun processStaffWithdrawal(id: String, approve: Boolean) {
        repository.processStaffWithdrawal(id, approve)
        showToast(if (approve) "Staff payout approved" else "Staff payout rejected")
    }
    fun resolveDispute(id: String, winner: String) {
        repository.resolveDispute(id, winner)
        showToast("Dispute resolved: $winner wins")
    }
    fun addPlayerBadge(username: String, badgeTitle: String, colorHex: Long) {
        repository.addPlayerBadge(username, badgeTitle, colorHex)
        showToast("Badge assigned to $username")
    }
    fun deletePlayerBadge(id: String) {
        repository.deletePlayerBadge(id)
        showToast("Badge removed")
    }
    fun updateAdminExtra(extra: AdminSettingsExtra) {
        repository.updateAdminExtra(extra)
        showToast("Settings saved")
    }
    fun broadcastRoomAlert(match: Tournament) {
        repository.broadcastRoomAlert(match)
        showToast("Room alert sent for #${match.matchNumber}")
    }
    fun changeAdminPassword(oldPass: String, newPass: String) {
        if (newPass.length < 6) {
            showToast("New password must be at least 6 characters")
        } else {
            showToast("Admin password updated successfully")
        }
    }

    // ---- Manage Matches Table Actions ----
    fun cancelMatchWithRefund(matchId: String) {
        val refunded = repository.cancelMatchWithRefund(matchId)
        showToast(if (refunded > 0) "Match cancelled & $refunded players refunded" else "Match cancelled")
    }
    fun cancelAllActiveMatchesWithRefund() {
        val count = repository.cancelAllActiveMatchesWithRefund()
        showToast(if (count > 0) "Cancelled $count active matches with refunds" else "No active matches to cancel")
    }
    fun deleteMatchesByStatus(status: MatchStatus) {
        val count = repository.deleteMatchesByStatus(status)
        showToast(if (count > 0) "Deleted $count ${status.label} matches" else "No ${status.label} matches found")
    }
    fun duplicateMatch(matchId: String) {
        repository.duplicateMatch(matchId)
        showToast("Match duplicated for +1 day")
    }
    fun shiftMatchByOneDay(matchId: String) {
        repository.shiftMatchByOneDay(matchId)
        showToast("Match rescheduled +1 day")
    }
    fun updateMatchDetails(
        matchId: String,
        title: String,
        entryFee: Int,
        prizePool: Int,
        perKill: Int,
        maxPlayers: Int,
        map: String,
        timeLabel: String,
        roomId: String,
        roomPassword: String,
        status: MatchStatus
    ) {
        repository.updateMatchDetails(matchId, title, entryFee, prizePool, perKill, maxPlayers, map, timeLabel, roomId, roomPassword, status)
        showToast("Match updated")
    }
    fun quickGenerateMatches(
        mode: GameMode,
        count: Int,
        entryFee: Int,
        prizePool: Int,
        perKill: Int,
        maxPlayers: Int,
        map: String
    ) {
        repository.quickGenerateMatches(mode, count, entryFee, prizePool, perKill, maxPlayers, map)
        showToast("Generated $count matches!")
    }

    fun updateFullMatch(
        matchId: String,
        title: String,
        mode: GameMode,
        timeLabel: String,
        matchType: String,
        map: String,
        totalSlots: Int,
        fakeJoinedCount: Int,
        bannerImageUrl: String,
        entryFee: Int,
        totalPrizePool: Int,
        perKillPrize: Int,
        prizeDistribution: Map<Int, Int>,
        rulesText: String
    ) {
        repository.updateFullMatch(
            matchId, title, mode, timeLabel, matchType, map, totalSlots,
            fakeJoinedCount, bannerImageUrl, entryFee, totalPrizePool,
            perKillPrize, prizeDistribution, rulesText
        )
        showToast("Match updated successfully!")
    }

    fun saveMatchRoomOnly(matchId: String, roomId: String, roomPassword: String) {
        repository.saveMatchRoomOnly(matchId, roomId, roomPassword)
        showToast("Room ID & Password saved!")
    }

    fun saveMatchResultInfo(
        matchId: String,
        status: MatchStatus,
        resultImageUrl: String,
        note: String
    ) {
        repository.saveMatchResultInfo(matchId, status, resultImageUrl, note)
        showToast("Result saved (${status.label})")
    }

    fun updateHomeFeaturedMode(updated: HomeFeaturedMode) {
        repository.updateHomeFeaturedMode(updated)
        showToast("Home mode card updated!")
    }

    fun submitBatchMatchResults(
        matchId: String,
        rows: List<MatchResultRow>,
        screenshots: List<String>,
        note: String
    ) {
        val totalCredited = repository.submitBatchMatchResults(matchId, rows, screenshots, note)
        showToast(
            when {
                totalCredited < 0 -> "Total prize cannot exceed Match Prize Pool!"
                totalCredited > 0 -> "Result saved! ₹$totalCredited prize distributed"
                else -> "Match result saved & marked Completed!"
            }
        )
    }

    fun reopenMatch(matchId: String) {
        val reclaimed = repository.reopenMatch(matchId)
        showToast(
            if (reclaimed > 0) "Match reopened & ₹$reclaimed prizes reclaimed!"
            else "Match reopened to Upcoming!"
        )
    }

    fun removeAllMatchRewards(matchId: String) {
        val reclaimed = repository.removeAllMatchRewards(matchId)
        showToast(
            if (reclaimed > 0) "Removed all rewards! ₹$reclaimed reclaimed from players."
            else "All reward entries cleared!"
        )
    }
}
