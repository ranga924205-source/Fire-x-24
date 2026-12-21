package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.LeaderboardEntry
import com.example.ui.components.HomeHeader
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LeaderboardScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAddMoney: () -> Unit,
    onOpenSupport: () -> Unit
) {
    BackHandler(onBack = onBack)

    val sorted = remember(state.leaderboard) {
        state.leaderboard.sortedByDescending { it.totalWinnings }
    }
    val topOne = sorted.getOrNull(0)
    val topTwo = sorted.getOrNull(1)
    val topThree = sorted.getOrNull(2)
    val rest = if (sorted.size > 3) sorted.drop(3) else emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(KgWhite),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // 1. Same Crisp White Header
        item {
            HomeHeader(
                user = state.currentUser,
                unreadCount = state.unreadNotificationCount,
                onProfileClick = onOpenProfile,
                onWalletClick = onOpenWallet,
                onAddMoneyClick = onOpenAddMoney,
                onSupportClick = onOpenSupport
            )
        }

        // 2. Hero Deep Crimson TOP PLAYERS Podium Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = KgRedPrimary.copy(alpha = 0.28f),
                        spotColor = KgRedPrimary.copy(alpha = 0.28f)
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF96181F), Color(0xFF7B1218))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Trophy + TOP PLAYERS
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFACC15),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "TOP PLAYERS",
                            fontFamily = OutfitFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFBBF24),
                            letterSpacing = 1.4.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // 3-Column Podium: #2 Left | #1 Center Elevated | #3 Right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (topTwo != null) {
                            PodiumPlayerColumn(
                                entry = topTwo,
                                rank = 2,
                                avatarSize = 66.dp,
                                circleColor = Color(0xFF9E6B6B).copy(alpha = 0.65f),
                                trophyTint = Color(0xFFD1D5DB),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 2.dp)
                            )
                        }
                        if (topOne != null) {
                            PodiumPlayerColumn(
                                entry = topOne,
                                rank = 1,
                                avatarSize = 82.dp,
                                circleColor = Color(0xFF9A5612),
                                trophyTint = Color(0xFFFACC15),
                                modifier = Modifier
                                    .weight(1.1f)
                                    .padding(bottom = 16.dp)
                            )
                        }
                        if (topThree != null) {
                            PodiumPlayerColumn(
                                entry = topThree,
                                rank = 3,
                                avatarSize = 60.dp,
                                circleColor = Color(0xFF8C3B2B).copy(alpha = 0.72f),
                                trophyTint = Color(0xFFD97706),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. All Rankings Header
        item {
            Text(
                text = "All Rankings",
                fontFamily = OutfitFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgTextDark,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp, bottom = 8.dp)
            )
        }

        // 4. Clean White Ranking List Rows (#4+)
        itemsIndexed(rest, key = { _, item -> item.id }) { index, entry ->
            RankListRow(
                rank = index + 4,
                entry = entry,
                isCurrentUser = entry.username.equals(state.currentUser.username, ignoreCase = true)
            )
            if (index < rest.lastIndex) {
                HorizontalDivider(
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun PodiumPlayerColumn(
    entry: LeaderboardEntry,
    rank: Int,
    avatarSize: Dp,
    circleColor: Color,
    trophyTint: Color,
    modifier: Modifier = Modifier
) {
    val initial = entry.username.firstOrNull()?.uppercase() ?: "?"
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(entry.totalWinnings)

    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = "Rank $rank",
            tint = trophyTint,
            modifier = Modifier.size(if (rank == 1) 28.dp else 23.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                fontFamily = OutfitFontFamily,
                fontSize = if (rank == 1) 30.sp else 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgWhite
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = entry.username,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = KgWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RankGoldCoin(size = 15.dp)
            Text(
                text = formatted,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFBBF24)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "#$rank",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = KgWhite.copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun RankListRow(
    rank: Int,
    entry: LeaderboardEntry,
    isCurrentUser: Boolean
) {
    val initial = entry.username.firstOrNull()?.uppercase() ?: "?"
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(entry.totalWinnings)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isCurrentUser) KgRedTintBg.copy(alpha = 0.6f) else KgWhite)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF475569),
            modifier = Modifier.width(36.dp)
        )
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (isCurrentUser) KgRedPrimary.copy(alpha = 0.16f) else Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                fontFamily = OutfitFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isCurrentUser) KgRedPrimary else KgWhite
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.username,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = KgTextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${entry.totalWins} wins • ${entry.totalKills} kills",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            RankGoldCoin(size = 18.dp)
            Text(
                text = formatted,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFD99400)
            )
        }
    }
}

@Composable
private fun RankGoldCoin(size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFFE566), Color(0xFFF5B700), Color(0xFFD98A00))
                )
            )
            .border(1.dp, Color(0xFFFFF2A6), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.AccountBalance,
            contentDescription = null,
            tint = Color(0xFF92400E),
            modifier = Modifier.size(size * 0.54f)
        )
    }
}
