package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.KhelGalliDataState
import com.example.model.GameMode
import com.example.model.MatchStatus
import com.example.ui.components.AnnouncementBar
import com.example.ui.components.HeroBannerCarousel
import com.example.ui.components.HomeHeader
import com.example.ui.components.HomeShimmerSkeletonBody
import com.example.ui.components.artworkResFor
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    state: KhelGalliDataState,
    onOpenProfile: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAddMoney: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenInstagram: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenAnnouncements: () -> Unit = onOpenRules,
    onOpenStatusMatches: (MatchStatus) -> Unit,
    onOpenModeMatches: (String) -> Unit,
    onOpenEsportsCategory: (String) -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenMyContests: (MatchStatus?) -> Unit = { status ->
        if (status != null) onOpenStatusMatches(status) else onOpenTournaments()
    },
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bodyOffsetDp by animateDpAsState(
        targetValue = if (isRefreshing) 10.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 320f),
        label = "home_body_settle_offset"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5FA))
    ) {
        // 1. Clean White Top Header stays pinned and razor-sharp during refresh
        HomeHeader(
            user = state.currentUser,
            unreadCount = state.unreadNotificationCount,
            onProfileClick = onOpenProfile,
            onWalletClick = onOpenWallet,
            onAddMoneyClick = onOpenAddMoney,
            onSupportClick = onOpenSupport
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Real Home feed stays mounted at all times so images never flicker or reload harshly
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = bodyOffsetDp.toPx()
                    },
                contentPadding = PaddingValues(top = 4.dp, bottom = 36.dp)
            ) {
                // 2. Soft Blush Announcement Ticker (live-managed from Admin Panel)
                val activeAnnouncement = state.announcements.firstOrNull { it.isActive }
                if (activeAnnouncement != null) {
            item {
                AnnouncementBar(
                    text = activeAnnouncement.text,
                    onClick = onOpenAnnouncements,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        // 3. Dramatic Red Esports Hero Banner (live-managed from Admin Panel)
        val activeBanners = state.banners.filter { it.isActive }
        if (activeBanners.isNotEmpty()) {
            item {
                HeroBannerCarousel(
                    banners = activeBanners,
                    promoFallbackUrl = state.appConfig.promoBannerLinkUrl.ifBlank { state.appConfig.whatsappChannelUrl },
                    onBannerClick = onOpenTournaments,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }

        // 4. Four Red Rounded-Square Quick Action Buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionTile(
                    label = "Wallet",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    tag = "quick_wallet",
                    onClick = onOpenWallet,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "WhatsApp",
                    icon = Icons.Rounded.Chat,
                    drawableRes = R.drawable.ic_whatsapp,
                    tag = "quick_whatsapp",
                    onClick = onOpenInstagram,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "YouTube",
                    icon = Icons.Rounded.PlayCircle,
                    tag = "quick_youtube",
                    onClick = onOpenYouTube,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Support",
                    icon = Icons.Rounded.HeadsetMic,
                    tag = "quick_support",
                    onClick = onOpenSupport,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. Esports Games Header + "• LIVE" Red Pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 18.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(KgRedPrimary)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Esports Games",
                            fontFamily = OutfitFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KgTextDark,
                            lineHeight = 22.sp
                        )
                        Text(
                            text = "Big winnings for all",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = KgTextMutedLight
                        )
                    }
                }

                Surface(
                    onClick = { onOpenStatusMatches(MatchStatus.ONGOING) },
                    shape = CircleShape,
                    color = KgRedPrimary,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .testTag("live_pill_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(KgWhite)
                        )
                        Text(
                            text = "LIVE",
                            color = KgWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }
        }

        // 6. Featured Home Mode Cards (live-managed from Admin Panel → Home Modes)
        val enabledHomeModes = state.homeFeaturedModes.filter { it.isEnabled }
        if (enabledHomeModes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    enabledHomeModes.forEachIndexed { idx, mode ->
                        FeaturedEsportsCard(
                            titleTop = mode.titleTop,
                            titleBottom = mode.titleBottom,
                            badgeText = mode.badgeText,
                            artworkRes = artworkResFor(mode.artworkKey),
                            customImageUrl = mode.customImageUrl,
                            accentTint = if (idx % 2 == 0) KgRedPrimary else Color(0xFFB45309),
                            tag = "featured_mode_card_${mode.id}",
                            onClick = { onOpenEsportsCategory(mode.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 7. My Contests Section (visible peeking right below the featured cards just like screenshot!)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(26.dp)
                                .clip(CircleShape)
                                .background(KgRedPrimary)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "My Contests",
                            fontFamily = OutfitFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KgTextDark
                        )
                    }
                    Text(
                        text = "View All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = KgRedPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenMyContests(null) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val myJoinedMatches = state.tournaments.filter { it.id in state.joinedMatchIds }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ContestStatusTile(
                        title = "Ongoing",
                        icon = Icons.Rounded.Bolt,
                        tint = KgRedPrimary,
                        bg = KgRedTintBg,
                        count = myJoinedMatches.count { it.status == MatchStatus.ONGOING },
                        tag = "status_ongoing_card",
                        onClick = { onOpenMyContests(MatchStatus.ONGOING) },
                        modifier = Modifier.weight(1f)
                    )
                    ContestStatusTile(
                        title = "Upcoming",
                        icon = Icons.Rounded.CalendarMonth,
                        tint = Color(0xFF0284C7),
                        bg = Color(0xFFF0F9FF),
                        count = myJoinedMatches.count { it.status == MatchStatus.UPCOMING },
                        tag = "status_upcoming_card",
                        onClick = { onOpenMyContests(MatchStatus.UPCOMING) },
                        modifier = Modifier.weight(1f)
                    )
                    ContestStatusTile(
                        title = "Completed",
                        icon = Icons.Rounded.CheckCircle,
                        tint = KgGreen,
                        bg = Color(0xFFF0FDF4),
                        count = myJoinedMatches.count { it.status == MatchStatus.COMPLETED },
                        tag = "status_completed_card",
                        onClick = { onOpenMyContests(MatchStatus.COMPLETED) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
            }

            // Silky crossfading shimmer skeleton overlay directly below the pinned header
            androidx.compose.animation.AnimatedVisibility(
                visible = isRefreshing,
                enter = fadeIn(tween(durationMillis = 190, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(durationMillis = 400, easing = FastOutSlowInEasing)),
                modifier = Modifier.fillMaxSize()
            ) {
                HomeShimmerSkeletonBody()
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    drawableRes: Int? = null
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = KgRedPrimary.copy(alpha = 0.35f),
                    spotColor = KgRedPrimary.copy(alpha = 0.35f)
                )
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(KgRedBright, KgRedPrimary))),
            contentAlignment = Alignment.Center
        ) {
            if (drawableRes != null) {
                Icon(
                    painter = painterResource(drawableRes),
                    contentDescription = label,
                    tint = KgWhite,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = KgWhite,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = KgTextDarkSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun FeaturedEsportsCard(
    titleTop: String,
    titleBottom: String,
    badgeText: String,
    artworkRes: Int,
    customImageUrl: String,
    accentTint: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = KgWhite,
        shadowElevation = 6.dp,
        modifier = modifier
            .aspectRatio(0.80f)
            .border(1.dp, KgCardStrokeLight, RoundedCornerShape(22.dp))
            .testTag(tag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val hasCustomImage = customImageUrl.isNotBlank()
            val context = LocalContext.current
            if (hasCustomImage) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(customImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "$titleTop $titleBottom",
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
                // Only a gentle bottom fade behind white title text so uploaded image stays bright & true
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.62f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.50f)
                            )
                        )
                )
            } else {
                Image(
                    painter = painterResource(artworkRes),
                    contentDescription = "$titleTop $titleBottom",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    accentTint.copy(alpha = 0.14f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
            }

            // Red badge pill at top-left (only shown if non-blank)
            if (badgeText.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KgRedPrimary)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = KgLiveGreen,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = badgeText,
                        color = KgWhite,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Title at bottom-left
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 46.dp, end = 12.dp)
            ) {
                Text(
                    text = titleTop,
                    color = KgWhite,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    lineHeight = 19.sp
                )
                Text(
                    text = titleBottom,
                    color = KgAmber,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 15.sp,
                    lineHeight = 17.sp
                )
            }

            // White rounded "PLAY ▶" pill button at bottom-right
            Surface(
                shape = CircleShape,
                color = KgWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "PLAY",
                        color = KgTextDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    )
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = KgTextDark,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ContestStatusTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    count: Int,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = Color(0xFF94A3B8).copy(alpha = 0.38f),
                spotColor = Color(0xFF64748B).copy(alpha = 0.36f)
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC))
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                ),
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .border(1.dp, tint.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A), maxLines = 1)
            Text("$count matches", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B), maxLines = 1)
        }
    }
}

@Composable
fun GameModeCard(
    mode: GameMode,
    liveCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasCustomImage = mode.customImageUrl.isNotBlank()
    val context = LocalContext.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(KgWhite)
            .border(1.dp, KgCardStrokeLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("game_mode_${mode.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.95f)
                .background(if (hasCustomImage) Color(0xFFF1F5F9) else KgSurface)
        ) {
            if (hasCustomImage) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(mode.customImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = mode.title,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(artworkResFor(mode.artworkKey)),
                    contentDescription = mode.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )
            }
            if (liveCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(KgRedPrimary)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$liveCount LIVE",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        color = KgWhite
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KgRedPrimary)
                .padding(horizontal = 4.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = mode.title,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                letterSpacing = 0.2.sp
            )
        }
    }
}
