package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.components.HomeHeader
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAddMoney: () -> Unit,
    onOpenProfileDetails: () -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val user = state.currentUser

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5FA)),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // 1. Same Crisp White Header
        item {
            HomeHeader(
                user = state.currentUser,
                unreadCount = state.unreadNotificationCount,
                onProfileClick = { },
                onWalletClick = onOpenWallet,
                onAddMoneyClick = onOpenAddMoney,
                onSupportClick = onOpenSupport
            )
        }

        // 2. Hero Deep Crimson Profile Banner Card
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
                    .padding(horizontal = 18.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Circular Dark/Red Emblem Avatar
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(KgWhite)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(KgNavBlack)
                            .border(2.dp, KgRedBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "KG",
                                color = KgWhite,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 26.sp,
                                lineHeight = 26.sp
                            )
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(KgRedBright)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = user.username,
                        fontFamily = OutfitFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${user.email} • IGN: ${user.ign}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = KgWhite.copy(alpha = 0.80f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3 Quick Stat Tiles inside the red hero card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileHeroStat("MATCHES", user.stats.matchesPlayed.toString(), KgWhite, Modifier.weight(1f))
                        ProfileHeroStat("KILLS", user.stats.totalKills.toString(), Color(0xFFFBBF24), Modifier.weight(1f))
                        ProfileHeroStat("WON", "₹${user.stats.totalWinnings}", Color(0xFF4ADE80), Modifier.weight(1f))
                    }
                }
            }
        }

        // 3. Section Label
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp, bottom = 10.dp),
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
                    text = "Account Settings",
                    fontFamily = OutfitFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = KgTextDark
                )
            }
        }

        // 4. Sculpted Crisp White Menu Cards
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileMenuRow("Edit Profile", "View profile details & change password", Icons.Rounded.Person, KgRedPrimary, "profile_edit_row", onOpenProfileDetails)
                ProfileMenuRow("My Wallet", "Add coins, withdraw & transaction history", Icons.Rounded.AccountBalanceWallet, Color(0xFF16A34A), "profile_wallet_row", onOpenWallet)
                ProfileMenuRow("Global Leaderboard", "See top earners and fraggers", Icons.Rounded.EmojiEvents, Color(0xFFEAB308), "profile_leaderboard_row", onOpenLeaderboard)
                ProfileMenuRow("24×7 Support", "WhatsApp, Telegram & dispute desk", Icons.Rounded.SupportAgent, KgWhatsapp, "profile_support_row", onOpenSupport)
                ProfileMenuRow("Privacy Policy", "Data safety, fair-play & account terms", Icons.Rounded.Shield, Color(0xFF0284C7), "profile_privacy_row", onClick = { showPrivacyDialog = true })
                ProfileMenuRow("About Us", "About FIREx24 tournaments & app info", Icons.Rounded.Info, Color(0xFF7C3AED), "profile_about_row", onClick = { showAboutDialog = true })
                val isOwnerAdmin = user.isAdmin && com.example.data.AuthAccountStore.isAdminEmail(user.email)
                val isActiveStaff = state.staffMembers.any { it.isActive && it.email.equals(user.email, ignoreCase = true) }
                if (isOwnerAdmin) {
                    ProfileMenuRow("Admin Panel", "Manage matches, rooms, users & rules", Icons.Rounded.AdminPanelSettings, KgRedDeep, "profile_admin_row", onOpenAdmin)
                } else if (isActiveStaff) {
                    ProfileMenuRow("Staff Panel", "Manage your assigned sections & matches", Icons.Rounded.Badge, Color(0xFF0F766E), "profile_staff_row", onOpenAdmin)
                }
                ProfileMenuRow("Log Out", "Sign out of your FIREx24 account", Icons.AutoMirrored.Rounded.Logout, KgRedPrimary, "profile_logout_row", onClick = {
                    showLogoutDialog = true
                }, isDestructive = true)
            }
        }
    }

    if (showPrivacyDialog) {
        ProfileInfoDialog(
            title = "Privacy Policy",
            body = "FIREx24 respects your privacy and keeps your account information secure.\n\n" +
                "1. Account Data: Your name, username, phone number, and email are used only to manage your tournament profile and match participation.\n\n" +
                "2. Security: Passwords are stored securely using salted encryption and are never shared with third parties.\n\n" +
                "3. Fair Play: Gameplay recordings or Room IDs may be reviewed to maintain fair tournament competition.\n\n" +
                "4. Support: If you have questions about your data, contact us anytime through 24×7 Support.",
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showAboutDialog) {
        ProfileInfoDialog(
            title = "About Us",
            body = "Welcome to FIREx24 — your competitive esports tournament arena.\n\n" +
                "Compete in Solo, Duo, and Squad Free Fire matches, track live contests, view verified match results, and climb the leaderboard.\n\n" +
                "Version: 1.1\n" +
                "Support: Available 24×7 via our Help & Support desk.",
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = KgWhite,
            titleContentColor = KgTextDark,
            textContentColor = KgNavInactiveGray,
            title = {
                Text(
                    text = "Log Out of Khel Galli?",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = { Text("You can sign back in anytime using your email.") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) {
                    Text("LOG OUT", fontWeight = FontWeight.ExtraBold, color = KgWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("CANCEL", color = KgNavInactiveGray, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileHeroStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(KgWhite.copy(alpha = 0.14f))
            .border(1.dp, KgWhite.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor
        )
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = KgWhite.copy(alpha = 0.8f),
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val cardShape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = cardShape,
                ambientColor = Color(0xFF94A3B8).copy(alpha = 0.3f),
                spotColor = Color(0xFF64748B).copy(alpha = 0.25f)
            )
            .clip(cardShape)
            .background(
                if (isDestructive) Brush.verticalGradient(listOf(Color(0xFFFFF5F5), Color(0xFFFFECEC)))
                else Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC)))
            )
            .border(
                width = 1.2.dp,
                color = if (isDestructive) KgRedTintBorder else Color(0xFFE2E8F0),
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.12f))
                .border(1.dp, tint.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(21.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isDestructive) KgRedPrimary else KgTextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = if (isDestructive) KgRedPrimary.copy(alpha = 0.72f) else Color(0xFF64748B),
                fontSize = 11.sp
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = if (isDestructive) KgRedPrimary else Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun ProfileInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KgWhite,
        titleContentColor = KgTextDark,
        textContentColor = Color(0xFF334155),
        title = {
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = KgTextDark
            )
        },
        text = {
            Text(
                text = body,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = Color(0xFF334155)
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
            ) {
                Text("CLOSE", fontWeight = FontWeight.ExtraBold, color = KgWhite)
            }
        }
    )
}
