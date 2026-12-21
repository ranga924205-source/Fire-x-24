package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*

@Composable
fun WithdrawScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit,
    onSubmit: (amount: Double, upiId: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var amountText by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    val winnings = state.currentUser.wallet.winnings
    val amountValue = amountText.toDoubleOrNull() ?: 0.0
    val hasValidAmount = amountValue >= 50.0 && amountValue <= winnings
    val isValid = upiId.trim().contains("@") && hasValidAmount
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5FA))
    ) {
        SubScreenTopBar(
            title = "Withdraw Winnings",
            subtitle = "Transfer to your UPI ID",
            onBack = onBack,
            lightStyle = true
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Deep Crimson Available Winnings Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = KgRedPrimary.copy(alpha = 0.28f),
                        spotColor = KgRedPrimary.copy(alpha = 0.28f)
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFA0181F), Color(0xFF7B1218))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(KgWhite)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "AVAILABLE WINNINGS",
                                color = KgWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(KgWhite.copy(alpha = 0.16f))
                                .border(1.dp, KgWhite.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(KgLiveGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "UPI PAYOUT",
                                color = KgWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(KgWhite.copy(alpha = 0.16f))
                                .border(1.5.dp, Color(0xFFFBBF24).copy(alpha = 0.75f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "₹${winnings.toInt()}",
                            fontFamily = OutfitFontFamily,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KgWhite,
                            lineHeight = 44.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Minimum withdrawal: ₹50",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = KgWhite.copy(alpha = 0.85f)
                    )
                }
            }

            // 2. Sculpted White Form Card (UPI ID + Amount + Quick Select)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color(0xFF64748B).copy(alpha = 0.16f),
                        spotColor = Color(0xFF64748B).copy(alpha = 0.14f)
                    )
                    .clip(RoundedCornerShape(20.dp))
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
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(18.dp)
                            .clip(CircleShape)
                            .background(KgRedPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Withdrawal Details",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgTextDark
                    )
                }

                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it.trim() },
                    label = { Text("UPI ID (e.g. player@okaxis)", fontWeight = FontWeight.SemiBold) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = KgRedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    textStyle = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = KgTextDark
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_upi_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KgRedPrimary,
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedContainerColor = KgWhite,
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedTextColor = KgTextDark,
                        unfocusedTextColor = KgTextDark,
                        focusedLabelColor = KgRedPrimary,
                        unfocusedLabelColor = KgTextMutedLight,
                        cursorColor = KgRedPrimary
                    )
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("Withdrawal Amount (₹)", fontWeight = FontWeight.SemiBold) },
                    prefix = {
                        Text(
                            text = "₹ ",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = KgRedPrimary
                        )
                    },
                    isError = amountValue > winnings,
                    supportingText = if (amountValue > winnings) {
                        { Text("Exceeds available winnings (₹${winnings.toInt()})", color = KgRedPrimary, fontSize = 11.sp) }
                    } else null,
                    textStyle = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = KgTextDark
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KgRedPrimary,
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedContainerColor = KgWhite,
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedTextColor = KgTextDark,
                        unfocusedTextColor = KgTextDark,
                        focusedLabelColor = KgRedPrimary,
                        unfocusedLabelColor = KgTextMutedLight,
                        cursorColor = KgRedPrimary,
                        errorBorderColor = KgRedPrimary,
                        errorLabelColor = KgRedPrimary
                    )
                )

                Text(
                    text = "Quick Select",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = KgTextMutedLight,
                    letterSpacing = 0.4.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf("50", "100", "250", "ALL")
                    presets.forEach { preset ->
                        val targetValue = if (preset == "ALL") winnings.toInt().toString() else preset
                        val selected = amountText.isNotEmpty() && amountText == targetValue
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) {
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFFD61F26), Color(0xFF9E141A))
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9))
                                        )
                                    }
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.2.dp,
                                    color = if (selected) KgRedDeep else Color(0xFFD6DCE5),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { amountText = targetValue }
                                .testTag("withdraw_preset_${preset.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (preset == "ALL") "ALL" else "₹$preset",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) KgWhite else KgTextDark,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // 3. Soft Notice Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(14.dp),
                        ambientColor = Color(0xFFF59E0B).copy(alpha = 0.12f),
                        spotColor = Color(0xFFF59E0B).copy(alpha = 0.12f)
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFFFBEB))
                    .border(1.2.dp, Color(0xFFFCD34D), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Only Winning balance can be withdrawn. Double-check your UPI ID before submitting.",
                    fontSize = 11.5.sp,
                    color = Color(0xFF92400E),
                    fontWeight = FontWeight.Medium,
                    lineHeight = 16.sp
                )
            }

            // Trust Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Fast & Secure UPI Withdrawals",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KgTextMutedLight
                )
            }
        }

        // 4. Sticky White Footer with Crimson CTA Button
        Surface(
            color = KgWhite,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(
                            elevation = if (isValid) 8.dp else 0.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = KgRedPrimary.copy(alpha = 0.35f),
                            spotColor = KgRedPrimary.copy(alpha = 0.35f)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isValid) {
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFD61F26), Color(0xFF9E141A))
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFCBD5E1), Color(0xFFCBD5E1))
                                )
                            }
                        )
                        .clickable(enabled = isValid) {
                            onSubmit(amountValue, upiId.trim())
                        }
                        .testTag("withdraw_submit_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (isValid) KgWhite else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SUBMIT WITHDRAWAL",
                            fontFamily = OutfitFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            color = if (isValid) KgWhite else Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}
