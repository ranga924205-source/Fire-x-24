package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun GameStatsScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val stats = state.currentUser.stats
    val kd = if (stats.matchesPlayed > 0) stats.totalKills.toDouble() / stats.matchesPlayed else 0.0
    val winRate = if (stats.matchesPlayed > 0) (stats.totalWins * 100.0) / stats.matchesPlayed else 0.0

    Column(modifier = Modifier.fillMaxSize().background(KgBackground)) {
        SubScreenTopBar(title = "Game Statistics", subtitle = state.currentUser.ign, onBack = onBack)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("MATCHES PLAYED", stats.matchesPlayed.toString(), Icons.Rounded.SportsEsports, KgBlue, Modifier.weight(1f))
                StatTile("TOTAL WINS", stats.totalWins.toString(), Icons.Rounded.EmojiEvents, KgAmber, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("TOTAL KILLS", stats.totalKills.toString(), Icons.Rounded.MyLocation, KgRose, Modifier.weight(1f))
                StatTile("TOTAL WINNINGS", "₹${stats.totalWinnings}", Icons.Rounded.AccountBalanceWallet, KgEmerald, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("AVG KILLS/MATCH", String.format(Locale.US, "%.2f", kd), Icons.Rounded.TrendingUp, KgPurpleSoft, Modifier.weight(1f))
                StatTile("WIN RATE", String.format(Locale.US, "%.1f%%", winRate), Icons.Rounded.Verified, KgTeal, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(KgSurfaceCard)
            .border(1.dp, KgBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = KgWhite)
        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = KgTextMuted, letterSpacing = 0.5.sp)
    }
}
