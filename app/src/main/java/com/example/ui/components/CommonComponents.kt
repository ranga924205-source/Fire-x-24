package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import coil.compose.AsyncImage
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.*
import com.example.ui.theme.*
import java.util.Locale

fun artworkResFor(key: String): Int = when (key.lowercase()) {
    "cs" -> R.drawable.img_mode_cs_1797776552719
    "lw" -> R.drawable.img_mode_lw_1797776553213
    else -> R.drawable.img_mode_br_1797776551791
}

@Composable
fun GoldenCoinBadge(size: Dp = 20.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(colors = listOf(Color(0xFFFCD34D), KgAmber, KgGoldDark))
            )
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(colors = listOf(KgGoldDark, KgAmber))
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "₹",
            color = KgTextDark,
            fontSize = (size.value * 0.55f).sp,
            fontWeight = FontWeight.Black,
            lineHeight = (size.value * 0.6f).sp
        )
    }
}

@Composable
fun HomeHeader(
    user: User,
    unreadCount: Int,
    onProfileClick: () -> Unit,
    onWalletClick: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(KgWhite)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Circular App Logo Photo (replacing KG text badge)
        Image(
            painter = painterResource(id = R.drawable.app_icon_foreground_1797776528670),
            contentDescription = "FireX24 logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(CircleShape)
                .border(2.dp, KgRedPrimary, CircleShape)
                .clickable(onClick = onProfileClick)
                .testTag("home_avatar_button")
        )

        // Username + Red Brand Subtitle
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onProfileClick)
        ) {
            Text(
                text = user.username,
                fontFamily = OutfitFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgTextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
            Text(
                text = "FireX24",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = KgRedPrimary,
                maxLines = 1,
                lineHeight = 14.sp
            )
        }

        // Support Headset Icon (48dp touch target)
        IconButton(
            onClick = onSupportClick,
            modifier = Modifier.testTag("header_support_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.HeadsetMic,
                contentDescription = "Support",
                tint = KgTextDarkSecondary,
                modifier = Modifier.size(23.dp)
            )
        }

        // Vibrant Red Wallet Pill: [wallet] 278.00 | +
        Surface(
            shape = CircleShape,
            color = KgRedPrimary,
            shadowElevation = 6.dp,
            modifier = Modifier
                .defaultMinSize(minHeight = 44.dp)
                .testTag("header_wallet_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clickable(onClick = onWalletClick)
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = "Wallet",
                        tint = KgWhite,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f", user.wallet.total),
                        color = KgWhite,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(KgWhite.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAddMoneyClick)
                        .testTag("header_add_cash_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Cash",
                        tint = KgWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnnouncementBar(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .shadow(
                elevation = 5.dp,
                shape = barShape,
                ambientColor = KgRedPrimary.copy(alpha = 0.16f),
                spotColor = KgRedPrimary.copy(alpha = 0.18f)
            )
            .clip(barShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFFF5F5), Color(0xFFFFFBFB), Color(0xFFFFF2F2))
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFCA5A5), Color(0xFFF87171).copy(alpha = 0.7f))
                ),
                shape = barShape
            )
            .clickable(onClick = onClick)
            .testTag("announcement_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Campaign,
                contentDescription = "Announcement",
                tint = KgRedPrimary,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = text,
                color = KgTextDarkSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = KgRedPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    lightStyle: Boolean = false,
    trailing: @Composable (() -> Unit)? = null
) {
    val bg = if (lightStyle) KgWhite else KgBackground
    val fg = if (lightStyle) KgTextDark else KgWhite
    val subColor = if (lightStyle) KgTextMutedLight else KgTextMuted

    Surface(
        color = bg,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = fg
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
    }
}

