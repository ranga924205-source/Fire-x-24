package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.components.HomeHeader
import com.example.ui.theme.*

@Composable
fun ReferralScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAddMoney: () -> Unit,
    onOpenSupport: () -> Unit,
    onCopyToast: (String) -> Unit,
    onClaimBonus: () -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val code = state.currentUser.referralCode

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5FA)),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // 1. Exact Matching White Home Header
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

        // 2. Hero Deep Crimson REFER & EARN Card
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
                            colors = listOf(Color(0xFFA0181F), Color(0xFF7B1218))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Gold/White Gift Medallion
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFDE047), Color(0xFFF59E0B))
                                )
                            )
                            .border(3.dp, KgWhite.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "Referral gift",
                            tint = Color(0xFF7B1218),
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Bonus Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(KgWhite.copy(alpha = 0.16f))
                            .border(1.dp, KgWhite.copy(alpha = 0.28f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFDE047))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "₹25 BONUS PER INVITE",
                            color = KgWhite,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "REFER & EARN",
                        fontFamily = OutfitFontFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        color = KgWhite,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Invite your squad to FireX24 and earn ₹25 bonus for every friend who plays a paid match.",
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = KgWhite.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 3. Sculpted White Referral Code Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color(0xFF64748B).copy(alpha = 0.16f),
                        spotColor = Color(0xFF64748B).copy(alpha = 0.14f)
                    )
                    .clip(RoundedCornerShape(22.dp))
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
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "YOUR REFERRAL CODE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = KgTextMutedLight,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Highlighted Blush Referral Code Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(KgRedTintBg)
                        .border(1.4.dp, KgRedTintBorder, RoundedCornerShape(14.dp))
                        .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = code,
                        fontFamily = OutfitFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgRedPrimary,
                        letterSpacing = 2.sp
                    )
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(code))
                            onCopyToast("Referral code copied!")
                        },
                        modifier = Modifier.testTag("copy_referral_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(KgRedPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy code",
                                tint = KgRedPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Crimson Share Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .shadow(
                                elevation = 5.dp,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = KgRedPrimary.copy(alpha = 0.25f),
                                spotColor = KgRedPrimary.copy(alpha = 0.25f)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFD61F26), Color(0xFF9E141A))
                                )
                            )
                            .clickable {
                                val appLink = state.appConfig.apkUrl.ifBlank { state.appConfig.websiteUrl }.trim()
                                val shareBody = if (appLink.isNotBlank()) {
                                    "Join FireX24 Free Fire tournaments! Use my code $code to earn a welcome bonus. Download: $appLink"
                                } else {
                                    "Join FireX24 Free Fire tournaments! Use my code $code to earn a welcome bonus."
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share FireX24"))
                            }
                            .testTag("share_referral_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = KgWhite,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SHARE",
                                color = KgWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Gold Claim Demo Bonus Button (matching Wallet's action button palette)
                    Button(
                        onClick = onClaimBonus,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFCB14),
                            contentColor = KgTextDark
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("claim_demo_bonus_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "DEMO +₹25",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            letterSpacing = 0.3.sp
                        )
                    }
                }
            }
        }

        // 4. Section Header: How It Works
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(KgRedPrimary)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "How It Works",
                    fontFamily = OutfitFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = KgTextDark
                )
            }
        }

        // 5. Sculpted White Steps
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReferralStep(
                    num = 1,
                    title = "Share your code",
                    desc = "Send your unique code to Free Fire friends or squads.",
                    icon = Icons.Rounded.Share
                )
                ReferralStep(
                    num = 2,
                    title = "Friend Registers",
                    desc = "They sign up on FireX24 and enter your referral code.",
                    icon = Icons.Rounded.PersonAdd
                )
                ReferralStep(
                    num = 3,
                    title = "Earn Together",
                    desc = "Receive instant ₹25 Bonus Cash once they join a match.",
                    icon = Icons.Rounded.EmojiEvents
                )
            }
        }
    }
}

@Composable
private fun ReferralStep(num: Int, title: String, desc: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color(0xFF64748B).copy(alpha = 0.14f),
                spotColor = Color(0xFF64748B).copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC))
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(46.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(13.dp))
                    .background(KgRedTintBg)
                    .border(1.dp, KgRedTintBorder, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = KgRedPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(KgRedPrimary)
                    .border(1.5.dp, KgWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$num",
                    color = KgWhite,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = KgTextDark,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = KgTextMutedLight,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
