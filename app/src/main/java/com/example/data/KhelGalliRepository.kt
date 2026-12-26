package com.example.data

import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class KhelGalliDataState(
    val isLoggedIn: Boolean = false,
    val hasRegisteredAccounts: Boolean = false,
    val currentUser: User = SeedData.defaultUser,
    val allUsers: List<User> = listOf(SeedData.defaultUser) + SeedData.otherUsers,
    val gameModes: List<GameMode> = SeedData.gameModes,
    val banners: List<BannerItem> = SeedData.banners,
    val tournaments: List<Tournament> = SeedData.tournaments,
    val transactions: List<WalletTransaction> = SeedData.transactions + SeedData.adminExtraTransactions,
    val notifications: List<AppNotification> = SeedData.notifications,
    val ruleSections: List<RuleSection> = SeedData.ruleSections,
    val leaderboard: List<LeaderboardEntry> = SeedData.leaderboard,
    val topUpDeals: List<TopUpDeal> = SeedData.topUpDeals,
    val announcements: List<AnnouncementItem> = SeedData.announcements,
    val gameHubs: List<GameHubItem> = SeedData.gameHubs,
    val matchBanners: List<MatchBannerItem> = SeedData.matchBanners,
    val challenges: List<ChallengeItem> = SeedData.challenges,
    val supportTickets: List<SupportTicket> = SeedData.supportTickets,
    val noteReviews: List<NoteReviewItem> = AdminSeedData.noteReviews,
    val refunds: List<RefundItem> = AdminSeedData.refunds,
    val paymentMethods: List<PaymentMethodConfig> = AdminSeedData.paymentMethods,
    val paymentRequests: List<PaymentRequestItem> = AdminSeedData.paymentRequests,
    val redeemCodes: List<RedeemCodeItem> = AdminSeedData.redeemCodes,
    val earnTasks: List<EarnTaskItem> = AdminSeedData.earnTasks,
    val staffMembers: List<StaffMember> = AdminSeedData.staffMembers,
    val staffActivities: List<StaffActivityLog> = AdminSeedData.staffActivities,
    val staffWithdrawals: List<StaffWithdrawalItem> = AdminSeedData.staffWithdrawals,
    val staffWalletTxs: List<StaffWalletTx> = emptyList(),
    val disputes: List<DisputeItem> = AdminSeedData.disputes,
    val playerBadges: List<PlayerBadgeItem> = AdminSeedData.playerBadges,
    val adminExtra: AdminSettingsExtra = AdminSettingsExtra(),
    val homeFeaturedModes: List<HomeFeaturedMode> = AdminSeedData.homeFeaturedModes,
    val appConfig: AppConfig = AppConfig(),
    val lastUpdatedLabel: String = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
) {
    val joinedMatchIds: Set<String>
        get() = tournaments.filter { t -> t.players.any { it.userId == currentUser.id } }.map { it.id }.toSet()

    val visibleNotifications: List<AppNotification>
        get() = notifications.filter { it.isVisibleTo(currentUser, joinedMatchIds) }

    val unreadNotificationCount: Int
        get() = visibleNotifications.count { !it.isRead }
}

class KhelGalliRepository {
    private var authStore: AuthAccountStore? = null
    private val _state = MutableStateFlow(KhelGalliDataState())
    val state: StateFlow<KhelGalliDataState> = _state.asStateFlow()

    fun attachAuthStore(store: AuthAccountStore) {
        authStore = store
        val storedUsers = store.loadAccounts().map { it.user }
        val activeUser = store.getActiveSessionUser()
        _state.update { s ->
            val mergedUsers = (s.allUsers.filterNot { existing ->
                storedUsers.any { it.id == existing.id }
            } + storedUsers)
            s.copy(
                isLoggedIn = activeUser != null,
                hasRegisteredAccounts = storedUsers.isNotEmpty(),
                currentUser = activeUser ?: s.currentUser,
                allUsers = mergedUsers
            )
        }
    }

    fun persistUserSnapshot(user: User) {
        authStore?.updateStoredUser(user)
    }

    private fun nowLabel(): String {
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
    }

    fun joinMatch(matchId: String, ign: String, preferredSlot: Int?): Result<String> {
        val current = _state.value
        val match = current.tournaments.find { it.id == matchId }
            ?: return Result.failure(IllegalArgumentException("Match not found"))
        val takenSlots = match.players.map { it.slot }.toSet()
        val chosenSlot = preferredSlot?.takeIf { it in 1..match.maxPlayers && it !in takenSlots }
            ?: (1..match.maxPlayers).firstOrNull { it !in takenSlots }
            ?: return Result.failure(IllegalStateException("All slots are already filled"))
        return joinMatchSlots(matchId, listOf(chosenSlot to ign))
    }

    fun joinMatchSlots(matchId: String, entries: List<Pair<Int, String>>): Result<String> {
        val current = _state.value
        val user = current.currentUser
        val match = current.tournaments.find { it.id == matchId }
            ?: return Result.failure(IllegalArgumentException("Match not found"))

        if (match.players.any { it.userId == user.id }) {
            return Result.failure(IllegalStateException("You have already joined this match"))
        }
        if (match.status != MatchStatus.UPCOMING) {
            val reason = when (match.status) {
                MatchStatus.ONGOING -> "This match is already live. Joining is closed."
                MatchStatus.COMPLETED -> "This match has already ended."
                MatchStatus.CANCELLED -> "This match has been cancelled."
                else -> "Joining is closed for this match."
            }
            return Result.failure(IllegalStateException(reason))
        }
        if (match.isFull) {
            return Result.failure(IllegalStateException("All slots are already filled"))
        }
        if (entries.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please select at least one slot"))
        }

        val maxSlotsAllowed = when {
            match.matchTypeLabel.contains("SQUAD", ignoreCase = true) ||
                match.mode.contains("SQUAD", ignoreCase = true) ||
                match.mode.contains("4V4", ignoreCase = true) -> 4
            match.matchTypeLabel.contains("DUO", ignoreCase = true) ||
                match.mode.contains("DUO", ignoreCase = true) ||
                match.mode.contains("2V2", ignoreCase = true) -> 2
            else -> 1
        }
        if (entries.size > maxSlotsAllowed) {
            return Result.failure(IllegalArgumentException("You can book at most $maxSlotsAllowed slot(s) in this match"))
        }

        val takenSlots = match.players.map { it.slot }.toSet()
        val seenSlots = mutableSetOf<Int>()
        val cleanedEntries = mutableListOf<Pair<Int, String>>()
        for ((slot, rawIgn) in entries.sortedBy { it.first }) {
            val trimmedIgn = rawIgn.trim()
            if (trimmedIgn.isEmpty()) {
                return Result.failure(IllegalArgumentException("Please enter in-game name (IGN) for Slot #$slot"))
            }
            if (slot !in 1..match.maxPlayers) {
                return Result.failure(IllegalArgumentException("Invalid slot #$slot"))
            }
            if (slot in takenSlots) {
                return Result.failure(IllegalStateException("Slot #$slot is already taken"))
            }
            if (!seenSlots.add(slot)) {
                return Result.failure(IllegalArgumentException("Duplicate slot #$slot selected"))
            }
            cleanedEntries.add(slot to trimmedIgn)
        }

        val totalFee = match.entryFee.toDouble() * cleanedEntries.size
        if (user.wallet.total < totalFee) {
            return Result.failure(IllegalStateException("Insufficient wallet balance. Add ₹${(totalFee - user.wallet.total).toInt()} more."))
        }

        // Deduct from deposit -> bonus -> winnings order
        var remaining = totalFee
        val depositUsed = minOf(user.wallet.deposit, remaining)
        remaining -= depositUsed
        val bonusUsed = minOf(user.wallet.bonus, remaining)
        remaining -= bonusUsed
        val winningsUsed = minOf(user.wallet.winnings, remaining)

        val updatedWallet = user.wallet.copy(
            deposit = (user.wallet.deposit - depositUsed).coerceAtLeast(0.0),
            bonus = (user.wallet.bonus - bonusUsed).coerceAtLeast(0.0),
            winnings = (user.wallet.winnings - winningsUsed).coerceAtLeast(0.0)
        )

        val newSlots = cleanedEntries.mapIndexed { index, (slotNum, ignText) ->
            val slotUsername = if (index == 0) user.username else "${user.username} (Friend $index)"
            PlayerSlot(user.id, slotUsername, ignText, slotNum)
        }

        val slotListLabel = cleanedEntries.joinToString(", ") { "#${it.first}" }
        val updatedUser = user.copy(
            ign = cleanedEntries.first().second,
            wallet = updatedWallet,
            stats = user.stats.copy(matchesPlayed = user.stats.matchesPlayed + 1)
        )

        val tx = WalletTransaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            type = TransactionType.ENTRY,
            amount = totalFee,
            status = TransactionStatus.COMPLETED,
            title = "Joined Match #${match.matchNumber}",
            subtitle = "${match.title} • Slot $slotListLabel",
            timestampLabel = nowLabel()
        )

        val notif = AppNotification(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            title = if (cleanedEntries.size == 1) "Slot $slotListLabel Confirmed!" else "${cleanedEntries.size} Slots Confirmed!",
            message = "You joined ${match.title} (${match.mode}) — Slot $slotListLabel. Room details appear before start.",
            type = NotificationType.TOURNAMENT,
            timestampLabel = "Just now",
            isRead = false
        )

