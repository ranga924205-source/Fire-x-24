package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*

@Composable
fun JoinMatchScreen(
    state: KhelGalliDataState,
    matchId: String?,
    onBack: () -> Unit,
    onConfirmJoin: (matchId: String, ign: String, slot: Int?) -> Unit
) {
    BackHandler(onBack = onBack)

    val match = state.tournaments.find { it.id == matchId }
    if (match == null) {
        Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF3F5FA))) {
            SubScreenTopBar(title = "Join Match", onBack = onBack, lightStyle = true)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Match not found", color = KgTextMutedLight)
            }
        }
        return
    }

    var ign by remember { mutableStateOf(state.currentUser.ign) }
    val takenSlots = remember(match.players) { match.players.map { it.slot }.toSet() }
    val firstAvailable = remember(takenSlots, match.maxPlayers) {
        (1..match.maxPlayers).firstOrNull { it !in takenSlots }
    }
    var selectedSlot by remember(firstAvailable) { mutableStateOf(firstAvailable) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5FA))
    ) {
        SubScreenTopBar(
            title = "Join Match #${match.matchNumber}",
            subtitle = match.title,
            onBack = onBack,
            lightStyle = true
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFF64748B).copy(alpha = 0.14f), spotColor = Color(0xFF64748B).copy(alpha = 0.12f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF8FAFC))))
                        .border(1.3.dp, Color(0xFFCBD5E1), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text("PLAYER INFORMATION", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = KgRedPrimary, letterSpacing = 0.6.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = ign,
                        onValueChange = { ign = it },
                        label = { Text("Free Fire In-Game Name (IGN)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_ign_input"),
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
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFF64748B).copy(alpha = 0.14f), spotColor = Color(0xFF64748B).copy(alpha = 0.12f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF8FAFC))))
                        .border(1.3.dp, Color(0xFFCBD5E1), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text("SELECT SLOT", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = KgRedPrimary, letterSpacing = 0.6.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    val displaySlots = (1..minOf(match.maxPlayers, 24)).toList()
                    displaySlots.chunked(6).forEach { rowSlots ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowSlots.forEach { slot ->
                                val taken = slot in takenSlots
                                val selected = selectedSlot == slot
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                taken -> Color(0xFFE2E8F0)
                                                selected -> KgRedPrimary
                                                else -> KgWhite
                                            }
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = when {
                                                taken -> Color(0xFFCBD5E1)
                                                selected -> KgRedDeep
                                                else -> Color(0xFFCBD5E1)
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable(enabled = !taken) { selectedSlot = slot },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = slot.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            taken -> Color(0xFF94A3B8)
                                            selected -> KgWhite
                                            else -> KgTextDark
                                        }
                                    )
                                }
                            }
                            repeat(6 - rowSlots.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                    if (match.maxPlayers > 24) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Showing slots 1–24. Unlisted slots auto-assign if left full.",
                            fontSize = 10.5.sp,
                            color = KgTextMutedLight
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFF64748B).copy(alpha = 0.14f), spotColor = Color(0xFF64748B).copy(alpha = 0.12f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF8FAFC))))
                        .border(1.3.dp, Color(0xFFCBD5E1), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("PAYMENT SUMMARY", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = KgRedPrimary, letterSpacing = 0.6.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Wallet Balance", color = KgTextMutedLight, fontSize = 13.sp)
                        Text("₹${state.currentUser.wallet.total.toInt()}", color = KgTextDark, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Entry Fee", color = KgTextMutedLight, fontSize = 13.sp)
                        Text(
                            text = if (match.entryFee == 0) "FREE" else "-₹${match.entryFee}",
                            color = if (match.entryFee == 0) Color(0xFF16A34A) else KgRedPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Selected Slot", color = KgTextMutedLight, fontSize = 13.sp)
                        Text("#${selectedSlot ?: "Auto"}", color = KgTextDark, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        Surface(color = KgWhite, shadowElevation = 12.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (ign.isNotBlank()) {
                                Brush.horizontalGradient(listOf(Color(0xFFD61F26), Color(0xFF9E141A)))
                            } else {
                                Brush.horizontalGradient(listOf(Color(0xFFCBD5E1), Color(0xFFCBD5E1)))
                            }
                        )
                        .clickable(enabled = ign.isNotBlank()) {
                            onConfirmJoin(match.id, ign, selectedSlot)
                        }
                        .testTag("confirm_join_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (match.entryFee == 0) "CONFIRM FREE ENTRY" else "PAY ₹${match.entryFee} & JOIN",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        color = if (ign.isNotBlank()) KgWhite else Color(0xFF64748B)
                    )
                }
            }
        }
    }
}
