package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.NoteReviewItem
import com.example.model.Tournament
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminNoteReviewsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var selectedReviewId by remember { mutableStateOf<String?>(null) }
    var distributingMatchId by remember { mutableStateOf<String?>(null) }

    val selectedReview = remember(state.noteReviews, selectedReviewId) {
        selectedReviewId?.let { id -> state.noteReviews.find { it.id == id } }
    }

    val distributingMatch = remember(state.tournaments, distributingMatchId) {
        distributingMatchId?.let { id -> state.tournaments.find { it.id == id } }
    }

    // If admin tapped "Submit Result & Distribute Prize", open the full non-blocking prize screen directly
    if (distributingMatch != null) {
        BackHandler { distributingMatchId = null }
        MatchUploadResultDetailView(
            match = distributingMatch,
            state = state,
            vm = vm,
            onBackToList = { distributingMatchId = null }
        )
        return
    }

    if (selectedReview != null) {
        val linkedMatch = remember(selectedReview, state.tournaments) {
            resolveMatchForReview(selectedReview, state.tournaments)
        }
        BackHandler { selectedReviewId = null }
        NoteReviewDetailScreen(
            review = selectedReview,
            linkedMatch = linkedMatch,
            state = state,
            vm = vm,
            onBack = { selectedReviewId = null },
            onSubmitResultClick = { match ->
                if (match != null) {
                    distributingMatchId = match.id
                } else {
                    vm.showToast("No linked match found for this note review.")
                }
            }
        )
        return
    }

    // Screen 1: Note Reviews List
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Note Reviews",
                    fontFamily = OutfitFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
                RefreshIconSquareButton(
                    onClick = { vm.refresh() },
                    tag = "note_reviews_refresh_btn"
                )
            }
        }

        if (state.noteReviews.isEmpty()) {
            item {
                AdminWhiteCard {
                    Text(
                        text = "No note reviews right now.",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = AdminTextMuted
                    )
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AdminCardBg,
                    border = BorderStroke(1.dp, AdminCardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        state.noteReviews.forEachIndexed { index, item ->
                            val linkedMatch = resolveMatchForReview(item, state.tournaments)
                            NoteReviewListRow(
                                item = item,
                                displayTitle = formatReviewHeading(item, linkedMatch),
                                onReviewClick = { selectedReviewId = item.id }
                            )
                            if (index < state.noteReviews.lastIndex) {
                                HorizontalDivider(
                                    color = AdminCardBorder.copy(alpha = 0.7f),
                                    thickness = 0.8.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteReviewListRow(
    item: NoteReviewItem,
    displayTitle: String,
    onReviewClick: () -> Unit
) {
    val staffDisplay = item.staffName.ifBlank { item.username }
    val statusLower = item.status.trim().lowercase()
    val statusColor = reviewStatusColor(item.status)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onReviewClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = displayTitle,
                fontFamily = OutfitFontFamily,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.note,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = AdminTextPrimary.copy(alpha = 0.88f),
                lineHeight = 17.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$staffDisplay •",
                    fontSize = 11.5.sp,
                    color = AdminTextMuted
                )
                Text(
                    text = statusLower,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }

        OutlinedButton(
            onClick = onReviewClick,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AdminCardBorderStrong),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = AdminFieldBg,
                contentColor = AdminTextPrimary
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("note_review_open_${item.id}")
        ) {
            Text(
                text = "Review",
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
        }
    }
}

@Composable
private fun NoteReviewDetailScreen(
    review: NoteReviewItem,
    linkedMatch: Tournament?,
    state: KhelGalliDataState,
    vm: KhelGalliViewModel,
    onBack: () -> Unit,
    onSubmitResultClick: (Tournament?) -> Unit
) {
    val heading = formatReviewHeading(review, linkedMatch)
    val staffDisplay = review.staffName.ifBlank { review.username }
    val phoneDisplay = review.staffPhone.ifBlank {
        state.allUsers.find {
            it.username.equals(staffDisplay, ignoreCase = true)
        }?.phone.orEmpty().ifBlank { "—" }
    }
    val statusLower = review.status.trim().lowercase()
    val statusColor = reviewStatusColor(review.status)

    val joinedPlayers = linkedMatch?.players.orEmpty()
    val distributedPrize = remember(linkedMatch) {
        linkedMatch?.results?.sumOf { it.winnings.coerceAtLeast(0) } ?: 0
    }
    val totalPrizePool = linkedMatch?.prizePool ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Back to reviews + Refresh row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("note_review_back_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to reviews",
                            tint = AdminTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Back to reviews",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminTextPrimary
                        )
                    }
                }
                RefreshIconSquareButton(
                    onClick = { vm.refresh() },
                    tag = "note_review_detail_refresh_btn"
                )
            }
        }

        // Match heading
        item {
            Text(
                text = heading,
                fontFamily = OutfitFontFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminTextPrimary
            )
        }

        // Staff Note callout card with vertical gold accent bar
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AdminCardBg,
                border = BorderStroke(1.dp, AdminCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(Color(0xFFEAB308))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Staff Note",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AdminTextMuted
                        )
                        Text(
                            text = review.note,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminTextPrimary,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "Staff: $staffDisplay • Phone: $phoneDisplay",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AdminTextPrimary.copy(alpha = 0.85f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = statusLower,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                            Text(
                                text = "• ${review.timestamp}",
                                fontSize = 11.5.sp,
                                color = AdminTextMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Non-blocking review status chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Resolved", "Pending", "Reopened").forEach { st ->
                                val selected = review.status.equals(st, ignoreCase = true)
                                val chipColor = reviewStatusColor(st)
                                Surface(
                                    onClick = { vm.updateNoteReviewStatus(review.id, st) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) chipColor else AdminFieldBg,
                                    border = BorderStroke(1.dp, if (selected) chipColor else AdminCardBorder),
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("note_review_status_${st.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = st,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else AdminTextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Note review status never blocks prize distribution.",
                            fontSize = 11.sp,
                            color = AdminTextMuted
                        )
                    }
                }
            }
        }

        // Joined Players header + Prize ratio
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Joined Players (${joinedPlayers.size})",
                    fontFamily = OutfitFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminTextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Prize",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AdminTextMuted
                    )
                    AdminCoinDot(15.dp)
                    Text(
                        text = "$distributedPrize /",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                    AdminCoinDot(15.dp)
                    Text(
                        text = "$totalPrizePool",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                }
            }
        }

        // Joined Players table
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AdminCardBg,
                border = BorderStroke(1.dp, AdminCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Table header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AdminFieldBg)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Username / Nickname",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminTextPrimary,
                            modifier = Modifier.weight(1.45f)
                        )
                        Text(
                            text = "Phone",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Slot",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminTextPrimary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(44.dp)
                        )
                    }
                    HorizontalDivider(color = AdminCardBorder, thickness = 0.8.dp)

                    if (joinedPlayers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No joined players in this match yet.",
                                fontSize = 12.5.sp,
                                color = AdminTextMuted
                            )
                        }
                    } else {
                        joinedPlayers.forEachIndexed { idx, slot ->
                            val playerUser = state.allUsers.find {
                                it.id == slot.userId || it.username.equals(slot.username, ignoreCase = true)
                            }
                            val phone = playerUser?.phone.orEmpty().ifBlank { "—" }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .padding(end = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = slot.username,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AdminTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = slot.ign.ifBlank { "—" },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = AdminTextPrimary.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = slot.userId,
                                        fontSize = 10.sp,
                                        color = AdminTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = phone,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AdminTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 6.dp)
                                )
                                Text(
                                    text = slot.slot.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AdminTextPrimary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(44.dp)
                                )
                            }
                            if (idx < joinedPlayers.lastIndex) {
                                HorizontalDivider(
                                    color = AdminCardBorder.copy(alpha = 0.65f),
                                    thickness = 0.7.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary non-blocking Submit Result & Distribute Prize button
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { onSubmitResultClick(linkedMatch) },
                enabled = linkedMatch != null,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminCoral,
                    contentColor = Color.White,
                    disabledContainerColor = AdminCoral.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("note_review_submit_result_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Submit Result & Distribute Prize",
                    fontFamily = OutfitFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun RefreshIconSquareButton(
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = AdminCardBg,
        border = BorderStroke(1.dp, AdminCardBorderStrong),
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Refresh",
                tint = AdminTextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun reviewStatusColor(status: String): Color {
    return when (status.trim().lowercase()) {
        "resolved", "approved" -> AdminGreenAccent
        "reopened", "rejected" -> AdminRedAccent
        else -> AdminAmber
    }
}

private fun resolveMatchForReview(review: NoteReviewItem, tournaments: List<Tournament>): Tournament? {
    if (review.matchId.isNotBlank()) {
        tournaments.find { it.id == review.matchId }?.let { return it }
    }
    if (review.matchNumber > 0) {
        tournaments.find { it.matchNumber == review.matchNumber }?.let { return it }
    }
    val hashNum = Regex("#(\\d+)").find(review.matchTitle)?.groupValues?.getOrNull(1)?.toIntOrNull()
    if (hashNum != null) {
        tournaments.find { it.matchNumber == hashNum }?.let { return it }
    }
    return tournaments.find {
        it.title.equals(review.matchTitle, ignoreCase = true) ||
            it.title.contains(review.matchTitle, ignoreCase = true)
    }
}

private fun formatReviewHeading(review: NoteReviewItem, match: Tournament?): String {
    val num = when {
        review.matchNumber > 0 -> review.matchNumber
        match != null -> match.matchNumber
        else -> 0
    }
    val title = review.matchTitle.ifBlank { match?.title.orEmpty() }
    return if (num > 0 && !title.contains("#$num")) {
        "#$num $title"
    } else {
        title.ifBlank { "Match Review" }
    }
}
