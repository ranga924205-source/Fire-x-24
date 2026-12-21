package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.KhelGalliDataState
import com.example.model.TransactionStatus
import com.example.model.TransactionType
import com.example.model.WalletTransaction
import com.example.ui.components.HomeHeader
import com.example.model.TopUpDeal
import com.example.ui.theme.*

@Composable
fun WalletScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSupport: () -> Unit,
    onAddMoney: () -> Unit,
    onWithdraw: () -> Unit,
    onApplyTopUpDeal: (priceRupees: Double, bonusCoins: Double, label: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var showHistoryDialog by remember { mutableStateOf(false) }
    var pendingDeal by remember { mutableStateOf<TopUpDeal?>(null) }
    val wallet = state.currentUser.wallet

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5FA)),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // 1. Exact matching Home Header
        item {
            HomeHeader(
                user = state.currentUser,
                unreadCount = state.unreadNotificationCount,
                onProfileClick = onOpenProfile,
                onWalletClick = { },
                onAddMoneyClick = onAddMoney,
                onSupportClick = onOpenSupport
            )
        }

        // 2. Hero Deep Crimson ACCOUNT STATS Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = KgRedPrimary.copy(alpha = 0.28f),
                        spotColor = KgRedPrimary.copy(alpha = 0.28f)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFA0181F), Color(0xFF8C141A))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header row: | ACCOUNT STATS      HISTORY
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(19.dp)
                                    .clip(CircleShape)
                                    .background(KgWhite)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "ACCOUNT STATS",
                                color = KgWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showHistoryDialog = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("wallet_history_button")
                        ) {
                            Text(
                                text = "HISTORY",
                                color = KgWhite,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(2.dp)
                                    .background(KgWhite)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Coin Medallion + Total Balance Number
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GoldTempleCoinIcon(size = 48.dp)
                        Text(
                            text = wallet.total.toInt().toString(),
                            fontFamily = OutfitFontFamily,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KgWhite,
                            lineHeight = 46.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // ADD COINS (Green) & REDEEM (Yellow Gold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onAddMoney,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF20BE5A),
                                contentColor = KgWhite
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("wallet_add_money_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ADD COINS",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                        }

                        Button(
                            onClick = onWithdraw,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFCB14),
                                contentColor = KgTextDark
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("wallet_withdraw_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "WITHDRAW",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }
            }
        }

        // 3. Three White Breakdown Cards: DEPOSITED, WINNING, BONUS
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletMiniStatCard("DEPOSITED", wallet.deposit.toInt().toString(), Modifier.weight(1f))
                WalletMiniStatCard("WINNING", wallet.winnings.toInt().toString(), Modifier.weight(1f))
                WalletMiniStatCard("BONUS", wallet.bonus.toInt().toString(), Modifier.weight(1f))
            }
        }

        // Helper Note
        item {
            Text(
                text = "Only winnings can be withdrawn.",
                color = KgNavInactiveGray,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
            )
        }

        // 4. Top-up Deals Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                        text = "Top-up Deals",
                        fontFamily = OutfitFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgTextDark,
                        lineHeight = 22.sp
                    )
                    Text(
                        text = "Best offers for you",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = KgTextMutedLight
                    )
                }
            }
        }

        // 5. Horizontal Scrollable Top-up Deal Cards
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(state.topUpDeals.filter { it.isActive }, key = { it.id }) { deal ->
                    TopUpDealCard(
                        deal = deal,
                        onBuyClick = { pendingDeal = deal }
                    )
                }
            }
        }
    }

    // Transaction History Modal Sheet / Dialog
    if (showHistoryDialog) {
        WalletHistoryDialog(
            transactions = state.transactions,
            onDismiss = { showHistoryDialog = false }
        )
    }

    // Demo Top-up Deal Confirmation Dialog
    pendingDeal?.let { deal ->
        AlertDialog(
            onDismissRequest = { pendingDeal = null },
            containerColor = KgWhite,
            titleContentColor = KgTextDark,
            textContentColor = KgNavInactiveGray,
            title = {
                Text(
                    text = "Confirm ${deal.totalCoins} Coins Deal",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = "Demo mode: ₹${deal.baseRupees} will be added to Deposited and +${deal.extraBonus} extra coins to Bonus instantly (no real money is charged)."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApplyTopUpDeal(
                            deal.baseRupees.toDouble(),
                            deal.extraBonus.toDouble(),
                            "${deal.totalCoins} Coins Pack"
                        )
                        pendingDeal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ADD ₹${deal.baseRupees}", fontWeight = FontWeight.ExtraBold, color = KgWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeal = null }) {
                    Text("CANCEL", color = KgNavInactiveGray, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun GoldTempleCoinIcon(size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFFE566), Color(0xFFF5B700), Color(0xFFD98A00))
                )
            )
            .border(1.5.dp, Color(0xFFFFF2A6), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.78f)
                .clip(CircleShape)
                .border(1.dp, Color(0xFFB45309).copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalance,
                contentDescription = "Coins",
                tint = Color(0xFF92400E),
                modifier = Modifier.size(size * 0.46f)
            )
        }
    }
}