@Composable
fun KhelGalliBottomBar(
    currentPage: Page,
    onTabSelected: (Page) -> Unit
) {
    val offersActive = currentPage == Page.REFERRAL
    val rankActive = currentPage == Page.LEADERBOARD
    val homeActive = currentPage in setOf(
        Page.HOME, Page.GAME_MODES, Page.TOURNAMENTS, Page.MATCH_DETAILS, Page.JOIN_MATCH
    )
    val walletActive = currentPage in setOf(Page.WALLET, Page.ADD_MONEY, Page.WITHDRAW)
    val profileActive = currentPage in setOf(
        Page.PROFILE, Page.PROFILE_DETAILS, Page.GAME_STATS, Page.ADMIN
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // White bottom bar strip
        Surface(
            color = KgWhite,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .border(0.5.dp, KgCardStrokeLight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavTab(
                    label = "Offers",
                    active = offersActive,
                    icon = Icons.Rounded.Percent,
                    tag = "nav_offers",
                    onClick = { onTabSelected(Page.REFERRAL) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavTab(
                    label = "Rank",
                    active = rankActive,
                    icon = Icons.Rounded.Leaderboard,
                    tag = "nav_rank",
                    onClick = { onTabSelected(Page.LEADERBOARD) },
                    modifier = Modifier.weight(1f)
                )
                // Center space reserved for elevated Home FAB
                Spacer(modifier = Modifier.width(78.dp))
                BottomNavTab(
                    label = "Wallet",
                    active = walletActive,
                    icon = Icons.Rounded.AccountBalanceWallet,
                    tag = "nav_wallet",
                    onClick = { onTabSelected(Page.WALLET) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavTab(
                    label = "Profile",
                    active = profileActive,
                    icon = Icons.Rounded.ManageAccounts,
                    tag = "nav_profile",
                    onClick = { onTabSelected(Page.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Elevated Circular Maroon/Red Home Button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp)
                .size(66.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(KgWhite)
                .padding(5.dp)
                .clip(CircleShape)
                .background(if (homeActive) KgRedDeep else KgRedPrimary)
                .clickable { onTabSelected(Page.HOME) }
                .testTag("nav_home"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = "Home",
                tint = KgWhite,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavTab(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (active) KgRedPrimary else KgNavInactiveGray
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(if (active) KgRedDeep else Color.Transparent)
        )
    }
}

@Composable
fun RulesDialog(
    title: String,
    rules: List<String>,
    onDismiss: () -> Unit,
    onAction: (() -> Unit)? = null,
    actionLabel: String = "Got It"
) {
    var agreed by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = KgWhite,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rules",
                            fontFamily = OutfitFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        if (title.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                fontSize = 12.5.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Close rules",
                            tint = Color(0xFF475569)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rules.indices.toList(), key = { "dlg_rule_$it" }) { idx ->
                        val cleanRule = rules[idx].trim().replace(Regex("^\\d+[.)]\\s*"), "")
                        Text(
                            text = "${idx + 1}. $cleanRule",
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = Color(0xFF1E293B)
                        )
                    }
                }

                if (onAction != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { agreed = !agreed }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = agreed,
                            onCheckedChange = { agreed = it },
                            colors = CheckboxDefaults.colors(checkedColor = KgRedPrimary)
                        )
                        Text(
                            text = "I agree to follow all fair-play rules",
                            fontSize = 13.sp,
                            color = Color(0xFF334155)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onAction,
                        enabled = agreed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rules_agree_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                    ) {
                        Text(actionLabel.uppercase(), fontWeight = FontWeight.ExtraBold, color = KgWhite)
                    }
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                    ) {
                        Text("CLOSE RULES", fontWeight = FontWeight.ExtraBold, color = KgWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun PrizePoolDialog(
    match: Tournament,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = KgSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, KgBorder, RoundedCornerShape(28.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(KgAmber.copy(alpha = 0.16f))
                                .border(1.dp, KgAmber.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = KgAmber)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("PRIZE POOL", style = MaterialTheme.typography.titleSmall, color = KgWhite)
                            Text(match.title, style = MaterialTheme.typography.bodySmall, color = KgTextMuted)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close prize pool", tint = KgTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(KgSurfaceCard)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (match.prizeType == PrizeType.PER_KILL) "PER KILL REWARD" else "TOTAL PRIZE POOL",
                            style = MaterialTheme.typography.labelSmall,
                            color = KgTextMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = match.prizeLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            fontStyle = FontStyle.Italic,
                            color = KgAmber
                        )
                    }
                }

                if (match.prizeDistribution.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    match.prizeDistribution.toSortedMap().forEach { (rank, amount) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(KgSurfaceBar)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rank #$rank", color = KgTextSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("₹$amount", color = KgEmerald, fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KgPurple)
                ) {
                    Text("DONE", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun IdPassDialog(
    match: Tournament,
    onCopy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = KgSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, KgBorder, RoundedCornerShape(28.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ROOM CREDENTIALS", style = MaterialTheme.typography.titleMedium, fontStyle = FontStyle.Italic, color = KgWhite)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close credentials", tint = KgTextMuted)
                    }
                }
                Text(match.title, style = MaterialTheme.typography.bodySmall, color = KgTextMuted)
                Spacer(modifier = Modifier.height(14.dp))

                if (match.roomId.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(KgSurfaceCard)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Room ID & Password will be published 15 minutes before match start.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KgAmber
                        )
                    }
                } else {
                    CredentialRow("Room ID", match.roomId) {
                        clipboard.setText(AnnotatedString(match.roomId))
                        onCopy("Room ID copied")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    CredentialRow("Room Password", match.roomPassword) {
                        clipboard.setText(AnnotatedString(match.roomPassword))
                        onCopy("Password copied")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KgPurple)
                ) {
                    Text("CLOSE", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun CredentialRow(label: String, value: String, onCopy: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KgSurfaceCard)
            .border(1.dp, KgBorderLight, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(label.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = KgTextMuted)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = KgWhite)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $label", tint = KgAmber)
        }
    }
}

@Composable
fun ResultsDialog(
    match: Tournament,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val sortedResults = remember(match.results) {
            match.results.sortedBy { it.rank }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(KgWhite)
        ) {
            // 1. Deep Crimson Header + Centered "Match Result" Banner (exact screenshot match)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF8B1D1D))
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("results_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = KgWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Match Result",
                        fontFamily = OutfitFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = KgWhite
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Match Result",
                        fontFamily = OutfitFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgWhite,
                        letterSpacing = 0.2.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "#${match.matchNumber} • ${match.title}",
                        color = KgWhite.copy(alpha = 0.88f),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            val trimmedNote = remember(match.resultNote) { match.resultNote.trim() }
            val proofScreenshots = remember(match.resultScreenshots, match.resultImageUrl) {
                when {
                    match.resultScreenshots.isNotEmpty() -> match.resultScreenshots.filter { it.isNotBlank() }
                    match.resultImageUrl.isNotBlank() -> listOf(match.resultImageUrl)
                    else -> emptyList()
                }
            }

            // 2. Scrollable content: SPECIAL NOTES (if any) above results table
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC))
                    .navigationBarsPadding()
            ) {
                if (trimmedNote.isNotEmpty()) {
                    item(key = "special_notes") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KgWhite,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("results_special_notes_card")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(KgRedPrimary)
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "SPECIAL NOTES",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = KgWhite,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                                Text(
                                    text = trimmedNote,
                                    color = Color(0xFF0F172A),
                                    fontSize = 14.5.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(KgWhite)
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }
                }

                if (proofScreenshots.isNotEmpty()) {
                    item(key = "result_screenshots") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KgWhite,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("results_screenshots_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "MATCH SCREENSHOTS",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KgRedPrimary,
                                    letterSpacing = 0.6.sp
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    itemsIndexed(
                                        items = proofScreenshots,
                                        key = { idx, url -> "shot_${idx}_${url.hashCode()}" }
                                    ) { idx, url ->
                                        AsyncImage(
                                            model = url,
                                            contentDescription = "Match result screenshot ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(width = 180.dp, height = 112.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Dark Slate Table Column Header (# | In-Game Name | Kills | Winning)
                item(key = "table_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF334155))
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#",
                            color = KgWhite,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(38.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "In-Game Name",
                            color = KgWhite,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Kills",
                            color = KgWhite,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(60.dp)
                        )
                        Text(
                            text = "Winning",
                            color = KgWhite,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(78.dp)
                        )
                    }
                }

                // 4. Clean White Results Rows with Crisp Hairline Dividers
                if (sortedResults.isEmpty()) {
                    item(key = "empty_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(KgWhite)
                                .padding(horizontal = 32.dp, vertical = 56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Results are being verified by admin.",
                                    color = KgTextMutedLight,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = sortedResults,
                        key = { idx, it -> "${idx}_${it.rank}_${it.username}_${it.ign}" }
                    ) { _, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(KgWhite)
                                .padding(horizontal = 14.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.rank.toString(),
                                color = Color(0xFF0F172A),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(38.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = row.ign.ifBlank { row.username },
                                color = Color(0xFF0F172A),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = row.kills.toString(),
                                color = Color(0xFF334155),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(60.dp)
                            )
                            Text(
                                text = row.winnings.toString(),
                                color = if (row.winnings > 0) Color(0xFF991B1B) else Color(0xFF64748B),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(78.dp)
                            )
                        }
                        HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsDialog(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = KgSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, KgBorder, RoundedCornerShape(28.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("NOTIFICATIONS", style = MaterialTheme.typography.titleMedium, fontStyle = FontStyle.Italic, color = KgWhite)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close notifications", tint = KgTextMuted)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(KgSurfaceCard)
                                .border(1.dp, KgBorderLight, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            val iconColor = when (item.type) {
                                NotificationType.ROOM_CREDS -> KgEmerald
                                NotificationType.WALLET -> KgAmber
                                NotificationType.FAIRPLAY -> KgRose
                                else -> KgPurpleSoft
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(iconColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (item.type) {
                                        NotificationType.ROOM_CREDS -> Icons.Rounded.Key
                                        NotificationType.WALLET -> Icons.Rounded.AccountBalanceWallet
                                        NotificationType.FAIRPLAY -> Icons.Rounded.GppMaybe
                                        else -> Icons.Rounded.Campaign
                                    },
                                    contentDescription = null,
                                    tint = iconColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.title,
                                        color = KgWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = item.timestampLabel,
                                        color = KgTextSubtle,
                                        fontSize = 10.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.message,
                                    color = KgTextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KgPurple)
                ) {
                    Text("CLOSE", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun SupportDialog(
    appConfig: com.example.model.AppConfig = com.example.model.AppConfig(),
    onOpenLink: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val rawTg = appConfig.supportTelegram.trim()
    val telegramHandle = rawTg.ifBlank { "@firex24_support" }
    val telegramUrl = appConfig.supportUrl.trim().ifBlank {
        when {
            rawTg.startsWith("http://", ignoreCase = true) ||
                rawTg.startsWith("https://", ignoreCase = true) -> rawTg
            rawTg.startsWith("t.me/", ignoreCase = true) -> "https://$rawTg"
            rawTg.removePrefix("@").isNotBlank() -> "https://t.me/${rawTg.removePrefix("@")}"
            else -> ""
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KgWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, KgRedTintBorder, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(KgRedTintBg)
                                .border(1.dp, KgRedTintBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                tint = KgRedPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "24×7 SUPPORT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            color = KgTextDark
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close support",
                            tint = Color(0xFF64748B)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Need help with room disputes, payouts, or your account? Contact the FireX24 team on Telegram.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                SupportContactRow(
                    title = "Telegram Support",
                    subtitle = telegramHandle,
                    onClick = {
                        if (telegramUrl.isNotBlank()) onOpenLink(telegramUrl)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("support_close_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KgRedPrimary,
                        contentColor = KgWhite
                    )
                ) {
                    Text("CLOSE", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                }
            }
        }
    }
}

@Composable
private fun SupportContactRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = KgRedTintBg,
        border = BorderStroke(1.dp, KgRedTintBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag("support_telegram_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KgRedPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    tint = KgWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = KgTextDark,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = KgRedDeep,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open Telegram",
                tint = KgRedPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhelGalliRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    skeletonVariant: RefreshSkeletonVariant? = null,
    indicatorTopPadding: androidx.compose.ui.unit.Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val refreshState = rememberPullToRefreshState()
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val density = androidx.compose.ui.platform.LocalDensity.current

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
        }
    }

    val pullFraction = refreshState.distanceFraction.coerceIn(0f, 1.35f)
    val indicatorVisible = isRefreshing || pullFraction > 0.04f
    val indicatorScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = when {
            isRefreshing -> 1f
            pullFraction > 0.04f -> (0.55f + (pullFraction.coerceAtMost(1f) * 0.45f))
            else -> 0.4f
        },
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.72f,
            stiffness = 380f
        ),
        label = "refresh_indicator_scale"
    )
    val indicatorAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (indicatorVisible) {
            if (isRefreshing) 1f else (pullFraction * 1.4f).coerceIn(0f, 1f)
        } else 0f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = if (isRefreshing) 160 else 220,
            easing = androidx.compose.animation.core.FastOutSlowInEasing
        ),
        label = "refresh_indicator_alpha"
    )
    val targetOffsetDp = if (isRefreshing) {
        indicatorTopPadding + 10.dp
    } else {
        indicatorTopPadding + ((pullFraction * 26f) - 18f).dp
    }
    val indicatorOffsetY by androidx.compose.animation.core.animateDpAsState(
        targetValue = targetOffsetDp,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.78f,
            stiffness = 420f
        ),
        label = "refresh_indicator_offset"
    )

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = refreshState,
        modifier = modifier,
        indicator = {
            if (indicatorAlpha > 0.01f) {
                Surface(
                    shape = CircleShape,
                    color = KgWhite,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .graphicsLayer {
                            translationY = with(density) { indicatorOffsetY.toPx() }
                            scaleX = indicatorScale
                            scaleY = indicatorScale
                            alpha = indicatorAlpha
                        }
                        .size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                color = KgRedPrimary,
                                trackColor = KgRedTintBg,
                                strokeWidth = 3.dp,
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            CircularProgressIndicator(
                                progress = { pullFraction.coerceIn(0f, 1f) },
                                color = KgRedPrimary,
                                trackColor = KgRedTintBg,
                                strokeWidth = 3.dp,
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer { rotationZ = pullFraction * 240f }
                            )
                        }
                    }
                }
            }
        }
    ) {
        content()
        if (skeletonVariant != null) {
            androidx.compose.animation.AnimatedVisibility(
                visible = isRefreshing,
                enter = androidx.compose.animation.fadeIn(
                    androidx.compose.animation.core.tween(
                        durationMillis = 190,
                        easing = androidx.compose.animation.core.FastOutSlowInEasing
                    )
                ),
                exit = androidx.compose.animation.fadeOut(
                    androidx.compose.animation.core.tween(
                        durationMillis = 380,
                        easing = androidx.compose.animation.core.FastOutSlowInEasing
                    )
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                RefreshSkeletonOverlay(variant = skeletonVariant)
            }
        }
    }
}

@Composable
fun AnnouncementsDialog(
    announcements: List<com.example.model.AnnouncementItem>,
    onDismiss: () -> Unit
) {
    val activeNotice = announcements.firstOrNull { it.isActive } ?: announcements.firstOrNull()
    val otherNotices = announcements.filter { activeNotice == null || it.id != activeNotice.id }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFFFFFFF)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Clean white top app bar with back arrow and bold "Announcements" title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("announcements_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF111827)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Announcements",
                        fontFamily = OutfitFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                }

                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFFFFFFFF)),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeNotice == null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Campaign,
                                        contentDescription = null,
                                        tint = KgRedPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No announcements yet",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF334155)
                                    )
                                }
                            }
                        }
                    } else {
                        // Highlighted primary big notice card (soft blush-crimson fill + border)
                        item {
                            val titleText = activeNotice.detailTitle.ifBlank { activeNotice.text }
                            val bodyText = activeNotice.detailBody.ifBlank { activeNotice.text }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFF1F2),
                                border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("announcements_primary_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(KgRedPrimary.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Campaign,
                                                contentDescription = null,
                                                tint = KgRedPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = titleText,
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Text(
                                        text = bodyText,
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal,
                                        lineHeight = 21.sp,
                                        color = Color(0xFF334155)
                                    )
                                }
                            }
                        }

                        if (otherNotices.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Previous Notices",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                            items(otherNotices, key = { it.id }) { notice ->
                                val titleText = notice.detailTitle.ifBlank { notice.text }
                                val bodyText = notice.detailBody.ifBlank { notice.text }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Campaign,
                                                contentDescription = null,
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = titleText,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF0F172A),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (bodyText != titleText) {
                                            Text(
                                                text = bodyText,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Normal,
                                                lineHeight = 19.sp,
                                                color = Color(0xFF475569)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


