package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.KhelGalliDataState
import com.example.model.MatchStatus
import com.example.model.Tournament
import com.example.ui.components.artworkResFor
import com.example.ui.theme.*

@Composable
fun TournamentsScreen(
    state: KhelGalliDataState,
    initialStatus: MatchStatus?,
    modeFilterId: String?,
    onlyJoined: Boolean = false,
    onBack: () -> Unit,
    onOpenDetails: (Tournament) -> Unit,
    onOpenJoin: (Tournament) -> Unit,
    onOpenPrizePool: (Tournament) -> Unit,
    onOpenRules: (Tournament) -> Unit,
    onOpenIdPass: (Tournament) -> Unit,
    onOpenResults: (Tournament) -> Unit
) {
    BackHandler(onBack = onBack)

    val isCategoryFilter = modeFilterId?.startsWith("category:") == true
    val categoryName = if (isCategoryFilter) modeFilterId?.removePrefix("category:") else null
    val selectedModeTitle = when {
        onlyJoined -> "MY CONTESTS"
        categoryName != null -> if (categoryName.equals("Battle Royale", ignoreCase = true)) "FULL MAP" else categoryName.uppercase()
        else -> state.gameModes.find { it.id == modeFilterId }?.title?.uppercase()
    }

    val matchingModeList = remember(state.tournaments, state.joinedMatchIds, modeFilterId, onlyJoined) {
        state.tournaments.filter { m ->
            val modeMatches = when {
                modeFilterId == null -> true
                categoryName != null -> m.section.equals(categoryName, ignoreCase = true)
                else -> m.modeId == modeFilterId
            }
            val joinedMatches = if (onlyJoined) m.id in state.joinedMatchIds else true
            modeMatches && joinedMatches
        }
    }

    val resolvedInitialStatus = remember(initialStatus, onlyJoined, matchingModeList) {
        when {
            initialStatus != null -> initialStatus
            onlyJoined -> when {
                matchingModeList.any { it.status == MatchStatus.ONGOING } -> MatchStatus.ONGOING
                matchingModeList.any { it.status == MatchStatus.UPCOMING } -> MatchStatus.UPCOMING
                matchingModeList.any { it.status == MatchStatus.COMPLETED } -> MatchStatus.COMPLETED
                else -> MatchStatus.UPCOMING
            }
            else -> MatchStatus.UPCOMING
        }
    }

    var selectedStatus by remember(initialStatus, onlyJoined) {
        mutableStateOf(resolvedInitialStatus)
    }

    val liveCount = remember(matchingModeList) { matchingModeList.count { it.status == MatchStatus.ONGOING } }
    val upcomingCount = remember(matchingModeList) { matchingModeList.count { it.status == MatchStatus.UPCOMING } }
    val resultCount = remember(matchingModeList) { matchingModeList.count { it.status == MatchStatus.COMPLETED } }

    val filtered = remember(matchingModeList, selectedStatus) {
        matchingModeList.filter { it.status == selectedStatus }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
    ) {
        // 1. Minimal Crisp White Header matching screenshot ("← CLASH SQUAD")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KgWhite)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = KgTextDark,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = selectedModeTitle ?: "MATCHES",
                fontFamily = OutfitFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgTextDark,
                letterSpacing = 0.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 2. Clean 3-Segment Status Tab Strip with Count Badges (Live / Upcoming / Result)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KgWhite)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF3F5F8))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScreenshotStatusTab(
                    label = "Live",
                    icon = Icons.Rounded.Sensors,
                    count = liveCount,
                    isSelected = selectedStatus == MatchStatus.ONGOING,
                    badgeBgUnselected = Color(0xFFD1FAE5),
                    badgeTextUnselected = Color(0xFF059669),
                    testTag = "tournament_tab_ongoing",
                    onClick = { selectedStatus = MatchStatus.ONGOING },
                    modifier = Modifier.weight(1f)
                )
                ScreenshotStatusTab(
                    label = "Upcoming",
                    icon = Icons.Rounded.Schedule,
                    count = upcomingCount,
                    isSelected = selectedStatus == MatchStatus.UPCOMING,
                    badgeBgUnselected = Color(0xFFFEE2E2),
                    badgeTextUnselected = Color(0xFFDC2626),
                    testTag = "tournament_tab_upcoming",
                    onClick = { selectedStatus = MatchStatus.UPCOMING },
                    modifier = Modifier.weight(1.15f)
                )
                ScreenshotStatusTab(
                    label = "Result",
                    icon = Icons.Rounded.EmojiEvents,
                    count = resultCount,
                    isSelected = selectedStatus == MatchStatus.COMPLETED,
                    badgeBgUnselected = Color(0xFFE2E8F0),
                    badgeTextUnselected = Color(0xFF475569),
                    testTag = "tournament_tab_completed",
                    onClick = { selectedStatus = MatchStatus.COMPLETED },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Match Cards List
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(KgRedTintBg)
                            .border(1.2.dp, KgRedTintBorder, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = KgRedPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (onlyJoined) {
                            "No joined ${selectedStatus.label.lowercase()} matches"
                        } else {
                            "No ${selectedStatus.label.lowercase()} matches right now"
                        },
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgTextDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (onlyJoined) {
                            "Join an upcoming match to track it here."
                        } else {
                            "Check another tab or pull down to refresh."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = KgTextMutedLight
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { match ->
                    val isJoined = match.id in state.joinedMatchIds
                    ScreenshotMatchCard(
                        match = match,
                        isJoined = isJoined,
                        onCardClick = { onOpenDetails(match) },
                        onJoinClick = { onOpenJoin(match) },
                        onRulesClick = { onOpenRules(match) },
                        onResultsClick = { onOpenResults(match) }
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun ScreenshotStatusTab(
    label: String,
    icon: ImageVector,
    count: Int,
    isSelected: Boolean,
    badgeBgUnselected: Color,
    badgeTextUnselected: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) Color(0xFFDF292D) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) KgWhite else Color(0xFF475569),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isSelected) KgWhite else Color(0xFF1F2937),
            maxLines = 1
        )
        if (count > 0) {
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) KgWhite.copy(alpha = 0.25f) else badgeBgUnselected)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) KgWhite else badgeTextUnselected
                )
            }
        }
    }
}