        _state.update { s ->
            s.copy(
                currentUser = updatedUser,
                allUsers = s.allUsers.map { if (it.id == updatedUser.id) updatedUser else it },
                tournaments = s.tournaments.map { t ->
                    if (t.id == matchId) t.copy(players = (t.players + newSlots).sortedBy { it.slot }) else t
                },
                transactions = listOf(tx) + s.transactions,
                notifications = listOf(notif) + s.notifications
            )
        }
        return Result.success("Joined ${match.title} — Slot $slotListLabel")
    }

    fun rollbackJoinMatch(previousMatch: Tournament, previousUser: User, addedSlotNums: Set<Int>) {
        _state.update { s ->
            val currentMatch = s.tournaments.find { it.id == previousMatch.id }
            val nextMatches = if (currentMatch != null) {
                s.tournaments.map { t ->
                    if (t.id == previousMatch.id) {
                        t.copy(
                            players = t.players.filterNot {
                                it.userId == previousUser.id && it.slot in addedSlotNums
                            }
                        )
                    } else t
                }
            } else s.tournaments
            val restoredUsers = s.allUsers.map { if (it.id == previousUser.id) previousUser else it }
            s.copy(
                currentUser = if (s.currentUser.id == previousUser.id) previousUser else s.currentUser,
                allUsers = restoredUsers,
                tournaments = nextMatches
            )
        }
    }

    fun updateTournamentBannerUri(matchId: String, localUri: String) {
        if (localUri.isBlank()) return
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { t ->
                    if (t.id == matchId && t.bannerImageUrl != localUri) t.copy(bannerImageUrl = localUri) else t
                }
            )
        }
    }

    fun updateTournamentResultMedia(
        matchId: String,
        resultImageUrl: String,
        resultScreenshots: List<String>
    ) {
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { t ->
                    if (t.id == matchId) {
                        t.copy(
                            resultImageUrl = resultImageUrl.ifBlank { t.resultImageUrl },
                            resultScreenshots = if (resultScreenshots.isNotEmpty()) resultScreenshots else t.resultScreenshots
                        )
                    } else t
                }
            )
        }
    }

    fun addMoney(amount: Double, gateway: String): Result<String> {
        if (amount < 10.0) {
            return Result.failure(IllegalArgumentException("Minimum deposit amount is ₹10"))
        }
        val user = _state.value.currentUser
        val updatedUser = user.copy(
            wallet = user.wallet.copy(deposit = user.wallet.deposit + amount)
        )
        val tx = WalletTransaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            type = TransactionType.DEPOSIT,
            amount = amount,
            status = TransactionStatus.COMPLETED,
            title = "Demo Deposit Added",
            subtitle = "$gateway (Local Simulation)",
            timestampLabel = nowLabel()
        )
        _state.update { s ->
            s.copy(
                currentUser = updatedUser,
                allUsers = s.allUsers.map { if (it.id == updatedUser.id) updatedUser else it },
                transactions = listOf(tx) + s.transactions
            )
        }
        return Result.success("₹${amount.toInt()} added to Deposit wallet (Demo)")
    }

    fun applyTopUpDeal(priceRupees: Double, bonusCoins: Double, label: String): Result<String> {
        if (priceRupees <= 0.0) {
            return Result.failure(IllegalArgumentException("Invalid deal amount"))
        }
        val user = _state.value.currentUser
        val updatedUser = user.copy(
            wallet = user.wallet.copy(
                deposit = user.wallet.deposit + priceRupees,
                bonus = user.wallet.bonus + bonusCoins
            )
        )
        val totalCoins = (priceRupees + bonusCoins).toInt()
        val tx = WalletTransaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            type = TransactionType.DEPOSIT,
            amount = priceRupees + bonusCoins,
            status = TransactionStatus.COMPLETED,
            title = "Top-up Deal: $totalCoins Coins",
            subtitle = "₹${priceRupees.toInt()} + ${bonusCoins.toInt()} Bonus (Demo)",
            timestampLabel = nowLabel()
        )
        _state.update { s ->
            s.copy(
                currentUser = updatedUser,
                allUsers = s.allUsers.map { if (it.id == updatedUser.id) updatedUser else it },
                transactions = listOf(tx) + s.transactions
            )
        }
        return Result.success("$totalCoins coins added (${priceRupees.toInt()} Deposit + ${bonusCoins.toInt()} Bonus)")
    }

    fun requestWithdraw(amount: Double, upiId: String): Result<String> {
        val user = _state.value.currentUser
        if (amount < 50.0) {
            return Result.failure(IllegalArgumentException("Minimum withdrawal is ₹50"))
        }
        if (amount > user.wallet.winnings) {
            return Result.failure(IllegalStateException("Insufficient winnings balance (₹${user.wallet.winnings.toInt()} available)"))
        }
        if (!upiId.contains("@") || upiId.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Please enter a valid UPI ID (e.g. name@okaxis)"))
        }
        val updatedUser = user.copy(
            wallet = user.wallet.copy(winnings = user.wallet.winnings - amount)
        )
        val tx = WalletTransaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            type = TransactionType.WITHDRAW,
            amount = amount,
            status = TransactionStatus.PENDING,
            title = "UPI Withdrawal",
            subtitle = upiId.trim(),
            timestampLabel = nowLabel()
        )
        _state.update { s ->
            s.copy(
                currentUser = updatedUser,
                allUsers = s.allUsers.map { if (it.id == updatedUser.id) updatedUser else it },
                transactions = listOf(tx) + s.transactions
            )
        }
        return Result.success("Withdrawal request for ₹${amount.toInt()} submitted")
    }

    fun updateProfile(username: String, phone: String, ign: String) {
        if (username.isBlank()) return
        _state.update { s ->
            val updated = s.currentUser.copy(
                username = username.trim(),
                phone = phone.trim(),
                ign = ign.trim()
            )
            authStore?.updateStoredUser(updated)
            s.copy(
                currentUser = updated,
                allUsers = s.allUsers.map { if (it.id == updated.id) updated else it }
            )
        }
    }

    fun markAllNotificationsRead() {
        _state.update { s ->
            val visibleIds = s.visibleNotifications.map { it.id }.toSet()
            s.copy(notifications = s.notifications.map {
                if (it.id in visibleIds) it.copy(isRead = true) else it
            })
        }
    }

    fun getRoomNotificationTargets(matchId: String): Pair<List<String>, List<String>> {
        val current = _state.value
        val match = current.tournaments.find { it.id == matchId } ?: return emptyList<String>() to emptyList()
        val userIds = match.players.map { it.userId.trim() }.filter { it.isNotEmpty() }.distinct()
        val userEmails = userIds.mapNotNull { uid ->
            current.allUsers.find { it.id == uid }?.email?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        }.distinct()
        return userIds to userEmails
    }

    fun sendNotification(
        title: String,
        message: String,
        type: NotificationType,
        targetMatchId: String = "",
        targetUserIds: List<String> = emptyList(),
        targetUserEmails: List<String> = emptyList(),
        category: String = "",
        severity: String = "info",
        link: String = ""
    ) {
        if (title.isBlank() || message.isBlank()) return
        val notif = AppNotification(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            message = message.trim(),
            type = type,
            timestampLabel = "Just now",
            isRead = false,
            targetMatchId = targetMatchId.trim(),
            targetUserIds = targetUserIds.distinct(),
            targetUserEmails = targetUserEmails.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct(),
            category = category.trim().lowercase(),
            severity = severity.trim().lowercase().ifBlank { "info" },
            link = link.trim()
        )
        _state.update { s -> s.copy(notifications = listOf(notif) + s.notifications) }
    }

    fun mergeBroadcastNotifications(remote: List<AppNotification>) {
        if (remote.isEmpty()) return
        _state.update { s ->
            val remoteIds = remote.map { it.id }.toSet()
            val existingReadIds = s.notifications.filter { it.isRead }.map { it.id }.toSet()
            val normalizedRemote = remote.map { n ->
                if (n.id in existingReadIds) n.copy(isRead = true) else n
            }
            val localOnly = s.notifications.filterNot { it.id in remoteIds }
            s.copy(notifications = (normalizedRemote + localOnly).take(60))
        }
    }

    fun updateRoomCreds(matchId: String, roomId: String, roomPassword: String): Tournament? {
        val cleanId = roomId.trim()
        val cleanPass = roomPassword.trim()
        var target: Tournament? = null
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map {
                    if (it.id == matchId) {
                        val updated = it.copy(roomId = cleanId, roomPassword = cleanPass)
                        target = updated
                        updated
                    } else it
                }
            )
        }
        return target
    }

    fun updateMatchStatus(matchId: String, status: MatchStatus) {
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map {
                    if (it.id == matchId) it.copy(status = status) else it
                }
            )
        }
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
        val nextNumber = (_state.value.tournaments.maxOfOrNull { it.matchNumber } ?: 400) + 1
        val newMatch = Tournament(
            id = "match_$nextNumber",
            matchNumber = nextNumber,
            title = title.trim().ifEmpty { "${mode.title} Arena #$nextNumber" },
            entryFee = entryFee,
            prizeLabel = if (prizeType == PrizeType.PER_KILL) "₹$prizeValue/Kill" else "₹$prizeValue Pool",
            maxPlayers = maxPlayers.coerceAtLeast(2),
            modeId = mode.id,
            mode = mode.title,
            section = mode.category,
            map = map.ifBlank { "Bermuda" },
            timeLabel = timeLabel.ifBlank { "21/12/2026 at 08:00 PM" },
            status = MatchStatus.UPCOMING,
            prizeType = prizeType,
            perKillAmount = if (prizeType == PrizeType.PER_KILL) prizeValue else 0,
            prizePool = if (prizeType == PrizeType.SURVIVAL) prizeValue else prizeValue * maxPlayers,
            prizeDistribution = if (prizeType == PrizeType.SURVIVAL) mapOf(1 to (prizeValue * 0.6).toInt(), 2 to (prizeValue * 0.4).toInt()) else emptyMap(),
            artworkKey = mode.artworkKey,
            description = "Custom ${mode.category} tournament created from FireX24 Admin Panel."
        )
        _state.update { s -> s.copy(tournaments = listOf(newMatch) + s.tournaments) }
    }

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
        val nextNumber = (_state.value.tournaments.maxOfOrNull { it.matchNumber } ?: 400) + 1
        val safeSlots = totalSlots.coerceAtLeast(2)
        val parsedRules = rulesText
            .lines()
            .map { it.trim().removePrefix("-").removePrefix("•").trim() }
            .filter { it.isNotEmpty() }
        val prizeLabelText = when {
            totalPrizePool > 0 -> "₹$totalPrizePool Pool"
            perKillPrize > 0 -> "₹$perKillPrize/Kill"
            else -> "₹0 Pool"
        }
        val newMatch = Tournament(
            id = "match_$nextNumber",
            matchNumber = nextNumber,
            title = title.trim().ifEmpty { "${mode.title} #$nextNumber" },
            entryFee = entryFee.coerceAtLeast(0),
            prizeLabel = prizeLabelText,
            maxPlayers = safeSlots,
            modeId = mode.id,
            mode = mode.title,
            section = mode.category,
            map = map.trim().ifBlank { "Bermuda" },
            timeLabel = timeLabel.trim().ifBlank { "21/12/2026, 08:00 PM" },
            status = MatchStatus.UPCOMING,
            prizeType = if (perKillPrize > 0 && totalPrizePool == 0) PrizeType.PER_KILL else PrizeType.SURVIVAL,
            perKillAmount = perKillPrize.coerceAtLeast(0),
            prizePool = totalPrizePool.coerceAtLeast(0),
            prizeDistribution = prizeDistribution,
            description = rulesText.trim(),
            artworkKey = mode.artworkKey,
            fakeJoinedCount = fakeJoinedCount.coerceIn(0, safeSlots),
            matchTypeLabel = matchType.ifBlank { "Solo" },
            bannerImageUrl = bannerImageUrl.trim(),
            customRules = parsedRules
        )
        _state.update { s -> s.copy(tournaments = listOf(newMatch) + s.tournaments) }
    }

    fun deleteMatch(matchId: String) {
        _state.update { s -> s.copy(tournaments = s.tournaments.filterNot { it.id == matchId }) }
    }

    fun toggleUserBan(userId: String) {
        _state.update { s ->
            s.copy(
                allUsers = s.allUsers.map {
                    if (it.id == userId && !it.isAdmin) it.copy(isBanned = !it.isBanned) else it
                }
            )
        }
    }

    fun addRule(sectionKey: String, ruleText: String) {
        if (ruleText.isBlank()) return
        _state.update { s ->
            s.copy(
                ruleSections = s.ruleSections.map { sec ->
                    if (sec.key == sectionKey) sec.copy(rules = sec.rules + ruleText.trim()) else sec
                }
            )
        }
    }

    fun claimReferralBonus() {
        _state.update { s ->
            val updated = s.currentUser.copy(
                wallet = s.currentUser.wallet.copy(bonus = s.currentUser.wallet.bonus + 25.0)
            )
            val tx = WalletTransaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = updated.id,
                type = TransactionType.WIN,
                amount = 25.0,
                status = TransactionStatus.COMPLETED,
                title = "Referral Bonus Claimed",
                subtitle = "Demo reward for ${updated.referralCode}",
                timestampLabel = nowLabel()
            )
            s.copy(
                currentUser = updated,
                allUsers = s.allUsers.map { if (it.id == updated.id) updated else it },
                transactions = listOf(tx) + s.transactions
            )
        }
    }

    fun logout() {
        authStore?.setSession(null)
        _state.update { it.copy(isLoggedIn = false) }
    }

    fun registerUser(
        firstName: String,
        lastName: String,
        username: String,
        phone: String,
        email: String,
        password: String,
        promoCode: String
    ): AuthResult {
        val store = authStore ?: return AuthResult.Error("Account storage unavailable.")
        val currentState = _state.value
        val cleanPromo = promoCode.trim().uppercase()

        var bonusAmount = 0.0
        var promoNote = ""
        var matchedRedeemId: String? = null

        if (cleanPromo.isNotEmpty()) {
            val redeem = currentState.redeemCodes.find {
                it.code.equals(cleanPromo, ignoreCase = true) && it.isActive && it.usedCount < it.maxUses
            }
            val referrer = currentState.allUsers.find {
                it.referralCode.equals(cleanPromo, ignoreCase = true)
            }
            when {
                redeem != null -> {
                    bonusAmount = redeem.value.toDouble()
                    promoNote = "Promo code ${redeem.code} applied (+₹${redeem.value} bonus)"
                    matchedRedeemId = redeem.id
                }
                referrer != null -> {
                    bonusAmount = currentState.appConfig.referralBonus.toDouble()
                    promoNote = "Referral code ${referrer.referralCode} applied (+₹${currentState.appConfig.referralBonus} bonus)"
                }
                else -> {
                    return AuthResult.Error("Invalid or expired promo code. Leave blank to continue.")
                }
            }
        }

        val result = store.registerAccount(
            firstName = firstName,
            lastName = lastName,
            username = username,
            phone = phone,
            email = email,
            password = password,
            promoCode = cleanPromo,
            welcomeBonus = bonusAmount,
            existingUsernames = currentState.allUsers.map { it.username }.toSet()
        )

        if (result is AuthResult.Success) {
            val user = result.user
            val welcomeNotif = AppNotification(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "Welcome to FIREx24!",
                message = if (bonusAmount > 0) "Account created! $promoNote." else "Your account is ready. Join your first tournament now!",
                type = NotificationType.OFFER,
                timestampLabel = nowLabel()
            )
            val bonusTx = if (bonusAmount > 0) {
                WalletTransaction(
                    id = "tx_${UUID.randomUUID().toString().take(8)}",
                    userId = user.id,
                    type = TransactionType.DEPOSIT,
                    amount = bonusAmount,
                    status = TransactionStatus.COMPLETED,
                    title = "Sign-Up Bonus",
                    subtitle = promoNote.ifEmpty { "Welcome Reward" },
                    timestampLabel = nowLabel()
                )
            } else null

            _state.update { s ->
                s.copy(
                    isLoggedIn = true,
                    hasRegisteredAccounts = true,
                    currentUser = user,
                    allUsers = listOf(user) + s.allUsers.filterNot { it.id == user.id },
                    transactions = if (bonusTx != null) listOf(bonusTx) + s.transactions else s.transactions,
                    notifications = listOf(welcomeNotif) + s.notifications,
                    redeemCodes = if (matchedRedeemId != null) {
                        s.redeemCodes.map {
                            if (it.id == matchedRedeemId) it.copy(usedCount = it.usedCount + 1) else it
                        }
                    } else s.redeemCodes
                )
            }
        }
        return result
    }

    fun loginWithEmail(email: String, password: String): AuthResult {
        val store = authStore ?: return AuthResult.Error("Account storage unavailable.")
        val result = store.authenticateByEmail(email, password)
        if (result is AuthResult.Success) {
            val user = result.user
            _state.update { s ->
                s.copy(
                    isLoggedIn = true,
                    hasRegisteredAccounts = true,
                    currentUser = user,
                    allUsers = s.allUsers.map { if (it.id == user.id) user else it }
                        .let { list -> if (list.any { it.id == user.id }) list else listOf(user) + list }
                )
            }
        }
        return result
    }

    fun loginWithPhone(phone: String, password: String): AuthResult {
        val store = authStore ?: return AuthResult.Error("Account storage unavailable.")
        val result = store.authenticate(phone, password)
        if (result is AuthResult.Success) {
            val user = result.user
            _state.update { s ->
                s.copy(
                    isLoggedIn = true,
                    hasRegisteredAccounts = true,
                    currentUser = user,
                    allUsers = s.allUsers.map { if (it.id == user.id) user else it }
                        .let { list -> if (list.any { it.id == user.id }) list else listOf(user) + list }
                )
            }
        }
        return result
    }

    fun resetPassword(phone: String, email: String, newPassword: String): AuthResult {
        val store = authStore ?: return AuthResult.Error("Account storage unavailable.")
        return store.resetPassword(phone, email, newPassword)
    }

    fun changePassword(currentPassword: String, newPassword: String): AuthResult {
        val store = authStore ?: return AuthResult.Error("Account storage unavailable.")
        return store.changePassword(_state.value.currentUser.id, currentPassword, newPassword)
    }

    fun login(email: String, username: String? = null) {
        _state.update { s ->
            val updated = s.currentUser.copy(
                email = email.trim().ifEmpty { s.currentUser.email },
                username = username?.trim()?.ifEmpty { s.currentUser.username } ?: s.currentUser.username
            )
            s.copy(isLoggedIn = true, currentUser = updated)
        }
    }

    fun applyFirebaseUser(profile: FsUserProfile, isVerifiedAdmin: Boolean, fallbackEmail: String = "") {
        val resolvedEmail = profile.email.ifBlank { fallbackEmail.trim().lowercase() }
        val resolved = User(
            id = profile.userId.ifBlank { profile.id },
            username = profile.username.ifBlank { "Player" },
            firstName = profile.firstName,
            lastName = profile.lastName,
            email = resolvedEmail,
            phone = profile.phone,
            ign = profile.ign.ifBlank { profile.username.uppercase() },
            referralCode = profile.referralCode.ifBlank { "FX24" },
            wallet = Wallet(
                deposit = profile.walletDeposit,
                winnings = profile.walletWinnings,
                bonus = profile.walletBonus
            ),
            isKycVerified = true,
            isBanned = profile.banned,
            isAdmin = isVerifiedAdmin || (profile.role == "admin" && AuthAccountStore.isAdminEmail(resolvedEmail)),
            stats = _state.value.currentUser.stats,
            notificationsEnabled = profile.notificationsEnabled
        )
        authStore?.setSession(resolved)
        _state.update { s ->
            val nextUsers = s.allUsers.filterNot { it.id == resolved.id } + resolved
            s.copy(
                isLoggedIn = true,
                currentUser = resolved,
                allUsers = nextUsers
            )
        }
    }

    fun applyRemoteAppConfig(remote: FsAppConfig) {
        val allowClear = remote.updatedAtMs > 0L
        fun pick(remoteVal: String, localVal: String): String =
            if (allowClear) remoteVal else remoteVal.ifBlank { localVal }

        _state.update { s ->
            val cur = s.appConfig
            s.copy(
                appConfig = cur.copy(
                    supportUrl = pick(remote.supportUrl, cur.supportUrl),
                    aiFallbackSupportUrl = pick(remote.aiFallbackSupportUrl, cur.aiFallbackSupportUrl),
                    whatsappChatUrl = pick(remote.whatsappChatUrl, cur.whatsappChatUrl),
                    whatsappGroupUrl = pick(remote.whatsappGroupUrl, cur.whatsappGroupUrl),
                    whatsappChannelUrl = pick(remote.whatsappChannelUrl, cur.whatsappChannelUrl),
                    supportTelegram = pick(remote.telegramUrl, cur.supportTelegram),
                    supportWhatsapp = pick(remote.supportWhatsapp, cur.supportWhatsapp),
                    supportEmail = pick(remote.supportEmail, cur.supportEmail),
                    supportPhone = pick(remote.supportPhone, cur.supportPhone),
                    instagramUrl = pick(remote.instagramUrl, cur.instagramUrl),
                    youtubeUrl = pick(remote.youtubeUrl, cur.youtubeUrl),
                    websiteUrl = pick(remote.websiteUrl, cur.websiteUrl),
                    apkUrl = pick(remote.apkUrl, cur.apkUrl),
                    tutorialVideoUrl = pick(remote.tutorialVideoUrl, cur.tutorialVideoUrl),
                    freeTaskVideoUrl = pick(remote.freeTaskVideoUrl, cur.freeTaskVideoUrl),
                    promoBannerLinkUrl = pick(remote.promoBannerLinkUrl, cur.promoBannerLinkUrl),
                    marqueeText = pick(remote.marqueeText, cur.marqueeText),
                    latestVersion = remote.latestVersion.ifBlank { cur.latestVersion },
                    updateMessage = remote.updateMessage.ifBlank { cur.updateMessage },
                    forceUpdate = remote.forceUpdate ?: cur.forceUpdate,
                    maintenanceMode = remote.maintenanceMode ?: cur.maintenanceMode,
                    minWithdrawal = remote.minWithdrawal ?: cur.minWithdrawal,
                    newUserBonus = remote.newUserBonus ?: cur.newUserBonus,
                    referralBonus = remote.referralBonus ?: cur.referralBonus
                )
            )
        }
    }

    fun buildAdminContentSnapshot(updatedAtMs: Long = System.currentTimeMillis()): AdminContentSnapshot {
        val s = _state.value
        return AdminContentSnapshot(
            appConfig = s.appConfig,
            adminExtra = s.adminExtra,
            banners = s.banners,
            homeFeaturedModes = s.homeFeaturedModes,
            gameModes = s.gameModes,
            matchBanners = s.matchBanners,
            gameHubs = s.gameHubs,
            topUpDeals = s.topUpDeals,
            challenges = s.challenges,
            ruleSections = s.ruleSections,
            paymentMethods = s.paymentMethods,
            redeemCodes = s.redeemCodes,
            earnTasks = s.earnTasks,
            staffMembers = s.staffMembers,
            playerBadges = s.playerBadges,
            leaderboard = s.leaderboard,
            noteReviews = s.noteReviews,
            supportTickets = s.supportTickets,
            disputes = s.disputes,
            updatedAtMs = updatedAtMs
        )
    }

    fun applyAdminContentSnapshot(
        snapshot: AdminContentSnapshot,
        preserveAppConfig: Boolean = false
    ) {
        _state.update { s ->
            s.copy(
                appConfig = if (preserveAppConfig) s.appConfig else snapshot.appConfig,
                adminExtra = snapshot.adminExtra,
                banners = snapshot.banners,
                homeFeaturedModes = snapshot.homeFeaturedModes,
                gameModes = snapshot.gameModes,
                matchBanners = snapshot.matchBanners,
                gameHubs = snapshot.gameHubs,
                topUpDeals = snapshot.topUpDeals,
                challenges = snapshot.challenges,
                ruleSections = snapshot.ruleSections,
                paymentMethods = snapshot.paymentMethods,
                redeemCodes = snapshot.redeemCodes,
                earnTasks = snapshot.earnTasks,
                staffMembers = snapshot.staffMembers,
                playerBadges = snapshot.playerBadges,
                leaderboard = snapshot.leaderboard,
                noteReviews = snapshot.noteReviews,
                supportTickets = snapshot.supportTickets,
                disputes = snapshot.disputes
            )
        }
    }

    fun applyRemoteAnnouncements(items: List<FsAnnouncement>) {
        if (items.isEmpty()) return
        val mapped = items.map { fs ->
            com.example.model.AnnouncementItem(
                id = fs.id,
                text = fs.text,
                isActive = fs.active,
                updatedLabel = "Live",
                detailTitle = fs.detailTitle,
                detailBody = fs.detailBody
            )
        }
        _state.update { s -> s.copy(announcements = mapped) }
    }

    fun applyRemoteTournaments(remote: List<FsTournament>) {
        if (remote.isEmpty()) return
        val mapped = remote.map { fs ->
            Tournament(
                id = fs.id,
                matchNumber = fs.matchNumber,
                gameId = fs.gameId.ifBlank { "freefire" },
                title = fs.title,
                entryFee = fs.entryFee,
                prizeLabel = fs.prizeLabel,
                maxPlayers = fs.maxPlayers.coerceAtLeast(2),
                modeId = fs.modeId,
                mode = fs.mode,
                section = fs.section,
                map = fs.map.ifBlank { "Bermuda" },
                timeLabel = fs.timeLabel,
                status = runCatching { MatchStatus.valueOf(fs.status.uppercase()) }.getOrDefault(MatchStatus.UPCOMING),
                prizeType = runCatching { PrizeType.valueOf(fs.prizeType.uppercase()) }.getOrDefault(PrizeType.SURVIVAL),
                perKillAmount = fs.perKillAmount,
                prizePool = fs.prizePool,
                prizeDistribution = fs.prizeDistribution.mapNotNull { (k, v) ->
                    k.toIntOrNull()?.let { it to v.toInt() }
                }.toMap(),
                roomId = fs.roomId,
                roomPassword = fs.roomPassword,
                description = fs.description,
                artworkKey = fs.artworkKey.ifBlank { "br" },
                fakeJoinedCount = fs.fakeJoinedCount,
                matchTypeLabel = fs.matchTypeLabel,
                bannerImageUrl = fs.bannerImageUrl,
                resultImageUrl = fs.resultImageUrl,
                resultScreenshots = fs.resultScreenshots,
                resultNote = fs.resultNote,
                customRules = fs.customRules,
                players = fs.players.map { PlayerSlot(it.userId, it.username, it.ign, it.slot) }.sortedBy { it.slot },
                results = fs.results.map { MatchResultRow(it.rank, it.username, it.ign, it.kills, it.winnings) },
                isReopened = fs.isReopened,
                refundedUserIds = fs.refundedUserIds,
                autoRenewed = fs.autoRenewed
            )
        }
        _state.update { s ->
            s.copy(tournaments = mapped.sortedByDescending { it.matchNumber })
        }
    }

    fun applyRemoteRefunds(remote: List<FsRefundItem>) {
        if (remote.isEmpty()) return
        val mapped = remote.map { fs ->
            RefundItem(
                id = fs.id,
                userId = fs.userId,
                username = fs.username,
                matchTitle = fs.matchTitle,
                amount = fs.amount,
                reason = fs.reason,
                status = fs.status.ifBlank { "Refunded" },
                timestamp = fs.timestamp.ifBlank { "Live" },
                matchId = fs.matchId,
                matchNumber = fs.matchNumber
            )
        }
        _state.update { s ->
            val remoteIds = mapped.map { it.id }.toSet()
            val localOnly = s.refunds.filterNot { it.id in remoteIds }
            s.copy(refunds = (mapped + localOnly).take(100))
        }
    }

    private fun buildNextDayMatch(source: Tournament, nextNumber: Int): Tournament {
        return source.copy(
            id = "match_${nextNumber}_${UUID.randomUUID().toString().take(4)}",
            matchNumber = nextNumber,
            status = MatchStatus.UPCOMING,
            players = emptyList(),
            results = emptyList(),
            roomId = "",
            roomPassword = "",
            resultImageUrl = "",
            resultScreenshots = emptyList(),
            resultNote = "",
            fakeJoinedCount = 0,
            isReopened = false,
            refundedUserIds = emptyList(),
            autoRenewed = false,
            timeLabel = shiftTimeLabelByOneDay(source.timeLabel)
        )
    }

    /**
     * Refunds a single player's entry fee back to their Deposit wallet (NOT Winnings wallet),
     * logs a RefundItem visible in Admin Panel -> Refunds, records a WalletTransaction,
     * sends a targeted notification only to that player, and prevents double-refunds.
     */
    fun refundMatchPlayer(matchId: String, userId: String, username: String): Pair<Tournament?, RefundItem?> {
        var updatedMatch: Tournament? = null
        var createdRefund: RefundItem? = null
        var targetEmail = ""
        val refundKey = userId.trim().ifBlank { username.trim().lowercase(Locale.ROOT) }

        _state.update { s ->
            val target = s.tournaments.find { it.id == matchId } ?: return@update s
            val alreadyRefunded = target.refundedUserIds.any {
                it.equals(refundKey, ignoreCase = true) ||
                    (username.isNotBlank() && it.equals(username.trim(), ignoreCase = true))
            }
            if (alreadyRefunded) return@update s

            val refundAmount = target.entryFee.toDouble().coerceAtLeast(0.0)
            val matchedUser = s.allUsers.find {
                (userId.isNotBlank() && it.id == userId) ||
                    it.username.equals(username, ignoreCase = true)
            }
            targetEmail = matchedUser?.email?.trim()?.lowercase().orEmpty()

            val updatedUsers = if (matchedUser != null && refundAmount > 0.0) {
                s.allUsers.map { u ->
                    if (u.id == matchedUser.id) {
                        u.copy(wallet = u.wallet.copy(deposit = u.wallet.deposit + refundAmount))
                    } else u
                }
            } else s.allUsers

            val resolvedUid = matchedUser?.id ?: userId.ifBlank { username }
            val resolvedName = matchedUser?.username ?: username
            val matchLabel = "#${target.matchNumber} ${target.title}"
            val refundItem = RefundItem(
                id = "rf_${UUID.randomUUID().toString().take(8)}",
                userId = resolvedUid,
                username = resolvedName,
                matchTitle = matchLabel,
                amount = refundAmount,
                reason = "Entry fee refunded to Deposit wallet from Result panel",
                status = "Refunded",
                timestamp = nowLabel(),
                matchId = target.id,
                matchNumber = target.matchNumber
            )
            createdRefund = refundItem

            val tx = WalletTransaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = resolvedUid,
                type = TransactionType.REFUND,
                amount = refundAmount,
                status = TransactionStatus.COMPLETED,
                title = "Entry Refund • #${target.matchNumber}",
                subtitle = "Credited to Deposit wallet • ${target.title}",
                timestampLabel = nowLabel()
            )

            val notif = AppNotification(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                title = "Entry Refunded • #${target.matchNumber}",
                message = "₹${refundAmount.toInt()} entry fee has been refunded to your Deposit wallet for ${target.title}.",
                type = NotificationType.WALLET,
                timestampLabel = "Just now",
                isRead = false,
                targetMatchId = target.id,
                targetUserIds = listOf(resolvedUid),
                targetUserEmails = if (targetEmail.isNotBlank()) listOf(targetEmail) else emptyList(),
                category = "wallet",
                severity = "success"
            )

            val updatedMatches = s.tournaments.map { m ->
                if (m.id == matchId) {
                    val nextRefunded = (m.refundedUserIds + refundKey + resolvedName).distinct()
                    val updated = m.copy(refundedUserIds = nextRefunded)
                    updatedMatch = updated
                    updated
                } else m
            }

            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(
                tournaments = updatedMatches,
                allUsers = updatedUsers,
                currentUser = updatedCurrent,
                transactions = listOf(tx) + s.transactions,
                refunds = listOf(refundItem) + s.refunds,
                notifications = listOf(notif) + s.notifications
            )
        }

        createdRefund?.let { rf ->
            logStaff("Refunded ₹${rf.amount.toInt()} entry fee to Deposit wallet for ${rf.username} (${rf.matchTitle})")
        }
        return updatedMatch to createdRefund
    }

    fun getTournamentById(matchId: String): Tournament? =
        _state.value.tournaments.find { it.id == matchId }

    fun refreshData() {
        val stamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        _state.update { s ->
            s.copy(
                leaderboard = s.leaderboard.sortedByDescending { it.totalWinnings },
                lastUpdatedLabel = stamp
            )
        }
    }

    // ---- Comprehensive Admin Panel Operations ----

    fun adjustUserWallet(userId: String, depositDelta: Double, winningsDelta: Double, bonusDelta: Double) {
        _state.update { s ->
            val updatedUsers = s.allUsers.map { u ->
                if (u.id == userId) {
                    u.copy(
                        wallet = u.wallet.copy(
                            deposit = (u.wallet.deposit + depositDelta).coerceAtLeast(0.0),
                            winnings = (u.wallet.winnings + winningsDelta).coerceAtLeast(0.0),
                            bonus = (u.wallet.bonus + bonusDelta).coerceAtLeast(0.0)
                        )
                    )
                } else u
            }
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            val netDelta = depositDelta + winningsDelta + bonusDelta
            val tx = if (netDelta != 0.0) {
                WalletTransaction(
                    id = "tx_${UUID.randomUUID().toString().take(8)}",
                    userId = userId,
                    type = if (netDelta > 0) TransactionType.DEPOSIT else TransactionType.ENTRY,
                    amount = kotlin.math.abs(netDelta),
                    status = TransactionStatus.COMPLETED,
                    title = if (netDelta > 0) "Admin Credit" else "Admin Deduction",
                    subtitle = "Manual wallet adjustment",
                    timestampLabel = nowLabel()
                )
            } else null
            s.copy(
                allUsers = updatedUsers,
                currentUser = updatedCurrent,
                transactions = if (tx != null) listOf(tx) + s.transactions else s.transactions
            )
        }
    }

    fun toggleUserAdmin(userId: String) {
        _state.update { s ->
            val updatedUsers = s.allUsers.map { u ->
                if (u.id == userId) u.copy(isAdmin = AuthAccountStore.isAdminEmail(u.email)) else u
            }
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(allUsers = updatedUsers, currentUser = updatedCurrent)
        }
    }

    fun toggleGameMode(modeId: String) {
        _state.update { s ->
            s.copy(gameModes = s.gameModes.map { if (it.id == modeId) it.copy(isEnabled = !it.isEnabled) else it })
        }
    }

    fun addGameMode(
        title: String,
        category: String,
        artworkKey: String,
        customImageUrl: String = "",
        homeModeId: String = "home_mode_1"
    ) {
        if (title.isBlank()) return
        val cleanCat = category.trim().ifBlank { "General" }
        _state.update { s ->
            val maxOrder = s.gameModes.maxOfOrNull { it.order } ?: 0
            val id = title.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "mode" } + "_${System.currentTimeMillis().toString().takeLast(4)}"
            val item = GameMode(
                id = id,
                gameId = "freefire",
                title = title.trim().uppercase(),
                subtitle = cleanCat,
                category = cleanCat,
                artworkKey = artworkKey,
                order = maxOrder + 1,
                isEnabled = true,
                customImageUrl = customImageUrl.trim(),
                homeModeId = homeModeId.ifBlank { "home_mode_1" }
            )
            s.copy(gameModes = (s.gameModes + item).sortedBy { it.order })
        }
        logStaff("Added game category: ${title.trim().uppercase()}")
    }

    fun updateGameMode(
        modeId: String,
        title: String,
        category: String,
        artworkKey: String,
        customImageUrl: String,
        isEnabled: Boolean,
        homeModeId: String = "home_mode_1"
    ) {
        if (title.isBlank()) return
        val cleanCat = category.trim().ifBlank { "General" }
        _state.update { s ->
            s.copy(
                gameModes = s.gameModes.map { m ->
                    if (m.id == modeId) {
                        m.copy(
                            title = title.trim().uppercase(),
                            subtitle = cleanCat,
                            category = cleanCat,
                            artworkKey = artworkKey,
                            customImageUrl = customImageUrl.trim(),
                            isEnabled = isEnabled,
                            homeModeId = homeModeId.ifBlank { m.homeModeId }
                        )
                    } else m
                }
            )
        }
        logStaff("Updated game category: ${title.trim().uppercase()}")
    }

    fun moveGameMode(modeId: String, moveUp: Boolean) {
        _state.update { s ->
            val sorted = s.gameModes.sortedBy { it.order }.toMutableList()
            val idx = sorted.indexOfFirst { it.id == modeId }
            if (idx == -1) return@update s
            val swapIdx = if (moveUp) idx - 1 else idx + 1
            if (swapIdx !in sorted.indices) return@update s
            val tmp = sorted[idx]
            sorted[idx] = sorted[swapIdx]
            sorted[swapIdx] = tmp
            val reindexed = sorted.mapIndexed { i, gm -> gm.copy(order = i + 1) }
            s.copy(gameModes = reindexed)
        }
    }

    fun deleteGameMode(modeId: String) {
        _state.update { s ->
            val remaining = s.gameModes.filterNot { it.id == modeId }
                .sortedBy { it.order }
                .mapIndexed { i, gm -> gm.copy(order = i + 1) }
            s.copy(gameModes = remaining)
        }
        logStaff("Deleted game category")
    }

    fun toggleGameHub(hubId: String) {
        _state.update { s ->
            s.copy(gameHubs = s.gameHubs.map { if (it.id == hubId) it.copy(isLive = !it.isLive) else it })
        }
    }

    fun addGameHub(name: String, description: String, artworkKey: String) {
        if (name.isBlank()) return
        _state.update { s ->
            val hub = GameHubItem("hub_${UUID.randomUUID().toString().take(6)}", name.trim().uppercase(), description.trim(), artworkKey, true)
            s.copy(gameHubs = s.gameHubs + hub)
        }
    }

    fun fillMatchSlot(matchId: String, username: String, ign: String) {
        if (username.isBlank() || ign.isBlank()) return
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { m ->
                    if (m.id == matchId && !m.isFull) {
                        val taken = m.players.map { it.slot }.toSet()
                        val slotNum = (1..m.maxPlayers).first { it !in taken }
                        val newPlayer = PlayerSlot("manual_${UUID.randomUUID().toString().take(6)}", username.trim(), ign.trim(), slotNum)
                        m.copy(players = (m.players + newPlayer).sortedBy { it.slot })
                    } else m
                }
            )
        }
    }

    fun removeMatchSlot(matchId: String, slot: Int) {
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { m ->
                    if (m.id == matchId) m.copy(players = m.players.filterNot { it.slot == slot }) else m
                }
            )
        }
    }

    fun addOrUpdateMatchResult(matchId: String, rank: Int, username: String, ign: String, kills: Int, winnings: Int) {
        if (username.isBlank()) return
        val safeWinnings = winnings.coerceAtLeast(0)
        _state.update { s ->
            val target = s.tournaments.find { it.id == matchId } ?: return@update s
            val otherTotal = target.results
                .filterNot { it.rank == rank && it.username.equals(username, true) }
                .sumOf { it.winnings.coerceAtLeast(0) }
            if (otherTotal + safeWinnings > target.prizePool) {
                return@update s
            }
            val updatedMatches = s.tournaments.map { m ->
                if (m.id == matchId) {
                    val filtered = m.results.filterNot { it.rank == rank && it.username.equals(username, true) }
                    val row = MatchResultRow(rank, username.trim(), ign.trim().ifEmpty { username.trim() }, kills, safeWinnings)
                    m.copy(
                        results = (filtered + row).sortedBy { it.rank },
                        status = MatchStatus.COMPLETED
                    )
                } else m
            }
            val updatedUsers = if (winnings > 0) {
                s.allUsers.map { u ->
                    if (u.username.equals(username.trim(), true)) {
                        u.copy(
                            wallet = u.wallet.copy(winnings = u.wallet.winnings + winnings),
                            stats = u.stats.copy(
                                totalKills = u.stats.totalKills + kills,
                                totalWins = u.stats.totalWins + if (rank == 1) 1 else 0,
                                totalWinnings = u.stats.totalWinnings + winnings
                            )
                        )
                    } else u
                }
            } else s.allUsers
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(tournaments = updatedMatches, allUsers = updatedUsers, currentUser = updatedCurrent)
        }
    }

    fun saveAnnouncement(text: String, detailTitle: String = "", detailBody: String = "") {
        val shortText = text.trim().ifBlank { detailTitle.trim() }
        if (shortText.isBlank()) return
        _state.update { s ->
            val item = AnnouncementItem(
                id = "ann_${UUID.randomUUID().toString().take(6)}",
                text = shortText,
                isActive = true,
                updatedLabel = nowLabel(),
                detailTitle = detailTitle.trim(),
                detailBody = detailBody.trim()
            )
            s.copy(announcements = listOf(item) + s.announcements.map { it.copy(isActive = false) })
        }
    }

    fun updateAnnouncement(
        id: String,
        text: String,
        detailTitle: String = "",
        detailBody: String = "",
        setActive: Boolean = true
    ) {
        val shortText = text.trim().ifBlank { detailTitle.trim() }
        if (shortText.isBlank()) return
        _state.update { s ->
            s.copy(
                announcements = s.announcements.map { ann ->
                    when {
                        ann.id == id -> ann.copy(
                            text = shortText,
                            detailTitle = if (detailTitle.isNotBlank() || detailBody.isNotBlank()) detailTitle.trim() else ann.detailTitle,
                            detailBody = if (detailTitle.isNotBlank() || detailBody.isNotBlank()) detailBody.trim() else ann.detailBody,
                            isActive = if (setActive) true else ann.isActive,
                            updatedLabel = nowLabel()
                        )
                        setActive -> ann.copy(isActive = false)
                        else -> ann
                    }
                }
            )
        }
    }

    fun toggleAnnouncementActive(id: String) {
        _state.update { s ->
            val target = s.announcements.find { it.id == id } ?: return@update s
            val nextActive = !target.isActive
            s.copy(
                announcements = s.announcements.map { ann ->
                    if (ann.id == id) ann.copy(isActive = nextActive, updatedLabel = nowLabel())
                    else if (nextActive) ann.copy(isActive = false)
                    else ann
                }
            )
        }
    }

    fun setActiveAnnouncement(id: String) {
        _state.update { s ->
            s.copy(announcements = s.announcements.map { it.copy(isActive = it.id == id) })
        }
    }

    fun deleteAnnouncement(id: String) {
        _state.update { s -> s.copy(announcements = s.announcements.filterNot { it.id == id }) }
    }

    fun addHomeBanner(title: String, highlight: String, subtitle: String, badge: String) {
        if (highlight.isBlank()) return
        _state.update { s ->
            val b = BannerItem("bn_${UUID.randomUUID().toString().take(6)}", title.trim().ifEmpty { "WELCOME TO" }, highlight.trim().uppercase(), subtitle.trim(), false, badge.trim().ifEmpty { "LIVE" }, true)
            s.copy(banners = (listOf(b) + s.banners).sortedBy { it.order })
        }
    }

    fun addSliderBanner(title: String, imageUrl: String, linkUrl: String, order: Int) {
        if (title.isBlank() && imageUrl.isBlank()) return
        val cleanTitle = title.trim().ifEmpty { "PROMO BANNER" }
        val b = BannerItem(
            id = "bn_${UUID.randomUUID().toString().take(6)}",
            title = cleanTitle,
            highlight = cleanTitle.uppercase(),
            subtitle = if (linkUrl.isNotBlank()) linkUrl.trim() else "",
            isPromoWhatsapp = linkUrl.contains("whatsapp", true) || title.contains("whatsapp", true),
            badgeText = "PROMO",
            isActive = true,
            imageUrl = imageUrl.trim(),
            linkUrl = linkUrl.trim(),
            order = order.coerceAtLeast(0)
        )
        _state.update { s ->
            s.copy(banners = (s.banners + b).sortedBy { it.order })
        }
        logStaff("Added slider banner: $cleanTitle")
    }

    fun toggleHomeBanner(id: String) {
        _state.update { s -> s.copy(banners = s.banners.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }) }
    }

    fun deleteHomeBanner(id: String) {
        _state.update { s -> s.copy(banners = s.banners.filterNot { it.id == id }) }
    }

    fun addMatchBanner(title: String, subtitle: String, tag: String, artworkKey: String) {
        if (title.isBlank()) return
        _state.update { s ->
            val mb = MatchBannerItem("mb_${UUID.randomUUID().toString().take(6)}", title.trim(), subtitle.trim(), tag.trim().ifEmpty { "LIVE" }, artworkKey, true)
            s.copy(matchBanners = listOf(mb) + s.matchBanners)
        }
    }

    fun toggleMatchBanner(id: String) {
        _state.update { s -> s.copy(matchBanners = s.matchBanners.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }) }
    }

    fun deleteMatchBanner(id: String) {
        _state.update { s -> s.copy(matchBanners = s.matchBanners.filterNot { it.id == id }) }
    }

    fun addTopUpDeal(priceRupees: Int, bonusCoins: Int, badge: String) {
        if (priceRupees <= 0) return
        _state.update { s ->
            val deal = TopUpDeal("deal_${UUID.randomUUID().toString().take(6)}", priceRupees + bonusCoins, priceRupees, bonusCoins, badge.trim().ifEmpty { "BEST" }, true)
            s.copy(topUpDeals = s.topUpDeals + deal)
        }
    }

    fun toggleTopUpDeal(id: String) {
        _state.update { s -> s.copy(topUpDeals = s.topUpDeals.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }) }
    }

    fun deleteTopUpDeal(id: String) {
        _state.update { s -> s.copy(topUpDeals = s.topUpDeals.filterNot { it.id == id }) }
    }

    fun addChallenge(title: String, mode: String, entryFee: Int, reward: Int, challenger: String) {
        if (title.isBlank()) return
        _state.update { s ->
            val item = ChallengeItem("ch_${UUID.randomUUID().toString().take(6)}", title.trim(), mode.trim().ifEmpty { "CS 1V1" }, entryFee, reward, challenger.trim().ifEmpty { "Admin" }, "Open")
            s.copy(challenges = listOf(item) + s.challenges)
        }
    }

    fun toggleChallengeStatus(id: String) {
        _state.update { s ->
            s.copy(challenges = s.challenges.map {
                if (it.id == id) it.copy(status = if (it.status == "Open") "Completed" else "Open") else it
            })
        }
    }

    fun deleteChallenge(id: String) {
        _state.update { s -> s.copy(challenges = s.challenges.filterNot { it.id == id }) }
    }

    fun updateTransactionStatus(txId: String, newStatus: TransactionStatus) {
        _state.update { s ->
            val target = s.transactions.find { it.id == txId } ?: return@update s
            val prevStatus = target.status
            val updatedTxs = s.transactions.map { if (it.id == txId) it.copy(status = newStatus) else it }
            var updatedUsers = s.allUsers
            // If approving a pending deposit -> credit user's deposit wallet
            if (target.type == TransactionType.DEPOSIT && prevStatus != TransactionStatus.COMPLETED && newStatus == TransactionStatus.COMPLETED) {
                updatedUsers = s.allUsers.map { u ->
                    if (u.id == target.userId) u.copy(wallet = u.wallet.copy(deposit = u.wallet.deposit + target.amount)) else u
                }
            }
            // If rejecting/failing a pending withdrawal -> refund user's winnings wallet
            if (target.type == TransactionType.WITHDRAW && prevStatus == TransactionStatus.PENDING && newStatus == TransactionStatus.FAILED) {
                updatedUsers = s.allUsers.map { u ->
                    if (u.id == target.userId) u.copy(wallet = u.wallet.copy(winnings = u.wallet.winnings + target.amount)) else u
                }
            }
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(transactions = updatedTxs, allUsers = updatedUsers, currentUser = updatedCurrent)
        }
    }

    fun addOrUpdateLeaderboard(username: String, ign: String, winnings: Int, kills: Int, wins: Int) {
        if (username.isBlank()) return
        _state.update { s ->
            val existing = s.leaderboard.find { it.username.equals(username.trim(), true) }
            val next = if (existing != null) {
                s.leaderboard.map {
                    if (it.id == existing.id) it.copy(ign = ign.trim().ifEmpty { it.ign }, totalWinnings = winnings, totalKills = kills, totalWins = wins) else it
                }
            } else {
                s.leaderboard + LeaderboardEntry("lb_${UUID.randomUUID().toString().take(6)}", username.trim(), ign.trim().ifEmpty { username.trim() }, winnings, kills, wins, wins + 5)
            }
            s.copy(leaderboard = next.sortedByDescending { it.totalWinnings })
        }
    }

    fun deleteLeaderboardEntry(id: String) {
        _state.update { s -> s.copy(leaderboard = s.leaderboard.filterNot { it.id == id }) }
    }

    fun deleteRule(sectionKey: String, ruleIndex: Int) {
        _state.update { s ->
            s.copy(
                ruleSections = s.ruleSections.map { sec ->
                    if (sec.key == sectionKey) sec.copy(rules = sec.rules.filterIndexed { idx, _ -> idx != ruleIndex }) else sec
                }
            )
        }
    }

    fun replySupportTicket(ticketId: String, reply: String, markResolved: Boolean) {
        _state.update { s ->
            s.copy(
                supportTickets = s.supportTickets.map { t ->
                    if (t.id == ticketId) t.copy(reply = reply.trim(), isResolved = markResolved) else t
                }
            )
        }
    }

    fun updateAppConfig(config: AppConfig) {
        _state.update { s -> s.copy(appConfig = config) }
    }

    fun updateAllAppLinks(config: AppConfig, bannerLinks: Map<String, String>) {
        _state.update { s ->
            val updatedBanners = s.banners.map { b ->
                if (bannerLinks.containsKey(b.id)) {
                    b.copy(linkUrl = bannerLinks[b.id].orEmpty().trim())
                } else b
            }
            s.copy(
                appConfig = config,
                banners = updatedBanners
            )
        }
        logStaff("Updated App Links & Banner URLs")
    }

    // ---- Extended Dark-Maroon Admin Console Operations ----

    private fun logStaff(action: String, staffName: String = "Super Admin") {
        val log = StaffActivityLog("sa_${UUID.randomUUID().toString().take(6)}", staffName, action, "Just now")
        _state.update { s -> s.copy(staffActivities = listOf(log) + s.staffActivities) }
    }

    fun updateNoteReviewStatus(id: String, status: String) {
        _state.update { s ->
            s.copy(noteReviews = s.noteReviews.map { if (it.id == id) it.copy(status = status) else it })
        }
        logStaff("Marked note review $status")
    }

    fun addNoteReview(username: String, matchTitle: String, note: String) {
        if (username.isBlank() || note.isBlank()) return
        val item = NoteReviewItem("nr_${UUID.randomUUID().toString().take(6)}", username.trim(), matchTitle.trim().ifEmpty { "Custom Match" }, note.trim(), "Pending", "Just now")
        _state.update { s -> s.copy(noteReviews = listOf(item) + s.noteReviews) }
    }

    fun processRefund(id: String, approve: Boolean) {
        _state.update { s ->
            val target = s.refunds.find { it.id == id } ?: return@update s
            val newStatus = if (approve) "Refunded" else "Rejected"
            val updatedRefunds = s.refunds.map { if (it.id == id) it.copy(status = newStatus) else it }
            var updatedUsers = s.allUsers
            var updatedTxs = s.transactions
            if (approve && target.status == "Pending") {
                updatedUsers = s.allUsers.map { u ->
                    if (u.id == target.userId || u.username.equals(target.username, true)) {
                        u.copy(wallet = u.wallet.copy(deposit = u.wallet.deposit + target.amount))
                    } else u
                }
                val tx = WalletTransaction(
                    id = "tx_${UUID.randomUUID().toString().take(8)}",
                    userId = target.userId,
                    type = TransactionType.REFUND,
                    amount = target.amount,
                    status = TransactionStatus.COMPLETED,
                    title = "Refund: ${target.matchTitle}",
                    subtitle = target.reason,
                    timestampLabel = nowLabel()
                )
                updatedTxs = listOf(tx) + updatedTxs
            }
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(refunds = updatedRefunds, allUsers = updatedUsers, currentUser = updatedCurrent, transactions = updatedTxs)
        }
        logStaff(if (approve) "Approved refund" else "Rejected refund")
    }

    fun addRefundRequest(username: String, matchTitle: String, amount: Double, reason: String) {
        if (username.isBlank() || amount <= 0.0) return
        val uid = _state.value.allUsers.find { it.username.equals(username.trim(), true) }?.id ?: "u_1"
        val item = RefundItem("rf_${UUID.randomUUID().toString().take(6)}", uid, username.trim(), matchTitle.trim().ifEmpty { "Match" }, amount, reason.trim().ifEmpty { "Admin refund" }, "Pending", "Just now")
        _state.update { s -> s.copy(refunds = listOf(item) + s.refunds) }
    }

    fun togglePaymentMethod(id: String) {
        _state.update { s ->
            s.copy(paymentMethods = s.paymentMethods.map { if (it.id == id) it.copy(isEnabled = !it.isEnabled) else it })
        }
    }

    fun addPaymentMethod(name: String, category: String, details: String, minAmount: Int) {
        if (name.isBlank()) return
        val item = PaymentMethodConfig("pm_${UUID.randomUUID().toString().take(6)}", name.trim(), category, details.trim(), minAmount.coerceAtLeast(10), true)
        _state.update { s -> s.copy(paymentMethods = s.paymentMethods + item) }
        logStaff("Added payment method: ${name.trim()}")
    }

    fun deletePaymentMethod(id: String) {
        _state.update { s -> s.copy(paymentMethods = s.paymentMethods.filterNot { it.id == id }) }
    }

    fun updatePaymentRequestStatus(id: String, approve: Boolean) {
        _state.update { s ->
            val target = s.paymentRequests.find { it.id == id } ?: return@update s
            val newStatus = if (approve) "Approved" else "Rejected"
            val updatedReqs = s.paymentRequests.map { if (it.id == id) it.copy(status = newStatus) else it }
            var updatedUsers = s.allUsers
            var updatedTxs = s.transactions
            if (approve && target.status == "Pending") {
                updatedUsers = s.allUsers.map { u ->
                    if (u.username.equals(target.username, true)) {
                        u.copy(wallet = u.wallet.copy(deposit = u.wallet.deposit + target.amount))
                    } else u
                }
                val tx = WalletTransaction(
                    id = "tx_${UUID.randomUUID().toString().take(8)}",
                    userId = "u_1",
                    type = TransactionType.DEPOSIT,
                    amount = target.amount,
                    status = TransactionStatus.COMPLETED,
                    title = "${target.channel} Deposit Approved",
                    subtitle = "UTR: ${target.utrOrRef} • ${target.username}",
                    timestampLabel = nowLabel()
                )
                updatedTxs = listOf(tx) + updatedTxs
            }
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(paymentRequests = updatedReqs, allUsers = updatedUsers, currentUser = updatedCurrent, transactions = updatedTxs)
        }
        logStaff(if (approve) "Approved payment request" else "Rejected payment request")
    }

    fun addRedeemCode(code: String, value: Int, maxUses: Int) {
        if (code.isBlank() || value <= 0) return
        val item = RedeemCodeItem("rc_${UUID.randomUUID().toString().take(6)}", code.trim().uppercase(), value, maxUses.coerceAtLeast(1), 0, true)
        _state.update { s -> s.copy(redeemCodes = listOf(item) + s.redeemCodes) }
        logStaff("Created redeem code ${code.trim().uppercase()}")
    }

    fun toggleRedeemCode(id: String) {
        _state.update { s -> s.copy(redeemCodes = s.redeemCodes.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }) }
    }

    fun deleteRedeemCode(id: String) {
        _state.update { s -> s.copy(redeemCodes = s.redeemCodes.filterNot { it.id == id }) }
    }

    fun addEarnTask(title: String, reward: Int, description: String) {
        if (title.isBlank() || reward <= 0) return
        val item = EarnTaskItem("et_${UUID.randomUUID().toString().take(6)}", title.trim(), reward, description.trim(), true)
        _state.update { s -> s.copy(earnTasks = listOf(item) + s.earnTasks) }
        logStaff("Added earn task: ${title.trim()}")
    }

    fun toggleEarnTask(id: String) {
        _state.update { s -> s.copy(earnTasks = s.earnTasks.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }) }
    }

    fun deleteEarnTask(id: String) {
        _state.update { s -> s.copy(earnTasks = s.earnTasks.filterNot { it.id == id }) }
    }

    fun addStaffMember(name: String, role: String, email: String, commissionRate: Int) {
        if (name.isBlank() && email.isBlank()) return
        val resolvedName = name.trim().ifBlank { email.trim().substringBefore("@").replaceFirstChar { it.uppercase() } }
        val item = StaffMember("st_${UUID.randomUUID().toString().take(6)}", resolvedName, role.ifBlank { "Staff" }, email.trim(), commissionRate.coerceIn(0, 50), 0, true)
        _state.update { s -> s.copy(staffMembers = listOf(item) + s.staffMembers) }
        logStaff("Added staff member: $resolvedName")
    }

    fun addOrUpdateStaffMember(
        id: String?,
        name: String,
        email: String,
        permissions: Set<String>,
        allowedCategories: Set<String>
    ): Result<String> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid Gmail address."))
        }
        val existingUser = _state.value.allUsers.find { it.email.equals(cleanEmail, ignoreCase = true) }
        val resolvedName = name.trim()
            .ifBlank { existingUser?.username ?: cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() } }

        var isUpdate = false
        _state.update { s ->
            val targetId = id ?: s.staffMembers.find { it.email.equals(cleanEmail, ignoreCase = true) }?.id
            if (targetId != null) {
                isUpdate = true
                s.copy(
                    staffMembers = s.staffMembers.map { st ->
                        if (st.id == targetId) st.copy(
                            name = resolvedName,
                            email = cleanEmail,
                            role = "staff",
                            permissions = permissions,
                            allowedCategories = allowedCategories,
                            isActive = true
                        ) else st
                    }
                )
            } else {
                val created = StaffMember(
                    id = "st_${UUID.randomUUID().toString().take(6)}",
                    name = resolvedName,
                    role = "staff",
                    email = cleanEmail,
                    commissionRate = 5,
                    totalEarned = 0,
                    isActive = true,
                    permissions = permissions,
                    allowedCategories = allowedCategories
                )
                s.copy(staffMembers = listOf(created) + s.staffMembers)
            }
        }
        logStaff(if (isUpdate) "Updated staff permissions: $resolvedName" else "Added staff: $resolvedName ($cleanEmail)")
        return Result.success(if (isUpdate) "Staff updated for $resolvedName" else "Added $resolvedName as staff")
    }

    fun removeStaffMember(id: String) {
        val removed = _state.value.staffMembers.find { it.id == id }
        _state.update { s -> s.copy(staffMembers = s.staffMembers.filterNot { it.id == id }) }
        if (removed != null) logStaff("Removed staff: ${removed.name}")
    }

    fun toggleStaffMember(id: String) {
        _state.update { s -> s.copy(staffMembers = s.staffMembers.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }) }
    }

    fun updateStaffCommission(id: String, rate: Int) {
        _state.update { s ->
            s.copy(staffMembers = s.staffMembers.map { if (it.id == id) it.copy(commissionRate = rate.coerceIn(0, 50)) else it })
        }
        logStaff("Updated staff commission to $rate%")
    }

    fun adjustStaffWallet(staffId: String, amount: Double, isAddMoney: Boolean, note: String) {
        if (amount <= 0.0) return
        val cleanNote = note.trim()
        var staffName = ""
        _state.update { s ->
            val target = s.staffMembers.find { it.id == staffId } ?: return@update s
            staffName = target.name
            val updatedStaff = s.staffMembers.map { st ->
                if (st.id == staffId) {
                    if (isAddMoney) {
                        st.copy(
                            walletBalance = st.walletBalance + amount,
                            totalEarned = st.totalEarned + amount.toInt()
                        )
                    } else {
                        st.copy(
                            walletBalance = (st.walletBalance - amount).coerceAtLeast(0.0),
                            dueAmount = st.dueAmount + amount
                        )
                    }
                } else st
            }
            val tx = StaffWalletTx(
                id = "stx_${UUID.randomUUID().toString().take(8)}",
                staffId = staffId,
                title = if (isAddMoney) "Add Money" else "Due Deducted",
                amount = amount,
                isCredit = isAddMoney,
                note = cleanNote.ifBlank { if (isAddMoney) "Added by Owner Admin" else "Due marked by Owner Admin" },
                timestamp = nowLabel()
            )
            s.copy(
                staffMembers = updatedStaff,
                staffWalletTxs = listOf(tx) + s.staffWalletTxs
            )
        }
        if (staffName.isNotBlank()) {
            logStaff(
                action = if (isAddMoney) "Added ₹${amount.toInt()} to $staffName wallet" else "Marked ₹${amount.toInt()} due on $staffName",
                staffName = staffName
            )
        }
    }

    fun setStaffCommissionRate(staffId: String, category: String, perKill: Double, perMatch: Double) {
        val cleanCat = category.trim().uppercase(Locale.ROOT)
        if (cleanCat.isBlank()) return
        val safeKill = perKill.coerceAtLeast(0.0)
        val safeMatch = perMatch.coerceAtLeast(0.0)
        var staffName = ""
        _state.update { s ->
            val target = s.staffMembers.find { it.id == staffId } ?: return@update s
            staffName = target.name
            val updatedStaff = s.staffMembers.map { st ->
                if (st.id == staffId) {
                    val others = st.categoryRates.filterNot { it.category.equals(cleanCat, ignoreCase = true) }
                    val newList = (others + StaffCommissionRate(cleanCat, safeKill, safeMatch)).sortedBy { it.category }
                    st.copy(categoryRates = newList)
                } else st
            }
            s.copy(staffMembers = updatedStaff)
        }
        if (staffName.isNotBlank()) {
            logStaff("Set $cleanCat rate (₹$safeKill/kill, ₹$safeMatch/match) for $staffName", staffName = staffName)
        }
    }

    fun processStaffWithdrawal(id: String, approve: Boolean) {
        _state.update { s ->
            val target = s.staffWithdrawals.find { it.id == id }
            val updatedWithdrawals = s.staffWithdrawals.map {
                if (it.id == id) it.copy(status = if (approve) "Approved" else "Rejected") else it
            }
            val updatedStaff = if (approve && target != null && target.status != "Approved") {
                s.staffMembers.map { st ->
                    if (st.name.equals(target.staffName, ignoreCase = true)) {
                        st.copy(
                            totalWithdrawn = st.totalWithdrawn + target.amount,
                            walletBalance = (st.walletBalance - target.amount).coerceAtLeast(0.0)
                        )
                    } else st
                }
            } else s.staffMembers
            val newTx = if (approve && target != null && target.status != "Approved") {
                val staffObj = s.staffMembers.find { it.name.equals(target.staffName, ignoreCase = true) }
                if (staffObj != null) {
                    listOf(
                        StaffWalletTx(
                            id = "stx_${UUID.randomUUID().toString().take(8)}",
                            staffId = staffObj.id,
                            title = "Withdrawal Approved",
                            amount = target.amount.toDouble(),
                            isCredit = false,
                            note = "Paid to ${target.upiId}",
                            timestamp = nowLabel()
                        )
                    )
                } else emptyList()
            } else emptyList()
            s.copy(
                staffWithdrawals = updatedWithdrawals,
                staffMembers = updatedStaff,
                staffWalletTxs = newTx + s.staffWalletTxs
            )
        }
        logStaff(if (approve) "Approved staff payout" else "Rejected staff payout")
    }

    fun resolveDispute(id: String, winner: String) {
        _state.update { s ->
            s.copy(disputes = s.disputes.map {
                if (it.id == id) it.copy(status = "Resolved", winner = winner) else it
            })
        }
        logStaff("Resolved dispute in favor of $winner")
    }

    fun addPlayerBadge(username: String, badgeTitle: String, colorHex: Long) {
        if (username.isBlank() || badgeTitle.isBlank()) return
        val item = PlayerBadgeItem("pb_${UUID.randomUUID().toString().take(6)}", username.trim(), badgeTitle.trim(), colorHex)
        _state.update { s -> s.copy(playerBadges = listOf(item) + s.playerBadges) }
        logStaff("Awarded '$badgeTitle' badge to $username")
    }

    fun deletePlayerBadge(id: String) {
        _state.update { s -> s.copy(playerBadges = s.playerBadges.filterNot { it.id == id }) }
    }

    fun updateAdminExtra(extra: AdminSettingsExtra) {
        _state.update { s -> s.copy(adminExtra = extra) }
        logStaff("Updated platform payment/alert settings")
    }

    fun broadcastRoomAlert(match: Tournament): Pair<String, String> {
        val (targetUserIds, targetUserEmails) = getRoomNotificationTargets(match.id)
        val title = "Room Alert: #${match.matchNumber}"
        val msg = if (match.roomId.isNotBlank()) {
            "Room ID: ${match.roomId} | Pass: ${match.roomPassword} — Join ${match.title} now!"
        } else {
            "${match.title} starts at ${match.timeLabel}. Get ready in the lobby!"
        }
        sendNotification(
            title = title,
            message = msg,
            type = NotificationType.ROOM_CREDS,
            targetMatchId = match.id,
            targetUserIds = targetUserIds,
            targetUserEmails = targetUserEmails
        )
        logStaff("Sent room alert for Match #${match.matchNumber} to ${targetUserIds.size} joined player(s)")
        return title to msg
    }

    // ---- Manage Matches Table Bulk & Row Actions ----

    private fun shiftTimeLabelByOneDay(label: String): String {
        val patterns = listOf(
            "dd MMM yyyy, h:mm a",
            "MM/dd/yyyy, h:mm a",
            "dd/MM/yyyy 'at' hh:mm a",
            "dd/MM/yyyy, hh:mm a"
        )
        for (p in patterns) {
            try {
                val fmt = SimpleDateFormat(p, Locale.US).apply { isLenient = true }
                val parsed = fmt.parse(label.trim())
                if (parsed != null) {
                    val cal = java.util.Calendar.getInstance().apply {
                        time = parsed
                        add(java.util.Calendar.DAY_OF_MONTH, 1)
                    }
                    return fmt.format(cal.time)
                }
            } catch (_: Exception) {}
        }
        val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_MONTH, 1) }
        return SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.US).format(cal.time)
    }

    fun cancelMatchWithRefund(matchId: String): Int {
        var refundedPlayers = 0
        _state.update { s ->
            val target = s.tournaments.find { it.id == matchId } ?: return@update s
            if (target.status == MatchStatus.CANCELLED) return@update s
            var updatedUsers = s.allUsers
            var updatedTxs = s.transactions
            if (target.entryFee > 0 && target.players.isNotEmpty()) {
                val refundMap = target.players.groupingBy { it.userId }.eachCount()
                refundedPlayers = target.players.size
                updatedUsers = s.allUsers.map { u ->
                    val count = refundMap[u.id] ?: 0
                    if (count > 0) {
                        u.copy(wallet = u.wallet.copy(deposit = u.wallet.deposit + (count * target.entryFee)))
                    } else u
                }
                val refundTxs = target.players.map { p ->
                    WalletTransaction(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = p.userId,
                        type = TransactionType.REFUND,
                        amount = target.entryFee.toDouble(),
                        status = TransactionStatus.COMPLETED,
                        title = "Cancelled: #${target.matchNumber}",
                        subtitle = "Auto-refund for ${target.title}",
                        timestampLabel = nowLabel()
                    )
                }
                updatedTxs = refundTxs + updatedTxs
            }
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(
                tournaments = s.tournaments.map {
                    if (it.id == matchId) it.copy(status = MatchStatus.CANCELLED) else it
                },
                allUsers = updatedUsers,
                currentUser = updatedCurrent,
                transactions = updatedTxs
            )
        }
        logStaff("Cancelled match with auto-refund ($refundedPlayers players)")
        return refundedPlayers
    }

    fun cancelAllActiveMatchesWithRefund(): Int {
        val activeIds = _state.value.tournaments
            .filter { it.status == MatchStatus.UPCOMING || it.status == MatchStatus.ONGOING }
            .map { it.id }
        activeIds.forEach { cancelMatchWithRefund(it) }
        return activeIds.size
    }

    fun deleteMatchesByStatus(status: MatchStatus): Int {
        var removed = 0
        _state.update { s ->
            val next = s.tournaments.filterNot { it.status == status }
            removed = s.tournaments.size - next.size
            s.copy(tournaments = next)
        }
        if (removed > 0) {
            logStaff("Deleted $removed ${status.label} matches")
        }
        return removed
    }

    fun duplicateMatch(matchId: String) {
        _state.update { s ->
            val source = s.tournaments.find { it.id == matchId } ?: return@update s
            val nextNumber = (s.tournaments.maxOfOrNull { it.matchNumber } ?: 400) + 1
            val copyMatch = source.copy(
                id = "match_${nextNumber}_${UUID.randomUUID().toString().take(4)}",
                matchNumber = nextNumber,
                title = source.title,
                status = MatchStatus.UPCOMING,
                players = emptyList(),
                results = emptyList(),
                roomId = "",
                roomPassword = "",
                timeLabel = shiftTimeLabelByOneDay(source.timeLabel)
            )
            s.copy(tournaments = listOf(copyMatch) + s.tournaments)
        }
        logStaff("Duplicated match")
    }

    fun shiftMatchByOneDay(matchId: String) {
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { m ->
                    if (m.id == matchId) m.copy(timeLabel = shiftTimeLabelByOneDay(m.timeLabel)) else m
                }
            )
        }
        logStaff("Rescheduled match +1 day")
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
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { m ->
                    if (m.id == matchId) {
                        val safeSlots = maxPlayers.coerceAtLeast(2)
                        m.copy(
                            title = title.trim().ifEmpty { m.title },
                            entryFee = entryFee.coerceAtLeast(0),
                            prizePool = prizePool.coerceAtLeast(0),
                            perKillAmount = perKill.coerceAtLeast(0),
                            prizeLabel = if (prizePool > 0) "₹$prizePool Pool" else if (perKill > 0) "₹$perKill/Kill" else m.prizeLabel,
                            maxPlayers = safeSlots,
                            map = map.trim().ifEmpty { m.map },
                            timeLabel = timeLabel.trim().ifEmpty { m.timeLabel },
                            roomId = roomId.trim(),
                            roomPassword = roomPassword.trim(),
                            status = status
                        )
                    } else m
                }
            )
        }
        logStaff("Updated match details")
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
        val safeCount = count.coerceIn(1, 20)
        val safeSlots = maxPlayers.coerceAtLeast(2)
        val baseCal = java.util.Calendar.getInstance()
        val fmt = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.US)
        _state.update { s ->
            var nextNumber = (s.tournaments.maxOfOrNull { it.matchNumber } ?: 400) + 1
            val created = (1..safeCount).map { idx ->
                val cal = (baseCal.clone() as java.util.Calendar).apply { add(java.util.Calendar.HOUR_OF_DAY, idx) }
                val num = nextNumber++
                Tournament(
                    id = "match_${num}_${UUID.randomUUID().toString().take(4)}",
                    matchNumber = num,
                    title = "${mode.title} #$num",
                    entryFee = entryFee.coerceAtLeast(0),
                    prizeLabel = if (prizePool > 0) "₹$prizePool Pool" else "₹$perKill/Kill",
                    maxPlayers = safeSlots,
                    modeId = mode.id,
                    mode = mode.title,
                    section = mode.category,
                    map = map.trim().ifBlank { "Bermuda" },
                    timeLabel = fmt.format(cal.time),
                    status = MatchStatus.UPCOMING,
                    prizeType = if (prizePool > 0) PrizeType.SURVIVAL else PrizeType.PER_KILL,
                    perKillAmount = perKill.coerceAtLeast(0),
                    prizePool = prizePool.coerceAtLeast(0),
                    artworkKey = mode.artworkKey,
                    matchTypeLabel = when {
                        mode.title.contains("SQUAD", true) -> "Squad"
                        mode.title.contains("DUO", true) -> "Duo"
                        else -> "Solo"
                    }
                )
            }
            s.copy(tournaments = created + s.tournaments)
        }
        logStaff("Quick-generated $safeCount ${mode.title} matches")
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
        val safeSlots = totalSlots.coerceAtLeast(2)
        val parsedRules = rulesText
            .lines()
            .map { it.trim().removePrefix("-").removePrefix("•").trim() }
            .filter { it.isNotEmpty() }
        val prizeLabelText = when {
            totalPrizePool > 0 -> "₹$totalPrizePool Pool"
            perKillPrize > 0 -> "₹$perKillPrize/Kill"
            else -> "₹0 Pool"
        }
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { m ->
                    if (m.id == matchId) {
                        m.copy(
                            title = title.trim().ifEmpty { m.title },
                            entryFee = entryFee.coerceAtLeast(0),
                            prizeLabel = prizeLabelText,
                            maxPlayers = safeSlots,
                            modeId = mode.id,
                            mode = mode.title,
                            section = mode.category,
                            map = map.trim().ifBlank { m.map },
                            timeLabel = timeLabel.trim().ifBlank { m.timeLabel },
                            prizeType = if (perKillPrize > 0 && totalPrizePool == 0) PrizeType.PER_KILL else PrizeType.SURVIVAL,
                            perKillAmount = perKillPrize.coerceAtLeast(0),
                            prizePool = totalPrizePool.coerceAtLeast(0),
                            prizeDistribution = prizeDistribution,
                            description = rulesText.trim(),
                            artworkKey = mode.artworkKey,
                            fakeJoinedCount = fakeJoinedCount.coerceIn(0, safeSlots),
                            matchTypeLabel = matchType.ifBlank { m.matchTypeLabel.ifBlank { "Solo" } },
                            bannerImageUrl = bannerImageUrl.trim(),
                            customRules = parsedRules
                        )
                    } else m
                }
            )
        }
        logStaff("Edited match details")
    }

    fun saveMatchRoomOnly(matchId: String, roomId: String, roomPassword: String): Tournament? {
        val cleanId = roomId.trim()
        val cleanPass = roomPassword.trim()
        var target: Tournament? = null
        _state.update { s ->
            s.copy(
                tournaments = s.tournaments.map { m ->
                    if (m.id == matchId) {
                        val updated = m.copy(roomId = cleanId, roomPassword = cleanPass)
                        target = updated
                        updated
                    } else m
                }
            )
        }
        target?.let { m ->
            if (cleanId.isNotBlank() || cleanPass.isNotBlank()) {
                val (targetUserIds, targetUserEmails) = getRoomNotificationTargets(m.id)
                sendNotification(
                    title = "Room ID & Password • #${m.matchNumber}",
                    message = "Room ID: ${cleanId.ifBlank { "-" }} | Pass: ${cleanPass.ifBlank { "-" }} — ${m.title}",
                    type = NotificationType.ROOM_CREDS,
                    targetMatchId = m.id,
                    targetUserIds = targetUserIds,
                    targetUserEmails = targetUserEmails
                )
            }
            logStaff("Updated Room ID/Pass for #${m.matchNumber}")
        }
        return target
    }

    fun saveMatchResultInfo(
        matchId: String,
        status: MatchStatus,
        resultImageUrl: String,
        note: String
    ): Pair<Tournament?, Tournament?> {
        var matchNumber = 0
        var updatedMatch: Tournament? = null
        var nextDayMatch: Tournament? = null
        _state.update { s ->
            val target = s.tournaments.find { it.id == matchId } ?: return@update s
            matchNumber = target.matchNumber
            val shouldRenew = status == MatchStatus.COMPLETED && !target.autoRenewed
            val nextNum = (s.tournaments.maxOfOrNull { it.matchNumber } ?: 400) + 1
            val createdNext = if (shouldRenew) buildNextDayMatch(target, nextNum) else null
            nextDayMatch = createdNext
            val mapped = s.tournaments.map { m ->
                if (m.id == matchId) {
                    val updated = m.copy(
                        status = status,
                        resultImageUrl = resultImageUrl.trim(),
                        resultNote = note.trim(),
                        autoRenewed = m.autoRenewed || shouldRenew
                    )
                    updatedMatch = updated
                    updated
                } else m
            }
            s.copy(
                tournaments = if (createdNext != null) listOf(createdNext) + mapped else mapped
            )
        }
        if (matchNumber > 0) {
            val extra = if (nextDayMatch != null) " • Auto-created next day #${nextDayMatch?.matchNumber}" else ""
            logStaff("Updated result & status (${status.label}) for #$matchNumber$extra")
        }
        return updatedMatch to nextDayMatch
    }

    fun updateHomeFeaturedMode(updated: HomeFeaturedMode) {
        _state.update { s ->
            s.copy(
                homeFeaturedModes = s.homeFeaturedModes.map { mode ->
                    if (mode.id == updated.id) updated else mode
                }
            )
        }
        logStaff("Updated Home Mode card: ${updated.titleTop} ${updated.titleBottom}")
    }

    fun submitBatchMatchResults(
        matchId: String,
        rows: List<MatchResultRow>,
        screenshots: List<String>,
        note: String
    ): Int {
        var totalCredited = 0
        _state.update { s ->
            val target = s.tournaments.find { it.id == matchId } ?: return@update s
            val prevByUser = target.results.associateBy { it.username.lowercase(Locale.ROOT) }
            val cleanRows = rows
                .filter { it.username.isNotBlank() }
                .map { it.copy(winnings = it.winnings.coerceAtLeast(0)) }
                .sortedWith(compareBy({ if (it.rank > 0) it.rank else Int.MAX_VALUE }, { -it.winnings }, { -it.kills }))

            val requestedTotalPrize = cleanRows.sumOf { it.winnings }
            if (requestedTotalPrize > target.prizePool) {
                totalCredited = -1
                return@update s
            }

            var updatedUsers = s.allUsers
            var updatedTxs = s.transactions
            var updatedLeaderboard = s.leaderboard.toMutableList()
            val newNotifs = mutableListOf<AppNotification>()

            cleanRows.forEach { row ->
                val prev = prevByUser[row.username.lowercase(Locale.ROOT)]
                val winDelta = row.winnings - (prev?.winnings ?: 0)
                val killsDelta = row.kills - (prev?.kills ?: 0)
                val prevWon = (prev?.rank ?: 0) == 1
                val nowWon = row.rank == 1
                val winCountDelta = (if (nowWon) 1 else 0) - (if (prevWon) 1 else 0)

                if (winDelta > 0) totalCredited += winDelta

                val matchedUser = updatedUsers.find {
                    it.username.equals(row.username, ignoreCase = true) ||
                        it.ign.equals(row.ign, ignoreCase = true)
                }

                if (matchedUser != null && (winDelta != 0 || killsDelta != 0 || winCountDelta != 0)) {
                    updatedUsers = updatedUsers.map { u ->
                        if (u.id == matchedUser.id) {
                            u.copy(
                                wallet = u.wallet.copy(
                                    winnings = (u.wallet.winnings + winDelta).coerceAtLeast(0.0)
                                ),
                                stats = u.stats.copy(
                                    totalKills = (u.stats.totalKills + killsDelta).coerceAtLeast(0),
                                    totalWins = (u.stats.totalWins + winCountDelta).coerceAtLeast(0),
                                    totalWinnings = (u.stats.totalWinnings + winDelta).coerceAtLeast(0)
                                )
                            )
                        } else u
                    }
                    if (winDelta > 0) {
                        updatedTxs = listOf(
                            WalletTransaction(
                                id = "tx_${UUID.randomUUID().toString().take(8)}",
                                userId = matchedUser.id,
                                type = TransactionType.WIN,
                                amount = winDelta.toDouble(),
                                status = TransactionStatus.COMPLETED,
                                title = "Prize Won • Match #${target.matchNumber}",
                                subtitle = "Rank #${row.rank.coerceAtLeast(1)} • ${row.kills} kills",
                                timestampLabel = nowLabel()
                            )
                        ) + updatedTxs
                    }
                    if (matchedUser.id == s.currentUser.id && (winDelta > 0 || row.rank > 0)) {
                        newNotifs.add(
                            AppNotification(
                                id = "notif_${UUID.randomUUID().toString().take(8)}",
                                title = "Result Published • #${target.matchNumber}",
                                message = "Rank #${if (row.rank > 0) row.rank else "-"} • ${row.kills} kills • ₹${row.winnings} prize credited!",
                                type = NotificationType.TOURNAMENT,
                                timestampLabel = "Just now",
                                isRead = false
                            )
                        )
                    }
                }

                val lbIdx = updatedLeaderboard.indexOfFirst { it.username.equals(row.username, ignoreCase = true) }
                if (lbIdx >= 0) {
                    val cur = updatedLeaderboard[lbIdx]
                    updatedLeaderboard[lbIdx] = cur.copy(
                        totalWinnings = (cur.totalWinnings + winDelta).coerceAtLeast(0),
                        totalKills = (cur.totalKills + killsDelta).coerceAtLeast(0),
                        totalWins = (cur.totalWins + winCountDelta).coerceAtLeast(0)
                    )
                } else if (row.winnings > 0 || row.kills > 0) {
                    updatedLeaderboard.add(
                        LeaderboardEntry(
                            id = "lb_${UUID.randomUUID().toString().take(6)}",
                            username = row.username,
                            ign = row.ign.ifBlank { row.username },
                            totalWinnings = row.winnings.coerceAtLeast(0),
                            totalKills = row.kills.coerceAtLeast(0),
                            totalWins = if (nowWon) 1 else 0,
                            matchesPlayed = 1
                        )
                    )
                }
            }

            val cleanedScreens = screenshots.filter { it.isNotBlank() }
            val shouldRenew = !target.autoRenewed
            val nextNumber = (s.tournaments.maxOfOrNull { it.matchNumber } ?: 400) + 1
            val createdNext = if (shouldRenew) buildNextDayMatch(target, nextNumber) else null
            val updatedMatches = s.tournaments.map { m ->
                if (m.id == matchId) {
                    m.copy(
                        status = MatchStatus.COMPLETED,
                        results = cleanRows,
                        resultScreenshots = cleanedScreens,
                        resultImageUrl = cleanedScreens.firstOrNull() ?: m.resultImageUrl,
                        resultNote = note.trim(),
                        autoRenewed = m.autoRenewed || shouldRenew
                    )
                } else m
            }
            val finalMatches = if (createdNext != null) listOf(createdNext) + updatedMatches else updatedMatches
            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(
                tournaments = finalMatches,
                allUsers = updatedUsers,
                currentUser = updatedCurrent,
                transactions = updatedTxs,
                leaderboard = updatedLeaderboard.sortedByDescending { it.totalWinnings },
                notifications = newNotifs + s.notifications
            )
        }
        logStaff("Submitted match result & distributed ₹$totalCredited")
        return totalCredited
    }

    /**
     * Removes all distributed rewards (winnings, kills, wins) for a match from player wallets,
     * leaderboard, and clears match results.
     */
    fun removeAllMatchRewards(matchId: String): Int {
        return reclaimMatchRewards(matchId = matchId, reopen = false)
    }

    /**
     * Reopens a match back to UPCOMING, marks it as reopened, and reclaims any distributed prizes
     * from player wallets and leaderboard.
     */
    fun reopenMatch(matchId: String): Int {
        return reclaimMatchRewards(matchId = matchId, reopen = true)
    }

    private fun reclaimMatchRewards(matchId: String, reopen: Boolean): Int {
        var totalReclaimed = 0
        var matchNumber = 0
        var found = false

        _state.update { s ->
            val target = s.tournaments.find { it.id == matchId } ?: return@update s
            found = true
            matchNumber = target.matchNumber
            val oldResults = target.results

            var updatedUsers = s.allUsers
            var updatedTxs = s.transactions
            val updatedLeaderboard = s.leaderboard.toMutableList()
            val newNotifs = mutableListOf<AppNotification>()

            oldResults.forEach { row ->
                val winAmount = row.winnings.coerceAtLeast(0)
                val killsAmount = row.kills.coerceAtLeast(0)
                val wonBefore = row.rank == 1
                if (winAmount == 0 && killsAmount == 0 && !wonBefore) return@forEach

                totalReclaimed += winAmount

                val matchedUser = updatedUsers.find {
                    it.username.equals(row.username, ignoreCase = true) ||
                        (row.ign.isNotBlank() && it.ign.equals(row.ign, ignoreCase = true))
                }

                if (matchedUser != null) {
                    updatedUsers = updatedUsers.map { u ->
                        if (u.id == matchedUser.id) {
                            u.copy(
                                wallet = u.wallet.copy(
                                    winnings = (u.wallet.winnings - winAmount).coerceAtLeast(0.0)
                                ),
                                stats = u.stats.copy(
                                    totalKills = (u.stats.totalKills - killsAmount).coerceAtLeast(0),
                                    totalWins = (u.stats.totalWins - if (wonBefore) 1 else 0).coerceAtLeast(0),
                                    totalWinnings = (u.stats.totalWinnings - winAmount).coerceAtLeast(0)
                                )
                            )
                        } else u
                    }

                    if (winAmount > 0) {
                        updatedTxs = listOf(
                            WalletTransaction(
                                id = "tx_${UUID.randomUUID().toString().take(8)}",
                                userId = matchedUser.id,
                                type = TransactionType.ENTRY,
                                amount = winAmount.toDouble(),
                                status = TransactionStatus.COMPLETED,
                                title = if (reopen) {
                                    "Match Reopened • #${target.matchNumber}"
                                } else {
                                    "Prize Reversed • #${target.matchNumber}"
                                },
                                subtitle = "Prize deducted by admin",
                                timestampLabel = nowLabel()
                            )
                        ) + updatedTxs
                    }

                    if (matchedUser.id == s.currentUser.id && winAmount > 0) {
                        newNotifs.add(
                            AppNotification(
                                id = "notif_${UUID.randomUUID().toString().take(8)}",
                                title = if (reopen) {
                                    "Match Reopened • #${target.matchNumber}"
                                } else {
                                    "Rewards Removed • #${target.matchNumber}"
                                },
                                message = "₹$winAmount prize was reclaimed by admin.",
                                type = NotificationType.WALLET,
                                timestampLabel = "Just now",
                                isRead = false
                            )
                        )
                    }
                }

                val lbIdx = updatedLeaderboard.indexOfFirst {
                    it.username.equals(row.username, ignoreCase = true)
                }
                if (lbIdx >= 0) {
                    val cur = updatedLeaderboard[lbIdx]
                    updatedLeaderboard[lbIdx] = cur.copy(
                        totalWinnings = (cur.totalWinnings - winAmount).coerceAtLeast(0),
                        totalKills = (cur.totalKills - killsAmount).coerceAtLeast(0),
                        totalWins = (cur.totalWins - if (wonBefore) 1 else 0).coerceAtLeast(0)
                    )
                }
            }

            val updatedMatches = s.tournaments.map { m ->
                if (m.id == matchId) {
                    if (reopen) {
                        m.copy(
                            status = MatchStatus.UPCOMING,
                            isReopened = true,
                            results = emptyList(),
                            resultScreenshots = emptyList(),
                            resultImageUrl = "",
                            resultNote = ""
                        )
                    } else {
                        m.copy(
                            results = emptyList(),
                            resultScreenshots = emptyList(),
                            resultImageUrl = "",
                            resultNote = ""
                        )
                    }
                } else m
            }

            val updatedCurrent = updatedUsers.find { it.id == s.currentUser.id } ?: s.currentUser
            s.copy(
                tournaments = updatedMatches,
                allUsers = updatedUsers,
                currentUser = updatedCurrent,
                transactions = updatedTxs,
                leaderboard = updatedLeaderboard.sortedByDescending { it.totalWinnings },
                notifications = newNotifs + s.notifications
            )
        }

        if (found) {
            if (reopen) {
                logStaff("Reopened Match #$matchNumber & reclaimed ₹$totalReclaimed")
            } else {
                logStaff("Removed rewards for Match #$matchNumber & reclaimed ₹$totalReclaimed")
            }
        }
        return totalReclaimed
    }
}