@Composable
private fun WalletMiniStatCard(
    label: String,
    value: String,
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF475569),
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
            GoldTempleCoinIcon(size = 28.dp)
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
            )
        }
    }
}

@Composable
private fun TopUpDealCard(
    deal: TopUpDeal,
    onBuyClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = KgWhite,
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(168.dp)
            .border(1.dp, KgRedTintBorder, RoundedCornerShape(22.dp))
            .testTag("topup_deal_${deal.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Top-right BEST / HOT badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(KgRedPrimary)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = deal.badge,
                    color = KgWhite,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                GoldTempleCoinIcon(size = 42.dp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "${deal.totalCoins} COINS",
                    fontFamily = OutfitFontFamily,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = KgTextDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE8FAEE))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "+${deal.extraBonus} Extra",
                        color = Color(0xFF15803D),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFFE52229), Color(0xFF991B1B)))
                        )
                        .clickable(onClick = onBuyClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "₹ ${deal.baseRupees}",
                        color = KgWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletHistoryDialog(
    transactions: List<WalletTransaction>,
    onDismiss: () -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    val filteredTx = remember(transactions, filter) {
        transactions.filter { tx ->
            when (filter) {
                "deposit" -> tx.type == TransactionType.DEPOSIT
                "withdraw" -> tx.type == TransactionType.WITHDRAW
                "match" -> tx.type == TransactionType.ENTRY || tx.type == TransactionType.WIN || tx.type == TransactionType.REFUND
                else -> true
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = KgWhite,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .border(1.dp, KgCardStrokeLight, RoundedCornerShape(26.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TRANSACTION HISTORY",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgTextDark
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close history", tint = KgNavInactiveGray)
                    }
                }

                // Filter Pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    items(
                        listOf("all" to "All", "deposit" to "Deposits", "withdraw" to "Withdrawals", "match" to "Matches")
                    ) { (key, label) ->
                        val selected = filter == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) KgRedPrimary else KgRedTintBg)
                                .clickable { filter = key }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) KgWhite else KgTextDarkSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (filteredTx.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No transactions in this category.", color = KgTextMutedLight, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(filteredTx, key = { it.id }) { tx ->
                            val isCredit = tx.type in setOf(TransactionType.DEPOSIT, TransactionType.WIN, TransactionType.REFUND)
                            val accent = if (isCredit) Color(0xFF15803D) else KgRedPrimary
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, KgCardStrokeLight, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accent.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCredit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = KgTextDark)
                                    Text("${tx.subtitle} • ${tx.timestampLabel}", fontSize = 10.sp, color = KgTextMutedLight)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${if (isCredit) "+" else "-"}₹${tx.amount.toInt()}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent
                                    )
                                    Text(
                                        text = tx.status.label.uppercase(),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (tx.status) {
                                            TransactionStatus.COMPLETED -> Color(0xFF15803D)
                                            TransactionStatus.PENDING -> KgGoldDark
                                            TransactionStatus.FAILED -> KgRedPrimary
                                        }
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