@Composable
private fun ScreenshotMatchCard(
    match: Tournament,
    isJoined: Boolean,
    onCardClick: () -> Unit,
    onJoinClick: () -> Unit,
    onRulesClick: () -> Unit,
    onResultsClick: () -> Unit
) {
    val progress = if (match.maxPlayers > 0) {
        (match.displayedPlayersCount.toFloat() / match.maxPlayers.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val teamType = match.matchTypeLabel.ifBlank {
        when {
            match.mode.contains("SQUAD", ignoreCase = true) || match.mode.contains("4V4", ignoreCase = true) -> "Squad"
            match.mode.contains("DUO", ignoreCase = true) || match.mode.contains("2V2", ignoreCase = true) -> "Duo"
            else -> "Solo"
        }
    }

    val isCompleted = match.status == MatchStatus.COMPLETED
    val isLive = match.status == MatchStatus.ONGOING
    val cardTap = if (isCompleted) onResultsClick else onCardClick
    val displayedPrizePool = if (match.prizePool > 0) match.prizePool else match.perKillAmount * match.maxPlayers

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 7.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.10f),
                spotColor = Color.Black.copy(alpha = 0.10f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(KgWhite)
            .border(
                width = if (isJoined) 1.5.dp else 1.dp,
                color = if (isJoined) Color(0xFF16A34A) else Color(0xFFE5E7EB),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = cardTap)
            .testTag("tournament_card_${match.id}")
    ) {
        // 1. Edge-to-Edge Match Banner: show raw custom photo with ZERO overlays when uploaded
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .background(Color(0xFF120305))
                .clickable(onClick = cardTap)
        ) {
            if (match.bannerImageUrl.isNotBlank()) {
                AsyncImage(
                    model = match.bannerImageUrl,
                    contentDescription = match.title,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(artworkResFor(match.artworkKey)),
                    contentDescription = match.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Rich crimson-black gradient heavier on the right so default rules overlay reads razor-sharp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xFF190406).copy(alpha = 0.25f),
                                0.35f to Color(0xFF1C0305).copy(alpha = 0.72f),
                                1.0f to Color(0xFF120203).copy(alpha = 0.94f)
                            )
                        )
                )

                // Top-left FREE FIRE micro tag (only on default built-in artwork)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(0.8.dp, KgWhite.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "FREE FIRE",
                        color = KgWhite,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Right Side: Tournament Title + Rules Box (only on default built-in artwork)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.66f)
                        .padding(top = 8.dp, end = 10.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = match.section.uppercase(),
                                style = TextStyle(
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    color = Color(0xFFFFD8D8),
                                    shadow = Shadow(Color(0xFFDC2626), Offset(0f, 2f), 8f)
                                ),
                                lineHeight = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "— TOURNAMENT —",
                                color = KgWhite,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        // Mini KG logo mark at top-right of banner
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.5.dp, KgRedBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "KG",
                                color = KgWhite,
                                fontFamily = OutfitFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }

                    // Red-bordered Compact Rules List inside Banner
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1A0507).copy(alpha = 0.85f))
                            .border(1.dp, Color(0xFFDC2626).copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                            .clickable { if (isCompleted) onResultsClick() else onRulesClick() }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.5.dp)
                    ) {
                        BannerRuleLine(Icons.Rounded.Schedule, "IDP TIME - EXACTLY AT MATCH TIME")
                        BannerRuleLine(Icons.Rounded.PlayArrow, "START TIME - AFTER 5 MINS OF IDP")
                        BannerRuleLine(Icons.Rounded.Group, "MINIMUM LEVEL - 40 LVL")
                        BannerRuleLine(Icons.Rounded.Warning, "UNFAIR PRACTICES - INVITING")
                        BannerRuleLine(Icons.Rounded.Block, "UNREGISTERED LEADS TO BAN")
                        BannerRuleLine(Icons.Rounded.Close, "BANNED ITEMS IN RULES")
                    }
                }
            }
        }

        // 2. White Card Body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Emblem + Title + Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.firex24_splash),
                    contentDescription = "FIREx24 Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(1.5.dp, KgRedPrimary, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.title.ifBlank { "#${match.matchNumber}" },
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Time: ${match.timeLabel}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                }
                if (isLive) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFFEE2E2))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626))
                        )
                        Text(
                            text = "LIVE",
                            color = Color(0xFFDC2626),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Stats Row 1: PRIZE POOL | PER KILL | ENTRY FEE (no prize pool popup on coin tap)
            Row(modifier = Modifier.fillMaxWidth()) {
                CoinStatColumn(
                    label = "PRIZE POOL",
                    value = displayedPrizePool.toString(),
                    onClick = if (isCompleted) onResultsClick else null,
                    modifier = Modifier.weight(1f)
                )
                CoinStatColumn(
                    label = "PER KILL",
                    value = match.perKillAmount.toString(),
                    onClick = if (isCompleted) onResultsClick else null,
                    modifier = Modifier.weight(1f)
                )
                CoinStatColumn(
                    label = "ENTRY FEE",
                    value = if (match.entryFee == 0) "FREE" else match.entryFee.toString(),
                    showCoin = match.entryFee > 0,
                    onClick = if (isCompleted) onResultsClick else null,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Stats Row 2: TYPE | VERSION | MAP
            Row(modifier = Modifier.fillMaxWidth()) {
                TextStatColumn(label = "TYPE", value = teamType, modifier = Modifier.weight(1f))
                TextStatColumn(label = "VERSION", value = "TPP", modifier = Modifier.weight(1f))
                TextStatColumn(label = "MAP", value = match.map, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Progress Bar + Rounded Action Pill Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE5E7EB))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFDC2626))
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (match.isDisplayedFull) "Match full" else "Only ${match.displayedSpotsLeft} spots left",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569)
                        )
                        Text(
                            text = "${match.displayedPlayersCount}/${match.maxPlayers}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                    }
                }

                // Pill Button: RESULT / JOINED / FULL / JOIN (hidden when Live or Cancelled and not joined)
                val buttonSpec: Quad<String, Color, (() -> Unit)?, Boolean>? = when {
                    isCompleted -> Quad("RESULT", Color(0xFF16A34A), onResultsClick, true)
                    isJoined -> Quad("JOINED", Color(0xFF16A34A), null, false)
                    isLive || match.status == MatchStatus.CANCELLED -> null
                    match.isFull -> Quad("FULL", Color(0xFFB4BCC8), null, false)
                    else -> Quad("JOIN", Color(0xFFDF292D), onJoinClick, true)
                }

                if (buttonSpec != null) {
                    val (btnText, btnBg, btnAction, enabled) = buttonSpec
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 96.dp, minHeight = 46.dp)
                            .clip(RoundedCornerShape(50))
                            .background(btnBg)
                            .then(
                                if (enabled && btnAction != null) Modifier.clickable(onClick = btnAction)
                                else Modifier
                            )
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .testTag("join_button_${match.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = btnText,
                            fontFamily = OutfitFontFamily,
                            color = KgWhite,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun BannerRuleLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFEF4444),
            modifier = Modifier.size(10.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            color = KgWhite.copy(alpha = 0.92f),
            fontSize = 7.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CoinStatColumn(
    label: String,
    value: String,
    showCoin: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 0.4.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showCoin) {
                MiniGoldCoinIcon()
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (showCoin) Color(0xFFC81E1E) else Color(0xFF16A34A)
            )
        }
    }
}

@Composable
private fun TextStatColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 0.4.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MiniGoldCoinIcon() {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B))
                )
            )
            .border(1.dp, Color(0xFFD97706), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.AccountBalance,
            contentDescription = null,
            tint = Color(0xFF92400E),
            modifier = Modifier.size(11.dp)
        )
    }
}
