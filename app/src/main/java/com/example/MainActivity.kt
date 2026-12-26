package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Page
import com.example.notifications.FireX24MessagingService
import com.example.ui.KhelGalliViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.KgBackground
import com.example.ui.theme.KhelGalliTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.data.FirebaseInitHelper.ensureInitialized(this)
        FireX24MessagingService.ensureChannel(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )
        setContent {
            KhelGalliTheme {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(showSplash) {
                    if (showSplash) {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
                            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
                        )
                    } else {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
                            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
                        )
                    }
                }
                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 450),
                    label = "splash_transition"
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        KhelGalliApp()
                    }
                }
            }
        }
    }
}

@Composable
fun KhelGalliApp(vm: KhelGalliViewModel = viewModel()) {
    val state by vm.dataState.collectAsStateWithLifecycle()
    val backStack by vm.backStack.collectAsStateWithLifecycle()
    val modals by vm.modals.collectAsStateWithLifecycle()
    val isRefreshing by vm.isRefreshing.collectAsStateWithLifecycle()
    val isAuthLoading by vm.authLoading.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val current = backStack.last()
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun openExternalLink(raw: String, fallbackMsg: String) {
        val clean = raw.trim()
        if (clean.isEmpty()) {
            vm.showToast(fallbackMsg)
            return
        }
        val normalized = if (clean.startsWith("http://") || clean.startsWith("https://")) clean else "https://$clean"
        try {
            uriHandler.openUri(normalized)
        } catch (_: Exception) {
            vm.showToast(fallbackMsg)
        }
    }

    LaunchedEffect(modals.toastMessage) {
        val msg = modals.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    val showBottomBar = state.isLoggedIn && current.page in setOf(
        Page.HOME, Page.REFERRAL, Page.LEADERBOARD, Page.WALLET, Page.PROFILE
    )

    val containerColor = when {
        !state.isLoggedIn || current.page == Page.LOGIN || current.page == Page.SIGNUP -> androidx.compose.ui.graphics.Color.White
        current.page in setOf(
            Page.HOME, Page.GAME_MODES, Page.TOURNAMENTS, Page.MATCH_DETAILS, Page.JOIN_MATCH,
            Page.REFERRAL, Page.WALLET, Page.ADD_MONEY, Page.WITHDRAW, Page.LEADERBOARD,
            Page.PROFILE, Page.ADMIN
        ) -> androidx.compose.ui.graphics.Color.White
        else -> KgBackground
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(containerColor),
        containerColor = containerColor,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                KhelGalliBottomBar(
                    currentPage = current.page,
                    onTabSelected = { target ->
                        vm.navigate(target)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!state.isLoggedIn) {
                AuthScreen(
                    startOnSignUp = !state.hasRegisteredAccounts && current.page != Page.LOGIN,
                    onSignUp = { first, last, user, phone, email, pass, _ ->
                        vm.signUpWithFirebaseEmail(first, last, user, phone, email, pass)
                    },
                    onSignIn = { email, pass -> vm.signInWithFirebaseEmail(email, pass) },
                    onSendResetEmail = { email, onComplete ->
                        vm.sendPasswordResetEmail(email, onComplete)
                    },
                    isAuthLoading = isAuthLoading,
                    authErrorMessage = authError,
                    onClearError = { vm.clearAuthError() }
                )
            } else {
                val refreshablePages = setOf(
                    Page.HOME, Page.REFERRAL, Page.LEADERBOARD,
                    Page.WALLET, Page.PROFILE, Page.GAME_MODES, Page.TOURNAMENTS
                )
                val screenContent: @Composable () -> Unit = {
                    when (current.page) {
                    Page.HOME -> HomeScreen(
                        state = state,
                        onOpenProfile = { vm.navigate(Page.PROFILE) },
                        onOpenWallet = { vm.navigate(Page.WALLET) },
                        onOpenAddMoney = { vm.navigate(Page.ADD_MONEY) },
                        onOpenSupport = {
                            val supportLink = state.appConfig.supportUrl.trim()
                            if (supportLink.isNotEmpty()) {
                                openExternalLink(supportLink, "Opening Support...")
                            } else {
                                vm.openSupport()
                            }
                        },
                        onOpenInstagram = {
                            val waLink = state.appConfig.whatsappChatUrl.ifBlank { state.appConfig.whatsappChannelUrl }
                            openExternalLink(waLink, "Set your WhatsApp link in Admin → App Links!")
                        },
                        onOpenYouTube = {
                            openExternalLink(state.appConfig.youtubeUrl, "Set your YouTube link in Admin → App Links!")
                        },
                        onOpenNotifications = { vm.openNotifications() },
                        onOpenRules = { vm.openRules(null) },
                        onOpenAnnouncements = { vm.openAnnouncements() },
                        onOpenStatusMatches = { status ->
                            vm.navigate(Page.TOURNAMENTS, statusFilter = status)
                        },
                        onOpenModeMatches = { modeId ->
                            vm.navigate(Page.TOURNAMENTS, modeFilterId = modeId)
                        },
                        onOpenEsportsCategory = { category ->
                            vm.navigate(Page.GAME_MODES, modeFilterId = category)
                        },
                        onOpenTournaments = { vm.navigate(Page.TOURNAMENTS) },
                        onOpenMyContests = { status ->
                            vm.navigate(Page.TOURNAMENTS, statusFilter = status, onlyJoined = true)
                        },
                        isRefreshing = isRefreshing
                    )

                    Page.TOURNAMENTS -> TournamentsScreen(
                        state = state,
                        initialStatus = current.statusFilter,
                        modeFilterId = current.modeFilterId,
                        onlyJoined = current.onlyJoined,
                        onBack = { vm.navigateBack() },
                        onOpenDetails = { vm.navigate(Page.MATCH_DETAILS, matchId = it.id) },
                        onOpenJoin = { vm.navigate(Page.JOIN_MATCH, matchId = it.id) },
                        onOpenPrizePool = { vm.openPrizePool(it) },
                        onOpenRules = { vm.openRules(it) },
                        onOpenIdPass = { vm.openIdPass(it) },
                        onOpenResults = { vm.openResults(it) }
                    )

                    Page.GAME_MODES -> GameModesScreen(
                        state = state,
                        initialCategory = current.modeFilterId,
                        onBack = { vm.navigateBack() },
                        onSelectMode = { modeId ->
                            vm.navigate(Page.TOURNAMENTS, modeFilterId = modeId)
                        }
                    )

                    Page.MATCH_DETAILS -> MatchDetailsScreen(
                        state = state,
                        matchId = current.matchId,
                        onBack = { vm.navigateBack() },
                        onJoin = { vm.navigate(Page.JOIN_MATCH, matchId = it.id) },
                        onOpenIdPass = { vm.openIdPass(it) },
                        onOpenResults = { vm.openResults(it) },
                        onOpenPrizePool = { vm.openPrizePool(it) },
                        onCopyToast = { vm.showToast(it) }
                    )

                    Page.JOIN_MATCH -> JoinMatchScreen(
                        state = state,
                        matchId = current.matchId,
                        onBack = { vm.navigateBack() },
                        onConfirmJoinSlots = { matchId, entries ->
                            vm.joinMatchSlots(matchId, entries)
                        }
                    )

                    Page.WALLET -> WalletScreen(
                        state = state,
                        onBack = { vm.navigateBack() },
                        onOpenProfile = { vm.navigate(Page.PROFILE) },
                        onOpenSupport = { vm.openSupport() },
                        onAddMoney = { vm.navigate(Page.ADD_MONEY) },
                        onWithdraw = { vm.navigate(Page.WITHDRAW) },
                        onApplyTopUpDeal = { price, bonus, label ->
                            vm.applyTopUpDeal(price, bonus, label)
                        }
                    )

                    Page.ADD_MONEY -> AddMoneyScreen(
                        onBack = { vm.navigateBack() },
                        onSubmit = { amt, gw -> vm.addMoney(amt, gw) }
                    )

                    Page.WITHDRAW -> WithdrawScreen(
                        state = state,
                        onBack = { vm.navigateBack() },
                        onSubmit = { amt, upi -> vm.requestWithdraw(amt, upi) }
                    )

                    Page.REFERRAL -> ReferralScreen(
                        state = state,
                        onBack = { vm.navigateBack() },
                        onOpenProfile = { vm.navigate(Page.PROFILE) },
                        onOpenWallet = { vm.navigate(Page.WALLET) },
                        onOpenAddMoney = { vm.navigate(Page.ADD_MONEY) },
                        onOpenSupport = { vm.openSupport() },
                        onCopyToast = { vm.showToast(it) },
                        onClaimBonus = { vm.claimReferralBonus() }
                    )

                    Page.LEADERBOARD -> LeaderboardScreen(
                        state = state,
                        onBack = { vm.navigateBack() },
                        onOpenProfile = { vm.navigate(Page.PROFILE) },
                        onOpenWallet = { vm.navigate(Page.WALLET) },
                        onOpenAddMoney = { vm.navigate(Page.ADD_MONEY) },
                        onOpenSupport = { vm.openSupport() }
                    )

                    Page.PROFILE -> ProfileScreen(
                        state = state,
                        onBack = { vm.navigateBack() },
                        onOpenWallet = { vm.navigate(Page.WALLET) },
                        onOpenAddMoney = { vm.navigate(Page.ADD_MONEY) },
                        onOpenProfileDetails = { vm.navigate(Page.PROFILE_DETAILS) },
                        onOpenTournaments = { vm.navigate(Page.TOURNAMENTS, onlyJoined = true) },
                        onOpenStats = { vm.navigate(Page.GAME_STATS) },
                        onOpenLeaderboard = { vm.navigate(Page.LEADERBOARD) },
                        onOpenSupport = { vm.openSupport() },
                        onOpenAdmin = {
                            val isOwner = state.currentUser.isAdmin && com.example.data.AuthAccountStore.isAdminEmail(state.currentUser.email)
                            val isStaff = state.staffMembers.any { it.isActive && it.email.equals(state.currentUser.email, ignoreCase = true) }
                            if (isOwner || isStaff) {
                                vm.navigate(Page.ADMIN)
                            }
                        },
                        onRefreshAdminVerification = { vm.refreshAdminVerification() },
                        onLogout = { vm.logout() }
                    )

                    Page.PROFILE_DETAILS -> ProfileDetailsScreen(
                        state = state,
                        onBack = { vm.navigateBack() },
                        onChangePassword = { cur, newP, confP ->
                            vm.changePassword(cur, newP, confP)
                        }
                    )

                    Page.GAME_STATS -> GameStatsScreen(
                        state = state,
                        onBack = { vm.navigateBack() }
                    )

                    Page.ADMIN -> {
                        val isOwner = state.currentUser.isAdmin && com.example.data.AuthAccountStore.isAdminEmail(state.currentUser.email)
                        val isStaff = state.staffMembers.any { it.isActive && it.email.equals(state.currentUser.email, ignoreCase = true) }
                        if (isOwner || isStaff) {
                            AdminScreen(
                                state = state,
                                vm = vm,
                                isRefreshing = isRefreshing,
                                onBack = { vm.navigateBack() }
                            )
                        } else {
                            LaunchedEffect(Unit) { vm.navigate(Page.HOME, clearToRoot = true) }
                        }
                    }

                    Page.LOGIN, Page.SIGNUP -> AuthScreen(
                        startOnSignUp = current.page == Page.SIGNUP,
                        onSignUp = { first, last, user, phone, email, pass, _ ->
                            vm.signUpWithFirebaseEmail(first, last, user, phone, email, pass)
                        },
                        onSignIn = { email, pass -> vm.signInWithFirebaseEmail(email, pass) },
                        onSendResetEmail = { email, onComplete ->
                            vm.sendPasswordResetEmail(email, onComplete)
                        },
                        isAuthLoading = isAuthLoading,
                        authErrorMessage = authError,
                        onClearError = { vm.clearAuthError() }
                    )
                    }
                }
                if (current.page in refreshablePages) {
                    val skeletonVariant = when (current.page) {
                        Page.HOME -> null // HomeScreen keeps its HomeHeader visible & shows HomeShimmerSkeletonBody below it
                        Page.TOURNAMENTS -> RefreshSkeletonVariant.MATCH_LIST
                        Page.GAME_MODES -> RefreshSkeletonVariant.MODE_GRID
                        else -> RefreshSkeletonVariant.GENERIC_CARDS
                    }
                    KhelGalliRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = { vm.refresh() },
                        skeletonVariant = skeletonVariant,
                        indicatorTopPadding = if (current.page == Page.HOME) 64.dp else 6.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        screenContent()
                    }
                } else {
                    screenContent()
                }
            }
        }
    }

    // Global Modals
    if (modals.showNotifications) {
        NotificationsDialog(
            notifications = state.visibleNotifications,
            onDismiss = { vm.closeNotifications() }
        )
    }
    if (modals.showAnnouncements) {
        AnnouncementsDialog(
            announcements = state.announcements,
            onDismiss = { vm.closeAnnouncements() }
        )
    }
    if (modals.showSupport) {
        SupportDialog(
            appConfig = state.appConfig,
            onOpenLink = { url -> openExternalLink(url, "Set this link in Admin → App Links!") },
            onDismiss = { vm.closeSupport() }
        )
    }
    if (modals.showGeneralRules || modals.rulesMatch != null) {
        val targetMatch = modals.rulesMatch?.let { m ->
            state.tournaments.find { it.id == m.id } ?: m
        }
        val section = state.ruleSections.find {
            targetMatch != null && it.title.equals(targetMatch.section, ignoreCase = true)
        } ?: state.ruleSections.first()
        RulesDialog(
            title = targetMatch?.title ?: "FireX24 Fair Play Rules",
            rules = section.rules,
            onDismiss = { vm.closeRules() },
            onAction = targetMatch?.takeIf { m ->
                m.id !in state.joinedMatchIds &&
                    m.status == com.example.model.MatchStatus.UPCOMING &&
                    !m.isFull
            }?.let { m ->
                {
                    vm.closeRules()
                    vm.navigate(Page.JOIN_MATCH, matchId = m.id)
                }
            },
            actionLabel = "Continue to Join"
        )
    }
    modals.prizeMatch?.let { match ->
        val liveMatch = state.tournaments.find { it.id == match.id } ?: match
        PrizePoolDialog(match = liveMatch, onDismiss = { vm.closePrizePool() })
    }
    modals.idPassMatch?.let { match ->
        val liveMatch = state.tournaments.find { it.id == match.id } ?: match
        IdPassDialog(
            match = liveMatch,
            onCopy = { vm.showToast(it) },
            onDismiss = { vm.closeIdPass() }
        )
    }
    modals.resultsMatch?.let { match ->
        val liveMatch = state.tournaments.find { it.id == match.id } ?: match
        ResultsDialog(match = liveMatch, onDismiss = { vm.closeResults() })
    }
}
