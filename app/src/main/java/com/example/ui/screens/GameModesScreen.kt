package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KhelGalliDataState
import com.example.model.MatchStatus
import com.example.ui.theme.*

private data class EsportsModeCardItem(
    val id: String,
    val filterKey: String,
    val barTitle: String,
    val artOverlayText: String,
    val artworkRes: Int,
    val isClashSquadGroup: Boolean,
    val matchCount: Int
)

@Composable
fun GameModesScreen(
    state: KhelGalliDataState,
    initialCategory: String? = null,
    onBack: () -> Unit,
    onSelectMode: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val isClashOnly = initialCategory.equals("Clash Squad", ignoreCase = true)
    val screenTitle = if (isClashOnly) "CLASH SQUAD" else "FREE FIRE"

    val cards = remember(state.tournaments, isClashOnly) {
        val activeTournaments = state.tournaments.filter { it.status == MatchStatus.UPCOMING || it.status == MatchStatus.ONGOING }
        val brCount = activeTournaments.count { it.section.equals("Battle Royale", ignoreCase = true) }
        val cs1Count = activeTournaments.count { it.modeId == "cs_solo" }
        val lw1Count = activeTournaments.count { it.modeId == "lone_wolf_solo" }
        val cs4Count = activeTournaments.count { it.modeId == "cs_squad" }
        val cs2Count = activeTournaments.count { it.modeId == "cs_duo" }
        val lw2Count = activeTournaments.count { it.modeId == "lone_wolf_duo" }

        val allItems = listOf(
            EsportsModeCardItem(
                id = "full_map",
                filterKey = "category:Battle Royale",
                barTitle = "FULL MAP",
                artOverlayText = "FULL MAP",
                artworkRes = R.drawable.img_mode_br_1797776551791,
                isClashSquadGroup = false,
                matchCount = brCount
            ),
            EsportsModeCardItem(
                id = "cs_1v1",
                filterKey = "cs_solo",
                barTitle = "CLASH SQUAD",
                artOverlayText = "CS 1V1",
                artworkRes = R.drawable.img_mode_cs_1797776552719,
                isClashSquadGroup = true,
                matchCount = cs1Count
            ),
            EsportsModeCardItem(
                id = "lw_1v1",
                filterKey = "lone_wolf_solo",
                barTitle = "LONE WOLF",
                artOverlayText = "LW 1VS1",
                artworkRes = R.drawable.img_mode_lw_1797776553213,
                isClashSquadGroup = false,
                matchCount = lw1Count
            ),
            EsportsModeCardItem(
                id = "cs_4v4",
                filterKey = "cs_squad",
                barTitle = "CS 4 VS 4",
                artOverlayText = "CS 4VS4",
                artworkRes = R.drawable.img_hero_banner_1797776551117,
                isClashSquadGroup = true,
                matchCount = cs4Count
            ),
            EsportsModeCardItem(
                id = "cs_2v2",
                filterKey = "cs_duo",
                barTitle = "CS 2 VS 2",
                artOverlayText = "CS 2VS2",
                artworkRes = R.drawable.img_mode_cs_1797776552719,
                isClashSquadGroup = true,
                matchCount = cs2Count
            ),
            EsportsModeCardItem(
                id = "lw_2v2",
                filterKey = "lone_wolf_duo",
                barTitle = "LW 2 VS 2",
                artOverlayText = "LW 2VS2",
                artworkRes = R.drawable.img_mode_lw_1797776553213,
                isClashSquadGroup = false,
                matchCount = lw2Count
            )
        )
        if (isClashOnly) allItems.filter { it.isClashSquadGroup } else allItems
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KgWhite)
    ) {
        // Minimal Clean Header matching screenshot: "← FREE FIRE"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("modes_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = KgTextDark,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = screenTitle,
                fontFamily = OutfitFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgTextDark,
                letterSpacing = 0.4.sp
            )
        }

        // Clean 3-Column Mode Grid matching screenshot
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(cards, key = { it.id }) { item ->
                ScreenshotStyleModeCard(
                    item = item,
                    onClick = { onSelectMode(item.filterKey) }
                )
            }
        }
    }
}

@Composable
private fun ScreenshotStyleModeCard(
    item: EsportsModeCardItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = KgWhite,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color.Black.copy(alpha = 0.14f),
                spotColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("esports_mode_card_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Artwork Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.96f)
                    .background(KgRedDarkGlow)
            ) {
                Image(
                    painter = painterResource(item.artworkRes),
                    contentDescription = item.barTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Dramatic crimson/black esports tint matching screenshot art style
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF1F0305).copy(alpha = 0.42f),
                                    KgRedPrimary.copy(alpha = 0.28f),
                                    Color(0xFF140102).copy(alpha = 0.88f)
                                )
                            )
                        )
                )

                // Top-left subtle KG mark
                Text(
                    text = "KG",
                    color = KgWhite.copy(alpha = 0.92f),
                    fontFamily = OutfitFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    style = TextStyle(
                        shadow = Shadow(color = KgRedPrimary, offset = Offset(0f, 1f), blurRadius = 4f)
                    ),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                )

                // Top-right green-dot live match counter badge
                if (item.matchCount > 0) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(KgLiveGreen)
                        )
                        Text(
                            text = item.matchCount.toString(),
                            color = KgWhite,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Bottom bold italic overlay title on the artwork
                Text(
                    text = item.artOverlayText,
                    color = KgWhite,
                    fontFamily = OutfitFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        shadow = Shadow(color = KgRedPrimary, offset = Offset(0f, 2f), blurRadius = 6f)
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp, start = 4.dp, end = 4.dp)
                )
            }

            // Bottom Solid Red Label Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(KgRedPrimary)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.barTitle,
                    color = KgWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.3.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
