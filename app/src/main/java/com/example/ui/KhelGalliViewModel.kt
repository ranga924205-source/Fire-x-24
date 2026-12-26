package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminContentStore
import com.example.data.AuthAccountStore
import com.example.data.AuthResult
import com.example.data.FirebaseInitHelper
import com.example.data.FirebaseSyncRepository
import com.example.data.KhelGalliDataState
import com.example.data.KhelGalliRepository
import com.example.model.*
import com.example.notifications.FireX24MessagingService
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.messaging.FirebaseMessaging
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
    private val notifPrefs = application.applicationContext.getSharedPreferences(
        "firex24_notif_prefs",
        Context.MODE_PRIVATE
    )
    @Volatile
    private var firebaseSyncInstance: FirebaseSyncRepository? = null

    private fun resolveFirebaseSync(): FirebaseSyncRepository? {
        firebaseSyncInstance?.let { return it }
        val app = getApplication<Application>()
        FirebaseInitHelper.ensureInitialized(app) ?: return null
        return try {
            FirebaseSyncRepository(app).also {
                firebaseSyncInstance = it
            }
        } catch (t: Throwable) {
            android.util.Log.e("FireX24Firebase", "Failed creating FirebaseSyncRepository", t)
            null
        }
    }

    private fun unavailableFirebaseMessage(): String {
        val reason = FirebaseInitHelper.lastInitError?.takeIf { it.isNotBlank() }
        return if (reason != null) {
            "Firebase connection error: $reason"
        } else {
            "Firebase is unavailable right now. Please check your internet and try again."
        }
    }

    private val firebaseSync: FirebaseSyncRepository?
        get() = resolveFirebaseSync()

    private var firestoreSyncJobs: List<Job> = emptyList()
    @Volatile
    private var lastRemoteAppConfigMs: Long = 0L
    @Volatile
    private var lastAppliedRemoteContentMs: Long = 0L
    val dataState: StateFlow<KhelGalliDataState> = repository.state

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _backStack = MutableStateFlow(listOf(NavDestination(Page.HOME)))
    val backStack: StateFlow<List<NavDestination>> = _backStack.asStateFlow()

    init {
        repository.attachAuthStore(authStore)
        AdminContentStore.loadLocal(application.applicationContext)?.let { saved ->
            repository.applyAdminContentSnapshot(saved)
        }
        subscribeToBroadcastTopic()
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
        resolveFirebaseSync()?.let { sync ->
            sync.currentFirebaseUser?.let { existingUser ->
                val initialVerifiedAdmin =
                    existingUser.isEmailVerified && AuthAccountStore.isAdminEmail(existingUser.email.orEmpty())
                startFirestoreListeners(existingUser.uid, initialVerifiedAdmin)
                syncCurrentFcmToken(existingUser.uid)
                viewModelScope.launch {
                    val verifiedNow = sync.refreshVerificationStatus(existingUser)
                    val refreshedUser = sync.currentFirebaseUser ?: existingUser
                    val emailNow = refreshedUser.email.orEmpty()
                    val isVerifiedAdminNow = verifiedNow && AuthAccountStore.isAdminEmail(emailNow)
                    val res = sync.ensureUserProfileExists(refreshedUser)
                    res.onSuccess { profile ->
                        repository.applyFirebaseUser(profile, isVerifiedAdminNow, fallbackEmail = emailNow)
                    }
                    if (isVerifiedAdminNow != initialVerifiedAdmin) {
                        startFirestoreListeners(refreshedUser.uid, isVerifiedAdminNow)
                    }
                }
            }
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signUpWithFirebaseEmail(
        firstName: String,
        lastName: String,
        username: String,
        phone: String,
        email: String,
        password: String
    ) {
        if (_authLoading.value) return
        val sync = firebaseSync ?: run {
            _authError.value = unavailableFirebaseMessage()
            return
        }
        viewModelScope.launch {
            _authError.value = null
            _authLoading.value = true
            val res = sync.createAccountWithEmail(firstName, lastName, username, phone, email, password)
            res.fold(
                onSuccess = { (fbUser, profile) ->
                    val isVerifiedAdmin =
                        fbUser.isEmailVerified && AuthAccountStore.isAdminEmail(fbUser.email.orEmpty())
                    repository.applyFirebaseUser(profile, isVerifiedAdmin)
                    startFirestoreListeners(fbUser.uid, isVerifiedAdmin)
                    syncCurrentFcmToken(fbUser.uid)
                    subscribeToBroadcastTopic()
                    _backStack.value = listOf(NavDestination(Page.HOME))
                    val msg = if (AuthAccountStore.isAdminEmail(profile.email) && !fbUser.isEmailVerified) {
                        "Account created! Verify your email to unlock Admin cloud sync."
                    } else {
                        "Account created! Welcome to FireX24, ${profile.firstName.ifBlank { profile.username }}!"
                    }
                    showToast(msg)
                },
                onFailure = { err ->
                    _authError.value = err.message ?: "Sign up failed. Please try again."
                }
            )
            _authLoading.value = false
        }
    }

    fun signInWithFirebaseEmail(email: String, password: String) {
        if (_authLoading.value) return
        val sync = firebaseSync ?: run {
            _authError.value = unavailableFirebaseMessage()
            return
        }
        viewModelScope.launch {
            _authError.value = null
            _authLoading.value = true
            val res = sync.signInWithEmail(email, password)
            res.fold(
                onSuccess = { (fbUser, profile) ->
                    val isVerifiedAdmin =
                        fbUser.isEmailVerified && AuthAccountStore.isAdminEmail(fbUser.email.orEmpty())
                    repository.applyFirebaseUser(profile, isVerifiedAdmin, fallbackEmail = fbUser.email.orEmpty())
                    startFirestoreListeners(fbUser.uid, isVerifiedAdmin)
                    syncCurrentFcmToken(fbUser.uid)
                    subscribeToBroadcastTopic()
                    _backStack.value = listOf(NavDestination(Page.HOME))
                    val msg = if (AuthAccountStore.isAdminEmail(fbUser.email.orEmpty()) && !fbUser.isEmailVerified) {
                        "Verify your Gmail link, then tap Profile → Verify Email for Admin Panel."
                    } else {
                        "Welcome back, ${profile.firstName.ifBlank { profile.username }}!"
                    }
                    showToast(msg)
                },
                onFailure = { err ->
                    _authError.value = err.message ?: "Login failed. Please try again."
                }
            )
            _authLoading.value = false
        }
    }

    fun refreshAdminVerification() {
        val sync = firebaseSync ?: run {
            showToast(unavailableFirebaseMessage())
            return
        }
        val fbUser = sync.currentFirebaseUser ?: run {
            showToast("Please login with your admin email first.")
            return
        }
        viewModelScope.launch {
            val verifiedNow = sync.refreshVerificationStatus(fbUser)
            val refreshed = sync.currentFirebaseUser ?: fbUser
            val emailNow = refreshed.email.orEmpty()
            val isVerifiedAdminNow = verifiedNow && AuthAccountStore.isAdminEmail(emailNow)
            val res = sync.ensureUserProfileExists(refreshed)
            res.onSuccess { profile ->
                repository.applyFirebaseUser(profile, isVerifiedAdminNow, fallbackEmail = emailNow)
            }
            if (isVerifiedAdminNow) {
                startFirestoreListeners(refreshed.uid, true)
                showToast("Email verified! Admin Panel unlocked.")
            } else {
                val resent = sync.resendEmailVerification()
                if (resent.isSuccess) {
                    showToast("Email not verified yet. Fresh link sent to $emailNow.")
                } else {
                    showToast("Email not verified yet. Click the link in Gmail, then tap again.")
                }
            }
        }
    }

    fun sendPasswordResetEmail(email: String, onComplete: (Result<Unit>) -> Unit) {
        val sync = firebaseSync ?: run {
            onComplete(Result.failure(IllegalStateException(unavailableFirebaseMessage())))
            return
        }
        viewModelScope.launch {
            val res = sync.sendPasswordResetEmail(email)
            if (res.isSuccess) {
                showToast("Password reset link sent to $email")
            }
            onComplete(res)
        }
    }

    private fun subscribeToBroadcastTopic() {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic("firex24_all")
        } catch (_: Exception) {
        }
    }

    private fun syncCurrentFcmToken(uid: String) {
        val sync = firebaseSync ?: return
        try {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    viewModelScope.launch { sync.saveFcmToken(uid, token) }
                }
            }
        } catch (_: Exception) {
            // Will retry on next launch / token refresh
        }
    }

    private fun startFirestoreListeners(uid: String, isVerifiedAdmin: Boolean) {
        stopFirestoreListeners()
        val sync = firebaseSync ?: return
        val profileJob = viewModelScope.launch {
            sync.observeUserProfile(uid).collect { remote ->
                if (remote != null) {
                    val emailFallback = sync.currentFirebaseUser?.email.orEmpty()
                    val verifiedNow = sync.currentFirebaseUser?.isEmailVerified == true
                    val adminNow = isVerifiedAdmin || (verifiedNow && AuthAccountStore.isAdminEmail(emailFallback))
                    repository.applyFirebaseUser(remote, adminNow, fallbackEmail = emailFallback)
                }
            }
        }
        val configJob = viewModelScope.launch {
            sync.observeAppConfig().collect { remote ->
                if (remote != null) {
                    if (remote.updatedAtMs > 0L) {
                        lastRemoteAppConfigMs = maxOf(lastRemoteAppConfigMs, remote.updatedAtMs)
                    }
                    repository.applyRemoteAppConfig(remote)
                }
            }
        }
        val announcementJob = viewModelScope.launch {
            sync.observeAnnouncements().collect { items ->
                repository.applyRemoteAnnouncements(items)
            }
        }
        val broadcastJob = viewModelScope.launch {
            var isFirstSnapshot = true
            val dateFmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
            sync.observeBroadcastNotifications().collect { remoteList ->
                if (remoteList.isEmpty()) return@collect
                val mappedWithTime = remoteList.map { fs ->
                    val rawType = fs.type.trim()
                    val typeToken = rawType.substringBefore(":").uppercase()
                    val parsedSeverity = rawType.substringAfter(":", "").lowercase().ifBlank {
                        when (typeToken) {
                            "ROOM_CREDS" -> "success"
                            "ALERT", "FAIRPLAY" -> "warning"
                            else -> "info"
                        }
                    }
                    val typeEnum = runCatching { NotificationType.valueOf(typeToken) }
                        .getOrDefault(NotificationType.GENERAL)
                    val millis = fs.createdAt?.toDate()?.time ?: 0L
                    val label = if (millis > 0L) dateFmt.format(Date(millis)) else "Just now"
                    val rawMsg = fs.message
                    val extractedLink = rawMsg.lineSequence()
                        .firstOrNull { it.trim().startsWith("Link:", ignoreCase = true) }
                        ?.substringAfter(":")?.trim().orEmpty()
                    val cleanMsg = if (extractedLink.isNotEmpty()) {
                        rawMsg.lineSequence()
                            .filterNot { it.trim().startsWith("Link:", ignoreCase = true) }
                            .joinToString("\n").trim()
                    } else rawMsg
                    val notif = AppNotification(
                        id = fs.id,
                        title = fs.title,
                        message = cleanMsg,
                        type = typeEnum,
                        timestampLabel = label,
                        isRead = false,
                        targetMatchId = fs.targetMatchId,
                        targetUserIds = fs.targetUserIds,
                        targetUserEmails = fs.targetUserEmails,
                        severity = parsedSeverity,
                        link = extractedLink
                    )
                    notif to millis
                }
                repository.mergeBroadcastNotifications(mappedWithTime.map { it.first })

                val currentState = repository.state.value
                val currentUser = currentState.currentUser
                val joinedIds = currentState.joinedMatchIds
                val eligible = mappedWithTime.filter { (notif, _) ->
                    notif.isVisibleTo(currentUser, joinedIds, extraUserId = uid)
                }

                val lastSeenMs = notifPrefs.getLong(KEY_LAST_SEEN_BROADCAST_MS, 0L)
                val newestEligibleMs = eligible.maxOfOrNull { it.second } ?: 0L

                if (isFirstSnapshot) {
                    isFirstSnapshot = false
                    if (lastSeenMs == 0L && newestEligibleMs > 0L) {
                        notifPrefs.edit().putLong(KEY_LAST_SEEN_BROADCAST_MS, newestEligibleMs).apply()
                    } else {
                        val unseen = eligible
                            .filter { (n, ms) -> ms > lastSeenMs && n.title.isNotBlank() }
                            .sortedBy { it.second }
                            .takeLast(5)
                        unseen.forEach { (n, _) ->
                            FireX24MessagingService.showLocalNotification(
                                getApplication(),
                                n.title,
                                n.message,
                                n.id.hashCode()
                            )
                        }
                        if (unseen.isNotEmpty() && newestEligibleMs > lastSeenMs) {
                            notifPrefs.edit().putLong(KEY_LAST_SEEN_BROADCAST_MS, newestEligibleMs).apply()
                        }
                    }
                } else {
                    val unseen = eligible
                        .filter { (n, ms) -> ms > lastSeenMs && n.title.isNotBlank() }
                        .sortedBy { it.second }
                        .takeLast(5)
                    unseen.forEach { (n, _) ->
                        FireX24MessagingService.showLocalNotification(
                            getApplication(),
                            n.title,
                            n.message,
                            n.id.hashCode()
                        )
                    }
                    if (unseen.isNotEmpty() && newestEligibleMs > lastSeenMs) {
                        notifPrefs.edit().putLong(KEY_LAST_SEEN_BROADCAST_MS, newestEligibleMs).apply()
                    }
                }
            }
        }
        val tournamentsJob = viewModelScope.launch {
            sync.observeTournaments().collect { remoteList ->
                repository.applyRemoteTournaments(remoteList)
                remoteList.forEach { fs ->
                    val needsBanner = fs.bannerImageUrl.startsWith("fxmedia://")
                    val needsResultImg = fs.resultImageUrl.startsWith("fxmedia://")
                    val needsScreens = fs.resultScreenshots.any { it.startsWith("fxmedia://") }
                    if (needsBanner || needsResultImg || needsScreens) {
                        viewModelScope.launch(Dispatchers.IO) {
                            val appCtx = getApplication<Application>()
                            if (needsBanner) {
                                val localUri = AdminContentStore.hydrateMediaUri(
                                    appCtx,
                                    fs.bannerImageUrl
                                ) { hash -> sync.fetchAdminMedia(hash) }
                                if (localUri.isNotBlank() && localUri != fs.bannerImageUrl) {
                                    repository.updateTournamentBannerUri(fs.id, localUri)
                                }
                            }
                            if (needsResultImg || needsScreens) {
                                val localResultImg = if (needsResultImg) {
                                    AdminContentStore.hydrateMediaUri(appCtx, fs.resultImageUrl) { hash ->
                                        sync.fetchAdminMedia(hash)
                                    }
                                } else fs.resultImageUrl
                                val localScreens = if (needsScreens) {
                                    fs.resultScreenshots.map { uri ->
                                        if (uri.startsWith("fxmedia://")) {
                                            AdminContentStore.hydrateMediaUri(appCtx, uri) { hash ->
                                                sync.fetchAdminMedia(hash)
                                            }.ifBlank { uri }
                                        } else uri
                                    }
                                } else fs.resultScreenshots
                                repository.updateTournamentResultMedia(fs.id, localResultImg, localScreens)
                            }
                        }
                    }
                }
            }
        }
        val refundsJob = viewModelScope.launch {
            sync.observeRefunds().collect { remoteList ->
                repository.applyRemoteRefunds(remoteList)
            }
        }
        val adminContentJob = viewModelScope.launch(Dispatchers.IO) {
            sync.observeAdminContentJson().collect { pair ->
                if (pair == null) return@collect
                val (json, remoteUpdatedMs) = pair
                applyRemoteAdminContentIfNewer(sync, json, remoteUpdatedMs, fromLiveListener = true)
            }
        }
        firestoreSyncJobs = listOf(profileJob, configJob, announcementJob, broadcastJob, tournamentsJob, refundsJob, adminContentJob)
    }

    private suspend fun applyRemoteAdminContentIfNewer(
        sync: FirebaseSyncRepository,
        json: String,
        remoteUpdatedMs: Long,
        fromLiveListener: Boolean = false
    ) {
        val app = getApplication<Application>()
        val localUpdatedMs = AdminContentStore.getLocalUpdatedAtMs(app)
        if (fromLiveListener) {
            if (remoteUpdatedMs > 0L && remoteUpdatedMs == lastAppliedRemoteContentMs) return
        } else {
            if (remoteUpdatedMs > 0L && remoteUpdatedMs <= maxOf(localUpdatedMs, lastAppliedRemoteContentMs)) return
        }
        val hydrated = AdminContentStore.hydrateRemoteJson(app, json) { hash ->
            sync.fetchAdminMedia(hash)
        } ?: return
        val finalSnapshot = if (hydrated.updatedAtMs > 0L) hydrated else hydrated.copy(updatedAtMs = remoteUpdatedMs)
        val preserveAppConfig = lastRemoteAppConfigMs > 0L && lastRemoteAppConfigMs > remoteUpdatedMs
        lastAppliedRemoteContentMs = maxOf(lastAppliedRemoteContentMs, finalSnapshot.updatedAtMs)
        val toSave = if (preserveAppConfig) {
            finalSnapshot.copy(appConfig = repository.state.value.appConfig)
        } else finalSnapshot
        AdminContentStore.saveLocal(app, toSave)
        repository.applyAdminContentSnapshot(finalSnapshot, preserveAppConfig = preserveAppConfig)
    }

    private fun persistAdminContentAsync(
        syncRemote: Boolean = true,
        pushAppConfigNow: Boolean = false,
        showCloudResultToast: Boolean = false,
        cloudSuccessToast: String? = null
    ) {
        val nowMs = System.currentTimeMillis()
        val snapshot = repository.buildAdminContentSnapshot(updatedAtMs = nowMs)
        val app = getApplication<Application>()
        lastAppliedRemoteContentMs = nowMs
        if (pushAppConfigNow) {
            lastRemoteAppConfigMs = nowMs
        }
        viewModelScope.launch(Dispatchers.IO) {
            val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null }
            val canCloudSync = syncRemote && isOwnerAdmin() && sync != null

            // Push App Links & Settings IMMEDIATELY without waiting for image compression.
            val fastConfigResult = if (canCloudSync && pushAppConfigNow && sync != null) {
                sync.syncAppConfig(snapshot.appConfig, updatedAtMs = nowMs)
            } else null

            val prepared = AdminContentStore.prepareSnapshotForSync(app, snapshot)
            if (prepared.localSnapshot != snapshot) {
                repository.applyAdminContentSnapshot(prepared.localSnapshot)
            }
            AdminContentStore.saveLocal(app, prepared.localSnapshot)

            if (canCloudSync && sync != null) {
                prepared.mediaToUpload.forEach { (hash, base64) ->
                    sync.uploadAdminMedia(hash, base64)
                }
                val contentRes = sync.saveAdminContentJson(prepared.remoteJson, prepared.localSnapshot.updatedAtMs)
                val cfgRes = fastConfigResult ?: sync.syncAppConfig(prepared.localSnapshot.appConfig, updatedAtMs = nowMs)
                if (cfgRes.isFailure || contentRes.isFailure) {
                    val err = cfgRes.exceptionOrNull()?.message ?: contentRes.exceptionOrNull()?.message ?: "Firestore write failed"
                    showToast("Saved locally. Cloud sync failed: $err")
                } else if (showCloudResultToast && cloudSuccessToast != null) {
                    showToast(cloudSuccessToast)
                }
            } else if (showCloudResultToast && syncRemote && !isOwnerAdmin()) {
                showToast("Saved locally (only Owner Admin can sync global settings)")
            }
        }
    }

    private fun isOwnerAdmin(): Boolean {
        val user = repository.state.value.currentUser
        return user.isAdmin && AuthAccountStore.isAdminEmail(user.email)
    }

    private fun syncMatchAsync(match: Tournament?) {
        val target = match ?: return
        val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null } ?: return
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val bannerNorm = AdminContentStore.normalizePhoto(app, target.bannerImageUrl)
            if (bannerNorm.hash != null && bannerNorm.base64 != null) {
                sync.uploadAdminMedia(bannerNorm.hash, bannerNorm.base64)
            }
            val remoteMatch = if (bannerNorm.remoteUri != target.bannerImageUrl) {
                target.copy(bannerImageUrl = bannerNorm.remoteUri)
            } else target
            if (bannerNorm.localUri != target.bannerImageUrl && bannerNorm.localUri.isNotBlank()) {
                repository.updateTournamentBannerUri(target.id, bannerNorm.localUri)
            }
            sync.syncTournament(remoteMatch)
        }
    }

    private fun syncRefundAsync(refund: RefundItem?) {
        val target = refund ?: return
        val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null } ?: return
        viewModelScope.launch {
            sync.createRefundRemote(target)
        }
    }

    private fun deleteMatchRemoteAsync(matchId: String) {
        val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null } ?: return
        viewModelScope.launch {
            sync.deleteTournamentRemote(matchId)
        }
    }

    fun refundMatchPlayer(matchId: String, userId: String, username: String) {
        val (updatedMatch, createdRefund) = repository.refundMatchPlayer(matchId, userId, username)
        if (createdRefund == null) {
            showToast("Already refunded or match not found")
            return
        }
        val refundKey = userId.trim().ifBlank { username.trim().lowercase(Locale.ROOT) }
        val keys = listOf(refundKey, createdRefund.username).filter { it.isNotBlank() }.distinct()
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch {
                val res = sync.addTournamentRefundedKeys(matchId, keys)
                if (res.isFailure) {
                    syncMatchAsync(updatedMatch)
                }
            }
        }
        syncRefundAsync(createdRefund)
        val amt = createdRefund.amount.toInt()
        showToast("₹$amt refunded to ${createdRefund.username}'s Deposit wallet & logged in Refunds!")
    }

    private fun stopFirestoreListeners() {
        firestoreSyncJobs.forEach { it.cancel() }
        firestoreSyncJobs = emptyList()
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
            val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null }
            if (sync != null) {
                val remoteCfg = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    sync.fetchAppConfigOnce()
                }
                if (remoteCfg != null) {
                    if (remoteCfg.updatedAtMs > 0L) {
                        lastRemoteAppConfigMs = maxOf(lastRemoteAppConfigMs, remoteCfg.updatedAtMs)
                    }
                    repository.applyRemoteAppConfig(remoteCfg)
                }
                val remoteMatches = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    sync.fetchTournamentsOnce()
                }
                if (remoteMatches.isNotEmpty()) {
                    repository.applyRemoteTournaments(remoteMatches)
                }
                val remotePair = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    sync.fetchAdminContentJsonOnce()
                }
                if (remotePair != null) {
                    kotlinx.coroutines.withContext(Dispatchers.IO) {
                        applyRemoteAdminContentIfNewer(sync, remotePair.first, remotePair.second, fromLiveListener = false)
                    }
                }
            }
            delay(260)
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
        val beforeMatch = repository.getTournamentById(matchId)
        val beforeUser = repository.state.value.currentUser
        val result = repository.joinMatch(matchId, ign, slot)
        return result.fold(
            onSuccess = { msg ->
                commitJoinMatchRemote(matchId, beforeMatch, beforeUser)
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
        val beforeMatch = repository.getTournamentById(matchId)
        val beforeUser = repository.state.value.currentUser
        val result = repository.joinMatchSlots(matchId, entries)
        return result.fold(
            onSuccess = { msg ->
                commitJoinMatchRemote(matchId, beforeMatch, beforeUser)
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

    private fun commitJoinMatchRemote(
        matchId: String,
        beforeMatch: Tournament?,
        beforeUser: User
    ) {
        val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null } ?: return
        val afterMatch = repository.getTournamentById(matchId) ?: return
        val prevSlots = beforeMatch?.players?.map { it.slot }?.toSet().orEmpty()
        val addedSlots = afterMatch.players.filter { it.userId == beforeUser.id && it.slot !in prevSlots }
        if (addedSlots.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val txRes = sync.joinMatchSlotsTransaction(
                matchId = matchId,
                newSlots = addedSlots,
                joiningUserId = beforeUser.id,
                fallbackMatch = beforeMatch
            )
            txRes.onFailure { err ->
                val isConflict = err is IllegalStateException
                if (isConflict && beforeMatch != null) {
                    repository.rollbackJoinMatch(
                        previousMatch = beforeMatch,
                        previousUser = beforeUser,
                        addedSlotNums = addedSlots.map { it.slot }.toSet()
                    )
                }
                showToast(err.message ?: "Could not sync match join. Please try again.")
            }
        }
    }

    fun addMoney(amount: Double, gateway: String): Boolean {
        val result = repository.addMoney(amount, gateway)
        return result.fold(
            onSuccess = { msg ->
                firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
                    viewModelScope.launch {
                        sync.createPendingWalletRequest(
                            type = "DEPOSIT",
                            amount = amount,
                            method = gateway,
                            title = "Wallet Deposit"
                        )
                    }
                }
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
                firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
                    viewModelScope.launch {
                        sync.createPendingWalletRequest(
                            type = "WITHDRAW",
                            amount = amount,
                            method = "UPI",
                            title = "Withdrawal Request",
                            note = upiId
                        )
                    }
                }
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
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch { sync.updateOwnProfile(username, phone, ign) }
        }
        showToast("Profile saved successfully")
        navigateBack()
    }

    fun sendNotification(
        title: String,
        message: String,
        type: NotificationType,
        severity: String = "info",
        link: String = "",
        selectedUserIds: List<String> = emptyList(),
        selectedUserEmails: List<String> = emptyList()
    ) {
        if (title.isBlank() || message.isBlank()) return
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        val cleanLink = link.trim()
        val cleanSeverity = severity.trim().lowercase().ifBlank { "info" }
        val isTargeted = selectedUserIds.isNotEmpty() || selectedUserEmails.isNotEmpty()
        val targetMatchTag = if (isTargeted) "selected_users" else ""
        val outgoingMsg = if (cleanLink.isNotEmpty()) "$cleanMessage\nLink: $cleanLink" else cleanMessage
        val encodedType = "${type.name}:$cleanSeverity"

        repository.sendNotification(
            title = cleanTitle,
            message = cleanMessage,
            type = type,
            targetMatchId = targetMatchTag,
            targetUserIds = selectedUserIds,
            targetUserEmails = selectedUserEmails,
            severity = cleanSeverity,
            link = cleanLink
        )
        val sync = firebaseSync
        if (sync != null && sync.currentFirebaseUser != null) {
            viewModelScope.launch {
                val res = sync.sendBroadcastNotification(
                    title = cleanTitle,
                    message = outgoingMsg,
                    type = encodedType,
                    targetMatchId = targetMatchTag,
                    targetUserIds = selectedUserIds,
                    targetUserEmails = selectedUserEmails
                )
                res.fold(
                    onSuccess = {
                        if (isTargeted) {
                            val count = maxOf(selectedUserIds.size, selectedUserEmails.size)
                            showToast("Notification + Push sent to $count selected user(s)!")
                        } else {
                            showToast("Broadcast sent live to all FireX24 users!")
                        }
                    },
                    onFailure = { err ->
                        showToast("Saved locally. Cloud send failed: ${err.message ?: "Check Firestore rules"}")
                    }
                )
            }
        } else {
            showToast("Saved locally (sign in with Admin Firebase account to broadcast)")
        }
    }

    private fun sendTargetedRoomNotification(
        match: Tournament,
        title: String,
        message: String,
        emptyPlayersToast: String
    ) {
        val (targetUserIds, targetUserEmails) = repository.getRoomNotificationTargets(match.id)
        if (targetUserIds.isEmpty() && targetUserEmails.isEmpty()) {
            showToast(emptyPlayersToast)
            return
        }
        val sync = firebaseSync
        if (sync != null && sync.currentFirebaseUser != null) {
            viewModelScope.launch {
                val res = sync.sendBroadcastNotification(
                    title = title,
                    message = message,
                    type = NotificationType.ROOM_CREDS.name,
                    targetMatchId = match.id,
                    targetUserIds = targetUserIds,
                    targetUserEmails = targetUserEmails
                )
                res.fold(
                    onSuccess = {
                        showToast("Room ID & Pass sent to ${targetUserIds.size} joined player(s)!")
                    },
                    onFailure = { err ->
                        showToast("Room saved locally. Cloud send failed: ${err.message ?: "Update Firestore rules"}")
                    }
                )
            }
        } else {
            showToast("Room ID & Pass queued for ${targetUserIds.size} joined player(s)!")
        }
    }

    fun updateRoomCreds(matchId: String, roomId: String, roomPassword: String) {
        val updated = repository.updateRoomCreds(matchId, roomId, roomPassword)
        val cleanId = roomId.trim()
        val cleanPass = roomPassword.trim()
        val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null }
        if (sync != null && updated != null) {
            viewModelScope.launch(Dispatchers.IO) {
                val res = sync.updateTournamentRoomCreds(matchId, cleanId, cleanPass, fallbackMatch = updated)
                if (res.isFailure) {
                    showToast("Room saved locally. Cloud update failed: ${res.exceptionOrNull()?.message ?: "Check Firestore rules"}")
                }
            }
        }
        if (updated != null && (cleanId.isNotBlank() || cleanPass.isNotBlank())) {
            val (targetUserIds, targetUserEmails) = repository.getRoomNotificationTargets(updated.id)
            val title = "Room ID & Password • #${updated.matchNumber}"
            val message = "Room ID: ${cleanId.ifBlank { "-" }} | Pass: ${cleanPass.ifBlank { "-" }} — ${updated.title}"
            repository.sendNotification(
                title = title,
                message = message,
                type = NotificationType.ROOM_CREDS,
                targetMatchId = updated.id,
                targetUserIds = targetUserIds,
                targetUserEmails = targetUserEmails
            )
            sendTargetedRoomNotification(
                match = updated,
                title = title,
                message = message,
                emptyPlayersToast = "Room credentials updated live!"
            )
        } else {
            showToast("Room credentials updated live!")
        }
    }

    fun updateMatchStatus(matchId: String, status: MatchStatus) {
        repository.updateMatchStatus(matchId, status)
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch(Dispatchers.IO) {
                val res = sync.updateTournamentStatus(matchId, status)
                if (res.isFailure) {
                    syncMatchAsync(repository.getTournamentById(matchId))
                }
            }
        }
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
        if (!isOwnerAdmin()) {
            showToast("Only Admin can create matches")
            return
        }
        val beforeIds = repository.state.value.tournaments.map { it.id }.toSet()
        repository.createMatch(title, entryFee, prizeValue, prizeType, maxPlayers, mode, map, timeLabel)
        repository.state.value.tournaments.filter { it.id !in beforeIds }.forEach { syncMatchAsync(it) }
        showToast("Tournament created")
    }

    fun deleteMatch(matchId: String) {
        if (!isOwnerAdmin()) {
            showToast("Only Admin can delete matches")
            return
        }
        repository.deleteMatch(matchId)
        deleteMatchRemoteAsync(matchId)
        showToast("Tournament deleted")
    }

    fun toggleUserBan(userId: String) {
        repository.toggleUserBan(userId)
        showToast("User status updated")
    }

    fun addRule(sectionKey: String, ruleText: String) {
        repository.addRule(sectionKey, ruleText)
        persistAdminContentAsync()
        showToast("Rule added")
    }

    fun claimReferralBonus() {
        repository.claimReferralBonus()
        showToast("₹25 bonus credited (Demo)")
    }

    fun logout() {
        stopFirestoreListeners()
        firebaseSync?.signOut()
        repository.logout()
        _authError.value = null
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
        if (!isOwnerAdmin()) {
            showToast("Only Admin can create matches")
            return
        }
        val beforeIds = repository.state.value.tournaments.map { it.id }.toSet()
        repository.createFullMatch(
            title, mode, timeLabel, matchType, map, totalSlots,
            fakeJoinedCount, bannerImageUrl, entryFee, totalPrizePool,
            perKillPrize, prizeDistribution, rulesText
        )
        repository.state.value.tournaments.filter { it.id !in beforeIds }.forEach { syncMatchAsync(it) }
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
        persistAdminContentAsync()
        showToast("Game mode status updated")
    }
    fun addGameMode(title: String, category: String, artworkKey: String, customImageUrl: String = "", homeModeId: String = "home_mode_1") {
        repository.addGameMode(title, category, artworkKey, customImageUrl, homeModeId)
        persistAdminContentAsync()
        showToast("Game category added & saved")
    }
    fun updateGameMode(modeId: String, title: String, category: String, artworkKey: String, customImageUrl: String, isEnabled: Boolean, homeModeId: String = "home_mode_1") {
        repository.updateGameMode(modeId, title, category, artworkKey, customImageUrl, isEnabled, homeModeId)
        persistAdminContentAsync()
        showToast("Game category updated & saved")
    }
    fun moveGameMode(modeId: String, moveUp: Boolean) {
        repository.moveGameMode(modeId, moveUp)
        persistAdminContentAsync()
    }
    fun deleteGameMode(modeId: String) {
        repository.deleteGameMode(modeId)
        persistAdminContentAsync()
        showToast("Game category deleted")
    }
    fun toggleGameHub(hubId: String) {
        repository.toggleGameHub(hubId)
        persistAdminContentAsync()
        showToast("Game hub updated")
    }
    fun addGameHub(name: String, description: String, artworkKey: String) {
        repository.addGameHub(name, description, artworkKey)
        persistAdminContentAsync()
        showToast("Game hub created")
    }
    fun fillMatchSlot(matchId: String, username: String, ign: String) {
        repository.fillMatchSlot(matchId, username, ign)
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch(Dispatchers.IO) {
                val res = sync.fillTournamentSlotTransaction(matchId, username, ign)
                if (res.isFailure) {
                    syncMatchAsync(repository.getTournamentById(matchId))
                }
            }
        }
        showToast("Player added to slot")
    }
    fun removeMatchSlot(matchId: String, slot: Int) {
        repository.removeMatchSlot(matchId, slot)
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch(Dispatchers.IO) {
                val res = sync.removeTournamentSlotTransaction(matchId, slot)
                if (res.isFailure) {
                    syncMatchAsync(repository.getTournamentById(matchId))
                }
            }
        }
        showToast("Slot #$slot cleared")
    }
    fun addOrUpdateMatchResult(matchId: String, rank: Int, username: String, ign: String, kills: Int, winnings: Int) {
        repository.addOrUpdateMatchResult(matchId, rank, username, ign, kills, winnings)
        syncMatchAsync(repository.getTournamentById(matchId))
        showToast("Result saved & prize credited")
    }
    fun addHomeBanner(title: String, highlight: String, subtitle: String, badge: String) {
        repository.addHomeBanner(title, highlight, subtitle, badge)
        persistAdminContentAsync()
        showToast("Home banner published & saved")
    }
    fun addSliderBanner(title: String, imageUrl: String, linkUrl: String, order: Int) {
        repository.addSliderBanner(title, imageUrl, linkUrl, order)
        persistAdminContentAsync()
        showToast("Banner added & saved!")
    }
    fun toggleHomeBanner(id: String) {
        repository.toggleHomeBanner(id)
        persistAdminContentAsync()
        showToast("Banner visibility updated")
    }
    fun deleteHomeBanner(id: String) {
        repository.deleteHomeBanner(id)
        persistAdminContentAsync()
        showToast("Home banner deleted")
    }
    fun addMatchBanner(title: String, subtitle: String, tag: String, artworkKey: String) {
        repository.addMatchBanner(title, subtitle, tag, artworkKey)
        persistAdminContentAsync()
        showToast("Match banner added")
    }
    fun toggleMatchBanner(id: String) {
        repository.toggleMatchBanner(id)
        persistAdminContentAsync()
        showToast("Match banner toggled")
    }
    fun deleteMatchBanner(id: String) {
        repository.deleteMatchBanner(id)
        persistAdminContentAsync()
        showToast("Match banner removed")
    }
    fun addTopUpDeal(priceRupees: Int, bonusCoins: Int, badge: String) {
        repository.addTopUpDeal(priceRupees, bonusCoins, badge)
        persistAdminContentAsync()
        showToast("Wallet offer added")
    }
    fun toggleTopUpDeal(id: String) {
        repository.toggleTopUpDeal(id)
        persistAdminContentAsync()
        showToast("Offer status updated")
    }
    fun deleteTopUpDeal(id: String) {
        repository.deleteTopUpDeal(id)
        persistAdminContentAsync()
        showToast("Offer deleted")
    }
    fun addChallenge(title: String, mode: String, entryFee: Int, reward: Int, challenger: String) {
        repository.addChallenge(title, mode, entryFee, reward, challenger)
        persistAdminContentAsync()
        showToast("Challenge created")
    }
    fun toggleChallengeStatus(id: String) {
        repository.toggleChallengeStatus(id)
        persistAdminContentAsync()
        showToast("Challenge status updated")
    }
    fun deleteChallenge(id: String) {
        repository.deleteChallenge(id)
        persistAdminContentAsync()
        showToast("Challenge removed")
    }
    fun updateTransactionStatus(txId: String, newStatus: TransactionStatus) {
        repository.updateTransactionStatus(txId, newStatus)
        showToast("Order marked as ${newStatus.label}")
    }
    fun addOrUpdateLeaderboard(username: String, ign: String, winnings: Int, kills: Int, wins: Int) {
        repository.addOrUpdateLeaderboard(username, ign, winnings, kills, wins)
        persistAdminContentAsync()
        showToast("Leaderboard updated")
    }
    fun deleteLeaderboardEntry(id: String) {
        repository.deleteLeaderboardEntry(id)
        persistAdminContentAsync()
        showToast("Leaderboard entry removed")
    }
    fun deleteRule(sectionKey: String, ruleIndex: Int) {
        repository.deleteRule(sectionKey, ruleIndex)
        persistAdminContentAsync()
        showToast("Rule removed")
    }
    fun replySupportTicket(ticketId: String, reply: String, markResolved: Boolean) {
        repository.replySupportTicket(ticketId, reply, markResolved)
        persistAdminContentAsync()
        showToast(if (markResolved) "Ticket resolved & replied" else "Reply sent")
    }
    fun updateAppConfig(config: AppConfig) {
        repository.updateAppConfig(config)
        persistAdminContentAsync(
            pushAppConfigNow = true,
            showCloudResultToast = true,
            cloudSuccessToast = "Settings & links live for all users!"
        )
    }
    fun updateAllAppLinks(config: AppConfig, bannerLinks: Map<String, String>) {
        repository.updateAllAppLinks(config, bannerLinks)
        persistAdminContentAsync(
            pushAppConfigNow = true,
            showCloudResultToast = true,
            cloudSuccessToast = "All links updated live for everyone!"
        )
    }

    // ---- Extended Admin Console Wrappers ----
    fun updateNoteReviewStatus(id: String, status: String) {
        repository.updateNoteReviewStatus(id, status)
        persistAdminContentAsync()
        showToast("Review marked $status")
    }
    fun addNoteReview(username: String, matchTitle: String, note: String) {
        repository.addNoteReview(username, matchTitle, note)
        persistAdminContentAsync()
        showToast("Note review added")
    }
    fun processRefund(id: String, approve: Boolean) {
        repository.processRefund(id, approve)
        repository.state.value.refunds.find { it.id == id }?.let { syncRefundAsync(it) }
        showToast(if (approve) "Refund credited to user" else "Refund rejected")
    }
    fun addRefundRequest(username: String, matchTitle: String, amount: Double, reason: String) {
        val beforeIds = repository.state.value.refunds.map { it.id }.toSet()
        repository.addRefundRequest(username, matchTitle, amount, reason)
        repository.state.value.refunds.filter { it.id !in beforeIds }.forEach { syncRefundAsync(it) }
        showToast("Refund request created")
    }
    fun togglePaymentMethod(id: String) {
        repository.togglePaymentMethod(id)
        persistAdminContentAsync()
        showToast("Payment method updated")
    }
    fun addPaymentMethod(name: String, category: String, details: String, minAmount: Int) {
        repository.addPaymentMethod(name, category, details, minAmount)
        persistAdminContentAsync()
        showToast("Payment method added")
    }
    fun deletePaymentMethod(id: String) {
        repository.deletePaymentMethod(id)
        persistAdminContentAsync()
        showToast("Payment method removed")
    }
    fun updatePaymentRequestStatus(id: String, approve: Boolean) {
        repository.updatePaymentRequestStatus(id, approve)
        showToast(if (approve) "Deposit approved & credited" else "Request rejected")
    }
    fun addRedeemCode(code: String, value: Int, maxUses: Int) {
        repository.addRedeemCode(code, value, maxUses)
        persistAdminContentAsync()
        showToast("Redeem code created")
    }
    fun toggleRedeemCode(id: String) {
        repository.toggleRedeemCode(id)
        persistAdminContentAsync()
        showToast("Redeem code toggled")
    }
    fun deleteRedeemCode(id: String) {
        repository.deleteRedeemCode(id)
        persistAdminContentAsync()
        showToast("Redeem code deleted")
    }
    fun addEarnTask(title: String, reward: Int, description: String) {
        repository.addEarnTask(title, reward, description)
        persistAdminContentAsync()
        showToast("Earn task added")
    }
    fun toggleEarnTask(id: String) {
        repository.toggleEarnTask(id)
        persistAdminContentAsync()
        showToast("Task updated")
    }
    fun deleteEarnTask(id: String) {
        repository.deleteEarnTask(id)
        persistAdminContentAsync()
        showToast("Task removed")
    }
    fun addStaffMember(name: String, role: String, email: String, commissionRate: Int) {
        repository.addStaffMember(name, role, email, commissionRate)
        persistAdminContentAsync()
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
            onSuccess = { msg ->
                persistAdminContentAsync()
                showToast(msg)
                true
            },
            onFailure = { err -> showToast(err.message ?: "Unable to save staff"); false }
        )
    }
    fun removeStaffMember(id: String) {
        repository.removeStaffMember(id)
        persistAdminContentAsync()
        showToast("Staff member removed")
    }
    fun toggleStaffMember(id: String) {
        repository.toggleStaffMember(id)
        persistAdminContentAsync()
        showToast("Staff status updated")
    }
    fun adjustStaffWallet(staffId: String, amount: Double, isAddMoney: Boolean, note: String) {
        repository.adjustStaffWallet(staffId, amount, isAddMoney, note)
        persistAdminContentAsync()
        showToast(if (isAddMoney) "Money added to staff wallet" else "Due deducted from staff wallet")
    }
    fun setStaffCommissionRate(staffId: String, category: String, perKill: Double, perMatch: Double) {
        repository.setStaffCommissionRate(staffId, category, perKill, perMatch)
        persistAdminContentAsync()
        showToast("Commission rate saved")
    }
    fun saveAnnouncement(text: String, detailTitle: String = "", detailBody: String = "") {
        repository.saveAnnouncement(text, detailTitle, detailBody)
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch {
                val id = "notice_${System.currentTimeMillis()}"
                sync.publishAnnouncement(id, text, detailTitle, detailBody, active = true)
            }
        }
        showToast("Notice board updated on Home!")
    }
    fun updateAnnouncement(id: String, text: String, detailTitle: String = "", detailBody: String = "", setActive: Boolean = true) {
        repository.updateAnnouncement(id, text, detailTitle, detailBody, setActive)
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch {
                sync.publishAnnouncement(id, text, detailTitle, detailBody, active = setActive)
            }
        }
        showToast("Notice saved & live on Home!")
    }
    fun setActiveAnnouncement(id: String) {
        repository.setActiveAnnouncement(id)
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch {
                sync.setActiveAnnouncementRemote(id)
            }
        }
        showToast("Active Home notice switched live!")
    }
    fun toggleAnnouncementActive(id: String) {
        repository.toggleAnnouncementActive(id)
        val newActive = repository.state.value.announcements.find { it.id == id }?.isActive ?: false
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch {
                sync.setAnnouncementActiveFlagRemote(id, newActive)
            }
        }
        showToast("Notice visibility updated live!")
    }
    fun deleteAnnouncement(id: String) {
        repository.deleteAnnouncement(id)
        firebaseSync?.takeIf { it.currentFirebaseUser != null }?.let { sync ->
            viewModelScope.launch {
                sync.deleteAnnouncementRemote(id)
            }
        }
        showToast("Notice deleted live!")
    }
    fun updateStaffCommission(id: String, rate: Int) {
        repository.updateStaffCommission(id, rate)
        persistAdminContentAsync()
        showToast("Commission updated to $rate%")
    }
    fun processStaffWithdrawal(id: String, approve: Boolean) {
        repository.processStaffWithdrawal(id, approve)
        showToast(if (approve) "Staff payout approved" else "Staff payout rejected")
    }
    fun resolveDispute(id: String, winner: String) {
        repository.resolveDispute(id, winner)
        persistAdminContentAsync()
        showToast("Dispute resolved: $winner wins")
    }
    fun addPlayerBadge(username: String, badgeTitle: String, colorHex: Long) {
        repository.addPlayerBadge(username, badgeTitle, colorHex)
        persistAdminContentAsync()
        showToast("Badge assigned to $username")
    }
    fun deletePlayerBadge(id: String) {
        repository.deletePlayerBadge(id)
        persistAdminContentAsync()
        showToast("Badge removed")
    }
    fun updateAdminExtra(extra: AdminSettingsExtra) {
        repository.updateAdminExtra(extra)
        persistAdminContentAsync()
        showToast("Settings saved & synced!")
    }
    fun broadcastRoomAlert(match: Tournament) {
        val (title, message) = repository.broadcastRoomAlert(match)
        sendTargetedRoomNotification(
            match = match,
            title = title,
            message = message,
            emptyPlayersToast = "No players have joined #${match.matchNumber} yet"
        )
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
        syncMatchAsync(repository.getTournamentById(matchId))
        showToast(if (refunded > 0) "Match cancelled & $refunded players refunded" else "Match cancelled")
    }
    fun cancelAllActiveMatchesWithRefund() {
        if (!isOwnerAdmin()) {
            showToast("Only Admin can cancel all matches")
            return
        }
        val count = repository.cancelAllActiveMatchesWithRefund()
        repository.state.value.tournaments.filter { it.status == MatchStatus.CANCELLED }.forEach { syncMatchAsync(it) }
        showToast(if (count > 0) "Cancelled $count active matches with refunds" else "No active matches to cancel")
    }
    fun deleteMatchesByStatus(status: MatchStatus) {
        if (!isOwnerAdmin()) {
            showToast("Only Admin can delete matches")
            return
        }
        val toDelete = repository.state.value.tournaments.filter { it.status == status }.map { it.id }
        val count = repository.deleteMatchesByStatus(status)
        toDelete.forEach { deleteMatchRemoteAsync(it) }
        showToast(if (count > 0) "Deleted $count ${status.label} matches" else "No ${status.label} matches found")
    }
    fun duplicateMatch(matchId: String) {
        if (!isOwnerAdmin()) {
            showToast("Only Admin can duplicate matches")
            return
        }
        val beforeIds = repository.state.value.tournaments.map { it.id }.toSet()
        repository.duplicateMatch(matchId)
        repository.state.value.tournaments.filter { it.id !in beforeIds }.forEach { syncMatchAsync(it) }
        showToast("Match duplicated for +1 day")
    }
    fun shiftMatchByOneDay(matchId: String) {
        if (!isOwnerAdmin()) {
            showToast("Only Admin can edit matches")
            return
        }
        repository.shiftMatchByOneDay(matchId)
        syncMatchAsync(repository.getTournamentById(matchId))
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
        if (!isOwnerAdmin()) {
            showToast("Only Admin can edit matches")
            return
        }
        repository.updateMatchDetails(matchId, title, entryFee, prizePool, perKill, maxPlayers, map, timeLabel, roomId, roomPassword, status)
        syncMatchAsync(repository.getTournamentById(matchId))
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
        if (!isOwnerAdmin()) {
            showToast("Only Admin can create matches")
            return
        }
        val beforeIds = repository.state.value.tournaments.map { it.id }.toSet()
        repository.quickGenerateMatches(mode, count, entryFee, prizePool, perKill, maxPlayers, map)
        repository.state.value.tournaments.filter { it.id !in beforeIds }.forEach { syncMatchAsync(it) }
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
        if (!isOwnerAdmin()) {
            showToast("Only Admin can edit matches")
            return
        }
        repository.updateFullMatch(
            matchId, title, mode, timeLabel, matchType, map, totalSlots,
            fakeJoinedCount, bannerImageUrl, entryFee, totalPrizePool,
            perKillPrize, prizeDistribution, rulesText
        )
        syncMatchAsync(repository.getTournamentById(matchId))
        showToast("Match updated successfully!")
    }

    fun saveMatchRoomOnly(matchId: String, roomId: String, roomPassword: String) {
        val updated = repository.saveMatchRoomOnly(matchId, roomId, roomPassword)
        val cleanId = roomId.trim()
        val cleanPass = roomPassword.trim()
        val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null }
        if (sync != null && updated != null) {
            viewModelScope.launch(Dispatchers.IO) {
                val res = sync.updateTournamentRoomCreds(matchId, cleanId, cleanPass, fallbackMatch = updated)
                if (res.isFailure) {
                    showToast("Room saved locally. Cloud update failed: ${res.exceptionOrNull()?.message ?: "Check Firestore rules"}")
                }
            }
        }
        if (updated != null && (cleanId.isNotBlank() || cleanPass.isNotBlank())) {
            val title = "Room ID & Password • #${updated.matchNumber}"
            val message = "Room ID: ${cleanId.ifBlank { "-" }} | Pass: ${cleanPass.ifBlank { "-" }} — ${updated.title}"
            sendTargetedRoomNotification(
                match = updated,
                title = title,
                message = message,
                emptyPlayersToast = "Room ID & Password saved live!"
            )
        } else {
            showToast("Room ID & Password saved live!")
        }
    }

    private fun commitMatchResultRemoteAsync(
        completedMatch: Tournament?,
        nextDayMatch: Tournament?
    ) {
        val target = completedMatch ?: return
        val sync = firebaseSync?.takeIf { it.currentFirebaseUser != null } ?: return
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            // Best-effort upload for banner & proof screenshots so Staff or offline media
            // NEVER blocks the atomic commit of the completed match + next-day match.
            var remoteCompleted = target
            var remoteNext = nextDayMatch
            val canUploadMedia = isOwnerAdmin()

            val bannerNorm = AdminContentStore.normalizePhoto(app, target.bannerImageUrl)
            if (canUploadMedia && bannerNorm.hash != null && bannerNorm.base64 != null) {
                runCatching { sync.uploadAdminMedia(bannerNorm.hash, bannerNorm.base64) }
            }
            if (bannerNorm.remoteUri != target.bannerImageUrl && bannerNorm.remoteUri.isNotBlank()) {
                remoteCompleted = remoteCompleted.copy(bannerImageUrl = bannerNorm.remoteUri)
                remoteNext = remoteNext?.copy(bannerImageUrl = bannerNorm.remoteUri)
            }
            if (bannerNorm.localUri != target.bannerImageUrl && bannerNorm.localUri.isNotBlank()) {
                repository.updateTournamentBannerUri(target.id, bannerNorm.localUri)
            }

            val normalizedScreens = target.resultScreenshots.map { raw ->
                val n = AdminContentStore.normalizePhoto(app, raw)
                if (canUploadMedia && n.hash != null && n.base64 != null) {
                    runCatching { sync.uploadAdminMedia(n.hash, n.base64) }
                }
                if (canUploadMedia && n.remoteUri.isNotBlank()) n.remoteUri else raw
            }
            val localScreens = target.resultScreenshots.map { raw ->
                AdminContentStore.normalizePhoto(app, raw).localUri.ifBlank { raw }
            }
            val resultImgNorm = AdminContentStore.normalizePhoto(app, target.resultImageUrl)
            if (canUploadMedia && resultImgNorm.hash != null && resultImgNorm.base64 != null) {
                runCatching { sync.uploadAdminMedia(resultImgNorm.hash, resultImgNorm.base64) }
            }
            val remoteResultImg = when {
                canUploadMedia && resultImgNorm.remoteUri.isNotBlank() -> resultImgNorm.remoteUri
                normalizedScreens.isNotEmpty() -> normalizedScreens.first()
                else -> target.resultImageUrl
            }
            val localResultImg = resultImgNorm.localUri.ifBlank { localScreens.firstOrNull().orEmpty() }
            if (localScreens != target.resultScreenshots || localResultImg != target.resultImageUrl) {
                repository.updateTournamentResultMedia(target.id, localResultImg, localScreens)
            }
            remoteCompleted = remoteCompleted.copy(
                resultImageUrl = remoteResultImg,
                resultScreenshots = normalizedScreens
            )

            val batchRes = sync.commitMatchResultAndNextDayBatch(remoteCompleted, remoteNext)
            if (batchRes.isFailure) {
                showToast("Saved locally. Cloud result sync failed: ${batchRes.exceptionOrNull()?.message ?: "Check Firestore rules"}")
            }
        }
    }

    fun saveMatchResultInfo(
        matchId: String,
        status: MatchStatus,
        resultImageUrl: String,
        note: String
    ) {
        val (updatedMatch, nextDayMatch) = repository.saveMatchResultInfo(matchId, status, resultImageUrl, note)
        commitMatchResultRemoteAsync(updatedMatch, nextDayMatch)
        val nextNote = if (nextDayMatch != null) " • Next day #${nextDayMatch.matchNumber} created!" else ""
        showToast("Result saved (${status.label})$nextNote")
    }

    fun updateHomeFeaturedMode(updated: HomeFeaturedMode) {
        repository.updateHomeFeaturedMode(updated)
        persistAdminContentAsync()
        showToast("Home mode card saved & synced!")
    }

    fun submitBatchMatchResults(
        matchId: String,
        rows: List<MatchResultRow>,
        screenshots: List<String>,
        note: String
    ) {
        val beforeIds = repository.state.value.tournaments.map { it.id }.toSet()
        val totalCredited = repository.submitBatchMatchResults(matchId, rows, screenshots, note)
        if (totalCredited < 0) {
            showToast("Total prize cannot exceed Match Prize Pool!")
            return
        }
        val completed = repository.getTournamentById(matchId)
        val createdNext = repository.state.value.tournaments.firstOrNull { it.id !in beforeIds }
        commitMatchResultRemoteAsync(completed, createdNext)
        if (isOwnerAdmin()) {
            persistAdminContentAsync()
        }
        val nextNote = if (createdNext != null) " • Next day #${createdNext.matchNumber} created!" else ""
        showToast(
            if (totalCredited > 0) "Result saved in Results! ₹$totalCredited prize distributed$nextNote"
            else "Result saved in Results!$nextNote"
        )
    }

    fun reopenMatch(matchId: String) {
        val reclaimed = repository.reopenMatch(matchId)
        syncMatchAsync(repository.getTournamentById(matchId))
        showToast(
            if (reclaimed > 0) "Match reopened & ₹$reclaimed prizes reclaimed!"
            else "Match reopened to Upcoming!"
        )
    }

    fun removeAllMatchRewards(matchId: String) {
        val reclaimed = repository.removeAllMatchRewards(matchId)
        syncMatchAsync(repository.getTournamentById(matchId))
        showToast(
            if (reclaimed > 0) "Removed all rewards! ₹$reclaimed reclaimed from players."
            else "All reward entries cleared!"
        )
    }

    companion object {
        private const val KEY_LAST_SEEN_BROADCAST_MS = "last_seen_broadcast_ms"
    }
}
